//[JetNews](../../../index.md)/[com.example.jetnews](../index.md)/[JetnewsApplication](index.md)

# JetnewsApplication

[Android]\
open class [JetnewsApplication](index.md) : Application

Application entry point that initializes shared dependencies for Jetnews screens and widgets. Subclasses can override [createAppContainer](create-app-container.md) to provide a different dependency container.

## Constructors

| | |
|---|---|
| [JetnewsApplication](-jetnews-application.md) | [Android]<br>constructor()<br>Creates the application before Android invokes [onCreate](on-create.md). |

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [Android]<br>object [Companion](-companion/index.md)<br>Constants shared by app navigation and widget deep links. |

## Properties

| Name | Summary |
|---|---|
| [container](container.md) | [Android]<br>lateinit var [container](container.md): [AppContainer](../../com.example.jetnews.data/-app-container/index.md)<br>AppContainer instance used by the rest of classes to obtain dependencies. Initialized in [onCreate](on-create.md); it must not be read before initialization. |

## Functions

| Name | Summary |
|---|---|
| [createAppContainer](create-app-container.md) | [Android]<br>protected open fun [createAppContainer](create-app-container.md)(): [AppContainer](../../com.example.jetnews.data/-app-container/index.md)<br>Creates the dependency container assigned to [container](container.md) during [onCreate](on-create.md). Override this factory to replace application dependencies. |
| [onCreate](on-create.md) | [Android]<br>open override fun [onCreate](on-create.md)()<br>Initializes [container](container.md) through [createAppContainer](create-app-container.md) after the base application setup. |