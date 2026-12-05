# Redibujo de las animaciones de terceros con la figura propia (paleta gym).
# Cada ejercicio define poses por fotograma; lib-figura calcula las rotaciones.
$repo = Split-Path (Split-Path $PSScriptRoot -Parent) -Parent
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'lib-figura.ps1')

function Knee($hip, $ankle, [double]$l1 = 140, [double]$l2 = 128, [double]$sign = -1) {
  Codo $hip[0] $hip[1] $ankle[0] $ankle[1] $l1 $l2 $sign
}

function Out($name, $fig, $w, $h, $scene) {
  $r = Fig 1 $fig
  # La escena va detras del cuerpo: desplazo sus indices para que no choquen
  # con los de la figura (el nodo raiz ocupa el 1).
  $off = $r.next - 1
  $sc = @($scene)
  foreach ($l in $sc) { $l['ind'] = [int]$l['ind'] + $off }
  Write-Anim $name $w $h 30 (@($r.layers) + $sc)
}

# ------------------------------------------------------------- HIGH KNEES
# Rodillas altas, de perfil: una rodilla sube mientras el brazo contrario
# acompana. La pierna de apoyo queda clavada y la que sube no toca el suelo.
$f = @(0, 15, 30, 45, 60)
$baseHip = @(440, 350)
$hipK = @(@(440, 350), @(440, 350), @(440, 350), @(440, 350), @(440, 350))
$shK  = @(@(470, 212), @(470, 212), @(470, 212), @(470, 212), @(470, 212))
$headK = @(@(478, 148), @(478, 148), @(478, 148), @(478, 148), @(478, 148))

$nearKnee  = @(@(565, 395), @(500, 440), @(440, 490), @(440, 490), @(565, 395))
$nearAnkle = @(@(500, 470), @(470, 545), @(440, 618), @(440, 618), @(500, 470))
$nearToe   = @(@(560, 475), @(535, 552), @(505, 624), @(505, 624), @(560, 475))

$farHip   = @(@(428, 356), @(428, 356), @(428, 356), @(428, 356), @(428, 356))
$farKnee  = @(@(428, 496), @(428, 496), @(553, 401), @(488, 446), @(428, 496))
$farAnkle = @(@(428, 624), @(428, 624), @(488, 476), @(458, 551), @(428, 624))
$farToe   = @(@(493, 630), @(493, 630), @(548, 481), @(523, 558), @(493, 630))

$hk = @{
  f = $f; hip = $hipK; sh = $shK; head = $headK
  knee = $nearKnee; ankle = $nearAnkle; toe = $nearToe
  farHip = $farHip; farKnee = $farKnee; farAnkle = $farAnkle; farToe = $farToe
  up = @(40, 62, 115, 82, 40); fore = @(-55, 8, 70, 18, -55)
  farUp = @(118, 68, 40, 60, 118); farFore = @(62, 8, -55, 18, 62)
  root = @(@(0, 0), @(0, -3), @(0, 0), @(0, -3), @(0, 0))
  dir = 1; headScale = 1; w = 72
}
$hkScene = FloorLayer 1 450 632 720
Out 'high_knees' $hk 900 720 $hkScene

# ------------------------------------------------------------- SQUATS
# Sentadilla: la cadera baja y va atras, el pie no se mueve y la rodilla
# se resuelve por IK para que el muslo y la pantorrilla no se estiren.
$sqHip = @(); $sqKnee = @(); $sqAnkle = @(); $sqToe = @()
$sqRoot = @(@(0, 0), @(-18, 55), @(-38, 105), @(-18, 55), @(0, 0))
foreach ($r in $sqRoot) {
  $h = @((440 + $r[0]), (350 + $r[1]))
  $a = @(440, 618)
  $k = Knee $h $a
  $sqHip += , $h; $sqKnee += , $k; $sqAnkle += , $a; $sqToe += , @(505, 624)
}
$sq = @{
  f = $f; hip = $sqHip; sh = @(@(455, 215), @(489, 288), @(497, 360), @(489, 288), @(455, 215)); head = @(@(462, 150), @(462, 150), @(462, 150), @(462, 150), @(462, 150))
  knee = $sqKnee; ankle = $sqAnkle; toe = $sqToe
  up = @(90, 55, 8, 55, 90); fore = @(88, 30, 2, 30, 88)
  farUp = @(90, 60, 16, 60, 90); farFore = @(88, 38, 10, 38, 88)
  root = $sqRoot
  dir = 1; headScale = 1; w = 78
}
$sqScene = FloorLayer 1 450 632 720
Out 'squats_bodyweight' $sq 900 720 $sqScene

