package com.mireproductor.app

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import org.json.JSONArray
import java.net.URLEncoder

private const val HOME_URL = "https://search.brave.com/"

@Composable
fun BrowserScreen() {
    var address by remember { mutableStateOf(HOME_URL) }
    var canBack by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var appName by remember { mutableStateOf("") }
    var appPackage by remember { mutableStateOf("") }
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("shortcuts", Context.MODE_PRIVATE) }
    var shortcuts by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }

    LaunchedEffect(Unit) {
        val arr = JSONArray(prefs.getString("apps", "[]"))
        val list = mutableListOf<Pair<String, String>>()
        for (i in 0 until arr.length()) { val obj = arr.getJSONObject(i); list.add(obj.getString("name") to obj.getString("package")) }
        shortcuts = list
    }

    fun saveShortcuts(list: List<Pair<String, String>>) {
        val arr = JSONArray()
        list.forEach { arr.put(org.json.JSONObject().put("name", it.first).put("package", it.second)) }
        prefs.edit().putString("apps", arr.toString()).apply()
        shortcuts = list
    }

    val webView = remember {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            // Optimizaciones para que no se cierre
            settings.loadsImagesAutomatically = true
            settings.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
            webViewClient = object : WebViewClient() { 
                override fun onPageFinished(view: WebView?, url: String?) { 
                    if (url != null) address = url; canBack = view?.canGoBack() == true 
                } 
            }
            loadUrl(HOME_URL)
        }
    }
    BackHandler(enabled = canBack) { webView.goBack() }

    Column(Modifier.fillMaxSize().background(BgDarkBottom)) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = address, onValueChange = { address = it }, modifier = Modifier.weight(1f), singleLine = true,
                label = { Text("Buscar web", color = TextSecondary) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { webView.loadUrl(toUrl(address)) }),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentPurple)
            )
            Button(onClick = { webView.loadUrl(toUrl(address)) }, colors = ButtonDefaults.buttonColors(containerColor = AccentPurple)) { Text("Ir", color = Color.White) }
            IconButton(onClick = { showAddDialog = true }) { Icon(Icons.Default.Add, contentDescription = "Añadir App", tint = AccentPurple, modifier = Modifier.size(32.dp)) }
        }

        if (shortcuts.isNotEmpty()) {
            LazyColumn(Modifier.heightIn(max = 120.dp).fillMaxWidth().padding(horizontal = 8.dp)) {
                items(shortcuts) { (name, pkg) ->
                    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { val intent = context.packageManager.getLaunchIntentForPackage(pkg); if (intent != null) context.startActivity(intent) }, colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Apps, contentDescription = null, tint = AccentPurple); Spacer(Modifier.width(8.dp)); Text(name, color = Color.White) }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = { webView.goBack() }, enabled = canBack) { Text("◀ Atrás", color = if (canBack) Color.White else TextSecondary) }
            TextButton(onClick = { webView.reload() }) { Text("↻ Recargar", color = Color.White) }
            TextButton(onClick = { webView.loadUrl(HOME_URL) }) { Text("Inicio", color = Color.White) }
        }
        AndroidView(factory = { webView }, modifier = Modifier.fillMaxWidth().weight(1f))
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false }, title = { Text("Añadir aplicación") },
            text = { Column { OutlinedTextField(value = appName, onValueChange = { appName = it }, label = { Text("Nombre (ej: WhatsApp)") }); Spacer(Modifier.height(8.dp)); OutlinedTextField(value = appPackage, onValueChange = { appPackage = it }, label = { Text("Paquete (ej: com.whatsapp)") }) } },
            confirmButton = { TextButton(onClick = { if (appName.isNotBlank() && appPackage.isNotBlank()) { saveShortcuts(shortcuts + (appName to appPackage)); appName = ""; appPackage = ""; showAddDialog = false } }) { Text("Guardar") } },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancelar") } }
        )
    }
}

private fun toUrl(input: String): String {
    val text = input.trim()
    return when { text.startsWith("http://") || text.startsWith("https://") -> text; text.contains(".") && !text.contains(" ") -> "https://$text"; else -> "https://search.brave.com/search?q=" + URLEncoder.encode(text, "UTF-8") }
}
