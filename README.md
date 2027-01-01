# FitCasa

<p align="center">
  <img src="docs/fitcasa-logo-lima.png" alt="Icono de FitCasa" width="160">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Android-API_24%2B-3DDC84?logo=android&logoColor=white" alt="Android">
  <img src="https://img.shields.io/badge/License-MIT-yellow.svg" alt="License: MIT">
  <a href="https://github.com/70ngas/FitCasa/releases"><img src="https://img.shields.io/github/v/release/70ngas/FitCasa" alt="GitHub release"></a>
  <a href="https://github.com/70ngas/FitCasa/stargazers"><img src="https://img.shields.io/github/stars/70ngas/FitCasa?style=social" alt="GitHub stars"></a>
</p>

App Android de entrenamiento en casa **sin equipamiento**: rutinas por zona del cuerpo, nivel y tiempo disponible, temporizador con descansos, demostraciones de técnica y seguimiento local del progreso.

**Actualizaciones en la app:** en **Ajustes → Actualizaciones**, FitCasa avisa cuando hay una versión nueva en GitHub, descarga el APK y abre el instalador. Sin tienda y sin cuenta.

Descarga el último APK desde [Releases](https://github.com/70ngas/FitCasa/releases).

## Novedades — 0.11.4: todos los textos en español e inglés

- Los mensajes de error de las actualizaciones y el sufijo «s» del descanso salen de los recursos de idioma.

## Novedades — 0.11.3: textos del descanso centrados

- Los textos de la tarjeta «A continuación» del descanso quedan centrados en la tarjeta.

## Novedades — 0.11.2: cuenta atrás del descanso centrada

- La cifra de segundos de la pantalla de descanso queda centrada dentro del aro (el sufijo «s» la desplazaba a la izquierda).

## Novedades — 0.11.1: cabecera de ejercicio más limpia

- La pantalla de entrenamiento ya no muestra la pastilla de segundos o repeticiones sugeridas debajo del nombre del ejercicio.

## Novedades — 0.11.0: un solo criterio de movimiento

- **Criterio común:** las animaciones hechas con código comparten duraciones, suavizados y escalas en toda la app (cronómetro, descanso, dado, confeti, gráfica, chips, resumen y pantallas).
- **Cambio de pantalla:** fundido con un crecimiento muy leve entre Inicio, Rutinas, Progreso y Entrenamiento.
- **Descanso:** el aro de progreso se desliza con cada segundo, el color de los últimos 3 segundos cambia suave y la capa ya es opaca (antes se veía el ejercicio por detrás).
- Las animaciones Lottie de los ejercicios no cambian.

Historial completo de cambios en [CHANGELOG.md](CHANGELOG.md) y en [Releases](https://github.com/70ngas/FitCasa/releases).

## English

FitCasa is a home workout app for Android with **no equipment and no account**: choose a body part, an intensity level and how much time you have, and it builds a routine with a timer, rests, technique demonstrations and a voice coach. Everything runs offline and your history stays on the phone.

**New in 0.11.0:** all code-made animations (timer, rest, dice, confetti, chart, chips, summary and screen changes) share the same durations, easing and scales, defined in one place. Screen changes now fade with a slight scale, and the rest ring slides with each second. Exercise Lottie animations are unchanged.

- **Home**: streak, minutes and calories, plus one-tap start of the recommended 10-minute routine.
- **Routines**: three-step setup, generated plan and exercise list with step-by-step instructions.
- **Exercise library**: 54 bodyweight moves (10 of them with a broomstick, 8 Pilates mat exercises) with instructions, breathing tips, common mistakes and a vector animation (51 unique clips; a few moves share one).
- **Active workout**: circular timer, skippable rests, vibration, screen kept on and a voice coach that speaks the app language.
- **Progress**: local history (Room), no sign-up, sessions can be deleted.
- **Languages**: English and Spanish. Switch inside the app from the profile icon (System / Español / English); on Android 13+ it also appears in the system language settings.
- **Updates**: in Settings → Updates, FitCasa checks GitHub Releases for a new version, downloads the APK and opens the Android installer — no store, no account.

Download the latest APK from [Releases](https://github.com/70ngas/FitCasa/releases).

## Capturas

<table>
  <tr>
    <td align="center" width="33%"><img src="docs/screenshots/01-inicio-dado.png" width="240" height="480" alt="Inicio con recomendación del día, modo sorpresa con dado y Tu semana"><br><sub>Inicio</sub></td>
    <td align="center" width="33%"><img src="docs/screenshots/04-pilates.png" width="240" height="480" alt="Zona Pilates seleccionada en el configurador, con nivel y tiempo"><br><sub>Pilates</sub></td>
    <td align="center" width="33%"><img src="docs/screenshots/05-secuencia.png" width="240" height="480" alt="Secuencia de la rutina con el calentamiento en el suelo"><br><sub>Secuencia</sub></td>
  </tr>
</table>

<p align="center">
  <img src="docs/screenshots/07-horizontal.png" width="720" alt="Entrenamiento en horizontal: animación a la izquierda y cronómetro con controles a la derecha"><br>
  <sub>Horizontal: la app no bloquea el giro</sub>
</p>

## Qué incluye

- **Inicio**: racha de días, minutos y calorías acumuladas, acceso directo a la rutina recomendada de 10 minutos e historial reciente.
- **Rutinas**: configuración en 3 pasos (zona, intensidad y duración), generación del plan y lista de ejercicios con instrucciones.
- **Entrenamiento activo**: cronómetro circular, descansos con opción de saltar o añadir 20 s, vibración, pantalla siempre encendida y entrenador por voz.
- **Progreso**: historial local con Room (sin registro ni cuenta) y borrado de sesiones.
- **Actualizaciones**: en Ajustes → Actualizaciones, la app compara su versión con el último release de GitHub, descarga el APK y abre el instalador.

## Catálogo de ejercicios

54 ejercicios sin equipamiento (los de palo solo necesitan un bastón o una escoba): 10 de espalda, 10 con palo, 9 de brazos, 8 de pilates, 7 de cuerpo completo, 4 de piernas, 3 de pecho y 3 de abdomen.

Los 54 tienen demostración en formato vectorial (Lottie) empaquetada en la app, así que funcionan sin conexión y se ven nítidas en cualquier pantalla. Son 51 animaciones únicas: algunos ejercicios comparten la misma. Cada una se acompaña de las instrucciones paso a paso, la respiración y los errores comunes.

**Créditos:** parte de las animaciones provienen de LottieFiles bajo la *Lottie Simple License* (permite uso comercial) y el resto están dibujadas para FitCasa, sin material de terceros. Ver `app/src/main/assets/exercises/lottie/NOTICE.txt`.

## Estimación de calorías

Cada ejercicio tiene un valor **MET** (Compendium of Physical Activities) convertido a kcal/min con un peso de referencia de 70 kg. La estimación de la sesión suma el tiempo activo al ritmo de cada ejercicio más un ritmo suave de recuperación durante los descansos. Así, entrenar piernas o cuerpo completo estima más gasto que entrenar brazos o core, en lugar de dar el mismo número genérico para todo.

El perfil (peso, estatura, edad y sexo, desde el icono de perfil de Inicio) ajusta esas tasas: se calcula el metabolismo basal con Mifflin-St Jeor y se escala el gasto respecto al cuerpo de referencia. Pesar o medir más sube la estimación; cumplir años la baja. Las sesiones ya guardadas conservan las kcal con las que se registraron.

Es una estimación orientativa; sirve para comparar sesiones entre sí, no sustituye una medición.

## Idiomas

La app está en inglés y español. El inglés es el idioma por defecto: si el móvil usa otro idioma, FitCasa se abre en inglés en lugar de quedarse a medias. Cambia el idioma desde Inicio › icono de perfil › Sistema / Español / English, sin reiniciar. En Android 13 o superior también aparece en **Ajustes del teléfono › Idiomas**.

## Voz del entrenador

- Usa el motor de voz de Google si está instalado y, si no, el motor del sistema.
- Elige automáticamente la mejor voz del idioma de la app (prefiere voces instaladas, sin conexión y de mayor calidad).
- Atenúa la música del teléfono mientras habla.
- Durante el entrenamiento, el icono de ajustes de voz permite cambiar de voz, ajustar la velocidad (pausada / natural / enérgica) y probarla.
- La preferencia de voz, velocidad y activación se guarda entre sesiones.
- Si faltan las voces del idioma, la app ofrece un botón para descargarlas.

Para que suene bien, instala las voces del idioma desde **Ajustes del teléfono › Idiomas y entrada › Salida de texto a voz**.

## Cómo ejecutarlo

**Requisitos:** Android Studio (JDK y SDK de Android).

1. Abre Android Studio y elige **Open** sobre la carpeta del proyecto.
2. Deja que Gradle sincronice y corrija incompatibilidades si hace falta.
3. Ejecuta en un emulador o dispositivo con Android 7.0 (API 24) o superior.

> La interfaz se adapta a vertical y horizontal; el giro no se bloquea.

### Instalar el APK sin Android Studio

El APK de depuración se genera con:

```
gradlew assembleDebug
```

Queda en `app/build/outputs/apk/debug/app-debug.apk`. Para instalarlo en el teléfono: copia el archivo, ábrelo y acepta la instalación de orígenes desconocidos. Si ya tenías instalada la versión de AI Studio, desinstálala primero porque la firma es distinta.

> Cada quien compila con su propia firma: si no tienes keystore de depuración, Android Studio/Gradle genera uno automáticamente. La app de ejemplo se firma con `debug.keystore` incluido en la configuración; puedes eliminar la línea `signingConfig = signingConfigs.getByName("debugConfig")` del bloque `debug` de `app/build.gradle.kts` para usar el keystore por defecto de tu máquina.

### Actualizaciones

La app se actualiza desde GitHub Releases: en **Ajustes → Actualizaciones** compara su versión con la del último release publicado, descarga el APK y abre el instalador de Android.

- La primera vez hay que permitir "instalar apps desconocidas" para FitCasa; después es un solo toque.
- Solo funciona si el APK nuevo va firmado con la misma clave que el instalado. Si cambias de firma, hay que desinstalar y se pierden los datos locales.
- Al subir una etiqueta `v*`, el workflow `.github/workflows/release.yml` compila el APK y deja un release en borrador para revisarlo antes de publicarlo.

## Sin servicios externos

La app **no usa Firebase, ni cuentas, ni claves de API**: todo funciona en el teléfono y sin conexión (rutinas, animaciones, voz, historial). El único uso de red propio es el actualizador, que consulta el último release en GitHub cuando abres Ajustes; el resto de la red viene de la app de voz del sistema cuando descargas voces en español.

## Estructura

```
app/src/main/java/com/example/
├── data/           modelos, catálogo de ejercicios, Room y repositorios
├── ui/             pantallas, componentes, tema y ViewModels
└── util/           entrenador por voz (WorkoutVoiceCoach)
```

`CHANGELOG.md` — historial completo de cambios por versión.

## ¿Te resulta útil?
Una ⭐ en el repositorio ayuda a que más personas descubran FitCasa.

## Contribuir
¿Tienes una idea o encontraste un error? Abre un [issue](https://github.com/70ngas/FitCasa/issues) o envía un pull request. Toda ayuda es bienvenida.
