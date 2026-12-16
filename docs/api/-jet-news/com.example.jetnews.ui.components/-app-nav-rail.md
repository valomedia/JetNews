//[JetNews](../../index.md)/[com.example.jetnews.ui.components](index.md)/[AppNavRail](-app-nav-rail.md)

# AppNavRail

[Android]\

@Composable

fun [AppNavRail](-app-nav-rail.md)(currentRoute: String, navigateToHome: () -&gt; Unit, navigateToInterests: () -&gt; Unit, modifier: Modifier = Modifier)

Displays the Jetnews logo and navigation items for the home and interests destinations. Only the selected destination shows its label.

#### Parameters

Android

| | |
|---|---|
| currentRoute | Route used to determine the selected navigation item. |
| navigateToHome | Requests navigation to the home destination. |
| navigateToInterests | Requests navigation to the interests destination. |
| modifier | Modifier applied to the navigation rail. |