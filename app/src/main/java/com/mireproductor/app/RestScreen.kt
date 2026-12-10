package com.mireproductor.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun RestScreen() {
    val context = LocalContext.current
    var remainingTime by remember { mutableStateOf(RestManager.getRemainingTime(context)) }
    var isResting by remember { mutableStateOf(remainingTime > 0) }

    // Este efecto actualiza el temporizador cada segundo si está descansando
    LaunchedEffect(isResting) {
        if (isResting) {
            while (true) {
                remainingTime = RestManager.getRemainingTime(context)
                if (remainingTime <= 0) {
                    isResting = false
                    break
                }
                delay(1000)
            }
        }
    }

    if (isResting) {
        // PANTALLA DE BLOQUEO
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Bedtime, contentDescription = null, modifier = Modifier.size(100.dp), tint = AccentPurple)
            Spacer(modifier = Modifier.height(24.dp))
            Text("Modo Descanso Activo", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Deja el celular un rato. Es por tu bien.", color = TextSecondary, fontSize = 16.sp, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(48.dp))
            
            // Convertir milisegundos a formato HH:MM:SS
            val totalSecs = remainingTime / 1000
            val hours = totalSecs / 3600
            val minutes = (totalSecs % 3600) / 60
            val seconds = totalSecs % 60
            val timeString = String.format("%02d:%02d:%02d", hours, minutes, seconds)
            
            Text(timeString, color = AccentPurple, fontSize = 48.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(48.dp))
            
            // Botón de emergencia (Opcional, puedes quitarlo si quieres que sea estricto)
            TextButton(onClick = { 
                RestManager.cancelRest(context)
                isResting = false 
            }) {
                Text("Cancelar Descanso (Emergencia)", color = Color.Red)
            }
        }
    } else {
        // PANTALLA DE CONFIGURACIÓN
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BgDarkBottom)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Bedtime, contentDescription = null, modifier = Modifier.size(80.dp), tint = AccentPurple)
            Spacer(modifier = Modifier.height(24.dp))
            Text("Modo Descanso", color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Selecciona cuánto tiempo quieres bloquear el uso de la app.", color = TextSecondary, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(32.dp))

            val options = listOf(5, 15, 30, 60)
            options.forEach { mins ->
                Button(
                    onClick = {
                        RestManager.setRestTime(context, mins)
                        isResting = true
                    },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CardSurface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("$mins minutos", color = Color.White, fontSize = 16.sp)
                }
            }
        }
    }
}
