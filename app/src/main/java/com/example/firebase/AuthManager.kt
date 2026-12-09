package com.example.firebase

import java.security.SecureRandom

data class OtpChallenge(
    val phoneNumber: String,
    val code: String,
    val expiresAtMillis: Long
)

object AuthManager {
    private val secureRandom = SecureRandom()
    private const val OTP_VALIDITY_MS = 2 * 60 * 1000L

    fun createOtpChallenge(rawTenDigitPhone: String): Result<OtpChallenge> {
        val digits = rawTenDigitPhone.filter { it.isDigit() }
        if (digits.length != 10) {
            return Result.failure(IllegalArgumentException("Please enter a valid 10-digit Indian mobile number."))
        }
        val codeInt = 100_000 + secureRandom.nextInt(900_000)
        return Result.success(
            OtpChallenge(
                phoneNumber = digits,
                code = codeInt.toString(),
                expiresAtMillis = System.currentTimeMillis() + OTP_VALIDITY_MS
            )
        )
    }

    fun verifyOtp(challenge: OtpChallenge?, enteredCode: String): Result<String> {
        if (challenge == null) {
            return Result.failure(IllegalStateException("Please request an OTP first."))
        }
        if (System.currentTimeMillis() > challenge.expiresAtMillis) {
            return Result.failure(IllegalStateException("OTP expired. Please tap Resend OTP."))
        }
        val clean = enteredCode.filter { it.isDigit() }
        if (clean.length != 6) {
            return Result.failure(IllegalArgumentException("Please enter all 6 digits of the OTP."))
        }
        if (clean != challenge.code) {
            return Result.failure(IllegalArgumentException("Incorrect OTP code. Please check and enter again."))
        }
        return Result.success(challenge.phoneNumber)
    }
}
