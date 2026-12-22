package ua.edu.mobile.smartlife.data.repository

import kotlinx.coroutines.flow.Flow
import ua.edu.mobile.smartlife.data.local.RecordDao
import ua.edu.mobile.smartlife.data.local.RecordEntity
import ua.edu.mobile.smartlife.data.security.NoteEncryption
import ua.edu.mobile.smartlife.data.security.TokenCipher
import kotlinx.coroutines.flow.map

class RecordsRepository(
    private val recordDao: RecordDao,
    private val cipher: TokenCipher = TokenCipher("smartlife_record_note_key")
) {

    fun getAllRecords(): Flow<List<RecordEntity>> {
        return recordDao.getAllRecords().map { rows -> rows.map(::decode) }
    }

    fun getRecordsByType(type: String): Flow<List<RecordEntity>> {
        return recordDao.getRecordsByType(type).map { rows -> rows.map(::decode) }
    }

    fun searchRecords(type: String?, query: String): Flow<List<RecordEntity>> {
        // Пошук виконується після розшифрування, тому шифрування нотаток не ламає пошук.
        return recordDao.getAllRecords().map { rows ->
            rows.map(::decode).filter { record ->
                (type == null || record.type == type) &&
                    (query.isBlank() || record.title.contains(query.trim(), true) ||
                        record.description.contains(query.trim(), true))
            }
        }
    }

    suspend fun insertRecord(record: RecordEntity) {
        recordDao.insert(encode(record))
    }

    suspend fun updateRecord(record: RecordEntity) {
        recordDao.update(encode(record))
    }

    suspend fun deleteRecord(record: RecordEntity) {
        recordDao.deleteById(record.id)
    }

    private fun encode(record: RecordEntity) = record.copy(
        description = NoteEncryption.encrypt(record.description, cipher)
    )

    private fun decode(record: RecordEntity) = record.copy(
        description = NoteEncryption.decrypt(record.description, cipher)
    )
}