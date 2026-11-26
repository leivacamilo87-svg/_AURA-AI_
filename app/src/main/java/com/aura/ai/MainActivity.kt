package com.aura.ai

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.aura.ai.core.AuraEngine
import com.aura.ai.advanced.compatibility.DeviceCompatibilityProbe
import com.aura.ai.advanced.security.BiometricAuthenticator
import com.aura.ai.advanced.model.GgufModel
import com.aura.ai.advanced.model.GgufModelRepository
import com.aura.ai.advanced.model.LocalModelRuntime
import com.aura.ai.data.ChatMessage
import com.aura.ai.data.ChatStore
import com.aura.ai.modules.characters.CharacterProfiles
import com.aura.ai.modules.intelligence.ModelConnection
import com.aura.ai.modules.intelligence.ModelSettings
import com.aura.ai.modules.intelligence.OpenAiCompatibleClient
import com.aura.ai.modules.learning.TextKnowledgeImporter
import com.aura.ai.modules.memory.MemoryRepository
import com.aura.ai.modules.voice.SpeechInput
import com.aura.ai.modules.voice.SpeechOutput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val Night = Color(0xFF090F25)
private val Panel = Color(0xFF141D38)
private val Cyan = Color(0xFF5DEBFF)
private val Violet = Color(0xFFB68CFF)

class MainActivity : FragmentActivity() {
    private var speech: SpeechOutput? = null
    private var memory: MemoryRepository? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = ChatStore(applicationContext)
        memory = MemoryRepository(applicationContext)
        speech = SpeechOutput(applicationContext)
        setContent { AuraApp(store, memory!!, speech!!) }
    }
    override fun onDestroy() {
        speech?.close(); speech = null
        memory?.close(); memory = null
        super.onDestroy()
    }
}

