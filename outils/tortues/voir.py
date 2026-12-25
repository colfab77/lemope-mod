"""Planche d'apercu : les tortues de metier et le lotus (avant / apres). python3 outils/tortues/voir.py sortie.png"""
import json
import math
import sys
from PIL import Image, ImageDraw, ImageFont
from modele import BASE, EXTRA, PIECES, faces

A = 'src/main/resources/assets/lemopemodv2/'
T = A + 'textures/'


def tour(p, axe, deg, o=(0, 0, 0)):
    a = math.radians(deg)
    x, y, z = (p[i] - o[i] for i in range(3))
    c, s = math.cos(a), math.sin(a)
    if axe == 'x':
        y, z = y * c - z * s, y * s + z * c
    elif axe == 'y':
        x, z = x * c + z * s, -x * s + z * c
    else:
        x, y = x * c - y * s, x * s + y * c
    return (x + o[0], y + o[1], z + o[2])


def rendre(quads, lacet, tangage, ech, taille, centre):
    """quads : (4 coins hg, hd, bd, bg ; image). Repere : y vers le haut, la camera regarde vers +z."""
    polys = []
    for coins, im in quads:
        w, h = im.size
        px = im.load()
        hg, hd, bd, bg = coins
        for j in range(h):
            for i in range(w):
                if px[i, j][3] < 128:
                    continue
                pts = []
                for (a, b) in ((i, j), (i + 1, j), (i + 1, j + 1), (i, j + 1)):
                    a, b = a / w, b / h
                    p = [hg[k] * (1 - a) * (1 - b) + hd[k] * a * (1 - b) + bd[k] * a * b + bg[k] * (1 - a) * b for k in range(3)]
                    pts.append(tour(tour(p, 'y', lacet), 'x', tangage))
                polys.append((sum(p[2] for p in pts), pts, px[i, j][:3]))
    polys.sort(key=lambda q: -q[0])
    img = Image.new('RGBA', taille, (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    for _, pts, c in polys:
        d.polygon([(centre[0] + p[0] * ech, centre[1] - p[1] * ech) for p in pts], fill=c + (255,))
    return img


def tortue(nom):
    tex = Image.open(T + 'entities/%s.png' % (nom or 'texture_tortue_pets_habiller')).convert('RGBA')
    q = []
    for piece, u, v, x, y, z, w, h, d in BASE + EXTRA.get(nom, []):
        (ox, oy, oz), rx = PIECES[piece]
        X, Y, Z = x + w, y + h, z + d
        c = {'avant': ((x, y, z), (X, y, z), (X, Y, z), (x, Y, z)), 'arriere': ((X, y, Z), (x, y, Z), (x, Y, Z), (X, Y, Z)),
             'droite': ((x, y, Z), (x, y, z), (x, Y, z), (x, Y, Z)), 'gauche': ((X, y, z), (X, y, Z), (X, Y, Z), (X, Y, z)),
             'haut': ((x, y, Z), (X, y, Z), (X, y, z), (x, y, z)), 'bas': ((x, Y, z), (X, Y, z), (X, Y, Z), (x, Y, Z))}
        for f, (fu, fv, fw, fh) in faces(u, v, w, h, d).items():
            if fw and fh:
                pts = [tour(p, 'x', rx) for p in c[f]]
                q.append(([(p[0] + ox, 24 - p[1] - oy, p[2] + oz) for p in pts], tex.crop((fu * 2, fv * 2, (fu + fw) * 2, (fv + fh) * 2))))
    return q


def bloc(m):
    q = []
    for e in m['elements']:
        (x, y, z), (X, Y, Z) = e['from'], e['to']
        c = {'north': ((X, Y, z), (x, Y, z), (x, y, z), (X, y, z)), 'south': ((x, Y, Z), (X, Y, Z), (X, y, Z), (x, y, Z)),
             'west': ((x, Y, z), (x, Y, Z), (x, y, Z), (x, y, z)), 'east': ((X, Y, Z), (X, Y, z), (X, y, z), (X, y, Z)),
             'up': ((x, Y, z), (X, Y, z), (X, Y, Z), (x, Y, Z)), 'down': ((x, y, Z), (X, y, Z), (X, y, z), (x, y, z))}
        for f, d in e['faces'].items():
            if f in ('north', 'west', 'down'):
                continue                                            # plans sans epaisseur : une face suffit a l'apercu
            im = Image.open(T + m['textures'][d['texture'][1:]].split(':')[1] + '.png').convert('RGBA')
            r = e.get('rotation')
            q.append(([tuple(v - 8 * (k != 1) for k, v in enumerate(tour(p, r['axis'], r['angle'], r['origin']) if r else p)) for p in c[f]], im))
    return q


def main(sortie):
    img = Image.new('RGBA', (1500, 1130), (62, 92, 70, 255))
    d = ImageDraw.Draw(img)
    f = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 26)
    for k, (nom, titre) in enumerate([(None, 'Marchande (déjà là)'), ('tortue_jardiniere', 'Jardinière'), ('tortue_chamane', 'Chamane'), ('tortue_bergere', 'Bergère')]):
        for j, lacet in enumerate((28, 208)):
            i = rendre(tortue(nom), lacet, -14, 15, (375, 350), (187, 300))
            img.alpha_composite(i, (k * 375, 50 + j * 320))
        d.text((k * 375 + 187, 28), titre, font=f, fill='white', anchor='mm')
    croix = {'elements': [{'from': [0, 0, 8], 'to': [16, 16, 8], 'faces': {'south': {'texture': '#c'}}, 'rotation': {'origin': [8, 8, 8], 'axis': 'y', 'angle': 45}},
                          {'from': [8, 0, 0], 'to': [8, 16, 16], 'faces': {'east': {'texture': '#c'}}, 'rotation': {'origin': [8, 8, 8], 'axis': 'y', 'angle': 45}}],
             'textures': {'c': 'x:blocks/fleure_de_lotus'}}
    neuf = json.load(open(A + 'models/block/fleuredelotus.json'))
    y0 = 1070
    for k, (m, titre, lacet, tan) in enumerate([(croix, 'Lotus avant', 20, -25), (neuf, 'Lotus après', 20, -25), (neuf, 'vu de haut', 20, -65)]):
        img.alpha_composite(rendre(bloc(m), lacet, tan, 15, (375, 400), (187, 330 if tan > -50 else 220)), (k * 375, 730))
        d.text((k * 375 + 187, 745), titre, font=f, fill='white', anchor='mm')
    for k, n in enumerate(('fleure_de_lotus', 'fleur_de_lotus')):
        i = Image.open(T + 'items/%s.png' % n).convert('RGBA').resize((144, 144), 0)
        img.alpha_composite(i, (1150 + k * 170, 850))
    d.text((1310, 745), 'Icône avant / après', font=f, fill='white', anchor='mm')
    img.convert('RGB').save(sortie)


main(sys.argv[1])
