"""Matieres d'Aetheria, l'Automate Royale.

On s'appuie sur le peintre des elfes (lui-meme branche sur ceux des cours felines et des fennecs). On ajoute :
- a_skin : peau de porcelaine ; a_hand : mains de porcelaine a jointures de cuivre (l'automate se voit aux doigts) ;
- a_hair : cheveux d'argent ; a_eye : oeil a iris d'or (l'iris s'allume) ; a_lip : levres carmin ; a_brow : sourcils ;
- a_blouse : blouse blanche a plis ; a_skirt : longue jupe blanche ; a_lace : dentelle noire en rosaces ;
- a_leather : cuir brun du corset et des bottes ; a_apron : tablier brun a ourlet de dentelle ;
- a_gear : plastron d'engrenages de laiton et de cuivre ; a_copper : cuivre poli a rivets ; a_gold : or pur ;
- a_core : coeur de mana (bleu, lumineux) ; a_glass : ecrin de verre autour du coeur (lumineux, plus pale) ;
- a_iridium : lame blanche a reflets d'argent (Grace de l'Aesthenar) ; a_dark : lame sombre (Fureur de l'Ilrhun) ;
- a_silver : argent (garde de la lame sombre) ; a_rune : petite rune lumineuse doree (sac lévitant).

Deux tenues : 'atelier' (celle du dessin de reference : blouse blanche, tablier) et 'generale' (tenue de combat :
etoffes bleu nuit, cuir noir, plus d'or). La lueur (yeux, coeur, runes) est sur un calque a part.
"""
import numpy as np
import chemins_aetheria  # noqa: F401
import texture
import matieres
import matieres_elfes as ME
from texture import noise2

_peintre_elfes = texture.paint_face
SIDE = ('north', 'south', 'east', 'west')

TENUES = {
    'atelier': dict(blouse=(244, 242, 238), jupe=(240, 238, 234), cuir=(104, 62, 38), tablier=(96, 56, 34),
                    dentelle=(34, 30, 34), col=(70, 44, 30)),
    'cuivre': dict(blouse=(40, 46, 66), jupe=(242, 240, 236), cuir=(92, 56, 36), tablier=(88, 50, 32),
                   dentelle=(34, 30, 34), col=(34, 34, 44)),
    'generale': dict(blouse=(232, 234, 240), jupe=(44, 52, 82), cuir=(38, 34, 40), tablier=(58, 32, 44),
                     dentelle=(214, 186, 104), col=(30, 28, 34)),
}
ORDRE = ['atelier', 'generale', 'cuivre']

NOUVEAU = {
    'a_skin': (240, 224, 214), 'a_hand': (240, 224, 214), 'a_hair': (212, 216, 226), 'a_eye': (250, 250, 246),
    'a_lip': (150, 28, 40), 'a_brow': (150, 152, 162),
    'a_blouse': (244, 242, 238), 'a_skirt': (240, 238, 234), 'a_lace': (34, 30, 34),
    'a_leather': (104, 62, 38), 'a_apron': (96, 56, 34), 'a_col': (70, 44, 30),
    'a_gear': (196, 150, 74), 'a_copper': (190, 112, 62), 'a_gold': (240, 200, 92),
    'a_core': (120, 200, 255), 'a_glass': (196, 236, 255), 'a_rune': (255, 214, 110),
    'a_iridium': (232, 236, 244), 'a_dark': (48, 46, 60), 'a_silver': (200, 206, 216),
    'a_plate': (176, 128, 56), 'a_tube': (204, 112, 124), 'a_gem': (236, 140, 180),
}
LUMINEUX = {'a_core', 'a_glass', 'a_rune'}
texture.PAL.update(NOUVEAU)
IRIS = (255, 196, 40)
ETAT = {'tenue': 'atelier'}


