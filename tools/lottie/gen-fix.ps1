# Correcciones de las 8 animaciones revisadas en el movil.
# Solo escribe estos JSON; no toca el resto de assets.
$repo = Split-Path (Split-Path $PSScriptRoot -Parent) -Parent
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'lib-figura.ps1')

function ArmIK($sh, $hand, [double]$l1 = 78, [double]$l2 = 72, [double]$sign = -1) {
  $e = Codo $sh[0] $sh[1] $hand[0] $hand[1] $l1 $l2 $sign
  @{ el = $e; up = (AngDeg ($e[0] - $sh[0]) ($e[1] - $sh[1])); fore = (AngDeg ($hand[0] - $e[0]) ($hand[1] - $e[1])) }
}

function Knee($hip, $ankle, [double]$l1 = 140, [double]$l2 = 128, [double]$sign = 1) {
  Codo $hip[0] $hip[1] $ankle[0] $ankle[1] $l1 $l2 $sign
}

# Escribe la figura. rootTh: rotacion del cuerpo entero sobre pivot.
# headR: rotacion local de la cabeza (para mantenerla nivelada).
function Emit($name, $D, $w, $h, $scene, $rootTh = $null, $pivot = $null, $headR = $null) {
  $r = Fig 1 $D
  if ($null -ne $rootTh) {
    $r.root.ks.a = @{ a = 0; k = @($pivot[0], $pivot[1]) }
    $r.root.ks.p = @{ a = 0; k = @($pivot[0], $pivot[1]) }
    $r.root.ks.r = RotKeys $D.f $rootTh
  }
  if ($null -ne $headR) { $r.layers[0].ks.r = RotKeys $D.f $headR }
  $off = $r.next - 1
  $sc = @($scene)
  foreach ($l in $sc) { $l['ind'] = [int]$l['ind'] + $off }
  Write-Anim $name $w $h 30 (@($r.layers) + $sc)
}

# ------------------------------------------------------------- CRUNCHES
# La espalda alta se despega del suelo; las manos acompanan a las orejas.
$crF = @(0, 15, 30, 45, 60)
$crAng = @(0, -9, -16, -9, 0)
$crHip = @(380, 478)
$crSh = @(); $crHead = @()
for ($i = 0; $i -lt 5; $i++) {
  $crSh += , (RotPt 600 478 $crHip[0] $crHip[1] $crAng[$i])
  $crHead += , (RotPt 658 462 $crHip[0] $crHip[1] $crAng[$i])
}
$crConst = @(); for ($i = 0; $i -lt 5; $i++) { $crConst += , $crHip }
$crKnee = @(); $crAnk = @(); $crToe = @()
for ($i = 0; $i -lt 5; $i++) {
  $crKnee += , @(281, 378); $crAnk += , @(240, 499); $crToe += , @(300, 507)
}
$crFig = @{
  f = $crF; hip = $crConst; sh = $crSh; head = $crHead
  knee = $crKnee; ankle = $crAnk; toe = $crToe
  up = @(-80, -89, -96, -89, -80); fore = @(55, 46, 39, 46, 55)
  farUp = @(-72, -81, -88, -81, -72); farFore = @(57, 48, 41, 48, 57)
  neck = @(624, 463)
  root = @(@(0, 0), @(0, 0), @(0, 0), @(0, 0), @(0, 0))
  dir = 1; headScale = 0.95; w = 84
}
Emit 'crunches' $crFig 900 560 (MatLayer 1 440 532 760) $null $null @(0, 6, 11, 6, 0) | Out-Null

