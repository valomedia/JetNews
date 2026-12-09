//[JetNews](../../../index.md)/[com.example.jetnews.ui.home](../index.md)/[HomeUiState](index.md)

# HomeUiState

sealed interface [HomeUiState](index.md)

UI state for the Home route.

This is derived from HomeViewModelState, but split into two possible subclasses to precisely represent the state available to render the UI.

#### Inheritors

| |
|---|
| [NoPosts](-no-posts/index.md) |
| [HasPosts](-has-posts/index.md) |

## Types

| Name | Summary |
|---|---|
| [HasPosts](-has-posts/index.md) | [Android]<br>data class [HasPosts](-has-posts/index.md)(val postsFeed: [PostsFeed](../../com.example.jetnews.model/-posts-feed/index.md), val selectedPost: [Post](../../com.example.jetnews.model/-post/index.md), val isArticleOpen: Boolean, val favorites: Set&lt;String&gt;, val isLoading: Boolean, val errorMessages: List&lt;[ErrorMessage](../../com.example.jetnews.utils/-error-message/index.md)&gt;, val searchInput: String) : [HomeUiState](index.md)<br>There are posts to render, as contained in [postsFeed](-has-posts/posts-feed.md). |
| [NoPosts](-no-posts/index.md) | [Android]<br>data class [NoPosts](-no-posts/index.md)(val isLoading: Boolean, val errorMessages: List&lt;[ErrorMessage](../../com.example.jetnews.utils/-error-message/index.md)&gt;, val searchInput: String) : [HomeUiState](index.md)<br>There are no posts to render. |

## Properties

| Name | Summary |
|---|---|
| [errorMessages](error-messages.md) | [Android]<br>abstract val [errorMessages](error-messages.md): List&lt;[ErrorMessage](../../com.example.jetnews.utils/-error-message/index.md)&gt;<br>Errors awaiting display and acknowledgement by the UI. |
| [isLoading](is-loading.md) | [Android]<br>abstract val [isLoading](is-loading.md): Boolean<br>Whether a feed load is in progress, even if previously loaded posts remain visible. |
| [searchInput](search-input.md) | [Android]<br>abstract val [searchInput](search-input.md): String<br>Current search field text; it does not filter the feed. |