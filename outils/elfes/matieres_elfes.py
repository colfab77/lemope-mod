"""Matieres des elfes de la Sylve (et de leurs biches).

On s'appuie sur le peintre des cours felines (metal d'argent a filets d'or, galons, gemmes lumineuses, tissus)
et sur celui des fennecs (cuir, bois, corde). On ajoute :
- e_skin : la peau (lisse, joues et arete du nez un peu plus chaudes) ;
- e_hair : les cheveux (longues meches, pointes decoupees) ;
- e_leaf / e_leaf2 : des feuilles decoupees (nervure, dentelure) pour les capes, epaulieres, couronnes ;
- e_bark : l'ecorce (armures, bouclier) ; e_vwood : le bois vivant poli (arcs, batons, lances) ;
- e_cloth / e_cloth2 : etoffes elfiques brodees de rinceaux ; e_flower : petales ; e_bloom : fleur lumineuse ;
- e_antler : bois de cerf ; e_moss : mousse.

Les 4 pelages d'un elfe sont les 4 SAISONS de la Sylve : printemps, ete, automne, hiver.
Chaque saison change les feuilles, les etoffes, les fleurs, la peau et les cheveux.
"""
import numpy as np
import chemins  # noqa: F401
import texture
import matieres_felins as MF
import matieres
from texture import noise2

_peintre_felins = texture.paint_face
SIDE = ('north', 'south', 'east', 'west')

#   peau, cheveux, feuille, feuille 2, etoffe, etoffe 2, fleur, lueur (yeux, fleurs magiques), galon
SAISONS = {
    'printemps': dict(peau=(238, 214, 192), cheveux=(236, 222, 160), feuille=(120, 196, 84), feuille2=(178, 222, 110),
                      etoffe=(232, 240, 222), etoffe2=(86, 150, 92), fleur=(250, 170, 200), lueur=(170, 255, 170), galon=(222, 196, 120)),
    'ete': dict(peau=(214, 172, 136), cheveux=(96, 62, 40), feuille=(50, 124, 58), feuille2=(92, 160, 62),
                etoffe=(44, 96, 62), etoffe2=(226, 204, 140), fleur=(255, 236, 120), lueur=(250, 240, 120), galon=(226, 184, 90)),
    'automne': dict(peau=(232, 196, 166), cheveux=(176, 70, 34), feuille=(206, 108, 40), feuille2=(230, 168, 58),
                    etoffe=(120, 40, 36), etoffe2=(222, 170, 80), fleur=(240, 120, 60), lueur=(255, 170, 80), galon=(212, 156, 70)),
    'hiver': dict(peau=(226, 230, 238), cheveux=(236, 240, 250), feuille=(150, 196, 206), feuille2=(220, 236, 242),
                  etoffe=(238, 242, 248), etoffe2=(70, 96, 140), fleur=(200, 230, 255), lueur=(150, 230, 255), galon=(200, 210, 226)),
}
ORDRE = ['printemps', 'ete', 'automne', 'hiver']

# robes des biches : (pelage, dos, ventre/taches, sabot, museau, yeux)
ROBES = {
    'fauve': ((190, 128, 76), (150, 96, 56), (248, 238, 222), (56, 44, 40), (52, 40, 38), (40, 30, 24)),
    'rousse': ((186, 92, 52), (140, 64, 38), (250, 232, 214), (60, 40, 34), (48, 34, 30), (40, 28, 20)),
    'cendree': ((150, 140, 132), (112, 104, 100), (236, 234, 230), (50, 46, 48), (40, 36, 38), (30, 30, 34)),
    'blanche': ((240, 238, 232), (214, 210, 204), (255, 255, 252), (120, 110, 104), (180, 150, 150), (60, 90, 110)),
}
ORDRE_BICHE = ['fauve', 'rousse', 'cendree', 'blanche']

NOUVEAU = {
    'e_skin': (238, 214, 192), 'e_hair': (236, 222, 160), 'e_leaf': (120, 196, 84), 'e_leaf2': (178, 222, 110),
    'e_bark': (98, 76, 56), 'e_vwood': (196, 160, 110), 'e_cloth': (232, 240, 222), 'e_cloth2': (86, 150, 92),
    'e_flower': (250, 170, 200), 'e_bloom': (170, 255, 170), 'e_antler': (214, 196, 160), 'e_moss': (96, 140, 60),
    'e_lip': (200, 140, 130), 'e_eye': (250, 250, 246), 'e_brow': (180, 160, 110),
}
texture.PAL.update(NOUVEAU)
texture.GLOW.update({'e_bloom'})
ETAT = {'saison': 'printemps'}


def _melange(a, b, t):
    return tuple(int(x * (1 - t) + y * t) for x, y in zip(a, b))


