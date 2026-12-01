"""Matieres du clan des kobolds (canins des terres gelees) et de leurs betes du froid.

On garde le peintre des fennecs (fourrure f_fur..., cuir, os, bois, fer, oreilles) et celui des felins
(motifs d'espece qui suivent le corps : rayures, taches ; criniere c_mane) et on ajoute :
- k_pelt / k_pelt_dark : peaux de betes (yeti blanc, loup gris) en manteaux, longues meches, bord dechiquete ;
- k_ice / k_ice_glow : glace taillee (lames, cristaux), facettes claires ; la version « glow » luit dans le noir ;
- k_hide : peau tendue (boucliers, tambours) avec une griffe de guerre peinte ;
- k_paint : peinture de guerre bleue ; k_tooth : dents et crocs (ivoire jauni) ;
- k_horn : corne et bois de cerf (stries, bout plus fonce).
"""
import copy
import numpy as np
import chemins  # noqa: F401
import texture
import matieres  # noqa: F401  (installe le peintre des fennecs)
import matieres as MFen
import matieres_felins as MF   # (installe le peintre des felins par-dessus)
from texture import noise2

_suivant = texture.paint_face
SIDE = ('north', 'south', 'east', 'west')

# ------------------------------------------------------------------ pelages des kobolds
#   fourrure, dos, ventre, interieur d'oreille, bout (truffe, pointe), collerette, yeux
PELAGES = {
    'loup': ((124, 120, 118), (78, 76, 80), (214, 208, 198), (96, 76, 78), (34, 32, 36), (188, 184, 178), (120, 210, 255)),
    'neige': ((222, 222, 218), (176, 178, 184), (246, 246, 242), (150, 126, 128), (60, 60, 68), (244, 244, 240), (120, 230, 255)),
    'roux': ((176, 102, 58), (116, 62, 36), (232, 210, 186), (110, 70, 60), (40, 28, 24), (226, 206, 184), (255, 196, 80)),
    'suie': ((58, 56, 62), (32, 30, 36), (120, 116, 118), (60, 46, 50), (18, 18, 22), (96, 94, 100), (150, 220, 255)),
}
ORDRE = ['loup', 'neige', 'roux', 'suie']

# ------------------------------------------------------------------ smilodons (tigres a dents de sabre des glaciers)
#   fourrure, dos, ventre, oreille, bout, motif (taches / rayures), type de motif, yeux
SMILODONS = {
    'fauve': ((198, 160, 110), (150, 112, 70), (236, 222, 196), (170, 120, 100), (50, 36, 28), (150, 110, 70), None, (255, 200, 70)),
    'givre': ((170, 176, 184), (120, 126, 138), (230, 232, 236), (160, 130, 136), (40, 44, 52), (86, 92, 108), 'rayures', (130, 220, 255)),
    'blanc': ((232, 230, 224), (196, 194, 190), (250, 250, 246), (210, 160, 160), (60, 58, 62), (150, 146, 150), 'rayures', (140, 240, 255)),
    'suie': ((64, 58, 58), (38, 34, 36), (124, 114, 108), (96, 70, 70), (20, 18, 20), (30, 26, 28), None, (255, 140, 50)),
}
ORDRE_SMILODON = ['fauve', 'givre', 'blanc', 'suie']

# smilodon feroce : robes tachetees a grandes rosettes (le motif est agrandi, ECHELLE_MOTIF)
FEROCES = {
    'fauve': ((196, 150, 96), (140, 98, 58), (238, 226, 204), (160, 110, 90), (44, 30, 24), (92, 56, 30), 'rosettes', (255, 196, 60)),
    'givre': ((184, 182, 176), (128, 126, 124), (240, 240, 236), (150, 120, 120), (36, 36, 40), (70, 68, 72), 'rosettes', (140, 230, 255)),
    'neige': ((236, 232, 222), (204, 198, 186), (252, 250, 246), (200, 160, 156), (50, 46, 46), (120, 104, 90), 'taches', (150, 240, 255)),
    'cendre': ((96, 84, 76), (58, 50, 46), (170, 156, 142), (100, 76, 70), (22, 18, 18), (36, 28, 24), 'rayures', (255, 120, 40)),
}
ORDRE_FEROCE = ['fauve', 'givre', 'neige', 'cendre']

