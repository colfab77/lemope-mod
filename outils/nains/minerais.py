"""Fabrique les fichiers des nouveaux minerais (nain/MineraisNains.java) : textures 16x16, blockstates, modeles,
tables de butin, recettes (four, haut fourneau, blocs de stockage), etiquettes forge et noms francais.

    python3 outils/nains/minerais.py        (depuis la racine du depot)

Le mithril brut n'a volontairement AUCUNE recette de four : ce sont les nains qui le travaillent (taxe).
"""
import json
import os
import random
import colorsys
from PIL import Image

RES = 'src/main/resources'
A = RES + '/assets/lemopemodv2'
D = RES + '/data/lemopemodv2'
F = RES + '/data/forge/tags'
MOD = 'lemopemodv2'

# id, nom, sorte (metal/gemme), couleur principale, monde (surface/nether/end), article (de / d'), forme du produit, xp au four
MINERAIS = [
    ('etain', 'Étain', 'metal', '#B9B9A6', 'surface', 0.5),
    ('argent', 'Argent', 'metal', '#DCE2EA', 'surface', 0.8),
    ('orichalque', 'Orichalque', 'metal', '#E3A24A', 'surface', 0.9),
    ('platine', 'Platine', 'metal', '#DDE9EC', 'surface', 1.0),
    ('lihrium', 'Lihrium', 'metal', '#4FCFBE', 'surface', 0.9),
    ('ferrocendre', 'Ferrocendre', 'metal', '#4A4044', 'surface', 1.0),
    ('ithildin', 'Ithildin', 'metal', '#E6F2FF', 'surface', 1.2),
    ('mithril', 'Mithril', 'metal', '#B7D4EE', 'surface', 0),
    ('iridium', 'Iridium', 'metal', '#A9B6F0', 'surface', 1.4),
    ('adamantium', 'Adamantium', 'metal', '#2F8C7C', 'surface', 2.0),
    ('oricron', 'Oricron', 'metal', '#C02A2E', 'surface', 2.0),  # textures refaites par outils/givrelithe_oricron
    ('saphir', 'Saphir', 'gemme', '#2E5BE0', 'surface', 1.0),
    ('sombrelite', 'Sombrelite', 'gemme', '#5A2F86', 'surface', 1.2),
    ('pierre_runique', 'Pierre-runique', 'eclat', '#FFA032', 'surface', 0.7),
    ('pyrocharbon', 'Pyrocharbon', 'charbon', '#FF6A1A', 'surface', 0.3),
    ('ambrefeu', 'Ambrefeu', 'gemme', '#FF9A20', 'nether', 1.0),
    ('soufre', 'Soufre', 'poudre', '#E8D840', 'nether', 0.3),
    ('aetherium', 'Aetherium', 'gemme', '#C890FF', 'end', 1.5),
]


def hx(h):
    h = h.lstrip('#')
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))


def ramp(h, n=5):
    """5 teintes du sombre au clair, ombres vers le bleu, lumieres vers le jaune."""
    r, g, b = [c / 255 for c in hx(h)]
    hh, s, v = colorsys.rgb_to_hsv(r, g, b)
    out = []
    for k in range(-2, 3):
        h2 = (hh + (0.70 - hh) * 0.05 * -k if k < 0 else hh + (0.15 - hh) * 0.04 * k) % 1
        v2 = max(0.08, min(1, v * (1 + 0.22 * k) + (0.05 * k if k > 0 else 0)))
        s2 = max(0, min(1, s * (1 - 0.1 * k)))
        out.append(tuple(int(c * 255) for c in colorsys.hsv_to_rgb(h2, s2, v2)) + (255,))
    return out


def de(nom):
    return ("d'" if nom[0].lower() in 'aeiouéèêh' else 'de ') + nom.lower()


