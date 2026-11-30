"""Peinture du Belbe, de ses cavaliers et du carrosse : 7 pelages + matieres en plus.

On range le modele une fois (texture.pack) puis on le peint une fois par pelage : chaque pelage
change seulement la palette (set_pelage).
"""
import numpy as np
import commun  # noqa: F401
import texture
import peinture  # noqa: F401  (matieres des boss : doit etre importe avant les notres)
from texture import noise2

# (peau, ventre, crete/cornes, marques, yeux)
PELAGES = {
    'bleu': ((96, 122, 196), (176, 190, 232), (238, 104, 44), (60, 78, 150), (255, 220, 90)),
    'vert': ((84, 148, 92), (192, 214, 142), (228, 170, 52), (52, 100, 64), (255, 120, 60)),
    'rouge': ((178, 66, 56), (232, 176, 134), (240, 224, 176), (118, 36, 40), (255, 236, 120)),
    'dore': ((200, 154, 66), (242, 224, 164), (124, 66, 38), (150, 100, 40), (90, 220, 120)),
    'nuit': ((54, 60, 96), (100, 108, 156), (70, 224, 232), (30, 34, 62), (120, 255, 240)),
    'blanc': ((222, 224, 234), (250, 248, 250), (232, 122, 146), (170, 176, 196), (230, 70, 80)),
    'os': ((208, 194, 192), (186, 170, 168), (150, 136, 134), (160, 144, 142), (70, 210, 255)),
}
PELAGES.update({
    'sable': ((208, 176, 118), (244, 230, 186), (178, 84, 52), (146, 108, 66), (60, 200, 190)),
    'terre': ((176, 110, 76), (236, 200, 160), (70, 60, 56), (120, 70, 48), (255, 214, 90)),
    'ombre': ((120, 96, 80), (190, 166, 140), (222, 170, 60), (76, 58, 48), (255, 120, 60)),
    'sel': ((232, 226, 214), (250, 246, 236), (60, 150, 160), (190, 180, 166), (230, 70, 80)),
    'cuivre': ((96, 150, 140), (190, 214, 196), (200, 120, 60), (60, 100, 96), (255, 200, 80)),
    'dune': ((196, 96, 64), (240, 196, 150), (250, 224, 170), (130, 56, 44), (90, 220, 200)),
    'crepuscule': ((150, 112, 150), (214, 190, 214), (236, 170, 80), (100, 70, 100), (255, 230, 120)),
})
PELAGES.update({
    'jade': ((84, 150, 130), (206, 226, 200), (240, 200, 80), (40, 96, 88), (255, 210, 90)),
    'argent': ((150, 170, 190), (226, 236, 244), (60, 140, 190), (90, 110, 140), (255, 120, 60)),
    'ocean': ((52, 110, 170), (170, 206, 230), (240, 170, 70), (30, 64, 120), (255, 230, 120)),
    'corail': ((214, 110, 90), (250, 214, 190), (60, 140, 150), (150, 64, 56), (255, 240, 150)),
    'vase': ((110, 124, 76), (196, 196, 140), (200, 120, 56), (66, 80, 46), (255, 180, 60)),
    'or': ((200, 160, 70), (244, 226, 170), (70, 110, 90), (140, 100, 44), (80, 220, 160)),
    'nacre': ((190, 176, 214), (238, 230, 246), (90, 200, 190), (130, 116, 160), (255, 150, 200)),
    'mirage': ((70, 112, 132), (204, 210, 196), (236, 150, 56), (38, 64, 86), (255, 222, 90)),
})
ORDRE = ['bleu', 'vert', 'rouge', 'dore', 'nuit', 'blanc', 'os']

NOUVEAU = {
    'b_hide': (96, 122, 196), 'b_belly': (176, 190, 232), 'b_crest': (238, 104, 44), 'b_marks': (60, 78, 150),
    'b_eye': (255, 220, 90),
    'b_claw': (40, 34, 40), 'b_tooth': (236, 228, 200),
    'b_leather': (110, 70, 40), 'b_strap': (84, 54, 34), 'b_plank': (150, 108, 64), 'b_plank_dark': (112, 78, 46),
    'b_iron': (150, 150, 160),
    'b_plume': (150, 140, 120), 'b_horn': (226, 214, 186),
    # cavaliers
    't_skin': (84, 134, 66), 't_skin_dark': (58, 100, 50), 't_plast': (196, 176, 124), 't_beak': (128, 88, 40),
    't_gold': (196, 150, 52), 't_gem': (60, 210, 170), 't_cloth': (24, 110, 96), 't_wood': (120, 80, 44), 't_steel': (190, 196, 206),
    't_eye': (250, 250, 240), 't_pupil': (24, 18, 20),
    # chevalier squelette
    'k_bone': (208, 194, 192), 'k_armor': (52, 54, 66), 'k_armor_hi': (88, 92, 108), 'k_gold': (190, 150, 60),
    'k_cloth': (112, 20, 34), 'k_blade': (196, 202, 214), 'k_soul': (70, 210, 255),
    # carrosse
    'c_black': (30, 28, 36), 'c_black2': (44, 40, 52), 'c_gold': (200, 156, 56), 'c_wood': (92, 60, 40), 'c_rim': (112, 76, 44),
    'c_cloth': (96, 18, 34), 'c_soul': (80, 220, 255), 'c_iron': (62, 62, 70), 'c_bone': (208, 194, 192),
}
texture.PAL.update(NOUVEAU)
texture.GLOW.update({'b_eye', 't_gem', 'k_soul', 'c_soul'})

