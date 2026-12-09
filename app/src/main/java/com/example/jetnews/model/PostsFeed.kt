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

package com.example.jetnews.model

import kotlinx.serialization.Serializable

/**
 * A container of [Post]s, partitioned into different categories.
 * A post may appear in more than one category.
 *
 * @constructor Creates a categorized feed and its flattened [allPosts] list.
 * @property highlightedPost Featured article displayed prominently at the top of the feed.
 * @property recommendedPosts Ordered articles recommended to the reader.
 * @property popularPosts Ordered articles in the popular section.
 * @property recentPosts Ordered articles in the recent section.
 */
@Serializable
data class PostsFeed(
    val highlightedPost: Post,
    val recommendedPosts: List<Post>,
    val popularPosts: List<Post>,
    val recentPosts: List<Post>,
) {
    /**
     * Returns a flattened list of all posts contained in the feed.
     * Built at construction in highlighted, recommended, popular, then recent order,
     * retaining any duplicates across categories.
     */
    val allPosts: List<Post> =
        listOf(highlightedPost) + recommendedPosts + popularPosts + recentPosts
}
