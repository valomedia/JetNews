//[JetNews](../../index.md)/[com.example.jetnews.ui](index.md)

# Package-level declarations

## Types

| Name | Summary |
|---|---|
| [JetnewsDestinations](-jetnews-destinations/index.md) | [Android]<br>object [JetnewsDestinations](-jetnews-destinations/index.md)<br>Destinations used in the [JetnewsApp](-jetnews-app.md). |
| [JetnewsNavigationActions](-jetnews-navigation-actions/index.md) | [Android]<br>class [JetnewsNavigationActions](-jetnews-navigation-actions/index.md)(navController: NavHostController)<br>Models the navigation actions in the app. Destination changes save and restore back-stack state without duplicating the top destination. |
| [MainActivity](-main-activity/index.md) | [Android]<br>class [MainActivity](-main-activity/index.md) : ComponentActivity<br>Android entry activity that hosts the adaptive, edge-to-edge JetNews Compose UI. |

## Properties

| Name | Summary |
|---|---|
| [POST_ID](-p-o-s-t_-i-d.md) | [Android]<br>const val [POST_ID](-p-o-s-t_-i-d.md): String<br>Navigation argument and deep-link query key for a preselected home-screen post. |

## Functions

| Name | Summary |
|---|---|
| [AppDrawer](-app-drawer.md) | [Android]<br>@Composable<br>fun [AppDrawer](-app-drawer.md)(currentRoute: String, navigateToHome: () -&gt; Unit, navigateToInterests: () -&gt; Unit, closeDrawer: () -&gt; Unit, modifier: Modifier = Modifier)<br>Displays the JetNews navigation drawer with home and interests destinations. Selecting a destination invokes its navigation callback and then closes the drawer. |
| [JetnewsApp](-jetnews-app.md) | [Android]<br>@Composable<br>fun [JetnewsApp](-jetnews-app.md)(appContainer: [AppContainer](../com.example.jetnews.data/-app-container/index.md), widthSizeClass: WindowWidthSizeClass)<br>Composes the themed app, its navigation graph, and adaptive destination controls. Expanded windows use a navigation rail instead of an interactive drawer. |
| [JetnewsNavGraph](-jetnews-nav-graph.md) | [Android]<br>@Composable<br>fun [JetnewsNavGraph](-jetnews-nav-graph.md)(appContainer: [AppContainer](../com.example.jetnews.data/-app-container/index.md), isExpandedScreen: Boolean, modifier: Modifier = Modifier, navController: NavHostController = rememberNavController(), openDrawer: () -&gt; Unit = {}, startDestination: String = JetnewsDestinations.HOME_ROUTE)<br>Hosts home and interests destinations and creates their repository-backed view models. Home deep links can preselect an article using the [POST_ID](-p-o-s-t_-i-d.md) argument. |
| [PreviewAppDrawer](-preview-app-drawer.md) | [Android]<br>@Preview(name = &quot;Drawer contents&quot;)<br>@Preview(name = &quot;Drawer contents (dark)&quot;, uiMode = 32)<br>@Composable<br>fun [PreviewAppDrawer](-preview-app-drawer.md)()<br>Previews the navigation drawer with home selected in light and dark themes. |