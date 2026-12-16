package com.example.smartbudget.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartbudget.devises
import com.example.smartbudget.formatDate
import com.example.smartbudget.viewmodel.ConvertisseurViewModel

@Composable
fun ConvertisseurScreen(onRetour: () -> Unit) {
    val vm: ConvertisseurViewModel = viewModel()
    val resultat by vm.resultat.collectAsStateWithLifecycle()
    val erreur by vm.erreur.collectAsStateWithLifecycle()
    val chargement by vm.chargement.collectAsStateWithLifecycle()
    val historique by vm.historique.collectAsStateWithLifecycle()

    var de by remember { mutableStateOf("MAD") }
    var vers by remember { mutableStateOf("EUR") }
    var montant by remember { mutableStateOf("100") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TitreEcran("Convertisseur de devises", "Taux récents de Frankfurter")
                TextButton(onClick = onRetour) { Text("Retour") }
            }
        }
        item {
            Carte {
                OutlinedTextField(
                    value = montant,
                    onValueChange = { montant = it },
                    label = { Text("Montant") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BoutonChoix(
                        text = "De : $de",
                        options = devises,
                        onChoix = { index -> de = devises[index] },
                        modifier = Modifier.weight(1f)
                    )
                    BoutonChoix(
                        text = "Vers : $vers",
                        options = devises,
                        onChoix = { index -> vers = devises[index] },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedButton(
                    onClick = {
                        val ancien = de
                        de = vers
                        vers = ancien
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Inverser les devises")
                }
                Button(
                    onClick = { vm.convertir(de, vers, montant) },
                    enabled = !chargement,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Convertir")
                }
                if (chargement) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                if (erreur.isNotBlank()) {
                    Text(erreur, color = MaterialTheme.colorScheme.error)
                }
                val conversion = resultat
                if (conversion != null) {
                    HorizontalDivider()
                    Text("Montant converti", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        String.format("%.2f", conversion.resultat) + " " + conversion.deviseVers,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("Taux : 1 ${conversion.deviseDe} = ${conversion.taux} ${conversion.deviseVers}")
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Conversions précédentes", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = { vm.effacerHistorique() }) { Text("Effacer") }
            }
        }
        if (historique.isEmpty()) {
            item { Text("Aucune conversion enregistrée.") }
        }
        items(historique) { element ->
            Carte {
                Text("${element.montant} ${element.deviseDe} → " + String.format("%.2f", element.resultat) + " ${element.deviseVers}")
                Text("Taux : ${element.taux}", style = MaterialTheme.typography.bodySmall)
                Text(formatDate(element.date), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
