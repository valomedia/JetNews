# AGENTS.md – JetNews Repository Guide

## Scope

These instructions apply to the whole repository.

## Project overview

JetNews is an Android sample news reader built with Jetpack Compose.
The single Gradle module is `:app`, with package root `com.example.jetnews`.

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

## Dependency updates

`renovate.json` overrides the shared preset's five-open-PR limit with `prConcurrentLimit: 0`.
The shared two-PRs-per-hour limit still paces creation.
The concurrency cap previously held the detected AGP major update in Dependency Dashboard #32's Rate-Limited queue.
If an update is missing, check that queue before adding extraction rules or changing version constraints.

## Android and Kotlin conventions

The project uses Android Gradle Plugin `9.5.3`, Kotlin `2.2.21`, Java toolchain `17`, and Compose.
AGP 9.5 requires Gradle 9.6.0 or newer and uses built-in Kotlin.
Do not apply `org.jetbrains.kotlin.android` alongside it.
Keep the Compose and serialization compiler plugins aligned through the catalog's `kotlin` version.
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
The Gradle config attaches that directory to both `test` and `androidTest` Kotlin source sets.
Use `kotlin.directories`, not `java.srcDir`, for these Kotlin tests with AGP's built-in Kotlin.
When changing UI behavior, prefer adding or updating shared tests when the behavior can run in both Robolectric and instrumented modes.

Robolectric configuration lives in `app/src/test/resources/robolectric.properties`.

## Local configuration and secrets

`settings.gradle.kts` can use `COMPOSE_SNAPSHOT_ID` to add an AndroidX snapshot repository.
Release signing in `app/build.gradle.kts` reads local debug keystore defaults or environment variables.
Do not add secret values or private keystores to the repository.

## Assets and generated files

Screenshots under `screenshots/` and image/font resources under `app/src/main/res/` are checked-in assets.
Avoid replacing binary assets unless the task explicitly requires it.

Build outputs, Gradle caches, and IDE-local files should remain untracked.
