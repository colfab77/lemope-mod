"""Le cuivre et le bronze : textures, modeles, etats de blocs, recettes et noms.

    python3 outils/cuivre/fabriquer.py        (depuis la racine du depot)

Fabrique :
- les nouvelles textures du minerai, du lingot et du bloc de cuivre, et du cuivre martele des alambics et chaudrons ;
- le cuivre taille qui verdit avec le temps (4 etapes) ;
- le bronze (cuivre + etain) : lingot, bloc, outils, armure ;
- la lanterne, la cloche, le paratonnerre et la gouttiere en cuivre (plaque de cuisson retiree le 19 dec.) ;
- le nouveau modele de l'Alambic (le premier, celui des sakes, soupes et potions).
Le code Java est dans src/main/java/net/mcreator/lemopemod/cuivre/.
"""
import json
import os
import random

from PIL import Image

RES = 'src/main/resources'
A = RES + '/assets/lemopemodv2'
D = RES + '/data/lemopemodv2'
T = A + '/textures'
M = 'lemopemodv2'

# --------------------------------------------------------------------------- couleurs (du plus sombre au plus clair)
CU = [(74, 32, 22), (124, 58, 34), (170, 88, 50), (204, 120, 72), (232, 160, 106), (252, 206, 158)]
STADES = [
    CU,
    [(70, 42, 32), (110, 66, 46), (146, 92, 64), (170, 116, 84), (192, 144, 108), (214, 176, 140)],
    [(46, 70, 60), (70, 104, 86), (96, 134, 108), (120, 156, 124), (148, 180, 146), (180, 204, 172)],
    [(30, 84, 78), (50, 118, 106), (72, 150, 132), (96, 176, 154), (128, 202, 178), (168, 226, 204)],
]
VERT = STADES[3]
BRONZE = [(62, 40, 16), (104, 72, 28), (148, 106, 44), (184, 140, 64), (214, 176, 92), (242, 212, 140)]
BRIQUE = [(58, 26, 20), (98, 44, 32), (132, 62, 44), (158, 80, 58), (178, 100, 74)]
MORTIER = (150, 140, 124)
BOIS = [(52, 34, 18), (82, 54, 30), (112, 76, 42), (138, 98, 58), (164, 122, 76)]
FER = [(42, 42, 46), (70, 70, 76), (98, 98, 104), (130, 130, 136)]


def nouv(c=(0, 0, 0, 0), w=16, h=16):
    return Image.new('RGBA', (w, h), c if len(c) == 4 else c + (255,))


def px(im, x, y, c):
    if 0 <= x < im.width and 0 <= y < im.height:
        im.putpixel((x, y), c if len(c) == 4 else tuple(c) + (255,))


def sauver(im, chemin):
    chemin = T + '/' + chemin + '.png'
    os.makedirs(os.path.dirname(chemin), exist_ok=True)
    im.save(chemin)


def ecrire(chemin, d):
    os.makedirs(os.path.dirname(chemin), exist_ok=True)
    with open(chemin, 'w', encoding='utf-8') as f:
        json.dump(d, f, indent=2, ensure_ascii=False)


def contour(im, c):
    out = im.copy()
    for y in range(im.height):
        for x in range(im.width):
            if im.getpixel((x, y))[3]:
                continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                u, v = x + dx, y + dy
                if 0 <= u < im.width and 0 <= v < im.height and im.getpixel((u, v))[3]:
                    px(out, x, y, c)
                    break
    return out


# --------------------------------------------------------------------------- textures de base du cuivre

def minerai():
    """Pierre grise avec des pepites de cuivre brillantes et quelques taches vertes."""
    rnd = random.Random(11)
    pierre = [(104, 104, 104), (116, 116, 116), (127, 127, 127), (138, 138, 138), (150, 150, 150)]
    im = nouv()
    for y in range(16):
        for x in range(16):
            px(im, x, y, pierre[min(4, int((rnd.random() + rnd.random()) * 2.5))])
    pepites = [(2, 2), (9, 1), (5, 6), (12, 6), (2, 10), (8, 11), (13, 12)]
    formes = [[(0, 0), (1, 0), (0, 1), (1, 1), (2, 1)], [(0, 0), (1, 0), (1, 1), (2, 1)], [(1, 0), (0, 1), (1, 1), (2, 1), (1, 2)]]
    for i, (cx, cy) in enumerate(pepites):
        for k, (dx, dy) in enumerate(formes[i % 3]):
            c = CU[5] if k == 0 else CU[4] if dy == 0 else CU[3] if k % 2 else CU[2]
            px(im, cx + dx, cy + dy, c)
        px(im, cx + 1, cy + 2 if i % 3 != 2 else cy + 3, CU[1])
    for x, y in [(6, 3), (14, 9), (4, 13), (10, 8)]:
        px(im, x, y, VERT[3])
    return im


LINGOT = [
    '................',
    '................',
    '................',
    '................',
    '.....55555544...',
    '....5444444443..',
    '...54444444443..',
    '..3333333333332.',
    '..43333333333221',
    '..33333333332221',
    '..22222222222211',
    '..11111111111110',
    '................',
]


