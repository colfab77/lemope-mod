"""Matieres de la Cour vampire (les 7 nobles du roman de Brunelia).

Toutes les matieres commencent par 'v_' ; chaque vampire a sa palette (PALETTES) qui les recolore.
- v_skin peau pale ; v_lip levres ; v_brow sourcils ; v_eye oeil (iris allume) ; v_fang crocs ; v_hair cheveux ;
- v_robe etoffe principale ; v_robe2 etoffe secondaire (doublure, jupon, corset) ;
- v_brode etoffe principale brodee (volutes du fil 'fil') ; v_brode2 etoffe secondaire brodee ;
- v_cape / v_cape_in : manteau (dehors / doublure) ; v_lace : jabot et poignets de dentelle blanche ;
- v_metal : or ou argent ; v_gem : rubis (allume) ; v_rose : rose rouge ; v_leaf : feuille ; v_shoe : souliers ;
- v_bas : bas ou pantalon ; v_ombrelle : toile noire de l'ombrelle ; v_claw : ongles ; v_perle : perles.
"""
import numpy as np
import chemins_vampires  # noqa: F401
import texture
import matieres
import matieres_aetheria  # noqa: F401  (branche le peintre d'Aetheria, sur lequel on se branche)
from texture import noise2
import dense2

# plus de texels pour les yeux (iris lisible), la dentelle et les cheveux
dense2.FIN.update({'v_eye': 6, 'v_lip': 4, 'v_lace': 4, 'v_hair': 3, 'v_gem': 4, 'v_rose': 4})

_peintre_avant = texture.paint_face
SIDE = ('north', 'south', 'east', 'west')

# Couleurs d'apres les portraits du roman
PALETTES = {
    'lilispera': dict(skin=(238, 226, 224), hair=(178, 176, 184), eye=(220, 30, 40), lip=(170, 20, 34),
                      robe=(30, 26, 32), robe2=(176, 22, 34), fil=(206, 166, 82), cape=(28, 24, 30), cape_in=(150, 20, 30),
                      lace=(236, 232, 230), metal=(214, 176, 90), gem=(220, 30, 44), shoe=(26, 24, 28), bas=(30, 28, 34)),
    'lyssandra': dict(skin=(242, 232, 228), hair=(22, 20, 26), eye=(150, 220, 60), lip=(120, 16, 30),
                      robe=(150, 24, 30), robe2=(100, 16, 30), fil=(226, 184, 84), cape=(150, 24, 30), cape_in=(70, 14, 26),
                      lace=(232, 214, 170), metal=(228, 186, 86), gem=(210, 24, 36), shoe=(190, 20, 30), bas=(236, 226, 222)),
    'vermilia': dict(skin=(240, 228, 226), hair=(220, 222, 228), eye=(170, 180, 200), lip=(140, 20, 34),
                     robe=(24, 22, 28), robe2=(110, 70, 140), fil=(140, 96, 176), cape=(22, 20, 26), cape_in=(104, 62, 132),
                     lace=(238, 236, 240), metal=(196, 200, 210), gem=(200, 30, 40), shoe=(20, 18, 22), bas=(238, 226, 222)),
    'sanguina': dict(skin=(242, 230, 228), hair=(24, 20, 26), eye=(210, 30, 40), lip=(110, 16, 30),
                     robe=(58, 30, 76), robe2=(36, 22, 48), fil=(196, 196, 206), cape=(24, 20, 26), cape_in=(150, 22, 30),
                     lace=(240, 238, 240), metal=(40, 36, 44), gem=(220, 28, 40), shoe=(24, 22, 26), bas=(238, 226, 222)),
    'mordred': dict(skin=(238, 226, 218), hair=(26, 26, 36), eye=(70, 200, 190), lip=(170, 120, 120),
                    robe=(26, 24, 30), robe2=(120, 78, 170), fil=(196, 198, 210), cape=(26, 24, 30), cape_in=(120, 78, 170),
                    lace=(242, 240, 238), metal=(206, 170, 80), gem=(80, 80, 220), shoe=(20, 18, 22), bas=(28, 26, 32)),
    'ravena': dict(skin=(236, 228, 232), hair=(22, 20, 28), eye=(170, 120, 230), lip=(110, 70, 120),
                   robe=(30, 26, 40), robe2=(26, 22, 34), fil=(186, 170, 210), cape=(26, 24, 28), cape_in=(160, 24, 34),
                   lace=(220, 214, 230), metal=(196, 198, 208), gem=(210, 30, 50), shoe=(20, 18, 22), bas=(30, 26, 40)),
    'maximilien': dict(skin=(238, 226, 220), hair=(22, 24, 36), eye=(80, 120, 230), lip=(170, 120, 120),
                       robe=(30, 30, 34), robe2=(22, 22, 28), fil=(200, 202, 212), cape=(30, 30, 34), cape_in=(40, 40, 48),
                       lace=(236, 236, 240), metal=(214, 176, 80), gem=(180, 20, 34), shoe=(18, 18, 20), bas=(28, 28, 32)),
}
ORDRE = ['lilispera', 'lyssandra', 'vermilia', 'sanguina', 'mordred', 'ravena', 'maximilien']

