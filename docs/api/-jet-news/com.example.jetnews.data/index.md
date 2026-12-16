//[JetNews](../../index.md)/[com.example.jetnews.data](index.md)

# Package-level declarations

## Types

| Name | Summary |
|---|---|
| [AppContainer](-app-container/index.md) | [Android]<br>interface [AppContainer](-app-container/index.md)<br>Dependency Injection container at the application level. |
| [AppContainerImpl](-app-container-impl/index.md) | [Android]<br>class [AppContainerImpl](-app-container-impl/index.md)(applicationContext: Context) : [AppContainer](-app-container/index.md)<br>Implementation for the Dependency Injection container at the application level. |
| [Result](-result/index.md) | [Android]<br>sealed class [Result](-result/index.md)&lt;out [R](-result/index.md)&gt;<br>A generic class that holds a value or an exception. |

## Functions

| Name | Summary |
|---|---|
| [successOr](success-or.md) | [Android]<br>fun &lt;[T](success-or.md)&gt; [Result](-result/index.md)&lt;[T](success-or.md)&gt;.[successOr](success-or.md)(fallback: [T](success-or.md)): [T](success-or.md)<br>Returns the successful value, or [fallback](success-or.md) for an error or a successful `null` value. |