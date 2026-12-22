"""Matieres des dragons legendaires : ecailles, plaques du ventre, cornes, membranes veinees, plumes...

Chaque dragon a sa palette (voir PALETTES) : on la charge avec palette('feu') avant de peindre.
Les memes noms de matieres servent a tous les dragons, seules les couleurs changent.
"""
import math
import numpy as np
import commun  # noqa: F401
import peinture  # noqa: F401  (cuir, fer, or des boss squelettes...)
import texture
from texture import noise2

# ------------------------------------------------------------------ palettes
PALETTES = {
    'feu': {
        'ecaille': (58, 22, 24),          # ecailles du dos : obsidienne rougie
        'ecaille_clair': (138, 34, 26),   # flancs : rouge sang
        'ecaille_sombre': (30, 14, 16),   # creux, dessous des ailes
        'ventre': (132, 72, 36),          # plaques du ventre : ambre brule
        'ventre_sombre': (120, 60, 28),
        'corne': (34, 26, 28),            # cornes : noires, pointes os brule
        'corne_pointe': (226, 196, 150),
        'griffe': (24, 20, 22),
        'membrane': (96, 20, 18),         # membrane des ailes
        'membrane_bord': (40, 10, 12),
        'veine': (255, 120, 30),          # veines de lave (lueur)
        'plume': (168, 30, 20),           # plumes de la queue : rouge -> orange -> or
        'plume_milieu': (244, 112, 28),
        'plume_pointe': (255, 214, 96),
        'dent': (236, 224, 196),
        'bouche': (110, 20, 18),
        'langue': (160, 40, 40),
        'magma': (255, 128, 26),          # lueurs
        'magma_vif': (255, 220, 120),
        'oeil': (255, 196, 40),
        'cuir_selle': (84, 46, 28),
        'tissu_selle': (110, 16, 18),
        'or_selle': (214, 166, 60),
        'masque': (206, 190, 170),
        'cristal': (255, 150, 60),
    },
    # Dragon de glace : ecailles presque noires, givre et runes bleu pale, plumes d'ardoise givrees
    'glace': {
        'ecaille': (16, 20, 32),
        'ecaille_clair': (36, 46, 66),
        'ecaille_sombre': (8, 10, 18),
        'ventre': (78, 90, 110),
        'ventre_sombre': (50, 58, 76),
        'corne': (40, 46, 62),
        'corne_pointe': (196, 226, 244),
        'griffe': (14, 16, 24),
        'membrane': (20, 26, 46),
        'membrane_bord': (8, 10, 20),
        'veine': (120, 214, 255),
        'plume': (20, 24, 36),
        'plume_milieu': (64, 78, 104),
        'plume_pointe': (214, 236, 252),
        'dent': (214, 222, 230),
        'bouche': (30, 40, 70),
        'langue': (60, 80, 120),
        'magma': (110, 210, 255),
        'magma_vif': (210, 248, 255),
        'oeil': (150, 236, 255),
        'cuir_selle': (36, 34, 40),
        'tissu_selle': (30, 40, 70),
        'or_selle': (170, 182, 196),
        'masque': (150, 156, 168),
        'cristal': (150, 220, 255),
    },
    # Dragon d'acier : fer noirci, plaques d'armure rivetees, lames polies, yeux et gorge de forge
    'acier': {
        'ecaille': (28, 30, 36),
        'ecaille_clair': (52, 55, 64),
        'ecaille_sombre': (11, 11, 14),
        'ventre': (44, 42, 46),
        'ventre_sombre': (28, 26, 30),
        'corne': (24, 24, 28),
        'corne_pointe': (196, 202, 212),
        'griffe': (18, 18, 22),
        'membrane': (30, 30, 36),
        'membrane_bord': (12, 12, 16),
        'veine': (255, 70, 30),
        'plume': (22, 24, 30),
        'plume_milieu': (60, 64, 74),
        'plume_pointe': (170, 178, 190),
        'dent': (196, 196, 190),
        'bouche': (70, 16, 14),
        'langue': (110, 30, 30),
        'magma': (255, 74, 24),
        'magma_vif': (255, 184, 96),
        'oeil': (255, 44, 20),
        'cuir_selle': (40, 30, 26),
        'tissu_selle': (84, 12, 12),
        'or_selle': (150, 118, 62),
        'masque': (84, 88, 98),
        'cristal': (255, 84, 30),
        'acier': (58, 62, 72),
        'lame': (70, 74, 86),
    },
    # Dragon de sable : bronze noirci et or terni, cornes d'obsidienne aux pointes d'os,
    # membranes ambre sombre veinees d'or, yeux d'or en fusion
    # Dragon de Sable : or vieilli, taches noires, cornes de belier rouge sang, membranes creme bordees de rouge
    'dore': {
        'ecaille': (150, 104, 30),
        'ecaille_clair': (196, 146, 44),
        'ecaille_sombre': (46, 28, 12),
        'ventre': (196, 160, 92),
        'ventre_sombre': (170, 140, 84),
        'corne': (128, 20, 24),
        'corne_pointe': (52, 8, 10),
        'griffe': (110, 18, 20),
        'membrane': (214, 176, 96),
        'membrane_bord': (150, 36, 26),
        'veine': (255, 110, 50),
        'nageoire': (220, 184, 104),
        'plume': (190, 130, 40),
        'plume_milieu': (220, 170, 70),
        'plume_pointe': (255, 220, 120),
        'dent': (236, 224, 196),
        'bouche': (110, 20, 22),
        'langue': (160, 40, 40),
        'magma': (255, 120, 50),
        'magma_vif': (255, 220, 140),
        'oeil': (255, 70, 40),
        'cuir_selle': (70, 40, 26),
        'tissu_selle': (110, 22, 20),
        'or_selle': (236, 196, 90),
        'masque': (128, 20, 24),
        'cristal': (255, 60, 40),
        'acier': (120, 100, 70),
        'lame': (128, 20, 24),
    },
    # Simoun : dragon du desert a plumes, cuir brun, bec et cornes d'or, plumes orange a pointe blanche
    'simoun': {
        'ecaille': (78, 46, 28),
        'ecaille_clair': (110, 66, 40),
        'ecaille_sombre': (34, 20, 12),
        'ventre': (160, 112, 72),
        'ventre_sombre': (120, 82, 52),
        'corne': (206, 164, 34),
        'corne_pointe': (255, 228, 110),
        'griffe': (214, 172, 40),
        'membrane': (180, 80, 30),
        'membrane_bord': (240, 236, 226),
        'veine': (255, 160, 60),
        'nageoire': (200, 96, 36),
        'plume': (176, 70, 26),
        'plume_milieu': (226, 124, 48),
        'plume_pointe': (246, 242, 232),
        'dent': (240, 230, 210),
        'bouche': (120, 36, 40),
        'langue': (190, 80, 90),
        'magma': (255, 170, 60),
        'magma_vif': (255, 236, 160),
        'oeil': (255, 190, 60),
        'cuir_selle': (60, 36, 22),
        'tissu_selle': (30, 60, 90),
        'or_selle': (226, 186, 70),
        'masque': (206, 164, 34),
        'cristal': (255, 200, 80),
        'acier': (120, 100, 70),
        'lame': (226, 124, 48),
    },
    'sable': {
        'ecaille': (46, 34, 22),
        'ecaille_clair': (96, 70, 38),
        'ecaille_sombre': (26, 18, 12),
        'ventre': (138, 112, 70),
        'ventre_sombre': (96, 76, 46),
        'corne': (28, 22, 18),
        'corne_pointe': (226, 206, 160),
        'griffe': (24, 20, 16),
        'membrane': (96, 56, 26),
        'membrane_bord': (40, 24, 12),
        'veine': (255, 196, 80),
        'plume': (110, 70, 30),
        'plume_milieu': (190, 140, 60),
        'plume_pointe': (255, 220, 120),
        'dent': (226, 214, 180),
        'bouche': (90, 30, 20),
        'langue': (140, 50, 40),
        'magma': (255, 190, 70),
        'magma_vif': (255, 236, 160),
        'oeil': (255, 210, 90),
        'cuir_selle': (70, 44, 26),
        'tissu_selle': (110, 30, 20),
        'or_selle': (214, 170, 70),
        'masque': (180, 150, 100),
        'cristal': (255, 190, 70),
        'acier': (120, 96, 60),
        'lame': (150, 110, 50),
        'nageoire': (96, 56, 26),
    },
    # Dragon d'eau : bleu abyssal presque noir, ventre plisse couleur d'os, bernacles, taches bioluminescentes
    'eau': {
        'ecaille': (14, 22, 32),
        'ecaille_clair': (32, 50, 66),
        'ecaille_sombre': (6, 10, 16),
        'ventre': (66, 74, 76),
        'ventre_sombre': (44, 50, 52),
        'corne': (38, 42, 46),
        'corne_pointe': (196, 200, 188),
        'griffe': (20, 24, 28),
        'membrane': (18, 34, 48),
        'membrane_bord': (8, 14, 22),
        'veine': (60, 230, 220),
        'plume': (18, 36, 50),
        'plume_milieu': (40, 80, 100),
        'plume_pointe': (110, 230, 220),
        'dent': (220, 214, 188),
        'bouche': (60, 24, 34),
        'langue': (110, 50, 60),
        'magma': (60, 230, 210),
        'magma_vif': (180, 255, 240),
        'oeil': (120, 255, 230),
        'cuir_selle': (50, 40, 34),
        'tissu_selle': (20, 50, 70),
        'or_selle': (170, 160, 120),
        'masque': (118, 116, 100),
        'cristal': (60, 230, 210),
        'acier': (80, 90, 96),
        'lame': (40, 80, 100),
        'nageoire': (20, 40, 56),
    },
    # Vouivre : serpent aile noir a reflets violets, membranes pourpres veinees de venin, escarboucle rouge au front
    'vouivre': {
        'ecaille': (18, 14, 24),
        'ecaille_clair': (62, 46, 80),
        'ecaille_sombre': (8, 6, 12),
        'ventre': (70, 62, 54),
        'ventre_sombre': (46, 40, 36),
        'corne': (24, 20, 28),
        'corne_pointe': (210, 196, 200),
        'griffe': (16, 12, 18),
        'membrane': (52, 16, 46),
        'membrane_bord': (20, 6, 18),
        'veine': (170, 255, 90),
        'plume': (40, 20, 50),
        'plume_milieu': (90, 40, 100),
        'plume_pointe': (170, 255, 90),
        'dent': (226, 220, 200),
        'bouche': (70, 20, 40),
        'langue': (120, 30, 70),
        'magma': (160, 255, 80),
        'magma_vif': (220, 255, 170),
        'oeil': (190, 255, 90),
        'cuir_selle': (44, 30, 30),
        'tissu_selle': (60, 16, 50),
        'or_selle': (170, 150, 110),
        'masque': (120, 110, 120),
        'cristal': (255, 30, 40),
        'acier': (80, 76, 90),
        'lame': (60, 40, 80),
        'nageoire': (52, 16, 46),
    },
    # Wyverne d'orage : ardoise et fer noirci, membranes gris d'orage veinees d'eclairs bleu-blanc
    'orage': {
        'ecaille': (26, 30, 38),
        'ecaille_clair': (58, 64, 78),
        'ecaille_sombre': (10, 12, 16),
        'ventre': (84, 88, 96),
        'ventre_sombre': (56, 60, 68),
        'corne': (22, 24, 30),
        'corne_pointe': (214, 222, 236),
        'griffe': (16, 18, 22),
        'membrane': (40, 46, 60),
        'membrane_bord': (14, 16, 24),
        'veine': (150, 210, 255),
        'plume': (30, 36, 50),
        'plume_milieu': (70, 84, 110),
        'plume_pointe': (190, 230, 255),
        'dent': (220, 222, 226),
        'bouche': (50, 30, 50),
        'langue': (90, 50, 80),
        'magma': (140, 200, 255),
        'magma_vif': (230, 246, 255),
        'oeil': (190, 230, 255),
        'cuir_selle': (44, 36, 32),
        'tissu_selle': (30, 40, 70),
        'or_selle': (180, 186, 196),
        'masque': (130, 136, 148),
        'cristal': (160, 215, 255),
        'acier': (80, 86, 98),
        'lame': (70, 84, 110),
        'nageoire': (40, 46, 60),
    },
    # Nocturn, dragon de Sanguina : ecailles noires a reflets prune, ventre et membranes violets,
    # membranes dechirees aux bords rouge sang, yeux et veines rouges
    'nocturne': {
        'ecaille': (22, 16, 26),
        'ecaille_clair': (44, 32, 52),
        'ecaille_sombre': (8, 6, 10),
        'ventre': (88, 52, 110),
        'ventre_sombre': (60, 34, 76),
        'corne': (18, 14, 20),
        'corne_pointe': (196, 180, 200),
        'griffe': (12, 10, 14),
        'membrane': (62, 30, 84),
        'membrane_bord': (150, 20, 34),
        'veine': (130, 22, 42),
        'plume': (30, 20, 40),
        'plume_milieu': (80, 40, 100),
        'plume_pointe': (210, 50, 70),
        'dent': (226, 220, 214),
        'bouche': (70, 14, 24),
        'langue': (120, 30, 50),
        'magma': (210, 30, 50),
        'magma_vif': (255, 120, 130),
        'oeil': (255, 40, 50),
        'cuir_selle': (36, 20, 26),
        'tissu_selle': (100, 14, 30),
        'or_selle': (200, 160, 80),
        'masque': (60, 50, 70),
        'cristal': (230, 40, 60),
        'acier': (50, 44, 60),
        'lame': (52, 34, 70),
        'nageoire': (62, 30, 84),
    },
    # Dragon de la jungle : vert mousse et brun de sous-bois en taches de camouflage, cornes jaunes,
    # nageoires veinees de jaune, yeux de reptile ambre ; lueurs bioluminescentes discretes
    'jungle': {
        'ecaille': (30, 44, 26),
        'ecaille_clair': (60, 82, 38),
        'ecaille_sombre': (14, 20, 12),
        'ventre': (92, 88, 50),
        'ventre_sombre': (64, 60, 34),
        'corne': (150, 108, 22),
        'corne_pointe': (250, 214, 80),
        'griffe': (26, 22, 16),
        'membrane': (40, 62, 30),
        'membrane_bord': (16, 24, 14),
        'veine': (226, 206, 60),
        'plume': (36, 56, 28),
        'plume_milieu': (82, 110, 40),
        'plume_pointe': (230, 200, 70),
        'dent': (214, 206, 170),
        'bouche': (90, 26, 30),
        'langue': (176, 60, 80),
        'magma': (170, 240, 70),
        'magma_vif': (230, 255, 150),
        'oeil': (230, 150, 20),
        'cuir_selle': (70, 44, 26),
        'tissu_selle': (40, 60, 26),
        'or_selle': (190, 150, 60),
        'masque': (110, 100, 70),
        'cristal': (170, 240, 70),
        'acier': (90, 92, 80),
        'lame': (60, 80, 40),
        'nageoire': (34, 54, 28),
    },
}
# matieres ajoutees apres coup : valeurs par defaut pour les palettes qui ne les definissent pas
for _p in PALETTES.values():
    _p.setdefault('acier', _p['masque'])
    _p.setdefault('lame', _p['plume_milieu'])
    _p.setdefault('nageoire', _p['membrane'])