def variante(tenue):
    ME.variante('printemps')
    T = TENUES[tenue]
    P = texture.PAL
    P.update(NOUVEAU)
    P['a_blouse'], P['a_skirt'], P['a_leather'] = T['blouse'], T['jupe'], T['cuir']
    P['a_apron'], P['a_lace'], P['a_col'] = T['tablier'], T['dentelle'], T['col']
    P['c_trim'] = (240, 200, 92)
    P['f_leather'] = T['cuir']
    P['f_strap'] = tuple(int(x * 0.8) for x in T['cuir'])
    ETAT['tenue'] = tenue


def _bord(w, h):
    yy, xx = np.mgrid[0:h, 0:w]
    return np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))


def _rosaces(w, h, pas=4):
    """Dentelle : petites rosaces (anneau + coeur) sur un fond ajoure."""
    yy, xx = np.mgrid[0:h, 0:w]
    cx = (xx % pas) - (pas - 1) / 2
    cy = (yy % pas) - (pas - 1) / 2
    r = np.sqrt(cx * cx + cy * cy)
    return (np.abs(r - pas * 0.36) < 0.55), r < 0.6


def _engrenages(w, h, seed):
    """Plastron d'engrenages : quelques roues dentees (anneau, dents, moyeu) qui se chevauchent."""
    yy, xx = np.mgrid[0:h, 0:w]
    rng = np.random.RandomState(seed)
    creux = np.zeros((h, w), bool)
    relief = np.zeros((h, w), bool)
    cx, cy = (w - 1) / 2, (h - 1) / 2
    roues = [(cx, cy, min(w, h) * 0.42)]
    for _ in range(5):
        roues.append((rng.uniform(0, w), rng.uniform(0, h), rng.uniform(1.6, max(2.0, min(w, h) * 0.3))))
    for x0, y0, R in roues:
        dx, dy = xx - x0, yy - y0
        r = np.sqrt(dx * dx + dy * dy)
        an = np.arctan2(dy, dx)
        n = max(6, int(R * 2.2))
        dent = (np.cos(an * n) > 0.2) & (np.abs(r - R) < 0.8)
        anneau = np.abs(r - R * 0.72) < 0.5
        moyeu = r < max(0.7, R * 0.18)
        rayons = (np.abs(np.sin(an * 3)) < 0.18) & (r < R * 0.7)
        relief |= dent | anneau | moyeu | rayons
        creux |= (r < R * 0.68) & ~rayons & ~moyeu
    return relief, creux


