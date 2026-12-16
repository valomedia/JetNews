//[JetNews](../../../index.md)/[com.example.jetnews.model](../index.md)/[MarkupType](index.md)

# MarkupType

[Android]\
@Serializable

enum class [MarkupType](index.md) : Enum&lt;[MarkupType](index.md)&gt; 

Inline styles supported by article [Markup](../-markup/index.md) ranges.

## Entries

| | |
|---|---|
| [Link](-link/index.md) | [Android]<br>@SerialName(value = &quot;link&quot;)<br>[Link](-link/index.md)<br>Text representing a hyperlink, whose optional target is stored in [Markup.href](../-markup/href.md). |
| [Code](-code/index.md) | [Android]<br>@SerialName(value = &quot;code&quot;)<br>[Code](-code/index.md)<br>Inline source code, distinct from a whole [ParagraphType.CodeBlock](../-paragraph-type/-code-block/index.md). |
| [Italic](-italic/index.md) | [Android]<br>@SerialName(value = &quot;italic&quot;)<br>[Italic](-italic/index.md)<br>Text emphasized with an italic style. |
| [Bold](-bold/index.md) | [Android]<br>@SerialName(value = &quot;bold&quot;)<br>[Bold](-bold/index.md)<br>Text emphasized with a bold weight. |

## Companion properties

| Name | Summary |
|---|---|
| [entries](entries.md) | [Android]<br>val [entries](entries.md): EnumEntries&lt;[MarkupType](index.md)&gt;<br>Returns an immutable kotlin.enums.EnumEntries list containing the constants of this enum type, in the order they're declared. |

## Companion functions

| Name | Summary |
|---|---|
| [valueOf](value-of.md) | [Android]<br>fun [valueOf](value-of.md)(value: String): [MarkupType](index.md)<br>Returns the enum constant of this type with the specified name. The string must match exactly an identifier used to declare an enum constant in this type. (Extraneous whitespace characters are not permitted.) |
| [values](values.md) | [Android]<br>fun [values](values.md)(): Array&lt;[MarkupType](index.md)&gt;<br>Returns an array containing the constants of this enum type, in the order they're declared. |