//[JetNews](../../../../index.md)/[com.example.jetnews.data](../../index.md)/[Result](../index.md)/[Error](index.md)

# Error

[Android]\
data class [Error](index.md)(val exception: Exception) : [Result](../index.md)&lt;Nothing&gt; 

A failed operation containing the exception that describes the failure.

## Constructors

| | |
|---|---|
| [Error](-error.md) | [Android]<br>constructor(exception: Exception)<br>Wraps an operation's failure without throwing it. |

## Properties

| Name | Summary |
|---|---|
| [exception](exception.md) | [Android]<br>val [exception](exception.md): Exception<br>Exception describing why the operation failed. |