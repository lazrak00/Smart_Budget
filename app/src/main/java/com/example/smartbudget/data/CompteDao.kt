package com.example.smartbudget.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CompteDao {

    @Query("SELECT * FROM comptes ORDER BY nom")
    fun getAll(): Flow<List<Compte>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enregistrer(compte: Compte)

    @Delete
    suspend fun supprimer(compte: Compte)
}
