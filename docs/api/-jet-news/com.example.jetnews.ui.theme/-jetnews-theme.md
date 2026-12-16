//[JetNews](../../index.md)/[com.example.jetnews.ui.theme](index.md)/[JetnewsTheme](-jetnews-theme.md)

# JetnewsTheme

[Android]\

@Composable

fun [JetnewsTheme](-jetnews-theme.md)(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable() -&gt; Unit)

Applies JetNews typography and shapes with dynamic colors on Android 12 and newer. Older versions use the static [LightColors](-light-colors.md) or [DarkColors](-dark-colors.md) palette.

#### Parameters

Android

| | |
|---|---|
| darkTheme | Whether to use dark colors; defaults to the system setting. |
| content | UI that receives the Material theme. |