"""Matieres des peuples felins (Cour d'Onyx et Cour d'Albatre).

On garde les matieres des fennecs (fourrure f_fur..., cuir, os, laiton) et on ajoute :
- les motifs d'espece (rayures, rosettes, taches, larmes) poses par-dessus la fourrure, calcules a partir
  de la position du texel dans le modele : ils se suivent d'un cube a l'autre au lieu d'etre coupes net ;
- les metaux (plaques noircies d'Onyx, argent poli d'Albatre), les galons (bronze, or pale),
  les tissus brodes, la cotte de mailles, la fourrure de manteau, la criniere, les oreilles rondes,
  les gemmes lumineuses (braise, givre).
"""
import math
import numpy as np
import chemins  # noqa: F401
import texture
import matieres  # noqa: F401  (installe le peintre des fennecs)
from texture import noise2

_fennec_paint = texture.paint_face

SIDE = ('north', 'south', 'east', 'west')

# ------------------------------------------------------------------ pelages (fourrure, dos, ventre, oreille, bout, motif, criniere, yeux)
PELAGES = {
    # Cour d'Onyx : felins melaniques ; le motif reste visible en reflet (« rosettes fantomes »)
    'jais': ((40, 38, 44), (24, 22, 28), (70, 64, 70), (60, 44, 48), (16, 14, 18), (18, 16, 20), (22, 20, 24), (255, 150, 40)),
    'fume': ((66, 60, 62), (40, 36, 40), (104, 94, 92), (90, 62, 62), (22, 20, 22), (24, 22, 26), (34, 30, 34), (255, 120, 40)),
    'charbon': ((52, 54, 62), (30, 32, 40), (92, 94, 104), (72, 58, 70), (18, 18, 24), (20, 22, 28), (30, 30, 38), (230, 70, 50)),
    'mordore': ((58, 44, 40), (34, 24, 24), (110, 80, 62), (110, 60, 50), (20, 14, 14), (22, 16, 16), (70, 34, 24), (255, 190, 60)),
    # Cour d'Albatre : felins leucistes, motif gris-brun pale
    'neige': ((236, 234, 230), (208, 206, 204), (252, 252, 250), (226, 170, 170), (40, 40, 46), (92, 88, 96), (226, 214, 188), (120, 200, 255)),
    'ivoire': ((232, 222, 200), (204, 190, 164), (250, 244, 230), (230, 168, 156), (54, 46, 40), (120, 100, 80), (222, 200, 160), (150, 230, 220)),
    'perle': ((214, 218, 226), (180, 186, 198), (240, 242, 248), (212, 170, 180), (40, 44, 56), (84, 90, 108), (206, 208, 220), (170, 160, 255)),
    'givre': ((222, 228, 232), (176, 190, 200), (246, 250, 252), (200, 180, 196), (30, 40, 52), (60, 80, 100), (210, 224, 232), (110, 240, 255)),
}
ONYX = ['jais', 'fume', 'charbon', 'mordore']
ALBATRE = ['neige', 'ivoire', 'perle', 'givre']

COURS = {
    # tissu, tissu sombre, galon, metal, metal sombre, gemme (lueur)
    'onyx': {'c_cloth': (112, 22, 26), 'c_cloth2': (44, 30, 30), 'c_trim': (168, 110, 58), 'c_metal': (54, 52, 58), 'c_metal2': (30, 28, 34),
             'c_gem': (255, 110, 30), 'c_fur_cape': (58, 44, 36), 'c_chain': (70, 68, 74)},
    'albatre': {'c_cloth': (236, 232, 222), 'c_cloth2': (38, 56, 96), 'c_trim': (222, 190, 112), 'c_metal': (196, 204, 214), 'c_metal2': (140, 150, 166),
                'c_gem': (110, 220, 255), 'c_fur_cape': (232, 228, 220), 'c_chain': (170, 178, 190)},
}

