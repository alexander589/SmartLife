package ua.edu.mobile.smartlife.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ua.edu.mobile.smartlife.data.local.RecordEntity
import ua.edu.mobile.smartlife.data.repository.RecordsRepository

class RecordsViewModel(
    private val repository: RecordsRepository
) : ViewModel() {

    private val selectedType = MutableStateFlow<String?>(null)

    val currentFilter = selectedType

    val records = selectedType
        .flatMapLatest { type ->
            if (type == null) {
                repository.getAllRecords()
            } else {
                repository.getRecordsByType(type)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun filterByType(type: String?) {
        selectedType.value = type
    }

    fun addRecord(record: RecordEntity) {
        viewModelScope.launch {
            repository.insertRecord(record)
        }
    }

    fun updateRecord(record: RecordEntity) {
        viewModelScope.launch {
            repository.updateRecord(record)
        }
    }

    fun deleteRecord(record: RecordEntity) {
        viewModelScope.launch {
            repository.deleteRecord(record)
        }
    }
}