# ------------------------------------------------------------- JUMPING JACKS
# De frente: piernas abren y brazos suben a la vez, con un pequeno salto.
$jj = @{
  f = $f; hip = @(@(450, 350), @(450, 345), @(450, 350), @(450, 345), @(450, 350))
  sh = @(@(450, 215), @(450, 210), @(450, 215), @(450, 210), @(450, 215))
  head = @(@(450, 150), @(450, 145), @(450, 150), @(450, 145), @(450, 150))
  knee = @(@(432, 490), @(392, 480), @(432, 490), @(392, 480), @(432, 490))
  ankle = @(@(432, 618), @(360, 612), @(432, 618), @(360, 612), @(432, 618))
  toe = @(@(432, 650), @(358, 646), @(432, 650), @(358, 646), @(432, 650))
  farHip = @(@(468, 352), @(468, 347), @(468, 352), @(468, 347), @(468, 352))
  farKnee = @(@(468, 490), @(508, 480), @(468, 490), @(508, 480), @(468, 490))
  farAnkle = @(@(468, 618), @(540, 612), @(468, 618), @(540, 612), @(468, 618))
  farToe = @(@(468, 650), @(542, 646), @(468, 650), @(542, 646), @(468, 650))
  up = @(95, 235, 95, 235, 95); fore = @(92, 240, 92, 240, 92)
  farUp = @(85, -55, 85, -55, 85); farFore = @(88, -60, 88, -60, 88)
  root = @(@(0, 0), @(0, -5), @(0, 0), @(0, -5), @(0, 0))
  armDx = -26; farDx = 26; front = $true
  dir = 1; headScale = 1; w = 80
}
$jjScene = FloorLayer 1 450 632 700
Out 'jumping_jacks' $jj 900 720 $jjScene

# ------------------------------------------------------------- utilidades
function ArmIK($sh, $hand, [double]$l1 = 78, [double]$l2 = 72, [double]$sign = 1) {
  $e = Codo $sh[0] $sh[1] $hand[0] $hand[1] $l1 $l2 $sign
  @{ el = $e; up = (AngDeg ($e[0] - $sh[0]) ($e[1] - $sh[1])); fore = (AngDeg ($hand[0] - $e[0]) ($hand[1] - $e[1])) }
}

# ------------------------------------------------------------- LATERAL
# Estiramiento lateral de pie: el tronco se inclina y el brazo del lado
# contrario pasa por encima de la cabeza.
$ls = @{
  f = $f
  hip = @(@(450, 355), @(450, 355), @(450, 355), @(450, 355), @(450, 355))
  sh = @(@(450, 215), @(500, 245), @(450, 215), @(400, 245), @(450, 215))
  head = @(@(450, 150), @(450, 150), @(450, 150), @(450, 150), @(450, 150))
  knee = @(@(425, 490), @(425, 490), @(425, 490), @(425, 490), @(425, 490))
  ankle = @(@(420, 618), @(420, 618), @(420, 618), @(420, 618), @(420, 618))
  toe = @(@(420, 650), @(420, 650), @(420, 650), @(420, 650), @(420, 650))
  farHip = @(@(475, 357), @(475, 357), @(475, 357), @(475, 357), @(475, 357))
  farKnee = @(@(475, 490), @(475, 490), @(475, 490), @(475, 490), @(475, 490))
  farAnkle = @(@(480, 618), @(480, 618), @(480, 618), @(480, 618), @(480, 618))
  farToe = @(@(480, 650), @(480, 650), @(480, 650), @(480, 650), @(480, 650))
  up = @(95, -70, 95, 95, 95); fore = @(92, -60, 92, 92, 92)
  farUp = @(85, 85, 85, 250, 85); farFore = @(88, 88, 88, 240, 88)
  root = @(@(0, 0), @(0, 0), @(0, 0), @(0, 0), @(0, 0))
  armDx = -26; farDx = 26; front = $true
  dir = 1; headScale = 1; w = 80
}
Out 'lateral_stretch' $ls 900 720 (FloorLayer 1 450 632 700)

