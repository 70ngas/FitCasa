# Figura humana ilustrada para las animaciones que no tienen equivalente
# gratuito en LottieFiles. Mismo rig de capsulas que lib.ps1, pero con volumen:
# torso de camiseta, pantalon, pelo, manos y zapatillas.
$repo = Split-Path (Split-Path $PSScriptRoot -Parent) -Parent
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'lib.ps1')

# Paleta gym (misma que la app)
$script:skin      = Col 0.878 0.761 0.682
$script:skinShade = Col 0.800 0.678 0.596
$script:shirt     = Col 0.784 0.980 0.294
$script:shirtShade= Col 0.694 0.902 0.235
$script:pants     = Col 0.227 0.267 0.290
$script:pantsShade= Col 0.161 0.192 0.208
$script:hair      = Col 0.227 0.165 0.125
$script:shoe      = Col 0.910 0.930 0.900
$script:shoeSole  = Col 0.784 0.980 0.294
$script:mat       = Col 0.106 0.129 0.145
$script:matEdge   = Col 0.153 0.180 0.196
$script:wall      = Col 0.169 0.196 0.212
$script:wallEdge  = Col 0.220 0.251 0.271

# ---------------------------------------------------------------- piezas
# Cabeza de perfil. $dir = 1 mira a la derecha, -1 a la izquierda.
# En Lottie el primer shape de la lista se pinta encima: pelo al final (detras)
# y cara/ojos/boca delante, si no la melena tapa la cara.
function HeadShapes([double]$cx, [double]$cy, [double]$sc, [int]$dir = 1) {
  @(
    (Filled 'boca' (Ellipse ($cx + 28 * $sc * $dir) ($cy + 30 * $sc) (12 * $sc) (5 * $sc)) $script:skinShade),
    (Filled 'ojo' (Ellipse ($cx + 24 * $sc * $dir) ($cy + 2 * $sc) (10 * $sc) (8 * $sc)) $script:hair),
    (Filled 'oreja' (Ellipse ($cx - 30 * $sc * $dir) ($cy + 10 * $sc) (10 * $sc) (14 * $sc)) $script:skinShade),
    (Filled 'cara' (Ellipse ($cx + 2 * $sc * $dir) ($cy + 4 * $sc) (78 * $sc) (84 * $sc)) $script:skin),
    (Filled 'pelo' (Ellipse ($cx - 6 * $sc * $dir) ($cy - 10 * $sc) (92 * $sc) (90 * $sc)) $script:hair)
  )
}

# Caja redondeada entre dos puntos, con radio fijo (no capsula).
function Box([string]$name, [double]$x1, [double]$y1, [double]$x2, [double]$y2,
             [double]$w, [double]$rad, [array]$color) {
  $dx = $x2 - $x1; $dy = $y2 - $y1
  $len = [math]::Sqrt($dx * $dx + $dy * $dy)
  $ang = [math]::Atan2($dy, $dx) * 180 / [math]::PI
  $mx = ($x1 + $x2) / 2; $my = ($y1 + $y2) / 2
  [ordered]@{
    ty = 'gr'; nm = $name; hd = $false
    it = @(
      [ordered]@{ ty = 'rc'; d = 1; s = @{ a = 0; k = @($len, $w) }; p = @{ a = 0; k = @($mx, $my) }; r = @{ a = 0; k = $rad }; nm = 'caja' },
      [ordered]@{ ty = 'fl'; c = @{ a = 0; k = $color }; o = @{ a = 0; k = 100 }; r = 1; bm = 0; nm = 'relleno' },
      [ordered]@{ ty = 'tr'
        p = @{ a = 0; k = @($mx, $my) }; a = @{ a = 0; k = @($mx, $my) }; s = @{ a = 0; k = @(100, 100) }
        r = @{ a = 0; k = $ang }; o = @{ a = 0; k = 100 }; sk = @{ a = 0; k = 0 }; sa = @{ a = 0; k = 0 }; nm = 'transform'
      }
    )
    np = 3
  }
}

# Cadera con pantalon, camiseta y cuello hasta la base del craneo.
function TorsoShapes([double]$hx, [double]$hy, [double]$sx, [double]$sy, [double]$w,
                     [double]$nkx, [double]$nky) {
  $px = $hx + ($sx - $hx) * 0.22
  $py = $hy + ($sy - $hy) * 0.22
  @(
    (Limb 'cuello' ($sx - 4) ($sy + 4) $nkx $nky 26 $script:skin),
    (Box 'camiseta' ($hx - 10) $hy $sx $sy $w 30 $script:shirt),
    (Box 'pantalon' ($hx - 18) $hy $px $py ($w + 2) 12 $script:pants)
  )
}

