//[JetNews](../../../index.md)/[com.example.jetnews.ui](../index.md)/[JetnewsNavigationActions](index.md)

# JetnewsNavigationActions

class [JetnewsNavigationActions](index.md)(navController: NavHostController)

Models the navigation actions in the app. Destination changes save and restore back-stack state without duplicating the top destination.

#### Parameters

Android

| | |
|---|---|
| navController | Controller whose back stack is updated by the callbacks. |

## Constructors

| | |
|---|---|
| [JetnewsNavigationActions](-jetnews-navigation-actions.md) | [Android]<br>constructor(navController: NavHostController)<br>Creates destination callbacks for navController. |

## Properties

| Name | Summary |
|---|---|
| [navigateToHome](navigate-to-home.md) | [Android]<br>val [navigateToHome](navigate-to-home.md): () -&gt; Unit<br>Opens home, restoring its saved state and avoiding duplicate top entries. |
| [navigateToInterests](navigate-to-interests.md) | [Android]<br>val [navigateToInterests](navigate-to-interests.md): () -&gt; Unit<br>Opens interests, restoring its saved state and avoiding duplicate top entries. |