def lingot(pal, patine=False):
    im = nouv()
    for y, l in enumerate(LINGOT):
        for x, ch in enumerate(l):
            if ch != '.':
                px(im, x, y, pal[int(ch)])
    # reflet
    for x, y in [(6, 5), (7, 5), (5, 6)]:
        px(im, x, y, pal[5])
    if patine:
        for x, y in [(11, 9), (12, 10), (4, 10)]:
            px(im, x, y, VERT[3])
    return contour(im, tuple(int(c * 0.45) for c in pal[0]) + (255,))


PEPITE = [(6, 6, 3), (7, 6, 4), (8, 6, 4), (5, 7, 3), (6, 7, 5), (7, 7, 4), (8, 7, 3), (9, 7, 2), (5, 8, 3), (6, 8, 4), (7, 8, 3), (8, 8, 2),
          (9, 8, 1), (10, 8, 1), (6, 9, 2), (7, 9, 2), (8, 9, 1), (9, 9, 1)]


def pepite(pal):
    im = nouv()
    for x, y, c in PEPITE:
        px(im, x, y, pal[c])
    return contour(im, tuple(int(c * 0.45) for c in pal[0]) + (255,))


def plaque(pal, rivets=True, seed=3):
    """Bloc de metal : grande plaque biseautee, quatre rivets, legere texture martelee."""
    rnd = random.Random(seed)
    im = nouv()
    for y in range(16):
        for x in range(16):
            k = 3 if rnd.random() < 0.75 else (2 if rnd.random() < 0.5 else 4)
            if x == 0 or y == 0:
                k = 4
            if x == 15 or y == 15:
                k = 1
            if (x == 1 or y == 1) and 0 < x < 15 and 0 < y < 15:
                k = 5 if x == 1 and y == 1 else 4
            if (x == 14 or y == 14) and 0 < x < 15 and 0 < y < 15:
                k = 2
            px(im, x, y, pal[k])
    for y in range(4, 12):
        px(im, 2 + (y % 3 == 0), y, pal[4])
    if rivets:
        for x, y in [(3, 3), (12, 3), (3, 12), (12, 12)]:
            px(im, x, y, pal[5])
            px(im, x + 1, y + 1, pal[1])
            px(im, x + 1, y, pal[2])
            px(im, x, y + 1, pal[2])
    return im


def martele(pal, seed=5, rivets=True, joint=True):
    """Cuivre martele (corps des alambics et chaudrons) : petites cupules et une rangee de rivets."""
    rnd = random.Random(seed)
    im = nouv()
    for y in range(16):
        for x in range(16):
            px(im, x, y, pal[3])
    for _ in range(22):
        cx, cy = rnd.randint(0, 15), rnd.randint(0, 15)
        px(im, cx, cy, pal[4])
        px(im, cx + 1, cy, pal[4] if rnd.random() < 0.5 else pal[3])
        px(im, cx, cy + 1, pal[2])
        px(im, cx + 1, cy + 1, pal[2])
    for x in range(16):
        px(im, x, 0, pal[4])
        px(im, x, 15, pal[1])
        if joint:
            px(im, x, 7, pal[2])
            px(im, x, 8, pal[4])
    if rivets and joint:
        for x in range(1, 16, 4):
            px(im, x, 7, pal[5])
            px(im, x + 1, 7, pal[1])
    for x, y in [(5, 3), (6, 3), (11, 12)]:
        px(im, x, y, pal[5])
    return im


def taille(pal, seed):
    """Cuivre taille : quatre dalles biseautees (comme des tuiles de metal)."""
    rnd = random.Random(seed)
    im = nouv()
    for y in range(16):
        for x in range(16):
            u, v = x % 8, y % 8
            k = 3 if rnd.random() < 0.8 else 2
            if u == 0 or v == 0:
                k = 4
            if u == 7 or v == 7:
                k = 1
            if u == 1 and v == 1:
                k = 5
            px(im, x, y, pal[k])
    return im


def taille_stade(n):
    pal = STADES[n]
    im = taille(pal, 20 + n)
    rnd = random.Random(40 + n)
    if n in (1, 2):
        # taches de l'etape suivante
        autre = STADES[n + 1]
        for _ in range(10 if n == 1 else 18):
            x, y = rnd.randint(0, 15), rnd.randint(0, 15)
            px(im, x, y, autre[2 + rnd.randint(0, 2)])
    if n == 3:
        for _ in range(6):
            x, y = rnd.randint(0, 15), rnd.randint(0, 15)
            px(im, x, y, STADES[2][3])
    return im


# --------------------------------------------------------------------------- bronze : outils et armure

def recolorer(src, pal, test):
    """Garde la forme d'une texture et repeint en bronze les pixels choisis (test), selon leur clarte."""
    im = Image.open(src).convert('RGBA')
    out = im.copy()
    vals = []
    for y in range(im.height):
        for x in range(im.width):
            p = im.getpixel((x, y))
            if p[3] and test(p):
                vals.append(sum(p[:3]))
    lo, hi = min(vals), max(vals)
    for y in range(im.height):
        for x in range(im.width):
            p = im.getpixel((x, y))
            if p[3] and test(p):
                k = int(round((sum(p[:3]) - lo) / max(1, hi - lo) * 5))
                out.putpixel((x, y), tuple(pal[max(0, min(5, k))]) + (p[3],))
    return out


