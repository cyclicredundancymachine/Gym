import test from 'node:test';
import assert from 'node:assert/strict';
import { mkdtemp, writeFile } from 'node:fs/promises';
import { tmpdir } from 'node:os';
import { join, resolve } from 'node:path';
import { createHash } from 'node:crypto';
import { spawnSync } from 'node:child_process';
const digest = b => createHash('sha256').update(b).digest('hex');
const png = Buffer.from('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+j2bkAAAAASUVORK5CYII=', 'base64');
const empty = version => ({ schemaVersion: version, gyms: [{ id: 'g', name: 'Sample', address: 'Fixture', sample: true }], equipment: [], exercises: [], routines: [], sessions: [], selectedGymId: 'g', draft: null, ...(version === 2 ? { photos: [], candidates: [], regions: [] } : {}) });
async function publish(root, state, parent = null, sequence = 1) {
  const bytes = Buffer.from(JSON.stringify(state)), stateHash = digest(bytes);
  const stateFile = 'state-' + stateHash + '.json';
  await writeFile(join(root, stateFile), bytes);
  const marker = Buffer.from(JSON.stringify({ schemaVersion: 1, parent, sequence, writerId: 'fixture-writer', stateHash, stateFile }));
  const id = digest(marker); await writeFile(join(root, 'commit-' + id + '.json'), marker); return id;
}
const read = root => {
  const r = spawnSync(process.execPath, [resolve('scripts/read-gym-folder.mjs'), root], { encoding: 'utf8' });
  return { code: r.status, result: r.stdout.trim() ? JSON.parse(r.stdout) : null, error: r.stderr };
};
function photoState() {
  const state = empty(2), sha256 = digest(png);
  state.photos.push({ id: 'p', gymId: 'g', fileName: 'media-' + sha256 + '.png', sha256, mimeType: 'image/png', width: 1, height: 1, area: 'Sample', importedAt: '2026-11-23T00:00:00Z', sample: true });
  return state;
}
test('independent reader accepts original v1 and complete v2 media', async () => {
  const root = await mkdtemp(join(tmpdir(), 'gym-reader-'));
  const first = await publish(root, empty(1)); assert.equal(read(root).code, 0);
  const state = photoState(); await writeFile(join(root, state.photos[0].fileName), png);
  const head = await publish(root, state, first, 2), r = read(root);
  assert.equal(r.code, 0); assert.equal(r.result.commit, head); assert.equal(r.result.photos, 1); assert.deepEqual(r.result.warnings, []);
});
test('schema3 preserves multiple movements on one machine and rejects broken links', async () => {
  const root = await mkdtemp(join(tmpdir(), 'gym-reader-movements-'));
  const state = { ...empty(2), schemaVersion: 3 };
  state.exercises = [{id:'base',name:'Cable exercises'},{id:'squat',name:'Cable squat'},{id:'row',name:'Cable row'}];
  state.equipment = [{id:'m',gymId:'g',exerciseId:'base',additionalExerciseIds:['squat','row'],scale:'LB'}];
  state.routines = [{id:'r',gymId:'g',name:'Cable',items:['squat','row'].map(exerciseId=>({id:exerciseId,equipmentId:'m',exerciseId,sets:[]}))}];
  const good = await publish(root,state);assert.equal(read(root).code,0);
  const bad=structuredClone(state);bad.equipment[0].additionalExerciseIds=['missing'];
  await publish(root,bad,good,2);
  const result=read(root);assert.equal(result.code,2);assert.equal(result.result.commit,good);
});
test('photo capabilities remain compatible with independently reconstructed report copies', async () => {
  const root = await mkdtemp(join(tmpdir(), 'gym-reader-capabilities-'));
  const state = { ...photoState(), schemaVersion: 3 };
  state.exercises = [{ id: 'row', name: 'Seated cable row' }, { id: 'curl', name: 'Cable curl' }];
  state.equipment = [{ id: 'm', gymId: 'g', exerciseId: 'row', additionalExerciseIds: ['curl'], scale: 'KG', notes: 'Exercise setup: Cable curl — Low pulley and handle' }];
  const box = { x: 0, y: 0, width: 1, height: 1 };
  state.candidates = [{ id: 'c', gymId: 'g', photoId: 'p', name: 'Cable station', exerciseName: 'Seated cable row', question: '', box,
    state: 'CONFIRMED', equipmentId: 'm', additionalExercises: [{ exerciseName: 'Cable curl', requirements: 'Low pulley and handle' }],
    possibleMatch: { photoId: 'p', box, reason: 'User confirmed this saved view', equipmentId: 'm', candidateId: null } }];
  state.regions = [{ id: 'region', equipmentId: 'm', photoId: 'p', box }];
  await writeFile(join(root, state.photos[0].fileName), png);
  const head = await publish(root, state), r = read(root);
  assert.equal(r.code, 0); assert.equal(r.result.commit, head); assert.equal(r.result.photos, 1);
  assert.equal(r.result.pendingCandidates, 0); assert.deepEqual(r.result.warnings, []);
});
test('structured setups and exact persistent reminders retain compatible report ancestry', async () => {
  const root = await mkdtemp(join(tmpdir(), 'gym-reader-workout-notes-'));
  const state = { ...empty(2), schemaVersion: 3 };
  state.exercises = [{ id: 'row', name: 'Seated cable row', bodyArea: 'Back', category: 'Cable' }];
  state.equipment = [{ id: 'm', gymId: 'g', exerciseId: 'row', scale: 'LB', notes: 'Legacy text retained',
    workoutNotes: 'Start heavier next time.\n  Try 40 lb.  ', exerciseSetups: { row: 'Low pulley and row handle' } }];
  let parent = await publish(root, state);
  assert.equal(read(root).code, 0);
  const cleared = structuredClone(state); cleared.equipment[0].workoutNotes = '';
  parent = await publish(root, cleared, parent, 2);
  assert.equal(read(root).code, 0);
  const broken = structuredClone(cleared); broken.equipment[0].exerciseSetups.missing = 'Unlinked movement';
  await publish(root, broken, parent, 3);
  const r = read(root);
  assert.equal(r.code, 2); assert.equal(r.result.commit, parent);
  assert.match(r.result.warnings[0], /Invalid exercise setup/);
});
test('missing then corrupt media preserves valid ancestor and reports incompleteness', async () => {
  const root = await mkdtemp(join(tmpdir(), 'gym-reader-'));
  const first = await publish(root, empty(2)); const state = photoState(); await publish(root, state, first, 2);
  let r = read(root); assert.equal(r.code, 2); assert.equal(r.result.commit, first); assert.equal(r.result.warnings.length, 1);
  await writeFile(join(root, state.photos[0].fileName), Buffer.from('truncated'));
  r = read(root); assert.equal(r.code, 2); assert.equal(r.result.commit, first);
  await writeFile(join(root, state.photos[0].fileName), png);
  assert.equal(read(root).code, 0);
});
test('sample photo in a real gym is rejected', async () => {
  const root = await mkdtemp(join(tmpdir(), 'gym-reader-')), state = photoState(); state.gyms[0].sample = false;
  await writeFile(join(root, state.photos[0].fileName), png); await publish(root, state);
  const r = read(root); assert.equal(r.code, 2); assert.equal(r.result.status, 'pending'); assert.match(r.result.warnings[0], /Sample photo/);
});
test('session-only backing routines retain references without inflating saved-routine count', async () => {
  const root = await mkdtemp(join(tmpdir(), 'gym-reader-session-plan-'));
  const state = empty(2);
  state.routines.push({ id: 'temporary', gymId: 'g', name: 'Today only', items: [], sessionOnly: true });
  state.routines.push({ id: 'saved', gymId: 'g', name: 'Saved routine', items: [] });
  await publish(root, state);
  const r = read(root); assert.equal(r.code, 0); assert.equal(r.result.routines, 1);
});
function timerState() {
  const state = empty(2);
  state.exercises.push({ id: 'e', name: 'Exercise' });
  state.equipment.push({ id: 'm', gymId: 'g', exerciseId: 'e', scale: 'LB' });
  state.routines.push({ id: 'r', gymId: 'g', items: [] });
  state.draft = { id: 'd', gymId: 'g', routineId: 'r', items: [{ id: 'i', equipmentId: 'm', exerciseId: 'e', sets: [{ id: 's', completedAt: '2026-11-23T00:00:00Z' }] }] };
  state.rest = { id: 't', sessionId: 'd', itemId: 'i', setId: 's', kind: 'BETWEEN_SETS', mode: 'RUNNING', remainingMillis: 60000, deadlineElapsed: 61000, bootCount: 1, warned: false };
  return state;
}
test('removed equipment retains finished references but cannot remain in active drafts or routines', async () => {
  const root = await mkdtemp(join(tmpdir(), 'gym-reader-removed-'));
  const state = timerState(); state.equipment[0].archived = true;
  const { items, ...session } = state.draft;
  state.sessions.push({ ...session, id: 'finished', plan: items, completed: [{ id:'c',equipmentId:'m',exerciseId:'e',load:'10',reps:'8',completedAt:'2026-11-23T00:00:00Z' }] });
  state.draft = null; state.rest = null;
  const valid = await publish(root,state);
  assert.equal(read(root).code,0);
  const invalid = structuredClone(state);
  invalid.routines[0].items = [{ equipmentId:'m',exerciseId:'e',sets:[] }];
  await publish(root,invalid,valid,2);
  const r = read(root);
  assert.equal(r.code,2); assert.equal(r.result.commit,valid);
});
test('independent reader accepts saved timer modes and cleared rest without completed history', async () => {
  const root = await mkdtemp(join(tmpdir(), 'gym-reader-rest-'));
  let parent = null, sequence = 0;
  for (const mode of ['RUNNING', 'PAUSED', 'INTERRUPTED', 'FINISHED', null]) {
    const state = timerState();
    if (mode === null) state.rest = null;
    else { state.rest.mode = mode; state.rest.warned = mode === 'FINISHED'; }
    parent = await publish(root, state, parent, ++sequence);
    const r = read(root);
    assert.equal(r.code, 0); assert.equal(r.result.commit, parent);
    assert.equal(r.result.activeDraft, true); assert.equal(r.result.completedSets, 0);
  }
});
test('invalid timer snapshots preserve complete ancestor instead of losing saved history', async () => {
  const cases = [
    s => { s.rest.sessionId = 'missing'; }, s => { s.rest.itemId = 'missing'; },
    s => { s.rest.setId = 'missing'; }, s => { s.draft.items[0].sets[0].completedAt = null; },
    s => { s.draft = null; }, s => { s.rest.remainingMillis = -1; },
    s => { s.rest.deadlineElapsed = 1.5; }, s => { s.rest.bootCount = -1; },
    s => { s.rest.warned = 'false'; }, s => { s.rest.mode = 'UNKNOWN'; },
    s => { s.rest.kind = 'UNKNOWN'; }, s => { s.schemaVersion = 1; },
  ];
  for (const mutate of cases) {
    const root = await mkdtemp(join(tmpdir(), 'gym-reader-rest-invalid-'));
    const parent = await publish(root, timerState());
    const invalid = timerState(); mutate(invalid); await publish(root, invalid, parent, 2);
    const r = read(root);
    assert.equal(r.code, 2); assert.equal(r.result.commit, parent);
    assert.equal(r.result.activeDraft, true); assert.equal(r.result.warnings.length, 1);
  }
});

