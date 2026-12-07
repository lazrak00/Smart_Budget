package com.example.smartbudget.ui.ecrans

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartbudget.categoriesRevenu
import com.example.smartbudget.choisirDate
import com.example.smartbudget.data.Revenu
import com.example.smartbudget.formatDate
import com.example.smartbudget.ui.EnTete
import com.example.smartbudget.ui.Etiquette
import com.example.smartbudget.ui.ListeChoix
import com.example.smartbudget.ui.theme.Encre
import com.example.smartbudget.ui.theme.Gris
import com.example.smartbudget.ui.theme.Terre
import com.example.smartbudget.viewmodel.OperationViewModel

@Composable
fun AjoutRevenuScreen(idRevenu: Int, onRetour: () -> Unit) {
    val vm: OperationViewModel = viewModel()
    val context = LocalContext.current
    val comptes by vm.comptes.collectAsState(initial = emptyList())

    var montant by remember { mutableStateOf("") }
    var date by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var categorie by remember { mutableStateOf(categoriesRevenu[0]) }
    var compteId by remember { mutableIntStateOf(0) }
    var description by remember { mutableStateOf("") }
    var ancien by remember { mutableStateOf<Revenu?>(null) }

    LaunchedEffect(idRevenu) {
        if (idRevenu != 0) {
            val r = vm.getRevenu(idRevenu)
            if (r != null) {
                ancien = r
                montant = r.montant.toString()
                date = r.date
                categorie = r.categorie
                compteId = r.compteId
                description = r.description
            }
        }
    }

    val compteChoisi = comptes.find { it.id == compteId } ?: comptes.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        EnTete(if (idRevenu == 0) "Nouveau revenu" else "Modifier le revenu", onRetour)

        if (comptes.isEmpty()) {
            Text(text = "Créez d'abord un compte dans « Mes comptes ».", color = Gris)
        } else {
            OutlinedTextField(
                value = montant,
                onValueChange = { montant = it },
                label = { Text("Montant (DH)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))

            ListeChoix("Catégorie", categoriesRevenu, categorie) { index ->
                categorie = categoriesRevenu[index]
            }
            Spacer(modifier = Modifier.height(14.dp))

            ListeChoix("Compte", comptes.map { it.nom }, compteChoisi?.nom ?: "") { index ->
                compteId = comptes[index].id
            }
            Spacer(modifier = Modifier.height(14.dp))

            Etiquette("Date")
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedButton(
                onClick = { choisirDate(context, date) { date = it } },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = formatDate(date), color = Encre)
            }
            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description (optionnel)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    val valeur = montant.replace(",", ".").toDoubleOrNull()
                    if (valeur == null || valeur <= 0) {
                        Toast.makeText(context, "Entrez un montant valide", Toast.LENGTH_SHORT).show()
                    } else if (compteChoisi == null) {
                        Toast.makeText(context, "Choisissez un compte", Toast.LENGTH_SHORT).show()
                    } else {
                        val revenu = Revenu(
                            id = idRevenu,
                            montant = valeur,
                            date = date,
                            categorie = categorie,
                            compteId = compteChoisi.id,
                            description = description.trim()
                        )
                        vm.enregistrerRevenu(revenu)
                        Toast.makeText(context, "Revenu enregistré", Toast.LENGTH_SHORT).show()
                        onRetour()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Enregistrer")
            }

            val a = ancien
            if (a != null) {
                TextButton(
                    onClick = {
                        vm.supprimerRevenu(a)
                        Toast.makeText(context, "Revenu supprimé", Toast.LENGTH_SHORT).show()
                        onRetour()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Supprimer ce revenu", color = Terre)
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}
