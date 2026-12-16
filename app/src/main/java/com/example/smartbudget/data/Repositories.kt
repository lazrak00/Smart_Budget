package com.example.smartbudget.data

import kotlinx.coroutines.flow.Flow

class CompteRepository(private val dao: CompteDao) {
    val comptes: Flow<List<Compte>> = dao.obtenirTous()
    val comptesAvecOperations: Flow<List<CompteAvecOperations>> = dao.obtenirComptesAvecOperations()

    suspend fun inserer(compte: Compte) = dao.inserer(compte)
    suspend fun modifier(compte: Compte) = dao.modifier(compte)
    suspend fun supprimer(compte: Compte) = dao.supprimer(compte)
}

class RevenuRepository(private val dao: RevenuDao) {
    val revenus: Flow<List<Revenu>> = dao.obtenirTous()

    suspend fun inserer(revenu: Revenu) = dao.inserer(revenu)
    suspend fun modifier(revenu: Revenu) = dao.modifier(revenu)
    suspend fun supprimer(revenu: Revenu) = dao.supprimer(revenu)
}

class DepenseRepository(private val dao: DepenseDao) {
    val depenses: Flow<List<Depense>> = dao.obtenirTous()

    suspend fun inserer(depense: Depense) = dao.inserer(depense)
    suspend fun modifier(depense: Depense) = dao.modifier(depense)
    suspend fun supprimer(depense: Depense) = dao.supprimer(depense)
}

class BudgetRepository(private val dao: BudgetDao) {
    val budgets: Flow<List<Budget>> = dao.obtenirTous()

    suspend fun inserer(budget: Budget) = dao.inserer(budget)
    suspend fun modifier(budget: Budget) = dao.modifier(budget)
}

class ConversionRepository(private val dbHelper: ConversionDbHelper, private val api: DeviseApi) {

    suspend fun obtenirTaux(de: String, vers: String): TauxReponse = api.obtenirTaux(de, vers)

    fun obtenirHistorique(): List<Conversion> = dbHelper.obtenirConversions()

    fun ajouterConversion(de: String, vers: String, montant: Double, resultat: Double, taux: Double) {
        dbHelper.insererConversion(de, vers, montant, resultat, taux)
    }

    fun effacerHistorique() = dbHelper.toutSupprimer()
}
