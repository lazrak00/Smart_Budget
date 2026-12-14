package com.example.smartbudget.service

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import java.io.File

class ExportService : Service() {

    private val binder = LocalBinder()

    inner class LocalBinder : Binder() {
        fun getService(): ExportService = this@ExportService
    }

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }

    fun exporterCsv(lignes: List<String>, onProgression: (Int) -> Unit, onFini: (String, File?) -> Unit) {
        val handler = Handler(Looper.getMainLooper())

        Thread {
            try {
                val fichier = File(getExternalFilesDir(null), "smartbudget_operations.csv")
                val writer = fichier.bufferedWriter()
                for (i in lignes.indices) {
                    writer.write(lignes[i])
                    writer.newLine()
                    val pourcentage = (i + 1) * 100 / lignes.size
                    handler.post { onProgression(pourcentage) }
                    Thread.sleep(40)
                }
                writer.close()
                handler.post { onFini("CSV enregistré : " + fichier.name, fichier) }
            } catch (e: Exception) {
                handler.post { onFini("Échec de l'export : " + e.message, null) }
            }
        }.start()
    }
}
