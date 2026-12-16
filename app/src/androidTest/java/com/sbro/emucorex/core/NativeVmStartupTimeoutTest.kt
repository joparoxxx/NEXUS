package com.sbro.emucorex.core

import android.content.Context
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class NativeVmStartupTimeoutTest {
    @Test
    fun startupTimeoutCleanupResetsStateAndJoinsWorker() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertTrue("NEXUS ARM64 native core must load for this test", NativeApp.hasNativeCore)
        assertFalse("The native VM must be stopped before the isolated regression", NativeApp.hasValidVm())

        val originalDataRoot = NativeApp.dataRoot(context).canonicalFile
        val nativeLibraryDir = context.applicationInfo.nativeLibraryDir.orEmpty()
        assertTrue("Native library directory must be configured", nativeLibraryDir.isNotBlank())
        val isolatedRoot = File(context.cacheDir, "vm-timeout-test-${System.nanoTime()}").canonicalFile
        assertTrue("Could not create isolated native test root", isolatedRoot.mkdirs() || isolatedRoot.isDirectory)

        var initializedForTest = false
        try {
            NativeApp.setNativeLibraryDir(nativeLibraryDir)
            initializedForTest = true
            val passed = NativeApp.runVmStartupTimeoutCleanupSelfTest(
                isolatedRoot.absolutePath,
                Build.VERSION.SDK_INT,
            )
            assertTrue("Native VM startup timeout cleanup regression failed", passed)
            assertFalse("Native runtime must not remain active after cleanup", NativeApp.hasValidVm())
        } finally {
            try {
                if (initializedForTest) {
                    NativeApp.shutdown()
                    NativeApp.initialize(originalDataRoot.absolutePath, Build.VERSION.SDK_INT)
                    NativeApp.setNativeLibraryDir(nativeLibraryDir)
                }
            } finally {
                isolatedRoot.deleteRecursively()
            }
        }
    }
}
