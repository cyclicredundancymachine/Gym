// Read-only independent validator for native v1/v2 metadata and original media. Node built-ins only.
import { readdir, readFile, lstat } from 'node:fs/promises';
import { resolve, join } from 'node:path';
import { createHash } from 'node:crypto';
const hash = bytes => createHash('sha256').update(bytes).digest('hex');
const check = (condition, message) => { if (!condition) throw new Error(message); };
const root = process.argv[2];
if (!root) { console.error('Usage: node scripts/read-gym-folder.mjs <working-folder>'); process.exit(1); }
const directory = resolve(root);
const names = await readdir(directory);
const warnings = [];
const candidates = [];
async function bytes(name) {
  check(/^(?:(state-[a-f0-9]{64}(?:-[a-f0-9]{32})?|commit-[a-f0-9]{64})\.json|media-[a-f0-9]{64}\.(jpg|png|webp|heic|heif))$/.test(name), 'Invalid file path');
  const path = join(directory, name);
  check((await lstat(path)).isFile(), 'Only ordinary record files are allowed');
  return readFile(path);
}
function validate(s) {
  check([1, 2, 3].includes(s.schemaVersion), 'Unsupported state schema');
  const groups = ['gyms', 'equipment', 'exercises', 'routines', 'sessions'];
  for (const group of groups) {
    check(Array.isArray(s[group]), 'Missing record group: ' + group);
    check(new Set(s[group].map(x => x.id)).size === s[group].length, 'Duplicate IDs: ' + group);
  }
  const gymIds = new Set(s.gyms.map(x => x.id));
  const exercises = new Set(s.exercises.map(x => x.id));
  const machines = new Map(s.equipment.map(x => [x.id, x]));
  const routines = new Map(s.routines.map(x => [x.id, x]));
  for (const exercise of s.exercises) check((exercise.bodyArea === undefined || typeof exercise.bodyArea === 'string') && (exercise.category === undefined || typeof exercise.category === 'string'), 'Invalid exercise classification');
  for (const m of s.equipment) check(gymIds.has(m.gymId) && exercises.has(m.exerciseId) && ['LB', 'KG', 'LEVEL'].includes(m.scale) && (m.archived === undefined || typeof m.archived === 'boolean'), 'Invalid equipment reference/scale');
  for (const m of s.equipment) { const extra = m.additionalExerciseIds ?? []; check(Array.isArray(extra) && new Set(extra).size === extra.length && !extra.includes(m.exerciseId) && extra.every(id => exercises.has(id)) && (s.schemaVersion >= 3 || extra.length === 0), "Invalid additional exercise links"); }
  for (const m of s.equipment) {
    const setups = m.exerciseSetups ?? {};
    check(typeof setups === 'object' && !Array.isArray(setups) && Object.entries(setups).every(([id, text]) =>
      [m.exerciseId, ...(m.additionalExerciseIds ?? [])].includes(id) && typeof text === 'string' && text.length <= 500), 'Invalid exercise setup');
    check(m.workoutNotes == null || (typeof m.workoutNotes === 'string' && m.workoutNotes.length <= 4000), 'Invalid equipment workout notes');
  }
  for (const r of s.routines) {
    check(gymIds.has(r.gymId), 'Invalid routine gym');
    for (const item of r.items) check(machines.get(item.equipmentId)?.gymId === r.gymId && [machines.get(item.equipmentId)?.exerciseId, ...(machines.get(item.equipmentId)?.additionalExerciseIds ?? [])].includes(item.exerciseId) && !machines.get(item.equipmentId)?.archived, 'Invalid routine equipment');
  }
  for (const session of [...s.sessions, ...(s.draft ? [s.draft] : [])]) {
    check(gymIds.has(session.gymId) && routines.get(session.routineId)?.gymId === session.gymId, 'Invalid session reference');
    for (const item of session.plan ?? session.items) check(machines.get(item.equipmentId)?.gymId === session.gymId && [machines.get(item.equipmentId)?.exerciseId, ...(machines.get(item.equipmentId)?.additionalExerciseIds ?? [])].includes(item.exerciseId), 'Invalid session equipment');
    if (session === s.draft) check(session.items.every(item => !machines.get(item.equipmentId)?.archived), 'Active workout contains removed equipment');
  }
  const photos = s.photos ?? [], regions = s.regions ?? [], proposals = s.candidates ?? [];
  check(s.schemaVersion >= 2 || !(photos.length || regions.length || proposals.length), 'Photos require schema2');
  if (s.schemaVersion >= 2) check(['photos', 'regions', 'candidates'].every(k => Array.isArray(s[k])), 'Missing photo groups');
  for (const group of [photos, regions, proposals]) check(new Set(group.map(x => x.id)).size === group.length, 'Duplicate photo identity');
  const photoMap = new Map(photos.map(x => [x.id, x]));
  if (s.rest != null) {
    const t = s.rest;
    check(s.schemaVersion >= 2 && typeof t.id === 'string' && t.id && ['RUNNING','PAUSED','FINISHED','INTERRUPTED'].includes(t.mode), 'Invalid rest mode');
    check(['BETWEEN_SETS','BETWEEN_EXERCISES'].includes(t.kind) && Number.isSafeInteger(t.remainingMillis) && t.remainingMillis >= 0 && Number.isSafeInteger(t.deadlineElapsed) && t.deadlineElapsed >= 0 && Number.isSafeInteger(t.bootCount) && t.bootCount >= 0 && typeof t.warned === 'boolean', 'Invalid rest clock');
    check(s.draft?.id === t.sessionId && s.draft.items.some(i => i.id === t.itemId && i.sets.some(r => r.id === t.setId && r.completedAt != null)), 'Rest source not checked');
  }
  const extensions = { 'image/jpeg': 'jpg', 'image/png': 'png', 'image/webp': 'webp', 'image/heic': 'heic', 'image/heif': 'heif' };
  for (const p of photos) {
    check(gymIds.has(p.gymId) && /^[a-f0-9]{64}$/.test(p.sha256), 'Invalid photo gym/hash');
    check(p.fileName === 'media-' + p.sha256 + '.' + extensions[p.mimeType], 'Invalid photo filename/type');
    check(!p.sample || s.gyms.find(g => g.id === p.gymId)?.sample, 'Sample photo in real gym');
  }
  const box = b => b && [b.x,b.y,b.width,b.height].every(Number.isFinite) && b.x >= 0 && b.y >= 0 && b.width > 0 && b.height > 0 && b.x+b.width <= 1.0000001 && b.y+b.height <= 1.0000001;
  for (const r of regions) check(photoMap.has(r.photoId) && photoMap.get(r.photoId).gymId === machines.get(r.equipmentId)?.gymId && box(r.box), 'Invalid photo region');
  for (const p of proposals) {
    check(photoMap.get(p.photoId)?.gymId === p.gymId && box(p.box), 'Invalid photo candidate');
    check(['PENDING','CONFIRMED','IGNORED'].includes(p.state), 'Invalid candidate state');
    if (p.state === 'CONFIRMED') check(regions.some(r => r.equipmentId === p.equipmentId && r.photoId === p.photoId && JSON.stringify(r.box) === JSON.stringify(p.box)), 'Confirmed equipment lacks source region');
    else check(p.equipmentId === null, 'Unconfirmed candidate references equipment');
  }
}
const verifiedMedia = new Set();
for (const name of names.filter(n => n.startsWith('commit-') || n.includes('sync-conflict'))) {
  try {
    const b = await bytes(name);
    const id = name.slice(7, -5);
    check(hash(b) === id, 'Commit checksum mismatch');
    const c = JSON.parse(b);
    check(c.schemaVersion === 1 && Number.isSafeInteger(c.sequence) && c.sequence > 0 && typeof c.writerId === 'string' && c.writerId, 'Unsupported commit schema');
    check(/^[a-f0-9]{64}$/.test(c.stateHash), 'Invalid snapshot hash');
    const stateName = c.stateFile ?? 'state-' + c.stateHash + '.json';
    check(stateName.startsWith('state-' + c.stateHash), 'Invalid snapshot filename');
    const bstate = await bytes(stateName);
    check(hash(bstate) === c.stateHash, 'Snapshot checksum mismatch');
    const state = JSON.parse(bstate); validate(state);
    for (const p of state.photos ?? []) {
      if (!verifiedMedia.has(p.fileName)) {
        check(hash(await bytes(p.fileName)) === p.sha256, 'Original photo missing or corrupt');
        verifiedMedia.add(p.fileName);
      }
    }
    candidates.push({ id, c, state });
  } catch (e) { warnings.push(name + ': ' + e.message); }
}
const complete = new Map();
for (const item of candidates.sort((a, b) => a.c.sequence - b.c.sequence)) {
  const parent = complete.get(item.c.parent);
  if ((item.c.parent === null && item.c.sequence === 1) || (parent && parent.c.sequence + 1 === item.c.sequence && parent.c.writerId === item.c.writerId)) complete.set(item.id, item);
  else warnings.push(item.id + ': missing or invalid ancestor');
}
const parents = new Set([...complete.values()].map(x => x.c.parent));
const heads = [...complete.values()].filter(x => !parents.has(x.id));
check(heads.length <= 1, 'Conflicting complete histories; do not choose a winner automatically');
const latest = heads[0];
console.log(JSON.stringify({ status: latest ? 'complete' : warnings.length ? 'pending' : 'empty', commit: latest?.id,
  gyms: latest?.state.gyms.length, equipment: latest?.state.equipment.length, routines: latest?.state.routines.filter(r => r.sessionOnly !== true).length,
  sessions: latest?.state.sessions.length, completedSets: latest?.state.sessions.reduce((n, s) => n + s.completed.length, 0),
  photos: latest?.state.photos?.length ?? 0, pendingCandidates: latest?.state.candidates?.filter(x => x.state === 'PENDING').length ?? 0,
  activeDraft: Boolean(latest?.state.draft), warnings }, null, 2));
if (warnings.length) process.exitCode = 2;
