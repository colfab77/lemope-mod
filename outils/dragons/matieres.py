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
        'ventre': (206, 122, 48),         # plaques du ventre : ambre
        'ventre_sombre': (150, 74, 30),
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
}
# matieres ajoutees apres coup : valeurs par defaut pour les palettes qui ne les definissent pas
for _p in PALETTES.values():
    _p.setdefault('acier', _p['masque'])
    _p.setdefault('lame', _p['plume_milieu'])
MATS = set(PALETTES['acier'])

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


def palette(nom):
    P = PALETTES[nom]
    texture.PAL.update(P)
    texture.GLOW.update(GLOW_MATS)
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
        # grandes ecailles en demi-lunes, nettes : rangees decalees, bord bas noir, liseré clair en haut,
        # chaque ecaille avec sa propre teinte (aspect de plaques, pas de laine)
        row = yy // 3
        cell = (xx + (row % 2) * 2) // 4
        lx = (xx + (row % 2) * 2) % 4 - 1.5
        ly = yy % 3
        arc = (lx / 2.0) ** 2 + ((ly - 0.2) / 2.6) ** 2
        bord = arc > 0.78
        reflet = (ly == 0) & (np.abs(lx) < 1.2)
        teinte = ((cell * 7 + row * 13 + c.seed) % 5 - 2) * 0.035
        shade = shade + teinte - bord * 0.30 + reflet * 0.16
        # degrade : plus clair sur le dessus du corps, plus sombre en bas des flancs
        if side:
            g = yy / max(1, h - 1)
            shade = shade + 0.07 - g * 0.16
        tache = noise2(w, h, c.seed * 3 + 5, 4) > 0.7
        col = np.where(tache[..., None], col * 0.82, col)
        col = col * (1 - (edge == 0)[..., None] * 0.12)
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
        shade = shade - pl * 0.38 + biseau * 0.14
        g = (xx / max(1, w - 1)) if f in ('up', 'down') else yy / max(1, h - 1)
        shade = shade + 0.06 - np.abs(g - 0.5) * 0.16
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
    col = np.clip(col * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha


texture.paint_face = paint_face
