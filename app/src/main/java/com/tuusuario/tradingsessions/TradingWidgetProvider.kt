package com.tuusuario.tradingsessions

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.graphics.Color
import android.graphics.PorterDuff
import android.os.Build
import android.os.SystemClock
import android.widget.RemoteViews
import java.util.Calendar
import java.util.TimeZone

class TradingWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_trading)

        // 1. Aplicar color/transparencia guardado por el usuario
        applySavedBackground(context, views, appWidgetId)

        // 2. Calcular sesión actual (hora de Chile)
        val tz = TimeZone.getTimeZone("America/Santiago")
        val now = Calendar.getInstance(tz)
        val minutesNow = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val secondsNow = now.get(Calendar.SECOND)

        // Horarios en minutos desde medianoche:
        // ASIA: 22:00 (1320) a 02:00 (120)
        // LON:  04:00 (240)  a 07:00 (420)
        // NY:   11:30 (690)  a 18:00 (1080)
        val inAsia = minutesNow >= 1320 || minutesNow < 120
        val inLon = minutesNow in 240 until 420
        val inNy = minutesNow in 690 until 1080

        val sessionName: String
        val statusLabel: String
        val targetMinutesRemaining: Int

        when {
            inAsia -> {
                sessionName = "ASIA"
                statusLabel = "CIERRA EN"
                targetMinutesRemaining = if (minutesNow >= 1320) (1440 - minutesNow + 120) else (120 - minutesNow)
            }
            inLon -> {
                sessionName = "LON"
                statusLabel = "CIERRA EN"
                targetMinutesRemaining = 420 - minutesNow
            }
            inNy -> {
                sessionName = "NY"
                statusLabel = "CIERRA EN"
                targetMinutesRemaining = 1080 - minutesNow
            }
            minutesNow in 120 until 240 -> {
                sessionName = "LON"
                statusLabel = "ABRE EN"
                targetMinutesRemaining = 240 - minutesNow
            }
            minutesNow in 420 until 690 -> {
                sessionName = "NY"
                statusLabel = "ABRE EN"
                targetMinutesRemaining = 690 - minutesNow
            }
            else -> {
                sessionName = "ASIA"
                statusLabel = "ABRE EN"
                targetMinutesRemaining = 1320 - minutesNow
            }
        }

        views.setTextViewText(R.id.tvSessionName, sessionName)
        views.setTextViewText(R.id.tvStatusLabel, statusLabel)

        // 3. Configurar barras activas/inactivas
        views.setImageViewResource(R.id.barAsia, if (inAsia) R.drawable.bar_active else R.drawable.bar_inactive)
        views.setImageViewResource(R.id.barLon, if (inLon) R.drawable.bar_active else R.drawable.bar_inactive)
        views.setImageViewResource(R.id.barNy, if (inNy) R.drawable.bar_active else R.drawable.bar_inactive)

        // 4. Configurar cuenta regresiva en el Chronometer
        val remainingMillis = ((targetMinutesRemaining * 60L) - secondsNow) * 1000L
        val baseTime = SystemClock.elapsedRealtime() + remainingMillis
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            views.setChronometerCountDown(R.id.chronometer, true)
        }
        views.setChronometer(R.id.chronometer, baseTime, null, true)

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun applySavedBackground(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int
    ) {
        val prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
        val hex = prefs.getString("bg_color_$appWidgetId", "#FF0D0D0D") ?: "#FF0D0D0D"
        val color = try {
            Color.parseColor(hex)
        } catch (_: IllegalArgumentException) {
            Color.parseColor("#FF0D0D0D")
        }

        views.setImageViewResource(R.id.widgetBg, R.drawable.widget_bg_dynamic)
        views.setInt(R.id.widgetBg, "setColorFilter", color)
        views.setInt(R.id.widgetBg, "setPorterDuffMode", PorterDuff.Mode.SRC_ATOP.ordinal)
    }
}