MOTIF = {'type': None}   # 'rayures', 'rosettes', 'taches', 'lynx', None ; reglage courant

NOUVEAU = {
    'c_cloth': (112, 22, 26), 'c_cloth2': (44, 30, 30), 'c_tabard': (112, 22, 26), 'c_cape': (112, 22, 26), 'c_robe': (236, 232, 222),
    'c_trim': (168, 110, 58), 'c_metal': (54, 52, 58), 'c_metal2': (30, 28, 34), 'c_chain': (70, 68, 74),
    'c_gem': (255, 110, 30), 'c_fur_cape': (58, 44, 36), 'c_mane': (22, 20, 24), 'c_mane_tuft': (22, 20, 24),
    'c_ear': (40, 38, 44), 'c_hermine': (200, 196, 190), 'c_whisker': (230, 226, 220), 'c_lace': (236, 232, 222), 'c_feather': (24, 22, 28),
}
texture.PAL.update(NOUVEAU)
texture.GLOW.update({'c_gem'})
ETAT = {'cour': 'onyx', 'pelage': 'jais'}


def variante(cour, pelage):
    fur, dos, ventre, oreille, bout, motif, criniere, yeux = PELAGES[pelage]
    P = texture.PAL
    P['f_fur'], P['f_fur_dark'], P['f_fur_light'] = fur, dos, ventre
    P['f_ear_in'], P['f_tip'] = oreille, bout
    P['f_mark'] = motif
    P['c_mane'] = P['c_mane_tuft'] = criniere
    if ETAT.get('vieux'):
        # vieux roi : criniere grisonnante
        P['c_mane'] = tuple(int(c * 0.45 + 120 * 0.55) for c in criniere)
        P['c_mane_tuft'] = tuple(int(c * 0.6 + 110 * 0.4) for c in criniere)
    P['c_ear'] = fur
    P['f_eye'] = (255, 150, 40) if cour == 'onyx' else (130, 215, 255)  # un seul calque lumineux par modele
    P['f_nose'] = (40, 30, 34) if cour == 'onyx' else (170, 112, 118)
    P['c_whisker'] = (150, 140, 134) if cour == 'onyx' else (250, 250, 250)
    for k, v in COURS[cour].items():
        P[k] = v
    P['c_tabard'] = P['c_cape'] = P['c_cloth']
    P['c_robe'] = P['c_lace'] = COURS[cour]['c_cloth']
    P['c_feather'] = (24, 22, 28) if cour == 'onyx' else (240, 240, 244)
    # tissus des fennecs reutilises (bandes, voiles) : couleurs de la cour
    P['f_cloth'] = P['f_cloth_torn'] = COURS[cour]['c_cloth2']
    P['f_cloth_dark'] = tuple(int(x * 0.66) for x in COURS[cour]['c_cloth2'])
    P['f_wrap'] = (70, 56, 50) if cour == 'onyx' else (220, 214, 200)
    ETAT['cour'], ETAT['pelage'] = cour, pelage
    matieres.ETAT['pelage'] = 'sable'


# ------------------------------------------------------------------ position des texels dans le modele (pour les motifs)
def _positions(c, f, w, h):
    """Coordonnees (X, Y, Z) approximatives de chaque texel de la face (repos, sans la rotation du cube)."""
    ox, oy, oz = c.origin
    sx, sy, sz = c.size
    yy, xx = np.mgrid[0:h, 0:w]
    u = (xx + 0.5) / w
    v = (yy + 0.5) / h
    if f in ('north', 'south'):
        X = ox + (u if f == 'south' else 1 - u) * sx
        Y = oy + sy - v * sy
        Z = np.full((h, w), oz if f == 'north' else oz + sz)
        A = X
    elif f in ('east', 'west'):
        Z = oz + u * sz
        Y = oy + sy - v * sy
        X = np.full((h, w), ox if f == 'west' else ox + sx)
        A = Z
    else:
        X = ox + u * sx
        Z = oz + v * sz
        Y = np.full((h, w), oy + sy if f == 'up' else oy)
        A = X + Z * 0.7
    # la rotation du cube compte un peu (membres inclines) : on decale par le pivot
    if c.rotation and any(c.rotation):
        a = math.radians(c.rotation[0])
        Y = Y + (Z - (c.pivot[2] if c.pivot else 0)) * math.sin(a) * 0.5
    return X, Y, Z, A


