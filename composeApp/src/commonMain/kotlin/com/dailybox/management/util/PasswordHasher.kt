package com.dailybox.management.util

import org.kotlincrypto.hash.sha2.SHA256

@OptIn(ExperimentalStdlibApi::class)
object PasswordHasher {
    fun hash(password: String): String {
        return SHA256().digest(password.encodeToByteArray()).toHexString()
    }
}
