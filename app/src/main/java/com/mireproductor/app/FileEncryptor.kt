package com.mireproductor.app

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object FileEncryptor {
    private const val KEY_ALIAS = "VaultMasterKey"
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val IV_LENGTH = 12

    init {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        if (!keyStore.containsAlias(KEY_ALIAS)) {
            val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
            keyGenerator.init(
                KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .build()
            )
            keyGenerator.generateKey()
        }
    }

    private fun getSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        return keyStore.getKey(KEY_ALIAS, null) as SecretKey
    }

    // Cifra un flujo directamente sin guardar archivos temporales (mejor para la memoria)
    fun encryptStream(inputStream: InputStream, outputFile: File) {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getSecretKey())
        
        val outputStream = FileOutputStream(outputFile)
        outputStream.write(cipher.iv) // Guardamos el IV al principio
        
        val outputStreamCipher = javax.crypto.CipherOutputStream(outputStream, cipher)
        inputStream.use { input ->
            outputStreamCipher.use { output ->
                input.copyTo(output, bufferSize = 8192) // Copiamos en trozos de 8KB
            }
        }
    }

    // Descifra un archivo
    fun decryptFile(inputFile: File, outputFile: File) {
        val inputStream = FileInputStream(inputFile)
        val iv = ByteArray(IV_LENGTH)
        inputStream.read(iv)
        
        val cipher = Cipher.getInstance(TRANSFORMATION)
        val spec = GCMParameterSpec(128, iv)
        cipher.init(Cipher.DECRYPT_MODE, getSecretKey(), spec)
        
        val outputStream = FileOutputStream(outputFile)
        val inputStreamCipher = javax.crypto.CipherInputStream(inputStream, cipher)
        
        inputStreamCipher.use { input ->
            outputStream.use { output ->
                input.copyTo(output, bufferSize = 8192)
            }
        }
    }
}
