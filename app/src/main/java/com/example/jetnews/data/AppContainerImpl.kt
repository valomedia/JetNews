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

import android.content.Context
import com.example.jetnews.data.interests.InterestsRepository
import com.example.jetnews.data.interests.impl.FakeInterestsRepository
import com.example.jetnews.data.posts.PostsRepository
import com.example.jetnews.data.posts.impl.HttpPostsRepository

/**
 * Dependency Injection container at the application level.
 */
interface AppContainer {
    /** Repository for article content, feed updates, and favorite selections. */
    val postsRepository: PostsRepository

    /** Repository for available interests and the reader's interest selections. */
    val interestsRepository: InterestsRepository
}

/**
 * Implementation for the Dependency Injection container at the application level.
 *
 * Repositories are initialized lazily and shared by callers of this container instance.
 *
 * @constructor Creates a container without initializing its repositories yet.
 * @param applicationContext Application context retained by the container;
 * currently unused when creating repositories.
 */
class AppContainerImpl(private val applicationContext: Context) : AppContainer {

    /** Lazily created HTTP-backed repository, reused for this container's lifetime. */
    override val postsRepository: PostsRepository by lazy {
        HttpPostsRepository()
    }

    /** Lazily created sample interests repository with selections held in memory. */
    override val interestsRepository: InterestsRepository by lazy {
        FakeInterestsRepository()
    }
}
