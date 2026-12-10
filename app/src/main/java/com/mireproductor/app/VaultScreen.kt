package com.mireproductor.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun VaultScreen() {
    val context = LocalContext.current
    var password by remember { mutableStateOf("") }
    var isUnlocked by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }

    if (!isUnlocked) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BgDarkBottom)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(80.dp), tint = AccentPurple)
            Spacer(Modifier.height(24.dp))
            Text("Bóveda Secreta", color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Introduce tu contraseña para acceder", color = TextSecondary, fontSize = 14.sp)
            
            Spacer(Modifier.height(24.dp))
            
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; errorMsg = "" },
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentPurple, unfocusedBorderColor = TextSecondary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            
            if (errorMsg.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(errorMsg, color = Color.Red, fontSize = 12.sp)
            }

            Spacer(Modifier.height(24.dp))
            
            Button(
                onClick = {
                    if (VaultManager.verifyAndUnlock(context, password)) {
                        isUnlocked = true
                    } else {
                        errorMsg = "Contraseña incorrecta. ¡Archivos borrados por seguridad!"
                        password = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Desbloquear", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    } else {
        // Aquí iría la galería secreta (por ahora mostramos un mensaje)
        Column(
            modifier = Modifier.fillMaxSize().background(BgDarkBottom).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Galería Secreta Desbloqueada", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(100.dp), tint = AccentPurple)
            Spacer(Modifier.height(16.dp))
            Text("Aquí irían las fotos y videos ocultos con cifrado AES-256.", color = TextSecondary, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}
