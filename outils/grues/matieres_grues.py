"""Matieres du peuple des Grues de lumiere (les Gruides).

On garde les tissus, galons, metaux et gemmes des felins (style « Albatre » : blanc, or, soleil brode)
et on ajoute les plumes :
- p_plume / p_plume2 / p_ventre : plumage du corps, en ecailles de plumes arrondies ;
- p_remige : grande plume de vol en METAL PRECIEUX (cuivre, argent ou or selon le rang), decoupee en plume ;
- p_couverte : petites plumes de metal en ecailles (epaules, ailes) ;
- p_aigrette : plume fine et ajouree (aigrettes du heron, voiles du flamant) ;
- p_soie : soies dorees de la couronne de la grue royale ;
- p_peau, p_rouge, p_bec, p_bec_bout, p_patte, p_oeil (lumineux).
"""
import numpy as np
import chemins  # noqa: F401
import texture
from texture import noise2
import matieres_felins as MF

_felin_paint = MF.paint_face
SIDE = ('north', 'south', 'east', 'west')

# ------------------------------------------------------------------ especes : couleurs naturelles
#   plume, plume2 (taches naturelles), ventre, peau nue, bec, bout du bec, pattes, rouge (calotte, caroncules)
ESPECES_COUL = {
    'heron': ((240, 240, 236), (34, 34, 40), (250, 250, 248), (190, 200, 120), (236, 196, 60), (200, 150, 40), (40, 40, 44), (190, 40, 40)),
    'ibis': ((238, 236, 230), (30, 28, 34), (248, 246, 240), (34, 30, 36), (40, 36, 40), (24, 22, 26), (36, 34, 38), (190, 40, 40)),
    'cigogne': ((242, 242, 240), (30, 30, 34), (252, 252, 250), (210, 90, 70), (214, 54, 42), (190, 40, 34), (214, 70, 56), (190, 40, 40)),
    'flamant': ((246, 178, 176), (232, 120, 128), (250, 206, 200), (240, 200, 196), (244, 214, 206), (30, 26, 30), (236, 140, 150), (226, 70, 90)),
    'grue_couronnee': ((214, 216, 222), (30, 30, 36), (236, 236, 238), (246, 246, 244), (40, 40, 46), (30, 30, 34), (40, 40, 44), (214, 50, 50)),
    'grue': ((246, 246, 244), (34, 34, 40), (252, 252, 252), (60, 60, 64), (196, 200, 170), (150, 160, 130), (44, 44, 48), (216, 40, 40)),
}
# 4 plumages par rang : teinte posee sur le blanc (le flamant a ses propres roses)
PLUMAGES = ['neige', 'ivoire', 'perle', 'aurore']
TEINTES = {'neige': (1.0, 1.0, 1.0), 'ivoire': (1.0, 0.96, 0.86), 'perle': (0.9, 0.93, 0.98), 'aurore': (1.0, 0.93, 0.9)}
ROSES = {'neige': (250, 214, 210), 'ivoire': (246, 178, 176), 'perle': (238, 150, 160), 'aurore': (246, 140, 120)}

# ------------------------------------------------------------------ rangs : le metal des plumes dit la place dans la societe
METAUX = {
    #        plume de metal,  galon,          metal d'armure,  tissu secondaire
    'cuivre': ((206, 118, 66), (214, 146, 84), (190, 112, 66), (150, 74, 48)),
    'argent': ((214, 220, 232), (226, 230, 240), (200, 208, 222), (120, 146, 196)),
    'or': ((244, 198, 82), (236, 188, 82), (238, 196, 96), (236, 214, 156)),
}

NOUVEAU = {
    'p_plume': (240, 240, 236), 'p_plume2': (34, 34, 40), 'p_ventre': (250, 250, 248), 'p_peau': (40, 40, 40),
    'p_rouge': (200, 40, 40), 'p_bec': (236, 196, 60), 'p_bec_bout': (200, 150, 40), 'p_patte': (40, 40, 44),
    'p_oeil': (255, 214, 90), 'p_remige': (244, 198, 82), 'p_couverte': (244, 198, 82), 'p_aigrette': (250, 250, 250),
    'p_soie': (236, 196, 110), 'p_halo': (255, 230, 150),
}
texture.PAL.update(NOUVEAU)
texture.GLOW.update({'p_oeil', 'p_halo'})
ETAT = {'espece': 'heron', 'metal': 'or', 'plumage': 'neige'}


def _teinte(c, t):
    return tuple(min(255, int(round(x * k))) for x, k in zip(c, t))


