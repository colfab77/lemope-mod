"""python3 planche_poses.py sortie.png classe anim:t anim:t ..."""
import sys
import commun  # noqa
import matieres
import numpy as np
import geo, texture, dense, anims
from rendu import render, view_matrix
from PIL import Image
import rat, anim_rat
cl = sys.argv[2]
m = rat.monture() if cl == 'monture' else rat.vautour() if cl == 'vautour' else rat.build(cl)
matieres.variante('gris', 'rouge')
W, H, pl = dense.pack(m)
img, glow = texture.paint(m, W, H, pl)
A = anim_rat.build_monture() if cl == 'monture' else anim_rat.build_vautour() if cl == 'vautour' else anim_rat.build()
poses = [x.split(':') for x in sys.argv[3:]]
Q = [[(v, uv, 0) for v, uv, c in geo.world_quads(m, anims.pose(A[n], float(t)))] for n, t in poses]
yaw = float(__import__("os").environ.get("YAW", 60))
P = np.array([v for q in Q for qq in q for v in qq[0]]) @ view_matrix(yaw, 10).T
fit = (P.min(0), P.max(0))
o = Image.new('RGB', (450 * len(Q), 450))
for i, q in enumerate(Q):
    o.paste(render(q, [img], (450, 450), yaw, 10, glow_textures=[glow], fit=fit)[0], (i * 450, 0))
o.save(sys.argv[1])
