#!/usr/bin/env python3
"""Genera las 8 animaciones de Pilates de suelo de FitCasa.

Puerto en Python del rig de figura de tools/lottie/lib-figura.ps1 (misma
paleta, mismas reglas de formato): poses de suelo de perfil, cada ejercicio
con su animacion propia. Escribe los JSON en
app/src/main/assets/exercises/lottie/ y actualiza canvas.json.
"""
import json, math, pathlib

ROOT = pathlib.Path(__file__).resolve().parents[2]
OUT = ROOT / 'app/src/main/assets/exercises/lottie'

def col(r, g, b): return [r, g, b, 1]
SKIN = col(.878, .761, .682); SKIN_SH = col(.800, .678, .596)
SHIRT = col(.784, .980, .294); PANTS = col(.227, .267, .290)
PANTS_SH = col(.161, .192, .208); HAIR = col(.227, .165, .125)
SHOE = col(.910, .930, .900); SOLE = col(.784, .980, .294)
MAT = col(.106, .129, .145); MAT_EDGE = col(.153, .180, .196)

def tr(p=(0, 0), a=(0, 0), r=0):
    return {'ty': 'tr', 'p': {'a': 0, 'k': list(p)}, 'a': {'a': 0, 'k': list(a)},
            's': {'a': 0, 'k': [100, 100]}, 'r': {'a': 0, 'k': r},
            'o': {'a': 0, 'k': 100}, 'sk': {'a': 0, 'k': 0}, 'sa': {'a': 0, 'k': 0},
            'nm': 'transform'}

def filled(name, shape, color):
    return {'ty': 'gr', 'nm': name, 'hd': False, 'np': 3, 'it': [
        shape,
        {'ty': 'fl', 'c': {'a': 0, 'k': color}, 'o': {'a': 0, 'k': 100},
         'r': 1, 'bm': 0, 'nm': 'relleno'},
        tr()]}

def ellipse(x, y, w, h):
    return {'ty': 'el', 'd': 1, 's': {'a': 0, 'k': [w, h]},
            'p': {'a': 0, 'k': [x, y]}, 'nm': 'elipse'}

def rect(x, y, w, h, r):
    return {'ty': 'rc', 'd': 1, 's': {'a': 0, 'k': [w, h]},
            'p': {'a': 0, 'k': [x, y]}, 'r': {'a': 0, 'k': r}, 'nm': 'rect'}

def limb(name, x1, y1, x2, y2, th, color):
    length = math.hypot(x2 - x1, y2 - y1)
    ang = math.degrees(math.atan2(y2 - y1, x2 - x1))
    mx, my = (x1 + x2) / 2, (y1 + y2) / 2
    g = filled(name, {'ty': 'rc', 'd': 1, 's': {'a': 0, 'k': [length, th]},
                      'p': {'a': 0, 'k': [mx, my]}, 'r': {'a': 0, 'k': th / 2},
                      'nm': 'seg'}, color)
    g['it'][2] = tr((mx, my), (mx, my), round(ang, 2))
    return g

def box(name, x1, y1, x2, y2, w, rad, color):
    length = math.hypot(x2 - x1, y2 - y1)
    ang = math.degrees(math.atan2(y2 - y1, x2 - x1))
    mx, my = (x1 + x2) / 2, (y1 + y2) / 2
    g = filled(name, {'ty': 'rc', 'd': 1, 's': {'a': 0, 'k': [length, w]},
                      'p': {'a': 0, 'k': [mx, my]}, 'r': {'a': 0, 'k': rad},
                      'nm': 'caja'}, color)
    g['it'][2] = tr((mx, my), (mx, my), round(ang, 2))
    return g

def rot_keys(frames, values):
    keys = []
    for i, (f, v) in enumerate(zip(frames, values)):
        k = {'t': f, 's': [round(v, 2)]}
        if i < len(frames) - 1:
            k['i'] = {'x': [0.42], 'y': [1]}; k['o'] = {'x': [0.58], 'y': [0]}
        keys.append(k)
    return {'a': 1, 'k': keys}

def move_keys(frames, values):
    keys = []
    for i, (f, v) in enumerate(zip(frames, values)):
        k = {'t': f, 's': list(v)}
        if i < len(frames) - 1:
            k['i'] = {'x': [0.42, 0.42], 'y': [1, 1]}
            k['o'] = {'x': [0.58, 0.58], 'y': [0, 0]}
        keys.append(k)
    return {'a': 1, 'k': keys}

