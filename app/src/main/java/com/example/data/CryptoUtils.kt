package com.example.data

import android.util.Base64
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

object CryptoUtils {

    private const val ALGORITHM = "AES"

    // Generates a reproducible SecretKeySpec from a passcode or string
    private fun generateKey(password: String): SecretKeySpec {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = password.toByteArray(Charsets.UTF_8)
        val hash = digest.digest(bytes)
        return SecretKeySpec(hash.copyOf(16), ALGORITHM) // 128-bit key for AES
    }

    /**
     * Encrypts the plaintext using AES and returns a Base64 encoded ciphertext
     */
    fun encrypt(plainText: String, keyString: String): String {
        return try {
            val key = generateKey(keyString)
            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.ENCRYPT_MODE, key)
            val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            Base64.encodeToString(encryptedBytes, Base64.NO_WRAP)
        } catch (e: Exception) {
            "ERR_ENCRYPT_FAIL: ${e.localizedMessage}"
        }
    }

    /**
     * Decrypts the Base64 ciphertext using the AES key
     */
    fun decrypt(cipherText: String, keyString: String): String {
        return try {
            val key = generateKey(keyString)
            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, key)
            val decodedBytes = Base64.decode(cipherText, Base64.NO_WRAP)
            val decryptedBytes = cipher.doFinal(decodedBytes)
            String(decryptedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            "ERR_DECRYPT_FAIL"
        }
    }

    /**
     * Simple SHA-256 generator for file integrity hashes
     */
    fun sha256(text: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(text.toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { String.format("%02x", it) }
    }
}
