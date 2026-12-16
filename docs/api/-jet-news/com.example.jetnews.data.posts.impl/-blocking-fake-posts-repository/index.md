//[JetNews](../../../index.md)/[com.example.jetnews.data.posts.impl](../index.md)/[BlockingFakePostsRepository](index.md)

# BlockingFakePostsRepository

[Android]\
class [BlockingFakePostsRepository](index.md) : [PostsRepository](../../com.example.jetnews.data.posts/-posts-repository/index.md)

Implementation of [PostsRepository](../../com.example.jetnews.data.posts/-posts-repository/index.md) backed by hardcoded posts with drawable resources. No network requests are made; individual post lookups run on Dispatchers.IO. Favorites are stored only in memory for this repository instance.

## Constructors

| | |
|---|---|
| [BlockingFakePostsRepository](-blocking-fake-posts-repository.md) | [Android]<br>constructor()<br>Creates a sample repository with no favorites and no published feed. |

## Functions

| Name | Summary |
|---|---|
| [getPost](get-post.md) | [Android]<br>open suspend override fun [getPost](get-post.md)(postId: String?): [Result](../../com.example.jetnews.data/-result/index.md)&lt;[Post](../../com.example.jetnews.model/-post/index.md)&gt;<br>Looks up a sample post on Dispatchers.IO without changing the observed feed. |
| [getPostsFeed](get-posts-feed.md) | [Android]<br>open suspend override fun [getPostsFeed](get-posts-feed.md)(): [Result](../../com.example.jetnews.data/-result/index.md)&lt;[PostsFeed](../../com.example.jetnews.model/-posts-feed/index.md)&gt;<br>Returns the sample feed and publishes it to [observePostsFeed](observe-posts-feed.md). |
| [observeFavorites](observe-favorites.md) | [Android]<br>open override fun [observeFavorites](observe-favorites.md)(): Flow&lt;Set&lt;String&gt;&gt;<br>Observes the current in-memory favorite post IDs, initially an empty set. |
| [observePostsFeed](observe-posts-feed.md) | [Android]<br>open override fun [observePostsFeed](observe-posts-feed.md)(): Flow&lt;[PostsFeed](../../com.example.jetnews.model/-posts-feed/index.md)?&gt;<br>Observes the published sample feed, initially `null` until [getPostsFeed](get-posts-feed.md) is called. Observation alone does not load the feed. |
| [toggleFavorite](toggle-favorite.md) | [Android]<br>open suspend override fun [toggleFavorite](toggle-favorite.md)(postId: String)<br>Adds an unfavorited post ID to the in-memory favorites or removes a favorited ID. |