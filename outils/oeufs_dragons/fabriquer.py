#!/usr/bin/env python3
"""Oeufs des dragons legendaires : textures 16x16, modeles de bloc et d'objet, etats, butin, noms.
Usage : python3 outils/oeufs_dragons/fabriquer.py  (depuis la racine du depot)"""
import json, os, random
from PIL import Image

A = 'src/main/resources/assets/lemopemodv2'
D = 'src/main/resources/data/lemopemodv2'
# nom, nom affiche, couleur de la coquille, couleur des taches (memes teintes que les oeufs d'apparition)
OEUFS = [
    ('feu', 'Œuf de Dragon de Feu', 0xA8281C, 0xFFC030),
    ('glace', 'Œuf de Dragon de Glace', 0xCDEBFF, 0x2A4A90),
    ('acier', "Œuf de Dragon d'Acier", 0x8E949E, 0x24262C),
    ('jungle', 'Œuf de Dragon de la Jungle', 0x3E7A26, 0xE8C03A),
    ('sable', 'Œuf de Dragon des Dunes', 0xB48A52, 0x4A2E18),
    ('eau', "Œuf de Dragon d'Eau", 0x1A5A82, 0x50F0DC),
    ('vouivre', 'Œuf de Vouivre', 0x5A2E7A, 0xFF2A3A),
    ('wyverne', "Œuf de Wyverne d'orage", 0x5C6880, 0xFFF060),
    ('dore', 'Œuf de Dragon de Sable', 0xF0C040, 0x9A1418),
    ('simoun', 'Œuf de Simoun', 0xD8803A, 0x3A2010),
]
NOMS_MOBS = {'feu': 'Dragon de Feu', 'glace': 'Dragon de Glace', 'acier': "Dragon d'Acier", 'jungle': 'Dragon de la Jungle',
             'sable': 'Dragon des Dunes', 'eau': "Dragon d'Eau", 'vouivre': 'Vouivre', 'wyverne': "Wyverne d'orage",
             'dore': 'Dragon de Sable', 'simoun': 'Simoun'}


def rgb(c):
    return ((c >> 16) & 255, (c >> 8) & 255, c & 255)


def mix(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def texture(nom, base, tache):
    rnd = random.Random(nom)
    base, tache = rgb(base), rgb(tache)
    im = Image.new('RGBA', (16, 16))
    px = im.load()
    for y in range(16):
        for x in range(16):
            # ecailles en quinconce : bord sombre en bas de chaque ecaille, lumiere en haut a gauche
            dec = 2 if (y // 3) % 2 else 0
            ex, ey = (x + dec) % 4, y % 3
            c = base
            if ey == 2:
                c = mix(c, (0, 0, 0), 0.28)
            elif ey == 0 and ex in (1, 2):
                c = mix(c, (255, 255, 255), 0.18)
            # ombre douce vers le bas et la droite
            c = mix(c, (0, 0, 0), 0.02 * (y / 3 + x / 6))
            c = mix(c, (0, 0, 0), rnd.random() * 0.08)
            px[x, y] = c + (255,)
    # taches de la couleur du dragon
    for _ in range(9):
        x, y = rnd.randrange(16), rnd.randrange(16)
        for dx, dy in ((0, 0), (1, 0), (0, 1)):
            if rnd.random() < 0.8 or (dx, dy) == (0, 0):
                xx, yy = (x + dx) % 16, (y + dy) % 16
                px[xx, yy] = mix(tache, px[xx, yy][:3], 0.2) + (255,)
    return im


def ecrire(chemin, donnees):
    os.makedirs(os.path.dirname(chemin), exist_ok=True)
    with open(chemin, 'w', encoding='utf-8') as f:
        json.dump(donnees, f, ensure_ascii=False, indent=2)
        f.write('\n')


def cube(a, b):
    faces = {f: {'texture': '#oeuf'} for f in ('north', 'south', 'east', 'west', 'up', 'down')}
    return {'from': a, 'to': b, 'faces': faces}


# forme d'oeuf en 5 tranches (comme l'oeuf du dragon de l'End, en plus petit)
MODELE = {
    'parent': 'block/block',
    'textures': {'particle': '#oeuf'},
    'display': {'gui': {'rotation': [30, 45, 0], 'translation': [0, 2, 0], 'scale': [0.9, 0.9, 0.9]},
                'ground': {'translation': [0, 3, 0], 'scale': [0.5, 0.5, 0.5]},
                'fixed': {'scale': [0.8, 0.8, 0.8]},
                'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.5, 0.5, 0.5]},
                'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, 3, 0], 'scale': [0.6, 0.6, 0.6]}},
    'elements': [cube([5, 0, 5], [11, 1, 11]), cube([4, 1, 4], [12, 6, 12]), cube([5, 6, 5], [11, 9, 11]),
                 cube([6, 9, 6], [10, 11, 10]), cube([7, 11, 7], [9, 12, 9])],
}


def main():
    ecrire(f'{A}/models/block/oeuf_dragon.json', MODELE)
    lang_f = f'{A}/lang/en_us.json'
    lang = json.load(open(lang_f, encoding='utf-8'))
    for nom, affiche, base, tache in OEUFS:
        rid = f'oeuf_dragon_{nom}'
        tex = f'{A}/textures/blocks/{rid}.png'
        os.makedirs(os.path.dirname(tex), exist_ok=True)
        texture(nom, base, tache).save(tex)
        ecrire(f'{A}/models/block/{rid}.json', {'parent': 'lemopemodv2:block/oeuf_dragon', 'textures': {'oeuf': f'lemopemodv2:blocks/{rid}'}})
        ecrire(f'{A}/models/item/{rid}.json', {'parent': f'lemopemodv2:block/{rid}'})
        ecrire(f'{A}/blockstates/{rid}.json', {'variants': {f'couvee={i}': {'model': f'lemopemodv2:block/{rid}'} for i in range(8)}})
        ecrire(f'{D}/loot_tables/blocks/{rid}.json', {'type': 'minecraft:block', 'pools': [
            {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'lemopemodv2:{rid}'}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
        lang[f'block.lemopemodv2.{rid}'] = affiche
        # les oeufs d'apparition du creatif ne doivent pas se confondre avec les vrais oeufs
        cle = f'item.lemopemodv2.dragon_{nom}_spawn_egg'
        if cle in lang:
            lang[cle] = f"Œuf d'apparition : {NOMS_MOBS[nom]}"
    ecrire(lang_f, lang)
    print('ok :', len(OEUFS), 'oeufs')


if __name__ == '__main__':
    main()
