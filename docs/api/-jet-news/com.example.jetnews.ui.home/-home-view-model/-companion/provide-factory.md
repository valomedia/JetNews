//[JetNews](../../../../index.md)/[com.example.jetnews.ui.home](../../index.md)/[HomeViewModel](../index.md)/[Companion](index.md)/[provideFactory](provide-factory.md)

# provideFactory

[Android]\
fun [provideFactory](provide-factory.md)(postsRepository: [PostsRepository](../../../com.example.jetnews.data.posts/-posts-repository/index.md), preSelectedPostId: String? = null): ViewModelProvider.Factory

Returns a factory that creates [HomeViewModel](../index.md) instances with the supplied dependencies.

#### Parameters

Android

| | |
|---|---|
| postsRepository | Repository used to load posts and observe or update bookmarks. |
| preSelectedPostId | Initial article ID, or `null` to start with the feed. |