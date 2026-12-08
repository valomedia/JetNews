//[JetNews](../../index.md)/[com.example.jetnews.ui.article](index.md)/[PostContent](-post-content.md)

# PostContent

[Android]\

@Composable

fun [PostContent](-post-content.md)(post: [Post](../com.example.jetnews.model/-post/index.md), modifier: Modifier = Modifier, contentPadding: PaddingValues = PaddingValues(0.dp), state: LazyListState = rememberLazyListState())

Displays a post's header, metadata, and styled paragraphs in a scrollable column.

#### Parameters

Android

| | |
|---|---|
| post | The post to display. |
| modifier | Modifier applied to the column before its horizontal article padding. |
| contentPadding | Padding around the list's content. |
| state | Scroll state for the article content. |