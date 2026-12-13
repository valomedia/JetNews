//[JetNews](../../../index.md)/[com.example.jetnews.data.posts.impl](../index.md)/[HttpPostsRepository](index.md)

# HttpPostsRepository

[Android]\
class [HttpPostsRepository](index.md) : [PostsRepository](../../com.example.jetnews.data.posts/-posts-repository/index.md)

Implementation of [PostsRepository](../../com.example.jetnews.data.posts/-posts-repository/index.md) that fetches a JSON feed over HTTP on Dispatchers.IO. Each fetch downloads the feed anew; favorites are stored only in memory for this instance.

## Constructors

| | |
|---|---|
| [HttpPostsRepository](-http-posts-repository.md) | [Android]<br>constructor()<br>Creates a repository with no favorites and no successfully fetched feed. |

## Properties

| Name | Summary |
|---|---|
| [apiUrl](api-url.md) | [Android]<br>val [apiUrl](api-url.md): String<br>JSON feed endpoint requested by [getPost](get-post.md) and [getPostsFeed](get-posts-feed.md). |

## Functions

| Name | Summary |
|---|---|
| [getPost](get-post.md) | [Android]<br>open suspend override fun [getPost](get-post.md)(postId: String?): [Result](../../com.example.jetnews.data/-result/index.md)&lt;[Post](../../com.example.jetnews.model/-post/index.md)&gt;<br>Downloads the feed and finds a post without updating [observePostsFeed](observe-posts-feed.md). |
| [getPostsFeed](get-posts-feed.md) | [Android]<br>open suspend override fun [getPostsFeed](get-posts-feed.md)(): [Result](../../com.example.jetnews.data/-result/index.md)&lt;[PostsFeed](../../com.example.jetnews.model/-posts-feed/index.md)&gt;<br>Downloads the feed and publishes a successful result to [observePostsFeed](observe-posts-feed.md). Caught failures return [Result.Error](../../com.example.jetnews.data/-result/-error/index.md) and leave the previously observed feed unchanged. |
| [observeFavorites](observe-favorites.md) | [Android]<br>open override fun [observeFavorites](observe-favorites.md)(): Flow&lt;Set&lt;String&gt;&gt;<br>Observes the current in-memory favorite post IDs, initially an empty set. |
| [observePostsFeed](observe-posts-feed.md) | [Android]<br>open override fun [observePostsFeed](observe-posts-feed.md)(): Flow&lt;[PostsFeed](../../com.example.jetnews.model/-posts-feed/index.md)?&gt;<br>Observes the latest feed successfully fetched by [getPostsFeed](get-posts-feed.md), initially `null`. Observation alone does not start a network request. |
| [toggleFavorite](toggle-favorite.md) | [Android]<br>open suspend override fun [toggleFavorite](toggle-favorite.md)(postId: String)<br>Adds an unfavorited post ID to the in-memory favorites or removes a favorited ID. |