# ------------------------------------------------------------- WALL SIT
# Sentadilla en pared: espalda apoyada, muslos horizontales y manos en los
# muslos. Se mantiene la posicion.
$wsF = @(0, 15, 30, 45, 60)
$wsShoulder = @(320, 335)
$wsHand = @(390, 462)
$wsArm = ArmIK @(($wsShoulder[0] - 12), $wsShoulder[1]) $wsHand 78 72 1
$ws = @{
  f = $wsF
  hip = @(@(320, 465), @(320, 465), @(320, 465), @(320, 465), @(320, 465))
  sh = @(@(320, 335), @(321, 337), @(322, 339), @(321, 337), @(320, 335))
  head = @(@(330, 270), @(330, 270), @(330, 270), @(330, 270), @(330, 270))
  knee = @(@(455, 465), @(455, 465), @(455, 465), @(455, 465), @(455, 465))
  ankle = @(@(455, 588), @(455, 588), @(455, 588), @(455, 588), @(455, 588))
  toe = @(@(520, 593), @(520, 593), @(520, 593), @(520, 593), @(520, 593))
  up = @($wsArm.up, $wsArm.up, $wsArm.up, $wsArm.up, $wsArm.up)
  fore = @($wsArm.fore, $wsArm.fore, $wsArm.fore, $wsArm.fore, $wsArm.fore)
  farUp = @(($wsArm.up + 2), ($wsArm.up + 2), ($wsArm.up + 2), ($wsArm.up + 2), ($wsArm.up + 2))
  farFore = @(($wsArm.fore + 2), ($wsArm.fore + 2), ($wsArm.fore + 2), ($wsArm.fore + 2), ($wsArm.fore + 2))
  root = @(@(0, 0), @(0, 0), @(0, 0), @(0, 0), @(0, 0))
  dir = 1; headScale = 1; w = 82
}
$wsWall = StaticLayer 'pared' 1 @(
  (Filled 'panel' (Rect 268 392 28 480 6) $script:wall),
  (Filled 'canto' (Rect 286 392 8 480 4) $script:wallEdge),
  (Filled 'zocalo' (Rect 268 624 28 16 4) $script:wall)
)
Out 'wall_sit' $ws 900 720 (@($wsWall) + @(FloorLayer 2 450 632 720))

# ------------------------------------------------------------- TRICEPS DIPS
# Fondos en silla: las manos se quedan en el asiento, la cadera baja y los
# codos se doblan hacia atras; los pies no se mueven.
$dipF = @(0, 15, 30, 45, 60)
$dipRoot = @(@(0, 0), @(0, 25), @(0, 50), @(0, 25), @(0, 0))
$dipHip = @(); $dipKnee = @(); $dipSh = @(); $dipUp = @(); $dipFore = @()
$dipAnkle = @(630, 590); $dipToe = @(690, 596)
$dipHand = @(300, 420)
$dipHip0 = @(430, 450); $dipSh0 = @(410, 345)
foreach ($r in $dipRoot) {
  $h = @((430 + $r[0]), (450 + $r[1]))
  $s = @((410 + $r[0]), (345 + $r[1]))
  $dipHip += , $h; $dipSh += , $s
  $dipKnee += , (Codo $h[0] $h[1] $dipAnkle[0] $dipAnkle[1] 128 126 -1)
  $a = ArmIK @(($s[0] - 12), $s[1]) $dipHand 78 72 1
  $dipUp += $a.up; $dipFore += $a.fore
}
$dip = @{
  f = $dipF; hip = $dipHip; sh = $dipSh; head = @(@(425, 282), @(425, 282), @(425, 282), @(425, 282), @(425, 282))
  knee = $dipKnee; ankle = @($dipAnkle, $dipAnkle, $dipAnkle, $dipAnkle, $dipAnkle); toe = @($dipToe, $dipToe, $dipToe, $dipToe, $dipToe)
  up = $dipUp; fore = $dipFore
  root = $dipRoot
  dir = 1; headScale = 0.95; w = 78
}
$dipChair = StaticLayer 'silla' 1 @(
  (Filled 'pata_tras' (Rect 232 540 20 110 8) $script:wall),
  (Filled 'pata_delantera' (Rect 330 540 20 110 8) $script:wall),
  (Filled 'respaldo' (Rect 216 360 22 180 10) $script:wall),
  (Filled 'asiento' (Rect 290 432 150 24 10) $script:wall),
  (Filled 'canto_asiento' (Rect 290 446 150 8 4) $script:wallEdge)
)
Out 'triceps_dips' $dip 900 720 (@($dipChair) + @(FloorLayer 2 450 632 720))

