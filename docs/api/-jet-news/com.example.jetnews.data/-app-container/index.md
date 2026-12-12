//[JetNews](../../../index.md)/[com.example.jetnews.data](../index.md)/[AppContainer](index.md)

# AppContainer

interface [AppContainer](index.md)

Dependency Injection container at the application level.

#### Inheritors

| |
|---|
| [AppContainerImpl](../-app-container-impl/index.md) |

## Properties

| Name | Summary |
|---|---|
| [interestsRepository](interests-repository.md) | [Android]<br>abstract val [interestsRepository](interests-repository.md): [InterestsRepository](../../com.example.jetnews.data.interests/-interests-repository/index.md)<br>Repository for available interests and the reader's interest selections. |
| [postsRepository](posts-repository.md) | [Android]<br>abstract val [postsRepository](posts-repository.md): [PostsRepository](../../com.example.jetnews.data.posts/-posts-repository/index.md)<br>Repository for article content, feed updates, and favorite selections. |