def cyan(p):
    return p[2] > p[0] + 30


def epee():
    im = nouv()
    for t in range(10):
        cx, cy = 5 + t, 10 - t
        px(im, cx, cy, BRONZE[5] if t > 1 else BRONZE[4])
        px(im, cx + 1, cy, BRONZE[3])
        px(im, cx, cy + 1, BRONZE[2])
    px(im, 15, 0, BRONZE[4])
    for x, y in [(2, 9), (3, 10), (4, 11), (5, 12), (6, 13)]:
        px(im, x, y, BRONZE[1])
    px(im, 3, 9, BRONZE[3])
    px(im, 6, 12, BRONZE[2])
    for x, y in [(3, 12), (2, 13)]:
        px(im, x, y, BOIS[2])
        px(im, x + 1, y, BOIS[1])
    px(im, 1, 14, BRONZE[3])
    px(im, 2, 14, BRONZE[1])
    return contour(im, (34, 22, 10, 255))


def icone_armure(lignes):
    im = nouv()
    cles = {'5': 5, '4': 4, '3': 3, '2': 2, '1': 1, '0': 0}
    for y, l in enumerate(lignes):
        for x, ch in enumerate(l):
            if ch in cles:
                px(im, x, y, BRONZE[cles[ch]])
    return contour(im, (34, 22, 10, 255))


CASQUE = ['................', '................', '................', '....44444444....', '...4555555543...', '..455333333342..',
          '..453222222232..', '..432......232..', '..432......232..', '..32........21..', '..21........11..']
PLASTRON = ['................', '..444......444..', '.45543....34543.', '.4533444444332..', '.4533555555332..', '..2333344333322.',
            '...233344333.2..', '...2333443332...', '...2333443332...', '...2333333332...', '...2333333332...', '...2223333222...',
            '....22222222....']
JAMBIERES = ['................', '...4444444444...', '...4555555553...', '...4333333332...', '...4333223332...',
             '...4332..2332...', '...4332..2332...', '...4332..2332...', '...4332..2332...', '...4332..2332...', '...3221..2221...',
             '...2221..2221...']
BOTTES = ['................', '................', '................', '................', '................', '................',
          '...453....453...', '...432....432...', '...432....432...', '..4432...4432...', '.45332..45332...', '.43322..43322...',
          '.22221..22221...']


def couche_armure(src):
    """Repeint une couche d'armure (64x32) en bronze, avec un liseré de cuivre sur les bords."""
    return recolorer(src, BRONZE, lambda p: True)


# --------------------------------------------------------------------------- objets en cuivre

def veilleuse():
    """La lanterne, avec une petite flamme verte (le cuivre brule vert) dans une vitre sombre."""
    im = lanterne()
    for y in range(2, 9):
        for x in range(1, 5):
            px(im, x, y, (24, 52, 46) if y < 7 else (18, 40, 38))
    for x, y, c in [(2, 3, (62, 150, 104)), (2, 4, (92, 206, 136)), (3, 4, (52, 132, 96)), (1, 5, (52, 132, 96)), (2, 5, (150, 240, 176)),
                    (3, 5, (92, 206, 136)), (1, 6, (62, 150, 104)), (2, 6, (214, 255, 214)), (3, 6, (150, 240, 176)), (4, 6, (52, 132, 96)),
                    (2, 7, (92, 206, 136)), (3, 7, (62, 150, 104))]:
        px(im, x, y, c)
    return im


def lanterne():
    """Cote de la lanterne : cadre de cuivre, vitre ambree qui brille (rangee du haut : chapeau)."""
    im = nouv()
    for y in range(16):
        for x in range(16):
            px(im, x, y, CU[3])
    # vitre (zone 1..5 x 2..9) pour une face de 6 px de large
    for y in range(2, 9):
        for x in range(1, 5):
            px(im, x, y, (255, 214, 120) if (x + y) % 5 else (255, 240, 180))
    for x in range(6):
        px(im, x, 1, CU[4])
        px(im, x, 9, CU[1])
    for y in range(1, 10):
        px(im, 0, y, CU[4])
        px(im, 5, y, CU[2])
    px(im, 2, 4, (255, 252, 230))
    # chapeau (6..14, 0..5)
    for y in range(0, 6):
        for x in range(6, 16):
            px(im, x, y, CU[4] if y == 0 else CU[3] if y < 4 else CU[2])
    px(im, 7, 1, CU[5])
    # anneau (0..4, 10..14)
    for y in range(10, 16):
        for x in range(0, 6):
            px(im, x, y, CU[2] if (x + y) % 2 else CU[3])
    # chainette (6..9, 6..16)
    for y in range(6, 16):
        for x in range(6, 16):
            px(im, x, y, (0, 0, 0, 0))
    for y in range(6, 16):
        if y % 3 != 2:
            px(im, 7, y, CU[2] if y % 3 == 0 else CU[4])
            px(im, 8, y, CU[1] if y % 3 == 0 else CU[3])
    return im


