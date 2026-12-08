//[JetNews](../../../index.md)/[com.example.jetnews.data.interests](../index.md)/[InterestsRepository](index.md)

# InterestsRepository

interface [InterestsRepository](index.md)

Interface to the Interests data layer.

#### Inheritors

| |
|---|
| [FakeInterestsRepository](../../com.example.jetnews.data.interests.impl/-fake-interests-repository/index.md) |

## Functions

| Name | Summary |
|---|---|
| [getPeople](get-people.md) | [Android]<br>abstract suspend fun [getPeople](get-people.md)(): [Result](../../com.example.jetnews.data/-result/index.md)&lt;List&lt;String&gt;&gt;<br>Get list of people. |
| [getPublications](get-publications.md) | [Android]<br>abstract suspend fun [getPublications](get-publications.md)(): [Result](../../com.example.jetnews.data/-result/index.md)&lt;List&lt;String&gt;&gt;<br>Get list of publications. |
| [getTopics](get-topics.md) | [Android]<br>abstract suspend fun [getTopics](get-topics.md)(): [Result](../../com.example.jetnews.data/-result/index.md)&lt;List&lt;[InterestSection](../-interest-section/index.md)&gt;&gt;<br>Get relevant topics to the user. |
| [observePeopleSelected](observe-people-selected.md) | [Android]<br>abstract fun [observePeopleSelected](observe-people-selected.md)(): Flow&lt;Set&lt;String&gt;&gt;<br>Currently selected people |
| [observePublicationSelected](observe-publication-selected.md) | [Android]<br>abstract fun [observePublicationSelected](observe-publication-selected.md)(): Flow&lt;Set&lt;String&gt;&gt;<br>Currently selected publications |
| [observeTopicsSelected](observe-topics-selected.md) | [Android]<br>abstract fun [observeTopicsSelected](observe-topics-selected.md)(): Flow&lt;Set&lt;[TopicSelection](../-topic-selection/index.md)&gt;&gt;<br>Currently selected topics |
| [togglePersonSelected](toggle-person-selected.md) | [Android]<br>abstract suspend fun [togglePersonSelected](toggle-person-selected.md)(person: String)<br>Toggle between selected and unselected for a person. |
| [togglePublicationSelected](toggle-publication-selected.md) | [Android]<br>abstract suspend fun [togglePublicationSelected](toggle-publication-selected.md)(publication: String)<br>Toggle between selected and unselected for a publication. |
| [toggleTopicSelection](toggle-topic-selection.md) | [Android]<br>abstract suspend fun [toggleTopicSelection](toggle-topic-selection.md)(topic: [TopicSelection](../-topic-selection/index.md))<br>Toggle between selected and unselected for a topic within its section. |