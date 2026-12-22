package ua.edu.mobile.smartlife.ui.sensors

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ua.edu.mobile.smartlife.data.sensors.SensorReader

class SensorsViewModelFactory(context: Context) : ViewModelProvider.Factory {
    private val reader = SensorReader(context.applicationContext)

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SensorsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SensorsViewModel(reader) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