MATS = set(PALETTES['jungle'])

GLOW_MATS = {'magma', 'magma_vif', 'oeil', 'cristal'}
ECAILLES = ('ecaille', 'ecaille_clair', 'ecaille_sombre')
SIDE = ('north', 'south', 'east', 'west')

# veines des membranes : segments (x0, z0, x1, z1) en pixels, cote gauche ; remplis par le modele
VEINES = []
# fissures de braise sur les ecailles (0 = aucune)
BRAISE = [0.0]
# joints lumineux entre les plaques du ventre ; force de la lueur au bout des plumes
PLAQUES_LUMINEUSES = [True]
LUEUR_PLUMES = [0.8]
# taches de camouflage sur les ecailles
CAMO = [False]
# taches noires (leopard) sur les ecailles
TACHES = [False]
# membranes dechirees (Nocturn) : proportion de trous dans la toile, 0 = toile intacte
TROUS = [0.0]
# hauteurs (px) entre lesquelles on assombrit vers le bas : (bas, haut)
HAUTEUR = [0.0, 110.0]


def palette(nom):
    P = PALETTES[nom]
    texture.PAL.update(P)
    texture.GLOW.update(GLOW_MATS)
    CAMO[0] = False
    TACHES[0] = False
    TROUS[0] = 0.0
    HAUTEUR[:] = [0.0, 110.0]
    # couleurs des lueurs : on les reprend de la palette (elles changent selon le dragon)


