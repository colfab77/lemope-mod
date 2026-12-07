"""Textures de la magie elementaire : objets (16x16), icones de la roue, et textures des sorts (entites).
Lancer depuis la racine du depot : python3 outils/magie/textures.py"""
import math, os, random, sys
from PIL import Image, ImageDraw, ImageFilter
sys.path.insert(0, os.path.join(os.path.dirname(__file__), '..', 'agriculture'))
from pixel import Toile, ramp, hx  # noqa
from objets import ascii, fini, fiole  # noqa

A = 'src/main/resources/assets/lemopemodv2/'
ITEMS = A + 'textures/items/'
ENT = A + 'textures/entities/magie/'
ICO = A + 'textures/screens/magie/'
for d in (ITEMS, ENT, ICO):
    os.makedirs(d, exist_ok=True)

# id, couleur, couleur secondaire, cristal
EL = [
    ('eau', '#2f8ce0', '#9fe6ff', 'cristal_maree'),
    ('air', '#bfeaf0', '#ffffff', 'cristal_nuee'),
    ('terre', '#8a6a3a', '#5fae4a', 'cristal_roche'),
    ('feu', '#ff6a1a', '#ffd24a', 'cristal_braise'),
    ('obscur', '#4a2a6a', '#b070ff', 'cristal_ombre'),
    ('lumiere', '#ffe27a', '#ffffff', 'cristal_aube'),
    ('plante', '#3fa83a', '#d8ff7a', 'cristal_seve'),
    ('foudre', '#8ad8ff', '#fffad0', 'cristal_orage'),
    ('glace', '#a8e8ff', '#ffffff', 'cristal_givre'),
]

# --------------------------------------------------------------------- symboles 9x9
SYM = {
    'eau': ["....#....", "...###...", "...###...", "..#####..", ".###.###.", ".##.####.", ".#.#####.", "..#####..", "...###..."],
    'air': [".######..", "#......#.", ".....#.#.", ".####..#.", "#......#.", "#.####...", "#.....##.", ".#######.", "........."],
    'terre': ["....#....", "...###...", "..##.##..", "..#####..", ".###.###.", ".#######.", "####.####", "#########", "........."],
    'feu': ["....#....", "...##....", "...###.#.", "..####.#.", ".###.###.", ".##..###.", ".##..##..", "..#####..", "...###..."],
    'obscur': ["..####...", ".##......", "##.......", "##.......", "##.......", "##.......", "##.......", ".##......", "..####..."],
    'lumiere': ["#...#...#", ".#..#..#.", "...###...", "..#####..", "#########", "..#####..", "...###...", ".#..#..#.", "#...#...#"],
    'plante': [".....####", "...######", "..###.###", ".###.####", ".##.#####", "##.#####.", "#.#####..", "#..###...", "#........"],
    'foudre': ["....####.", "...####..", "..####...", ".#######.", "....###..", "...###...", "..###....", ".##......", "#........"],
    'glace': ["#...#...#", ".#.###.#.", "..#.#.#..", ".#..#..#.", "#########", ".#..#..#.", "..#.#.#..", ".#.###.#.", "#...#...#"],
}


def symbole(t, el, c1, c2, dx, dy):
    for y, l in enumerate(SYM[el]):
        for x, ch in enumerate(l):
            if ch == '#':
                t.put(x + dx, y + dy, c2 if y < 4 else c1)


# --------------------------------------------------------------------- objets
LIVRE = [
    "................",
    "...ccccccccccc..",
    "..cCCCCCCCCCCCp.",
    "..cCCCCCCCCCCCp.",
    "..cCCCCCCCCCCCp.",
    "..cCCCCCCCCCCCp.",
    "..cCCCCCCCCCCCp.",
    "..cCCCCCCCCCCCp.",
    "..cCCCCCCCCCCCp.",
    "..cCCCCCCCCCCCp.",
    "..cCCCCCCCCCCCp.",
    "..cCCCCCCCCCCCp.",
    "..cCCCCCCCCCCCp.",
    "..cCCCCCCCCCCCp.",
    "..cccccccccccpp.",
    "...pppppppppp...",
]


