package com.mireproductor.app

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.io.File

object VaultManager {
    // Esta es la contraseña por defecto. El usuario puede cambiarla luego.
    private const val DEFAULT_PASSWORD = "1234"
    private const val PREFS_NAME = "vault_secure_prefs"
    private const val KEY_PASSWORD = "vault_password"

    // Guarda la contraseña de forma cifrada (AES-256)
    private fun getSecurePrefs(context: Context): EncryptedSharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        return EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        ) as EncryptedSharedPreferences
    }

    fun setPassword(context: Context, newPassword: String) {
        getSecurePrefs(context).edit().putString(KEY_PASSWORD, newPassword).apply()
    }

    fun getPassword(context: Context): String {
        return getSecurePrefs(context).getString(KEY_PASSWORD, DEFAULT_PASSWORD) ?: DEFAULT_PASSWORD
    }

    // Verifica la contraseña. Si es incorrecta, BORRA TODO (Autodestrucción)
    fun verifyAndUnlock(context: Context, inputPassword: String): Boolean {
        val realPassword = getPassword(context)
        if (inputPassword == realPassword) {
            return true
        } else {
            // ¡BORRAR TODO! (Autodestrucción)
            deleteVaultContents(context)
            return false
        }
    }

    // Borra las fotos y videos de la carpeta secreta
    private fun deleteVaultContents(context: Context) {
        val vaultDir = File(context.filesDir, "vault")
        if (vaultDir.exists()) {
            vaultDir.deleteRecursively()
        }
        // También podrías borrar la contraseña o resetear la app aquí
    }
}
