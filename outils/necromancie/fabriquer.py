#!/usr/bin/env python3
"""Forge des sorts de nécromancie : glyphes (16x16), Grimoire forgé, textures des sorts (cercle runique, anneau,
os, chaîne, runes), modèles d'objets, recettes et noms.
Lancer depuis la racine du dépôt : python3 outils/necromancie/fabriquer.py"""
import json, math, os, random, sys
from PIL import Image, ImageDraw, ImageFilter
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'agriculture'))
from pixel import ramp, hx  # noqa

R = 'src/main/resources/'
A = R + 'assets/lemopemodv2/'
ITEMS, ENT, ECRANS = A + 'textures/items/', A + 'textures/entities/necro/', A + 'textures/screens/'
os.makedirs(ENT, exist_ok=True)

# --------------------------------------------------------------------- symboles 9x9
SYM = {
    'orbe': ["..#####..", ".#.....#.", "#..###..#", "#.#####.#", "#.#####.#", "#.#####.#", "#..###..#", ".#.....#.", "..#####.."],
    'toucher': ["...#.#...", ".#.#.#.#.", ".#.#.#.#.", ".#.#.#.#.", ".#######.", "########.", "#.######.", "..#####..", "...###..."],
    'cercle': ["..#####..", ".#..#..#.", "#..#.#..#", "#.#...#.#", "##.....##", "#.#...#.#", "#..#.#..#", ".#..#..#.", "..#####.."],
    'soi': ["...###...", "...###...", "...###...", ".........", "..#####..", ".#.###.#.", ".#.###.#.", "...#.#...", "..##.##.."],
    'os': [".......#.", "......###", "......##.", ".....#...", "....#....", "...#.....", ".##......", "###......", ".#......."],
    'sang': ["....#....", "....#....", "...###...", "...###...", "..#####..", ".###.###.", ".##.####.", ".#######.", "..#####.."],
    'ame': ["..####...", ".######..", ".#.##.#..", ".#.##.#..", ".######..", ".#######.", "..#######", "...###.##", ".....#..."],
    'malediction': [".........", "..#####..", ".#..#..#.", "#..###..#", "#..#.#..#", "#..###..#", ".#..#..#.", "..#####..", "....#...."],
    'chaines': [".###.....", "#...#....", "#..###...", "#.#.#.#..", ".###...#.", "..#.#.#.#", "...###..#", "....#...#", ".....###."],
    'releve': ["..#####..", ".#######.", "#########", "#..###..#", "#..###..#", "####.####", ".#######.", "..#.#.#..", "..#.#.#.."],
    'puissance': ["....#....", "...###...", "..##.##..", ".##...##.", "....#....", "...###...", "..##.##..", ".##...##.", "........."],
    'etendue': ["###...###", "##.....##", "#.#...#.#", "...###...", "...###...", "...###...", "#.#...#.#", "##.....##", "###...###"],
    'duree': ["#######..", ".#...#...", ".#####...", "..###....", "...#.....", "..#.#....", ".#.#.#...", ".#####...", "#######.."],
    'echo': ["#...#...#", ".#...#...", "..#...#..", "..#...#.#", "#.#...#.#", "..#...#.#", "..#...#..", ".#...#...", "#...#...#"],
    'fourche': ["#...#...#", "#...#...#", "##..#..##", ".#..#..#.", ".#######.", "....#....", "....#....", "....#....", "...###..."],
    'hate': ["#...#....", "##..##...", ".##..##..", "..##..##.", "...##..##", "..##..##.", ".##..##..", "##..##...", "#...#...."],
    'transmutation': ["..#####..", ".#.....#.", "#....#..#", "#...###.#", "#..#.#..#", "#.###...#", "#..#....#", ".#.....#.", "..#####.."],
}
SYM['duree'] = ['.' + l[:8] for l in SYM['duree']]
for k, l in SYM.items():
    assert len(l) == 9 and all(len(x) == 9 for x in l), k

FORMES = ['orbe', 'toucher', 'cercle', 'soi']
EFFETS = {'os': '#e8ddb8', 'sang': '#d01424', 'ame': '#4fd8d0', 'malediction': '#a04bd8', 'chaines': '#f0b828', 'releve': '#7fd04a'}
RITES = ['puissance', 'etendue', 'duree', 'echo', 'fourche', 'hate']
NOMS = {'orbe': 'Orbe', 'toucher': 'Toucher', 'cercle': 'Cercle', 'soi': 'Soi', 'os': 'Os', 'sang': 'Sang', 'ame': 'Âme',
        'malediction': 'Malédiction', 'chaines': 'Chaînes', 'releve': 'Relève', 'puissance': 'Puissance', 'etendue': 'Étendue',
        'duree': 'Durée', 'echo': 'Écho', 'fourche': 'Fourche', 'hate': 'Hâte'}
