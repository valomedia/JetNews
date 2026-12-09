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

package com.example.jetnews

import android.app.Application
import com.example.jetnews.data.AppContainer
import com.example.jetnews.data.AppContainerImpl

/**
 * Application entry point that initializes shared dependencies for Jetnews screens and widgets.
 * Subclasses can override [createAppContainer] to provide a different dependency container.
 *
 * @constructor Creates the application before Android invokes [onCreate].
 */
open class JetnewsApplication : Application() {
    /** Constants shared by app navigation and widget deep links. */
    companion object {
        /** Base URI used to construct Jetnews article deep links. */
        const val JETNEWS_APP_URI = "https://developer.android.com/jetnews"
    }

    /**
     * AppContainer instance used by the rest of classes to obtain dependencies.
     * Initialized in [onCreate]; it must not be read before initialization.
     */
    lateinit var container: AppContainer

    /** Initializes [container] through [createAppContainer] after the base application setup. */
    override fun onCreate() {
        super.onCreate()
        container = createAppContainer()
    }

    /**
     * Creates the dependency container assigned to [container] during [onCreate].
     * Override this factory to replace application dependencies.
     *
     * @return The application's dependency container, using [AppContainerImpl] by default.
     */
    protected open fun createAppContainer(): AppContainer = AppContainerImpl(this)
}