NOUVEAU = {
    'k_pelt': (232, 230, 224), 'k_pelt_dark': (108, 102, 100), 'k_ice': (170, 222, 244), 'k_ice_glow': (70, 170, 235),
    'k_hide': (200, 172, 132), 'k_paint': (60, 110, 200), 'k_tooth': (232, 220, 180), 'k_horn': (150, 126, 96),
}
texture.PAL.update(NOUVEAU)
texture.GLOW.update({'k_ice_glow'})
ETAT = {'pelage': 'loup', 'echelle_motif': 1.0}


def _commun():
    P = texture.PAL
    P['f_eye'] = (120, 215, 255)
    P['f_nose'] = (28, 24, 28)
    P['f_claw'] = (40, 36, 40)
    P['f_leather'] = (86, 60, 44)
    P['f_strap'] = (58, 40, 30)
    P['f_wrap'] = (150, 140, 124)
    P['f_bone'] = (222, 212, 186)
    P['f_wood'] = (96, 72, 52)
    P['f_rope'] = (150, 126, 92)
    P['f_iron'] = (72, 74, 82)
    P['f_ember'] = (80, 200, 255)       # braises froides : feu bleu des chamans
    P['f_glass'] = (150, 230, 255)
    P['f_bead'] = (40, 120, 170)
    P['f_feather'] = (40, 40, 48)
    # tissus (rares chez eux : surtout des peaux) : bleu nuit teint a la myrtille
    P['f_cloth'] = P['f_cloth_torn'] = (48, 62, 96)
    P['f_cloth_dark'] = (30, 38, 62)
    P['f_veil'] = (190, 186, 176)
    # le peintre des felins (metal, criniere) en style « fer noirci »
    MF.ETAT['cour'] = 'onyx'
    MF.MOTIF['type'] = None
    for k, v in MF.COURS['onyx'].items():
        P[k] = v
    P['c_metal'], P['c_metal2'] = (82, 86, 96), (52, 54, 62)
    P['c_trim'] = (150, 120, 84)
    P['c_gem'] = (120, 230, 255)
    MFen.ETAT['pelage'] = 'cendre'


def variante(pelage):
    """Pelage d'un kobold."""
    _commun()
    ETAT['echelle_motif'] = 1.0
    fur, dos, ventre, oreille, bout, coll, yeux = PELAGES[pelage]
    P = texture.PAL
    P['f_fur'], P['f_fur_dark'], P['f_fur_light'] = fur, dos, ventre
    P['f_ear_in'], P['f_tip'] = oreille, bout
    P['f_mark'] = tuple(int(x * 0.5) for x in dos)
    P['c_mane'] = P['c_mane_tuft'] = coll
    P['c_ear'] = fur
    P['f_eye'] = yeux
    ETAT['pelage'] = pelage


def variante_smilodon(robe, feroce=False):
    _commun()
    ETAT['echelle_motif'] = 2.6 if feroce else 1.0
    fur, dos, ventre, oreille, bout, motif, typ, yeux = (FEROCES if feroce else SMILODONS)[robe]
    P = texture.PAL
    P['f_fur'], P['f_fur_dark'], P['f_fur_light'] = fur, dos, ventre
    P['f_ear_in'], P['f_tip'] = oreille, bout
    P['f_mark'] = motif
    P['c_mane'] = P['c_mane_tuft'] = ventre
    P['c_ear'] = fur
    P['f_eye'] = yeux
    MF.MOTIF['type'] = typ
    # « albatre » : motif bien marque, pas de reflet satine ; « onyx » pour la robe de suie (taches fantomes)
    MF.ETAT['cour'] = 'onyx' if robe in ('suie', 'cendre') else 'albatre'
    ETAT['pelage'] = robe


def _bord(w, h):
    yy, xx = np.mgrid[0:h, 0:w]
    return np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))