# ------------------------------------------------------------- BICEPS
# Tumbado de lado: la cabeza descansa en el brazo de abajo y el brazo de
# arriba, pegado al costado, flexiona el codo llevando la mano al hombro.
$biF = @(0, 15, 30, 45, 60)
$biP = @(); $biH = @(); $biK = @(); $biA = @(); $biT = @()
for ($i = 0; $i -lt 5; $i++) {
  $biP += , @(380, 515); $biH += , @(668, 470)
  $biK += , @(240, 497); $biA += , @(125, 550); $biT += , @(70, 546)
}
$biFig = @{
  f = $biF; hip = $biP; sh = @(@(600, 495), @(600, 495), @(600, 495), @(600, 495), @(600, 495))
  head = $biH; knee = $biK; ankle = $biA; toe = $biT
  up = @(170, 170, 170, 170, 170); fore = @(165, 220, 305, 220, 165)
  farUp = @(8, 8, 8, 8, 8); farFore = @(2, 2, 2, 2, 2)
  neck = @(634, 494)
  root = @(@(0, 0), @(0, 0), @(0, 0), @(0, 0), @(0, 0))
  dir = 1; headScale = 0.95; w = 84
}
Emit 'biceps_self_resistance' $biFig 900 620 (MatLayer 1 440 557 760) | Out-Null

# ------------------------------------------------------------- GLUTE BRIDGE
# Los hombros quedan clavados en el suelo; la cadera sube hasta alinear
# rodillas, cadera y hombros. Los pies no se mueven: su posicion en el sistema
# del cuerpo se recalcula con el giro inverso de cada fotograma.
$gbF = @(0, 12, 24, 36, 48, 60)
$gbTh = @(0, 12, 20, 20, 10, 0)
$gbP = @(620, 505); $gbHip = @(410, 505)
$gbAnk = @(255, 528); $gbToe = @(312, 538)
$gbHipA = @(); $gbShA = @(); $gbHeadA = @(); $gbKnA = @(); $gbAnA = @(); $gbToeA = @()
$gbUp = @(); $gbFore = @()
for ($i = 0; $i -lt 6; $i++) {
  $t = $gbTh[$i]
  $gbHipA += , $gbHip; $gbShA += , $gbP
  $gbHeadA += , (RotPt 690 478 $gbP[0] $gbP[1] $t)
  $ba = RotPt $gbAnk[0] $gbAnk[1] $gbP[0] $gbP[1] (-$t)
  $gt = RotPt $gbToe[0] $gbToe[1] $gbP[0] $gbP[1] (-$t)
  $gbAnA += , $ba; $gbToeA += , $gt
  $gbKnA += , (Knee $gbHip $ba 140 128 1)
  $gbUp += (5 - $t)
  $gbFore += (5 - $t)
}
$gbFig = @{
  f = $gbF; hip = $gbHipA; sh = $gbShA; head = $gbHeadA
  knee = $gbKnA; ankle = $gbAnA; toe = $gbToeA
  up = $gbUp; fore = $gbFore
  farUp = $gbUp; farFore = $gbFore
  neck = @(668, 489)
  root = @(@(0, 0), @(0, 0), @(0, 0), @(0, 0), @(0, 0), @(0, 0))
  dir = 1; headScale = 0.95; w = 84
}
$gbHeadR = @(); foreach ($t in $gbTh) { $gbHeadR += (-$t) }
Emit 'glute_bridge' $gbFig 900 620 (MatLayer 1 440 564 760) $gbTh $gbP $gbHeadR | Out-Null

