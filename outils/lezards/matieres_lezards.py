"""Matieres du peuple des lezards (hommes-lezards, crapaud geant, hydre).  Toutes commencent par l_ (liste : MIENNES).

- l_ecaille / l_plaque / l_ventre : ecailles en quinconce, grosses plaques du dos, plastron annele ;
- l_glyphe : plaque a glyphe allume ;
- l_peau : peau d'amphibien, tachetee et verruqueuse ;
- l_voile : crete membraneuse a rayons, bord dechire ; l_plume* : plumes decoupees (texture transparente) ;
- l_or (grave d'une grecque), l_orp (or uni), l_turq (mosaique de turquoise), l_jade, l_obsi (obsidienne) ;
- l_tissu : etoffe tissee a frise en escalier ; l_jaguar : peau tachetee ; l_disque : disque solaire ;
- l_bouclier : face du chimalli ; l_oeil, l_lueur, l_poche : parties qui luisent dans le noir.
"""
import numpy as np
import chemins  # noqa: F401
import texture
import dense2
from texture import noise2

SIDE = ('north', 'south', 'east', 'west')
FIXE = {
    'l_griffe': (46, 40, 42), 'l_dent': (236, 224, 188), 'l_corne': (92, 74, 62), 'l_gueule': (132, 34, 46), 'l_langue': (196, 70, 86),
    'l_or': (214, 158, 54), 'l_orp': (232, 180, 72), 'l_turq': (38, 168, 160), 'l_jade': (44, 134, 92), 'l_obsi': (34, 28, 46),
    'l_bois': (104, 66, 42), 'l_cuir': (92, 54, 36), 'l_corde': (176, 142, 92), 'l_pierre': (128, 128, 116), 'l_os': (222, 210, 178),
    'l_jaguar': (214, 146, 62), 'l_disque': (226, 170, 60), 'l_bouclier': (190, 44, 40), 'l_mousse': (84, 112, 48), 'l_noir': (18, 14, 18),
    'l_plumev': (22, 150, 96), 'l_plumer': (196, 38, 40), 'l_plumeb': (30, 104, 176), 'l_plumeo': (240, 168, 44), 'l_plumec': (238, 230, 210),
    'l_plumen': (60, 44, 40),
}
BOUT = {'l_plumev': (24, 86, 150), 'l_plumer': (92, 14, 34), 'l_plumeb': (18, 40, 96), 'l_plumeo': (206, 72, 30), 'l_plumec': (60, 44, 40),
        'l_plumen': (238, 230, 210)}
#          ecaille, dos, ventre, motif, crete, oeil, tissu
ROBES = {
    'emeraude': ((58, 132, 82), (26, 72, 58), (206, 206, 142), (22, 92, 84), (226, 92, 40), (255, 190, 40), (150, 34, 40)),
    'lagune': ((40, 124, 140), (20, 58, 88), (198, 214, 190), (24, 82, 112), (240, 176, 50), (255, 150, 40), (196, 96, 34)),
    'ocre': ((178, 116, 56), (104, 56, 40), (234, 206, 150), (128, 68, 40), (40, 168, 160), (110, 255, 200), (30, 104, 118)),
    'obsidienne': ((62, 58, 74), (30, 26, 40), (150, 132, 132), (42, 36, 54), (190, 40, 56), (255, 70, 50), (92, 26, 70)),
    'marecage': ((92, 104, 58), (50, 58, 40), (190, 180, 128), (66, 76, 44), (140, 60, 44), (255, 210, 60), (150, 34, 40)),
    'corail': ((190, 66, 52), (96, 26, 40), (240, 206, 160), (130, 34, 40), (30, 150, 160), (120, 255, 220), (28, 74, 110)),
    'albatre': ((214, 206, 184), (150, 138, 130), (246, 240, 222), (184, 168, 148), (210, 50, 60), (255, 60, 70), (24, 104, 96)),
    'venin': ((40, 50, 66), (16, 20, 34), (120, 172, 90), (150, 220, 50), (150, 230, 60), (190, 255, 70), (90, 40, 120)),
}
ROBE_MATS = ('l_ecaille', 'l_plaque', 'l_ventre', 'l_motif', 'l_voile', 'l_oeil', 'l_tissu')
LUMINEUX = {'l_oeil', 'l_lueur', 'l_poche'}
P = texture.PAL
P.update(FIXE)
P.update({'l_lueur': (90, 255, 210), 'l_poche': (150, 230, 60)})
dense2.FIN.update({k: 4 for k in list(BOUT) + ['l_or', 'l_tissu', 'l_turq']})
dense2.FIN.update({'l_disque': 5, 'l_bouclier': 5, 'l_oeil': 5, 'l_voile': 3, 'l_jaguar': 3})


