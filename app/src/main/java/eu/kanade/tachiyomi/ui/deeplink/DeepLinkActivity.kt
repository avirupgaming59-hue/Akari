package eu.kanade.tachiyomi.ui.deeplink

import android.app.Activity
import android.app.SearchManager
import android.content.Intent
import android.os.Bundle
import eu.kanade.tachiyomi.ui.main.MainActivity

/**
 * Forwards only the small set of public search/preferences intents supported by the app.
 *
 * This activity is exported, so forwarding the incoming Intent itself would also forward
 * attacker-controlled flags, data, ClipData, selectors and arbitrary extras to MainActivity.
 */
class DeepLinkActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val safeIntent = createSafeMainIntent(intent)
        if (safeIntent != null) {
            startActivity(safeIntent)
        }
        finish()
    }

    private fun createSafeMainIntent(incoming: Intent): Intent? {
        val action = incoming.action ?: return null
        val safeIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        }

        when (action) {
            Intent.ACTION_SEARCH,
            GOOGLE_SEARCH_ACTION,
            -> {
                safeIntent.action = action
                incoming.copyStringExtraTo(safeIntent, SearchManager.QUERY)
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

    /**
     * Copy only string values. Malformed or unexpected parcelables must not be allowed to
     * make this exported entry point crash or reach the destination activity.
     */
    private fun Intent.copyStringExtraTo(destination: Intent, key: String) {
        val value = try {
            getStringExtra(key)
        } catch (_: RuntimeException) {
            null
        }
        if (value != null) destination.putExtra(key, value)
    }

    private companion object {
        const val GOOGLE_SEARCH_ACTION = "com.google.android.gms.actions.SEARCH_ACTION"
        const val INTENT_SEARCH = "eu.kanade.tachiyomi.SEARCH"
        const val INTENT_SEARCH_QUERY = "query"
        const val INTENT_SEARCH_FILTER = "filter"
    }
}
