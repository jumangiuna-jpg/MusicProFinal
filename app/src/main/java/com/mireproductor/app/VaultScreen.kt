package com.mireproductor.app

import android.provider.MediaStore
import android.content.ContentValues
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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

@Composable
fun VaultScreen(onClose: () -> Unit) {
    BackHandler { onClose() }
    
    val context = LocalContext.current
    var password by remember { mutableStateOf("") }
    var isUnlocked by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }
    var showPanicMessage by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var selectedFile by remember { mutableStateOf<File?>(null) }
    
    var decryptedFiles by remember { mutableStateOf<List<File>>(emptyList()) }

    fun loadFiles() {
        val vaultDir = VaultManager.getVaultDir(context)
        val vaultFiles = vaultDir.listFiles()?.toList() ?: emptyList()
        val tempDir = File(context.cacheDir, "vault_temp")
        if (tempDir.exists()) tempDir.deleteRecursively()
        tempDir.mkdirs()
        val tempFiles = mutableListOf<File>()
        vaultFiles.forEach { encryptedFile ->
            val decFile = File(tempDir, encryptedFile.name)
            try { FileEncryptor.decryptFile(encryptedFile, decFile); tempFiles.add(decFile) } catch (e: Exception) { }
        }
        decryptedFiles = tempFiles
    }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        uris.forEach { uri ->
            val destFile = File(VaultManager.getVaultDir(context), "vault_${System.currentTimeMillis()}_${(0..100).random()}")
            try { context.contentResolver.openInputStream(uri)?.use { input -> FileEncryptor.encryptStream(input, destFile) } } catch (e: Exception) { }
        }
        loadFiles()
    }

    DisposableEffect(Unit) { onDispose { val tempDir = File(context.cacheDir, "vault_temp"); if (tempDir.exists()) tempDir.deleteRecursively() } }

    if (showPanicMessage) {
        Column(Modifier.fillMaxSize().background(Color.Black).padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(80.dp), tint = Color.Red)
            Spacer(modifier = Modifier.height(24.dp)); Text("SISTEMA BLOQUEADO", color = Color.Red, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp)); Text("Todos los datos han sido eliminados por seguridad.", color = Color.Gray, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(32.dp)); Button(onClick = onClose) { Text("Salir") }
        }
        return
    }

    if (!isUnlocked) {
        Column(Modifier.fillMaxSize().background(BgDarkBottom).padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(80.dp), tint = AccentPurple)
            Spacer(modifier = Modifier.height(24.dp)); Text("Bóveda Secreta", color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedTextField(value = password, onValueChange = { password = it; errorMsg = "" }, label = { Text("Contraseña") }, visualTransformation = PasswordVisualTransformation(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentPurple), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
            if (errorMsg.isNotBlank()) { Spacer(modifier = Modifier.height(8.dp)); Text(errorMsg, color = Color.Red, fontSize = 12.sp) }
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = { when (VaultManager.checkPassword(context, password)) { 1 -> { isUnlocked = true; loadFiles() }; 2 -> { VaultManager.wipeAllData(context); showPanicMessage = true }; else -> { errorMsg = "Contraseña incorrecta."; password = "" } } }, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentPurple), shape = RoundedCornerShape(12.dp)) { Text("Desbloquear", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White) }
        }
    } else {
        Column(Modifier.fillMaxSize().background(BgDarkBottom)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Bóveda", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Row {
                    IconButton(onClick = { showSettings = true }) { Icon(Icons.Default.Settings, contentDescription = "Ajustes", tint = AccentPurple) }
                    IconButton(onClick = { filePicker.launch("*/*") }) { Icon(Icons.Default.Add, contentDescription = "Añadir", tint = AccentPurple, modifier = Modifier.size(32.dp)) }
                    IconButton(onClick = { isUnlocked = false; password = ""; onClose() }) { Icon(Icons.Default.ExitToApp, contentDescription = "Salir", tint = TextPrimary) }
                }
            }
            if (decryptedFiles.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("La bóveda está vacía.", color = TextSecondary, textAlign = TextAlign.Center) }
            } else {
                LazyVerticalGrid(columns = GridCells.Fixed(3), contentPadding = PaddingValues(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(decryptedFiles) { file -> Image(painter = rememberAsyncImagePainter(file), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.aspectRatio(1f).background(CardSurface, RoundedCornerShape(8.dp)).padding(4.dp).clickable { selectedFile = file }) }
                }
            }
        }
    }

    // VISOR DE IMAGEN A PANTALLA COMPLETA
    if (selectedFile != null) {
        BackHandler { selectedFile = null }
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            Image(
                painter = rememberAsyncImagePainter(selectedFile),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
            // Botón de cerrar
            IconButton(onClick = { selectedFile = null }, modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.White, modifier = Modifier.size(32.dp))
            }
            // Botón de restaurar
            Button(
                onClick = {
                    val file = selectedFile!!
                    val values = ContentValues().apply { put(MediaStore.MediaColumns.DISPLAY_NAME, file.name); put(MediaStore.MediaColumns.MIME_TYPE, if (file.name.endsWith(".mp4")) "video/mp4" else "image/jpeg") }
                    val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    uri?.let { context.contentResolver.openOutputStream(it)?.use { out -> file.inputStream().use { input -> input.copyTo(out) } } }
                    VaultManager.getVaultDir(context).listFiles()?.firstOrNull { it.name == file.name }?.delete()
                    selectedFile = null; loadFiles()
                },
                modifier = Modifier.align(Alignment.BottomCenter).padding(32.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple)
            ) { Text("Restaurar a Galería") }
        }
    }

    // DIÁLOGO PARA CAMBIAR CONTRASEÑAS
    if (showSettings) {
        var newNormal by remember { mutableStateOf("") }
        var newPanic by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSettings = false },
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
                        showSettings = false
                    }
                }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { showSettings = false }) { Text("Cancelar") } }
        )
    }
}
