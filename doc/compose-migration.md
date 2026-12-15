# Migrating XML screens to Jetpack Compose

Epic: SIMPLE-504. Setup story: SIMPLE-505.

This guide is for people and AI agents migrating a screen from XML layouts + ViewBinding to Jetpack Compose. Follow it so that every migrated screen is built the same way.

## Principles

- **Only the view layer changes.** `XModel`, `XEvent`, `XEffect`, `XInit`, `XUpdate`, `XEffectHandler` and their tests stay as they are. If a migration seems to need a change there, make it in its own commit first.
- **The screen looks and behaves the same, with no redesign.** Spacing, colours, text, strings and keyboard behaviour should match the XML version. Visual changes are separate work.
- **One migration branch, one commit per screen.** The whole migration is done on a single branch and merged as one PR. Each screen (or shared component) is its own commit, so it can be reviewed commit by commit and reverted on its own. Don't mix two screens in one commit.
- **Reuse before you create.** Use `SimpleTheme` and the components in `common-ui` (`components/`) and existing string, dimension and drawable resources. If a component is needed by more than one screen, add it to `common-ui` in its own commit first.
- **Delete the XML.** A migration is done when the old layout, its binding usages and any custom view used only by that screen are removed.

## Reference screens

| Pattern | Example |
| --- | --- |
| `BaseScreen` hosting a single `ComposeView` (the standard pattern, see below) | `home/overdue/OverdueScreen.kt`, composables in `home/overdue/compose/` |
| Settings screen with Compose UI tests | `settings/SettingsScreen.kt`, `settings/SettingsUI.kt`, `androidTest/.../settings/SettingsScreenTest.kt` |
| A part of a screen migrated on its own | `summary/` cards (`AssignedFacilityView`, `NextAppointmentCardView`, …) |

`medicalhistory/newentry/NewMedicalHistoryScreen.kt` uses a different setup: a plain `Fragment` with its own `ViewModel` that observes the model directly. Don't copy that pattern for new migrations.

## How the work is organised

- **Branch:** `SIMPLE-504-compose-migration` (from `master`). Rebase it on `master` regularly so it doesn't drift.
- **Order of commits:** shared setup first (theme, `common-ui` components, new dependencies such as `paging-compose`), then screens from simplest to most complex, with Paging and camera screens last.
- **Commit message:** `Migrate XScreen to Jetpack Compose`, or `Add X component to common-ui`. Put anything that differs from the XML version in the commit body.
- **Each commit builds and passes tests on its own** (`testQaDebugUnitTest`, `assembleAndroidTest`, `lintQaDebug`), so the branch can be bisected and any screen reverted.
- **`CHANGELOG.md`:** one entry for the whole migration under "Next Release" → `Internal`, not one per screen.

## 1. Hosting Compose in a screen

Keep the screen as a `BaseScreen` so navigation (`Router`, screen keys, results), the Mobius loop, model saving and view effects keep working unchanged.

1. Replace the screen's layout with a single `ComposeView` (see `res/layout/screen_overdue.xml`):

   ```xml
   <androidx.compose.ui.platform.ComposeView xmlns:android="http://schemas.android.com/apk/res/android"
     android:id="@+id/composeView"
     android:layout_width="match_parent"
     android:layout_height="match_parent" />
   ```

2. In `onViewCreated`, set the content:

   ```kotlin
   composeView.apply {
     setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
     setContent {
       SimpleTheme {
         XScreenView(
             title = title,
             onSaveClick = { composeUiEvents.onNext(SaveClicked) },
         )
       }
     }
   }
   ```

3. **State:** keep `XUi` and `XUiRenderer` (and the renderer tests). Implement each `XUi` method by updating Compose state held in the screen:

   ```kotlin
   private var title by mutableStateOf("")

   override fun showTitle(title: String) {
     this.title = title
   }
   ```

4. **Events:** replace the RxBinding streams (`clicks()`, `textChanges()`, …) with a `PublishSubject<XEvent>` that composable callbacks push into, and merge it in `events()`. Keep any operators the old stream had (debounce, `distinctUntilChanged`, analytics).

5. **View effects** (`XViewEffectHandler` → `XUiActions`) stay as they are. Navigation still goes through `router`.

## 2. Writing the composables

- Put them in a `compose` package next to the screen, e.g. `home/overdue/compose/XScreenView.kt`.
- Keep composables stateless: pass plain values in and callbacks (`onXClick: () -> Unit`) out. They shouldn't know about Mobius, Rx, Dagger or the `Router`.
- Use `stringResource(R.string.…)` with the existing string ids. Don't add new copies of existing strings, because translations already exist for them.
- Use `SimpleTheme.colors` and `SimpleTheme.typography`. The theme is currently Material 2 (`androidx.compose.material`). Don't add `material3` in screen code until the Material 3 decision below is made.
- Add `@Preview` functions wrapped in `SimpleTheme`, including one with long text (Bangla strings are often longer than English).
- Add a `Modifier.testTag(...)` to elements that tests need to find.
- Accessibility: keep the content descriptions the XML had and touch targets of at least 48dp.

