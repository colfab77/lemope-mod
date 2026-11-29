"""Matieres en plus : Empereur (violet arcanique), T-Rex (necrose verte), papillons (ailes), tortues (carapace, jade).

Les ailes de papillon sont peintes d'un seul morceau sur un plan : chaque cube d'aile porte
`c.aile = (espece, 'avant'|'arriere', cote)` et le dessin (forme, nervures, ocelles) est fait
dans un repere (a = de la racine vers le bout, b = du bord avant vers le bord arriere).
"""
import math
import numpy as np
from PIL import Image, ImageDraw
import commun  # noqa: F401
import texture
import peinture  # noqa: F401  (matieres du Geant et de la Reine)
from texture import noise2

NOUVEAU = {
    # Empereur
    'robe_noire': (24, 18, 32),
    'pourpre': (70, 22, 96),
    'pourpre_dechire': (64, 20, 88),
    'arcane': (196, 110, 255),
    'arcane_vif': (240, 200, 255),
    'or_sombre': (150, 112, 40),
    # T-Rex
    'necro': (120, 255, 90),
    'necro_vif': (210, 255, 170),
    'os_fossile': (190, 176, 146),
    # papillons
    'fourrure': (60, 54, 66),
    'chitine': (36, 32, 44),
    'oeil_insecte': (40, 40, 60),
    'antenne': (40, 34, 40),
    'cuir_selle': (110, 62, 34),
    'tissu_selle': (40, 70, 110),
    # tortues
    'peau_tortue': (96, 140, 84),
    'peau_tortue_ventre': (196, 186, 132),
    'ecaille': (56, 96, 64),
    'jade': (70, 190, 140),
    'sable': (214, 190, 140),
    'robe_jade': (30, 110, 90),
    'robe_sable': (200, 170, 110),
    'perle': (240, 236, 220),
    'or_tortue': (220, 176, 70),
    'oeil_tortue': (30, 24, 20),
}
LUEURS = {'arcane', 'arcane_vif', 'necro', 'necro_vif'}
texture.PAL.update(NOUVEAU)
texture.GLOW.update(LUEURS)

# couleur des yeux / lueurs propres a chaque espece de papillon
for nom, col in (('oeil_bleu', (140, 230, 255)), ('oeil_vert', (170, 255, 150)), ('oeil_violet', (230, 120, 255)),
                 ('oeil_noir', (255, 70, 40)), ('oeil_boss', (255, 210, 90)), ('lueur_bleu', (120, 220, 255)),
                 ('lueur_vert', (150, 255, 140)), ('lueur_violet', (220, 110, 255)), ('lueur_noir', (255, 90, 40)),
                 ('lueur_boss', (255, 200, 80))):
    texture.PAL[nom] = col
    texture.GLOW.add(nom)

_orig = texture.paint_face


# ---------------------------------------------------------------------------- ailes
ESPECES = {
    # couleur du centre, couleur du bord, couleur des nervures, couleur des taches, lueur
    'bleu': dict(centre=(70, 150, 255), milieu=(30, 80, 200), bord=(14, 16, 34), nerv=(10, 20, 50), tache=(235, 245, 255), lueur=(140, 230, 255)),
    'vert': dict(centre=(200, 245, 170), milieu=(130, 210, 120), bord=(70, 120, 70), nerv=(90, 140, 80), tache=(250, 220, 120), lueur=(170, 255, 150)),
    'violet': dict(centre=(170, 60, 200), milieu=(110, 30, 150), bord=(30, 12, 40), nerv=(40, 10, 50), tache=(255, 220, 120), lueur=(230, 120, 255)),
    'noir': dict(centre=(46, 40, 44), milieu=(28, 24, 28), bord=(10, 8, 10), nerv=(70, 60, 60), tache=(230, 90, 30), lueur=(255, 90, 40)),
    'boss': dict(centre=(255, 170, 40), milieu=(220, 110, 20), bord=(20, 14, 16), nerv=(30, 20, 16), tache=(255, 250, 220), lueur=(255, 210, 90)),
}

