package com.example.util

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.WeeklyPlanStore
import com.example.data.model.WeeklyPlan
import java.util.Calendar

/**
 * Avisos del plan semanal. Todo sale del plan guardado en el telefono de
 * cada persona: sus dias, su hora y la zona de ese dia. Nada esta fijo
 * en el codigo.
 */
object WeeklyReminder {

    private const val CHANNEL_ID = "weekly_plan_reminders"
    private const val REQUEST_CODE = 4101
    private const val NOTIFICATION_ID = 4102

    /** Programa el proximo aviso segun el plan guardado, o lo cancela. */
    fun schedule(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = pendingIntent(appContext)
        val plan = WeeklyPlanStore(appContext).load()
        if (plan == null || plan.reminderHour < 0 || plan.trainingDays.isEmpty()) {
            alarmManager.cancel(pending)
            return
        }
        val next = nextOccurrence(plan.trainingDays, plan.reminderHour)
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pending)
    }

    private fun nextOccurrence(trainingDays: Set<Int>, hour: Int): Long {
        val now = Calendar.getInstance()
        for (offset in 0..7) {
            val candidate = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, offset)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val weekday = weekdayOf(candidate)
            if (weekday in trainingDays && candidate.timeInMillis > now.timeInMillis) {
                return candidate.timeInMillis
            }
        }
        return now.timeInMillis + AlarmManager.INTERVAL_DAY
    }

    private fun weekdayOf(calendar: Calendar): Int {
        val day = calendar.get(Calendar.DAY_OF_WEEK)
        return if (day == Calendar.SUNDAY) 7 else day - 1
    }

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, WeeklyReminderReceiver::class.java)
        return PendingIntent.getBroadcast(
            context, REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /** Muestra el aviso de hoy si hoy es dia de entrenamiento. */
    fun showTodayNotification(context: Context) {
        val appContext = context.applicationContext
        val plan = WeeklyPlanStore(appContext).load() ?: return
        val zone = plan.zoneFor(WeeklyPlan.todayWeekday()) ?: return

        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE)
            as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    appContext.getString(R.string.reminder_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT
                )
            )
        }
        val openApp = PendingIntent.getActivity(
            appContext, NOTIFICATION_ID,
            Intent(appContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(appContext.getString(R.string.reminder_title))
            .setContentText(
                appContext.getString(
                    R.string.reminder_body,
                    appContext.getString(zone.nameRes),
                    plan.minutesPerSession
                )
            )
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        manager.notify(NOTIFICATION_ID, notification)
    }
}

/** Suena a la hora elegida: avisa y programa el siguiente dia del plan. */
class WeeklyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        WeeklyReminder.showTodayNotification(context)
        WeeklyReminder.schedule(context)
    }
}

/** Tras reiniciar el telefono, las alarmas se pierden: se reprograman. */
class WeeklyReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            WeeklyReminder.schedule(context)
        }
    }
}
