package com.aura.ai.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aura.ai.modules.intelligence.AdvancedParams

/**
 * Panel de configuración avanzada del modelo.
 */
@Composable
fun AdvancedSettingsPanel(
    currentParams: AdvancedParams,
    onSaveParams: (AdvancedParams) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var temperature by remember { mutableStateOf(currentParams.temperature.toFloat()) }
    var maxTokens by remember { mutableStateOf(currentParams.maxTokens) }
    var topP by remember { mutableStateOf(currentParams.topP.toFloat()) }
    var streamEnabled by remember { mutableStateOf(currentParams.streamEnabled) }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Parámetros Avanzados",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, "Cerrar", tint = Color.White)
            }
        }
        
        HorizontalDivider(color = Color(0xFF263252))
        
        // Temperature
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F3A))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Creatividad", color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        String.format("%.1f", temperature),
                        color = Color(0xFF00D4FF),
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = temperature,
                    onValueChange = { temperature = it },
                    valueRange = 0.0f..2.0f,
                    steps = 19,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF00D4FF),
                        activeTrackColor = Color(0xFF00D4FF)
                    )
                )
                Text(
                    "Más bajo = más preciso | Más alto = más creativo",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        }
        
        // Max Tokens
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F3A))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Longitud máxima", color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        "$maxTokens tokens",
                        color = Color(0xFF00D4FF),
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = maxTokens.toFloat(),
                    onValueChange = { maxTokens = it.toInt() },
                    valueRange = 256f..8192f,
                    steps = 31,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF00D4FF),
                        activeTrackColor = Color(0xFF00D4FF)
                    )
                )
                Text(
                    "Controla la longitud de la respuesta",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        }
        
        // Top P
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F3A))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Diversidad", color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        String.format("%.2f", topP),
                        color = Color(0xFF00D4FF),
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = topP,
                    onValueChange = { topP = it },
                    valueRange = 0.0f..1.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF00D4FF),
                        activeTrackColor = Color(0xFF00D4FF)
                    )
                )
                Text(
                    "Núcleo de采样: 1.0 = todas las palabras",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        }
        
        // Streaming toggle
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F3A))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Streaming", color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        "Respuestas en tiempo real",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
                Switch(
                    checked = streamEnabled,
                    onCheckedChange = { streamEnabled = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF00D4FF),
                        checkedTrackColor = Color(0xFF00D4FF)
                    )
                )
            }
        }
        
        Spacer(Modifier.height(16.dp))
        
        Button(
            onClick = {
                onSaveParams(
                    AdvancedParams(
                        temperature = temperature.toDouble(),
                        maxTokens = maxTokens,
                        topP = topP.toDouble(),
                        streamEnabled = streamEnabled
                    )
                )
                onClose()
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00D4FF)
            )
        ) {
            Text("Guardar", color = Color.Black, fontWeight = FontWeight.Bold)
        }
    }
}
