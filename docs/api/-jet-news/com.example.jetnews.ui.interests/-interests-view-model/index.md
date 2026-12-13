//[JetNews](../../../index.md)/[com.example.jetnews.ui.interests](../index.md)/[InterestsViewModel](index.md)

# InterestsViewModel

class [InterestsViewModel](index.md)(interestsRepository: [InterestsRepository](../../com.example.jetnews.data.interests/-interests-repository/index.md)) : ViewModel

Loads available interests and exposes selection state for the Interests screen.

#### Parameters

Android

| | |
|---|---|
| interestsRepository | Repository used to load interests and observe or update selections. |

## Constructors

| | |
|---|---|
| [InterestsViewModel](-interests-view-model.md) | [Android]<br>constructor(interestsRepository: [InterestsRepository](../../com.example.jetnews.data.interests/-interests-repository/index.md))<br>Creates the view model and starts loading topics, people, and publications. |

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [Android]<br>object [Companion](-companion/index.md)<br>Provides factories for [InterestsViewModel](index.md) with an [InterestsRepository](../../com.example.jetnews.data.interests/-interests-repository/index.md) dependency. |

## Properties

| Name | Summary |
|---|---|
| [selectedPeople](selected-people.md) | [Android]<br>val [selectedPeople](selected-people.md): StateFlow&lt;Set&lt;String&gt;&gt;<br>Selected people, shared while subscribed and initially empty. |
| [selectedPublications](selected-publications.md) | [Android]<br>val [selectedPublications](selected-publications.md): StateFlow&lt;Set&lt;String&gt;&gt;<br>Selected publications, shared while subscribed and initially empty. |
| [selectedTopics](selected-topics.md) | [Android]<br>val [selectedTopics](selected-topics.md): StateFlow&lt;Set&lt;[TopicSelection](../../com.example.jetnews.data.interests/-topic-selection/index.md)&gt;&gt;<br>Selected topics, shared while subscribed and initially empty. |
| [uiState](ui-state.md) | [Android]<br>val [uiState](ui-state.md): StateFlow&lt;[InterestsUiState](../-interests-ui-state/index.md)&gt;<br>Available interests and the current loading status as read-only state. |

## Functions

| Name | Summary |
|---|---|
| [togglePersonSelected](toggle-person-selected.md) | [Android]<br>fun [togglePersonSelected](toggle-person-selected.md)(person: String)<br>Toggles [person](toggle-person-selected.md) in the repository from a view-model coroutine. |
| [togglePublicationSelected](toggle-publication-selected.md) | [Android]<br>fun [togglePublicationSelected](toggle-publication-selected.md)(publication: String)<br>Toggles [publication](toggle-publication-selected.md) in the repository from a view-model coroutine. |
| [toggleTopicSelection](toggle-topic-selection.md) | [Android]<br>fun [toggleTopicSelection](toggle-topic-selection.md)(topic: [TopicSelection](../../com.example.jetnews.data.interests/-topic-selection/index.md))<br>Toggles [topic](toggle-topic-selection.md) in the repository from a view-model coroutine. |