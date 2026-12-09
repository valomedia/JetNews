//[JetNews](../../../index.md)/[com.example.jetnews.data.posts.impl](../index.md)/[HttpPostsRepository](index.md)/[observePostsFeed](observe-posts-feed.md)

# observePostsFeed

[Android]\
open override fun [observePostsFeed](observe-posts-feed.md)(): Flow&lt;[PostsFeed](../../com.example.jetnews.model/-posts-feed/index.md)?&gt;

Observes the latest feed successfully fetched by [getPostsFeed](get-posts-feed.md), initially `null`. Observation alone does not start a network request.