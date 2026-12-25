"""Les objets pratiques : cle du portail, corde de remontee, poseur de torches, lits en laine et casque de mouton verdoyant.

    python3 outils/pratique/fabriquer.py        (depuis la racine du depot)

Fabrique les images, les modeles et les recettes. Le code Java est dans src/main/java/net/mcreator/lemopemod/pratique/.
Apercu : python3 outils/pratique/voir.py sortie.png
"""
import json
import math
import os
import random

from PIL import Image

RES = 'src/main/resources'
A = RES + '/assets/lemopemodv2'
D = RES + '/data/lemopemodv2'
M = 'lemopemodv2:'


def ecrire(chemin, d):
    os.makedirs(os.path.dirname(chemin), exist_ok=True)
    with open(chemin, 'w', encoding='utf-8') as f:
        json.dump(d, f, indent=2, ensure_ascii=False)


def sauver(im, chemin):
    chemin = A + '/textures/' + chemin + '.png'
    os.makedirs(os.path.dirname(chemin), exist_ok=True)
    im.save(chemin)


# =========================================================================== les icones, dessinees point par point
P = {'k': (52, 24, 18), 'c': (124, 58, 34), 'C': (170, 88, 50), 'o': (204, 120, 72), 'O': (232, 160, 106), 'W': (252, 206, 158),  # cuivre
     'n': (58, 60, 54), 't': (150, 154, 142), 'T': (206, 208, 192), 'I': (250, 250, 238),  # etain
     'f': (96, 98, 104), 'F': (150, 152, 158), 'L': (212, 214, 218),  # fer
     'v': (30, 92, 48), 'V': (72, 176, 84), 'g': (152, 244, 140),  # ortie
     'H': (150, 108, 60), 'i': (196, 152, 92), 'J': (232, 200, 142),  # corde
     'e': (40, 46, 22), 'r': (74, 92, 40), 'R': (118, 146, 66), 'q': (166, 194, 100),  # fibre
     'b': (52, 34, 18), 'B': (92, 60, 32), 'p': (138, 98, 58), 'j': (176, 130, 80),  # bois et cuir
     'y': (255, 236, 150), 'Y': (255, 196, 72), 'x': (226, 110, 36), 'z': (70, 60, 56)}

CLE = """
.........kkkkk..
........kOWOock.
.......kOCkkkCok
.......kWk.g.kok
.......kOkgVgkok
.......kOk.V.kok
.......kokkkkkck
........kIoCcck.
.......kTntkkk..
......kLfnk.....
.....kLFfk......
....kLFfk.......
.kkkLFfk........
kLFkFfk.........
.kFLfk..........
..kLFk..........
"""
CORDE = """
.......kk.......
..kkk.kLFk.kkk..
.kLLFkkLFkkLFFk.
kLFkFFFLFFFFkFFk
kFk.kkkLFkkk.kFk
kLk...kLFk...kLk
.k....kOok....k.
.....bbJibbb....
...bbJiJiHiibb..
..bJiibbbbbiiHb.
..bJib....bbiHb.
..bHJibbbbbiiHb.
..bbHJiJiHiiHbb.
...bbHHiHiHHbiib
....bbbbbbbbbHib
.............bb.
"""
POSEUR = """
......1.........
.....121....1...
.....232...121..
......3....232..
.....pB....pB...
...kkpBkkkkpBkk.
..kOWpBWOOopBCck
..kCCCCCCCCCCcck
..bjppkOOkppppBb
..bjpBkLFkpBBpBb
..bjpBkFfkpBBpBb
..bjppBkkBppppBb
..bjBBBBBBBBBpBb
..bjpppppppppBBb
..bBBBBBBBBBBBBb
...bbbbbbbbbbbb.
"""


# torches eteintes : juste le bout noirci
ETEINT = '\n'.join(['.' * 16] * 3 + ['......z....z....'] + POSEUR.strip('\n').split('\n')[4:])


