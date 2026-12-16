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

package com.example.jetnews.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.jetnews.R
import com.example.jetnews.data.Result
import com.example.jetnews.data.posts.PostsRepository
import com.example.jetnews.model.Post
import com.example.jetnews.model.PostsFeed
import com.example.jetnews.utils.ErrorMessage
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI state for the Home route.
 *
 * This is derived from [HomeViewModelState],
 * but split into two possible subclasses to precisely represent the state available to render the UI.
 */
sealed interface HomeUiState {

    /** Whether a feed load is in progress, even if previously loaded posts remain visible. */
    val isLoading: Boolean

    /** Errors awaiting display and acknowledgement by the UI. */
    val errorMessages: List<ErrorMessage>

    /** Current search field text; it does not filter the feed. */
    val searchInput: String

    /**
     * There are no posts to render.
     *
     * This could either be because they are still loading or they failed to load,
     * and we are waiting to reload them.
     *
     * @property isLoading Whether a feed load is in progress.
     * @property errorMessages Errors awaiting display and acknowledgement by the UI.
     * @property searchInput Current search field text.
     * @constructor Creates a state with no loaded feed.
     */
    data class NoPosts(
        override val isLoading: Boolean,
        override val errorMessages: List<ErrorMessage>,
        override val searchInput: String
    ) : HomeUiState

    /**
     * There are posts to render, as contained in [postsFeed].
     *
     * There is guaranteed to be a [selectedPost], which is one of the posts from [postsFeed].
     *
     * @property postsFeed Feed containing the articles to display.
     * @property selectedPost Article selected for the detail pane.
     * @property isArticleOpen Whether article details should replace the feed on compact screens.
     * @property favorites IDs of bookmarked posts.
     * @property isLoading Whether a feed refresh is in progress.
     * @property errorMessages Errors awaiting display and acknowledgement by the UI.
     * @property searchInput Current search field text; it does not filter the feed.
     * @constructor Creates a state with a loaded feed and a selected article.
     */
    data class HasPosts(
        val postsFeed: PostsFeed,
        val selectedPost: Post,
        val isArticleOpen: Boolean,
        val favorites: Set<String>,
        override val isLoading: Boolean,
        override val errorMessages: List<ErrorMessage>,
        override val searchInput: String
    ) : HomeUiState
}

/**
 * An internal representation of the Home route state, in a raw form
 */
private data class HomeViewModelState(
    val postsFeed: PostsFeed? = null,
    val selectedPostId: String? = null, // TODO back selectedPostId in a SavedStateHandle
    val isArticleOpen: Boolean = false,
    val favorites: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val errorMessages: List<ErrorMessage> = emptyList(),
    val searchInput: String = "",
) {

    /**
     * Converts this [HomeViewModelState] into a more strongly typed [HomeUiState] for driving
     * the ui.
     */
    fun toUiState(): HomeUiState =
        if (postsFeed == null) {
            HomeUiState.NoPosts(
                isLoading = isLoading,
                errorMessages = errorMessages,
                searchInput = searchInput
            )
        } else {
            HomeUiState.HasPosts(
                postsFeed = postsFeed,
                // Determine the selected post. This will be the post the user last selected.
                // If there is none (or that post isn't in the current feed), default to the
                // highlighted post
                selectedPost = postsFeed.allPosts.find {
                    it.id == selectedPostId
                } ?: postsFeed.highlightedPost,
                isArticleOpen = isArticleOpen,
                favorites = favorites,
                isLoading = isLoading,
                errorMessages = errorMessages,
                searchInput = searchInput
            )
        }
}

/**
 * ViewModel that handles the business logic of the Home screen.
 * Loads the feed, observes bookmarks and tracks article selection and search text.
 *
 * @param postsRepository Source of the feed and bookmark updates.
 * @param preSelectedPostId Initial article ID, or `null` to start with the feed.
 * @constructor Starts loading posts and observing bookmarks.
 * A non-null [preSelectedPostId] also marks article details as open.
 */
