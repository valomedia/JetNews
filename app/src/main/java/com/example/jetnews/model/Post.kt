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

package com.example.jetnews.model

import androidx.annotation.DrawableRes
import com.example.jetnews.R
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * An article with display metadata, body paragraphs, and remote and local image references.
 *
 * @constructor Creates a post from its content and presentation metadata.
 * @property id Identifier used to look up the post and track favorites.
 * @property title Headline displayed in the feed and article screen.
 * @property subtitle Optional supporting headline, or `null` when absent.
 * @property url URL of the original article used for sharing and opening in a browser.
 * @property publication Publishing organization, or `null` when unspecified.
 * @property metadata Author, display date, and estimated reading time.
 * @property paragraphs Ordered article body, empty when no body is supplied.
 * @property imageUrl URL of the article's full-size image.
 * @property imageThumbUrl URL of the article's thumbnail image.
 * @property imageId Local full-size drawable resource, defaulting to the sixth sample post's image.
 * @property imageThumbId Local thumbnail drawable resource, defaulting to the sixth sample thumbnail.
 */
@Serializable
data class Post(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val url: String,
    val publication: Publication? = null,
    val metadata: Metadata,
    val paragraphs: List<Paragraph> = emptyList(),
    val imageUrl: String,
    val imageThumbUrl: String,
    @DrawableRes val imageId: Int = R.drawable.post_6,
    @DrawableRes val imageThumbId: Int = R.drawable.post_6_thumb
)

/**
 * Byline and reading information displayed alongside an article.
 *
 * @constructor Creates metadata from an author, display date, and reading-time estimate.
 * @property author Author credited for the article.
 * @property date Display-ready publication date; no date parsing or formatting is performed.
 * @property readTimeMinutes Estimated reading duration in minutes.
 */
@Serializable
data class Metadata(
    val author: PostAuthor,
    val date: String,
    val readTimeMinutes: Int
)

/**
 * The credited author of a post and an optional profile link.
 *
 * @constructor Creates an author attribution with an optional profile URL.
 * @property name Author's display name.
 * @property url Author's profile URL, or `null` when unavailable.
 */
@Serializable
data class PostAuthor(
    val name: String,
    val url: String? = null
)

/**
 * The publishing organization associated with a post.
 *
 * @constructor Creates a publication's display identity.
 * @property name Publication's display name.
 * @property logoUrl URL of the publication's logo image.
 */
@Serializable
data class Publication(
    val name: String,
    val logoUrl: String
)

/**
 * A block of article text with a paragraph style and optional inline formatting.
 *
 * @constructor Creates a paragraph with markup ranges relative to its text.
 * @property type Block-level presentation style.
 * @property text Plain text of the paragraph, including any line breaks.
 * @property markups Inline formatting ranges within [text], empty for unformatted text.
 */
@Serializable
data class Paragraph(
    val type: ParagraphType,
    val text: String,
    val markups: List<Markup> = emptyList()
)

/**
 * Inline formatting over a start-inclusive, end-exclusive range of [Paragraph.text].
 * Offsets and link targets are stored without validation.
 *
 * @constructor Creates a formatting range with an optional link target.
 * @property type Inline style applied to the range.
 * @property start Zero-based UTF-16 offset of the first included character.
 * @property end Zero-based UTF-16 offset immediately after the last included character.
 * @property href Optional target URL for [MarkupType.Link]; may be `null` even for link markup.
 */
@Serializable
data class Markup(
    val type: MarkupType,
    val start: Int,
    val end: Int,
    val href: String? = null
)

/**
 * Inline styles supported by article [Markup] ranges.
 */
@Serializable
enum class MarkupType {
    /** Text representing a hyperlink, whose optional target is stored in [Markup.href]. */
    @SerialName("link")
    Link,
    /** Inline source code, distinct from a whole [ParagraphType.CodeBlock]. */
    @SerialName("code")
    Code,
    /** Text emphasized with an italic style. */
    @SerialName("italic")
    Italic,
    /** Text emphasized with a bold weight. */
    @SerialName("bold")
    Bold,
}

/**
 * Block-level roles used to choose the layout and typography of article paragraphs.
 */
@Serializable

enum class ParagraphType {
    /** A top-level article title. */
    @SerialName("title")
    Title,
    /** Supporting caption text for article content. */
    @SerialName("caption")
    Caption,
    /** A heading introducing an article section. */
    @SerialName("header")
    Header,
    /** A subordinate heading within an article section. */
    @SerialName("subhead")
    Subhead,
    /** A normal body-text paragraph. */
    @SerialName("text")
    Text,
    /** A standalone block of source code. */
    @SerialName("code-block")
    CodeBlock,
    /** A quoted passage distinguished from ordinary body text. */
    @SerialName("quote")
    Quote,
    /** One item in a bulleted list. */
    @SerialName("bullet")
    Bullet,
}
