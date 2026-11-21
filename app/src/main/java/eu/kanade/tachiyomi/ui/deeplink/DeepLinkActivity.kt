package eu.kanade.tachiyomi.ui.deeplink

import android.app.Activity
import android.app.SearchManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import eu.kanade.tachiyomi.ui.main.MainActivity

class DeepLinkActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        DeepLinkIntentSanitizer.sanitize(this, intent)?.let(::startActivity)
        finish()
    }
}

/**
 * Sanitizes intents received by the exported deep-link entry point.
 *
 * Never forward the incoming Intent itself: it may contain attacker-controlled flags,
 * data, ClipData, selectors, categories or arbitrary extras.
 */
internal object DeepLinkIntentSanitizer {

    fun sanitize(context: Context, incoming: Intent): Intent? {
        val action = incoming.action ?: return null
        val safeIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        }

        when (action) {
            Intent.ACTION_SEARCH, GOOGLE_SEARCH_ACTION -> {
                safeIntent.action = action
                incoming.copyStringExtraTo(safeIntent, SearchManager.QUERY)
                if (action == GOOGLE_SEARCH_ACTION) {
                    incoming.copyStringExtraTo(safeIntent, Intent.EXTRA_TEXT)
                }
            }

            Intent.ACTION_SEND -> {
                safeIntent.action = action
                incoming.copyStringExtraTo(safeIntent, Intent.EXTRA_TEXT)
            }

            INTENT_SEARCH -> {
                safeIntent.action = action
                incoming.copyStringExtraTo(safeIntent, INTENT_SEARCH_QUERY)
                incoming.copyStringExtraTo(safeIntent, INTENT_SEARCH_FILTER)
            }

            Intent.ACTION_APPLICATION_PREFERENCES -> {
                safeIntent.action = action
            }

            else -> return null
        }

        return safeIntent
    }

    private fun Intent.copyStringExtraTo(destination: Intent, key: String) {
        val value = try {
            getStringExtra(key)
        } catch (_: RuntimeException) {
            null
        }
        if (value != null) destination.putExtra(key, value)
    }

    private const val GOOGLE_SEARCH_ACTION = "com.google.android.gms.actions.SEARCH_ACTION"
    private const val INTENT_SEARCH = "eu.kanade.tachiyomi.SEARCH"
    private const val INTENT_SEARCH_QUERY = "query"
    private const val INTENT_SEARCH_FILTER = "filter"
}
