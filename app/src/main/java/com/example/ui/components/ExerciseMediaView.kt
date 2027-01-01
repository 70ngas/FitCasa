package com.example.ui.components

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import com.example.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.withFrameNanos
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.data.model.Exercise
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.FitMotion
import com.example.ui.theme.ConcreteSurfaceVariant
import org.json.JSONObject

/** Metadatos: lienzo claro u oscuro recomendado para cada animación. */
private const val LOTTIE_CANVAS_ASSET = "exercises/lottie/canvas.json"

/** Fotograma inicial del bucle (0-1): evita los fundidos de entrada. */
private const val START_FRACTION = 0.35f

/** Pausa máxima en el último fotograma antes de repetir el bucle, en milisegundos. */
private const val LOOP_HOLD_MS = 300.0

/**
 * Ajuste de presentación de cada animación: lienzo con contraste, zoom y
 * punto de anclaje. Las animaciones vienen diseñadas sobre un fondo concreto
 * (unas con trazos oscuros, otras con colores claros), así que el lienzo se
 * elige por animación y no por el tema de la app: así se ven igual de bien en
 * modo claro y en modo oscuro.
 */
private data class LottieDisplay(
    val canvasIsDark: Boolean,
    val zoom: Float,
    val anchor: String,
    /** Caja del dibujo visible en coordenadas del lienzo: x0, y0, x1, y1. */
    val box: FloatArray?,
    /** Tamaño real del lienzo en unidades del JSON: ancho, alto. */
    val comp: FloatArray?
)

private val defaultLottieDisplay = LottieDisplay(
    canvasIsDark = false,
    zoom = 1f,
    anchor = "center",
    box = null,
    comp = null
)

/** Margen mínimo alrededor del dibujo para que no toque el borde de la tarjeta. */
private const val BOX_FILL = 0.97f

private fun lottieDisplayFor(context: Context, assetPath: String): LottieDisplay {
    val name = assetPath.substringAfterLast('/').removeSuffix(".json")
    return runCatching {
        val text = context.assets.open(LOTTIE_CANVAS_ASSET).bufferedReader().use { it.readText() }
        val entry = JSONObject(text).optJSONObject(name) ?: return defaultLottieDisplay
        val boxArray = entry.optJSONArray("box")
        val box = if (boxArray != null && boxArray.length() == 4) {
            FloatArray(4) { boxArray.optDouble(it).toFloat() }
        } else {
            null
        }
        val compArray = entry.optJSONArray("comp")
        val comp = if (compArray != null && compArray.length() == 2) {
            FloatArray(2) { compArray.optDouble(it).toFloat() }
        } else {
            null
        }
        LottieDisplay(
            canvasIsDark = entry.optString("canvas", "light").equals("dark", ignoreCase = true),
            zoom = entry.optDouble("zoom", 1.0).toFloat().coerceIn(0.5f, 3f),
            anchor = entry.optString("anchor", "center"),
            box = box,
            comp = comp
        )
    }.getOrDefault(defaultLottieDisplay)
}

/**
 * Demostración del ejercicio con su animación vectorial (Lottie).
 *
 * La animación va sola, sin etiquetas encima: cualquier texto tapaba la figura
 * y se repetía con el nombre del ejercicio que ya aparece en la ficha.
 *
 * Los ejercicios sin animación no dibujan nada: la pantalla de entrenamiento y
 * la ficha saltan este bloque para no dejar un hueco vacío.
 */
