# Manual release visual checks

Run these checks before release, in addition to the ordinary functional tests.
They are deliberately **not part of CI**.
The release sources and accessibility dependency are absent from ordinary test APKs,
including those built by `connectedCheck`.
Only `-PreleaseTests=true` includes `app/src/releaseTest/java`.
The suite also requires explicit runtime arguments before launching an activity.

## Run the matrix

Requirements:

- JDK 17 and the Android SDK needed by the normal build.
- `adb` on `PATH` and one booted, unlocked, **disposable** Android emulator running API 34 or newer.
  Compose accessibility inspection requires API 34+.
- Stock English locale, wallpaper, navigation mode and accessibility settings.
  Leave bold text, color correction/inversion, high-contrast text and other accessibility overrides off.
  Do not interact with the emulator during the run.

```shell
adb devices
bash tools/release-tests.sh --disposable-emulator emulator-5554
```

Use the serial printed by `adb devices`.
The script only installs and instruments on that explicit emulator;
other attached devices are not used.
It clears **Jetnews's app data** before each matrix cell.
Use a fresh emulator rather than one containing data you want to keep.

| Orientation | Appearance | Full-device screenshot size | Density | Font scale |
| --- | --- | --- | --- | --- |
| Portrait | Light | 720 × 1280 px | 320 dpi | 1.0 |
| Portrait | Dark | 720 × 1280 px | 320 dpi | 1.0 |
| Landscape | Light | 1280 × 720 px | 320 dpi | 1.0 |
| Landscape | Dark | 1280 × 720 px | 320 dpi | 1.0 |

The nominal portrait size is 360 × 640 dp, before system insets.
The test verifies resolution, density, orientation, appearance, language and font scale;
a different configuration fails rather than silently producing irrelevant evidence.
The runner restores size/density overrides, font scale, rotation and appearance on exit,
including failure or interruption.
App data and installed test APKs are not restored.
If the emulator disconnects during cleanup, reset it before reuse.

This is a release-acceptance suite against the **debug instrumentation target**,
not a test of a signed/minified shipping APK.
It uses the real activity, navigation, layout and default theme.
The existing fake repositories supply deterministic content.
A test-only Coil interceptor disables remote image requests,
so the production per-post drawable error images render instead of random network images.
Android's default wallpaper-derived colors remain enabled where supported;
the actual rendered colors are audited in both appearances.
Retain the stock wallpaper and device fingerprint with the evidence.

## Coverage and assertions

Clicks, scrolling and toggles establish visual specimens only.
The suite does not reassert navigation callbacks, repository results, retry behavior or persistence.
It captures overlapping viewports through:

- Every home-feed section, including all horizontal carousel positions and their lower content.
- Selected/unselected bookmarks on every simple feed card, rendered on the actual feed background.
- The drawer with each destination selected, and the history feedback dialog.
- All six bundled articles, including long titles, metadata, code, styled spans and bullets.
- Article action controls, both bookmark appearances, and the unavailable-action dialog.
- All three interest tabs and all rows, including selected/unselected topic controls.
- Loading, empty, error, populated refreshing and populated error home states.

Automated layout checks reject unintended text overflow and horizontal clipping,
and check required dialog/drawer/tab labels and action controls for clipping and overlap.
Designed card title/author ellipses and content partially outside a scroll viewport are permitted.
Scroll traversal is bounded and fails if it cannot reach the end.

Contrast screening uses Android's Accessibility Test Framework
with enhanced color sampling against the saved full-device screenshot,
not only theme color constants.
It applies WCAG AA text requirements
(4.5:1 for normal text, 3:1 for qualifying large text)
and 3:1 for meaningful image/icon contrast.
Contrast errors, unresolved warnings and terminal unmeasurable results fail the scene.
Compose omits text-size metadata from accessibility nodes,
so ATF reports screenshot ratios between 3:1 and 4.5:1 as borderline warnings.
Only that specific warning can be resolved using the matching unmerged `TextLayoutResult`:
text and screen bounds must uniquely match, every effective span must qualify as large,
and every reported ratio must reach 3:1.
The size/weight thresholds follow Android ATF at the enforced default font scale:
18 sp regular or 14 sp bold (weight 700 or greater).
Smaller spans, ambiguous/merged bounds, relative sizing and unsupported text transformations
remain unresolved rather than receiving a blanket exemption.
Reports retain the original warning and its Compose-based disposition.
Reports retain intermediate metadata diagnostics that lead to screenshot evaluation;
these are not failures when the screenshot evaluation succeeds.
Invisible, disabled, empty and nonapplicable elements are excluded by the framework.
An inactive window behind a modal dialog is not audited as foreground content.
Merging Compose buttons can also hide their icon's image class from ATF.
Every checkpoint separately samples described action icons from their unmerged icon bounds,
including Share, Text settings, Add to favorites, navigation, Search and More actions.
Representative checkpoints require these icons to have actual measurements,
not merely a nonempty accessibility report.
Inactive windows, disabled/hidden controls and partially scrolled-off icons are excluded;
overlapping viewport sweeps revisit the latter when fully visible.
Drawer checkpoints restrict these probes to the foreground drawer pane.
Drawer icons that duplicate their visible destination labels are decorative for contrast purposes.
Bookmark and topic-selection icons have no separate image semantics;
explicit screenshot crops also check their selected/unselected glyph contrast at 3:1.
These monochrome probes compare repeated solid 2 × 2 pixel glyph interiors
against the uniform crop perimeter, not antialiased edge shades.
Missing or ambiguous foregrounds and nonuniform backgrounds fail as unmeasurable.
Reports include sampled colors, interior support and the unrounded contrast ratio.
Those probes follow the production 24 dp bookmark icon
and the 20 dp glyph inside the right-aligned 36 dp topic indicator.
Feed bookmarks have their toggle semantics cleared, so their crops are anchored to the card row:
6 dp horizontal/2 dp vertical padding around a top-aligned 48 dp button footprint.
Dedicated feed specimens set favorites directly to capture both states without testing persistence.
Update the probes if those component layouts change.

