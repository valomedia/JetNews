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

package com.example.jetnews.data

/**
 * A generic class that holds a value or an exception.
 *
 * @param R Type of the value carried by a successful result.
 */
sealed class Result<out R> {
    /**
     * A successful operation containing its returned value.
     *
     * @constructor Wraps the value produced by an operation.
     * @param T Type of the returned value.
     * @property data Value returned by the successful operation.
     */
    data class Success<out T>(val data: T) : Result<T>()

    /**
     * A failed operation containing the exception that describes the failure.
     *
     * @constructor Wraps an operation's failure without throwing it.
     * @property exception Exception describing why the operation failed.
     */
    data class Error(val exception: Exception) : Result<Nothing>()
}

/**
 * Returns the successful value, or [fallback] for an error or a successful `null` value.
 *
 * @param T Type of the result value and fallback.
 * @receiver The operation result to unwrap.
 * @param fallback Value to return when no non-null successful value is available.
 */
fun <T> Result<T>.successOr(fallback: T): T {
    return (this as? Result.Success<T>)?.data ?: fallback
}
