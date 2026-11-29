"""Couleurs des papillons geants : pour chaque espece (et sa version selle), 3 textures de plus
(papillon_bleu_c1.png ... _c3.png) ou les couleurs vives des ailes tournent sur la roue des couleurs.
Le corps (fourrure brune, chitine noire, selle) reste comme il est. L'eclosion tire une couleur au hasard.

    python3 outils/modeles_v3/couleurs_papillons.py [--apercu fichier.png]
"""
import os
import sys
import colorsys
import numpy as np
from PIL import Image
import commun

T = os.path.join(commun.ASSETS, 'textures/entities')
ESPECES = ('bleu', 'vert', 'violet', 'noir')
# decalages de teinte (en tours de roue) et petit changement de saturation pour chaque couleur
DECALAGES = {1: (0.33, 1.0), 2: (0.55, 1.05), 3: (0.82, 0.95)}


def tourner(img, dh, ds):
    a = img.astype(float) / 255
    rgb = a[..., :3]
    mx, mn = rgb.max(2), rgb.min(2)
    sat = np.where(mx > 0, (mx - mn) / np.maximum(mx, 1e-6), 0)
    masque = (sat > 0.28) & (mx > 0.18) & (a[..., 3] > 0)
    flat = rgb.reshape(-1, 3)
    out = flat.copy()
    for i in np.nonzero(masque.reshape(-1))[0]:
        h, s, v = colorsys.rgb_to_hsv(*flat[i])
        out[i] = colorsys.hsv_to_rgb((h + dh) % 1.0, min(1, s * ds), v)
    res = a.copy()
    res[..., :3] = out.reshape(rgb.shape)
    return (res * 255).round().astype(np.uint8)


def fabriquer():
    faits = []
    for e in ESPECES:
        for sel in ('', '_selle'):
            nom = 'papillon_%s%s' % (e, sel)
            for suf in ('', '_glow'):
                src = np.array(Image.open(os.path.join(T, nom + suf + '.png')).convert('RGBA'))
                for c, (dh, ds) in DECALAGES.items():
                    Image.fromarray(tourner(src, dh, ds), 'RGBA').save(os.path.join(T, '%s_c%d%s.png' % (nom, c, suf)))
            faits.append(nom)
    print(len(faits) * 3, 'textures de couleur')
    return faits


def apercu(sortie):
    import geo
    import ancien_geo
    from rendu import render
    W = 4 * 360
    out = Image.new('RGB', (W, 4 * 330))
    for i, e in enumerate(ESPECES):
        m = ancien_geo.charger(os.path.join(commun.ASSETS, 'geo', 'papillon_%s.geo.json' % e))
        q = [(v, uv, 0) for v, uv, c in geo.world_quads(m)]
        for c in range(4):
            n = 'papillon_%s%s' % (e, '' if c == 0 else '_c%d' % c)
            t = np.array(Image.open(os.path.join(T, n + '.png')).convert('RGBA'))
            g = np.array(Image.open(os.path.join(T, n + '_glow.png')).convert('RGBA'))
            im, _ = render(q, [t], (360, 330), 25, 40, glow_textures=[g])
            out.paste(im, (c * 360, i * 330))
    out.save(sortie)


if __name__ == '__main__':
    fabriquer()
    if '--apercu' in sys.argv:
        apercu(sys.argv[sys.argv.index('--apercu') + 1])
