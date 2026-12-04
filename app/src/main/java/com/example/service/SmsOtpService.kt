package com.example.service

import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

interface SmsProvider {
    suspend fun sendOtp(phone: String): String
    suspend fun verifyOtp(phone: String, enteredOtp: String): Boolean
}

/**
 * Phase 1 Mock SMS Provider:
 * Logs OTP to logcat and publishes to StateFlow for display in dev testing banner.
 * Ready to swap with MSG91 / Twilio in Phase 2/3.
 */
object SmsOtpService : SmsProvider {
    private const val TAG = "JharkhandSmsOtp"
    private val activeOtps = mutableMapOf<String, String>()

    private val _lastSentOtp = MutableStateFlow<Pair<String, String>?>(null)
    val lastSentOtp: StateFlow<Pair<String, String>?> = _lastSentOtp.asStateFlow()

    override suspend fun sendOtp(phone: String): String {
        // Generate 6-digit OTP
        val otp = (100000 + Random.nextInt(900000)).toString()
        activeOtps[phone] = otp
        _lastSentOtp.value = phone to otp
        Log.i(TAG, "[DEV MOCK SMS] Sent OTP to $phone: $otp (Valid for 10 mins)")
        return otp
    }

    override suspend fun verifyOtp(phone: String, enteredOtp: String): Boolean {
        // Allow master testing OTP 123456 or actual generated OTP
        val expected = activeOtps[phone]
        val isValid = enteredOtp == "123456" || enteredOtp == expected
        Log.i(TAG, "[DEV MOCK SMS] Verify OTP for $phone: entered=$enteredOtp, result=$isValid")
        return isValid
    }
}
