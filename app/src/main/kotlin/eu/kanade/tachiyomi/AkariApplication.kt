package eu.kanade.tachiyomi

import android.app.Application

class AkariApplication : Application() {
    val graph: AkariAppGraph by lazy { AkariAppGraph(this) }
}
