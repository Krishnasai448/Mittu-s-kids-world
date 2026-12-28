package com.example.data.local

import java.security.MessageDigest

object PinSecurity {
    private const val SALT = "mittu_kids_world_local_pin_v1"

    fun hashPin(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$SALT:$pin".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun isValidFormat(pin: String): Boolean = pin.length == 4 && pin.all { it.isDigit() }

    fun verifyPin(candidate: String, storedHash: String): Boolean {
        if (storedHash.isBlank() || !isValidFormat(candidate)) return false
        return MessageDigest.isEqual(
            hashPin(candidate).toByteArray(Charsets.UTF_8),
            storedHash.toByteArray(Charsets.UTF_8)
        )
    }

    fun isBedtimeNow(currentHour: Int, startHour: Int, endHour: Int): Boolean {
        return if (startHour == endHour) {
            false
        } else if (startHour < endHour) {
            currentHour in startHour until endHour
        } else {
            currentHour >= startHour || currentHour < endHour
        }
    }
}