def icone(texte, plus=()):
    im = Image.new('RGBA', (16, 16))
    pal = dict(P, **dict(plus))
    for y, l in enumerate(texte.strip('\n').split('\n')):
        assert len(l) == 16, (y, l)
        for x, c in enumerate(l):
            if c != '.':
                im.putpixel((x, y), pal[c] + (255,))
    return im


def objet(nom, image, **reste):
    ecrire(A + '/models/item/' + nom + '.json', dict({'parent': 'item/handheld' if nom.startswith('cle') else 'item/generated',
                                                     'textures': {'layer0': M + 'items/' + image}}, **reste))


# =========================================================================== les lits
def melange(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))


def bois(tons, graine):
    r = random.Random(graine)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        base = tons[1] if y % 4 else tons[0]
        for x in range(16):
            c = base if r.random() < 0.7 or y % 4 == 0 else tons[2]
            im.putpixel((x, y), c + (255,))
    return im


def boucles(tons, graine, points=(), rate=0.0):
    """De la laine bouclee : des petites meches rondes, claires en haut a gauche et sombres en bas a droite."""
    r = random.Random(graine)
    im = Image.new('RGBA', (16, 16), tons[1] + (255,))
    for by in range(0, 16, 4):
        for bx in range(0, 16, 4):
            ox = bx + (2 if by % 8 else 0)
            t = r.choice((0, 0, 1))
            for y in range(4):
                for x in range(4):
                    k = 3 if (x, y) in ((1, 0), (0, 1), (1, 1)) else 0 if x + y >= 5 else 2
                    im.putpixel(((ox + x) % 16, by + y), tons[max(0, min(len(tons) - 1, k - t))] + (255,))
    for _ in range(int(256 * rate)):
        im.putpixel((r.randrange(16), r.randrange(16)), r.choice(points) + (255,))
    return im


VERTS = [(48, 98, 34), (74, 132, 46), (102, 160, 60), (138, 192, 82)]
BLANCS = [(188, 200, 214), (218, 226, 236), (238, 242, 248), (255, 255, 255)]
CREME = [(196, 180, 150), (222, 208, 180), (240, 230, 208), (252, 246, 232)]
GLACE = [(74, 128, 168), (108, 168, 204), (150, 204, 230), (200, 234, 248)]
FLEURS = [(232, 120, 176), (250, 226, 110), (255, 255, 255)]
LITS = {
    'lit_verdoyant': dict(laine=boucles(VERTS, 3, FLEURS, 0.05), drap=boucles(CREME, 5), revers=boucles(CREME, 6),
                          bois=bois([(58, 36, 20), (92, 58, 32), (112, 74, 44)], 1), decor='fleurs'),
    'lit_abominotouffe': dict(laine=boucles(BLANCS, 4), drap=boucles(GLACE, 7), revers=boucles(GLACE, 8),
                              bois=bois([(48, 56, 72), (78, 90, 112), (100, 114, 138)], 2), decor='cornes'),
}


def cube(a, b, tex, sans=(), rot=None):
    e = {'from': list(a), 'to': list(b), 'faces': {f: {'texture': '#' + tex} for f in ('north', 'south', 'east', 'west', 'up', 'down') if f not in sans}}
    if rot:
        e['rotation'] = dict(zip(('origin', 'axis', 'angle'), rot))
    return e


