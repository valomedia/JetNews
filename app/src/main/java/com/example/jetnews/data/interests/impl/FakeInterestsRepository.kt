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

package com.example.jetnews.data.interests.impl

import com.example.jetnews.data.Result
import com.example.jetnews.data.interests.InterestSection
import com.example.jetnews.data.interests.InterestsRepository
import com.example.jetnews.data.interests.TopicSelection
import com.example.jetnews.utils.addOrRemove
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * Implementation of [InterestsRepository] that returns a hardcoded list of
 * topics, people and publications synchronously.
 * Selections are stored only in memory for this repository instance.
 *
 * @constructor Creates a sample interests repository with no selected interests.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class FakeInterestsRepository : InterestsRepository {

    private val topics by lazy {
        listOf(
            InterestSection("Android", listOf("Jetpack Compose", "Kotlin", "Jetpack")),
            InterestSection(
                "Programming",
                listOf("Kotlin", "Declarative UIs", "Java", "Unidirectional Data Flow", "C++")
            ),
            InterestSection("Technology", listOf("Pixel", "Google"))
        )
    }

    private val people by lazy {
        listOf(
            "Kobalt Toral",
            "K'Kola Uvarek",
            "Kris Vriloc",
            "Grala Valdyr",
            "Kruel Valaxar",
            "L'Elij Venonn",
            "Kraag Solazarn",
            "Tava Targesh",
            "Kemarrin Muuda"
        )
    }

    private val publications by lazy {
        listOf(
            "Kotlin Vibe",
            "Compose Mix",
            "Compose Breakdown",
            "Android Pursue",
            "Kotlin Watchman",
            "Jetpack Ark",
            "Composeshack",
            "Jetpack Point",
            "Compose Tribune"
        )
    }

    // for now, keep the selections in memory
    private val selectedTopics = MutableStateFlow(setOf<TopicSelection>())
    private val selectedPeople = MutableStateFlow(setOf<String>())
    private val selectedPublications = MutableStateFlow(setOf<String>())

    /** Returns the sample topic sections without performing I/O. */
    override suspend fun getTopics(): Result<List<InterestSection>> {
        return Result.Success(topics)
    }

    /** Returns the sample list of people without performing I/O. */
    override suspend fun getPeople(): Result<List<String>> {
        return Result.Success(people)
    }

    /** Returns the sample publication names without performing I/O. */
    override suspend fun getPublications(): Result<List<String>> {
        return Result.Success(publications)
    }

    /**
     * Adds an unselected topic to the in-memory selection or removes a selected topic.
     *
     * @param topic Section and topic identifying the selection to toggle.
     */
    override suspend fun toggleTopicSelection(topic: TopicSelection) {
        selectedTopics.update {
            it.addOrRemove(topic)
        }
    }

    /**
     * Adds an unselected person to the in-memory selection or removes a selected person.
     *
     * @param person Display name identifying the person to toggle.
     */
    override suspend fun togglePersonSelected(person: String) {
        selectedPeople.update {
            it.addOrRemove(person)
        }
    }

    /**
     * Adds an unselected publication to the in-memory selection or removes a selected publication.
     *
     * @param publication Name identifying the publication to toggle.
     */
    override suspend fun togglePublicationSelected(publication: String) {
        selectedPublications.update {
            it.addOrRemove(publication)
        }
    }

    /** Observes the current in-memory topic selections, initially an empty set. */
    override fun observeTopicsSelected(): Flow<Set<TopicSelection>> = selectedTopics

    /** Observes the current in-memory person selections, initially an empty set. */
    override fun observePeopleSelected(): Flow<Set<String>> = selectedPeople

    /** Observes the current in-memory publication selections, initially an empty set. */
    override fun observePublicationSelected(): Flow<Set<String>> = selectedPublications
}