# Muslo con pantalon, pantorrilla de piel y zapatilla con puntera.
function LegShapes([double]$hx, [double]$hy, [double]$kx, [double]$ky,
                   [double]$ax, [double]$ay, [double]$tx, [double]$ty,
                   [double]$thighW, [double]$calfW,
                   [array]$cThigh, [array]$cCalf) {
  if ($null -eq $cThigh) { $cThigh = $script:pants }
  if ($null -eq $cCalf) { $cCalf = $script:skin }
  @(
    (Limb 'muslo' $hx $hy $kx $ky $thighW $cThigh),
    (Limb 'pantorrilla' $kx $ky $ax $ay $calfW $cCalf),
    (Limb 'zapatilla' $ax $ay $tx $ty ($calfW - 2) $script:shoe),
    (Filled 'puntera' (Ellipse ($tx + 2) ($ty + 2) 26 24) $script:shoeSole)
  )
}

# Brazo completo con mano.
function ArmShapes([double]$sx, [double]$sy, [double]$ex, [double]$ey,
                   [double]$mx, [double]$my, [double]$uw, [double]$fw) {
  @(
    (Limb 'brazo' $sx $sy $ex $ey $uw $script:skin),
    (Limb 'antebrazo' $ex $ey $mx $my $fw $script:skin),
    (Filled 'mano' (Ellipse $mx $my ($fw + 6) ($fw - 2)) $script:skin)
  )
}

# ---------------------------------------------------------------- capas
function Head([int]$ind, [double]$cx, [double]$cy, [int]$parent, [double]$pvx, [double]$pvy, $r, [double]$sc = 1, [int]$dir = 1) {
  $l = ShapeLayer 'cabeza' $ind (HeadShapes $cx $cy $sc $dir) $r @($pvx, $pvy)
  $l['parent'] = $parent
  $l
}

function Torso([int]$ind, [double]$hx, [double]$hy, [double]$sx, [double]$sy, [double]$w,
               [int]$parent, $r, [double]$nkx, [double]$nky) {
  $l = ShapeLayer 'torso' $ind (TorsoShapes $hx $hy $sx $sy $w $nkx $nky) $r @($hx, $hy)
  if ($parent -gt 0) { $l['parent'] = $parent }
  $l
}

function Arm([string]$name, [int]$ind, [double]$sx, [double]$sy, [double]$ex, [double]$ey,
             [double]$mx, [double]$my, [double]$uw, [double]$fw, [int]$parent, $r) {
  $upper = ShapeLayer "$($name)_brazo" $ind @(
    (Limb 'brazo' $sx $sy $ex $ey $uw $script:skin)
  ) $r @($sx, $sy)
  $upper['parent'] = $parent

  $fore = ShapeLayer "$($name)_antebrazo" ($ind + 1) @(
    (Limb 'antebrazo' $ex $ey $mx $my $fw $script:skin),
    (Filled 'mano' (Ellipse $mx $my ($fw + 6) ($fw - 2)) $script:skin)
  ) @{ a = 0; k = 0 } @($ex, $ey)
  $fore['parent'] = $ind
  , @($upper, $fore)
}

function Leg([string]$name, [int]$ind, [double]$hx, [double]$hy, [double]$kx, [double]$ky,
             [double]$ax, [double]$ay, [double]$tx, [double]$ty,
             [double]$thighW, [double]$calfW, [int]$parent, $r,
             [array]$cThigh, [array]$cCalf) {
  $thigh = ShapeLayer "$($name)_muslo" $ind @(
    (Limb 'muslo' $hx $hy $kx $ky $thighW $(if ($cThigh) { $cThigh } else { $script:pants }))
  ) $r @($hx, $hy)
  $thigh['parent'] = $parent

  $calf = ShapeLayer "$($name)_pantorrilla" ($ind + 1) @(
    (Limb 'pantorrilla' $kx $ky $ax $ay $calfW $(if ($cCalf) { $cCalf } else { $script:skin })),
    (Limb 'zapatilla' $ax $ay $tx $ty ($calfW - 2) $script:shoe),
    (Filled 'puntera' (Ellipse ($tx + 2) ($ty + 2) 26 24) $script:shoeSole)
  ) @{ a = 0; k = 0 } @($kx, $ky)
  $calf['parent'] = $ind
  , @($thigh, $calf)
}

