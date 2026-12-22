package ua.edu.mobile.smartlife.ui.location

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ua.edu.mobile.smartlife.data.location.LocationTrackingSource

class LocationViewModelFactory(context: Context) : ViewModelProvider.Factory {
    private val source = LocationTrackingSource(context.applicationContext)

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LocationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LocationViewModel(source) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
