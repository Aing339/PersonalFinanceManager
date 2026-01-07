package com.ac.a202305100129.personalfinancemanager.data.db

import android.content.Context
import androidx.room.*
import com.ac.a202305100129.personalfinancemanager.data.db.dao.TransactionDao
import com.ac.a202305100129.personalfinancemanager.data.db.entity.Transaction
import java.util.Date

// Type Converter for Date
class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}

@Database(entities = [Transaction::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "finance_manager_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
