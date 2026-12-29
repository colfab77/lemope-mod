"""Les utilitaires de base : lanterne de veille, ancre de zone, coffre de tri, etabli d'artisan et etabli relie.

    python3 outils/utilitaires/fabriquer.py [apercu.png]        (depuis la racine du depot)

Fabrique les images, les modeles, les recettes, les butins et les noms. Code : src/main/java/net/mcreator/lemopemod/utilitaires/.
"""
import json
import os
import random
import sys

from PIL import Image

RES = 'src/main/resources'
A = RES + '/assets/lemopemodv2'
D = RES + '/data/lemopemodv2'
M = 'lemopemodv2:'
ROT = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
NOMS = {'lanterne_veille': 'Lanterne de veille', 'ancre_zone': 'Ancre de zone', 'coffre_tri': 'Coffre de tri', 'etabli_artisan': "Établi d'artisan",
        'etabli_relie': 'Établi relié'}

BOIS = [(58, 36, 20), (88, 56, 32), (112, 74, 44), (138, 96, 58), (164, 120, 76)]
SOMBRE = [(36, 24, 18), (54, 36, 26), (72, 50, 36), (90, 64, 46), (108, 80, 58)]
CUIVRE = [(84, 38, 22), (134, 68, 40), (178, 96, 56), (212, 132, 84), (244, 184, 138)]
FER = [(30, 32, 38), (46, 50, 58), (66, 72, 82), (92, 100, 112), (130, 140, 152)]
FEU = [(214, 110, 30), (244, 158, 48), (255, 200, 84), (255, 230, 148), (255, 248, 214)]
PIERRE = [(26, 22, 38), (40, 34, 56), (56, 48, 76), (76, 66, 100), (104, 92, 132)]
CRISTAL = [(28, 108, 116), (48, 160, 164), (92, 210, 206), (156, 240, 230), (226, 255, 250)]
TERNE = [(48, 54, 62), (68, 76, 84), (90, 98, 106), (114, 122, 128), (142, 148, 152)]


def ecrire(chemin, d):
    os.makedirs(os.path.dirname(chemin), exist_ok=True)
    with open(chemin, 'w', encoding='utf-8') as f:
        json.dump(d, f, indent=2, ensure_ascii=False)


def image(nom, peint):
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            c = peint(x, y)
            if c:
                im.putpixel((x, y), tuple(c) + (255,))
    os.makedirs(A + '/textures/blocks/utilitaires', exist_ok=True)
    im.save(A + '/textures/blocks/utilitaires/%s.png' % nom)


