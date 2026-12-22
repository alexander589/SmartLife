package ua.edu.mobile.smartlife.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ua.edu.mobile.smartlife.data.location.LocationClient
import ua.edu.mobile.smartlife.data.repository.RecordsRepository

class RecordsViewModelFactory(
    private val repository: RecordsRepository,
    context: Context
) : ViewModelProvider.Factory {

    private val locationClient = LocationClient(context.applicationContext)

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RecordsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RecordsViewModel(repository, locationClient) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
