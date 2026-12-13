"""Atelier de cuisine : textures du bloc, modeles, recette du bloc, nom, et passage des anciennes recettes de plats a l'atelier.

    python3 outils/cuisine/atelier.py              (depuis la racine)
    python3 outils/cuisine/atelier.py <dossier>    (planche d'apercu agrandie en plus)
"""
import json
import os
import random
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ICI)
sys.path.insert(1, os.path.join(ICI, '..', 'agriculture'))
from pixel import Toile, ramp  # noqa: E402
from plats import ANCIENNES  # noqa: E402

RACINE = os.path.abspath(os.path.join(ICI, '..', '..'))
A = os.path.join(RACINE, 'src/main/resources/assets/lemopemodv2')
D = os.path.join(RACINE, 'src/main/resources/data/lemopemodv2/recipes')
TEX = os.path.join(A, 'textures/blocks/atelier_cuisine')

CHENE = ramp('#a07848', ecart=0.2)
EPICEA = ramp('#6e4c2e', ecart=0.2)
PLANCHE = ramp('#d2a86a', ecart=0.15)
CUIVRE = ramp('#c06a3a', ecart=0.2)
FER = ramp('#8a8a94', ecart=0.15)
TOMATE = ramp('#c8342a', ecart=0.2)
VERT = ramp('#5a9a3a', ecart=0.2)


def bois(t, rp, graine, x0=0, y0=0, x1=15, y1=15, sens='h'):
    """Planches de bois avec fil et joints."""
    r = random.Random(graine)
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            i = 2 + r.choice((0, 0, 0, 1, -1))
            pos = y if sens == 'h' else x
            if (pos - (y0 if sens == 'h' else x0)) % 4 == 3:
                i = 0
            t.put(x, y, rp[i])


