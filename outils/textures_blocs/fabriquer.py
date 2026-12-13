"""Textures de blocs refaites (retour du 13 decembre au soir) :
 - laine verdoyante (laine du mouton verdoyant) : une vraie laine bouclee, vert mousse, avec quelques brins d'herbe ;
 - bloc portail d'Arcanum Mortem (le portail d'ortie) : une surface tourbillonnante verte, animee et lumineuse ;
 - bois de cerisier : ecorce brun-rouge, coeur et planches rose clair (au lieu du violet presque noir).

    python3 outils/textures_blocs/fabriquer.py   (depuis la racine)
"""
import json
import math
import os
import random
import sys

from PIL import Image

sys.path.insert(0, os.path.join(os.path.dirname(__file__), '..', 'agriculture'))
from pixel import ramp  # noqa: E402

T = 'src/main/resources/assets/lemopemodv2/textures/blocks/'


def pal(h, n=7, ecart=0.13):
    return ramp(h, n, ecart)


def laine(rnd):
    """Boucles de laine : de petites spirales en quinconce, comme la laine de Minecraft, en vert mousse."""
    p = pal('#6E9F3A')
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            # boucles de 4x4 decalees une rangee sur deux
            bx = (x + (2 if (y // 4) % 2 else 0)) % 4
            by = y % 4
            d = abs(bx - 1.5) + abs(by - 1.5)
            k = 4 if d < 1.2 else 3
            if bx == 3 and by == 3 or (bx == 3 or by == 3) and rnd.random() < 0.5:
                k = 2
            k += rnd.choice((0, 0, 0, 0, 1, -1))
            im.putpixel((x, y), p[max(0, min(len(p) - 1, k))] + (255,))
    # quelques brins d'herbe et une petite feuille pris dans la laine
    herbe = pal('#4FBF3A', 5)
    for _ in range(4):
        x, y = rnd.randrange(16), rnd.randrange(1, 16)
        im.putpixel((x, y), herbe[3] + (255,))
        im.putpixel((x, y - 1), herbe[4] + (255,))
    for (x, y) in ((11, 4), (3, 12)):
        im.putpixel((x, y), (214, 226, 120, 255))
    return im


def portail(nb=16):
    """Portail d'ortie : un tourbillon vert (ortie, poison) sur fond sombre, en 16 images."""
    fond, clair = pal('#1E5A22', 7), pal('#8CFF5A', 5)
    frames = Image.new('RGBA', (16, 16 * nb))
    for f in range(nb):
        t = f / nb * 2 * math.pi
        for y in range(16):
            for x in range(16):
                dx, dy = x - 7.5, y - 7.5
                r = math.hypot(dx, dy)
                a = math.atan2(dy, dx)
                v = math.sin(a * 3 + r * 0.9 - t) * 0.5 + 0.5
                v += 0.25 * math.sin(x * 1.3 + y * 0.7 + 2 * t)
                v = max(0, min(1, v))
                if v > 0.82:
                    c = clair[min(4, int((v - 0.82) / 0.18 * 5))]
                else:
                    c = fond[min(6, int(v / 0.82 * 7))]
                alpha = 200 if v < 0.5 else 225
                frames.putpixel((x, f * 16 + y), c + (alpha,))
    return frames


def ecorce(rnd):
    """Ecorce de cerisier : brun-rouge, avec les bandes horizontales (lenticelles) typiques du cerisier."""
    p = pal('#5A3038', 7, 0.16)
    im = Image.new('RGBA', (16, 16))
    for x in range(16):
        col = rnd.choice((2, 3, 3, 4))
        for y in range(16):
            k = col + rnd.choice((0, 0, -1, 1))
            im.putpixel((x, y), p[max(0, min(6, k))] + (255,))
    # lenticelles : petits traits clairs horizontaux
    for y in (2, 6, 9, 13):
        x0 = rnd.randrange(0, 12)
        for x in range(x0, x0 + rnd.choice((3, 4, 5))):
            im.putpixel((x % 16, y), p[5] + (255,))
            im.putpixel((x % 16, y + 1), p[1] + (255,))
    return im


def coeur(rnd, bord):
    """Dessus de la buche : cernes rose clair, ecorce tout autour."""
    p = pal('#E3A9A0', 7, 0.08)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                im.putpixel((x, y), bord.getpixel((x, y)))
                continue
            d = max(abs(x - 7.5), abs(y - 7.5))
            k = 3 if int(d) % 2 else 4
            if d < 1:
                k = 2
            im.putpixel((x, y), p[k + rnd.choice((0, 0, 0, -1))] + (255,))
    return im


def planches(rnd):
    """Planches rose clair, quatre lames avec leurs joints et quelques veines."""
    p = pal('#E0A79D', 7, 0.09)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        lame = y // 4
        for x in range(16):
            if y % 4 == 3:
                k = 1
            elif x == (5 + lame * 6) % 16 and lame % 2 == 0 or x == (11 + lame * 3) % 16 and lame % 2 == 1:
                k = 1  # bout de lame
            else:
                k = 4 if y % 4 == 0 else 3
                if rnd.random() < 0.12:
                    k = 2
            im.putpixel((x, y), p[k] + (255,))
    return im


def main():
    rnd = random.Random('textures_blocs')
    laine(rnd).save(T + 'laine_verdoyante.png')
    portail().save(T + 'bloc_de_portail.png')
    with open(T + 'bloc_de_portail.png.mcmeta', 'w') as f:
        json.dump({"animation": {"frametime": 2, "interpolate": True}}, f, indent=2)
    e = ecorce(rnd)
    e.save(T + 'cerisier_log.png')
    coeur(rnd, e).save(T + 'cerisier_log_top.png')
    planches(rnd).save(T + 'cerisier_planks.png')
    print('ok')


if __name__ == '__main__':
    main()
