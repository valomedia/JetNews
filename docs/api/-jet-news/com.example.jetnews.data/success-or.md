//[JetNews](../../index.md)/[com.example.jetnews.data](index.md)/[successOr](success-or.md)

# successOr

[Android]\
fun &lt;[T](success-or.md)&gt; [Result](-result/index.md)&lt;[T](success-or.md)&gt;.[successOr](success-or.md)(fallback: [T](success-or.md)): [T](success-or.md)

Returns the successful value, or [fallback](success-or.md) for an error or a successful `null` value.

#### Receiver

The operation result to unwrap.

#### Parameters

Android

| | |
|---|---|
| fallback | Value to return when no non-null successful value is available. |

#### Type Parameters

Android

| | |
|---|---|
| T | Type of the result value and fallback. |