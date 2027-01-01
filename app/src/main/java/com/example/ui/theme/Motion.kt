package com.example.ui.theme

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith

/**
 * Criterio unico de movimiento para las animaciones hechas con codigo.
 * Mismas duraciones, mismos suavizados y mismas escalas en toda la app.
 * Las animaciones Lottie de los ejercicios no pasan por aqui.
 */
object FitMotion {
    /** Micro-retroalimentacion: etiquetas, chips y salidas rapidas. */
    const val QUICK = 160

    /** Cambio de estado normal: colores, fundidos de pantalla y de resultado. */
    const val STANDARD = 240

    /** Entradas de capas grandes: descanso y crecimientos. */
    const val SLOW = 320

    /** El arco del cronometro y del descanso sigue al segundo que corre. */
    const val PROGRESS = 1000

    /** Crecimiento de las barras del grafico semanal. */
    const val BAR_GROW = 600

    /** Giro completo del dado del modo sorpresa. */
    const val DICE_SPIN = 860

    /** Latido del cronometro en los ultimos segundos. */
    const val PULSE = 420

    /** Suavizado normal: arranca rapido y frena al final. */
    val EaseOut: Easing = FastOutSlowInEasing

    /** Sin suavizado: solo para giros y barras que siguen un reloj. */
    val EaseLinear: Easing = LinearEasing

    /** Rebote de entradas con resorte (dado). */
    const val BOUNCY_DAMPING = Spring.DampingRatioMediumBouncy
    const val BOUNCY_STIFFNESS = Spring.StiffnessMedium

    /** Resorte blando del trofeo del resumen. */
    const val SOFT_DAMPING = 0.5f
    const val SOFT_STIFFNESS = Spring.StiffnessLow

    /** Transicion entre pantallas: fundido con un crecimiento muy leve. */
    fun screenTransition(): ContentTransform {
        val enter = fadeIn(tween(STANDARD, easing = EaseOut)) +
            scaleIn(initialScale = 0.97f, animationSpec = tween(SLOW, easing = EaseOut))
        val exit = fadeOut(tween(QUICK)) +
            scaleOut(targetScale = 0.98f, animationSpec = tween(QUICK))
        return enter togetherWith exit
    }
}
