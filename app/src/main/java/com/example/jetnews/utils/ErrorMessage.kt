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

package com.example.jetnews.utils

import androidx.annotation.StringRes

/**
 * A pending user-facing error identified separately from its localized message resource.
 *
 * @constructor Creates an error entry using a caller-supplied identifier and string resource.
 * @property id Identifier used to track and dismiss this error occurrence.
 * @property messageId Android string resource to resolve when displaying the error.
 */
data class ErrorMessage(val id: Long, @StringRes val messageId: Int)
