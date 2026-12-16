//[JetNews](../../../index.md)/[com.example.jetnews.glance.ui](../index.md)/[JetnewsGlanceAppWidget](index.md)/[Body](-body.md)

# Body

[Android]\

@Composable

fun [Body](-body.md)(modifier: GlanceModifier, posts: List&lt;[Post](../../com.example.jetnews.model/-post/index.md)&gt;, bookmarks: Set&lt;String&gt;, onToggleBookmark: (String) -&gt; Unit)

Displays articles in the supplied order with dividers between them. Each article uses the layout selected from the current widget width.

#### Parameters

Android

| | |
|---|---|
| modifier | Modifiers applied to the scrolling article list. |
| posts | Articles to display; an empty list renders no article rows. |
| bookmarks | IDs of currently bookmarked articles. |
| onToggleBookmark | Callback receiving the ID of an article whose bookmark is toggled. |