"""Rendu rapide pour verifier le modele : python3 poser.py sortie.png [anim t]"""
import sys
import commun  # noqa
import matieres  # noqa
import numpy as np
from PIL import Image
import geo, texture, anims
from rendu import render
import yeti
m = yeti.build()
W, H, pl = texture.pack(m)
img, glow = texture.paint(m, W, H, pl)
pose = None
if len(sys.argv) > 3:
    import anim_yeti
    pose = anims.pose(anim_yeti.build()[sys.argv[2]], float(sys.argv[3]))
q = [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose)]
ims = [render(q, [img], (600, 600), yaw, 10, glow_textures=[glow])[0] for yaw in (0, 35, 90, 180)]
o = Image.new('RGB', (2400, 600))
[o.paste(im, (i * 600, 0)) for i, im in enumerate(ims)]
o.save(sys.argv[1])
print(len(m.bones), 'os', sum(len(b.cubes) for b in m.bones), 'cubes', W, H)
big = render(q, [img], (1000, 1000), 30, 12, glow_textures=[glow])[0]
big.save(sys.argv[1].replace('.png', '_g.png'))
