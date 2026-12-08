//[JetNews](../../../index.md)/[com.example.jetnews.data.posts.impl](../index.md)/[HttpPostsRepository](index.md)/[getPost](get-post.md)

# getPost

[Android]\
open suspend override fun [getPost](get-post.md)(postId: String?): [Result](../../com.example.jetnews.data/-result/index.md)&lt;[Post](../../com.example.jetnews.model/-post/index.md)&gt;

Downloads the feed and finds a post without updating [observePostsFeed](observe-posts-feed.md).

#### Return

The matching post, or [Result.Error](../../com.example.jetnews.data/-result/-error/index.md) for a caught fetch or decoding failure. After a successful download and decode, a `null` or unknown identifier produces an error containing IllegalArgumentException.

#### Parameters

Android

| | |
|---|---|
| postId | Identifier to look up in the downloaded feed. |