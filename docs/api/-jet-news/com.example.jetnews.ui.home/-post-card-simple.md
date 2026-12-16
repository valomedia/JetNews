//[JetNews](../../index.md)/[com.example.jetnews.ui.home](index.md)/[PostCardSimple](-post-card-simple.md)

# PostCardSimple

[Android]\

@Composable

fun [PostCardSimple](-post-card-simple.md)(post: [Post](../com.example.jetnews.model/-post/index.md), navigateToArticle: (String) -&gt; Unit, isFavorite: Boolean, onToggleFavorite: () -&gt; Unit)

Displays a compact article row with a bookmark button and an accessibility bookmark action.

#### Parameters

Android

| | |
|---|---|
| post | Article whose thumbnail, title and reading metadata are displayed. |
| navigateToArticle | Called with the post ID when the row is tapped. |
| isFavorite | Whether the article is bookmarked. |
| onToggleFavorite | Requests toggling the bookmark from the button or accessibility action. |