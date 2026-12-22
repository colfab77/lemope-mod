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
dense2.FIN.update({'v_ombre': 4, 'v_eye': 6, 'v_lip': 4, 'v_lace': 4, 'v_hair': 3, 'v_gem': 4, 'v_rose': 4})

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
    'vladislav': dict(skin=(236, 234, 236), hair=(18, 18, 22), eye=(230, 20, 30), lip=(120, 100, 110),
                      robe=(26, 26, 30), robe2=(34, 34, 40), fil=(190, 194, 206), cape=(26, 26, 30), cape_in=(40, 40, 48),
                      lace=(200, 200, 210), metal=(196, 200, 212), gem=(200, 20, 30), shoe=(16, 16, 20), bas=(22, 22, 26)),
    'chuchoteur': dict(skin=(200, 186, 220), hair=(92, 70, 130), eye=(196, 160, 255), lip=(60, 56, 64),
                       robe=(70, 52, 104), robe2=(172, 156, 204), fil=(196, 180, 230), cape=(28, 22, 38), cape_in=(60, 48, 84),
                       lace=(226, 218, 240), metal=(36, 32, 44), gem=(170, 120, 255), shoe=(40, 36, 46), bas=(60, 50, 80)),
    # Sombrevol : grande chauve-souris de monte, fourrure noire, membranes de cuir noir, oreilles roses, yeux rouges
    'sombrevol': dict(skin=(40, 36, 42), hair=(26, 24, 30), eye=(230, 30, 40), lip=(176, 128, 136),
                      robe=(46, 42, 52), robe2=(66, 60, 72), fil=(120, 110, 120), cape=(20, 18, 24), cape_in=(34, 30, 38),
                      lace=(200, 190, 190), metal=(170, 160, 150), gem=(240, 30, 40), shoe=(30, 26, 30), bas=(40, 36, 42)),
    'varlock': dict(skin=(232, 226, 222), hair=(18, 18, 24), eye=(200, 30, 40), lip=(130, 90, 96),
                    robe=(30, 30, 34), robe2=(22, 22, 26), fil=(186, 190, 202), cape=(26, 26, 30), cape_in=(120, 18, 30),
                    lace=(200, 200, 210), metal=(186, 190, 202), gem=(210, 24, 36), shoe=(16, 16, 20), bas=(22, 22, 26)),
}
# runes et lueurs de chacun (sceptre, grimoire, lames)
RUNE = {'vermilia': (190, 120, 255), 'lyssandra': (255, 60, 50), 'vladislav': (220, 40, 50), 'varlock': (230, 40, 50)}
ORDRE = ['lilispera', 'lyssandra', 'vermilia', 'sanguina', 'mordred', 'ravena', 'maximilien', 'vladislav', 'varlock']

MATS = ('v_skin', 'v_lip', 'v_brow', 'v_eye', 'v_fang', 'v_hair', 'v_robe', 'v_robe2', 'v_brode', 'v_brode2',
        'v_cape', 'v_cape_in', 'v_lace', 'v_metal', 'v_gem', 'v_rose', 'v_leaf', 'v_shoe', 'v_bas', 'v_ombrelle',
        'v_claw', 'v_perle', 'v_lame', 'v_plate', 'v_maille', 'v_rune', 'v_cuir', 'v_page', 'v_plume', 'v_duvet',
        'v_membrane', 'v_fourrure', 'v_ombre')
LUMINEUX = {'v_gem', 'v_rune'}
VIVES = ('v_skin', 'v_ombre', 'v_eye', 'v_rune', 'v_lame', 'v_lip', 'v_brow', 'v_fang', 'v_gem', 'v_claw', 'v_perle', 'v_rose', 'v_leaf')
ETAT = {'qui': 'lilispera'}


def _assombrir(c, k):
    return tuple(int(x * k) for x in c)


