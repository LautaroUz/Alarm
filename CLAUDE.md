# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

Android alarm clock (Kotlin, Jetpack Compose, Material 3) with wake-up missions that must be
solved to dismiss an alarm. The developer builds and runs it in Android Studio; there is no CI.
Pending work is tracked in `Pending things.md` (git-ignored, so only in the local checkout).
When code and this file disagree, the code wins. Then fix this file.

## Commands

```bash
./gradlew :app:compileDebugKotlin       # fastest compile check
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:testDebugUnitTest --tests 'com.example.alarm.ExampleUnitTest.addition_isCorrect'  # one test
./gradlew :app:lintDebug                # report: app/build/reports/lint-results-debug.html
./gradlew :app:installDebug             # needs a device or emulator
./gradlew :app:connectedDebugAndroidTest  # needs a device or emulator
```

Both test source sets hold only the template example test.

## Working agreements

- Keep `Pending things.md` current: mark items done, add new ones.
- Record test runs and their results in `Test log.md` (git-ignored).
- After implementing any feature, list improvements you noticed and features that might be
  useful, and let the developer decide. Do not implement them unasked.
- Ask before large or ambiguous choices. Make small conventional ones and mention them.
- Behavior-preserving refactors are welcome; say what moved.
- Be honest about verification. Sensor, keyboard and audio behavior needs a real device, so
  list those checks as manual QA.
- UI strings are English (the developer is Spanish-speaking).
- No new dependencies unless truly needed. `material-icons-extended` is already included.

## Architecture

Sources are under `app/src/main/java/com/example/alarm/`. There are no ViewModels, NavHost,
Fragments, XML layouts, Room or DataStore.

- `AlarmApp.kt` owns all app state and navigates with a `when`: ringing alarm → config screen →
  settings → main screen. `MainActivity` owns `AppSettings`, the theme, the alarm intent and
  lock-screen wake.
- Alarm mutations go through `AlarmApp`'s local helpers (`persistAndSync`, `addAlarm`,
  `deleteAlarms`, `removeCustomSound`, `clearCustomSounds`), which persist and keep the scheduler in sync. Do not
  write to storage or the scheduler from UI code.
- `AlarmScheduler` registers with `AlarmManager`; `AlarmReceiver` posts the full-screen
  notification, launches `MainActivity`, and re-schedules enabled alarms on boot.
- `Alarm.nextTriggerMillis()` (`scheduler/NextTrigger.kt`) is the only place that computes the
  next ring time. The scheduler and `NextAlarmBanner` share it.
- A pending snooze is saved by `AlarmScheduler` (`snoozes_json`). `schedule` and `cancel` clear it;
  boot goes through `restore`, which keeps it. `nextRingMillis` accounts for it.
- Ringing: `AlarmRingingFlow` shows the ringing screen, then `MissionScreen`. `AlarmPlayer`
  plays only on the ringing screen, not during the mission.
  Rotation is locked for the whole flow.
- Recreating the Activity drops the ringing screen and unsaved edits, so the manifest's
  `configChanges` handles rotation, screen size, theme and keyboard changes without recreating it.

### Preview and dismiss rules (these were bugs once)

- "Preview Alarm" rings a copy held by value (`previewAlarm`), since it may be unsaved or new.
  A real ringing alarm always wins over a preview.
- A preview must never touch the real schedule: no disabling, no snooze.
- Dismissing a real one-time alarm disables it; a repeating one is re-scheduled.

## Data and persistence

- `hour`/`minute` are always stored in 24h, whatever the display format.
- `activeDays` uses 0 = Sunday … 6 = Saturday (`Calendar.DAY_OF_WEEK - 1`). Empty means one-time.
- `id` doubles as the notification id and `PendingIntent` request code.
- `soundUri == null` is the system default sound; `""` is treated as silent. Use
  `DEFAULT_SOUND_NAME` instead of the literal.
- Alarms are JSON in `SharedPreferences` (`data/AlarmStorage.kt`). Saved data must stay backward
  compatible: read every new key with an `opt*` default. Unknown enum names fall back to the
  default (this is how the removed `BARCODE` mission loads as `NONE`).
- Removing a custom sound must reset every alarm using it (including the one being edited) to the
  default, and release the persistable URI permission. `forgetSounds` in `AlarmApp.kt` does this;
  do not add a removal path that bypasses it.

## Missions

- Every mission is wrapped in `MissionScaffold`, which blocks back. Never trap the user: `NONE`
  solves immediately, and Shake falls back to a button without an accelerometer.
- `MissionType.difficultyDescription()` (`MissionPickerDialog.kt`) repeats each mission's numbers
  as text. Update it when you change them.
- New mission: `MissionType` entry → `icon()`, `subtitle()`, `difficultyDescription()` →
  composable in `ui/components/missions/` → branch in `MissionScreen`.

## UI conventions

- Small composables that take plain values and callbacks. KDoc on non-obvious functions.
- `AlarmConfigScreen` edits a draft through `edit { copy(...) }`; `hasChanges` is derived, never set.
  The draft lives in `AlarmApp` (`EditingAlarm`) so it survives a preview or a ringing alarm.
- Settings-style screens reuse `ui/SettingsComponents.kt`.
- Dialogs: primary-color confirm (error color if destructive), `OutlinedButton` cancel,
  12–24dp corners.
- `NextAlarmBanner` scrolls with the list (a pinned header was rejected). The list keeps 96dp
  bottom padding so the FAB never covers a switch.
- Time wheel digits roll over (:09→:10, :59→:00 increments the hour).
- Compose has no `KeyboardType.VisiblePassword`; use `KeyboardType.Password`.
