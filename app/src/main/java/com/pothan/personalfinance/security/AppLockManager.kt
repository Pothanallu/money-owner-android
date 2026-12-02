package com.pothan.personalfinance.security

import android.content.Context
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom

class AppLockManager(
    context: Context
) {

    private val preferences =
        context.getSharedPreferences(
            "app_lock_preferences",
            Context.MODE_PRIVATE
        )

    companion object {

        private const val KEY_ENABLED =
            "app_lock_enabled"

        private const val KEY_PIN_HASH =
            "app_lock_pin_hash"

        private const val KEY_RECOVERY_QUESTION =
            "app_lock_recovery_question"

        private const val KEY_RECOVERY_ANSWER_HASH =
            "app_lock_recovery_answer_hash"

        private const val KEY_RECOVERY_SALT =
            "app_lock_recovery_salt"

        private const val KEY_BIOMETRIC_ENABLED =
            "app_lock_biometric_enabled"

        private const val KEY_PIN_SALT =
            "app_lock_pin_salt"

        private const val KEY_FAILED_ATTEMPTS =
            "app_lock_failed_attempts"

        private const val KEY_LOCKOUT_UNTIL =
            "app_lock_lockout_until"

        private const val MAX_FAILED_ATTEMPTS =
            5

        private const val LOCKOUT_DURATION_MILLIS =
            30_000L
    }


    /*
     * =====================================================
     * APP LOCK STATUS
     * =====================================================
     */

    fun isAppLockEnabled(): Boolean {

        return preferences.getBoolean(
            KEY_ENABLED,
            false
        )
    }


    /*
     * =====================================================
     * BIOMETRIC
     * =====================================================
     */

    fun isBiometricEnabled(): Boolean {

        return preferences.getBoolean(
            KEY_BIOMETRIC_ENABLED,
            true
        )
    }

    fun setBiometricEnabled(
        enabled: Boolean
    ) {

        preferences
            .edit()
            .putBoolean(
                KEY_BIOMETRIC_ENABLED,
                enabled
            )
            .apply()
    }


    /*
     * =====================================================
     * SAVE APP LOCK
     * =====================================================
     */

    fun enableAppLock(
        pin: String,
        recoveryQuestion: String,
        recoveryAnswer: String
    ) {

        require(
            pin.length in 4..6
        ) {
            "PIN must contain 4 to 6 digits."
        }

        require(
            pin.all { it.isDigit() }
        ) {
            "PIN must contain digits only."
        }

        require(
            recoveryQuestion.isNotBlank()
        ) {
            "Recovery question cannot be empty."
        }

        require(
            recoveryAnswer.isNotBlank()
        ) {
            "Recovery answer cannot be empty."
        }


        val pinSalt =
            generateSalt()

        val recoverySalt =
            generateSalt()


        val pinHash =
            hashValue(
                value =
                    pin,

                salt =
                    pinSalt
            )


        val recoveryAnswerHash =
            hashValue(
                value =
                    normalizeAnswer(
                        recoveryAnswer
                    ),

                salt =
                    recoverySalt
            )


        preferences
            .edit()

            .putBoolean(
                KEY_ENABLED,
                true
            )

            .putString(
                KEY_PIN_HASH,
                pinHash
            )

            .putString(
                KEY_PIN_SALT,
                pinSalt
            )

            .putString(
                KEY_RECOVERY_QUESTION,
                recoveryQuestion
            )

            .putString(
                KEY_RECOVERY_ANSWER_HASH,
                recoveryAnswerHash
            )

            .putString(
                KEY_RECOVERY_SALT,
                recoverySalt
            )

            .putBoolean(
                KEY_BIOMETRIC_ENABLED,
                true
            )

            .putInt(
                KEY_FAILED_ATTEMPTS,
                0
            )

            .putLong(
                KEY_LOCKOUT_UNTIL,
                0L
            )

            .apply()
    }


    /*
     * =====================================================
     * DISABLE APP LOCK
     * =====================================================
     */

    fun disableAppLock() {

        preferences
            .edit()

            .putBoolean(
                KEY_ENABLED,
                false
            )

            .remove(
                KEY_PIN_HASH
            )

            .remove(
                KEY_PIN_SALT
            )

            .remove(
                KEY_RECOVERY_QUESTION
            )

            .remove(
                KEY_RECOVERY_ANSWER_HASH
            )

            .remove(
                KEY_RECOVERY_SALT
            )

            .remove(
                KEY_BIOMETRIC_ENABLED
            )

            .putInt(
                KEY_FAILED_ATTEMPTS,
                0
            )

            .putLong(
                KEY_LOCKOUT_UNTIL,
                0L
            )

            .apply()
    }


    /*
     * =====================================================
     * VERIFY PIN
     * =====================================================
     */

    fun verifyPin(
        pin: String
    ): Boolean {

        if (
            isLockedOut()
        ) {
            return false
        }


        val storedHash =
            preferences.getString(
                KEY_PIN_HASH,
                null
            )
                ?: return false


        val salt =
            preferences.getString(
                KEY_PIN_SALT,
                null
            )
                ?: return false


        val enteredHash =
            hashValue(
                value =
                    pin,

                salt =
                    salt
            )


        val matches =
            MessageDigest
                .isEqual(
                    storedHash.toByteArray(),
                    enteredHash.toByteArray()
                )


        if (matches) {

            resetFailedAttempts()

            return true
        }


        registerFailedAttempt()

        return false
    }


    /*
     * =====================================================
     * RECOVERY QUESTION
     * =====================================================
     */

    fun getRecoveryQuestion():
            String? {

        return preferences.getString(
            KEY_RECOVERY_QUESTION,
            null
        )
    }


    /*
     * =====================================================
     * VERIFY RECOVERY ANSWER
     * =====================================================
     */

    fun verifyRecoveryAnswer(
        answer: String
    ): Boolean {

        val storedHash =
            preferences.getString(
                KEY_RECOVERY_ANSWER_HASH,
                null
            )
                ?: return false


        val salt =
            preferences.getString(
                KEY_RECOVERY_SALT,
                null
            )
                ?: return false


        val enteredHash =
            hashValue(
                value =
                    normalizeAnswer(
                        answer
                    ),

                salt =
                    salt
            )


        return MessageDigest
            .isEqual(
                storedHash.toByteArray(),
                enteredHash.toByteArray()
            )
    }


    /*
     * =====================================================
     * RESET PIN USING RECOVERY
     * =====================================================
     */

    fun resetPin(
        newPin: String
    ) {

        require(
            newPin.length in 4..6
        ) {
            "PIN must contain 4 to 6 digits."
        }

        require(
            newPin.all { it.isDigit() }
        ) {
            "PIN must contain digits only."
        }


        val salt =
            generateSalt()


        val hash =
            hashValue(
                value =
                    newPin,

                salt =
                    salt
            )


        preferences
            .edit()

            .putString(
                KEY_PIN_HASH,
                hash
            )

            .putString(
                KEY_PIN_SALT,
                salt
            )

            .putInt(
                KEY_FAILED_ATTEMPTS,
                0
            )

            .putLong(
                KEY_LOCKOUT_UNTIL,
                0L
            )

            .apply()
    }


    /*
     * =====================================================
     * CHANGE PIN
     * =====================================================
     */

    fun changePin(
        currentPin: String,
        newPin: String
    ): Boolean {

        if (
            !verifyPin(
                currentPin
            )
        ) {
            return false
        }


        resetPin(
            newPin
        )

        return true
    }


    /*
     * =====================================================
     * LOCKOUT
     * =====================================================
     */

    fun isLockedOut(): Boolean {

        val lockoutUntil =
            preferences.getLong(
                KEY_LOCKOUT_UNTIL,
                0L
            )

        if (
            lockoutUntil == 0L
        ) {
            return false
        }


        if (
            System.currentTimeMillis()
            >= lockoutUntil
        ) {

            resetFailedAttempts()

            return false
        }


        return true
    }


    /*
     * =====================================================
     * REMAINING LOCKOUT TIME
     * =====================================================
     */

    fun getRemainingLockoutSeconds():
            Long {

        val lockoutUntil =
            preferences.getLong(
                KEY_LOCKOUT_UNTIL,
                0L
            )

        if (
            lockoutUntil == 0L
        ) {
            return 0L
        }


        val remaining =
            lockoutUntil -
                    System.currentTimeMillis()


        return if (
            remaining <= 0
        ) {

            resetFailedAttempts()

            0L

        } else {

            (remaining + 999) / 1000
        }
    }


    /*
     * =====================================================
     * FAILED ATTEMPTS
     * =====================================================
     */

    fun getFailedAttempts():
            Int {

        return preferences.getInt(
            KEY_FAILED_ATTEMPTS,
            0
        )
    }


    private fun registerFailedAttempt() {

        val currentAttempts =
            getFailedAttempts() + 1


        if (
            currentAttempts >=
            MAX_FAILED_ATTEMPTS
        ) {

            preferences
                .edit()

                .putInt(
                    KEY_FAILED_ATTEMPTS,
                    0
                )

                .putLong(
                    KEY_LOCKOUT_UNTIL,

                    System.currentTimeMillis() +
                            LOCKOUT_DURATION_MILLIS
                )

                .apply()

        } else {

            preferences
                .edit()

                .putInt(
                    KEY_FAILED_ATTEMPTS,
                    currentAttempts
                )

                .apply()
        }
    }


    private fun resetFailedAttempts() {

        preferences
            .edit()

            .putInt(
                KEY_FAILED_ATTEMPTS,
                0
            )

            .putLong(
                KEY_LOCKOUT_UNTIL,
                0L
            )

            .apply()
    }


    /*
     * =====================================================
     * NORMALIZE RECOVERY ANSWER
     * =====================================================
     */

    private fun normalizeAnswer(
        answer: String
    ): String {

        return answer
            .trim()
            .lowercase()
            .replace(
                Regex("\\s+"),
                " "
            )
    }


    /*
     * =====================================================
     * GENERATE RANDOM SALT
     * =====================================================
     */

    private fun generateSalt():
            String {

        val bytes =
            ByteArray(16)

        SecureRandom()
            .nextBytes(
                bytes
            )

        return Base64.encodeToString(
            bytes,
            Base64.NO_WRAP
        )
    }


    /*
     * =====================================================
     * HASH VALUE
     * =====================================================
     */

    private fun hashValue(
        value: String,
        salt: String
    ): String {

        val digest =
            MessageDigest.getInstance(
                "SHA-256"
            )


        val input =
            "$salt:$value"
                .toByteArray(
                    Charsets.UTF_8
                )


        val hash =
            digest.digest(
                input
            )


        return Base64.encodeToString(
            hash,
            Base64.NO_WRAP
        )
    }
}