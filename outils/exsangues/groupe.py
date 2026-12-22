"""Les quatre Exsangues et un joueur a la meme echelle : python3 outils/exsangues/groupe.py DOSSIER [--vite]"""
import math
import os
import sys
from PIL import ImageDraw
import ancetre
import pleureuse
import rampant
import veilleur
from famille import joueur, PJ
from apercus import police
from rendu import render
from voir import FOND, peau, quads

if __name__ == '__main__':
    liste = [('Joueur', joueur(), PJ, 1, None, None, 25, -128, -20, 1), ('Le Rampant', rampant.build(), rampant.PAL, 2, None, None, 42, -88, 0, 1),
             ('La Pleureuse', pleureuse.build(), pleureuse.PAL, 2, pleureuse.PRIE, None, 26, -30, 0, 1),
             ('Le Premier-Né', ancetre.build(), ancetre.PAL, 2, None, ancetre.FER, 30, 58, 40, ancetre.ECHELLE),
             ('Le Veilleur pendu', veilleur.build(), veilleur.PAL, 2, None, veilleur.FER, 24, 140, 0, 1)]
    q, T, G, noms = [], [], [], []
    for i, (nom, m, pal, D, pose, caches, tour, px, pz, k) in enumerate(liste):
        img, gl = peau(m, pal, D)
        T.append(img)
        G.append(gl)
        c, s = math.cos(math.radians(tour)), math.sin(math.radians(tour))
        qs = [([((v[0] * c + v[2] * s) * k + px, v[1] * k, (-v[0] * s + v[2] * c) * k + pz) for v in vs], uv, i) for vs, uv, _ in quads(m, pose, caches)]
        q += qs
        haut = max(v[1] for vs, _, _ in qs for v in vs) / 16
        noms.append((nom, px, haut))
        print(nom, 'haut %.1f' % haut)
    W, H = 1800, 900
    im, (lo, hi) = render(q, T, (W, H), 0, -4, glow_textures=G, bg=FOND, ss=1 if '--vite' in sys.argv else 2)
    k = min(W * 0.9 / (hi[0] - lo[0]), H * 0.86 / (hi[1] - lo[1]))
    d = ImageDraw.Draw(im)
    for nom, px, haut in noms:
        x = (px - (lo[0] + hi[0]) / 2) * k + W / 2
        for j, t in enumerate((nom, '%.1f blocs' % haut)):
            f = police(20 if j == 0 else 16)
            d.text((x - d.textlength(t, font=f) / 2, H - 50 + j * 24), t, fill=(240, 226, 190), font=f)
    im.save(os.path.join(sys.argv[1], 'groupe.png'))