MATS = ('v_skin', 'v_lip', 'v_brow', 'v_eye', 'v_fang', 'v_hair', 'v_robe', 'v_robe2', 'v_brode', 'v_brode2',
        'v_cape', 'v_cape_in', 'v_lace', 'v_metal', 'v_gem', 'v_rose', 'v_leaf', 'v_shoe', 'v_bas', 'v_ombrelle',
        'v_claw', 'v_perle')
LUMINEUX = {'v_gem'}
VIVES = ('v_skin', 'v_eye', 'v_lip', 'v_brow', 'v_fang', 'v_gem', 'v_claw', 'v_perle', 'v_rose', 'v_leaf')
ETAT = {'qui': 'lilispera'}


def _assombrir(c, k):
    return tuple(int(x * k) for x in c)


def variante(qui):
    T = PALETTES[qui]
    P = texture.PAL
    P['v_skin'] = T['skin']
    P['v_lip'] = T['lip']
    P['v_brow'] = _assombrir(T['hair'], 0.7) if sum(T['hair']) > 300 else T['hair']
    P['v_eye'] = (246, 240, 236)
    P['v_fang'] = (250, 248, 240)
    P['v_hair'] = T['hair']
    P['v_robe'], P['v_robe2'] = T['robe'], T['robe2']
    P['v_brode'], P['v_brode2'] = T['robe'], T['robe2']
    P['v_cape'], P['v_cape_in'] = T['cape'], T['cape_in']
    P['v_lace'], P['v_metal'], P['v_gem'] = T['lace'], T['metal'], T['gem']
    P['v_rose'], P['v_leaf'] = (190, 20, 34), (40, 90, 40)
    P['v_shoe'], P['v_bas'] = T['shoe'], T['bas']
    P['v_ombrelle'] = (24, 20, 26)
    P['v_claw'] = (130, 14, 26)
    P['v_perle'] = (240, 238, 232)
    ETAT['qui'] = qui


def _bord(w, h):
    yy, xx = np.mgrid[0:h, 0:w]
    return np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))


def _volutes(w, h, seed):
    """Broderie : rinceaux nets (une tige qui ondule, des vrilles enroulees de part et d'autre), et un galon en bas."""
    yy, xx = np.mgrid[0:h, 0:w].astype(float)
    pas = 10.0
    cx = (np.floor(xx / pas) + 0.5) * pas
    ph = (seed % 5) * 1.3
    tige = np.abs(xx - (cx + 1.6 * np.sin(yy * 0.35 + ph))) < 0.5
    # vrilles : petits cercles accroches a la tige, alternes a gauche et a droite
    k = np.floor((yy + ph) / 7.0)
    vy = (k + 0.5) * 7.0 - ph
    vx = cx + np.where(k % 2 == 0, 2.6, -2.6)
    r = np.sqrt((xx - vx) ** 2 + (yy - vy) ** 2)
    vrille = (np.abs(r - 1.4) < 0.4) & ~((xx - vx) * np.where(k % 2 == 0, 1, -1) < -0.6)
    galon = (h - 1 - yy) < 1.5 if h >= 10 else np.zeros((h, w), bool)
    return tige | vrille | galon


