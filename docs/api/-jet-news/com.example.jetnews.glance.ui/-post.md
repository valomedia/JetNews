//[JetNews](../../index.md)/[com.example.jetnews.glance.ui](index.md)/[Post](-post.md)

# Post

[Android]\

@Composable

fun [Post](-post.md)(post: [Post](../com.example.jetnews.model/-post/index.md), bookmarks: Set&lt;String&gt;, onToggleBookmark: (String) -&gt; Unit, modifier: GlanceModifier, postLayout: [PostLayout](-post-layout/index.md))

Displays an article in the requested widget layout with a bookmark control. Tapping the article opens its details in the app.

#### Parameters

Android

| | |
|---|---|
| post | Article whose image, title, and metadata are displayed. |
| bookmarks | IDs of currently bookmarked articles. |
| onToggleBookmark | Callback receiving the article ID when its bookmark control is tapped. |
| modifier | Modifiers applied to the article's outer row or column. |
| postLayout | Arrangement of the image, description, and bookmark control. |