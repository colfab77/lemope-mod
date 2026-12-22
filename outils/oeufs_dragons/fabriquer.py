#!/usr/bin/env python3
"""Oeufs des dragons legendaires (entite animee comme les oeufs de papillon) : modele, animations, textures, icones, noms.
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
    ('terre', 'Œuf de Dragon de Terre', 0x8A5A34, 0xFFA028),
    ('lumiere', 'Œuf de Dragon de Lumière', 0xF4F0E4, 0xEEBA42),
    ('fleur', 'Œuf de Dragon Fleur', 0x4E8030, 0xD6286E),
    ('tarasque', 'Œuf de Tarasque', 0x7E2622, 0xC8983E),
    ('nuit', 'Œuf de Petit Dragon Nocturne', 0x14142A, 0xB0CEFF),
    ('long', "Œuf de Dragon Long d'Orient", 0x184A8E, 0xF0B040),
    ('lent', 'Œuf de Petit Dragon Lent', 0x526A7C, 0xB0683A),
    ('phenix', 'Œuf de Phénix', 0x96181F, 0xFFCE56),
    ('dragonnet', "Œuf de Dragonnet d'épaule", 0x703EA4, 0x40AABE),
    ('cocatrix', 'Œuf de Cocatrix', 0xC87A22, 0x3E7A4A),
    ('serpent_sonnette', "Œuf de Serpent à sonnette d'Égypte", 0xC48A34, 0x203F8A),
    ('serpent_plumes', 'Œuf de Serpent à plumes', 0x12805C, 0xD02024),
    ('basilic', 'Œuf de Basilic', 0x224230, 0xC4FF28),
    ('serpent_glace', 'Œuf de Serpent des glaces', 0xEAF0F8, 0x4088D6),
    ('serpent_collerette', 'Œuf de Serpent des glaces à collerette', 0xEAF0F8, 0xCE1C26),
]
NOMS_MOBS = {'feu': 'Dragon de Feu', 'glace': 'Dragon de Glace', 'acier': "Dragon d'Acier", 'jungle': 'Dragon de la Jungle',
             'sable': 'Dragon des Dunes', 'eau': "Dragon d'Eau", 'vouivre': 'Vouivre', 'wyverne': "Wyverne d'orage",
             'dore': 'Dragon de Sable', 'simoun': 'Simoun', 'terre': 'Dragon de Terre', 'lumiere': 'Dragon de Lumière',
             'fleur': 'Dragon Fleur', 'nuit': 'Petit Dragon Nocturne', 'long': "Dragon Long d'Orient", 'lent': 'Petit Dragon Lent', 'phenix': 'Phénix'}


def rgb(c):
    return ((c >> 16) & 255, (c >> 8) & 255, c & 255)


def mix(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def texture(nom, base, tache, taille):
    """Coquille lisse, ombree de haut en bas, quelques taches de la couleur du dragon."""
    rnd = random.Random(nom + str(taille))
    base, tache = rgb(base), rgb(tache)
    im = Image.new('RGBA', (taille, taille))
    px = im.load()
    for y in range(taille):
        for x in range(taille):
            c = mix(base, (255, 255, 255), 0.18 * (1 - y / taille))
            c = mix(c, (0, 0, 0), 0.22 * (y / taille))
            c = mix(c, (0, 0, 0), rnd.random() * 0.05)
            px[x, y] = c + (255,)
    for _ in range(taille // 2):
        x, y = rnd.randrange(taille), rnd.randrange(taille)
        for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1)):
            if (dx, dy) == (0, 0) or rnd.random() < 0.5:
                xx, yy = (x + dx) % taille, (y + dy) % taille
                px[xx, yy] = mix(tache, px[xx, yy][:3], 0.25) + (255,)
    return im


def icone(nom, base, tache):
    """Icone 16x16 de l'objet : un oeuf vu de face."""
    plein = texture(nom, base, tache, 16)
    im = Image.new('RGBA', (16, 16))
    # demi-largeur de l'oeuf par ligne (haut -> bas)
    larg = [2, 3, 4, 4, 5, 5, 5, 6, 6, 6, 6, 5, 5, 4, 3, 0]
    for y in range(16):
        w = larg[y]
        for x in range(8 - w, 8 + w):
            c = plein.getpixel((x, y))[:3]
            if x == 8 - w or y == 14:
                c = mix(c, (0, 0, 0), 0.35)
            elif x == 9 - w and y < 8:
                c = mix(c, (255, 255, 255), 0.3)
            im.putpixel((x, y), c + (255,))
    return im