BASES = {
    'surface': [(104, 104, 104), (116, 116, 116), (127, 127, 127), (138, 138, 138), (150, 150, 150)],
    'nether': [(82, 30, 30), (98, 38, 38), (111, 52, 50), (124, 62, 60), (140, 74, 70)],
    'end': [(196, 197, 132), (206, 208, 148), (219, 222, 158), (228, 232, 170), (238, 240, 184)],
}


def pierre(monde, rnd):
    pal = BASES[monde]
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            v = rnd.random() + rnd.random()
            im.putpixel((x, y), pal[min(4, int(v * 2.5))] + (255,))
    return im


def taches(im, couleur, rnd, nb=6, eclat=False):
    r = ramp(couleur)
    pris = set()
    for _ in range(nb):
        for _essai in range(40):
            cx, cy = rnd.randint(1, 13), rnd.randint(1, 13)
            if all(abs(cx - a) + abs(cy - b) > 3 for a, b in pris):
                break
        pris.add((cx, cy))
        forme = [(0, 0), (1, 0), (0, 1), (1, 1)] if rnd.random() < 0.6 else [(0, 0), (1, 0), (2, 0), (1, 1)]
        if rnd.random() < 0.5:
            forme.append((rnd.choice([-1, 2]), rnd.choice([0, 1])))
        for dx, dy in forme:
            x, y = cx + dx, cy + dy
            if 0 <= x < 16 and 0 <= y < 16:
                # contour sombre en bas a droite, clair en haut a gauche
                c = r[3] if (dx, dy) == (0, 0) else r[2] if dy == 0 else r[1]
                im.putpixel((x, y), c)
        if eclat:
            im.putpixel((cx, cy), r[4])
    return im


def masque(lignes):
    return [(x, y) for y, l in enumerate(lignes) for x, ch in enumerate(l) if ch != '.']


LINGOT = [
    '................',
    '................',
    '................',
    '................',
    '................',
    '.....33333333...',
    '....3444444443..',
    '...344444444432.',
    '..23333333333321',
    '..23333333333221',
    '..22333333332211',
    '..22222222222211',
    '...1111111111111',
    '................',
    '................',
    '................',
]

BRUT = [
    '................',
    '................',
    '.......22.......',
    '.....223322.....',
    '....23343321....',
    '...2334433221...',
    '...23344332211..',
    '..223333222211..',
    '..2233322221111.',
    '..1223222211111.',
    '...12222211111..',
    '....111211111...',
    '......11111.....',
    '................',
    '................',
    '................',
]

GEMME = [
    '................',
    '................',
    '.....222222.....',
    '....24433332....',
    '...2443333332...',
    '..244433333332..',
    '..222222222222..',
    '...2333332221...',
    '....23333221....',
    '.....233221.....',
    '......2321......',
    '.......21.......',
    '................',
    '................',
    '................',
    '................',
]

ECLAT = [
    '................',
    '........22......',
    '.......2332.....',
    '......233332....',
    '.....2333332....',
    '....23333332....',
    '....233333321...',
    '...2333333321...',
    '...2333333221...',
    '..23333332211...',
    '..2333332211....',
    '..222333211.....',
    '...1122211......',
    '.....111........',
    '................',
    '................',
]

TAS = [
    '................',
    '................',
    '................',
    '................',
    '................',
    '.......44.......',
    '......4433......',
    '.....443332.....',
    '....44333322....',
    '...4433333222...',
    '..443333322221..',
    '.43333332222211.',
    '.12222222221111.',
    '..111111111111..',
    '................',
    '................',
]


def dessine(forme, couleur, rnd, bruit=0.0):
    r = ramp(couleur)
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, l in enumerate(forme):
        for x, ch in enumerate(l):
            if ch == '.':
                continue
            k = int(ch)
            if bruit and rnd.random() < bruit:
                k = max(0, min(4, k + rnd.choice([-1, 1])))
            im.putpixel((x, y), r[k])
    return im