def variante(espece, metal, plumage):
    """Prepare la palette : plumage de l'espece, teinte, metal du rang ; tissus blancs et galons du metal."""
    MF.variante('albatre', 'neige')
    plume, plume2, ventre, peau, bec, bout, patte, rouge = ESPECES_COUL[espece]
    t = TEINTES[plumage]
    if espece == 'flamant':
        plume = ROSES[plumage]
        ventre = tuple(min(255, int(x * 0.5 + 255 * 0.5)) for x in plume)
        plume2 = tuple(int(x * 0.9) for x in (plume[0], plume[1] * 0.7, plume[2] * 0.75))
    else:
        plume, ventre = _teinte(plume, t), _teinte(ventre, t)
    P = texture.PAL
    P.update({'p_plume': plume, 'p_plume2': plume2, 'p_ventre': ventre, 'p_peau': peau, 'p_bec': bec, 'p_bec_bout': bout,
              'p_patte': patte, 'p_rouge': rouge, 'p_aigrette': _teinte((252, 252, 250), t) if espece != 'flamant' else ventre})
    pm, galon, arm, tissu2 = METAUX[metal]
    P['p_remige'] = P['p_couverte'] = pm
    P['c_trim'] = galon
    P['c_metal'] = arm
    P['c_metal2'] = tuple(int(x * 0.8) for x in arm)
    P['c_chain'] = tuple(int(x * 0.85) for x in arm)
    blanc = _teinte((246, 244, 238), t)
    P['c_cloth'] = P['c_tabard'] = P['c_cape'] = P['c_robe'] = P['c_lace'] = blanc
    P['c_cloth2'] = tissu2
    P['f_cloth'] = P['f_cloth_torn'] = tissu2
    P['c_gem'] = (255, 232, 140)
    P['p_oeil'] = (255, 220, 110)
    P['p_halo'] = (255, 236, 170) if metal != 'argent' else (230, 240, 255)
    P['f_wood'] = (236, 226, 204)
    P['f_leather'] = (150, 108, 70)
    ETAT.update(espece=espece, metal=metal, plumage=plumage)


def _bord(w, h):
    yy, xx = np.mgrid[0:h, 0:w]
    return np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))


def _sens(c, f, w, h):
    """Le long axe de la face est-il vertical dans la texture ?"""
    return h >= w


def _forme_plume(w, h, vertical, pointe=True):
    """Masque d'une plume : base etroite, large aux deux tiers, bout pointu ou arrondi. Rachis au milieu."""
    yy, xx = np.mgrid[0:h, 0:w]
    if vertical:
        t = 1 - (yy + 0.5) / h          # 0 en bas (base), 1 en haut (pointe)
        x = (xx + 0.5) / w * 2 - 1
        rach = np.abs(xx + 0.5 - w / 2) < max(0.5, w * 0.06)
    else:
        t = (xx + 0.5) / w
        x = (yy + 0.5) / h * 2 - 1
        rach = np.abs(yy + 0.5 - h / 2) < max(0.5, h * 0.06)
    prof = np.clip(0.35 + 0.65 * np.sin(np.clip(t, 0, 1) * np.pi * 0.92) ** 0.6, 0, 1)
    if pointe:
        prof = prof * np.clip((1.0 - t) * 4.0, 0, 1) ** 0.5
    masque = np.abs(x) <= prof
    return masque, rach, t, x


def _metal(col, gy, gx, seed, w, h):
    """Eclat metallique : bande de lumiere en diagonale, ombre en bas."""
    eclat = np.clip(1 - np.abs((gx * 0.6 + gy) - 0.45) * 3.2, 0, 1)
    n = noise2(w, h, seed, 3)
    return col * (0.72 + 0.28 * (1 - gy))[..., None] + eclat[..., None] * 70 + (n[..., None] - 0.5) * 12


