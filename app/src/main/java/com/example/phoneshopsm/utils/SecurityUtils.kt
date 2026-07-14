package com.example.phoneshopsm.utils

import java.security.MessageDigest

object SecurityUtils {
    /**
     * Hashes a plain text password using SHA-256 and returns a hex string.
     */
    fun hashPassword(password: String): String {
        val bytes = password.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }
}
