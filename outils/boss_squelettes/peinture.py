"""Matieres en plus pour le Geant et la Reine (le reste vient de dragon_royal/texture.py)."""
import numpy as np
import texture
from texture import noise2

NOUVEAU = {
    'rust': (92, 62, 46),          # fer rouille
    'iron_dark': (48, 46, 52),     # fer noirci
    'chain': (58, 56, 62),
    'wood': (96, 64, 38),          # tonneaux de poudre
    'leather': (78, 52, 36),
    'leather_torn': (70, 46, 32),
    'ember': (255, 140, 40),       # braise (lueur du geant)
    'ember_bright': (255, 214, 120),
    'powder': (30, 26, 28),        # bombes
    'cloth_black': (26, 22, 30),   # robe de la Reine
    'velvet': (110, 16, 30),       # velours pourpre
    'velvet_torn': (100, 14, 28),
    'blade': (56, 58, 70),         # acier noir
    'ruby': (255, 50, 70),         # gemmes (lueur de la Reine)
    'eye_red': (255, 70, 80),
    'soul_red': (190, 20, 50),
    'pearl': (228, 222, 236),
}
texture.PAL.update(NOUVEAU)
texture.GLOW.update({'ember', 'ember_bright', 'ruby', 'eye_red', 'soul_red'})

_orig = texture.paint_face


def paint_face(img, glow, c, f, u, v, w, h):
    mat = c.mat
    if mat == 'armor_queen':
        # armure noire et or de la Reine : la rune est rouge au lieu de turquoise
        c.mat = 'armor'
        _orig(img, glow, c, f, u, v, w, h)
        c.mat = mat
        r = img[v:v + h, u:u + w]
        cyan = (r[..., 1] > r[..., 0] + 60) & (r[..., 3] > 0)
        r[cyan, 0], r[cyan, 1], r[cyan, 2] = 200, 34, 56
        return
    if mat not in NOUVEAU or mat in texture.GLOW:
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
    if mat in ('rust', 'iron_dark', 'chain'):
        stain = noise2(w, h, c.seed * 5 + 2, 2.5)
        if mat == 'rust':
            col = np.where((stain > 0.55)[..., None], np.array([130, 70, 34.0]), col)
            col = np.where((stain < 0.25)[..., None], np.array([70, 68, 74.0]), col)
        else:
            col = np.where((stain > 0.7)[..., None], np.array([96, 60, 40.0]), col)
        shade = shade - (edge == 0) * 0.2
        if w > 5 and h > 5:  # rivets
            for (rx, ry) in ((1, 1), (w - 2, 1), (1, h - 2), (w - 2, h - 2)):
                col[ry, rx] = (150, 140, 130)
        if mat == 'chain':
            maille = ((xx + yy) % 3 == 0)
            col = col * (1 - maille[..., None] * 0.45)
    elif mat == 'wood':
        planches = (xx % 4 == 0)
        col = col * (1 - planches[..., None] * 0.35)
        grain = np.sin(yy * 1.7 + n1 * 5) > 0.7
        col = col * (1 - grain[..., None] * 0.12)
        cercle = (yy % 6 == 1) & (h > 5)
        col = np.where(cercle[..., None], np.array([54, 52, 58.0]), col)
    elif mat in ('leather', 'leather_torn'):
        col = col * (1 + (n1[..., None] - 0.5) * 0.3)
        couture = (edge == 1) & ((xx + yy) % 2 == 0)
        col = np.where(couture[..., None], np.array([140, 120, 90.0]), col)
        if mat == 'leather_torn':
            tear = (h - 1 - yy) < (noise2(w, 1, c.seed + 41, 1.4)[0][None, :] * h * 0.45)
            alpha = np.where(tear, 0, 255)
    elif mat == 'powder':
        col = col * (1 + (n1[..., None] - 0.5) * 0.5)
        bande = (yy == h // 2)
        col = np.where(bande[..., None], np.array([150, 40, 30.0]), col)
    elif mat in ('cloth_black', 'velvet', 'velvet_torn'):
        plis = np.sin(xx * 1.1 + n1 * 3) * 0.12
        shade = shade + plis
        if mat != 'velvet' or h > 6:
            ourlet = (h - 1 - yy) < 2
            col = np.where(ourlet[..., None], np.array(texture.PAL['gold'], float), col)
            motif = ((xx % 6 == 3) & (yy % 6 == 3))
            col = np.where(motif[..., None], np.array([150, 112, 44.0]), col)
        if mat in ('cloth_black', 'velvet_torn'):
            tear = (h - 1 - yy) < (noise2(w, 1, c.seed + 9, 1.3)[0][None, :] * h * 0.35)
            holes = noise2(w, h, c.seed * 31, 2.4) > 0.82
            alpha = np.where(tear | (holes & (yy > h * 0.5)), 0, 255)
    elif mat == 'blade':
        fil = (xx == 0) | (xx == w - 1)
        col = np.where(fil[..., None], np.array([200, 205, 215.0]), col)
        rune = (xx == w // 2) & (yy % 4 != 0) & (w >= 3)
        col = np.where(rune[..., None], np.array([170, 30, 50.0]), col)
        shade = 1 + (n2 - 0.5) * 0.1
    elif mat == 'pearl':
        shade = 1 + (n1 - 0.5) * 0.1
    col = np.clip(col * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha


texture.paint_face = paint_face