# ------------------------------------------------------------- BICEPS
# Curl tumbado de lado: la cabeza descansa en el brazo de abajo y el brazo
# de arriba sube la mano al hombro contra la resistencia de la otra mano.
$biF = @(0, 15, 30, 45, 60)
$bi = @{
  f = $biF
  hip = @(@(400, 545), @(400, 545), @(400, 545), @(400, 545), @(400, 545))
  sh = @(@(590, 535), @(590, 535), @(590, 535), @(590, 535), @(590, 535))
  head = @(@(660, 530), @(660, 530), @(660, 530), @(660, 530), @(660, 530))
  knee = @(@(270, 552), @(270, 552), @(270, 552), @(270, 552), @(270, 552))
  ankle = @(@(150, 562), @(150, 562), @(150, 562), @(150, 562), @(150, 562))
  toe = @(@(105, 560), @(105, 560), @(105, 560), @(105, 560), @(105, 560))
  neck = @(640, 533)
  up = @(170, 170, 170, 170, 170); fore = @(175, 140, 100, 60, -45)
  farUp = @(55, 55, 55, 55, 55); farFore = @(-40, -40, -40, -40, -40)
  root = @(@(0, 0), @(0, 0), @(0, 0), @(0, 0), @(0, 0))
  dir = 1; headScale = 0.9; w = 84
}
Out 'biceps_self_resistance' $bi 900 720 (MatLayer 1 400 590 720)

# ------------------------------------------------------------- CRUNCHES
# Abdominales: la espalda alta se despega del suelo girando sobre la cadera;
# los pies quedan apoyados y las manos detras de las orejas.
$crF = @(0, 15, 30, 45, 60)
$crHip = @(400, 555)
$crSh = @(@(540, 555), @(530, 520), @(514, 475), @(530, 520), @(540, 555))
$crBaseT = AngSince $crHip $crSh[0]
$crUp = @(); $crFore = @()
foreach ($s in $crSh) {
  $t = (AngSince $crHip $s) - $crBaseT
  # Codo arriba y mano a la oreja: se lee el gesto de abdominales.
  $crUp += -70 + $t
  $crFore += 72 + $t
}
$cr = @{
  f = $crF; hip = @($crHip, $crHip, $crHip, $crHip, $crHip); sh = $crSh
  head = @(@(610, 548), @(610, 548), @(610, 548), @(610, 548), @(610, 548))
  knee = @(@(320, 480), @(320, 480), @(320, 480), @(320, 480), @(320, 480))
  ankle = @(@(320, 585), @(320, 585), @(320, 585), @(320, 585), @(320, 585))
  toe = @(@(380, 590), @(380, 590), @(380, 590), @(380, 590), @(380, 590))
  up = $crUp; fore = $crFore
  neck = @(590, 550)
  farUp = @(($crUp[0] + 3), ($crUp[1] + 3), ($crUp[2] + 3), ($crUp[3] + 3), ($crUp[4] + 3))
  farFore = @(($crFore[0] + 3), ($crFore[1] + 3), ($crFore[2] + 3), ($crFore[3] + 3), ($crFore[4] + 3))
  root = @(@(0, 0), @(0, 0), @(0, 0), @(0, 0), @(0, 0))
  dir = 1; headScale = 0.95; w = 80
}
Out 'crunches' $cr 900 720 (MatLayer 1 400 585 640)

