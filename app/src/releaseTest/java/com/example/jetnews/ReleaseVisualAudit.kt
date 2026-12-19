/*
 * Copyright (c) 2026 valo.media GmbH.
 * All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.jetnews

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.view.View
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeAccessibilityValidator
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.tryPerformAccessibilityChecks
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.platform.app.InstrumentationRegistry
import com.example.jetnews.data.posts.impl.posts
import com.example.jetnews.ui.MainActivity
import com.google.android.apps.common.testing.accessibility.framework.AccessibilityCheckResult.AccessibilityCheckResultType
import com.google.android.apps.common.testing.accessibility.framework.AccessibilityViewCheckResult
import com.google.android.apps.common.testing.accessibility.framework.Parameters
import com.google.android.apps.common.testing.accessibility.framework.utils.contrast.BitmapImage
import com.google.android.apps.common.testing.accessibility.framework.checks.ImageContrastCheck
import com.google.android.apps.common.testing.accessibility.framework.checks.TextContrastCheck
import com.google.android.apps.common.testing.accessibility.framework.integrations.espresso.AccessibilityValidator
import java.io.File
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Captures overlapping viewports and screens layout plus WCAG AA contrast.
 * Android's Accessibility Test Framework evaluates text and meaningful images using the saved frame.
 * Unresolved warnings and failed screenshot evaluations fail the scene.
 * Enhanced color sampling is still heuristic; manual review must cover styled spans,
 * custom-drawn controls, and layout defects beyond the semantic assertions.
 */
