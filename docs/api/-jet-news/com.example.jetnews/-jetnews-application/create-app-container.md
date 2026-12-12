//[JetNews](../../../index.md)/[com.example.jetnews](../index.md)/[JetnewsApplication](index.md)/[createAppContainer](create-app-container.md)

# createAppContainer

[Android]\
protected open fun [createAppContainer](create-app-container.md)(): [AppContainer](../../com.example.jetnews.data/-app-container/index.md)

Creates the dependency container assigned to [container](container.md) during [onCreate](on-create.md). Override this factory to replace application dependencies.

#### Return

The application's dependency container, using [AppContainerImpl](../../com.example.jetnews.data/-app-container-impl/index.md) by default.