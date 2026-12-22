"""Matieres des grands serpents. Chaque creature declare ses matieres : nom -> (style, couleur, couleur 2, couleur 3).

Styles : ecaille (losanges carenes), plaque (armure biseautee), ventre (plaques transversales), corne (stries, pointe claire),
plume (barbes en chevrons, degrade base -> bout), poil (meches), pierre (fissuree), metal, tissu (raye), lueur, uni.
"""
import numpy as np
import chemins_serpents  # noqa: F401
import texture
from texture import noise2

M = {}
SIDE = ('north', 'south', 'east', 'west')
FACES = ('up', 'down', 'north', 'south', 'east', 'west')


def palette(p):
    M.clear()
    for k, v in p.items():
        M[k] = (v[0],) + tuple(np.array(c, float) for c in v[1:])


def paint_face(img, glow, c, f, u, v, w, h):
    mat = M[c.mat]
    style, c1 = mat[0], mat[1]
    c2 = mat[2] if len(mat) > 2 else c1 * 0.6
    c3 = mat[3] if len(mat) > 3 else np.minimum(255, c1 * 1.4 + 12)
    seed = c.seed * 7 + FACES.index(f)
    rng = np.random.RandomState(seed)
    yy, xx = np.mgrid[0:h, 0:w]
    n1 = noise2(w, h, seed * 13 + 1, 3)
    n2 = rng.rand(h, w)
    edge = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    side = f in SIDE
    col = np.broadcast_to(c1, (h, w, 3)).copy()
    shade = 1 + (n2 - 0.5) * 0.08
    bas = (yy / max(1, h - 1)) if side else np.zeros((h, w))
    lum = np.zeros((h, w), bool)

    def mets(masque, couleur, force=1.0):
        nonlocal col
        col = np.where(masque[..., None], col * (1 - force) + np.asarray(couleur, float) * force, col)

    if style == 'ecaille':
        # grandes ecailles en pointe (6 x 5), carenees : arete claire, bord d'attaque eclaire, joint sombre
        gx, gy = (6, 5) if min(w, h) >= 7 else (4, 4)
        row = yy // gy
        X = xx + (row % 2) * (gx // 2)
        cell = X // gx
        lx = np.abs(X % gx - (gx - 1) / 2)
        ly = yy % gy
        limite = gx / 2 - np.maximum(0, ly - 1) * (gx / 2) / (gy - 1)
        dehors = lx >= limite
        t = (cell * 5 + row * 11 + c.seed) % 7
        shade = shade + (t - 3) * 0.03
        mets(dehors, c2, 0.6)
        mets((ly == 0) & ~dehors, c3, 0.32)
        mets((lx < 0.6) & ~dehors, c3, 0.3)
        mets((t == 0) & ~dehors, c3, 0.25)
        shade = shade * (1.08 - 0.34 * bas)
    elif style == 'plaque':
        # plaque d'armure : lisere clair en haut, bord sombre, arete centrale
        grand = min(w, h) >= 3
        if grand:
            mets(edge == 0, c2, 0.75)
            haut = (yy == 1) if side else (edge == 1)
            mets(haut, c3, 0.6)
            mets((n1 > 0.72) & (edge > 1), c2, 0.25)
        else:
            shade = shade * 0.9
        shade = shade * (1.05 - 0.25 * bas) + (n1 - 0.5) * 0.12
    elif style == 'ventre':
        k = (xx if f in ('east', 'west') else yy) % 4
        mets(k == 3, c2, 0.8)
        mets(k == 0, c3, 0.5)
        if f in ('up', 'down') and w >= 6:
            mets((xx == 0) | (xx == w - 1), c2, 0.5)
        shade = shade + (n1 - 0.5) * 0.1
    elif style == 'corne':
        stries = (yy % 3 == 0) if side else (yy % 3 == 1)
        fin = min(c.size[0], c.size[1])
        k = float(np.clip((3.6 - fin) / 2.4, 0, 1))
        col = c1 * (1 - k) + c3 * k + np.zeros((h, w, 3))
        mets(stries, c2, 0.35)
        shade = shade * (1.05 - 0.2 * bas)
    elif style == 'plume':
        # la base est en bas de la face (z0), le bout en haut
        long_v = f in ('up', 'down') or h >= w
        t = 1 - (yy + 0.5) / h if f == 'up' else (yy + 0.5) / h if f == 'down' else (xx + 0.5) / w
        if f == 'east':
            t = 1 - t
        dx = np.abs(xx + 0.5 - w / 2) if f in ('up', 'down') else np.abs(yy + 0.5 - h / 2)
        axe = yy if f in ('up', 'down') else xx
        mets(((axe + dx.astype(int)) % 3 == 0), c2, 0.45)
        if f in ('up', 'down') and w >= 3:
            mets(dx < (0.6 if w % 2 else 1.1), c3, 0.45)
        shade = shade * (0.78 + 0.32 * t)
    elif style == 'poil':
        m = noise2(w, h, seed * 3 + 1, 1.3)
        k = (rng.rand(1, w).repeat(h, 0) + (yy + rng.randint(0, 5, (1, w))) % 5 * 0.12)
        mets(k > 1.0, c2, 0.5)
        mets(k < 0.25, c3, 0.6)
        shade = shade * (1.06 - 0.25 * bas) + (m - 0.5) * 0.1
    elif style == 'pierre':
        fis = np.abs(np.sin(xx * 0.7 + yy * 0.9 + noise2(w, h, seed * 5, 2.4) * 7)) < 0.13
        mets(n1 > 0.62, c3, 0.35)
        mets(n1 < 0.3, c2, 0.4)
        mets(fis, c2, 0.85)
        mets(edge == 0, c2, 0.35)
        shade = shade * (1.05 - 0.22 * bas)
    elif style == 'fissure':
        # plaque de pierre fendue : une lueur dans les fentes
        fis = np.abs(np.sin(xx * 0.5 + yy * 0.75 + noise2(w, h, seed * 5, 3.0) * 6)) < 0.12
        mets(n1 > 0.62, np.minimum(255, c1 * 1.25), 0.5)
        mets(n1 < 0.3, c2, 0.45)
        mets(edge == 0, c2, 0.5)
        lum = fis & (edge > 0) & (noise2(w, h, seed * 9, 4) > 0.45)
        shade = shade * (1.05 - 0.22 * bas)
        mets(fis, c2, 0.8)
        mets(lum, c3)
    elif style == 'metal':
        mets(edge == 0, c2, 0.55)
        mets((xx + yy) % 7 == 1, c3, 0.5)
        shade = shade * (1.1 - 0.3 * bas)
    elif style == 'ecorce':
        # fibres de bois dans la longueur, noeuds et mousse dans les creux
        long_x = w > h
        k = noise2(w, h * 1, seed * 3, 1.2) if min(w, h) < 3 else (noise2(w, 1, seed * 3, 1.1).repeat(h, 0) if not long_x else noise2(1, h, seed * 3, 1.1).repeat(w, 1))
        mets(k > 0.62, c2, 0.7)
        mets(k < 0.25, np.minimum(255, c1 * 1.3), 0.5)
        mets(noise2(w, h, seed * 7, 3.5) > 0.7, c3, 0.55)
        shade = shade * (1.06 - 0.26 * bas)
    elif style == 'petale':
        # coeur sombre, bord clair, fines nervures
        dx = np.abs(xx + 0.5 - w / 2)
        mets(dx > w * 0.36, c3, 0.55)
        mets((xx % 3 == 1) & (n1 > 0.4), c2, 0.3)
        shade = shade * (1.04 - 0.16 * bas)
    elif style == 'cuir':
        # peau d'aile : cuir marbre, veines fines qui suivent la longueur
        long_v = f in ('up', 'down')
        axe, trav = (yy, xx) if long_v else (xx, yy)
        veine = np.abs(trav - w * 0.5 - np.sin(axe * 0.33 + c.seed) * w * 0.3 - (n1 - 0.5) * 3) < 0.5
        mets(n1 > 0.6, np.minimum(255, c1 * 1.22), 0.6)
        mets(n1 < 0.35, c2, 0.45)
        mets(veine & (noise2(w, h, seed * 5, 5) > 0.42), c3, 0.8)
        shade = shade * (1.05 - 0.18 * bas)
    elif style == 'tissu':
        k = (xx if f in ('east', 'west') else yy) % 6
        mets(k < 3, c2)
        mets(edge == 0, c3, 0.8)
    elif style == 'lueur':
        mets(n1 > 0.55, c3, 0.6)
        mets((edge == 0) & (min(w, h) > 3), c2, 0.5)
        lum[:] = True
    elif style == 'cristal':
        mets((xx * 2 + yy) % 9 < 3, c3, 0.6)
        mets(edge == 0, c2, 0.35)
        lum = (xx * 2 + yy) % 9 < 1
    elif style == 'rune':
        # plaque sombre gravee d'un signe lumineux
        cx, cy = (w - 1) / 2, (h - 1) / 2
        dx, dy = np.abs(xx - cx), np.abs(yy - cy)
        signe = (np.abs(dx + dy - min(cx, cy) * 0.75) < 0.6) | ((dx < 0.6) & (dy < 1))
        mets(edge == 0, c2, 0.6)
        mets(signe, c3)
        lum = signe
    col = np.clip(col * shade[..., None], 0, 255)
    if f == 'down' and style not in ('lueur', 'plume'):
        col = col * 0.8
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = 255
    if lum.any():
        g = glow[v:v + h, u:u + w]
        g[lum, :3] = col[lum]
        g[lum, 3] = 255


texture.paint_face = paint_face
