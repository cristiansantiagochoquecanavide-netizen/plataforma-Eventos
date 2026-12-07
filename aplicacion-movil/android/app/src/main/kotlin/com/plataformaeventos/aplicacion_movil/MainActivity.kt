package com.plataformaeventos.aplicacion_movil

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.CalendarContract
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {
    companion object {
        private const val CHANNEL = "com.plataformaeventos/nativo"
        private const val NOTIFICATION_CHANNEL_ID = "eventos_alertas_push"
        private const val REQ_POST_NOTIFICATIONS = 1001
    }

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        crearCanalNotificaciones()

        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL).setMethodCallHandler { call, result ->
            when (call.method) {
                "solicitarPermisoNotificaciones" -> {
                    solicitarPermisoNotificaciones()
                    result.success(true)
                }
                "mostrarNotificacionPush" -> {
                    val id = call.argument<Int>("id") ?: (System.currentTimeMillis() % 100000).toInt()
                    val titulo = call.argument<String>("titulo") ?: "Plataforma de Eventos"
                    val cuerpo = call.argument<String>("cuerpo") ?: ""
                    mostrarNotificacion(id, titulo, cuerpo)
                    result.success(true)
                }
                "agregarCalendarioNativo" -> {
                    val titulo = call.argument<String>("titulo") ?: "Evento"
                    val descripcion = call.argument<String>("descripcion") ?: ""
                    val lugar = call.argument<String>("lugar") ?: ""
                    val inicioMs = (call.argument<Number>("inicioMs")?.toLong()) ?: System.currentTimeMillis()
                    val finMs = (call.argument<Number>("finMs")?.toLong()) ?: (inicioMs + 2 * 60 * 60 * 1000)
                    val ok = abrirCalendarioNativo(titulo, descripcion, lugar, inicioMs, finMs)
                    result.success(ok)
                }
                else -> result.notImplemented()
            }
        }
    }

    private fun crearCanalNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Alertas de Eventos",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alertas de apertura de puertas, cambios de horario y confirmacion de entrada"
                enableVibration(true)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(canal)
        }
    }

    private fun solicitarPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQ_POST_NOTIFICATIONS)
            }
        }
    }

    private fun mostrarNotificacion(id: Int, titulo: String, cuerpo: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return
        }
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pendingIntent = PendingIntent.getActivity(this, id, intent, flags)

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, NOTIFICATION_CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        val notification = builder
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(titulo)
            .setContentText(cuerpo)
            .setStyle(Notification.BigTextStyle().bigText(cuerpo))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(id, notification)
    }

    private fun abrirCalendarioNativo(
        titulo: String,
        descripcion: String,
        lugar: String,
        inicioMs: Long,
        finMs: Long
    ): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_INSERT).apply {
                data = CalendarContract.Events.CONTENT_URI
                putExtra(CalendarContract.Events.TITLE, titulo)
                putExtra(CalendarContract.Events.DESCRIPTION, descripcion)
                putExtra(CalendarContract.Events.EVENT_LOCATION, lugar)
                putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, inicioMs)
                putExtra(CalendarContract.EXTRA_EVENT_END_TIME, finMs)
                putExtra(CalendarContract.Events.HAS_ALARM, 1)
            }
            startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
