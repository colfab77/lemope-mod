"""Grand rendu : python3 gros.py feu sortie.png yaw pitch [anim t]"""
import sys, importlib
import commun, matieres  # noqa
import geo, texture, anims
from rendu import render
nom = sys.argv[1]
m = importlib.import_module(nom).build()
W, H, pl = texture.pack(m, 1024)
img, glow = texture.paint(m, W, H, pl)
pose = None
if len(sys.argv) > 6:
    pose = anims.pose(importlib.import_module('anim_' + nom).build()[sys.argv[5]], float(sys.argv[6]))
q = [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose)]
render(q, [img], (1400, 1000), float(sys.argv[3]), float(sys.argv[4]), glow_textures=[glow])[0].save(sys.argv[2])