def paint_face(img, glow, c, f, u, v, w, h):
    mat = c.mat
    if mat not in NOUVEAU:
        return _peintre_elfes(img, glow, c, f, u, v, w, h)
    P = texture.PAL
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
    lum = mat in LUMINEUX
    lueur_masque = None
    gold = np.array(P['a_gold'], float)
    cuivre = np.array(P['a_copper'], float)

    if mat in ('a_skin', 'a_hand'):
        shade = 1.0 + (n1 - 0.5) * 0.025
        if side:
            shade = shade + (0.04 - gy * 0.06)
        elif f == 'down':
            shade = shade - 0.1
        if mat == 'a_hand' and side and h >= 3:
            # jointures de cuivre : deux fines lignes en travers des doigts
            j = (yy == h // 2)
            col = np.where(j[..., None], col * 0.45 + cuivre * 0.55, col)
    elif mat in ('a_lip', 'a_brow'):
        shade = np.ones((h, w))
    elif mat == 'a_eye':
        shade = np.ones((h, w))
        if f == 'north' and w >= 2:
            ix = w // 2
            iris = (np.abs(xx - ix + 0.5) <= max(0.6, w / 4))
            col = np.where(iris[..., None], np.array(IRIS, float), col)
            col = np.where((iris & (xx == ix) & (yy >= h // 2))[..., None], np.array((120, 70, 10), float), col)
            col = np.where((yy == 0)[..., None], np.array((40, 34, 40), float), col)
            lueur_masque = iris & ~((xx == ix) & (yy >= h // 2)) & (yy > 0)
    elif mat == 'a_hair':
        me = matieres._meches(w, h, rng, vertical=True, dens=0.55)
        shade = shade + me * 0.14
        if side:
            shade = shade + (0.1 - gy * 0.16)
            col = col + (np.clip(0.22 - np.abs(gy - 0.2), 0, 1) * 70)[..., None]
        else:
            # vu de dessus : les boucles en spirale des chignons
            r = np.sqrt((gx - 0.5) ** 2 + (gy - 0.5) ** 2)
            shade = shade + np.sin(r * 22 + np.arctan2(gy - 0.5, gx - 0.5) * 2) * 0.07
    elif mat in ('a_blouse', 'a_skirt'):
        plis = np.sin(xx * (0.9 if mat == 'a_blouse' else 0.6) + n1 * 4) * (0.06 if mat == 'a_blouse' else 0.09)
        shade = shade + plis - (gy * 0.07 if side else 0)
        if f == 'down':
            shade = shade - 0.15
    elif mat == 'a_lace':
        # dentelle sombre : festons (arcs empiles) dessines d'un fil clair, quelques jours
        fil = np.array(P['a_skirt'], float) * 0.45 + base * 0.55
        q = (xx if h >= w else yy).astype(float)
        t = (yy if h >= w else xx).astype(float)
        larg = float(min(w, h))
        ph = (t % 5.0) / 5.0
        arc = np.abs(q - (larg - 1) * (0.5 + 0.22 * np.cos(ph * np.pi * 2))) < 0.7
        jours = ((q + t) % 3 == 0) & ~arc & (noise2(w, h, c.seed + 2, 1.0) > 0.55)
        col = np.where(arc[..., None], fil, base)
        col = np.where(jours[..., None], base * 0.6 + fil * 0.4, col)
        if side and min(w, h) >= 4:
            # festons : le bas de la dentelle est decoupe en arrondis
            fes = (h - 1 - yy == 0) & ((xx % 3) == 1)
            alpha = np.where(fes, 0, 255)
        shade = 1.0 + (n1 - 0.5) * 0.08
    elif mat in ('a_leather', 'a_apron', 'a_col'):
        grain = noise2(w, h, c.seed * 5 + 2, 1.2)
        shade = shade + (grain - 0.5) * 0.12 + (0.06 - gy * 0.1 if side else 0)
        if min(w, h) >= 4 and mat != 'a_apron':
            # surpiqures claires le long des bords
            pq = (e == 1) & (((xx + yy) % 2) == 0)
            col = np.where(pq[..., None], base * 1.5 + 30, col)
        if mat == 'a_apron' and side and h >= 4:
            # ourlet de dentelle noire en bas du tablier
            bas = h - 1 - yy
            den = np.array((30, 26, 30), float)
            col = np.where((bas <= 1)[..., None], den, col)
            alpha = np.where((bas == 0) & ((xx % 3) == 1), 0, 255)
    elif mat == 'a_gear':
        relief, creux = _engrenages(w, h, c.seed * 3 + 7)
        laiton = base
        col = np.where(creux[..., None], cuivre * 0.55, laiton * (1.0 + (n1[..., None] - 0.5) * 0.2))
        col = np.where(relief[..., None], np.minimum(gold * 1.08, 255), col)
        # petites gemmes violettes et bleues sertis dans les rouages
        gm = (noise2(w, h, c.seed * 7 + 3, 1.0) > 0.86) & creux
        col = np.where(gm[..., None], np.array((170, 120, 220), float), col)
        shade = np.ones((h, w)) + (0.06 - gy * 0.1 if side else 0)
        if min(w, h) >= 4:
            col = np.where((e == 0)[..., None], cuivre * 0.8, col)
    elif mat == 'a_plate':
        # laiton cisele : volutes gravees continues, liseré dore, reflet en haut, ombre en bas
        if min(w, h) >= 4:
            vr = np.abs(np.sin(xx * 0.85 + np.sin(yy * 0.55 + c.seed * 0.7) * 2.4)) < 0.14
            vr &= (e >= 1)
            col = np.where(vr[..., None], col * 0.7, col)
            col = np.where((e == 0)[..., None], np.minimum(gold * 0.95 + 8, 255), col)
        shade = 1.0 + (n1 - 0.5) * 0.04 + (0.06 - gy * 0.2 if side else 0.06)
    elif mat == 'a_tube':
        shade = shade + (0.1 - gy * 0.12 if side else 0.05)
        col = np.where(((xx + yy) % 3 == 0)[..., None], col * 0.8, col)
    elif mat == 'a_gem':
        shade = np.ones((h, w))
        col = np.where(((xx == 0) & (yy == 0))[..., None], np.minimum(col + 60, 255), col)
        if min(w, h) >= 3:
            col = np.where((e == 0)[..., None], gold, col)
    elif mat == 'a_copper':
        shade = shade + (0.14 - gy * 0.22 if side else 0.08) + np.sin(xx * 0.7 + n1 * 3) * 0.05
        if min(w, h) >= 3:
            riv = (e == 0) & (((xx + yy) % 3) == 0)
            col = np.where(riv[..., None], gold, col)
    elif mat in ('a_gold', 'a_silver'):
        shade = shade + (0.18 - gy * 0.3 if side else 0.12)
        brille = noise2(w, h, c.seed + 6, 1.4) > 0.75
        col = np.where(brille[..., None], np.minimum(col * 1.18 + 10, 255), col)
    elif mat in ('a_iridium', 'a_dark'):
        # lame : arete claire au milieu, fil brillant, gouttiere doree (iridium) ou d'argent (sombre)
        L = h if h >= w else w
        t = yy if h >= w else xx
        q = xx if h >= w else yy
        mid = (w if h >= w else h) // 2
        shade = 1.0 + (0.12 - t / max(1, L - 1) * 0.12)
        fil = np.array(P['a_gold'] if mat == 'a_iridium' else P['a_silver'], float)
        if (w if h >= w else h) >= 2:
            col = np.where((q == mid)[..., None], fil, col)
        if mat == 'a_dark':
            col = np.where(((q == 0) | (q == (w if h >= w else h) - 1))[..., None], np.array(P['a_silver'], float) * 0.85, col)
    elif mat == 'a_core':
        coeur = noise2(w, h, c.seed * 3 + 7, 2)
        r = np.sqrt((gx - 0.5) ** 2 + (gy - 0.5) ** 2)
        col = col * (0.85 + 0.3 * coeur[..., None]) + (np.clip(0.4 - r, 0, 1) * 220)[..., None]
        shade = np.ones((h, w))
    elif mat == 'a_glass':
        shade = np.ones((h, w))
        reflet = (xx == yy) | (xx == yy + 1)
        col = np.where(reflet[..., None], np.minimum(col + 50, 255), col * 0.92)
        if min(w, h) >= 3:
            col = np.where((e == 0)[..., None], gold, col)
            lueur_masque = e > 0
    elif mat == 'a_rune':
        shade = np.ones((h, w))
        if min(w, h) >= 3:
            croix = (xx == w // 2) | (yy == h // 2) | (np.abs(xx - yy) == 0)
            col = np.where(croix[..., None], np.minimum(col * 1.1 + 30, 255), np.array(P['a_leather'], float))
            lueur_masque = croix

    col = np.clip(col * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if lum or lueur_masque is not None:
        m = np.ones((h, w), bool) if lueur_masque is None else lueur_masque
        g = glow[v:v + h, u:u + w]
        g[..., :3] = np.where(m[..., None], col, g[..., :3])
        g[..., 3] = np.where(m, 255, g[..., 3])


texture.paint_face = paint_face