@Composable
private fun AuraApp(store: ChatStore, memory: MemoryRepository, speech: SpeechOutput) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val modelSettings = remember { ModelSettings(context) }
    val modelClient = remember { OpenAiCompatibleClient() }
    val ggufRepository = remember { GgufModelRepository(context) }
    val localRuntime = remember { LocalModelRuntime(context) }
    var ggufModels by remember { mutableStateOf(ggufRepository.list()) }
    var activeLocalModelId by remember { mutableStateOf<String?>(null) }
    DisposableEffect(localRuntime) { onDispose { localRuntime.close() } }
    var modelConnection by remember { mutableStateOf(modelSettings.read()) }
    var remoteConsent by remember { mutableStateOf(modelSettings.remoteConsent()) }
    var tab by remember { mutableIntStateOf(0) }
    var messages by remember { mutableStateOf(store.load()) }
    var input by remember { mutableStateOf("") }
    var character by remember { mutableStateOf("AURA") }
    var saveHistory by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Lista · modo local") }
    val speechResult = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) input = spoken
        }
    }
    val audioPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            if (SpeechInput.isAvailable(context)) speechResult.launch(SpeechInput.recognitionIntent("es-CL"))
            else status = "No hay un servicio de reconocimiento de voz instalado."
        } else status = "Permiso de micrófono denegado."
    }
    val importDocument = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                val count = TextKnowledgeImporter(memory).importText(uri.lastPathSegment ?: "Documento", content)
                status = "Documento importado: $count fragmentos guardados."
            } catch (error: Exception) {
                status = "No se pudo importar: ${error.message ?: "error de lectura"}"
            }
        }
    }
    val importGguf = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                val displayName = uri.lastPathSegment?.substringAfterLast('/')?.substringAfterLast(':') ?: "modelo.gguf"
                val id = displayName.substringBeforeLast('.', displayName)
                    .replace(Regex("[^A-Za-z0-9_-]"), "_").take(40).ifBlank { "aura_model" }
                val imported = ggufRepository.import(uri, id, displayName, contextLength = 1024)
                ggufModels = ggufRepository.list()
                status = "Modelo GGUF importado y validado: ${imported.displayName}. Falta cargar el motor nativo llama.cpp si no está instalado."
            } catch (error: Exception) {
                status = "No se pudo importar el GGUF: ${error.message ?: "archivo inválido"}"
            }
        }
    }

    fun sendMessage() {
        val text = input.trim()
        if (text.isEmpty() || busy) return
        val user = ChatMessage("user", text, System.currentTimeMillis())
        val conversationSnapshot = (messages + user).takeLast(12)
        messages = messages + user
        input = ""
        busy = true
        status = if (modelConnection.endpoint.isNotBlank() && remoteConsent) "Consultando proveedor externo autorizado…" else "Respondiendo en modo local…"
        scope.launch {
            val answer = try {
                withContext(Dispatchers.IO) {
                    val profile = CharacterProfiles.find(character.lowercase())
                    val recalled = memory.search(text, 5).joinToString("\n") { "- ${it.body}" }
                    val prompt = buildString {
                        append("Eres ${profile.displayName}, personaje de AURA AI. Estilo: ${profile.style}. Responde en español con honestidad y no inventes recuerdos.\n")
                        if (recalled.isNotBlank()) append("Recuerdos relevantes guardados por el usuario:\n$recalled\n\n")
                        append("Conversación reciente:\n")
                        append(conversationSnapshot.joinToString("\n") { item ->
                            val speaker = if (item.role == "user") "Usuario" else profile.displayName
                            "$speaker: ${item.text}"
                        })
                    }
                    when {
                        modelConnection.endpoint.isNotBlank() && remoteConsent ->
                            modelClient.complete(modelConnection, "Eres ${profile.displayName}. ${profile.style}", prompt)
                        activeLocalModelId != null -> localRuntime.generate(prompt, 256).getOrThrow()
                        else -> AuraEngine.reply(text, character)
                    }
                }
            } catch (error: Exception) {
                "No pude generar una respuesta: ${error.message ?: "error desconocido"}. Comprueba el modelo local o la conexión y credenciales del proveedor remoto."
            }
            val assistant = ChatMessage("assistant", answer, System.currentTimeMillis())
            messages = messages + assistant
            if (saveHistory) store.save(messages)
            busy = false
            status = when { modelConnection.endpoint.isNotBlank() && remoteConsent -> "Respuesta del proveedor remoto"; activeLocalModelId != null -> "Respuesta del modelo GGUF local"; else -> "Respuesta local básica · sin LLM" }
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Cyan, secondary = Violet, background = Night, surface = Panel)) {
        Scaffold(containerColor = Night, bottomBar = {
            NavigationBar(containerColor = Panel) {
                NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Icon(Icons.Default.Chat, null) }, label = { Text("Chat") })
                NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Icon(Icons.Default.Face, null) }, label = { Text("Personajes") })
                NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Icon(Icons.Default.Book, null) }, label = { Text("Memoria") })
                NavigationBarItem(selected = tab == 3, onClick = { tab = 3 }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Ajustes") })
            }
        }) { padding ->
            when (tab) {
                0 -> ChatScreen(
                    Modifier.padding(padding), messages, input, { input = it }, character,
                    status, busy, onSpeak = { speech.speak(it, java.util.Locale.forLanguageTag(CharacterProfiles.find(character.lowercase()).voiceLocale)) },
                    onListen = {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                            if (SpeechInput.isAvailable(context)) speechResult.launch(SpeechInput.recognitionIntent("es-CL"))
                            else status = "No hay un servicio de reconocimiento de voz instalado."
                        } else audioPermission.launch(Manifest.permission.RECORD_AUDIO)
                    }, onSend = { sendMessage() }
                )
                1 -> CharactersScreen(Modifier.padding(padding), character) { character = it }
                2 -> MemoryScreen(Modifier.padding(padding), memory, onImport = { importDocument.launch(arrayOf("text/*")) })
                else -> SettingsScreen(
                    modifier = Modifier.padding(padding),
                    saveHistory = saveHistory,
                    onSave = { saveHistory = it; if (!it) store.clear() },
                    onClear = { messages = emptyList(); store.clear() },
                    remoteConsent = remoteConsent,
                    onRemoteConsent = { enabled ->
                        remoteConsent = enabled
                        modelSettings.setRemoteConsent(enabled)
                        status = if (enabled) "Uso remoto autorizado" else "Modo local: no se enviarán mensajes a proveedores"
                    },
                    connection = modelConnection,
                    models = ggufModels,
                    activeLocalModelId = activeLocalModelId,
                    onImportModel = { importGguf.launch(arrayOf("*/*")) },
                    onLoadModel = { id ->
                        val selected = ggufModels.firstOrNull { it.id == id }
                        if (selected == null) status = "No se encontró el modelo seleccionado."
                        else scope.launch {
                            status = "Comprobando y cargando modelo GGUF…"
                            localRuntime.open(selected).onSuccess {
                                activeLocalModelId = selected.id
                                status = "Modelo local cargado. La inferencia se ejecutará en el dispositivo."
                            }.onFailure { error ->
                                activeLocalModelId = null
                                status = "No se pudo cargar el modelo: ${error.message ?: "error desconocido"}"
                            }
                        }
                    },
                    onSaveModel = { connection ->
                        try {
                            modelSettings.save(connection)
                            modelConnection = modelSettings.read()
                            status = "Configuración de modelo guardada de forma segura."
                        } catch (error: Exception) { status = error.message ?: "No se pudo guardar la configuración." }
                    },
                    onClearModel = {
                        modelSettings.clear(); modelConnection = modelSettings.read(); remoteConsent = false
                        status = "Proveedor remoto desactivado y consentimiento retirado."
                    },
                    onVerifyDevice = {
                        val activity = context as? FragmentActivity
                        if (activity == null) status = "No se pudo abrir la autenticación biométrica."
                        else {
                            val auth = BiometricAuthenticator(activity)
                            if (!auth.canAuthenticate()) status = "Configura huella, rostro compatible o bloqueo seguro en Android."
                            else auth.authenticate("Proteger AURA AI", "Confirma tu identidad para continuar") { ok, error ->
                                status = if (ok) "Identidad confirmada por Android." else (error ?: "Autenticación no completada.")
                            }
                        }
                    },
                    onRunCompatibility = {
                        runCatching {
                            DeviceCompatibilityProbe.asPlainText(DeviceCompatibilityProbe.collect(context))
                        }.getOrElse { "No se pudo consultar el dispositivo: ${it.message ?: "error desconocido"}" }
                    }
                )
            }
        }
    }
}

