"""Apercu de travail : python3 outils/chevaliers/voir.py SORTIE.png [qui ...] [yaw=30]"""
import sys
import numpy as np
from PIL import Image
import chemins_chevaliers  # noqa: F401
import matieres_chevaliers  # noqa: F401
import dense2
import texture
import geo
from rendu import render, view_matrix
import chevalier

FOND = (44, 42, 54)


def peint(m, D=2):
    W, H, pl = dense2.pack(m, D=D)
    img, gl = texture.paint(m, W, H, pl)
    gl = gl.copy()
    gl[..., :3] = (gl[..., :3] * 0.5).astype(gl.dtype)       # halo d'apercu discret (en jeu : pas de halo)
    return img, gl


def quads(m, pose=None):
    return [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose)]


def cadre(listes, yaw, pitch):
    P = np.array([v for q in listes for t in q for v in t[0]]) @ view_matrix(yaw, pitch).T
    return P.min(0), P.max(0)


def main():
    qui = [a for a in sys.argv[2:] if '=' not in a] or chevalier.QUI
    yaws = [float(a[4:]) for a in sys.argv[2:] if a.startswith('yaw=')] or [28]
    o = Image.new('RGB', (520 * len(qui) * len(yaws), 760), FOND)
    k = 0
    for q in qui:
        m = chevalier.build(q)
        img, gl = peint(m)
        for y in yaws:
            o.paste(render(quads(m), [img], (520, 760), y, -4, glow_textures=[gl], bg=FOND, ss=1)[0], (520 * k, 0))
            k += 1
        print(q, sum(len(b.cubes) for b in m.bones), img.shape)
    o.save(sys.argv[1])


def gros_plan(q, oss, sortie, yaws=(0, 30, 90), taille=620):
    m = chevalier.build(q)
    img, gl = peint(m)
    sel = {id(c) for b in oss for c in m.by_name[b].cubes}
    ref = [[(v, uv, 0) for v, uv, c in geo.world_quads(m) if id(c) in sel]]
    o = Image.new('RGB', (taille * len(yaws), taille), FOND)
    for i, y in enumerate(yaws):
        o.paste(render(quads(m), [img], (taille, taille), y, -3, glow_textures=[gl], bg=FOND, ss=1, fit=cadre(ref, y, -3))[0], (taille * i, 0))
    o.save(sortie)


if __name__ == '__main__':
    main()