class HomeViewModel(
    private val postsRepository: PostsRepository,
    preSelectedPostId: String?
) : ViewModel() {

    private val viewModelState = MutableStateFlow(
        HomeViewModelState(
            isLoading = true,
            selectedPostId = preSelectedPostId,
            isArticleOpen = preSelectedPostId != null
        )
    )

    /**
     * Observable Home screen state, eagerly updated for the lifetime of this ViewModel.
     */
    val uiState = viewModelState
        .map(HomeViewModelState::toUiState)
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            viewModelState.value.toUiState()
        )

    init {
        refreshPosts()

        // Observe for favorite changes in the repo layer
        viewModelScope.launch {
            postsRepository.observeFavorites().collect { favorites ->
                viewModelState.update { it.copy(favorites = favorites) }
            }
        }
    }

    /**
     * Refreshes posts asynchronously and updates [uiState] with the feed or a load error.
     * Existing posts remain available while loading and if the refresh fails.
     */
    fun refreshPosts() {
        // Ui state is refreshing
        viewModelState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            val result = postsRepository.getPostsFeed()
            viewModelState.update {
                when (result) {
                    is Result.Success -> it.copy(postsFeed = result.data, isLoading = false)
                    is Result.Error -> {
                        val errorMessages = it.errorMessages + ErrorMessage(
                            id = UUID.randomUUID().mostSignificantBits,
                            messageId = R.string.load_error
                        )
                        it.copy(errorMessages = errorMessages, isLoading = false)
                    }
                }
            }
        }
    }

    /**
     * Requests an asynchronous bookmark toggle for the post identified by [postId].
     */
    fun toggleFavourite(postId: String) {
        viewModelScope.launch {
            postsRepository.toggleFavorite(postId)
        }
    }

    /**
     * Selects the article identified by [postId] and marks its details as open.
     */
    fun selectArticle(postId: String) {
        // Treat selecting a detail as simply interacting with it
        interactedWithArticleDetails(postId)
    }

    /**
     * Removes the error identified by [errorId] after the UI has shown it.
     */
    fun errorShown(errorId: Long) {
        viewModelState.update { currentUiState ->
            val errorMessages = currentUiState.errorMessages.filterNot { it.id == errorId }
            currentUiState.copy(errorMessages = errorMessages)
        }
    }

    /**
     * Marks the feed as active so compact screens stop showing article details.
     */
    fun interactedWithFeed() {
        viewModelState.update {
            it.copy(isArticleOpen = false)
        }
    }

    /**
     * Records interaction with the article identified by [postId] and marks its details as open.
     */
    fun interactedWithArticleDetails(postId: String) {
        viewModelState.update {
            it.copy(
                selectedPostId = postId,
                isArticleOpen = true
            )
        }
    }

    /**
     * Stores [searchInput] as the current search field text without filtering posts.
     */
    fun onSearchInputChanged(searchInput: String) {
        viewModelState.update {
            it.copy(searchInput = searchInput)
        }
    }

    /**
     * Provides factories for [HomeViewModel] with a [PostsRepository] dependency.
     */
    companion object {
        /**
         * Returns a factory that creates [HomeViewModel] instances with the supplied dependencies.
         *
         * @param postsRepository Repository used to load posts and observe or update bookmarks.
         * @param preSelectedPostId Initial article ID, or `null` to start with the feed.
         */
        fun provideFactory(
            postsRepository: PostsRepository,
            preSelectedPostId: String? = null
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            /**
             * Creates a [HomeViewModel] using the captured repository and initial article ID.
             *
             * @param T Expected ViewModel type, which must accept a [HomeViewModel].
             * @param modelClass Requested type; this factory always creates a [HomeViewModel].
             */
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(postsRepository, preSelectedPostId) as T
            }
        }
    }
}
