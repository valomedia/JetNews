//[JetNews](../../../index.md)/[com.example.jetnews.model](../index.md)/[ParagraphType](index.md)

# ParagraphType

[Android]\
@Serializable

enum class [ParagraphType](index.md) : Enum&lt;[ParagraphType](index.md)&gt; 

Block-level roles used to choose the layout and typography of article paragraphs.

## Entries

| | |
|---|---|
| [Title](-title/index.md) | [Android]<br>@SerialName(value = &quot;title&quot;)<br>[Title](-title/index.md)<br>A top-level article title. |
| [Caption](-caption/index.md) | [Android]<br>@SerialName(value = &quot;caption&quot;)<br>[Caption](-caption/index.md)<br>Supporting caption text for article content. |
| [Header](-header/index.md) | [Android]<br>@SerialName(value = &quot;header&quot;)<br>[Header](-header/index.md)<br>A heading introducing an article section. |
| [Subhead](-subhead/index.md) | [Android]<br>@SerialName(value = &quot;subhead&quot;)<br>[Subhead](-subhead/index.md)<br>A subordinate heading within an article section. |
| [Text](-text/index.md) | [Android]<br>@SerialName(value = &quot;text&quot;)<br>[Text](-text/index.md)<br>A normal body-text paragraph. |
| [CodeBlock](-code-block/index.md) | [Android]<br>@SerialName(value = &quot;code-block&quot;)<br>[CodeBlock](-code-block/index.md)<br>A standalone block of source code. |
| [Quote](-quote/index.md) | [Android]<br>@SerialName(value = &quot;quote&quot;)<br>[Quote](-quote/index.md)<br>A quoted passage distinguished from ordinary body text. |
| [Bullet](-bullet/index.md) | [Android]<br>@SerialName(value = &quot;bullet&quot;)<br>[Bullet](-bullet/index.md)<br>One item in a bulleted list. |

## Companion properties

| Name | Summary |
|---|---|
| [entries](entries.md) | [Android]<br>val [entries](entries.md): EnumEntries&lt;[ParagraphType](index.md)&gt;<br>Returns an immutable kotlin.enums.EnumEntries list containing the constants of this enum type, in the order they're declared. |

## Companion functions

| Name | Summary |
|---|---|
| [valueOf](value-of.md) | [Android]<br>fun [valueOf](value-of.md)(value: String): [ParagraphType](index.md)<br>Returns the enum constant of this type with the specified name. The string must match exactly an identifier used to declare an enum constant in this type. (Extraneous whitespace characters are not permitted.) |
| [values](values.md) | [Android]<br>fun [values](values.md)(): Array&lt;[ParagraphType](index.md)&gt;<br>Returns an array containing the constants of this enum type, in the order they're declared. |