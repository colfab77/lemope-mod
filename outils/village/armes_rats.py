"""Les armes que fabrique l'Atelier-terrier : mousquet (modele en volume), bombe et cartouche (dessins).

    python3 outils/village/armes_rats.py      (depuis la racine)

Le canon du mousquet regarde le nord (-z) : tenu en joue, il pointe devant le joueur.
"""
import json
import os

from PIL import Image

A = 'src/main/resources/assets/lemopemodv2/'
M = 'lemopemodv2:'
BOIS = [(58, 35, 20), (84, 53, 30), (110, 72, 42), (138, 95, 58)]
FER = [(38, 38, 44), (60, 61, 70), (88, 90, 101), (128, 131, 143)]
LAITON = [(112, 74, 24), (160, 112, 38), (206, 156, 62), (244, 208, 116)]
ROUILLE = [(84, 38, 22), (128, 60, 30), (168, 86, 42), (204, 122, 66)]
NOIR = (22, 20, 24)


def bruit(x, y, n):
    return ((x * 73856093) ^ (y * 19349663)) % 997 % n


def ecrire(chemin, d):
    os.makedirs(os.path.dirname(A + chemin), exist_ok=True)
    with open(A + chemin, 'w', encoding='utf-8') as f:
        json.dump(d, f, indent=2, ensure_ascii=False)
        f.write('\n')


