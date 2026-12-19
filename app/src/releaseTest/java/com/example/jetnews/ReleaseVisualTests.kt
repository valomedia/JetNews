/*
 * Copyright (c) 2026 valo.media GmbH.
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

package com.example.jetnews

import android.content.res.Configuration
import android.os.Build
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import coil.Coil
import coil.ImageLoader
import coil.intercept.Interceptor
import coil.request.ErrorResult
import com.example.jetnews.data.posts.impl.post1
import com.example.jetnews.data.posts.impl.post2
import com.example.jetnews.data.posts.impl.post3
import com.example.jetnews.data.posts.impl.post4
import com.example.jetnews.data.posts.impl.post5
import com.example.jetnews.data.posts.impl.post6
import com.example.jetnews.data.posts.impl.posts
import com.example.jetnews.model.Post
import com.example.jetnews.ui.MainActivity
import com.example.jetnews.ui.home.HomeFeedScreen
import com.example.jetnews.ui.home.HomeUiState
import com.example.jetnews.ui.interests.SelectTopicButton
import com.example.jetnews.ui.theme.JetnewsTheme
import com.example.jetnews.ui.utils.BookmarkButton
import com.example.jetnews.ui.utils.ShareButton
import com.google.android.apps.common.testing.accessibility.framework.checks.TextContrastCheck
import com.example.jetnews.utils.ErrorMessage
import java.io.File
import java.io.IOException
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.junit.runner.RunWith

/**
 * Manual release acceptance checks on the real activity, not functional regression tests.
 * Run through tools/release-tests.sh on a disposable API 34+ emulator.
 * Navigation and toggling only establish visual specimens; assertions concern their rendering.
 */
@RunWith(AndroidJUnit4::class)
class ReleaseVisualTests {
    private val compose = createAndroidComposeRule<MainActivity>()
    private val audit = ReleaseVisualAudit(compose)
    private val images = object : ExternalResource() {
        private lateinit var original: ImageLoader
        private lateinit var offline: ImageLoader

        override fun before() {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            original = Coil.imageLoader(context)
            // The production error painters use per-post bundled images.
            // Never wait for random Picsum responses during a visual audit.
            offline = ImageLoader.Builder(context).components {
                add(Interceptor { chain ->
                    ErrorResult(null, chain.request, IOException("Offline release fixture"))
                })
            }.build()
            Coil.setImageLoader(offline)
        }

        override fun after() {
            Coil.setImageLoader(original)
            offline.shutdown()
        }
    }
    private val failures = object : TestWatcher() {
        override fun failed(error: Throwable, description: Description) {
            try {
                compose.saveScreenshot("release-${audit.configuration}-${description.methodName}-failure")
            } catch (captureError: Throwable) {
                error.addSuppressed(captureError)
            }
        }
    }

    /** Installs deterministic images before launch and captures failures before activity teardown. */
    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(images).around(compose).around(failures)

    /** Rejects a mismatched device rather than silently auditing the wrong matrix cell. */
    @Before
    fun verifyEnvironment() {
        val arguments = InstrumentationRegistry.getArguments()
        val configuration = compose.activity.resources.configuration
        val portrait = arguments.getString("releaseOrientation") == "portrait"
        val dark = arguments.getString("releaseAppearance") == "dark"
        check(configuration.orientation == if (portrait) Configuration.ORIENTATION_PORTRAIT else Configuration.ORIENTATION_LANDSCAPE)
        check(configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK ==
            if (dark) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO)
        check(configuration.densityDpi == 320) { "Release device must use 320 dpi" }
        check(configuration.fontScale == 1f) { "Release device must use default font scale (1.0)" }
        check(configuration.locales[0].language == "en") { "Use the stock English emulator locale" }
    }

    /** Reports all checkpoint failures together, allowing the rest of each scene to be captured. */
    @After
    fun reportVisualFailures() = audit.finish()

