//[JetNews](../../index.md)/[com.example.jetnews.ui.components](index.md)

# Package-level declarations

## Functions

| Name | Summary |
|---|---|
| [AppNavRail](-app-nav-rail.md) | [Android]<br>@Composable<br>fun [AppNavRail](-app-nav-rail.md)(currentRoute: String, navigateToHome: () -&gt; Unit, navigateToInterests: () -&gt; Unit, modifier: Modifier = Modifier)<br>Displays the Jetnews logo and navigation items for the home and interests destinations. Only the selected destination shows its label. |
| [JetnewsSnackbarHost](-jetnews-snackbar-host.md) | [Android]<br>@Composable<br>fun [JetnewsSnackbarHost](-jetnews-snackbar-host.md)(hostState: SnackbarHostState, modifier: Modifier = Modifier, snackbar: @Composable(SnackbarData) -&gt; Unit = { Snackbar(it) })<br>A SnackbarHost configured for system bar insets and large screens. Aligns snackbars to the start and limits their width to 550 dp. |
| [PreviewAppNavRail](-preview-app-nav-rail.md) | [Android]<br>@Preview(name = &quot;Drawer contents&quot;)<br>@Preview(name = &quot;Drawer contents (dark)&quot;, uiMode = 32)<br>@Composable<br>fun [PreviewAppNavRail](-preview-app-nav-rail.md)()<br>Previews the navigation rail with home selected in light and dark themes. |