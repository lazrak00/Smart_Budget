package com.example.smartbudget.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.fragment.compose.AndroidFragment
import com.example.smartbudget.ui.ecrans.AccueilScreen
import com.example.smartbudget.ui.ecrans.AjoutDepenseScreen
import com.example.smartbudget.ui.ecrans.AjoutRevenuScreen
import com.example.smartbudget.ui.ecrans.BudgetsScreen
import com.example.smartbudget.ui.ecrans.ComptesScreen
import com.example.smartbudget.ui.ecrans.ConvertisseurScreen
import com.example.smartbudget.ui.ecrans.HistoriqueScreen

@Composable
fun App(onExporter: (List<String>, (Int) -> Unit, (String) -> Unit) -> Unit) {
    var ecran by rememberSaveable { mutableStateOf("accueil") }
    var retour by rememberSaveable { mutableStateOf("accueil") }
    var idOperation by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(enabled = ecran != "accueil") {
        if (ecran == "revenu" || ecran == "depense" || ecran == "comptes" || ecran == "convertisseur") {
            ecran = retour
        } else {
            ecran = "accueil"
        }
    }

    Scaffold(
        bottomBar = {
            BarreNavigation(ecran) { choix -> ecran = choix }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (ecran) {
                "accueil" -> AccueilScreen(onOuvrir = { nouvelEcran ->
                    idOperation = 0
                    retour = "accueil"
                    ecran = nouvelEcran
                })

                "historique" -> HistoriqueScreen(
                    onModifier = { operation ->
                        idOperation = operation.id
                        retour = "historique"
                        ecran = if (operation.type == "Revenu") "revenu" else "depense"
                    },
                    onExporter = onExporter
                )

                "budgets" -> BudgetsScreen()

                "stats" -> AndroidFragment<StatsFragment>(modifier = Modifier.fillMaxSize())

                "comptes" -> ComptesScreen(onRetour = { ecran = retour })

                "revenu" -> AjoutRevenuScreen(idRevenu = idOperation, onRetour = { ecran = retour })

                "depense" -> AjoutDepenseScreen(idDepense = idOperation, onRetour = { ecran = retour })

                "convertisseur" -> ConvertisseurScreen(onRetour = { ecran = retour })
            }
        }
    }
}