def _hash(i, j, s):
    x = np.sin(i * 127.1 + j * 311.7 + s * 74.7) * 43758.5453
    return x - np.floor(x)


def motif(c, f, w, h):
    """Masque 0..1 du motif d'espece sur cette face."""
    t = MOTIF['type']
    if t is None:
        return None
    X, Y, Z, A = _positions(c, f, w, h)
    if t == 'rayures':
        # bandes perpendiculaires au membre (axe le plus long du cube), legerement ondulees, effilees vers le ventre
        ax = int(np.argmax(c.size))
        L, U, V = (Y, X, Z) if ax == 1 else ((Z, X, Y) if ax == 2 else (X, Z, Y))
        wob = np.sin(U * 0.55 + 1.3) * 0.5 + np.sin(V * 0.5 + 0.4) * 0.5
        s = np.sin(L * 1.05 + wob * 1.3)
        larg = 0.62 + 0.22 * np.sin(U * 0.7 + V * 0.6 + L * 0.15)
        m = np.clip((s - larg) * 5, 0, 1)
        return m
    pas = {'rosettes': 2.6, 'taches': 1.6, 'lynx': 1.9}[t]
    gi, gj = np.floor(A / pas), np.floor(Y / pas)
    best = np.full(A.shape, 9.0)
    for di in (-1, 0, 1):
        for dj in (-1, 0, 1):
            i, j = gi + di, gj + dj
            cx = (i + 0.2 + 0.6 * _hash(i, j, 1)) * pas
            cy = (j + 0.2 + 0.6 * _hash(i, j, 2)) * pas
            d = np.sqrt((A - cx) ** 2 + (Y - cy) ** 2) / pas
            best = np.minimum(best, d)
    if t == 'rosettes':
        ring = np.clip(1 - np.abs(best - 0.3) / 0.1, 0, 1)
        casse = np.sin(np.arctan2(Y, A + 1e-3) * 7 + A) > -0.4
        return ring * casse + np.clip(1 - best / 0.22, 0, 1) * 0.25
    if t == 'taches':
        return np.clip((0.24 - best) * 9, 0, 1)
    return np.clip((0.16 - best) * 8, 0, 1) * 0.6


# ------------------------------------------------------------------ outils de peinture
def _bord(w, h):
    yy, xx = np.mgrid[0:h, 0:w]
    return np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))


def _flammes(w, h, seed, n, haut=0.9, larg=0.14, bas=True):
    return matieres._flammes(w, h, seed, n, haut=haut, larg=larg)


def _broderie(col, w, h, yy, xx, galon, rang, pas=3):
    """Bande brodee (losanges) en rang depuis le bas."""
    b = (h - 1 - yy >= rang) & (h - 1 - yy < rang + 2)
    los = ((xx + (h - 1 - yy - rang)) % pas == 0)
    col = np.where((b & los)[..., None], galon, col)
    ligne = (h - 1 - yy == rang + 2) | (h - 1 - yy == rang - 1)
    col = np.where(ligne[..., None], galon * 0.85, col)
    return col