test('elliptical durations and confirmed screenshot references retain report compatibility', async () => {
  const root = await mkdtemp(join(tmpdir(), 'gym-reader-elliptical-'));
  const state = { ...empty(2), schemaVersion: 3 };
  state.exercises = [{ id: 'e', name: 'Elliptical' }];
  state.equipment = [{ id: 'm', gymId: 'g', exerciseId: 'e', scale: 'LEVEL' }];
  const row = { id: 's', load: '', reps: '', durationSeconds: 1275, completedAt: '2026-12-02T08:30:00Z' };
  const item = { id: 'i', equipmentId: 'm', exerciseId: 'e', durationOnly: true, scale: 'LEVEL', sets: [row] };
  state.routines = [{ id: 'r', gymId: 'g', items: [{ ...item, loadScale: 'LEVEL', sets: [{ ...row, completedAt: null }] }] }];
  state.sessions = [{ id: 'f', gymId: 'g', routineId: 'r', plan: [item], completed: [{ ...row, sessionItemId: 'i', equipmentId: 'm', exerciseId: 'e' }] }];
  state.ellipticalResults = [{ id: 'ref', savedAt: '2026-12-02T09:00:00Z', sourceSha256: 'a'.repeat(64), sourceModel: 'fixture-model',
    reading: { activity: 'Elliptical', workoutDate: '', displayedDate: 'Today', device: 'Fixture watch', values: { duration: '21:15', energy: '123', distance: '1.2 km' } } }];
  const parent = await publish(root, state);
  assert.equal(read(root).code, 0); assert.equal(read(root).result.completedSets, 1);
  for (const mutate of [
    s => { s.sessions[0].completed[0].durationSeconds = 1276; },
    s => { s.sessions[0].plan[0].sets[0].durationSeconds = 0; },
    s => { s.sessions[0].plan[0].sets[0].load = '10'; },
    s => { s.ellipticalResults[0].sourceSha256 = 'bad'; },
    s => { s.ellipticalResults[0].reading.values.duration = '0'; },
    s => { s.ellipticalResults[0].reading.workoutDate = '2026-02-30'; },
    s => { s.ellipticalResults[0].reading.values.overlay = '99'; },
  ]) {
    const brokenRoot = await mkdtemp(join(tmpdir(), 'gym-reader-elliptical-invalid-'));
    const good = await publish(brokenRoot, state);
    const broken = structuredClone(state); mutate(broken); await publish(brokenRoot, broken, good, 2);
    const r = read(brokenRoot); assert.equal(r.code, 2); assert.equal(r.result.commit, good);
  }
  assert.equal(read(root).result.commit, parent);
});
