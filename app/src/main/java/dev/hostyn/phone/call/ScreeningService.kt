package dev.hostyn.phone.call

import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService
import android.util.Log
import dev.hostyn.phone.PhoneApp
import dev.hostyn.phone.data.isCommercialNumber
import dev.hostyn.phone.data.lookupNumber

/**
 * Telecom asks the default phone app's screening service about every incoming call, after it has
 * already rejected the numbers on the system block list. Calls rejected here still go to the call
 * log, as blocked calls, without a missed call notification.
 *
 * It only blocks; how a call is labelled (e.g. as commercial) is up to [CallManager] and the screens.
 */
class ScreeningService : CallScreeningService() {
    override fun onScreenCall(details: Call.Details) {
        val incoming = Build.VERSION.SDK_INT < 29 || details.callDirection == Call.Details.DIRECTION_INCOMING
        val number = details.handle?.schemeSpecificPart.orEmpty()
        val settings = (applicationContext as PhoneApp).settings
        // A 400 number the user saved as a contact still gets through.
        val block = incoming && settings.blockCommercialCalls && isCommercialNumber(this, number) &&
            contentResolver.lookupNumber(number) == null

        val response = CallResponse.Builder()
        if (block) {
            Log.i(TAG, "Blocking a commercial call")
            response
                .setDisallowCall(true)
                .setRejectCall(true)
                .setSkipCallLog(false)
                .setSkipNotification(true)
        }
        try {
            respondToCall(details, response.build())
        } catch (e: Exception) {
            Log.w(TAG, "Could not answer the call screening request", e)
        }
    }

    private companion object {
        const val TAG = "ScreeningService"
    }
}
