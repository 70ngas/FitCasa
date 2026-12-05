# Helper de ADB para FitCasa

`phone.ps1` envuelve `adb` para manejar la app sin pelearse con coordenadas.
Antes de cada toque envía un `input motionevent CANCEL`: un evento DOWN que se
queda colgado bloquea todos los taps siguientes (el teclado sigue funcionando y
parece que la app se ha congelado). Los toques y deslizamientos usan
`input touchscreen ...` porque en este móvil `input tap` a secas se ignora.

## Uso

```powershell
# Ver el dispositivo conectado
./phone.ps1 devices

# Texto y zonas pulsables de la pantalla actual
./phone.ps1 dump

# Tocar por texto (busca text o content-desc, sin distinguir mayúsculas)
./phone.ps1 tap "Pecho"

# Tocar por bounds de uiautomator: [x1,y1][x2,y2]
./phone.ps1 tap -Bounds 44,757,1036,962

# Tocar por coordenadas
./phone.ps1 tapxy -X 540 -Y 860

# Esperar a que aparezca un texto
./phone.ps1 wait "Configurar Entrenamiento" -Timeout 10

# Captura de pantalla
./phone.ps1 shot captura.png

# Teclas y gestos
./phone.ps1 key BACK
./phone.ps1 swipe -X 540 -Y 1800 -X2 540 -Y2 800

# Abrir la app / despertar la pantalla / soltar un toque colgado
./phone.ps1 start
./phone.ps1 wake
./phone.ps1 reset
```

## Notas

- El paquete por defecto es `com.aistudio.homeworkout.zqvmep`; se puede cambiar
  con `-Package`.
- Con varios dispositivos conectados, pasa `-Device <serial>` o define
  `$env:FITCASA_DEVICE`.
- Si `tap` no cambia nada, prueba `./phone.ps1 reset` y repite. Si sigue igual,
  revisa que la pantalla esté despierta (`./phone.ps1 wake`).
- En MIUI, si los toques por ADB no llegan nunca, hay que activar
  **Opciones de desarrollador → Depuración USB (Ajustes de seguridad)**.
