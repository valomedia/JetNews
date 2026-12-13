//[JetNews](../../index.md)/[com.example.jetnews.data.posts.impl](index.md)

# Package-level declarations

## Types

| Name | Summary |
|---|---|
| [BlockingFakePostsRepository](-blocking-fake-posts-repository/index.md) | [Android]<br>class [BlockingFakePostsRepository](-blocking-fake-posts-repository/index.md) : [PostsRepository](../com.example.jetnews.data.posts/-posts-repository/index.md)<br>Implementation of [PostsRepository](../com.example.jetnews.data.posts/-posts-repository/index.md) backed by hardcoded posts with drawable resources. No network requests are made; individual post lookups run on Dispatchers.IO. Favorites are stored only in memory for this repository instance. |
| [HttpPostsRepository](-http-posts-repository/index.md) | [Android]<br>class [HttpPostsRepository](-http-posts-repository/index.md) : [PostsRepository](../com.example.jetnews.data.posts/-posts-repository/index.md)<br>Implementation of [PostsRepository](../com.example.jetnews.data.posts/-posts-repository/index.md) that fetches a JSON feed over HTTP on Dispatchers.IO. Each fetch downloads the feed anew; favorites are stored only in memory for this instance. |

## Properties

| Name | Summary |
|---|---|
| [androidstudioteam](androidstudioteam.md) | [Android]<br>val [androidstudioteam](androidstudioteam.md): [PostAuthor](../com.example.jetnews.model/-post-author/index.md)<br>Android Studio Team's author profile for the logo-redesign article. |
| [florina](florina.md) | [Android]<br>val [florina](florina.md): [PostAuthor](../com.example.jetnews.model/-post-author/index.md)<br>Florina Muntenescu's author profile shared by the Kotlin refactoring and collections articles. |
| [jose](jose.md) | [Android]<br>val [jose](jose.md): [PostAuthor](../com.example.jetnews.model/-post-author/index.md)<br>Jose Alcérreca's author profile for the locale-change and ViewModel article. |
| [manuel](manuel.md) | [Android]<br>val [manuel](manuel.md): [PostAuthor](../com.example.jetnews.model/-post-author/index.md)<br>Manuel Vivo's author profile for the Dagger and Kotlin article. |
| [paragraphsPost1](paragraphs-post1.md) | [Android]<br>val [paragraphsPost1](paragraphs-post1.md): List&lt;[Paragraph](../com.example.jetnews.model/-paragraph/index.md)&gt;<br>Ordered body paragraphs and inline markup for the module-path configuration article. |
| [paragraphsPost2](paragraphs-post2.md) | [Android]<br>val [paragraphsPost2](paragraphs-post2.md): List&lt;[Paragraph](../com.example.jetnews.model/-paragraph/index.md)&gt;<br>Ordered body paragraphs and inline markup for the Dagger and Kotlin article. |
| [paragraphsPost3](paragraphs-post3.md) | [Android]<br>val [paragraphsPost3](paragraphs-post3.md): List&lt;[Paragraph](../com.example.jetnews.model/-paragraph/index.md)&gt;<br>Ordered body paragraphs and inline markup for the idiomatic Kotlin refactoring article. |
| [paragraphsPost4](paragraphs-post4.md) | [Android]<br>val [paragraphsPost4](paragraphs-post4.md): List&lt;[Paragraph](../com.example.jetnews.model/-paragraph/index.md)&gt;<br>Ordered body paragraphs and inline markup for the locale-change and ViewModel article. |
| [paragraphsPost5](paragraphs-post5.md) | [Android]<br>val [paragraphsPost5](paragraphs-post5.md): List&lt;[Paragraph](../com.example.jetnews.model/-paragraph/index.md)&gt;<br>Ordered body paragraphs and inline markup comparing Kotlin collections and sequences. |
| [paragraphsPost6](paragraphs-post6.md) | [Android]<br>val [paragraphsPost6](paragraphs-post6.md): List&lt;[Paragraph](../com.example.jetnews.model/-paragraph/index.md)&gt;<br>Ordered body paragraphs and inline markup for the Android Studio logo-redesign case study. |
| [pietro](pietro.md) | [Android]<br>val [pietro](pietro.md): [PostAuthor](../com.example.jetnews.model/-post-author/index.md)<br>Pietro Maggi's author profile for the module-path configuration article. |
| [post1](post1.md) | [Android]<br>val [post1](post1.md): [Post](../com.example.jetnews.model/-post/index.md)<br>Sample article about configuring Android module paths, credited to [pietro](pietro.md). |
| [post2](post2.md) | [Android]<br>val [post2](post2.md): [Post](../com.example.jetnews.model/-post/index.md)<br>Sample article about Dagger gotchas and optimizations in Kotlin, credited to [manuel](manuel.md). |
| [post3](post3.md) | [Android]<br>val [post3](post3.md): [Post](../com.example.jetnews.model/-post/index.md)<br>Sample article about refactoring Java into idiomatic Kotlin, credited to [florina](florina.md). |
| [post4](post4.md) | [Android]<br>val [post4](post4.md): [Post](../com.example.jetnews.model/-post/index.md)<br>Sample article about locale changes and the AndroidViewModel antipattern, credited to [jose](jose.md). |
| [post5](post5.md) | [Android]<br>val [post5](post5.md): [Post](../com.example.jetnews.model/-post/index.md)<br>Sample article comparing eager collections and lazy sequences in Kotlin, credited to [florina](florina.md). |
| [post6](post6.md) | [Android]<br>val [post6](post6.md): [Post](../com.example.jetnews.model/-post/index.md)<br>Sample Android Studio logo-redesign case study, credited to [androidstudioteam](androidstudioteam.md). |
| [posts](posts.md) | [Android]<br>val [posts](posts.md): [PostsFeed](../com.example.jetnews.model/-posts-feed/index.md)<br>Sample feed used by the fake posts repository and UI previews. Groups the sample articles into highlighted, recommended, popular, and recent sections, with some articles reused or copied under distinct IDs across sections. |
| [publication](publication.md) | [Android]<br>val [publication](publication.md): [Publication](../com.example.jetnews.model/-publication/index.md)<br>Android Developers publication identity shared by the sample posts. |