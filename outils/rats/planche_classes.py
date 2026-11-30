"""python3 planche_classes.py sortie.png [yaw] : les 5 classes cote a cote"""
import sys
import commun  # noqa
import matieres
import geo, texture, dense
from rendu import render
from PIL import Image
import rat
yaw = float(sys.argv[2]) if len(sys.argv) > 2 else 35
VAR = [('gris', 'rouge'), ('noir', 'vert'), ('brun', 'sable'), ('blanc', 'rouge'), ('gris', 'sable')]
o = Image.new('RGB', (2500, 600))
for i, cl in enumerate(rat.CLASSES):
    m = rat.build(cl)
    matieres.variante(*VAR[i])
    W, H, pl = dense.pack(m)
    img, glow = texture.paint(m, W, H, pl)
    q = [(v, uv, 0) for v, uv, c in geo.world_quads(m)]
    o.paste(render(q, [img], (500, 600), yaw, 8, glow_textures=[glow])[0], (i * 500, 0))
    import numpy as np
    ys = np.array([v[1] for qq in q for v in qq[0]])
    print(cl, 'hauteur %.1f px' % ys.max(), W, H)
o.save(sys.argv[1])
