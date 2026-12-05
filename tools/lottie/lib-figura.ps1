# Biblioteca de figura ilustrada para las animaciones redibujadas.
# Reutiliza el rig de lib.ps1 (capsulas, colores, Frame) y anade cadenas con
# hombro/codo/mano y cadera/rodilla/tobillo/pie, ademas de un cuerpo completo
# montado con parenting para que las poses se lean sin deformarse.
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

function HeadShapes([double]$cx, [double]$cy, [double]$sc, [int]$dir = 1) {
  @(
    (Filled 'boca' (Ellipse ($cx + 28 * $sc * $dir) ($cy + 30 * $sc) (12 * $sc) (5 * $sc)) $script:skinShade),
    (Filled 'ojo' (Ellipse ($cx + 24 * $sc * $dir) ($cy + 2 * $sc) (10 * $sc) (8 * $sc)) $script:hair),
    (Filled 'oreja' (Ellipse ($cx - 30 * $sc * $dir) ($cy + 10 * $sc) (10 * $sc) (14 * $sc)) $script:skinShade),
    (Filled 'cara' (Ellipse ($cx + 2 * $sc * $dir) ($cy + 4 * $sc) (78 * $sc) (84 * $sc)) $script:skin),
    (Filled 'pelo' (Ellipse ($cx - 6 * $sc * $dir) ($cy - 10 * $sc) (92 * $sc) (90 * $sc)) $script:hair)
  )
}

# Cabeza de frente para ejercicios simetricos (saltos, estiramiento lateral).
function HeadFrontShapes([double]$cx, [double]$cy, [double]$sc) {
  @(
    (Filled 'boca' (Ellipse $cx ($cy + 26 * $sc) (18 * $sc) (5 * $sc)) $script:skinShade),
    (Filled 'ojo_i' (Ellipse ($cx - 14 * $sc) ($cy + 2 * $sc) (8 * $sc) (10 * $sc)) $script:hair),
    (Filled 'ojo_d' (Ellipse ($cx + 14 * $sc) ($cy + 2 * $sc) (8 * $sc) (10 * $sc)) $script:hair),
    (Filled 'oreja_i' (Ellipse ($cx - 38 * $sc) ($cy + 8 * $sc) (10 * $sc) (15 * $sc)) $script:skinShade),
    (Filled 'oreja_d' (Ellipse ($cx + 38 * $sc) ($cy + 8 * $sc) (10 * $sc) (15 * $sc)) $script:skinShade),
    (Filled 'cara' (Ellipse $cx ($cy + 4 * $sc) (74 * $sc) (82 * $sc)) $script:skin),
    (Filled 'pelo' (Ellipse $cx ($cy - 16 * $sc) (86 * $sc) (66 * $sc)) $script:hair)
  )
}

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

# ---------------------------------------------------------------- cadenas
function AngSince($a, $b) { AngDeg ($b[0] - $a[0]) ($b[1] - $a[1]) }

# Envuelve un angulo a (-180, 180] para que las interpolaciones no giren de mas.
function Norm180([double]$a) {
  while ($a -gt 180) { $a -= 360 }
  while ($a -le -180) { $a += 360 }
  $a
}

# Pierna de 3 tramos: muslo (pantalon), pantorrilla (piel) y pie (zapatilla).
# Recibe las posiciones de cada fotograma; el pivote y las formas son la pose 0.
function LegChain3([string]$name, [int]$ind, [array]$frames, [array]$hip, [array]$knee, [array]$ankle,
                   [array]$toe, [double]$thW, [double]$calW, [double]$footW,
                   [int]$parent, [array]$cThigh, [array]$cCalf) {
  if ($null -eq $cThigh) { $cThigh = $script:pants }
  if ($null -eq $cCalf) { $cCalf = $script:skin }
  $n = $hip.Count
  $t0 = AngSince $hip[0] $knee[0]
  $s0 = AngSince $knee[0] $ankle[0]
  $f0 = AngSince $ankle[0] $toe[0]
  $tD = @(); $sD = @(); $fD = @()
  for ($i = 0; $i -lt $n; $i++) {
    $t = AngSince $hip[$i] $knee[$i]
    $s = AngSince $knee[$i] $ankle[$i]
    $f = AngSince $ankle[$i] $toe[$i]
    # Los deltas se envuelven a (-180, 180]: sin esto un giro aparentemente
    # pequeno se interpola por el lado largo y el pie barre bajo el suelo.
    $dth = Norm180 ($t - $t0)
    $tD += [math]::Round($dth, 2)
    $sD += [math]::Round((Norm180 ((Norm180 ($s - $s0)) - $dth)), 2)
    $fD += [math]::Round((Norm180 ((Norm180 ($f - $f0)) - (Norm180 ($s - $s0)))), 2)
  }
  $thigh = ShapeLayer "$($name)_muslo" $ind @(
    (Limb 'muslo' $hip[0][0] $hip[0][1] $knee[0][0] $knee[0][1] $thW $cThigh)
  ) (RotKeys $frames $tD) @($hip[0][0], $hip[0][1])
  if ($parent -gt 0) { $thigh['parent'] = $parent }

  $calf = ShapeLayer "$($name)_pantorrilla" ($ind + 1) @(
    (Limb 'pantorrilla' $knee[0][0] $knee[0][1] $ankle[0][0] $ankle[0][1] $calW $cCalf)
  ) (RotKeys $frames $sD) @($knee[0][0], $knee[0][1])
  $calf['parent'] = $ind

  $foot = ShapeLayer "$($name)_pie" ($ind + 2) @(
    (Limb 'zapatilla' $ankle[0][0] $ankle[0][1] $toe[0][0] $toe[0][1] $footW $script:shoe),
    (Filled 'puntera' (Ellipse ($toe[0][0] + 3) ($toe[0][1] + 2) 26 22) $script:shoeSole)
  ) (RotKeys $frames $fD) @($ankle[0][0], $ankle[0][1])
  $foot['parent'] = ($ind + 1)
  , @($thigh, $calf, $foot)
}

