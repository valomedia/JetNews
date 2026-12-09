//[JetNews](../../../index.md)/[com.example.jetnews.ui.home](../index.md)/[HomeViewModel](index.md)

# HomeViewModel

class [HomeViewModel](index.md)(postsRepository: [PostsRepository](../../com.example.jetnews.data.posts/-posts-repository/index.md), preSelectedPostId: String?) : ViewModel

ViewModel that handles the business logic of the Home screen. Loads the feed, observes bookmarks and tracks article selection and search text.

#### Parameters

Android

| | |
|---|---|
| postsRepository | Source of the feed and bookmark updates. |
| preSelectedPostId | Initial article ID, or `null` to start with the feed. |

## Constructors

| | |
|---|---|
| [HomeViewModel](-home-view-model.md) | [Android]<br>constructor(postsRepository: [PostsRepository](../../com.example.jetnews.data.posts/-posts-repository/index.md), preSelectedPostId: String?)<br>Starts loading posts and observing bookmarks. A non-null preSelectedPostId also marks article details as open. |

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [Android]<br>object [Companion](-companion/index.md)<br>Provides factories for [HomeViewModel](index.md) with a [PostsRepository](../../com.example.jetnews.data.posts/-posts-repository/index.md) dependency. |

## Properties

| Name | Summary |
|---|---|
| [uiState](ui-state.md) | [Android]<br>val [uiState](ui-state.md): StateFlow&lt;[HomeUiState](../-home-ui-state/index.md)&gt;<br>Observable Home screen state, eagerly updated for the lifetime of this ViewModel. |

## Functions

| Name | Summary |
|---|---|
| [errorShown](error-shown.md) | [Android]<br>fun [errorShown](error-shown.md)(errorId: Long)<br>Removes the error identified by [errorId](error-shown.md) after the UI has shown it. |
| [interactedWithArticleDetails](interacted-with-article-details.md) | [Android]<br>fun [interactedWithArticleDetails](interacted-with-article-details.md)(postId: String)<br>Records interaction with the article identified by [postId](interacted-with-article-details.md) and marks its details as open. |
| [interactedWithFeed](interacted-with-feed.md) | [Android]<br>fun [interactedWithFeed](interacted-with-feed.md)()<br>Marks the feed as active so compact screens stop showing article details. |
| [onSearchInputChanged](on-search-input-changed.md) | [Android]<br>fun [onSearchInputChanged](on-search-input-changed.md)(searchInput: String)<br>Stores [searchInput](on-search-input-changed.md) as the current search field text without filtering posts. |
| [refreshPosts](refresh-posts.md) | [Android]<br>fun [refreshPosts](refresh-posts.md)()<br>Refreshes posts asynchronously and updates [uiState](ui-state.md) with the feed or a load error. Existing posts remain available while loading and if the refresh fails. |
| [selectArticle](select-article.md) | [Android]<br>fun [selectArticle](select-article.md)(postId: String)<br>Selects the article identified by [postId](select-article.md) and marks its details as open. |
| [toggleFavourite](toggle-favourite.md) | [Android]<br>fun [toggleFavourite](toggle-favourite.md)(postId: String)<br>Requests an asynchronous bookmark toggle for the post identified by [postId](toggle-favourite.md). |