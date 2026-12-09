//[JetNews](../../index.md)/[com.example.jetnews.model](index.md)

# Package-level declarations

## Types

| Name | Summary |
|---|---|
| [Markup](-markup/index.md) | [Android]<br>@Serializable<br>data class [Markup](-markup/index.md)(val type: [MarkupType](-markup-type/index.md), val start: Int, val end: Int, val href: String? = null)<br>Inline formatting over a start-inclusive, end-exclusive range of [Paragraph.text](-paragraph/text.md). Offsets and link targets are stored without validation. |
| [MarkupType](-markup-type/index.md) | [Android]<br>@Serializable<br>enum class [MarkupType](-markup-type/index.md) : Enum&lt;[MarkupType](-markup-type/index.md)&gt; <br>Inline styles supported by article [Markup](-markup/index.md) ranges. |
| [Metadata](-metadata/index.md) | [Android]<br>@Serializable<br>data class [Metadata](-metadata/index.md)(val author: [PostAuthor](-post-author/index.md), val date: String, val readTimeMinutes: Int)<br>Byline and reading information displayed alongside an article. |
| [Paragraph](-paragraph/index.md) | [Android]<br>@Serializable<br>data class [Paragraph](-paragraph/index.md)(val type: [ParagraphType](-paragraph-type/index.md), val text: String, val markups: List&lt;[Markup](-markup/index.md)&gt; = emptyList())<br>A block of article text with a paragraph style and optional inline formatting. |
| [ParagraphType](-paragraph-type/index.md) | [Android]<br>@Serializable<br>enum class [ParagraphType](-paragraph-type/index.md) : Enum&lt;[ParagraphType](-paragraph-type/index.md)&gt; <br>Block-level roles used to choose the layout and typography of article paragraphs. |
| [Post](-post/index.md) | [Android]<br>@Serializable<br>data class [Post](-post/index.md)(val id: String, val title: String, val subtitle: String? = null, val url: String, val publication: [Publication](-publication/index.md)? = null, val metadata: [Metadata](-metadata/index.md), val paragraphs: List&lt;[Paragraph](-paragraph/index.md)&gt; = emptyList(), val imageUrl: String, val imageThumbUrl: String, @DrawableResval imageId: Int = R.drawable.post_6, @DrawableResval imageThumbId: Int = R.drawable.post_6_thumb)<br>An article with display metadata, body paragraphs, and remote and local image references. |
| [PostAuthor](-post-author/index.md) | [Android]<br>@Serializable<br>data class [PostAuthor](-post-author/index.md)(val name: String, val url: String? = null)<br>The credited author of a post and an optional profile link. |
| [PostsFeed](-posts-feed/index.md) | [Android]<br>@Serializable<br>data class [PostsFeed](-posts-feed/index.md)(val highlightedPost: [Post](-post/index.md), val recommendedPosts: List&lt;[Post](-post/index.md)&gt;, val popularPosts: List&lt;[Post](-post/index.md)&gt;, val recentPosts: List&lt;[Post](-post/index.md)&gt;)<br>A container of [Post](-post/index.md)s, partitioned into different categories. A post may appear in more than one category. |
| [Publication](-publication/index.md) | [Android]<br>@Serializable<br>data class [Publication](-publication/index.md)(val name: String, val logoUrl: String)<br>The publishing organization associated with a post. |