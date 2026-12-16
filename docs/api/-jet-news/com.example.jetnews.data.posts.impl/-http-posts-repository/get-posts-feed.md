//[JetNews](../../../index.md)/[com.example.jetnews.data.posts.impl](../index.md)/[HttpPostsRepository](index.md)/[getPostsFeed](get-posts-feed.md)

# getPostsFeed

[Android]\
open suspend override fun [getPostsFeed](get-posts-feed.md)(): [Result](../../com.example.jetnews.data/-result/index.md)&lt;[PostsFeed](../../com.example.jetnews.model/-posts-feed/index.md)&gt;

Downloads the feed and publishes a successful result to [observePostsFeed](observe-posts-feed.md). Caught failures return [Result.Error](../../com.example.jetnews.data/-result/-error/index.md) and leave the previously observed feed unchanged.