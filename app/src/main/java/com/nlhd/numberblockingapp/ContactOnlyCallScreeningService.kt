package com.nlhd.numberblockingapp

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.ContactsContract
import android.telecom.Call
import android.telecom.CallScreeningService
import android.util.Log

class ContactOnlyCallScreeningService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        // Chỉ xử lý cuộc gọi đến
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (callDetails.callDirection != Call.Details.DIRECTION_INCOMING) {
                respondToCall(callDetails, CallResponse.Builder().build())
                return
            }
        }

        // 1. Lấy cấu hình từ SharedPreferences
        val prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val blockAllUnknown = prefs.getBoolean("blocking_enabled", false)
        val blockedPrefixes = prefs.getStringSet("blocked_prefixes", emptySet()) ?: emptySet()

        // 2. Lấy và giải mã số điện thoại từ chi tiết cuộc gọi
        val rawPhoneNumber = callDetails.handle?.schemeSpecificPart

        // Xử lý cuộc gọi từ số ẩn / không có SĐT
        if (rawPhoneNumber.isNullOrBlank()) {
            if (blockAllUnknown) {
                Log.d("CallScreeningService", "Chặn số ẩn (No Caller ID) do đang bật chặn tất cả số lạ")
                silenceRingerTemporarily()
                respondToCall(callDetails, createBlockResponse())
            } else {
                respondToCall(callDetails, CallResponse.Builder().build())
            }
            return
        }

        val decodedNumber = Uri.decode(rawPhoneNumber)
        val normalizedNumber = normalizePhoneNumber(decodedNumber)

        // 3. Nếu số đã có trong danh bạ -> Cho phép ngay lập tức
        if (isInContacts(normalizedNumber) || isInContacts(decodedNumber) || isInContacts(rawPhoneNumber)) {
            Log.d("CallScreeningService", "Số $normalizedNumber nằm trong danh bạ -> Cho phép")
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }

        // 4. Kiểm tra logic chặn số lạ
        var shouldBlock = false

        if (blockAllUnknown) {
            // Bật chặn TẤT CẢ số ngoài danh bạ
            shouldBlock = true
        } else if (blockedPrefixes.isNotEmpty()) {
            // Chỉ chặn các số lạ có đầu số nằm trong danh sách chọn
            if (blockedPrefixes.any { prefix -> normalizedNumber.startsWith(prefix) }) {
                shouldBlock = true
            }
        }

        // 5. Thực hiện phản hồi chặn hoặc cho phép
        if (shouldBlock) {
            Log.d("CallScreeningService", "Tắt tiếng ngay lập tức & Chặn cuộc gọi từ số lạ: $normalizedNumber")
            silenceRingerTemporarily()
            respondToCall(callDetails, createBlockResponse())
        } else {
            respondToCall(callDetails, CallResponse.Builder().build())
        }
    }

    private fun silenceRingerTemporarily() {
        try {
            val audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            audioManager.adjustStreamVolume(AudioManager.STREAM_RING, AudioManager.ADJUST_MUTE, 0)

            // Tự động bật lại chuông sau 3 giây để cuộc gọi bình thường sau đó vẫn reo
            Handler(Looper.getMainLooper()).postDelayed({
                try {
                    audioManager.adjustStreamVolume(AudioManager.STREAM_RING, AudioManager.ADJUST_UNMUTE, 0)
                } catch (e: Exception) {
                    Log.e("CallScreeningService", "Lỗi khi bật lại âm lượng chuông", e)
                }
            }, 3000)
        } catch (e: Exception) {
            Log.e("CallScreeningService", "Lỗi khi tắt tiếng chuông khẩn cấp", e)
        }
    }

    private fun createBlockResponse(): CallResponse {
        val builder = CallResponse.Builder()
            .setDisallowCall(true)
            .setRejectCall(true)
            .setSkipCallLog(false) // Vẫn ghi vào nhật ký cuộc gọi để người dùng biết
            .setSkipNotification(true) // Cho phép ẩn thông báo cuộc gọi đến

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            builder.setSilenceCall(true) // Tắt tiếng chuông ngay lập tức trên Android 10+
        }

        return builder.build()
    }

    private fun normalizePhoneNumber(rawNumber: String): String {
        val clean = rawNumber.replace(Regex("[^0-9+]"), "")
        return when {
            clean.startsWith("+84") -> "0" + clean.substring(3)
            clean.startsWith("84") && clean.length > 10 -> "0" + clean.substring(2)
            else -> clean
        }
    }

    private fun isInContacts(number: String): Boolean {
        if (checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            Log.w("CallScreeningService", "Chưa được cấp quyền READ_CONTACTS")
            return false
        }

        return try {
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
            found
        } catch (e: Exception) {
            Log.e("CallScreeningService", "Lỗi khi truy vấn danh bạ", e)
            false
        }
    }
}