    /** Verifies rendering checks and diagnostic evidence for accumulated failures. */
    @Test
    fun auditCalibration() {
        fun fixture(color: Color, maxLines: Int = Int.MAX_VALUE) {
            compose.runOnUiThread {
                compose.activity.setContent {
                    Surface(Modifier.fillMaxSize(), color = Color.White) {
                        Column {
                            Text(
                                "Release contrast calibration text",
                                modifier = Modifier.width(160.dp),
                                color = color, fontSize = 16.sp, maxLines = maxLines
                            )
                        }
                    }
                }
            }
        }
        fixture(Color.Black)
        ReleaseVisualAudit(compose).apply {
            checkpoint("calibration-readable")
            finish()
        }
        fixture(Color(0xFFCCCCCC))
        val lowContrast = ReleaseVisualAudit(compose)
        lowContrast.checkpoint("calibration-expected-low-contrast")
        val contrastFailure = assertThrows(IllegalStateException::class.java) { lowContrast.finish() }
        assertTrue(contrastFailure.message.orEmpty().contains("contrast ratio", ignoreCase = true))
        verifyDiagnostics(contrastFailure, "calibration-expected-low-contrast")
        fixture(Color.Black, maxLines = 1)
        val clipped = ReleaseVisualAudit(compose)
        clipped.checkpoint("calibration-expected-clipping", requiredText = listOf("Missing calibration label"))
        val clippingFailure = assertThrows(IllegalStateException::class.java) { clipped.finish() }
        assertTrue(clippingFailure.message.orEmpty().contains("Text overflows"))
        assertTrue(clippingFailure.suppressed.any { it.cause is IllegalStateException })
        assertTrue(clippingFailure.suppressed.any { it.cause is AssertionError })
        verifyDiagnostics(clippingFailure, "calibration-expected-clipping")
    }

    /** Distinguishes normal and large text at the same borderline screenshot contrast. */
    @Test
    fun largeTextContrastCalibration() {
        fun specimen(
            name: String,
            size: TextUnit,
            weight: FontWeight,
            passes: Boolean,
            smallSpan: Boolean = false,
            color: Color = Color(0xFF898989)
        ) {
            compose.runOnUiThread {
                compose.activity.setContent {
                    Surface(Modifier.fillMaxSize(), color = Color.White) {
                        Column(Modifier.systemBarsPadding().padding(16.dp)) {
                            // A duplicate label must not donate its size to the sampled text below.
                            Text("Release audit", color = Color.Black, fontSize = 32.sp, fontWeight = FontWeight.Normal)
                            Text(
                                buildAnnotatedString {
                                    append("Release audit")
                                    if (smallSpan) addStyle(SpanStyle(fontSize = 16.sp, fontWeight = FontWeight.Normal), 8, 13)
                                },
                                color = color, fontSize = size, fontWeight = weight
                            )
                        }
                    }
                }
            }
            val checkpoint = "calibration-${if (passes) "readable" else "expected-low-contrast"}-$name"
            val calibration = ReleaseVisualAudit(compose)
            calibration.checkpoint(checkpoint)
            if (passes) {
                calibration.finish()
                assertTrue(checkpointReport(checkpoint).contains("resolved at 3:1"))
            } else {
                val failure = assertThrows(IllegalStateException::class.java) { calibration.finish() }
                assertTrue(failure.message.orEmpty().contains("contrast ratio", ignoreCase = true))
                verifyDiagnostics(failure, checkpoint)
            }
            if (color == Color(0xFF898989)) {
                val id = TextContrastCheck.RESULT_ID_TEXTVIEW_HEURISTIC_CONTRAST_BORDERLINE
                assertTrue(checkpointReport(checkpoint).contains("TextContrastCheck WARNING id=$id:"))
            }
        }
        // #898989 on white is about 3.50:1: sufficient only for qualifying large text.
        specimen("normal-16sp", 16.sp, FontWeight.Normal, passes = false)
        specimen("heading-32sp", 32.sp, FontWeight.Normal, passes = true)
        specimen("large-boundary-18sp", 18.sp, FontWeight.Normal, passes = true)
        specimen("bold-16sp", 16.sp, FontWeight.Bold, passes = true)
        specimen("bold-boundary-14sp", 14.sp, FontWeight.Bold, passes = true)
        specimen("semibold-16sp", 16.sp, FontWeight.SemiBold, passes = false)
        specimen("small-bold-13sp", 13.sp, FontWeight.Bold, passes = false)
        specimen("heading-small-span", 32.sp, FontWeight.Normal, passes = false, smallSpan = true)
        specimen("heading-below-3", 32.sp, FontWeight.Normal, passes = false, color = Color(0xFFCCCCCC))
    }

