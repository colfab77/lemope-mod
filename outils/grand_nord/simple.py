"""Style « bloc » proche des modeles d'origine du mod (cubes nets, couleurs franches, petit bruit),
pour les versions 2 du pingouin, de l'abominotouffe et du mini yeti.

Matieres s_<nom> : la couleur vient de COULEURS (reglable par bete avec teinte()).
- s_oeil : oeil rond (iris colore, pupille noire, reflet blanc) peint sur la face avant ;
- s_laine : boucles de laine ; s_motif : frise rouge a la grecque (le motif des pattes de l'abominotouffe) ;
- s_frange : bord du bas dechire (poils qui pendent) ; les autres : couleur unie et leger bruit.
"""
import numpy as np
import nord  # noqa: F401
import texture
from texture import noise2

COULEURS = {}
SIDE = ('north', 'south', 'east', 'west')
_suivant = texture.paint_face


def teinte(**k):
    COULEURS.clear()
    for nom, c in k.items():
        COULEURS['s_' + nom] = c
    texture.PAL.update(COULEURS)


def _oeil(col, w, h, iris, pupille=(20, 20, 24)):
    yy, xx = np.mgrid[0:h, 0:w]
    cx, cy = (w - 1) / 2, (h - 1) / 2
    r = np.hypot((xx - cx) / max(1, w / 2), (yy - cy) / max(1, h / 2))
    col[:] = np.array(COULEURS.get('s_blanc', (240, 240, 236)), float)
    col[r < 0.95] = iris
    col[r < 0.5] = pupille
    col[0 if h < 4 else 1, 0 if w < 4 else 1] = (255, 255, 255)
    return col


def _grecque(w, h):
    yy, xx = np.mgrid[0:h, 0:w]
    x, y = xx % 8, yy % 8
    m = (y == 0) | (y == 7) | ((x == 1) & (y >= 2)) | ((y == 2) & (x >= 1) & (x <= 5)) | ((x == 5) & (y >= 2) & (y <= 5)) | \
        ((y == 5) & (x >= 3) & (x <= 5)) | ((x == 3) & (y >= 4) & (y <= 5))
    return m


def paint_face(img, glow, c, f, u, v, w, h):
    mat = c.mat
    if not mat.startswith('s_'):
        return _suivant(img, glow, c, f, u, v, w, h)
    base = np.array(COULEURS.get(mat, texture.PAL.get(mat, (255, 0, 255))), float)
    yy, xx = np.mgrid[0:h, 0:w]
    rng = np.random.RandomState((c.seed * 31 + sum(ord(x) for x in f)) % 2**31)
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    side = f in SIDE
    shade = 1.0 + (rng.rand(h, w) - 0.5) * 0.07
    if f == 'up':
        shade = shade + 0.06
    elif f == 'down':
        shade = shade - 0.12
    elif side and h > 3:
        shade = shade - (yy / (h - 1)) * 0.08
    if mat == 's_oeil':
        if f == 'north':
            col = _oeil(col, w, h, base)
        else:
            col[:] = np.array(COULEURS.get('s_peau', base), float)
        shade = np.ones((h, w))
    elif mat in ('s_laine', 's_laine2'):
        b = noise2(w, h, c.seed * 7 + 3, 1.4)
        shade = shade + (b - 0.5) * 0.16
        anneaux = ((xx + (yy // 3) * 2) % 4 == 0) & (yy % 3 == 1)
        col = np.where(anneaux[..., None], col * 0.9, col)
    elif mat == 's_motif':
        g = _grecque(w, h) if side else np.zeros((h, w), bool)
        col = np.where(g[..., None], np.array(COULEURS.get('s_motif2', (230, 200, 120)), float), col)
    elif mat in ('s_frange', 's_frange2'):
        if side and h >= 4:
            dents = (xx % 3 != 1) & (yy >= h - 2) | ((xx % 3 == 0) & (yy == h - 3))
            alpha = np.where(dents, 0, alpha)
        meche = (xx % 2 == 0)
        shade = shade - meche * 0.05
    elif mat == 's_poil':
        meche = ((xx + rng.randint(0, 3)) % 3 == 0)
        shade = shade - meche * 0.06
    elif mat == 's_cristal':
        shade = 1.0 + (((xx + yy) % 4) == 0) * 0.15
        texture_glow = glow
        texture_glow[v:v + h, u:u + w, :3] = np.clip(col * 1.1, 0, 255)
        texture_glow[v:v + h, u:u + w, 3] = 255
    col = np.clip(col * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha


texture.paint_face = paint_face
