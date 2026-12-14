# Animaciones Lottie propias de FitCasa

Generador de las 28 animaciones vectoriales que no vienen de LottieFiles
(calentamiento, abdomen, pecho, tríceps, espalda, cuerpo completo y palo). Los
JSON resultantes están en `app/src/main/assets/exercises/lottie/`.

## Regenerar

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File tools/lottie/gen-abs.ps1
```

Cada `gen-*.ps1` reescribe sus JSON completos:

| Script | Animaciones |
| --- | --- |
| `gen-abs.ps1` | `reverse_plank_leg_lift` (`bicycle_crunches` está sustituida) |
| `gen-prone.ps1` | `prone_elbow_lift`, `scapula_push_up` (`mountain_climbers` está sustituida) |
| `gen-pushups.ps1` | `push_ups_knees` (`push_ups_diamond` y `push_ups_standard` están sustituidas) |
| `gen-triceps.ps1` | `kneeling_triceps_extension`, `side_push_up`, `body_up` (`triceps_dips_floor` está sustituida) |
| `gen-misc.ps1` | `towel_squat_row`, `warmup_ankle_circles`, `warmup_wrist_circles` |
| `gen-stick.ps1` | `stick_shoulder_pass`, `stick_torso_twist`, `stick_overhead_press`, `stick_side_bend`, `stick_good_morning`, `stick_shoulder_windmill`, `stick_woodchopper`, `stick_wrist_rolls`, `stick_knee_raise` (`stick_back_squat` está sustituida) |
| `gen-figura.ps1` | `superman`, `push_ups_diamond`, `wall_push_ups`, `triceps_dips_floor` |
| `gen-figura2.ps1` | las 15 redibujadas: `high_knees`, `squats_bodyweight`, `jumping_jacks`, `lateral_stretch`, `wall_sit`, `triceps_dips`, `biceps_self_resistance`, `crunches`, `glute_bridge`, `cobra_stretch`, `sphinx_hold`, `lunges_alternating`, `close_grip_push_ups`, `inverted_row_table`, `burpees` |
| `gen-pilates.py` | las 8 de Pilates de suelo: `pilates_hundred`, `pilates_roll_up`, `pilates_leg_circles`, `pilates_single_leg_stretch`, `pilates_double_leg_stretch`, `pilates_spine_stretch`, `pilates_swan`, `pilates_swimming` (puerto en Python del rig de `lib-figura.ps1`) |
| `gen-fix.ps1` | las 8 corregidas: `crunches`, `biceps_self_resistance`, `glute_bridge`, `prone_elbow_lift`, `push_ups_diamond`, `wall_push_ups`, `body_up`, `superman` |

`gen-figura.ps1` dibuja la figura con volumen (camiseta lima, pantalón
grafito, zapatillas) y resuelve brazos y piernas por IK cuando la mano o el pie
quedan clavados. Sustituye a los generadores anteriores de esas cuatro.

`gen-figura2.ps1` redibuja las 15 animaciones de terceros que no tenían un
equivalente decente. Solo escribe esas 15, así que se puede ejecutar sin miedo a
pisar las protegidas. Apoya todo el cuerpo en `lib-figura.ps1`:

- `Fig` monta la figura por parenting: el torso gira sobre la cadera, y la
  cabeza, los brazos y la raíz nula cuelgan de él. Las posturas se dan como
  posiciones absolutas de cadera/hombro/rodilla/tobillo/pie; la raíz solo
  traslada la cadera.
- `LegChain3` resuelve cada pierna con IK de tobillo fijo: el pie no se despega
  en sentadillas, zancadas o burpees.
- `TorsoShapes` recibe el extremo del cuello. En poses tumbadas la cabeza queda
  al lado del hombro, así que hay que pasar `neck` en la pose 0 o la cabeza se
  ve despegada del tronco (pasó en `crunches`, `biceps_self_resistance`,
  `cobra_stretch` y `sphinx_hold`).
- Los deltas de rotación se envuelven con `Norm180` a (-180, 180]: sin eso un
  giro aparentemente pequeño se interpola por el lado largo y el pie barre bajo
  el suelo (pasó al saltar atrás en `burpees`).
- `MatLayer`/`FloorLayer` añaden colchoneta o suelo. Para medir `box` se ocultan
  esas capas (y solo esas) y se queda la caja de la figura y del mobiliario
  (`pared`, `mesa`, `silla`), que también debe caber en la tarjeta.

**Antes de ejecutar un generador, mira la tabla:** varios escriben animaciones
que ya se sustituyeron por una de LottieFiles o por `gen-figura.ps1`. Si se
ejecutan sin cuidado, pisan la versión buena. Copia esas animaciones a
`%TEMP%`, ejecuta el generador y restaura las sustituidas. Las protegidas son:
`bicycle_crunches`, `mountain_climbers`, `push_ups_diamond`,
`push_ups_standard`, `plank`, `triceps_dips_floor`, `wall_push_ups` y
`stick_back_squat`.

Los generadores antiguos de `superman`, `push_ups_diamond`, `wall_push_ups` y
`triceps_dips_floor` quedan sustituidos por `gen-figura.ps1`; no hay que
ejecutarlos o pisarán la versión nueva.

## Revisar

- `check.ps1 -keys 0,9,18 -outName hoja` — hoja de control con 6 fotogramas de
  una animación en una rejilla. Añade `-bg '18,24,27'` para revisarla sobre el
  carbón de la app.
- `galeria.ps1` / `galeria-propia.ps1` — tiras de 8 fotogramas y una galería
  `index.html` con las imágenes incrustadas. Se sirve con
  `python -m http.server` desde la carpeta temporal que imprimen.

## Encuadre en la app

`app/src/main/assets/exercises/lottie/canvas.json` guarda, por animación:

- `canvas`: `dark` o `light`, el fondo de la tarjeta.
- `comp`: `[ancho, alto]` reales del JSON.
- `box`: `[x0, y0, x1, y1]` del dibujo visible, medido sobre todos los fotogramas
  (unión). Se calcula pintando la animación con lottie-web y leyendo el alfa.

`ExerciseMediaView` encuadra con `box` y `comp`: escala la caja para que quepa
entera en la tarjeta, la centra y aplica el transformación con `graphicsLayer`.
Así ninguna figura se sale ni se corta al moverse. `zoom` y `anchor` solo se
usan si falta `box`/`comp` (respaldo antiguo). Si se rediseña una animación hay
que volver a medir su `box`; si no, el encuadre se queda con la caja vieja.

## Reglas del formato (importante)

- **Nada de `rx`/`ry`/`rz` en las capas.** Son propiedades 3D: si aparecen en una
  composición 2D (`ddd: 0`), el reproductor Lottie descarta la capa entera y la
  animación se ve vacía o congelada. Ya pasó una vez.
- Las formas se dibujan con coordenadas absolutas del lienzo y el `tr` del grupo
  usa `p = a = pivote`, así que el giro positivo es horario en pantalla.
- El orden del array `layers` va de frente a fondo: la **primera** capa se pinta
  encima (igual que la primera forma de un grupo). Por eso la cabeza de
  `superman` va la primera: si va la última, el brazo la tapa.
- El padre de una capa es `parent` (el `ind` del padre), **no** `pr`. Con `pr`
  Lottie ignora el parenting y las extremidades se quedan en su posición base.
- `Frame` (en `gen-figura.ps1`) añade una capa nula raíz y desplaza el dibujo
  para recortar el lienzo al contenido; sin eso, `ContentScale.Fit` deja la
  figura diminuta en la tarjeta.
- Lottie es 2D por capas: no se puede girar en 3D, solo rotar, trasladar y
  cambiar de tamaño.
- Los scripts están en ASCII/ANSI sin BOM: PowerShell 5 los lee como ANSI, así
  que hay que evitar acentos en los literales o guardarlos en UTF-8 con BOM.
