"""Fabrique les fichiers des runes des nains (nain/Runes.java) : enclume runique, 11 runes, 3 pierres runiques posees.
Textures 16x16, blockstates, modeles, tables de butin, recettes, noms francais et chapitre « Runes » du guide.

    python3 outils/nains/runes.py        (depuis la racine du depot)
"""
import json
import os
import random
from PIL import Image

import minerais as M

A, D, MOD = M.A, M.D, M.MOD

# id, nom affiche, couleur de la rune (lumineuse), motif 5x7, ingredients (en plus de 2 eclats runiques)
RUNES = [
    ('tonnerre', 'Rune de tonnerre', (110, 210, 255), ['...#.', '..#..', '.####', '..#..', '.#...', '#....', '.....'],
     ['lingot_argent', 'minecraft:redstone']),
    ('fracas', 'Rune de fracas', (255, 170, 40), ['#...#', '.#.#.', '..#..', '#####', '..#..', '.#.#.', '#...#'],
     ['lingot_ferrocendre', 'minecraft:piston']),
    ('braise', 'Rune de braise', (255, 80, 40), ['..#..', '.#.#.', '.#.#.', '#.#.#', '#.#.#', '.###.', '.....'],
     ['ambrefeu', 'minecraft:blaze_powder']),
    ('brise_bouclier', 'Rune brise-bouclier', (215, 215, 225), ['#####', '#...#', '#.#.#', '#..##', '#.#.#', '.#.#.', '..#..'],
     ['lingot_ferrocendre', 'minecraft:flint']),
    ('filon', 'Rune du filon', (255, 222, 70), ['#....', '##...', '.##..', '..##.', '..#.#', '.#..#', '#....'],
     ['lingot_etain', 'minecraft:gold_ingot']),
    ('galerie', 'Rune de galerie', (70, 200, 200), ['#####', '#...#', '#.#.#', '#.#.#', '#...#', '#####', '.....'],
     ['soufre', 'minecraft:iron_ingot']),
    ('fonte', 'Rune de fonte', (255, 140, 30), ['..#..', '.###.', '#####', '..#..', '.###.', '#...#', '#####'],
     ['pyrocharbon', 'pyrocharbon']),
    ('echo', "Rune d'écho", (235, 120, 255), ['..#..', '.#.#.', '#...#', '..#..', '#...#', '.#.#.', '..#..'],
     ['saphir', 'minecraft:glowstone_dust']),
    ('montagne', 'Rune de la montagne', (175, 175, 190), ['.....', '..#..', '.#.#.', '#...#', '#.#.#', '##.##', '#####'],
     ['lingot_ferrocendre', 'minecraft:obsidian']),
    ('racine', 'Rune racine-de-pierre', (110, 210, 100), ['..#..', '..#..', '..#..', '.###.', '#.#.#', '#.#.#', '..#..'],
     ['lingot_platine', '#minecraft:logs']),
    ('ancetres', 'Rune des ancêtres', (255, 215, 90), ['.###.', '#...#', '.###.', '..#..', '#####', '..#..', '.#.#.'],
     ['lingot_mithril', 'minecraft:golden_apple']),
]

# pierres posees : id, nom, couleur, rune dessinee, ingredient central
PIERRES = [
    ('garde', 'Pierre runique de garde', (120, 200, 255), 'brise_bouclier', 'lingot_argent'),
    ('forge', 'Pierre runique de forge', (255, 130, 30), 'fonte', 'ambrefeu'),
    ('beau_temps', 'Pierre runique de beau temps', (255, 230, 110), 'ancetres', 'minecraft:sunflower'),
]

FER = M.ramp('#4A4044')
PIERRE = [(70, 68, 74), (88, 86, 92), (104, 102, 108), (120, 118, 124), (138, 136, 142)]


def rgba(c, a=255):
    return tuple(c[:3]) + (a,)


def sombre(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c[:3]) + (255,)


def motif(nom):
    for r in RUNES:
        if r[0] == nom:
            return r[3]
    raise KeyError(nom)