# formes : polygones dans le repere (a, b) ; a = racine -> bout, b = bord avant -> bord arriere
FORMES = {
    'avant': {
        'bleu': [(0, 0), (0.55, 0.0), (0.92, 0.05), (1.0, 0.2), (0.98, 0.45), (0.85, 0.75), (0.6, 0.95), (0.25, 1.0), (0, 0.9)],
        'vert': [(0, 0.05), (0.6, 0), (1.0, 0.04), (0.95, 0.3), (0.75, 0.75), (0.45, 1.0), (0, 0.95)],
        'violet': [(0, 0.05), (0.5, 0), (0.9, 0.05), (1.0, 0.22), (0.96, 0.5), (0.88, 0.6), (0.9, 0.75), (0.7, 0.95), (0.3, 1.0), (0, 0.95)],
        'noir': [(0, 0.1), (0.5, 0), (1.0, 0.0), (0.95, 0.18), (0.86, 0.22), (0.9, 0.36), (0.76, 0.42), (0.8, 0.58), (0.62, 0.66),
                 (0.6, 0.86), (0.4, 0.9), (0.3, 1.0), (0, 0.98)],
        'boss': [(0, 0), (0.6, 0), (0.96, 0.06), (1.0, 0.24), (0.94, 0.5), (0.8, 0.76), (0.55, 0.96), (0.2, 1.0), (0, 0.92)],
    },
    'arriere': {
        'bleu': [(0, 0), (0.5, 0.02), (0.85, 0.18), (1.0, 0.45), (0.9, 0.75), (0.6, 0.95), (0.3, 1.0), (0, 0.85)],
        # la luna : longues queues
        'vert': [(0, 0), (0.55, 0.02), (0.9, 0.2), (0.95, 0.4), (0.8, 0.5), (0.7, 0.62), (0.66, 0.85), (0.62, 1.0), (0.54, 0.86),
                 (0.42, 0.62), (0.2, 0.55), (0, 0.45)],
        'violet': [(0, 0), (0.55, 0.0), (0.9, 0.15), (1.0, 0.4), (0.92, 0.62), (0.96, 0.78), (0.78, 0.9), (0.5, 1.0), (0.2, 0.95), (0, 0.8)],
        'noir': [(0, 0), (0.6, 0.0), (0.9, 0.12), (0.84, 0.3), (0.96, 0.42), (0.8, 0.55), (0.86, 0.75), (0.6, 0.78), (0.55, 1.0),
                 (0.35, 0.82), (0.15, 0.9), (0, 0.7)],
        'boss': [(0, 0), (0.55, 0.0), (0.88, 0.16), (1.0, 0.42), (0.94, 0.62), (0.8, 0.7), (0.78, 0.92), (0.7, 1.0), (0.6, 0.86),
                 (0.4, 0.8), (0.15, 0.85), (0, 0.7)],
    },
}