OR = '#ccaa00'


# --------------------------------------------------------------------- glyphes : une plaque d'os noirci, sertie, gravée
def glyphe(g):
    im = Image.new('RGBA', (16, 16))
    bord = ramp(EFFETS.get(g, OR) if g in EFFETS else (OR if g in FORMES else '#9c1a20'), ecart=0.24)
    pierre = ramp('#241418', ecart=0.3)
    encre = ramp(EFFETS.get(g, '#f0d040' if g in FORMES else '#ff8a5a'), ecart=0.2)
    if g in FORMES:  # médaillon rond
        dedans = {(x, y) for x in range(16) for y in range(16) if (x - 7.5) ** 2 + (y - 7.5) ** 2 <= 60}
    elif g in EFFETS:  # plaque aux coins coupés
        dedans = {(x, y) for x in range(16) for y in range(16) if abs(x - 7.5) + abs(y - 7.5) <= 12.1 and 0 <= x < 16}
    else:  # stèle : arrondie en haut, droite en bas
        dedans = {(x, y) for x in range(1, 15) for y in range(16) if y > 4 or (x - 7.5) ** 2 + (y - 6.5) ** 2 <= 46}
    for (x, y) in dedans:
        voisins = sum((x + dx, y + dy) in dedans for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
        if voisins < 4:
            c = bord[4] if x + y < 11 else bord[1] if x + y > 19 else bord[2]
        else:
            c = pierre[2 if (x * 5 + y * 3) % 7 else 3]
            if (x - 1, y - 1) not in dedans or (x, y - 1) in dedans and sum((x + dx, y - 1 + dy) in dedans for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))) < 4:
                c = pierre[1]
        im.putpixel((x, y), c + (255,))
    for y, l in enumerate(SYM[g]):
        for x, ch in enumerate(l):
            if ch != '#':
                continue
            X, Y = x + 3, y + 3 + (g in RITES)
            im.putpixel((X, Y), encre[4 if y < 3 else 3 if y < 6 else 2] + (255,))
            if (y == 8 or SYM[g][y + 1][x] != '#') and (X, Y + 1) in dedans and im.getpixel((X, Y + 1))[:3] in pierre:
                im.putpixel((X, Y + 1), pierre[0] + (255,))
    return im


def grimoire():
    """Le livre vierge du mod, coins dorés et sceau de sang."""
    im = Image.open(ITEMS + 'livre_vierge.png').convert('RGBA')
    o, s = ramp(OR, ecart=0.22), ramp('#c01020', ecart=0.25)
    # sceau de sang au centre de la couverture
    for x, y, c in ((8, 3, o[3]), (7, 4, o[4]), (9, 4, o[2]), (6, 5, o[3]), (10, 5, o[1]), (7, 6, o[2]), (9, 6, o[1]), (8, 7, o[1]),
                    (8, 4, s[3]), (7, 5, s[4]), (8, 5, s[3]), (9, 5, s[2]), (8, 6, s[1])):
        im.putpixel((x, y), c + (255,))
    # coins de la couverture
    for x, y, c in ((8, 1, o[4]), (9, 1, o[3]), (14, 5, o[2]), (13, 5, o[3]), (2, 6, o[3]), (2, 7, o[2]), (6, 10, o[2]), (7, 10, o[1])):
        if im.getpixel((x, y))[3]:
            im.putpixel((x, y), c + (255,))
    return im


# --------------------------------------------------------------------- textures des sorts
def blanchir(im):
    """Blanc partout, seul l'alpha dessine : la couleur vient du sort."""
    out = Image.new('RGBA', im.size, (255, 255, 255, 0))
    out.putalpha(im.getchannel('A'))
    return out


def halo(im, flou=3):
    return blanchir(Image.alpha_composite(im.filter(ImageFilter.GaussianBlur(flou)), im))


def poser_symbole(d, g, cx, cy, s, ang, c):
    """Un symbole 9x9 gravé en rond, tourné vers le centre."""
    for y, l in enumerate(SYM[g]):
        for x, ch in enumerate(l):
            if ch == '#':
                px, py = (x - 4) * s, (y - 4) * s
                pts = []
                for dx, dy in ((-.5, -.5), (.5, -.5), (.5, .5), (-.5, .5)):
                    u, w = px + dx * s * 1.08, py + dy * s * 1.08
                    pts.append((cx + u * math.cos(ang) - w * math.sin(ang), cy + u * math.sin(ang) + w * math.cos(ang)))
                d.polygon(pts, fill=c)


