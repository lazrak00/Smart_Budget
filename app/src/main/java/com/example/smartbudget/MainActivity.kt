package com.example.smartbudget

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.graphics.Color
import android.os.Bundle
import android.os.IBinder
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import com.example.smartbudget.service.ExportService
import com.example.smartbudget.ui.App
import com.example.smartbudget.ui.theme.SmartBudgetTheme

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
                App(onExporter = { lignes, onProgression, onFini ->
                    val service = exportService
                    if (service != null) {
                        service.exporter(lignes, onProgression, onFini)
                    } else {
                        Toast.makeText(this, "Service d'export non disponible", Toast.LENGTH_SHORT).show()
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
