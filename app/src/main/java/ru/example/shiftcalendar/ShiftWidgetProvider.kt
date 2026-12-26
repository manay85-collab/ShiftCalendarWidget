package ru.example.shiftcalendar

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

class ShiftWidgetProvider : AppWidgetProvider() {
    companion object {
        private const val PREFS = "shift_widget_prefs"
        private const val MONTH_KEY = "shown_month"
        private val anchor = LocalDate.of(2026, 12, 26) // первый рабочий день
        private val ru = Locale("ru", "RU")

        private fun isWorkDay(date: LocalDate): Boolean {
            val days = java.time.temporal.ChronoUnit.DAYS.between(anchor, date)
            return Math.floorMod(days, 4L) < 2L
        }

        private fun actionIntent(context: Context, action: String, requestCode: Int): PendingIntent {
            val intent = Intent(context, ShiftWidgetProvider::class.java).setAction(action)
            return PendingIntent.getBroadcast(
                context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        when (intent.action) {
            "ru.example.shiftcalendar.PREV_MONTH" -> {
                val current = YearMonth.parse(prefs.getString(MONTH_KEY, YearMonth.now().toString()))
                prefs.edit().putString(MONTH_KEY, current.minusMonths(1).toString()).apply()
            }
            "ru.example.shiftcalendar.NEXT_MONTH" -> {
                val current = YearMonth.parse(prefs.getString(MONTH_KEY, YearMonth.now().toString()))
                prefs.edit().putString(MONTH_KEY, current.plusMonths(1).toString()).apply()
            }
            "ru.example.shiftcalendar.GO_TODAY" -> {
                prefs.edit().putString(MONTH_KEY, YearMonth.now().toString()).apply()
            }
        }
        super.onReceive(context, intent)
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(android.content.ComponentName(context, ShiftWidgetProvider::class.java))
        for (id in ids) updateWidget(context, manager, id)
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.contains(MONTH_KEY)) {
            prefs.edit().putString(MONTH_KEY, YearMonth.now().toString()).apply()
        }
        appWidgetIds.forEach { updateWidget(context, manager, it) }
    }

    private fun updateWidget(context: Context, manager: AppWidgetManager, appWidgetId: Int) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val month = YearMonth.parse(prefs.getString(MONTH_KEY, YearMonth.now().toString()))
        val views = RemoteViews(context.packageName, R.layout.widget_shift)

        val monthName = month.month.getDisplayName(TextStyle.FULL, ru).uppercase(ru)
        views.setTextViewText(R.id.month_title, "$monthName ${month.year} Г.")

        views.setOnClickPendingIntent(R.id.prev_month,
            actionIntent(context, "ru.example.shiftcalendar.PREV_MONTH", 1))
        views.setOnClickPendingIntent(R.id.next_month,
            actionIntent(context, "ru.example.shiftcalendar.NEXT_MONTH", 2))
        views.setOnClickPendingIntent(R.id.month_title,
            actionIntent(context, "ru.example.shiftcalendar.GO_TODAY", 3))

        val first = month.atDay(1)
        val offset = first.dayOfWeek.value - 1 // Monday first
        val today = LocalDate.now()

        for (i in 0 until 42) {
            val date = first.plusDays((i - offset).toLong())
            val id = context.resources.getIdentifier("day_$i", "id", context.packageName)
            val inMonth = date.month == month.month
            val label = if (inMonth) date.dayOfMonth.toString() else ""
            views.setTextViewText(id, label)
            views.setInt(id, "setBackgroundResource", android.R.color.transparent)
            views.setTextColor(id, if (inMonth) 0xFFFFFFFF.toInt() else 0x88FFFFFF.toInt())
            if (inMonth && isWorkDay(date)) {
                views.setInt(id, "setBackgroundResource",
                    if (date == today) R.drawable.day_today else R.drawable.day_work)
            } else if (inMonth && date == today) {
                views.setInt(id, "setBackgroundResource", R.drawable.day_today_rest)
            }
        }
        manager.updateAppWidget(appWidgetId, views)
    }
}