# ------------------------------------------------------------- PRONE ELBOW LIFT
# Boca abajo con las manos bajo los hombros. El pecho sube poco y las manos
# quedan clavadas en el suelo; los codos viajan hacia atras al juntar escapulas.
$prF = @(0, 15, 30, 45, 60)
$prTh = @(0, 6, 12, 6, 0)
$prHip = @(520, 500); $prSh = @(300, 500); $prHand = @(330, 543)
$prShA = @(); $prHeadA = @(); $prUp = @(); $prFore = @()
$prFarUp = @(); $prFarFore = @()
for ($i = 0; $i -lt 5; $i++) {
  $t = $prTh[$i]
  $s = RotPt $prSh[0] $prSh[1] $prHip[0] $prHip[1] $t
  $prShA += , $s
  $prHeadA += , (RotPt 243 492 $prHip[0] $prHip[1] $t)
  $piv = @(($s[0] - 12), $s[1])
  $a = ArmIK $piv $prHand 78 72 -1
  $prUp += [math]::Round($a.up, 2); $prFore += [math]::Round($a.fore, 2)
  $pf = @(($s[0] - 12), ($s[1] + 8))
  $af = ArmIK $pf @(($prHand[0] + 4), ($prHand[1] + 4)) 78 72 -1
  $prFarUp += [math]::Round($af.up, 2); $prFarFore += [math]::Round($af.fore, 2)
}
$prK = @(); $prA = @(); $prT = @()
for ($i = 0; $i -lt 5; $i++) { $prK += , @(660, 503); $prA += , @(790, 505); $prT += , @(845, 505) }
$prFig = @{
  f = $prF; hip = @($prHip, $prHip, $prHip, $prHip, $prHip); sh = $prShA; head = $prHeadA
  knee = $prK; ankle = $prA; toe = $prT
  up = $prUp; fore = $prFore; farUp = $prFarUp; farFore = $prFarFore
  neck = @(268, 494)
  root = @(@(0, 0), @(0, 0), @(0, 0), @(0, 0), @(0, 0))
  dir = -1; headScale = 0.95; w = 82
}
$prHeadR = @(); foreach ($t in $prTh) { $prHeadR += (-$t) }
Emit 'prone_elbow_lift' $prFig 900 600 (MatLayer 1 440 560 760) $null $null $prHeadR | Out-Null

# ------------------------------------------------------------- SUPERMAN
# Boca abajo: pecho, brazos y muslos suben a la vez. El cuerpo gira sobre la
# cadera en sentidos opuestos y los brazos siguen al pecho.
$suF = @(0, 15, 30, 45, 60)
$suTh = @(0, -6, -12, -6, 0)
$suHip = @(400, 480)
$suShA = @(); $suHeadA = @()
$suK = @(); $suA = @(); $suT = @()
for ($i = 0; $i -lt 5; $i++) {
  $suShA += , (RotPt 620 480 $suHip[0] $suHip[1] $suTh[$i])
  $suHeadA += , (RotPt 700 468 $suHip[0] $suHip[1] $suTh[$i])
  $suK += , (RotPt 260 485 $suHip[0] $suHip[1] (-$suTh[$i]))
  $suA += , (RotPt 132 489 $suHip[0] $suHip[1] (-$suTh[$i]))
  $suT += , (RotPt 77 491 $suHip[0] $suHip[1] (-$suTh[$i]))
}
$suUp = @(); $suHeadR = @()
foreach ($t in $suTh) { $suUp += (6 + $t); $suHeadR += (-$t) }
$suFig = @{
  f = $suF; hip = @($suHip, $suHip, $suHip, $suHip, $suHip); sh = $suShA; head = $suHeadA
  knee = $suK; ankle = $suA; toe = $suT
  up = $suUp; fore = $suUp; farUp = @(($suUp[0] + 3), ($suUp[1] + 3), ($suUp[2] + 3), ($suUp[3] + 3), ($suUp[4] + 3))
  farFore = @(($suUp[0] + 3), ($suUp[1] + 3), ($suUp[2] + 3), ($suUp[3] + 3), ($suUp[4] + 3))
  neck = @(660, 472)
  root = @(@(0, 0), @(0, 0), @(0, 0), @(0, 0), @(0, 0))
  dir = 1; headScale = 0.95; w = 84
}
Emit 'superman' $suFig 900 580 (MatLayer 1 450 532 780) $null $null $suHeadR | Out-Null

