//[JetNews](../../../index.md)/[com.example.jetnews.glance.ui](../index.md)/[JetnewsGlanceAppWidget](index.md)

# JetnewsGlanceAppWidget

[Android]\
class [JetnewsGlanceAppWidget](index.md) : GlanceAppWidget

App widget showing the highlighted and recommended articles from the application's repository. Observes feed and bookmark changes and adapts article layouts to the widget width.

## Constructors

| | |
|---|---|
| [JetnewsGlanceAppWidget](-jetnews-glance-app-widget.md) | [Android]<br>constructor()<br>Creates a widget renderer using the application's repositories. |

## Properties

| Name | Summary |
|---|---|
| [sizeMode](size-mode.md) | [Android]<br>open override val [sizeMode](size-mode.md): SizeMode<br>Renders content for the exact dimensions supplied by the widget host. |

## Functions

| Name | Summary |
|---|---|
| [Body](-body.md) | [Android]<br>@Composable<br>fun [Body](-body.md)(modifier: GlanceModifier, posts: List&lt;[Post](../../com.example.jetnews.model/-post/index.md)&gt;, bookmarks: Set&lt;String&gt;, onToggleBookmark: (String) -&gt; Unit)<br>Displays articles in the supplied order with dividers between them. Each article uses the layout selected from the current widget width. |
| [Header](-header.md) | [Android]<br>@Composable<br>fun [Header](-header.md)(modifier: GlanceModifier)<br>Displays the Jetnews logo and wordmark using the widget theme's colors. |
| [provideGlance](provide-glance.md) | [Android]<br>open suspend override fun [provideGlance](provide-glance.md)(context: Context, id: GlanceId)<br>Loads the initial feed and bookmarks, then provides content that observes repository updates. Bookmark actions toggle repository favorites through the composition's coroutine scope. Android versions before Android 12 use the custom Jetnews light and dark colors. |