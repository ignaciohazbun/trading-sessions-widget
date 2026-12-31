package com.tuusuario.tradingsessions

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button

class WidgetConfigActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_config)

        val appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val prefs = getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)

        fun saveAndUpdate(hex: String) {
            prefs.edit().putString("bg_color_$appWidgetId", hex).apply()

            val updateIntent = Intent(this, TradingWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, intArrayOf(appWidgetId))
            }
            sendBroadcast(updateIntent)

            setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId))
            finish()
        }

        findViewById<Button>(R.id.btnDark).setOnClickListener { saveAndUpdate("#FF0D0D0D") }
        findViewById<Button>(R.id.btnGlass).setOnClickListener { saveAndUpdate("#990D0D0D") }
        findViewById<Button>(R.id.btnSoft).setOnClickListener { saveAndUpdate("#CC222222") }
        findViewById<Button>(R.id.btnClear).setOnClickListener { saveAndUpdate("#00000000") }
    }
}
