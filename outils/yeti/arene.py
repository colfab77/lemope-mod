"""L'Antre du Grand Yeti : arene ronde de glace et de neige (fichier .nbt + image d'apercu).

    python3 outils/yeti/arene.py [apercu.png]

Le fichier va dans data/lemopemodv2/structures/antre_grand_yeti.nbt. AntregrandyetiStructure.java
le pose dans le Grand Froid (sol du centre a y = 2 dans le fichier), comble le vide dessous et y fait
apparaitre le boss.
"""
import gzip
import math
import os
import random
import struct
import sys
import commun

T = 31            # largeur et profondeur
HAUT = 18
C = 15            # centre
F = 2             # dessus du sol
R = 13            # rayon de la piste
RNG = random.Random(1177)


def bruit(x, z):
    return (math.sin(x * 0.9 + z * 0.37) + math.sin(z * 0.8 - x * 0.31) + math.sin((x + z) * 0.53)) / 3


def construire():
    V = {}
    for x in range(T):
        for z in range(T):
            dx, dz = x - C, z - C
            d = math.hypot(dx, dz)
            ang = math.atan2(dz, dx)
            if d > R + 1.7:
                continue
            for y in range(0, F):
                V[(x, y, z)] = 'minecraft:snow_block'
            # sol : neige, plaques de glace, deux anneaux de glace bleue (les runes du yeti)
            sol = 'minecraft:snow_block'
            if bruit(x, z) > 0.35:
                sol = 'minecraft:packed_ice'
            if 5.5 <= d < 6.5 or 2.0 <= d < 2.9:
                sol = 'minecraft:blue_ice'
            if d < 6 and (abs(dx) == 0 or abs(dz) == 0) and d > 2.9:
                sol = 'minecraft:packed_ice'
            V[(x, F, z)] = sol
            entree = min(abs(math.atan2(math.sin(ang - a), math.cos(ang - a))) for a in (0.0, math.pi)) < 0.26
            if d <= R:
                for y in range(F + 1, HAUT):
                    V[(x, y, z)] = 'minecraft:air'
                if d > R - 2 and RNG.random() < 0.35:
                    V[(x, F + 1, z)] = 'minecraft:snow[layers=%d]' % RNG.randint(1, 3)
            elif not entree:
                # muraille de glace brisee
                h = 2 + int(3 + 2.5 * bruit(x * 1.7, z * 1.3) + RNG.random() * 1.5)
                for y in range(F + 1, F + 1 + h):
                    V[(x, y, z)] = 'minecraft:packed_ice' if (y + x + z) % 5 else 'minecraft:snow_block'
                if RNG.random() < 0.5:
                    V[(x, F + 1 + h, z)] = 'minecraft:snow[layers=2]'
            else:
                for y in range(F + 1, HAUT):
                    V[(x, y, z)] = 'minecraft:air'
    # lanternes de mer dans l'anneau des runes : la lumiere de l'arene
    for k in range(8):
        a = k * math.pi / 4 + math.pi / 8
        V[(C + round(math.cos(a) * 6), F, C + round(math.sin(a) * 6))] = 'minecraft:sea_lantern'
    # six piliers de glace couronnes d'un cristal
    for k in range(6):
        a = k * math.pi / 3 + math.pi / 6
        px, pz = C + round(math.cos(a) * 10), C + round(math.sin(a) * 10)
        h = 6 + k % 2
        for y in range(F + 1, F + 1 + h):
            V[(px, y, pz)] = 'minecraft:packed_ice'
        for ox, oz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            for y in range(F + 1, F + 3 + (ox + oz + k) % 2):
                V[(px + ox, y, pz + oz)] = 'minecraft:packed_ice'
            V[(px + ox, F + 1 + h - 2, pz + oz)] = 'minecraft:blue_ice'
        V[(px, F + 1 + h, pz)] = 'minecraft:sea_lantern'
        V[(px, F + 2 + h, pz)] = 'minecraft:blue_ice'
        V[(px, F + 3 + h, pz)] = 'minecraft:blue_ice'
        V[(px, F + 4 + h, pz)] = 'minecraft:ice'
    # au fond : la carcasse d'un mammouth (cotes en os) et un tas d'os, le repas du yeti
    for zz in (C + 8, C + 10):
        for x in range(C - 5, C + 6):
            for y in range(F + 1, F + 7):
                r = math.hypot(x - C, (y - F - 1) * 1.15)
                if 3.9 <= r < 5.0:
                    V[(x, y, zz)] = 'minecraft:bone_block[axis=y]'
    for x in range(C - 5, C + 6):
        if (C + 9 - C) ** 2 + (x - C) ** 2 < 140 and abs(x - C) in (4, 5):
            V[(x, F + 1, C + 9)] = 'minecraft:bone_block[axis=z]'
    V[(C, F + 6, C + 9)] = 'minecraft:bone_block[axis=z]'
    for (x, z) in ((C - 2, C + 12), (C + 3, C + 11), (C - 4, C + 10)):
        V[(x, F + 1, z)] = 'minecraft:bone_block[axis=x]'
    for (x, z) in ((C - 9, C - 4), (C + 8, C - 6), (C + 2, C - 10)):
        V[(x, F + 1, z)] = 'minecraft:bone_block[axis=x]'
    return V