    /** Uses the real merging Share IconButton, whose child is not an accessibility ImageView. */
    @Test
    fun actionIconContrastCalibration() {
        listOf(true, false).forEach { readable ->
            val foreground = if (readable) Color.Black else Color(0xFFCCCCCC)
            val background = if (readable) Color(0xFF636363) else Color.White
            compose.runOnUiThread {
                compose.activity.setContent {
                    MaterialTheme(colorScheme = lightColorScheme()) {
                        Surface(Modifier.fillMaxSize(), color = Color.White) {
                            Column(Modifier.systemBarsPadding().padding(16.dp)) {
                                Text("Action icon calibration", color = Color.Black)
                                Surface(color = background, contentColor = foreground) {
                                    ShareButton(onClick = {})
                                }
                            }
                        }
                    }
                }
            }
            val name = "calibration-${if (readable) "readable" else "expected-low-contrast"}-share"
            val calibration = ReleaseVisualAudit(compose)
            calibration.checkpoint(name, requiredIcons = listOf("Share"))
            if (readable) {
                calibration.finish()
                assertTrue(checkpointReport(name).contains("Measured action icons: [Share]"))
            } else {
                val failure = assertThrows(IllegalStateException::class.java) { calibration.finish() }
                assertTrue(failure.message.orEmpty().contains("Glyph contrast ratio"))
                assertTrue(failure.message.orEmpty().contains("Action icon Share"))
                verifyDiagnostics(failure, name)
            }
        }
    }

