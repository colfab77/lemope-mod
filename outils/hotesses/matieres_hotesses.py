"""Matieres des hotesses : on reprend le peintre d'Aetheria (tissus a plis, dentelle, cuir, or, yeux...)
avec une palette par personnage, et on ajoute 'h_bas' (bas fins) et 'a_page' (pages du registre)."""
import numpy as np
import chemins_hotesses  # noqa: F401
import texture
import matieres_aetheria as MA
from texture import noise2

_peintre_aetheria = texture.paint_face

PALETTES = {
    # bourgeoise victorienne : violets profonds, dentelle creme et or, amethystes ; cheveux noirs, yeux amethyste
    'maitresse_guilde': dict(
        a_blouse=(86, 40, 108), a_skirt=(104, 52, 128), a_col=(38, 22, 46), a_lace=(232, 222, 196),
        a_silver=(176, 150, 196), a_gold=(226, 186, 92), a_gem=(164, 88, 214), a_leather=(52, 30, 40),
        a_hair=(40, 34, 44), a_brow=(34, 28, 36), a_lip=(122, 36, 62), a_skin=(238, 218, 204), a_hand=(238, 218, 204),
        h_bas=(40, 30, 48), a_page=(236, 226, 198), iris=(150, 92, 210)),
    # Veloria : bordeaux du portrait, cheveux auburn, yeux verts, escarpins noirs
    'veloria': dict(
        a_blouse=(122, 30, 50), a_skirt=(116, 28, 48), a_col=(78, 16, 30), a_lace=(200, 170, 150),
        a_silver=(184, 160, 120), a_gold=(204, 132, 70), a_gem=(122, 30, 50), a_leather=(28, 24, 28),
        a_hair=(172, 78, 38), a_brow=(120, 54, 30), a_lip=(186, 84, 86), a_skin=(244, 222, 206), a_hand=(244, 222, 206),
        h_bas=(70, 52, 44), a_page=(236, 226, 198), iris=(64, 160, 110)),
}


def variante(nom):
    MA.variante('atelier')
    p = dict(PALETTES[nom])
    MA.IRIS = p.pop('iris')
    texture.PAL.update(p)


def paint_face(img, glow, c, f, u, v, w, h):
    if c.mat not in ('h_bas', 'a_page'):
        return _peintre_aetheria(img, glow, c, f, u, v, w, h)
    base = np.array(texture.PAL[c.mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    n1 = noise2(w, h, c.seed * 13 + 1, 5)
    if c.mat == 'h_bas':
        shade = 1.0 + (n1 - 0.5) * 0.06 + np.sin(xx * 1.3) * 0.04
    else:
        shade = 1.0 + (n1 - 0.5) * 0.04 - ((yy % 2 == 0) & (f in ('east', 'west'))) * 0.12
    col = np.clip(base[None, None, :] * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = 255


texture.paint_face = paint_face
texture.PAL.update({'h_bas': (40, 30, 48), 'a_page': (236, 226, 198)})
