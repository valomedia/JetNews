//[JetNews](../../index.md)/[com.example.jetnews.ui](index.md)/[AppDrawer](-app-drawer.md)

# AppDrawer

[Android]\

@Composable

fun [AppDrawer](-app-drawer.md)(currentRoute: String, navigateToHome: () -&gt; Unit, navigateToInterests: () -&gt; Unit, closeDrawer: () -&gt; Unit, modifier: Modifier = Modifier)

Displays the JetNews navigation drawer with home and interests destinations. Selecting a destination invokes its navigation callback and then closes the drawer.

#### Parameters

Android

| | |
|---|---|
| currentRoute | Route used to highlight the selected destination. |
| navigateToHome | Opens the home destination. |
| navigateToInterests | Opens the interests destination. |
| closeDrawer | Closes the drawer after a destination is selected. |
| modifier | Modifier applied to the drawer sheet. |