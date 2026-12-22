"""Minerai, metal brut et lingot d'Oricron (16x16), aux couleurs des armes."""
import os
import sys

import numpy as np
from PIL import Image

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'armes_armures'))
from peinture import ASSETS  # noqa: E402

PAL = {'k': (30, 8, 14), 'd': (70, 14, 24), 'r': (132, 26, 34), 'R': (196, 52, 46), 'O': (244, 128, 88),
       'i': (214, 178, 128), 'I': (255, 238, 200), 'I2': (150, 110, 74), 'g': (16, 120, 72), 'G': (60, 214, 132)}

FILON = [
    '................',
    '..kkk...........',
    '.kRRdk.....kk...',
    '.kROIik...kRdk..',
    '..drGidk..kOik..',
    '...kiRdk...kdk..',
    '....kkk.........',
    '.........kkk....',
    '..kk....kRRrk...',
    '.kRrk..kROGidk..',
    '.kOidk.krIiRdk..',
    '..kgdk..kdRrk...',
    '...kk....kkk....',
    '............kk..',
    '.....kk....kOrk.',
    '....kRrk....kk..']


def reteinter(nom, eclats):
    """Meme forme que les autres metaux du mod (mithril), reteintee du plus sombre au plus clair."""
    a = np.array(Image.open(os.path.join(ASSETS, 'textures/items', nom + '.png')).convert('RGBA'))
    lum = a[..., :3].astype(int).sum(-1)
    tons = sorted(set(lum[a[..., 3] > 0]))
    rampe = [PAL[c] for c in 'kdrRO']
    for y in range(16):
        for x in range(16):
            if a[y, x, 3]:
                a[y, x, :3] = rampe[round(tons.index(lum[y, x]) * 4 / max(1, len(tons) - 1))]
    for (x, y), c in eclats.items():
        a[y, x] = (*PAL[c], 255)
    return Image.fromarray(a, 'RGBA')


def dessiner(lignes, fond=None):
    img = np.array(fond.convert('RGBA')) if fond is not None else np.zeros((16, 16, 4), np.uint8)
    for y, l in enumerate(lignes):
        for x, c in enumerate(l):
            if c in PAL:
                img[y, x] = (*PAL[c], 255)
    return Image.fromarray(img)


def pierre():
    """Pierre des autres minerais du mod : on reprend leurs pixels gris la ou un minerai ne passe pas."""
    fonds = [np.array(Image.open(os.path.join(ASSETS, 'textures/blocks/minerai_%s.png' % n)).convert('RGBA')).astype(int)
             for n in ('adamantium', 'platine', 'argent', 'mithril', 'saphir')]
    pile = np.stack(fonds)
    ecart = np.abs(pile[..., :3] - np.median(pile[..., :3], 0)).sum(-1)
    k = ecart.argmin(0)
    jj, ii = np.mgrid[0:16, 0:16]
    return Image.fromarray(pile[k, jj, ii].astype(np.uint8), 'RGBA')


def construire():
    return {'minerai_oricron': dessiner(FILON, pierre()), 'oricron_brut': reteinter('mithril_brut', {(6, 5): 'I', (7, 5): 'i', (6, 6): 'i', (9, 7): 'G', (10, 7): 'g', (9, 8): 'g', (5, 10): 'i', (11, 10): 'i', (7, 9): 'I'}), 'lingot_oricron': reteinter('lingot_mithril', {(7, 8): 'G', (8, 8): 'G', (7, 9): 'g', (8, 9): 'g', (6, 8): 'I', (9, 8): 'i', (6, 9): 'i', (9, 9): 'I2', (7, 7): 'I', (8, 7): 'i', (7, 10): 'I2', (8, 10): 'I2'})}
