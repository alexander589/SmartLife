
package ua.edu.mobile.smartlife.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ua.edu.mobile.smartlife.data.local.RecordEntity
import ua.edu.mobile.smartlife.data.repository.RecordsRepository

class RecordsViewModel(
    private val repository: RecordsRepository
) : ViewModel() {

    private val selectedType = MutableStateFlow<String?>(null)

    val currentFilter = selectedType

    // Повний список усіх записів.
    val allRecords = repository.getAllRecords()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // Відфільтрований список тільки для журналу.
    val records = combine(allRecords, selectedType) { allRecords, type ->
        if (type == null) {
            allRecords
        } else {
            allRecords.filter { it.type == type }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private var recentlyDeleted: RecordEntity? = null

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
            recentlyDeleted = record
            repository.deleteRecord(record)
        }
    }

    fun undoDelete() {
        val record = recentlyDeleted ?: return

        viewModelScope.launch {
            repository.insertRecord(record)
            recentlyDeleted = null
        }
    }
}
