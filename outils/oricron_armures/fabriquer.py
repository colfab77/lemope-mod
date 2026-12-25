"""Ecrit dans le mod l'armure d'oricron 2 (la garde). L'armure 1 attend l'avis du proprietaire : voir planche.py.

Usage (depuis la racine) : python3 outils/oricron_armures/fabriquer.py
"""
import os
import sys

import numpy as np
from PIL import Image

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ICI)
sys.path.insert(0, os.path.join(ICI, '..', 'armes_armures'))
import armures as O  # noqa: E402
import apercus as A  # noqa: E402

MODELE_JAVA = open(os.path.join(ICI, 'Modele.java.modele'), encoding='utf-8').read()


def sans_fond(q, img, t=64, yaw=28, pit=14):
    """Icone d'inventaire : la vraie piece, vue de trois quarts, sans fond."""
    a, b = (np.array(A.render(q, [img], (t, t), yaw, pit, bg=np.full((t * 2, t * 2, 3), f))[0]).astype(float) for f in (0.0, 255.0))
    al = np.clip(255 - (b - a).mean(-1), 0, 255)
    c = np.clip(a / np.maximum(al[..., None] / 255, 1e-3), 0, 255)
    return Image.fromarray(np.dstack([c, np.where(al > 100, 255, 0)]).astype(np.uint8), 'RGBA')


def armure2():
    m, tout, pos, img = O.construire('garde')
    Image.fromarray(img).save(os.path.join(A.ASSETS, 'textures/entities/texture_armure_oricron_2.png'))
    for n, p in {'c': m['tete'], 'pl': m['corps'], 'pa': m['ceinture'] + m['jambes'], 'bo': m['bottes']}.items():
        sans_fond(O.F.quads(p, pos, 0), img).save(os.path.join(A.ASSETS, 'textures/items', n + '_2_armure_oricron.png'))
    champs, corps = O.F.java_modele(tout, pos)
    noms = [p.nom for p in O.F.toutes(tout)]
    assert len(noms) == len(set(noms)), 'deux pieces portent le meme nom : %s' % sorted(n for n in noms if noms.count(n) > 1)
    cape = next(p for p in O.F.toutes(tout) if p.nom == 'capeM')
    src = open(os.path.join(ICI, 'ArmureOricron2Item.java.modele'), encoding='utf-8').read()
    src = src.replace('\t// MODELE\n', MODELE_JAVA % {'champs': '\n'.join(champs), 'corps': '\n'.join(corps), 'tw': O.F.TW, 'th': O.F.TH,
                                                      'cape': O.F.f(cape.rot[0])})
    with open(os.path.join(A.ITEMS_JAVA, 'ArmureOricron2Item.java'), 'w', encoding='utf-8') as f:
        f.write(src)


if __name__ == '__main__':
    armure2()
    print('ok')
