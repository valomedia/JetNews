//[JetNews](../../../index.md)/[com.example.jetnews.model](../index.md)/[PostAuthor](index.md)

# PostAuthor

[Android]\
@Serializable

data class [PostAuthor](index.md)(val name: String, val url: String? = null)

The credited author of a post and an optional profile link.

## Constructors

| | |
|---|---|
| [PostAuthor](-post-author.md) | [Android]<br>constructor(name: String, url: String? = null)<br>Creates an author attribution with an optional profile URL. |

## Properties

| Name | Summary |
|---|---|
| [name](name.md) | [Android]<br>val [name](name.md): String<br>Author's display name. |
| [url](url.md) | [Android]<br>val [url](url.md): String?<br>Author's profile URL, or `null` when unavailable. |