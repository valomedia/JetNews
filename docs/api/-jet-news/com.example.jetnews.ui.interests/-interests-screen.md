//[JetNews](../../index.md)/[com.example.jetnews.ui.interests](index.md)/[InterestsScreen](-interests-screen.md)

# InterestsScreen

[Android]\

@Composable

fun [InterestsScreen](-interests-screen.md)(tabContent: List&lt;[TabContent](-tab-content/index.md)&gt;, currentSection: [Sections](-sections/index.md), isExpandedScreen: Boolean, onTabChange: ([Sections](-sections/index.md)) -&gt; Unit, openDrawer: () -&gt; Unit, snackbarHostState: SnackbarHostState)

Stateless interest screen displays the tabs specified in [tabContent](-interests-screen.md), adapting the UI to different screen sizes.

#### Parameters

Android

| | |
|---|---|
| tabContent | (slot) the tabs and their content to display on this screen. Must be a non-empty list; tabs are displayed in the order specified by this list. |
| currentSection | (state) the current tab to display, must be in [tabContent](-interests-screen.md) |
| isExpandedScreen | (state) true if the screen is expanded |
| onTabChange | (event) request a change in [currentSection](-interests-screen.md) to another tab from [tabContent](-interests-screen.md) |
| openDrawer | (event) request opening the app drawer |
| snackbarHostState | (state) the state for the screen's Scaffold |