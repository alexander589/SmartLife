
package ua.edu.mobile.smartlife.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseProvider {

    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE health_records ADD COLUMN photoUri TEXT")
            db.execSQL("ALTER TABLE health_records ADD COLUMN latitude REAL")
            db.execSQL("ALTER TABLE health_records ADD COLUMN longitude REAL")
        }
    }

    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "smartlife_database"
            ).addMigrations(MIGRATION_1_2).build().also {
                INSTANCE = it
            }
        }
    }
}