# Capa nula que desplaza todo el dibujo. Permite recortar el lienzo al tamano
# de la figura: con ContentScale.Fit, un lienzo 1000x380 dejaba la figura
# diminuta en la tarjeta; uno ajustado la ocupa casi entera.
function Frame([array]$layers, [double]$ox, [double]$oy) {
  $root = [ordered]@{
    ddd = 0; ind = 99; ty = 3; nm = 'raiz'; sr = 1
    ks = [ordered]@{
      o = @{ a = 0; k = 100 }
      r = @{ a = 0; k = 0 }
      p = @{ a = 0; k = @(-$ox, -$oy) }
      a = @{ a = 0; k = @(0, 0) }
      s = @{ a = 0; k = @(100, 100, 100) }
    }
    ao = 0; ip = 0; op = 60; st = 0; bm = 0
  }
  foreach ($l in $layers) { if ($null -eq $l['parent']) { $l['parent'] = 99 } }
  , (@($root) + $layers)
}

# ---------------------------------------------------------------- SUPERMAN
# Boca abajo: brazos al frente y piernas atras se elevan a la vez.
$W = 1000; $H = 380
$frames = @(0, 18, 30, 42, 60)

$hipX = 410; $hipY = 202
$shX  = 612; $shY  = 196
$headX = 684; $headY = 212
$elX  = 740; $elY  = 168
$haX  = 868; $haY  = 140
$knX  = 292; $knY  = 214
$anX  = 186; $anY  = 224
$toX  = 104; $toY  = 206

$bodyRot  = @(0, -6, -6, -6, 0)
$armRot   = @(0, -7, -8, -7, 0)
$legRot   = @(0, 16, 18, 16, 0)
$headRot  = @(0, -6, -6, -6, 0)

$matLayer = StaticLayer 'colchoneta' 1 @(
  (Filled 'colchoneta' (Rect 520 268 780 28 14) $script:mat),
  (Filled 'borde' (Rect 520 286 780 8 4) $script:matEdge)
)

$body = Torso 5 $hipX $hipY $shX $shY 90 0 (RotKeys $frames $bodyRot) 686 230

# Las dos extremidades de cada lado se separan un poco en vertical y giran con
# amplitudes distintas para que se lean las dos, no una sola masa.
$farLegRot = @(0, 11, 13, 11, 0)
$farArmRot = @(0, -4, -5, -4, 0)

$farLeg  = Leg 'pierna_lejana' 2 $hipX ($hipY - 20) $knX ($knY - 20) $anX ($anY - 20) $toX ($toY - 20) 38 28 5 (RotKeys $frames $farLegRot) $script:pantsShade $script:skinShade
$farArm  = Arm 'brazo_lejano' 3 ($shX - 4) ($shY - 14) ($elX - 4) ($elY - 14) ($haX - 4) ($haY - 14) 30 24 5 (RotKeys $frames $farArmRot)

$nearLeg = Leg 'pierna_cercana' 7 $hipX ($hipY + 6) $knX ($knY + 6) $anX ($anY + 6) $toX ($toY + 6) 42 32 5 (RotKeys $frames $legRot)
$nearArm = Arm 'brazo_cercano' 9 ($shX + 4) ($shY + 4) ($elX + 4) ($elY + 4) ($haX + 4) ($haY + 4) 34 26 5 (RotKeys $frames $armRot)

$headLayer = Head 11 $headX $headY 5 ($shX + 16) ($shY + 8) (RotKeys $frames $headRot) 0.95

$superLayers = @($headLayer) + @($matLayer) + $farLeg + $farArm + @($body) + $nearLeg + $nearArm
Write-Anim 'superman' 860 320 30 (Frame $superLayers 69.5 45)