# Brazo de 2 tramos con mano. Las rotaciones ya vienen calculadas por Fig.
function ArmChain([string]$name, [int]$ind, [array]$frames, [array]$sh, [array]$el, [array]$ha,
                  [double]$uw, [double]$fw, [int]$parent, [array]$upKeys, [array]$foKeys,
                  [array]$skinCol) {
  if ($null -eq $skinCol) { $skinCol = $script:skin }
  $upper = ShapeLayer "$($name)_brazo" $ind @(
    (Limb 'brazo' $sh[0] $sh[1] $el[0] $el[1] $uw $skinCol)
  ) (RotKeys $frames $upKeys) @($sh[0], $sh[1])
  $upper['parent'] = $parent

  $fore = ShapeLayer "$($name)_antebrazo" ($ind + 1) @(
    (Limb 'antebrazo' $el[0] $el[1] $ha[0] $ha[1] $fw $skinCol),
    (Filled 'mano' (Ellipse $ha[0] $ha[1] ($fw + 6) ($fw - 2)) $skinCol)
  ) (RotKeys $frames $foKeys) @($el[0], $el[1])
  $fore['parent'] = $ind
  , @($upper, $fore)
}

# Capa nula que solo se traslada (raiz del cuerpo).
function NullMove([int]$ind, $p, [int]$op = 60) {
  [ordered]@{
    ddd = 0; ind = $ind; ty = 3; nm = 'raiz_cuerpo'; sr = 1
    ks = [ordered]@{
      o = @{ a = 0; k = 100 }
      r = @{ a = 0; k = 0 }
      p = $p
      a = @{ a = 0; k = @(0, 0) }
      s = @{ a = 0; k = @(100, 100, 100) }
    }
    ao = 0; ip = 0; op = $op; st = 0; bm = 0
  }
}