# ------------------------------------------------------------- DIAMOND PUSH-UPS
# Cuerpo recto que gira sobre las puntas de los pies. Las manos quedan juntas
# bajo el pecho, clavadas en el suelo, y los codos se pliegan hacia atras.
$puF = @(0, 12, 24, 36, 48, 60)
$puTh = @(0, -4, -8, -8, -4, 0)
$puP = @(850, 540)
$puSh = @(337, 391); $puHip = @(537, 442); $puKnee = @(671, 484)
$puAnk = @(793, 522); $puToe = @(850, 540)
$puHand = @(358, 538); $puHandFar = @(363, 543)
$puShA = @(); $puHeadA = @(); $puKnA = @(); $puAnA = @(); $puToeA = @(); $puUp = @(); $puFore = @()
$puFarUp = @(); $puFarFore = @(); $puHipA = @()
for ($i = 0; $i -lt 6; $i++) {
  $t = $puTh[$i]
  $puHipA += , $puHip
  $puShA += , $puSh
  $puHeadA += , @(283, 388)
  $puKnA += , (RotPt $puKnee[0] $puKnee[1] $puP[0] $puP[1] (-$t))
  $puAnA += , (RotPt $puAnk[0] $puAnk[1] $puP[0] $puP[1] (-$t))
  $puToeA += , (RotPt $puToe[0] $puToe[1] $puP[0] $puP[1] (-$t))
  $hb = RotPt $puHand[0] $puHand[1] $puP[0] $puP[1] (-$t)
  $a = ArmIK @(($puSh[0] - 12), $puSh[1]) $hb 78 72 -1
  $puUp += [math]::Round($a.up, 2); $puFore += [math]::Round($a.fore, 2)
  $hfb = RotPt $puHandFar[0] $puHandFar[1] $puP[0] $puP[1] (-$t)
  $af = ArmIK @(($puSh[0] - 12), ($puSh[1] + 8)) $hfb 78 72 -1
  $puFarUp += [math]::Round($af.up, 2); $puFarFore += [math]::Round($af.fore, 2)
}
$puFig = @{
  f = $puF; hip = $puHipA; sh = $puShA; head = $puHeadA
  knee = $puKnA; ankle = $puAnA; toe = $puToeA
  up = $puUp; fore = $puFore; farUp = $puFarUp; farFore = $puFarFore
  neck = @(303, 387)
  root = @(@(0, 0), @(0, 0), @(0, 0), @(0, 0), @(0, 0), @(0, 0))
  dir = -1; headScale = 0.9; w = 82
}
Emit 'push_ups_diamond' $puFig 900 620 (MatLayer 1 450 552 760) $puTh $puP | Out-Null

# ------------------------------------------------------------- WALL PUSH-UPS
# Palmas en la pared a la altura de los hombros y cuerpo recto desde la cabeza
# hasta los talones. El pecho se acerca a la pared flexionando los codos.
$wpF = @(0, 12, 24, 36, 48, 60)
$wpTh = @(0, -3, -6, -6, -3, 0)
$wpP = @(665, 800)
$wpSh = @(314, 441); $wpHip = @(457, 594); $wpKnee = @(553, 696)
$wpAnk = @(640, 790); $wpToe = @(665, 800)
$wpHand = @(164, 472); $wpHandFar = @(166, 480)
$wpShA = @(); $wpHeadA = @(); $wpKnA = @(); $wpAnA = @(); $wpToeA = @(); $wpUp = @(); $wpFore = @()
$wpFarUp = @(); $wpFarFore = @(); $wpHipA = @()
for ($i = 0; $i -lt 6; $i++) {
  $t = $wpTh[$i]
  $wpHipA += , $wpHip
  $wpShA += , $wpSh
  $wpHeadA += , @(262, 352)
  $wpKnA += , (RotPt $wpKnee[0] $wpKnee[1] $wpP[0] $wpP[1] (-$t))
  $wpAnA += , (RotPt $wpAnk[0] $wpAnk[1] $wpP[0] $wpP[1] (-$t))
  $wpToeA += , (RotPt $wpToe[0] $wpToe[1] $wpP[0] $wpP[1] (-$t))
  $hb = RotPt $wpHand[0] $wpHand[1] $wpP[0] $wpP[1] (-$t)
  $a = ArmIK @(($wpSh[0] - 12), $wpSh[1]) $hb 78 72 -1
  $wpUp += [math]::Round($a.up, 2); $wpFore += [math]::Round($a.fore, 2)
  $hfb = RotPt $wpHandFar[0] $wpHandFar[1] $wpP[0] $wpP[1] (-$t)
  $af = ArmIK @(($wpSh[0] - 12), ($wpSh[1] + 8)) $hfb 78 72 -1
  $wpFarUp += [math]::Round($af.up, 2); $wpFarFore += [math]::Round($af.fore, 2)
}
$wpFig = @{
  f = $wpF; hip = $wpHipA; sh = $wpShA; head = $wpHeadA
  knee = $wpKnA; ankle = $wpAnA; toe = $wpToeA
  up = $wpUp; fore = $wpFore; farUp = $wpFarUp; farFore = $wpFarFore
  neck = @(295, 398)
  root = @(@(0, 0), @(0, 0), @(0, 0), @(0, 0), @(0, 0), @(0, 0))
  dir = -1; headScale = 0.9; w = 82
}
$wpScene = StaticLayer 'escena' 1 @(
  (Filled 'panel' (Rect 100 435 80 750 6) $script:wall),
  (Filled 'canto' (Rect 136 435 12 750 5) $script:wallEdge),
  (Filled 'zocalo' (Rect 100 805 96 20 4) $script:wallEdge),
  (Filled 'suelo' (Rect 410 811 680 22 11) $script:mat),
  (Filled 'borde' (Rect 410 825 680 8 4) $script:matEdge)
)
Emit 'wall_push_ups' $wpFig 760 880 ($wpScene) $wpTh $wpP | Out-Null