# ------------------------------------------------------------- GLUTE BRIDGE
# Puente de gluteos: los hombros y la cabeza no se mueven; la cadera sube.
# El tronco gira sobre el hombro (no sobre la cadera) y las piernas se
# resuelven con IK para que los pies sigan clavados en el suelo.
$gbF = @(0, 20, 35, 50, 60)
$gbTheta = @(0, 22, 24, 15, 0)
$gbSh0 = @(540, 560); $gbHip0 = @(400, 560)
$gbAnkle = @(320, 585); $gbToe = @(380, 590)
$gbHips = @(); $gbKnees = @(); $gbMoves = @()
foreach ($t in $gbTheta) {
  $h = RotPt $gbHip0[0] $gbHip0[1] $gbSh0[0] $gbSh0[1] $t
  $gbHips += , $h
  $gbKnees += , (Codo $h[0] $h[1] $gbAnkle[0] $gbAnkle[1] 92.2 97.1 1)
  $gbMoves += , @(($h[0] - $gbHip0[0]), ($h[1] - $gbHip0[1]))
}
$gbLegs = LegChain3 'pierna_cercana' 2 $gbF $gbHips $gbKnees @($gbAnkle, $gbAnkle, $gbAnkle, $gbAnkle, $gbAnkle) @($gbToe, $gbToe, $gbToe, $gbToe, $gbToe) 44 32 34 0 $script:pants $script:skin
$gbFarHips = @(); $gbFarKnees = @()
for ($i = 0; $i -lt 5; $i++) {
  $gbFarHips += , @(($gbHips[$i][0] - 12), ($gbHips[$i][1] + 6))
  $gbFarKnees += , @(($gbKnees[$i][0] - 12), ($gbKnees[$i][1] + 6))
}
$gbFarLegs = LegChain3 'pierna_lejana' 5 $gbF $gbFarHips $gbFarKnees @(@(308, 591), @(308, 591), @(308, 591), @(308, 591), @(308, 591)) @(@(368, 596), @(368, 596), @(368, 596), @(368, 596), @(368, 596)) 38 26 30 0 $script:pantsShade $script:skinShade
$gbTorso = ShapeLayer 'torso' 8 (TorsoShapes $gbHip0[0] $gbHip0[1] $gbSh0[0] $gbSh0[1] 80 544 542) (RotKeys $gbF $gbTheta) @($gbSh0[0], $gbSh0[1])
$gbHead = StaticLayer 'cabeza' 9 (HeadShapes 595 553 0.95 1)
$gbArmA = ArmChain 'brazo_cercano' 10 $gbF @(528, 560) @(450, 565) @(372, 568) 34 26 0 @(0, 0, 0, 0, 0) @(0, 0, 0, 0, 0) $script:skin
$gbArmB = ArmChain 'brazo_lejano' 12 $gbF @(528, 568) @(450, 573) @(372, 576) 28 22 0 @(0, 0, 0, 0, 0) @(0, 0, 0, 0, 0) $script:skinShade
$gbLayers = @($gbHead) + $gbArmA + $gbLegs + @($gbTorso) + $gbArmB + $gbFarLegs + @(MatLayer 14 400 585 640)
Write-Anim 'glute_bridge' 900 720 30 $gbLayers

# ------------------------------------------------------------- COBRA
# Cobra: las manos empujan el suelo y el pecho sube mientras la cadera y las
# piernas siguen apoyadas.
$coF = @(0, 20, 40, 60)
$coHip = @(400, 565)
$coSh = @(@(535, 525), @(525, 495), @(515, 465), @(535, 525))
$coHand = @(560, 600)
$coUp = @(); $coFore = @()
foreach ($s in $coSh) {
  $a = ArmIK @(($s[0] - 12), $s[1]) $coHand 78 72 -1
  $coUp += $a.up; $coFore += $a.fore
}
$co = @{
  f = $coF; hip = @($coHip, $coHip, $coHip, $coHip); sh = $coSh
  head = @(@(610, 520), @(610, 520), @(610, 520), @(610, 520))
  knee = @(@(270, 570), @(270, 570), @(270, 570), @(270, 570))
  ankle = @(@(150, 575), @(150, 575), @(150, 575), @(150, 575))
  toe = @(@(105, 578), @(105, 578), @(105, 578), @(105, 578))
  neck = @(575, 522)
  up = $coUp; fore = $coFore
  farUp = @(($coUp[0] + 3), ($coUp[1] + 3), ($coUp[2] + 3), ($coUp[3] + 3))
  farFore = @(($coFore[0] + 3), ($coFore[1] + 3), ($coFore[2] + 3), ($coFore[3] + 3))
  root = @(@(0, 0), @(0, 0), @(0, 0), @(0, 0))
  dir = 1; headScale = 0.95; w = 80
}
Out 'cobra_stretch' $co 900 720 (MatLayer 1 400 590 700)