def shape_layer(name, ind, shapes, r, pivot, parent=None):
    layer = {'ddd': 0, 'ind': ind, 'ty': 4, 'nm': name, 'sr': 1,
             'ks': {'o': {'a': 0, 'k': 100}, 'r': r,
                    'p': {'a': 0, 'k': list(pivot)}, 'a': {'a': 0, 'k': list(pivot)},
                    's': {'a': 0, 'k': [100, 100, 100]}},
             'ao': 0, 'shapes': shapes, 'ip': 0, 'op': 60, 'st': 0, 'bm': 0}
    if parent:
        layer['parent'] = parent
    return layer

def ang(a, b):
    return math.degrees(math.atan2(b[1] - a[1], b[0] - a[0]))

def norm180(a):
    while a > 180: a -= 360
    while a <= -180: a += 360
    return a

def head_shapes(cx, cy, sc=1, direction=1):
    return [
        filled('boca', ellipse(cx + 28 * sc * direction, cy + 30 * sc, 12 * sc, 5 * sc), SKIN_SH),
        filled('ojo', ellipse(cx + 24 * sc * direction, cy + 2 * sc, 10 * sc, 8 * sc), HAIR),
        filled('oreja', ellipse(cx - 30 * sc * direction, cy + 10 * sc, 10 * sc, 14 * sc), SKIN_SH),
        filled('cara', ellipse(cx + 2 * sc * direction, cy + 4 * sc, 78 * sc, 84 * sc), SKIN),
        filled('pelo', ellipse(cx - 6 * sc * direction, cy - 10 * sc, 92 * sc, 90 * sc), HAIR),
    ]

def torso_shapes(hx, hy, sx, sy, w, nk):
    px, py = hx + (sx - hx) * .22, hy + (sy - hy) * .22
    return [
        limb('cuello', sx - 4, sy + 4, nk[0], nk[1], 26, SKIN),
        box('camiseta', hx - 10, hy, sx, sy, w, 30, SHIRT),
        box('pantalon', hx - 18, hy, px, py, w + 2, 12, PANTS),
    ]

def leg_chain(name, ind, frames, hip, knee, ankle, toe, parent, c_thigh, c_calf,
              th_w=44, cal_w=32, foot_w=34, move_hip=False):
    t0, s0, f0 = ang(hip[0], knee[0]), ang(knee[0], ankle[0]), ang(ankle[0], toe[0])
    t_d, s_d, f_d = [], [], []
    for i in range(len(frames)):
        t, s, f = ang(hip[i], knee[i]), ang(knee[i], ankle[i]), ang(ankle[i], toe[i])
        dth = norm180(t - t0)
        t_d.append(dth)
        s_d.append(norm180(norm180(s - s0) - dth))
        f_d.append(norm180(norm180(f - f0) - norm180(s - s0)))
    thigh = shape_layer(name + '_muslo', ind,
                        [limb('muslo', *hip[0], *knee[0], th_w, c_thigh)],
                        rot_keys(frames, t_d), hip[0], parent)
    if move_hip:
        # La cadera se traslada (sentadilla): el muslo la sigue y la
        # pantorrilla/pie heredan, con el tobillo fijo por IK.
        thigh['ks']['p'] = move_keys(frames, hip)
    calf = shape_layer(name + '_pantorrilla', ind + 1,
                       [limb('pantorrilla', *knee[0], *ankle[0], cal_w, c_calf)],
                       rot_keys(frames, s_d), knee[0], ind)
    foot = shape_layer(name + '_pie', ind + 2,
                       [limb('zapatilla', *ankle[0], *toe[0], foot_w, SHOE),
                        filled('puntera', ellipse(toe[0][0] + 3, toe[0][1] + 2, 26, 22), SOLE)],
                       rot_keys(frames, f_d), ankle[0], ind + 1)
    return [thigh, calf, foot]

def arm_chain(name, ind, frames, sh, el, ha, parent, up_keys, fo_keys, color,
              uw=34, fw=26):
    upper = shape_layer(name + '_brazo', ind,
                        [limb('brazo', *sh, *el, uw, color)],
                        rot_keys(frames, up_keys), sh, parent)
    fore = shape_layer(name + '_antebrazo', ind + 1,
                       [limb('antebrazo', *el, *ha, fw, color),
                        filled('mano', ellipse(ha[0], ha[1], fw + 6, fw - 2), color)],
                       rot_keys(frames, fo_keys), el, ind)
    return [upper, fore]

