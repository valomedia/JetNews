//[JetNews](../../../index.md)/[com.example.jetnews.data](../index.md)/[Result](index.md)

# Result

sealed class [Result](index.md)&lt;out [R](index.md)&gt;

A generic class that holds a value or an exception.

#### Type Parameters

Android

| | |
|---|---|
| R | Type of the value carried by a successful result. |

#### Inheritors

| |
|---|
| [Success](-success/index.md) |
| [Error](-error/index.md) |

## Constructors

| | |
|---|---|
| [Result](-result.md) | [Android]<br>protected constructor() |

## Types

| Name | Summary |
|---|---|
| [Error](-error/index.md) | [Android]<br>data class [Error](-error/index.md)(val exception: Exception) : [Result](index.md)&lt;Nothing&gt; <br>A failed operation containing the exception that describes the failure. |
| [Success](-success/index.md) | [Android]<br>data class [Success](-success/index.md)&lt;out [T](-success/index.md)&gt;(val data: [T](-success/index.md)) : [Result](index.md)&lt;[T](-success/index.md)&gt; <br>A successful operation containing its returned value. |

## Functions

| Name | Summary |
|---|---|
| [successOr](../success-or.md) | [Android]<br>fun &lt;[T](../success-or.md)&gt; [Result](index.md)&lt;[T](../success-or.md)&gt;.[successOr](../success-or.md)(fallback: [T](../success-or.md)): [T](../success-or.md)<br>Returns the successful value, or [fallback](../success-or.md) for an error or a successful `null` value. |