# ---------------------------------------------------------------- FLEXION
# Cuerpo rigido que gira sobre el tobillo; la mano queda clavada y el codo se
# resuelve por IK. $kneel = apoyo en rodillas en vez de pies.
function PushUp([string]$name, [bool]$kneel, [double]$depth, [int]$dir) {
  $handX = 216; $handY = 322
  $l1 = 66; $l2 = 62
  $s0x = 300; $s0y = 236
  $hipX = 566; $hipY = 254

  if ($kneel) {
    $kneeX = 636; $kneeY = 322; $ankX = 760; $ankY = 296; $toeX = 806; $toeY = 288
    $pivotX = $kneeX; $pivotY = $kneeY
  } else {
    $kneeX = 686; $kneeY = 290; $ankX = 800; $ankY = 316; $toeX = 852; $toeY = 326
    $pivotX = $ankX; $pivotY = $ankY
  }

  $shapes = @()
  $shapes += LegShapes $hipX ($hipY - 12) $kneeX ($kneeY - 12) $ankX ($ankY - 10) $toeX ($toeY - 8) 42 30 $script:pantsShade $script:skinShade
  $shapes += LegShapes $hipX ($hipY + 4) $kneeX ($kneeY + 4) $ankX ($ankY + 2) $toeX ($toeY + 2) 46 32
  $shapes += TorsoShapes $hipX $hipY $s0x $s0y 76 ($s0x - 40 * $dir) ($s0y - 4)
  $shapes += HeadShapes ($s0x - 58 * $dir) ($s0y - 14) 0.86 (-$dir)

  $rotKeys = @(); $thetaKeys = @(); $phiKeys = @(); $pKeys = @()
  $e0 = Codo $s0x $s0y $handX $handY $l1 $l2
  foreach ($f in $frames) {
    $r = if ($f -eq 0 -or $f -ge 46) { 0 } else { $depth }
    $rotKeys += $r
    $s = RotPt $s0x $s0y $pivotX $pivotY $r
    $e = Codo $s[0] $s[1] $handX $handY $l1 $l2
    $theta = (AngDeg ($e[0] - $s[0]) ($e[1] - $s[1])) - (AngDeg ($e0[0] - $s0x) ($e0[1] - $s0y))
    $phi = (AngDeg ($handX - $e[0]) ($handY - $e[1])) - (AngDeg ($handX - $e0[0]) ($handY - $e0[1])) - $theta
    $thetaKeys += [math]::Round($theta, 2)
    $phiKeys += [math]::Round($phi, 2)
    $pKeys += , @([math]::Round($s[0], 2), [math]::Round($s[1], 2))
  }

  $matLayer = StaticLayer 'colchoneta' 1 @(
    (Filled 'colchoneta' (Rect 525 340 750 26 13) $script:mat),
    (Filled 'borde' (Rect 525 357 750 8 4) $script:matEdge)
  )

  $bodyLayer = ShapeLayer 'cuerpo' 2 $shapes (RotKeys $frames $rotKeys) @($pivotX, $pivotY)

  $hand = StaticLayer 'mano_apoyo' 3 @(
    (Filled 'mano' (Rect $handX ($handY + 6) 54 20 10) $script:skin)
  )

  $upper = ShapeLayer 'brazo' 4 @(
    (Limb 'brazo' $s0x $s0y $e0[0] $e0[1] 36 $script:skin)
  ) (RotKeys $frames $thetaKeys) @($s0x, $s0y)
  $upper.ks.p = MoveKeys $frames $pKeys

  $fore = ChildLayer 'antebrazo' 5 4 @(
    (Limb 'antebrazo' $e0[0] $e0[1] $handX $handY 30 $script:skin)
  ) (RotKeys $frames $phiKeys) @($e0[0], $e0[1])

  Write-Anim $name 800 320 30 (Frame @($matLayer, $bodyLayer, $hand, $upper, $fore) 125 108)
}

# Diamante: manos juntas bajo el pecho, mas recorrido.
PushUp 'push_ups_diamond' $false -6.0 1