def livre(couv, gemme, el=None, or_='#e0b040'):
    t = Toile()
    C = ramp(couv, ecart=0.22)
    O = ramp(or_)
    ascii(t, LIVRE, {'c': C[0], 'C': C[2], 'p': hx('#efe4c8')})
    for y in range(2, 14):
        t.put(3, y, C[1])
        t.put(4, y, O[2] if y in (3, 12) else C[1])
    for x in range(5, 14):
        t.put(x, 2, O[3]); t.put(x, 13, O[1])
    G = ramp(gemme, ecart=0.25)
    if el:
        symbole(t, el, G[2], G[4], 5, 4)
    else:  # grimoire des arcanes : oeil en etoile
        for x, y in ((9, 4), (9, 5), (9, 11), (9, 10), (6, 7), (6, 8), (12, 7), (12, 8)):
            t.put(x, y, O[3])
        for x in range(7, 12):
            for y in range(6, 10):
                t.put(x, y, G[1] if (x in (7, 11) or y in (6, 9)) else G[3])
        t.put(9, 7, (255, 255, 255)); t.put(9, 8, G[4])
    return fini(t, 0.3)


ROULEAU = [
    "................",
    "................",
    "..rRRRRRRRRRRr..",
    ".rRppppppppppRr.",
    ".rpPPPPPPPPPPpr.",
    "..pPPPPPPPPPPp..",
    "..pPPPPPPPPPPp..",
    "..pPPPPPPPPPPp..",
    "..pPPPPPPPPPPp..",
    "..pPPPPPPPPPPp..",
    "..pPPPPPPPPPPp..",
    ".rpPPPPPPPPPPpr.",
    ".rRppppppppppRr.",
    "..rRRRRRRRRRRr..",
    "................",
    "................",
]


def parchemin(couleur, ancien, el):
    t = Toile()
    P = ramp('#c9a66a' if ancien else '#efe2bc', ecart=0.18)
    ascii(t, ROULEAU, {'r': P[0], 'R': P[1], 'p': P[2], 'P': P[3]})
    E = ramp(couleur, ecart=0.25)
    if ancien:
        rnd = random.Random(el)
        for _ in range(7):
            t.put(rnd.randint(3, 12), rnd.randint(4, 10), P[1])
        for x, y in ((7, 10), (8, 10), (7, 11), (8, 11), (6, 11), (9, 11), (7, 12), (8, 12)):
            t.put(x, y, E[1] if y == 12 else E[2])
        t.put(7, 10, E[4])
    else:
        for y in range(5, 11):
            t.put(7, y, E[2]); t.put(8, y, E[3])
    for y in (5, 7, 9):
        for x in range(4, 12):
            if not ancien and x in (7, 8):
                continue
            if (x + y) % 3:
                t.put(x, y, P[1])
    return fini(t, 0.3)


def page_legendaire():
    t = Toile()
    P = ramp('#f2dc90', ecart=0.2)
    for y in range(2, 14):
        for x in range(4, 12):
            t.put(x + (1 if y > 8 and x == 11 else 0), y, P[3] if (x + y) % 5 else P[4])
    for y in (4, 6, 8, 10):
        for x in range(5, 11):
            if (x * 7 + y) % 4:
                t.put(x, y, hx('#8a5a20'))
    O = ramp('#e0a020')
    for x in range(4, 12):
        t.put(x, 2, O[1]); t.put(x, 13, O[1])
    t.put(8, 11, hx('#d02a2a')); t.put(9, 11, hx('#ff5a3a')); t.put(8, 12, hx('#a01a1a'))
    for p in ((2, 3), (13, 5), (2, 11), (13, 12), (7, 0)):
        t.put(p[0], p[1], (255, 250, 210))
    return fini(t, 0.25)


CRISTAL = [
    "................",
    "........1.......",
    ".......121......",
    ".......123......",
    "...1...123......",
    "..121..1234..1..",
    "..1231.1234.121.",
    "..1234.1234.123.",
    "...234.1234.234.",
    "...234.1234.234.",
    "...234.1234.23..",
    "....34.1234.3...",
    "...ssssssssss...",
    "..sSSSSSSSSSSs..",
    "...ssssssssss...",
    "................",
]


def cristal(couleur):
    t = Toile()
    C = ramp(couleur, ecart=0.24)
    S = ramp('#6a6a72')
    ascii(t, CRISTAL, {'1': C[4], '2': C[3], '3': C[2], '4': C[1], 's': S[1], 'S': S[2]})
    t.put(8, 4, (255, 255, 255)); t.put(3, 6, (255, 255, 255))
    return fini(t, 0.3)


def ecrire(t, nom):
    t.image().save(ITEMS + nom + '.png')


