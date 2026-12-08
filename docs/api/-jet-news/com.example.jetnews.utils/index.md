//[JetNews](../../index.md)/[com.example.jetnews.utils](index.md)

# Package-level declarations

## Types

| Name | Summary |
|---|---|
| [CompletePreviews](-complete-previews/index.md) | [Android]<br>@Preview(name = &quot;dark theme&quot;, group = &quot;themes&quot;, uiMode = 32)<br>annotation class [CompletePreviews](-complete-previews/index.md)<br>Add this multipreview annotation to a composable to render the composable in various common configurations: |
| [DevicePreviews](-device-previews/index.md) | [Android]<br>@Preview(name = &quot;phone&quot;, group = &quot;devices&quot;, device = &quot;spec:width=360dp,height=640dp,dpi=480&quot;)<br>@Preview(name = &quot;foldable&quot;, group = &quot;devices&quot;, device = &quot;spec:width=673dp,height=841dp,dpi=480&quot;)<br>@Preview(name = &quot;tablet&quot;, group = &quot;devices&quot;, device = &quot;spec:width=1280dp,height=800dp,dpi=480&quot;)<br>annotation class [DevicePreviews](-device-previews/index.md)<br>Add this multipreview annotation to a composable to render the composable on various device sizes: phone, foldable, and tablet. |
| [ErrorMessage](-error-message/index.md) | [Android]<br>data class [ErrorMessage](-error-message/index.md)(val id: Long, @StringResval messageId: Int)<br>A pending user-facing error identified separately from its localized message resource. |
| [FontScalePreviews](-font-scale-previews/index.md) | [Android]<br>@Preview(name = &quot;small font&quot;, group = &quot;font scales&quot;, fontScale = 0.5)<br>@Preview(name = &quot;large font&quot;, group = &quot;font scales&quot;, fontScale = 1.5)<br>annotation class [FontScalePreviews](-font-scale-previews/index.md)<br>Add this multipreview annotation to a composable to render the composable in extra small and extra large font size. |

## Properties

| Name | Summary |
|---|---|
| [isScrolled](is-scrolled.md) | [Android]<br>val LazyListState.[isScrolled](is-scrolled.md): Boolean<br>Whether the list is positioned beyond its initial item or that item's starting offset. This describes the current position, not whether scrolling is in progress. |