def contour(im, couleur):
    """Liseré tres sombre autour de l'objet (lisible sur tous les fonds)."""
    sombre = tuple(int(c * 0.35) for c in hx(couleur)) + (255,)
    out = im.copy()
    for y in range(16):
        for x in range(16):
            if im.getpixel((x, y))[3]:
                continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                u, v = x + dx, y + dy
                if 0 <= u < 16 and 0 <= v < 16 and im.getpixel((u, v))[3]:
                    out.putpixel((x, y), sombre)
                    break
    return out


def produit(id_, sorte, couleur, rnd):
    if sorte == 'metal':
        return contour(dessine(BRUT, couleur, rnd, 0.25), couleur)
    if sorte == 'gemme':
        return contour(dessine(GEMME, couleur, rnd), couleur)
    if sorte == 'poudre':
        return dessine(TAS, couleur, rnd, 0.3)
    if sorte == 'charbon':
        im = contour(dessine(BRUT, '#2A2426', rnd, 0.3), '#2A2426')
        for _ in range(7):
            x, y = rnd.randint(4, 11), rnd.randint(4, 10)
            if im.getpixel((x, y))[3]:
                im.putpixel((x, y), ramp(couleur)[rnd.choice([2, 3, 4])])
        return im
    # eclat de pierre-runique : eclat de pierre grise avec une rune orange
    im = contour(dessine(ECLAT, '#77757A', rnd, 0.2), '#77757A')
    r = ramp(couleur)
    for x, y in [(7, 4), (7, 5), (7, 6), (7, 7), (7, 8), (7, 9), (6, 5), (8, 6), (6, 7), (8, 8)]:
        im.putpixel((x, y), r[4] if y < 7 else r[3])
    return im


def bloc_stockage(sorte, couleur, rnd):
    r = ramp(couleur)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            bord = x in (0, 15) or y in (0, 15)
            if sorte == 'metal':
                k = 1 if bord else (3 if (x + y) % 7 == 0 else 2) if y > 1 else 3
                if x in (1, 14) or y in (1, 14):
                    k = 3 if (x == 1 or y == 1) else 1
            else:
                # facettes en losange
                d = (abs(x - 7.5) + abs(y - 7.5))
                k = 1 if bord else 4 if int(d) % 5 == 0 else 3 if (x + y) % 2 == 0 else 2
            im.putpixel((x, y), r[k])
    if sorte == 'eclat':
        for x, y in [(7, 3), (7, 4), (7, 5), (7, 6), (7, 7), (7, 8), (7, 9), (7, 10), (7, 11), (6, 5), (5, 4), (8, 7), (9, 6), (6, 9), (8, 10)]:
            im.putpixel((x, y), (255, 200, 90, 255))
    return im


def ecrire(chemin, donnees):
    os.makedirs(os.path.dirname(chemin), exist_ok=True)
    with open(chemin, 'w', encoding='utf-8') as f:
        json.dump(donnees, f, indent=2, ensure_ascii=False)
        f.write('\n')


def modele_bloc(nom, texture):
    ecrire('%s/blockstates/%s.json' % (A, nom), {'variants': {'': {'model': '%s:block/%s' % (MOD, nom)}}})
    ecrire('%s/models/block/%s.json' % (A, nom), {'parent': 'block/cube_all', 'textures': {'all': '%s:blocks/%s' % (MOD, texture)}})
    ecrire('%s/models/item/%s.json' % (A, nom), {'parent': '%s:block/%s' % (MOD, nom)})


def modele_objet(nom):
    ecrire('%s/models/item/%s.json' % (A, nom), {'parent': 'item/generated', 'textures': {'layer0': '%s:items/%s' % (MOD, nom)}})


