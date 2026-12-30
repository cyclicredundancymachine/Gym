> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

# Photo analysis queue status — 1 December 2026

Implemented in local source after Pete reported that Resume queued analysis remained visible while analysis was running and after it completed. No model-level change was requested for this display/state derivation task.

GallerySection no longer displays the last global photoAnalysisMessage as ongoing progress, or shows Resume merely because queued/READY/SAVING jobs exist. GymController derives galleryAnalysisStatus from this gym's existing photos/jobs and observable pause/health/loading/lifecycle flags. PhotoQueueStatus provides the presentation rules without mutating jobs or sending requests.

- Running: Analyzing photo and queued count; no Resume.
- READY/SAVING: Saving analysis results, or an accurate blocked/paused message. Resume saving results is offered only when paused and able to proceed.
- Eligible queued jobs: waiting/blocked status, or Resume queued analysis only when genuinely paused and ready.
- Interrupted requests: needs retry in photo review. Resume does not resend interrupted requests.
- Automatic jobs held in Manual mode: waiting for manual analysis.
- Complete: completed-photo count; no Resume. Empty/current-gym-unrelated queues have no control.

Proposed machines remain separate review items. Completion of analysis does not mean inventory confirmation or exhaustive recognition. Scheduling, retry consent, durable queue format and stored training data are unchanged.

Validation: 175 core tests passed; app/native-test Kotlin compilation passed; lint 0 errors/30 warnings. Six new core regressions cover pause/run/save/complete transitions, blocked work, manual mode, and retaining explicit interrupted-photo retries. Native regressions were compiled, not executed. No phone/live AI/device/visual acceptance occurred. Evidence: artifacts/photo-queue-status-validation-2026-12-01.json. The earlier large-photo phase's 12 Node checks were not rerun for this queue-presentation change.

No APK was built/uploaded, no phone data changed, and no source commit/push was made. This fix AND the large-photo streaming/batch fix are NOT in delivered 0.7.5/code16. The next requested APK needs a higher version/code and both changes. Coordinate phone access and verify a fresh recoverable backup before installation/data-risk work. GitHub visibility change separately remains unverified pending Pete's identity verification.