Calibration scenarios check readable black-on-white text,
then verify rejection of intentionally low-contrast, clipped and missing text.
Paired #898989-on-white specimens (about 3.50:1) reject normal 16 sp text
while accepting 32 sp headings and qualifying bold text.
They also cover size/weight boundaries, a smaller span within a heading,
duplicate labels at different screen bounds, and large text below 3:1.
The real production Share button is calibrated with passing and failing colors,
so this exercises its merging `IconButton`, not a standalone image.
Both states of the real bookmark and topic controls are independently checked
with passing near-threshold colors (black on #636363, about 3.50:1)
and failing colors (#CCCCCC on white, about 1.61:1).
Sampler calibration also rejects empty, stray-pixel, multicolor and nonuniform crops.
The checks verify that accumulated failures retain their causes and stack traces in the evidence.
The `calibration-expected-*` reports deliberately contain failures;
the calibration test passes only when those defects are detected.

## Review and sign-off

The script prints an evidence directory under `build/release-tests/<UTC timestamp>/`.
Each of the four cells contains:

- `instrumentation.txt`, including JUnit results and setup failures.
- `test-screenshots/release-*.png`, named by configuration and checkpoint.
- Matching `.txt` files with contrast diagnostics and layout failures.

Check failures accumulate within a scene so later screenshots remain available.
Checkpoint reports include their original exception stack traces and causes;
JUnit failures retain the same diagnostics as suppressed exceptions alongside a readable summary.
Unexpected setup/navigation failures also attempt a final failure screenshot.
The runner attempts all four cells despite test failures or runner crashes.
Artifact collection is retried up to three times, with a one-second pause between attempts.
If collection still fails, it stops before the next app-data clear
and prints the device evidence path and partial local evidence directory.
Recover the device directory with `adb -s SERIAL pull` before rerunning the suite;
rerunning clears app data and would delete the remaining screenshots and reports.
Settings restoration is still attempted on exit.
The runner returns nonzero for failed tests, runner crashes,
unrecoverable artifact collection failures or failed settings restoration.
It does not publish artifacts or create CI jobs.

**Passing automation is not complete visual or WCAG conformance sign-off.**
Review every scene in every cell for missing content, clipping, unintended overlap,
image scaling, toolbar/system-bar clearance, dialog fit and final-row reachability.
Confirm that all carousel cards and the ends of all articles/lists were reached.
Treat any unmeasurable contrast report as unresolved, not as a pass.

The framework's screenshot analysis is heuristic.
Manually check contrast of mixed-background styled text/inline code
and custom graphics beyond the explicitly probed controls.
Use the same WCAG AA ratios above, with actual foreground/background colors;
do not calculate contrast from antialiased edge pixels.
Meaningful non-text control graphics require 3:1 against adjacent colors;
decorative images/dividers and disabled controls are exempt.

The requested small-phone matrix does not activate the expanded navigation rail/list-detail UI.
Launcher-hosted widgets, external share sheets, other locales, larger font scales,
other wallpapers and other device sizes are outside this matrix.

## Build checks without an emulator

```shell
# Compile/package the opt-in suite and run the ordinary functional tests and lint.
./gradlew :app:assembleDebugAndroidTest :app:testDebugUnitTest :app:lintDebug -PreleaseTests=true

# Build the ordinary test APK again; release classes/dependencies are not included.
./gradlew :app:assembleDebugAndroidTest
bash -n tools/release-tests.sh

# Exercise the runner's retries, evidence preservation and cleanup with mocked tools.
python3 tools/test-release-tests.py
```

These checks do not execute the visual matrix or establish that the app meets contrast requirements.
Device execution and review of its screenshots remain necessary before release.