def butin_minerai(minerai, prod, poudre):
    prend = [{'function': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune', 'formula': 'minecraft:ore_drops'},
             {'function': 'minecraft:explosion_decay'}]
    if poudre:
        prend = [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 2, 'max': 4}},
                 {'function': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune', 'formula': 'minecraft:uniform_bonus_count',
                  'parameters': {'bonusMultiplier': 1}}, {'function': 'minecraft:explosion_decay'}]
    soie = {'condition': 'minecraft:match_tool', 'predicate': {'enchantments': [{'enchantment': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}
    ecrire('%s/loot_tables/blocks/%s.json' % (D, minerai), {
        'type': 'minecraft:block',
        'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:alternatives', 'children': [
            {'type': 'minecraft:item', 'conditions': [soie], 'name': '%s:%s' % (MOD, minerai)},
            {'type': 'minecraft:item', 'functions': prend, 'name': '%s:%s' % (MOD, prod)}]}]}]})


def butin_simple(nom):
    ecrire('%s/loot_tables/blocks/%s.json' % (D, nom), {
        'type': 'minecraft:block',
        'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': '%s:%s' % (MOD, nom)}],
                   'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})


def cuisson(nom, entree, sortie, xp, haut_fourneau):
    t, temps = ('blasting', 100) if haut_fourneau else ('smelting', 200)
    ecrire('%s/recipes/%s.json' % (D, nom), {'type': 'minecraft:' + t, 'ingredient': {'item': entree}, 'result': sortie,
                                             'experience': xp, 'cookingtime': temps})


def stockage(objet, bloc):
    ecrire('%s/recipes/%s.json' % (D, bloc), {'type': 'minecraft:crafting_shaped', 'pattern': ['###', '###', '###'],
                                              'key': {'#': {'item': '%s:%s' % (MOD, objet)}}, 'result': {'item': '%s:%s' % (MOD, bloc)}})
    ecrire('%s/recipes/%s_depuis_%s.json' % (D, objet, bloc), {'type': 'minecraft:crafting_shapeless',
                                                               'ingredients': [{'item': '%s:%s' % (MOD, bloc)}],
                                                               'result': {'item': '%s:%s' % (MOD, objet), 'count': 9}})


COMMUNES = {}


def etiquette(chemin, valeurs):
    # etiquettes communes a plusieurs minerais (ingots, ores...) : on cumule au lieu d'ecraser
    valeurs = COMMUNES.get(chemin, []) + [v for v in valeurs if v not in COMMUNES.get(chemin, [])]
    COMMUNES[chemin] = valeurs
    ecrire('%s/%s.json' % (F, chemin), {'replace': False, 'values': valeurs})