# ---------------------------------------------------------------- PARED
# Cuerpo recto inclinado hacia la pared; gira sobre los pies y la mano queda
# clavada en el panel. Mismo IK de dos huesos que la flexion.
function WallPush([string]$name, [double]$depth) {
  $w = 720; $h = 920
  $ankX = 560; $ankY = 830
  $shX = 345; $shY = 462
  $hipX = 442; $hipY = 628
  $knX = 506; $knY = 738
  $toX = 502; $toY = 850
  $handX = 172; $handY = 440
  $l1 = 90; $l2 = 84

  $shapes = @()
  $shapes += LegShapes $hipX $hipY $knX $knY $ankX $ankY $toX $toY 50 36
  $shapes += TorsoShapes $hipX $hipY $shX $shY 80 316 452
  $shapes += HeadShapes 300 442 0.90 -1

  $e0 = Codo $shX $shY $handX $handY $l1 $l2
  $rotKeys = @(); $thetaKeys = @(); $phiKeys = @(); $pKeys = @()
  foreach ($f in $frames) {
    $r = if ($f -eq 0 -or $f -ge 42) { 0 } else { $depth }
    $rotKeys += $r
    $s = RotPt $shX $shY $ankX $ankY $r
    $e = Codo $s[0] $s[1] $handX $handY $l1 $l2
    $theta = (AngDeg ($e[0] - $s[0]) ($e[1] - $s[1])) - (AngDeg ($e0[0] - $shX) ($e0[1] - $shY))
    $phi = (AngDeg ($handX - $e[0]) ($handY - $e[1])) - (AngDeg ($handX - $e0[0]) ($handY - $e0[1])) - $theta
    $thetaKeys += [math]::Round($theta, 2)
    $phiKeys += [math]::Round($phi, 2)
    $pKeys += , @([math]::Round($s[0], 2), [math]::Round($s[1], 2))
  }

  $scene = StaticLayer 'escena' 1 @(
    (Filled 'panel' (Rect 120 470 66 760 8) $script:wall),
    (Filled 'canto' (Rect 156 470 10 760 4) $script:wallEdge),
    (Filled 'suelo' (Rect 440 862 540 24 12) $script:mat),
    (Filled 'borde' (Rect 440 878 540 8 4) $script:matEdge)
  )

  $bodyLayer = ShapeLayer 'cuerpo' 2 $shapes (RotKeys $frames $rotKeys) @($ankX, $ankY)

  $hand = StaticLayer 'mano_apoyo' 3 @(
    (Filled 'mano' (Rect ($handX - 4) $handY 24 52 10) $script:skin)
  )

  $upper = ShapeLayer 'brazo' 4 @(
    (Limb 'brazo' $shX $shY $e0[0] $e0[1] 36 $script:skin)
  ) (RotKeys $frames $thetaKeys) @($shX, $shY)
  $upper.ks.p = MoveKeys $frames $pKeys

  $fore = ChildLayer 'antebrazo' 5 4 @(
    (Limb 'antebrazo' $e0[0] $e0[1] $handX $handY 30 $script:skin)
  ) (RotKeys $frames $phiKeys) @($e0[0], $e0[1])

  Write-Anim $name 680 860 30 (Frame @($scene, $bodyLayer, $hand, $upper, $fore) 58.5 52)
}

WallPush 'wall_push_ups' -4.0

