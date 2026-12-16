//[JetNews](../../index.md)/[com.example.jetnews.ui.home](index.md)/[PostCardPopular](-post-card-popular.md)

# PostCardPopular

[Android]\

@Composable

fun [PostCardPopular](-post-card-popular.md)(post: [Post](../com.example.jetnews.model/-post/index.md), navigateToArticle: (String) -&gt; Unit, modifier: Modifier = Modifier)

Displays a popular post in a fixed-width card with an image, title and reading metadata. Tapping the card calls [navigateToArticle](-post-card-popular.md) with the post ID.

#### Parameters

Android

| | |
|---|---|
| post | Article to display. |
| navigateToArticle | Requests navigation to the selected article. |
| modifier | Modifier applied to the card. |