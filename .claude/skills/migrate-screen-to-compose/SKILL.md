---
name: migrate-screen-to-compose
description: Migrate one XML/ViewBinding screen, bottom sheet, dialog or custom view in the Simple Android app to Jetpack Compose, following doc/compose-migration.md. Use when asked to migrate, convert or rewrite a screen or view "to Compose", or to plan which screens to migrate next.
---

# Migrate a screen to Compose

The rules live in `doc/compose-migration.md`. Read it in full before starting; this skill is the order of work.

## 1. Scope it

- Identify the target and list its files: `XScreen`, `XUi`, `XUiRenderer`, `XUiActions`, the layout XML (and any `include`d layouts), the item layouts and adapters, and the custom views it uses.
- Check whether those layouts and custom views are used anywhere else (`grep` the layout name, the binding class and the view class). Shared ones are either migrated to `common-ui` first, in a separate PR, or kept and wrapped temporarily.
- Stop and tell the user if the screen uses Paging (`PagingItemAdapter`) or the camera. These have open prerequisites in the guide.
- Note which views call the inset helpers from `util/WindowInsetsExt.kt`.

## 2. Baseline

- Run the screen's existing tests and confirm they pass before changing anything:
  `./gradlew testQaDebugUnitTest --tests "org.simple.clinic.<feature>.*"`
- Ask the user for baseline screenshots (small + regular device, English + Bangla), or take them yourself if an emulator is available (`adb exec-out screencap -p`).

## 3. Implement

Follow the guide's sections 1–4. In short:

- the layout becomes a single `ComposeView`
- composables live in `<feature>/compose/`, are stateless and wrapped in `SimpleTheme`
- each `XUi` method updates `mutableStateOf` state in the screen
- composable callbacks push events into a `PublishSubject` merged into `events()`
- insets are applied once with Compose modifiers
- existing strings and dimensions are reused, and `@Preview`s are added

Don't change `XModel`, `XEvent`, `XEffect`, `XInit`, `XUpdate` or `XEffectHandler`. If you find that you need to, stop and explain why.

## 4. Clean up

Delete the old layout(s), adapters, item layouts and custom views that are no longer referenced, plus their now-unused resources. Run `./gradlew lintQaDebug` to catch unused resources.

## 5. Verify

```sh
./gradlew testQaDebugUnitTest --tests "org.simple.clinic.<feature>.*"
./gradlew assembleQaDebug assembleAndroidTest
./gradlew lintQaDebug
```

Add a Compose UI test in `app/src/androidTest` for the main interactions (see `SettingsScreenTest`).

## 6. Hand off

- Add a `CHANGELOG.md` entry under "Next Release" → `Internal`, e.g. "Migrate `XScreen` to Jetpack Compose".
- Report back with:
  - the files changed and deleted
  - the test results
  - anything that differs from the XML version
  - which PR-checklist items (guide section 7) still need a person, such as screenshots or a device check
