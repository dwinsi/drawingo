package com.example.drawingo.ar

import android.os.Build
import androidx.test.core.app.ApplicationProvider
import com.google.ar.core.ArCoreApk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.UPSIDE_DOWN_CAKE], shadows = [ShadowArCoreApk::class])
class ArAvailabilityCheckerTest {

    private val checker = ArAvailabilityChecker()

    @Test
    fun isSupported_whenDeviceUnsupported_returnsFalse() = runTest {
        ShadowArCoreApk.mockAvailability = ArCoreApk.Availability.UNSUPPORTED_DEVICE_NOT_CAPABLE

        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val supported = checker.isSupported(context)

        assertFalse("Device marked as unsupported should return false", supported)
    }
}

// Minimal shadow to mock the static ARCore getInstance() call
@Implements(ArCoreApk::class)
class ShadowArCoreApk {
    companion object {
        var mockAvailability = ArCoreApk.Availability.UNKNOWN_ERROR

        @JvmStatic
        @Implementation
        fun getInstance(): ArCoreApk {
            return object : ArCoreApk() {
                override fun checkAvailability(context: android.content.Context?) = mockAvailability
                override fun requestInstall(activity: android.app.Activity?, userRequestedInstall: Boolean) = InstallStatus.INSTALLED
                override fun requestInstall(activity: android.app.Activity?, userRequestedInstall: Boolean, behavior: InstallBehavior, userMessageType: UserMessageType) = InstallStatus.INSTALLED
            }
        }
    }
}
