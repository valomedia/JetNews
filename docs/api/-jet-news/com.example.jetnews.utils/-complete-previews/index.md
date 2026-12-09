//[JetNews](../../../index.md)/[com.example.jetnews.utils](../index.md)/[CompletePreviews](index.md)

# CompletePreviews

[Android]\
@Preview(name = &quot;dark theme&quot;, group = &quot;themes&quot;, uiMode = 32)

annotation class [CompletePreviews](index.md)

Add this multipreview annotation to a composable to render the composable in various common configurations:

- 
   Dark theme
- 
   Small and large font size
- 
   various device sizes

Read more in the [documentation](https://d.android.com/jetpack/compose/tooling#preview-multipreview)

Note: Combining multipreview annotations doesn't mean all the different combinations are shown. Instead, each multipreview annotation acts by its own and renders only its own variants.