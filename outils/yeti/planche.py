"""Planche de poses : python3 planche.py sortie.png"""
import sys
import commun  # noqa
import matieres  # noqa
import numpy as np
from PIL import Image, ImageDraw
import geo, texture, anims
from rendu import render, view_matrix
import yeti, anim_yeti
from apercus import police
POSES = [('slam', 1.0, 'Martelement (annonce)'), ('slam', 1.25, 'Martelement (impact)'), ('throw', 0.55, 'Rocher de glace'),
         ('breath', 1.6, 'Souffle glacial'), ('leap', 0.9, 'Bond du Yeti'), ('stomp', 1.0, 'Onde de givre'),
         ('roar', 0.75, 'Rugissement'), ('blizzard', 1.5, 'Tempete blanche'), ('death', 3.0, 'Mort')]
def faire(out):
    m = yeti.build()
    W, H, pl = texture.pack(m)
    img, glow = texture.paint(m, W, H, pl)
    A = anim_yeti.build()
    Q = [[(v, uv, 0) for v, uv, c in geo.world_quads(m, anims.pose(A[a], t))] for a, t, _ in POSES]
    V = view_matrix(35, 12)
    P = np.array([v for q in Q for qq in q for v in qq[0]]) @ V.T
    fit = (P.min(0), P.max(0))
    o = Image.new('RGB', (600 * 3, 650 * 3))
    for i, (q, (_, _, titre)) in enumerate(zip(Q, POSES)):
        im, _ = render(q, [img], (600, 650), 35, 12, glow_textures=[glow], fit=fit)
        ImageDraw.Draw(im).text((20, 16), titre, fill=(170, 225, 255), font=police(26))
        o.paste(im, ((i % 3) * 600, (i // 3) * 650))
    o.save(out)
if __name__ == '__main__':
    faire(sys.argv[1])
