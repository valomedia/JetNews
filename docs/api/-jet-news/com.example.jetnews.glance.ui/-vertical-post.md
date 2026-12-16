//[JetNews](../../index.md)/[com.example.jetnews.glance.ui](index.md)/[VerticalPost](-vertical-post.md)

# VerticalPost

[Android]\

@Composable

fun [VerticalPost](-vertical-post.md)(post: [Post](../com.example.jetnews.model/-post/index.md), bookmarks: Set&lt;String&gt;, onToggleBookmark: (String) -&gt; Unit, modifier: GlanceModifier)

Displays an article's full-width image above its description and bookmark control. Tapping the article opens its details in the app.

#### Parameters

Android

| | |
|---|---|
| post | Article to display. |
| bookmarks | IDs of currently bookmarked articles. |
| onToggleBookmark | Callback receiving the article ID when its bookmark control is tapped. |
| modifier | Modifiers applied to the outer column. |