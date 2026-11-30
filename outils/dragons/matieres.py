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
    },
}

GLOW_MATS = {'magma', 'magma_vif', 'oeil'}
ECAILLES = ('ecaille', 'ecaille_clair', 'ecaille_sombre')
SIDE = ('north', 'south', 'east', 'west')

# veines des membranes : segments (x0, z0, x1, z1) en pixels, cote gauche ; remplis par le modele
VEINES = []
# fissures de braise sur les ecailles (0 = aucune)
BRAISE = [0.0]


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
    if mat in GLOW_MATS or mat not in PALETTES['feu']:
        return _orig(img, glow, c, f, u, v, w, h)
    rng = np.random.RandomState((c.seed * 7 + ('up', 'down', 'north', 'south', 'east', 'west').index(f)) % 2**31)
    base = np.array(P[mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    n1 = noise2(w, h, c.seed * 13 + 1, 3)
    n2 = rng.rand(h, w)
    edge = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    shade = 1.0 + (n1 - 0.5) * 0.14 + (n2 - 0.5) * 0.05
    side = f in SIDE
    if mat in ECAILLES:
        # ecailles imbriquees en demi-lunes : rangees decalees, bord bas sombre, reflet en haut
        row = yy // 3
        lx = (xx + (row % 2) * 2) % 4 - 1.5
        ly = yy % 3
        arc = (lx / 2.0) ** 2 + ((ly - 0.2) / 2.6) ** 2
        bord = arc > 0.78
        reflet = (arc < 0.3) & (ly == 0)
        shade = shade - bord * 0.17 + reflet * 0.12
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
        # grandes plaques transversales (le long du corps)
        if f in ('up', 'down'):
            pl = (yy % 4 == 3)
        else:
            pl = (xx % 4 == 3) if f in ('east', 'west') else (yy % 4 == 3)
        shade = shade - pl * 0.22 + (n1 - 0.5) * 0.1
        g = (xx / max(1, w - 1)) if f in ('up', 'down') else yy / max(1, h - 1)
        shade = shade + 0.06 - np.abs(g - 0.5) * 0.16
        if BRAISE[0] > 0:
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
        _lueur(glow, v, u, brille, P['plume_pointe'], 0.8)
        shade = 1 + (n1 - 0.5) * 0.08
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