def fig(ind, d):
    """Monta el cuerpo como Fig en lib-figura.ps1. d: poses por fotograma."""
    frames, hip, sh = d['f'], d['hip'], d['sh']
    n = len(frames)
    root = {'ddd': 0, 'ind': ind, 'ty': 3, 'nm': 'raiz_cuerpo', 'sr': 1,
            'ks': {'o': {'a': 0, 'k': 100}, 'r': {'a': 0, 'k': 0},
                   'p': move_keys(frames, d.get('root', [(0, 0)] * n)),
                   'a': {'a': 0, 'k': [0, 0]}, 's': {'a': 0, 'k': [100, 100, 100]}},
            'ao': 0, 'ip': 0, 'op': 60, 'st': 0, 'bm': 0}
    root_ind = ind; ind += 1
    t0 = ang(hip[0], sh[0])
    t_d = [norm180(ang(hip[i], sh[i]) - t0) for i in range(n)]
    nk = d.get('neck', (sh[0][0] + 4, sh[0][1] - 18))
    torso = shape_layer('torso', ind,
                        torso_shapes(*hip[0], *sh[0], d.get('w', 76), nk),
                        rot_keys(frames, t_d), hip[0], root_ind)
    torso_ind = ind; ind += 1
    head = shape_layer('cabeza', ind,
                       head_shapes(*d['head'][0], 1, d.get('dir', 1)),
                       rot_keys(frames, [0] * n), sh[0], torso_ind)
    ind += 1
    arm_layers = []
    for nm, up, fore, dy, color, w1, w2 in [
            ('brazo_cercano', d.get('up'), d.get('fore'), 0, SKIN, 34, 26),
            ('brazo_lejano', d.get('far_up'), d.get('far_fore'), 8, SKIN_SH, 28, 22)]:
        if up is None:
            continue
        u_k, f_k = [], []
        for i in range(n):
            u_d = norm180(up[i] - up[0])
            u_k.append(norm180(u_d - t_d[i]))
            f_k.append(norm180(norm180(fore[i] - fore[0]) - u_d))
        sx, sy = sh[0][0] - 12, sh[0][1] + dy
        ex = sx + 78 * math.cos(math.radians(up[0]))
        ey = sy + 78 * math.sin(math.radians(up[0]))
        hx = ex + 72 * math.cos(math.radians(fore[0]))
        hy = ey + 72 * math.sin(math.radians(fore[0]))
        arm_layers.append(arm_chain(nm, ind, frames, (sx, sy), (ex, ey), (hx, hy),
                                    torso_ind, u_k, f_k, color, w1, w2))
        ind += 2
    leg_parent = None if d.get('legs_free') else root_ind
    near = leg_chain('pierna_cercana', ind, frames, hip, d['knee'], d['ankle'],
                     d['toe'], leg_parent, PANTS, SKIN, move_hip=bool(d.get('legs_free')))
    ind += 3
    if 'far_hip' in d:
        f_hip, f_knee, f_ankle, f_toe = d['far_hip'], d['far_knee'], d['far_ankle'], d['far_toe']
    else:
        shift = lambda pts: [(x - 12, y + 6) for x, y in pts]
        f_hip, f_knee = shift(hip), shift(d['knee'])
        f_ankle, f_toe = shift(d['ankle']), shift(d['toe'])
    far = leg_chain('pierna_lejana', ind, frames, f_hip, f_knee, f_ankle, f_toe,
                    leg_parent, PANTS_SH, SKIN_SH, 38, 26, 30, move_hip=bool(d.get('legs_free')))
    ind += 3
    layers = [head]
    for ch in arm_layers:
        layers += ch
    layers += near + [torso] + far + [root]
    return layers

def mat_layer(ind, cx=450, y=590, w=720):
    return shape_layer('colchoneta', ind, [
        filled('colchoneta', rect(cx, y, w, 24, 12), MAT),
        filled('borde', rect(cx, y + 16, w, 8, 4), MAT_EDGE)], {'a': 0, 'k': 0}, (0, 0))

def write_anim(name, layers):
    anim = {'v': '5.7.4', 'fr': 30, 'ip': 0, 'op': 60, 'w': 900, 'h': 720,
            'nm': name, 'ddd': 0, 'assets': [], 'layers': layers,
            'markers': [], 'meta': {'g': 'FitCasa'}}
    path = OUT / (name + '.json')
    path.write_text(json.dumps(anim, separators=(',', ':')))
    print(name, round(path.stat().st_size / 1024), 'KB')

F = [0, 15, 30, 45, 60]
def rep(pt, n=5): return [pt] * n

# Poses de suelo de perfil: cabeza a la izquierda, pies a la derecha,
# colchoneta en y=590. Cadera ~ (450,545) tumbado.
ANIMS = {}