def dessin_aile(espece, partie, w, h, seed):
    """Image (h, w, 4) + lueur (h, w, 4) dans le repere (ligne = b, colonne = a)."""
    E = ESPECES[espece]
    S = 8  # sur-echantillonnage pour la forme
    W, H = w * S, h * S
    forme = Image.new('L', (W, H), 0)
    ImageDraw.Draw(forme).polygon([(a * (W - 1), b * (H - 1)) for a, b in FORMES[partie][espece]], fill=255)
    forme = np.array(forme.resize((w, h), Image.BOX)) > 110
    yy, xx = np.mgrid[0:h, 0:w]
    a = (xx + 0.5) / w
    b = (yy + 0.5) / h
    # distance au bord de la forme (en texels, approx) : on erode le masque
    m = forme.copy()
    dist = np.zeros((h, w))
    for k in range(1, 6):
        er = m.copy()
        er[1:, :] &= m[:-1, :]
        er[:-1, :] &= m[1:, :]
        er[:, 1:] &= m[:, :-1]
        er[:, :-1] &= m[:, 1:]
        dist += er
        m = er
    r = np.sqrt(a ** 2 + (b * 0.6) ** 2)
    c0, c1, c2 = (np.array(E[k], float) for k in ('centre', 'milieu', 'bord'))
    t = np.clip(r / 0.9, 0, 1)[..., None]
    col = np.where(t < 0.5, c0 * (1 - t * 2) + c1 * t * 2, c1 * (2 - t * 2) + c2 * (t * 2 - 1))
    n1 = noise2(w, h, seed * 13 + 1, 3)
    col = col * (0.9 + 0.2 * n1[..., None])
    lueur = np.zeros((h, w, 4))
    # bordure sombre
    bordw = 1.5 if espece != 'vert' else 1
    col = np.where((dist < bordw)[..., None], np.array(E['bord'], float), col)
    # nervures : rayons depuis la racine
    ang = np.arctan2(b * h, a * w)
    nerv = (np.abs(np.sin(ang * (7 if partie == 'avant' else 6))) < 0.09) & (dist >= bordw) & (r > 0.12)
    col = np.where(nerv[..., None], np.array(E['nerv'], float), col)
    # nervure transversale (cellule discoidale)
    cell = np.abs(np.hypot(a - 0.0, b * 0.8) - 0.42) < 0.025
    col = np.where((cell & (dist >= bordw))[..., None], np.array(E['nerv'], float), col)
    tache = np.array(E['tache'], float)
    gl = np.array(E['lueur'], float)

    def disque(ca, cb, ra, couleur, glow=False, anneau=None):
        nonlocal col
        d = np.hypot((a - ca) * w, (b - cb) * h)
        mm = (d < ra * max(w, h)) & forme
        col = np.where(mm[..., None], couleur, col)
        if glow:
            lueur[mm, :3] = couleur
            lueur[mm, 3] = 255
        if anneau is not None:
            ring = (d >= ra * max(w, h)) & (d < ra * max(w, h) + 1.2) & forme
            col = np.where(ring[..., None], anneau, col)

    if espece == 'bleu':
        # points blancs dans la bordure, reflets de givre
        for k in range(7):
            ang2 = 0.15 + k * 0.2
            disque(0.9 * math.cos(ang2) if partie == 'avant' else 0.8 * math.cos(ang2), 0.9 * math.sin(ang2) * (0.9 if partie == 'avant' else 1),
                   0.025, tache, glow=False)
        givre = (noise2(w, h, seed * 3 + 7, 2) > 0.78) & (dist >= bordw) & (t[..., 0] < 0.7)
        col = np.where(givre[..., None], np.array([200, 240, 255.0]), col)
        lueur[givre, :3] = gl
        lueur[givre, 3] = 255
    elif espece == 'vert':
        if partie == 'avant':
            disque(0.42, 0.42, 0.06, np.array([250, 220, 120.0]), glow=True, anneau=np.array([90, 60, 40.0]))
        else:
            disque(0.4, 0.3, 0.07, np.array([250, 220, 120.0]), glow=True, anneau=np.array([90, 60, 40.0]))
        # bord avant rose-brun de la luna
        avant = (b < 0.06 + 0.02 * a) & forme
        col = np.where(avant[..., None], np.array([150, 90, 90.0]), col)
    elif espece == 'violet':
        # grands ocelles (yeux de paon) qui brillent
        ca, cb = (0.72, 0.3) if partie == 'avant' else (0.62, 0.55)
        disque(ca, cb, 0.15, np.array([20, 10, 30.0]))
        disque(ca, cb, 0.11, np.array([60, 160, 255.0]), glow=True)
        disque(ca, cb, 0.065, np.array([30, 10, 40.0]))
        disque(ca - 0.02, cb - 0.03, 0.025, np.array([255, 255, 255.0]), glow=True)
        bandes = (np.abs(r - 0.95) < 0.04) & forme
        col = np.where(bandes[..., None], tache, col)
    elif espece == 'noir':
        # bandes de braise et taches en dents de scie
        bande = (np.abs(a - (0.55 if partie == 'avant' else 0.45)) < 0.07 + 0.04 * np.sin(b * 20)) & (dist >= bordw)
        col = np.where(bande[..., None], np.array(E['tache'], float), col)
        lueur[bande, :3] = gl
        lueur[bande, 3] = 255
        if partie == 'arriere':
            disque(0.3, 0.4, 0.06, np.array([255, 120, 40.0]), glow=True, anneau=np.array([10, 8, 10.0]))
        trous = (noise2(w, h, seed * 7 + 3, 2.5) > 0.83) & (dist > 2)
        forme = forme & ~trous
    elif espece == 'boss':
        # monarque royal : nervures noires epaisses, points blancs, runes d'or qui brillent
        nerv2 = (np.abs(np.sin(ang * 6)) < 0.16) & (r > 0.1)
        col = np.where(nerv2[..., None], np.array(E['nerv'], float), col)
        for k in range(9):
            ang2 = 0.1 + k * 0.17
            disque(0.93 * math.cos(ang2), 0.93 * math.sin(ang2), 0.02, tache)
        rune = (np.abs(r - 0.6) < 0.03) & (np.sin(ang * 22) > 0.2) & forme
        col = np.where(rune[..., None], np.array([255, 230, 140.0]), col)
        lueur[rune, :3] = gl
        lueur[rune, 3] = 255
    col = np.clip(col, 0, 255)
    img = np.zeros((h, w, 4))
    img[..., :3] = col
    img[..., 3] = forme * 255
    lueur[~forme] = 0
    return img, lueur


