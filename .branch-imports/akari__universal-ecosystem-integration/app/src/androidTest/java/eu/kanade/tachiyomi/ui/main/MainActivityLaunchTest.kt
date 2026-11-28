package eu.kanade.tachiyomi.ui.main

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityLaunchTest {

    @Test
    fun mainActivityLaunchesAndOwnsForegroundWindow() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val targetContext = instrumentation.targetContext
        val launchIntent = targetContext.packageManager.getLaunchIntentForPackage(targetContext.packageName)

        assertNotNull("The application must expose a launcher activity", launchIntent)

        launchIntent!!.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        targetContext.startActivity(launchIntent)

        val device = UiDevice.getInstance(instrumentation)
        val appWindowVisible = device.wait(
            Until.hasObject(By.pkg(targetContext.packageName).depth(0)),
            20_000,
        )

        assertTrue("The app did not obtain a foreground window after launch", appWindowVisible)
        device.waitForIdle()
    }
}
