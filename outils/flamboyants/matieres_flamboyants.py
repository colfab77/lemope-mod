"""Matieres du peuple des Flamboyants (oiseaux de feu : cardinal, coq-de-roche, oiseaux de paradis).

Toutes les matieres du peuple commencent par « v_ ». Les autres (cuir, bois des fennecs) passent
au peintre des felins / fennecs.
- plumages en ecailles (rangs de plumes arrondies qui se chevauchent), du dos au ventre ;
- plumes plates decoupees (huppes, remiges, rectrices) : rachis clair au milieu, barbes en biais,
  bord dentele, bandes et ocelles ;
- tissus de bal : volants a pois (lunares) a ourlet festonne et liseré, satin, velours noir, dentelle
  noire (mantille), franges de chale, broderies d'or ;
- iris (plastron chatoyant des paradisiers : turquoise, vert, or), gemmes de braise, yeux d'or.
"""
import numpy as np
import chemins  # noqa: F401
import texture
import matieres  # noqa: F401  (peintre des fennecs)
import matieres_felins  # noqa: F401  (peintre des felins, qui renvoie aux fennecs)
from texture import noise2

_avant = texture.paint_face
SIDE = ('north', 'south', 'east', 'west')

# ------------------------------------------------------------------ couleurs par defaut (remplacees par variante())
DEFAUT = {
    'v_plume': (200, 30, 36), 'v_plume2': (140, 18, 26), 'v_plume3': (226, 70, 60), 'v_masque': (20, 14, 16),
    'v_bec': (236, 96, 60), 'v_bec2': (200, 70, 46), 'v_patte': (120, 84, 80), 'v_ongle': (40, 30, 30),
    'v_oeil': (255, 196, 60), 'v_huppe': (210, 34, 40), 'v_remige': (150, 20, 28), 'v_rectrice': (170, 24, 30),
    'v_rectrice2': (255, 150, 50), 'v_fil': (24, 20, 22), 'v_disque': (60, 200, 170),
    'v_volant': (196, 24, 34), 'v_volant2': (24, 18, 22), 'v_tissu': (180, 20, 30), 'v_tissu2': (26, 20, 24),
    'v_satin': (250, 170, 60), 'v_dentelle': (22, 16, 20), 'v_frange': (250, 200, 90), 'v_or': (232, 182, 70),
    'v_gemme': (255, 120, 30), 'v_iris': (40, 210, 190), 'v_acier': (210, 214, 222), 'v_bois': (90, 46, 30),
    'v_cuir': (70, 30, 22),
}
texture.PAL.update(DEFAUT)
# couleur des pois / du liseré des volants et broderie
ETAT = {'pois': (24, 18, 22), 'bord': (24, 18, 22), 'pois2': (240, 220, 200), 'ocelle': (24, 18, 22)}

PLUMES = ('v_plume', 'v_plume2', 'v_plume3', 'v_masque')
PLATES = ('v_huppe', 'v_remige', 'v_rectrice', 'v_rectrice2')
LUMINEUX = ('v_oeil', 'v_gemme')


def variante(couleurs):
    """couleurs : dict partiel { matiere : rgb } + cles 'pois', 'bord', 'ocelle'."""
    P = texture.PAL
    for k, v in DEFAUT.items():
        P[k] = v
    for k, v in couleurs.items():
        if k in ETAT:
            ETAT[k] = v
        else:
            P[k] = v
    P['f_eye'] = P['v_oeil']


def _bord(w, h):
    yy, xx = np.mgrid[0:h, 0:w]
    return np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))