# El Cien: cabeza/hombros levantados, piernas a 45 grados, brazos bombeando.
ANIMS['pilates_hundred'] = {
    'f': F, 'hip': rep((450, 545)), 'sh': rep((340, 500)),
    'head': rep((285, 480)), 'neck': (315, 488),
    'knee': rep((585, 440)), 'ankle': rep((715, 350)), 'toe': rep((755, 335)),
    'up': [18, 38, 18, 38, 18], 'fore': [18, 38, 18, 38, 18],
    'far_up': [24, 44, 24, 44, 24], 'far_fore': [24, 44, 24, 44, 24]}

# Roll-Up: tumbado brazos arriba -> sentado -> alcance a los pies -> baja.
ANIMS['pilates_roll_up'] = {
    'f': F,
    'hip': rep((470, 550)),
    'sh': [(330, 545), (400, 440), (455, 395), (520, 450), (330, 545)],
    'head': [(272, 535), (360, 405), (435, 355), (545, 430), (272, 535)],
    'neck': (305, 538),
    'knee': rep((605, 555)), 'ankle': rep((735, 558)), 'toe': rep((775, 548)),
    'up': [185, 120, 10, 25, 185], 'fore': [185, 110, 5, 20, 185],
    'far_up': [190, 126, 16, 31, 190], 'far_fore': [190, 116, 11, 26, 190]}

# Circulos de Pierna: una pierna al techo dibuja el circulo, la otra en el suelo.
ANIMS['pilates_leg_circles'] = {
    'f': F, 'hip': rep((450, 550)), 'sh': rep((330, 548)),
    'head': rep((272, 538)), 'neck': (305, 540),
    'knee': [(465, 415), (545, 440), (500, 500), (395, 450), (465, 415)],
    'ankle': [(480, 285), (620, 330), (580, 455), (330, 370), (480, 285)],
    'toe': [(495, 248), (655, 310), (610, 430), (300, 340), (495, 248)],
    'far_hip': rep((438, 556)), 'far_knee': rep((573, 560)),
    'far_ankle': rep((703, 562)), 'far_toe': rep((743, 552)),
    'up': rep(175), 'fore': rep(178), 'far_up': rep(168), 'far_fore': rep(171)}

# Estiramiento de Una Pierna: rodilla al pecho y la otra extendida, alterna.
ANIMS['pilates_single_leg_stretch'] = {
    'f': F, 'hip': rep((450, 545)), 'sh': rep((340, 500)),
    'head': rep((285, 480)), 'neck': (315, 488),
    'knee': [(395, 450), (585, 440), (395, 450), (585, 440), (395, 450)],
    'ankle': [(465, 535), (715, 350), (465, 535), (715, 350), (465, 535)],
    'toe': [(500, 520), (755, 335), (500, 520), (755, 335), (500, 520)],
    'far_hip': rep((438, 551)),
    'far_knee': [(573, 446), (383, 456), (573, 446), (383, 456), (573, 446)],
    'far_ankle': [(703, 356), (453, 541), (703, 356), (453, 541), (703, 356)],
    'far_toe': [(743, 341), (488, 526), (743, 341), (488, 526), (743, 341)],
    'up': [35, 35, 35, 35, 35], 'fore': [-15, -15, -15, -15, -15],
    'far_up': [41, 41, 41, 41, 41], 'far_fore': [-9, -9, -9, -9, -9]}

# Estiramiento de Dos Piernas: abraza rodillas -> extiende brazos y piernas.
ANIMS['pilates_double_leg_stretch'] = {
    'f': F, 'hip': rep((450, 545)), 'sh': rep((340, 500)),
    'head': rep((285, 480)), 'neck': (315, 488),
    'knee': [(395, 450), (585, 440), (600, 455), (585, 440), (395, 450)],
    'ankle': [(465, 535), (715, 350), (730, 375), (715, 350), (465, 535)],
    'toe': [(500, 520), (755, 335), (770, 362), (755, 335), (500, 520)],
    'up': [35, 195, 205, 195, 35], 'fore': [-15, 195, 210, 195, -15],
    'far_up': [41, 201, 211, 201, 41], 'far_fore': [-9, 201, 216, 201, -9]}

