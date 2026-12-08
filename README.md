# Jetnews Sample

Jetnews is a sample news reading app, built with
[Jetpack Compose](https://developer.android.com/jetpack/compose). The goal of the sample is to
showcase the current UI capabilities of Compose.

## Build Instructions

First, install `gradlew` by running:

```shell
gradle :wrapper
```

With `gradlew` installed, you can build the project by running:

```shell
./gradlew build
```

Run Android lint locally with:

```shell
./gradlew :app:lintDebug --no-daemon --stacktrace
```

The gradle wrapper and the gradle version it uses will automatically be updated to the correct
version during each build, if outdated. However, if the version of gradle used during the last build
is too old to start the current build (for example because you haven't built the project for a
while), you might get an error about your gradle version being too old. In this case, just re-run
the first command to get the correct version.

## API documentation

Browse the generated [Kotlin API reference](docs/api/index.md).
It uses Dokka's experimental GitHub-flavored Markdown renderer.

Install the commit hook once per repository:

```shell
./scripts/install-git-hooks
```

The installer refuses conflicting hook configurations or executable non-sample hooks
in Git's default hook directory, so other validations are not silently disabled.
The hook requires Git, a POSIX shell, JDK 17,
and `ANDROID_HOME` or `ANDROID_SDK_ROOT` pointing to an Android SDK with platform 37.0.
It uses the pinned Gradle wrapper, bootstrapping launchers in a temporary project
with installed Gradle if necessary, without rewriting the repository's wrapper properties.
The first run downloads Gradle and documentation/build dependencies.

Every commit generates docs from an isolated copy of the **staged** sources and configuration,
and stages only `docs/api/`.
Missing or empty KDoc blocks the commit without changing the original index.
Unstaged source changes cannot satisfy the check.
The hook never overwrites working-tree files, including local edits to generated docs.
Consequently, newly generated docs may appear as unstaged differences after a commit;
run the generation command below to refresh the working copy.

```shell
./scripts/generate-api-docs        # Validate and update docs/api from the working tree
./gradlew :app:checkApiDocs        # Validate and check freshness without rewriting docs/api
./gradlew :api-docs:test           # Test KDoc enforcement and Markdown rendering; no SDK required
python3 scripts/test-docs-hook.py  # Test hook safety with disposable Git repositories
```

Document public and protected declarations in `app/src/main/java`,
including Compose previews, constructors, constructor properties, companion objects, and enum entries.
Use `@constructor` on class KDoc and `@property name` for constructor properties.
Nonempty inherited KDoc is accepted for overrides.
Private/internal declarations, tests, generated sources, inherited-only members,
and compiler-generated data-class methods are outside the required comment coverage.
The strict plugin validates Dokka's filtered model instead of parsing Kotlin with regular expressions.
Missing KDoc is always fatal;
Dokka's dependency-analysis warnings remain visible but do not fail generation.
No APK build or emulator is required, but Android resource processing supplies the real compile classpath.

Do not edit `docs/api/` by hand.
CI runs the same validation and compares the complete generated file set,
so bypassing local hooks cannot silently leave stale documentation.

## Sample Contents

<img src="screenshots/screenshots.png" alt="Screenshot">

This sample contains three screens: a list of articles, a detail page for articles, and a page to
subscribe to topics of interest. The navigation from the the list of articles to the interests
screen uses a navigation drawer.

### App Scaffolding

Package [`com.example.jetnews.ui`][1]

[`JetnewsApp.kt`][2] arranges the different screens in the `NavDrawerLayout`. 

[`JetnewsNavGraph.kt`][3] configures the navigation routes and actions in the app. 

[1]: app/src/main/java/com/example/jetnews/ui
[2]: app/src/main/java/com/example/jetnews/ui/JetnewsApp.kt
[3]: app/src/main/java/com/example/jetnews/ui/JetnewsNavGraph.kt

### Main Article List

Package [`com.example.jetnews.ui.home`][4]

This screen shows how to create different custom Composable functions and combine them in a list
that scrolls vertically and horizontally.

See how to:

* Use `Row`s and `Column`s to arrange the contents of the UI
* Add a top app bar that elevates as the user scrolls
* Use Material's `Typography` and `ColorScheme` to style the text
* Use tonal elevation to make the `Card`s stand out from the background

[4]: app/src/main/java/com/example/jetnews/ui/home

### Article Detail

Package [`com.example.jetnews.ui.article`][5]

This screen dives into the Text API, showing how to use different fonts than the ones defined in
[`Typography`][6]. It also adds a bottom app bar, with custom actions.

[5]: app/src/main/java/com/example/jetnews/ui/article
[6]: app/src/main/java/com/example/jetnews/ui/theme/Type.kt

### Interests Screen

Package [`com.example.jetnews.ui.interests`][7]

This screens shows how to use Tabs and switch content depending on the selected tab. It
also includes a custom checkbox button, [SelectTopicButton][8]
that uses a `Toggleable` composable function to provide
the on/off behaviour and semantics, while drawing a custom UI. The UI of the button is partly
drawn with low-level primitives and partly overlaying images. See also how to visualize
on and off, light and dark version in the Android Studio Preview.

[7]: app/src/main/java/com/example/jetnews/ui/interests
[8]: app/src/main/java/com/example/jetnews/ui/interests/SelectTopicButton.kt

### AppWidget Powered by Glance

Package [`com.example.jetnews.glance`][9]

This package shows how to use Glance and write compose style code for AppWidgets.

See how to:
* Use `Row`, `Column`, `LazyColumn` to arrange the contents of the UI
* Use a repository from your existing app to load data for the widget and perform updates
* Configure `android:updatePeriodMillis` to periodically refresh the widget
* Use `androidx.glance:glance-material3` library to create a custom color scheme with `GlanceTheme`
and use dynamic colors when supported
* Tint `Image`s to match the color scheme
* Launch an activity on click using `actionStartActivity`

[9]: app/src/main/java/com/example/jetnews/glance

### Data

The data in the sample is static, held in the `com.example.jetnews.data` package.

### Instrumented and Robolectric Tests

UI tests can be run on device/emulators or on JVM with Robolectric.

* To run Instrumented tests use the "Instrumented tests" run configuration or run the `./gradlew connectedCheck` command.
* To run tests with Robolectric use the "Robolectric tests" run configuration or run the `./gradlew testDebug` command.
