# Historial de cambios

Todas las novedades de FitCasa, de la versión más reciente a la más antigua. Cada versión se publica también en [Releases](https://github.com/70ngas/FitCasa/releases), con su APK.

## Novedades — 0.11.4: todos los textos en español e inglés

- Los mensajes de error de la sección de actualizaciones ya salen de los recursos de idioma (español e inglés), igual que el resto de la interfaz.
- El sufijo «s» de la cuenta atrás del descanso también sale de recursos.

## Novedades — 0.11.3: textos del descanso centrados

- La tarjeta «A continuación» de la pantalla de descanso ocupa todo el ancho: el rótulo, el nombre del ejercicio y su duración quedan centrados en la tarjeta (antes se alineaban a la izquierda).

## Novedades — 0.11.2: cuenta atrás del descanso centrada

- En la pantalla de descanso la cifra de segundos queda centrada de verdad dentro del aro; antes el sufijo «s» la desplazaba hacia la izquierda.

## Novedades — 0.11.1: cabecera de ejercicio más limpia

- En la pantalla de entrenamiento ya no sale la pastilla con los segundos sugeridos (ni las repeticiones sugeridas) debajo del nombre del ejercicio. El cronómetro ya marca el tiempo real.

## Novedades — 0.11.0: un solo criterio de movimiento

- **Criterio común:** todas las animaciones hechas con código (cronómetro, descanso, dado, confeti, gráfica, chips, resumen y cambios de pantalla) usan ya las mismas duraciones, suavizados y escalas. Los valores viven en un solo sitio (`FitMotion`).
- **Cambio de pantalla:** entre Inicio, Rutinas, Progreso y Entrenamiento entra con un fundido y un crecimiento muy leve, en vez de un fundido seco.
- **Descanso:** el aro de progreso ahora se desliza junto al segundo que corre (antes saltaba de golpe) y el color de aviso de los últimos 3 segundos también se anima. La pantalla de descanso ya es opaca: antes se veía el ejercicio por detrás y se leían dos capas de texto.
- **Chips y nivel de esfuerzo:** el cambio de color tarda lo mismo en todos los chips de la app.
- Las animaciones Lottie de los ejercicios no se han tocado.

## Novedades — 0.10.0: animaciones más vivas

- **Cronómetro:** el arco avanza de forma continua con cada segundo y, en los últimos 3 segundos, late suavemente para avisar sin sobresaltar. El latido se detiene en pausa.
- **Descanso:** aro de progreso alrededor de la cuenta atrás, latido del número en cada segundo y entrada con un leve crecimiento.
- **Demostración del ejercicio:** el cambio de ejercicio entra con fundido y un pequeño crecimiento, y al pausar aparece un aviso discreto de pausa sobre la animación.
- **Modo sorpresa:** el dado da dos vueltas completas con rebote al caer y el resultado aparece con animación.
- **Resumen:** el confeti cae a velocidad constante en cualquier móvil, se desvanece a los pocos segundos y se detiene; las etiquetas de las métricas salen en el idioma de la app en vez de fijas en español.
- **Gráfico semanal:** la barra elegida se enciende y la etiqueta cambia de color con transición suave.
- **Chips y nivel de esfuerzo:** los cambios de selección se animan en color.

## Novedades — 0.9.1: Pilates en casa

- **Nueva zona Pilates:** 8 ejercicios clásicos de suelo — El Cien, Roll-Up, Círculos de Pierna, Estiramiento de Una y de Dos Piernas, Estiramiento de Columna, El Cisne y Natación — con respiración guiada, animación propia para cada uno y calentamiento todo en el suelo. Entra también en el reparto de «Tu semana» y en el dado del modo sorpresa.
- **Aviso de actualización visible:** cuando hay una versión nueva, Inicio muestra un aviso para actualizar sin tener que buscarlo en el perfil.

## Novedades — 0.9.0: la app aprende de ti

- **Modo sorpresa:** tira el dado y FitCasa genera una rutina al azar con criterio — zona, intensidad (o la eliges tú) y duración — evitando repetir la zona de tu última sesión.
- **Tu semana:** elige tus días y minutos, FitCasa reparte las zonas con descansos en medio y te avisa a la hora que elijas en tus días de entrenamiento.
- **Aprendizaje:** al terminar cuentas si te resultó fácil, bien o duro, y la rutina recomendada adapta su intensidad a ti.
- **Calentamiento por zona:** activación general y movilidad de la zona que vas a trabajar, en vez de un bloque fijo para todo.

## Novedades — Rediseño carbón-lima

FitCasa tiene **nuevo diseño de gimnasio**: paleta carbón-lima — fondo carbón, lima como acento principal, con ámbar y coral para la información secundaria y la intensidad.

- **Pantallas renovadas:** Inicio, Rutinas, Descanso, Resumen y voz en español e inglés.
- **8 animaciones redibujadas y corregidas:** abdominales, bíceps con autoresistencia, puente de glúteos, empuje de codos, flexiones diamante, flexiones en pared, fondos en banco y superman.
- **Encuadre mejorado:** las animaciones se encuadran por contenido, para que el ejercicio se vea completo y centrado.
