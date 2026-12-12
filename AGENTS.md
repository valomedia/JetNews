# AGENTS.md – JetNews Repository Guide

## Scope

These instructions apply to the whole repository.

## Project overview

JetNews is an Android sample news reader built with Jetpack Compose.
The Android module is `:app`, with package root `com.example.jetnews`.
The JVM-only `:api-docs` module in `tools/api-docs` contains the strict Dokka plugin.

Key entry points:

- `app/src/main/java/com/example/jetnews/ui/MainActivity.kt` starts the Compose UI.
- `app/src/main/java/com/example/jetnews/ui/JetnewsApp.kt` wires the app scaffold and navigation drawer.
- `app/src/main/java/com/example/jetnews/ui/JetnewsNavGraph.kt` defines navigation routes.
- `app/src/main/java/com/example/jetnews/data` contains static and HTTP-backed data repositories.
- `app/src/main/java/com/example/jetnews/glance` contains the Glance app widget.

## Build and verification

Run commands from the repository root.

Only `gradle/wrapper/gradle-wrapper.properties` is checked in.
The wrapper jar and the `gradlew` scripts are untracked, so an opaque binary never enters the repository.
If `gradlew` is missing, create it with any locally installed Gradle:

```shell
gradle :wrapper
```

Keep the task name qualified.
`gradle.properties` enables configure-on-demand, so a bare `gradle wrapper` makes Gradle configure every project while searching for a matching task, which applies the Android Gradle Plugin and fails on any Gradle outside AGP's supported range.

Then use the wrapper for project commands:

```shell
./gradlew build
./gradlew :app:testDebugUnitTest
./gradlew connectedCheck
```

`./gradlew :app:testDebugUnitTest` runs the Robolectric tests.
`./gradlew connectedCheck` requires an Android device or emulator.
The checked-in Android Studio run configurations mirror these test modes.

`gradle/wrapper/gradle-wrapper.properties` is the single source of truth for the Gradle version.
The root `wrapper` task reads the version from that file rather than hard-coding one, so regenerating the wrapper with an older or newer local Gradle re-pins nothing.
Renovate keeps the file current through its `gradle-wrapper` manager, so change the Gradle version by editing `distributionUrl` there — do not reintroduce a `gradleVersion` literal in `build.gradle.kts`.
`app:preBuild` depends on `:wrapper`, so builds regenerate the untracked wrapper files as needed.
Regenerating with a Gradle newer than the pin can add default keys such as `retries` to the properties file; that is harmless, and the pinned `distributionUrl` is left alone.
Do not commit the wrapper jar or the `gradlew` scripts; `.gitignore` excludes them deliberately.

## Android and Kotlin conventions

The project uses Android Gradle Plugin `8.13.2`, Kotlin `2.2.21`, Java toolchain `17`, and Compose.
SDK 37 is explicitly selected with `compileSdkMinor = 0` because it is published as `android-37.0`.
`gradle.properties` sets `kotlin.code.style=official`.
Follow the existing Kotlin formatting and Compose patterns in nearby files.

Keep package structure consistent:

- `ui/home`, `ui/article`, and `ui/interests` hold screen-specific Compose code.
- `ui/components`, `ui/theme`, `ui/modifiers`, and `ui/utils` hold shared UI helpers.
- `model` holds app models.
- `data` holds repositories and fake/static data.
- `glance` holds app-widget-specific code.

Most source files carry the existing Apache 2.0 copyright header.
Preserve headers when editing existing files and match the surrounding style for new source files.

## Tests

Shared UI tests live in `app/src/sharedTest/java`.
The Gradle config attaches that directory to both `test` and `androidTest` source sets.
When changing UI behavior, prefer adding or updating shared tests when the behavior can run in both Robolectric and instrumented modes.

Robolectric configuration lives in `app/src/test/resources/robolectric.properties`.

## Local configuration and secrets

`settings.gradle.kts` can use `COMPOSE_SNAPSHOT_ID` to add an AndroidX snapshot repository.
Release signing in `app/build.gradle.kts` reads local debug keystore defaults or environment variables.
Do not add secret values or private keystores to the repository.

## API documentation

- Gradle automatically sets `core.hooksPath` to `.githooks` in Git checkouts.
  This replaces any previous repository hook-path configuration.
- Export `ANDROID_HOME` or `ANDROID_SDK_ROOT` for commits.
  The hook does not copy untracked `local.properties` into its staged snapshot.
- Run `./gradlew :app:apiDocs -x :wrapper` to validate KDoc and regenerate `docs/api/`.
  The hook uses this task directly and requires the wrapper launchers from `gradle :wrapper`.
  Excluding `:wrapper` avoids rewriting wrapper properties during generation.
- Run `./gradlew :app:checkApiDocs -x :wrapper` for a non-mutating freshness check
  and `./gradlew :api-docs:jar` to compile the plugin (no SDK required).
- `docs/api/` is generated and committed; never hand-edit it.
  The pre-commit hook generates from staged inputs,
  replaces `docs/api/` in the working tree, and stages the result.
  Local edits to generated docs are overwritten on successful generation.
  Keep LF attributes on hooks and generated docs:
  CRLF breaks executable shebangs and byte-for-byte freshness checks.
- Public/protected production declarations need nonempty KDoc,
  including enum classes, constructor properties (`@property`), and constructors (`@constructor`).
  Inherited KDoc is accepted;
  enum entries, private/internal API, and synthetic members do not require comments.
- Dokka CLI and GFM are pinned together in the version catalog.
  The plugin in `tools/api-docs` covers gaps in Dokka's built-in undocumented checker.
  It uses Dokka's public source model rather than internal synthetic-member detection.
  Verify generation and KDoc enforcement when upgrading its preview plugin API.

## Assets and generated files

Screenshots under `screenshots/` and image/font resources under `app/src/main/res/` are checked-in assets.
Avoid replacing binary assets unless the task explicitly requires it.

Build outputs, Gradle caches, and IDE-local files should remain untracked.
