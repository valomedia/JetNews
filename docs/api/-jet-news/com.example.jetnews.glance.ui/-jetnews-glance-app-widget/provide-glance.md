//[JetNews](../../../index.md)/[com.example.jetnews.glance.ui](../index.md)/[JetnewsGlanceAppWidget](index.md)/[provideGlance](provide-glance.md)

# provideGlance

[Android]\
open suspend override fun [provideGlance](provide-glance.md)(context: Context, id: GlanceId)

Loads the initial feed and bookmarks, then provides content that observes repository updates. Bookmark actions toggle repository favorites through the composition's coroutine scope. Android versions before Android 12 use the custom Jetnews light and dark colors.

#### Parameters

Android

| | |
|---|---|
| context | Context whose application context must be a [JetnewsApplication](../../com.example.jetnews/-jetnews-application/index.md). |
| id | Identifier of the widget instance receiving this content. |