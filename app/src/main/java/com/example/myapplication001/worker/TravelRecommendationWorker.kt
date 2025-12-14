package com.example.myapplication001.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.myapplication001.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.random.Random

class TravelRecommendationWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Starting TravelRecommendationWorker...")

                // Simulate some work (e.g., fetching data)
                val tip = getTravelTip()
                
                Log.i(TAG, "New Travel Tip: $tip")

                sendNotification("Consejo de Viaje", tip)

                Result.success()
            } catch (e: Exception) {
                Log.e(TAG, "Error in TravelRecommendationWorker", e)
                Result.failure()
            }
        }
    }

    private fun getTravelTip(): String {
        val tips = listOf(
            "Visita el Monasterio de Santa Catalina temprano para evitar multitudes.",
            "Prueba el Rocoto Relleno en una picantería tradicional.",
            "El mirador de Yanahuara tiene la mejor vista del Misti.",
            "No olvides llevar protector solar, el sol de Arequipa es fuerte.",
            "Reserva tu tour al Colca con al menos un día de anticipación.",
            "El queso helado es el postre imperdible de la ciudad.",
            "Camina por el centro histórico de noche, es muy seguro y hermoso."
        )
        return tips.random()
    }

    private fun sendNotification(title: String, message: String) {
        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channelId = "travel_tips_channel"
        
        // Channel creation should ideally be in Application or here if not exists
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Consejos de Viaje",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notificaciones periódicas de consejos de viaje"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .build()

        notificationManager.notify(Random.nextInt(), notification)
    }

    companion object {
        const val TAG = "TravelWorker"
    }
}
