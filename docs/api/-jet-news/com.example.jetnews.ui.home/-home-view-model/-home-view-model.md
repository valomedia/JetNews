//[JetNews](../../../index.md)/[com.example.jetnews.ui.home](../index.md)/[HomeViewModel](index.md)/[HomeViewModel](-home-view-model.md)

# HomeViewModel

[Android]\
constructor(postsRepository: [PostsRepository](../../com.example.jetnews.data.posts/-posts-repository/index.md), preSelectedPostId: String?)

Starts loading posts and observing bookmarks. A non-null preSelectedPostId also marks article details as open.

#### Parameters

Android

| | |
|---|---|
| postsRepository | Source of the feed and bookmark updates. |
| preSelectedPostId | Initial article ID, or `null` to start with the feed. |