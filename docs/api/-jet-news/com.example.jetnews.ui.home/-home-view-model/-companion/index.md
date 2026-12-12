//[JetNews](../../../../index.md)/[com.example.jetnews.ui.home](../../index.md)/[HomeViewModel](../index.md)/[Companion](index.md)

# Companion

[Android]\
object [Companion](index.md)

Provides factories for [HomeViewModel](../index.md) with a [PostsRepository](../../../com.example.jetnews.data.posts/-posts-repository/index.md) dependency.

## Functions

| Name | Summary |
|---|---|
| [provideFactory](provide-factory.md) | [Android]<br>fun [provideFactory](provide-factory.md)(postsRepository: [PostsRepository](../../../com.example.jetnews.data.posts/-posts-repository/index.md), preSelectedPostId: String? = null): ViewModelProvider.Factory<br>Returns a factory that creates [HomeViewModel](../index.md) instances with the supplied dependencies. |