def grave(im, lignes, x0, y0, couleur, halo=True):
    """Dessine le motif d'une rune : trait lumineux, halo sombre-colore autour."""
    pts = [(x0 + x, y0 + y) for y, l in enumerate(lignes) for x, ch in enumerate(l) if ch == '#']
    if halo:
        for x, y in pts:
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                u, v = x + dx, y + dy
                if 0 <= u < 16 and 0 <= v < 16 and (u, v) not in pts and im.getpixel((u, v))[3]:
                    im.putpixel((u, v), sombre(couleur, 0.45))
    for x, y in pts:
        im.putpixel((x, y), rgba(couleur) if (x + y) % 3 else sombre(couleur, 1.25) if max(couleur) < 205 else (255, 250, 230, 255))


# ------------------------------------------------------------------ textures

def tablette(couleur, lignes, rnd):
    """Rune : tablette de pierre-runique arrondie, motif lumineux."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(1, 15):
        for x in range(3, 13):
            if (x in (3, 12)) and (y in (1, 14)):
                continue
            bord = x in (3, 12) or y in (1, 14)
            k = 0 if bord else 3 if (x == 4 or y == 2) else 1 if (x == 11 or y == 13) else 2
            if not bord and rnd.random() < 0.15:
                k = max(1, min(3, k + rnd.choice([-1, 1])))
            im.putpixel((x, y), PIERRE[k] + (255,))
    grave(im, lignes, 5, 4, couleur)
    return M.contour(im, '#3A383E')


def corps_enclume(rnd):
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            k = 2 if rnd.random() < 0.7 else rnd.choice([1, 3])
            if y in (0, 15) or x in (0, 15):
                k = 1
            im.putpixel((x, y), FER[k])
    # filets d'or et runes orange
    for x in range(16):
        im.putpixel((x, 1), FER[3])
    braise = (255, 150, 40)
    for x, y in [(3, 5), (3, 6), (3, 7), (3, 8), (4, 6), (2, 7), (8, 4), (8, 5), (8, 6), (8, 7), (8, 8), (7, 5), (9, 7), (12, 5), (12, 6), (12, 7), (13, 8),
                 (11, 8), (12, 9)]:
        im.putpixel((x, y), rgba(braise) if (x + y) % 2 else sombre(braise, 0.8))
    return im


def dessus_enclume(rnd):
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            k = 3 if rnd.random() < 0.6 else rnd.choice([2, 4])
            if y in (0, 15) or x in (0, 15):
                k = 1
            im.putpixel((x, y), FER[k])
    # cercle runique au milieu
    braise = (255, 160, 50)
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if 4.2 < d < 5.2:
                im.putpixel((x, y), rgba(braise) if (x * 3 + y) % 4 else sombre(braise, 0.7))
    for x, y in [(7, 5), (7, 6), (7, 7), (7, 8), (7, 9), (8, 5), (8, 9), (6, 7), (9, 7)]:
        im.putpixel((x, y), (255, 230, 150, 255))
    return im


def socle(rnd):
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            joint = y % 8 == 7 or (x + (4 if (y // 8) % 2 else 0)) % 8 == 7
            k = 0 if joint else 2 if rnd.random() < 0.6 else rnd.choice([1, 3])
            im.putpixel((x, y), PIERRE[k] + (255,))
    return im


def menhir(couleur, lignes, rnd):
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            k = 2 if rnd.random() < 0.65 else rnd.choice([1, 3])
            if x in (4, 11):
                k = 1 if x == 11 else 3
            im.putpixel((x, y), PIERRE[k] + (255,))
    grave(im, lignes, 6, 5, couleur)
    return im


def menhir_dessus(couleur, rnd):
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), PIERRE[3 if rnd.random() < 0.6 else 2] + (255,))
    for x, y in [(7, 7), (8, 7), (7, 8), (8, 8)]:
        im.putpixel((x, y), rgba(couleur))
    return im


# ------------------------------------------------------------------ modeles

def face(tex, cote=None):
    f = {'texture': tex}
    if cote:
        f['cullface'] = cote
    return f


def element(de, a, tex, dessus=None, dessous_cull=False):
    faces = {}
    for c in ('north', 'south', 'east', 'west'):
        faces[c] = face(tex)
    faces['up'] = face(dessus or tex)
    faces['down'] = face(tex, 'down' if dessous_cull else None)
    return {'from': de, 'to': a, 'faces': faces}


def modele_enclume():
    nom = 'enclume_runique'
    M.ecrire('%s/models/block/%s.json' % (A, nom), {
        'parent': 'block/block',
        'textures': {'particle': '%s:blocks/%s_corps' % (MOD, nom), 'corps': '%s:blocks/%s_corps' % (MOD, nom),
                     'dessus': '%s:blocks/%s_dessus' % (MOD, nom)},
        'elements': [
            element([2, 0, 2], [14, 4, 14], '#corps', dessous_cull=True),
            element([3, 4, 4], [13, 5, 12], '#corps'),
            element([4, 5, 6], [12, 10, 10], '#corps'),
            element([0, 10, 3], [16, 16, 13], '#corps', '#dessus'),
        ]})
    # le modele est long selon X (tourne vers le nord) ; le bloc prend la direction du regard du joueur
    rot = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
    M.ecrire('%s/blockstates/%s.json' % (A, nom), {'variants': {
        'facing=%s' % k: ({'model': '%s:block/%s' % (MOD, nom), 'y': v} if v else {'model': '%s:block/%s' % (MOD, nom)}) for k, v in rot.items()}})
    M.ecrire('%s/models/item/%s.json' % (A, nom), {'parent': '%s:block/%s' % (MOD, nom)})


def modele_pierre(id_):
    nom = 'pierre_rune_' + id_
    M.ecrire('%s/models/block/%s.json' % (A, nom), {
        'parent': 'block/block',
        'textures': {'particle': '%s:blocks/pierre_rune_socle' % MOD, 'socle': '%s:blocks/pierre_rune_socle' % MOD,
                     'cote': '%s:blocks/%s' % (MOD, nom), 'dessus': '%s:blocks/%s_dessus' % (MOD, nom)},
        'elements': [
            element([2, 0, 2], [14, 3, 14], '#socle', dessous_cull=True),
            element([4, 3, 4], [12, 15, 12], '#cote', '#dessus'),
        ]})
    M.ecrire('%s/blockstates/%s.json' % (A, nom), {'variants': {'': {'model': '%s:block/%s' % (MOD, nom)}}})
    M.ecrire('%s/models/item/%s.json' % (A, nom), {'parent': '%s:block/%s' % (MOD, nom)})


def ingredient(i):
    if i.startswith('#'):
        return {'tag': i[1:]}
    return {'item': i if ':' in i else '%s:%s' % (MOD, i)}


# ------------------------------------------------------------------ guide

def chapitre():
    return {
        'titre': 'Runes des nains',
        'couleur': '#FFA032',
        'icone': 'enclume_runique',
        'pages': [
            {'titre': "L'enclume runique",
             'texte': "Les nains gravent des runes dans les armes, les outils et les armures.\nPose l'objet et une rune, puis frappe.",
             'craft': 'enclume_runique', 'ancres': ['enclume_runique']},
            {'titre': 'Le marteau',
             'texte': "Un curseur va et vient. Frappe (bouton ou espace) quand il passe dans la zone dorée.\n3 coups par rune.\n§l3 parfaits§r : niveau III.\n§l3 points et plus§r : niveau II.\nSinon : niveau I."},
            {'titre': 'Emplacements',
             'texte': "Un objet porte 1 rune.\nRenforce-le sur l'enclume avec 2 lingots :\n§lferrocendre§r = 2 runes,\n§lmithril§r = 3 runes.\n§8« Retirer » rend la dernière rune (son niveau est perdu).",
             'objets': ['lingot_ferrocendre', 'lingot_mithril']},
            {'titre': "Runes d'arme",
             'texte': "§bTonnerre§r : foudre sur les coups critiques.\n§6Fracas§r : coup chargé, onde de choc.\n§cBraise§r : feu, ronge l'armure.\n§7Brise-bouclier§r : perce l'armure.",
             'objets': ['rune_tonnerre', 'rune_fracas', 'rune_braise', 'rune_brise_bouclier']},
            {'titre': "Runes d'outil",
             'texte': "§eFilon§r : mine toute la veine.\n§3Galerie§r : creuse en 3×3.\n§6Fonte§r : le minerai sort fondu.\n§dÉcho§r : accroupi, montre le minerai proche.\n§8Accroupi : Filon et Galerie se reposent.",
             'objets': ['rune_filon', 'rune_galerie', 'rune_fonte', 'rune_echo']},
            {'titre': "Runes d'armure",
             'texte': "§8Montagne§r : moins de dégâts.\n§2Racine-de-pierre§r : moins de recul.\n§eAncêtres§r : te sauve de la mort, puis se recharge (un jour).\n§8Les pièces s'additionnent.",
             'objets': ['rune_montagne', 'rune_racine', 'rune_ancetres']},
            {'titre': 'Fabriquer les runes',
             'texte': "2 éclats runiques et deux ingrédients, sur l'établi.\nLes éclats viennent de la pierre-runique (sous y 40).",
             'craft': 'rune_tonnerre', 'ancres': ['rune_tonnerre']},
            {'titre': 'Pierres runiques',
             'texte': "À poser.\n§bGarde§r : pas de monstre à 24 blocs.\n§6Forge§r : fours 2 fois plus rapides.\n§eBeau temps§r : arrête la pluie.",
             'objets': ['pierre_rune_garde', 'pierre_rune_forge', 'pierre_rune_beau_temps']},
        ]}


def main():
    os.makedirs(A + '/textures/blocks', exist_ok=True)
    os.makedirs(A + '/textures/items', exist_ok=True)
    noms = {}

    # enclume
    rnd = random.Random('enclume')
    corps_enclume(rnd).save('%s/textures/blocks/enclume_runique_corps.png' % A)
    dessus_enclume(rnd).save('%s/textures/blocks/enclume_runique_dessus.png' % A)
    modele_enclume()
    M.butin_simple('enclume_runique')
    M.ecrire('%s/recipes/enclume_runique.json' % D, {'type': 'minecraft:crafting_shaped', 'pattern': ['FEF', ' A '],
                                                     'key': {'F': ingredient('lingot_ferrocendre'), 'E': ingredient('eclat_runique'),
                                                             'A': ingredient('minecraft:anvil')},
                                                     'result': {'item': '%s:enclume_runique' % MOD}})
    noms['block.%s.enclume_runique' % MOD] = 'Enclume runique'

    # runes
    for id_, nom, couleur, lignes, ingr in RUNES:
        r = random.Random(id_)
        tablette(couleur, lignes, r).save('%s/textures/items/rune_%s.png' % (A, id_))
        M.modele_objet('rune_' + id_)
        M.ecrire('%s/recipes/rune_%s.json' % (D, id_), {'type': 'minecraft:crafting_shapeless',
                                                         'ingredients': [ingredient('eclat_runique'), ingredient('eclat_runique')] + [ingredient(i) for i in ingr],
                                                         'result': {'item': '%s:rune_%s' % (MOD, id_)}})
        noms['item.%s.rune_%s' % (MOD, id_)] = nom

    # pierres posees
    rnd = random.Random('socle')
    socle(rnd).save('%s/textures/blocks/pierre_rune_socle.png' % A)
    for id_, nom, couleur, dessin, centre in PIERRES:
        r = random.Random('pierre' + id_)
        menhir(couleur, motif(dessin), r).save('%s/textures/blocks/pierre_rune_%s.png' % (A, id_))
        menhir_dessus(couleur, r).save('%s/textures/blocks/pierre_rune_%s_dessus.png' % (A, id_))
        modele_pierre(id_)
        M.butin_simple('pierre_rune_' + id_)
        M.ecrire('%s/recipes/pierre_rune_%s.json' % (D, id_), {'type': 'minecraft:crafting_shaped', 'pattern': [' E ', 'EXE', 'PPP'],
                                                               'key': {'E': ingredient('eclat_runique'), 'X': ingredient(centre),
                                                                       'P': ingredient('minecraft:stone_bricks')},
                                                               'result': {'item': '%s:pierre_rune_%s' % (MOD, id_)}})
        noms['block.%s.pierre_rune_%s' % (MOD, id_)] = nom

    # noms
    chemin = A + '/lang/en_us.json'
    with open(chemin, encoding='utf-8') as f:
        lang = json.load(f)
    lang.update(noms)
    M.ecrire(chemin, lang)

    # guide
    M.ecrire(A + '/guide/runes.json', chapitre())
    livre = A + '/guide/livre.json'
    with open(livre, encoding='utf-8') as f:
        l = json.load(f)
    if 'runes' not in l['chapitres']:
        i = l['chapitres'].index('minerais') + 1 if 'minerais' in l['chapitres'] else len(l['chapitres'])
        l['chapitres'].insert(i, 'runes')
        M.ecrire(livre, l)
    print('enclume, %d runes, %d pierres, %d noms' % (len(RUNES), len(PIERRES), len(noms)))


if __name__ == '__main__':
    main()
