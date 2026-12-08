//[JetNews](../../index.md)/[com.example.jetnews.ui.home](index.md)/[HomeFeedScreen](-home-feed-screen.md)

# HomeFeedScreen

[Android]\

@Composable

fun [HomeFeedScreen](-home-feed-screen.md)(uiState: [HomeUiState](-home-ui-state/index.md), showTopAppBar: Boolean, onToggleFavorite: (String) -&gt; Unit, onSelectPost: (String) -&gt; Unit, onRefreshPosts: () -&gt; Unit, onErrorDismiss: (Long) -&gt; Unit, openDrawer: () -&gt; Unit, homeListLazyListState: LazyListState, snackbarHostState: SnackbarHostState, modifier: Modifier = Modifier, searchInput: String = &quot;&quot;, onSearchInputChanged: (String) -&gt; Unit)

Displays only the home article feed with loading, refresh and error handling.

#### Parameters

Android

| | |
|---|---|
| uiState | Feed, bookmarks and loading or error state. |
| showTopAppBar | Whether to show the top app bar instead of the expanded search field. |
| onToggleFavorite | Requests toggling the bookmark for a post ID. |
| onSelectPost | Reports the ID of a tapped article. |
| onRefreshPosts | Requests reloading the feed. |
| onErrorDismiss | Reports the ID of an error whose snackbar has been dismissed. |
| openDrawer | Requests opening the navigation drawer. |
| homeListLazyListState | Scroll state for the feed. |
| snackbarHostState | Host state used to show errors and retry actions. |
| modifier | Modifier applied to the screen scaffold. |
| searchInput | Text shown in the expanded search field, separate from [uiState](-home-feed-screen.md). |
| onSearchInputChanged | Reports edited search text or an empty string on search submission. |