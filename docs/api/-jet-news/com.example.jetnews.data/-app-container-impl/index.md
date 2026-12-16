//[JetNews](../../../index.md)/[com.example.jetnews.data](../index.md)/[AppContainerImpl](index.md)

# AppContainerImpl

class [AppContainerImpl](index.md)(applicationContext: Context) : [AppContainer](../-app-container/index.md)

Implementation for the Dependency Injection container at the application level.

Repositories are initialized lazily and shared by callers of this container instance.

#### Parameters

Android

| | |
|---|---|
| applicationContext | Application context retained by the container; currently unused when creating repositories. |

## Constructors

| | |
|---|---|
| [AppContainerImpl](-app-container-impl.md) | [Android]<br>constructor(applicationContext: Context)<br>Creates a container without initializing its repositories yet. |

## Properties

| Name | Summary |
|---|---|
| [interestsRepository](interests-repository.md) | [Android]<br>open override val [interestsRepository](interests-repository.md): [InterestsRepository](../../com.example.jetnews.data.interests/-interests-repository/index.md)<br>Lazily created sample interests repository with selections held in memory. |
| [postsRepository](posts-repository.md) | [Android]<br>open override val [postsRepository](posts-repository.md): [PostsRepository](../../com.example.jetnews.data.posts/-posts-repository/index.md)<br>Lazily created HTTP-backed repository, reused for this container's lifetime. |