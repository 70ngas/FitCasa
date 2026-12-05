#requires -Version 7
<#
  Helper de ADB para FitCasa.

  Evita el problema mas comun al manejar la app por ADB: un evento DOWN que se
  queda colgado y bloquea todos los toques siguientes (el teclado sigue
  funcionando). Antes de cada tap/swipe se envia un CANCEL.

  Ejemplos:
    ./phone.ps1 devices
    ./phone.ps1 dump
    ./phone.ps1 tap "Pecho"
    ./phone.ps1 tap -Bounds 44,757,1036,962
    ./phone.ps1 tapxy -X 540 -Y 860
    ./phone.ps1 wait "Configurar Entrenamiento" -Timeout 10
    ./phone.ps1 swipe -X 540 -Y 1800 -X2 540 -Y2 800
    ./phone.ps1 key BACK
    ./phone.ps1 shot captura.png
    ./phone.ps1 start
    ./phone.ps1 wake
    ./phone.ps1 reset
    ./phone.ps1 focus

  El dispositivo se elige solo si hay exactamente uno conectado; si hay varios,
  pasa -Device <serial> o define $env:FITCASA_DEVICE.
#>
[CmdletBinding()]
param(
    [Parameter(Position = 0)]
    [ValidateSet('devices', 'dump', 'tap', 'tapxy', 'wait', 'shot', 'key', 'swipe',
                 'start', 'wake', 'reset', 'focus', 'text')]
    [string]$Command = 'dump',

    [Parameter(Position = 1)]
    [string]$Value,

    [int[]]$Bounds,
    [int]$X,
    [int]$Y,
    [int]$X2,
    [int]$Y2,
    [int]$Duration = 300,
    [int]$Timeout = 15,
    [int]$Index = 0,
    [string]$Out,
    [string]$Device = $env:FITCASA_DEVICE,
    [string]$Package = 'com.aistudio.homeworkout.zqvmep'
)

$ErrorActionPreference = 'Stop'

function Get-AdbPath {
    if ($env:ADB) { return $env:ADB }
    $candidates = @('D:/AndroidToolchain/sdk/platform-tools/adb.exe')
    if ($env:LOCALAPPDATA) {
        $candidates += Join-Path $env:LOCALAPPDATA 'Android/Sdk/platform-tools/adb.exe'
    }
    if ($env:ANDROID_HOME) {
        $candidates += Join-Path $env:ANDROID_HOME 'platform-tools/adb.exe'
    }
    foreach ($c in $candidates) {
        if ($c -and (Test-Path -LiteralPath $c)) { return $c }
    }
    $cmd = Get-Command adb -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    throw 'No encuentro adb. Define $env:ADB con la ruta a adb.exe.'
}

$script:Adb = Get-AdbPath
$script:Dev = $null

function Get-Devices {
    & $script:Adb devices | Select-Object -Skip 1 | ForEach-Object {
        if ($_ -match '^(\S+)\s+device') { $Matches[1] }
    }
}

function Resolve-Device {
    if ($Device) { return $Device }
    $list = @(Get-Devices)
    if ($list.Count -eq 0) { throw 'No hay dispositivos conectados.' }
    if ($list.Count -gt 1) {
        throw "Hay varios dispositivos: $($list -join ', '). Usa -Device <serial>."
    }
    return $list[0]
}

function Adb {
    if (-not $script:Dev) { $script:Dev = Resolve-Device }
    & $script:Adb -s $script:Dev @args
}

function Get-Ui {
    Adb shell uiautomator dump /sdcard/window.xml | Out-Null
    $raw = Adb exec-out cat /sdcard/window.xml
    if ($raw -is [array]) { $raw = $raw -join "`n" }
    if ($raw -notmatch '<hierarchy') {
        throw 'uiautomator no devolvio XML (pantalla apagada o bloqueada?).'
    }
    return [xml]$raw
}

function Reset-Touch {
    # Un DOWN sin UP deja el touchstream abierto y bloquea los taps siguientes.
    # CANCEL lo cierra; si el Android no lo soporta, no pasa nada.
    try { Adb shell input motionevent CANCEL 540 1200 | Out-Null } catch { }
}

function Get-Center([string]$bounds) {
    if ($bounds -notmatch '\[(\d+),(\d+)\]\[(\d+),(\d+)\]') {
        throw "Bounds no validos: $bounds"
    }
    $x1 = [int]$Matches[1]; $y1 = [int]$Matches[2]
    $x2 = [int]$Matches[3]; $y2 = [int]$Matches[4]
    return @([int](($x1 + $x2) / 2), [int](($y1 + $y2) / 2))
}

function Tap-XY([int]$px, [int]$py) {
    Reset-Touch
    # En varios MIUI `input tap` se ignora; con la fuente explicita si llega.
    Adb shell input touchscreen tap $px $py | Out-Null
    if ($LASTEXITCODE -ne 0) {
        Adb shell input tap $px $py | Out-Null
    }
    Start-Sleep -Milliseconds 350
}

