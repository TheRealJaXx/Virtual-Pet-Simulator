package com.aistudio.pocketpal.shared

import java.security.MessageDigest
import java.security.SecureRandom

data class SaltedPinHash(
  val saltHex: String,
  val hashHex: String,
)

object ResetPinCrypto {
  const val MIN_PIN_LENGTH = 4
  const val MAX_PIN_LENGTH = 8
  private const val SALT_BYTES = 16
  private const val ITERATIONS = 10_000

  fun validateNewPin(pin: String, confirmPin: String): String? {
    val clean = pin.trim()
    if (clean.length < MIN_PIN_LENGTH || clean.length > MAX_PIN_LENGTH) {
      return "Enter a ${MIN_PIN_LENGTH}-${MAX_PIN_LENGTH} digit PIN."
    }
    if (!clean.all { it.isDigit() }) {
      return "Use digits 0-9 only for your secret PIN."
    }
    if (clean != confirmPin.trim()) {
      return "PINs do not match."
    }
    return null
  }

  fun hashNewPin(pin: String): SaltedPinHash {
    val salt = ByteArray(SALT_BYTES)
    SecureRandom().nextBytes(salt)
    val saltHex = salt.toHex()
    val hashHex = deriveHashHex(pin.trim(), saltHex)
    return SaltedPinHash(saltHex = saltHex, hashHex = hashHex)
  }

  fun verifyPin(pin: String, saltHex: String, expectedHashHex: String): Boolean {
    val clean = pin.trim()
    if (clean.isEmpty() || saltHex.isBlank() || expectedHashHex.isBlank()) return false
    val candidateHex = deriveHashHex(clean, saltHex)
    return MessageDigest.isEqual(
      candidateHex.toByteArray(Charsets.UTF_8),
      expectedHashHex.toByteArray(Charsets.UTF_8),
    )
  }

  private fun deriveHashHex(pin: String, saltHex: String): String {
    val digest = MessageDigest.getInstance("SHA-256")
    var state = digest.digest("$saltHex:$pin".toByteArray(Charsets.UTF_8))
    val saltBytes = saltHex.toByteArray(Charsets.UTF_8)
    repeat(ITERATIONS) {
      digest.reset()
      digest.update(state)
      digest.update(saltBytes)
      state = digest.digest()
    }
    return state.toHex()
  }

  private fun ByteArray.toHex(): String =
    joinToString(separator = "") { b -> "%02x".format(b.toInt() and 0xFF) }
}
