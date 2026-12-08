/*
 * Copyright (c) 2020-2026.
 * The Android Open Source Project, valo.media GmbH
 * All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.jetnews.glance.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.Text
import coil.imageLoader
import coil.request.ImageRequest
import com.example.jetnews.JetnewsApplication.Companion.JETNEWS_APP_URI
import com.example.jetnews.R
import com.example.jetnews.glance.ui.theme.JetnewsGlanceTextStyles
import com.example.jetnews.model.Post
import com.example.jetnews.ui.MainActivity

/** Arrangements of an article's image, description, and bookmark control in the widget. */
enum class PostLayout {
    /** A row with an 80 dp square thumbnail beside the article description. */
    HORIZONTAL_SMALL,

    /** A row with the full article image displayed at 250 dp width beside the description. */
    HORIZONTAL_LARGE,

    /** A column with the full article image above the description and bookmark control. */
    VERTICAL
}

/**
 * Chooses an article layout using only the available widget width.
 * Widths up to 300 dp use [PostLayout.VERTICAL],
 * widths above 300 dp through 700 dp use [PostLayout.HORIZONTAL_SMALL],
 * and wider widgets use [PostLayout.HORIZONTAL_LARGE].
 *
 * @receiver Available widget dimensions; height does not affect the selection.
 * @return The article arrangement for the available width.
 */
fun DpSize.toPostLayout(): PostLayout {
    return when {
        (this.width <= 300.dp) -> PostLayout.VERTICAL
        (this.width <= 700.dp) -> PostLayout.HORIZONTAL_SMALL
        else -> PostLayout.HORIZONTAL_LARGE
    }
}

/**
 * Loads an image through the context's Coil image loader and returns its bitmap.
 * The request must produce a [BitmapDrawable];
 * failed requests and non-bitmap results have no fallback.
 *
 * @param imageUrl URL of the image to load.
 * @param context Context used to create the request and obtain the image loader.
 * @return The bitmap from the loaded drawable, not a Glance [ImageProvider].
 */
suspend fun getImageProvider(
    imageUrl: String,
    context: Context
): Bitmap{
    val request = ImageRequest.Builder(context).data(imageUrl).build()
    val result = context.imageLoader.execute(request)
    return (result.drawable as BitmapDrawable).bitmap
}

private fun Context.authorReadTimeString(author: String, readTimeMinutes: Int) =
    getString(R.string.home_post_min_read)
        .format(author, readTimeMinutes)

private fun openPostDetails(context: Context, post: Post): Action {
    // actionStartActivity is the preferred way to start activities.
    return actionStartActivity(
        Intent(
            Intent.ACTION_VIEW,
            "$JETNEWS_APP_URI/home?postId=${post.id}".toUri(),
            context,
            MainActivity::class.java
        )
    )
}

/**
 * Displays an article in the requested widget layout with a bookmark control.
 * Tapping the article opens its details in the app.
 *
 * @param post Article whose image, title, and metadata are displayed.
 * @param bookmarks IDs of currently bookmarked articles.
 * @param onToggleBookmark Callback receiving the article ID when its bookmark control is tapped.
 * @param modifier Modifiers applied to the article's outer row or column.
 * @param postLayout Arrangement of the image, description, and bookmark control.
 */
@Composable
fun Post(
    post: Post,
    bookmarks: Set<String>,
    onToggleBookmark: (String) -> Unit,
    modifier: GlanceModifier,
    postLayout: PostLayout,
) {
    when (postLayout) {
        PostLayout.HORIZONTAL_SMALL -> HorizontalPost(
            post = post,
            bookmarks = bookmarks,
            onToggleBookmark = onToggleBookmark,
            modifier = modifier,
        )

        PostLayout.HORIZONTAL_LARGE -> HorizontalPost(
            post = post,
            bookmarks = bookmarks,
            onToggleBookmark = onToggleBookmark,
            modifier = modifier,
            showImageThumbnail = false
        )

        PostLayout.VERTICAL -> VerticalPost(
            post = post,
            bookmarks = bookmarks,
            onToggleBookmark = onToggleBookmark,
            modifier = modifier,
        )
    }
}

/**
 * Displays an article image, description, and bookmark control in a row.
 * Tapping the article opens its details in the app.
 *
 * @param post Article to display.
 * @param bookmarks IDs of currently bookmarked articles.
 * @param onToggleBookmark Callback receiving the article ID when its bookmark control is tapped.
 * @param modifier Modifiers applied to the outer row.
 * @param showImageThumbnail Whether to use the thumbnail URL in an 80 dp square.
 * When false, the full image URL is used with a width of 250 dp instead.
 */