def ecrire(chemin, donnees):
    os.makedirs(os.path.dirname(chemin), exist_ok=True)
    with open(chemin, 'w', encoding='utf-8') as f:
        json.dump(donnees, f, ensure_ascii=False, indent=2)
        f.write('\n')


def cube(x, y, z, w, h, u, v):
    """Cube centre (taille w x h x w) ; chaque face prend un morceau de la texture 32x32."""
    faces = {}
    for i, f in enumerate(('north', 'east', 'south', 'west')):
        faces[f] = {'uv': [(u + i * w) % (32 - w), v], 'uv_size': [w, h]}
    faces['up'] = {'uv': [u, (v + h) % (32 - w)], 'uv_size': [w, w]}
    faces['down'] = {'uv': [u, (v + h) % (32 - w)], 'uv_size': [w, w]}
    return {'origin': [x - w / 2, y, z - w / 2], 'size': [w, h, w], 'uv': faces}


# oeuf en 5 tranches, plus gros qu'un oeuf de papillon
GEO = {'format_version': '1.12.0', 'minecraft:geometry': [{
    'description': {'identifier': 'geometry.oeuf_dragon', 'texture_width': 32, 'texture_height': 32,
                    'visible_bounds_width': 2, 'visible_bounds_height': 2, 'visible_bounds_offset': [0, 0.75, 0]},
    'bones': [{'name': 'oeuf', 'pivot': [0, 0, 0], 'cubes': [
        cube(0, 0, 0, 6, 1, 0, 0), cube(0, 1, 0, 9, 5, 2, 2), cube(0, 6, 0, 8, 3, 4, 9),
        cube(0, 9, 0, 6, 2, 1, 14), cube(0, 11, 0, 4, 1, 6, 20)]}]}]}


def rot(t, z, x=0):
    return {str(round(t, 2)): {'vector': [x, 0, z]}}


def anim():
    balance = {}
    for t, z in ((0, 0), (0.75, 4), (1.5, 0), (2.25, -4), (3.0, 0)):
        balance.update(rot(t, z))
    tremble = {}
    for t, z in ((0, -9), (0.15, 9), (0.3, -9), (0.45, 9), (0.6, -9)):
        tremble.update(rot(t, z, 3 if z > 0 else -3))
    saut = {'0.0': {'vector': [0, 0, 0]}, '0.3': {'vector': [0, 0.6, 0]}, '0.6': {'vector': [0, 0, 0]}}
    return {'format_version': '1.8.0', 'geckolib_format_version': 2, 'animations': {
        'balance': {'loop': True, 'animation_length': 3.0, 'bones': {'oeuf': {'rotation': balance}}},
        'tremble': {'loop': True, 'animation_length': 0.6, 'bones': {'oeuf': {'rotation': tremble, 'position': saut}}}}}


def main():
    ecrire(f'{A}/geo/oeuf_dragon.geo.json', GEO)
    ecrire(f'{A}/animations/oeuf_dragon.animation.json', anim())
    lang_f = f'{A}/lang/en_us.json'
    lang = json.load(open(lang_f, encoding='utf-8'))
    lang['entity.lemopemodv2.oeuf_dragon'] = 'Œuf de dragon'
    for nom, affiche, base, tache in OEUFS:
        rid = f'oeuf_dragon_{nom}'
        os.makedirs(f'{A}/textures/entities/dragons', exist_ok=True)
        texture(nom, base, tache, 32).save(f'{A}/textures/entities/dragons/{rid}.png')
        icone(nom, base, tache).save(f'{A}/textures/items/{rid}.png')
        ecrire(f'{A}/models/item/{rid}.json', {'parent': 'item/generated', 'textures': {'layer0': f'lemopemodv2:items/{rid}'}})
        lang.pop(f'block.lemopemodv2.{rid}', None)
        lang[f'item.lemopemodv2.{rid}'] = affiche
        # les oeufs d'apparition du creatif ne doivent pas se confondre avec les vrais oeufs
        cle = f'item.lemopemodv2.dragon_{nom}_spawn_egg'
        if cle in lang:
            lang[cle] = f"Œuf d'apparition : {NOMS_MOBS[nom]}"
    ecrire(lang_f, lang)
    print('ok :', len(OEUFS), 'oeufs')


if __name__ == '__main__':
    main()
