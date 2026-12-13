//[JetNews](../../../index.md)/[com.example.jetnews.model](../index.md)/[Post](index.md)

# Post

[Android]\
@Serializable

data class [Post](index.md)(val id: String, val title: String, val subtitle: String? = null, val url: String, val publication: [Publication](../-publication/index.md)? = null, val metadata: [Metadata](../-metadata/index.md), val paragraphs: List&lt;[Paragraph](../-paragraph/index.md)&gt; = emptyList(), val imageUrl: String, val imageThumbUrl: String, @DrawableResval imageId: Int = R.drawable.post_6, @DrawableResval imageThumbId: Int = R.drawable.post_6_thumb)

An article with display metadata, body paragraphs, and remote and local image references.

## Constructors

| | |
|---|---|
| [Post](-post.md) | [Android]<br>constructor(id: String, title: String, subtitle: String? = null, url: String, publication: [Publication](../-publication/index.md)? = null, metadata: [Metadata](../-metadata/index.md), paragraphs: List&lt;[Paragraph](../-paragraph/index.md)&gt; = emptyList(), imageUrl: String, imageThumbUrl: String, @DrawableResimageId: Int = R.drawable.post_6, @DrawableResimageThumbId: Int = R.drawable.post_6_thumb)<br>Creates a post from its content and presentation metadata. |

## Properties

| Name | Summary |
|---|---|
| [id](id.md) | [Android]<br>val [id](id.md): String<br>Identifier used to look up the post and track favorites. |
| [imageId](image-id.md) | [Android]<br>@DrawableRes<br>val [imageId](image-id.md): Int<br>Local full-size drawable resource, defaulting to the sixth sample post's image. |
| [imageThumbId](image-thumb-id.md) | [Android]<br>@DrawableRes<br>val [imageThumbId](image-thumb-id.md): Int<br>Local thumbnail drawable resource, defaulting to the sixth sample thumbnail. |
| [imageThumbUrl](image-thumb-url.md) | [Android]<br>val [imageThumbUrl](image-thumb-url.md): String<br>URL of the article's thumbnail image. |
| [imageUrl](image-url.md) | [Android]<br>val [imageUrl](image-url.md): String<br>URL of the article's full-size image. |
| [metadata](metadata.md) | [Android]<br>val [metadata](metadata.md): [Metadata](../-metadata/index.md)<br>Author, display date, and estimated reading time. |
| [paragraphs](paragraphs.md) | [Android]<br>val [paragraphs](paragraphs.md): List&lt;[Paragraph](../-paragraph/index.md)&gt;<br>Ordered article body, empty when no body is supplied. |
| [publication](publication.md) | [Android]<br>val [publication](publication.md): [Publication](../-publication/index.md)?<br>Publishing organization, or `null` when unspecified. |
| [subtitle](subtitle.md) | [Android]<br>val [subtitle](subtitle.md): String?<br>Optional supporting headline, or `null` when absent. |
| [title](title.md) | [Android]<br>val [title](title.md): String<br>Headline displayed in the feed and article screen. |
| [url](url.md) | [Android]<br>val [url](url.md): String<br>URL of the original article used for sharing and opening in a browser. |