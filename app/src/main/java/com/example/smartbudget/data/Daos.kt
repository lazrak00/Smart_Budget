package com.example.smartbudget.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CompteDao {
    @Insert
    suspend fun inserer(compte: Compte)

    @Update
    suspend fun modifier(compte: Compte)

    @Delete
    suspend fun supprimer(compte: Compte)

    @Query("SELECT * FROM comptes ORDER BY nom")
    fun obtenirTous(): Flow<List<Compte>>

    @Transaction
    @Query("SELECT * FROM comptes ORDER BY nom")
    fun obtenirComptesAvecOperations(): Flow<List<CompteAvecOperations>>
}

@Dao
interface RevenuDao {
    @Insert
    suspend fun inserer(revenu: Revenu)

    @Update
    suspend fun modifier(revenu: Revenu)

    @Delete
    suspend fun supprimer(revenu: Revenu)

    @Query("SELECT * FROM revenus ORDER BY date DESC")
    fun obtenirTous(): Flow<List<Revenu>>
}

@Dao
interface DepenseDao {
    @Insert
    suspend fun inserer(depense: Depense)

    @Update
    suspend fun modifier(depense: Depense)

    @Delete
    suspend fun supprimer(depense: Depense)

    @Query("SELECT * FROM depenses ORDER BY date DESC")
    fun obtenirTous(): Flow<List<Depense>>
}

@Dao
interface BudgetDao {
    @Insert
    suspend fun inserer(budget: Budget)

    @Update
    suspend fun modifier(budget: Budget)

    @Query("SELECT * FROM budgets ORDER BY mois DESC")
    fun obtenirTous(): Flow<List<Budget>>
}
