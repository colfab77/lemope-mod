"""Rendu rapide : python3 poser.py classe sortie.png [anim t] [fourrure tissu]"""
import sys
import commun  # noqa
import matieres
import geo, texture, anims, dense
from rendu import render
from PIL import Image
import rat
cl = sys.argv[1]
m = rat.monture() if cl == 'monture' else rat.vautour() if cl == 'vautour' else rat.build(cl)
if len(sys.argv) > 6:
    matieres.variante(sys.argv[5], sys.argv[6])
W, H, pl = dense.pack(m)
img, glow = texture.paint(m, W, H, pl)
pose = None
if len(sys.argv) > 4 and sys.argv[3] != '-':
    import anim_rat
    pose = anims.pose(anim_rat.build()[sys.argv[3]], float(sys.argv[4]))
q = [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose)]
ims = [render(q, [img], (500, 500), yaw, 8, glow_textures=[glow])[0] for yaw in (0, 35, 90, 180)]
o = Image.new('RGB', (2000, 500))
[o.paste(im, (i * 500, 0)) for i, im in enumerate(ims)]
o.save(sys.argv[2])
print(len(m.bones), 'os', sum(len(b.cubes) for b in m.bones), 'cubes', W, H)
