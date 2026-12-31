package com.tuusuario.tradingsessions

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.widget.RemoteViews
import java.util.Calendar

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

    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_trading)
            val now = Calendar.getInstance()
            val minutesOfDay = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
            val secondsOfMinute = now.get(Calendar.SECOND)
            val currentTotalSeconds = minutesOfDay * 60L + secondsOfMinute

            val asiaStart = 22 * 60
            val asiaEnd = 2 * 60
            val lonStart = 4 * 60
            val lonEnd = 7 * 60
            val nyStart = 11 * 60 + 30
            val nyEnd = 18 * 60

            val sessionName: String
            val statusLabel: String
            val targetSeconds: Long

            when {
                minutesOfDay >= asiaStart -> {
                    sessionName = "ASIA"
                    statusLabel = "CIERRA EN"
                    targetSeconds = (24 * 60 + asiaEnd) * 60L
                }
                minutesOfDay < asiaEnd -> {
                    sessionName = "ASIA"
                    statusLabel = "CIERRA EN"
                    targetSeconds = asiaEnd * 60L
                }
                minutesOfDay < lonStart -> {
                    sessionName = "LON"
                    statusLabel = "ABRE EN"
                    targetSeconds = lonStart * 60L
                }
                minutesOfDay < lonEnd -> {
                    sessionName = "LON"
                    statusLabel = "CIERRA EN"
                    targetSeconds = lonEnd * 60L
                }
                minutesOfDay < nyStart -> {
                    sessionName = "NY"
                    statusLabel = "ABRE EN"
                    targetSeconds = nyStart * 60L
                }
                minutesOfDay < nyEnd -> {
                    sessionName = "NY"
                    statusLabel = "CIERRA EN"
                    targetSeconds = nyEnd * 60L
                }
                else -> {
                    sessionName = "ASIA"
                    statusLabel = "ABRE EN"
                    targetSeconds = asiaStart * 60L
                }
            }

            val remainingMillis = (targetSeconds - currentTotalSeconds) * 1000L

            views.setTextViewText(R.id.tv_session_name, sessionName)
            views.setTextViewText(R.id.tv_status_label, statusLabel)

            val baseTime = SystemClock.elapsedRealtime() + remainingMillis
            views.setChronometerCountDown(R.id.chronometer_countdown, true)
            views.setChronometer(R.id.chronometer_countdown, baseTime, "%s", true)

            views.setImageViewResource(
                R.id.bar_asia,
                if (sessionName == "ASIA") R.drawable.bar_active else R.drawable.bar_inactive
            )
            views.setImageViewResource(
                R.id.bar_lon,
                if (sessionName == "LON") R.drawable.bar_active else R.drawable.bar_inactive
            )
            views.setImageViewResource(
                R.id.bar_ny,
                if (sessionName == "NY") R.drawable.bar_active else R.drawable.bar_inactive
            )

            val intent = Intent(context, TradingWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, intArrayOf(appWidgetId))
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                appWidgetId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
