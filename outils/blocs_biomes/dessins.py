"""Dessins 16x16 des blocs des biomes (27 decembre 2026), tous faits par code : petites palettes de 5 ou 6 teintes, comme Minecraft.

Une texture est une grille de numeros de teinte (0 = la plus sombre) qui se raccorde sur les quatre bords, peinte ensuite avec une palette.
    from dessins import DESSINS ; DESSINS['sable_rouille']()  ->  Image RGBA 16x16
"""
import math
import random

from PIL import Image

# ----------------------------------------------------------------------------- palettes, de la plus sombre a la plus claire
P = {
    'rouille': ['7a3320', '9c4527', 'b75a30', 'cb6f3b', 'da8549', 'e89d5e'],       # gres des rats
    'sable_rouille': ['b45a30', 'c2673a', 'cd7443', 'd6804c', 'df8f59', 'e8a06b'],
    'mesa': ['4c2019', '622a1f', '783526', '8c412d', '9e4f36', 'b06043'],          # roche rouge sombre
    'ocre': ['a2602a', 'b87233', 'c9843d', 'd5954a', 'dfa65a', 'e9b970'],
    'creme': ['b89573', 'c9a987', 'd6b999', 'e0c7a9', 'e9d4ba', 'f1e1cb'],
    'dunes': ['b98a3c', 'cda04c', 'dcb45e', 'e6c472', 'eed287', 'f6e1a2'],         # gres des fennecs
    'sable_dunes': ['d3a95a', 'ddb566', 'e5c074', 'ebca82', 'f0d492', 'f6dfa6'],
    'ambre': ['7d5429', '946736', 'a97a43', 'ba8c51', 'c99e62', 'd8b077'],         # roche des dunes
    'torchis': ['c9a77a', 'd8b98c', 'e2c69b', 'e9d0a8', 'efd9b5', 'f5e4c6'],
    'oasis': ['0f4a55', '176a72', '1f8a8c', '35a8a2', '62c6b8', '9fe3d2'],
    'crepuscule': ['4a1f4f', '6d2b5c', '96385f', 'c24d59', 'e0724f', 'f3a45c'],
    'granit': ['46525f', '566473', '677687', '7a8a9b', '8f9fb0', 'a8b8c8'],        # granit de givre
    'neige': ['b9cfe6', 'cbdef0', 'dbe9f6', 'e7f1fa', 'f1f8fd', 'ffffff'],
    'cristal': ['2f5fb0', '4482d2', '62a4ea', '8bc4f6', 'b9e1fd', 'eefaff'],
    'glace': ['5d95cf', '78aede', '93c4ea', 'aed7f3', 'c9e8fa', 'eaf8ff'],
    'metal': ['3b3230', '574641', '75594e', '8f7061', 'a78a78', 'c2a994'],
    'rouillure': ['5a2717', '7c371d', '9c4a24', 'b9622f', 'd07c40', 'e39a5b'],
    'baobab': ['8d8272', 'a89d8b', 'bfb5a3', 'd0c7b7', 'dfd8ca', 'ede8de'],        # bois mort, blanchi
    'sapin': ['4a3527', '5e4533', '725540', '86674e', '99795d', 'ad8d6f'],
    'bouleau': ['b7a07c', 'c9b48f', 'd8c5a1', 'e4d4b3', 'eee1c6', 'f7eedb'],
    'basalte': ['1c1a20', '29262e', '37333c', '45414b', '55515c', '6a6672'],
    'braise': ['7a1a08', 'b8300c', 'e65a14', 'fb8a24', 'ffba48', 'ffe89a'],
    'marais': ['2f3a2c', '3f4d38', '516146', '647556', '7a8a68', '95a37f'],
    'mousse': ['2d4a1c', '3f6425', '53802f', '6a9b3b', '86b44e', 'a6cc6b'],
    'blanc': ['b3a98c', 'c6bd a2'.replace(' ', ''), 'd5cdb5', 'e0d9c4', 'eae4d3', 'f5f1e4'],
    'laque': ['5e0f12', '7d161a', '9b2022', 'b52d2b', 'cb4238', 'e0624f'],
    'nacre': ['a9a3c4', 'bfbad6', 'd3cbe2', 'e4d9e8', 'efe6ee', 'fbf6f8'],
    'petales': ['a89f98', 'bdb5ae', 'cec7c0', 'dbd5cf', 'e6e1dc', 'f2efeb'],
    'or': ['7c4d12', 'a86e1a', 'd0952a', 'ecba45', 'f9da72', 'fff2b4'],
}


def rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))


PAL = {k: [rgb(c) for c in v] for k, v in P.items()}


class Grille:
    """16 x 16 teintes d'une palette ; les coordonnees tournent (raccord parfait)."""

    def __init__(self, pal, base=3):
        self.pal = pal
        self.g = [[(pal, float(base), 255) for _ in range(16)] for _ in range(16)]

    def set(self, x, y, t, pal=None, a=255):
        self.g[y % 16][x % 16] = (pal or self.pal, float(t), a)

    def add(self, x, y, d):
        p, t, a = self.g[y % 16][x % 16]
        self.g[y % 16][x % 16] = (p, t + d, a)

    def rect(self, x0, y0, x1, y1, t, pal=None, a=255):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self.set(x, y, t, pal, a)

    def motif(self, x0, y0, lignes, cles):
        """Un petit dessin ecrit en lettres : cles = {lettre: (teinte, palette)}."""
        for y, l in enumerate(lignes):
            for x, c in enumerate(l):
                if c in cles:
                    self.set(x0 + x, y0 + y, *cles[c])

    def image(self):
        im = Image.new('RGBA', (16, 16))
        for y in range(16):
            for x in range(16):
                p, t, a = self.g[y][x]
                im.putpixel((x, y), PAL[p][max(0, min(5, int(round(t))))] + (a,) if a else (0, 0, 0, 0))
        return im


