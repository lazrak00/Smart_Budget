package com.example.smartbudget.ui.ecrans

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartbudget.categoriesDepense
import com.example.smartbudget.choisirDate
import com.example.smartbudget.data.Depense
import com.example.smartbudget.formatDate
import com.example.smartbudget.sauverPhoto
import com.example.smartbudget.ui.EnTete
import com.example.smartbudget.ui.Etiquette
import com.example.smartbudget.ui.ListeChoix
import com.example.smartbudget.ui.theme.Encre
import com.example.smartbudget.ui.theme.Gris
import com.example.smartbudget.ui.theme.Terre
import com.example.smartbudget.viewmodel.OperationViewModel

@Composable
fun AjoutDepenseScreen(idDepense: Int, onRetour: () -> Unit) {
    val vm: OperationViewModel = viewModel()
    val context = LocalContext.current
    val comptes by vm.comptes.collectAsState(initial = emptyList())
    val depenses by vm.depenses.collectAsState(initial = emptyList())
    val budgets by vm.budgets.collectAsState(initial = emptyList())

    var montant by remember { mutableStateOf("") }
    var date by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var categorie by remember { mutableStateOf(categoriesDepense[0]) }
    var compteId by remember { mutableIntStateOf(0) }
    var description by remember { mutableStateOf("") }
    var photo by remember { mutableStateOf<String?>(null) }
    var ancienne by remember { mutableStateOf<Depense?>(null) }

    LaunchedEffect(idDepense) {
        if (idDepense != 0) {
            val d = vm.getDepense(idDepense)
            if (d != null) {
                ancienne = d
                montant = d.montant.toString()
                date = d.date
                categorie = d.categorie
                compteId = d.compteId
                description = d.description
                photo = d.photo
            }
        }
    }

    val lanceurPhoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            photo = sauverPhoto(context, bitmap)
        }
    }

    val lanceurPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { accepte ->
        if (accepte) {
            lanceurPhoto.launch(null)
        } else {
            Toast.makeText(context, "Permission caméra refusée, pas de photo possible", Toast.LENGTH_LONG).show()
        }
    }

    val compteChoisi = comptes.find { it.id == compteId } ?: comptes.firstOrNull()
    val image = remember(photo) {
        val chemin = photo
        if (chemin != null) BitmapFactory.decodeFile(chemin) else null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        EnTete(if (idDepense == 0) "Nouvelle dépense" else "Modifier la dépense", onRetour)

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

            ListeChoix("Catégorie", categoriesDepense, categorie) { index ->
                categorie = categoriesDepense[index]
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
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))

            Etiquette("Justificatif")
            Spacer(modifier = Modifier.height(4.dp))
            if (image != null) {
                Image(
                    bitmap = image.asImageBitmap(),
                    contentDescription = "Photo du justificatif",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                TextButton(onClick = { photo = null }) {
                    Text("Retirer la photo", color = Terre)
                }
            }
            OutlinedButton(
                onClick = {
                    val permission = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    if (permission == PackageManager.PERMISSION_GRANTED) {
                        lanceurPhoto.launch(null)
                    } else {
                        lanceurPermission.launch(Manifest.permission.CAMERA)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = if (image == null) "Prendre une photo" else "Reprendre la photo", color = Encre)
            }
            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    val valeur = montant.replace(",", ".").toDoubleOrNull()
                    if (valeur == null || valeur <= 0) {
                        Toast.makeText(context, "Entrez un montant valide", Toast.LENGTH_SHORT).show()
                    } else if (compteChoisi == null) {
                        Toast.makeText(context, "Choisissez un compte", Toast.LENGTH_SHORT).show()
                    } else {
                        val depense = Depense(
                            id = idDepense,
                            montant = valeur,
                            date = date,
                            categorie = categorie,
                            compteId = compteChoisi.id,
                            description = description.trim(),
                            photo = photo
                        )
                        vm.enregistrerDepense(depense)

                        val alerte = vm.verifierBudget(depense, depenses, budgets)
                        if (alerte != null) {
                            Toast.makeText(context, alerte, Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "Dépense enregistrée", Toast.LENGTH_SHORT).show()
                        }
                        onRetour()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Enregistrer")
            }

            val a = ancienne
            if (a != null) {
                TextButton(
                    onClick = {
                        vm.supprimerDepense(a)
                        Toast.makeText(context, "Dépense supprimée", Toast.LENGTH_SHORT).show()
                        onRetour()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Supprimer cette dépense", color = Terre)
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}