    /** Calibrates both real bookmark/topic glyph states above and below the 3:1 threshold. */
    @Test
    fun toggleContrastCalibration() {
        listOf(false, true).forEach { topic ->
            listOf(false, true).forEach { selected ->
                listOf(true, false).forEach { readable ->
                    val foreground = if (readable) Color.Black else Color(0xFFCCCCCC)
                    val background = if (readable) Color(0xFF636363) else Color.White
                    compose.runOnUiThread {
                        compose.activity.setContent {
                            MaterialTheme(colorScheme = lightColorScheme(
                                primary = if (topic && selected) background else foreground,
                                onPrimary = if (topic && selected) foreground else background
                            )) {
                                Surface(Modifier.fillMaxSize(), color = Color.White, contentColor = Color.Black) {
                                    Column(Modifier.systemBarsPadding().padding(16.dp)) {
                                        Text("Glyph calibration", color = Color.Black)
                                        if (topic) {
                                            // Match TopicItem's trailing indicator and merged text semantics.
                                            Row(
                                                Modifier.width(240.dp).toggleable(selected, onValueChange = {}),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("Topic", Modifier.weight(1f), color = Color.Black)
                                                SelectTopicButton(selected = selected)
                                            }
                                        } else {
                                            Surface(color = background, contentColor = foreground) {
                                                BookmarkButton(isBookmarked = selected, onClick = {})
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    val name = "calibration-${if (readable) "readable" else "expected-low-contrast"}-" +
                        "${if (topic) "topic" else "bookmark"}-${if (selected) "selected" else "unselected"}"
                    val calibration = ReleaseVisualAudit(compose)
                    calibration.checkpoint(name, toggleContrast = true)
                    if (readable) {
                        calibration.finish()
                    } else {
                        val failure = assertThrows(IllegalStateException::class.java) { calibration.finish() }
                        assertTrue(failure.message.orEmpty().contains("Glyph contrast ratio"))
                        verifyDiagnostics(failure, name)
                    }
                }
            }
        }
    }

    /** Rejects empty, stray-pixel, multicolor and nonuniform crops instead of guessing a contrast. */
    @Test
    fun glyphSamplerCalibration() {
        val side = 16
        val background = 0xFF636363.toInt()
        val foreground = 0xFF000000.toInt()
        val pixels = IntArray(side * side) { background }
        assertThrows(IllegalStateException::class.java) { sampleGlyphContrast(pixels, side) }
        pixels[5 * side + 5] = foreground
        assertThrows(IllegalStateException::class.java) { sampleGlyphContrast(pixels, side) }
        for (y in 4..7) for (x in 4..7) pixels[y * side + x] = foreground
        // A one-pixel antialiased edge must not become a second foreground color.
        for (y in 4..7) pixels[y * side + 8] = 0xFF303030.toInt()
        val sample = sampleGlyphContrast(pixels, side)
        assertEquals(foreground, sample.foreground)
        assertEquals(background, sample.background)
        assertEquals(3.495436, sample.ratio, 0.000001)
        for (y in 10..13) for (x in 10..13) pixels[y * side + x] = 0xFFFFFFFF.toInt()
        assertThrows(IllegalStateException::class.java) { sampleGlyphContrast(pixels, side) }
        pixels.fill(background)
        pixels[0] = foreground
        assertThrows(IllegalStateException::class.java) { sampleGlyphContrast(pixels, side) }
    }

    /** Audits every feed viewport, the carousel, history dialog, and selected Home drawer row. */
    @Test
    fun home() {
        audit.checkpoint("home-top", allowCardEllipsis = true, requiredIcons = listOf("Open navigation drawer", "Search"))
        openDrawer()
        audit.checkpoint("drawer-home", requiredElements = drawerItems, iconScope = drawerIconScope)
        compose.onNode(hasText("Home") and hasClickAction()).performClick()
        audit.sweep("feed", allowCardEllipsis = true)

        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(2)
        var carouselPage = 0
        audit.sweep("popular", horizontal = true, allowCardEllipsis = true) {
            // A landscape viewport cannot show the heading and entire card together.
            val feed = compose.onNode(hasScrollToIndexAction())
            val offset = feed.fetchSemanticsNode().boundsInRoot.height / 2f
            feed.performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, offset) }
            audit.checkpoint("popular-lower-${carouselPage++}", allowCardEllipsis = true)
            feed.performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, -offset) }
        }
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(3)
        val more = compose.onAllNodes(SemanticsMatcher.expectValue(
            SemanticsProperties.ContentDescription, listOf("More actions")
        ))[0]
        more.performScrollTo()
        audit.checkpoint("history-actions", allowCardEllipsis = true, requiredIcons = listOf("More actions"))
        more.performClick()
        audit.checkpoint("history-dialog", requiredText = listOf(
            "Show fewer stories like this?", "This feature is not yet implemented", "Agree"
        ))
    }

    /** Audits each simple feed card's hidden-semantic bookmark on its actual feed background. */
    @Test
    fun feedBookmarks() {
        listOf(false, true).forEach { selected ->
            showHomeState(HomeUiState.HasPosts(
                postsFeed = posts, selectedPost = post6, isArticleOpen = false,
                favorites = if (selected) posts.recommendedPosts.map { it.id }.toSet() else emptySet(),
                isLoading = false, errorMessages = emptyList(), searchInput = ""
            ))
            compose.onNode(hasScrollToIndexAction()).performScrollToIndex(1)
            posts.recommendedPosts.forEachIndexed { index, post ->
                val row = hasText(post.title) and hasClickAction() and
                    SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions)
                compose.onNode(row).performScrollTo()
                audit.checkpoint(
                    "feed-bookmark-$index-${if (selected) "selected" else "unselected"}",
                    allowCardEllipsis = true, feedBookmarkRows = listOf(row)
                )
            }
        }
    }

    /** Audits all bundled article content, including code, links, bullets and long titles. */
    @Test
    fun articles() {
        listOf(post6, post1, post2, post3, post4, post5).forEachIndexed { index, post ->
            openArticle(post)
            audit.checkpoint("article-$index-header", toggleContrast = true, requiredIcons = listOf("Navigate up"))
            audit.sweep("article-$index-body")
            compose.onNode(isToggleable()).performClick()
            audit.checkpoint(
                "article-$index-bookmarked", controls = articleControls,
                toggleContrast = true, requiredIcons = articleControls
            )
            // Return to the default state; this is not a persistence assertion.
            compose.onNode(isToggleable()).performClick()
            compose.onNodeWithContentDescription("Text settings").performClick()
            audit.checkpoint("article-$index-dialog", requiredText = listOf(
                "Functionality not available 🙈", "Close"
            ))
            compose.onNodeWithText("Close").performClick()
            // Scene setup must not depend on whether the collapsing toolbar is visible.
            compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        }
    }

    /** Audits all interest tabs, every row, selected controls and selected Interests drawer row. */
    @Test
    fun interests() {
        openDrawer()
        compose.onNode(hasText("Interests") and hasClickAction()).performClick()
        listOf("Topics" to "Jetpack Compose", "People" to "Kobalt Toral", "Publications" to "Kotlin Vibe")
            .forEach { (tab, firstRow) ->
                compose.onNodeWithText(tab).performClick()
                audit.checkpoint("$tab-top", requiredText = listOf("Topics", "People", "Publications"), toggleContrast = true)
                compose.onNodeWithText(firstRow).performScrollTo().performClick()
                audit.checkpoint("$tab-selected", requiredText = listOf(firstRow), toggleContrast = true)
                compose.onNodeWithText(firstRow).performClick()
                audit.sweep(tab, toggleContrast = true)
            }
        openDrawer()
        audit.checkpoint("drawer-interests", requiredElements = drawerItems, iconScope = drawerIconScope)
    }

    /** Audits otherwise transient loading, empty and error states without testing repository behavior. */
    @Test
    fun transientHomeStates() {
        showHomeState(HomeUiState.NoPosts(isLoading = true, errorMessages = emptyList(), searchInput = ""))
        audit.checkpoint("home-loading")
        showHomeState(HomeUiState.NoPosts(isLoading = false, errorMessages = emptyList(), searchInput = ""))
        audit.checkpoint("home-empty", requiredText = listOf("Tap to load content"))
        showHomeState(HomeUiState.NoPosts(
            isLoading = false, errorMessages = listOf(ErrorMessage(0, R.string.load_error)), searchInput = ""
        ))
        captureError("home-error")
        val populated = HomeUiState.HasPosts(
            postsFeed = posts, selectedPost = post6, isArticleOpen = false, favorites = emptySet(),
            isLoading = true, errorMessages = emptyList(), searchInput = ""
        )
        showHomeState(populated)
        audit.checkpoint("home-refreshing", allowCardEllipsis = true)
        showHomeState(populated.copy(isLoading = false, errorMessages = listOf(ErrorMessage(1, R.string.load_error))))
        captureError("home-populated-error")
    }

    private fun checkpointReport(checkpoint: String): String {
        val directory = checkNotNull(InstrumentationRegistry.getInstrumentation().targetContext.getExternalFilesDir(null))
        return File(directory, "test-screenshots/release-${audit.configuration}-$checkpoint.txt").readText()
    }

    private fun verifyDiagnostics(failure: IllegalStateException, checkpoint: String) {
        val report = checkpointReport(checkpoint)
        assertTrue(failure.suppressed.isNotEmpty())
        failure.suppressed.forEach { checkpointFailure ->
            assertTrue(checkpointFailure.message.orEmpty().startsWith("$checkpoint: "))
            assertTrue(checkNotNull(checkpointFailure.cause).stackTrace.isNotEmpty())
            assertTrue(report.contains(checkpointFailure.stackTraceToString()))
        }
    }

    private fun openDrawer() {
        compose.onNodeWithContentDescription("Open navigation drawer", useUnmergedTree = true).performClick()
    }

    private fun openArticle(post: Post) {
        val history = post == post4 || post == post5
        val section = if (history) 3 else if (post == post6) 0 else 1
        var card = hasText(post.title) and hasClickAction()
        if (history) card = card and hasAnyDescendant(hasContentDescription("More actions"))
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(section)
        compose.onAllNodes(card)[0].performScrollTo().performClick()
    }

    private fun captureError(name: String) {
        compose.waitUntil(5_000) {
            compose.onAllNodes(hasText("Retry")).fetchSemanticsNodes().isNotEmpty()
        }
        audit.checkpoint(name, allowCardEllipsis = true, requiredText = listOf("Can't update latest news", "Retry"))
    }

    private fun showHomeState(state: HomeUiState) {
        compose.runOnUiThread {
            compose.activity.setContent {
                JetnewsTheme {
                    HomeFeedScreen(
                        uiState = state,
                        showTopAppBar = true,
                        onToggleFavorite = {}, onSelectPost = {}, onRefreshPosts = {},
                        onErrorDismiss = {}, openDrawer = {},
                        homeListLazyListState = rememberLazyListState(),
                        snackbarHostState = androidx.compose.runtime.remember { SnackbarHostState() },
                        onSearchInputChanged = {}
                    )
                }
            }
        }
    }

    /** Runtime consent is required even if a manually built APK is reused outside the script. */
    companion object {
        /** Fails before rules launch an activity when the explicit manual-only contract is missing. */
        @JvmStatic
        @BeforeClass
        fun requireManualRun() {
            val args = InstrumentationRegistry.getArguments()
            check(args.getString("releaseTests") == "true") { "Use tools/release-tests.sh; release tests are opt-in" }
            check(args.getString("releaseOrientation") in listOf("portrait", "landscape"))
            check(args.getString("releaseAppearance") in listOf("light", "dark"))
            check(Build.VERSION.SDK_INT >= 34) { "Compose contrast checks require API 34+" }
        }

        // A drawer and its obscured activity share a window; only its pane is foreground.
        // Drawer destination icons duplicate their text labels and have no separate image semantics.
        private val drawerIconScope = hasAnyAncestor(SemanticsMatcher.keyIsDefined(SemanticsProperties.PaneTitle))
        private val articleControls = listOf("Add to favorites", "Share", "Text settings")
        private val drawerItems = listOf("Home", "Interests").map { hasText(it) and hasClickAction() }
    }
}
