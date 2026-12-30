> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Feedback verification — 23 November 2026

Current app APK: `831d8433b0bcfbdd4eccbd9cea20534a103808f1158b5be71c89afcd961015a5` (Gym Companion 0.4.0/code 4).

Implementation, build, device evidence and Pete's acceptance are separate. **User acceptance has not been recorded for these changes.** The previous handover's stop instruction was superseded by Pete's explicit continuation request in this session.

## Requested feedback

| # | Request | Implementation/build | Device evidence | User acceptance |
| --- | --- | --- | --- | --- |
| 1 | Gym, then Workout along the bottom | Gym → Workout → Assistant; built | Native Gym screenshot; navigation regression tests | Pending |
| 2 | Add new gym in Gym dropdown | Missing Gym-tab callback fixed; required callback now prevents silent omission; built | Native Gym menu/form opened; empty/draft selector tests passed. During a draft, Add remains visible but disabled with instructions to finish/discard in Workout | Pending |
| 3 | Scroll with keyboard open | Scroll/inset handling present; built | Catalogue moved with keyboard open. Current Gym edit form fits all fields above keyboard; overflow on smaller screens/longer form content was not proven | Pending |
| 4 | Remove inventory search | Per-gym inventory has no search; built | Native Gym screen checked. Catalogue search remains | Pending |
| 5 | Plain clickable equipment list, no gray boxes | EquipmentNameRow uses name links; built | Native list inspected; isolated equipment-row click test passed | Pending |
| 6 | Photo equipment absent from catalogue | Explicit custom confirmation creates the machine directly; built | Synthetic uncatalogued machine confirmed; inventory and photo-region link survived reload | Pending |
| 7 | Take gym-floor pictures with multiple machines | Gallery analysis pipeline exists. **Direct camera capture is not implemented** | Existing multi-machine original and stored proposals displayed; no live inference/camera-floor trial in this session | Not ready for acceptance |
| 8 | Remove notification testing | Visible Settings test/diagnostic controls removed; built | Full visible Settings control list inspected. Ordinary Notification settings remains | Pending |
| 9 | User settings plus documentation button | Help and documentation opens offline Help; built | Help opened; phone-local saves/report explanation checked | Pending |
| 10 | Explain/action desktop report folder | Desktop/web report copies plus clickable folder button; built | Folder button opened chooser confirmation; cancelled without changing destination. This is a shared folder receiving report copies, not a website | Pending |
| 11 | Reduce Settings line spacing | Content spacing 4dp; built | Native Settings inspected; minimum button touch areas remain | Pending visual review |
| 12 | Custom Recents icon | Modern resource-backed TaskDescription; API 26–27 bitmap fallback retained; built | Native MainActivity task used packaged icon resource and custom icon was visually seen in Recents; not inferred from launcher appearance | Pending |
| 13 | No letter before each catalogue item | Per-item letter tiles removed; alphabet section headings retained; built | Native alphabetical catalogue inspected | Pending |
| 14 | Cancel equipment returns to catalogue | Separate cancel/success callbacks; built | Actual Gym → catalogue → item → Cancel returned to catalogue; isolated Cancel and Save tests passed | Pending |
| 15 | Proposed photo names should not be unexplained links | Plain names plus explicit Show in photo; built | Existing native photo review inspected | Pending |
| 16 | Enlarge photo does not work | Opens separate full-screen viewer with zoom/reset, pinch/pan; original and deterministic overlays retained; built | Isolated full-screen/zoom/reset/return test passed; native existing-original check recorded separately | Pending |
| 17 | Confirmed equipment leaves review, stays in inventory | Review filters pending candidates only; built | Confirmed cards absent; synthetic confirmation retained gym equipment and photo association after local reload | Pending |
| 18 | Ignored equipment leaves review | Ignored candidates excluded; original/history retained; built | Synthetic Ignore removed the item and stayed removed after local reload; inventory unaffected | Pending |

## Changes and validation

- GymControls.kt now requires onAdd, retains the disabled menu item during an active draft, and shows the action needed to enable it. WorkflowApp passes the callback on the Gym tab.
- MainActivity uses TaskDescription.Builder with the packaged adaptive icon on API 33+, the resource constructor on API 28–32, and bitmap fallback on API 26–27. It reapplies task identity on resume. Android's documented resource API: <https://developer.android.com/reference/android/app/ActivityManager.TaskDescription.Builder>.
- Photo review no longer displays confirmed/ignored candidates. A completed review does not enable repeated analysis of already reviewed proposals. Equipment and source-photo associations are preserved.
- Enlarge opens a full-screen dialog instead of changing a size cap inside the same dialog. Fit scaling and highlight offsets account for letterboxing, and image/highlights transform together. Gesture implementation follows the Compose transformable approach: <https://developer.android.com/develop/ui/compose/touch-input/pointer-input/multi-touch>.
- App APK and Android-test APK assembled; lint passed with **0 errors, 27 warnings**. One new warning is the optional Modifier-parameter ordering convention in OriginalPhoto; it is not a build failure. Existing warnings were not broadly cleaned up.
- **15 isolated device tests passed**: GymChooserTest (2), EquipmentUiTest (6), AppNavigationTest (4), PhotoReviewUiTest (3). Photo tests use private cache fixtures and separate preferences, not live account/training storage.
- Live training-file SHA256 stayed unchanged across each in-place install and across the device-test run. No AI image-analysis requests or account changes were made.
- No storage-controller/domain implementation was changed. Phone-private AtomicFile remains the live training authority; shared report copies remain one-way and independent of input/saves.

Evidence: `artifacts/dropdown-recents-build.log`, `dropdown-recents-install.json`, `dropdown-feedback-device-tests.log/json`, `dropdown-feedback-device-ui.json`, `dropdown-feedback-remaining-ui.json`, `dropdown-photo-final-device-ui.json` and `feedback-*.png`. The earlier 12-test result applied to the initial dropdown/Recents build `3e96fc506be09d5a357572b94f47ceec55c11a75561b768c342bc9155acb2702`; the 15-test result applies to the current photo build above.

## Remaining work

Pete's visual/usability acceptance remains open. Direct camera capture and a real gym-floor trial remain feature work. Gallery import/report publication with additional actual media, overflow-keyboard cases, active-workout density/save responsiveness, audio/background/deep-idle rest behavior, release-only save-status visibility and subsequent real Finish-triggered reporting retain their earlier evidence limits. AI workout planning/conversation and typed cardio/duration logging remain incomplete. Earlier JVM/storage results are historical; they were not rerun or relabeled as this UI batch's tests.

## Later user correction: Recents app-list overlay

Pete supplied a screenshot showing the generic Android icon in the Recents app-list overlay. Item 12 is **reopened**, and the user explicitly requested no fix now. Earlier device evidence establishes the custom individual-card icon only; it does not establish this list icon. Retain both observations and defer diagnosis.