# ------------------------------------------------------------- SPHINX
# Plancha sobre antebrazos: codos bajo los hombros, antebrazos en el suelo y
# el pecho separado sin encoger los hombros. Respiracion leve.
$spF = @(0, 30, 60)
$spHip = @(400, 560)
$spSh = @(@(520, 500), @(520, 498), @(520, 500))
$spEl = @(510, 570)
$spHa = @(580, 572)
$spUp = @(); $spFore = @()
foreach ($s in $spSh) {
  $a = ArmIK @(($s[0] - 12), $s[1]) $spHa 78 72 1
  $spUp += $a.up; $spFore += $a.fore
}
$sp = @{
  f = $spF; hip = @($spHip, $spHip, $spHip); sh = $spSh
  head = @(@(590, 478), @(590, 478), @(590, 478))
  knee = @(@(270, 565), @(270, 565), @(270, 565))
  ankle = @(@(150, 570), @(150, 570), @(150, 570))
  toe = @(@(105, 573), @(105, 573), @(105, 573))
  neck = @(560, 486)
  up = $spUp; fore = $spFore
  farUp = @(($spUp[0] + 2), ($spUp[1] + 2), ($spUp[2] + 2))
  farFore = @(($spFore[0] + 2), ($spFore[1] + 2), ($spFore[2] + 2))
  root = @(@(0, 0), @(0, 0), @(0, 0))
  dir = 1; headScale = 0.95; w = 80
}
Out 'sphinx_hold' $sp 900 720 (MatLayer 1 400 590 700)

# ------------------------------------------------------------- LUNGES
# Zancadas alternas: se da un paso largo y las dos rodillas bajan a 90 grados
# alternando la pierna adelantada. El pie de delante no se mueve.
$lgF = @(0, 10, 20, 30, 40, 50, 60)
$lgStand = @{ h = @(440, 350); s = @(470, 212); na = @(440, 618); nt = @(505, 624); fa = @(428, 624); ft = @(493, 630) }
$lgA = @{ h = @(425, 435); s = @(458, 300); na = @(555, 618); nt = @(620, 624); fa = @(278, 606); ft = @(323, 630) }
$lgB = @{ h = @(425, 435); s = @(458, 300); na = @(290, 606); nt = @(335, 630); fa = @(543, 620); ft = @(608, 626) }
$lgHip = @(); $lgSh = @(); $lgNK = @(); $lgNA = @(); $lgNT = @(); $lgFK = @(); $lgFA = @(); $lgFT = @()
foreach ($p in @($lgStand, $lgA, $lgA, $lgStand, $lgB, $lgB, $lgStand)) {
  $lgHip += , $p.h; $lgSh += , $p.s
  $lgNK += , (Knee $p.h $p.na); $lgNA += , $p.na; $lgNT += , $p.nt
  $fh = @(($p.h[0] - 12), ($p.h[1] + 6))
  $lgFK += , (Knee $fh $p.fa); $lgFA += , $p.fa; $lgFT += , $p.ft
}
$lg = @{
  f = $lgF; hip = $lgHip; sh = $lgSh
  head = @(@(478, 148), @(478, 148), @(478, 148), @(478, 148), @(478, 148), @(478, 148), @(478, 148))
  knee = $lgNK; ankle = $lgNA; toe = $lgNT
  farHip = @(); farKnee = $lgFK; farAnkle = $lgFA; farToe = $lgFT
  up = @(88, 88, 88, 88, 88, 88, 88); fore = @(86, 86, 86, 86, 86, 86, 86)
  farUp = @(92, 92, 92, 92, 92, 92, 92); farFore = @(90, 90, 90, 90, 90, 90, 90)
  root = @(@(0, 0), @(-15, 85), @(-15, 85), @(0, 0), @(-15, 85), @(-15, 85), @(0, 0))
  dir = 1; headScale = 1; w = 78
}
foreach ($p in @($lgStand, $lgA, $lgA, $lgStand, $lgB, $lgB, $lgStand)) { $lg.farHip += , @(($p.h[0] - 12), ($p.h[1] + 6)) }
Out 'lunges_alternating' $lg 900 720 (FloorLayer 1 450 632 760)

