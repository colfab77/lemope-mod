"""Rendu rapide : python3 poser.py feu sortie.png [anim t]"""
import sys
import importlib
import commun  # noqa
import matieres  # noqa
from PIL import Image
import geo, texture, anims
from rendu import render
nom = sys.argv[1]
mod = importlib.import_module(nom)
m = mod.build()
W, H, pl = texture.pack(m, 1024)
img, glow = texture.paint(m, W, H, pl)
pose = None
if len(sys.argv) > 4:
    A = importlib.import_module('anim_' + nom).build()
    pose = anims.pose(A[sys.argv[3]], float(sys.argv[4]))
q = [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose)]
ims = [render(q, [img], (700, 600), yaw, p, glow_textures=[glow])[0] for yaw, p in ((0, 8), (35, 18), (90, 4), (180, 10), (0, 89))]
o = Image.new('RGB', (3500, 600))
[o.paste(im, (i * 700, 0)) for i, im in enumerate(ims)]
o.save(sys.argv[2])
print(len(m.bones), 'os', sum(len(b.cubes) for b in m.bones), 'cubes', W, H)
