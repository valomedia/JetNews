//[JetNews](../../../index.md)/[com.example.jetnews.ui.interests](../index.md)/[TabContent](index.md)

# TabContent

[Android]\
class [TabContent](index.md)(val section: [Sections](../-sections/index.md), val content: @Composable() -&gt; Unit)

Encapsulates a tab and its content as a single object.

This avoids passing several parameters per tab from the stateful composable to the composable that displays the current tab.

## Constructors

| | |
|---|---|
| [TabContent](-tab-content.md) | [Android]<br>constructor(section: [Sections](../-sections/index.md), content: @Composable() -&gt; Unit)<br>Associates a section with the composable that renders its content. |

## Properties

| Name | Summary |
|---|---|
| [content](content.md) | [Android]<br>val [content](content.md): @Composable() -&gt; Unit<br>Composable that renders the tab's content. |
| [section](section.md) | [Android]<br>val [section](section.md): [Sections](../-sections/index.md)<br>The tab that this content is for. |