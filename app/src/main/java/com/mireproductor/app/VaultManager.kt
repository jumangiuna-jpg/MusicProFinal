package com.mireproductor.app

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.io.File

object VaultManager {
    // --- AQUÍ PUEDES CAMBIAR LAS CONTRASEÑAS ---
    private const val NORMAL_PASSWORD = "1234" 
    private const val PANIC_PASSWORD = "0000"  
    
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

    // Retorna 0 = Error, 1 = Abrir normal, 2 = Pánico (Borrar todo)
    fun checkPassword(input: String): Int {
        return when (input) {
            NORMAL_PASSWORD -> 1
            PANIC_PASSWORD -> 2
            else -> 0
        }
    }

    // Borra TODO (Autodestrucción)
    fun wipeAllData(context: Context) {
        // Borrar carpeta de fotos/videos
        val vaultDir = File(context.filesDir, "vault")
        if (vaultDir.exists()) {
            vaultDir.deleteRecursively()
        }
        // Borrar preferencias cifradas
        val prefs = getSecurePrefs(context)
        prefs.edit().clear().apply()
    }
}
