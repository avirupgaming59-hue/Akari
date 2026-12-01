package com.akari.reader

import com.akari.reader.core.model.TranslationStyle
import com.akari.reader.data.ai.GlossaryPromptBuilder
import com.akari.reader.data.local.GlossaryEntryEntity
import com.akari.reader.localization.AkariStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalizationAndGlossaryTest {

    @Test
    fun `built-in and custom language packs resolve correctly`() {
        val bn = AkariStrings.resolve("bn", emptyMap())
        assertEquals("লাইব্রেরি", bn.navLibrary)

        val ja = AkariStrings.resolve("ja", emptyMap())
        assertEquals("ライブラリ", ja.navLibrary)

        val customPacks = mapOf(
            "ko" to """{"navLibrary": "서재", "navBrowse": "탐색"}""",
        )
        val ko = AkariStrings.resolve("ko", customPacks)
        assertEquals("서재", ko.navLibrary)
        assertEquals("탐색", ko.navBrowse)
    }

    @Test
    fun `glossary prompt builder injects matching terms`() {
        val glossary = listOf(
            GlossaryEntryEntity(
                id = 1L,
                sourceTerm = "Akari",
                targetTerm = "আকারি",
                targetLanguage = "bn",
                notes = "Keep proper noun",
            ),
            GlossaryEntryEntity(
                id = 2L,
                sourceTerm = "UnrelatedTerm",
                targetTerm = "Ignore",
                targetLanguage = "bn",
            ),
        )

        val prompt = GlossaryPromptBuilder.buildTranslationPrompt(
            sourceText = "Akari opened the ancient lantern.",
            targetLanguageLabel = "Bengali (বাংলা)",
            style = TranslationStyle.LITERARY,
            glossary = glossary,
        )

        assertTrue(prompt.contains("আকারি"))
        assertTrue(!prompt.contains("UnrelatedTerm"))
        assertTrue(prompt.contains("Bengali"))
    }
}