def paint_face(img, glow, c, f, u, v, w, h):
    mat = c.mat
    if mat not in MATS:
        return _peintre_avant(img, glow, c, f, u, v, w, h)
    P = texture.PAL
    T = PALETTES[ETAT['qui']]
    rng = np.random.RandomState((c.seed * 11 + sum(ord(x) for x in f) * 17) % 2**31)
    base = np.array(P[mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    gy = yy / max(1, h - 1)
    gx = xx / max(1, w - 1)
    n1 = noise2(w, h, c.seed * 13 + 1, 5)
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    shade = 1.0 + (n1 - 0.5) * 0.05
    side = f in SIDE
    e = _bord(w, h)
    lueur_masque = None
    fil = np.array(T['fil'], float)
    metal = np.array(T['metal'], float)

    if mat == 'v_skin':
        shade = 1.0 + (n1 - 0.5) * 0.02 + ((0.03 - gy * 0.05) if side else (-0.08 if f == 'down' else 0))
    elif mat in ('v_lip', 'v_brow', 'v_fang', 'v_claw'):
        shade = np.ones((h, w))
    elif mat == 'v_eye':
        shade = np.ones((h, w))
        if f == 'north' and w >= 2:
            ix = w // 2
            iris = (np.abs(xx - ix + 0.5) <= max(0.6, w / 4))
            col = np.where(iris[..., None], np.array(T['eye'], float), col)
            pupille = iris & (np.abs(xx - ix + 0.5) < 0.6) & (yy >= h // 3)
            col = np.where(pupille[..., None], np.array((20, 8, 12), float), col)
            col = np.where((yy == 0)[..., None], np.array((26, 20, 26), float), col)
            lueur_masque = iris & ~pupille & (yy > 0)
    elif mat == 'v_hair':
        me = matieres._meches(w, h, rng, vertical=True, dens=0.6)
        shade = shade + me * (0.16 if sum(T['hair']) > 300 else 0.35)
        if side:
            shade = shade + (0.08 - gy * 0.14)
            reflet = np.clip(0.2 - np.abs(gy - 0.18), 0, 1) * (60 if sum(T['hair']) > 300 else 90)
            col = col + reflet[..., None]
    elif mat in ('v_robe', 'v_robe2', 'v_cape', 'v_cape_in', 'v_bas', 'v_ombrelle'):
        clair = sum(base) > 200
        plis = np.sin(xx * 0.7 + n1 * 4) * (0.07 if clair else 0.16)
        shade = shade + plis + ((0.06 - gy * 0.12) if side else 0)
        if not clair:
            col = col + 6
        if f == 'down':
            shade = shade - 0.12
        if mat == 'v_cape' and side and h >= 4:
            # galon brode en bas du manteau seulement (les etages se fondent)
            col = np.where((h - 1 - yy == 0)[..., None], fil * 0.5 + col * 0.5, col)
        if mat == 'v_ombrelle' and side and h >= 3:
            # dentelle rouge en bordure de l'ombrelle
            bas = h - 1 - yy
            col = np.where((bas <= 1)[..., None], np.array(T['robe2'], float), col)
            alpha = np.where((bas == 0) & ((xx % 2) == 1), 0, 255)
    elif mat in ('v_brode', 'v_brode2'):
        plis = np.sin(xx * 0.6 + n1 * 4) * 0.08
        shade = shade + plis + ((0.05 - gy * 0.1) if side else 0)
        col = col + 6
        if min(w, h) >= 3:
            vol = _volutes(w, h, c.seed)
            col = np.where(vol[..., None], fil * 0.62 + col * 0.38, col)
            if min(w, h) >= 6:
                col = np.where((e == 0)[..., None], fil * 0.7 + col * 0.3, col)
    elif mat == 'v_lace':
        q = (xx if h >= w else yy).astype(float)
        t = (yy if h >= w else xx).astype(float)
        plis = ((t % 3) == 0)
        col = np.where(plis[..., None], base * 0.82, base)
        shade = 1.0 + (n1 - 0.5) * 0.06
        if side and min(w, h) >= 3:
            fes = (h - 1 - yy == 0) & ((xx % 2) == 1)
            alpha = np.where(fes, 0, 255)
        del q
    elif mat in ('v_metal', 'v_perle'):
        shade = shade + ((0.18 - gy * 0.3) if side else 0.12)
        brille = noise2(w, h, c.seed + 6, 1.4) > 0.75
        col = np.where(brille[..., None], np.minimum(col * 1.18 + 14, 255), col)
    elif mat == 'v_gem':
        shade = np.ones((h, w))
        col = np.where(((xx == 0) & (yy == 0))[..., None], np.minimum(col + 70, 255), col)
        if min(w, h) >= 3:
            col = np.where((e == 0)[..., None], metal, col)
            lueur_masque = e > 0
        else:
            lueur_masque = np.ones((h, w), bool)
    elif mat == 'v_rose':
        r = np.sqrt((gx - 0.5) ** 2 + (gy - 0.5) ** 2)
        an = np.arctan2(gy - 0.5, gx - 0.5)
        spir = np.sin(r * 18 + an * 1.0) > 0.3
        col = np.where(spir[..., None], base * 0.62, base)
        shade = np.ones((h, w))
    elif mat == 'v_leaf':
        col = np.where(((xx == w // 2) | (yy == h // 2))[..., None], base * 1.3, base)
    elif mat == 'v_shoe':
        shade = shade + ((0.12 - gy * 0.2) if side else 0.1)

    col = np.clip(col * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if mat in LUMINEUX or lueur_masque is not None:
        m = np.ones((h, w), bool) if lueur_masque is None else lueur_masque
        g = glow[v:v + h, u:u + w]
        g[..., :3] = np.where(m[..., None], col, g[..., :3])
        g[..., 3] = np.where(m, 255, g[..., 3])


texture.paint_face = paint_face
for _m in MATS:
    texture.PAL.setdefault(_m, (128, 128, 128))
variante('lilispera')