def variante(saison):
    S = SAISONS[saison]
    MF.variante('albatre', 'neige')   # metal d'argent a filets d'or, tissus clairs
    P = texture.PAL
    P['e_skin'] = S['peau']
    P['e_lip'] = _melange(S['peau'], (190, 90, 90), 0.35)
    P['e_hair'] = S['cheveux']
    P['e_brow'] = _melange(S['cheveux'], (60, 40, 30), 0.25)
    P['e_leaf'], P['e_leaf2'] = S['feuille'], S['feuille2']
    P['e_cloth'], P['e_cloth2'] = S['etoffe'], S['etoffe2']
    P['e_flower'] = S['fleur']
    P['e_bloom'] = S['lueur']
    P['e_moss'] = _melange(S['feuille'], (60, 80, 40), 0.45)
    P['e_bark'] = (98, 76, 56) if saison != 'hiver' else (120, 110, 104)
    P['e_vwood'] = (196, 160, 110) if saison != 'hiver' else (214, 204, 190)
    P['c_trim'] = S['galon']
    P['c_metal'] = (206, 214, 206)
    P['c_metal2'] = (150, 166, 150)
    P['c_gem'] = S['lueur']
    P['f_eye'] = S['lueur']
    P['f_leather'] = (110, 80, 50)
    P['f_strap'] = (84, 60, 38)
    ETAT['saison'] = saison


def variante_biche(robe):
    fur, dos, clair, sabot, museau, yeux = ROBES[robe]
    MF.variante('albatre', 'neige')
    P = texture.PAL
    P['f_fur'], P['f_fur_dark'], P['f_fur_light'] = fur, dos, clair
    P['f_tip'], P['f_nose'] = sabot, museau
    P['f_ear_in'] = (220, 170, 160)
    P['f_mark'] = clair
    P['c_ear'] = fur
    P['f_eye'] = (170, 255, 170)
    P['f_claw'] = sabot
    P['f_leather'] = (110, 80, 50)
    P['f_strap'] = (84, 60, 38)
    ETAT['robe'] = robe
    MF.MOTIF['type'] = None


# ------------------------------------------------------------------ peinture
def _bord(w, h):
    yy, xx = np.mgrid[0:h, 0:w]
    return np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))