def bruit(graine, taille=4):
    """Bruit doux qui se raccorde tous les 16 pixels, de -1 a 1."""
    r = random.Random(graine)
    n = 16 // taille
    v = [[r.uniform(-1, 1) for _ in range(n)] for _ in range(n)]

    def f(x, y):
        fx, fy = (x % 16) / taille, (y % 16) / taille
        i, j = int(fx), int(fy)
        u, w = fx - i, fy - j
        u, w = u * u * (3 - 2 * u), w * w * (3 - 2 * w)
        a = v[j % n][i % n] * (1 - u) + v[j % n][(i + 1) % n] * u
        b = v[(j + 1) % n][i % n] * (1 - u) + v[(j + 1) % n][(i + 1) % n] * u
        return a * (1 - w) + b * w
    return f


# ----------------------------------------------------------------------------- familles
def sable(pal, graine, rides=0.0):
    """Sable : grain fin ; rides = petites vagues laissees par le vent."""
    g, r, b = Grille(pal), random.Random(graine), bruit(graine, 4)
    for y in range(16):
        for x in range(16):
            t = 2.9 + b(x, y) * 0.7 + r.choice((-0.9, -0.4, 0, 0, 0.3, 0.8))
            if rides:
                v = math.sin(2 * math.pi * (y * 3 + 2.2 * math.sin(2 * math.pi * x / 16)) / 16)
                t += rides * (1 if v > 0.75 else -1 if v < -0.8 else 0)
            g.set(x, y, t)
    for _ in range(5):
        g.set(r.randrange(16), r.randrange(16), 0.6)
        g.set(r.randrange(16), r.randrange(16), 5)
    return g.image()


def strates(pal, graine, couches=(3, 4, 2, 4, 3), pas=0.5):
    """Gres naturel : couches horizontales ondulees, joint sombre dessous, liseré clair dessus."""
    g, r = Grille(pal), random.Random(graine)
    phases = [r.uniform(0, 6.28) for _ in couches]
    bords, y0 = [], 0
    for h in couches:
        bords.append(y0)
        y0 += h
    for x in range(16):
        ys = [b + int(round(pas * math.sin(2 * math.pi * x / 16 + p) + pas * 0.6 * math.sin(4 * math.pi * x / 16 + 2 * p))) for b, p in zip(bords, phases)]
        for k, h in enumerate(couches):
            bas = ys[(k + 1) % len(ys)] + (16 if k == len(ys) - 1 else 0)
            for y in range(ys[k], bas):
                t = (3.4, 2.7, 3.9, 3.0, 2.4)[k % 5] + r.choice((-0.5, 0, 0, 0.4))
                if y == bas - 1:
                    t = 1.1 if r.random() < 0.8 else 2
                elif y == ys[k]:
                    t += 0.8
                g.set(x, y, t)
    return g.image()


def roche(pal, graine, fissures=5, relief=1.3):
    """Roche brute : facettes eclairees en haut a gauche, creux sombres entre elles (points de Voronoi qui se raccordent)."""
    g, r, b = Grille(pal), random.Random(graine), bruit(graine + 1, 8)
    pts = [(r.uniform(0, 16), r.uniform(0, 16), r.uniform(-0.7, 0.7)) for _ in range(fissures + 5)]
    for y in range(16):
        for x in range(16):
            d = []
            for px, py, h in pts:
                dx, dy = (x - px + 8) % 16 - 8, (y - py + 8) % 16 - 8
                d.append((math.hypot(dx, dy * 1.35), dx, dy, h))
            d.sort()
            _, dx, dy, h = d[0]
            t = 2.8 + h + b(x, y) * 0.4 - (dx + dy * 1.3) * 0.16 * relief + r.choice((-0.4, 0, 0, 0.4))
            if d[1][0] - d[0][0] < 0.75:
                t = 0.9 if dx + dy > 0 else 1.6
            g.set(x, y, t)
    return g.image()


def poli(pal, graine):
    """Pierre polie : une grande dalle a bord biseaute, presque lisse."""
    g, r, b = Grille(pal), random.Random(graine), bruit(graine, 8)
    for y in range(16):
        for x in range(16):
            g.set(x, y, 3.0 + b(x, y) * 0.55 + r.choice((-0.35, 0, 0, 0, 0.35)))
    for k in range(16):
        g.set(k, 0, 4.7)
        g.set(0, k, 4.3)
        g.set(k, 15, 0.8)
        g.set(15, k, 1.3)
    g.set(0, 15, 2)
    g.set(15, 0, 3)
    for k in range(2, 14):
        g.add(k, 1, 0.4)
        g.add(k, 14, -0.6)
    return g.image()


