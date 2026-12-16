package com.example.smartbudget.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbudget.data.Conversion
import com.example.smartbudget.data.ConversionDbHelper
import com.example.smartbudget.data.ConversionRepository
import com.example.smartbudget.data.RetrofitClient
import com.example.smartbudget.lireMontant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ConvertisseurViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ConversionRepository(ConversionDbHelper(application), RetrofitClient.api)

    private val _resultat = MutableStateFlow<Conversion?>(null)
    val resultat = _resultat.asStateFlow()

    private val _erreur = MutableStateFlow("")
    val erreur = _erreur.asStateFlow()

    private val _chargement = MutableStateFlow(false)
    val chargement = _chargement.asStateFlow()

    private val _historique = MutableStateFlow(repository.obtenirHistorique())
    val historique = _historique.asStateFlow()

    fun convertir(de: String, vers: String, montantTexte: String) {
        val montant = lireMontant(montantTexte)
        if (montant == null || montant <= 0) {
            _erreur.value = "Entrez un montant valide."
            return
        }
        if (de == vers) {
            _erreur.value = "Choisissez deux devises différentes."
            return
        }

        _erreur.value = ""
        _chargement.value = true
        viewModelScope.launch {
            try {
                val reponse = repository.obtenirTaux(de, vers)
                val converti = montant * reponse.rate
                _resultat.value = Conversion(0, de, vers, montant, converti, reponse.rate, System.currentTimeMillis())
                repository.ajouterConversion(de, vers, montant, converti, reponse.rate)
                _historique.value = repository.obtenirHistorique()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _erreur.value = "Impossible de récupérer le taux. Vérifiez votre connexion internet."
            }
            _chargement.value = false
        }
    }

    fun effacerHistorique() {
        repository.effacerHistorique()
        _historique.value = repository.obtenirHistorique()
    }
}