@Composable
fun HorizontalPost(
    post: Post,
    bookmarks: Set<String>,
    onToggleBookmark: (String) -> Unit,
    modifier: GlanceModifier,
    showImageThumbnail: Boolean = true
) {
    val context = LocalContext.current
    Row(
        verticalAlignment = Alignment.Vertical.CenterVertically,
        modifier = modifier.clickable(onClick = openPostDetails(context, post))
    ) {
        if (showImageThumbnail) {
          var bitmap by remember { mutableStateOf<Bitmap?>(null) }

            LaunchedEffect(post.imageThumbUrl) {
                bitmap = getImageProvider(post.imageThumbUrl,context)
            }
            bitmap?.let {
                PostImage(
                    image = it,
                    contentScale = ContentScale.Crop,
                    modifier = GlanceModifier.size(80.dp)
                )
            }
        } else {
            var bitmap by remember { mutableStateOf<Bitmap?>(null) }

            LaunchedEffect(post.imageUrl) {
                bitmap = getImageProvider(post.imageUrl,context)
            }
            bitmap?.let {
                PostImage(
                    image = it,
                    contentScale = ContentScale.Crop,
                    modifier = GlanceModifier.width(250.dp)
                )
            }
        }
        PostDescription(
            title = post.title,
            metadata = context.authorReadTimeString(
                author = post.metadata.author.name,
                readTimeMinutes = post.metadata.readTimeMinutes
            ),
            modifier = GlanceModifier.defaultWeight().padding(horizontal = 20.dp)
        )
        BookmarkButton(
            id = post.id,
            isBookmarked = bookmarks.contains(post.id),
            onToggleBookmark = onToggleBookmark
        )
    }
}

/**
 * Displays an article's full-width image above its description and bookmark control.
 * Tapping the article opens its details in the app.
 *
 * @param post Article to display.
 * @param bookmarks IDs of currently bookmarked articles.
 * @param onToggleBookmark Callback receiving the article ID when its bookmark control is tapped.
 * @param modifier Modifiers applied to the outer column.
 */
@Composable
fun VerticalPost(
    post: Post,
    bookmarks: Set<String>,
    onToggleBookmark: (String) -> Unit,
    modifier: GlanceModifier,
) {
    val context = LocalContext.current
    Column(
        verticalAlignment = Alignment.Vertical.CenterVertically,
        modifier = modifier.clickable(onClick = openPostDetails(context, post))
    ) {
        var bitmap by remember { mutableStateOf<Bitmap?>(null) }

        LaunchedEffect(post.imageUrl) {
            bitmap = getImageProvider(post.imageUrl,context)
        }

        bitmap?.let {
            PostImage(
                image = it,
                modifier = GlanceModifier.fillMaxWidth())
        }
        Spacer(modifier = GlanceModifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            PostDescription(
                title = post.title,
                metadata = context.authorReadTimeString(
                    author = post.metadata.author.name,
                    readTimeMinutes = post.metadata.readTimeMinutes
                ),
                modifier = GlanceModifier.defaultWeight()
            )
            Spacer(modifier = GlanceModifier.width(10.dp))
            BookmarkButton(
                id = post.id,
                isBookmarked = bookmarks.contains(post.id),
                onToggleBookmark = onToggleBookmark
            )
        }
    }
}

/**
 * Displays a bookmark icon that requests a bookmark-state toggle when tapped.
 * The caller is responsible for updating and supplying the bookmark state.
 *
 * @param id Article ID passed to [onToggleBookmark].
 * @param isBookmarked Whether to show the filled bookmark icon.
 * @param onToggleBookmark Callback receiving [id] when the icon is tapped.
 */
@Composable
fun BookmarkButton(id: String, isBookmarked: Boolean, onToggleBookmark: (String) -> Unit) {
    Image(
        provider = ImageProvider(
            if (isBookmarked) {
                R.drawable.ic_jetnews_bookmark_filled
            } else {
                R.drawable.ic_jetnews_bookmark
            }
        ),
        colorFilter = ColorFilter.tint(GlanceTheme.colors.primary),
        contentDescription = "${if (isBookmarked) R.string.unbookmark else R.string.bookmark}",
        modifier = GlanceModifier.clickable { onToggleBookmark(id) }
    )
}

/**
 * Displays a decorative article bitmap with 5 dp rounded corners and no content description.
 *
 * @param image Bitmap to display.
 * @param contentScale Scaling applied within the image bounds; defaults to cropping.
 * @param modifier Modifiers controlling the image's size and placement.
 */
@Composable
fun PostImage(
    image: Bitmap,
    contentScale: ContentScale = ContentScale.Crop,
    modifier: GlanceModifier = GlanceModifier
) {
    Image(
        provider = ImageProvider(image),
        contentScale = contentScale,
        contentDescription = null,
        modifier = modifier.cornerRadius(5.dp)
    )
}

/**
 * Displays an article title on at most three lines with metadata below it.
 * Both use the widget theme's foreground color for the background surface.
 *
 * @param title Article headline.
 * @param metadata Formatted article metadata, such as author and reading time.
 * @param modifier Modifiers applied to the description column.
 */
@Composable
fun PostDescription(title: String, metadata: String, modifier: GlanceModifier) {
    Column(modifier = modifier) {
        Text(
            text = title,
            maxLines = 3,
            style = JetnewsGlanceTextStyles.bodyLarge
                .copy(color = GlanceTheme.colors.onBackground)
        )
        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = metadata,
            style = JetnewsGlanceTextStyles.bodySmall
                .copy(color = GlanceTheme.colors.onBackground)
        )
    }
}