function Find-Nodes($ui, [string]$needle) {
    $all = @($ui.SelectNodes('//node'))
    $found = @($all | Where-Object {
        ($_.text -and $_.text.IndexOf($needle, [StringComparison]::OrdinalIgnoreCase) -ge 0) -or
        ($_.'content-desc' -and $_.'content-desc'.IndexOf($needle, [StringComparison]::OrdinalIgnoreCase) -ge 0)
    })
    # Si el texto esta dentro de una tarjeta, el nodo pulsable es el padre; el
    # centro del texto sigue cayendo dentro de la tarjeta, asi que vale igual.
    $clickable = @($found | Where-Object { $_.clickable -eq 'true' })
    if ($clickable.Count -gt 0) { return $clickable }
    return $found
}

function Show-Dump {
    $ui = Get-Ui
    $ui.SelectNodes('//node') | Where-Object {
        $_.text -or $_.'content-desc' -or $_.clickable -eq 'true'
    } | ForEach-Object {
        $label = if ($_.text) { $_.text }
                 elseif ($_.'content-desc') { "desc:$($_.'content-desc')" }
                 else { '' }
        $tag = if ($_.clickable -eq 'true') { '[tap]' } else { '     ' }
        '{0} {1,-24} {2}' -f $tag, $_.bounds, $label
    }
}

switch ($Command) {
    'devices' {
        $list = @(Get-Devices)
        if ($list.Count -eq 0) { 'sin dispositivos' } else { $list }
    }
    'dump' { Show-Dump }
    'tap' {
        if ($Bounds) {
            $c = Get-Center ("[{0},{1}][{2},{3}]" -f $Bounds[0], $Bounds[1], $Bounds[2], $Bounds[3])
            Tap-XY $c[0] $c[1]
            "tap en $($c[0]),$($c[1])"
        } elseif ($Value) {
            $ui = Get-Ui
            $nodes = @(Find-Nodes $ui $Value)
            if ($nodes.Count -eq 0) { throw "No encuentro '$Value' en pantalla." }
            $n = $nodes[[Math]::Min($Index, $nodes.Count - 1)]
            $c = Get-Center $n.bounds
            Tap-XY $c[0] $c[1]
            "tap '$Value' en $($c[0]),$($c[1])"
        } else {
            throw 'Uso: tap "texto" | tap -Bounds x1,y1,x2,y2'
        }
    }
    'tapxy' {
        Tap-XY $X $Y
        "tap en $X,$Y"
    }
    'wait' {
        if (-not $Value) { throw 'Uso: wait "texto" [-Timeout 15]' }
        $deadline = (Get-Date).AddSeconds($Timeout)
        do {
            $ui = Get-Ui
            if (@(Find-Nodes $ui $Value).Count -gt 0) {
                "ok: '$Value'"
                return
            }
            Start-Sleep -Milliseconds 600
        } while ((Get-Date) -lt $deadline)
        throw "Timeout esperando '$Value' ($Timeout s)."
    }
    'shot' {
        $path = if ($Out) { $Out } elseif ($Value) { $Value }
                else { "shot-$(Get-Date -Format yyyyMMdd-HHmmss).png" }
        $dir = Split-Path -Parent $path
        if ($dir -and -not (Test-Path -LiteralPath $dir)) {
            New-Item -ItemType Directory -Force -Path $dir | Out-Null
        }
        if (-not $script:Dev) { $script:Dev = Resolve-Device }
        & $script:Adb -s $script:Dev exec-out screencap -p > $path
        "captura: $path"
    }
    'key' {
        if (-not $Value) { throw 'Uso: key BACK | key HOME | key ENTER ...' }
        $k = $Value.ToUpper()
        if ($k -notmatch '^KEYCODE_') { $k = "KEYCODE_$k" }
        Adb shell input keyevent $k | Out-Null
        "key $k"
    }
    'swipe' {
        Reset-Touch
        Adb shell input touchscreen swipe $X $Y $X2 $Y2 $Duration | Out-Null
        if ($LASTEXITCODE -ne 0) {
            Adb shell input swipe $X $Y $X2 $Y2 $Duration | Out-Null
        }
        "swipe $X,$Y -> $X2,$Y2 ($Duration ms)"
    }
    'start' {
        Adb shell monkey -p $Package -c android.intent.category.LAUNCHER 1 | Out-Null
        "app iniciada: $Package"
    }
    'wake' {
        Adb shell input keyevent KEYCODE_WAKEUP | Out-Null
        Adb shell wm dismiss-keyguard | Out-Null
        'pantalla despierta'
    }
    'reset' {
        Reset-Touch
        'touch reiniciado'
    }
    'focus' {
        $out = Adb shell dumpsys window | Select-String -Pattern 'mCurrentFocus'
        $out
    }
    'text' {
        if (-not $Value) { throw 'Uso: text "texto a escribir"' }
        $escaped = $Value -replace ' ', '%s'
        Adb shell input text $escaped | Out-Null
        "text: $Value"
    }
}
