package ua.edu.mobile.smartlife.data.repository

import kotlinx.coroutines.flow.Flow
import ua.edu.mobile.smartlife.data.local.RecordDao
import ua.edu.mobile.smartlife.data.local.RecordEntity

class RecordsRepository(
    private val recordDao: RecordDao
) {

    fun getAllRecords(): Flow<List<RecordEntity>> {
        return recordDao.getAllRecords()
    }

    fun getRecordsByType(type: String): Flow<List<RecordEntity>> {
        return recordDao.getRecordsByType(type)
    }

    fun searchRecords(type: String?, query: String): Flow<List<RecordEntity>> {
        return recordDao.searchRecords(type, query.trim())
    }

    suspend fun insertRecord(record: RecordEntity) {
        recordDao.insert(record)
    }

    suspend fun updateRecord(record: RecordEntity) {
        recordDao.update(record)
    }

    suspend fun deleteRecord(record: RecordEntity) {
        recordDao.delete(record)
    }
}