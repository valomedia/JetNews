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

package com.example.jetnews.data.posts.impl

import com.example.jetnews.data.Result
import com.example.jetnews.data.posts.PostsRepository
import com.example.jetnews.model.Post
import com.example.jetnews.model.PostsFeed
import com.example.jetnews.utils.addOrRemove
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

/**
 * Implementation of [PostsRepository] backed by hardcoded posts with drawable resources.
 * No network requests are made; individual post lookups run on [Dispatchers.IO].
 * Favorites are stored only in memory for this repository instance.
 *
 * @constructor Creates a sample repository with no favorites and no published feed.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class BlockingFakePostsRepository : PostsRepository {

    // for now, keep the favorites in memory
    private val favorites = MutableStateFlow<Set<String>>(setOf())

    private val postsFeed = MutableStateFlow<PostsFeed?>(null)

    /**
     * Looks up a sample post on [Dispatchers.IO] without changing the observed feed.
     *
     * @param postId Identifier to find in the sample feed.
     * @return The matching post, or [Result.Error] containing [IllegalArgumentException]
     * when the identifier is `null` or unknown.
     */
    override suspend fun getPost(postId: String?): Result<Post> {
        return withContext(Dispatchers.IO) {
            val post = posts.allPosts.find { it.id == postId }
            if (post == null) {
                Result.Error(IllegalArgumentException("Unable to find post"))
            } else {
                Result.Success(post)
            }
        }
    }

    /** Returns the sample feed and publishes it to [observePostsFeed]. */
    override suspend fun getPostsFeed(): Result<PostsFeed> {
        postsFeed.update { posts }
        return Result.Success(posts)
    }

    /** Observes the current in-memory favorite post IDs, initially an empty set. */
    override fun observeFavorites(): Flow<Set<String>> = favorites

    /**
     * Observes the published sample feed, initially `null` until [getPostsFeed] is called.
     * Observation alone does not load the feed.
     */
    override fun observePostsFeed(): Flow<PostsFeed?> = postsFeed

    /**
     * Adds an unfavorited post ID to the in-memory favorites or removes a favorited ID.
     *
     * @param postId Identifier to toggle; it need not correspond to a sample post.
     */
    override suspend fun toggleFavorite(postId: String) {
        favorites.update { it.addOrRemove(postId) }
    }
}