# ------------------------------------------------------------------ ecriture NBT (structure Minecraft 1.16)
def _s(t):
    b = t.encode('utf-8')
    return struct.pack('>H', len(b)) + b


def _tag(tid, nom, val):
    return bytes([tid]) + _s(nom) + val


def _int(v):
    return struct.pack('>i', v)


def _compound(entries):
    return b''.join(entries) + b'\x00'


def _list(tid, items):
    return bytes([tid]) + struct.pack('>i', len(items)) + b''.join(items)


def etat(nom):
    if '[' in nom:
        n, props = nom[:-1].split('[')
        pr = [_tag(8, k, _s(v)) for k, v in (p.split('=') for p in props.split(','))]
        return _compound([_tag(8, 'Name', _s(n)), _tag(10, 'Properties', _compound(pr))])
    return _compound([_tag(8, 'Name', _s(nom))])


def ecrire(V, chemin):
    palette = sorted(set(V.values()))
    idx = {n: i for i, n in enumerate(palette)}
    blocs = [_compound([_tag(9, 'pos', _list(3, [_int(c) for c in p])), _tag(3, 'state', _int(idx[n]))]) for p, n in sorted(V.items())]
    racine = _tag(10, '', _compound([
        _tag(3, 'DataVersion', _int(2586)),
        _tag(9, 'size', _list(3, [_int(T), _int(HAUT), _int(T)])),
        _tag(9, 'palette', _list(10, [etat(n) for n in palette])),
        _tag(9, 'blocks', _list(10, blocs)),
        _tag(9, 'entities', _list(10, [])),
    ]))
    with gzip.open(chemin, 'wb') as fh:
        fh.write(racine)


# ------------------------------------------------------------------ apercu isometrique
COUL = {'snow_block': (240, 246, 252), 'packed_ice': (150, 188, 236), 'blue_ice': (110, 160, 240), 'ice': (190, 220, 255),
        'sea_lantern': (210, 245, 240), 'bone_block': (228, 222, 196), 'snow': (248, 250, 255)}


def apercu(V, chemin, taille=1400, yeti_png=None):
    from PIL import Image, ImageDraw
    s = taille / 70.0
    img = Image.new('RGB', (taille, int(taille * 0.8)), (22, 26, 40))
    d = ImageDraw.Draw(img)
    ox, oy = taille / 2, taille * 0.45

    def proj(x, y, z):
        return (ox + (x - z) * s * 0.866, oy + (x + z - 2 * C) * s * 0.5 - y * s)
    # vue depuis l'entree : le fond de l'arene (os de mammouth) est derriere
    pleins = {(T - 1 - p[0], p[1], T - 1 - p[2]): n for p, n in V.items() if not n.endswith('air')}
    for (x, y, z) in sorted(pleins, key=lambda p: (p[0] + p[2], p[1])):
        n = pleins[(x, y, z)].split(':')[1].split('[')[0]
        c = COUL.get(n, (200, 200, 200))
        hh = 0.25 if n == 'snow' else 1
        top = [proj(x, y + hh, z), proj(x + 1, y + hh, z), proj(x + 1, y + hh, z + 1), proj(x, y + hh, z + 1)]
        gauche = [proj(x, y + hh, z + 1), proj(x + 1, y + hh, z + 1), proj(x + 1, y, z + 1), proj(x, y, z + 1)]
        droite = [proj(x + 1, y + hh, z), proj(x + 1, y + hh, z + 1), proj(x + 1, y, z + 1), proj(x + 1, y, z)]
        if (x, y + 1, z) not in pleins:
            d.polygon(top, fill=c)
        if (x, y, z + 1) not in pleins:
            d.polygon(gauche, fill=tuple(int(v * 0.72) for v in c))
        if (x + 1, y, z) not in pleins:
            d.polygon(droite, fill=tuple(int(v * 0.86) for v in c))
    if yeti_png and os.path.exists(yeti_png):
        y = Image.open(yeti_png).convert('RGBA')
        bb = y.getbbox()
        y = y.crop(bb)
        hpx = int(s * 4.6 * 1.25)
        y = y.resize((int(y.width * hpx / y.height), hpx))
        cx, cy = proj(C + 0.5, F + 1, C + 0.5)
        img.paste(y, (int(cx - y.width / 2), int(cy - y.height)), y)
    img.save(chemin)


if __name__ == '__main__':
    V = construire()
    chemin = os.path.join(commun.DATA, 'structures/antre_grand_yeti.nbt')
    ecrire(V, chemin)
    print('antre_grand_yeti.nbt :', len(V), 'blocs')
    if len(sys.argv) > 1:
        apercu(V, sys.argv[1], yeti_png=sys.argv[2] if len(sys.argv) > 2 else None)
