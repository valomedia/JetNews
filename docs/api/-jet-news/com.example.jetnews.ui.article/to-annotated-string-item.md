//[JetNews](../../index.md)/[com.example.jetnews.ui.article](index.md)/[toAnnotatedStringItem](to-annotated-string-item.md)

# toAnnotatedStringItem

[Android]\
fun [Markup](../com.example.jetnews.model/-markup/index.md).[toAnnotatedStringItem](to-annotated-string-item.md)(typography: Typography, codeBlockBackground: Color): AnnotatedString.Range&lt;SpanStyle&gt;

Converts markup into a styled text range using its start and end offsets. Link markup is underlined without adding a clickable link annotation.

#### Receiver

The markup defining the style and text range.

#### Return

The span style over the markup's start-inclusive, end-exclusive range.

#### Parameters

Android

| | |
|---|---|
| typography | Typography whose body-large style supplies the base span style. |
| codeBlockBackground | Background color applied to inline code markup. |