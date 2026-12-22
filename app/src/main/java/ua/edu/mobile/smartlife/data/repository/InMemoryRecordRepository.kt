package ua.edu.mobile.smartlife.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import ua.edu.mobile.smartlife.data.model.HealthRecord
import ua.edu.mobile.smartlife.data.model.RecordType

class InMemoryRecordRepository : RecordRepository {

    private val records = MutableStateFlow<List<HealthRecord>>(emptyList())

    override fun observeRecords(): Flow<List<HealthRecord>> = records

    override fun observeRecordsByType(
        type: RecordType
    ): Flow<List<HealthRecord>> {
        return records.map { list ->
            list.filter { it.type == type }
        }
    }

    override suspend fun addRecord(record: HealthRecord) {
        records.value = (records.value + record)
            .sortedByDescending { it.createdAt }
    }

    override suspend fun deleteRecord(record: HealthRecord) {
        records.value = records.value.filterNot { it.id == record.id }
    }

    override suspend fun restoreRecord(record: HealthRecord) {
        if (records.value.none { it.id == record.id }) {
            records.value = (records.value + record)
                .sortedByDescending { it.createdAt }
        }
    }
}