palette('feu')
_orig = texture.paint_face


def _lueur(glow, v, u, mask, couleur, force=1.0):
    h, w = mask.shape
    g = glow[v:v + h, u:u + w]
    c = np.array(couleur, float) * force
    g[mask, 0], g[mask, 1], g[mask, 2] = c[0], c[1], c[2]
    g[mask, 3] = 255


def _monde_up(c, w, h):
    """Coordonnees monde (x, z) de chaque texel d'une face 'up' (u inverse en x, v inverse en z)."""
    x0, _, z0 = c.origin
    sx, _, sz = c.size
    jj, ii = np.mgrid[0:h, 0:w]
    X = x0 + sx - (ii + 0.5) / w * sx
    Z = z0 + sz - (jj + 0.5) / h * sz
    return X, Z


def _dist_segments(X, Z, segs):
    d = np.full(X.shape, 1e9)
    for (ax, az, bx, bz, ep) in segs:
        vx, vz = bx - ax, bz - az
        L2 = vx * vx + vz * vz + 1e-9
        t = np.clip(((X - ax) * vx + (Z - az) * vz) / L2, 0, 1)
        dx, dz = X - (ax + t * vx), Z - (az + t * vz)
        d = np.minimum(d, np.sqrt(dx * dx + dz * dz) - ep * (1 - t))
    return d


