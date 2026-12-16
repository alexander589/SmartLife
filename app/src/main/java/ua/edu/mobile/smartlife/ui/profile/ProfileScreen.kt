package ua.edu.mobile.smartlife.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ua.edu.mobile.smartlife.data.local.RecordEntity

private val AccentColor = Color(0xFFEF6C00)
private val BackgroundColor = Color(0xFFFFF8F0)
private val CardColor = Color(0xFFFFE8D6)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(records: List<RecordEntity>, onLogout: () -> Unit) {
    val context = LocalContext.current
    val preferences = remember { context.getSharedPreferences("smartlife_profile", 0) }
    var name by remember { mutableStateOf(preferences.getString("name", "Олександр") ?: "Олександр") }
    var editedName by remember { mutableStateOf(name) }
    var waterGoal by remember { mutableFloatStateOf(preferences.getFloat("water_goal", 2f)) }
    var saved by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BackgroundColor,
        topBar = {
            TopAppBar(
                title = { Text("Профіль") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundColor)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = CardColor), shape = RoundedCornerShape(22.dp)) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(64.dp).background(Color(0xFFFFD2A6), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, null, tint = AccentColor, modifier = Modifier.size(36.dp))
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Користувач Smart Life", color = Color.DarkGray)
                        Text("Особистий профіль", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Settings, null, tint = AccentColor)
                        Spacer(Modifier.width(8.dp))
                        Text("Налаштування профілю", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    OutlinedTextField(
                        value = editedName,
                        onValueChange = { editedName = it; saved = false },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Ваше ім’я") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentColor, cursorColor = AccentColor)
                    )
                    Text("Денна норма води: ${"%.1f".format(waterGoal)} л", fontWeight = FontWeight.Medium)
                    Slider(
                        value = waterGoal,
                        onValueChange = { waterGoal = it; saved = false },
                        valueRange = 1f..4f,
                        steps = 11,
                        colors = SliderDefaults.colors(thumbColor = AccentColor, activeTrackColor = AccentColor)
                    )
                    Button(
                        onClick = {
                            name = editedName.trim().ifBlank { "Користувач" }
                            editedName = name
                            preferences.edit().putString("name", name).putFloat("water_goal", waterGoal).apply()
                            saved = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentColor)
                    ) { Text("Зберегти налаштування") }
                    if (saved) Text("Налаштування збережено", color = Color(0xFF2E7D32))
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = CardColor), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Моя активність", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Усього записів: ${records.size}")
                    Text("Вода: ${records.count { it.type == "Вода" }} записів")
                    Text("Пульс: ${records.count { it.type == "Пульс" }} записів")
                    Text("Сон: ${records.count { it.type == "Сон" }} записів")
                }
            }

            Spacer(Modifier.weight(1f))
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentColor)
            ) { Text("Вийти з акаунта") }
        }
    }
}