# ------------------------------------------------------------- BODY UP
# Palmas en el borde del banco, piernas al frente con los talones apoyados y el
# cuerpo recto. Al bajar, el cuerpo desciende entero y los codos se doblan
# pegados al costado; los pies no se mueven.
$buF = @(0, 12, 24, 36, 48, 60)
$buDy = @(0, 18, 36, 36, 18, 0)
$buHip = @(690, 495); $buSh = @(520, 387)
$buAnk = @(920, 618); $buToe = @(928, 565)
$buHand = @(430, 497); $buHandFar = @(436, 504)
$buRoot = @(); $buKnA = @(); $buAnA = @(); $buToeA = @()
$buHipA = @(); $buShA = @(); $buHeadA = @(); $buUp = @(); $buFore = @(); $buFarUp = @(); $buFarFore = @()
for ($i = 0; $i -lt 6; $i++) {
  $dy = $buDy[$i]
  $buRoot += , @(0, $dy)
  $buHipA += , $buHip; $buShA += , $buSh
  $buHeadA += , @(455, 345)
  $ba = @($buAnk[0], ($buAnk[1] - $dy)); $bt = @($buToe[0], ($buToe[1] - $dy))
  $buAnA += , $ba; $buToeA += , $bt
  $buKnA += , (Knee $buHip $ba 140 128 -1)
  $a = ArmIK @(($buSh[0] - 12), $buSh[1]) @($buHand[0], ($buHand[1] - $dy)) 78 72 1
  $buUp += [math]::Round($a.up, 2); $buFore += [math]::Round($a.fore, 2)
  $af = ArmIK @(($buSh[0] - 12), ($buSh[1] + 8)) @($buHandFar[0], ($buHandFar[1] - $dy)) 78 72 1
  $buFarUp += [math]::Round($af.up, 2); $buFarFore += [math]::Round($af.fore, 2)
}
$buFig = @{
  f = $buF; hip = $buHipA; sh = $buShA; head = $buHeadA
  knee = $buKnA; ankle = $buAnA; toe = $buToeA
  up = $buUp; fore = $buFore; farUp = $buFarUp; farFore = $buFarFore
  neck = @(490, 362)
  root = $buRoot
  dir = 1; headScale = 0.9; w = 82
}
$buBench = StaticLayer 'banco' 1 @(
  (Filled 'pata_tras' (Rect 250 570 20 100 6) $script:wallEdge),
  (Filled 'pata_delantera' (Rect 430 570 20 100 6) $script:wallEdge),
  (Filled 'tablon' (Rect 340 516 280 22 8) $script:matEdge),
  (Filled 'canto' (Rect 340 528 280 8 4) $script:wall)
)
Emit 'body_up' $buFig 1000 680 (@($buBench, (FloorLayer 2 560 631 820))) | Out-Null
