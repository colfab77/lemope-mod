import sys, os, importlib
import commun, peinture
import numpy as np
from PIL import Image
import geo, texture, anims
from rendu import render
nom, an, out = sys.argv[1], sys.argv[2], sys.argv[3]
m = importlib.import_module(nom).build()
A = importlib.import_module('anim_' + nom).build()[an]
W, H, pl = texture.pack(m); img, glow = texture.paint(m, W, H, pl)
L = A['animation_length']
ts = [L * i / 4 for i in range(5)] if len(sys.argv) < 5 else [float(x) for x in sys.argv[4].split(',')]
ims = []
Q = [[(v, uv, 0) for v, uv, c in geo.world_quads(m, anims.pose(A, t))] for t in ts]
V = render.__globals__['view_matrix'](40, 12)
P = np.array([v for q in Q for qq in q for v in qq[0]]) @ V.T
fit = (P.min(0), P.max(0))
for q in Q:
    ims.append(render(q, [img], (480, 600), 40, 12, glow_textures=[glow], fit=fit)[0])
o = Image.new('RGB', (480 * len(ims), 600)); [o.paste(im, (i * 480, 0)) for i, im in enumerate(ims)]; o.save(out)