# ------------------------------------------------------------- CLOSE GRIP PUSH UPS
# Flexiones con manos juntas bajo el pecho: el cuerpo baja recto desde los
# tobillos y los codos quedan pegados a las costillas.
$cgF = @(0, 15, 30, 45, 60)
$cgToe = @(278, 612); $cgToeTip = @(250, 630)
$cgHand = @(660, 626)
$cgAng = @(20.6, 19.5, 14, 19.5, 20.6)
$cgHip = @(); $cgSh = @(); $cgKnee = @(); $cgAnkle = @(); $cgTip = @(); $cgUp = @(); $cgFore = @()
$cgRoot = @(); $cgHip0 = $null
foreach ($a in $cgAng) {
  $r = $a * [math]::PI / 180
  $ux = [math]::Cos($r); $uy = -[math]::Sin($r)
  $s = @(($cgToe[0] + 408 * $ux), ($cgToe[1] + 408 * $uy))
  $h = @(($cgToe[0] + 268 * $ux), ($cgToe[1] + 268 * $uy))
  $k = @(($cgToe[0] + 140 * $ux), ($cgToe[1] + 140 * $uy))
  if ($null -eq $cgHip0) { $cgHip0 = $h }
  $cgHip += , $h; $cgSh += , $s; $cgKnee += , $k
  $cgRoot += , @(($h[0] - $cgHip0[0]), ($h[1] - $cgHip0[1]))
  $cgAnkle += , $cgToe; $cgTip += , $cgToeTip
  $arm = ArmIK $s $cgHand 78 72 -1
  $cgUp += $arm.up; $cgFore += $arm.fore
}
$cgHead = @(($cgSh[0][0] + 0.46 * ($cgSh[0][0] - $cgHip[0][0])), ($cgSh[0][1] + 0.46 * ($cgSh[0][1] - $cgHip[0][1])))
$cg = @{
  f = $cgF; hip = $cgHip; sh = $cgSh
  head = @($cgHead, $cgHead, $cgHead, $cgHead, $cgHead)
  knee = $cgKnee; ankle = $cgAnkle; toe = $cgTip
  up = $cgUp; fore = $cgFore
  farUp = $cgUp; farFore = $cgFore
  root = $cgRoot
  dir = 1; headScale = 0.9; w = 76
}
Out 'close_grip_push_ups' $cg 900 720 (MatLayer 1 450 628 720)

# ------------------------------------------------------------- INVERTED ROW
# Remo invertido bajo una mesa: los talones no se mueven y el pecho sube
# hacia el borde hasta que los codos se doblan.
$irF = @(0, 20, 40, 60)
$irAnkle = @(704, 630); $irToe = @(748, 606)
$irHand = @(300, 396)
$irAng = @(12, 17, 20, 17)
$irHip = @(); $irSh = @(); $irKnee = @(); $irUp = @(); $irFore = @(); $irRoot = @(); $irHip0 = $null
foreach ($a in $irAng) {
  $r = $a * [math]::PI / 180
  $ux = -[math]::Cos($r); $uy = -[math]::Sin($r)
  $s = @(($irAnkle[0] + 408 * $ux), ($irAnkle[1] + 408 * $uy))
  $h = @(($irAnkle[0] + 268 * $ux), ($irAnkle[1] + 268 * $uy))
  if ($null -eq $irHip0) { $irHip0 = $h }
  $irHip += , $h; $irSh += , $s
  $irRoot += , @(($h[0] - $irHip0[0]), ($h[1] - $irHip0[1]))
  $irKnee += , (Knee $h $irAnkle 140 122 -1)
  $arm = ArmIK $s $irHand 78 72 -1
  $irUp += $arm.up; $irFore += $arm.fore
}
$irHead = @(($irSh[0][0] + 0.46 * ($irSh[0][0] - $irHip[0][0])), ($irSh[0][1] + 0.46 * ($irSh[0][1] - $irHip[0][1])))
$ir = @{
  f = $irF; hip = $irHip; sh = $irSh
  head = @($irHead, $irHead, $irHead, $irHead)
  knee = $irKnee; ankle = @($irAnkle, $irAnkle, $irAnkle, $irAnkle); toe = @($irToe, $irToe, $irToe, $irToe)
  up = $irUp; fore = $irFore
  farUp = @(($irUp[0] + 2), ($irUp[1] + 2), ($irUp[2] + 2), ($irUp[3] + 2))
  farFore = @(($irFore[0] + 2), ($irFore[1] + 2), ($irFore[2] + 2), ($irFore[3] + 2))
  root = $irRoot
  dir = 1; headScale = 0.9; w = 76
}
$irTable = StaticLayer 'mesa' 1 @(
  (Filled 'tablon' (Rect 390 380 530 22 8) $script:wall),
  (Filled 'canto' (Rect 390 391 530 6 3) $script:wallEdge),
  (Filled 'pata_i' (Rect 155 511 18 240 6) $script:wall),
  (Filled 'pata_d' (Rect 625 511 18 240 6) $script:wall)
)
Out 'inverted_row_table' $ir 900 720 (@($irTable) + @(FloorLayer 2 450 632 760))

