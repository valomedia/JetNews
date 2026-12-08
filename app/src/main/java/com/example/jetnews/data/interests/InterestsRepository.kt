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

package com.example.jetnews.data.interests

import com.example.jetnews.data.Result
import kotlinx.coroutines.flow.Flow

/**
 * A named group of related topics offered on the interests screen.
 *
 * @constructor Groups topic labels under a section heading.
 * @property title Section heading used to identify the group in a [TopicSelection].
 * @property interests Ordered topic labels available within the section.
 */
data class InterestSection(val title: String, val interests: List<String>)

/**
 * Interface to the Interests data layer.
 */
interface InterestsRepository {

    /**
     * Get relevant topics to the user.
     */
    suspend fun getTopics(): Result<List<InterestSection>>

    /**
     * Get list of people.
     */
    suspend fun getPeople(): Result<List<String>>

    /**
     * Get list of publications.
     */
    suspend fun getPublications(): Result<List<String>>

    /**
     * Toggle between selected and unselected for a topic within its section.
     *
     * @param topic Section and topic identifying the selection to toggle.
     */
    suspend fun toggleTopicSelection(topic: TopicSelection)

    /**
     * Toggle between selected and unselected for a person.
     *
     * @param person Person's display name identifying the selection to toggle.
     */
    suspend fun togglePersonSelected(person: String)

    /**
     * Toggle between selected and unselected for a publication.
     *
     * @param publication Publication name identifying the selection to toggle.
     */
    suspend fun togglePublicationSelected(publication: String)

    /**
     * Currently selected topics
     */
    fun observeTopicsSelected(): Flow<Set<TopicSelection>>

    /**
     * Currently selected people
     */
    fun observePeopleSelected(): Flow<Set<String>>

    /**
     * Currently selected publications
     */
    fun observePublicationSelected(): Flow<Set<String>>
}

/**
 * Identifies a topic selection within a particular interest section.
 * The same topic label in different sections represents distinct selections.
 *
 * @constructor Creates a selection key from a section heading and topic label.
 * @property section Heading of the section containing the topic.
 * @property topic Topic label within that section.
 */
data class TopicSelection(val section: String, val topic: String)
