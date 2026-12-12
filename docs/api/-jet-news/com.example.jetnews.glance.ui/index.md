//[JetNews](../../index.md)/[com.example.jetnews.glance.ui](index.md)

# Package-level declarations

## Types

| Name | Summary |
|---|---|
| [DividerDefaults](-divider-defaults/index.md) | [Android]<br>object [DividerDefaults](-divider-defaults/index.md)<br>Default values for [Divider](-divider.md) |
| [JetnewsGlanceAppWidget](-jetnews-glance-app-widget/index.md) | [Android]<br>class [JetnewsGlanceAppWidget](-jetnews-glance-app-widget/index.md) : GlanceAppWidget<br>App widget showing the highlighted and recommended articles from the application's repository. Observes feed and bookmark changes and adapts article layouts to the widget width. |
| [PostLayout](-post-layout/index.md) | [Android]<br>enum class [PostLayout](-post-layout/index.md) : Enum&lt;[PostLayout](-post-layout/index.md)&gt; <br>Arrangements of an article's image, description, and bookmark control in the widget. |

## Functions

| Name | Summary |
|---|---|
| [BookmarkButton](-bookmark-button.md) | [Android]<br>@Composable<br>fun [BookmarkButton](-bookmark-button.md)(id: String, isBookmarked: Boolean, onToggleBookmark: (String) -&gt; Unit)<br>Displays a bookmark icon that requests a bookmark-state toggle when tapped. The caller is responsible for updating and supplying the bookmark state. |
| [Divider](-divider.md) | [Android]<br>@Composable<br>fun [Divider](-divider.md)(thickness: Dp = DividerDefaults.Thickness, color: ColorProvider = DividerDefaults.color)<br>A thin line that groups content in lists and layouts. |
| [getImageProvider](get-image-provider.md) | [Android]<br>suspend fun [getImageProvider](get-image-provider.md)(imageUrl: String, context: Context): Bitmap<br>Loads an image through the context's Coil image loader and returns its bitmap. The request must produce a BitmapDrawable; failed requests and non-bitmap results have no fallback. |
| [HorizontalPost](-horizontal-post.md) | [Android]<br>@Composable<br>fun [HorizontalPost](-horizontal-post.md)(post: [Post](../com.example.jetnews.model/-post/index.md), bookmarks: Set&lt;String&gt;, onToggleBookmark: (String) -&gt; Unit, modifier: GlanceModifier, showImageThumbnail: Boolean = true)<br>Displays an article image, description, and bookmark control in a row. Tapping the article opens its details in the app. |
| [Post](-post.md) | [Android]<br>@Composable<br>fun [Post](-post.md)(post: [Post](../com.example.jetnews.model/-post/index.md), bookmarks: Set&lt;String&gt;, onToggleBookmark: (String) -&gt; Unit, modifier: GlanceModifier, postLayout: [PostLayout](-post-layout/index.md))<br>Displays an article in the requested widget layout with a bookmark control. Tapping the article opens its details in the app. |
| [PostDescription](-post-description.md) | [Android]<br>@Composable<br>fun [PostDescription](-post-description.md)(title: String, metadata: String, modifier: GlanceModifier)<br>Displays an article title on at most three lines with metadata below it. Both use the widget theme's foreground color for the background surface. |
| [PostImage](-post-image.md) | [Android]<br>@Composable<br>fun [PostImage](-post-image.md)(image: Bitmap, contentScale: ContentScale = ContentScale.Crop, modifier: GlanceModifier = GlanceModifier)<br>Displays a decorative article bitmap with 5 dp rounded corners and no content description. |
| [toPostLayout](to-post-layout.md) | [Android]<br>fun DpSize.[toPostLayout](to-post-layout.md)(): [PostLayout](-post-layout/index.md)<br>Chooses an article layout using only the available widget width. Widths up to 300 dp use [PostLayout.VERTICAL](-post-layout/-v-e-r-t-i-c-a-l/index.md), widths above 300 dp through 700 dp use [PostLayout.HORIZONTAL_SMALL](-post-layout/-h-o-r-i-z-o-n-t-a-l_-s-m-a-l-l/index.md), and wider widgets use [PostLayout.HORIZONTAL_LARGE](-post-layout/-h-o-r-i-z-o-n-t-a-l_-l-a-r-g-e/index.md). |
| [VerticalPost](-vertical-post.md) | [Android]<br>@Composable<br>fun [VerticalPost](-vertical-post.md)(post: [Post](../com.example.jetnews.model/-post/index.md), bookmarks: Set&lt;String&gt;, onToggleBookmark: (String) -&gt; Unit, modifier: GlanceModifier)<br>Displays an article's full-width image above its description and bookmark control. Tapping the article opens its details in the app. |