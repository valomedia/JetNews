//[JetNews](../../../index.md)/[com.example.jetnews.model](../index.md)/[Metadata](index.md)

# Metadata

[Android]\
@Serializable

data class [Metadata](index.md)(val author: [PostAuthor](../-post-author/index.md), val date: String, val readTimeMinutes: Int)

Byline and reading information displayed alongside an article.

## Constructors

| | |
|---|---|
| [Metadata](-metadata.md) | [Android]<br>constructor(author: [PostAuthor](../-post-author/index.md), date: String, readTimeMinutes: Int)<br>Creates metadata from an author, display date, and reading-time estimate. |

## Properties

| Name | Summary |
|---|---|
| [author](author.md) | [Android]<br>val [author](author.md): [PostAuthor](../-post-author/index.md)<br>Author credited for the article. |
| [date](date.md) | [Android]<br>val [date](date.md): String<br>Display-ready publication date; no date parsing or formatting is performed. |
| [readTimeMinutes](read-time-minutes.md) | [Android]<br>val [readTimeMinutes](read-time-minutes.md): Int<br>Estimated reading duration in minutes. |