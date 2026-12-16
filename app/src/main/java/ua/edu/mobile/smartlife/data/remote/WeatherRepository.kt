package ua.edu.mobile.smartlife.data.remote

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import ua.edu.mobile.smartlife.data.model.DailyForecast
import ua.edu.mobile.smartlife.data.model.Weather

data class WeatherResult(val weather: Weather, val isFromCache: Boolean)

class WeatherRepository(context: Context, private val api: WeatherApi) {
    private val preferences = context.applicationContext.getSharedPreferences("weather_cache", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun getCurrentWeather(latitude: Double, longitude: Double): WeatherResult {
        try {
            val response = api.getCurrentWeather(latitude, longitude)
            val weather = Weather(
                temperature = response.current.temperature,
                humidity = response.current.humidity,
                apparentTemperature = response.current.apparentTemperature,
                windSpeed = response.current.windSpeed,
                weatherCode = response.current.weatherCode,
                forecast = response.daily.time.indices.map { i ->
                    DailyForecast(
                        date = response.daily.time[i],
                        temperatureMax = response.daily.temperatureMax[i],
                        temperatureMin = response.daily.temperatureMin[i],
                        weatherCode = response.daily.weatherCodes[i]
                    )
                }
            )
            preferences.edit().putString("weather_json", json.encodeToString(weather)).apply()
            preferences.edit().putLong("weather_saved_at", System.currentTimeMillis()).apply()
            return WeatherResult(weather, false)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val cached = preferences.getString("weather_json", null)
                ?.let { runCatching { json.decodeFromString<Weather>(it) }.getOrNull() }
            if (cached != null) return WeatherResult(cached, true)
            throw e
        }
    }
}
