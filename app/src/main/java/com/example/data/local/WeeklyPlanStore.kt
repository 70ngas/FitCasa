package com.example.data.local

import android.content.Context
import com.example.data.model.BodyPart
import com.example.data.model.IntensityLevel
import com.example.data.model.WeeklyPlan

/** Guarda el plan semanal en SharedPreferences: dato pequeño y local. */
class WeeklyPlanStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): WeeklyPlan? {
        val days = prefs.getString(KEY_DAYS, null)
            ?.split(",")?.mapNotNull { it.toIntOrNull() }?.toSet()
            ?: return null
        if (days.isEmpty()) return null
        val zones = prefs.getString(KEY_ZONES, null)
            ?.split(",")?.mapNotNull { entry ->
                val parts = entry.split(":")
                val day = parts.getOrNull(0)?.toIntOrNull()
                val zone = BodyPart.fromId(parts.getOrNull(1))
                if (day != null && zone != null) day to zone else null
            }?.toMap() ?: emptyMap()
        return WeeklyPlan(
            trainingDays = days,
            minutesPerSession = prefs.getInt(KEY_MINUTES, 15),
            intensity = IntensityLevel.fromId(prefs.getString(KEY_INTENSITY, null))
                ?: IntensityLevel.PRINCIPIANTE,
            zonesByDay = zones.ifEmpty { WeeklyPlan.assignZones(days) },
            reminderHour = prefs.getInt(KEY_REMINDER_HOUR, 18)
        )
    }

    fun save(plan: WeeklyPlan) {
        prefs.edit()
            .putString(KEY_DAYS, plan.trainingDays.sorted().joinToString(","))
            .putInt(KEY_MINUTES, plan.minutesPerSession)
            .putString(KEY_INTENSITY, plan.intensity.id)
            .putString(
                KEY_ZONES,
                plan.zonesByDay.entries.joinToString(",") { "${it.key}:${it.value.id}" }
            )
            .putInt(KEY_REMINDER_HOUR, plan.reminderHour)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "fitcasa_weekly_plan"
        const val KEY_DAYS = "days"
        const val KEY_MINUTES = "minutes"
        const val KEY_INTENSITY = "intensity"
        const val KEY_ZONES = "zones"
        const val KEY_REMINDER_HOUR = "reminder_hour"
    }
}