_pelage = ['bleu']
# DOUX[0] = True : peau sans quadrillage noir, ombre continue du dos (sombre) au ventre (clair) -- Wylkroms
DOUX = [False]


def set_pelage(nom):
    _pelage[0] = nom
    p, v, c, mk, y = PELAGES[nom]
    texture.PAL['b_hide'], texture.PAL['b_belly'], texture.PAL['b_crest'] = p, v, c
    texture.PAL['b_marks'], texture.PAL['b_eye'] = mk, y
    texture.PAL['b_plume'] = tuple(int(p[i] * 0.55 + v[i] * 0.45) for i in range(3))
    texture.PAL['b_horn'] = (150, 136, 134) if nom == 'os' else (226, 214, 186)


def _seed(c, f):
    return (c.seed * 7 + sum(ord(x) for x in f) * 13) % 2**31


_orig = texture.paint_face


def _grad(f, xx, yy, w, h):
    return yy / max(1, h - 1) if f in ('north', 'south', 'east', 'west') else xx / max(1, w - 1)


def paint_face(img, glow, c, f, u, v, w, h):
    mat = c.mat
    if mat not in NOUVEAU:
        return _orig(img, glow, c, f, u, v, w, h)
    rng = np.random.RandomState(_seed(c, f))
    base = np.array(texture.PAL[mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    n1 = noise2(w, h, c.seed * 13 + 1, 3)
    n2 = rng.rand(h, w)
    edge = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    shade = 1.0 + (n1 - 0.5) * 0.22 + (n2 - 0.5) * 0.10
    sq = _pelage[0] == 'os'

    if mat in ('b_hide', 'b_marks') and DOUX[0]:
        # peau douce : petites ecailles a peine marquees, ombre continue dos -> ventre, pas de contour noir
        if f in ('north', 'south', 'east', 'west'):
            g = yy / max(1, h - 1)
            shade = 0.86 + 0.24 * g + (n1 - 0.5) * 0.12
        elif f == 'up':
            shade = 0.86 + (n1 - 0.5) * 0.12
        else:
            shade = 1.1 + (n1 - 0.5) * 0.08
        ec = (((xx // 2) + (yy // 2)) % 2 == 0)
        shade = shade + ec * 0.025
        if mat == 'b_hide' and (f in ('east', 'west', 'up')) and h >= 6 and w >= 6:
            bandes = noise2(w, h, c.seed * 7 + 3, 4) > 0.62
            col = np.where(bandes[..., None], col * 0.2 + np.array(texture.PAL['b_marks'], float) * 0.8, col)
        if sq:
            for _ in range(max(1, (w * h) // 60)):
                cx, cy = rng.randint(0, w), rng.randint(0, h)
                for _k in range(rng.randint(2, 6)):
                    if 0 <= cx < w and 0 <= cy < h:
                        col[cy, cx] *= 0.7
                    cx += rng.randint(-1, 2)
                    cy += 1
    elif mat == 'b_belly' and DOUX[0]:
        plaques = (yy % 3 == 2) if f != 'up' else (xx % 3 == 2)
        col = np.where(plaques[..., None], col * 0.93, col)
        shade = 1.02 + (n1 - 0.5) * 0.1
    elif mat == 'b_hide':
        # ecailles en quinconce + bandes sombres sur le dos
        ec = (((xx // 2) + (yy // 2)) % 2 == 0)
        shade = shade + ec * 0.07 - (edge == 0) * 0.10
        if f == 'up' or (f in ('north', 'south', 'east', 'west') and h >= 6):
            bandes = (((xx if f == 'up' else yy + 2) // 3) % 3 == 1)
            if f == 'up' or f in ('east', 'west'):
                col = np.where(bandes[..., None], np.array(texture.PAL['b_marks'], float), col)
        if sq:  # os : fissures et crasse
            for _ in range(max(1, (w * h) // 60)):
                cx, cy = rng.randint(0, w), rng.randint(0, h)
                for _k in range(rng.randint(2, 6)):
                    if 0 <= cx < w and 0 <= cy < h:
                        col[cy, cx] *= 0.6
                    cx += rng.randint(-1, 2)
                    cy += 1
            if f in ('east', 'west') and w >= 8 and h >= 8:  # cotes visibles
                for k in range(2, h - 1, 3):
                    col[k, 1:w - 1] = np.array([120, 106, 104.0])
    elif mat == 'b_belly':
        plaques = (yy % 3 == 2) if f != 'up' else (xx % 3 == 2)
        col = np.where(plaques[..., None], col * 0.82, col)
        if sq:
            col = col * 0.95
    elif mat == 'b_crest':
        g = _grad(f, xx, yy, w, h)
        col = col * (1.18 - 0.4 * g[..., None])
        stries = (xx % 2 == 0) if f in ('north', 'south', 'east', 'west') else (yy % 2 == 0)
        col = col * (1 - stries[..., None] * 0.10)
    elif mat == 'b_plume':
        # plume : rachis sombre au milieu, barbes en biais, pointe de la couleur de la crete
        g = _grad(f, xx, yy, w, h)
        pointe = np.array(texture.PAL['b_crest'], float)
        col = col * (1 - g[..., None] * 0.35) + pointe * (g[..., None] ** 2) * 0.35
        barbes = ((xx + yy) % 3 == 0)
        col = col * (1 - barbes[..., None] * 0.12)
        if min(w, h) >= 3:
            ax = (xx == w // 2) if f in ('up', 'down') else (yy == h // 2)
            col = np.where(ax[..., None], np.array(texture.PAL['b_marks'], float), col)
    elif mat == 'b_horn':
        g = _grad(f, xx, yy, w, h)
        col = col * (1.05 - 0.45 * g[..., None])
        anneaux = (yy % 3 == 0) if f in ('north', 'south', 'east', 'west') else (xx % 3 == 0)
        col = col * (1 - anneaux[..., None] * 0.1)
    elif mat == 'b_eye':
        col[:] = np.array(texture.PAL['b_eye'], float)
        if w >= 2 and h >= 2:
            col[h // 2, w // 2] = (20, 14, 16)
    elif mat == 'b_claw':
        g = _grad(f, xx, yy, w, h)
        col = col * (1.2 - 0.3 * g[..., None])
    elif mat == 'b_tooth':
        shade = shade - (edge == 0) * 0.1
    elif mat in ('b_leather', 'b_strap'):
        col = col * (1 + (n1[..., None] - 0.5) * 0.25)
        couture = (edge == 1) & ((xx + yy) % 2 == 0) & (min(w, h) > 4)
        col = np.where(couture[..., None], np.array([170, 140, 100.0]), col)
        if mat == 'b_leather' and w > 7 and h > 7:
            col[h // 2, w // 2] = (210, 180, 90)
    elif mat in ('b_plank', 'b_plank_dark'):
        planches = (yy % 3 == 0)
        col = col * (1 - planches[..., None] * 0.22)
        grain = np.sin(xx * 1.4 + n1 * 5) > 0.75
        col = col * (1 - grain[..., None] * 0.1)
        if min(w, h) > 3:
            col = np.where((edge == 0)[..., None], col * 0.7, col)
    elif mat == 'b_iron':
        col = col * (1 + (n2[..., None] - 0.5) * 0.2)
    # ---------------- cavaliers
    elif mat in ('t_skin', 't_skin_dark'):
        ec = (((xx // 2) + (yy // 2)) % 2 == 0)
        shade = shade + ec * 0.06
    elif mat == 't_plast':
        col = np.where(((yy % 4 == 3) | (xx % 5 == 4))[..., None], col * 0.82, col)
    elif mat == 't_gold':
        col = col * (1 + (n1[..., None] - 0.5) * 0.3)
        shade = shade - (edge == 0) * 0.15
    elif mat in ('t_eye', 't_pupil', 't_gem', 'k_soul', 'c_soul'):
        swirl = np.sin(xx * 0.9 + yy * 0.6 + n1 * 5)
        col = col * (0.88 + 0.2 * swirl[..., None])
    elif mat == 't_wood':
        col = col * (1 - (yy % 4 == 0)[..., None] * 0.18) if f in ('up', 'down') else col * (1 - (xx % 3 == 0)[..., None] * 0.18)
    elif mat == 't_steel':
        col = np.where(((xx == 0) | (xx == w - 1))[..., None], np.array([236, 240, 246.0]), col)
        shade = 1 + (n2 - 0.5) * 0.08
    elif mat == 'k_bone':
        shade = shade - (edge == 0) * 0.14
        grime = noise2(w, h, c.seed * 5 + 9, 5) > 0.72
        col = col * (1 - grime[..., None] * 0.2)
    elif mat in ('k_armor', 'k_armor_hi'):
        shade = 1 + (n2 - 0.5) * 0.16
        if min(w, h) > 3:
            col = np.where((edge == 0)[..., None], np.array(texture.PAL['k_gold'], float) * 0.85, col)
        if w > 6 and h > 6:
            for (rx, ry) in ((2, 2), (w - 3, 2), (2, h - 3), (w - 3, h - 3)):
                col[ry, rx] = (150, 120, 60)
    elif mat == 'k_gold':
        col = col * (1 + (n1[..., None] - 0.5) * 0.3)
    elif mat == 'k_cloth':
        plis = np.sin(xx * 1.1 + n1 * 3) * 0.12
        shade = shade + plis
        tear = (h - 1 - yy) < (noise2(w, 1, c.seed + 9, 1.3)[0][None, :] * h * 0.3)
        alpha = np.where(tear, 0, 255)
    elif mat == 'k_blade':
        col = np.where(((xx == 0) | (xx == w - 1))[..., None], np.array([240, 244, 250.0]), col)
        rune = (xx == w // 2) & (yy % 4 != 0) & (w >= 3)
        col = np.where(rune[..., None], np.array([70, 190, 240.0]), col)
        shade = 1 + (n2 - 0.5) * 0.08
    # ---------------- carrosse
    elif mat in ('c_black', 'c_black2'):
        col = col * (1 + (n1[..., None] - 0.5) * 0.2)
        if min(w, h) > 5:
            cadre = (edge == 1)
            col = np.where(cadre[..., None], np.array(texture.PAL['c_gold'], float) * 0.8, col)
            if w > 12 and h > 12:
                panneau = (edge == 4)
                col = np.where(panneau[..., None], col * 1.5, col)
    elif mat == 'c_gold':
        col = col * (1 + (n1[..., None] - 0.5) * 0.35)
        shade = shade - (edge == 0) * 0.15
    elif mat in ('c_wood', 'c_rim'):
        col = col * (1 - (yy % 4 == 0)[..., None] * 0.2) if f in ('up', 'down') else col * (1 - (xx % 4 == 0)[..., None] * 0.2)
        if mat == 'c_rim' and min(w, h) > 2:
            col = np.where((edge == 0)[..., None], col * 0.75, col)
    elif mat == 'c_cloth':
        plis = np.sin(xx * 1.3 + n1 * 3) * 0.15
        shade = shade + plis
    elif mat == 'c_iron':
        col = col * (1 + (n2[..., None] - 0.5) * 0.25)
    elif mat == 'c_bone':
        shade = shade - (edge == 0) * 0.12

    col = np.clip(col * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if mat in texture.GLOW:
        glow[v:v + h, u:u + w, :3] = col
        glow[v:v + h, u:u + w, 3] = 255


texture.paint_face = paint_face

# ---- pelage historique (lavande et orange : le Belbe d'origine) et matieres de la tortue guerriere d'origine
PELAGES['ancien'] = ((158, 143, 189), (190, 176, 216), (240, 98, 44), (236, 90, 36), (60, 170, 230))
NOUVEAU2 = {'w_green': (26, 150, 52), 'w_green_dark': (18, 104, 38), 'w_gray': (160, 160, 164), 'w_orange': (206, 78, 22),
            'w_yellow': (226, 214, 110), 'w_wood': (126, 82, 36), 'w_steel': (174, 176, 182), 'w_eye': (236, 236, 226), 'w_black': (18, 18, 20)}
NOUVEAU.update(NOUVEAU2)
texture.PAL.update(NOUVEAU2)
_orig2 = texture.paint_face


def _paint2(img, glow, c, f, u, v, w, h):
    if c.mat not in NOUVEAU2:
        return _orig2(img, glow, c, f, u, v, w, h)
    rng = np.random.RandomState(_seed(c, f))
    base = np.array(texture.PAL[c.mat], float)
    n = noise2(w, h, c.seed * 13 + 1, 3)
    shade = 1.0 + (n - 0.5) * 0.18 + (rng.rand(h, w) - 0.5) * 0.14
    img[v:v + h, u:u + w, :3] = np.clip(base[None, None, :] * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, 3] = 255


texture.paint_face = _paint2
