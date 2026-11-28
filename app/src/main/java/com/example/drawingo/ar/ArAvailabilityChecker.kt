package com.example.drawingo.ar

import android.content.Context
import com.google.ar.core.ArCoreApk
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.coroutines.coroutineContext

/**
 * Checks ARCore availability safely on the device. Since AR is declared optional in the manifest,
 * this is required to gracefully fallback to 2D for unsupported devices.
 */
class ArAvailabilityChecker {

    suspend fun checkAvailability(context: Context): ArCoreApk.Availability {
        var availability = ArCoreApk.getInstance().checkAvailability(context)

        // If availability is UNKNOWN_CHECKING, wait up to a few times for it to resolve
        var retries = 5
        while (availability == ArCoreApk.Availability.UNKNOWN_CHECKING && retries > 0 && kotlinx.coroutines.currentCoroutineContext().isActive) {
            delay(200L)
            availability = ArCoreApk.getInstance().checkAvailability(context)
            retries--
        }

        return availability
    }

    suspend fun isSupported(context: Context): Boolean {
        val availability = checkAvailability(context)
        return availability == ArCoreApk.Availability.SUPPORTED_INSTALLED ||
               availability == ArCoreApk.Availability.SUPPORTED_APK_TOO_OLD ||
               availability == ArCoreApk.Availability.SUPPORTED_NOT_INSTALLED
    }
}