def main():
    noms = {}
    for id_, nom, sorte, couleur, monde, xp in MINERAIS:
        rnd = random.Random(id_)
        minerai, bloc = 'minerai_' + id_, 'bloc_' + id_
        prod = id_ + '_brut' if sorte == 'metal' else 'eclat_runique' if sorte == 'eclat' else id_

        # textures
        im = pierre(monde, rnd)
        if sorte == 'charbon':
            taches(im, '#2A2426', rnd, 6)
            for _ in range(5):
                im.putpixel((rnd.randint(1, 14), rnd.randint(1, 14)), ramp(couleur)[3])
        elif sorte == 'eclat':
            for x, y in [(4, 3), (4, 4), (4, 5), (4, 6), (5, 4), (3, 5), (11, 9), (11, 10), (11, 11), (11, 12), (10, 10), (12, 11), (8, 2), (9, 3)]:
                im.putpixel((x, y), ramp(couleur)[4 if y % 2 else 3])
        else:
            taches(im, couleur, rnd, 6 if sorte == 'metal' else 5, eclat=sorte == 'gemme')
        os.makedirs(A + '/textures/blocks', exist_ok=True)
        os.makedirs(A + '/textures/items', exist_ok=True)
        im.save('%s/textures/blocks/%s.png' % (A, minerai))
        bloc_stockage(sorte, '#77757A' if sorte == 'eclat' else '#2A2426' if sorte == 'charbon' else couleur, rnd).save(
            '%s/textures/blocks/%s.png' % (A, bloc))
        produit(id_, sorte, couleur, rnd).save('%s/textures/items/%s.png' % (A, prod))
        modele_bloc(minerai, minerai)
        modele_bloc(bloc, bloc)
        modele_objet(prod)
        butin_minerai(minerai, prod, sorte == 'poudre')
        butin_simple(bloc)
        stockage(prod, bloc)

        mi, pi = '%s:%s' % (MOD, minerai), '%s:%s' % (MOD, prod)
        if sorte == 'metal':
            lingot = 'lingot_' + id_
            contour(dessine(LINGOT, couleur, rnd), couleur).save('%s/textures/items/%s.png' % (A, lingot))
            modele_objet(lingot)
            # le bloc de stockage d'un metal se fait avec les lingots
            stockage(lingot, bloc)
            os.remove('%s/recipes/%s_depuis_%s.json' % (D, prod, bloc)) if os.path.exists('%s/recipes/%s_depuis_%s.json' % (D, prod, bloc)) else None
            if id_ != 'mithril':
                for entree, suffixe in ((pi, ''), (mi, '_depuis_minerai')):
                    cuisson('%s%s' % (lingot, suffixe), entree, '%s:%s' % (MOD, lingot), xp, False)
                    cuisson('%s%s_haut_fourneau' % (lingot, suffixe), entree, '%s:%s' % (MOD, lingot), xp, True)
            etiquette('items/ingots/' + id_, ['%s:%s' % (MOD, lingot)])
            etiquette('items/ingots', ['%s:%s' % (MOD, lingot)])
            noms['item.%s.%s' % (MOD, lingot)] = 'Lingot ' + de(nom)
            noms['item.%s.%s' % (MOD, prod)] = nom + ' brut'
        else:
            cuisson('%s_depuis_minerai' % prod, mi, pi, xp, False)
            cuisson('%s_depuis_minerai_haut_fourneau' % prod, mi, pi, xp, True)
            noms['item.%s.%s' % (MOD, prod)] = 'Éclat runique' if sorte == 'eclat' else nom
            if sorte == 'gemme':
                etiquette('items/gems/' + id_, [pi])
                etiquette('items/gems', [pi])
        etiquette('items/ores/' + id_, [mi])
        etiquette('items/ores', [mi])
        etiquette('blocks/ores/' + id_, [mi])
        etiquette('blocks/ores', [mi])
        etiquette('items/storage_blocks/' + id_, ['%s:%s' % (MOD, bloc)])
        noms['block.%s.%s' % (MOD, minerai)] = nom if sorte == 'eclat' else 'Minerai ' + de(nom)
        noms['block.%s.%s' % (MOD, bloc)] = 'Pierre-runique taillée' if sorte == 'eclat' else 'Bloc ' + de(nom)

    # le soufre et le charbon : poudre a canon
    ecrire('%s/recipes/poudre_a_canon_soufre.json' % D, {'type': 'minecraft:crafting_shapeless',
                                                         'ingredients': [{'item': MOD + ':soufre'}, {'tag': 'minecraft:coals'}],
                                                         'result': {'item': 'minecraft:gunpowder', 'count': 2}})
    etiquette('items/dusts/sulfur', [MOD + ':soufre'])
    etiquette('items/ores/silver', [MOD + ':minerai_argent'])
    etiquette('items/ores/tin', [MOD + ':minerai_etain'])
    etiquette('items/ores/platinum', [MOD + ':minerai_platine'])
    etiquette('items/ingots/silver', [MOD + ':lingot_argent'])
    etiquette('items/ingots/tin', [MOD + ':lingot_etain'])
    etiquette('items/ingots/platinum', [MOD + ':lingot_platine'])
    etiquette('items/gems/sapphire', [MOD + ':saphir'])

    noms['itemGroup.tabminerais'] = 'Minerais et métaux'
    chemin = A + '/lang/en_us.json'
    with open(chemin, encoding='utf-8') as f:
        lang = json.load(f)
    lang.update(noms)
    ecrire(chemin, lang)
    print('%d minerais, %d noms' % (len(MINERAIS), len(noms)))


if __name__ == '__main__':
    main()