internal class ReleaseVisualAudit(
    private val compose: AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>
) {
    /** Matrix cell used in every artifact name. */
    val configuration: String = InstrumentationRegistry.getArguments().let {
        "${it.getString("releaseOrientation")}-${it.getString("releaseAppearance")}"
    }
    private val errors = mutableListOf<IllegalStateException>()
    private val cardTexts = (listOf(posts.highlightedPost) + posts.recommendedPosts +
        posts.popularPosts + posts.recentPosts).flatMap { listOf(it.title, it.metadata.author.name) }.toSet()

    /** Saves evidence before checking, and accumulates failures so later viewports are retained. */
    fun checkpoint(
        name: String,
        allowCardEllipsis: Boolean = false,
        requiredText: List<String> = emptyList(),
        controls: List<String> = emptyList(),
        requiredElements: List<SemanticsMatcher> = emptyList(),
        toggleContrast: Boolean = false,
        feedBookmarkRows: List<SemanticsMatcher> = emptyList(),
        requiredIcons: List<String> = emptyList(),
        iconScope: SemanticsMatcher = SemanticsMatcher("Any icon") { true }
    ) {
        val screenshot = compose.saveScreenshot("release-$configuration-$name")
        val report = File(screenshot.parentFile, "release-$configuration-$name.txt")
        report.writeText("Checkpoint: $name ($configuration)\n")
        val start = errors.size
        inspect(name) {
            val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(screenshot.absolutePath, size)
            val portrait = configuration.startsWith("portrait")
            check(size.outWidth == if (portrait) 720 else 1280) { "Wrong screenshot width: ${size.outWidth}" }
            check(size.outHeight == if (portrait) 1280 else 720) { "Wrong screenshot height: ${size.outHeight}" }
        }
        inspect(name) { checkTextOverflow(allowCardEllipsis) }
        inspect(name) {
            val bounds = requiredText.map { fullyVisible(compose.onNodeWithText(it, useUnmergedTree = true)) } +
                controls.map { fullyVisible(compose.onNodeWithContentDescription(it, useUnmergedTree = true)) } +
                requiredElements.map { fullyVisible(compose.onNode(it)) }
            bounds.forEachIndexed { i, a ->
                bounds.drop(i + 1).forEach { b -> check(!a.overlaps(b)) { "Overlapping required elements: $a and $b" } }
            }
        }
        inspect(name) { checkContrast(screenshot, report) }
        inspect(name) { checkActionIconContrast(screenshot, report, requiredIcons, iconScope) }
        if (toggleContrast || feedBookmarkRows.isNotEmpty()) inspect(name) {
            checkToggleContrast(screenshot, report, toggleContrast, feedBookmarkRows)
        }
        report.appendText(errors.drop(start).joinToString("\n", postfix = "\n") { it.stackTraceToString() })
        report.appendText(if (errors.size == start) "Automated checks passed; visual review required.\n" else "FAILED\n")
    }

    /**
     * Visits a scroll container in half-viewport steps, including the final viewport.
     * A hard cap and progress assertion turn unreachable content into a failure, not missing evidence.
     */
    fun sweep(
        name: String,
        horizontal: Boolean = false,
        allowCardEllipsis: Boolean = false,
        toggleContrast: Boolean = false,
        extraViewport: () -> Unit = {}
    ) {
        val key = if (horizontal) SemanticsProperties.HorizontalScrollAxisRange else SemanticsProperties.VerticalScrollAxisRange
        val scroll = compose.onNode(SemanticsMatcher.keyIsDefined(key))
        repeat(160) { page ->
            checkpoint("$name-$page", allowCardEllipsis, toggleContrast = toggleContrast)
            val node = scroll.fetchSemanticsNode()
            val range = node.config[key]
            extraViewport()
            if (range.value() >= range.maxValue()) return
            val before = node.children.map { it.id to it.positionInRoot }
            val step = (if (horizontal) node.boundsInRoot.width else node.boundsInRoot.height) / 2f
            check(step > 0) { "$name has an empty viewport" }
            scroll.performSemanticsAction(SemanticsActions.ScrollBy) { action ->
                action(if (horizontal) step else 0f, if (horizontal) 0f else step)
            }
            compose.waitForIdle()
            // LazyColumn's range is an item-index estimate, not monotonic pixel distance.
            val after = scroll.fetchSemanticsNode()
            check(after.config[key].value() >= after.config[key].maxValue() ||
                after.children.map { it.id to it.positionInRoot } != before) {
                "$name stopped before its final viewport"
            }
        }
        error("$name exceeded 160 viewports; inspect the scrolling contract")
    }

    /** Fails the current scene with a readable summary and the original checkpoint failures. */
    fun finish() {
        if (errors.isNotEmpty()) {
            throw IllegalStateException(errors.joinToString("\n\n") { it.message.orEmpty() }).apply {
                errors.forEach(::addSuppressed)
            }
        }
    }

    private fun inspect(name: String, block: () -> Unit) {
        try {
            block()
        } catch (failure: Exception) {
            errors += IllegalStateException("$name: ${failure.message ?: failure.javaClass.name}", failure)
        } catch (failure: AssertionError) {
            errors += IllegalStateException("$name: ${failure.message ?: failure.javaClass.name}", failure)
        }
    }

    private fun fullyVisible(interaction: SemanticsNodeInteraction): Rect {
        interaction.assertIsDisplayed()
        val node = interaction.fetchSemanticsNode()
        val visible = node.boundsInRoot
        check(abs(visible.width - node.size.width) <= 1f && abs(visible.height - node.size.height) <= 1f) {
            "Required element is clipped: ${node.config}, visible=$visible, size=${node.size}"
        }
        return visible
    }

    private fun checkTextOverflow(allowCardEllipsis: Boolean) {
        val texts = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
        texts.fetchSemanticsNodes().forEachIndexed { index, node ->
            // Lists legitimately keep partially visible/offscreen nodes composed.
            if (node.boundsInRoot.width <= 0 || node.boundsInRoot.height <= 0) return@forEachIndexed
            val inCarousel = generateSequence(node.parent) { it.parent }.any {
                it.config.contains(SemanticsProperties.HorizontalScrollAxisRange)
            }
            check(inCarousel || abs(node.boundsInRoot.width - node.size.width) <= 1f) {
                "Text is clipped horizontally: ${node.config}"
            }
            val results = mutableListOf<TextLayoutResult>()
            texts[index].performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
            check(results.isNotEmpty()) { "Visible text has no layout result" }
            results.forEach { layout ->
                val designedEllipsis = allowCardEllipsis && layout.layoutInput.text.text in cardTexts &&
                    (0 until layout.lineCount).any(layout::isLineEllipsized)
                check(!layout.hasVisualOverflow || designedEllipsis) {
                    "Text overflows its allocated space: ${layout.layoutInput.text.text}"
                }
            }
        }
    }

    private fun checkContrast(screenshot: File, report: File) {
        val results = mutableListOf<AccessibilityViewCheckResult>()
        val bitmap = checkNotNull(BitmapFactory.decodeFile(screenshot.absolutePath))
        val validator = AccessibilityValidator()
            .setRunChecksFromRootView(true)
            .setCaptureScreenshots(false)
            .setParameters(Parameters().apply {
                putScreenCapture(BitmapImage(bitmap))
                setEnableEnhancedContrastEvaluation(true)
            })
            .setThrowExceptionFor(null)
        compose.setComposeAccessibilityValidator(object : ComposeAccessibilityValidator {
            override fun check(view: View) {
                // A modal dialog obscures the inactive activity window.
                if (view.hasWindowFocus()) results += validator.checkAndReturnResults(view)
            }
        })
        try {
            compose.onRoot().tryPerformAccessibilityChecks()
        } finally {
            // Navigation is scene setup, so do not implicitly run expensive checks on each click.
            compose.setComposeAccessibilityValidator(null)
            bitmap.recycle()
        }
        val contrast = results.filter {
            it.accessibilityHierarchyCheck == TextContrastCheck::class.java ||
                it.accessibilityHierarchyCheck == ImageContrastCheck::class.java
        }
        check(contrast.isNotEmpty()) { "Accessibility framework returned no contrast results" }
        report.appendText(contrast.joinToString("\n", postfix = "\n") {
            "${it.accessibilityHierarchyCheck.simpleName} ${it.type} id=${it.resultId}: ${it.message}; element=${it.element}"
        })
        val largeText = resolveLargeTextWarnings(compose, contrast, report)
        val failures = contrast.filter {
            it.type == AccessibilityCheckResultType.ERROR ||
                (it.type == AccessibilityCheckResultType.WARNING && it !in largeText) ||
                (it.type == AccessibilityCheckResultType.NOT_RUN && !isInapplicableOrFallback(it))
        }
        check(failures.isEmpty()) { failures.joinToString("\n") { "${it.type}: ${it.message}" } }
    }

    private fun checkActionIconContrast(
        screenshot: File,
        report: File,
        requiredIcons: List<String>,
        scope: SemanticsMatcher
    ) {
        val bitmap = checkNotNull(BitmapFactory.decodeFile(screenshot.absolutePath))
        val measured = mutableListOf<String>()
        try {
            val icons = compose.onAllNodes(
                SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Image) and scope,
                useUnmergedTree = true
            ).fetchSemanticsNodes()
            icons.forEach { node ->
                val ancestors = generateSequence(node) { it.parent }.toList()
                if (ancestors.none { it.config.contains(SemanticsActions.OnClick) } ||
                    ancestors.any { it.config.contains(SemanticsProperties.Disabled) ||
                        it.config.contains(SemanticsProperties.HideFromAccessibility) } ||
                    (node.root as? ViewRootForTest)?.view?.hasWindowFocus() != true) return@forEach
                val bounds = node.screenBounds()
                // Sweeps revisit partially visible list/toolbar icons in a later viewport.
                if (bounds.width <= 0 || bounds.height <= 0 ||
                    abs(bounds.width - node.size.width) > 1f ||
                    abs(bounds.height - node.size.height) > 1f) return@forEach
                val descriptions = node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()
                check(descriptions.any { it.isNotBlank() }) { "Action icon has no description: ${node.id}" }
                check(abs(bounds.width - bounds.height) <= 1f) { "Unsupported non-square action icon: $descriptions" }
                checkGlyphContrast(
                    bitmap, report, "Action icon ${descriptions.joinToString()} (node ${node.id})",
                    bounds.left.roundToInt(), bounds.top.roundToInt(), bounds.width.roundToInt()
                )
                measured += descriptions
            }
            check(requiredIcons.all { it in measured }) { "Required action icons not measured: ${requiredIcons - measured.toSet()}" }
            report.appendText("Measured action icons: $measured\n")
        } finally {
            bitmap.recycle()
        }
    }

    private fun checkToggleContrast(
        screenshot: File,
        report: File,
        semanticToggles: Boolean,
        feedBookmarkRows: List<SemanticsMatcher>
    ) {
        val bitmap = checkNotNull(BitmapFactory.decodeFile(screenshot.absolutePath))
        val density = compose.density.density
        try {
            if (semanticToggles) {
                var measured = 0
                compose.onAllNodes(isToggleable()).fetchSemanticsNodes().forEach { node ->
                    val bounds = node.boundsInWindow
                    if (abs(bounds.width - node.size.width) > 1f ||
                        abs(bounds.height - node.size.height) > 1f) return@forEach
                    // TopicItem ends in a 36dp circle with an 8dp inset, giving a 20dp icon.
                    // BookmarkButton centers a 24dp icon in its toggle button.
                    val topic = node.config.contains(SemanticsProperties.Text)
                    val side = ((if (topic) 20 else 24) * density).roundToInt()
                    val centerX = if (topic) bounds.right - 18 * density else bounds.center.x
                    checkGlyphContrast(
                        bitmap, report, "${if (topic) "Topic" else "Bookmark"} ${node.config}",
                        (centerX - side / 2f).roundToInt(),
                        (bounds.center.y - side / 2f).roundToInt(), side
                    )
                    measured++
                }
                check(measured > 0) { "No fully visible toggles were measured" }
            }
            feedBookmarkRows.forEach { matcher ->
                val row = compose.onNode(matcher)
                fullyVisible(row)
                val bounds = row.fetchSemanticsNode().boundsInWindow
                // PostCardSimple clears the button semantics, but retains the row's custom action.
                // Its top-aligned 48dp button has 6dp horizontal/2dp vertical outer padding.
                // Center the 24dp glyph in that footprint, not in the taller card row.
                checkGlyphContrast(
                    bitmap, report, "Feed bookmark $matcher",
                    (bounds.right - 42 * density).roundToInt(),
                    (bounds.top + 14 * density).roundToInt(), (24 * density).roundToInt()
                )
            }
        } finally {
            bitmap.recycle()
        }
    }

    private fun checkGlyphContrast(bitmap: Bitmap, report: File, label: String, left: Int, top: Int, side: Int) {
        report.appendText("$label at ($left,$top), ${side}px\n")
        check(left >= 0 && top >= 0 && left + side <= bitmap.width && top + side <= bitmap.height) {
            "Glyph contrast crop is outside the saved frame ($label)"
        }
        val pixels = IntArray(side * side)
        bitmap.getPixels(pixels, 0, side, left, top, side, side)
        val sample = sampleGlyphContrast(pixels, side)
        report.appendText(
            "Glyph foreground=#${sample.foreground.toUInt().toString(16)}, " +
                "background=#${sample.background.toUInt().toString(16)}, " +
                "interiorBlocks=${sample.interiorBlocks}, contrast=${sample.ratio}:1\n"
        )
        check(sample.ratio >= 3.0) { "Glyph contrast ratio ${sample.ratio} must be at least 3:1 ($label)" }
    }

    private fun isInapplicableOrFallback(result: AccessibilityViewCheckResult): Boolean =
        if (result.accessibilityHierarchyCheck == TextContrastCheck::class.java) {
            result.resultId in setOf(
                TextContrastCheck.RESULT_ID_NOT_VISIBLE,
                TextContrastCheck.RESULT_ID_NOT_TEXT_VIEW,
                TextContrastCheck.RESULT_ID_TEXTVIEW_EMPTY,
                TextContrastCheck.RESULT_ID_NOT_ENABLED,
                // ATF emits these intermediate results before attempting screenshot evaluation.
                // The fallback's own failure/NOT_RUN result remains fatal.
                TextContrastCheck.RESULT_ID_COULD_NOT_GET_TEXT_COLOR,
                TextContrastCheck.RESULT_ID_COULD_NOT_GET_BACKGROUND_COLOR,
                TextContrastCheck.RESULT_ID_TEXT_MUST_BE_OPAQUE,
                TextContrastCheck.RESULT_ID_BACKGROUND_MUST_BE_OPAQUE
            )
        } else {
            result.resultId in setOf(
                ImageContrastCheck.RESULT_ID_NOT_VISIBLE,
                ImageContrastCheck.RESULT_ID_NOT_IMAGEVIEW,
                ImageContrastCheck.RESULT_ID_NOT_ENABLED
            )
        }
}