def variante(qui):
    T = PALETTES[qui]
    P = texture.PAL
    P['v_skin'] = T['skin']
    # fard et ombres du visage : la peau assombrie, tiree vers le prune
    P['v_ombre'] = tuple(int(c * 0.62 + d) for c, d in zip(T['skin'], (18, 0, 22)))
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
    P['v_claw'] = (28, 24, 32) if qui in ('chuchoteur', 'sombrevol') else (130, 14, 26)
    P['v_perle'] = (240, 238, 232)
    P['v_lame'] = (200, 204, 214)
    P['v_plate'] = (44, 44, 52)
    P['v_maille'] = (70, 70, 80)
    P['v_rune'] = RUNE.get(qui, (230, 30, 44))
    P['v_cuir'] = (92, 52, 34)
    P['v_page'] = (226, 214, 184)
    P['v_plume'] = T['robe']
    P['v_duvet'] = T['robe2']
    P['v_membrane'] = T['cape_in']
    P['v_fourrure'] = T['robe']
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
    elif mat in ('v_lip', 'v_brow', 'v_fang', 'v_claw', 'v_ombre'):
        shade = np.ones((h, w))
    elif mat == 'v_eye':
        shade = np.ones((h, w))
        if f == 'north' and w >= 2:
            ix = w // 2
            iris = (np.abs(xx - ix + 0.5) <= max(0.8, w / 3.2))
            col = np.where(iris[..., None], np.array(T['eye'], float), col)
            pupille = iris & (np.abs(xx - ix + 0.5) < 0.5) & (yy >= h // 2)
            col = np.where(pupille[..., None], np.array((20, 8, 12), float), col)
            col = np.where((yy == 0)[..., None], np.array((26, 20, 26), float), col)
            lueur_masque = iris & ~pupille & (yy > 0)
    elif mat == 'v_hair':
        me = matieres._meches(w, h, rng, vertical=True, dens=0.6)
        shade = shade + me * (0.16 if sum(T['hair']) > 300 else 0.35)
        if side:
            shade = shade + (0.08 - gy * 0.14)
            reflet = np.clip(0.22 - np.abs(gy - 0.18), 0, 1) * (70 if sum(T['hair']) > 300 else 140)
            col = col + reflet[..., None]
    elif mat in ('v_robe', 'v_robe2', 'v_cape', 'v_cape_in', 'v_bas', 'v_ombrelle'):
        clair = sum(base) > 200
        plis = np.sin(xx * 0.7 + n1 * 4) * (0.07 if clair else 0.16)
        shade = shade + plis + ((0.1 - gy * 0.2) if side else 0)
        if not clair:
            # etoffe sombre : reflet satine sur le haut des plis, comme un velours
            satin = np.clip(np.sin(xx * 0.7 + n1 * 4), 0, 1) ** 3
            col = col + 8 + (satin * 26)[..., None] * (1 - gy[..., None] * 0.6)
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
        shade = shade + plis + ((0.08 - gy * 0.16) if side else 0)
        # damas : grands medaillons ton sur ton, plus clairs que le fond
        dyy, dxx = (yy % 12) - 5.5, (xx % 10) - 4.5
        med = (dxx / 4.5) ** 2 + (dyy / 5.5) ** 2
        col = col + 10 + (np.clip(1 - med, 0, 1) * 22)[..., None]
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
    elif mat == 'v_lame':
        L = h if h >= w else w
        t = yy if h >= w else xx
        q = xx if h >= w else yy
        mid = (w if h >= w else h) // 2
        shade = 1.0 + (0.14 - t / max(1, L - 1) * 0.14)
        col = np.where((q == mid)[..., None], np.minimum(col * 1.15 + 20, 255), col * 0.92)
    elif mat == 'v_plate':
        # acier noirci, filigrane d'argent grave (volutes), lisere d'argent, reflet en haut
        shade = 1.0 + (n1 - 0.5) * 0.06 + ((0.16 - gy * 0.3) if side else 0.12)
        if min(w, h) >= 4:
            vr = np.abs(np.sin(xx * 0.8 + np.sin(yy * 0.5 + c.seed * 0.7) * 2.4)) < 0.16
            col = np.where(vr[..., None], fil * 0.4 + col * 0.6, col)
            col = np.where((e == 0)[..., None], fil * 0.55 + col * 0.45, col)
        else:
            col = np.where((e == 0)[..., None], fil * 0.35 + col * 0.65, col)
    elif mat == 'v_maille':
        anneau = ((xx + (yy // 2) % 2) % 2 == 0) & (yy % 2 == 0)
        col = np.where(anneau[..., None], col * 1.6 + 20, col * 0.7)
        shade = np.ones((h, w)) + ((0.08 - gy * 0.14) if side else 0)
    elif mat == 'v_rune':
        shade = np.ones((h, w))
        if min(w, h) >= 3:
            sig = ((xx + c.seed) % 3 == 0) | ((yy + c.seed) % 4 == 1)
            sig &= noise2(w, h, c.seed + 9, 1.0) > 0.35
            col = np.where(sig[..., None], np.minimum(col * 1.1 + 40, 255), col * 0.35)
            lueur_masque = sig
    elif mat in ('v_cuir', 'v_page'):
        grain = noise2(w, h, c.seed * 5 + 2, 1.2)
        shade = shade + (grain - 0.5) * 0.14 + ((0.06 - gy * 0.12) if side else 0)
        if mat == 'v_page' and side:
            col = np.where(((yy % 2) == 0)[..., None], col * 0.9, col)
    elif mat == 'v_plume':
        # plumes en ecailles : rangs de demi-cercles, bord clair, tache sombre au milieu (comme le dessin)
        rx, ry = 4.0, 3.0
        dec = np.where((np.floor(yy / ry) % 2) == 0, 0, rx / 2)
        px = ((xx + dec) % rx) - rx / 2
        py = (yy % ry)
        bord = np.abs(np.sqrt(px ** 2 + (py * 1.2) ** 2) - rx * 0.45) < 0.5
        tache = (np.abs(px) < 0.7) & (py > 0.6) & (py < 2.2)
        col = np.where(bord[..., None], np.minimum(col * 1.2 + 10, 255), col)
        col = np.where(tache[..., None], col * 0.6, col)
        shade = shade + ((0.08 - gy * 0.16) if side else 0.05)
    elif mat == 'v_duvet':
        stries = (np.abs(((xx * 0.7 + yy * 0.2) % 3) - 1.5) < 0.4) & (noise2(w, h, c.seed + 4, 1.0) > 0.4)
        col = np.where(stries[..., None], np.array(T['robe'], float) * 0.5 + col * 0.5, col)
        shade = shade + ((0.06 - gy * 0.1) if side else 0)
    elif mat == 'v_membrane':
        # cuir d'aile : fines rides et veinules sombres, un peu translucide vers le bord
        rides = np.abs(np.sin(xx * 0.9 + noise2(w, h, c.seed * 3 + 1, 3.0) * 6)) < 0.12
        veinule = np.abs(np.sin((xx * 0.35 + yy * 0.8) + noise2(w, h, c.seed + 9, 6.0) * 5)) < 0.06
        col = col * (0.85 + 0.3 * noise2(w, h, c.seed * 7 + 2, 8.0))[..., None]
        col = np.where(rides[..., None], col * 0.8, col)
        col = np.where(veinule[..., None], col * 0.6 + np.array((60, 20, 30.0)) * 0.4, col)
    elif mat == 'v_fourrure':
        # fourrure : meches en virgules, plus claires a la pointe
        mech = ((xx + (yy // 3) * 2) % 3 == 0) & (yy % 3 != 2)
        col = np.where(mech[..., None], np.minimum(col * 1.3 + 6, 255), col)
        col = col * (0.85 + 0.3 * noise2(w, h, c.seed * 5 + 3, 2.0))[..., None]
        shade = shade + ((0.08 - gy * 0.14) if side else 0.06)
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
