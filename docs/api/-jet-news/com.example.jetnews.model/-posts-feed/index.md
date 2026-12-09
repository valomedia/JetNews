//[JetNews](../../../index.md)/[com.example.jetnews.model](../index.md)/[PostsFeed](index.md)

# PostsFeed

[Android]\
@Serializable

data class [PostsFeed](index.md)(val highlightedPost: [Post](../-post/index.md), val recommendedPosts: List&lt;[Post](../-post/index.md)&gt;, val popularPosts: List&lt;[Post](../-post/index.md)&gt;, val recentPosts: List&lt;[Post](../-post/index.md)&gt;)

A container of [Post](../-post/index.md)s, partitioned into different categories. A post may appear in more than one category.

## Constructors

| | |
|---|---|
| [PostsFeed](-posts-feed.md) | [Android]<br>constructor(highlightedPost: [Post](../-post/index.md), recommendedPosts: List&lt;[Post](../-post/index.md)&gt;, popularPosts: List&lt;[Post](../-post/index.md)&gt;, recentPosts: List&lt;[Post](../-post/index.md)&gt;)<br>Creates a categorized feed and its flattened [allPosts](all-posts.md) list. |

## Properties

| Name | Summary |
|---|---|
| [allPosts](all-posts.md) | [Android]<br>val [allPosts](all-posts.md): List&lt;[Post](../-post/index.md)&gt;<br>Returns a flattened list of all posts contained in the feed. Built at construction in highlighted, recommended, popular, then recent order, retaining any duplicates across categories. |
| [highlightedPost](highlighted-post.md) | [Android]<br>val [highlightedPost](highlighted-post.md): [Post](../-post/index.md)<br>Featured article displayed prominently at the top of the feed. |
| [popularPosts](popular-posts.md) | [Android]<br>val [popularPosts](popular-posts.md): List&lt;[Post](../-post/index.md)&gt;<br>Ordered articles in the popular section. |
| [recentPosts](recent-posts.md) | [Android]<br>val [recentPosts](recent-posts.md): List&lt;[Post](../-post/index.md)&gt;<br>Ordered articles in the recent section. |
| [recommendedPosts](recommended-posts.md) | [Android]<br>val [recommendedPosts](recommended-posts.md): List&lt;[Post](../-post/index.md)&gt;<br>Ordered articles recommended to the reader. |