//[JetNews](../../index.md)/[com.example.jetnews.glance.ui](index.md)/[HorizontalPost](-horizontal-post.md)

# HorizontalPost

[Android]\

@Composable

fun [HorizontalPost](-horizontal-post.md)(post: [Post](../com.example.jetnews.model/-post/index.md), bookmarks: Set&lt;String&gt;, onToggleBookmark: (String) -&gt; Unit, modifier: GlanceModifier, showImageThumbnail: Boolean = true)

Displays an article image, description, and bookmark control in a row. Tapping the article opens its details in the app.

#### Parameters

Android

| | |
|---|---|
| post | Article to display. |
| bookmarks | IDs of currently bookmarked articles. |
| onToggleBookmark | Callback receiving the article ID when its bookmark control is tapped. |
| modifier | Modifiers applied to the outer row. |
| showImageThumbnail | Whether to use the thumbnail URL in an 80 dp square. When false, the full image URL is used with a width of 250 dp instead. |