def anneau(n=256):
    N = n * 2
    im = Image.new('RGBA', (N, N), (255, 255, 255, 0))
    d = ImageDraw.Draw(im)
    c, W = N / 2, (255, 255, 255, 255)
    for r, w in ((0.985, 9), (0.93, 3), (0.76, 5), (0.72, 2)):
        d.ellipse([c - c * r, c - c * r, c + c * r, c + c * r], outline=W, width=w)
    ordre = ['os', 'chaines', 'sang', 'malediction', 'ame', 'releve', 'os', 'echo', 'sang', 'puissance', 'ame', 'cercle']
    for i, g in enumerate(ordre):
        a = i / 12 * 2 * math.pi
        poser_symbole(d, g, c + math.cos(a) * c * 0.845, c + math.sin(a) * c * 0.845, 4.8, a + math.pi / 2, W)
        b = a + math.pi / 12
        # entre deux runes, une petite épine vers l'extérieur
        p = lambda r, t: (c + math.cos(t) * c * r, c + math.sin(t) * c * r)
        d.polygon([p(0.92, b), p(0.80, b - 0.03), p(0.77, b), p(0.80, b + 0.03)], fill=W)
    return halo(im).resize((n, n), Image.LANCZOS)


CRANE = ["..#######..", ".#########.", "###########", "###########", "#...###...#", "#...###...#", "##.##.##.##", ".####.####.", "..#######..", "..#.#.#.#..", "..#.#.#.#.."]


def cercle(n=256):
    N = n * 2
    im = Image.new('RGBA', (N, N), (255, 255, 255, 0))
    d = ImageDraw.Draw(im)
    c, W = N / 2, (255, 255, 255, 255)
    for r, w in ((0.97, 6), (0.40, 5), (0.36, 2)):
        d.ellipse([c - c * r, c - c * r, c + c * r, c + c * r], outline=W, width=w)
    pts = [(c + math.cos(i / 7 * 2 * math.pi - math.pi / 2) * c * 0.95, c + math.sin(i / 7 * 2 * math.pi - math.pi / 2) * c * 0.95) for i in range(7)]
    for i in range(7):
        d.line([pts[i], pts[(i + 3) % 7]], fill=(255, 255, 255, 210), width=5)
    # le centre reste vide, pour le crâne
    r = c * 0.345
    d.ellipse([c - r, c - r, c + r, c + r], fill=(255, 255, 255, 0))
    s = c * 0.045
    for y, l in enumerate(CRANE):
        for x, ch in enumerate(l):
            if ch == '#':
                X, Y = c + (x - 5.5) * s, c + (y - 5.5) * s
                d.rectangle([X, Y, X + s, Y + s], fill=W)
    return halo(im).resize((n, n), Image.LANCZOS)


def rune(g):
    """Le symbole en 33x33, cerné de noir : la teinte du sort le colore, le contour reste sombre."""
    im = Image.new('RGBA', (33, 33))
    px = {(x * 3 + 3 + i, y * 3 + 3 + j) for y, l in enumerate(SYM[g]) for x, ch in enumerate(l) if ch == '#' for i in range(3) for j in range(3)}
    for (x, y) in px:
        for dx in (-1, 0, 1):
            for dy in (-1, 0, 1):
                if (x + dx, y + dy) not in px:
                    im.putpixel((x + dx, y + dy), (20, 12, 14, 255))
    for p in px:
        im.putpixel(p, (255, 255, 255, 255))
    return im


def os_tex():
    rnd = random.Random(5)
    im = Image.new('RGBA', (16, 16))
    c = ramp('#d8cba4', ecart=0.16)
    for y in range(16):
        for x in range(16):
            v = 3 if 3 <= x <= 7 else 2 if x < 12 else 1
            if rnd.random() < 0.12:
                v = max(0, v - 1)
            im.putpixel((x, y), (c[v] if y < 13 else ramp('#a08a68')[max(0, v - 1)]) + (255,))
    # fêlures, et le pied taché de sang et de terre
    for x, y in ((5, 4), (5, 5), (6, 6), (6, 7), (10, 9), (9, 10), (9, 11), (3, 9), (4, 10)):
        im.putpixel((x, y), hx('#7a6a4c') + (255,))
    for x in range(16):
        for y in range(13 - rnd.randint(0, 2), 16):
            im.putpixel((x, y), hx('#5a1418' if (x + y) % 3 else '#3a2a20') + (255,))
    return im