## 3. Status bar and navigation bar insets

The app draws edge-to-edge, so every screen pads itself away from the system bars.

- XML screens do this with the helpers in `util/WindowInsetsExt.kt` (`applyStatusBarPadding()`, `applyInsetsBottomPadding()`, `applyInsetsBottomMargin()`, …). Before migrating, note which views in the screen call them.
- In Compose, apply the same insets to the same elements:
  - the top app bar or top container: `Modifier.statusBarsPadding()`
  - the bottom-most content, such as a bottom button bar: `Modifier.navigationBarsPadding()` (see `OverdueScreenBottomActionView.kt`)
- Apply each inset once. Don't also call the XML helpers on the `ComposeView`.
- Activities use `windowSoftInputMode="adjustResize"`. On screens with text input, check on a small device that the focused field and primary button stay visible with the keyboard open.

## 4. Lists, custom views and other special cases

- **RecyclerView + adapter (`widgets/ItemAdapter` and its `Item` classes):** replace with `LazyColumn`, using stable `key`s. Remove the adapter and item layouts.
- **Paging (`PagingItemAdapter`, e.g. Instant Search):** needs `androidx.paging:paging-compose`, which isn't a dependency yet. Leave these screens until it has been added.
- **Custom views used by several screens:** migrate them to `common-ui` composables first. As a temporary bridge only, wrap them in `AndroidView`.
- **Camera / QR scanning, `ScanSimpleIdScreen`:** keep the camera `PreviewView` in an `AndroidView`. Migrate it last.
- **Bottom sheets and dialogs:** keep their screen keys and base classes. Only replace the content view.

## 5. Baseline screenshots (before changing anything)

Capture the current XML screen so the result can be compared:

- devices: a small phone (360×640 dp, e.g. 720×1280 @ 320 dpi) and a regular phone
- languages: English and Bangla (`bn-BD`)
- states: empty, loading, with data, error and keyboard open, where these apply

Take the same screenshots after the migration.

Upload both sets to the migration's [shared Google Drive folder](https://drive.google.com/drive/folders/1MacEkhlI68VOQrqy1OB2Uy9iwIIfVUlI) so they can all be reviewed in one place. Use one folder per screen and name each file `<before|after>_<device>_<language>_<state>.png`, for example:

```
InstantSearchScreen/
  before_small_en_with-data.png
  after_small_en_with-data.png
  before_regular_bn_keyboard-open.png
  after_regular_bn_keyboard-open.png
```

An agent with a Google Drive connector can upload them itself. Otherwise it saves them locally with these names and asks a person to upload them.

## 6. Tests

- Existing `XUpdateTest`, `XInitTest`, `XEffectHandlerTest` and `XUiRendererTest` must pass without changes.
- Delete tests that only cover the deleted XML views.
- Add a Compose UI test in `androidTest` for the main interactions (see `SettingsScreenTest`). Compile it with `./gradlew assembleAndroidTest`.

## 7. Checklist for each screen commit

- [ ] Only the view layer changed; Mobius logic and its tests are untouched
- [ ] Screen hosted as `BaseScreen` + single `ComposeView`
- [ ] Uses `SimpleTheme`, `common-ui` components and existing strings/dimens
- [ ] Insets applied once, matching the XML version
- [ ] Before/after screenshots in Drive: small + regular device, English + Bangla
- [ ] Keyboard behaviour checked on a small device (if the screen has input)
- [ ] Old layout, binding code and now-unused custom views/resources deleted
- [ ] `./gradlew testQaDebugUnitTest`, `assembleAndroidTest` and `lintQaDebug` pass
- [ ] The commit builds and passes tests on its own, and touches only this screen

Before opening the migration PR, also check that `CHANGELOG.md` has the migration entry, and link the Drive folder in the PR description.

## Open decisions (SIMPLE-505)

Update this section as decisions are made.

- **Material 3:** whether to move `SimpleTheme` to Material 3 (keeping the current look) before the bulk of the migration.
- **Screenshot testing tool** (e.g. Roborazzi or Paparazzi): until one is chosen, screenshots are taken by hand (step 5).
- **`paging-compose`:** add the dependency before migrating Paging screens.
- **Accompanist theme adapter:** it is deprecated; remove it once nothing depends on it.
