package com.example.smartbudget.service

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File

class ExportService : Service() {

    private val binder = LocalBinder()

    inner class LocalBinder : Binder() {
        fun getService(): ExportService = this@ExportService
    }

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }

    suspend fun exporterCsv(lignes: List<String>, onProgression: (Int) -> Unit): File {
        return withContext(Dispatchers.IO) {
            val fichier = File(getExternalFilesDir(null), "smartbudget_operations.csv")
            val writer = fichier.bufferedWriter()
            for (i in lignes.indices) {
                writer.write(lignes[i])
                writer.newLine()
                onProgression((i + 1) * 100 / lignes.size)
                delay(40)
            }
            writer.close()
            fichier
        }
    }
}
