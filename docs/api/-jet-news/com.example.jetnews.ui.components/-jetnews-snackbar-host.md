//[JetNews](../../index.md)/[com.example.jetnews.ui.components](index.md)/[JetnewsSnackbarHost](-jetnews-snackbar-host.md)

# JetnewsSnackbarHost

[Android]\

@Composable

fun [JetnewsSnackbarHost](-jetnews-snackbar-host.md)(hostState: SnackbarHostState, modifier: Modifier = Modifier, snackbar: @Composable(SnackbarData) -&gt; Unit = { Snackbar(it) })

A SnackbarHost configured for system bar insets and large screens. Aligns snackbars to the start and limits their width to 550 dp.

#### Parameters

Android

| | |
|---|---|
| hostState | State controlling the displayed snackbar and pending messages. |
| modifier | Modifier applied before the host's inset, alignment, and width constraints. |
| snackbar | Content used to render each snackbar's data. |