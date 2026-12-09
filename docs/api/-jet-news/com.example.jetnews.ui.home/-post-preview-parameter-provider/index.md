//[JetNews](../../../index.md)/[com.example.jetnews.ui.home](../index.md)/[PostPreviewParameterProvider](index.md)

# PostPreviewParameterProvider

[Android]\
class [PostPreviewParameterProvider](index.md) : PreviewParameterProvider&lt;[Post](../../com.example.jetnews.model/-post/index.md)&gt; 

Provides sample [Post](../../com.example.jetnews.model/-post/index.md) instances for Composable Previews.

When creating a Composable Preview using `@Preview`, you can pass sample data by annotating a parameter with `@PreviewParameter`:

```kotlin
@Preview
@Composable
fun MyPreview(@PreviewParameter(PostPreviewParameterProvider::class, limit = 2) post: Post) {
  MyComposable(post)
}
```

In this simple app we just return the hard-coded posts. For a more complex app, such as one retrieving posts from a server, this would be the right place to instantiate dummy instances.

## Constructors

| | |
|---|---|
| [PostPreviewParameterProvider](-post-preview-parameter-provider.md) | [Android]<br>constructor()<br>Creates a provider backed by the sample articles. |

## Properties

| Name | Summary |
|---|---|
| [values](values.md) | [Android]<br>open override val [values](values.md): Sequence&lt;[Post](../../com.example.jetnews.model/-post/index.md)&gt;<br>Sample posts supplied to parameterized Compose previews. |