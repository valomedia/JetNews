//[JetNews](../../index.md)/[com.example.jetnews.ui.article](index.md)/[ArticleScreen](-article-screen.md)

# ArticleScreen

[Android]\

@Composable

fun [ArticleScreen](-article-screen.md)(post: [Post](../com.example.jetnews.model/-post/index.md), isExpandedScreen: Boolean, onBack: () -&gt; Unit, isFavorite: Boolean, onToggleFavorite: () -&gt; Unit, modifier: Modifier = Modifier, lazyListState: LazyListState = rememberLazyListState())

Displays a single post with navigation and actions adapted to the screen size.

#### Parameters

Android

| | |
|---|---|
| post | The post to display. |
| isExpandedScreen | Whether to hide the back button and bottom action bar. |
| onBack | Requests navigation back when the back button is tapped. |
| isFavorite | Whether the post is bookmarked. |
| onToggleFavorite | Requests toggling the post's bookmark state. |
| modifier | Modifier applied to the screen's outer layout. |
| lazyListState | The LazyListState for the article content. |