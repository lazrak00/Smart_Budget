package com.example.smartbudget.ui.ecrans

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartbudget.formatMontant
import com.example.smartbudget.moisActuel
import com.example.smartbudget.nomMois
import com.example.smartbudget.ui.BarreProgression
import com.example.smartbudget.ui.Etiquette
import com.example.smartbudget.ui.LigneOperation
import com.example.smartbudget.ui.theme.Creme
import com.example.smartbudget.ui.theme.Encre
import com.example.smartbudget.ui.theme.Gris
import com.example.smartbudget.ui.theme.Ligne
import com.example.smartbudget.ui.theme.Moutarde
import com.example.smartbudget.ui.theme.Terre
import com.example.smartbudget.ui.theme.Vert
import com.example.smartbudget.viewmodel.BudgetViewModel
import com.example.smartbudget.viewmodel.OperationViewModel
import com.example.smartbudget.viewmodel.StatsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AccueilScreen(onOuvrir: (String) -> Unit) {
    val statsVm: StatsViewModel = viewModel()
    val operationVm: OperationViewModel = viewModel()
    val budgetVm: BudgetViewModel = viewModel()

    val comptes by statsVm.comptes.collectAsState(initial = emptyList())
    val revenus by statsVm.revenus.collectAsState(initial = emptyList())
    val depenses by statsVm.depenses.collectAsState(initial = emptyList())
    val budgets by budgetVm.budgets.collectAsState(initial = emptyList())

    val mois = moisActuel()
    val solde = statsVm.soldeGlobal(comptes, revenus, depenses)
    val revenusMois = statsVm.totalRevenus(revenus, mois)
    val depensesMois = statsVm.totalDepenses(depenses, mois)
    val budgetGlobal = budgetVm.budgetGlobal(budgets, mois)
    val dernieres = operationVm.toutesOperations(revenus, depenses).take(5)

    val aujourdhui = SimpleDateFormat("EEEE d MMMM", Locale.FRANCE).format(Date())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(text = aujourdhui.replaceFirstChar { it.uppercase() }, color = Gris, fontSize = 14.sp)
        Text(text = "Mon budget", style = MaterialTheme.typography.headlineMedium, color = Encre)

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Vert, RoundedCornerShape(14.dp))
                .padding(20.dp)
        ) {
            Text(text = "Solde total", color = Creme.copy(alpha = 0.8f), fontSize = 13.sp)
            Text(
                text = formatMontant(solde),
                color = Creme,
                fontSize = 32.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Entrées ce mois", color = Creme.copy(alpha = 0.7f), fontSize = 12.sp)
                    Text(text = "+ " + formatMontant(revenusMois), color = Creme, fontWeight = FontWeight.SemiBold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Sorties ce mois", color = Creme.copy(alpha = 0.7f), fontSize = 12.sp)
                    Text(text = "− " + formatMontant(depensesMois), color = Creme, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (comptes.isEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Moutarde, RoundedCornerShape(10.dp))
                    .clickable { onOuvrir("comptes") }
                    .padding(14.dp)
            ) {
                Text(text = "Vous n'avez pas encore de compte.", color = Encre, fontWeight = FontWeight.SemiBold)
                Text(text = "Appuyez ici pour créer votre premier compte.", color = Gris, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        Etiquette("Raccourcis")
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Raccourci("+ Revenu", Modifier.weight(1f)) { onOuvrir("revenu") }
            Raccourci("+ Dépense", Modifier.weight(1f)) { onOuvrir("depense") }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Raccourci("Mes comptes", Modifier.weight(1f)) { onOuvrir("comptes") }
            Raccourci("Convertir", Modifier.weight(1f)) { onOuvrir("convertisseur") }
        }

        Spacer(modifier = Modifier.height(22.dp))
        Etiquette("Budget de " + nomMois(mois))
        Spacer(modifier = Modifier.height(8.dp))
        if (budgetGlobal == null) {
            Text(
                text = "Aucun budget global pour ce mois. Allez dans l'onglet Budgets pour en définir un.",
                color = Gris,
                fontSize = 14.sp
            )
        } else {
            val fraction = (depensesMois / budgetGlobal.limite).toFloat()
            val couleur = couleurBudget(fraction)
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(text = formatMontant(depensesMois), color = Encre, fontWeight = FontWeight.SemiBold)
                Text(text = " / " + formatMontant(budgetGlobal.limite), color = Gris)
            }
            Spacer(modifier = Modifier.height(6.dp))
            BarreProgression(fraction, couleur)
            Spacer(modifier = Modifier.height(4.dp))
            if (depensesMois > budgetGlobal.limite) {
                Text(
                    text = "Budget dépassé de " + formatMontant(depensesMois - budgetGlobal.limite),
                    color = Terre,
                    fontSize = 13.sp
                )
            } else {
                Text(
                    text = "Il reste " + formatMontant(budgetGlobal.limite - depensesMois),
                    color = Gris,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.weight(1f)) {
                Etiquette("Dernières opérations")
            }
            TextButton(onClick = { onOuvrir("historique") }) {
                Text(text = "Tout voir", color = Vert)
            }
        }
        if (dernieres.isEmpty()) {
            Text(text = "Rien pour l'instant.", color = Gris, fontSize = 14.sp)
        }
        for (op in dernieres) {
            val compte = comptes.find { it.id == op.compteId }
            LigneOperation(op, if (compte != null) compte.nom else "?", onClick = {})
        }
    }
}

@Composable
fun Raccourci(texte: String, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .border(1.dp, Ligne, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = texte, color = Encre, fontWeight = FontWeight.Medium)
    }
}