def _feuilles(w, h, seed, haut=True):
    """Masque de feuilles en ecailles (pointes vers le bas) : alpha 0/1 et nervures."""
    yy, xx = np.mgrid[0:h, 0:w]
    pas = 3
    col = (xx // pas)
    dec = (col % 2) * (pas // 2 + 1)
    ly = (yy + dec) % (pas + 2)
    lx = (xx % pas) - (pas - 1) / 2
    # chaque feuille : losange allonge
    forme = np.abs(lx) / (pas / 2) + np.abs(ly - (pas + 1) / 2) / ((pas + 2) / 2) < 1.15
    nerv = (np.abs(lx) < 0.6) & forme
    return forme, nerv


def paint_face(img, glow, c, f, u, v, w, h):
    mat = c.mat
    if mat not in NOUVEAU:
        return _peintre_felins(img, glow, c, f, u, v, w, h)
    P = texture.PAL
    rng = np.random.RandomState((c.seed * 7 + sum(ord(x) for x in f) * 13) % 2**31)
    base = np.array(P[mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    gy = yy / max(1, h - 1)
    n1 = noise2(w, h, c.seed * 13 + 1, 5)
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    shade = 1.0 + (n1 - 0.5) * 0.06
    side = f in SIDE
    lum = False
    e = _bord(w, h)
    galon = np.array(P['c_trim'], float)

    if mat == 'e_skin':
        shade = 1.0 + (n1 - 0.5) * 0.03
        if side:
            shade = shade + (0.05 - gy * 0.08)
        elif f == 'down':
            shade = shade - 0.12
    elif mat in ('e_lip', 'e_brow'):
        shade = np.ones((h, w))
    elif mat == 'e_eye':
        # oeil en amande : blanc, grand iris couleur de saison, pupille sombre, cil sombre en haut
        shade = np.ones((h, w))
        iris = np.array(P['f_eye'], float) * 0.75
        if f == 'north' and w >= 3:
            ix = w // 2
            col = np.where((np.abs(xx - ix) <= max(1, w // 4))[..., None], iris, col)
            col = np.where(((xx == ix) & (yy >= h // 2))[..., None], iris * 0.3, col)
            col = np.where((yy == 0)[..., None], np.array(P['e_brow'], float) * 0.6, col)
    elif mat == 'e_hair':
        me = matieres._meches(w, h, rng, vertical=True, dens=0.6)
        shade = shade + me * 0.16
        if side:
            shade = shade + (0.12 - gy * 0.2)
            # reflet de soie en haut
            col = col + (np.clip(0.25 - np.abs(gy - 0.18), 0, 1) * 60)[..., None]
            if h >= 4:
                fl = matieres._flammes(w, h, c.seed, max(2, w // 2), haut=0.25, larg=0.3)
                alpha = np.where((gy > 0.82) & (fl < 0.2), 0, 255)
    elif mat in ('e_leaf', 'e_leaf2'):
        forme, nerv = _feuilles(w, h, c.seed)
        autre = np.array(P['e_leaf2' if mat == 'e_leaf' else 'e_leaf'], float)
        tache = noise2(w, h, c.seed * 5 + 3, 2.0) > 0.62
        col = np.where(tache[..., None], col * 0.6 + autre * 0.4, col)
        col = np.where(nerv[..., None], col * 1.25 + 12, col)
        shade = shade + (n1 - 0.5) * 0.1
        if side:
            shade = shade + (0.08 - gy * 0.14)
            if h >= 3 and w >= 3:
                # bas decoupe en pointes de feuilles
                dent = (np.abs(((xx % 3) - 1)) + (h - 1 - yy)) < 1.2
                alpha = np.where((h - 1 - yy < 1) & ~dent, 0, 255)
                alpha = np.where(forme | (yy < h - 2), alpha, 0)
    elif mat == 'e_bark':
        # ecorce : sillons verticaux sombres, plaques, mousse au bas
        sill = np.sin(xx * 1.3 + noise2(w, h, c.seed + 9, 1.0) * 2.5) > 0.6
        col = np.where(sill[..., None], col * 0.62, col * 1.06)
        if side:
            shade = shade + (0.1 - gy * 0.12)
            mousse = (noise2(w, h, c.seed * 3 + 1, 2.2) > 0.7) & (gy > 0.82)
            col = np.where(mousse[..., None], np.array(P['e_moss'], float), col)
        if min(w, h) >= 5:
            col = np.where((e == 0)[..., None], col * 0.6 + galon * 0.4, col)
    elif mat == 'e_vwood':
        # bois vivant poli : fil du bois clair, veinures dorees, une feuille de temps en temps
        fil = np.sin((yy if h >= w else xx) * 0.9 + n1 * 6) * 0.07
        shade = shade + fil + (0.08 - gy * 0.1 if side else 0)
        veine = noise2(w, h, c.seed * 7 + 5, 1.2) > 0.82
        col = np.where(veine[..., None], col * 0.7 + galon * 0.3, col)
    elif mat in ('e_cloth', 'e_cloth2'):
        plis = np.sin(xx * 0.8 + n1 * 4) * 0.08
        shade = shade + plis - (gy * 0.06 if side else 0)
        if side and h >= 6 and w >= 3:
            # liseres dores et rinceaux (vrilles) en bas
            bas = h - 1 - yy
            col = np.where((bas == 1)[..., None], galon, col)
            vr = (bas >= 2) & (bas <= 4) & (np.abs(np.sin(xx * 1.1) * 1.2 + 3 - bas) < 0.6)
            col = np.where(vr[..., None], galon * 0.95, col)
            bordv = (xx == 0) | (xx == w - 1)
            col = np.where(bordv[..., None] & (mat == 'e_cloth'), galon * 0.9, col)
    elif mat == 'e_flower':
        # petales : corolles a coeur dore, fond decoupe
        cx = (xx % 3 == 1) & (yy % 3 == 1)
        alpha = np.where(((xx + yy) % 3 == 0) & ~cx & (w >= 3) & (h >= 3), 0, 255)
        col = np.where(cx[..., None], galon * 1.1, col)
        shade = shade + (n1 - 0.5) * 0.1
    elif mat == 'e_bloom':
        lum = True
        coeur = noise2(w, h, c.seed * 3 + 7, 2)
        col = col * (0.8 + 0.35 * coeur[..., None])
        if w >= 2 and h >= 2:
            col[h // 2, w // 2] = np.minimum(col[h // 2, w // 2] * 0.5 + 200, 255)
    elif mat == 'e_antler':
        shade = shade + (0.12 - gy * 0.24 if side else 0.05)
        perle = noise2(w, h, c.seed + 4, 1.0) > 0.7
        col = np.where(perle[..., None], col * 0.82, col)
    elif mat == 'e_moss':
        me = matieres._meches(w, h, rng, vertical=True, dens=0.5)
        shade = shade + me * 0.18
        if side and h >= 3:
            fl = matieres._flammes(w, h, c.seed, max(2, w // 2), haut=0.3, larg=0.3)
            alpha = np.where((gy > 0.75) & (fl < 0.2), 0, 255)

    col = np.clip(col * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if lum:
        glow[v:v + h, u:u + w, :3] = col
        glow[v:v + h, u:u + w, 3] = 255


texture.paint_face = paint_face
