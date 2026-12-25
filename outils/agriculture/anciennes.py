"""Les plantes d'avant (Minecraft et anciennes du mod) dans le systeme a qualites, et leurs butins quand on les casse.
 - culture_<id> : 4 stades + tuteur, avec les textures deja en place (celles de Minecraft pour le ble, les carottes...) ;
 - loot_tables des blocs murs : la graine revient toujours, et la recolte aussi (avant : l'une OU l'autre, au hasard).
Usage : python3 outils/agriculture/anciennes.py, depuis la racine."""
import json
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ICI)
from fabriquer import A, RACINE, MODELE, ecrire_json  # noqa: E402
from plantes import ANCIENNES  # noqa: E402

VANILLE = {'ble': ['wheat_stage%d' % i for i in (1, 3, 5, 7)], 'carotte': ['carrots_stage%d' % i for i in range(4)],
           'patate': ['potatoes_stage%d' % i for i in range(4)], 'betterave': ['beetroots_stage%d' % i for i in range(4)]}
# stade affiche pour les 4 stades, selon le nombre de dessins ; le dernier dessin est garde pour la plante mure
STADES = {2: (0, 0, 0, 1), 3: (0, 1, 1, 2), 4: (0, 1, 2, 3)}
HORS = ('tige_or', 'plantain')

# bloc mur : graine, [(recolte, min, max)]
BUTINS = {
    'saladestage_2': ('saladeseed', [('salade', 1, 3)]),
    'menthephase_1': ('menthegraine', [('menthefeuille', 1, 3)]),
    'mandragorephase_2': ('mandragoreseed', [('mandragoreitem', 1, 2)]),
    'ortiephase_2': ('ortieseed', [('feuilleortie', 1, 3)]),
    'rizphase_3': ('rizseed', [('riz', 2, 3)]),
    'gingembrephase_2': ('gingembre', [('gingembre', 1, 3)]),
    'chevrefeillephase_2': ('chevrefeilleseed', [('fleure_chevrefeille', 1, 2), ('feuille_chevrefeille', 1, 3)]),
    'fleuredelunephase_2': ('fleuredeluneseed', [('fleuredelunefruit', 1, 2)]),
    'fleureetoilephase_0': ('grainefleureetoile', []),
    'fleureetoilephase_1': ('grainefleureetoile', []),
    'fleureetoilephase_2': ('grainefleureetoile', [('fruitfleureetoile', 1, 2)]),
    'platedudragonphase_1': ('grainedefleurededragon', [('gemdelafleurededragon', 1, 2)]),
    'picenliphase_0': ('grainepicenlie', []),
    'piceliphase_1': ('grainepicenlie', [('piceliphase_2', 1, 1)]),
    'piceliphase_2': ('grainepicenlie', [('piceliphase_2', 1, 3)]),
}


def tirage(objet, a, b, chance=None):
    e = {'type': 'minecraft:item', 'name': 'lemopemodv2:' + objet}
    if (a, b) != (1, 1):
        e['functions'] = [{'function': 'minecraft:set_count', 'count': {'min': a, 'max': b, 'type': 'minecraft:uniform'}}]
    p = {'rolls': 1, 'entries': [e]}
    if chance:
        p['conditions'] = [{'condition': 'minecraft:random_chance', 'chance': chance}]
    return p


def culture(nom, textures, modele):
    parts = []
    for s, t in enumerate(textures):
        ecrire_json(os.path.join(A, 'models/block/culture_%s_%d.json' % (nom, s)),
                    {'parent': 'block/' + modele, 'textures': {modele: t, 'particle': t}})
        parts.append({'when': {'age': str(s)}, 'apply': {'model': 'lemopemodv2:block/culture_%s_%d' % (nom, s)}})
    parts.append({'when': {'tuteur': 'true'}, 'apply': {'model': 'lemopemodv2:block/tuteur'}})
    ecrire_json(os.path.join(A, 'blockstates/culture_%s.json' % nom), {'multipart': parts})


def objets_pissenlit():
    """Les objets du pissenlit : memes dessins que la plante, et une graine a aigrettes bien visible."""
    from pixel import Toile, ramp
    for s in range(3):
        ecrire_json(os.path.join(A, 'models/item/%s.json' % ['picenliphase_0', 'piceliphase_1', 'piceliphase_2'][s]),
                    {'parent': 'item/generated', 'textures': {'layer0': 'lemopemodv2:blocks/cultures/picenli_%d' % s}})
    t = Toile()
    B, G = ramp('#e8ecec', ecart=0.12), ramp('#8a6a34')
    for (x, y) in ((4, 4), (11, 3), (8, 9)):
        t.ligne([(x, y + 1), (x, y + 4)], B[1])
        t.ligne([(x, y + 4), (x, y + 5)], G[2])
        t.put(x, y + 5, G[1])
        for (dx, dy) in ((-2, -1), (-1, 0), (0, -1), (1, 0), (2, -1), (0, 0), (-1, -2), (1, -2)):
            t.put(x + dx, y + dy, B[4 if dy < 0 else 2])
    t.contour()
    t.image().save(os.path.join(A, 'textures/items/graine_picenli.png'))


def main():
    objets_pissenlit()
    noms = {}
    for nom, t in VANILLE.items():
        culture(nom, ['minecraft:block/' + x for x in t], 'crop')
    for nom, (_, n) in ANCIENNES.items():
        if nom not in HORS:
            culture(nom, ['lemopemodv2:blocks/cultures/%s_%d' % (nom, s) for s in STADES[n]], MODELE[nom])
            noms[nom] = n
    for bloc, (graine, recolte) in BUTINS.items():
        pools = [tirage(graine, 1, 1)]
        if recolte and bloc != 'piceliphase_1':
            pools.append(tirage(graine, 1, 1, 0.35))
        pools += [tirage(*r) for r in recolte]
        ecrire_json(os.path.join(RACINE, 'src/main/resources/data/lemopemodv2/loot_tables/blocks', bloc + '.json'),
                    {'type': 'minecraft:block', 'pools': pools})
    # noms des blocs, pour la loupe et les autres mods
    f = os.path.join(A, 'lang/en_us.json')
    lang = json.load(open(f, encoding='utf-8'))
    beaux = {'ble': 'Blé', 'carotte': 'Carotte', 'patate': 'Pomme de terre', 'betterave': 'Betterave', 'ortie': 'Ortie', 'mandragore': 'Mandragore',
             'menthe': 'Menthe', 'fleur_lune': 'Fleur de lune', 'fleur_etoile': "Fleur d'étoile", 'plante_dragon': 'Plante du dragon',
             'gingembre': 'Gingembre', 'riz': 'Riz', 'chevrefeuille': 'Chèvrefeuille', 'picenli': 'Pissenlit', 'salade': 'Salade'}
    assert set(beaux) == set(VANILLE) | set(noms)
    lang.update({'block.lemopemodv2.culture_' + k: v for k, v in beaux.items()})
    return f, lang


if __name__ == '__main__':
    f, lang = main()
    texte = open(f, encoding='utf-8').read()
    ajout = [(k, v) for k, v in lang.items() if '"%s"' % k not in texte]
    if ajout:
        i = texte.rindex('}')
        corps = texte[:i].rstrip()
        corps += ',\n' + ',\n'.join('  %s: %s' % (json.dumps(k), json.dumps(v, ensure_ascii=False)) for k, v in ajout) + '\n'
        open(f, 'w', encoding='utf-8').write(corps + texte[i:])
    json.load(open(f, encoding='utf-8'))
    print('plantes anciennes : ok')
