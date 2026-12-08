//[JetNews](../../../../index.md)/[com.example.jetnews.data](../../index.md)/[Result](../index.md)/[Success](index.md)

# Success

data class [Success](index.md)&lt;out [T](index.md)&gt;(val data: [T](index.md)) : [Result](../index.md)&lt;[T](index.md)&gt; 

A successful operation containing its returned value.

#### Type Parameters

Android

| | |
|---|---|
| T | Type of the returned value. |

## Constructors

| | |
|---|---|
| [Success](-success.md) | [Android]<br>constructor(data: [T](index.md))<br>Wraps the value produced by an operation. |

## Properties

| Name | Summary |
|---|---|
| [data](data.md) | [Android]<br>val [data](data.md): [T](index.md)<br>Value returned by the successful operation. |