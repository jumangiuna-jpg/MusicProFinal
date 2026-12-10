package com.mireproductor.app

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun VaultScreen() {
    val context = LocalContext.current
    var password by remember { mutableStateOf("") }
    var isUnlocked by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }
    var showPanicMessage by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    
    // Lista de archivos cifrados en la bóveda
    var vaultFiles by remember { mutableStateOf<List<File>>(emptyList()) }
    // Lista de archivos descifrados temporalmente para mostrar (se borran al salir)
    var decryptedFiles by remember { mutableStateOf<List<File>>(emptyList()) }

    fun loadFiles() {
        val vaultDir = VaultManager.getVaultDir(context)
        vaultFiles = vaultDir.listFiles()?.toList() ?: emptyList()
        
        // Descifrar archivos en memoria temporal
        val tempDir = File(context.cacheDir, "vault_temp")
        if (tempDir.exists()) tempDir.deleteRecursively()
        tempDir.mkdirs()

        val tempFiles = mutableListOf<File>()
        vaultFiles.forEach { encryptedFile ->
            val decFile = File(tempDir, encryptedFile.name)
            try {
                FileEncryptor.decryptFile(encryptedFile, decFile)
                tempFiles.add(decFile)
            } catch (e: Exception) {
                // Si falla, el archivo pudo corromperse
            }
        }
        decryptedFiles = tempFiles
    }

    // Selector de archivos (Mueve y cifra)
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        uris.forEach { uri ->
            val tempFile = File(context.cacheDir, "temp_pick")
            val inputStream = context.contentResolver.openInputStream(uri)
            inputStream?.use { input ->
                tempFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            // Ciframos y guardamos en la bóveda
            val destFile = File(VaultManager.getVaultDir(context), "vault_${System.currentTimeMillis()}")
            FileEncryptor.encryptFile(tempFile, destFile)
            tempFile.delete() // Borramos el temporal
        }
        loadFiles()
    }

    // Si sale de la bóveda, borrar archivos descifrados temporales
    DisposableEffect(Unit) {
        onDispose {
            val tempDir = File(context.cacheDir, "vault_temp")
            if (tempDir.exists()) tempDir.deleteRecursively()
        }
    }

    if (showPanicMessage) {
        // ... (La pantalla de pánico se mantiene igual) ...
        Column(
            modifier = Modifier.fillMaxSize().background(Color.Black).padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(80.dp), tint = Color.Red)
            Spacer(modifier = Modifier.height(24.dp))
            Text("SISTEMA BLOQUEADO", color = Color.Red, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Todos los datos han sido eliminados por seguridad.", color = Color.Gray, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = { showPanicMessage = false; password = "" }) { Text("Reiniciar App") }
        }
        return
    }

    if (!isUnlocked) {
        Column(
            modifier = Modifier.fillMaxSize().background(BgDarkBottom).padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(80.dp), tint = AccentPurple)
            Spacer(modifier = Modifier.height(24.dp))
            Text("Bóveda Secreta", color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; errorMsg = "" },
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentPurple),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            
            if (errorMsg.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(errorMsg, color = Color.Red, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    when (VaultManager.checkPassword(context, password)) {
                        1 -> { isUnlocked = true; loadFiles() }
                        2 -> { VaultManager.wipeAllData(context); showPanicMessage = true }
                        else -> { errorMsg = "Contraseña incorrecta."; password = "" }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Desbloquear", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White) }
        }
    } else {
        // GALERÍA DESBLOQUEADA
        Column(modifier = Modifier.fillMaxSize().background(BgDarkBottom)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Bóveda", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Row {
                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Ajustes", tint = AccentPurple)
                    }
                    IconButton(onClick = { filePicker.launch("*/*") }) {
                        Icon(Icons.Default.Add, contentDescription = "Añadir", tint = AccentPurple, modifier = Modifier.size(32.dp))
                    }
                    IconButton(onClick = { 
                        isUnlocked = false; password = "" 
                        // Limpiar temporales al bloquear
                        val tempDir = File(context.cacheDir, "vault_temp")
                        if (tempDir.exists()) tempDir.deleteRecursively()
                    }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Bloquear", tint = TextPrimary)
                    }
                }
            }

            if (decryptedFiles.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("La bóveda está vacía.\nUsa el botón + para añadir fotos o videos.", color = TextSecondary, textAlign = TextAlign.Center)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(decryptedFiles) { file ->
                        Image(
                            painter = rememberAsyncImagePainter(file),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.aspectRatio(1f).background(CardSurface, RoundedCornerShape(8.dp)).padding(4.dp)
                        )
                    }
                }
            }
        }
    }

    if (showSettings) {
        ChangePasswordDialog(onDismiss = { showSettings = false })
    }
}

@Composable
fun ChangePasswordDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    var newNormal by remember { mutableStateOf("") }
    var newPanic by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cambiar Contraseñas") },
        text = {
            Column {
                OutlinedTextField(value = newNormal, onValueChange = { newNormal = it }, label = { Text("Nueva Contraseña Normal") })
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = newPanic, onValueChange = { newPanic = it }, label = { Text("Nueva Contraseña de Pánico") })
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (newNormal.isNotBlank() && newPanic.isNotBlank() && newNormal != newPanic) {
                    VaultManager.setPasswords(context, newNormal, newPanic)
                    onDismiss()
                }
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
