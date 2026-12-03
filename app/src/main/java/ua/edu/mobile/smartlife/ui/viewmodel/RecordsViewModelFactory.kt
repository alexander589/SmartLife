package ua.edu.mobile.smartlife.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ua.edu.mobile.smartlife.data.repository.RecordsRepository

class RecordsViewModelFactory(
    private val repository: RecordsRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(RecordsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RecordsViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}