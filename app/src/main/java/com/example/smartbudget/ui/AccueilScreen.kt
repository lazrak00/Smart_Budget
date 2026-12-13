package com.example.smartbudget.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartbudget.cleMois
import com.example.smartbudget.formatDate
import com.example.smartbudget.formatMontant
import com.example.smartbudget.listeOperations
import com.example.smartbudget.moisActuel
import com.example.smartbudget.viewmodel.CompteViewModel
import com.example.smartbudget.viewmodel.OperationViewModel

@Composable
fun AccueilScreen(
    onAjouterRevenu: () -> Unit,
    onAjouterDepense: () -> Unit,
    onOuvrirStatistiques: () -> Unit
) {
    val compteVm: CompteViewModel = viewModel()
    val vm: OperationViewModel = viewModel()

    val comptes by compteVm.comptes.collectAsState(initial = emptyList())
    val revenus by vm.revenus.collectAsState(initial = emptyList())
    val depenses by vm.depenses.collectAsState(initial = emptyList())
    val budgets by vm.budgets.collectAsState(initial = emptyList())

    val mois = moisActuel()
    val totalRevenus = revenus.filter { cleMois(it.date) == mois }.sumOf { it.montant }
    val totalDepenses = depenses.filter { cleMois(it.date) == mois }.sumOf { it.montant }
    val solde = comptes.sumOf { compteVm.solde(it) }
    val budget = budgets.find { it.mois == mois && it.categorie == null }
    val recentes = listeOperations(revenus, depenses).take(5)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TitreEcran("Bonjour !", "Voici le résumé de votre argent")
        }
        item {
            Carte {
                Text("Solde total", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    formatMontant(solde),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("Sur ${comptes.size} compte(s)", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Carte(Modifier.weight(1f)) {
                    Text("Revenus du mois", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatMontant(totalRevenus), color = MaterialTheme.colorScheme.primary)
                }
                Carte(Modifier.weight(1f)) {
                    Text("Dépenses du mois", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatMontant(totalDepenses), color = MaterialTheme.colorScheme.error)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onAjouterRevenu, modifier = Modifier.weight(1f)) { Text("+ Revenu") }
                OutlinedButton(onClick = onAjouterDepense, modifier = Modifier.weight(1f)) { Text("- Dépense") }
            }
        }
        item {
            Carte {
                Text("Budget du mois", style = MaterialTheme.typography.titleMedium)
                if (budget == null) {
                    Text("Pas encore de budget pour ce mois.")
                } else {
                    var reste = budget.limite - totalDepenses
                    if (reste < 0) reste = 0.0
                    var progression = (totalDepenses / budget.limite).toFloat()
                    if (progression > 1f) progression = 1f

                    Text("Limite : ${formatMontant(budget.limite)}")
                    Text("Dépensé : ${formatMontant(totalDepenses)}")
                    Text("Reste : ${formatMontant(reste)}")
                    LinearProgressIndicator(progress = { progression }, modifier = Modifier.fillMaxWidth())
                    if (totalDepenses > budget.limite) {
                        Text("Vous avez dépassé votre budget du mois !", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
        item {
            Carte {
                Text("Comptes", style = MaterialTheme.typography.titleMedium)
                if (comptes.isEmpty()) {
                    Text("Ajoutez un compte pour commencer à suivre votre argent.")
                } else {
                    for (ligne in comptes) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(ligne.compte.nom)
                            Text(formatMontant(compteVm.solde(ligne)), color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Activité récente", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onOuvrirStatistiques) { Text("Statistiques") }
            }
        }
        if (recentes.isEmpty()) {
            item { Text("Vos opérations apparaîtront ici.") }
        } else {
            items(recentes) { op ->
                Carte {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(if (op.description.isBlank()) op.categorie else op.description)
                            Text(formatDate(op.date), style = MaterialTheme.typography.bodySmall)
                        }
                        if (op.type == "REVENU") {
                            Text("+" + formatMontant(op.montant), color = MaterialTheme.colorScheme.primary)
                        } else {
                            Text("-" + formatMontant(op.montant), color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}
