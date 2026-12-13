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


# ---------------------------------------------------------------- le grand modele (2 x 2 blocs)
# Coordonnees du dessin complet : x 0..32 (gauche -> droite vu de dos), y 0..32, z 0..16 ; la face avant est au nord.
# Chaque boite est coupee en 4 morceaux de 16 x 16 (bas/haut, gauche/droite) : un modele par morceau.
PA = 'lemopemodv2:blocks/atelier_cuisine/'
PM = 'lemopemodv2:blocks/machines/'
TEXTURES = {'face': PA + 'face', 'cote': PA + 'cote', 'dessous': PA + 'dessous', 'planche': PA + 'dessus',
            'plan': 'minecraft:block/stripped_oak_log', 'sapin': 'minecraft:block/spruce_planks', 'fer': PM + 'fer',
            'fonte': PM + 'fonte', 'foyer': PM + 'foyer_fonte', 'cuivre': PM + 'cuivre_lisse', 'cuivre2': PM + 'cuivre',
            'verre': PM + 'verre', 'rouge': 'minecraft:block/red_terracotta', 'jaune': 'minecraft:block/yellow_terracotta',
            'chene': 'minecraft:block/oak_planks', 'particle': PA + 'cote'}
FACES = ('north', 'south', 'east', 'west', 'up', 'down')


def B(a, b, tex):
    """Une boite du dessin complet ; tex = nom ou dict face -> nom."""
    return (a, b, tex if isinstance(tex, dict) else {f: tex for f in FACES})


DESSIN = [
    # meuble bas et plan de travail
    B((0, 0, 1), (32, 14, 16), {'north': 'face', 'south': 'cote', 'east': 'cote', 'west': 'cote', 'up': 'plan', 'down': 'dessous'}),
    B((0, 14, 0), (32, 16, 16), {'north': 'plan', 'south': 'plan', 'east': 'plan', 'west': 'plan', 'up': 'plan', 'down': 'plan'}),
    # a gauche : planche a decouper et couteau
    B((3, 16, 3), (13, 17, 12), {'north': 'chene', 'south': 'chene', 'east': 'chene', 'west': 'chene', 'up': 'planche', 'down': 'chene'}),
    B((14, 16, 4), (15, 16.5, 10), 'fer'),
    # a droite : rechaud de fonte et marmite de cuivre
    B((18, 16, 3), (30, 19, 13), {'north': 'foyer', 'south': 'fonte', 'east': 'fonte', 'west': 'fonte', 'up': 'fonte', 'down': 'fonte'}),
    B((20, 19, 5), (28, 23, 11), 'cuivre'),
    B((19.5, 23, 4.5), (28.5, 24, 11.5), 'cuivre2'),
    B((28.5, 22, 7.5), (31, 23, 8.5), 'fer'),
    # dosseret, etagere et ses supports
    B((0, 16, 14), (32, 32, 16), 'sapin'),
    B((1, 25, 9), (31, 26, 14), 'sapin'),
    B((2, 22, 12), (3, 25, 14), 'sapin'), B((29, 22, 12), (30, 25, 14), 'sapin'),
    # bocaux et pots a epices
    B((3, 26, 10), (6, 30, 13), 'verre'), B((3, 30, 10), (6, 30.5, 13), 'cuivre2'),
    B((7, 26, 10), (10, 29, 13), 'rouge'), B((11, 26, 10), (14, 30, 13), 'verre'), B((11, 30, 10), (14, 30.5, 13), 'cuivre2'),
    B((22, 26, 10), (25, 29, 13), 'jaune'), B((26, 26, 10), (29, 30, 13), 'verre'), B((26, 30, 10), (29, 30.5, 13), 'cuivre2'),
    # barre d'ustensiles : louche, spatule, poele
    B((2, 21, 13), (30, 21.5, 14), 'fer'),
    B((6, 18, 13), (7, 21, 14), 'fer'), B((5, 17, 12.5), (8, 18, 14), 'fer'),
    B((10, 18, 13), (11, 21, 14), 'chene'), B((9.5, 17, 13), (11.5, 18, 14), 'chene'),
    B((15.5, 19, 13), (16.5, 21, 14), 'fonte'), B((14, 17, 13), (18, 19, 14), 'fonte'),
]


def morceau(px, py):
    els = []
    for (a, b, tex) in DESSIN:
        lo = (max(a[0], 16 * px), max(a[1], 16 * py), a[2])
        hi = (min(b[0], 16 * px + 16), min(b[1], 16 * py + 16), b[2])
        if lo[0] >= hi[0] or lo[1] >= hi[1]:
            continue
        coupe = {'west': lo[0] > a[0], 'east': hi[0] < b[0], 'down': lo[1] > a[1], 'up': hi[1] < b[1]}
        faces = {f: {'texture': '#' + t} for f, t in tex.items() if not coupe.get(f)}
        els.append({'from': [lo[0] - 16 * px, lo[1] - 16 * py, lo[2]], 'to': [hi[0] - 16 * px, hi[1] - 16 * py, hi[2]], 'faces': faces})
    return {'parent': 'block/block', 'textures': TEXTURES, 'elements': els}


def modele_objet():
    els = []
    for (a, b, tex) in DESSIN:
        els.append({'from': [a[0] / 2, a[1] / 2, a[2] / 2 + 4], 'to': [b[0] / 2, b[1] / 2, b[2] / 2 + 4],
                    'faces': {f: {'texture': '#' + t} for f, t in tex.items()}})
    return {'parent': 'block/block', 'textures': TEXTURES, 'elements': els}


def nom_morceau(px, py):
    return 'atelier_cuisine_%s_%s' % ('haut' if py else 'bas', 'droite' if px else 'gauche')


def modeles():
    for px in (0, 1):
        for py in (0, 1):
            ecrire(os.path.join(A, 'models/block', nom_morceau(px, py) + '.json'), morceau(px, py))
    ecrire(os.path.join(A, 'models/item/atelier_cuisine.json'), modele_objet())
    v = {}
    for f, r in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
        for px in (0, 1):
            for py in (0, 1):
                d = {'model': 'lemopemodv2:block/' + nom_morceau(px, py)}
                if r:
                    d['y'] = r
                v['droite=%s,facing=%s,haut=%s' % ('true' if px else 'false', f, 'true' if py else 'false')] = d
    ecrire(os.path.join(A, 'blockstates/atelier_cuisine.json'), {'variants': v})
    ancien = os.path.join(A, 'models/block/atelier_cuisine.json')
    if os.path.exists(ancien):
        os.remove(ancien)


def ecrire(chemin, data):
    with open(chemin, 'w', encoding='utf-8') as f:
        json.dump(data, f, ensure_ascii=False, indent=2)
        f.write('\n')


def main():
    os.makedirs(TEX, exist_ok=True)
    images = {'dessus': dessus(), 'face': cote(True), 'cote': cote(False), 'dessous': dessous()}
    for nom, t in images.items():
        t.image().save(os.path.join(TEX, nom + '.png'))
    modeles()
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
