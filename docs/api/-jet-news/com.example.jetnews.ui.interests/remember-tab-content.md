//[JetNews](../../index.md)/[com.example.jetnews.ui.interests](index.md)/[rememberTabContent](remember-tab-content.md)

# rememberTabContent

[Android]\

@Composable

fun [rememberTabContent](remember-tab-content.md)(interestsViewModel: [InterestsViewModel](-interests-view-model/index.md)): List&lt;[TabContent](-tab-content/index.md)&gt;

Builds content for each tab on the Interests screen using lifecycle-aware state from [InterestsViewModel](-interests-view-model/index.md). Each tab forwards selection changes to the view model.

#### Return

Tab content ordered as topics, people, and publications.

#### Parameters

Android

| | |
|---|---|
| interestsViewModel | Source of available interests and current selections. |