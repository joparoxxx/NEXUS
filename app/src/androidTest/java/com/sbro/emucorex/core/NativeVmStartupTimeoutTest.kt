package com.sbro.emucorex.core

import android.os.Build
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NativeVmStartupTimeoutTest {
    @Test
    fun startupTimeoutCleanupResetsStateAndJoinsWorker() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertTrue("NEXUS ARM64 native core must load for this test", NativeApp.hasNativeCore)

        val passed = NativeApp.runVmStartupTimeoutCleanupSelfTest(
            context.filesDir.absolutePath,
            Build.VERSION.SDK_INT,
        )

        assertTrue("Native VM startup timeout cleanup regression failed", passed)
        assertFalse("Native runtime must not remain active after cleanup", NativeApp.hasValidVm())
    }
}