@Composable
fun ExerciseMediaView(
    exercise: Exercise,
    isPaused: Boolean = false,
    modifier: Modifier = Modifier
) {
    val lottieAsset = exercise.lottieAsset ?: return
    val context = LocalContext.current

    val display = remember(lottieAsset) { lottieDisplayFor(context, lottieAsset) }
    val canvasColor = if (display.canvasIsDark) CarbonSurface else ConcreteSurfaceVariant

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(canvasColor)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                shape = RoundedCornerShape(20.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        // Brillo lima muy tenue: da profundidad sin competir con la figura.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Fundido y pequeño crecimiento al pasar de un ejercicio a otro: el
        // cambio de figura deja de ser un salto brusco y acompaña al coach.
        AnimatedContent(
            targetState = lottieAsset,
            transitionSpec = {
                (fadeIn(animationSpec = tween(FitMotion.STANDARD)) + scaleIn(
                    initialScale = 0.92f,
                    animationSpec = tween(FitMotion.SLOW, easing = FitMotion.EaseOut)
                )) togetherWith fadeOut(animationSpec = tween(FitMotion.QUICK))
            },
            label = "exercise_animation"
        ) { asset ->
            val composition by rememberLottieComposition(LottieCompositionSpec.Asset(asset))

            // La animación se mueve con el reloj de fotogramas, no con la escala de
            // animaciones del sistema: hay teléfonos con esa escala a 0 (ahorro de
            // batería o accesibilidad) y Lottie se quedaría congelado.
            val durationMs = (composition?.duration ?: 0f).toDouble()
            var progress by remember(composition) { mutableFloatStateOf(START_FRACTION) }
            // Arranca en un fotograma visible: varias animaciones empiezan con un
            // fundido y la tarjeta se veía vacía hasta que el bucle avanzaba.
            var elapsedMs by remember(composition) {
                mutableDoubleStateOf(durationMs * START_FRACTION)
            }
            LaunchedEffect(composition, isPaused, durationMs) {
                if (composition == null || durationMs <= 0.0 || isPaused) return@LaunchedEffect
                val holdMs = minOf(LOOP_HOLD_MS, durationMs * 0.15)
                val cycleMs = durationMs + holdMs
                var lastFrame = withFrameNanos { it }
                while (true) {
                    withFrameNanos { now ->
                        elapsedMs += (now - lastFrame) / 1_000_000.0
                        lastFrame = now
                        // Pausa breve en el último fotograma antes de repetir.
                        progress = ((elapsedMs % cycleMs) / durationMs)
                            .coerceIn(0.0, 1.0)
                            .toFloat()
                    }
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp)
            ) {
                val box = display.box
                val comp = display.comp
                if (box != null && comp != null) {
                    // Encuadre por contenido: se mide la caja del dibujo visible
                    // y se escala para que quepa entera, centrada. Así ninguna
                    // figura se sale de la tarjeta al moverse, y las que ocupan
                    // poco lienzo se ven más grandes.
                    val bw = (box[2] - box[0]).coerceAtLeast(1f)
                    val bh = (box[3] - box[1]).coerceAtLeast(1f)
                    val scale = minOf(maxWidth.value / bw, maxHeight.value / bh) * BOX_FILL
                    // Con ContentScale.Fit el lienzo se centra dentro de la vista
                    // con su propia escala; se compensa para llevar la caja del
                    // dibujo al centro de la tarjeta sin tocar el tamaño del nodo.
                    val fitScale = minOf(
                        maxWidth.value / comp[0].coerceAtLeast(1f),
                        maxHeight.value / comp[1].coerceAtLeast(1f)
                    )
                    val layerScale = scale / fitScale
                    val fitLeft = (maxWidth.value - comp[0] * fitScale) / 2f
                    val fitTop = (maxHeight.value - comp[1] * fitScale) / 2f
                    val boxCenterX = (box[0] + box[2]) / 2f
                    val boxCenterY = (box[1] + box[3]) / 2f
                    val shiftX = maxWidth.value / 2f - scale * boxCenterX - layerScale * fitLeft
                    val shiftY = maxHeight.value / 2f - scale * boxCenterY - layerScale * fitTop
                    LottieAnimation(
                        composition = composition,
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                transformOrigin = TransformOrigin(0f, 0f)
                                scaleX = layerScale
                                scaleY = layerScale
                                translationX = shiftX.dp.toPx()
                                translationY = shiftY.dp.toPx()
                            },
                        contentScale = ContentScale.Fit
                    )
                } else {
                    // Sin caja medida: encuadre clásico por zoom y anclaje.
                    val side = minOf(maxWidth.value, maxHeight.value)
                    val originY = when (display.anchor) {
                        "bottom" -> 0.5f + 0.5f * side / maxHeight.value
                        "top" -> 0.5f - 0.5f * side / maxHeight.value
                        else -> 0.5f
                    }.coerceIn(0f, 1f)
                    LottieAnimation(
                        composition = composition,
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = display.zoom
                                scaleY = display.zoom
                                transformOrigin = TransformOrigin(0.5f, originY)
                            },
                        contentScale = ContentScale.Fit
                    )
                }
            }
        }

        // Aviso discreto cuando la animación está en pausa: así se entiende
        // que la figura quieta es la pausa y no un fallo de la demostración.
        AnimatedVisibility(
            visible = isPaused,
            enter = fadeIn(tween(FitMotion.QUICK)) + scaleIn(
                initialScale = 0.85f,
                animationSpec = tween(FitMotion.QUICK, easing = FitMotion.EaseOut)
            ),
            exit = fadeOut(tween(FitMotion.QUICK)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Pause,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.timer_paused),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
