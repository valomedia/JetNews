//[JetNews](../../index.md)/[com.example.jetnews.ui.home](index.md)/[HomeFeedWithArticleDetailsScreen](-home-feed-with-article-details-screen.md)

# HomeFeedWithArticleDetailsScreen

[Android]\

@Composable

fun [HomeFeedWithArticleDetailsScreen](-home-feed-with-article-details-screen.md)(uiState: [HomeUiState](-home-ui-state/index.md), showTopAppBar: Boolean, onToggleFavorite: (String) -&gt; Unit, onSelectPost: (String) -&gt; Unit, onRefreshPosts: () -&gt; Unit, onErrorDismiss: (Long) -&gt; Unit, onInteractWithList: () -&gt; Unit, onInteractWithDetail: (String) -&gt; Unit, openDrawer: () -&gt; Unit, homeListLazyListState: LazyListState, articleDetailLazyListStates: Map&lt;String, LazyListState&gt;, snackbarHostState: SnackbarHostState, modifier: Modifier = Modifier, onSearchInputChanged: (String) -&gt; Unit)

Displays the home feed alongside the selected article's details. Includes loading, refresh and error handling for the feed.

#### Parameters

Android

| | |
|---|---|
| uiState | Feed, selected article, bookmarks, search text and loading or error state. |
| showTopAppBar | Whether to show the top app bar instead of the expanded search field. |
| onToggleFavorite | Requests toggling the bookmark for a post ID. |
| onSelectPost | Reports the ID of a tapped article. |
| onRefreshPosts | Requests reloading the feed. |
| onErrorDismiss | Reports the ID of an error whose snackbar has been dismissed. |
| onInteractWithList | Reports pointer input in the feed. |
| onInteractWithDetail | Reports pointer input with the displayed article's ID. |
| openDrawer | Requests opening the navigation drawer. |
| homeListLazyListState | Scroll state for the feed. |
| articleDetailLazyListStates | Scroll states keyed by every selectable article's ID. |
| snackbarHostState | Host state used to show errors and retry actions. |
| modifier | Modifier applied to the screen scaffold. |
| onSearchInputChanged | Reports edited search text or an empty string on search submission. |