def paint_face(img, glow, c, f, u, v, w, h):
    mat = c.mat
    if mat in ('f_fur', 'f_fur_dark', 'f_fur_light', 'f_tip') and ETAT['echelle_motif'] != 1.0:
        # grande bete : motif agrandi (on peint avec un cube ramene a plus petite echelle)
        e = ETAT['echelle_motif']
        c2 = copy.copy(c)
        c2.origin = [x / e for x in c.origin]
        c2.size = [x / e for x in c.size]
        c2.pivot = [x / e for x in c.pivot] if c.pivot else c.pivot
        return _suivant(img, glow, c2, f, u, v, w, h)
    if mat not in NOUVEAU:
        # les metaux des felins prennent le style d'Onyx (fer noirci) : on remet la cour juste pour eux
        if mat.startswith('c_') and MF.ETAT['cour'] != 'onyx':
            cour = MF.ETAT['cour']
            MF.ETAT['cour'] = 'onyx'
            _suivant(img, glow, c, f, u, v, w, h)
            MF.ETAT['cour'] = cour
            return
        return _suivant(img, glow, c, f, u, v, w, h)
    P = texture.PAL
    rng = np.random.RandomState((c.seed * 11 + sum(ord(x) for x in f) * 7) % 2**31)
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

    if mat in ('k_pelt', 'k_pelt_dark'):
        # peau de bete : longues meches qui tombent, racines plus sombres, bord du bas dechiquete
        me = MFen._meches(w, h, rng, vertical=side, dens=0.55)
        shade = shade + me * 0.16
        if side:
            shade = shade + (0.08 - gy * 0.18)
            if h >= 3:
                fl = MFen._flammes(w, h, c.seed, max(3, w // 2), haut=0.4, larg=0.22)
                alpha = np.where((gy > 0.68) & (fl < 0.2), 0, 255)
        if mat == 'k_pelt':
            # quelques meches grises dans le blanc du yeti
            gris = noise2(w, h, c.seed * 7 + 3, 3.5) > 0.88
            col = np.where(gris[..., None], col * 0.82, col)
    elif mat in ('k_ice', 'k_ice_glow'):
        # glace taillee : facettes en diagonale, coeur plus profond, aretes blanches
        fac = ((xx * 0.7 + yy) // max(2, min(w, h) // 2)) % 2
        shade = shade + fac * 0.1 + (0.12 - gy * 0.2 if side else 0.1)
        coeur = np.clip(1 - e / max(1.0, min(w, h) / 2), 0, 1)
        col = col * (0.78 + 0.3 * coeur[..., None])
        col = np.where((e == 0)[..., None], np.minimum(col * 1.25 + 40, 255), col)
        bulle = noise2(w, h, c.seed * 5 + 7, 1.5) > 0.86
        col = np.where(bulle[..., None], np.minimum(col + 50, 255), col)
        lum = mat == 'k_ice_glow'
    elif mat == 'k_hide':
        # peau tendue : taches, coutures au bord, une griffe de guerre bleue au milieu des grandes faces
        tache = noise2(w, h, c.seed * 3 + 2, 3) > 0.7
        col = np.where(tache[..., None], col * 0.86, col)
        if min(w, h) > 4:
            col = np.where(((e == 0) | ((e == 1) & ((xx + yy) % 2 == 0)))[..., None], np.array(P['f_strap'], float), col)
        if f in ('north', 'south') and w >= 6 and h >= 6:
            cx, cy = (w - 1) / 2, (h - 1) / 2
            m = np.zeros((h, w), bool)
            for k in (-1, 0, 1):
                m |= (np.abs((xx - cx - k * w * 0.18) + (yy - cy) * 0.35) < max(0.6, w * 0.05)) & (np.abs(yy - cy) < h * 0.3)
            col = np.where(m[..., None], np.array(P['k_paint'], float), col)
    elif mat == 'k_paint':
        shade = 1 + (n1 - 0.5) * 0.2
    elif mat == 'k_tooth':
        if side:
            shade = shade + (0.1 - gy * 0.25)
        tache = noise2(w, h, c.seed * 3 + 5, 2) > 0.76
        col = np.where(tache[..., None], col * 0.85, col)
    elif mat == 'k_horn':
        stries = (yy % 2 == 0) if side else (xx % 2 == 0)
        col = np.where(stries[..., None], col * 0.88, col)
        shade = shade - (gy * 0.2 if side else 0)

    col = np.clip(col * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if lum:
        glow[v:v + h, u:u + w, :3] = col
        glow[v:v + h, u:u + w, 3] = 255


texture.paint_face = paint_face