ecrire(livre('#3a1a5a', '#c060ff'), 'grimoire_arcanes')
for el, c1, c2, cr in EL:
    ecrire(livre({'air': '#6a8aa0', 'lumiere': '#c09030', 'glace': '#4a7aa0'}.get(el, c1), c2 if el not in ('air', 'lumiere', 'glace') else '#ffffff', el), 'grimoire_' + el)
    ecrire(parchemin(c1, False, el), 'parchemin_' + el)
    ecrire(parchemin(c1, True, el), 'parchemin_ancien_' + el)
    ecrire(cristal(c1 if el != 'air' else '#9ad0e0'), cr)
ecrire(page_legendaire(), 'page_legendaire')
for nom, c, et in (('essence_rosee', '#5ac8f0', [(7, 10)]), ('essence_brise', '#d8f4ff', [(8, 11), (6, 9)]),
                   ('essence_argile', '#a8784a', None), ('essence_solaire', '#ffd040', [(7, 10), (9, 12)])):
    if not os.path.exists(ITEMS + nom + '.png'):
        ecrire(fiole(c, etoiles=et), nom)

# icones de la roue (16x16)
for el, c1, c2, cr in EL:
    t = Toile()
    C = ramp(c1, ecart=0.25)
    symbole(t, el, C[2], C[4], 3, 3)
    fini(t, 0.4).image().save(ICO + el + '.png')

