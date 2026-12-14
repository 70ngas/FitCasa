package com.example.data.model

import java.util.Calendar

/**
 * Plan semanal elegido por el usuario: qué días entrena (1 = lunes …
 * 7 = domingo), minutos por sesión e intensidad, con la zona asignada
 * a cada día de entrenamiento.
 */
data class WeeklyPlan(
    val trainingDays: Set<Int>,
    val minutesPerSession: Int,
    val intensity: IntensityLevel,
    val zonesByDay: Map<Int, BodyPart>,
    /** Hora del aviso en los días de entrenamiento; -1 = sin aviso. */
    val reminderHour: Int = 18
) {
    fun zoneFor(day: Int): BodyPart? = zonesByDay[day]

    companion object {
        /** Día de hoy en formato 1 = lunes … 7 = domingo. */
        fun todayWeekday(): Int {
            val day = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
            return if (day == Calendar.SUNDAY) 7 else day - 1
        }

        /**
         * Reparte zonas entre los días elegidos sin repetir la misma en
         * días de entrenamiento seguidos.
         */
        fun assignZones(trainingDays: Set<Int>): Map<Int, BodyPart> {
            val pool = listOf(
                BodyPart.CUERPO_COMPLETO,
                BodyPart.PIERNAS,
                BodyPart.PECHO,
                BodyPart.ABDOMEN,
                BodyPart.BRAZOS,
                BodyPart.ESPALDA,
                BodyPart.PILATES
            ).shuffled()
            val result = mutableMapOf<Int, BodyPart>()
            var last: BodyPart? = null
            trainingDays.sorted().forEachIndexed { index, day ->
                var zone = pool[index % pool.size]
                if (zone == last) zone = pool[(index + 1) % pool.size]
                result[day] = zone
                last = zone
            }
            return result
        }
    }
}
