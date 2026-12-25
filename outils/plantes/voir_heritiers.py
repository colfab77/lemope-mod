"""Planche des trois propositions d'enfant du chef : python3 outils/plantes/voir_heritiers.py FICHIER.png   (depuis la racine)"""
import sys
from multiprocessing import Pool
from PIL import Image, ImageDraw, ImageFont
import matieres_plantes  # noqa: F401
import voir
import heritiers

T = (640, 560)
LISTE = {'lune': (heritiers.lune, 'A. Le prince de lune'), 'corail': (heritiers.corail, "B. L'infante de corail"), 'laine': (heritiers.laine, 'C. Le dauphin de laine')}
AGES = (0.5, 0.68, 0.88, 1.15)


def ensemble(modeles, taille, yaw, pitch):
    """modeles = [(modele, echelle, x, rotation)] : tous dans la meme image, a la meme echelle."""
    q, T_, G_ = [], [], []
    for i, (m, e, x, r) in enumerate(modeles):
        a, g = voir.peint(m)
        g = g.copy()
        g[..., :3] = (g[..., :3] * 0.4).astype(g.dtype)
        R = voir.geo.rot_matrix(0, r, 0)
        for v, uv, _ in voir.geo.world_quads(m):
            q.append(([[c + o for c, o in zip(voir.geo.matvec(R, [k * e for k in p]), (x, 0, 0))] for p in v], uv, i))
        T_.append(a)
        G_.append(g)
    return voir.render(q, T_, taille, yaw, pitch, glow_textures=G_, bg=voir.FOND)[0]


def vignette(a):
    nom, i = a
    f, titre = LISTE[nom]
    if i < 2:
        m = f(3)
        t = voir.peint(m)
        return (titre + ', adulte', voir.vue(m, None, [], 30, -10, T, t)) if i == 0 else ('de dos', voir.vue(m, None, [], 205, -12, T, t))
    x, l = 0, []
    for g, e in enumerate(AGES):
        l.append((f(g), e, x, 22))
        x += 17 + 9 * g
    return ('de la pousse à l\'adulte, à côté du joueur', ensemble(l + [(voir.joueur([0, 0, 0]), 1, x - 16, 22)], (1280, 560), 0, -8))


if __name__ == '__main__':
    with Pool(4) as p:
        r = p.map(vignette, [(n, i) for n in LISTE for i in range(3)], 1)
    lignes = []
    for k in range(3):
        o = Image.new('RGB', (2560, 560), voir.FOND)
        for i, x in enumerate((0, 640, 1280)):
            titre, im = r[k * 3 + i]
            o.paste(im, (x, 0))
            ImageDraw.Draw(o).text((x + 16, 12), titre, fill=(226, 234, 246), font=ImageFont.truetype(voir.POLICE, 24))
        lignes.append(('', o))
    voir.planche(sys.argv[1], lignes, 1)
