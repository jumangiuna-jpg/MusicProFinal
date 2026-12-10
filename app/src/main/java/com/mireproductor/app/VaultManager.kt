package com.mireproductor.app

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.io.File

object VaultManager {
    private const val PREFS_NAME = "vault_secure_prefs"
    private const val KEY_NORMAL = "pass_normal"
    private const val KEY_PANIC = "pass_panic"
    
    // Contraseñas por defecto
    private const val DEFAULT_NORMAL = "1234"
    private const val DEFAULT_PANIC = "0000"

    private fun getSecurePrefs(context: Context): EncryptedSharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        return EncryptedSharedPreferences.create(
            context, PREFS_NAME, masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        ) as EncryptedSharedPreferences
    }

    fun getNormalPass(context: Context): String = getSecurePrefs(context).getString(KEY_NORMAL, DEFAULT_NORMAL) ?: DEFAULT_NORMAL
    fun getPanicPass(context: Context): String = getSecurePrefs(context).getString(KEY_PANIC, DEFAULT_PANIC) ?: DEFAULT_PANIC

    fun setPasswords(context: Context, normal: String, panic: String) {
        getSecurePrefs(context).edit()
            .putString(KEY_NORMAL, normal)
            .putString(KEY_PANIC, panic)
            .apply()
    }

    // Retorna 1 (Normal), 2 (Pánico) o 0 (Error)
    fun checkPassword(context: Context, input: String): Int {
        return when (input) {
            getNormalPass(context) -> 1
            getPanicPass(context) -> 2
            else -> 0
        }
    }

    fun getVaultDir(context: Context): File {
        val dir = File(context.filesDir, "vault_secret")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun wipeAllData(context: Context) {
        getVaultDir(context).deleteRecursively()
        getSecurePrefs(context).edit().clear().apply()
    }
}
