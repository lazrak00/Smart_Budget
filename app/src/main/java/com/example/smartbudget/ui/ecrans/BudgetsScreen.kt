package com.example.smartbudget.ui.ecrans

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartbudget.categoriesDepense
import com.example.smartbudget.data.Budget
import com.example.smartbudget.formatMontant
import com.example.smartbudget.moisActuel
import com.example.smartbudget.moisDecale
import com.example.smartbudget.nomMois
import com.example.smartbudget.nomMoisCourt
import com.example.smartbudget.ui.BarreProgression
import com.example.smartbudget.ui.EnTete
import com.example.smartbudget.ui.Etiquette
import com.example.smartbudget.ui.ListeChoix
import com.example.smartbudget.ui.theme.Encre
import com.example.smartbudget.ui.theme.Gris
import com.example.smartbudget.ui.theme.Ligne
import com.example.smartbudget.ui.theme.Moutarde
import com.example.smartbudget.ui.theme.Terre
import com.example.smartbudget.ui.theme.Vert
import com.example.smartbudget.viewmodel.BudgetViewModel

@Composable
fun BudgetsScreen() {
    val vm: BudgetViewModel = viewModel()
    val budgets by vm.budgets.collectAsState(initial = emptyList())
    val depenses by vm.depenses.collectAsState(initial = emptyList())

    var mois by remember { mutableStateOf(moisActuel()) }
    var afficherDialogue by remember { mutableStateOf(false) }
    var budgetChoisi by remember { mutableStateOf<Budget?>(null) }

    val global = vm.budgetGlobal(budgets, mois)
    val parCategorie = vm.budgetsDuMois(budgets, mois)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        EnTete("Budgets")

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { mois = moisDecale(mois, -1) }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Mois précédent", tint = Encre)
            }
            Text(
                text = nomMois(mois),
                style = MaterialTheme.typography.titleMedium,
                color = Encre,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { mois = moisDecale(mois, 1) }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Mois suivant", tint = Encre)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Etiquette("Budget global du mois")
        Spacer(modifier = Modifier.height(6.dp))
        if (global == null) {
            Text(text = "Pas encore défini.", color = Gris, fontSize = 14.sp)
        } else {
            CarteBudget(global, vm.depense(depenses, mois, "Global")) {
                budgetChoisi = global
                afficherDialogue = true
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Etiquette("Par catégorie")
        Spacer(modifier = Modifier.height(6.dp))
        if (parCategorie.isEmpty()) {
            Text(text = "Aucune limite par catégorie pour ce mois.", color = Gris, fontSize = 14.sp)
        }
        for (b in parCategorie) {
            CarteBudget(b, vm.depense(depenses, mois, b.categorie)) {
                budgetChoisi = b
                afficherDialogue = true
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = {
                budgetChoisi = null
                afficherDialogue = true
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("+ Définir un budget")
        }

        Spacer(modifier = Modifier.height(24.dp))
        Etiquette("Évolution sur 6 mois (budget global)")
        Spacer(modifier = Modifier.height(8.dp))
        for (i in 5 downTo 0) {
            val m = moisDecale(mois, -i)
            val b = vm.budgetGlobal(budgets, m)
            val depense = vm.depense(depenses, m, "Global")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = nomMoisCourt(m), color = Gris, fontSize = 13.sp, modifier = Modifier.width(48.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (b != null) {
                        val fraction = (depense / b.limite).toFloat()
                        BarreProgression(fraction, couleurBudget(fraction))
                    } else {
                        Text(text = "pas de budget", color = Gris, fontSize = 12.sp)
                    }
                }
                Text(
                    text = formatMontant(depense),
                    color = Encre,
                    fontSize = 13.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(110.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }

    if (afficherDialogue) {
        DialogueBudget(
            budget = budgetChoisi,
            mois = mois,
            onFermer = { afficherDialogue = false },
            onEnregistrer = { categorie, limite ->
                vm.enregistrer(mois, categorie, limite, budgets)
                afficherDialogue = false
            },
            onSupprimer = { b ->
                vm.supprimer(b)
                afficherDialogue = false
            }
        )
    }
}

fun couleurBudget(fraction: Float): Color {
    if (fraction > 1f) return Terre
    if (fraction >= 0.8f) return Moutarde
    return Vert
}

@Composable
fun CarteBudget(budget: Budget, depense: Double, onClick: () -> Unit) {
    val fraction = (depense / budget.limite).toFloat()
    val reste = budget.limite - depense

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Ligne, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = if (budget.categorie == "Global") "Tout le mois" else budget.categorie,
                color = Encre,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Text(text = (fraction * 100).toInt().toString() + " %", color = couleurBudget(fraction), fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        BarreProgression(fraction, couleurBudget(fraction))
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Dépensé " + formatMontant(depense) + " sur " + formatMontant(budget.limite),
            color = Gris,
            fontSize = 13.sp
        )
        if (reste < 0) {
            Text(text = "Dépassement de " + formatMontant(-reste), color = Terre, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        } else {
            Text(text = "Reste " + formatMontant(reste), color = Vert, fontSize = 13.sp)
        }
    }
}

@Composable
fun DialogueBudget(
    budget: Budget?,
    mois: String,
    onFermer: () -> Unit,
    onEnregistrer: (String, Double) -> Unit,
    onSupprimer: (Budget) -> Unit
) {
    val choix = listOf("Global") + categoriesDepense
    var categorie by remember { mutableStateOf(budget?.categorie ?: "Global") }
    var limite by remember { mutableStateOf(if (budget != null) budget.limite.toString() else "") }
    var erreur by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onFermer,
        title = { Text("Budget · " + nomMois(mois)) },
        text = {
            Column {
                if (budget == null) {
                    ListeChoix("Catégorie", choix, categorie) { index -> categorie = choix[index] }
                    Spacer(modifier = Modifier.height(10.dp))
                } else {
                    Text(text = "Catégorie : " + budget.categorie, color = Encre)
                    Spacer(modifier = Modifier.height(10.dp))
                }
                OutlinedTextField(
                    value = limite,
                    onValueChange = { limite = it },
                    label = { Text("Limite (DH)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                if (erreur.isNotEmpty()) {
                    Text(text = erreur, color = Terre, fontSize = 13.sp)
                }
                if (budget != null) {
                    TextButton(onClick = { onSupprimer(budget) }) {
                        Text("Supprimer ce budget", color = Terre)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val valeur = limite.replace(",", ".").toDoubleOrNull()
                if (valeur == null || valeur <= 0) {
                    erreur = "Entrez une limite valide"
                } else {
                    onEnregistrer(categorie, valeur)
                }
            }) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onFermer) {
                Text("Annuler")
            }
        }
    )
}
