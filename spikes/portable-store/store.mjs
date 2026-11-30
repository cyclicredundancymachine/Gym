// Feasibility prototype, not the production Android storage implementation.
import { createHash } from 'node:crypto';
import { mkdir, readFile, readdir, writeFile } from 'node:fs/promises';
import { join, resolve } from 'node:path';

export const digest = bytes => createHash('sha256').update(bytes).digest('hex');
const encode = value => Buffer.from(JSON.stringify(value));
const hashPattern = /^[a-f0-9]{64}$/;
const pathPattern = /^(commits|snapshots)\/[a-f0-9]{64}\.json$|^media\/[a-f0-9]{64}\.blob$/;
const queues = new Map();
function safePath(path) {
  if (typeof path !== 'string' || !pathPattern.test(path)) throw new Error('Invalid storage path');
  return path;
}

export class Folder {
  constructor(root) { this.root = resolve(root); }
  async list() {
    try { return await readdir(join(this.root, 'commits')); }
    catch (error) { if (error.code === 'ENOENT') return []; throw error; }
  }
  async read(path) { return readFile(join(this.root, safePath(path))); }
  async put(path, bytes) {
    safePath(path);
    const segments = path.split('/');
    await mkdir(join(this.root, ...segments.slice(0, -1)), { recursive: true });
    try { await writeFile(join(this.root, path), bytes, { flag: 'wx' }); }
    catch (error) {
      if (error.code !== 'EEXIST') throw error;
      if (!(await this.read(path)).equals(bytes)) throw new Error('Existing content differs: ' + path);
    }
  }
}

async function verified(folder, path, hash) {
  const bytes = await folder.read(path);
  if (digest(bytes) !== hash) throw new Error('Checksum mismatch: ' + path);
  return bytes;
}

export async function readLatest(folder) {
  const valid = new Map();
  const warnings = [];
  for (const name of await folder.list()) {
    if (!/^[a-f0-9]{64}\.json$/.test(name)) {
      warnings.push('Unrecognized/conflict file: commits/' + name);
      continue;
    }
    const id = name.slice(0, -5);
    try {
      const marker = JSON.parse(await verified(folder, 'commits/' + name, id));
      if (marker.schemaVersion !== 1 || !hashPattern.test(marker.stateHash) ||
          !Number.isSafeInteger(marker.sequence) || marker.sequence < 1 ||
          typeof marker.writerId !== 'string' || !marker.writerId ||
          !(marker.parent === null || hashPattern.test(marker.parent)) ||
          !Array.isArray(marker.media) || marker.media.some(h => !hashPattern.test(h))) {
        throw new Error('Unsupported or invalid commit schema');
      }
      const state = JSON.parse(await verified(folder, 'snapshots/' + marker.stateHash + '.json', marker.stateHash));
      if (state.schemaVersion !== 1 || !state.records || typeof state.records !== 'object' || Array.isArray(state.records)) {
        throw new Error('Unsupported or invalid snapshot schema');
      }
      if (!Array.isArray(state.mediaRefs) || state.mediaRefs.some(h => !hashPattern.test(h)) ||
          new Set(state.mediaRefs).size !== state.mediaRefs.length ||
          JSON.stringify([...state.mediaRefs].sort()) !== JSON.stringify([...marker.media].sort())) {
        throw new Error('Snapshot media references differ from committed media');
      }
      for (const hash of marker.media) await verified(folder, 'media/' + hash + '.blob', hash);
      valid.set(id, { id, marker, state });
    } catch (error) { warnings.push(id + ': ' + error.message); }
  }
  const complete = new Map();
  // A parent must be complete and sequence must increase by exactly one.
  for (const item of [...valid.values()].sort((a, b) => a.marker.sequence - b.marker.sequence)) {
    const { parent, sequence, writerId } = item.marker;
    if ((parent === null && sequence === 1) ||
        (complete.has(parent) && complete.get(parent).marker.sequence + 1 === sequence &&
         complete.get(parent).marker.writerId === writerId)) {
      complete.set(item.id, item);
    } else warnings.push(item.id + ': missing/invalid ancestor or unexpected writer');
  }
  const parents = new Set([...complete.values()].map(item => item.marker.parent));
  const heads = [...complete.values()].filter(item => !parents.has(item.id));
  if (heads.length > 1) throw new Error('Conflicting complete histories: ' + heads.map(item => item.id).join(', '));
  return { latest: heads[0] ?? null, warnings,
    status: heads.length ? 'ready' : warnings.length ? 'pending' : 'empty' };
}

export async function prepare(folder, state, media, writerId) {
  const result = await readLatest(folder);
  if (result.warnings.length) throw new Error('Repair incomplete/conflicting files before writing: ' + result.warnings.join('; '));
  if (result.latest && result.latest.marker.writerId !== writerId) throw new Error('Another writer owns this history');
  const stateBytes = encode(state);
  const stateHash = digest(stateBytes);
  const assets = media.map(bytes => ({ path: 'media/' + digest(bytes) + '.blob', bytes }));
  const marker = {
    schemaVersion: 1,
    parent: result.latest?.id ?? null,
    sequence: (result.latest?.marker.sequence ?? 0) + 1,
    writerId,
    stateHash,
    media: state.mediaRefs,
  };
  const markerBytes = encode(marker);
  return [...assets, { path: 'snapshots/' + stateHash + '.json', bytes: stateBytes },
    { path: 'commits/' + digest(markerBytes) + '.json', bytes: markerBytes }];
}

async function publishLocked(folder, files) {
  const current = await readLatest(folder);
  const marker = JSON.parse(files.at(-1).bytes);
  if (current.warnings.length || marker.parent !== (current.latest?.id ?? null) ||
      marker.sequence !== (current.latest?.marker.sequence ?? 0) + 1) {
    throw new Error('Stale or incomplete parent; prepare again');
  }
  for (const file of files) await folder.put(file.path, file.bytes);
  const result = await readLatest(folder);
  if (result.warnings.length || !result.latest ||
      'commits/' + result.latest.id + '.json' !== files.at(-1).path) {
    throw new Error('Publication readback failed');
  }
  return result.latest;
}

export async function publish(folder, files) {
  // Single-process exclusion only; SAF writer ownership still needs native proof.
  const key = process.platform === 'win32' ? folder.root.toLowerCase() : folder.root;
  const previous = queues.get(key) ?? Promise.resolve();
  const next = previous.catch(() => {}).then(() => publishLocked(folder, files));
  queues.set(key, next);
  try { return await next; }
  finally { if (queues.get(key) === next) queues.delete(key); }
}
