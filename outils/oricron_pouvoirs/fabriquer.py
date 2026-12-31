"""Le croissant de lumiere de la lame d'oricron (oricron/Croissant.java), dessine par code. Depuis la racine :
python3 outils/oricron_pouvoirs/fabriquer.py"""
import numpy as np
from PIL import Image

L, H = 64, 32
y, x = np.mgrid[0:H, 0:L].astype(float) + 0.5
# deux cercles decales : le croissant est ce que le second ne cache pas ; la pointe avant est en haut de l'image
d1 = np.hypot(x - 32, y - 34)
d2 = np.hypot(x - 32, y - 46)
bord = np.clip(33 - d1, 0, None)      # distance au bord avant
creux = np.clip(d2 - 35, 0, None)     # distance au bord arriere
dedans = (bord > 0) & (creux > 0)
k = np.clip(bord / (bord + creux + 1e-6), 0, 1)
im = np.zeros((H, L, 4))
tons = np.array([[255, 246, 206], [246, 200, 110], [226, 52, 48], [128, 10, 34]], float)
n = np.clip((k * 4).astype(int), 0, 3)
im[..., :3] = tons[n]
im[..., 3] = np.where(dedans, np.array([255, 235, 170, 90])[n], 0)
Image.fromarray(im.astype('uint8')).save('src/main/resources/assets/lemopemodv2/textures/entities/croissant_oricron.png')
