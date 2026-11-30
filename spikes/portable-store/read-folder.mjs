import { Folder, readLatest } from './store.mjs';
if (process.argv.length !== 3) {
  console.error('Usage: node spikes/portable-store/read-folder.mjs <folder>');
  process.exitCode = 1;
} else {
  try {
    const result = await readLatest(new Folder(process.argv[2]));
    console.log(JSON.stringify({ status: result.status, commit: result.latest?.id ?? null,
      sequence: result.latest?.marker.sequence ?? null,
      recordGroups: Object.keys(result.latest?.state.records ?? {}),
      mediaCount: result.latest?.marker.media.length ?? 0, warnings: result.warnings }, null, 2));
    if (result.warnings.length) process.exitCode = 2;
  } catch (error) { console.error(error.message); process.exitCode = 1; }
}
