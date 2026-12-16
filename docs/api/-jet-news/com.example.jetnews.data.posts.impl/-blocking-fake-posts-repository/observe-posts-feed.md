//[JetNews](../../../index.md)/[com.example.jetnews.data.posts.impl](../index.md)/[BlockingFakePostsRepository](index.md)/[observePostsFeed](observe-posts-feed.md)

# observePostsFeed

[Android]\
open override fun [observePostsFeed](observe-posts-feed.md)(): Flow&lt;[PostsFeed](../../com.example.jetnews.model/-posts-feed/index.md)?&gt;

Observes the published sample feed, initially `null` until [getPostsFeed](get-posts-feed.md) is called. Observation alone does not load the feed.