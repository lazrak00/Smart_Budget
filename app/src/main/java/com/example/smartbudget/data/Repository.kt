package com.example.smartbudget.data

import android.content.Context
import com.example.smartbudget.api.RetrofitClient
import com.example.smartbudget.api.TauxReponse
import kotlinx.coroutines.flow.Flow

class Repository(context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val compteDao = db.compteDao()
    private val revenuDao = db.revenuDao()
    private val depenseDao = db.depenseDao()
    private val budgetDao = db.budgetDao()
    private val conversionDb = ConversionDbHelper(context)

    fun getComptes(): Flow<List<Compte>> = compteDao.getAll()
    suspend fun enregistrerCompte(compte: Compte) = compteDao.enregistrer(compte)
    suspend fun supprimerCompte(compte: Compte) = compteDao.supprimer(compte)

    fun getRevenus(): Flow<List<Revenu>> = revenuDao.getAll()
    suspend fun getRevenu(id: Int): Revenu? = revenuDao.getById(id)
    suspend fun enregistrerRevenu(revenu: Revenu) = revenuDao.enregistrer(revenu)
    suspend fun supprimerRevenu(revenu: Revenu) = revenuDao.supprimer(revenu)

    fun getDepenses(): Flow<List<Depense>> = depenseDao.getAll()
    suspend fun getDepense(id: Int): Depense? = depenseDao.getById(id)
    suspend fun enregistrerDepense(depense: Depense) = depenseDao.enregistrer(depense)
    suspend fun supprimerDepense(depense: Depense) = depenseDao.supprimer(depense)

    fun getBudgets(): Flow<List<Budget>> = budgetDao.getAll()
    suspend fun enregistrerBudget(budget: Budget) = budgetDao.enregistrer(budget)
    suspend fun supprimerBudget(budget: Budget) = budgetDao.supprimer(budget)

    suspend fun getTaux(de: String, vers: String): TauxReponse = RetrofitClient.api.getTaux(de, vers)

    fun ajouterConversion(de: String, vers: String, montant: Double, resultat: Double, taux: Double) {
        conversionDb.insertConversion(de, vers, montant, resultat, taux)
    }

    fun getConversions(): List<Conversion> = conversionDb.getAllConversions()

    fun effacerConversions() = conversionDb.deleteAll()
}
