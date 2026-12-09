//[JetNews](../../index.md)/[com.example.jetnews.ui](index.md)/[JetnewsNavGraph](-jetnews-nav-graph.md)

# JetnewsNavGraph

[Android]\

@Composable

fun [JetnewsNavGraph](-jetnews-nav-graph.md)(appContainer: [AppContainer](../com.example.jetnews.data/-app-container/index.md), isExpandedScreen: Boolean, modifier: Modifier = Modifier, navController: NavHostController = rememberNavController(), openDrawer: () -&gt; Unit = {}, startDestination: String = JetnewsDestinations.HOME_ROUTE)

Hosts home and interests destinations and creates their repository-backed view models. Home deep links can preselect an article using the [POST_ID](-p-o-s-t_-i-d.md) argument.

#### Parameters

Android

| | |
|---|---|
| appContainer | Supplies the repositories required by each destination. |
| isExpandedScreen | Whether destinations should use an expanded layout. |
| modifier | Modifier applied to the navigation host. |
| navController | Controller used to navigate between destinations. |
| openDrawer | Opens the app navigation drawer from a destination. |
| startDestination | Route shown when the graph is first entered. |