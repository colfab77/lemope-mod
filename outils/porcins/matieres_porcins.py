"""Matieres du clan porcin (peuple du grand froid) et de ses betes.

On garde celles des felins (metaux, mailles, tissus, fourrure de manteau, criniere, gemmes) et des fennecs
(fourrure, cuir, os, bois, cordes), et on ajoute :
- p_snout : le groin (disque rose-gris, deux narines) ;
- p_tusk : l'ivoire des defenses (jauni a la base, stries, pointe claire) ;
- p_hoof : la corne des sabots (stries verticales) ;
- p_wool : la longue laine qui pend (mammouth, manteaux), decoupee en meches au bas ;
- p_bristle : la brosse de soies raides de l'echine (sangliers, porcins) ;
- p_skin : peau nue ridee (trompe, oreilles du mastodonte) ;
- p_hide : peau tendue et cousue (traineau, boucliers, tentes) ;
- p_flesh : chair a vif, marbree de gras et ficelee (le traineau de guerre) ;
- p_frost : givre et glacons (gris-bleu translucide) ;
- p_paint : peinture de guerre (ocre rouge), p_ember : braises.
"""
import math
import numpy as np
import outils_porcins  # noqa: F401
import texture
import matieres
import matieres_felins as MF
from texture import noise2

SIDE = ('north', 'south', 'east', 'west')
_avant = texture.paint_face

# ------------------------------------------------------------------ pelages des porcins et des sangliers
#   fourrure, dos, ventre, oreille (interieur), bout, soies (criniere), groin, defense
PELAGES = {
    'brun': ((112, 80, 58), (70, 50, 36), (150, 120, 92), (176, 120, 108), (40, 30, 24), (46, 34, 26), (168, 120, 112), (226, 212, 176)),
    'gris': ((124, 120, 114), (80, 76, 74), (172, 166, 158), (180, 140, 138), (44, 42, 42), (58, 56, 56), (150, 128, 128), (236, 228, 210)),
    'roux': ((160, 94, 52), (106, 58, 32), (204, 156, 112), (200, 130, 110), (60, 32, 20), (96, 46, 24), (190, 130, 112), (230, 214, 170)),
    'suie': ((56, 50, 50), (32, 28, 30), (100, 90, 86), (150, 100, 100), (20, 18, 20), (22, 20, 22), (120, 96, 98), (214, 198, 160)),
}
PORCINS = ['brun', 'gris', 'roux', 'suie']

# pelages du mastodonte : laine, dessous, peau, oreille, bout, laine longue, peau de trompe, defense
MASTODONTES = {
    'brun': ((104, 70, 46), (66, 44, 30), (82, 70, 64), (120, 96, 88), (40, 28, 20), (86, 56, 36), (96, 84, 78), (232, 220, 186)),
    'roux': ((150, 82, 40), (98, 50, 24), (100, 80, 70), (140, 100, 90), (60, 30, 16), (124, 64, 30), (108, 90, 80), (236, 222, 184)),
    'gris': ((112, 108, 104), (74, 70, 68), (96, 94, 96), (130, 120, 120), (40, 38, 38), (96, 92, 90), (104, 102, 104), (240, 234, 216)),
    'neige': ((214, 210, 200), (170, 166, 160), (120, 116, 118), (170, 150, 150), (100, 96, 92), (200, 196, 188), (130, 126, 128), (210, 196, 160)),
}
LAINES = ['brun', 'roux', 'gris', 'neige']

# equipement du clan : fer brut, fer rouille, bronze sale, laine teinte, feutre, gemme de givre, fourrure d'ours
CLAN = {'c_metal': (86, 84, 88), 'c_metal2': (58, 52, 50), 'c_trim': (150, 112, 70), 'c_cloth': (124, 44, 32), 'c_cloth2': (62, 70, 82),
        'c_gem': (120, 220, 255), 'c_fur_cape': (222, 216, 202), 'c_chain': (90, 88, 92)}

NOUVEAU = {
    'p_snout': (168, 120, 112), 'p_tusk': (226, 212, 176), 'p_hoof': (46, 40, 38), 'p_wool': (104, 70, 46), 'p_bristle': (46, 34, 26),
    'p_skin': (90, 78, 72), 'p_hide': (170, 140, 104), 'p_flesh': (150, 46, 44), 'p_frost': (200, 222, 236), 'p_paint': (170, 50, 30),
    'p_ember': (255, 130, 40), 'p_eye': (255, 120, 40),
}
texture.PAL.update(NOUVEAU)
texture.GLOW.update({'p_ember', 'p_eye'})
ETAT = {'peuple': 'porcin', 'pelage': 'brun', 'skin': None}