# ---------------------------------------------------------------- cuerpo
# Monta un cuerpo completo a partir de posiciones por fotograma:
#   hip/sh son la cadera y el hombro (sin traslacion de raiz).
#   knee/ankle/toe son la pierna cercana, ya con la traslacion aplicada.
#   up/fore son angulos absolutos del brazo cercano (0 = derecha, 90 = abajo).
#   root es el desplazamiento del tronco (cadera y hombro suben/bajan).
# Devuelve las capas ya ordenadas de delante a atras.
function Fig([int]$ind, $D) {
  $baseInd = $ind
  $frames = $D.f
  $n = $frames.Count
  $hip = $D.hip; $sh = $D.sh
  $knee = $D.knee; $ankle = $D.ankle; $toe = $D.toe

  $headScale = if ($D.headScale) { $D.headScale } else { 1 }
  $dir = if ($D.dir) { $D.dir } else { 1 }
  $tw = if ($D.w) { $D.w } else { 76 }

  $root = NullMove $ind (MoveKeys $frames $D.root)
  $rootInd = $ind; $ind++

  # Tronco: rotacion sobre la cadera de la pose 0.
  $t0 = AngSince $hip[0] $sh[0]
  $tD = @()
  for ($i = 0; $i -lt $n; $i++) { $tD += [math]::Round((Norm180 ((AngSince $hip[$i] $sh[$i]) - $t0)), 2) }
  # El cuello apunta hacia la cabeza de la pose 0: en poses tumbadas la cabeza
  # queda al lado del hombro, no encima, y sin esto se veia despegada.
  $nk = if ($D.neck) { $D.neck } else { @(($sh[0][0] + 4 * $dir), ($sh[0][1] - 18)) }
  $torso = ShapeLayer 'torso' $ind (TorsoShapes $hip[0][0] $hip[0][1] $sh[0][0] $sh[0][1] $tw $nk[0] $nk[1]) (RotKeys $frames $tD) @($hip[0][0], $hip[0][1])
  $torso['parent'] = $rootInd
  $torsoInd = $ind; $ind++

  # Cabeza: rigida con el tronco.
  $headShapes = if ($D.front) {
    HeadFrontShapes $D.head[0][0] $D.head[0][1] $headScale
  } else {
    HeadShapes $D.head[0][0] $D.head[0][1] $headScale $dir
  }
  $head = ShapeLayer 'cabeza' $ind $headShapes (RotKeys $frames (@(0) * $n)) @($sh[0][0], $sh[0][1])
  $head['parent'] = $torsoInd
  $headInd = $ind; $ind++

  # Brazo cercano y lejano.
  $armLayers = @()
  $nearDx = if ($null -ne $D.armDx) { $D.armDx } else { -12 }
  $farDx = if ($null -ne $D.farDx) { $D.farDx } else { -12 }
  $armSpecs = @(
    @{ nm = 'brazo_cercano'; up = $D.up; fo = $D.fore; dy = 0; dx = $nearDx; col = $script:skin; w1 = 34; w2 = 26 },
    @{ nm = 'brazo_lejano'; up = $D.farUp; fo = $D.farFore; dy = 8; dx = $farDx; col = $(if ($D.front) { $script:skin } else { $script:skinShade }); w1 = 28; w2 = 22 }
  )
  foreach ($a in $armSpecs) {
    if ($null -eq $a.up) { continue }
    $uK = @(); $fK = @()
    for ($i = 0; $i -lt $n; $i++) {
      $uD = Norm180 ($a.up[$i] - $a.up[0])
      $uK += [math]::Round((Norm180 ($uD - $tD[$i])), 2)
      $fK += [math]::Round((Norm180 ((Norm180 ($a.fo[$i] - $a.fo[0])) - $uD)), 2)
    }
    $sx = $sh[0][0] + $a.dx; $sy = $sh[0][1] + $a.dy
    $ex = $sx + 78 * [math]::Cos($a.up[0] * [math]::PI / 180)
    $ey = $sy + 78 * [math]::Sin($a.up[0] * [math]::PI / 180)
    $hx = $ex + 72 * [math]::Cos($a.fo[0] * [math]::PI / 180)
    $hy = $ey + 72 * [math]::Sin($a.fo[0] * [math]::PI / 180)
    $ch = ArmChain $a.nm $ind $frames @($sx, $sy) @($ex, $ey) @($hx, $hy) $a.w1 $a.w2 $torsoInd $uK $fK $a.col
    $ind += 2
    $armLayers += , $ch
  }

  # Pierna cercana (profundidad) y lejana.
  $legLayers = @()
  $near = LegChain3 'pierna_cercana' $ind $frames $hip $knee $ankle $toe 44 32 34 $rootInd $script:pants $script:skin
  $ind += 3
  $legLayers += , $near
  if ($null -eq $D.farHip) {
    $fHip = @(); $fKnee = @(); $fAnkle = @(); $fToe = @()
    for ($i = 0; $i -lt $n; $i++) {
      $fHip   += , @(($hip[$i][0] - 12), ($hip[$i][1] + 6))
      $fKnee  += , @(($knee[$i][0] - 12), ($knee[$i][1] + 6))
      $fAnkle += , @(($ankle[$i][0] - 12), ($ankle[$i][1] + 6))
      $fToe   += , @(($toe[$i][0] - 12), ($toe[$i][1] + 6))
    }
  } else {
    $fHip = $D.farHip; $fKnee = $D.farKnee; $fAnkle = $D.farAnkle; $fToe = $D.farToe
  }
  $far = LegChain3 'pierna_lejana' $ind $frames $fHip $fKnee $fAnkle $fToe 38 26 30 $rootInd $script:pantsShade $script:skinShade
  $ind += 3
  $legLayers += , $far

  $layers = @($head)
  foreach ($ch in $armLayers) { $layers += $ch }
  $layers += $legLayers[0]
  $layers += @($torso)
  $layers += $legLayers[1]

  # Opacidad animada para las secuencias con cambio de postura (burpees).
  if ($null -ne $D.opacity) {
    foreach ($l in $layers) { SetOpacity $l $frames $D.opacity }
    SetOpacity $root $frames $D.opacity
  }

  , @{ layers = ($layers + @($root)); next = $ind; root = $root }
}

function SetOpacity($layer, $frames, $values) {
  $keys = @()
  for ($i = 0; $i -lt $frames.Count; $i++) {
    $k = @{ t = $frames[$i]; s = @($values[$i]) }
    if ($i -lt $frames.Count - 1) {
      $k.i = @{ x = @(0.42); y = @(1) }
      $k.o = @{ x = @(0.58); y = @(0) }
    }
    $keys += $k
  }
  $layer.ks.o = @{ a = 1; k = $keys }
}

# Colchoneta y suelo, en coordenadas absolutas.
function MatLayer([int]$ind, [double]$cx, [double]$y, [double]$w) {
  StaticLayer 'colchoneta' $ind @(
    (Filled 'colchoneta' (Rect $cx $y $w 24 12) $script:mat),
    (Filled 'borde' (Rect $cx ($y + 16) $w 8 4) $script:matEdge)
  )
}

# Suelo de gimnasio con una linea de fuga sutil.
function FloorLayer([int]$ind, [double]$cx, [double]$y, [double]$w) {
  StaticLayer 'suelo' $ind @(
    (Filled 'suelo' (Rect $cx $y $w 22 11) $script:mat),
    (Filled 'borde' (Rect $cx ($y + 15) $w 8 4) $script:matEdge)
  )
}
