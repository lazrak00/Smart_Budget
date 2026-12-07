package com.example.smartbudget.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Compte::class, Revenu::class, Depense::class, Budget::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun compteDao(): CompteDao
    abstract fun revenuDao(): RevenuDao
    abstract fun depenseDao(): DepenseDao
    abstract fun budgetDao(): BudgetDao

    companion object {
        private var instance: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            if (instance == null) {
                instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smartbudget.db"
                ).build()
            }
            return instance!!
        }
    }
}
