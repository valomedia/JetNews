//[JetNews](../../../../index.md)/[com.example.jetnews.ui.home](../../index.md)/[HomeUiState](../index.md)/[HasPosts](index.md)

# HasPosts

[Android]\
data class [HasPosts](index.md)(val postsFeed: [PostsFeed](../../../com.example.jetnews.model/-posts-feed/index.md), val selectedPost: [Post](../../../com.example.jetnews.model/-post/index.md), val isArticleOpen: Boolean, val favorites: Set&lt;String&gt;, val isLoading: Boolean, val errorMessages: List&lt;[ErrorMessage](../../../com.example.jetnews.utils/-error-message/index.md)&gt;, val searchInput: String) : [HomeUiState](../index.md)

There are posts to render, as contained in [postsFeed](posts-feed.md).

There is guaranteed to be a [selectedPost](selected-post.md), which is one of the posts from [postsFeed](posts-feed.md).

## Constructors

| | |
|---|---|
| [HasPosts](-has-posts.md) | [Android]<br>constructor(postsFeed: [PostsFeed](../../../com.example.jetnews.model/-posts-feed/index.md), selectedPost: [Post](../../../com.example.jetnews.model/-post/index.md), isArticleOpen: Boolean, favorites: Set&lt;String&gt;, isLoading: Boolean, errorMessages: List&lt;[ErrorMessage](../../../com.example.jetnews.utils/-error-message/index.md)&gt;, searchInput: String)<br>Creates a state with a loaded feed and a selected article. |

## Properties

| Name | Summary |
|---|---|
| [errorMessages](error-messages.md) | [Android]<br>open override val [errorMessages](error-messages.md): List&lt;[ErrorMessage](../../../com.example.jetnews.utils/-error-message/index.md)&gt;<br>Errors awaiting display and acknowledgement by the UI. |
| [favorites](favorites.md) | [Android]<br>val [favorites](favorites.md): Set&lt;String&gt;<br>IDs of bookmarked posts. |
| [isArticleOpen](is-article-open.md) | [Android]<br>val [isArticleOpen](is-article-open.md): Boolean<br>Whether article details should replace the feed on compact screens. |
| [isLoading](is-loading.md) | [Android]<br>open override val [isLoading](is-loading.md): Boolean<br>Whether a feed refresh is in progress. |
| [postsFeed](posts-feed.md) | [Android]<br>val [postsFeed](posts-feed.md): [PostsFeed](../../../com.example.jetnews.model/-posts-feed/index.md)<br>Feed containing the articles to display. |
| [searchInput](search-input.md) | [Android]<br>open override val [searchInput](search-input.md): String<br>Current search field text; it does not filter the feed. |
| [selectedPost](selected-post.md) | [Android]<br>val [selectedPost](selected-post.md): [Post](../../../com.example.jetnews.model/-post/index.md)<br>Article selected for the detail pane. |