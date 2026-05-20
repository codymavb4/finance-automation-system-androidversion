package com.example.econototal.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.econototal.data.model.DolarRateEntity
import com.example.econototal.data.model.GoalEntity
import com.example.econototal.data.model.TransactionEntity

@Database(
    entities = [
        TransactionEntity::class,
        GoalEntity::class,
        DolarRateEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun goalDao(): GoalDao
    abstract fun dolarRateDao(): DolarRateDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "econototal_db"
                )
                .fallbackToDestructiveMigration() // Simple para desarrollo inicial
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
