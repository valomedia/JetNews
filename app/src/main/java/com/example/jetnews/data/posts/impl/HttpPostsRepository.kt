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

import android.util.Log
import com.example.jetnews.data.Result
import com.example.jetnews.data.posts.PostsRepository
import com.example.jetnews.model.Post
import com.example.jetnews.model.PostsFeed
import com.example.jetnews.utils.addOrRemove
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

/**
 * Implementation of [PostsRepository] that fetches a JSON feed over HTTP on [Dispatchers.IO].
 * Each fetch downloads the feed anew; favorites are stored only in memory for this instance.
 *
 * @constructor Creates a repository with no favorites and no successfully fetched feed.
 */
class HttpPostsRepository : PostsRepository {
    /** JSON feed endpoint requested by [getPost] and [getPostsFeed]. */
    val apiUrl = "https://srv.valo-dev.de/public/jetnews/posts.json "

    // for now, store these in memory
    private val favorites = MutableStateFlow<Set<String>>(setOf())

    private val postsFeed = MutableStateFlow<PostsFeed?>(null)

    // Used to make suspend functions that read and update state safe to call from any thread

    /**
     * Downloads the feed and finds a post without updating [observePostsFeed].
     *
     * @param postId Identifier to look up in the downloaded feed.
     * @return The matching post, or [Result.Error] for a caught fetch or decoding failure.
     * After a successful download and decode, a `null` or unknown identifier produces
     * an error containing [IllegalArgumentException].
     */
    override suspend fun getPost(postId: String?): Result<Post> {

        return withContext(Dispatchers.IO) {
            try {
                val client = HttpClient {

                    install(ContentNegotiation){
                        json()
                    }

                }

                val posts: PostsFeed = client.get(apiUrl).body()

                val post = posts.allPosts.find { it.id == postId }

                if (post == null) {
                    Result.Error(IllegalArgumentException("Post not found"))
                } else {
                    Result.Success(post)
                }
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
    }

    /**
     * Downloads the feed and publishes a successful result to [observePostsFeed].
     * Caught failures return [Result.Error] and leave the previously observed feed unchanged.
     */
    override suspend fun getPostsFeed(): Result<PostsFeed> {
        return withContext(Dispatchers.IO) {

            try {
                val client = HttpClient {

                    install(ContentNegotiation){
                        json()
                    }

                }

                val posts: PostsFeed = client.get(apiUrl).body()

                postsFeed.update { posts }
                Result.Success(posts)
            } catch (e: Exception) {
                Log.d("ErrorMalik",e.toString())
                Result.Error(e)
            }

        }
    }

    /** Observes the current in-memory favorite post IDs, initially an empty set. */
    override fun observeFavorites(): Flow<Set<String>> = favorites

    /**
     * Observes the latest feed successfully fetched by [getPostsFeed], initially `null`.
     * Observation alone does not start a network request.
     */
    override fun observePostsFeed(): Flow<PostsFeed?> = postsFeed

    /**
     * Adds an unfavorited post ID to the in-memory favorites or removes a favorited ID.
     *
     * @param postId Identifier to toggle without validating it against the remote feed.
     */
    override suspend fun toggleFavorite(postId: String) {
        favorites.update {
            it.addOrRemove(postId)
        }
    }
}