@Composable
private fun ChatScreen(
    modifier: Modifier, messages: List<ChatMessage>, input: String, onInput: (String) -> Unit,
    character: String, status: String, busy: Boolean, onSpeak: (String) -> Unit,
    onListen: () -> Unit, onSend: () -> Unit
) {
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            AuraOrb(58.dp); Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("AURA AI", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text("$character · $status", color = Cyan, fontSize = 10.sp, maxLines = 2)
            }
            Surface(color = Color(0xFF20314D), shape = RoundedCornerShape(20.dp)) {
                Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lock, null, tint = Cyan, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(5.dp)); Text("PRIVADA", color = Cyan, fontSize = 10.sp)
                }
            }
        }
        HorizontalDivider(color = Color(0xFF263252))
        if (messages.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AuraOrb(130.dp); Spacer(Modifier.height(20.dp))
                    Text("Hola, soy AURA", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
                    Text("Tu espacio privado comienza aquí.", color = Color.LightGray)
                    Spacer(Modifier.height(8.dp))
                    Text("Sin proveedor: chat local básico. Configura un endpoint HTTPS para respuestas generativas.", color = Color(0xFFFFD28A), fontSize = 11.sp)
                }
            }
        } else {
            LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(vertical = 12.dp)) {
                items(messages) { message ->
                    val mine = message.role == "user"
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                        Surface(color = if (mine) Color(0xFF263A5B) else Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.padding(vertical = 5.dp).widthIn(max = 310.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                                Text(message.text, color = Color.White, modifier = Modifier.weight(1f).padding(5.dp), fontSize = 14.sp)
                                if (!mine) IconButton(onClick = { onSpeak(message.text) }) { Icon(Icons.Default.VolumeUp, contentDescription = "Leer respuesta", tint = Cyan) }
                            }
                        }
                    }
                }
            }
        }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Cyan)
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp).clip(RoundedCornerShape(26.dp)).background(Panel).padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onListen, enabled = !busy) { Icon(Icons.Default.Mic, contentDescription = "Dictar mensaje", tint = Cyan) }
            BasicTextField(value = input, onValueChange = onInput, modifier = Modifier.weight(1f).padding(8.dp), textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 15.sp), cursorBrush = Brush.verticalGradient(listOf(Cyan, Violet)), decorationBox = { inner -> if (input.isEmpty()) Text("Escribe o dicta a AURA…", color = Color.Gray); inner() })
            IconButton(onClick = onSend, enabled = !busy) { Icon(Icons.Default.Send, contentDescription = "Enviar", tint = Cyan) }
        }
    }
}

