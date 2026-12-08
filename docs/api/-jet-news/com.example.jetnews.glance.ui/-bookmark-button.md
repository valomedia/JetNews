//[JetNews](../../index.md)/[com.example.jetnews.glance.ui](index.md)/[BookmarkButton](-bookmark-button.md)

# BookmarkButton

[Android]\

@Composable

fun [BookmarkButton](-bookmark-button.md)(id: String, isBookmarked: Boolean, onToggleBookmark: (String) -&gt; Unit)

Displays a bookmark icon that requests a bookmark-state toggle when tapped. The caller is responsible for updating and supplying the bookmark state.

#### Parameters

Android

| | |
|---|---|
| id | Article ID passed to [onToggleBookmark](-bookmark-button.md). |
| isBookmarked | Whether to show the filled bookmark icon. |
| onToggleBookmark | Callback receiving [id](-bookmark-button.md) when the icon is tapped. |