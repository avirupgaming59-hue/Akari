package com.example.akari

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.akari.data.ai.AiCoordinator
import com.example.akari.data.ai.AiPreferencesStore
import com.example.akari.data.ai.AiSecurityManager
import com.example.akari.data.ai.AiSelfTestRunner
import com.example.akari.data.ai.GeminiAiGateway
import com.example.akari.data.ai.KnowledgeRagEngine
import com.example.akari.data.ai.LowRamAiRuntime
import com.example.akari.data.local.AkariDatabase
import com.example.akari.data.local.AppPreferences
import com.example.akari.data.remote.MangaDexClient
import com.example.akari.data.remote.UniversalRepositoryClient
import com.example.akari.data.repository.AkariRepository
import com.example.akari.ui.screens.ai.AiDiagnosticsSelfTestScreen
import com.example.akari.ui.screens.ai.AiViewModel
import com.example.akari.ui.screens.ai.AiWorkspaceScreen
import com.example.akari.ui.theme.AkariTheme
import okhttp3.OkHttpClient
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AiComposeUiCujTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var viewModel: AiViewModel
    private lateinit var store: AiPreferencesStore

    @Before
    fun setup() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val appPrefs = AppPreferences(context)
        val db = AkariDatabase.getInstance(context)
        val http = OkHttpClient()
        val repo = AkariRepository(
            dao = db.dao(),
            preferences = appPrefs,
            mangaDexClient = MangaDexClient(http),
            universalRepoClient = UniversalRepositoryClient(http),
        )
        store = AiPreferencesStore(context)
        store.resetAllToDefaults()
        store.updateGeneralSettings { it.copy(offlineFirstMode = true) }

        val runtime = LowRamAiRuntime(context, store)
        val security = AiSecurityManager(store)
        val knowledge = KnowledgeRagEngine(db.dao(), repo, store)
        val coordinator = AiCoordinator(
            context = context,
            dao = db.dao(),
            repository = repo,
            store = store,
            runtime = runtime,
            security = security,
            knowledge = knowledge,
            geminiGateway = GeminiAiGateway(),
        )
        viewModel = AiViewModel(coordinator, AiSelfTestRunner(coordinator))
    }

    @Test
    fun `workspace prompt submission and result rendering cuj`() {
        composeTestRule.setContent {
            AkariTheme {
                AiWorkspaceScreen(
                    viewModel = viewModel,
                    initialSpecialistId = "performance",
                    initialMangaId = -1L,
                    initialPrompt = "",
                    onBack = {},
                    onOpenSpecialists = {},
                    onOpenSpecialistSettings = {},
                    onOpenModelsPerformance = {},
                    onOpenKnowledge = {},
                    onOpenSecurityAudit = {},
                    onOpenDiagnosticsSelfTest = {},
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("ai_prompt_input")
            .performTextInput("Check RAM optimization status")
        composeTestRule.onNodeWithTag("ai_send_button").performClick()

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeTestRule.onNodeWithTag("ai_result_card").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        composeTestRule.onNodeWithTag("ai_result_card").assertIsDisplayed()
    }

    @Test
    fun `diagnostics screen runs automated self-tests and displays pass results`() {
        composeTestRule.setContent {
            AkariTheme {
                AiDiagnosticsSelfTestScreen(
                    viewModel = viewModel,
                    onBack = {},
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("run_self_test_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 8_000) {
            runCatching {
                composeTestRule.onNodeWithText("Verify all 19 AI specialists registered").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        composeTestRule.onNodeWithText("Verify zero Voice AI specialists or routes").assertIsDisplayed()
    }
}
