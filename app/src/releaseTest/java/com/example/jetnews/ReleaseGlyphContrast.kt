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

import androidx.core.graphics.ColorUtils

/** Rendered solid colors and their unrounded WCAG contrast ratio. */
internal data class GlyphContrast(val foreground: Int, val background: Int, val interiorBlocks: Int) {
    val ratio: Double = ColorUtils.calculateContrast(foreground, background)
}

/**
 * Samples a square, opaque monochrome glyph crop with a uniform background perimeter.
 * Repeated flat 2×2 blocks identify the glyph interior, not antialiased edge shades.
 * Larger blocks would discard the thin diagonal of the 20dp Done icon at 320dpi.
 * Missing or ambiguous interiors fail as unmeasurable rather than passing on a stray pixel.
 */
internal fun sampleGlyphContrast(pixels: IntArray, side: Int): GlyphContrast {
    require(side >= 4 && pixels.size == side * side)
    check(pixels.all { it ushr 24 == 255 }) { "Glyph crop must be opaque" }
    val background = pixels.first()
    check((0 until side).all { index ->
        pixels[index] == background && pixels[(side - 1) * side + index] == background &&
            pixels[index * side] == background && pixels[index * side + side - 1] == background
    }) { "Glyph crop has no uniform background perimeter" }

    val interiors = mutableMapOf<Int, Int>()
    for (y in 1 until side - 2) {
        for (x in 1 until side - 2) {
            val index = y * side + x
            val color = pixels[index]
            if (color != background && pixels[index + 1] == color &&
                pixels[index + side] == color && pixels[index + side + 1] == color) {
                interiors[color] = interiors.getOrDefault(color, 0) + 1
            }
        }
    }
    val supported = interiors.filterValues { it >= 4 }
    check(supported.size == 1) {
        "Glyph crop must have one solid foreground interior; found ${supported.size}"
    }
    val (foreground, blocks) = supported.entries.single()
    return GlyphContrast(foreground, background, blocks)
}