def paint_face(img, glow, c, f, u, v, w, h):
    mat = c.mat
    P = texture.PAL
    if mat in GLOW_MATS or mat not in MATS:
        return _orig(img, glow, c, f, u, v, w, h)
    rng = np.random.RandomState((c.seed * 7 + ('up', 'down', 'north', 'south', 'east', 'west').index(f)) % 2**31)
    base = np.array(P[mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    n1 = noise2(w, h, c.seed * 13 + 1, 3)
    n2 = rng.rand(h, w)
    edge = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    shade = 1.0 + (n1 - 0.5) * 0.06 + (n2 - 0.5) * 0.015
    side = f in SIDE
    if mat in ECAILLES:
        # ecailles en demi-lunes, assez grandes et peu contrastees : la forme doit venir de la lumiere,
        # pas d'un quadrillage noir qui souligne chaque cube
        gx, gy = (6, 4) if min(w, h) >= 10 else (4, 3)
        row = yy // gy
        cell = (xx + (row % 2) * (gx // 2)) // gx
        lx = (xx + (row % 2) * (gx // 2)) % gx - (gx - 1) / 2
        ly = yy % gy
        arc = (lx / (gx / 2.0)) ** 2 + ((ly - 0.2) / (gy - 0.4)) ** 2
        bord = arc > 0.8
        reflet = (ly == 0) & (np.abs(lx) < gx * 0.3)
        teinte = ((cell * 7 + row * 13 + c.seed) % 5 - 2) * 0.025
        shade = shade + teinte - bord * 0.16 + reflet * 0.08
        tache = noise2(w, h, c.seed * 3 + 5, 4) > 0.7
        col = np.where(tache[..., None], col * 0.82, col)
        if CAMO[0]:
            nc = noise2(w, h, c.seed * 19 + 7, 14)
            sombre = nc > 0.6
            brun = (nc < 0.32)
            col = np.where(sombre[..., None], col * 0.5, col)
            col = np.where(brun[..., None], col * 0.45 + np.array([96, 74, 40.0]) * 0.55, col)
        if TACHES[0]:
            nt = noise2(w, h, c.seed * 23 + 11, 5.0)
            col = np.where((nt > 0.8)[..., None], col * 0.18, col)
        if BRAISE[0] > 0 and side and w >= 6 and h >= 6:
            # fissures de braise entre les ecailles (lueur)
            fis = np.abs(np.sin(xx * 0.55 + yy * 0.9 + noise2(w, h, c.seed * 5 + 1, 2.2) * 7)) < 0.09
            zone = noise2(w, h, c.seed * 7 + 2, 5) > 1 - BRAISE[0]
            m = fis & zone
            col = np.where(m[..., None], np.array(P['magma'], float), col)
            _lueur(glow, v, u, m, P['magma'], 0.9)
    elif mat in ('ventre', 'ventre_sombre'):
        # grandes plaques transversales nettes : joint noir, chanfrein clair juste apres
        if f in ('east', 'west'):
            k = xx % 5
        else:
            k = yy % 5
        pl = (k == 4)
        biseau = (k == 0)
        shade = shade - pl * 0.22 + biseau * 0.07
        if BRAISE[0] > 0 and PLAQUES_LUMINEUSES[0]:
            m = pl & (noise2(w, h, c.seed * 9 + 4, 3) > 0.55)
            col = np.where(m[..., None], np.array(P['magma'], float), col)
            _lueur(glow, v, u, m, P['magma'], 0.8)
    elif mat in ('corne', 'griffe'):
        # degrade de la base (noire) vers la pointe (os brule) : les cornes sont faites de troncons
        g = (yy / max(1, h - 1)) if side else xx / max(1, w - 1)
        stries = (yy % 3 == 0) if side else (xx % 3 == 0)
        col = col * (1.1 - 0.25 * g[..., None]) * (1 - stries[..., None] * 0.12)
        if mat == 'corne':
            # les troncons fins (petits cubes) sont les pointes : plus clairs
            fin = min(c.size[0], c.size[1]) if c.rotation else min(c.size)
            k = float(np.clip((3.4 - fin) / 2.4, 0, 1)) * 0.9
            col = col * (1 - k) + np.array(P['corne_pointe'], float) * k * (0.85 + 0.15 * n1[..., None])
    elif mat in ('membrane', 'membrane_bord'):
        if f == 'up' and VEINES:
            X, Z = _monde_up(c, w, h)
            d = _dist_segments(np.abs(X), Z, VEINES)
            veine = d < 0.55
            halo = (d >= 0.55) & (d < 1.6)
            col = col * (0.9 + 0.2 * n1[..., None])
            # plus sombre loin des doigts (au milieu de la toile) : effet de profondeur
            col = col * np.clip(1.05 - np.clip(d, 0, 14)[..., None] / 40, 0.7, 1.1)
            col = np.where(halo[..., None], col * 0.75 + np.array(P['veine'], float) * 0.25, col)
            col = np.where(veine[..., None], np.array(P['veine'], float), col)
            _lueur(glow, v, u, veine, P['veine'], 0.85)
            if TROUS[0] > 0:
                # trous et dechirures : cellules de 7 px en coordonnees monde (memes trous d'une image a l'autre),
                # jamais sur les doigts ; bord des trous rouge sang, comme une plaie
                g = 7.0
                cx, cz = np.floor(X / g), np.floor(Z / g)
                hsh = np.sin(cx * 12.9898 + cz * 78.233) * 43758.5453
                r1 = hsh - np.floor(hsh)
                hsh2 = np.sin(cx * 39.346 + cz * 11.135) * 24634.6345
                r2 = hsh2 - np.floor(hsh2)
                ox = (X / g - cx - 0.3 - r2 * 0.4) / (0.28 + r1 * 0.25)
                oz = (Z / g - cz - 0.3 - r1 * 0.4) / (0.22 + r2 * 0.35)
                rr = np.sqrt(ox * ox + oz * oz) + (n1 - 0.5) * 0.5
                actif = r1 < TROUS[0]
                loin = d > 1.4
                trou = actif & loin & (rr < 1.0)
                bord = actif & loin & (rr >= 1.0) & (rr < 1.45)
                col = np.where(bord[..., None], col * 0.35 + np.array(P['membrane_bord'], float) * 0.65, col)
                alpha = np.where(trou, 0, alpha)
        else:
            col = col * (0.9 + 0.2 * n1[..., None])
    elif mat == 'plume':
        # plume : rachis au centre, barbes en chevrons ; rouge a la base -> orange -> or a la pointe
        # le cube va de la base (z0, v = bas de la texture) vers la pointe (v = 0)
        t = 1 - (yy + 0.5) / h
        demi = (w / 2) * np.clip(np.sin(np.clip(t * 1.25, 0, 1) * math.pi / 2) ** 0.7, 0.12, 1) * np.where(t > 0.85, (1 - t) / 0.15 * 0.8 + 0.2, 1)
        dx = np.abs(xx + 0.5 - w / 2)
        dent = (np.sin((yy + dx * 1.2) * 1.4) * 0.5 + 0.5) * 0.9
        dedans = dx < demi - dent * (t > 0.15)
        alpha = np.where(dedans, 255, 0)
        c1, c2, c3 = (np.array(P[k], float) for k in ('plume', 'plume_milieu', 'plume_pointe'))
        tt = t[..., None]
        col = np.where(tt < 0.55, c1 + (c2 - c1) * (tt / 0.55), c2 + (c3 - c2) * ((tt - 0.55) / 0.45))
        chevron = (np.sin((yy + dx * 1.6) * 1.1) > 0.55)
        col = col * (1 - chevron[..., None] * 0.14)
        rachis = dx < 0.8
        col = np.where(rachis[..., None], col * 0.55, col)
        # oeil de plume sombre vers le bout (comme un paon de braise)
        oeil = ((dx / max(1.0, w * 0.22)) ** 2 + ((t - 0.78) / 0.07) ** 2) < 1
        col = np.where(oeil[..., None], col * 0.35, col)
        brille = dedans & (t > 0.88) & ~oeil
        _lueur(glow, v, u, brille, P['plume_pointe'], LUEUR_PLUMES[0])
        shade = 1 + (n1 - 0.5) * 0.08
    elif mat == 'nageoire':
        # nageoire / collerette : rayons jaunes qui partent de la base, toile sombre entre eux, bord festonne
        t = 1 - (yy + 0.5) / h
        nr = max(2, int(round(w / 3.0)))
        pos = (xx + 0.5) / w * nr
        fr = pos - np.floor(pos)
        rayon = np.abs(fr - 0.5) < 0.17
        feston = 1 - 0.16 * (1 - np.abs(fr - 0.5) * 2)
        dedans = t < feston
        alpha = np.where(dedans, 255, 0)
        col = col * (0.75 + 0.5 * t[..., None])
        col = col * (0.9 + 0.2 * n1[..., None])
        col = np.where(rayon[..., None], np.array(P['corne'], float) * (0.6 + 0.6 * t[..., None]), col)
        pointe = dedans & rayon & (t > 0.8)
        col = np.where(pointe[..., None], np.array(P['corne_pointe'], float), col)
        bord = dedans & (t > feston - 0.08) & ~rayon
        col = np.where(bord[..., None], col * 0.6 + np.array(P['veine'], float) * 0.4, col)
        shade = 1 + (n1 - 0.5) * 0.05
    elif mat == 'acier':
        # plaque d'armure : chanfrein clair sur le bord haut, bord bas noir, rivets, rayures, crasse
        haut = (yy == 1) if side else (edge == 1)
        shade = shade - (edge == 0) * 0.34 + haut * 0.22
        if side:
            shade = shade + 0.10 - (yy / max(1, h - 1)) * 0.22
        riv = (yy == 2) & (xx % 7 == 3) & side & (w >= 7) & (h >= 6)
        col = np.where(riv[..., None], np.array(P['corne_pointe'], float) * 0.55, col)
        rayure = (np.abs(np.sin(xx * 0.9 - yy * 0.45 + c.seed)) < 0.04) & (noise2(w, h, c.seed * 11 + 3, 3) > 0.72)
        col = np.where(rayure[..., None], col * 1.35, col)
        crasse = noise2(w, h, c.seed * 17 + 2, 4)
        col = col * (0.86 + 0.22 * crasse[..., None])
    elif mat == 'lame':
        # lame-plume : flancs droits qui s'effilent en pointe, gouttiere sombre au centre, fil poli sur le bord
        t = 1 - (yy + 0.5) / h
        demi = (w / 2) * np.where(t < 0.12, 0.55 + t / 0.12 * 0.45, np.where(t < 0.62, 1.0, np.clip((1 - t) / 0.38, 0, 1) ** 0.85))
        dx = np.abs(xx + 0.5 - w / 2)
        dedans = dx < np.maximum(demi, 0.6) * (t < 0.985)
        alpha = np.where(dedans, 255, 0)
        fil = dedans & (dx > demi - 1.0)
        gouttiere = dx < max(0.8, w * 0.07)
        g = 0.7 + 0.4 * t
        col = col * g[..., None]
        # bande sombre le long de la gouttiere, plus claire vers le fil (biseau)
        col = col * (0.8 + 0.35 * np.clip(dx / np.maximum(demi, 1), 0, 1))[..., None]
        col = np.where(gouttiere[..., None], col * 0.5, col)
        col = np.where(fil[..., None], col * 0.4 + np.array(P['corne_pointe'], float) * 0.45, col)
        # crans de la lame (dents de scie) sur la moitie basse
        cran = dedans & (dx > demi - 2.2) & (dx <= demi - 1.3) & ((yy % 4) == 0) & (t < 0.6)
        col = np.where(cran[..., None], col * 0.35, col)
        shade = 1 + (n1 - 0.5) * 0.1
    elif mat in ('masque',):
        # masque d'os : plaques lisses, fissures fines, bords sombres
        fis = np.abs(np.sin(xx * 0.8 + yy * 1.7 + noise2(w, h, c.seed * 3, 2.5) * 6)) < 0.06
        col = col * (1 - fis[..., None] * 0.35) * (1 - (edge == 0)[..., None] * 0.25)
        g = (yy / max(1, h - 1)) if side else 0.5
        col = col * (1.05 - 0.2 * np.asarray(g)[..., None] if side else 1)
    elif mat == 'dent':
        g = (yy / max(1, h - 1)) if side else xx / max(1, w - 1)
        col = col * (1.04 - 0.16 * g[..., None])
    elif mat in ('bouche', 'langue'):
        col = col * (0.85 + 0.3 * n1[..., None])
    elif mat in ('cuir_selle',):
        shade = shade + (n2 - 0.5) * 0.1 - (edge == 0) * 0.25
        couture = (edge == 1) & ((xx + yy) % 2 == 0)
        col = np.where(couture[..., None], np.array([200, 170, 120.0]), col)
    elif mat == 'tissu_selle':
        border = edge <= 1
        col = np.where(border[..., None], np.array(P['or_selle'], float), col)
        motif = ((xx + yy) % 6 == 0) & (edge > 2)
        col = np.where(motif[..., None], col * 1.35, col)
    elif mat == 'or_selle':
        col = col * (1 + (n1[..., None] - 0.5) * 0.35)
        shade = shade - (edge == 0) * 0.2
    if mat in ECAILLES + ('ventre', 'ventre_sombre', 'acier', 'masque') and not c.rotation:
        y0, sy = c.origin[1], c.size[1]
        if f == 'up':
            Y = np.full((h, w), y0 + sy)
        elif f == 'down':
            Y = np.full((h, w), y0)
        else:
            Y = y0 + sy - (yy + 0.5) / h * sy
        k = np.clip((Y - HAUTEUR[0]) / max(1.0, HAUTEUR[1] - HAUTEUR[0]), 0, 1)
        shade = shade * (0.68 + 0.42 * k) * (0.82 if f == 'down' else 1.0)
    col = np.clip(col * shade[..., None], 0, 255)
    if mat in ECAILLES + ('ventre', 'ventre_sombre', 'nageoire', 'masque'):
        col = plancher(col, P)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha


# en jeu, les pixels presque noirs du corps (taches, camouflage, ecailles sombres, ventre dans l'ombre)
# se lisent comme des trous dans le modele : on garde toujours un minimum de lumiere, dans la teinte du dragon
PLANCHER = 0.7


def plancher(col, P):
    ref = np.array(P['ecaille_clair'], float)
    lref = max(1.0, 0.3 * ref[0] + 0.59 * ref[1] + 0.11 * ref[2])
    mini = max(24.0, PLANCHER * lref)
    L = 0.3 * col[..., 0] + 0.59 * col[..., 1] + 0.11 * col[..., 2]
    # sous le plancher : on garde un quart du detail et on remonte vers la couleur du dragon (et pas vers le gris),
    # la luminosite va alors de 0.75 a 1 fois le plancher
    cible = ref * (mini / lref)
    return np.where(L[..., None] < mini, col * 0.25 + cible * 0.75, col)


texture.paint_face = paint_face