# --------------------------------------------------------------------- textures des sorts (blanc sur transparent)
def sauver(img, nom):
    # premultiplie : les rendus additifs (getEyes) ignorent l'alpha
    px = img.load()
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = px[x, y]
            px[x, y] = (r * a // 255, g * a // 255, b * a // 255, a)
    img.save(ENT + nom + '.png')


def lueur(n=64):
    im = Image.new('RGBA', (n, n))
    px = im.load()
    for y in range(n):
        for x in range(n):
            d = math.hypot(x - n / 2 + 0.5, y - n / 2 + 0.5) / (n / 2)
            a = max(0, 1 - d) ** 2.2
            px[x, y] = (255, 255, 255, int(255 * a))
    return im


def flux(w=64, h=64):
    rnd = random.Random(3)
    im = Image.new('RGBA', (w, h))
    px = im.load()
    bandes = [(rnd.random() * h, rnd.uniform(1.5, 5), rnd.uniform(0.3, 1), rnd.random() * 6.28, rnd.randint(1, 3)) for _ in range(14)]
    for y in range(h):
        for x in range(w):
            v = 0
            for (c, l, f, ph, k) in bandes:
                yy = c + 3 * math.sin(x / w * 6.283 * k + ph)
                d = min(abs(y - yy), h - abs(y - yy))
                v += f * math.exp(-(d / l) ** 2)
            a = min(1, v * 0.8)
            px[x, y] = (255, 255, 255, int(255 * a))
    return im


def bulle(n=64):
    im = Image.new('RGBA', (n, n))
    px = im.load()
    for y in range(n):
        for x in range(n):
            d = math.hypot(x - n / 2 + 0.5, y - n / 2 + 0.5) / (n / 2)
            if d > 1:
                continue
            a = 0.12 + 0.85 * (d ** 6)
            hl = math.hypot(x - n * 0.32, y - n * 0.3) / n
            a = min(1, a + max(0, 0.9 - hl * 9))
            px[x, y] = (255, 255, 255, int(255 * a))
    return im


def aile(n=64):
    im = Image.new('RGBA', (n, n))
    d = ImageDraw.Draw(im)
    # aile vers la droite, attache en bas a gauche ; plumes en eventail
    for i in range(9):
        ang = math.radians(-8 - i * 9)
        long_ = n * (0.95 - i * 0.05)
        x1, y1 = 2 + math.cos(ang) * long_, n - 6 + math.sin(ang) * long_
        a = 230 - i * 12
        d.line([(2, n - 6), (x1, y1)], fill=(255, 255, 255, a), width=max(3, 9 - i // 2))
        d.ellipse([x1 - 4, y1 - 4, x1 + 4, y1 + 4], fill=(255, 255, 255, a))
    return im.filter(ImageFilter.GaussianBlur(0.8))


GLYPHES = {
    'eau': lambda d, x, y, s, c: d.arc([x - s, y - s, x + s, y + s], 200, 340, fill=c, width=2),
    'air': lambda d, x, y, s, c: d.arc([x - s, y - s / 2, x + s, y + s / 2], 0, 270, fill=c, width=2),
    'terre': lambda d, x, y, s, c: d.polygon([(x, y - s), (x + s, y + s), (x - s, y + s)], outline=c),
    'feu': lambda d, x, y, s, c: d.polygon([(x, y - s), (x + s * 0.6, y + s * 0.6), (x, y + s * 0.2), (x - s * 0.6, y + s * 0.6)], outline=c),
    'obscur': lambda d, x, y, s, c: d.arc([x - s, y - s, x + s, y + s], 60, 300, fill=c, width=2),
    'lumiere': lambda d, x, y, s, c: [d.line([(x - s, y), (x + s, y)], fill=c, width=2), d.line([(x, y - s), (x, y + s)], fill=c, width=2)],
    'plante': lambda d, x, y, s, c: d.ellipse([x - s / 2, y - s, x + s / 2, y + s], outline=c, width=2),
    'foudre': lambda d, x, y, s, c: d.line([(x - s / 2, y - s), (x + s / 3, y - s / 5), (x - s / 3, y + s / 5), (x + s / 2, y + s)], fill=c, width=2),
    'glace': lambda d, x, y, s, c: [d.line([(x + math.cos(k * 1.047) * s, y + math.sin(k * 1.047) * s), (x - math.cos(k * 1.047) * s, y - math.sin(k * 1.047) * s)], fill=c, width=2) for k in range(3)],
}
POLY = {'eau': 6, 'air': 5, 'terre': 4, 'feu': 3, 'obscur': 5, 'lumiere': 8, 'plante': 6, 'foudre': 3, 'glace': 6}


def cercle(el, n=256):
    S = 2
    N = n * S
    im = Image.new('RGBA', (N, N))
    d = ImageDraw.Draw(im)
    c = N / 2
    W = (255, 255, 255, 255)
    F = (255, 255, 255, 150)
    for r, w in ((0.98, 6), (0.92, 3), (0.70, 4), (0.64, 2), (0.30, 3)):
        R = c * r
        d.ellipse([c - R, c - R, c + R, c + R], outline=W, width=w * S // 2 + 1)
    # anneau de runes
    rnd = random.Random(el)
    nb = 24
    for i in range(nb):
        a = i / nb * 6.283
        x, y = c + math.cos(a) * c * 0.81, c + math.sin(a) * c * 0.81
        if i % 4 == 0:
            GLYPHES[el](d, x, y, c * 0.06, W)
        else:
            for _ in range(2):
                a1 = a + rnd.uniform(-0.08, 0.08)
                r1, r2 = rnd.uniform(0.75, 0.8), rnd.uniform(0.82, 0.87)
                d.line([(c + math.cos(a1) * c * r1, c + math.sin(a1) * c * r1),
                        (c + math.cos(a + rnd.uniform(-0.1, 0.1)) * c * r2, c + math.sin(a + rnd.uniform(-0.1, 0.1)) * c * r2)], fill=W, width=3)
    # etoile / polygones interieurs
    k = POLY[el]
    pts = [(c + math.cos(i / k * 6.283 - 1.5708) * c * 0.64, c + math.sin(i / k * 6.283 - 1.5708) * c * 0.64) for i in range(k)]
    pas = 2 if k in (5, 8) else 1
    for i in range(k):
        d.line([pts[i], pts[(i + pas) % k]], fill=W, width=4)
    if k in (3, 4, 6):
        pts2 = [(c + math.cos(i / k * 6.283 + 1.5708) * c * 0.64, c + math.sin(i / k * 6.283 + 1.5708) * c * 0.64) for i in range(k)]
        for i in range(k):
            d.line([pts2[i], pts2[(i + 1) % k]], fill=F, width=3)
    for (x, y) in pts:
        d.ellipse([x - 10, y - 10, x + 10, y + 10], outline=W, width=3)
    GLYPHES[el](d, c, c, c * 0.18, W)
    im = im.resize((n, n), Image.LANCZOS)
    glow = im.filter(ImageFilter.GaussianBlur(3))
    out = Image.alpha_composite(glow, im)
    return out


sauver(lueur(), 'lueur')
sauver(flux(), 'flux')
sauver(bulle(), 'bulle')
sauver(Image.new('RGBA', (16, 16), (255, 255, 255, 255)), 'blanc')
# aile.png (aile de plumes) et coeur.png sont dessinés à part : voir ailes.py
for el, *_ in EL:
    sauver(cercle(el), 'cercle_' + el)
print('ok')
