"""Apercu rapide : python3 vite.py module [anim temps] sortie.png"""
import sys, importlib
import commun, matieres  # noqa
import numpy as np
from PIL import Image
import geo, texture, anims
from rendu import render
VUES = ((0, 8), (35, 15), (90, 5), (160, 15)) if len(sys.argv) < 5 or sys.argv[1] != "papillon" else ((0, 20), (35, 35), (20, 70), (160, 25))
mod = importlib.import_module(sys.argv[1])
m = mod.build() if not hasattr(mod, "VARIANTES") else mod.build(sys.argv[2], len(sys.argv) > 4)
W, H, pl = texture.pack(m); img, glow = texture.paint(m, W, H, pl)
q = [(v, uv, 0) for v, uv, c in geo.world_quads(m)]
ims = [render(q, [img], (600, 700), y, p, glow_textures=[glow])[0] for y, p in VUES]
o = Image.new('RGB', (2400, 700)); [o.paste(im, (i * 600, 0)) for i, im in enumerate(ims)]; o.save(sys.argv[-1])
print(W, H)
