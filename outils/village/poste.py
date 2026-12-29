"""Les deux blocs du Relais de poste : la boite du relais et la borne de voyage. Images, modeles, recettes, butins et noms.

    python3 outils/village/poste.py [apercu.png]        (depuis la racine du depot)

Reprend les matieres de outils/utilitaires/fabriquer.py. Code : village/BoiteRelais.java et village/BorneRelais.java.
"""
import importlib.util
import json
import sys

spec = importlib.util.spec_from_file_location('utilitaires', 'outils/utilitaires/fabriquer.py')
u = importlib.util.module_from_spec(spec)
spec.loader.exec_module(u)

P = (0, 0, 16, 16)
ROUGE = [(92, 18, 20), (132, 28, 28), (168, 40, 36), (198, 62, 50), (224, 98, 78)]
CANARD = [(16, 52, 56), (24, 72, 76), (34, 94, 98), (52, 122, 124), (88, 160, 156)]
LAITON = [(112, 74, 24), (160, 112, 38), (206, 156, 62), (244, 208, 116), (255, 236, 170)]
NOMS = {'boite_relais': 'Boîte du relais', 'borne_relais': 'Borne de relais'}


def cor(fond):
    """Un cor de poste en laiton sur ce fond."""
    base = u.matiere(fond, 11)

    def f(x, y):
        d = ((x - 7) ** 2 + (y - 8) ** 2) ** 0.5
        if 2.6 < d < 4.6:
            return LAITON[3 if x + y < 14 else 1 if x + y > 17 else 2]
        if 10 <= x <= 13 and abs(y - 11) <= (x - 9):
            return LAITON[3 if y < 11 else 2]
        if 3 <= x <= 5 and y == 3 or (x, y) in ((5, 4), (6, 4)):
            return LAITON[2]
        if x in (0, 15) or y in (0, 15):
            return fond[0] if x == 15 or y == 15 else fond[3]
        return base(x, y)
    return f


def fente(x, y):
    if 3 <= x <= 12 and y in (4, 5):
        return (18, 12, 12)
    if 2 <= x <= 13 and 3 <= y <= 6:
        return LAITON[3 if y == 3 else 1]
    if 6 <= x <= 9 and 8 <= y <= 12:
        return [(232, 220, 190), (200, 186, 150)][(x + y) % 5 == 0]
    if x in (0, 15) or y in (0, 15):
        return ROUGE[0] if x == 15 or y == 15 else ROUGE[4]
    return u.matiere(ROUGE, 5)(x, y)


def images():
    u.image('poste_rouge', u.matiere(ROUGE, 5))
    u.image('poste_canard', u.matiere(CANARD, 6))
    u.image('poste_laiton', u.matiere(LAITON, 7))
    u.image('poste_pierre', u.matiere([(62, 64, 66), (88, 90, 92), (112, 114, 116), (136, 138, 138), (160, 162, 160)], 8))
    u.image('poste_cor', cor(CANARD))
    u.image('poste_fente', fente)
    u.image('poste_bois', u.planches(u.SOMBRE, 9))


def boite():
    c = u.cube
    return [c((6, 0, 7), (10, 6, 11), 'b', P), c((5, 0, 6), (11, 1.5, 12), 'g', P),
            c((2.5, 6, 3.5), (13.5, 14, 13.5), 'r', P, north=('n', P)),
            c((2, 13.5, 3), (14, 15, 14), 't', P), c((3.5, 15, 4.5), (12.5, 16, 12.5), 't', P),
            c((2.2, 5.6, 3.2), (13.8, 6.4, 13.8), 'l', P),
            # le petit drapeau leve
            c((13.5, 9, 8), (14.3, 15, 9), 'l', (0, 0, 2, 8)), c((13.5, 12.5, 9), (14.3, 15, 12), 'r', (0, 0, 8, 6))]


def borne():
    c = u.cube
    e = [c((2, 0, 2), (14, 3, 14), 'p', P), c((4, 3, 4), (12, 12, 12), 'p', P, north=('n', P)), c((3, 11, 3), (13, 12.5, 13), 'l', P),
         c((5, 12.5, 5), (11, 15, 11), 'f', P), c((4, 15, 4), (12, 16, 12), 't', P)]
    for x in (4.2, 10.6):
        for z in (4.2, 10.6):
            e.append(c((x, 12.5, z), (x + 1.2, 15, z + 1.2), 'l', (0, 0, 3, 4)))
    # deux fleches de direction
    e += [c((12, 6, 6), (16, 9, 7), 'b', (0, 0, 8, 6)), c((0, 7.5, 9), (4, 10.5, 10), 'b', (0, 0, 8, 6))]
    return e


def main():
    images()
    t = {'b': 'poste_bois', 'g': 'poste_pierre', 'p': 'poste_pierre', 'r': 'poste_rouge', 't': 'poste_canard', 'l': 'poste_laiton', 'f': 'flamme'}
    u.modele('boite_relais', boite(), dict({k: t[k] for k in 'bgrtl'}, n='poste_fente'), 'poste_rouge')
    u.modele('borne_relais', borne(), dict({k: t[k] for k in 'bptlf'}, n='poste_cor'), 'poste_pierre')
    for n in NOMS:
        u.ecrire(u.A + '/blockstates/%s.json' % n, {'variants': {'facing=' + d: dict({'model': u.M + 'block/' + n}, **({'y': r} if r else {})) for d, r in u.ROT.items()}})
        u.ecrire(u.A + '/models/item/%s.json' % n, {'parent': u.M + 'block/' + n})
        u.ecrire(u.D + '/loot_tables/blocks/%s.json' % n, {'type': 'minecraft:block', 'pools': [{
            'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': u.M + n}],
            'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
    m = 'minecraft:'
    for n, motif, cles in (('boite_relais', ['PCP', 'PKP', ' B '], {'P': {'tag': m + 'planks'}, 'C': {'item': u.M + 'coopperingot'}, 'K': {'item': m + 'chest'}, 'B': {'item': m + 'stick'}}),
                           ('borne_relais', [' L ', 'CEC', 'SSS'], {'L': {'item': m + 'lantern'}, 'C': {'item': u.M + 'coopperingot'}, 'E': {'item': m + 'ender_pearl'}, 'S': {'item': m + 'stone_bricks'}})):
        u.ecrire(u.D + '/recipes/village_%s.json' % n, {'type': 'minecraft:crafting_shaped', 'pattern': motif, 'key': cles, 'result': {'item': u.M + n, 'count': 1}})
    p = u.A + '/lang/en_us.json'
    with open(p, encoding='utf-8') as f:
        d = json.load(f)
    d.update({'block.lemopemodv2.' + k: v for k, v in NOMS.items()})
    u.ecrire(p, d)
    if len(sys.argv) > 1:
        sys.path.insert(0, 'outils/aliments')
        import rendu
        from PIL import Image
        out = Image.new('RGB', (840, 420), (52, 58, 70))
        for i, nom in enumerate(NOMS):
            im = rendu.rendre(u.A, 'block/' + nom, 420, 145)
            out.paste(im, (i * 420, 0), im)
        out.save(sys.argv[1])


if __name__ == '__main__':
    main()
