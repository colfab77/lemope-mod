"""Planche de poses : python3 planche.py feu sortie.png anim:t:titre ..."""
import sys, importlib
import numpy as np
import commun, matieres  # noqa
from PIL import Image, ImageDraw
import geo, texture, anims
from rendu import render, view_matrix
from apercus import police


def faire(nom, out, poses, yaw=35, pitch=14, taille=(700, 560), col=3):
    m = importlib.import_module(nom).build()
    W, H, pl = texture.pack(m, 1024)
    img, glow = texture.paint(m, W, H, pl)
    A = importlib.import_module('anim_' + nom).build()
    def pose(a, t):
        if not a:
            return None
        p = {}
        for n in a.split('+'):
            p.update(anims.pose(A[n], t if n == a.split('+')[-1] else 0))
        return p
    Q = [[(v, uv, 0) for v, uv, c in geo.world_quads(m, pose(a, t))] for a, t, _ in poses]
    V = view_matrix(yaw, pitch)
    Pp = np.array([v for q in Q for qq in q for v in qq[0]]) @ V.T
    fit = (Pp.min(0), Pp.max(0))
    rows = (len(poses) + col - 1) // col
    o = Image.new('RGB', (taille[0] * col, taille[1] * rows))
    for i, (q, (_, _, titre)) in enumerate(zip(Q, poses)):
        im, _ = render(q, [img], taille, yaw, pitch, glow_textures=[glow], fit=fit)
        ImageDraw.Draw(im).text((18, 14), titre, fill=(255, 190, 120), font=police(26))
        o.paste(im, ((i % col) * taille[0], (i // col) * taille[1]))
    o.save(out)


if __name__ == '__main__':
    P = []
    for s in sys.argv[3:]:
        a, t, ti = s.split(':')
        P.append((a or None, float(t), ti))
    faire(sys.argv[1], sys.argv[2], P)
