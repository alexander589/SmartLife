
package ua.edu.mobile.smartlife.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordDao {

    @Insert
    suspend fun insert(record: RecordEntity)

    @Update
    suspend fun update(record: RecordEntity)

    @Delete
    suspend fun delete(record: RecordEntity)

    @Query("DELETE FROM health_records WHERE id = :recordId")
    suspend fun deleteById(recordId: Int)

    @Query("SELECT * FROM health_records ORDER BY date DESC")
    fun getAllRecords(): Flow<List<RecordEntity>>

    @Query("SELECT * FROM health_records WHERE type = :type ORDER BY date DESC")
    fun getRecordsByType(type: String): Flow<List<RecordEntity>>

    @Query("""
        SELECT * FROM health_records
        WHERE (:type IS NULL OR type = :type)
          AND (title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%')
        ORDER BY date DESC
    """)
    fun searchRecords(type: String?, query: String): Flow<List<RecordEntity>>
}
