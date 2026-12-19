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

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.resolveDefaults
import com.google.android.apps.common.testing.accessibility.framework.AccessibilityCheckResult.AccessibilityCheckResultType
import com.google.android.apps.common.testing.accessibility.framework.AccessibilityViewCheckResult
import com.google.android.apps.common.testing.accessibility.framework.checks.TextContrastCheck
import com.google.android.apps.common.testing.accessibility.framework.utils.contrast.ContrastUtils
import java.io.File
import kotlin.math.abs

/** Translates clipped Compose window coordinates to the full-device screenshot's coordinates. */
internal fun SemanticsNode.screenBounds(): Rect =
    boundsInWindow.translate(positionOnScreen - positionInWindow)

/**
 * Resolves only ATF's unknown-size borderline warnings using the matching Compose text layout.
 * Ambiguous text/bounds, unsupported styles and all other warnings remain failures.
 * A merged element cannot borrow a large descendant's style for its other text.
 */
internal fun resolveLargeTextWarnings(
    compose: ComposeTestRule,
    results: List<AccessibilityViewCheckResult>,
    report: File
): Set<AccessibilityViewCheckResult> {
    val borderline = results.filter {
        it.accessibilityHierarchyCheck == TextContrastCheck::class.java &&
            it.type == AccessibilityCheckResultType.WARNING &&
            it.resultId == TextContrastCheck.RESULT_ID_TEXTVIEW_HEURISTIC_CONTRAST_BORDERLINE
    }
    if (borderline.isEmpty()) return emptySet()
    val texts = compose.onAllNodes(
        SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true
    )
    val layouts = texts.fetchSemanticsNodes().mapIndexedNotNull { index, node ->
        if ((node.root as? ViewRootForTest)?.view?.hasWindowFocus() != true) return@mapIndexedNotNull null
        val bounds = node.screenBounds()
        if (bounds.width <= 0 || bounds.height <= 0) return@mapIndexedNotNull null
        val values = mutableListOf<TextLayoutResult>()
        texts[index].performSemanticsAction(SemanticsActions.GetTextLayoutResult) { action ->
            check(action(values) && values.isNotEmpty()) { "Visible text has no layout result" }
        }
        bounds to values
    }
    return borderline.filter { result ->
        val element = result.element ?: return@filter false
        val metadata = result.metadata ?: return@filter false
        val bounds = element.boundsInScreen
        val matches = layouts.filter { (rect, values) ->
            abs(rect.left - bounds.left) <= 1f && abs(rect.top - bounds.top) <= 1f &&
                abs(rect.right - bounds.right) <= 1f && abs(rect.bottom - bounds.bottom) <= 1f &&
                values.singleOrNull()?.layoutInput?.text?.text == element.text?.toString()
        }
        val layout = matches.singleOrNull()?.second?.singleOrNull()
        val ratios = listOf(metadata.getDouble(TextContrastCheck.KEY_CONTRAST_RATIO, Double.NaN)) +
            if (metadata.containsKey(TextContrastCheck.KEY_ADDITIONAL_CONTRAST_RATIOS)) {
                metadata.getStringList(TextContrastCheck.KEY_ADDITIONAL_CONTRAST_RATIOS)
                    .map { it.toDoubleOrNull() ?: Double.NaN }
            } else emptyList()
        val resolved = layout != null && isQualifyingLargeText(layout) &&
            metadata.getDouble(TextContrastCheck.KEY_REQUIRED_CONTRAST_RATIO, Double.NaN) == 4.5 &&
            metadata.getDouble(TextContrastCheck.KEY_TOLERANT_CONTRAST_RATIO, Double.NaN) == 3.0 &&
            !metadata.getBoolean(TextContrastCheck.KEY_IS_POTENTIALLY_OBSCURED, false) &&
            ratios.all { it.isFinite() && it >= 3.0 }
        report.appendText(
            "Compose borderline text '${element.text}': " +
                "${if (resolved) "resolved at 3:1" else "unresolved; remains a failure"}; ratios=$ratios\n"
        )
        resolved
    }.toSet()
}

/**
 * Applies Android ATF's large-text size/weight rules to every effective span at default font scale.
 * Smaller spans cannot inherit the relaxed threshold from a heading's base style.
 * Relative sizing, inline placeholders and transformed text are left unresolved.
 */
internal fun isQualifyingLargeText(layout: TextLayoutResult): Boolean {
    val input = layout.layoutInput
    if (input.density.fontScale != 1f || input.text.isEmpty() || input.placeholders.isNotEmpty()) return false
    val base = resolveDefaults(input.style, input.layoutDirection).toSpanStyle()
    val spans = input.text.spanStyles
    val boundaries = (listOf(0, input.text.length) + spans.flatMap { listOf(it.start, it.end) }).distinct().sorted()
    return boundaries.zipWithNext().all { (start, end) ->
        val style = spans.filter { it.start <= start && it.end >= end }
            .fold(base) { style, span -> style.merge(span.item) }
        val size = style.fontSize
        val transform = style.textGeometricTransform
        size.isSp && size.value.isFinite() &&
            (transform == null || (transform.scaleX == 1f && transform.skewX == 0f)) &&
            (size.value >= ContrastUtils.WCAG_LARGE_TEXT_MIN_SIZE ||
                (size.value >= ContrastUtils.WCAG_LARGE_BOLD_TEXT_MIN_SIZE &&
                    (style.fontWeight ?: FontWeight.Normal) >= FontWeight.Bold))
    }
}
