//[JetNews](../../../index.md)/[com.example.jetnews.model](../index.md)/[Paragraph](index.md)

# Paragraph

[Android]\
@Serializable

data class [Paragraph](index.md)(val type: [ParagraphType](../-paragraph-type/index.md), val text: String, val markups: List&lt;[Markup](../-markup/index.md)&gt; = emptyList())

A block of article text with a paragraph style and optional inline formatting.

## Constructors

| | |
|---|---|
| [Paragraph](-paragraph.md) | [Android]<br>constructor(type: [ParagraphType](../-paragraph-type/index.md), text: String, markups: List&lt;[Markup](../-markup/index.md)&gt; = emptyList())<br>Creates a paragraph with markup ranges relative to its text. |

## Properties

| Name | Summary |
|---|---|
| [markups](markups.md) | [Android]<br>val [markups](markups.md): List&lt;[Markup](../-markup/index.md)&gt;<br>Inline formatting ranges within [text](text.md), empty for unformatted text. |
| [text](text.md) | [Android]<br>val [text](text.md): String<br>Plain text of the paragraph, including any line breaks. |
| [type](type.md) | [Android]<br>val [type](type.md): [ParagraphType](../-paragraph-type/index.md)<br>Block-level presentation style. |