# teintes du traineau : peaux, chair, bannieres
TRAINEAUX = {
    'sang': {'p_hide': (170, 136, 100), 'p_flesh': (150, 46, 44), 'c_cloth': (124, 36, 30), 'p_paint': (170, 40, 30)},
    'suie': {'p_hide': (92, 78, 66), 'p_flesh': (110, 40, 44), 'c_cloth': (40, 36, 38), 'p_paint': (210, 200, 180)},
    'os': {'p_hide': (210, 196, 168), 'p_flesh': (160, 70, 60), 'c_cloth': (200, 190, 168), 'p_paint': (60, 30, 30)},
    'givre': {'p_hide': (150, 156, 160), 'p_flesh': (120, 60, 70), 'c_cloth': (52, 72, 104), 'p_paint': (200, 230, 250)},
}
SKINS_TRAINEAU = ['sang', 'suie', 'os', 'givre']


def _clan():
    P = texture.PAL
    for k, v in CLAN.items():
        P[k] = v
    P['c_tabard'] = P['c_cape'] = P['c_robe'] = P['c_lace'] = P['c_cloth']
    P['f_cloth'] = P['f_cloth_torn'] = P['c_cloth2']
    P['f_cloth_dark'] = tuple(int(x * 0.66) for x in P['c_cloth2'])
    P['f_wrap'] = (150, 132, 110)
    P['c_feather'] = (40, 36, 38)
    MF.ETAT['cour'] = 'onyx'          # metaux forges a la maniere sombre (rouille, rivets)
    MF.ETAT['pelage'] = 'jais'
    MF.MOTIF['type'] = None
    matieres.ETAT['pelage'] = 'sable'


def variante(pelage):
    """Pelage d'un porcin ou d'un sanglier."""
    fur, dos, ventre, oreille, bout, soies, groin, defense = PELAGES[pelage]
    _clan()
    P = texture.PAL
    P['f_fur'], P['f_fur_dark'], P['f_fur_light'] = fur, dos, ventre
    P['f_ear_in'], P['f_tip'] = oreille, bout
    P['f_mark'] = tuple(int(x * 0.5) for x in dos)
    P['c_mane'] = P['c_mane_tuft'] = P['p_bristle'] = soies
    P['c_ear'] = fur
    P['p_snout'] = groin
    P['p_tusk'] = defense
    P['p_wool'] = dos
    P['p_skin'] = tuple(int(x * 0.8) for x in groin)
    P['f_eye'] = P['p_eye'] = (255, 120, 40)
    P['f_nose'] = (60, 40, 40)
    ETAT['peuple'], ETAT['pelage'] = 'porcin', pelage


def laine(pelage):
    """Pelage du mastodonte."""
    fur, dos, peau, oreille, bout, longue, trompe, defense = MASTODONTES[pelage]
    _clan()
    P = texture.PAL
    P['f_fur'], P['f_fur_dark'], P['f_fur_light'] = fur, dos, tuple(min(255, int(x * 1.2)) for x in fur)
    P['f_ear_in'], P['f_tip'] = oreille, bout
    P['p_wool'] = longue
    P['p_bristle'] = P['c_mane'] = P['c_mane_tuft'] = longue
    P['p_skin'] = trompe
    P['p_snout'] = trompe
    P['p_tusk'] = defense
    P['f_eye'] = P['p_eye'] = (255, 140, 60)
    ETAT['peuple'], ETAT['pelage'] = 'mastodonte', pelage


def traineau(skin, pelage='brun'):
    variante(pelage)
    P = texture.PAL
    for k, v in TRAINEAUX[skin].items():
        P[k] = v
    P['c_tabard'] = P['c_cape'] = P['c_cloth']
    ETAT['skin'] = skin


# ------------------------------------------------------------------ peinture
def _bord(w, h):
    yy, xx = np.mgrid[0:h, 0:w]
    return np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))


METAUX = ('c_metal', 'c_metal2')


