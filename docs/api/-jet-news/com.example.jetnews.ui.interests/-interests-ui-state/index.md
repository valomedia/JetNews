//[JetNews](../../../index.md)/[com.example.jetnews.ui.interests](../index.md)/[InterestsUiState](index.md)

# InterestsUiState

[Android]\
data class [InterestsUiState](index.md)(val topics: List&lt;[InterestSection](../../com.example.jetnews.data.interests/-interest-section/index.md)&gt; = emptyList(), val people: List&lt;String&gt; = emptyList(), val publications: List&lt;String&gt; = emptyList(), val loading: Boolean = false)

Available interests and loading state for the Interests screen.

## Constructors

| | |
|---|---|
| [InterestsUiState](-interests-ui-state.md) | [Android]<br>constructor(topics: List&lt;[InterestSection](../../com.example.jetnews.data.interests/-interest-section/index.md)&gt; = emptyList(), people: List&lt;String&gt; = emptyList(), publications: List&lt;String&gt; = emptyList(), loading: Boolean = false)<br>Creates a snapshot of the available interests and loading status. |

## Properties

| Name | Summary |
|---|---|
| [loading](loading.md) | [Android]<br>val [loading](loading.md): Boolean<br>Whether the available interests are being fetched. |
| [people](people.md) | [Android]<br>val [people](people.md): List&lt;String&gt;<br>People available to follow. |
| [publications](publications.md) | [Android]<br>val [publications](publications.md): List&lt;String&gt;<br>Publications available to follow. |
| [topics](topics.md) | [Android]<br>val [topics](topics.md): List&lt;[InterestSection](../../com.example.jetnews.data.interests/-interest-section/index.md)&gt;<br>Available topics grouped by interest section. |