package com.example.smartbudget.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RevenuDao {

    @Query("SELECT * FROM revenus ORDER BY date DESC")
    fun getAll(): Flow<List<Revenu>>

    @Query("SELECT * FROM revenus WHERE id = :id")
    suspend fun getById(id: Int): Revenu?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enregistrer(revenu: Revenu)

    @Delete
    suspend fun supprimer(revenu: Revenu)
}
