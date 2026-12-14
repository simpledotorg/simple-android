# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) and other AI agents when working with code in this repository. Keep it short: it is loaded into every session. Put long, task-specific guides in `doc/` and repeatable workflows in `.claude/skills/`.

Simple is an Android app (Kotlin) used by healthcare workers to record blood pressure/blood sugar measurements, prescriptions and patient demographics. It is offline-first and syncs with [simple-server](https://github.com/simpledotorg/simple-server) (separate repo). Requires JDK 17.

## Commands

The default variant for development is `qaDebug`.

```sh
./gradlew assembleQaDebug                      # build the app
./gradlew lint                                 # lint (as CI runs it); lintQaDebug for just the app variant
./gradlew test -x :app:test                    # unit tests for non-app modules
./gradlew testQaDebugUnitTest                  # app unit tests (JVM)
./gradlew testQaDebugUnitTest --tests "org.simple.clinic.editpatient.EditPatientUpdateTest"   # single test class
./gradlew testQaDebugUnitTest --tests "*EditPatientUpdateTest.some test name*"                # single test method
./gradlew assembleAndroidTest                  # compile androidTest (Android Studio's "Make" may skip it)
./gradlew connectedQaDebugAndroidTest          # instrumented tests; need an emulator and a reachable server
```

- Instrumented tests in CI run against a local Simple server in Docker, built with `-PmanifestEndpoint=http://10.0.2.2:3000/api/`.
- `preBuild` installs `quality/pre-push` as a git hook (runs `lintQaDebug assembleQaDebugUnitTest assembleQaDebugAndroidTest`).
- Code style: IntelliJ scheme in `quality/code-style.xml` (2-space indent); no auto-formatter.
- Maestro UI flows live in `maestroUiFlows/` (see `doc/ui-testing-with-maestro.md`).

## Working rules

- Run the tests for the code you changed (at least the matching `*Test` classes) before saying a change is done, and report failures as they are.
- Keep changes scoped to the task. Don't reformat or refactor unrelated code.
- Don't change the QA API endpoint in `gradle.properties` or any secrets/signing config.
- Existing Room schema files in `app/schemas/org.simple.clinic.AppDatabase/` must never be modified — only new versions added.
- User-facing text goes in `app/src/main/res/values/strings.xml`. Don't write or machine-translate text into `values-*/strings.xml`; translations come from translators. Removing a string should remove it from every `values-*` file too.
- New screens are built in Jetpack Compose. When migrating an XML screen, follow `doc/compose-migration.md` (or the `migrate-screen-to-compose` skill).

## PR / CI requirements

- Every PR must update `CHANGELOG.md` (under "Next Release": `Internal`, `Changes`, `Fixes`, etc.) — CI fails otherwise.
- The PR body, title or branch name must contain a Jira key such as `SIMPLE-123` (checked by `.github/scripts/story_link_check.sh`). Name branches after the ticket, e.g. `SIMPLE-123-short-description`.
- Trunk-based development: short-lived branches merged to `master`; unfinished work goes behind feature flags.

## Build variants

Flavor dimension `track`: `qa`, `staging`, `sandbox`, `security`, `production` (each has its own source set under `app/src/<flavor>`), with `debug`/`release` build types. See `doc/adding-changing-build-variant.md`.

## Architecture

### Screens: Mobius (ADR `doc/arch/008-screen-architecture-v3.md`, guide `doc/mobius/implementing-a-new-screen.md`)

Every screen is a Spotify Mobius loop split into files named after the feature, e.g. for `editpatient/`:

- `XModel` — immutable, `Parcelable` UI state (saved/restored explicitly).
- `XEvent` / `XEffect` — sealed classes. Effects that only touch the UI are `XViewEffect` and are handled by `XViewEffectHandler`.
- `XInit` — initial effects on start/restore.
- `XUpdate` — pure function `(model, event) -> Next<model, effect>`; all business logic lives here.
- `XEffectHandler` — Rx-based side effects (repositories, schedulers); assisted-injected via Dagger with a `Factory`.
- `XUiRenderer`/`XViewRenderer` — maps model to `XUi` interface calls.
- `XScreen` — the view layer, extending `navigation.v2.fragments.BaseScreen`.

Tests mirror this split: `XUpdateTest` uses `UpdateSpec`, `XInitTest` uses `InitSpec`, plus effect handler and renderer tests. Keep RxJava confined to effect handlers and event sources.

Gotcha: Mobius catches exceptions thrown inside `update` and only logs them through SLF4J, which has no binding in this app — so a crash in `XUpdate` (e.g. a `!!` on a model field that isn't loaded yet) silently drops the event instead of crashing. Effects run concurrently on different schedulers, so never assume one init effect's result arrives before another's; guard model fields that are loaded asynchronously.

### Navigation (ADR `doc/arch/011-screen-navigation-v2.md`)

Single-activity app with Fragment-based screens managed by a custom `Router` (`org.simple.clinic.navigation.v2`). Screens are identified by `ScreenKey` (parcelable), navigation goes through `router.push(...)`/`pop()`/`replaceHistory(...)`, and results are passed back via `ScreenResultBus`/`ScreenResult`. Bottom sheets and dialogs are also screen keys. Implement `HandlesBack` for custom back handling.

### UI

- XML layouts with ViewBinding are being migrated to Jetpack Compose on one branch, one commit per screen — see `doc/compose-migration.md`.
- Shared Compose theme (`SimpleTheme`) and components live in the `common-ui` module.
- The app is edge-to-edge: every screen handles status bar and navigation bar insets itself.

### Dependency injection

Dagger 2 (with KSP). Screens get their component via `context.injector<Injector>()` (`org.simple.clinic.di`). Use the qualifiers described in `doc/arch/010-dagger-qualifier-migration.md`.

### Data layer and sync

- Room database (`AppDatabase.kt`), encrypted with SQLCipher. Schemas are exported to `app/schemas` and also packaged as assets for migration tests. To change the schema: bump the version, add a `Migration_XX` class, register it in `RoomMigrationsModule`, and add a migration android test — see `doc/recipes/migrating-database-versions.md`.
- The app is the single source of truth (ADR 004); tables reference each other by UUID without SQL foreign keys (ADR 003). Enums use forward-compatible wrappers so unknown server values don't crash (ADR 006).
- Sync is WorkManager-driven (`sync/SyncWorker`, `SyncScheduler`, `DataSync`). Each synced entity has a `ModelSync` that pushes local records with `SyncStatus.PENDING` and pulls with a stored `processToken`. Adding a new resource: `doc/recipes/adding-sync-resource.md`.
- JSON via Moshi (codegen). Generated Room DAO classes are post-processed (`TransformGeneratedRoomDaoTask`) for SQL performance profiling (ADRs 012/013); keep their names intact (R8 rules).

### Feature flags and remote config

Features are entries in the `Feature` enum (`org.simple.clinic.feature`) with a default value and an optional Firebase remote config key; check with injected `Features.isEnabled(...)`. In tests, construct `Features(remoteConfigService, overrides = mapOf(Feature.X to true))` (the `Features.overrides[...]` snippet in `doc/recipes/feature-flags.md` is outdated).

### Tests

- `app/src/testFixtures` — shared fixtures, notably `TestData` for building model objects in tests.

## Further reading

`doc/QUIRKS.md` (dev server uses OTP `000000`, dev users auto-approved, WorkManager debugging), `doc/arch/` (ADRs), `doc/recipes/`, `doc/RELEASING.md`, `doc/compose-migration.md`.
