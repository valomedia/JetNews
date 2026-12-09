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

import androidx.compose.ui.unit.sp
import androidx.glance.text.TextStyle

/** Base text styles for widget article content; callers supply colors from the widget theme. */
object JetnewsGlanceTextStyles {
    /** A 16 sp text style used for article headlines. */
    val bodyLarge = TextStyle(fontSize = 16.sp)

    /** A 12 sp text style used for article metadata. */
    val bodySmall = TextStyle(fontSize = 12.sp)
}
