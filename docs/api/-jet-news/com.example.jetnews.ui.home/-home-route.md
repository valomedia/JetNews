//[JetNews](../../index.md)/[com.example.jetnews.ui.home](index.md)/[HomeRoute](-home-route.md)

# HomeRoute

[Android]\

@Composable

fun [HomeRoute](-home-route.md)(homeViewModel: [HomeViewModel](-home-view-model/index.md), isExpandedScreen: Boolean, openDrawer: () -&gt; Unit, snackbarHostState: SnackbarHostState = remember { SnackbarHostState() })

Displays the Home route.

Note: AAC ViewModels don't work with Compose Previews currently.

#### Parameters

Android

| | |
|---|---|
| homeViewModel | ViewModel that handles the business logic of this screen |
| isExpandedScreen | (state) whether the screen is expanded |
| openDrawer | (event) request opening the app drawer |
| snackbarHostState | (state) state for the Scaffold component on this screen |

[Android]\

@Composable

fun [HomeRoute](-home-route.md)(uiState: [HomeUiState](-home-ui-state/index.md), isExpandedScreen: Boolean, onToggleFavorite: (String) -&gt; Unit, onSelectPost: (String) -&gt; Unit, onRefreshPosts: () -&gt; Unit, onErrorDismiss: (Long) -&gt; Unit, onInteractWithFeed: () -&gt; Unit, onInteractWithArticleDetails: (String) -&gt; Unit, onSearchInputChanged: (String) -&gt; Unit, openDrawer: () -&gt; Unit, snackbarHostState: SnackbarHostState)

Displays the Home route.

This composable is not coupled to any specific state management.

#### Parameters

Android

| | |
|---|---|
| uiState | (state) the data to show on the screen |
| isExpandedScreen | (state) whether the screen is expanded |
| onToggleFavorite | (event) toggles favorite for a post |
| onSelectPost | (event) indicate that a post was selected |
| onRefreshPosts | (event) request a refresh of posts |
| onErrorDismiss | (event) error message was shown |
| onInteractWithFeed | (event) indicate that the feed was interacted with |
| onInteractWithArticleDetails | (event) report interaction with the article identified by ID |
| onSearchInputChanged | (event) report the updated search field text |
| openDrawer | (event) request opening the app drawer |
| snackbarHostState | (state) state for the Scaffold component on this screen |