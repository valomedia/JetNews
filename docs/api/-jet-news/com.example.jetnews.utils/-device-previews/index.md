//[JetNews](../../../index.md)/[com.example.jetnews.utils](../index.md)/[DevicePreviews](index.md)

# DevicePreviews

[Android]\
@Preview(name = &quot;phone&quot;, group = &quot;devices&quot;, device = &quot;spec:width=360dp,height=640dp,dpi=480&quot;)

@Preview(name = &quot;foldable&quot;, group = &quot;devices&quot;, device = &quot;spec:width=673dp,height=841dp,dpi=480&quot;)

@Preview(name = &quot;tablet&quot;, group = &quot;devices&quot;, device = &quot;spec:width=1280dp,height=800dp,dpi=480&quot;)

annotation class [DevicePreviews](index.md)

Add this multipreview annotation to a composable to render the composable on various device sizes: phone, foldable, and tablet.