def paint_face(img, glow, c, f, u, v, w, h):
    mat = c.mat
    if mat not in NOUVEAU:
        return _felin_paint(img, glow, c, f, u, v, w, h)
    P = texture.PAL
    base = np.array(P[mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    gy = yy / max(1, h - 1)
    gx = xx / max(1, w - 1)
    n1 = noise2(w, h, c.seed * 13 + 1, 5)
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    shade = 1.0 + (n1 - 0.5) * 0.06
    side = f in SIDE
    lum = False
    e = _bord(w, h)

    if mat in ('p_plume', 'p_plume2', 'p_ventre'):
        # ecailles de plumes : rangees decalees, chaque plume a un bord bas arrondi plus sombre
        pas = 3
        ry = yy % pas
        dec = ((yy // pas) % 2) * (pas // 2 + 0.5)
        cx = ((xx + dec) % pas) - (pas - 1) / 2
        bord = (ry == pas - 1) & (np.abs(cx) < 1.2) if side else np.zeros((h, w), bool)
        shade = shade + (0.06 - gy * 0.1 if side else (0.05 if f == 'up' else -0.1))
        col = np.where(bord[..., None], col * 0.86, col)
        reflet = (ry == 0) & (np.abs(cx) < 0.6) if side else np.zeros((h, w), bool)
        col = np.where(reflet[..., None], np.minimum(col * 1.05 + 6, 255), col)
    elif mat in ('p_remige', 'p_couverte'):
        if mat == 'p_remige' and side and max(w, h) >= 4 and min(w, h) >= 2:
            vert = _sens(c, f, w, h)
            masque, rach, t, x = _forme_plume(w, h, vert)
            alpha = np.where(masque, 255, 0)
            col = _metal(col, gy, gx, c.seed * 7 + 3, w, h)
            # barbes : fines stries obliques, rachis brillant, liseré sombre
            stries = ((((yy if not vert else xx) * 2 + (xx if not vert else yy)) % 3) == 0)
            col = np.where(stries[..., None], col * 0.9, col)
            col = np.where(rach[..., None], np.minimum(col * 1.15 + 30, 255), col)
            bordp = masque & (np.abs(x) > 0.0)
            prof_lim = np.abs(x) >= np.maximum(0, np.abs(x).max() - 0.3)
            col = np.where((bordp & prof_lim)[..., None], col * 0.75, col)
        elif mat == 'p_couverte' and side:
            # petites plumes de metal en ecailles, bouts arrondis
            pas = 4
            ry = yy % pas
            dec = ((yy // pas) % 2) * 2
            cx = ((xx + dec) % pas) - 1.5
            rond = (ry == pas - 1) & (np.abs(cx) > 1.0)
            col = _metal(col, gy, gx, c.seed * 5 + 1, w, h)
            col = np.where((ry == pas - 1)[..., None], col * 0.7, col)
            col = np.where((ry == 0)[..., None], np.minimum(col * 1.12 + 20, 255), col)
            if h >= 4:
                alpha = np.where(rond & (yy == h - 1), 0, 255)
        else:
            col = _metal(col, gy, gx, c.seed * 5 + 1, w, h)
            col = col * (1.08 if f == 'up' else 0.86)
    elif mat == 'p_aigrette':
        # plume fine et ajouree : filaments qui partent du rachis
        vert = _sens(c, f, w, h)
        if side and max(w, h) >= 4:
            masque, rach, t, x = _forme_plume(w, h, vert, pointe=False)
            fil = ((xx + yy) % 2 == 0) if vert else ((xx + yy) % 2 == 0)
            dents = noise2(w, h, c.seed * 3 + 9, 1.5) > 0.35
            alpha = np.where(masque & (fil | rach) & (dents | rach), 255, 0)
            col = col * (0.9 + 0.1 * (1 - np.abs(x)))[..., None]
        shade = shade + 0.04
    elif mat == 'p_soie':
        # soies dorees de la couronne : fines tiges qui finissent en pinceau
        if side and max(w, h) >= 3:
            fil = (xx % 2 == 0) if h >= w else (yy % 2 == 0)
            alpha = np.where(fil | (gy < 0.25 if h >= w else gx > 0.75), 255, 0)
        col = col * (1.1 - gy * 0.3)[..., None] if h >= w else col
        bout = (gy < 0.2) if h >= w else (gx > 0.8)
        col = np.where(bout[..., None], np.array([40, 34, 30.0]), col)
    elif mat == 'p_patte':
        # ecailles de la patte : anneaux
        an = (yy % 2 == 0) if (side and h > w) else (xx % 2 == 0)
        col = np.where(an[..., None], col * 0.82, col * 1.05)
    elif mat in ('p_bec', 'p_bec_bout'):
        shade = shade + (0.12 - gy * 0.22 if side else 0.05)
        brille = (yy == 0) & side
        col = np.where(brille[..., None], np.minimum(col * 1.2 + 20, 255), col)
    elif mat == 'p_peau':
        rides = noise2(w, h, c.seed * 3 + 2, 2) > 0.7
        col = np.where(rides[..., None], col * 0.85, col)
    elif mat == 'p_rouge':
        grain = ((xx + yy) % 2 == 0)
        col = np.where(grain[..., None], col * 0.9, col * 1.05)
    elif mat == 'p_oeil':
        lum = True
        col = col * (0.85 + 0.25 * (1 - gy))[..., None]
        if w >= 2 and h >= 2:
            col[h // 2, w // 2] = np.array([40, 26, 10.0])
    elif mat == 'p_halo':
        lum = True
        coeur = noise2(w, h, c.seed * 3 + 7, 2)
        col = col * (0.8 + 0.3 * coeur[..., None])

    col = np.clip(col * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if lum:
        glow[v:v + h, u:u + w, :3] = col
        glow[v:v + h, u:u + w, 3] = alpha


texture.paint_face = paint_face