# Estiramiento de Columna: sentado, rueda hacia delante en C y vuelve.
ANIMS['pilates_spine_stretch'] = {
    'f': F,
    'hip': rep((400, 550)),
    'sh': [(395, 405), (470, 425), (540, 470), (470, 425), (395, 405)],
    'head': [(400, 345), (500, 390), (585, 455), (500, 390), (400, 345)],
    'neck': (398, 378),
    'knee': rep((535, 555)), 'ankle': rep((665, 558)), 'toe': rep((705, 548)),
    'up': [5, 15, 25, 15, 5], 'fore': [2, 12, 22, 12, 2],
    'far_up': [11, 21, 31, 21, 11], 'far_fore': [8, 18, 28, 18, 8]}

# El Cisne: boca abajo, pecho sube alargando la columna y baja.
ANIMS['pilates_swan'] = {
    'f': F,
    'hip': rep((470, 550)),
    'sh': [(345, 545), (350, 460), (345, 425), (350, 460), (345, 545)],
    'head': [(282, 530), (300, 420), (300, 382), (300, 420), (282, 530)],
    'neck': (318, 532),
    'knee': rep((605, 555)), 'ankle': rep((735, 558)), 'toe': rep((775, 562)),
    'up': [95, 85, 80, 85, 95], 'fore': [15, 45, 75, 45, 15],
    'far_up': [101, 91, 86, 91, 101], 'far_fore': [21, 51, 81, 51, 21]}

# Natacion: boca abajo, brazo y pierna contrarios alternan.
ANIMS['pilates_swimming'] = {
    'f': F, 'hip': rep((470, 545)), 'sh': rep((350, 530)),
    'head': rep((290, 512)), 'neck': (322, 520),
    'knee': [(605, 520), (605, 560), (605, 520), (605, 560), (605, 520)],
    'ankle': [(735, 470), (735, 565), (735, 470), (735, 565), (735, 470)],
    'toe': [(775, 460), (775, 570), (775, 460), (775, 570), (775, 460)],
    'far_hip': rep((458, 551)),
    'far_knee': [(593, 566), (593, 526), (593, 566), (593, 526), (593, 566)],
    'far_ankle': [(723, 571), (723, 476), (723, 571), (723, 476), (723, 571)],
    'far_toe': [(763, 576), (763, 466), (763, 576), (763, 466), (763, 576)],
    'up': [205, 168, 205, 168, 205], 'fore': [205, 168, 205, 168, 205],
    'far_up': [174, 211, 174, 211, 174], 'far_fore': [174, 211, 174, 211, 174]}

# Sentadilla con palo en la espalda: de pie -> baja -> sube. El palo va
# tras la nuca, agarrado con ambas manos; en perfil se dibuja como una
# linea corta tras los hombros que sigue al tronco.
ANIMS['stick_back_squat'] = {
    'f': F,
    # La raiz baja el tronco entero; las piernas flexionan con los pies
    # clavados en la colchoneta (legs_free: no heredan la traslacion).
    'root': [(0, 0), (-8, 57), (-18, 95), (-8, 57), (0, 0)],
    'legs_free': True,
    'hip': [(450, 380), (425, 435), (405, 470), (425, 435), (450, 380)],
    'sh': [(455, 235), (450, 240), (447, 246), (450, 240), (455, 235)],
    'head': rep((462, 175)),
    'neck': (460, 208),
    'knee': [(455, 480), (507, 492), (503, 490), (507, 492), (455, 480)],  # IK: muslo/pantorrilla constantes, tobillo fijo
    'ankle': rep((460, 582)), 'toe': rep((505, 589)),
    'up': rep(-160), 'fore': rep(-60),
    'far_up': rep(-154), 'far_fore': rep(-54)}
if __name__ == '__main__':
    canvas_path = OUT / 'canvas.json'
    canvas = json.loads(canvas_path.read_text())
    for name, pose in ANIMS.items():
        layers = fig(2, pose) + [mat_layer(1)]
        if name == 'stick_back_squat':
            # Palo tras la nuca: sigue el desplazamiento de los hombros.
            sh = pose['sh']
            stick = shape_layer('palo', 30, [
                limb('palo', sh[0][0] - 80, sh[0][1] - 48,
                     sh[0][0] + 15, sh[0][1] - 58, 14, col(1.0, .705, .360)),
            ], {'a': 0, 'k': 0}, (0, 0))
            stick['ks']['p'] = move_keys(pose['f'], pose['root'])
            layers = [layers[0], stick] + layers[1:]
        write_anim(name, layers)
        bbox = [300, 110, 650, 615] if name == 'stick_back_squat' else [110, 210, 800, 610]
        canvas[name] = {'canvas': 'dark', 'zoom': 1.0, 'anchor': 'center',
                        'box': bbox, 'comp': [900, 720]}
    canvas_path.write_text(json.dumps(canvas, indent=2))
    print('canvas.json actualizado')