def _ecailles(w, h, seed, pas=3):
    """Rangs de plumes arrondies qui se chevauchent : renvoie (ombre du bord de chaque plume, reflet)."""
    yy, xx = np.mgrid[0:h, 0:w]
    rang = yy // pas
    dx = (xx + (rang % 2) * (pas // 2 + 0.5)) % (pas + 1) - pas / 2
    dy = yy % pas
    arc = (dy >= pas - 1 - np.abs(dx) * 0.6)
    reflet = (dy == 0) & (np.abs(dx) < pas * 0.3)
    return arc.astype(float), reflet.astype(float)


def _plaque(w, h, seed, long_axe, dents=True):
    """Plume plate : rachis, barbes en biais, bord dentele (masque alpha), selon l'axe long (0 = u, 1 = v)."""
    yy, xx = np.mgrid[0:h, 0:w]
    if long_axe == 1:
        a, L, larg = xx, yy, w
    else:
        a, L, larg = yy, xx, h
    c = (larg - 1) / 2
    d = np.abs(a - c) / max(0.5, larg / 2)          # 0 au rachis, 1 au bord
    rachis = (np.abs(a - c) < 0.6) if larg >= 3 else np.zeros_like(d, bool)
    barbes = ((L + np.abs(a - c)) % 3 == 0)
    alpha = np.full((h, w), 255.0)
    if dents and larg >= 3:
        n = noise2(w, h, seed * 5 + 3, 1.3)
        alpha = np.where((d > 0.82) & (n > 0.55), 0, alpha)
    return d, rachis, barbes, alpha


def paint_face(img, glow, c, f, u, v, w, h):
    mat = c.mat
    if not mat.startswith('v_'):
        return _avant(img, glow, c, f, u, v, w, h)
    P = texture.PAL
    base = np.array(P[mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    gy = yy / max(1, h - 1)
    n1 = noise2(w, h, c.seed * 13 + 1, 5)
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    shade = 1.0 + (n1 - 0.5) * 0.08
    side = f in SIDE
    lum = 0.0
    e = _bord(w, h)
    orr = np.array(P['v_or'], float)

    if mat in PLUMES:
        arc, reflet = _ecailles(w, h, c.seed, 3 if min(w, h) >= 4 else 2)
        shade = shade - arc * 0.13 + reflet * 0.1
        if side:
            shade = shade + (0.08 - gy * 0.14)
        elif f == 'up':
            shade = shade + 0.06
        else:
            shade = shade - 0.1
        if mat == 'v_masque':
            shade = shade * 0.9 + reflet * 0.15
    elif mat in PLATES:
        long_axe = 1 if h >= w else 0
        d, rachis, barbes, alpha = _plaque(w, h, c.seed, long_axe, dents=mat != 'v_rectrice2')
        col = col * (1.0 - d[..., None] * 0.18)
        col = np.where(barbes[..., None], col * 0.9, col)
        col = np.where(rachis[..., None], col * 0.6 + 255 * 0.3, col)
        if mat == 'v_rectrice' and max(w, h) >= 10:
            # bandes regulieres le long de la plume (ocelles sombres bordes de clair)
            L = (yy if long_axe == 1 else xx)
            bande = (L % 9 == 0) | (L % 9 == 1)
            liseré = (L % 9 == 2)
            col = np.where(bande[..., None], np.array(ETAT['ocelle'], float) * 0.9 + col * 0.1, col)
            col = np.where(liseré[..., None], np.minimum(col * 1.3 + 30, 255), col)
        if mat == 'v_rectrice2':
            # bout de plume : flamme claire, bord net
            col = col * (0.9 + 0.2 * (1 - d[..., None]))
    elif mat == 'v_fil':
        shade = np.ones((h, w)) * (1.1 if f == 'up' else 0.95)
    elif mat == 'v_disque':
        # medaillon au bout d'un fil (paradisiers) : disque chatoyant, decoupe ronde
        cx, cy = (w - 1) / 2, (h - 1) / 2
        r = np.sqrt(((xx - cx) / max(1, w / 2)) ** 2 + ((yy - cy) / max(1, h / 2)) ** 2)
        if not side or min(w, h) >= 3:
            alpha = np.where(r <= 1.05, 255, 0)
        col = col * (0.8 + 0.4 * (1 - r))[..., None]
        lum = 0.35
    elif mat in ('v_bec', 'v_bec2', 'v_ongle'):
        shade = shade + (0.18 - gy * 0.3 if side else (0.12 if f == 'up' else -0.1))
        if mat == 'v_bec' and h >= 3 and side:
            col = np.where((yy == h - 1)[..., None], col * 0.7, col)
    elif mat == 'v_patte':
        # pattes ecailleuses : petites plaques en rangs
        sc = ((yy % 2 == 0) | ((xx + (yy // 2)) % 3 == 0))
        col = np.where(sc[..., None], col * 0.82, col * 1.04)
    elif mat in ('v_oeil', 'v_gemme'):
        lum = 1.0
        coeur = noise2(w, h, c.seed * 3 + 7, 2)
        col = col * (0.8 + 0.35 * coeur[..., None])
        if mat == 'v_oeil' and w >= 2 and h >= 2:
            col[h // 2, min(w - 1, w // 2)] = (20, 10, 10)          # pupille
            col[0, 0] = np.minimum(col[0, 0] + 90, 255)
        elif w >= 2 and h >= 2:
            col[0, 0] = np.minimum(col[0, 0] * 1.4 + 60, 255)
    elif mat == 'v_iris':
        # plastron chatoyant : la teinte glisse du turquoise au vert puis a l'or
        t = (xx / max(1, w - 1) * 0.5 + gy * 0.8 + n1 * 0.4) % 1.0
        c1, c2, c3 = np.array(P['v_iris'], float), np.array((80, 230, 90.0)), np.array((250, 220, 90.0))
        k1 = np.clip(1 - np.abs(t - 0.15) * 3, 0, 1)[..., None]
        k2 = np.clip(1 - np.abs(t - 0.5) * 3, 0, 1)[..., None]
        k3 = np.clip(1 - np.abs(t - 0.85) * 3, 0, 1)[..., None]
        s = k1 + k2 + k3 + 1e-3
        col = (c1 * k1 + c2 * k2 + c3 * k3) / s
        arc, reflet = _ecailles(w, h, c.seed, 2)
        shade = 1.0 - arc * 0.15 + reflet * 0.25
        lum = 0.2
    elif mat in ('v_volant', 'v_volant2'):
        # volant de robe de bal : plis verticaux, pois, ourlet festonne et liseré
        plis = np.sin(xx * 0.9 + n1 * 3) * 0.12
        shade = shade + plis
        if side:
            shade = shade + (0.06 - gy * 0.12)
        pois = ETAT['pois'] if mat == 'v_volant' else ETAT['pois2']
        if pois is not None and min(w, h) >= 4:
            rang = yy // 4
            dot = ((xx + (rang % 2) * 3) % 6 == 2) & (yy % 4 == 1)
            col = np.where(dot[..., None], np.array(pois, float), col)
        if side and h >= 3:
            bas = h - 1 - yy
            feston = (np.cos(xx * 1.4) * 0.5 + 0.5) * 1.2
            alpha = np.where(bas < feston - 0.4, 0, 255)
            lis = (bas >= feston - 0.4) & (bas < feston + 0.8)
            col = np.where(lis[..., None], np.array(ETAT['bord'], float), col)
    elif mat in ('v_tissu', 'v_tissu2', 'v_satin'):
        plis = np.sin(xx * 0.8 + n1 * 4) * 0.08
        shade = shade + plis
        if side:
            shade = shade + (0.1 - gy * 0.14)
        if mat == 'v_tissu2':
            # velours : reflet doux sur le haut
            shade = shade + np.clip(0.4 - gy, 0, 1) * 0.5
        if mat == 'v_satin':
            shade = shade + np.sin(xx * 0.35 + yy * 0.2) * 0.1
        if side and h >= 6:
            # broderie d'or en bas : un fil et une rangee de petites volutes
            bas = h - 1 - yy
            col = np.where((bas == 0)[..., None], orr, col)
            vol = (bas == 2) & ((xx % 3) == 0)
            col = np.where(vol[..., None], orr * 0.9, col)
    elif mat == 'v_dentelle':
        trou = (((xx % 3 == 1) & (yy % 3 == 1)) | (((xx + 1) % 6 == 0) & ((yy + 2) % 6 == 0)))
        alpha = np.where(trou, 0, 255)
        fleur = ((xx // 3 + yy // 3) % 3 == 0) & (e > 0)
        col = np.where(fleur[..., None], col * 1.6 + 10, col)
        if side and h >= 3:
            bas = h - 1 - yy
            feston = (np.cos(xx * 1.1) * 0.5 + 0.5) * 2
            alpha = np.where(bas < feston, 0, alpha)
    elif mat == 'v_frange':
        if side:
            brin = (xx % 2 == 0)
            alpha = np.where(brin, 255, 0)
            alpha = np.where((yy == 0), 255, alpha)
            shade = shade + (0.1 - gy * 0.2)
        else:
            alpha = np.zeros((h, w))
    elif mat == 'v_or':
        shade = shade + (0.2 - gy * 0.35 if side else (0.1 if f == 'up' else -0.1))
        grav = ((xx + yy) % 4 == 0) & (e > 0)
        col = np.where(grav[..., None], col * 0.75, col)
        col = np.where((e == 0)[..., None], col * 0.82, col)
    elif mat == 'v_acier':
        if side:
            ciel = np.clip(1 - gy * 2.0, 0, 1)
            col = col * (0.78 + 0.34 * ciel[..., None])
        col = np.where((e == 0)[..., None], np.minimum(col * 1.15 + 20, 255), col)
    elif mat in ('v_bois', 'v_cuir'):
        veine = np.sin(yy * 0.9 + np.sin(xx * 0.5) * 2 + n1 * 3) * 0.08
        shade = shade + veine

    col = np.clip(col * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if lum > 0:
        glow[v:v + h, u:u + w, :3] = np.clip(col * lum, 0, 255)
        glow[v:v + h, u:u + w, 3] = np.where(alpha > 0, 255, 0)


texture.paint_face = paint_face