def robe(nom):
    P.update(zip(ROBE_MATS, ROBES[nom]))
    P['l_poche'] = ROBES[nom][4]
    P['l_peau'] = ROBES[nom][0]
    P['l_glyphe'] = tuple(int(x * 0.8 + 16) for x in ROBES[nom][1])


robe('emeraude')
# le lezard des fennecs a aussi des matieres en l_ (peintes par outils/fennecs/desert.py) : on ne prend que les notres
MIENNES = set(FIXE) | set(ROBE_MATS) | {'l_lueur', 'l_poche', 'l_peau', 'l_glyphe'}
_suivant = texture.paint_face

# frise en escalier (grecque azteque), 8 x 6
FRISE = np.array([[int(x) for x in s] for s in ('11111111', '10000001', '10111101', '10100101', '11101101', '00000001')], bool)


def _bord(w, h):
    yy, xx = np.mgrid[0:h, 0:w]
    return np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))


def paint_face(img, glow, c, f, u, v, w, h):
    mat = c.mat
    if mat not in MIENNES:
        return _suivant(img, glow, c, f, u, v, w, h)
    base = np.array(P[mat], float)
    rng = np.random.RandomState((c.seed * 31 + sum(map(ord, f))) % 2**31)
    yy, xx = np.mgrid[0:h, 0:w]
    gy = yy / max(1, h - 1)
    e = _bord(w, h)
    n = noise2(w, h, c.seed * 13 + 1, 4)
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    sh = 1 + (n - 0.5) * 0.12
    side = f in SIDE
    lum = np.zeros((h, w), bool)
    if side:
        sh = sh + 0.07 - gy * 0.17
    elif f == 'down':
        sh = sh - 0.16

    def mix(mask, coul, a=1.0):
        nonlocal col
        m = (mask * a)[..., None]
        col = col * (1 - m) + np.array(coul, float) * m

    if mat in ('l_ecaille', 'l_plaque'):
        L, H = (4, 3) if mat == 'l_ecaille' else (6, 5)
        r = yy // H
        xd = xx + (r % 2) * (L // 2)
        k = (xd // L * 7 + r * 13 + c.seed * 3) % 11 / 10.0
        sh = sh + (k - 0.5) * 0.17
        creux = (yy % H == H - 1) | ((xd % L == 0) & (yy % H > 0))
        sh = sh - creux * 0.20 + ((yy % H == 0) & ~creux) * 0.10
        if mat == 'l_ecaille':
            if f == 'up':
                mix(np.ones((h, w)), P['l_plaque'], 0.55)
            elif side:
                mix(np.clip(0.5 - gy, 0, 1), P['l_plaque'], 0.9)
                if f != 'south':
                    mix(np.clip(gy - 0.75, 0, 1), P['l_ventre'], 1.0)
            # taches qui suivent les ecailles (une ecaille entiere change de teinte), plus serrees vers le dos
            g = noise2(w // L + 3, h // H + 2, c.seed * 17 + 5, 2.2)
            t = g[r, xd // L]
            mix(t > 0.56 + 0.2 * gy, P['l_motif'], 0.5)
        else:
            sh = sh + (e == 0) * -0.18 + ((e == 1) & (yy < h / 2)) * 0.14
    elif mat == 'l_glyphe':
        # plaque gravee : un glyphe carre (double cadre, oeil, crochets) allume
        sh = sh + (e == 0) * -0.2 + ((e == 1) & (yy < h / 2)) * 0.14
        if min(w, h) >= 7:
            cx, cy = (w - 1) // 2, (h - 1) // 2
            u_ = max(1, min(w, h) // 11)
            dx, dy = (xx - cx) // u_, (yy - cy) // u_
            a, b = np.abs(dx), np.abs(dy)
            formes = [((np.maximum(a, b) == 3) & ~((dx == 0) & (dy > 0))) | (np.maximum(a, b) == 0) | ((dx == 0) & (dy < 0) & (b < 3)) | ((b == 1) & (a == 1)),
                      ((a + b) == 3) | ((a + b) == 0) | ((a == 3) & (b == 3)) | ((b == 3) & (a == 2)),
                      ((b == 3) & (a < 4)) | ((dx == 3) & (dy < 1)) | ((dy == 0) & (dx > -2) & (a < 4)) | ((dx == -1) & (dy >= 0) & (dy < 3)) | ((dx == -3) & (dy > -3) & (b < 4))]
            lum = formes[c.seed % 3]
            mix(lum, np.clip(np.array(P['l_poche'], float) * 1.1 + 20, 0, 255))
    elif mat == 'l_peau':
        # peau d'amphibien : lisse, dos sombre, grandes taches bordees de clair, verrues
        base2 = np.array(P['l_ecaille'], float)
        if f == 'up':
            mix(np.ones((h, w)), P['l_plaque'], 0.35)
        elif side:
            mix(np.clip(0.4 - gy, 0, 1), P['l_plaque'], 0.9)
            mix(np.clip(gy - 0.55, 0, 1), P['l_ventre'], 1.1)
        t = noise2(w, h, c.seed * 17 + 5, 8)
        mix((t > 0.6) & (t < 0.66), base2 * 1.35 + 14, 0.7)
        mix(t >= 0.66, P['l_plaque'], 0.75)
        for _ in range(w * h // 45):
            cx, cy = rng.randint(0, w), rng.randint(0, h)
            col[cy, cx] = col[cy, cx] * 1.3 + 12
            if cy + 1 < h:
                col[cy + 1, cx] *= 0.7
    elif mat == 'l_ventre':
        an = yy % 5 if side else xx % 5
        sh = sh - (an == 4) * 0.24 + (an == 0) * 0.07
        mix(np.abs(xx - (w - 1) / 2) / max(1, w / 2) > 0.8, P['l_ecaille'], 0.35)
    elif mat == 'l_voile':
        t = 1 - gy                                                    # 1 = bord libre (haut)
        ray = xx % 6
        mix(np.clip(1 - t * 1.6, 0, 1), P['l_plaque'], 0.9)
        sh = sh - (ray == 0) * 0.35 + (ray == 1) * 0.12
        creux = np.array([0, 1, 3, 4, 3, 1])[ray] + rng.randint(0, 2, w)[None, :]
        if h > 6:
            alpha = np.where(yy < creux, 0, 255)
        mix((yy < creux + 2) & (h > 6), base * 1.25)
        if h > 14:                                                    # le bord libre luit
            pointe = (t > 0.8 - 0.05 * (ray % 3)) & (alpha > 0)
            mix(pointe, np.clip(np.array(P['l_poche'], float) * 1.15 + 25, 0, 255))
            lum = pointe
    elif mat in BOUT:
        # plume : hampe claire, barbes obliques, bout colore et ocelle
        t = 1 - (yy + 0.5) / h                                         # 0 au pied, 1 a la pointe
        x = (xx + 0.5 - w / 2) / (w / 2)
        demi = np.clip(0.42 + 0.75 * t, 0, 0.96) * np.sqrt(np.clip(1 - np.clip((t - 0.72) / 0.28, 0, 1) ** 2, 0, 1))
        alpha = np.where(np.abs(x) <= demi + 0.02, 255, 0)
        entaille = ((yy + (np.abs(x) * w / 2).astype(int)) % 11 == 3) & (np.abs(x) > demi * 0.55)
        alpha = np.where(entaille, 0, alpha)
        mix(np.clip((t - 0.66) * 5, 0, 1), BOUT[mat])
        mix(np.abs(t - 0.62) < 0.035, FIXE['l_plumeo' if mat != 'l_plumeo' else 'l_plumec'])
        barbe = (yy + (np.abs(x) * w / 2).astype(int)) % 3 == 0
        sh = 1 - barbe * 0.16 + (x < 0) * 0.06 - (1 - t) * 0.14
        mix((np.abs(xx + 0.5 - w / 2) < 0.8) & (t < 0.9), (236, 220, 180), 0.75)
    elif mat in ('l_or', 'l_orp'):
        sh = sh + (n - 0.5) * 0.15
        mix(noise2(w, h, c.seed + 9, 5) > 0.74, (150, 92, 36), 0.5)
        if min(w, h) >= 4:
            sh = sh + ((xx == 0) | (yy == 0)) * 0.24 - ((xx == w - 1) | (yy == h - 1)) * 0.26
        if mat == 'l_or' and side and h >= 9 and w >= 9:
            y0 = (h - 6) // 2
            m = np.zeros((h, w), bool)
            x0 = (w - 2) % 8 // 2 + 1
            for i in range(w):
                if x0 <= i < x0 + (w - 2) // 8 * 8:
                    m[y0:y0 + 6, i] = FRISE[:, (i - x0) % 8]
            sh = sh - m * 0.42 + np.roll(m, 1, 0) * ~m * 0.12
    elif mat == 'l_turq':
        r = yy // 3
        k = ((xx + (r % 2)) // 3 * 5 + r * 11 + c.seed) % 7
        col = np.array([(38, 168, 160), (28, 140, 146), (66, 196, 180), (22, 118, 126), (90, 208, 186), (34, 156, 140), (24, 96, 110)], float)[k]
        sh = sh - ((yy % 3 == 2) | ((xx + r % 2) % 3 == 2)) * 0.28
    elif mat in ('l_jade', 'l_obsi'):
        fac = ((xx + yy) // 3 + c.seed) % 3
        sh = sh + (fac - 1) * 0.13 + ((xx - yy + c.seed) % 9 == 0) * (0.5 if mat == 'l_jade' else 1.5) - (e == 0) * 0.12
    elif mat == 'l_tissu':
        sh = sh - ((xx + yy) % 2) * 0.07
        if side:
            haut = 10
            for y0, coul in ((h - haut, (232, 184, 84)), (h - 2 * haut - 3, (44, 160, 150))):
                if y0 < 1 or w < 9:
                    continue
                m = np.zeros((h, w), bool)
                m[y0 + 2:y0 + 8] = FRISE[:, (np.arange(w) - w // 2) % 8]
                mix(m, coul)
                mix((yy == y0) | (yy == y0 + 9), coul)
            if h > 14:
                alpha = np.where((yy >= h - 2) & (xx % 3 == 2), 0, alpha)          # franges
            if w > 8:
                mix((xx == 0) | (xx == w - 1), (232, 184, 84))
    elif mat == 'l_jaguar':
        mix(np.clip(gy - 0.6, 0, 1) if side else np.zeros((h, w)), (244, 224, 184), 1)
        for _ in range(max(1, w * h // 34)):
            cx, cy = rng.randint(0, w), rng.randint(0, h)
            d = np.hypot(xx - cx, (yy - cy) * 1.2)
            mix((d < 2.4) & (d > 1.2) & (rng.rand(h, w) > 0.25), (48, 28, 24))
            mix(d <= 1.0, (166, 92, 40))
    elif mat == 'l_disque':
        if min(w, h) > 8:
            x, y = xx + 0.5 - w / 2, yy + 0.5 - h / 2
            r = np.hypot(x, y) / (min(w, h) / 2)
            a = np.arctan2(y, x)
            sh = sh + 0.1 - (np.abs(r - 0.92) < 0.04) * 0.4 - (np.abs(r - 0.68) < 0.035) * 0.4 - (np.abs(r - 0.4) < 0.04) * 0.45
            mix((r > 0.72) & (r < 0.88) & (np.cos(a * 16) > 0.1), (38, 168, 160))
            mix((r > 0.44) & (r < 0.64) & (np.cos(a * 8) > 0.55), (150, 40, 34))
            # visage du soleil : yeux, bouche
            mix((np.abs(np.abs(x) - w * 0.075) < w * 0.035) & (np.abs(y + h * 0.05) < h * 0.028), (40, 20, 20))
            mix((np.abs(x) < w * 0.09) & (np.abs(y - h * 0.09) < h * 0.03), (150, 40, 34))
    elif mat == 'l_bouclier':
        x, y = xx + 0.5 - w / 2, yy + 0.5 - h / 2
        x, y = c.origin[0] + c.size[0] / 2 - c.pivot[0] + x / 5, c.origin[1] + c.size[1] / 2 - c.pivot[1] - y / 5
        r = np.hypot(x, y)
        mix(r > 3.9, (232, 180, 72))
        mix((np.abs(x) + np.abs(y) < 3.6), (38, 168, 160))
        mix((np.abs(x) + np.abs(y) < 2.5), (240, 224, 180))
        mix((np.abs(x) < 0.55) | (np.abs(y) < 0.55), (110, 22, 32), (r < 2.2) * 1.0)
        mix((r > 4.3) & (np.cos(np.arctan2(y, x) * 14) > 0.4), (150, 40, 34))
    elif mat in ('l_griffe', 'l_dent', 'l_corne', 'l_os'):
        sh = sh + 0.1 - (yy % 3 == 0) * (0.14 if mat == 'l_corne' else 0.05)
    elif mat == 'l_bois':
        sh = sh - (np.sin((xx if side else yy) * 1.9 + n * 5) > 0.6) * 0.16
    elif mat == 'l_corde':
        sh = sh - ((xx + yy) % 3 == 0) * 0.25
    elif mat == 'l_pierre':
        sh = sh - (e == 0) * 0.2
        mix(noise2(w, h, c.seed * 3, 4) > (0.45 if f == 'up' else 0.68), P['l_mousse'], 0.8)
        if side and w >= 10 and h >= 8:
            m = np.zeros((h, w), bool)
            m[1:7] = FRISE[:, np.arange(w) % 8]
            sh = sh - (m & (e > 0)) * 0.3
    elif mat == 'l_mousse':
        sh = sh + (rng.rand(h, w) - 0.5) * 0.3
        if side and h > 3:
            alpha = np.where((h - 1 - yy) < rng.randint(0, max(2, h // 2), w)[None, :], 0, 255)
    elif mat == 'l_gueule':
        sh = sh - (yy % 4 == 0) * 0.15
    elif mat == 'l_oeil':
        lum[:] = True
        sh = np.ones((h, w))
        if side and w >= 3:
            pup = np.abs(xx - (w - 1) / 2) < max(0.6, w * 0.11)
            mix(pup, (20, 8, 10))
    elif mat in ('l_lueur', 'l_poche'):
        lum = e >= (1 if min(w, h) > 4 else 0)
        sh = 1 + (n - 0.5) * 0.4
    col = np.clip(col * sh[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if mat in LUMINEUX or lum.any():
        k = 0.7 if mat not in LUMINEUX or mat == 'l_poche' else 0.8
        glow[v:v + h, u:u + w, :3] = np.where(lum[..., None], col * k, 0)
        glow[v:v + h, u:u + w, 3] = np.where(lum, 255, 0)


texture.paint_face = paint_face
