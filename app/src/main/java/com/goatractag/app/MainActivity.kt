package com.goatractag.app

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext

private val Purple = Color(0xFFB58AFF)
private val Background = Color(0xFF0D0A14)
private val Panel = Color(0xFF1A1424)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GoatRactagApp() }
    }
}

@Composable
private fun GoatRactagApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("goat_ractag_profile", android.content.Context.MODE_PRIVATE) }
    var ratio by remember { mutableStateOf(prefs.getString("ratio", "4:3") ?: "4:3") }
    var mode by remember { mutableStateOf(prefs.getString("mode", "Stretch") ?: "Stretch") }
    var crosshairEnabled by remember { mutableStateOf(prefs.getBoolean("crosshair_enabled", true)) }
    var crosshairSize by remember { mutableFloatStateOf(prefs.getFloat("crosshair_size", 8f)) }
    var saved by remember { mutableStateOf(false) }

    MaterialTheme(colorScheme = darkColorScheme(primary = Purple, background = Background, surface = Panel)) {
        Surface(Modifier.fillMaxSize(), color = Background) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("GOAT RACTAG", color = Purple, fontSize = 27.sp, fontWeight = FontWeight.Black)
                    Text("DISPLAY & CROSSHAIR CONTROL", color = Color.LightGray, fontSize = 11.sp, letterSpacing = 1.5.sp)
                }
                Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionTitle("Соотношение сторон")
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            listOf("4:3", "16:9", "16:10", "20:9").forEach {
                                ChoiceChip(it, ratio == it) { ratio = it; saved = false }
                            }
                        }
                        Text("Выбрано: $ratio", color = Color.LightGray, fontSize = 13.sp)
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionTitle("Режим изображения")
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            listOf("Stretch", "Normal", "Squeeze").forEach {
                                ChoiceChip(it, mode == it) { mode = it; saved = false }
                            }
                        }
                        Text(
                            when (mode) {
                                "Stretch" -> "Растягивание по ширине — при поддержке системой."
                                "Squeeze" -> "Сжатие по ширине — при поддержке системой."
                                else -> "Сохранение исходных пропорций."
                            }, color = Color.LightGray, fontSize = 12.sp
                        )
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            SectionTitle("Custom Crosshair")
                            ChoiceChip(if (crosshairEnabled) "ВКЛ" else "ВЫКЛ", crosshairEnabled) {
                                crosshairEnabled = !crosshairEnabled; saved = false
                            }
                        }
                        Box(
                            Modifier.fillMaxWidth().height(86.dp).background(Color(0xFF100D17), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (crosshairEnabled) {
                                Canvas(Modifier.size(50.dp)) {
                                    drawCircle(Purple, radius = crosshairSize, center = Offset(size.width / 2, size.height / 2))
                                }
                            } else Text("Прицел выключен", color = Color.Gray)
                        }
                        Text("Размер точки: ${crosshairSize.toInt()}", color = Color.LightGray, fontSize = 12.sp)
                        Slider(value = crosshairSize, onValueChange = { crosshairSize = it; saved = false }, valueRange = 3f..16f)
                        Text("Предпросмотр точки. Для игры используй плавающий прицел ниже.", color = Color.Gray, fontSize = 11.sp)
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        SectionTitle("Плавающий прицел")
                        Button(
                            onClick = {
                                if (!Settings.canDrawOverlays(context)) {
                                    context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + context.packageName)))
                                } else {
                                    context.startService(Intent(context, CrosshairOverlayService::class.java))
                                    Toast.makeText(context, "Прицел включён. Перетащи его пальцем.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("ПОКАЗАТЬ ПРИЦЕЛ") }
                        OutlinedButton(
                            onClick = { context.stopService(Intent(context, CrosshairOverlayService::class.java)) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("СКРЫТЬ ПРИЦЕЛ") }
                        Text("Для наложения Android попросит отдельное разрешение «Поверх других приложений».", color = Color.Gray, fontSize = 11.sp)
                    }
                }
                                Button(
                    onClick = {
                        prefs.edit()
                            .putString("ratio", ratio)
                            .putString("mode", mode)
                            .putBoolean("crosshair_enabled", crosshairEnabled)
                            .putFloat("crosshair_size", crosshairSize)
                            .apply()
                        saved = true
                    },
                    Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Purple, contentColor = Color(0xFF160D20))
                ) {
                    Text(if (saved) "ПРОФИЛЬ СОХРАНЁН" else "СОХРАНИТЬ ПРОФИЛЬ", fontWeight = FontWeight.Bold)
                }
                Text("Настройки разрешения пока сохраняются как профиль: системное масштабирование требует отдельного ADB/Shizuku-модуля.", color = Color.Gray, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun SectionTitle(value: String) {
    Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.background(if (selected) Color(0xFF3A2455) else Color(0xFF292332), RoundedCornerShape(12.dp))
            .border(1.dp, if (selected) Purple else Color.Transparent, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (selected) Purple else Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
