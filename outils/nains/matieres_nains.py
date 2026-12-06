"""Matieres du peuple des nains (clan de Forge-Noire), dark fantasy riche.

On garde celles des porcins / felins / fennecs (fer battu, mailles, tissus, cuir, bois, fourrure, or grave,
gemmes) et on ajoute :
- n_skin, n_skin_dark : peau burinee (joues et nez rougis par la forge et la biere) ;
- n_beard, n_hair : barbe et cheveux epais, meches verticales, bout effile en pointes ;
- n_braid : tresse (chevrons alternes) ;
- n_eye : petits yeux enfonces sous les sourcils ;
- n_iron : fer noirci de Forge-Noire, filets d'or incrustes sur les aretes ;
- n_rune : runes gravees qui luisent (plaque decoupee : seules les runes sont visibles) ;
- n_stone : pierre taillee (monolithe du runiste, bouclier de pierre) ;
- n_gold : or massif poli (couronne, anneaux de barbe, bijoux) ;
- n_ember : braise / lanterne (lumineux).
"""
import math
import numpy as np
import outils_nains  # noqa: F401
import texture
import matieres
import matieres_felins as MF
import matieres_porcins as MP
from texture import noise2

SIDE = ('north', 'south', 'east', 'west')
_avant = texture.paint_face

# ------------------------------------------------------------------ pelages : peau, peau sombre, barbe, barbe sombre, yeux
PELAGES = {
    'roux': ((214, 160, 128), (176, 120, 96), (178, 72, 30), (120, 44, 18), (70, 110, 150)),
    'jais': ((196, 146, 112), (156, 108, 82), (38, 32, 34), (18, 16, 18), (90, 70, 50)),
    'acier': ((206, 160, 136), (168, 122, 104), (150, 148, 150), (98, 96, 100), (70, 90, 120)),
    'cendre': ((170, 120, 92), (130, 88, 66), (214, 196, 150), (160, 140, 100), (60, 80, 70)),
}
ORDRE = ['roux', 'jais', 'acier', 'cendre']

# equipement du clan de Forge-Noire : fer noirci, or riche, bordeaux profond, ardoise, runes de braise
CLAN = {'c_metal': (66, 64, 70), 'c_metal2': (40, 38, 44), 'c_trim': (186, 136, 58), 'c_cloth': (104, 26, 30), 'c_cloth2': (44, 48, 58),
        'c_gem': (255, 150, 40), 'c_fur_cape': (70, 54, 42), 'c_chain': (88, 86, 92)}

NOUVEAU = {
    'n_skin': (214, 160, 128), 'n_skin_dark': (176, 120, 96), 'n_beard': (178, 72, 30), 'n_hair': (178, 72, 30), 'n_braid': (178, 72, 30),
    'n_eye': (70, 110, 150), 'n_iron': (52, 50, 56), 'n_rune': (255, 160, 50), 'n_stone': (104, 100, 98), 'n_gold': (204, 154, 62),
    'n_ember': (255, 170, 60), 'n_lens': (255, 190, 90),
}
texture.PAL.update(NOUVEAU)
texture.GLOW.update({'n_rune', 'n_ember', 'n_lens'})
ETAT = {'pelage': 'roux'}


def variante(pelage):
    peau, peau2, barbe, barbe2, yeux = PELAGES[pelage]
    MP._clan()
    P = texture.PAL
    for k, v in CLAN.items():
        P[k] = v
    P['c_tabard'] = P['c_cape'] = P['c_robe'] = P['c_cloth']
    P['f_cloth'] = P['f_cloth_torn'] = P['c_cloth2']
    P['f_cloth_dark'] = tuple(int(x * 0.66) for x in P['c_cloth2'])
    P['f_leather'] = (92, 60, 40)
    P['f_strap'] = (70, 46, 32)
    P['f_wood'] = (96, 66, 44)
    P['n_skin'], P['n_skin_dark'] = peau, peau2
    P['n_beard'] = P['n_hair'] = P['n_braid'] = barbe
    P['f_fur'], P['f_fur_dark'], P['f_fur_light'] = (84, 64, 48), (54, 40, 30), (120, 96, 72)
    P['n_eye'] = yeux
    ETAT['pelage'] = pelage
    ETAT['barbe2'] = barbe2
    MF.ETAT['cour'] = 'albatre'      # c_trim : or grave et poli (filets) ; c_metal passe par le fer battu des porcins


def _bord(w, h):
    yy, xx = np.mgrid[0:h, 0:w]
    return np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))


def _runes(w, h, seed, cell=(4, 6)):
    """Masque de runes : une ligne de glyphes anguleux (hampe + branches) par bande de hauteur cell[1]."""
    m = np.zeros((h, w), bool)
    rng = np.random.RandomState(seed % 2**31)
    cw, ch = cell
    for y0 in range(0, max(1, h - ch + 1), ch + 1):
        for x0 in range(0, max(1, w - cw + 1), cw + 1):
            hx = x0 + rng.randint(0, cw)
            hx = min(hx, w - 1)
            m[y0:min(h, y0 + ch), hx] = True
            for _ in range(rng.randint(1, 3)):
                yb = y0 + rng.randint(0, ch)
                d = rng.choice([-1, 1])
                pente = rng.choice([0, 1, -1])
                for t in range(1, cw):
                    x = hx + d * t
                    y = yb + pente * t
                    if 0 <= x < w and y0 <= y < min(h, y0 + ch):
                        m[y, x] = True
    return m


