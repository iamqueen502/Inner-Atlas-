package com.example

import android.content.Context
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.BackupValidationResult
import com.example.data.InnerAtlasRepository
import com.example.data.InnerAtlasState
import com.example.data.UserProfile
import com.example.ui.InnerAtlasApp
import com.example.ui.theme.InnerAtlasTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun readAppNameFromContext() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Inner Atlas", appName)
    }

    @Test
    fun backupRoundTripAndValidation() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = InnerAtlasRepository(context)
        val sample = InnerAtlasState(
            profile = UserProfile(name = "Aria", birthDate = "1995-08-21", sunSign = "Leo"),
            updatedAtEpochMs = 1733600000000L
        )
        val json = repo.exportBackupJson(sample)
        val result = repo.validateAndParseBackup(json)
        assertTrue(result is BackupValidationResult.Valid)
        val restored = (result as BackupValidationResult.Valid).state
        assertEquals("Aria", restored.profile.name)
        assertEquals("Leo", restored.profile.sunSign)
        assertEquals(1733600000000L, restored.updatedAtEpochMs)

        val invalid = repo.validateAndParseBackup("{not valid json")
        assertTrue(invalid is BackupValidationResult.Invalid)
    }

    @Test
    fun navigateToUniverseAndBack_succeedsWithoutCrash() {
        composeRule.setContent {
            InnerAtlasTheme {
                InnerAtlasApp()
            }
        }
        composeRule.onNodeWithTag("nav_universe_pill").performClick()
        composeRule.onNodeWithTag("universe_canvas").assertExists()
        composeRule.onNodeWithTag("world_chips_row").performScrollToNode(hasTestTag("world_chip_geometry"))
        composeRule.onNodeWithTag("world_chip_geometry").performClick()
        composeRule.onNodeWithTag("enter_world_button").performClick()
        composeRule.onNodeWithTag("sacred_geometry_canvas").assertExists()
    }

    @Test
    fun frequencyLabPlayButtonAndBackupControlsRender() {
        composeRule.setContent {
            InnerAtlasTheme {
                InnerAtlasApp()
            }
        }
        composeRule.onNodeWithTag("home_frequency_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("frequency_play_button").performScrollTo().assertExists()
        composeRule.onNodeWithTag("frequency_play_button").performClick()
        composeRule.onNodeWithTag("frequency_play_button").performClick()

        composeRule.onNodeWithTag("nav_backup_pill").performClick()
        composeRule.onNodeWithTag("backup_sign_in_button").performScrollTo().assertExists()
        composeRule.onNodeWithTag("backup_export_file_button").performScrollTo().assertExists()
        composeRule.onNodeWithTag("backup_import_file_button").performScrollTo().assertExists()
    }

    @Test
    fun chakraStudioChimeToggleAndGeminiCardRender() {
        composeRule.setContent {
            InnerAtlasTheme {
                InnerAtlasApp()
            }
        }
        composeRule.onNodeWithTag("home_chakra_studio_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("chakra_chime_toggle").performScrollTo().assertExists()
        composeRule.onNodeWithTag("chakra_chime_toggle").performClick()
        composeRule.onNodeWithTag("gemini_prompt_button").performScrollTo().assertExists()
    }

    @Test
    @Config(qualifiers = "w840dp-h600dp")
    fun tabletWidthLayoutRendersNavigationRailAndTwoPane() {
        composeRule.setContent {
            InnerAtlasTheme {
                InnerAtlasApp()
            }
        }
        composeRule.onNodeWithTag("nav_home_pill").assertExists()
        composeRule.onNodeWithTag("nav_backup_pill").performClick()
        composeRule.onNodeWithTag("backup_export_file_button").assertExists()
        composeRule.onNodeWithTag("backup_restore_button").assertExists()
    }
}
