package com.nlhd.numberblockingapp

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
        val phoneNumber = callDetails.handle?.schemeSpecificPart ?: return

        val isContact = isInContacts(phoneNumber)

        val response = CallResponse.Builder()

        if (!isContact) {
            response
                .setDisallowCall(true)
                .setRejectCall(true)
                .setSkipCallLog(false)
                .setSkipNotification(true)

        }

        respondToCall(
            callDetails,
            response.build()
        )
    }


    private fun isInContacts(number: String): Boolean {

        val uri =
            Uri.withAppendedPath(
                ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                Uri.encode(number)
            )

        val cursor = contentResolver.query(
            uri,
            arrayOf(
                ContactsContract.PhoneLookup._ID
            ),
            null,
            null,
            null
        )

        val found = cursor?.moveToFirst() == true

        cursor?.close()

        return found
    }
}