def chaine_tex():
    """Moitié gauche : le maillon de face ; moitié droite : le maillon de profil, décalé d'une demi-longueur."""
    im = Image.new('RGBA', (16, 16))
    c = ramp('#b8912a', ecart=0.26)
    for y in range(10):
        for x in range(1, 7):
            if x in (1, 6) and 1 <= y <= 8 or x in (2, 5) and (y in (0, 1, 8, 9)) or x in (3, 4) and y in (0, 9) or x in (2, 5) and 2 <= y <= 7:
                im.putpixel((x, y), c[4 if x == 2 and y < 5 else 3 if x < 4 else 1] + (255,))
    for y in range(8, 18):
        for x in (11, 12):
            im.putpixel((x, y % 16), c[3 if x == 11 else 1] + (255,))
    return im


def ecrire_json(chemin, o):
    with open(chemin, 'w', encoding='utf-8') as f:
        json.dump(o, f, ensure_ascii=False, indent=2)
        f.write('\n')


# --------------------------------------------------------------------- recettes : cendre d'os, sang de terre, pièce, et un ingrédient propre
INGREDIENTS = {'toucher': 'minecraft:rotten_flesh', 'cercle': 'minecraft:obsidian', 'soi': 'minecraft:golden_apple',
               'sang': 'minecraft:ghast_tear', 'ame': 'minecraft:soul_lantern', 'malediction': 'minecraft:fermented_spider_eye',
               'puissance': 'minecraft:blaze_powder', 'etendue': 'minecraft:ender_pearl', 'duree': 'minecraft:clock', 'hate': 'minecraft:sugar'}

if __name__ == '__main__':
    for g in NOMS:
        glyphe(g).save(ITEMS + 'glyphe_necro_%s.png' % g)
        ecrire_json(A + 'models/item/glyphe_necro_%s.json' % g, {'parent': 'item/generated', 'textures': {'layer0': 'lemopemodv2:items/glyphe_necro_' + g}})
    for g in SYM:
        rune(g).save(ENT + 'rune_%s.png' % g)
    L = grimoire()
    L.save(ITEMS + 'grimoire_forge.png')
    L.resize((32, 32), Image.NEAREST).save(ECRANS + 'livre_forge.png')
    ecrire_json(A + 'models/item/grimoire_forge.json', {'parent': 'item/generated', 'textures': {'layer0': 'lemopemodv2:items/grimoire_forge'}})
    anneau().save(ENT + 'anneau.png')
    cercle().save(ENT + 'cercle.png')
    os_tex().save(ENT + 'os.png')
    chaine_tex().save(ENT + 'chaine.png')
    for g, ing in INGREDIENTS.items():
        ecrire_json(R + 'data/lemopemodv2/recipes/necro_glyphe_%s.json' % g, {
            'type': 'minecraft:crafting_shaped', 'pattern': ['CSC', 'SXS', 'CPC'],
            'key': {'C': {'item': 'lemopemodv2:cendreossanctifeir'}, 'S': {'item': 'lemopemodv2:sangtereitem'}, 'X': {'item': ing},
                    'P': {'item': 'lemopemodv2:pieceempereurdessquelettes'}},
            'result': {'item': 'lemopemodv2:glyphe_necro_' + g, 'count': 1}})
    # noms, ajoutés à la fin du fichier de langue sans toucher au reste
    chemin = A + 'lang/en_us.json'
    lang = json.load(open(chemin, encoding='utf-8'))
    neufs = {'item.lemopemodv2.glyphe_necro_' + g: 'Glyphe nécromantique : ' + n for g, n in NOMS.items()}
    neufs['item.lemopemodv2.grimoire_forge'] = 'Grimoire forgé'
    neufs['entity.lemopemodv2.sort_necromancie'] = 'Sort de nécromancie'
    neufs = {k: v for k, v in neufs.items() if k not in lang}
    if neufs:
        t = open(chemin, encoding='utf-8').read().rstrip()
        assert t.endswith('}')
        t = t[:-1].rstrip() + ''.join(',\n  %s: %s' % (json.dumps(k), json.dumps(v, ensure_ascii=False)) for k, v in neufs.items()) + '\n}\n'
        json.loads(t)
        open(chemin, 'w', encoding='utf-8').write(t)
    print('ok')
