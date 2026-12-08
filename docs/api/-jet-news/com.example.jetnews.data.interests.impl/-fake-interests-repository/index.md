//[JetNews](../../../index.md)/[com.example.jetnews.data.interests.impl](../index.md)/[FakeInterestsRepository](index.md)

# FakeInterestsRepository

[Android]\
class [FakeInterestsRepository](index.md) : [InterestsRepository](../../com.example.jetnews.data.interests/-interests-repository/index.md)

Implementation of [InterestsRepository](../../com.example.jetnews.data.interests/-interests-repository/index.md) that returns a hardcoded list of topics, people and publications synchronously. Selections are stored only in memory for this repository instance.

## Constructors

| | |
|---|---|
| [FakeInterestsRepository](-fake-interests-repository.md) | [Android]<br>constructor()<br>Creates a sample interests repository with no selected interests. |

## Functions

| Name | Summary |
|---|---|
| [getPeople](get-people.md) | [Android]<br>open suspend override fun [getPeople](get-people.md)(): [Result](../../com.example.jetnews.data/-result/index.md)&lt;List&lt;String&gt;&gt;<br>Returns the sample list of people without performing I/O. |
| [getPublications](get-publications.md) | [Android]<br>open suspend override fun [getPublications](get-publications.md)(): [Result](../../com.example.jetnews.data/-result/index.md)&lt;List&lt;String&gt;&gt;<br>Returns the sample publication names without performing I/O. |
| [getTopics](get-topics.md) | [Android]<br>open suspend override fun [getTopics](get-topics.md)(): [Result](../../com.example.jetnews.data/-result/index.md)&lt;List&lt;[InterestSection](../../com.example.jetnews.data.interests/-interest-section/index.md)&gt;&gt;<br>Returns the sample topic sections without performing I/O. |
| [observePeopleSelected](observe-people-selected.md) | [Android]<br>open override fun [observePeopleSelected](observe-people-selected.md)(): Flow&lt;Set&lt;String&gt;&gt;<br>Observes the current in-memory person selections, initially an empty set. |
| [observePublicationSelected](observe-publication-selected.md) | [Android]<br>open override fun [observePublicationSelected](observe-publication-selected.md)(): Flow&lt;Set&lt;String&gt;&gt;<br>Observes the current in-memory publication selections, initially an empty set. |
| [observeTopicsSelected](observe-topics-selected.md) | [Android]<br>open override fun [observeTopicsSelected](observe-topics-selected.md)(): Flow&lt;Set&lt;[TopicSelection](../../com.example.jetnews.data.interests/-topic-selection/index.md)&gt;&gt;<br>Observes the current in-memory topic selections, initially an empty set. |
| [togglePersonSelected](toggle-person-selected.md) | [Android]<br>open suspend override fun [togglePersonSelected](toggle-person-selected.md)(person: String)<br>Adds an unselected person to the in-memory selection or removes a selected person. |
| [togglePublicationSelected](toggle-publication-selected.md) | [Android]<br>open suspend override fun [togglePublicationSelected](toggle-publication-selected.md)(publication: String)<br>Adds an unselected publication to the in-memory selection or removes a selected publication. |
| [toggleTopicSelection](toggle-topic-selection.md) | [Android]<br>open suspend override fun [toggleTopicSelection](toggle-topic-selection.md)(topic: [TopicSelection](../../com.example.jetnews.data.interests/-topic-selection/index.md))<br>Adds an unselected topic to the in-memory selection or removes a selected topic. |