# ---------------------------------------------------------------- FONDOS
# Sentado de espaldas a la silla, manos en el asiento y piernas extendidas.
# El cuerpo baja y avanza; el brazo y la pierna se resuelven por IK para que
# mano y pie no se despeguen.
function DipsFloor([string]$name, [double]$dx, [double]$dy) {
  $w = 900; $h = 640
  $handX = 300; $handY = 428
  $shX = 395; $shY = 390
  $hipX = 530; $hipY = 470
  $elX = 352; $elY = 430
  $knX = 650; $knY = 505
  $ankX = 760; $ankY = 535

  $l1 = [math]::Sqrt(($elX - $shX) * ($elX - $shX) + ($elY - $shY) * ($elY - $shY))
  $l2 = [math]::Sqrt(($handX - $elX) * ($handX - $elX) + ($handY - $elY) * ($handY - $elY))
  $thL = [math]::Sqrt(($knX - $hipX) * ($knX - $hipX) + ($knY - $hipY) * ($knY - $hipY))
  $caL = [math]::Sqrt(($ankX - $knX) * ($ankX - $knX) + ($ankY - $knY) * ($ankY - $knY))

  $baseTh = AngDeg ($knX - $hipX) ($knY - $hipY)
  $baseCa = AngDeg ($ankX - $knX) ($ankY - $knY)
  $baseUp = AngDeg ($elX - $shX) ($elY - $shY)
  $baseFo = AngDeg ($handX - $elX) ($handY - $elY)

  $deltas = @(); $thD = @(); $caD = @(); $foD = @(); $thK = @(); $phK = @(); $pK = @()
  foreach ($f in $frames) {
    $on = if ($f -eq 0 -or $f -ge 42) { 0 } else { 1 }
    $d = @(([double]$dx * [double]$on), ([double]$dy * [double]$on))
    $deltas += , $d

    $hp = @(($hipX + $d[0]), ($hipY + $d[1]))
    $kn = Codo $hp[0] $hp[1] $ankX $ankY $thL $caL 1
    $th = AngDeg ($kn[0] - $hp[0]) ($kn[1] - $hp[1])
    $ca = AngDeg ($ankX - $kn[0]) ($ankY - $kn[1])
    $thD += [math]::Round($th - $baseTh, 2)
    $caD += [math]::Round(($ca - $baseCa) - ($th - $baseTh), 2)
    $foD += [math]::Round(-(($ca - $baseCa)), 2)

    $sp = @(($shX + $d[0]), ($shY + $d[1]))
    $el = Codo $sp[0] $sp[1] $handX $handY $l1 $l2 1
    $up = AngDeg ($el[0] - $sp[0]) ($el[1] - $sp[1])
    $fo = AngDeg ($handX - $el[0]) ($handY - $el[1])
    $thK += [math]::Round($up - $baseUp, 2)
    $phK += [math]::Round(($fo - $baseFo) - ($up - $baseUp), 2)
    $pK += , @([math]::Round($sp[0], 2), [math]::Round($sp[1], 2))
  }

  $ground = StaticLayer 'silla_suelo' 1 @(
    (Filled 'suelo' (Rect 450 556 780 22 11) $script:mat),
    (Filled 'borde' (Rect 450 572 780 8 4) $script:matEdge),
    (Filled 'pata_tras' (Rect 185 486 20 140 8) $script:wall),
    (Filled 'pata_delantera' (Rect 302 486 20 140 8) $script:wall),
    (Filled 'respaldo' (Rect 166 330 24 178 10) $script:wall),
    (Filled 'asiento' (Rect 240 438 170 26 10) $script:wall),
    (Filled 'canto_asiento' (Rect 240 452 170 8 4) $script:wallEdge)
  )

  $body = MoveLayer 'cuerpo' 3 (@(
      (Limb 'brazo_lejano' ($shX + 8) ($shY + 10) ($elX + 8) ($elY + 10) 28 $script:skinShade),
      (Limb 'antebrazo_lejano' ($elX + 8) ($elY + 10) ($handX + 10) ($handY + 6) 24 $script:skinShade)
    ) + (TorsoShapes $hipX $hipY $shX $shY 80 408 356) + (HeadShapes 410 338 0.85 1)) (MoveKeys $frames $deltas) @(0, 0)

  $thigh = ChildLayer 'muslo' 4 3 @(
    (Limb 'muslo' $hipX $hipY $knX $knY 56 $script:pants)
  ) (RotKeys $frames $thD) @($hipX, $hipY)

  $calf = ChildLayer 'pantorrilla' 5 4 @(
    (Limb 'pantorrilla' $knX $knY $ankX $ankY 42 $script:skin)
  ) (RotKeys $frames $caD) @($knX, $knY)

  $foot = ChildLayer 'pie' 6 5 @(
    (Limb 'zapatilla' $ankX $ankY ($ankX + 55) ($ankY + 6) 32 $script:shoe),
    (Filled 'puntera' (Ellipse ($ankX + 57) ($ankY + 8) 26 24) $script:shoeSole)
  ) (RotKeys $frames $foD) @($ankX, $ankY)

  $hand = StaticLayer 'mano_apoyo' 7 @(
    (Filled 'mano' (Rect $handX ($handY + 4) 50 18 9) $script:skin)
  )

  $upper = ShapeLayer 'brazo' 8 @(
    (Limb 'brazo' $shX $shY $elX $elY 34 $script:skin)
  ) (RotKeys $frames $thK) @($shX, $shY)
  $upper.ks.p = MoveKeys $frames $pK

  $fore = ChildLayer 'antebrazo' 9 8 @(
    (Limb 'antebrazo' $elX $elY $handX $handY 30 $script:skin)
  ) (RotKeys $frames $phK) @($elX, $elY)

  Write-Anim $name 820 420 30 (Frame @($ground, $body, $thigh, $calf, $foot, $hand, $upper, $fore) 40 198.5)
}

DipsFloor 'triceps_dips_floor' 7 35
