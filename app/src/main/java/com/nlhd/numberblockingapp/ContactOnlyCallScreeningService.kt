package com.nlhd.numberblockingapp

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import android.telecom.Call
import android.telecom.CallScreeningService
import android.util.Log

class ContactOnlyCallScreeningService : CallScreeningService() {

    override fun onCreate() {
        super.onCreate()
        Log.d("AAA", "onCreate")
    }

    override fun onScreenCall(callDetails: Call.Details) {
        Log.d("AAA", "onScreenCall")

        // Kiểm tra xem tính năng chặn có đang được bật không
        val prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val isEnabled = prefs.getBoolean("blocking_enabled", false)

        if (!isEnabled) {
            // Nếu không bật, cho phép cuộc gọi đi qua
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }

        // Chỉ xử lý cuộc gọi ĐẾN
        /*if (callDetails.callDirection != Call.Details.DIRECTION_INCOMING) {
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }*/

        val phoneNumber = callDetails.handle?.schemeSpecificPart

        if (phoneNumber == null) {
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }

        val isContact = isInContacts(phoneNumber)
        val response = CallResponse.Builder()

        if (!isContact) {
            Log.d("AAA", "Blocking non-contact: $phoneNumber")
            response
                .setDisallowCall(true)
                .setRejectCall(true)
                .setSkipCallLog(false)
                .setSkipNotification(true)
        }

        respondToCall(callDetails, response.build())
    }

    private fun isInContacts(number: String): Boolean {
        val uri = Uri.withAppendedPath(
            ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
            Uri.encode(number)
        )

        val cursor = contentResolver.query(
            uri,
            arrayOf(ContactsContract.PhoneLookup._ID),
            null,
            null,
            null
        )

        val found = cursor?.use { it.moveToFirst() } ?: false
        return found
    }
}
