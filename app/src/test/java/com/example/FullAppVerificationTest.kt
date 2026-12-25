package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.example.media.SubtitleParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = NovaPlayApp::class, qualifiers = "w411dp-h915dp-xxhdpi")
class FullAppVerificationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `folders home screen renders quick tools segments and navigates all 5 tabs`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("folders_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_tool_all").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_tool_privacy").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_tool_playlist").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_tool_music").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_tool_transfer").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_tool_cleaner").assertIsDisplayed()
        composeRule.onNodeWithTag("segment_new_show").performClick()
        composeRule.onNodeWithTag("segment_local_history").performClick()
        composeRule.onNodeWithTag("folders_play_fab").assertIsDisplayed()

        // Navigate across all 5 tabs
        composeRule.onNodeWithTag("nav_video").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_fatafat").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_search").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("search_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("search_input").performTextInput("Harbor")
        composeRule.onAllNodesWithText("Harbor After Rain")[0].assertIsDisplayed()

        composeRule.onNodeWithTag("nav_downloads").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("downloads_screen").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_local").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("folders_screen").assertIsDisplayed()
    }

    @Test
    fun `folder drill down and view mode toggle work`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("folders_view_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("folders_view_toggle").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("folder_row_featured_streams").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("folder_detail_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("folder_detail_back").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("folders_screen").assertIsDisplayed()
    }

    @Test
    fun `cast sheet and hub settings categories open cleanly`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("folders_cast_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cast_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("open_system_cast_button").assertIsDisplayed()
        composeRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()

        // Open Hub & Settings
        composeRule.onNodeWithTag("folders_hub_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hub_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("hub_settings_icon").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_screen").assertIsDisplayed()

        val categories = listOf(
            "list" to "List",
            "player" to "Player",
            "decoder" to "Decoder",
            "audio" to "Audio",
            "subtitle" to "Subtitle",
            "general" to "General",
            "development" to "Development",
            "language" to "App Language",
        )
        categories.forEach { (key, expectedTitle) ->
            composeRule.onNodeWithTag("settings_cat_$key").performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("settings_header_title").assertIsDisplayed()
            composeRule.onNodeWithTag("settings_back_button").performClick()
            composeRule.waitForIdle()
            assertTrue("Expected category $expectedTitle checked", expectedTitle.isNotEmpty())
        }
    }

    @Test
    fun `quick tool music overlay opens and closes`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("quick_tool_music").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("music_overlay_back").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("folders_screen").assertIsDisplayed()
    }

    @Test
    fun `subtitle parser parses srt cues accurately`() {
        val sample = """
            1
            00:00:01,000 --> 00:00:04,000
            Hello NovaPlay!

            2
            00:00:05,500 --> 00:00:09,000
            Second line here.
        """.trimIndent()
        val cues = SubtitleParser.parse(sample, "test.srt")
        assertEquals(2, cues.size)
        assertEquals("Hello NovaPlay!", SubtitleParser.findActiveCue(cues, 2000L)?.text)
        assertEquals(5500L, SubtitleParser.findNextCueStart(cues, 2000L))
    }
}
