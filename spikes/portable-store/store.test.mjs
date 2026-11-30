import test from 'node:test';
import assert from 'node:assert/strict';
import { mkdtemp, writeFile } from 'node:fs/promises';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { Folder, prepare, publish, readLatest, digest } from './store.mjs';

const snapshot = (value, mediaRefs = []) => ({ schemaVersion: 1, records: { value }, mediaRefs });
const folder = async () => new Folder(await mkdtemp(join(tmpdir(), 'gym-portable-spike-')));

test('DAT-01/03: independent Windows-folder reader reconstructs records and media', async () => {
  const writer = await folder();
  const photo = Buffer.from('labelled synthetic media fixture');
  await publish(writer, await prepare(writer, snapshot(1, [digest(photo)]), [photo], 'android-fixture'));
  const receiver = new Folder(writer.root);
  const result = await readLatest(receiver);
  assert.equal(result.latest.state.records.value, 1);
  assert.deepEqual(await receiver.read('media/' + digest(photo) + '.blob'), photo);
  assert.deepEqual(result.warnings, []);
});

test('DAT-06: interruption after every write retains previous complete version', async () => {
  for (let stop = 0; stop <= 3; stop++) {
    const f = await folder();
    await publish(f, await prepare(f, snapshot('old'), [], 'writer'));
    const photo = Buffer.from('photo');
    const files = await prepare(f, snapshot('new', [digest(photo)]), [photo], 'writer');
    for (const file of files.slice(0, stop)) await f.put(file.path, file.bytes);
    assert.equal((await readLatest(f)).latest.state.records.value, stop === 3 ? 'new' : 'old');
  }
});

test('DAT-02/06: marker arriving before media cannot expose incomplete state', async () => {
  const f = await folder();
  await publish(f, await prepare(f, snapshot('old'), [], 'writer'));
  const photo = Buffer.from('photo');
  const files = await prepare(f, snapshot('new', [digest(photo)]), [photo], 'writer');
  await f.put(files[2].path, files[2].bytes);
  await f.put(files[1].path, files[1].bytes);
  const partial = await readLatest(f);
  assert.equal(partial.latest.state.records.value, 'old');
  assert.equal(partial.warnings.length, 1);
  await assert.rejects(prepare(f, snapshot(3), [], 'writer'), /Repair/);
  await f.put(files[0].path, files[0].bytes);
  assert.equal((await readLatest(f)).latest.state.records.value, 'new');
});

test('DAT-06: truncated snapshot is rejected and old version remains readable', async () => {
  const f = await folder();
  await publish(f, await prepare(f, snapshot('old'), [], 'writer'));
  const files = await prepare(f, snapshot('new'), [], 'writer');
  await f.put(files[0].path, Buffer.from('{'));
  await f.put(files[1].path, files[1].bytes);
  const result = await readLatest(f);
  assert.equal(result.latest.state.records.value, 'old');
  assert.match(result.warnings[0], /Checksum mismatch/);
});

test('DAT-06: unsupported schema and invalid parent never become latest', async () => {
  const f = await folder();
  const files = await prepare(f, { schemaVersion: 2, records: {} }, [], 'writer');
  for (const file of files) await f.put(file.path, file.bytes);
  const result = await readLatest(f);
  assert.equal(result.latest, null);
  assert.match(result.warnings[0], /schema/);
  const g = await folder();
  const validFiles = await prepare(g, snapshot(1), [], 'writer');
  const marker = JSON.parse(validFiles[1].bytes);
  marker.parent = 'a'.repeat(64); marker.sequence = 2;
  const bytes = Buffer.from(JSON.stringify(marker));
  await g.put(validFiles[0].path, validFiles[0].bytes);
  await g.put('commits/' + digest(bytes) + '.json', bytes);
  assert.equal((await readLatest(g)).latest, null);
});

test('DAT-04/06: divergent complete heads are reported rather than merged', async () => {
  const f = await folder();
  await publish(f, await prepare(f, snapshot('root'), [], 'writer'));
  const a = await prepare(f, snapshot('branch-a'), [], 'writer');
  const b = await prepare(f, snapshot('branch-b'), [], 'writer');
  await publish(f, a);
  for (const file of b) await f.put(file.path, file.bytes);
  await assert.rejects(readLatest(f), /Conflicting complete histories/);
});

test('DAT-04: different writer is rejected before publishing', async () => {
  const f = await folder();
  await publish(f, await prepare(f, snapshot(1), [], 'android'));
  await assert.rejects(prepare(f, snapshot(2), [], 'windows'), /Another writer/);
});

test('DAT-06: Syncthing conflict copies are visible and block new writes', async () => {
  const f = await folder();
  await publish(f, await prepare(f, snapshot(1), [], 'writer'));
  await writeFile(join(f.root, 'commits', 'state.sync-conflict-fixture.json'), '{}');
  assert.match((await readLatest(f)).warnings[0], /conflict/);
  await assert.rejects(prepare(f, snapshot(2), [], 'writer'), /Repair/);
});

test('DAT-03: snapshot cannot claim a photo absent from the committed media list', async () => {
  const f = await folder();
  const files = await prepare(f, snapshot(1, ['a'.repeat(64)]), [], 'writer');
  const marker = JSON.parse(files.at(-1).bytes);
  marker.media = [];
  const bytes = Buffer.from(JSON.stringify(marker));
  await f.put(files[0].path, files[0].bytes);
  await f.put('commits/' + digest(bytes) + '.json', bytes);
  const result = await readLatest(f);
  assert.equal(result.status, 'pending');
  assert.match(result.warnings[0], /media references differ/);
});

test('DAT-03: folder adapter rejects traversal, absolute and alternate separator paths', async () => {
  const f = await folder();
  for (const path of ['../outside', 'C:/outside', '/outside', 'media/../../outside', 'media\\outside']) {
    await assert.rejects(f.put(path, Buffer.from('no')), /Invalid storage path/);
    await assert.rejects(f.read(path), /Invalid storage path/);
  }
});

test('DAT-04/06: concurrent publications cannot both acknowledge children of one parent', async () => {
  const f = await folder();
  await publish(f, await prepare(f, snapshot('root'), [], 'writer'));
  const a = await prepare(f, snapshot('a'), [], 'writer');
  const b = await prepare(f, snapshot('b'), [], 'writer');
  const results = await Promise.allSettled([publish(f, a), publish(new Folder(f.root), b)]);
  assert.deepEqual(results.map(r => r.status), ['fulfilled', 'rejected']);
  assert.match(results[1].reason.message, /Stale/);
  assert.equal((await readLatest(f)).latest.state.records.value, 'a');
});
