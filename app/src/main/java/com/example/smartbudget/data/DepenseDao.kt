package com.example.smartbudget.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DepenseDao {

    @Query("SELECT * FROM depenses ORDER BY date DESC")
    fun getAll(): Flow<List<Depense>>

    @Query("SELECT * FROM depenses WHERE id = :id")
    suspend fun getById(id: Int): Depense?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enregistrer(depense: Depense)

    @Delete
    suspend fun supprimer(depense: Depense)
}
