//[JetNews](../../index.md)/[com.example.jetnews.glance.ui](index.md)/[toPostLayout](to-post-layout.md)

# toPostLayout

[Android]\
fun DpSize.[toPostLayout](to-post-layout.md)(): [PostLayout](-post-layout/index.md)

Chooses an article layout using only the available widget width. Widths up to 300 dp use [PostLayout.VERTICAL](-post-layout/-v-e-r-t-i-c-a-l/index.md), widths above 300 dp through 700 dp use [PostLayout.HORIZONTAL_SMALL](-post-layout/-h-o-r-i-z-o-n-t-a-l_-s-m-a-l-l/index.md), and wider widgets use [PostLayout.HORIZONTAL_LARGE](-post-layout/-h-o-r-i-z-o-n-t-a-l_-l-a-r-g-e/index.md).

#### Receiver

Available widget dimensions; height does not affect the selection.

#### Return

The article arrangement for the available width.