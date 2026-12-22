package ua.edu.mobile.smartlife.ui.location

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import ua.edu.mobile.smartlife.data.location.LocationTrackingSource

data class LocationUiState(
    val location: Location? = null,
    val firstLocation: Location? = null,
    val distanceFromFirstMeters: Float? = null,
    val isLoading: Boolean = false,
    val isTracking: Boolean = false,
    val error: String? = null
)

class LocationViewModel(private val source: LocationTrackingSource) : ViewModel() {
    private val _uiState = MutableStateFlow(LocationUiState())
    val uiState = _uiState.asStateFlow()
    private var trackingJob: Job? = null

    fun setCurrentLocation(location: Location?) {
        if (location == null) {
            _uiState.value = _uiState.value.copy(isLoading = false, error = "Не вдалося отримати місцезнаходження")
            return
        }
        updateLocation(location)
        _uiState.value = _uiState.value.copy(isLoading = false, error = null)
    }
    fun setLoading(value: Boolean) { _uiState.value = _uiState.value.copy(isLoading = value, error = null) }
    fun setError(message: String) { _uiState.value = _uiState.value.copy(isLoading = false, isTracking = false, error = message) }
    fun startTracking() {
        if (trackingJob?.isActive == true) return
        trackingJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isTracking = true, error = null)
            try { source.updates().collect { updateLocation(it) } }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { setError(e.message ?: "Помилка відстеження геолокації") }
        }
    }
    fun stopTracking() {
        trackingJob?.cancel(); trackingJob = null
        _uiState.value = _uiState.value.copy(isTracking = false)
    }
    private fun updateLocation(location: Location) {
        val first = _uiState.value.firstLocation ?: location
        val distance = FloatArray(1)
        Location.distanceBetween(first.latitude, first.longitude, location.latitude, location.longitude, distance)
        _uiState.value = _uiState.value.copy(location = location, firstLocation = first, distanceFromFirstMeters = distance[0], error = null)
    }
    override fun onCleared() { stopTracking(); super.onCleared() }
}