def planches(tons, graine, large=4, debout=False):
    r = random.Random(graine)
    bruit = [[r.random() for _ in range(16)] for _ in range(16)]
    noeuds = [r.randrange(16) for _ in range(16)]

    def f(x, y):
        if debout:
            x, y = y, x
        p = y // large
        if y % large == large - 1:
            return tons[0]
        if (x + noeuds[p]) % 16 == 0:
            return tons[1]
        k = 3 if y % large == 0 else 2
        return tons[k - (1 if bruit[y][x // 3] < 0.28 else 0) + (1 if bruit[y][x] > 0.93 else 0)]
    return f


def matiere(tons, graine, taches=0.25):
    r = random.Random(graine)
    b = [[r.random() for _ in range(16)] for _ in range(16)]
    return lambda x, y: tons[1 if b[y][x] < taches else 3 if b[y][x] > 1 - taches / 2 else 2]


def biseau(tons, base, x0=0, y0=0, x1=15, y1=15):
    """Un bord clair en haut a gauche, sombre en bas a droite."""
    def f(x, y):
        if x < x0 or y < y0 or x > x1 or y > y1:
            return None
        if x == x1 or y == y1:
            return tons[0]
        if x == x0 or y == y0:
            return tons[4 if x + y < x0 + y0 + 6 else 3]
        return base(x, y)
    return f


def textures():
    fer, cuivre, pierre = matiere(FER, 1), matiere(CUIVRE, 2), matiere(PIERRE, 3, 0.35)
    image('fer', biseau(FER, fer))
    image('cuivre', biseau(CUIVRE, cuivre))

    # la flamme, claire au centre, derriere des croisillons
    def verre(x, y):
        d = max(abs(x - 7.5), abs(y - 8.5) * 0.8)
        return FEU[4 if d < 2 else 3 if d < 4 else 2 if d < 6 else 1]
    image('flamme', verre)
    image('pierre', biseau(PIERRE, pierre))

    def rune(x, y):
        signe = (x in (7, 8) and 4 <= y <= 11) or (y in (5, 6) and 5 <= x <= 10) or (abs(x - 7.5) + abs(y - 10) in (3.5,) and y > 8)
        return CRISTAL[2 if (x + y) % 3 else 3] if signe else biseau(PIERRE, pierre)(x, y)
    image('pierre_rune', rune)
    for nom, tons in (('cristal', CRISTAL), ('cristal_eteint', TERNE)):
        image(nom, lambda x, y, t=tons: t[4 if x == 4 else 3 if x < 7 else 2 if x < 11 else 1] if (x * 2 + y) % 9 else t[3])

    # le coffre de tri : trois tiroirs de couleurs, un entonnoir sur le dessus
    corps = planches(BOIS, 4)

    def cadre(base):
        def f(x, y):
            coin = (x < 4 or x > 11) and (y < 4 or y > 11)
            if x in (0, 15) or y in (0, 15):
                return CUIVRE[1 if x == 15 or y == 15 else 3]
            if coin and (x in (1, 14) or y in (1, 14)):
                return CUIVRE[2]
            return base(x, y)
        return f
    couleurs = [(196, 74, 60), (226, 178, 62), (74, 156, 196)]

    def face(x, y):
        for k, c in enumerate(couleurs):
            y0 = 2 + k * 4
            if y0 <= y < y0 + 4 and 2 <= x <= 13:
                if y == y0 + 3 or x == 13:
                    return SOMBRE[0]
                if x in (7, 8) and y == y0 + 1:
                    return CUIVRE[4]
                if 3 <= x <= 4 and y in (y0, y0 + 1):
                    return c
                return BOIS[4 if y == y0 else 3]
        return corps(x, y)
    image('tri_face', cadre(face))
    image('tri_cote', cadre(corps))

    def dessus(x, y):
        d = max(abs(x - 7.5), abs(y - 7.5))
        return SOMBRE[0] if d < 3 else FER[1] if d < 4 else FER[3] if d < 5 else corps(x, y)
    image('tri_dessus', cadre(dessus))

    # les etablis : le plateau porte la grille, bien au centre (3 pixels par case, comme les objets poses dessus)
    for nom, trait, coin in (('artisan', SOMBRE[0], CUIVRE), ('relie', CRISTAL[1], CRISTAL)):
        bois = planches(BOIS if nom == 'artisan' else SOMBRE, 5)

        def plateau(x, y, trait=trait, coin=coin, bois=bois):
            if x in (0, 15) or y in (0, 15):
                return CUIVRE[1 if x == 15 or y == 15 else 3]
            if x in (1, 14) and y in (1, 14):
                return coin[4]
            if 3 <= x <= 12 and 3 <= y <= 12:
                if x in (3, 6, 9, 12) or y in (3, 6, 9, 12):
                    return trait
                return melange(bois(x, y), (255, 236, 200), 0.18)
            return bois(x, y)
        image('plateau_' + nom, plateau)

        def bord(x, y, bois=bois, coin=coin):
            if y in (0, 4) or x in (0, 15):
                return CUIVRE[3 if y == 0 else 1]
            if x in (2, 13) and y == 2:
                return coin[4]
            return bois(x, y)
        image('bord_' + nom, bord)
    image('pied', planches(SOMBRE, 6, 8, True))
    image('planche', planches(BOIS, 7))

    def tiroir(x, y):
        if x in (0, 15) or y in (0, 5, 6):
            return SOMBRE[0]
        if y > 6:
            return SOMBRE[1]
        if x in (7, 8) and y == 2:
            return CUIVRE[4]
        return BOIS[4 if y == 1 else 3]
    image('tiroir', tiroir)


def melange(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def cube(a, b, tex, uv=None, rot=None, **faces):
    """uv : None = l'image suit la place du cube ; sinon la meme zone sur chaque face. faces : une autre image par face, ou None pour rien."""
    (x1, y1, z1), (x2, y2, z2) = a, b
    auto = {'north': (16 - x2, 16 - y2, 16 - x1, 16 - y1), 'south': (x1, 16 - y2, x2, 16 - y1), 'west': (z1, 16 - y2, z2, 16 - y1),
            'east': (16 - z2, 16 - y2, 16 - z1, 16 - y1), 'up': (x1, z1, x2, z2), 'down': (x1, 16 - z2, x2, 16 - z1)}
    e = {'from': list(a), 'to': list(b), 'faces': {}}
    for f in auto:
        t = faces.get(f, tex)
        if t is None:
            continue
        zone = t[1] if isinstance(t, tuple) else uv or auto[f]
        e['faces'][f] = {'uv': [max(0, min(16, round(v, 2))) for v in zone], 'texture': '#' + (t[0] if isinstance(t, tuple) else t)}
    if rot:
        e['rotation'] = dict(zip(('origin', 'axis', 'angle'), rot))
    return e


def modele(nom, elements, textures, particule):
    t = {k: M + 'blocks/utilitaires/' + v for k, v in textures.items()}
    t['particle'] = M + 'blocks/utilitaires/' + particule
    ecrire(A + '/models/block/%s.json' % nom, {'parent': 'block/block', 'textures': t, 'elements': elements})


def lanterne(pendue):
    h = 1 if pendue else 0
    P = (0, 0, 16, 16)
    e = [cube((3, h, 3), (13, h + 2, 13), 'f', P), cube((5, h + 2, 5), (11, h + 9, 11), 'l', P),
         cube((3, h + 9, 3), (13, h + 11, 13), 'f', P), cube((5, h + 11, 5), (11, h + 12, 11), 'c', P)]
    for x in (3.5, 11):
        for z in (3.5, 11):
            e.append(cube((x, h + 2, z), (x + 1.5, h + 9, z + 1.5), 'c', (0, 0, 3, 14)))
    e += [cube((3.8, h + 5, 3.8), (12.2, h + 5.8, 12.2), 'c', (0, 6, 16, 8), up=None, down=None),
          cube((7, h + 12, 7), (9, h + (15 if pendue else 13), 9), 'f', (4, 4, 8, 8))]
    if not pendue:  # l'anse
        e += [cube((6, 12.5, 7.4), (7, 15, 8.6), 'f', (4, 4, 6, 10)), cube((9, 12.5, 7.4), (10, 15, 8.6), 'f', (4, 4, 6, 10)),
              cube((6, 14.4, 7.4), (10, 15.2, 8.6), 'f', (2, 4, 10, 6))]
    return e


def ancre():
    P = (0, 0, 16, 16)
    e = [cube((2, 0, 2), (14, 3, 14), 'p', P), cube((4, 3, 4), (12, 7, 12), 'r', P, up=('p', P)), cube((3, 7, 3), (13, 8.5, 13), 'c', P)]
    for x in (3, 11.5):
        for z in (3, 11.5):
            e.append(cube((x, 8.5, z), (x + 1.5, 11.5, z + 1.5), 'c', (0, 0, 3, 8)))
    # le cristal : un coeur droit et deux coques tournees
    e += [cube((6.5, 9, 6.5), (9.5, 16, 9.5), 'x', P), cube((6, 10, 6), (10, 14.5, 10), 'x', P, ((8, 12, 8), 'y', 45)),
          cube((5.6, 11.2, 5.6), (10.4, 13.4, 10.4), 'x', P, ((8, 12, 8), 'y', 22.5))]
    return e


def etabli(relie):
    P = (0, 0, 16, 16)
    e = [cube((0, 11, 0), (16, 16, 16), 'b', (0, 0, 16, 5), up=('h', P), down=('w', P))]
    for x in (1, 12):
        for z in (1, 12):
            e.append(cube((x, 0, z), (x + 3, 11, z + 3), 'q', (0, 0, 3, 11), up=None))
    e.append(cube((2, 3, 2), (14, 4, 14), 'w'))
    if relie:  # deux tiroirs sous le plateau, et un cristal pose sur l'etagere
        e += [cube((3, 6, 1.5), (13, 11, 14.5), 'q', P, up=None, north=('t', (0, 0, 16, 6)), south=('t', (0, 0, 16, 6))),
              cube((7, 4, 7), (9, 6, 9), 'x', P)]
    else:  # un coffre a outils et quelques planches sur l'etagere
        e += [cube((3, 4, 4), (9, 7, 11), 'c', P), cube((5, 7, 7), (7, 8, 8), 'c', (4, 4, 8, 6)), cube((10, 4, 3), (12.5, 5.5, 13), 'w')]
    return e


def modeles():
    tl = {'f': 'fer', 'c': 'cuivre', 'l': 'flamme'}
    modele('lanterne_veille', lanterne(False), tl, 'fer')
    modele('lanterne_veille_pendue', lanterne(True), tl, 'fer')
    ecrire(A + '/blockstates/lanterne_veille.json', {'variants': {'hanging=false': {'model': M + 'block/lanterne_veille'},
                                                                 'hanging=true': {'model': M + 'block/lanterne_veille_pendue'}}})
    for nom, x in (('ancre_zone', 'cristal'), ('ancre_zone_eteinte', 'cristal_eteint')):
        modele(nom, ancre(), {'p': 'pierre', 'r': 'pierre_rune', 'c': 'cuivre', 'x': x}, 'pierre')
    ecrire(A + '/blockstates/ancre_zone.json', {'variants': {'taille=%d' % t: {'model': M + 'block/ancre_zone' + ('' if t else '_eteinte')} for t in range(4)}})
    P = (0, 0, 16, 16)
    modele('coffre_tri', [cube((0, 0, 0), (16, 15, 16), 'c', P, north=('f', P), up=('d', P)),
                          # le bord de l'entonnoir depasse un peu
                          cube((3, 15, 3), (13, 16, 4), 'm', (2, 6, 12, 8)), cube((3, 15, 12), (13, 16, 13), 'm', (2, 6, 12, 8)),
                          cube((3, 15, 4), (4, 16, 12), 'm', (4, 2, 6, 10)), cube((12, 15, 4), (13, 16, 12), 'm', (4, 2, 6, 10))],
           {'c': 'tri_cote', 'f': 'tri_face', 'd': 'tri_dessus', 'm': 'fer'}, 'tri_cote')
    for nom, relie in (('etabli_artisan', False), ('etabli_relie', True)):
        s = 'relie' if relie else 'artisan'
        modele(nom, etabli(relie), {'h': 'plateau_' + s, 'b': 'bord_' + s, 'q': 'pied', 'w': 'planche', 't': 'tiroir', 'x': 'cristal', 'c': 'cuivre'}, 'planche')
    for nom in ('coffre_tri', 'etabli_artisan', 'etabli_relie'):
        ecrire(A + '/blockstates/%s.json' % nom, {'variants': {'facing=' + f: dict({'model': M + 'block/' + nom}, **({'y': r} if r else {}))
                                                              for f, r in ROT.items()}})
    for nom in NOMS:
        ecrire(A + '/models/item/%s.json' % nom, {'parent': M + 'block/' + nom})
        ecrire(D + '/loot_tables/blocks/%s.json' % nom, {'type': 'minecraft:block', 'pools': [{
            'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': M + nom}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})


def recette(nom, motif, **cles):
    ecrire(D + '/recipes/utilitaires_%s.json' % nom, {'type': 'minecraft:crafting_shaped', 'pattern': motif,
                                                     'key': {k: {'tag': v[1:]} if v[0] == '#' else {'item': v} for k, v in cles.items()},
                                                     'result': {'item': M + nom, 'count': 1}})


def recettes():
    mc, cuivre = 'minecraft:', M + 'coopperingot'
    recette('lanterne_veille', ['AGA', 'AVA', 'AGA'], A=M + 'lingot_argent', G=mc + 'glowstone', V=M + 'veilleuse_cuivre')
    recette('ancre_zone', [' P ', 'DCD', 'OOO'], P=mc + 'ender_pearl', D=mc + 'diamond', C=M + 'blockdecuivre', O=mc + 'obsidian')
    recette('coffre_tri', ['PRP', 'CKC', 'PHP'], P='#minecraft:planks', R=mc + 'redstone', C=cuivre, K=mc + 'chest', H=mc + 'hopper')
    recette('etabli_artisan', ['PPP', 'CTC', 'P P'], P='#minecraft:planks', C=cuivre, T=mc + 'crafting_table')
    recette('etabli_relie', ['RCR', 'CEC', 'RHR'], R=mc + 'redstone', C=cuivre, E=M + 'etabli_artisan', H=mc + 'hopper')


def noms():
    p = A + '/lang/en_us.json'
    with open(p, encoding='utf-8') as f:
        d = json.load(f)
    d.update({'block.lemopemodv2.' + k: v for k, v in NOMS.items()})
    ecrire(p, d)


def apercu(sortie):
    sys.path.insert(0, 'outils/aliments')
    import rendu
    l = ['lanterne_veille', 'lanterne_veille_pendue', 'ancre_zone', 'ancre_zone_eteinte', 'coffre_tri', 'etabli_artisan', 'etabli_relie']
    out = Image.new('RGB', (4 * 340, 2 * 340), (52, 58, 70))
    for i, n in enumerate(l):
        # yaw 145 : on voit la face nord, celle de devant
        r = rendu.rendre(A, 'block/' + n, 340, 145)
        out.paste(r, (i % 4 * 340, i // 4 * 340), r)
    out.save(sortie)


if __name__ == '__main__':
    textures()
    modeles()
    recettes()
    noms()
    if len(sys.argv) > 1:
        apercu(sys.argv[1])
