
package ua.edu.mobile.smartlife.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "health_records")
data class RecordEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val type: String,

    val title: String,

    val description: String,

    val date: Long,
    val photoUri: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)
