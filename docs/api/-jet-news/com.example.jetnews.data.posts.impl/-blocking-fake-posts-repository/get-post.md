//[JetNews](../../../index.md)/[com.example.jetnews.data.posts.impl](../index.md)/[BlockingFakePostsRepository](index.md)/[getPost](get-post.md)

# getPost

[Android]\
open suspend override fun [getPost](get-post.md)(postId: String?): [Result](../../com.example.jetnews.data/-result/index.md)&lt;[Post](../../com.example.jetnews.model/-post/index.md)&gt;

Looks up a sample post on Dispatchers.IO without changing the observed feed.

#### Return

The matching post, or [Result.Error](../../com.example.jetnews.data/-result/-error/index.md) containing IllegalArgumentException when the identifier is `null` or unknown.

#### Parameters

Android

| | |
|---|---|
| postId | Identifier to find in the sample feed. |