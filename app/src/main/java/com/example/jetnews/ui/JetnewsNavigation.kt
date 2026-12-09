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

package com.example.jetnews.ui

import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController

/**
 * Destinations used in the [JetnewsApp].
 */
object JetnewsDestinations {
    /** Route for the news feed and article reader. */
    const val HOME_ROUTE = "home"

    /** Route for selecting topics, people, and publications to follow. */
    const val INTERESTS_ROUTE = "interests"
}

/**
 * Models the navigation actions in the app.
 * Destination changes save and restore back-stack state without duplicating the top destination.
 *
 * @constructor Creates destination callbacks for [navController].
 * @param navController Controller whose back stack is updated by the callbacks.
 */
class JetnewsNavigationActions(navController: NavHostController) {
    /** Opens home, restoring its saved state and avoiding duplicate top entries. */
    val navigateToHome: () -> Unit = {
        navController.navigate(JetnewsDestinations.HOME_ROUTE) {
            // Pop up to the start destination of the graph to
            // avoid building up a large stack of destinations
            // on the back stack as users select items
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            // Avoid multiple copies of the same destination when
            // reselecting the same item
            launchSingleTop = true
            // Restore state when reselecting a previously selected item
            restoreState = true
        }
    }
    /** Opens interests, restoring its saved state and avoiding duplicate top entries. */
    val navigateToInterests: () -> Unit = {
        navController.navigate(JetnewsDestinations.INTERESTS_ROUTE) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }
}