def dessus():
    """Plan de travail : bois clair, planche a decouper, couteau, tomate et herbes."""
    t = Toile()
    bois(t, CHENE, 1)
    for i in range(16):  # bordure
        t.put(i, 0, CHENE[0]); t.put(i, 15, CHENE[0]); t.put(0, i, CHENE[0]); t.put(15, i, CHENE[0])
    # planche a decouper
    for y in range(3, 12):
        for x in range(2, 10):
            t.put(x, y, PLANCHE[3 if (x + y) % 5 else 2])
    for y in range(3, 12):
        t.put(2, y, PLANCHE[1]); t.put(9, y, PLANCHE[0])
    for x in range(2, 10):
        t.put(x, 3, PLANCHE[4]); t.put(x, 11, PLANCHE[0])
    # tomate coupee
    for (x, y) in ((4, 5), (5, 5), (4, 6), (5, 6), (3, 6)):
        t.put(x, y, TOMATE[2])
    t.put(4, 5, TOMATE[4]); t.put(5, 6, TOMATE[1])
    t.put(6, 6, TOMATE[3]); t.put(6, 7, TOMATE[2])
    # herbes hachees
    for (x, y) in ((6, 9), (7, 9), (8, 8), (4, 9), (7, 10)):
        t.put(x, y, VERT[2 + (x % 2)])
    # couteau
    for i in range(5):
        t.put(11 + (i // 3), 3 + i, FER[3 if i < 4 else 2])
    t.put(12, 8, EPICEA[1]); t.put(12, 9, EPICEA[1]); t.put(13, 10, EPICEA[0])
    # petit bol en cuivre
    for (x, y) in ((11, 12), (12, 12), (13, 12), (11, 13), (12, 13), (13, 13)):
        t.put(x, y, CUIVRE[2])
    t.put(12, 12, CUIVRE[0]); t.put(11, 12, CUIVRE[4])
    return t


def cote(face):
    """Meuble : cadre en epicea, plateau en chene, ustensiles suspendus (face) ou tiroirs (cotes)."""
    t = Toile()
    bois(t, EPICEA, 7 if face else 8, sens='v')
    for x in range(16):  # plateau
        t.put(x, 0, CHENE[4]); t.put(x, 1, CHENE[3]); t.put(x, 2, CHENE[1])
    for y in range(3, 16):  # montants
        t.put(0, y, EPICEA[0]); t.put(15, y, EPICEA[0])
    for x in range(16):
        t.put(x, 15, EPICEA[0])
    if face:
        # barre de fer avec louche, spatule et casserole
        for x in range(2, 14):
            t.put(x, 4, FER[3])
        for y in range(5, 10):
            t.put(4, y, FER[2])
        t.put(3, 10, FER[3]); t.put(4, 10, FER[2]); t.put(5, 10, FER[1])
        for y in range(5, 9):
            t.put(7, y, EPICEA[3])
        t.put(7, 9, CHENE[4]); t.put(7, 10, CHENE[3]); t.put(6, 10, CHENE[3])
        for y in range(5, 7):
            t.put(11, y, CUIVRE[1])
        for y in range(7, 11):
            for x in range(9, 14):
                t.put(x, y, CUIVRE[3 if x < 11 else 2])
        t.put(9, 7, CUIVRE[4]); t.put(13, 10, CUIVRE[0])
        # tiroir du bas
        for x in range(2, 14):
            t.put(x, 12, EPICEA[0])
        t.put(7, 13, FER[4]); t.put(8, 13, FER[3])
    else:
        for yt in (4, 9):
            for x in range(2, 14):
                t.put(x, yt, EPICEA[0]); t.put(x, yt + 4, EPICEA[0])
            t.put(7, yt + 2, FER[4]); t.put(8, yt + 2, FER[3])
    return t


def dessous():
    t = Toile()
    bois(t, EPICEA, 9)
    return t


def ecrire(chemin, data):
    with open(chemin, 'w', encoding='utf-8') as f:
        json.dump(data, f, ensure_ascii=False, indent=2)
        f.write('\n')


def main():
    os.makedirs(TEX, exist_ok=True)
    images = {'dessus': dessus(), 'face': cote(True), 'cote': cote(False), 'dessous': dessous()}
    for nom, t in images.items():
        t.image().save(os.path.join(TEX, nom + '.png'))
    p = 'lemopemodv2:blocks/atelier_cuisine/'
    ecrire(os.path.join(A, 'models/block/atelier_cuisine.json'), {
        'parent': 'minecraft:block/cube',
        'textures': {'particle': p + 'cote', 'up': p + 'dessus', 'down': p + 'dessous', 'north': p + 'face',
                     'south': p + 'cote', 'east': p + 'cote', 'west': p + 'cote'}})
    ecrire(os.path.join(A, 'models/item/atelier_cuisine.json'), {'parent': 'lemopemodv2:block/atelier_cuisine'})
    ecrire(os.path.join(A, 'blockstates/atelier_cuisine.json'), {'variants': {
        'facing=north': {'model': 'lemopemodv2:block/atelier_cuisine'},
        'facing=east': {'model': 'lemopemodv2:block/atelier_cuisine', 'y': 90},
        'facing=south': {'model': 'lemopemodv2:block/atelier_cuisine', 'y': 180},
        'facing=west': {'model': 'lemopemodv2:block/atelier_cuisine', 'y': 270}}})
    ecrire(os.path.join(D, 'atelier_cuisine.json'), {
        'type': 'minecraft:crafting_shaped', 'pattern': ['CBC', 'PTP', 'PPP'],
        'key': {'C': {'item': 'lemopemodv2:coopperingot'}, 'B': {'item': 'minecraft:bowl'},
                'T': {'item': 'minecraft:crafting_table'}, 'P': {'tag': 'minecraft:planks'}},
        'result': {'item': 'lemopemodv2:atelier_cuisine'}})
    # nom
    lang = os.path.join(A, 'lang/en_us.json')
    with open(lang, encoding='utf-8') as f:
        noms = json.load(f)
    noms['block.lemopemodv2.atelier_cuisine'] = 'Atelier de cuisine'
    with open(lang, 'w', encoding='utf-8') as f:
        json.dump(noms, f, ensure_ascii=False, indent=2)
    # anciennes recettes de plats (MCreator) : a l'atelier
    for nom in ANCIENNES:
        chemin = os.path.join(D, nom + '.json')
        with open(chemin, encoding='utf-8') as f:
            r = json.load(f)
        r['type'] = r['type'].replace('minecraft:crafting_', 'lemopemodv2:cuisine_')
        ecrire(chemin, r)
    if len(sys.argv) > 1:
        from PIL import Image
        os.makedirs(sys.argv[1], exist_ok=True)
        planche = Image.new('RGBA', (4 * 136, 136), (40, 40, 48, 255))
        for i, t in enumerate(images.values()):
            planche.paste(t.image().resize((128, 128), Image.NEAREST), (4 + i * 136, 4))
        planche.save(os.path.join(sys.argv[1], 'atelier_cuisine.png'))


if __name__ == '__main__':
    main()
