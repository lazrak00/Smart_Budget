package com.example.smartbudget.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartbudget.categoriesDepense
import com.example.smartbudget.derniersMois
import com.example.smartbudget.formatMontant
import com.example.smartbudget.lireMontant
import com.example.smartbudget.moisActuel
import com.example.smartbudget.viewmodel.BudgetViewModel

@Composable
fun BudgetScreen() {
    val vm: BudgetViewModel = viewModel()
    val budgets by vm.budgets.collectAsState(initial = emptyList())
    val depenses by vm.depenses.collectAsState(initial = emptyList())

    var montantGlobal by remember { mutableStateOf("") }
    var montantCategorie by remember { mutableStateOf("") }
    var categorieChoisie by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf("") }
    var estErreur by remember { mutableStateOf(false) }

    val mois = moisActuel()
    val budgetsDuMois = budgets.filter { it.mois == mois }
    val budgetGlobal = budgetsDuMois.find { it.categorie == null }
    val depense = vm.depense(depenses, null)

    val lanceurPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { accepte ->
        message = if (accepte) "Notifications activées." else "Permission de notification refusée."
        estErreur = !accepte
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { TitreEcran("Mon budget", "Fixez des limites et suivez vos dépenses") }
        item {
            Carte {
                Text("Budget global du mois", style = MaterialTheme.typography.titleMedium)
                Text("Dépensé ce mois : ${formatMontant(depense)}")
                if (budgetGlobal != null) {
                    var progression = (depense / budgetGlobal.limite).toFloat()
                    if (progression > 1f) progression = 1f
                    var reste = budgetGlobal.limite - depense
                    if (reste < 0) reste = 0.0

                    Text("Limite : ${formatMontant(budgetGlobal.limite)}")
                    LinearProgressIndicator(progress = { progression }, modifier = Modifier.fillMaxWidth())
                    Text("Reste : ${formatMontant(reste)}")
                }
                OutlinedTextField(
                    value = montantGlobal,
                    onValueChange = { montantGlobal = it },
                    label = { Text("Nouvelle limite (DH)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(onClick = {
                    val valeur = lireMontant(montantGlobal)
                    if (valeur == null || valeur <= 0) {
                        message = "Entrez un budget valide."
                        estErreur = true
                    } else {
                        vm.enregistrerBudget(null, valeur, budgets)
                        montantGlobal = ""
                        message = "Budget global enregistré."
                        estErreur = false
                    }
                }) {
                    Text("Enregistrer le budget global")
                }
            }
        }
        item {
            Carte {
                Text("Budget par catégorie", style = MaterialTheme.typography.titleMedium)
                ChampChoix(
                    label = "Catégorie de dépense",
                    value = categorieChoisie ?: "Choisir une catégorie",
                    options = categoriesDepense,
                    onChoix = { index -> categorieChoisie = categoriesDepense[index] }
                )
                OutlinedTextField(
                    value = montantCategorie,
                    onValueChange = { montantCategorie = it },
                    label = { Text("Limite de la catégorie (DH)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(onClick = {
                    val valeur = lireMontant(montantCategorie)
                    if (categorieChoisie == null || valeur == null || valeur <= 0) {
                        message = "Choisissez une catégorie et entrez une limite valide."
                        estErreur = true
                    } else {
                        vm.enregistrerBudget(categorieChoisie, valeur, budgets)
                        montantCategorie = ""
                        message = "Budget de la catégorie enregistré."
                        estErreur = false
                    }
                }) {
                    Text("Enregistrer le budget de la catégorie")
                }
            }
        }
        item {
            OutlinedButton(
                onClick = {
                    if (Build.VERSION.SDK_INT >= 33) {
                        lanceurPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        message = "Les notifications sont déjà autorisées sur cette version d'Android."
                        estErreur = false
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Activer les notifications de budget")
            }
        }
        if (message.isNotBlank()) {
            item {
                Text(message, color = if (estErreur) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
            }
        }
        item { Text("Limites enregistrées", style = MaterialTheme.typography.titleMedium) }
        items(budgetsDuMois) { budget ->
            val nom = budget.categorie ?: "Total du mois"
            val depenseCategorie = vm.depense(depenses, budget.categorie)
            var progression = (depenseCategorie / budget.limite).toFloat()
            if (progression > 1f) progression = 1f
            var reste = budget.limite - depenseCategorie
            if (reste < 0) reste = 0.0

            Carte {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(nom)
                    Text(formatMontant(budget.limite), color = MaterialTheme.colorScheme.primary)
                }
                Text("Dépensé : ${formatMontant(depenseCategorie)}")
                LinearProgressIndicator(progress = { progression }, modifier = Modifier.fillMaxWidth())
                Text("Reste : ${formatMontant(reste)}")
                if (depenseCategorie > budget.limite) {
                    Text("Budget dépassé !", color = MaterialTheme.colorScheme.error)
                }
            }
        }
        item {
            Carte {
                Text("Évolution du budget global", style = MaterialTheme.typography.titleMedium)
                for (m in derniersMois(6)) {
                    val budgetMois = budgets.find { it.mois == m && it.categorie == null }
                    val depenseMois = vm.depenseDuMois(depenses, m)

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(m)
                        if (budgetMois == null) {
                            Text(formatMontant(depenseMois) + " / pas de budget", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else if (depenseMois > budgetMois.limite) {
                            Text(formatMontant(depenseMois) + " / " + formatMontant(budgetMois.limite), color = MaterialTheme.colorScheme.error)
                        } else {
                            Text(formatMontant(depenseMois) + " / " + formatMontant(budgetMois.limite))
                        }
                    }
                    if (budgetMois != null) {
                        var progression = (depenseMois / budgetMois.limite).toFloat()
                        if (progression > 1f) progression = 1f
                        LinearProgressIndicator(progress = { progression }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}
