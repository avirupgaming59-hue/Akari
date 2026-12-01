package eu.kanade.tachiyomi.ui.deeplink

import android.app.SearchManager
import android.content.ClipData
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import eu.kanade.tachiyomi.ui.main.MainActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DeepLinkIntentSanitizerTest {

    @Test
    fun searchIntentCopiesOnlyAllowedStringExtraAndDropsUntrustedFields() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val incoming = Intent(Intent.ACTION_SEARCH).apply {
            putExtra(SearchManager.QUERY, "manga search")
            putExtra("attacker_extra", Intent("attacker.action"))
            data = Uri.parse("https://attacker.invalid/payload")
            clipData = ClipData.newPlainText("payload", "untrusted")
            selector = Intent("attacker.selector")
            addCategory("attacker.category")
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NO_HISTORY
        }

        val sanitized = DeepLinkIntentSanitizer.sanitize(context, incoming)

        assertNotNull(sanitized)
        sanitized!!
        assertEquals(Intent.ACTION_SEARCH, sanitized.action)
        assertEquals("manga search", sanitized.getStringExtra(SearchManager.QUERY))
        assertFalse(sanitized.hasExtra("attacker_extra"))
        assertNull(sanitized.data)
        assertNull(sanitized.clipData)
        assertNull(sanitized.selector)
        assertTrue(sanitized.categories.isNullOrEmpty())
        assertEquals(
            ComponentName(context, MainActivity::class.java),
            sanitized.component,
        )
        assertEquals(
            Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK,
            sanitized.flags,
        )
    }

    @Test
    fun googleSearchIntentPreservesQueryAndTextAsStrings() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val incoming = Intent("com.google.android.gms.actions.SEARCH_ACTION").apply {
            putExtra(SearchManager.QUERY, "manga")
            putExtra(Intent.EXTRA_TEXT, "manga text")
            putExtra("unexpected", "must not pass")
        }

        val sanitized = DeepLinkIntentSanitizer.sanitize(context, incoming)

        assertNotNull(sanitized)
        assertEquals("com.google.android.gms.actions.SEARCH_ACTION", sanitized?.action)
        assertEquals("manga", sanitized?.getStringExtra(SearchManager.QUERY))
        assertEquals("manga text", sanitized?.getStringExtra(Intent.EXTRA_TEXT))
        assertFalse(sanitized?.hasExtra("unexpected") == true)
    }

    @Test
    fun customSearchIntentCopiesOnlyQueryAndFilter() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val incoming = Intent("eu.kanade.tachiyomi.SEARCH").apply {
            putExtra("query", "one piece")
            putExtra("filter", "english")
            putExtra("unexpected", "must not pass")
        }

        val sanitized = DeepLinkIntentSanitizer.sanitize(context, incoming)

        assertNotNull(sanitized)
        assertEquals("eu.kanade.tachiyomi.SEARCH", sanitized?.action)
        assertEquals("one piece", sanitized?.getStringExtra("query"))
        assertEquals("english", sanitized?.getStringExtra("filter"))
        assertFalse(sanitized?.hasExtra("unexpected") == true)
    }

    @Test
    fun unknownActionIsRejected() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        val sanitized = DeepLinkIntentSanitizer.sanitize(
            context,
            Intent("attacker.action").putExtra("payload", "untrusted"),
        )

        assertNull(sanitized)
    }
}