def paint_face(img, glow, c, f, u, v, w, h):
    aile = getattr(c, 'aile', None)
    if aile is not None:
        espece, partie, cote = aile
        im, gl = dessin_aile(espece, partie, w, h, c.seed)
        # face 'up' : u = 1 - a pour le cote gauche (x > 0), v = 1 - b
        im, gl = im[::-1], gl[::-1]
        if cote > 0:
            im, gl = im[:, ::-1], gl[:, ::-1]
        img[v:v + h, u:u + w] = im
        glow[v:v + h, u:u + w] = gl
        return
    mat = c.mat
    if mat not in NOUVEAU or mat in LUEURS:
        return _orig(img, glow, c, f, u, v, w, h)
    rng = np.random.RandomState(c.seed * 7 + hash(f) % 1000)
    base = np.array(texture.PAL[mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    n1 = noise2(w, h, c.seed * 13 + 1, 3)
    n2 = rng.rand(h, w)
    edge = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    shade = 1.0 + (n1 - 0.5) * 0.25 + (n2 - 0.5) * 0.12
    gold = np.array(texture.PAL['gold'], float)
    if mat in ('robe_noire', 'pourpre', 'pourpre_dechire'):
        plis = np.sin(xx * 1.1 + n1 * 3) * 0.14
        shade = shade + plis
        if h > 6:
            ourlet = (h - 1 - yy) < 2
            col = np.where(ourlet[..., None], gold, col)
            # runes violettes brodees
            motif = ((xx % 5 == 2) & (yy % 7 == 3))
            col = np.where(motif[..., None], np.array([150, 80, 210.0]), col)
        if mat in ('robe_noire', 'pourpre_dechire'):
            tear = (h - 1 - yy) < (noise2(w, 1, c.seed + 9, 1.3)[0][None, :] * h * 0.4)
            holes = noise2(w, h, c.seed * 31, 2.4) > 0.84
            alpha = np.where(tear | (holes & (yy > h * 0.5)), 0, 255)
    elif mat == 'or_sombre':
        col = col * (1 + (n1[..., None] - 0.5) * 0.35)
        shade = shade - (edge == 0) * 0.2
    elif mat == 'os_fossile':
        shade = shade - (edge == 0) * 0.18
        couches = (np.sin(yy * 1.3 + n1 * 4) > 0.75)
        col = col * (1 - couches[..., None] * 0.12)
        fiss = noise2(w, h, c.seed * 5 + 3, 1.5) > 0.8
        col = np.where(fiss[..., None], np.array([60, 90, 50.0]), col)
        mousse = noise2(w, h, c.seed * 9 + 1, 4) > 0.75
        col = np.where(mousse[..., None], col * 0.7 + np.array([10, 30, 0.0]), col)
    elif mat == 'fourrure':
        poils = (np.sin(xx * 2.7 + yy * 0.6 + n1 * 6) > 0.4)
        col = col * (1 + poils[..., None] * 0.25) * (0.85 + 0.3 * n2[..., None])
    elif mat == 'chitine':
        anneaux = (yy % 3 == 0)
        col = col * (1 - anneaux[..., None] * 0.35)
        col = col + (n1[..., None] > 0.6) * np.array([20, 10, 30.0])
    elif mat == 'oeil_insecte':
        fac = ((xx + yy) % 2 == 0)
        col = col * (1 + fac[..., None] * 0.3)
    elif mat == 'antenne':
        shade = shade + (xx % 2) * 0.1
    elif mat in ('cuir_selle',):
        couture = (edge == 1) & ((xx + yy) % 2 == 0)
        col = np.where(couture[..., None], np.array([200, 170, 110.0]), col)
        col = col * (1 + (n1[..., None] - 0.5) * 0.3)
    elif mat == 'tissu_selle':
        bande = (edge <= 1)
        col = np.where(bande[..., None], gold, col)
    elif mat in ('peau_tortue', 'peau_tortue_ventre'):
        ecailles = ((xx // 2 + (yy // 2) % 2) % 2 == 0)
        col = col * (1 - ecailles[..., None] * 0.1)
        taches = noise2(w, h, c.seed * 3 + 5, 2) > 0.72
        col = np.where(taches[..., None], col * 0.78, col)
        if mat == 'peau_tortue_ventre':
            bande = (yy % 4 == 0)
            col = col * (1 - bande[..., None] * 0.18)
    elif mat == 'ecaille':
        # grandes plaques de jade sombre separees par des joints bruns, liseré d'or
        cx, cy = (xx % 8) - 3.5, ((yy + (xx // 8) % 2 * 4) % 8) - 3.5
        joint = (np.abs(cx) > 3.0) | (np.abs(cy) > 3.0)
        liser = ((np.abs(cx) > 2.4) | (np.abs(cy) > 2.4)) & ~joint
        anneaux = (np.abs(np.maximum(np.abs(cx), np.abs(cy)) - 1.4) < 0.5)
        col = col * (1 + (n1[..., None] - 0.5) * 0.35)
        col = np.where(anneaux[..., None], col * 0.82, col)
        col = np.where(liser[..., None], np.array([196, 160, 70.0]), col)
        col = np.where(joint[..., None], np.array([50, 40, 26.0]), col)
    elif mat == 'jade':
        veines = np.abs(np.sin(xx * 0.7 + yy * 0.4 + n1 * 6)) < 0.15
        col = np.where(veines[..., None], np.array([170, 240, 210.0]), col)
        shade = shade - (edge == 0) * 0.15
    elif mat == 'sable':
        col = col * (1 + (n2[..., None] - 0.5) * 0.15)
    elif mat in ('robe_jade', 'robe_sable'):
        plis = np.sin(xx * 1.0 + n1 * 3) * 0.12
        shade = shade + plis
        if h > 5:
            ourlet = (h - 1 - yy) < 2
            col = np.where(ourlet[..., None], np.array(texture.PAL['or_tortue'], float), col)
            vague = ((yy - 2 * np.sin(xx * 0.8)) % 6 < 1) & (yy < h - 3)
            col = np.where(vague[..., None], col * 1.25, col)
    elif mat in ('perle',):
        shade = 1 + (n1 - 0.5) * 0.08
    elif mat == 'or_tortue':
        col = col * (1 + (n1[..., None] - 0.5) * 0.3)
        shade = shade - (edge == 0) * 0.15
    col = np.clip(col * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha


texture.paint_face = paint_face

for nom, col in (('bande_bleu', (40, 90, 200)), ('bande_vert', (150, 210, 130)), ('bande_violet', (120, 40, 160)),
                 ('bande_noir', (200, 80, 30)), ('bande_boss', (230, 140, 30)), ('fourrure_vert', (200, 220, 180)),
                 ('fourrure_bleu', (70, 80, 110)), ('fourrure_violet', (80, 50, 90)), ('fourrure_noir', (40, 34, 34)),
                 ('fourrure_boss', (90, 60, 40))):
    texture.PAL[nom] = col
    NOUVEAU[nom] = col


_paint2 = texture.paint_face


def paint_face2(img, glow, c, f, u, v, w, h):
    if c.mat.startswith('fourrure_'):
        c_mat = c.mat
        texture.PAL['fourrure'] = texture.PAL[c_mat]
        c.mat = 'fourrure'
        _paint2(img, glow, c, f, u, v, w, h)
        c.mat = c_mat
        texture.PAL['fourrure'] = NOUVEAU['fourrure']
        return
    if c.mat.startswith('bande_'):
        c_mat = c.mat
        texture.PAL['chitine'] = texture.PAL[c_mat]
        c.mat = 'chitine'
        _paint2(img, glow, c, f, u, v, w, h)
        c.mat = c_mat
        texture.PAL['chitine'] = NOUVEAU['chitine']
        return
    return _paint2(img, glow, c, f, u, v, w, h)


texture.paint_face = paint_face2


# ---------------------------------------------------------------------------- bonus : Igrogne, Beezdardar, Mouton verdoyant
BONUS = {
    'tigre': (214, 112, 40),
    'tigre_ventre': (236, 222, 196),
    'tigre_sombre': (150, 70, 26),
    'nez': (60, 36, 36),
    'croc': (236, 230, 210),
    'oeil_tigre': (250, 200, 60),
    'abeille': (236, 186, 40),
    'abeille_noir': (34, 28, 26),
    'aile_insecte': (200, 226, 240),
    'dard': (40, 34, 36),
    'oeil_abeille': (220, 40, 40),
    'mousse': (96, 150, 60),
    'mousse_clair': (130, 182, 80),
    'peau_mouton': (226, 206, 186),
    'corne_bois': (110, 72, 42),
    'sabot': (70, 56, 50),
}
texture.PAL.update(BONUS)
NOUVEAU.update(BONUS)
texture.GLOW.update({'oeil_tigre', 'oeil_abeille'})
LUEURS.update({'oeil_tigre', 'oeil_abeille'})

_paint3 = texture.paint_face


def paint_face3(img, glow, c, f, u, v, w, h):
    mat = c.mat
    if mat not in BONUS or mat in LUEURS:
        return _paint3(img, glow, c, f, u, v, w, h)
    rng = np.random.RandomState(c.seed * 7 + hash(f) % 1000)
    base = np.array(texture.PAL[mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    n1 = noise2(w, h, c.seed * 13 + 1, 3)
    n2 = rng.rand(h, w)
    edge = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    shade = 1.0 + (n1 - 0.5) * 0.2 + (n2 - 0.5) * 0.1
    if mat in ('tigre', 'tigre_sombre'):
        # rayures noires ondulees (en travers du corps)
        axe = xx if f in ('up', 'down', 'east', 'west') and w >= h else yy if f in ('east', 'west') else xx
        r = np.sin(axe * 0.9 + np.sin(yy * 0.5 + xx * 0.3 + c.seed) * 1.6 + n1 * 2)
        col = np.where((r > 0.72)[..., None], np.array([30, 20, 18.0]), col)
        poils = (np.sin(xx * 2.3 + yy * 0.8 + n1 * 5) > 0.6)
        col = col * (1 + poils[..., None] * 0.08)
    elif mat == 'tigre_ventre':
        poils = (np.sin(xx * 2.3 + yy * 0.8 + n1 * 5) > 0.6)
        col = col * (1 - poils[..., None] * 0.06)
    elif mat in ('abeille', 'abeille_noir'):
        if mat == 'abeille':
            bande = (yy % 4 == 0)
            col = np.where(bande[..., None], np.array([60, 40, 20.0]), col)
        poils = (n2 > 0.75)
        col = col * (1 + poils[..., None] * 0.15)
    elif mat == 'aile_insecte':
        nerv = (np.abs(np.sin(xx * 0.5 + yy * 0.15)) < 0.08) | (np.abs(np.sin(yy * 0.6 - xx * 0.1)) < 0.06) | (edge == 0)
        col = np.where(nerv[..., None], np.array([50, 50, 60.0]), col * (0.9 + 0.2 * n1[..., None]))
        reflet = (n1 > 0.7)
        col = np.where(reflet[..., None], col * 0.85 + np.array([20, 0, 30.0]), col)
        shade = 1 + 0 * n1
    elif mat in ('mousse', 'mousse_clair'):
        # laine de mousse avec petites fleurs et feuilles
        boucles = (np.sin(xx * 1.4 + n1 * 4) * np.sin(yy * 1.4 + n1 * 3) > 0.3)
        col = col * (1 + boucles[..., None] * 0.18 - (n2[..., None] > 0.8) * 0.2)
        fl = rng.rand(h, w)
        col = np.where((fl > 0.965)[..., None], np.array([250, 240, 120.0]), col)
        col = np.where(((fl > 0.94) & (fl <= 0.955))[..., None], np.array([240, 140, 190.0]), col)
        col = np.where(((fl > 0.925) & (fl <= 0.935))[..., None], np.array([250, 250, 250.0]), col)
    elif mat == 'peau_mouton':
        pass
    elif mat == 'corne_bois':
        anneaux = (yy % 2 == 0) if h >= w else (xx % 2 == 0)
        col = col * (1 - anneaux[..., None] * 0.18)
        mousse = noise2(w, h, c.seed * 3, 2) > 0.75
        col = np.where(mousse[..., None], np.array([90, 140, 60.0]), col)
    elif mat in ('croc', 'dard', 'sabot', 'nez'):
        shade = shade - (edge == 0) * 0.12
    col = np.clip(col * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha


texture.paint_face = paint_face3