# ------------------------------------------------------------- BURPEES
# Burpee completo: sentadilla con manos al suelo, salto atras a plancha,
# salto adelante y salto con los brazos arriba.
$bpF = @(0, 12, 18, 24, 40, 46, 52, 64, 78, 90)
$bpHand = @(645, 620)
$bpSq = @{ h = @(430, 455); s = @(560, 490) }
$bpPl = @{ h = @(467, 515); s = @(600, 470) }
$bpSt = @{ h = @(440, 350); s = @(470, 212) }
$bpAir = @{ h = @(455, 485); s = @(580, 472) }
$bpHip = @(); $bpSh = @(); $bpNK = @(); $bpNA = @(); $bpNT = @(); $bpFK = @(); $bpFA = @(); $bpFT = @()
$bpRoot = @(); $bpUp = @(); $bpFore = @()
$bpPoses = @(
  @{ p = $bpSt; a = @(440, 618); t = @(505, 624); arm = 'down' }
  @{ p = $bpSq; a = @(440, 618); t = @(505, 624); arm = 'floor' }
  @{ p = $bpAir; a = @(330, 540); t = @(365, 556); arm = 'floor' }
  @{ p = $bpPl; a = @(219, 600); t = @(190, 628); arm = 'floor' }
  @{ p = $bpPl; a = @(219, 600); t = @(190, 628); arm = 'floor' }
  @{ p = $bpAir; a = @(330, 540); t = @(365, 556); arm = 'floor' }
  @{ p = $bpSq; a = @(440, 618); t = @(505, 624); arm = 'floor' }
  @{ p = @{ h = @(440, 330); s = @(470, 192) }; a = @(440, 600); t = @(505, 606); arm = 'up' }
  @{ p = $bpSt; a = @(440, 618); t = @(505, 624); arm = 'down' }
  @{ p = $bpSt; a = @(440, 618); t = @(505, 624); arm = 'down' }
)
foreach ($q in $bpPoses) {
  $h = $q.p.h; $s = $q.p.s
  $bpHip += , $h; $bpSh += , $s
  $bpNK += , (Knee $h $q.a); $bpNA += , $q.a; $bpNT += , $q.t
  $fh = @(($h[0] - 12), ($h[1] + 6)); $fa = @(($q.a[0] - 12), ($q.a[1] + 6))
  $bpFK += , (Knee $fh $fa); $bpFA += , $fa; $bpFT += , @(($q.t[0] - 12), ($q.t[1] + 6))
  $bpRoot += , @(($h[0] - 440), ($h[1] - 350))
  if ($q.arm -eq 'floor') {
    $arm = ArmIK $s $bpHand 78 72 -1
    $bpUp += $arm.up; $bpFore += $arm.fore
  } elseif ($q.arm -eq 'up') {
    $bpUp += 246; $bpFore += 248
  } else {
    $bpUp += 88; $bpFore += 86
  }
}
$bp = @{
  f = $bpF; hip = $bpHip; sh = $bpSh
  head = @(@(478, 148), @(478, 148), @(478, 148), @(478, 148), @(478, 148), @(478, 148), @(478, 148), @(478, 148))
  knee = $bpNK; ankle = $bpNA; toe = $bpNT
  farHip = @(); farKnee = $bpFK; farAnkle = $bpFA; farToe = $bpFT
  up = $bpUp; fore = $bpFore
  farUp = @(($bpUp[0] + 3), ($bpUp[1] + 3), ($bpUp[2] + 3), ($bpUp[3] + 3), ($bpUp[4] + 3), ($bpUp[5] + 3), ($bpUp[6] + 3), ($bpUp[7] + 3))
  farFore = @(($bpFore[0] + 3), ($bpFore[1] + 3), ($bpFore[2] + 3), ($bpFore[3] + 3), ($bpFore[4] + 3), ($bpFore[5] + 3), ($bpFore[6] + 3), ($bpFore[7] + 3))
  root = $bpRoot
  dir = 1; headScale = 0.95; w = 78
}
foreach ($q in $bpPoses) { $bp.farHip += , @(($q.p.h[0] - 12), ($q.p.h[1] + 6)) }
$bpR = Fig 1 $bp
$bpFloor = FloorLayer $bpR.next 450 632 760
foreach ($l in $bpR.layers) { $l['op'] = 90 }
$bpFloor['op'] = 90
Write-Anim 'burpees' 900 720 30 (@($bpR.layers) + @($bpFloor)) 90

