package com.umgames.umutsutakip

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import android.content.Context
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("water", Context.MODE_PRIVATE)
        val today = LocalDate.now().toString()
        if (prefs.getString("date", "") != today) {
            prefs.edit().putString("date", today).putInt("amount", 0).apply()
        }
        setContent {
            var amount by remember { mutableIntStateOf(prefs.getInt("amount", 0)) }
            var goal by remember { mutableIntStateOf(prefs.getInt("goal", 2000)) }
            var custom by remember { mutableStateOf("") }
            val progress = (amount.toFloat() / goal).coerceIn(0f, 1f)
            val infinite = rememberInfiniteTransition(label = "water")
            val wave by infinite.animateFloat(
                initialValue = 0f, targetValue = 360f,
                animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing)),
                label = "wave"
            )
            fun addWater(ml: Int) {
                amount += ml
                prefs.edit().putInt("amount", amount).apply()
            }
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Color(0xFF42D9F5),
                background = Color(0xFF071827),
                surface = Color(0xFF102B40)
            )) {
                Surface(Modifier.fillMaxSize(), color = Color(0xFF071827)) {
                    Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("UMUT SU TAKİP", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        Text("Günlük su hedefini takip et", color = Color(0xFF9AB8C8))
                        Spacer(Modifier.height(28.dp))
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(230.dp)) {
                            Box(Modifier.fillMaxSize().clip(CircleShape).background(
                                Brush.radialGradient(listOf(Color(0xFF1C668C), Color(0xFF0A304B), Color(0xFF061B2C)))
                            ))
                            Box(
                                Modifier.fillMaxWidth().fillMaxHeight(progress)
                                    .align(Alignment.BottomCenter).clip(CircleShape)
                                    .background(Brush.verticalGradient(listOf(Color(0xAA43E6FF), Color(0xFF087FAE))))
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$amount", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Bold)
                                Text("ml içildi", color = Color(0xFFD4F6FF))
                                Text("%${(progress * 100).toInt()}", color = Color(0xFF54E5FF), fontSize = 20.sp)
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Text("Günlük hedef: $goal ml", color = Color.White, fontSize = 18.sp)
                        Text("Kalan: ${(goal - amount).coerceAtLeast(0)} ml", color = Color(0xFF9AB8C8))
                        Spacer(Modifier.height(22.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(150, 250, 500).forEach { ml ->
                                Button(onClick = { addWater(ml) }, shape = RoundedCornerShape(14.dp)) {
                                    Text("+$ml ml")
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = custom, onValueChange = { custom = it.filter(Char::isDigit) },
                                label = { Text("Özel miktar (ml)") }, modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Button(onClick = {
                                custom.toIntOrNull()?.takeIf { it > 0 }?.let { addWater(it); custom = "" }
                            }) { Text("Ekle") }
                        }
                        Spacer(Modifier.height(22.dp))
                        Text("Günlük hedefi ayarla", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Slider(
                            value = goal.toFloat(), onValueChange = { goal = it.toInt() },
                            onValueChangeFinished = { prefs.edit().putInt("goal", goal).apply() },
                            valueRange = 500f..5000f
                        )
                        Text("$goal ml", color = Color(0xFF9AB8C8))
                        TextButton(onClick = {
                            amount = 0
                            prefs.edit().putInt("amount", 0).apply()
                        }) { Text("Günü sıfırla") }
                    }
                }
            }
        }
    }
}
