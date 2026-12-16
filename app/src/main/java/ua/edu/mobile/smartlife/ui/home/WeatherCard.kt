package ua.edu.mobile.smartlife.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ua.edu.mobile.smartlife.data.model.Weather

private val WeatherAccent = Color(0xFFEF6C00)
private val WeatherCardColor = Color(0xFFFFE8D6)

@Composable
fun WeatherCard(viewModel: WeatherViewModel) {
    val state by viewModel.weatherState.collectAsStateWithLifecycle()
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = WeatherCardColor)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Cloud, contentDescription = null, tint = WeatherAccent)
                Spacer(Modifier.width(8.dp))
                Text("Погода в Одесі", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = viewModel::loadWeather) {
                    Text("Оновити", color = WeatherAccent)
                }
            }
            when (val current = state) {
                WeatherUiState.Loading -> {
                    LinearProgressIndicator(Modifier.fillMaxWidth(), color = WeatherAccent)
                    Text("Завантажуємо прогноз погоди…", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                }
                is WeatherUiState.Error -> Text(current.message, style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                is WeatherUiState.Success -> {
                    WeatherContent(current.weather)
                    if (current.isFromCache) {
                        Text("Показано останні збережені дані — сервер тимчасово недоступний.", style = MaterialTheme.typography.labelSmall, color = Color.DarkGray)
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherContent(weather: Weather) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("${weather.temperature.toInt()}°C", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold, color = WeatherAccent)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(weatherDescription(weather.weatherCode), fontWeight = FontWeight.SemiBold)
            Text("Відчувається як ${weather.apparentTemperature.toInt()}°C", color = Color.DarkGray, style = MaterialTheme.typography.bodySmall)
            Text("Вологість ${weather.humidity}% · Вітер ${weather.windSpeed.toInt()} км/год", color = Color.DarkGray, style = MaterialTheme.typography.bodySmall)
        }
    }
    HorizontalDivider(color = Color(0xFFFFD2A6))
    Text("Прогноз на 3 дні", fontWeight = FontWeight.SemiBold)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        weather.forecast.take(3).forEachIndexed { index, day ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (index == 0) "Сьогодні" else day.date.substring(8, 10) + "." + day.date.substring(5, 7), style = MaterialTheme.typography.labelMedium)
                Text(weatherEmoji(day.weatherCode), style = MaterialTheme.typography.titleLarge)
                Text("${day.temperatureMax.toInt()}° / ${day.temperatureMin.toInt()}°", fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

private fun weatherDescription(code: Int): String = when (code) {
    0 -> "Ясно"; 1 -> "Переважно ясно"; 2 -> "Мінлива хмарність"; 3 -> "Хмарно"
    45, 48 -> "Туман"; in 51..57 -> "Мряка"; in 61..67 -> "Дощ"; in 71..77 -> "Сніг"
    in 80..82 -> "Зливи"; in 85..86 -> "Снігові зливи"; in 95..99 -> "Гроза"; else -> "Мінлива погода"
}

private fun weatherEmoji(code: Int): String = when (code) {
    0 -> "☀️"; 1, 2 -> "🌤️"; 3 -> "☁️"; 45, 48 -> "🌫️"; in 51..67 -> "🌧️"
    in 71..77 -> "❄️"; in 80..82 -> "🌦️"; in 85..86 -> "🌨️"; in 95..99 -> "⛈️"; else -> "🌡️"
}
