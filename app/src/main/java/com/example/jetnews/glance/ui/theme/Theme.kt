/*
 * Copyright (c) 2020-2026.
 * The Android Open Source Project, valo.media GmbH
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

package com.example.jetnews.glance.ui.theme

import androidx.glance.color.ColorProvider
import androidx.glance.material3.ColorProviders
import com.example.jetnews.ui.theme.DarkColors
import com.example.jetnews.ui.theme.LightColors

/** Jetnews light and dark color providers for widget surfaces, content, and dividers. */
object JetnewsGlanceColorScheme {
    /** App color schemes used by the widget on Android versions without dynamic color support. */
    val colors = ColorProviders(
        light = LightColors,
        dark = DarkColors
    )

    /** Day/night divider color derived from the app's on-surface colors at ten percent opacity. */
    val outlineVariant = ColorProvider(
        day = LightColors.onSurface.copy(alpha = 0.1f),
        night = DarkColors.onSurface.copy(alpha = 0.1f)
    )
}