def paint_face(img, glow, c, f, u, v, w, h):
    mat = c.mat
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

    if mat in ('n_skin', 'n_skin_dark'):
        shade = shade + (0.06 - gy * 0.12 if side else (0.08 if f == 'up' else -0.14))
        rouge = noise2(w, h, c.seed * 5 + 3, 2.5)
        col = col * (1 - 0.12 * rouge[..., None]) + np.array([200, 70, 60.0]) * 0.12 * rouge[..., None]
        rides = (noise2(w, h, c.seed * 3 + 9, 1.2) > 0.8) & (yy % 2 == 0)
        col = np.where(rides[..., None], col * 0.88, col)
    elif mat in ('n_beard', 'n_hair', 'n_braid'):
        barbe2 = np.array(ETAT.get('barbe2', (120, 44, 18)), float)
        me = matieres._meches(w, h, rng, vertical=True, dens=0.6)
        shade = shade + me * 0.18
        if side:
            col = col * (1 - 0.35 * (1 - gy)[..., None] * 0.6) + barbe2 * 0.0
            mix = np.clip(0.45 - gy, 0, 1)[..., None] * 0.6
            col = col * (1 - mix) + barbe2 * mix
        else:
            col = col * 0.85 + barbe2 * 0.15
        if mat == 'n_braid':
            chev = ((yy + np.abs(xx - (w - 1) / 2).astype(int)) % 3 == 0)
            col = np.where(chev[..., None], col * 0.62 + barbe2 * 0.3, col)
        elif mat == 'n_beard' and side and h >= 4:
            # bas de la barbe en pointes de meches
            fl = matieres._flammes(w, h, c.seed, max(3, w // 2), haut=0.35, larg=0.28)
            alpha = np.where((gy > 0.72) & (fl < 0.2), 0, 255)
        if ETAT['pelage'] == 'acier':
            blanc = noise2(w, h, c.seed * 7 + 5, 2) > 0.6
            col = np.where(blanc[..., None], col * 0.4 + 150, col)
    elif mat == 'n_eye':
        col = np.full((h, w, 3), 30.0)
        if w >= 2 and h >= 1:
            col[:, :] = base * 0.9
            col[0, min(w - 1, w // 2)] = (240, 240, 240)
        shade = np.ones((h, w))
    elif mat == 'n_iron':
        or_ = np.array(P['c_trim'], float)
        coups = noise2(w, h, c.seed * 11 + 3, 2.0)
        shade = 1.0 + (coups - 0.5) * 0.16
        if side:
            shade = shade + (0.18 - gy * 0.3)
        else:
            shade = shade + (0.16 if f == 'up' else -0.16)
        if min(w, h) >= 3:
            col = np.where((e == 0)[..., None], col * 1.35 + 10, col)                 # arete polie
        if min(w, h) >= 9:
            fil = (e == 1)
            col = np.where(fil[..., None], or_ * 0.8, col)                            # filet d'or incruste (grandes plaques)
        raye = noise2(w, h, c.seed * 3 + 5, 1.2) > 0.88
        col = np.where(raye[..., None], col * 1.4 + 6, col)
    elif mat == 'n_rune':
        # plaque gravee : seules les runes sont visibles (et luisent), le reste est decoupe
        mk = _runes(w, h, c.seed * 31 + len(f), cell=(3, 5) if min(w, h) < 12 else (4, 6))
        if min(w, h) < 3:
            mk = np.ones((h, w), bool)
        alpha = np.where(mk, 255, 0)
        coeur = noise2(w, h, c.seed * 3 + 7, 2)
        col = col * (0.8 + 0.35 * coeur[..., None])
        shade = np.ones((h, w))
        lum = True
    elif mat == 'n_stone':
        n2 = noise2(w, h, c.seed * 5 + 1, 2.2)
        shade = shade + (n2 - 0.5) * 0.25 + (0.1 - gy * 0.18 if side else (0.1 if f == 'up' else -0.18))
        fissure = (np.abs(noise2(w, h, c.seed * 9 + 4, 1.6) - 0.5) < 0.025)
        col = np.where(fissure[..., None], col * 0.55, col)
        mousse = noise2(w, h, c.seed * 2 + 8, 3) > 0.82
        col = np.where(mousse[..., None], col * 0.7 + np.array([60, 80, 40.0]) * 0.3, col)
        if min(w, h) >= 3:
            col = np.where((e == 0)[..., None], col * 0.8, col)
    elif mat == 'n_gold':
        if side:
            ciel = np.clip(1 - gy * 2.0, 0, 1)
            col = col * (0.72 + 0.5 * ciel[..., None])
            col = np.where((np.abs(gy - 0.55) < 0.08)[..., None], col * 0.7, col)
        else:
            col = col * (1.15 if f == 'up' else 0.75)
        if min(w, h) >= 4:
            grav = ((xx + yy) % 4 == 0) & (e > 0)
            col = np.where(grav[..., None], col * 0.78, col)
        if w >= 2 and h >= 2:
            col[0, 0] = np.minimum(col[0, 0] * 1.3 + 50, 255)
        shade = np.ones((h, w))
    elif mat in ('n_ember', 'n_lens'):
        lum = True
        coeur = noise2(w, h, c.seed * 3 + 7, 2)
        col = col * (0.75 + 0.45 * coeur[..., None])
        if mat == 'n_lens':
            col = np.where(((xx + yy) % 3 == 0)[..., None], np.minimum(col * 1.3, 255), col)

    col = np.clip(col * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if lum:
        glow[v:v + h, u:u + w, :3] = col
        glow[v:v + h, u:u + w, 3] = np.where(alpha > 0, 255, 0)


texture.paint_face = paint_face
