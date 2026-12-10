package com.mireproductor.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun RestScreen() {
    val context = LocalContext.current
    var remainingTime by remember { mutableStateOf(RestManager.getRemainingTime(context)) }
    var isResting by remember { mutableStateOf(remainingTime > 0) }
    var customMinutes by remember { mutableStateOf("") }

    LaunchedEffect(isResting) {
        if (isResting) {
            while (true) {
                remainingTime = RestManager.getRemainingTime(context)
                if (remainingTime <= 0) { isResting = false; break }
                delay(1000)
            }
        }
    }

    if (isResting) {
        Column(Modifier.fillMaxSize().background(Color.Black).padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(Icons.Default.Bedtime, contentDescription = null, modifier = Modifier.size(100.dp), tint = AccentPurple)
            Spacer(modifier = Modifier.height(24.dp)); Text("Modo Descanso Activo", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp)); Text("No hay botón de escape. Deja el celular, es por tu bien.", color = TextSecondary, fontSize = 16.sp, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(48.dp))
            val totalSecs = remainingTime / 1000
            Text(String.format("%02d:%02d:%02d", totalSecs / 3600, (totalSecs % 3600) / 60, totalSecs % 60), color = AccentPurple, fontSize = 48.sp, fontWeight = FontWeight.Bold)
        }
    } else {
        Column(Modifier.fillMaxSize().background(BgDarkBottom).padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(Icons.Default.Bedtime, contentDescription = null, modifier = Modifier.size(80.dp), tint = AccentPurple)
            Spacer(modifier = Modifier.height(24.dp)); Text("Modo Descanso Extremo", color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp)); Text("Elige cuántos minutos. No podrás cancelarlo.", color = TextSecondary, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedTextField(value = customMinutes, onValueChange = { if (it.all { char -> char.isDigit() }) customMinutes = it }, label = { Text("Minutos personalizados") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentPurple))
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { val mins = customMinutes.toIntOrNull() ?: 0; if (mins > 0) { RestManager.setRestTime(context, mins); isResting = true } }, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentPurple), shape = RoundedCornerShape(12.dp)) { Text("Iniciar Descanso Extremo", color = Color.White, fontWeight = FontWeight.Bold) }
        }
    }
}