def paint_face(img, glow, c, f, u, v, w, h):
    mat = c.mat
    if mat in METAUX:
        return _fer(img, c, f, u, v, w, h)
    if mat in PEAUX:
        return _peau(img, c, f, u, v, w, h)
    if mat not in NOUVEAU:
        return _avant(img, glow, c, f, u, v, w, h)
    P = texture.PAL
    rng = np.random.RandomState((c.seed * 7 + sum(ord(x) for x in f) * 13) % 2**31)
    base = np.array(P[mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    gy = yy / max(1, h - 1)
    n1 = noise2(w, h, c.seed * 13 + 1, 5)
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    shade = 1.0 + (n1 - 0.5) * 0.1
    side = f in SIDE
    lum = False
    e = _bord(w, h)

    if mat == 'p_snout':
        # disque du groin : bord plus sombre, deux narines sur la face avant
        shade = shade + (0.08 - gy * 0.12 if side else 0)
        if f == 'north' and w >= 4 and h >= 3:
            cx, cy = (w - 1) / 2, (h - 1) / 2
            for s in (-1, 1):
                nx = cx + s * w * 0.2
                nar = ((xx - nx) / max(0.8, w * 0.1)) ** 2 + ((yy - cy) / max(0.8, h * 0.22)) ** 2 < 1
                col = np.where(nar[..., None], np.array([50, 30, 32.0]), col)
            col = np.where((e == 0)[..., None], col * 0.82, col)
    elif mat == 'p_tusk':
        # ivoire : jauni a la base, stries de croissance, pointe plus claire
        long_ = c.size[2] >= max(c.size[0], c.size[1])
        t = (xx / max(1, w - 1)) if (long_ and f in ('east', 'west', 'up', 'down')) else gy
        col = col * (0.86 + 0.2 * t[..., None]) + np.array([-6, -4, 6.0]) * t[..., None]
        stries = (np.sin((xx if long_ else yy) * 1.7 + n1 * 3) > 0.85)
        col = np.where(stries[..., None], col * 0.88, col)
        shade = shade + (0.08 if f == 'up' else 0)
    elif mat == 'p_hoof':
        stries = (xx % 2 == 0) if side else np.zeros((h, w), bool)
        col = np.where(stries[..., None], col * 1.18, col)
        shade = shade + (0.12 - gy * 0.2 if side else 0.05)
    elif mat in ('p_wool', 'p_bristle'):
        me = matieres._meches(w, h, rng, vertical=True, dens=0.6 if mat == 'p_wool' else 0.8)
        shade = shade + me * (0.14 if mat == 'p_wool' else 0.2) + (0.12 - gy * 0.22 if side else 0.08)
        if side and h >= 3:
            if mat == 'p_wool':
                fl = matieres._flammes(w, h, c.seed, max(3, w // 2), haut=0.45, larg=0.22)
                alpha = np.where((gy > 0.62) & (fl < 0.18), 0, 255)
            else:
                # soies raides : des pointes qui montent du bas de la brosse
                fl = matieres._flammes(w, h, c.seed, max(3, w // 2 + 1), haut=1.0, larg=0.26)
                alpha = np.where((fl > 0.12) | (gy > 0.6), 255, 0)
        racine = np.clip(gy * 1.3, 0, 1) if side else np.zeros((h, w))
        col = col * (1.06 - 0.16 * racine[..., None])
    elif mat == 'p_skin':
        # peau nue : rides horizontales, quelques poils
        rides = np.sin(yy * 1.6 + n1 * 5) > 0.7
        col = np.where(rides[..., None], col * 0.82, col)
        shade = shade + (0.06 - gy * 0.1 if side else 0)
    elif mat == 'p_hide':
        # peau tendue : taches, coutures en croix sur le pourtour, trous de lacage
        taches = noise2(w, h, c.seed * 5 + 3, 3) > 0.7
        col = np.where(taches[..., None], col * 0.86, col)
        if min(w, h) >= 4:
            couture = (e == 1) & ((xx + yy) % 3 == 0)
            col = np.where(couture[..., None], np.array([70, 50, 36.0]), col)
        dessin = ETAT.get('skin')
        if dessin and f in ('east', 'west', 'north', 'south') and w >= 10 and h >= 8:
            # signe du clan : une hure aux deux defenses, peinte
            cx, cy = (w - 1) / 2, h * 0.45
            dx, dy = (xx - cx) / (w * 0.2), (yy - cy) / (h * 0.24)
            tete = (dx ** 2 + dy ** 2) < 1
            defen = ((np.abs(np.abs(dx) - 1.05) < 0.22) & (dy > -1.2) & (dy < 0.2))
            m = (tete & ((dx ** 2 + dy ** 2) > 0.55)) | defen
            col = np.where(m[..., None], np.array(P['p_paint'], float), col)
        shade = shade + (0.06 - gy * 0.1 if side else 0)
    elif mat == 'p_flesh':
        # chair a vif : marbrure de gras, ficelles qui serrent
        gras = noise2(w, h, c.seed * 3 + 1, 2.2)
        col = np.where((gras > 0.66)[..., None], np.array([226, 200, 180.0]), col)
        col = np.where(((gras > 0.6) & (gras <= 0.66))[..., None], col * 1.2, col)
        if h >= 4:
            ficelle = (yy % 5 == 2)
            col = np.where(ficelle[..., None], np.array([200, 180, 140.0]), col)
        shade = shade + (n1 - 0.5) * 0.2
    elif mat == 'p_frost':
        cris = noise2(w, h, c.seed * 9 + 4, 1.4) > 0.65
        col = np.where(cris[..., None], np.array([250, 252, 255.0]), col)
        shade = shade + (0.1 - gy * 0.2 if side else 0.1)
        if side and h >= 3:
            dents = noise2(w, 1, c.seed + 9, 1.0)[0] * 0.6
            alpha = np.where((h - 1 - yy) < dents[None, :] * h, 0, 255)
    elif mat == 'p_paint':
        shade = shade + (n1 - 0.5) * 0.2
    elif mat in ('p_ember', 'p_eye'):
        lum = True
        coeur = noise2(w, h, c.seed * 3 + 7, 2)
        col = col * (0.75 + 0.45 * coeur[..., None])

    col = np.clip(col * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if lum:
        glow[v:v + h, u:u + w, :3] = col
        glow[v:v + h, u:u + w, 3] = 255


def _fer(img, c, f, u, v, w, h):
    """Fer battu du clan : sombre, bords polis par l'usage, quelques rivets, coups de marteau ; peu de rouille."""
    P = texture.PAL
    base = np.array(P[c.mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    gy = yy / max(1, h - 1)
    side = f in SIDE
    e = _bord(w, h)
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    coups = noise2(w, h, c.seed * 11 + 3, 2.0)
    shade = 1.0 + (coups - 0.5) * 0.14
    if side:
        shade = shade + (0.16 - gy * 0.26)
    else:
        shade = shade + (0.14 if f == 'up' else -0.14)
    col = col * shade[..., None]
    if min(w, h) >= 3:
        col = np.where((e == 0)[..., None], col * 1.22 + 8, col)        # arete polie
    if min(w, h) >= 7:
        riv = (e == 1) & (((xx == 1) | (xx == w - 2)) & ((yy == 1) | (yy == h - 2) | (yy == h // 2)))
        col = np.where(riv[..., None], np.array([170, 160, 150.0]), col)
    rouille = noise2(w, h, c.seed * 9 + 2, 3.0) > 0.86
    col = np.where(rouille[..., None], col * 0.75 + np.array([70, 34, 18.0]) * 0.25, col)
    img[v:v + h, u:u + w, :3] = np.clip(col, 0, 255)
    img[v:v + h, u:u + w, 3] = 255


# ====================================================================== v2 : les Hures (porcins monstrueux)
#   peau, peau sombre (dos), ventre, oreille, bout, soies, groin, defense, peinture de guerre
HURES = {
    'rose': ((178, 128, 114), (132, 90, 82), (198, 156, 138), (204, 132, 124), (60, 40, 40), (44, 32, 30), (196, 122, 116), (232, 220, 188), (36, 34, 38)),
    'cendre': ((118, 118, 104), (80, 80, 72), (148, 146, 130), (170, 118, 112), (36, 34, 32), (30, 28, 26), (150, 118, 112), (226, 214, 178), (168, 38, 28)),
    'brun': ((128, 88, 64), (86, 58, 42), (158, 118, 90), (178, 112, 100), (40, 28, 22), (32, 24, 20), (164, 104, 96), (230, 214, 170), (220, 212, 192)),
    'noir': ((74, 66, 66), (46, 40, 42), (104, 94, 90), (146, 98, 98), (22, 20, 20), (16, 14, 16), (124, 92, 94), (216, 200, 160), (184, 48, 30)),
}
LES_HURES = ['rose', 'cendre', 'brun', 'noir']
PEAUX = ('h_skin', 'h_dark', 'h_belly')
texture.PAL.update({'h_skin': (178, 128, 114), 'h_dark': (132, 90, 82), 'h_belly': (198, 156, 138), 'h_paint': (168, 38, 28)})


def hure(pelage):
    """Pelage d'une Hure (v2) ou d'un verrat monstre : peau nue, soies noires, yeux rouges."""
    peau, dos, ventre, oreille, bout, soies, groin, defense, peinture = HURES[pelage]
    _clan()
    P = texture.PAL
    P['h_skin'], P['h_dark'], P['h_belly'], P['h_paint'] = peau, dos, ventre, peinture
    P['f_fur'] = tuple(int(a * 0.6 + b * 0.4) for a, b in zip(soies, dos))
    P['f_fur_dark'] = soies
    P['f_fur_light'] = tuple(int(a * 0.5 + b * 0.5) for a, b in zip(soies, ventre))
    P['f_ear_in'], P['f_tip'] = oreille, bout
    P['c_mane'] = P['c_mane_tuft'] = P['p_bristle'] = soies
    P['p_snout'] = groin
    P['p_tusk'] = defense
    P['p_wool'] = (70, 54, 44)
    P['p_paint'] = peinture
    P['p_skin'] = tuple(int(x * 0.85) for x in dos)
    P['f_eye'] = P['p_eye'] = (255, 46, 24)
    P['f_nose'] = (50, 30, 30)
    # equipement plus brut que la v1 : fer noirci et rouille, chiffons rouge sang
    P['c_metal'], P['c_metal2'] = (72, 70, 72), (54, 50, 52)
    P['c_cloth'] = P['c_tabard'] = P['c_cape'] = (110, 28, 22)
    P['c_cloth2'] = (52, 46, 40)
    P['c_fur_cape'] = (58, 46, 38)
    ETAT['peuple'], ETAT['pelage'] = 'hure', pelage


def laine_guerre(pelage):
    """Mammouth de guerre (v2) : la laine du mastodonte, des yeux rouges."""
    laine(pelage)
    texture.PAL['f_eye'] = texture.PAL['p_eye'] = (255, 46, 24)


def _peau(img, c, f, u, v, w, h):
    """Peau nue et epaisse : marbrures, cicatrices claires, quelques poils raides, peinture de guerre en griffes."""
    P = texture.PAL
    rng = np.random.RandomState((c.seed * 11 + sum(ord(x) for x in f) * 7) % 2**31)
    base = np.array(P[c.mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    gy = yy / max(1, h - 1)
    side = f in SIDE
    n1 = noise2(w, h, c.seed * 17 + 2, 4)
    n2 = noise2(w, h, c.seed * 5 + 11, 1.6)
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    shade = 1.0 + (n1 - 0.5) * 0.12
    shade = shade + (0.08 - gy * 0.18 if side else (0.1 if f == 'up' else -0.16))
    col = np.where((n2 > 0.7)[..., None], col * 0.9, col)                         # marbrures
    col = col * shade[..., None]
    if min(w, h) >= 6 and c.mat != 'h_belly':
        for _ in range(rng.randint(0, 3)):
            x0, y0 = rng.randint(0, w), rng.randint(0, h)
            ang = rng.uniform(0, math.pi)
            L = rng.randint(3, max(4, min(w, h)))
            for t in range(L):
                x = int(round(x0 + math.cos(ang) * t)); y = int(round(y0 + math.sin(ang) * t))
                if 0 <= x < w and 0 <= y < h:
                    col[y, x] = np.clip(base * 1.25 + 24, 0, 255)
                    if y + 1 < h:
                        col[y + 1, x] = col[y + 1, x] * 0.8
    if c.mat == 'h_skin' and f in ('north', 'south') and w >= 7 and h >= 6 and rng.rand() < 0.5:
        # trois griffes de peinture de guerre
        x0 = rng.randint(1, max(2, w - 5))
        for i in range(3):
            xs = x0 + i * 2 + (gy * 1.5).astype(int)
            m = (xx == xs) & (gy > 0.15) & (gy < 0.85)
            col = np.where(m[..., None], np.array(P['h_paint'], float), col)
    poils = rng.rand(h, w) > 0.993
    col = np.where(poils[..., None], np.array(P['p_bristle'], float), col)
    img[v:v + h, u:u + w, :3] = np.clip(col, 0, 255)
    img[v:v + h, u:u + w, 3] = 255


texture.paint_face = paint_face
