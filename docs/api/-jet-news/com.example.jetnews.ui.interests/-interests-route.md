//[JetNews](../../index.md)/[com.example.jetnews.ui.interests](index.md)/[InterestsRoute](-interests-route.md)

# InterestsRoute

[Android]\

@Composable

fun [InterestsRoute](-interests-route.md)(interestsViewModel: [InterestsViewModel](-interests-view-model/index.md), isExpandedScreen: Boolean, openDrawer: () -&gt; Unit, snackbarHostState: SnackbarHostState = remember { SnackbarHostState() })

Stateful composable that displays the Navigation route for the Interests screen.

#### Parameters

Android

| | |
|---|---|
| interestsViewModel | ViewModel that handles the business logic of this screen |
| isExpandedScreen | (state) true if the screen is expanded |
| openDrawer | (event) request opening the app drawer |
| snackbarHostState | (state) state for screen snackbar host |