def briques(pal, graine, rang=4, large=8, joint=0.4, usure=0.12, chapeau=None):
    """Briques en quinconce, chacune un peu differente. chapeau = palette d'une couche posee sur le haut (neige, mousse)."""
    g, r = Grille(pal), random.Random(graine)
    n = 16 // rang
    for j in range(n):
        dec = (large // 2) * (j % 2)
        for i in range(16 // large):
            ton = r.uniform(-0.55, 0.55)
            for y in range(rang):
                for x in range(large):
                    t = 3.0 + ton + r.choice((-0.35, 0, 0, 0.35))
                    if y == 0:
                        t += 0.9
                    elif y == rang - 2:
                        t -= 0.7
                    if x == 0:
                        t += 0.3
                    elif x == large - 2:
                        t -= 0.5
                    if y == rang - 1 or x == large - 1:
                        t = joint + (0.6 if r.random() < 0.25 else 0)
                    elif r.random() < usure and (x in (0, large - 2) or y == rang - 2):
                        t = 1.4
                    g.set(dec + i * large + x, j * rang + y, t)
    if chapeau:
        for j in range(n):   # des paquets de neige, pas une ligne : un long et un court par rang
            x = r.randrange(16)
            for l in (r.randint(5, 8), r.randint(2, 4)):
                for k in range(l):
                    g.set(x + k, j * rang, 4.8 if k < l - 1 else 3, chapeau)
                    if 0 < k < l - 1 and r.random() < 0.6:
                        g.set(x + k, j * rang + 1, 2.8, chapeau)
                x += l + r.randint(2, 4)
    return g.image()


def colonne(pal, graine):
    """Fut de colonne cannele."""
    g, r = Grille(pal), random.Random(graine)
    prof = [1.0, 3.4, 4.4, 3.2, 1.6, 3.6, 4.5, 3.3, 1.4, 3.4, 4.2, 3.0, 1.4, 3.2, 3.6, 2.0]
    for y in range(16):
        for x in range(16):
            g.set(x, y, prof[x] - (0.5 if x > 10 else 0) + r.choice((-0.3, 0, 0, 0.3)))
    return g.image()


def bout_colonne(pal, graine):
    g, r = Grille(pal), random.Random(graine)
    for y in range(16):
        for x in range(16):
            c = max(abs(x - 7.5), abs(y - 7.5))
            t = 1.0 if c > 7 else 4.4 if c > 6 else 3.2 if c > 5 else 1.5 if c > 4 else 3.3
            g.set(x, y, t + r.choice((-0.3, 0, 0, 0.3)))
    return g.image()


def grave(pal, graine, dessin, creux=0.7, brillant=None):
    """Bloc poli avec un dessin creuse au milieu : # = trait, + = trait clair. Ombre en haut, lumiere en bas du trait."""
    im = poli(pal, graine)
    px = im.load()
    h, w = len(dessin), max(len(l) for l in dessin)
    x0, y0 = (16 - w) // 2, (16 - h) // 2
    trait = {(x0 + x, y0 + y): c for y, l in enumerate(dessin) for x, c in enumerate(l) if c in '#+'}
    for (x, y), c in trait.items():
        q, t = (brillant or pal), (4 if c == '+' else 2 if brillant else creux)
        px[x, y] = PAL[q][int(round(t))] + (255,)
        if (x, y + 1) not in trait and y < 14:
            px[x, y + 1] = PAL[pal][5] + (255,)
    return im


def planches(pal, graine, noeuds=2):
    """Quatre planches horizontales, bouts decales, veines longues."""
    g, r = Grille(pal), random.Random(graine)
    for j in range(4):
        ton, bout = r.uniform(-0.45, 0.45), (3, 11, 6, 14)[j]
        for y in range(4):
            v = r.uniform(-0.3, 0.3)
            x = 0
            while x < 16:
                n = r.randint(3, 7)
                d = r.choice((-0.8, 0, 0, 0.5))
                for k in range(n):
                    if x + k < 16:
                        t = 3.3 + ton + v + d
                        if y == 0:
                            t += 0.6
                        if y == 3:
                            t = 0.7 if (x + k) % 5 else 1.3
                        g.set(x + k, j * 4 + y, t)
                x += n
        for y in range(3):
            g.set(bout, j * 4 + y, 1)
            g.add(bout + 1, j * 4 + y, 0.5)
    for _ in range(noeuds):
        x, j = r.randrange(16), r.randrange(4)
        g.set(x, j * 4 + 1, 1)
        g.add(x + 1, j * 4 + 1, -1)
    return g.image()


def ecorce(pal, graine, marques=None, serre=1.0):
    """Ecorce verticale. marques = (palette, teinte, nombre) : petits traits horizontaux, comme sur un bouleau."""
    g, r = Grille(pal), random.Random(graine)
    for x in range(16):
        base = r.uniform(1.6, 4.6)
        y = r.randrange(16)
        reste = 16
        while reste > 0:
            n = min(reste, r.randint(3, 8))
            t = base + r.uniform(-1.1, 1.1) * serre
            for k in range(n):
                g.set(x, y + k, t)
            y += n
            reste -= n
    if marques:
        pal2, t, n = marques
        for _ in range(n):
            x, y, l = r.randrange(16), r.randrange(16), r.randint(2, 5)
            for k in range(l):
                g.set(x + k, y, t, pal2)
            g.add(x + l // 2, y + 1, -1.5)
    return g.image()


def bout_buche(bord, coeur, graine):
    """Bout de buche : ecorce autour, cernes au milieu."""
    g, r = Grille(coeur), random.Random(graine)
    for y in range(16):
        for x in range(16):
            c = max(abs(x - 7.5), abs(y - 7.5))
            d = c * 0.75 + math.hypot(x - 7.5, y - 7.5) * 0.25
            if c > 7:
                g.set(x, y, r.choice((1.4, 2.2, 3)), bord)
            else:
                g.set(x, y, (4.2 if int(d + 0.3) % 2 else 2.4) + r.choice((-0.3, 0, 0.3)) if d > 1.2 else 1.2)
    return g.image()


def feuillage(pal, graine, dessus=None, densite=0.80, fond=0, givre=0.6):
    """Feuilles : petites touffes eclairees, trous transparents. dessus = palette posee sur les touffes (givre)."""
    g, r = Grille(pal, 0), random.Random(graine)
    for y in range(16):
        for x in range(16):
            g.set(x, y, fond, None, 0 if r.random() > densite else 255)
    for _ in range(34):
        x, y, t = r.randrange(16), r.randrange(16), r.uniform(1.5, 4)
        for dx, dy, d in ((0, 0, 0.8), (1, 0, 0), (0, 1, -0.6), (1, 1, -1.4), (-1, 0, 0.2)):
            if r.random() < 0.85:
                g.set(x + dx, y + dy, t + d)
        if dessus and r.random() < givre:
            g.set(x, y, r.choice((4, 5)), dessus)
            g.set(x + 1, y, r.choice((2, 4)), dessus)
    for _ in range(26):
        g.set(r.randrange(16), r.randrange(16), 0, None, 0)
    return g.image()


def cristal(pal, graine, alpha=255, irise=False):
    """Facettes de cristal en biais : aretes claires, faces unies."""
    g, r = Grille(pal), random.Random(graine)
    pts = [(r.uniform(0, 16), r.uniform(0, 16), r.uniform(1.0, 4.2)) for _ in range(9)]
    for y in range(16):
        for x in range(16):
            d = []
            for px, py, h in pts:
                dx, dy = (x - px + 8) % 16 - 8, (y - py + 8) % 16 - 8
                d.append((abs(dx + dy * 0.55) * 1.5 + abs(dy - dx * 0.35) * 0.8, h, dx, dy))
            d.sort()
            t = d[0][1] - 0.13 * (d[0][2] + d[0][3])
            if d[1][0] - d[0][0] < 1.0:
                t = 5 if d[0][2] < 0 else 4.2
            g.set(x, y, t, None, alpha)
    im = g.image()
    if irise:
        px = im.load()
        teintes = [(255, 170, 214), (190, 170, 255), (150, 226, 255), (170, 255, 222), (255, 236, 170)]
        for y in range(16):
            for x in range(16):
                c = teintes[int(((x + y * 2) % 16) / 16 * 5)]
                p = px[x, y]
                px[x, y] = tuple(int(p[k] * 0.55 + c[k] * 0.45) for k in range(3)) + (alpha,)
    return im


def vitre(pal, graine, alpha, reflets=((3, 2, 4), (4, 3, 3), (10, 9, 4)), cadre=4.6):
    """Verre teinte : cadre fin, fond translucide, reflets en biais."""
    g, r, b = Grille(pal), random.Random(graine), bruit(graine, 8)
    for y in range(16):
        for x in range(16):
            g.set(x, y, 3 + b(x, y) * 0.8, None, alpha)
    for k in range(16):
        for x, y in ((k, 0), (0, k), (k, 15), (15, k)):
            g.set(x, y, cadre - (1.6 if 15 in (x, y) else 0), None, min(255, alpha + 80))
    for x, y, n in reflets:
        for k in range(n):
            g.set(x + n - k, y + k, 5, None, min(255, alpha + 60))
    return g.image()


def glace_lac(graine):
    """Glace claire du lac : translucide, bulles et longues fissures blanches."""
    g, r, b = Grille('glace'), random.Random(graine), bruit(graine, 8)
    for y in range(16):
        for x in range(16):
            g.set(x, y, 2.4 + b(x, y) * 1.1, None, 188)
    for x, y, dx, dy, n in ((0, 5, 1, 0.45, 16), (6, 0, 0.35, 1, 16), (9, 9, 1, -0.5, 7)):
        for k in range(n):
            g.set(int(x + dx * k), int(y + dy * k + 0.8 * math.sin(k)), 4.8 if k % 5 else 3.6, None, 225)
    for _ in range(5):
        g.set(r.randrange(16), r.randrange(16), 5, None, 215)
    return g.image()


def carreaux(pal, graine):
    """Petits carreaux 8x8 alternes, bord clair en haut."""
    g, r = Grille(pal), random.Random(graine)
    for y in range(16):
        for x in range(16):
            i, j, lx, ly = x // 8, y // 8, x % 8, y % 8
            t = (3.7 if (i + j) % 2 else 2.4) + r.choice((-0.3, 0, 0, 0.3))
            if lx == 7 or ly == 7:
                t = 0.7
            elif lx == 0 or ly == 0:
                t += 1
            elif lx + ly in (4, 5) and (i + j) % 2:
                t += 0.9
            g.set(x, y, t)
    return g.image()


def lampe(cadre, lueur, graine, barreaux='croix'):
    """Lampe pleine : cadre et coeur lumineux."""
    g, r = Grille(cadre), random.Random(graine)
    for y in range(16):
        for x in range(16):
            c = max(abs(x - 7.5), abs(y - 7.5))
            if c > 7:
                t = 4.2 if x == 0 or y == 0 else 1
                g.set(x, y, t)
            elif c > 6:
                g.set(x, y, 1.2 if x == 1 or y == 1 else 3)
            else:
                g.set(x, y, 5.3 - math.hypot(x - 7.5, y - 7.5) * 0.52 + r.choice((-0.3, 0, 0.3)), lueur)
    for k in range(2, 14):
        if barreaux == 'croix':
            g.set(k, 7 + (k % 2 == 9), 1.5)
            g.set(k, 8, 2.8)
            g.set(7, k, 2.8)
            g.set(8, k, 1.5)
        elif barreaux == 'grille':
            for m in (5, 10):
                g.set(m, k, 2.4)
                if k % 2:
                    g.set(k, m, 1.6)
        elif barreaux == 'losange':
            d = abs(k - 7.5)
            g.set(k, int(2 + d), 2.5)
            g.set(k, int(13 - d), 1.6)
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        g.set(x, y, 5)
    return g.image()


# ----------------------------------------------------------------------------- dessins uniques
RAT = [  # une tete de rat de face
    '.##....##.',
    '#++#..#++#',
    '#++####++#',
    '.##....##.',
    '..#.##.#..',
    '..#....#..',
    '...#..#...',
    '#...##...#',
    '.##.##.##.',
]
SOLEIL = [  # une tete de fennec dans un soleil
    '....#....#..',
    '.#..##..##..'[:12],
    '....#+##+#..',
    '....#+##+#..',
    '#...######..'[:12],
    '...#.#..#.#.',
    '...#......#.',
    '....#.##.#..',
    '.#...####..#',
    '......##....',
]
FLOCON = [
    '.....#.....',
    '..#..#..#..',
    '.##..#..##.',
    '...#.#.#...',
    '....###....',
    '###########',
    '....###....',
    '...#.#.#...',
    '.##..#..##.',
    '..#..#..#..',
    '.....#.....',
]


def ferraille():
    """Tas de ferraille : plaques tordues, boulons, tuyaux, de plusieurs metaux."""
    r = random.Random(41)
    g = Grille('metal', 0.4)
    for _ in range(17):
        pal, x, y = r.choice(('metal', 'metal', 'rouillure', 'rouillure', 'granit')), r.randrange(16), r.randrange(16)
        w, h = r.choice(((6, 3), (4, 4), (7, 2), (3, 5), (5, 3)))
        t = r.uniform(2.2, 3.8)
        for j in range(h):
            for i in range(w):
                g.set(x + i, y + j, t + (1 if j == 0 else 0) - (1.6 if j == h - 1 or i == w - 1 else 0), pal)
        if w > 3 and h > 2:
            g.set(x + 1, y + 1, 0.5, pal)
    return g.image()


def engrenages():
    """Une grande roue dentee rouillee devant de plus petites."""
    r = random.Random(5)
    g = Grille('metal', 0.6)
    for cx, cy, R, dents, pal in ((14.5, 14.5, 5.2, 8, 'metal'), (0, 1, 4, 7, 'metal'), (7, 7.5, 6.3, 10, 'rouillure')):
        for y in range(16):
            for x in range(16):
                dx, dy = (x - cx + 8) % 16 - 8, (y - cy + 8) % 16 - 8
                d, a = math.hypot(dx, dy), math.atan2(dy, dx)
                bord = R - (1.3 if math.sin(a * dents) < 0 else 0)
                if d <= bord:
                    t = 3.2 - (dx + dy) * 0.17 + r.choice((-0.4, 0, 0.3))
                    if d < 1.4:
                        t = 0
                    elif d < 2.4:
                        t = 4.6
                    elif R > 6 and 2.6 < d < 4.1 and abs(math.sin(2 * a)) > 0.55:
                        t = 0.4
                    elif d > bord - 1:
                        t += 0.9 if dx + dy < 0 else -1.3
                    g.set(x, y, t, pal)
    return g.image()


def mosaique(fond, etoile, coeur, graine):
    """Zellige : une etoile a huit branches sur petits carreaux, joints clairs."""
    g, r = Grille(fond), random.Random(graine)
    for y in range(16):
        for x in range(16):
            dx, dy = abs(x - 7.5), abs(y - 7.5)
            carre, los = max(dx, dy), (dx + dy) * 0.62
            j = r.choice((-0.4, 0, 0, 0.4))
            if min(carre, los) < 1.6:
                g.set(x, y, 4 + j, 'or')
            elif min(carre, los) < 2.6:
                g.set(x, y, 5, 'creme')
            elif min(carre, los) < 4.6:
                g.set(x, y, 3 + j - (0.8 if x > y else 0), etoile)
            elif min(carre, los) < 5.4:
                g.set(x, y, 5, 'creme')
            elif carre > 7:
                g.set(x, y, 3.5 + j, 'creme')
            else:
                g.set(x, y, 2.6 + j + (0.9 if (x + y) % 3 == 0 else 0), coeur)
    return g.image()


def moucharabieh():
    """Bois ajoure des fenetres du desert : etoiles et croix, trous transparents."""
    g = Grille('ambre', 2)
    for y in range(16):
        for x in range(16):
            lx, ly = x % 8, y % 8
            d1, d2 = abs((lx + ly) % 8 - 0), abs((lx - ly) % 8 - 0)
            plein = d1 in (0, 7) or d2 in (0, 7) or (abs(lx - 3.5) < 1 and abs(ly - 3.5) < 1)
            if plein:
                g.set(x, y, 3.4 + (0.9 if d1 == 0 or d2 == 0 else -0.9))
            else:
                g.set(x, y, 0, None, 0)
    for k in range(16):
        g.set(k, 0, 4.6)
        g.set(0, k, 4.2)
        g.set(k, 15, 1)
        g.set(15, k, 1.4)
    return g.image()


def torchis():
    """Enduit de terre et de paille."""
    g, r, b = Grille('torchis'), random.Random(9), bruit(9, 8)
    for y in range(16):
        for x in range(16):
            g.set(x, y, 3 + b(x, y) * 0.8 + r.choice((-0.4, 0, 0, 0.3)))
    for _ in range(10):
        x, y, d = r.randrange(16), r.randrange(16), r.choice((1, -1, 0))
        for k in range(r.randint(2, 4)):
            g.set(x + k, y + (k // 2) * d, 1.2 if r.random() < 0.5 else 5)
    return g.image()


def neige_scintillante():
    """Neige du dessus : blanche, ombres bleutees, etincelles glacees."""
    g, r, b = Grille('neige'), random.Random(3), bruit(17, 4)
    for y in range(16):
        for x in range(16):
            g.set(x, y, 4.0 + b(x, y) * 1.1 + r.choice((-0.4, 0, 0, 0.4)))
    for x, y in ((3, 4), (11, 2), (7, 10), (14, 12), (1, 13)):
        g.set(x, y, 5, 'cristal')
        g.set(x + 1, y, 4, 'cristal')
        g.set(x, y + 1, 3, 'cristal')
    return g.image()


def neige_tassee():
    """Neige profonde : couches bleutees tassees par le temps."""
    g, r, b = Grille('neige'), random.Random(8), bruit(23, 8)
    for y in range(16):
        for x in range(16):
            v = math.sin(2 * math.pi * (y * 2 + 1.6 * math.sin(2 * math.pi * x / 16)) / 16)
            g.set(x, y, 2.9 + b(x, y) * 0.8 + (1.2 if v > 0.7 else -1.5 if v < -0.85 else 0) + r.choice((-0.4, 0, 0.4)))
    return g.image()


def basalte_braise():
    """Basalte noir fendu, braise au fond des fentes."""
    g, r = Grille('basalte'), random.Random(77)
    pts = [(r.uniform(0, 16), r.uniform(0, 16)) for _ in range(7)]
    for y in range(16):
        for x in range(16):
            d = sorted((math.hypot((x - a + 8) % 16 - 8, (y - b + 8) % 16 - 8), (x - a + 8) % 16 - 8 + (y - b + 8) % 16 - 8) for a, b in pts)
            e = d[1][0] - d[0][0]
            if e < 0.7:
                g.set(x, y, 2.4 + r.choice((-1, 0, 1)), 'braise')
            elif e < 1.5:
                g.set(x, y, 0.8 + r.choice((0, 0.8)), 'braise' if r.random() < 0.45 else None)
            else:
                g.set(x, y, 3 - d[0][1] * 0.2 + r.choice((-0.5, 0, 0.4)))
    return g.image()


def laque():
    """Bois laque rouge du temple : longues planches luisantes, clous dores."""
    im = planches('laque', 61, 0)
    for j in range(4):
        x = (1, 9, 4, 12)[j]
        im.putpixel((x, j * 4 + 1), PAL['or'][4] + (255,))
    return im


def pave_petales():
    """Pave clair du sanctuaire, petales roses tombes dans les joints."""
    im = briques('petales', 71, 8, 8)
    r = random.Random(12)
    rose = [(240, 138, 176), (250, 178, 204), (214, 96, 146)]
    for _ in range(11):
        x, y = r.randrange(16), r.randrange(16)
        im.putpixel((x, y), rose[1] + (255,))
        im.putpixel(((x + 1) % 16, y), rose[0] + (255,))
        if r.random() < 0.6:
            im.putpixel(((x + 1) % 16, (y + 1) % 16), rose[2] + (255,))
    return im


def hieroglyphes():
    """Gres blanc grave : oeil, eau, oiseau et soleil, sur deux rangs."""
    im = briques('blanc', 90, 8, 16, usure=0.03)
    px = im.load()
    for x0, y0, l in ((1, 1, ['.###..', '#.#.#.', '.###..', '..#.#.', '..##..']), (9, 1, ['..##.', '.####', '.#...', '###..', '#.#..']),
                      (1, 9, ['#..#..', '.##.##', '......', '#..#..', '.##.##']), (9, 9, ['.###.', '#.#.#', '.###.', '..#..', '.###.'])):
        for y, t in enumerate(l):
            for x, c in enumerate(t):
                if c == '#':
                    px[x0 + x, y0 + y] = (150, 108, 60, 255)
                    if y0 + y + 1 < 15 and (y + 1 >= len(l) or l[y + 1][x] != '#'):
                        px[x0 + x, y0 + y + 1] = PAL['blanc'][5] + (255,)
    return im


def marais():
    im = briques('marais', 33, 8, 8, usure=0.3)
    r, px = random.Random(6), im.load()
    b = bruit(6, 4)
    for y in range(16):
        for x in range(16):
            if b(x, y) > 0.28:
                px[x, y] = PAL['mousse'][min(5, max(0, int(1.6 + b(x, y) * 3 + r.random() * 1.6)))] + (255,)
    return im


# --- plantes : fond transparent
def plante(tiges, pal, graine, tetes=None):
    """tiges = (x du pied, hauteur, penche) ; tetes = fonction qui dessine le bout de chaque tige."""
    g, r = Grille(pal), random.Random(graine)
    g.rect(0, 0, 15, 15, 0, None, 0)
    for x, h, p in tiges:
        for k in range(h):
            xx = x + p * (k / float(h)) ** 1.7 * 4
            xi = int(round(xx))
            if 0 <= xi < 16:
                g.set(xi, 15 - k, 0.8 + 3.6 * k / h + r.choice((-0.4, 0, 0.4)))
        if tetes and 0 <= int(round(x + p * 4)) < 16:
            tetes(g, int(round(x + p * 4)), 15 - h, r)
    return g.image()


def epi(pal):
    def f(g, x, y, r):
        for k in range(4):
            if 0 <= y - k + 1 < 16:
                g.set(x, y - k + 1, 3 + k * 0.6, pal)
                if k in (0, 2) and x + 1 < 16:
                    g.set(x + 1, y - k + 1, 2.4, pal)
                if k == 1 and x > 0:
                    g.set(x - 1, y - k + 1, 3.6, pal)
    return f


def fleur(pal, coeur='or'):
    def f(g, x, y, r):
        for dx, dy, t in ((-1, 0, 3.4), (1, 0, 2.6), (0, -1, 4.6), (0, 1, 1.8), (-1, -1, 4), (1, -1, 3.4), (-2, 0, 2.4), (2, 0, 1.8), (0, -2, 4)):
            if 0 <= x + dx < 16 and 0 <= y + dy < 16:
                g.set(x + dx, y + dy, t, pal)
        g.set(x, y, 4, coeur)
    return f


def ronce():
    """Buisson mort des Terres de Secheresse : branches noires en zigzag, epines claires, baies rouille."""
    g, r = Grille('mesa'), random.Random(4)
    g.rect(0, 0, 15, 15, 0, None, 0)
    branches = ((7, 15, 7, 9), (8, 15, 8, 6), (7, 11, 3, 7), (3, 7, 2, 3), (3, 7, 5, 4), (8, 9, 12, 5), (12, 5, 11, 1), (12, 5, 14, 3), (8, 12, 13, 10),
                (13, 10, 14, 8), (7, 13, 2, 12), (2, 12, 1, 10), (8, 6, 7, 2))
    for x0, y0, x1, y1 in branches:
        n = max(abs(x1 - x0), abs(y1 - y0))
        for k in range(n + 1):
            x, y = int(round(x0 + (x1 - x0) * k / n)), int(round(y0 + (y1 - y0) * k / n))
            g.set(x, y, 0.8 + 3.2 * (15 - y) / 15)
    for x, y in ((4, 9), (10, 6), (6, 5), (11, 12), (4, 13), (9, 8), (13, 4), (1, 5)):
        g.set(x, y, 4.5, 'ocre')
    for x, y in ((2, 3), (14, 3), (14, 8), (1, 10), (7, 2)):
        g.set(x, y, r.choice((2, 3)), 'braise')
    return g.image()


def eclat_givre():
    """Bouquet de cristaux de givre."""
    g = Grille('cristal')
    g.rect(0, 0, 15, 15, 0, None, 0)
    for x, h, l, p in ((3, 7, 2, -0.22), (12, 8, 2, 0.24), (10, 5, 2, 0.1), (5, 10, 3, -0.08), (8, 14, 3, 0.05)):
        for k in range(h):
            w = l if k < h - 3 else max(1, l - (k - h + 3))
            for i in range(w):
                xi = int(round(x + p * k)) + i - l // 2
                if 0 <= xi < 16:
                    t = (5 if i == 0 else 3.4 if i == 1 else 1.4) - (0.9 if k < 2 else 0)
                    g.set(xi, 15 - k, 5 if k == h - 1 else t)
    return g.image()


HERBE = ((2, 6, -0.4), (4, 9, -0.2), (5, 5, 0.3), (7, 11, 0.1), (8, 7, -0.5), (10, 10, 0.35), (11, 6, -0.1), (13, 8, 0.3), (14, 4, 0.2))

DESSINS = {
    # --- Terres de Secheresse
    'sable_rouille': lambda: sable('sable_rouille', 11, 0.7),
    'gres_rouille': lambda: strates('rouille', 21), 'gres_rouille_dessus': lambda: sable('rouille', 22),
    'gres_rouille_poli': lambda: poli('rouille', 23), 'briques_rouille': lambda: briques('rouille', 24),
    'gres_rouille_grave': lambda: grave('rouille', 25, RAT),
    'colonne_rouille': lambda: colonne('rouille', 26), 'colonne_rouille_dessus': lambda: bout_colonne('rouille', 27),
    'roche_mesa': lambda: roche('mesa', 31), 'argile_ocre': lambda: strates('ocre', 32, (6, 5, 5), 0.8),
    'argile_creme': lambda: strates('creme', 33, (5, 6, 5), 0.8),
    'ferraille': ferraille, 'engrenages_rouilles': engrenages, 'lampe_ferraille': lambda: lampe('rouillure', 'braise', 42, 'grille'),
    'buche_baobab_mort': lambda: ecorce('baobab', 43, serre=1.0), 'buche_baobab_mort_dessus': lambda: bout_buche('baobab', 'creme', 44),
    'planches_baobab_mort': lambda: planches('baobab', 45),
    'herbe_rouille': lambda: plante(HERBE, 'rouillure', 46, None), 'ronce_rouille': ronce,
    # --- Dunes Sans Fin
    'sable_dunes': lambda: sable('sable_dunes', 51, 0.9),
    'gres_dunes': lambda: strates('dunes', 52, (4, 3, 4, 2, 3)), 'gres_dunes_dessus': lambda: sable('dunes', 53),
    'gres_dunes_poli': lambda: poli('dunes', 54), 'briques_dunes': lambda: briques('dunes', 55),
    'gres_dunes_soleil': lambda: grave('dunes', 56, SOLEIL),
    'colonne_dunes': lambda: colonne('dunes', 57), 'colonne_dunes_dessus': lambda: bout_colonne('dunes', 58),
    'roche_ambree': lambda: roche('ambre', 59), 'torchis_dunes': torchis,
    'mosaique_oasis': lambda: mosaique('oasis', 'oasis', 'oasis', 60), 'mosaique_crepuscule': lambda: mosaique('crepuscule', 'crepuscule', 'laque', 62),
    'moucharabieh': moucharabieh, 'verre_dunes': lambda: vitre('dunes', 63, 120), 'lampe_dunes': lambda: lampe('or', 'or', 64, 'losange'),
    'herbe_dunes': lambda: plante(HERBE[1::2] + ((1, 7, -0.2),), 'dunes', 65, epi('creme')),
    'fleur_dunes': lambda: plante(((5, 7, -0.35), (8, 11, 0.05), (11, 6, 0.3)), 'mousse', 66, fleur('crepuscule')),
    # --- Neiges
    'neige_scintillante': neige_scintillante, 'neige_tassee': neige_tassee,
    'granit_givre': lambda: roche('granit', 71), 'granit_givre_poli': lambda: poli('granit', 72), 'briques_givre': lambda: briques('granit', 73),
    'briques_givre_enneigees': lambda: briques('granit', 73, chapeau='neige'), 'granit_givre_grave': lambda: grave('granit', 74, FLOCON, brillant='cristal'),
    'colonne_givre': lambda: colonne('granit', 75), 'colonne_givre_dessus': lambda: bout_colonne('granit', 76),
    'cristal_des_neiges': lambda: cristal('cristal', 77), 'glace_cristal': lambda: glace_lac(78),
    'glace_prismatique': lambda: cristal('glace', 79, 205, True), 'carreaux_glace': lambda: carreaux('glace', 80),
    'planches_sapin_neige': lambda: planches('sapin', 81), 'feuilles_sapin_neige': lambda: feuillage('marais', 82, 'neige'),
    'buche_bouleau_hiver': lambda: ecorce('neige', 83, ('basalte', 2, 9), 0.6), 'buche_bouleau_hiver_dessus': lambda: bout_buche('neige', 'bouleau', 84),
    'planches_bouleau_hiver': lambda: planches('bouleau', 85), 'feuilles_bouleau_hiver': lambda: feuillage('or', 86, 'neige', 0.86, 1.4, 0.2),
    'lampe_givre': lambda: lampe('granit', 'cristal', 87, 'losange'),
    'herbe_gelee': lambda: plante(HERBE, 'glace', 88), 'eclat_givre': eclat_givre,
    # --- les autres biomes
    'basalte_braise': basalte_braise, 'briques_basalte': lambda: briques('basalte', 91), 'briques_gres_blanc': lambda: briques('blanc', 92),
    'gres_blanc_hieroglyphes': hieroglyphes, 'laque_rouge': laque, 'briques_nacre': lambda: briques('nacre', 93),
    'pave_petales': pave_petales, 'briques_marais': marais,
}

if __name__ == '__main__':
    import sys
    from PIL import ImageDraw
    n, C, S = len(DESSINS), 9, 128
    W = Image.new('RGB', (C * (S + 8), -(-n // C) * (S + 20)), (60, 62, 70))
    d = ImageDraw.Draw(W)
    for i, (nom, f) in enumerate(DESSINS.items()):
        t = f()
        m = Image.new('RGBA', (32, 32))
        if t.getpixel((0, 0))[3] == 0 and nom[:5] in ('herbe', 'fleur', 'ronce', 'eclat'):
            m = t
        else:
            for a in (0, 16):
                for b in (0, 16):
                    m.paste(t, (a, b))
        m = m.resize((S, S), Image.NEAREST)
        W.paste(m, (i % C * (S + 8), i // C * (S + 20)), m)
        d.text((i % C * (S + 8), i // C * (S + 20) + S + 3), nom[:21], fill=(255, 255, 255))
    W.save(sys.argv[1])