def tete_de_lit(decor):
    """La tete est au nord (z = 0). Le dossier depasse un peu, le couchage reste a la hauteur du lit de Minecraft (9 pixels)."""
    l = [cube((0, 0, 0), (2, 13, 2), 'bois'), cube((14, 0, 0), (16, 13, 2), 'bois'), cube((2, 3, 0.4), (14, 14, 1.6), 'bois'),
         cube((0.6, 3, 2), (15.4, 5, 16), 'bois', ('north',)), cube((1, 5, 1.6), (15, 8.4, 16), 'drap', ('south', 'down')),
         cube((2.5, 8.4, 2.2), (13.5, 10.6, 7.2), 'drap', ('down',)),
         cube((0.3, 4.6, 9), (15.7, 9, 16), 'laine', ('south', 'down')), cube((0.1, 6.4, 8), (15.9, 9.5, 10.5), 'revers', ('down',))]
    if decor == 'fleurs':
        l += [cube((4, 13.6, 0), (6, 15, 2), 'laine'), cube((7, 13.6, -0.2), (9, 15.6, 2.2), 'laine'), cube((10, 13.6, 0), (12, 15, 2), 'laine')]
    else:  # deux petites cornes de glace, comme l'Abominotouffe
        l += [cube((0.3, 13, 0.3), (1.7, 16, 1.7), 'revers', rot=((1, 13, 1), 'z', 22.5)),
              cube((14.3, 13, 0.3), (15.7, 16, 1.7), 'revers', rot=((15, 13, 1), 'z', -22.5))]
    return l


def pied_de_lit():
    return [cube((0, 0, 14), (2, 10, 16), 'bois'), cube((14, 0, 14), (16, 10, 16), 'bois'), cube((2, 3, 14.4), (14, 9, 15.6), 'bois'),
            cube((0.6, 3, 0), (15.4, 5, 14), 'bois', ('south',)), cube((0.3, 4.6, 0), (15.7, 9, 14.2), 'laine', ('north', 'down')),
            cube((2, 8.4, 3), (14, 9.6, 11), 'laine', ('down',))]


def decale(l, dz):
    r = json.loads(json.dumps(l))
    for e in r:
        for k in ('from', 'to'):
            e[k][2] += dz
        if 'rotation' in e:
            e['rotation']['origin'][2] += dz
    return r


def uv_fixes(l):
    """Les coordonnees d'image sont calculees avant de decaler (Minecraft les veut entre 0 et 16)."""
    for e in l:
        (x1, y1, z1), (x2, y2, z2) = e['from'], e['to']
        uv = {'north': (16 - x2, 16 - y2, 16 - x1, 16 - y1), 'south': (x1, 16 - y2, x2, 16 - y1), 'west': (z1, 16 - y2, z2, 16 - y1),
              'east': (16 - z2, 16 - y2, 16 - z1, 16 - y1), 'up': (x1, z1, x2, z2), 'down': (x1, 16 - z2, x2, 16 - z1)}
        for f, v in e['faces'].items():
            v['uv'] = [max(0, min(16, round(k, 2))) for k in uv[f]]
    return l