def _embleme(col, w, h, yy, xx, cour, galon):
    """Embleme de la cour au milieu d'une grande face de tabard."""
    cx, cy = (w - 1) / 2, h * 0.38
    dx, dy = xx - cx, yy - cy
    if cour == 'onyx':
        # trois griffures obliques (la griffe du Trone d'Onyx)
        m = np.zeros((h, w), bool)
        for k in (-1, 0, 1):
            m |= (np.abs((dx - k * w * 0.16) + dy * 0.45) < max(0.6, w * 0.035)) & (np.abs(dy) < h * 0.2)
        return np.where(m[..., None], galon, col)
    # soleil pale : disque et rayons (l'Aube d'Albatre)
    r = np.sqrt(dx ** 2 + (dy * 1.0) ** 2)
    R = min(w, h) * 0.13
    a = np.arctan2(dy, dx)
    ray = (np.cos(a * 8) > 0.6) & (r < R * 2.0) & (r > R * 1.2)
    m = (r < R) | ray
    return np.where(m[..., None], galon, col)


def paint_face(img, glow, c, f, u, v, w, h):
    mat = c.mat
    if mat in ('f_fur', 'f_fur_dark', 'f_fur_light', 'f_tip'):
        _fennec_paint(img, glow, c, f, u, v, w, h)
        m = motif(c, f, w, h)
        if m is not None and mat != 'f_fur_light':
            P = texture.PAL
            mk = np.array(P['f_mark'], float)
            reg = img[v:v + h, u:u + w, :3].astype(float)
            fort = 0.92 if ETAT['cour'] == 'albatre' else 0.75
            reg = reg * (1 - m[..., None] * fort) + mk * m[..., None] * fort
            if ETAT['cour'] == 'onyx':
                # reflet satine sur le dessus des formes (fourrure noire brillante)
                yy = np.mgrid[0:h, 0:w][0]
                if f in SIDE and h >= 3:
                    reg = reg + (np.clip(0.35 - yy / h, 0, 1) * 30)[..., None] * (1 - m[..., None])
            img[v:v + h, u:u + w, :3] = np.clip(reg, 0, 255)
        elif m is not None and mat == 'f_fur_light' and ETAT['cour'] == 'albatre':
            P = texture.PAL
            mk = np.array(P['f_mark'], float)
            reg = img[v:v + h, u:u + w, :3].astype(float)
            reg = reg * (1 - m[..., None] * 0.35) + mk * m[..., None] * 0.35
            img[v:v + h, u:u + w, :3] = np.clip(reg, 0, 255)
        return
    if mat not in NOUVEAU:
        return _fennec_paint(img, glow, c, f, u, v, w, h)

    P = texture.PAL
    rng = np.random.RandomState((c.seed * 7 + sum(ord(x) for x in f) * 13) % 2**31)
    base = np.array(P[mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    gy = yy / max(1, h - 1)
    n1 = noise2(w, h, c.seed * 13 + 1, 5)
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    shade = 1.0 + (n1 - 0.5) * 0.08
    side = f in SIDE
    lum = False
    e = _bord(w, h)
    galon = np.array(P['c_trim'], float)
    cour = ETAT['cour']

    if mat in ('c_metal', 'c_metal2'):
        if cour == 'onyx':
            # acier noirci a la forge : reflets froids, bords polis bronze, rayures, rivets
            if side:
                shade = shade + (0.22 - gy * 0.34)
            else:
                shade = shade + 0.12 if f == 'up' else shade - 0.12
            raye = (noise2(w, h, c.seed * 3 + 5, 1.2) > 0.86)
            col = np.where(raye[..., None], col * 1.5 + 10, col)
            if min(w, h) >= 4:
                col = np.where((e == 0)[..., None], col * 0.6 + galon * 0.4, col)
            if min(w, h) >= 6:
                riv = (e == 1) & ((xx % 4 == 1) & (yy % max(3, h - 3) == 1))
                col = np.where(riv[..., None], galon * 1.1, col)
            rouille = noise2(w, h, c.seed * 9 + 2, 2.5) > 0.78
            col = np.where(rouille[..., None], col * 0.7 + np.array([60, 24, 14.0]) * 0.3, col)
        else:
            # argent poli : ciel bleute en haut, horizon sombre, ligne de lumiere, filet d'or en bordure
            if side:
                ciel = np.clip(1 - gy * 2.2, 0, 1)
                col = col * (0.78 + 0.34 * ciel[..., None]) + np.array([10, 18, 30.0]) * ciel[..., None]
                horizon = np.abs(gy - 0.5) < 0.07
                col = np.where(horizon[..., None], col * 0.72, col)
            else:
                col = col * (1.12 if f == 'up' else 0.8)
            col = np.where((e == 0)[..., None], galon, col)
            if min(w, h) >= 8:
                fil = (e == 2) & ((xx + yy) % 2 == 0)
                col = np.where(fil[..., None], galon * 0.9, col)
    elif mat == 'c_chain':
        rang_ = (yy % 2 == 0)
        anneau = rang_ & ((xx + yy // 2) % 2 == 0)
        col = np.where(rang_[..., None], col * 0.86, col * 1.06)
        col = np.where(anneau[..., None], col * 1.2, col)
        if side and h >= 3:
            dents = noise2(w, 1, c.seed + 3, 2)[0] * 0.2
            alpha = np.where((h - 1 - yy) < dents[None, :] * h, 0, 255)
    elif mat == 'c_trim':
        shade = shade + (0.15 - gy * 0.3 if side else 0.05)
        grav = ((xx + yy) % 4 == 0) & (e > 0)
        col = np.where(grav[..., None], col * 0.72, col)
        col = np.where((e == 0)[..., None], col * 0.8, col)
    elif mat in ('c_cloth', 'c_cloth2', 'c_tabard', 'c_cape', 'c_robe'):
        plis = np.sin(xx * (0.7 if mat in ('c_cape', 'c_robe') else 1.0) + n1 * 4) * 0.09
        shade = shade + plis
        if side:
            shade = shade - gy * 0.08
        if mat in ('c_tabard', 'c_robe', 'c_cape') and side and h >= 6:
            col = _broderie(col, w, h, yy, xx, galon, 2 if cour == 'albatre' else 1, pas=3 if cour == 'albatre' else 4)
            if cour == 'albatre':
                bordv = (xx == 0) | (xx == w - 1)
                col = np.where(bordv[..., None], galon, col)
        if mat == 'c_tabard' and f in ('north', 'south') and w >= 8 and h >= 10:
            col = _embleme(col, w, h, yy, xx, cour, galon if cour == 'onyx' else np.array(P['c_cloth2'], float))
        if mat == 'c_cape' and side and h >= 4 and cour == 'onyx':
            dents = noise2(w, 1, c.seed + 41, 1.4)[0] * 0.3
            alpha = np.where((h - 1 - yy) < dents[None, :] * h, 0, 255)
            trou = (noise2(w, h, c.seed * 9 + 2, 2.2) > 0.84) & (yy > 2)
            alpha = np.where(trou, 0, alpha)
        if cour == 'albatre' and mat == 'c_robe' and side:
            # fils d'argent discrets
            col = np.where(((yy % 5 == 0) & (xx % 2 == 0))[..., None], col * 0.94, col)
    elif mat == 'c_lace':
        # dentelle / voile ajoure : motif de trous reguliers
        trou = ((xx % 3 == 1) & (yy % 3 == 1))
        alpha = np.where(trou, 0, 255)
        if side and h >= 3:
            dents = (np.sin(xx * 1.6) * 0.5 + 0.5) * 2
            alpha = np.where((h - 1 - yy) < dents, 0, alpha)
        shade = shade + np.sin(xx * 0.8) * 0.06
    elif mat == 'c_fur_cape':
        me = matieres._meches(w, h, rng, vertical=True, dens=0.4)
        shade = shade + me * 0.12 + (0.1 - gy * 0.15 if side else 0)
        if side and h >= 3:
            fl = _flammes(w, h, c.seed, max(3, w // 2), haut=0.3, larg=0.2)
            alpha = np.where((gy > 0.8) & (fl < 0.2), 0, 255)
    elif mat in ('c_mane', 'c_mane_tuft'):
        # criniere : volume plein, grosses meches ; les touffes du bord sont decoupees en larges flammes
        if mat == 'c_mane':
            if side and h >= 3:
                fl = _flammes(w, h, c.seed, max(3, w // 3), haut=0.35, larg=0.3)
                alpha = np.where((gy > 0.75) & (fl < 0.15), 0, 255)
        elif f not in ('north', 'south'):
            alpha = np.zeros((h, w))
        else:
            fl = _flammes(w, h, c.seed, max(3, w // 3), haut=1.0, larg=0.32)
            fl = np.maximum(fl, (yy > h * 0.6).astype(float))
            alpha = np.where(fl > 0.15, 255, 0)
        racine = np.clip(gy * 1.2, 0, 1)
        col = col * (0.85 + 0.35 * racine[..., None])
        if cour == 'onyx' and ETAT['pelage'] == 'mordore':
            col = col + np.clip(0.4 - gy, 0, 1)[..., None] * np.array([60, 20, 0.0])
        me = matieres._meches(w, h, rng, vertical=True, dens=0.5)
        shade = shade + me * 0.14
    elif mat == 'c_ear':
        # oreille ronde de grand felin : decoupe en demi-cercle ; devant clair, dos sombre a ocelle blanc (tigre)
        if f not in ('north', 'south'):
            alpha = np.zeros((h, w))
        else:
            t = (yy + 0.5) / h
            dx = (xx + 0.5 - w / 2) / (w / 2)
            prof = np.sqrt(np.clip(1 - (1 - t) ** 2 * 1.3, 0, 1))
            alpha = np.where(np.abs(dx) <= prof * 1.02, 255, 0)
            if f == 'north':
                inte = np.clip((prof - np.abs(dx) - 0.2) * 3, 0, 1) * np.clip(t * 2, 0, 1)
                col = col * (1 - inte[..., None]) + np.array(P['f_ear_in'], float) * inte[..., None]
                fl = _flammes(w, h, c.seed, 4, haut=0.6, larg=0.18) * inte
                col = col * (1 - fl[..., None] * 0.8) + np.array(P['f_fur_light'], float) * fl[..., None] * 0.8
            else:
                col = np.array(P['f_tip'], float)[None, None] * np.ones((h, w, 1))
                if MOTIF['type'] == 'rayures':
                    oc = ((dx ** 2 + ((t - 0.55) * 2) ** 2) < 0.18)
                    col = np.where(oc[..., None], np.array(P['f_fur_light'], float), col)
    elif mat == 'c_hermine':
        # fourrure de cour : gris pale moucheture de queues noires
        me = matieres._meches(w, h, rng, vertical=True, dens=0.3)
        shade = shade + me * 0.08
        if cour == 'onyx':
            col = col * 0.55
        q = ((xx % 4 == 1) & ((yy + (xx // 4) * 2) % 5 == 2)) | ((xx % 4 == 1) & ((yy + (xx // 4) * 2) % 5 == 3))
        col = np.where(q[..., None], np.array([20, 18, 20.0]), col)
    elif mat == 'c_whisker':
        shade = np.ones((h, w))
    elif mat == 'c_feather':
        ax = (xx == w // 2) if not side else (yy == h // 2)
        col = np.where(ax[..., None], col * 1.6 + 10, col)
        if side and h >= 3:
            dents = noise2(w, 1, c.seed + 3, 1.2)[0] * 0.5
            alpha = np.where((h - 1 - yy) < dents[None, :] * h, 0, 255)
    elif mat == 'c_gem':
        lum = True
        coeur = noise2(w, h, c.seed * 3 + 7, 2)
        col = col * (0.75 + 0.45 * coeur[..., None])
        if w >= 2 and h >= 2:
            col[0, 0] = np.minimum(col[0, 0] * 1.4 + 60, 255)

    col = np.clip(col * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if lum:
        glow[v:v + h, u:u + w, :3] = col
        glow[v:v + h, u:u + w, 3] = 255


texture.paint_face = paint_face
