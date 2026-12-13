"""Le plan du cercle des offrandes, vu de dessus, pour le guide (retour du 13 decembre au soir).

    python3 outils/elfes/cercle.py   (depuis la racine)

Ecrit textures/guide/cercle_offrandes.png (256 x 192). Les tuiles sont dessinees ici en pixel art
(pas de textures de Minecraft dans le depot) : buche vue du dessus, briques moussues, briques sculptees,
fleurs sur l'herbe et l'autel au centre.
"""
import os
import random

from PIL import Image

R = 'src/main/resources/assets/lemopemodv2/'
PLAN = ["BMCMB",
        "MfffM",
        "CfAfC",
        "MfffM",
        "BMCMB"]
T = 16  # une tuile = 16 pixels, agrandie x2


def bruit(rnd, base, ecart):
    return tuple(max(0, min(255, c + rnd.randint(-ecart, ecart))) for c in base) + (255,)


def moussue(rnd):
    im = Image.new('RGBA', (T, T))
    for y in range(T):
        for x in range(T):
            joint = y % 8 == 7 or (x + (4 if (y // 8) % 2 else 0)) % 16 == 15
            c = bruit(rnd, (70, 70, 74) if joint else (122, 122, 126), 8)
            if not joint and rnd.random() < 0.28 + 0.25 * (y > 9):
                c = bruit(rnd, (84, 112, 52), 12)
            im.putpixel((x, y), c)
    return im


def sculptee(rnd):
    im = Image.new('RGBA', (T, T))
    for y in range(T):
        for x in range(T):
            d = max(abs(x - 7.5), abs(y - 7.5))
            c = (64, 64, 68) if d > 7 or 3.5 < d < 4.6 else (150, 150, 154) if d < 2 else (118, 118, 122)
            im.putpixel((x, y), bruit(rnd, c, 6))
    return im


def buche(rnd):
    im = Image.new('RGBA', (T, T))
    for y in range(T):
        for x in range(T):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d > 6.8:
                c = (88, 62, 36)  # ecorce
            else:
                c = (176, 140, 84) if int(d) % 2 == 0 else (150, 116, 66)
            im.putpixel((x, y), bruit(rnd, c, 6))
    return im


def fleur(rnd, couleur):
    im = Image.new('RGBA', (T, T))
    for y in range(T):
        for x in range(T):
            im.putpixel((x, y), bruit(rnd, (90, 150, 60), 14))
    cx, cy = 5 + rnd.randint(0, 5), 5 + rnd.randint(0, 5)
    for dx, dy in ((0, -2), (0, 2), (-2, 0), (2, 0), (-1, -1), (1, 1), (-1, 1), (1, -1)):
        im.putpixel((cx + dx, cy + dy), couleur + (255,))
    im.putpixel((cx, cy), (250, 220, 70, 255))
    return im


def autel(rnd):
    im = moussue(rnd)
    chemin = R + 'textures/blocks/autel_sylve_dessus.png'
    if os.path.exists(chemin):
        eau = Image.open(chemin).convert('RGBA').resize((10, 10))
        im.paste(eau, (3, 3))
    for y in range(7, 9):
        for x in range(7, 9):
            im.putpixel((x, y), (170, 255, 210, 255))
    return im


def main():
    rnd = random.Random('cercle_offrandes')
    fleurs = [(220, 60, 60), (240, 240, 240), (150, 90, 220), (250, 200, 60), (90, 140, 240), (240, 130, 190), (230, 120, 40), (170, 110, 230)]
    img = Image.new('RGBA', (256, 192), (0, 0, 0, 0))
    k = 2
    cote = 5 * T * k
    x0, y0 = (256 - cote) // 2, (192 - cote) // 2
    nf = 0
    for j, ligne in enumerate(PLAN):
        for i, c in enumerate(ligne):
            if c == 'B':
                t = buche(rnd)
            elif c == 'M':
                t = moussue(rnd)
            elif c == 'C':
                t = sculptee(rnd)
            elif c == 'f':
                t = fleur(rnd, fleurs[nf % len(fleurs)])
                nf += 1
            else:
                t = autel(rnd)
            img.paste(t.resize((T * k, T * k), Image.NEAREST), (x0 + i * T * k, y0 + j * T * k))
    # un fin cadre sombre autour
    for x in range(x0 - 1, x0 + cote + 1):
        img.putpixel((x, y0 - 1), (30, 24, 18, 255))
        img.putpixel((x, y0 + cote), (30, 24, 18, 255))
    for y in range(y0 - 1, y0 + cote + 1):
        img.putpixel((x0 - 1, y), (30, 24, 18, 255))
        img.putpixel((x0 + cote, y), (30, 24, 18, 255))
    os.makedirs(R + 'textures/guide', exist_ok=True)
    img.save(R + 'textures/guide/cercle_offrandes.png')
    print('ok')


if __name__ == '__main__':
    main()