def lits():
    for nom, d in LITS.items():
        for k in ('laine', 'drap', 'revers', 'bois'):
            sauver(d[k], 'blocks/lits/%s_%s' % (nom, k))
        t = {k: M + 'blocks/lits/%s_%s' % (nom, k) for k in ('laine', 'drap', 'revers', 'bois')}
        t['particle'] = t['laine']
        tete, pied = uv_fixes(tete_de_lit(d['decor'])), uv_fixes(pied_de_lit())
        ecrire(A + '/models/block/%s_tete.json' % nom, {'parent': 'block/block', 'textures': t, 'elements': tete})
        ecrire(A + '/models/block/%s_pied.json' % nom, {'parent': 'block/block', 'textures': t, 'elements': pied})
        ecrire(A + '/models/item/%s.json' % nom, {
            'parent': 'block/block', 'textures': t, 'elements': decale(tete, -8) + decale(pied, 8),
            'display': {'gui': {'rotation': [30, 145, 0], 'translation': [0, 1.5, 0], 'scale': [0.46, 0.46, 0.46]},
                        'ground': {'rotation': [0, 0, 0], 'translation': [0, 2, 0], 'scale': [0.25, 0.25, 0.25]},
                        'fixed': {'rotation': [270, 0, 0], 'translation': [0, 0, -4], 'scale': [0.5, 0.5, 0.5]},
                        'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.25, 0.25, 0.25]},
                        'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, 0, 0], 'scale': [0.28, 0.28, 0.28]}}})
        ecrire(A + '/blockstates/%s.json' % nom, {'variants': {
            'facing=%s,part=%s' % (f, p): dict({'model': M + 'block/%s_%s' % (nom, m)}, **({'y': y} if y else {}))
            for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)) for p, m in (('head', 'tete'), ('foot', 'pied'))}})
        ecrire(D + '/loot_tables/blocks/%s.json' % nom, {'type': 'minecraft:block', 'pools': [{
            'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': M + nom, 'conditions': [
                {'condition': 'minecraft:block_state_property', 'block': M + nom, 'properties': {'part': 'head'}}]}],
            'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})


# =========================================================================== le casque de mouton verdoyant (format « pieces »)
CORNE = [(58, 34, 20), (84, 50, 28), (110, 68, 40), (138, 92, 58)]
CUIR_SOMBRE = (30, 24, 20)
PEAU = [(150, 132, 118), (178, 160, 144), (200, 184, 168)]


def hasard(*k):
    return random.Random(repr(k)).random()


def laine(x, y, z):
    h = hasard(int(math.floor(x)), int(math.floor(y)), int(math.floor(z)), 'l')
    f = hasard(int(math.floor(x)), int(math.floor(y)), int(math.floor(z)), 'f')
    if f < 0.045:
        return FLEURS[int(f * 1000) % 3]
    c = VERTS[1] if h < 0.3 else VERTS[2] if h < 0.75 else VERTS[3] if h < 0.93 else VERTS[0]
    return melange(c, VERTS[0], max(0, min(0.45, (y + 6) / 12)))  # plus sombre vers le bas


def corne(x, y, z):
    return CORNE[int(math.floor(x + y + z)) % 3 + (1 if hasard(round(x), round(y), round(z)) > 0.8 else 0)]


def peau(x, y, z):
    return PEAU[int(hasard(math.floor(x), math.floor(y), math.floor(z)) * 3)]


def uni(c):
    return lambda x, y, z: c


# (coin 1, coin 2, peinture, rotation (x, y, z) en degres, pivot) ; y vers le bas, visage vers z negatif, tete de -8 a 0
def cubes_casque():
    l = [((-4.9, -9.3, -4.9), (4.9, -5.6, 4.9), laine, None, None),  # la calotte
         ((-3.9, -10.4, -3.9), (3.9, -9.2, 3.9), laine, None, None),  # la touffe du dessus
         ((-2.6, -11.1, -2.2), (2.2, -10.3, 2.6), laine, None, None),
         ((-4.9, -5.7, -1.2), (-3.9, -0.4, 4.9), laine, None, None),  # les joues
         ((3.9, -5.7, -1.2), (4.9, -0.4, 4.9), laine, None, None),
         ((-3.95, -5.7, 3.9), (3.95, -0.4, 4.9), laine, None, None),  # la nuque
         ((-4.2, -3.4, 4.6), (4.2, 0.2, 5.6), laine, None, None),
         ((-3.4, -8.4, -5.7), (-0.6, -5.2, -4.7), laine, None, None),  # les boucles du front
         ((-0.4, -8.9, -5.9), (3.2, -5.9, -4.7), laine, None, None)]
    for s in (-1, 1):
        def b(x0, y0, z0, x1, y1, z1, pe, r=None, pv=None):
            a, c = sorted((s * x0, s * x1))
            l.append(((a, y0, z0), (c, y1, z1), pe, r and (r[0], s * r[1], s * r[2]), pv and (s * pv[0], pv[1], pv[2])))
        # la corne enroulee : cinq morceaux de plus en plus fins, autour de l'oreille
        b(4.6, -8.6, -1.6, 7.0, -6.0, 0.9, corne)
        b(5.2, -8.2, 0.7, 7.5, -5.8, 3.2, corne)
        b(5.6, -6.2, 2.2, 7.7, -3.4, 4.3, corne)
        b(5.9, -3.9, 0.4, 7.7, -2.0, 3.2, corne)
        b(6.1, -4.1, -1.6, 7.6, -2.6, 0.6, corne)
        b(6.3, -5.1, -2.4, 7.4, -3.7, -1.3, uni(CORNE[3]))
        # l'oreille, un peu tombante
        b(4.8, -5.4, -1.0, 8.6, -4.3, 0.8, peau, (0, 0, 24), (4.8, -5, 0))
    # deux fleurs qui ont pousse dans la laine
    l += [((-3.6, -11.0, 0.6), (-2.8, -10.3, 1.4), uni((86, 150, 52)), None, None), ((-4.1, -11.6, 0.1), (-2.3, -10.9, 1.9), uni((232, 120, 176)), None, None),
          ((-3.6, -11.8, 0.6), (-2.8, -11.5, 1.4), uni((250, 226, 110)), None, None),
          ((1.9, -11.7, -2.6), (3.5, -11.0, -1.0), uni((250, 250, 250)), None, None), ((2.4, -11.9, -2.1), (3.0, -11.6, -1.5), uni((250, 210, 80)), None, None),
          ((2.4, -11.1, -2.1), (3.0, -10.2, -1.5), uni((86, 150, 52)), None, None)]
    return l


FACES = {  # normale et coins, dans l'ordre attendu par Pieces.java
    'haut': ((0, -1, 0), 'x0y0z1 x1y0z1 x1y0z0 x0y0z0'), 'bas': ((0, 1, 0), 'x0y1z0 x1y1z0 x1y1z1 x0y1z1'),
    'avant': ((0, 0, -1), 'x0y0z0 x1y0z0 x1y1z0 x0y1z0'), 'arriere': ((0, 0, 1), 'x1y0z1 x0y0z1 x0y1z1 x1y1z1'),
    'droite': ((-1, 0, 0), 'x0y0z1 x0y0z0 x0y1z0 x0y1z1'), 'gauche': ((1, 0, 0), 'x1y0z0 x1y0z1 x1y1z1 x1y1z0')}


def tourne(p, r, pv):
    if not r:
        return p
    x, y, z = (p[i] - pv[i] for i in range(3))
    a = math.radians(r[2])
    x, y = x * math.cos(a) - y * math.sin(a), x * math.sin(a) + y * math.cos(a)
    return x + pv[0], y + pv[1], z + pv[2]


def pieces(nom, os_, pivots=None, L=256, H=256):
    """Ecrit un modele « pieces » : un point d'image par pixel ; la moitie basse de l'image (la lueur) reste vide."""
    im = Image.new('RGBA', (L, H))
    sortie, cx, cy, ligne = {}, 0, 0, 0
    for cle, cubes in os_.items():
        ori = (pivots or {}).get(cle, (0, 0, 0))
        quads = sortie.setdefault(cle, {'quads': []})['quads']
        for a, b, peint, r, pv in cubes:
            lim = {'x0': a[0], 'x1': b[0], 'y0': a[1], 'y1': b[1], 'z0': a[2], 'z1': b[2]}
            for n, coins in FACES.values():
                c = [tuple(lim[k[i:i + 2]] for i in (0, 2, 4)) for k in coins.split()]
                w, h = max(1, int(round(math.dist(c[0], c[1])))), max(1, int(round(math.dist(c[0], c[3]))))
                if cx + w + 1 > L:
                    cx, cy, ligne = 0, cy + ligne + 1, 0
                assert cy + h < H // 2, 'image trop petite : ' + nom
                for v in range(h):
                    for u in range(w):
                        fu, fv = (u + 0.5) / w, (v + 0.5) / h
                        q = [c[0][i] + (c[1][i] - c[0][i]) * fu + (c[3][i] - c[0][i]) * fv for i in range(3)]
                        im.putpixel((cx + u, cy + v), tuple(peint(*[q[i] - n[i] * 0.3 for i in range(3)])) + (255,))
                uv = [(cx, cy), (cx + w, cy), (cx + w, cy + h), (cx, cy + h)]
                f = [0] + [round(k, 4) for k in tourne(n, r, (0, 0, 0))]
                for p, (u, v) in zip(c, uv):
                    f += [round(k - o, 4) for k, o in zip(tourne(p, r, pv), ori)] + [round(u / L, 5), round(v / H, 5)]
                quads.append(f)
                cx, ligne = cx + w + 1, max(ligne, h)
    os.makedirs(A + '/pieces', exist_ok=True)
    with open(A + '/pieces/%s.json' % nom, 'w', encoding='utf-8') as fi:
        json.dump({'texture': M + 'textures/pieces/%s.png' % nom, 'os': sortie}, fi, separators=(',', ':'))
    sauver(im, 'pieces/' + nom)
    return sortie, im


def casque():
    s, im = pieces('casque_laine_verdoyante', {'armorHead': cubes_casque()}, None, 128, 128)
    return s['armorHead']['quads'], im


PELERINE = """
................
...33..kk..32...
.g4433k77k3323..
4433233kk323322.
432323w3323g3321
.32233232332321.
.1.b2323g322b.1.
...bB32332pBb...
...bvBpppBvVb...
...bvVcOkCVvb...
...bvVcOckVvb...
...bVvvkkvvVb...
...bBpBcoBpBb...
...bvVvccvVvb...
....bbbbbbbb....
................
"""
PANTALON = """
................
...bbbbbbbbbb...
...bBpBcoBpBb...
...vVVvvvvVVv...
...vVVVvvVVVv...
..vVVVvvvvVVVv..
..vVVvv..vvVVv..
..vVVv....vVVv..
..vVvv....vvVv..
..vVVv....vVVv..
..XYXX....XXYX..
..YXYX....XYXY..
..XYYX....XYYX..
..bbbb....bbbb..
................
................
"""
BOTTES = """
................
................
................
..4433....3344..
.433g32..23g334.
.32w321..123w23.
.123221..122321.
..sSqs....sqSs..
..sSqs....sqSs..
..sSqss..ssqSs..
.ssSqqs..sqqSss.
.sSsSqs..sqSsSs.
.sSsSqs..sqSsSs.
.sssss....sssss.
................
................
"""


CASQUE = """
................
......kk.77.....
....4433YY44....
...432334323g...
..43233233432g..
.4323g323233432.
.bj33233w32323bj
bBpj3323323g3bBp
bpBj22323322bBpB
bjbB2......1bjbB
bBpb2......1bBpb
.bb.2......1.bb.
....1......1....
....11....11....
................
................
"""


# =========================================================================== recettes
def forme(nom, motif, cles, resultat, n=1):
    ecrire(D + '/recipes/%s.json' % nom, {'type': 'minecraft:crafting_shaped', 'pattern': motif,
                                          'key': {k: {'tag': v[1:]} if v[0] == '#' else {'item': v} for k, v in cles.items()},
                                          'result': {'item': resultat, 'count': n}})


def melanges(nom, ingredients, resultat, n=1):
    ecrire(D + '/recipes/%s.json' % nom, {'type': 'minecraft:crafting_shapeless', 'ingredients': [{'item': i} for i in ingredients],
                                          'result': {'item': resultat, 'count': n}})


def recettes():
    cuivre, etain = M + 'coopperingot', M + 'lingot_etain'
    # tout ce qu'il faut savoir miner avant de partir : 27 cuivre, 4 etain, 9 fer, et un bloc d'os pour prevenir de ce qui attend
    forme('pratique_cle_portail', ['ECE', 'COC', 'EFE'], {'E': etain, 'C': M + 'blockdecuivre', 'O': 'minecraft:bone_block', 'F': 'minecraft:iron_block'},
          M + 'cle_arcanum')
    forme('pratique_selle', ['CCC', 'CFC', 'I I'], {'C': 'minecraft:leather', 'F': 'minecraft:string', 'I': 'minecraft:iron_ingot'}, 'minecraft:saddle')
    forme('pratique_corde_remontee', [' C ', 'FCF', 'FFF'], {'C': cuivre, 'F': M + 'fibreortie'}, M + 'corde_remontee')
    forme('pratique_poseur_torches', ['FTF', 'CLC', 'FFF'], {'C': cuivre, 'F': M + 'fibreortie', 'T': 'minecraft:torch', 'L': '#minecraft:planks'},
          M + 'poseur_torches')
    forme('pratique_lit_verdoyant', ['LLL', 'PPP'], {'L': M + 'laineverdoyante', 'P': '#minecraft:planks'}, M + 'lit_verdoyant')
    forme('pratique_lit_abominotouffe', ['LLL', 'PPP'], {'L': M + 'laineabominotouffe', 'P': '#minecraft:planks'}, M + 'lit_abominotouffe')
    l, c = M + 'laineverdoyante', 'minecraft:leather'
    forme('pratique_tenue_pelerine', ['L L', 'LFL', 'CLC'], {'L': l, 'C': c, 'F': cuivre}, M + 'tenue_laine_chestplate')
    forme('pratique_tenue_pantalon', ['LFL', 'L L', 'C C'], {'L': l, 'C': c, 'F': cuivre}, M + 'tenue_laine_leggings')
    forme('pratique_tenue_bottes', ['L L', 'C C'], {'L': l, 'C': c}, M + 'tenue_laine_boots')
    # l'argile sans chercher les rivieres : terre + sable + eau (le seau est rendu)
    forme('pratique_argile', ['TST', 'SES', 'TST'], {'T': 'minecraft:dirt', 'S': '#minecraft:sand', 'E': 'minecraft:water_bucket'}, 'minecraft:clay', 4)
    melanges('pratique_boules_argile', ['minecraft:clay'], 'minecraft:clay_ball', 4)
    ecrire(D + '/recipes/pratique_chair_en_peau.json', {'type': 'minecraft:smelting', 'ingredient': {'item': 'minecraft:rotten_flesh'},
                                                       'result': 'minecraft:rabbit_hide', 'experience': 0.1, 'cookingtime': 200})


def tout():
    sauver(icone(CLE), 'items/cle_arcanum')
    sauver(icone(CORDE), 'items/corde_remontee')
    sauver(icone(POSEUR, {'1': (255, 244, 190), '2': (255, 196, 72), '3': (226, 110, 36)}.items()), 'items/poseur_torches_actif')
    sauver(icone(ETEINT), 'items/poseur_torches')
    objet('cle_arcanum', 'cle_arcanum')
    objet('corde_remontee', 'corde_remontee')
    ecrire(A + '/models/custom/poseur_torches_actif.json', {'parent': 'item/generated', 'textures': {'layer0': M + 'items/poseur_torches_actif'}})
    objet('poseur_torches', 'poseur_torches', overrides=[{'predicate': {M + 'actif': 1}, 'model': M + 'custom/poseur_torches_actif'}])
    v = {'1': VERTS[0], '2': VERTS[1], '3': VERTS[2], '4': VERTS[3], 'g': (232, 120, 176), 'w': (255, 255, 255), 'Y': (250, 226, 110), '7': (232, 120, 176),
         'k': (255, 255, 255), 'b': CORNE[0], 'B': CORNE[1], 'p': CORNE[2], 'j': CORNE[3]}
    sauver(icone(CASQUE, v.items()), 'items/casque_laine_verdoyante')
    lits()
    casque()
    laine_ = dict(v, k=CUIR_SOMBRE, v=(44, 74, 42), V=(60, 98, 56), c=(124, 58, 34), C=(170, 88, 50), o=(204, 120, 72), O=(252, 206, 158), X=CREME[0], Y=CREME[2],
                  s=(34, 26, 24), S=(62, 50, 46), q=(86, 72, 64))
    for piece, dessin in (('chestplate', PELERINE), ('leggings', PANTALON), ('boots', BOTTES)):
        sauver(icone(dessin, laine_.items()), 'items/tenue_laine_' + piece)
        objet('tenue_laine_' + piece, 'tenue_laine_' + piece)
    import tenue
    tenue.fabriquer()
    recettes()


if __name__ == '__main__':
    tout()
