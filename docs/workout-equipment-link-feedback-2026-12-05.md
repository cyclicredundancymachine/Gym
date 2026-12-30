> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

# Workout equipment-link feedback — 5 December 2026

Pete reports that Change units under Lat Pulldown (Cable) opens the dumbbell calf raise editor. The supplied workout screenshot already labels the lat pulldown's equipment as dumbbell calf raise. The editor shows that same equipment and disables units because it has entered workout values.

Current source: WorkflowApp's Change units callback sets editingId to item.equipmentId; the equipment editor looks up that exact ID and displays its primary exercise. Therefore the screenshot is consistent with an incorrect/shared equipment association, rather than evidence that the click handler selected an adjacent card. The exact phone state and origin of the link have not been inspected. ExercisePicker allows explicit associations after confirmation; AI planning can also add movement associations. Neither origin is established for this report.

Pending correction: provide a safe way to correct an active exercise's equipment association without renaming shared equipment, reinterpreting entered loads under different units, overwriting checked rows or rewriting completed history. Add regressions covering calf raise and lat pulldown as distinct equipment and unintended shared links. Make the scope of unit edits clear. Do not silently infer or migrate the user's intended machine from exercise names.

Medium read-only investigation completed. High is recommended before the persistence/association correction. No source fix, APK, phone access or production mutation occurred in this investigation. Next: Pete confirms High; implement and verify locally with isolated fixtures. Coordinate phone access and independently verify a fresh recoverable backup before any production repair or installation. New APK requires an explicit request.

## Implemented correction — source follow-up

The subsequent High implementation added Correct equipment on workout entries, including an atomic register-and-correct option and an explicit saved-routine checkbox. The units dialog identifies the selected exercise, linked equipment and other entries sharing that equipment. Checked rows cannot move; a different-unit target requires empty unchecked load fields. Other entries, original equipment, saved targets with their original units and finished history are preserved. Today-only corrections use separate membership identity to avoid duplicate routine IDs if Finish keeps additions. No automatic phone migration occurs. Five new core regressions passed, bringing the total to 188; app/native-test compilation and lint passed. These changes are not in delivered 0.7.7. The earlier awaiting-High checkpoint above is historical.

## 0.7.8 device checkpoint

The isolated shared calf/lat units-dialog and equipment/routine correction regression ran on the phone and passed. Production records were independently verified unchanged. Actual user equipment links remain under explicit user correction; they were not inferred or migrated. See [release 0.7.8](release-0.7.8.md).