def cloche_bois():
    im = nouv()
    for y in range(16):
        for x in range(16):
            px(im, x, y, BOIS[2 + ((x // 4 + y) % 7 == 0)] if y % 4 else BOIS[1])
    return im


def brique():
    im = nouv()
    rnd = random.Random(7)
    for y in range(16):
        for x in range(16):
            ligne = y // 4
            decal = 4 if ligne % 2 else 0
            joint = y % 4 == 3 or (x + decal) % 8 == 7
            if joint:
                px(im, x, y, MORTIER)
            else:
                k = 2 + (rnd.random() < 0.3) - (rnd.random() < 0.2)
                if y % 4 == 0:
                    k = 3
                px(im, x, y, BRIQUE[k])
    return im


def foyer():
    """Facade du fourneau : briques et une bouche de feu en arche, braises qui rougeoient."""
    im = brique()
    for y in range(5, 16):
        for x in range(3, 13):
            if y == 5 and x in (3, 12) or y == 6 and x in (3, 12):
                continue
            if y == 5 and not 5 <= x <= 10:
                continue
            feu = [(255, 236, 140), (255, 190, 60), (240, 120, 30), (170, 50, 20), (70, 20, 12)]
            d = abs(x - 7.5) + (15 - y) * 0.6
            k = 0 if d < 2.5 else 1 if d < 4 else 2 if d < 5.5 else 3 if d < 7 else 4
            px(im, x, y, feu[k])
    for x in range(2, 14):
        px(im, x, 4 if 5 <= x <= 10 else 5, FER[1])
    for y in range(5, 16):
        px(im, 2, y, FER[1])
        px(im, 13, y, FER[0])
    for x in range(3, 13):
        px(im, x, 13, FER[2] if x % 2 else FER[1])
    return im


def tonneau():
    """Tonneau du refroidisseur : douelles de chene, deux cercles de cuivre."""
    im = nouv()
    for y in range(16):
        for x in range(16):
            k = 2 if x % 4 else 1
            if x % 4 == 1:
                k = 3
            px(im, x, y, BOIS[k])
    for y in (2, 3, 12, 13):
        for x in range(16):
            px(im, x, y, CU[4] if y in (2, 12) else CU[2])
    for x in (5, 11):
        px(im, x, 2, CU[5])
        px(im, x, 12, CU[5])
    return im


def tonneau_dessus():
    im = nouv()
    for y in range(16):
        for x in range(16):
            r = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if r > 7:
                px(im, x, y, CU[3])
            elif r > 6:
                px(im, x, y, BOIS[1])
            else:
                px(im, x, y, BOIS[3] if x % 4 else BOIS[2])
    return im


def tuyau():
    im = nouv()
    for y in range(16):
        for x in range(16):
            k = 4 if x % 4 == 0 else 3 if x % 4 == 1 else 2
            px(im, x, y, CU[k])
    for y in range(0, 16, 5):
        for x in range(16):
            px(im, x, y, CU[5] if x % 4 == 0 else CU[1])
    return im


def verre():
    im = nouv()
    for y in range(16):
        for x in range(16):
            if y < 6:
                px(im, x, y, (190, 230, 240, 120))
            else:
                px(im, x, y, (236, 214, 140, 210) if y > 6 else (255, 240, 190, 230))
    for y in range(16):
        px(im, 0, y, (230, 250, 255, 200))
        px(im, 15, y, (120, 160, 170, 200))
    for y in range(2, 12):
        px(im, 3, y, (255, 255, 255, 230))
    return im


def fabriquer_textures():
    sauver(minerai(), 'blocks/texture_block_de_cuivre')
    sauver(plaque(CU), 'blocks/block_de_cuivre')
    sauver(lingot(CU, patine=True), 'items/cooperingot')
    sauver(martele(CU), 'blocks/cultures/cuivre')
    for n in range(4):
        sauver(taille_stade(n), 'blocks/cuivre/cuivre_taille_%d' % n)
    sauver(lingot(BRONZE), 'items/cuivre/lingot_bronze')
    sauver(pepite(BRONZE), 'items/cuivre/pepite_bronze')
    sauver(plaque(BRONZE, seed=9), 'blocks/cuivre/bloc_bronze')
    for nom, src in [('pioche', 'givrelithe_pickaxe'), ('hache', 'givrelithe_axe'), ('pelle', 'givrelithe_shovel'), ('houe', 'givrelithe_hoe')]:
        sauver(recolorer(T + '/items/%s.png' % src, BRONZE, cyan), 'items/cuivre/%s_bronze' % nom)
    sauver(epee(), 'items/cuivre/epee_bronze')
    sauver(icone_armure(CASQUE), 'items/cuivre/casque_bronze')
    sauver(icone_armure(PLASTRON), 'items/cuivre/plastron_bronze')
    sauver(icone_armure(JAMBIERES), 'items/cuivre/jambieres_bronze')
    sauver(icone_armure(BOTTES), 'items/cuivre/bottes_bronze')
    sauver(couche_armure(T + '/models/armor/diamond__layer_1.png'), 'models/armor/bronze_layer_1')
    sauver(couche_armure(T + '/models/armor/diamond__layer_2.png'), 'models/armor/bronze_layer_2')
    sauver(lanterne(), 'blocks/cuivre/lanterne')
    sauver(veilleuse(), 'blocks/cuivre/veilleuse')
    sauver(cloche_bois(), 'blocks/cuivre/cloche_bois')
    sauver(martele(CU, seed=8, rivets=False), 'blocks/cuivre/cuivre_lisse')
    # l'Alambic
    sauver(martele(CU, seed=12, rivets=False, joint=False), 'blocks/lemope_meubles/alambic_cuivre')
    sauver(tuyau(), 'blocks/lemope_meubles/alambic_tuyau')
    sauver(verre(), 'blocks/lemope_meubles/alambic_verre')
    sauver(tonneau(), 'blocks/lemope_meubles/alambic_bois')
    sauver(tonneau_dessus(), 'blocks/lemope_meubles/alambic_tonneau_dessus')
    sauver(brique(), 'blocks/lemope_meubles/alambic_brique')
    sauver(foyer(), 'blocks/lemope_meubles/alambic_foyer')


# --------------------------------------------------------------------------- modeles

def uv_auto(f, t, face):
    x1, y1, z1 = f
    x2, y2, z2 = t
    if face in ('up', 'down'):
        return [x1, z1, x2, z2]
    if face in ('north', 'south'):
        return [x1, 16 - y2, x2, 16 - y1]
    return [z1, 16 - y2, z2, 16 - y1]


def boite(f, t, tex, faces=None, rot=None, uvs=None, sans=()):
    """Un cube du modele. faces : texture par face ; uvs : uv par face (sinon calcule, ramene dans 0..16)."""
    faces = faces or {}
    uvs = uvs or {}
    e = {'from': list(f), 'to': list(t), 'faces': {}}
    for fa in ('north', 'south', 'east', 'west', 'up', 'down'):
        if fa in sans:
            continue
        uv = uvs.get(fa) or uv_auto(f, t, fa)
        uv = [max(0, min(16, u)) if i % 2 == 0 else max(0, min(16, u % 16.0001 if u > 16 else u)) for i, u in enumerate(uv)]
        if uv[1] > uv[3]:
            uv[1], uv[3] = uv[3], uv[1]
        e['faces'][fa] = {'uv': [round(u, 3) for u in uv], 'texture': '#' + faces.get(fa, tex)}
    if rot:
        e['rotation'] = rot
    return e


def haut(f, t):
    """uv pour les cotes d'un cube qui monte au-dessus de 16 : on prend la bande du bas de la texture."""
    h = t[1] - f[1]
    return {fa: ([f[0], 16 - min(16, h), t[0], 16] if fa in ('north', 'south') else [f[2], 16 - min(16, h), t[2], 16])
            for fa in ('north', 'south', 'east', 'west')}


def modele_alambic():
    tex = {'particle': M + ':blocks/lemope_meubles/alambic_cuivre', 'cuivre': M + ':blocks/lemope_meubles/alambic_cuivre',
           'tuyau': M + ':blocks/lemope_meubles/alambic_tuyau', 'verre': M + ':blocks/lemope_meubles/alambic_verre',
           'bois': M + ':blocks/lemope_meubles/alambic_bois', 'tonneau': M + ':blocks/lemope_meubles/alambic_tonneau_dessus',
           'brique': M + ':blocks/lemope_meubles/alambic_brique', 'foyer': M + ':blocks/lemope_meubles/alambic_foyer'}
    e = []

    def b(f, t, tx, **k):
        if t[1] > 16 or f[1] >= 16:
            k.setdefault('uvs', {}).update({fa: v for fa, v in haut(f, t).items() if fa not in k.get('uvs', {})})
        e.append(boite(f, t, tx, **k))

    # fourneau de briques, bouche de feu devant (nord = face vers le joueur)
    b((1, 0, 2), (11, 8, 13), 'brique', faces={'north': 'foyer'}, uvs={'north': [2, 4, 14, 16]})
    b((0.5, 7, 1.5), (11.5, 8, 13.5), 'brique')
    # grosse chaudiere ronde : un coeur et des renflements en croix pour arrondir
    b((2.5, 8, 3.5), (9.5, 16, 11.5), 'cuivre')
    b((1.5, 9.5, 4.5), (10.5, 14.5, 10.5), 'cuivre')
    b((3.5, 9.5, 2.5), (8.5, 14.5, 12.5), 'cuivre')
    b((3.5, 16, 4.5), (8.5, 17, 10.5), 'cuivre')
    # col et chapiteau en oignon
    b((4.5, 17, 6), (7.5, 18, 9), 'tuyau')
    b((4, 18, 5.5), (8, 22, 9.5), 'cuivre')
    b((3.25, 19, 6.25), (8.75, 21, 8.75), 'cuivre')
    b((4.75, 19, 4.75), (7.25, 21, 10.25), 'cuivre')
    b((4.75, 22, 6.25), (7.25, 24, 8.75), 'cuivre')
    b((5.5, 24, 7), (6.5, 26.5, 8), 'tuyau')
    # col de cygne qui descend vers le tonneau
    b((7.5, 21.5, 6.75), (15, 23, 8.25), 'tuyau', rot={'angle': -45, 'axis': 'z', 'origin': [7.5, 22.25, 7.5]})
    b((12.25, 11, 6.75), (13.75, 18.5, 8.25), 'tuyau')
    # refroidisseur : tonneau de chene cercle de cuivre
    b((11, 0, 4), (16, 11, 12), 'bois', faces={'up': 'tonneau', 'down': 'tonneau'})
    # bec verseur et bouteille de verre devant
    b((12.75, 5.5, 1.75), (13.75, 6.5, 4), 'tuyau')
    b((12, 0, 1), (14.5, 4, 3.5), 'verre', faces={'down': 'tuyau'})
    b((12.75, 4, 1.75), (13.75, 5.5, 2.75), 'verre', faces={'up': 'tuyau'})
    return {'ambientocclusion': False, 'textures': tex, 'elements': e,
            'display': {'gui': {'rotation': [30, 225, 0], 'scale': [0.5, 0.5, 0.5], 'translation': [0, -2.5, 0]},
                        'ground': {'scale': [0.3, 0.3, 0.3]},
                        'fixed': {'scale': [0.5, 0.5, 0.5], 'translation': [0, -2, 0]},
                        'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.3, 0.3, 0.3]},
                        'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.35, 0.35, 0.35]}}}


def cube_tout(tex):
    return {'parent': 'block/cube_all', 'textures': {'all': tex}}


def modele_lanterne(pendue, texture='lanterne'):
    y = 1 if pendue else 0
    t = M + ':blocks/cuivre/' + texture
    e = [
        boite((5, y, 5), (11, y + 8, 11), 'l', uvs={'north': [0, 1, 6, 10], 'south': [0, 1, 6, 10], 'east': [0, 1, 6, 10], 'west': [0, 1, 6, 10],
                                                    'up': [6, 0, 12, 6], 'down': [6, 0, 12, 6]}),
        boite((6, y + 8, 6), (10, y + 10, 10), 'l', uvs={'north': [6, 2, 10, 4], 'south': [6, 2, 10, 4], 'east': [6, 2, 10, 4], 'west': [6, 2, 10, 4],
                                                         'up': [6, 0, 10, 4], 'down': [6, 0, 10, 4]}),
    ]
    if pendue:
        for a in (45, -45):
            e.append({'from': [6.5, 11, 8], 'to': [9.5, 16, 8], 'shade': False, 'rotation': {'angle': a, 'axis': 'y', 'origin': [8, 8, 8]},
                      'faces': {'north': {'uv': [6.5, 6, 9.5, 11], 'texture': '#l'}, 'south': {'uv': [6.5, 6, 9.5, 11], 'texture': '#l'}}})
    else:
        e.append({'from': [6.5, 10, 8], 'to': [9.5, 12, 8], 'faces': {'north': {'uv': [0, 10, 3, 12], 'texture': '#l'},
                                                                         'south': {'uv': [0, 10, 3, 12], 'texture': '#l'}}})
    return {'ambientocclusion': False, 'textures': {'particle': t, 'l': t}, 'elements': e}


def modele_cloche():
    """Retour du 16 dec. : plus simple, a la facon de la cloche du jeu de base (deux poteaux, une poutre, une cloche)."""
    c = M + ':blocks/cuivre/cuivre_lisse'
    bo = 'minecraft:block/stripped_dark_oak_log'
    e = [
        boite((2, 0, 6), (4, 16, 10), 'b'), boite((12, 0, 6), (14, 16, 10), 'b'),
        boite((4, 13, 7), (12, 15, 9), 'b'),
        boite((7.5, 12, 7.5), (8.5, 13, 8.5), 'c'),
        boite((6, 11, 6), (10, 12, 10), 'c'),
        boite((5, 6, 5), (11, 11, 11), 'c'),
        boite((4, 4, 4), (12, 6, 12), 'c'),
    ]
    return {'textures': {'particle': c, 'c': c, 'b': bo}, 'elements': e}


def modele_paratonnerre(actif):
    c = M + ':blocks/cuivre/cuivre_lisse' if not actif else M + ':blocks/cuivre/cuivre_taille_0'
    e = [boite((6, 0, 6), (10, 1, 10), 'c'), boite((7, 1, 7), (9, 13, 9), 'c'), boite((6.5, 13, 6.5), (9.5, 14, 9.5), 'c'),
         boite((7.25, 14, 7.25), (8.75, 16, 8.75), 'c')]
    return {'textures': {'particle': c, 'c': c}, 'elements': e}


def modele_gouttiere():
    """Retour du 16 dec. : une gouttiere fine et discrete, un demi-tuyau le long du haut du bloc, avec un bec au milieu."""
    c = M + ':blocks/cuivre/cuivre_lisse'
    e = [boite((0, 13, 6), (16, 14, 10), 'c'),
         boite((0, 14, 6), (16, 16, 7), 'c'), boite((0, 14, 9), (16, 16, 10), 'c'),
         boite((7.5, 11, 7.5), (8.5, 13, 8.5), 'c')]
    return {'textures': {'particle': c, 'c': c}, 'elements': e}


def gui(scale=0.625, y=0):
    return {'gui': {'rotation': [30, 225, 0], 'scale': [scale] * 3, 'translation': [0, y, 0]}}


def fabriquer_modeles():
    mb, mi, bs = A + '/models/block/', A + '/models/item/', A + '/blockstates/'
    # Alambic
    ecrire(mb + 'alambic.json', modele_alambic())
    ecrire(mi + 'alambic.json', {'parent': M + ':block/alambic'})
    # cuivre taille
    for n, nom in enumerate(NOMS_TAILLE):
        ecrire(mb + nom + '.json', cube_tout(M + ':blocks/cuivre/cuivre_taille_%d' % n))
        ecrire(bs + nom + '.json', {'variants': {'cire=false': {'model': M + ':block/' + nom}, 'cire=true': {'model': M + ':block/' + nom}}})
        ecrire(mi + nom + '.json', {'parent': M + ':block/' + nom})
    # bronze
    ecrire(mb + 'bloc_bronze.json', cube_tout(M + ':blocks/cuivre/bloc_bronze'))
    ecrire(bs + 'bloc_bronze.json', {'variants': {'': {'model': M + ':block/bloc_bronze'}}})
    ecrire(mi + 'bloc_bronze.json', {'parent': M + ':block/bloc_bronze'})
    for nom in ['lingot_bronze', 'pepite_bronze', 'casque_bronze', 'plastron_bronze', 'jambieres_bronze', 'bottes_bronze']:
        ecrire(mi + nom + '.json', {'parent': 'item/generated', 'textures': {'layer0': M + ':items/cuivre/' + nom}})
    for nom in ['epee_bronze', 'pioche_bronze', 'hache_bronze', 'pelle_bronze', 'houe_bronze']:
        ecrire(mi + nom + '.json', {'parent': 'item/handheld', 'textures': {'layer0': M + ':items/cuivre/' + nom}})
    # lanterne et veilleuse
    for n in ('lanterne', 'veilleuse'):
        ecrire(mb + n + '_cuivre.json', modele_lanterne(False, n))
        ecrire(mb + n + '_cuivre_pendue.json', modele_lanterne(True, n))
        ecrire(bs + n + '_cuivre.json', {'variants': {'hanging=false': {'model': M + ':block/' + n + '_cuivre'},
                                                      'hanging=true': {'model': M + ':block/' + n + '_cuivre_pendue'}}})
        ecrire(mi + n + '_cuivre.json', {'parent': M + ':block/' + n + '_cuivre', 'display': gui(1.0, 1)})
    # cloche
    ecrire(mb + 'cloche_cuivre.json', modele_cloche())
    ecrire(bs + 'cloche_cuivre.json', {'variants': {'facing=north': {'model': M + ':block/cloche_cuivre'},
                                                    'facing=south': {'model': M + ':block/cloche_cuivre'},
                                                    'facing=east': {'model': M + ':block/cloche_cuivre', 'y': 90},
                                                    'facing=west': {'model': M + ':block/cloche_cuivre', 'y': 90}}})
    ecrire(mi + 'cloche_cuivre.json', {'parent': M + ':block/cloche_cuivre'})
    # paratonnerre
    ecrire(mb + 'paratonnerre.json', modele_paratonnerre(False))
    ecrire(mb + 'paratonnerre_actif.json', modele_paratonnerre(True))
    ecrire(bs + 'paratonnerre.json', {'variants': {'powered=false': {'model': M + ':block/paratonnerre'},
                                                   'powered=true': {'model': M + ':block/paratonnerre_actif'}}})
    ecrire(mi + 'paratonnerre.json', {'parent': M + ':block/paratonnerre', 'display': gui(0.8, 0)})
    # gouttiere
    ecrire(mb + 'gouttiere_cuivre.json', modele_gouttiere())
    ecrire(bs + 'gouttiere_cuivre.json', {'variants': {'facing=north': {'model': M + ':block/gouttiere_cuivre'},
                                                       'facing=south': {'model': M + ':block/gouttiere_cuivre'},
                                                       'facing=east': {'model': M + ':block/gouttiere_cuivre', 'y': 90},
                                                       'facing=west': {'model': M + ':block/gouttiere_cuivre', 'y': 90}}})
    ecrire(mi + 'gouttiere_cuivre.json', {'parent': M + ':block/gouttiere_cuivre', 'display': gui(0.8, -6)})


NOMS_TAILLE = ['cuivre_taille', 'cuivre_taille_terni', 'cuivre_taille_oxyde', 'cuivre_taille_vert']


# --------------------------------------------------------------------------- recettes

def I(n):
    return {'item': n if ':' in n else M + ':' + n}


def forme(nom, motif, cles, resultat, n=1):
    ecrire(D + '/recipes/cuivre_' + nom + '.json', {'type': 'minecraft:crafting_shaped', 'pattern': motif,
                                                     'key': {k: I(v) for k, v in cles.items()}, 'result': dict(I(resultat), count=n)})


def sans_forme(nom, ingr, resultat, n=1):
    ecrire(D + '/recipes/cuivre_' + nom + '.json', {'type': 'minecraft:crafting_shapeless', 'ingredients': [I(i) for i in ingr],
                                                     'result': dict(I(resultat), count=n)})


def refonte(nom, objets, resultat):
    # au four (200) ou au haut fourneau (100), comme l'equipement en fer de Minecraft
    for suite, sorte, temps in (('', 'smelting', 200), ('_haut_fourneau', 'blasting', 100)):
        ecrire(D + '/recipes/cuivre_' + nom + suite + '.json', {'type': 'minecraft:' + sorte, 'ingredient': [I(o) for o in objets],
                                                                'result': I(resultat)['item'], 'experience': 0.1, 'cookingtime': temps})


def fabriquer_recettes():
    C, B, S = 'coopperingot', 'lingot_bronze', 'minecraft:stick'
    sans_forme('bronze', [C, C, C, 'lingot_etain'], B, 4)
    forme('bloc_bronze', ['BBB', 'BBB', 'BBB'], {'B': B}, 'bloc_bronze')
    sans_forme('bronze_du_bloc', ['bloc_bronze'], B, 9)
    sans_forme('pepites_bronze', [B], 'pepite_bronze', 9)
    forme('bronze_des_pepites', ['PPP', 'PPP', 'PPP'], {'P': 'pepite_bronze'}, B)
    refonte('refonte_bronze', [o + '_bronze' for o in ('epee', 'pioche', 'hache', 'pelle', 'houe', 'casque', 'plastron', 'jambieres', 'bottes')],
            'pepite_bronze')
    refonte('refonte_armure_dame', ['armure_dame_cuivre'], C)
    forme('epee_bronze', ['B', 'B', 'S'], {'B': B, 'S': S}, 'epee_bronze')
    forme('pioche_bronze', ['BBB', ' S ', ' S '], {'B': B, 'S': S}, 'pioche_bronze')
    forme('hache_bronze', ['BB', 'BS', ' S'], {'B': B, 'S': S}, 'hache_bronze')
    forme('pelle_bronze', ['B', 'S', 'S'], {'B': B, 'S': S}, 'pelle_bronze')
    forme('houe_bronze', ['BB', ' S', ' S'], {'B': B, 'S': S}, 'houe_bronze')
    forme('casque_bronze', ['BBB', 'B B'], {'B': B}, 'casque_bronze')
    forme('plastron_bronze', ['B B', 'BBB', 'BBB'], {'B': B}, 'plastron_bronze')
    forme('jambieres_bronze', ['BBB', 'B B', 'B B'], {'B': B}, 'jambieres_bronze')
    forme('bottes_bronze', ['B B', 'B B'], {'B': B}, 'bottes_bronze')
    forme('taille', ['CC', 'CC'], {'C': C}, 'cuivre_taille', 1)
    forme('lanterne', [' C ', 'CTC', ' C '], {'C': C, 'T': 'minecraft:torch'}, 'lanterne_cuivre')
    forme('veilleuse', [' O ', 'OLO', ' O '], {'O': 'feuilleortie', 'L': 'lanterne_cuivre'}, 'veilleuse_cuivre')
    forme('cloche', ['SSS', 'SCS', 'C C'], {'C': C, 'S': S}, 'cloche_cuivre')
    forme('paratonnerre', ['C', 'C', 'C'], {'C': C}, 'paratonnerre')
    forme('gouttiere', ['C C', 'CCC'], {'C': C}, 'gouttiere_cuivre', 4)
    # cuisson du minerai d'etain avec du cuivre : rien. Le bronze se fait a l'etabli.


# --------------------------------------------------------------------------- noms

NOMS = {
    'item.lemopemodv2.lingot_bronze': 'Lingot de bronze',
    'item.lemopemodv2.pepite_bronze': 'Pépite de bronze',
    'block.lemopemodv2.bloc_bronze': 'Bloc de bronze',
    'item.lemopemodv2.epee_bronze': 'Épée de bronze',
    'item.lemopemodv2.pioche_bronze': 'Pioche de bronze',
    'item.lemopemodv2.hache_bronze': 'Hache de bronze',
    'item.lemopemodv2.pelle_bronze': 'Pelle de bronze',
    'item.lemopemodv2.houe_bronze': 'Houe de bronze',
    'item.lemopemodv2.casque_bronze': 'Casque de bronze',
    'item.lemopemodv2.plastron_bronze': 'Plastron de bronze',
    'item.lemopemodv2.jambieres_bronze': 'Jambières de bronze',
    'item.lemopemodv2.bottes_bronze': 'Bottes de bronze',
    'block.lemopemodv2.cuivre_taille': 'Cuivre taillé',
    'block.lemopemodv2.cuivre_taille_terni': 'Cuivre taillé terni',
    'block.lemopemodv2.cuivre_taille_oxyde': 'Cuivre taillé oxydé',
    'block.lemopemodv2.cuivre_taille_vert': 'Cuivre taillé vert-de-gris',
    'block.lemopemodv2.lanterne_cuivre': 'Lanterne de cuivre',
    'block.lemopemodv2.veilleuse_cuivre': 'Veilleuse de cuivre',
    'block.lemopemodv2.cloche_cuivre': 'Cloche de cuivre',
    'block.lemopemodv2.paratonnerre': 'Paratonnerre',
    'block.lemopemodv2.gouttiere_cuivre': 'Gouttière de cuivre',
    'block.lemopemodv2.blockdecuivre': 'Bloc de cuivre',
    'block.lemopemodv2.cuivreblock': 'Minerai de cuivre',
}


def fabriquer_noms():
    p = A + '/lang/en_us.json'
    with open(p, encoding='utf-8') as f:
        d = json.load(f)
    d.update(NOMS)
    with open(p, 'w', encoding='utf-8') as f:
        json.dump(d, f, indent=2, ensure_ascii=False)
        f.write('\n')


if __name__ == '__main__':
    fabriquer_textures()
    fabriquer_modeles()
    fabriquer_recettes()
    fabriquer_noms()
    print('cuivre : fini')
