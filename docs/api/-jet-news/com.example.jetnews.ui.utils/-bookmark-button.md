//[JetNews](../../index.md)/[com.example.jetnews.ui.utils](index.md)/[BookmarkButton](-bookmark-button.md)

# BookmarkButton

[Android]\

@Composable

fun [BookmarkButton](-bookmark-button.md)(isBookmarked: Boolean, onClick: () -&gt; Unit, modifier: Modifier = Modifier)

Displays the current bookmark state with an accessible bookmark or unbookmark action. The caller owns the state and updates it in response to [onClick](-bookmark-button.md).

#### Parameters

Android

| | |
|---|---|
| isBookmarked | Whether the current post is bookmarked. |
| onClick | Requests a toggle of the bookmark state. |
| modifier | Modifier applied to the toggle button. |