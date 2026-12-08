//[JetNews](../../../index.md)/[com.example.jetnews.data.posts](../index.md)/[PostsRepository](index.md)

# PostsRepository

interface [PostsRepository](index.md)

Interface to the Posts data layer.

#### Inheritors

| |
|---|
| [BlockingFakePostsRepository](../../com.example.jetnews.data.posts.impl/-blocking-fake-posts-repository/index.md) |
| [HttpPostsRepository](../../com.example.jetnews.data.posts.impl/-http-posts-repository/index.md) |

## Functions

| Name | Summary |
|---|---|
| [getPost](get-post.md) | [Android]<br>abstract suspend fun [getPost](get-post.md)(postId: String?): [Result](../../com.example.jetnews.data/-result/index.md)&lt;[Post](../../com.example.jetnews.model/-post/index.md)&gt;<br>Get a specific JetNews post. |
| [getPostsFeed](get-posts-feed.md) | [Android]<br>abstract suspend fun [getPostsFeed](get-posts-feed.md)(): [Result](../../com.example.jetnews.data/-result/index.md)&lt;[PostsFeed](../../com.example.jetnews.model/-posts-feed/index.md)&gt;<br>Get JetNews posts. |
| [observeFavorites](observe-favorites.md) | [Android]<br>abstract fun [observeFavorites](observe-favorites.md)(): Flow&lt;Set&lt;String&gt;&gt;<br>Observe the current favorites |
| [observePostsFeed](observe-posts-feed.md) | [Android]<br>abstract fun [observePostsFeed](observe-posts-feed.md)(): Flow&lt;[PostsFeed](../../com.example.jetnews.model/-posts-feed/index.md)?&gt;<br>Observe the posts feed. |
| [toggleFavorite](toggle-favorite.md) | [Android]<br>abstract suspend fun [toggleFavorite](toggle-favorite.md)(postId: String)<br>Toggle a postId to be a favorite or not. |