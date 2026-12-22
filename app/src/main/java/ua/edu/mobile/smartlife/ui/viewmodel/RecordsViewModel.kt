
package ua.edu.mobile.smartlife.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ua.edu.mobile.smartlife.data.local.RecordEntity
import ua.edu.mobile.smartlife.data.location.LocationClient
import ua.edu.mobile.smartlife.data.repository.RecordsRepository

class RecordsViewModel(
    private val repository: RecordsRepository,
    private val locationClient: LocationClient
) : ViewModel() {

    private val selectedType = MutableStateFlow<String?>(null)
    private val searchText = MutableStateFlow("")

    val currentFilter = selectedType.asStateFlow()
    val currentSearch = searchText.asStateFlow()

    // Повний список усіх записів без фільтрації.
    val allRecords = repository.getAllRecords()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // Пошук і фільтрація виконуються на рівні Room, але лише для журналу.
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val records = combine(selectedType, searchText) { type, query -> type to query }
        .distinctUntilChanged()
        .flatMapLatest { (type, query) -> repository.searchRecords(type, query) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private var recentlyDeleted: RecordEntity? = null

    fun filterByType(type: String?) {
        selectedType.value = type
    }

    fun searchRecords(query: String) {
        searchText.value = query
    }

    fun addRecord(record: RecordEntity) {
        viewModelScope.launch {
            // Отримуємо координати перед збереженням запису, як у зразку практичної.
            // Якщо GPS недоступний або дозвіл не надано, запис усе одно збережеться.
            val location = runCatching {
                locationClient.getCurrentLocation()
            }.getOrNull()

            repository.insertRecord(
                record.copy(
                    latitude = record.latitude ?: location?.latitude,
                    longitude = record.longitude ?: location?.longitude
                )
            )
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
