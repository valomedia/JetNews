//[JetNews](../../../index.md)/[com.example.jetnews.model](../index.md)/[Markup](index.md)

# Markup

[Android]\
@Serializable

data class [Markup](index.md)(val type: [MarkupType](../-markup-type/index.md), val start: Int, val end: Int, val href: String? = null)

Inline formatting over a start-inclusive, end-exclusive range of [Paragraph.text](../-paragraph/text.md). Offsets and link targets are stored without validation.

## Constructors

| | |
|---|---|
| [Markup](-markup.md) | [Android]<br>constructor(type: [MarkupType](../-markup-type/index.md), start: Int, end: Int, href: String? = null)<br>Creates a formatting range with an optional link target. |

## Properties

| Name | Summary |
|---|---|
| [end](end.md) | [Android]<br>val [end](end.md): Int<br>Zero-based UTF-16 offset immediately after the last included character. |
| [href](href.md) | [Android]<br>val [href](href.md): String?<br>Optional target URL for [MarkupType.Link](../-markup-type/-link/index.md); may be `null` even for link markup. |
| [start](start.md) | [Android]<br>val [start](start.md): Int<br>Zero-based UTF-16 offset of the first included character. |
| [type](type.md) | [Android]<br>val [type](type.md): [MarkupType](../-markup-type/index.md)<br>Inline style applied to the range. |

## Functions

| Name | Summary |
|---|---|
| [toAnnotatedStringItem](../../com.example.jetnews.ui.article/to-annotated-string-item.md) | [Android]<br>fun [Markup](index.md).[toAnnotatedStringItem](../../com.example.jetnews.ui.article/to-annotated-string-item.md)(typography: Typography, codeBlockBackground: Color): AnnotatedString.Range&lt;SpanStyle&gt;<br>Converts markup into a styled text range using its start and end offsets. Link markup is underlined without adding a clickable link annotation. |