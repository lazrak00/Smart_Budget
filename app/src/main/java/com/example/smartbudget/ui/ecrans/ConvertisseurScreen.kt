package com.example.smartbudget.ui.ecrans

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartbudget.devises
import com.example.smartbudget.formatDate
import com.example.smartbudget.ui.EnTete
import com.example.smartbudget.ui.Etiquette
import com.example.smartbudget.ui.ListeChoix
import com.example.smartbudget.ui.theme.Creme
import com.example.smartbudget.ui.theme.Encre
import com.example.smartbudget.ui.theme.Gris
import com.example.smartbudget.ui.theme.Ligne
import com.example.smartbudget.ui.theme.Terre
import com.example.smartbudget.ui.theme.Vert
import com.example.smartbudget.viewmodel.ConvertisseurViewModel
import java.util.Locale

@Composable
fun ConvertisseurScreen(onRetour: () -> Unit) {
    val vm: ConvertisseurViewModel = viewModel()

    var montant by remember { mutableStateOf("") }
    var de by remember { mutableStateOf("MAD") }
    var vers by remember { mutableStateOf("EUR") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        EnTete("Convertisseur", onRetour)

        OutlinedTextField(
            value = montant,
            onValueChange = { montant = it },
            label = { Text("Montant") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Box(modifier = Modifier.weight(1f)) {
                ListeChoix("De", devises, de) { index -> de = devises[index] }
            }
            TextButton(onClick = {
                val temp = de
                de = vers
                vers = temp
            }) {
                Text(text = "⇄", fontSize = 20.sp, color = Vert)
            }
            Box(modifier = Modifier.weight(1f)) {
                ListeChoix("Vers", devises, vers) { index -> vers = devises[index] }
            }
        }
        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = { vm.convertir(montant, de, vers) },
            enabled = !vm.chargement,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Convertir")
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (vm.chargement) {
            CircularProgressIndicator(color = Vert, modifier = Modifier.size(28.dp))
        }

        if (vm.erreur.isNotEmpty()) {
            Text(text = vm.erreur, color = Terre, fontSize = 14.sp)
        }

        val resultat = vm.resultat
        if (resultat != null && vm.erreur.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Vert, RoundedCornerShape(14.dp))
                    .padding(18.dp)
            ) {
                Text(text = "Résultat", color = Creme.copy(alpha = 0.8f), fontSize = 13.sp)
                Text(
                    text = String.format(Locale.FRANCE, "%,.2f", resultat) + " " + vers,
                    color = Creme,
                    fontSize = 28.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Taux utilisé : 1 " + de + " = " + vm.taux + " " + vers + " (" + vm.dateTaux + ")",
                    color = Creme.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.weight(1f)) {
                Etiquette("Historique des conversions")
            }
            if (vm.historique.isNotEmpty()) {
                TextButton(onClick = { vm.effacerHistorique() }) {
                    Text("Effacer", color = Terre)
                }
            }
        }
        if (vm.historique.isEmpty()) {
            Text(text = "Aucune conversion pour l'instant.", color = Gris, fontSize = 14.sp)
        }
        for (c in vm.historique) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = String.format(Locale.FRANCE, "%.2f", c.montant) + " " + c.de + " → " + c.vers,
                        color = Encre,
                        fontSize = 14.sp
                    )
                    Text(text = formatDate(c.date) + " · taux " + c.taux, color = Gris, fontSize = 12.sp)
                }
                Text(
                    text = String.format(Locale.FRANCE, "%.2f", c.resultat) + " " + c.vers,
                    color = Vert,
                    fontWeight = FontWeight.SemiBold
                )
            }
            HorizontalDivider(color = Ligne)
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}
