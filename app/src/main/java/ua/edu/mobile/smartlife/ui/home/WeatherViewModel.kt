package ua.edu.mobile.smartlife.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ua.edu.mobile.smartlife.data.remote.WeatherRepository

class WeatherViewModel(private val repository: WeatherRepository) : ViewModel() {
    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    init { loadWeather() }

    fun loadWeather() {
        viewModelScope.launch {
            _weatherState.value = WeatherUiState.Loading
            try {
                val result = repository.getCurrentWeather(ODESA_LATITUDE, ODESA_LONGITUDE)
                _weatherState.value = WeatherUiState.Success(result.weather, "Одеса", result.isFromCache)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _weatherState.value = WeatherUiState.Error(e.toUserMessage())
            }
        }
    }

    private fun Throwable.toUserMessage(): String = when (this) {
        is java.net.UnknownHostException -> "Не вдалося знайти сервер погоди. Перевірте інтернет або DNS."
        is java.net.SocketTimeoutException -> "Сервер погоди довго не відповідає. Спробуйте ще раз."
        is javax.net.ssl.SSLException -> "Помилка захищеного з'єднання. Перевірте дату й час пристрою."
        is retrofit2.HttpException -> "Сервер погоди повернув помилку HTTP ${code()}."
        else -> "Не вдалося завантажити погоду: ${localizedMessage ?: this::class.java.simpleName}"
    }

    companion object {
        private const val ODESA_LATITUDE = 46.48
        private const val ODESA_LONGITUDE = 30.72
    }
}