@Composable
private fun AuraOrb(size: androidx.compose.ui.unit.Dp) {
    val transition = rememberInfiniteTransition(label = "aura-orb")
    val scale by transition.animateFloat(initialValue = 0.92f, targetValue = 1.08f, animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
    Canvas(Modifier.size(size)) {
        val c = Offset(this.size.width / 2, this.size.height / 2)
        val radius = this.size.minDimension * 0.34f * scale
        drawCircle(Brush.radialGradient(listOf(Cyan.copy(alpha = 0.35f), Violet.copy(alpha = 0.10f), Color.Transparent), c, this.size.minDimension * 0.49f), this.size.minDimension * 0.49f, c)
        drawCircle(Brush.linearGradient(listOf(Cyan, Violet)), radius, c)
        drawCircle(Color(0xFF101A36), radius * 0.76f, c)
        drawCircle(Color.White.copy(alpha = 0.9f), radius * 0.18f, c)
    }
}

@Composable
private fun CharactersScreen(modifier: Modifier, selected: String, onSelect: (String) -> Unit) {
    Column(modifier.fillMaxSize().padding(20.dp)) {
        Text("Personajes", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Perfiles de estilo y selección de voz del sistema", color = Color.LightGray)
        Spacer(Modifier.height(20.dp))
        CharacterProfiles.all.forEach { profile ->
            Card(colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), onClick = { onSelect(profile.displayName) }) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    AuraOrb(42.dp); Spacer(Modifier.width(14.dp)); Column(Modifier.weight(1f)) {
                        Text(profile.displayName, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(profile.style, color = Color.LightGray, fontSize = 12.sp)
                    }
                    if (selected == profile.displayName) Icon(Icons.Default.CheckCircle, null, tint = Cyan)
                }
            }
        }
        Text("Cada perfil aporta instrucciones y configuración regional TTS. Las voces concretas dependen de los motores instalados en Android.", color = Color(0xFFFFD28A), fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
private fun MemoryScreen(modifier: Modifier, memory: MemoryRepository, onImport: () -> Unit) {
    var text by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("general") }
    var query by remember { mutableStateOf("") }
    var refresh by remember { mutableIntStateOf(0) }
    val entries = remember(refresh, query) { memory.search(query) }
    Column(modifier.fillMaxSize().padding(18.dp)) {
        Text("Memoria de AURA", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Recuerdos guardados localmente en este dispositivo", color = Color.LightGray, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Nuevo recuerdo") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = tag, onValueChange = { tag = it }, label = { Text("Etiqueta") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = { if (text.isNotBlank()) { memory.remember(text, tag); text = ""; refresh++ } }, modifier = Modifier.fillMaxWidth()) { Text("Guardar recuerdo") }
        OutlinedButton(onClick = onImport, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.FileOpen, null); Spacer(Modifier.width(8.dp)); Text("Importar archivo de texto") }
        OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("Buscar recuerdos") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        LazyColumn(Modifier.weight(1f)) {
            items(entries, key = { it.id }) { entry ->
                Card(colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text(entry.tag, color = Cyan, fontSize = 11.sp)
                        Text(entry.body, color = Color.White, fontSize = 13.sp)
                        TextButton(onClick = { memory.delete(entry.id); refresh++ }) { Text("Eliminar recuerdo") }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    modifier: Modifier, saveHistory: Boolean, onSave: (Boolean) -> Unit, onClear: () -> Unit,
    remoteConsent: Boolean, onRemoteConsent: (Boolean) -> Unit, connection: ModelConnection,
    models: List<GgufModel>, activeLocalModelId: String?, onImportModel: () -> Unit, onLoadModel: (String) -> Unit,
    onSaveModel: (ModelConnection) -> Unit, onClearModel: () -> Unit, onVerifyDevice: () -> Unit,
    onRunCompatibility: () -> String
) {
    var compatibilityReport by remember { mutableStateOf<String?>(null) }
    var endpoint by remember(connection.endpoint) { mutableStateOf(connection.endpoint) }
    var model by remember(connection.model) { mutableStateOf(connection.model) }
    var apiKey by remember { mutableStateOf("") }
    Column(modifier.fillMaxSize().padding(20.dp)) {
        Text("Configuración", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text("Guardar conversaciones", color = Color.White); Text("Se almacenan en el espacio privado de la app", color = Color.LightGray, fontSize = 11.sp) }
            Switch(checked = saveHistory, onCheckedChange = onSave)
        }
        HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Color(0xFF263252))
        Text("Modelo de IA local (GGUF)", color = Cyan, fontWeight = FontWeight.Bold)
        Text("Importa un archivo GGUF desde el almacenamiento. El archivo se copia al espacio privado de AURA. La inferencia requiere que libaura_llama.so esté compilada e incluida.", color = Color.LightGray, fontSize = 11.sp)
        OutlinedButton(onClick = onImportModel, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.FileOpen, null); Spacer(Modifier.width(8.dp)); Text("Importar modelo GGUF") }
        if (models.isEmpty()) Text("No hay modelos GGUF importados.", color = Color.LightGray, fontSize = 12.sp)
        models.forEach { item ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(item.displayName, color = Color.White, fontSize = 12.sp)
                    Text(if (activeLocalModelId == item.id) "Cargado" else "Importado · no cargado", color = if (activeLocalModelId == item.id) Cyan else Color.LightGray, fontSize = 10.sp)
                }
                TextButton(onClick = { onLoadModel(item.id) }) { Text("Cargar") }
            }
        }
        HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Color(0xFF263252))
        Text("Modelo remoto opcional", color = Cyan, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Autorizar envío de mensajes a un proveedor externo", color = Color.White)
                Text("Desactivado por defecto. Al activarlo, tus mensajes y contexto relevante pueden salir del teléfono.", color = Color.LightGray, fontSize = 11.sp)
            }
            Switch(checked = remoteConsent, onCheckedChange = onRemoteConsent)
        }
        Text("Compatible con APIs tipo OpenAI. Usa HTTPS. Sin consentimiento explícito, AURA no envía mensajes fuera del dispositivo.", color = Color.LightGray, fontSize = 11.sp)
        OutlinedTextField(endpoint, { endpoint = it }, label = { Text("Endpoint base HTTPS") }, placeholder = { Text("https://servidor/v1") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(model, { model = it }, label = { Text("Nombre del modelo") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(apiKey, { apiKey = it }, label = { Text("API key (se guarda cifrada)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Button(onClick = { onSaveModel(ModelConnection(endpoint.trim(), apiKey, model.trim())); apiKey = "" }, modifier = Modifier.fillMaxWidth()) { Text("Guardar proveedor") }
        OutlinedButton(onClick = { onClearModel(); endpoint = ""; model = ""; apiKey = "" }, modifier = Modifier.fillMaxWidth()) { Text("Eliminar proveedor y credencial") }
        HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Color(0xFF263252))
        Text("AURA Ghost · protección del dispositivo", color = Cyan, fontWeight = FontWeight.Bold)
        Text("La autenticación usa BiometricPrompt de Android. Historial, credenciales y memoria se cifran con AES-GCM y claves protegidas por Android Keystore.", color = Color.LightGray, fontSize = 11.sp)
        OutlinedButton(onClick = onVerifyDevice, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Fingerprint, null); Spacer(Modifier.width(8.dp)); Text("Verificar identidad con Android") }
        OutlinedButton(onClick = { compatibilityReport = onRunCompatibility() }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.PhoneAndroid, null); Spacer(Modifier.width(8.dp)); Text("Diagnóstico de compatibilidad del teléfono")
        }
        compatibilityReport?.let { report ->
            AlertDialog(
                onDismissRequest = { compatibilityReport = null },
                title = { Text("Diagnóstico del dispositivo") },
                text = { Text(report, color = Color.White, fontSize = 12.sp) },
                confirmButton = { TextButton(onClick = { compatibilityReport = null }) { Text("Cerrar") } },
                containerColor = Panel
            )
        }
        HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Color(0xFF263252))
        OutlinedButton(onClick = onClear) { Icon(Icons.Default.Delete, null); Spacer(Modifier.width(8.dp)); Text("Borrar historial local") }
        Spacer(Modifier.height(20.dp))
        Text("AURA AI · versión 0.6.0-dev", color = Cyan)
        Text("La clave remota se cifra con Android Keystore. Los mensajes enviados a un proveedor remoto salen del dispositivo y quedan sujetos a las políticas de ese proveedor.", color = Color.LightGray, fontSize = 12.sp)
    }
}
