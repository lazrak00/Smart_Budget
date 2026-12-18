package com.example.smartbudget

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.graphics.Color
import android.os.Bundle
import android.os.IBinder
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.example.smartbudget.service.ExportService
import com.example.smartbudget.ui.NavigationApp
import com.example.smartbudget.ui.SmartBudgetTheme
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {

    private var exportService: ExportService? = null

    private val connexion = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as ExportService.LocalBinder
            exportService = binder.getService()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            exportService = null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            SmartBudgetTheme {
                NavigationApp(onExporter = { lignes, onProgression, onFini ->
                    val service = exportService
                    if (service != null) {
                        lifecycleScope.launch {
                            try {
                                val fichier = service.exporterCsv(lignes, onProgression)
                                onFini("CSV enregistré : " + fichier.name, fichier)
                            } catch (e: Exception) {
                                onFini("Échec de l'export : " + e.message, null)
                            }
                        }
                    } else {
                        onFini("Le service d'export n'est pas connecté.", null)
                    }
                })
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val intent = Intent(this, ExportService::class.java)
        bindService(intent, connexion, Context.BIND_AUTO_CREATE)
    }

    override fun onStop() {
        super.onStop()
        unbindService(connexion)
        exportService = null
    }
}