def matieres():
    """Quatre bandes de 8 pixels : bois veine, fer, laiton, cuir et silex."""
    im = Image.new('RGBA', (32, 32))
    for y in range(32):
        for x in range(32):
            if y < 8:
                k = 2 if (y + (x // 9)) % 4 == 1 else 0 if y == 7 else 1 + (bruit(x // 3, y, 5) == 0)
                c = BOIS[min(3, k + (y == 0))]
            elif y < 16:
                c = FER[3 if y == 9 else 0 if y == 15 else 1 + (bruit(x, y, 7) == 0)]
            elif y < 24:
                c = LAITON[3 if y == 17 else 0 if y == 23 else 1 + (bruit(x, y, 4) == 0)]
            else:
                c = (ROUILLE if x < 16 else [(150, 142, 128), (178, 170, 154), (204, 197, 182), (226, 221, 208)])[1 + (bruit(x, y, 3) == 0)]
            im.putpixel((x, y), c + (255,))
    im.save(A + 'textures/items/mousquet_rat_matieres.png')


BANDE = {'bois': (0, 0), 'fer': (0, 4), 'laiton': (0, 8), 'cuir': (0, 12), 'silex': (8, 12)}


def cube(x0, y0, z0, x1, y1, z1, m, rot=None):
    u, v = BANDE[m]

    def f(large, haut):
        return {'uv': [u, v, u + min(8 if m in ('cuir', 'silex') else 16, max(0.5, large / 2)), v + min(4, max(0.5, haut / 2))], 'texture': '#m'}

    dx, dy, dz = x1 - x0, y1 - y0, z1 - z0
    couche = f(dz, dx)
    couche['rotation'] = 90
    e = {'from': [x0, y0, z0], 'to': [x1, y1, z1], 'faces': {'north': f(dx, dy), 'south': f(dx, dy), 'east': f(dz, dy), 'west': f(dz, dy), 'up': couche, 'down': dict(couche)}}
    if rot:
        e['rotation'] = {'origin': rot[1], 'axis': 'x', 'angle': rot[0]}
    return e


def mousquet():
    e = [
        cube(7, 4.4, 14, 9, 8.2, 21, 'bois', (-22.5, [8, 7.5, 14])),           # crosse
        cube(6.9, 4.2, 20.6, 9.1, 8.4, 21.6, 'laiton', (-22.5, [8, 7.5, 14])),  # plaque de couche
        cube(7.1, 6.2, 8, 8.9, 8.6, 14.6, 'bois'),                             # poignee
        cube(7.2, 6.8, -9, 8.8, 8.3, 8, 'bois'),                               # fut
        cube(7.35, 8.1, -15.5, 8.65, 9.4, 10, 'fer'),                          # canon
        cube(7.15, 7.9, -16, 8.85, 9.6, -14.6, 'laiton'),                      # bouche
        cube(7.7, 6.4, -14.5, 8.3, 6.9, -4, 'fer'),                            # baguette
        cube(7, 6.4, -2, 9, 9.6, -1, 'laiton'), cube(7, 6.4, -8, 9, 9.6, -7, 'laiton'),  # bagues
        cube(8.7, 7, 7.6, 9.5, 8.8, 12, 'fer'),                                # platine
        cube(8.8, 8.6, 10.2, 9.4, 11, 11, 'fer', (22.5, [9, 8.6, 10.6])),      # chien
        cube(8.75, 10.2, 9, 9.45, 10.9, 10.6, 'silex'),                        # silex
        cube(8.8, 8.6, 7.8, 9.4, 10, 8.4, 'fer'),                              # batterie
        cube(7.7, 4.8, 8.6, 8.3, 5.3, 12, 'laiton'), cube(7.7, 5.2, 8.6, 8.3, 6.3, 9.1, 'laiton'),  # pontet
        cube(7.8, 5.3, 10.6, 8.2, 6.4, 11, 'fer'),                             # detente
        cube(7.8, 9.4, -15.2, 8.2, 10, -14.8, 'laiton'),                       # guidon
        cube(7.05, 6.7, 2.6, 8.95, 8.45, 4.4, 'cuir'),                         # lien de cuir
    ]
    main = {'rotation': [0, 0, 0], 'translation': [0, 2.5, -1.5], 'scale': [0.95, 0.95, 0.95]}
    oeil = {'rotation': [0, 3, 0], 'translation': [-1.5, 2.6, -3], 'scale': [0.8, 0.8, 0.8]}
    ecrire('models/item/mousquet_rat.json', {
        'gui_light': 'front', 'textures': {'m': M + 'items/mousquet_rat_matieres', 'particle': M + 'items/mousquet_rat_matieres'}, 'elements': e,
        'display': {'thirdperson_righthand': main, 'thirdperson_lefthand': main, 'firstperson_righthand': oeil, 'firstperson_lefthand': oeil,
                    'gui': {'rotation': [90, -45, 90], 'translation': [-2, -2, 0], 'scale': [0.56, 0.56, 0.56]},
                    'fixed': {'rotation': [90, -45, 90], 'translation': [-2, -2, 0], 'scale': [0.6, 0.6, 0.6]},
                    'ground': {'rotation': [0, 0, 90], 'translation': [0, 3, 0], 'scale': [0.6, 0.6, 0.6]}},
        'overrides': [{'predicate': {M + 'vise': 1}, 'model': M + 'armes/mousquet_rat_vise'}]})
    # en joue : le jeu rapproche l'objet comme un arc, on le recule d'autant
    joue = {'rotation': [0, 0, 0], 'translation': [2.2, -0.6, -11], 'scale': [0.72, 0.72, 0.72]}
    ecrire('models/armes/mousquet_rat_vise.json', {'parent': M + 'item/mousquet_rat', 'display': {'firstperson_righthand': joue, 'firstperson_lefthand': joue}})


def bombe():
    """Une boule de ferraille rivetee, ficelee de cuir, avec sa meche allumee."""
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7, y - 9.5
            d = (dx * dx + dy * dy) ** 0.5
            if d < 5.6:
                l = 2 if dx + dy < -4 else 1 if dx + dy < 3 else 0
                c = FER[l] if abs(dx + dy * 0.4) > 1.2 else ROUILLE[l + 1]
                im.putpixel((x, y), (NOIR if d > 4.9 and l == 0 else c) + (255,))
    for x, y, c in ((5, 7, FER[3]), (4, 8, FER[3]), (4, 11, LAITON[2]), (10, 8, LAITON[2]), (9, 12, LAITON[1]), (8, 3, LAITON[1]), (7, 3, LAITON[2]), (8, 4, LAITON[1]), (9, 4, LAITON[0]), (7, 4, LAITON[2]),
                    (9, 2, (200, 180, 140)), (10, 2, (170, 150, 110)), (11, 1, (200, 180, 140)), (12, 1, (255, 176, 48)), (13, 1, (255, 232, 120)), (13, 0, (255, 120, 30)), (12, 0, (255, 232, 120)), (14, 2, (255, 120, 30))):
        im.putpixel((x, y), c + (255,))
    im.save(A + 'textures/items/bombe_rat.png')


def cartouche():
    """Trois cartouches de papier liees : la balle de plomb depasse."""
    im = Image.new('RGBA', (16, 16))
    papier = [(150, 122, 82), (188, 160, 114), (220, 196, 150)]
    for k, (ox, oy) in enumerate(((2, 5), (6, 3), (10, 5))):
        for y in range(9):
            for x in range(4):
                im.putpixel((ox + x, oy + y), (papier[2 if x == 1 else 0 if x == 3 else 1] if y > 0 else papier[0]) + (255,))
        for x in range(4):
            im.putpixel((ox + x, oy + 9), papier[0] + (255,))
            im.putpixel((ox + x, oy + 5), ROUILLE[1 + (x == 1)] + (255,))
        for x in (1, 2):
            im.putpixel((ox + x, oy - 1), FER[3 if x == 1 else 2] + (255,))
            im.putpixel((ox + x, oy - 2), FER[2 if x == 1 else 1] + (255,))
    im.save(A + 'textures/items/cartouche_rat.png')


def main():
    matieres()
    mousquet()
    bombe()
    cartouche()
    for n in ('bombe_rat', 'cartouche_rat'):
        ecrire('models/item/%s.json' % n, {'parent': 'minecraft:item/generated', 'textures': {'layer0': M + 'items/' + n}})
    p = A + 'lang/en_us.json'
    with open(p, encoding='utf-8') as f:
        d = json.load(f)
    d.update({'item.lemopemodv2.mousquet_rat': 'Mousquet de rat', 'item.lemopemodv2.bombe_rat': 'Bombe de rat', 'item.lemopemodv2.cartouche_rat': 'Cartouche',
              'entity.lemopemodv2.bombe_rat': 'Bombe de rat'})
    with open(p, 'w', encoding='utf-8') as f:
        json.dump(d, f, indent=2, ensure_ascii=False)
        f.write('\n')


if __name__ == '__main__':
    main()
