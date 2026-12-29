"""Le reverbere du Veilleur : images, modeles, recette, butin et nom.

    python3 outils/village/reverbere.py [apercu.png]        (depuis la racine du depot)

Reprend les matieres de outils/utilitaires/fabriquer.py (fer, cuivre, flamme) ; la flamme eteinte est dessinee ici. Code : village/Reverbere.java.
"""
import importlib.util
import json
import os
import sys

spec = importlib.util.spec_from_file_location('utilitaires', 'outils/utilitaires/fabriquer.py')
u = importlib.util.module_from_spec(spec)
spec.loader.exec_module(u)

P = (0, 0, 16, 16)
NOM = 'reverbere'


def elements():
    c = u.cube
    e = [c((6.5, 0, 6.5), (9.5, 1, 9.5), 'f', (4, 4, 10, 10)), c((4, 1, 4), (12, 2, 12), 'f', P),
         c((5, 2, 5), (11, 11, 11), 'l', P),
         c((3, 11, 3), (13, 12, 13), 'f', P), c((4, 12, 4), (12, 13.5, 12), 'c', P), c((5.5, 13.5, 5.5), (10.5, 14.5, 10.5), 'c', P),
         c((7, 14.5, 7), (9, 16, 9), 'f', (4, 4, 8, 8))]
    for x in (4.2, 10.6):
        for z in (4.2, 10.6):
            e.append(c((x, 2, z), (x + 1.2, 11, z + 1.2), 'c', (0, 0, 3, 14)))
    e.append(c((4.5, 7.6, 4.5), (11.5, 8.2, 11.5), 'c', (0, 6, 16, 8), up=None, down=None))
    return e


def main():
    u.image('flamme_eteinte', lambda x, y: u.TERNE[1 if max(abs(x - 7.5), abs(y - 8.5) * 0.8) < 3 else 3 if (x + y) % 11 == 0 else 2])
    for nom, flamme in ((NOM, 'flamme'), (NOM + '_eteint', 'flamme_eteinte')):
        u.modele(nom, elements(), {'f': 'fer', 'c': 'cuivre', 'l': flamme}, 'fer')
    u.ecrire(u.A + '/blockstates/%s.json' % NOM, {'variants': {'lit=true': {'model': u.M + 'block/' + NOM}, 'lit=false': {'model': u.M + 'block/%s_eteint' % NOM}}})
    u.ecrire(u.A + '/models/item/%s.json' % NOM, {'parent': u.M + 'block/' + NOM})
    u.ecrire(u.D + '/loot_tables/blocks/%s.json' % NOM, {'type': 'minecraft:block', 'pools': [{
        'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': u.M + NOM}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
    u.ecrire(u.D + '/recipes/village_%s.json' % NOM, {
        'type': 'minecraft:crafting_shaped', 'pattern': [' C ', 'VTV', ' F '],
        'key': {'C': {'item': u.M + 'coopperingot'}, 'V': {'item': 'minecraft:glass_pane'}, 'T': {'item': 'minecraft:torch'}, 'F': {'item': 'minecraft:iron_ingot'}},
        'result': {'item': u.M + NOM, 'count': 2}})
    p = u.A + '/lang/en_us.json'
    with open(p, encoding='utf-8') as f:
        d = json.load(f)
    d['block.lemopemodv2.' + NOM] = 'Réverbère'
    u.ecrire(p, d)
    if len(sys.argv) > 1:
        sys.path.insert(0, 'outils/aliments')
        import rendu
        from PIL import Image
        out = Image.new('RGB', (680, 340), (52, 58, 70))
        for i, nom in enumerate((NOM, NOM + '_eteint')):
            im = rendu.rendre(u.A, 'block/' + nom, 340, 145)
            out.paste(im, (i * 340, 0), im)
        out.save(sys.argv[1])


if __name__ == '__main__':
    main()
