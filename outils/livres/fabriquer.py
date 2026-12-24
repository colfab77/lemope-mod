#!/usr/bin/env python3
"""Fabrique les livres du mod : le Guide de Lemope, le livre de cuisine, le bestiaire, le livre de la guilde et le Grimoire des Arcanes.
Usage, depuis la racine : python3 outils/livres/fabriquer.py [guide|cuisine|bestiaire|guilde|grimoire]
Les icônes du bestiaire et du livre de la guilde (objets) : outils/livres/icones.py.
Sorties : assets/lemopemodv2/textures/screens/livres/<nom>.png (1024x512, soit 512x256 unites d'interface, 2 pixels par unite).
Le livre ouvert occupe 392x232 unites ; les pieces detachees (onglets, medaillon, case, fleurons) sont a droite, a partir de x=400.
Les positions sont relues par ui/client/Livre.java : garder les deux d'accord."""
import math
import os
import sys

import numpy as np
from PIL import Image, ImageChops, ImageDraw, ImageFilter

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "menus"))
from formes import Forme, S, courbe, feuille, gemme, hexa, metal, spirale, toile  # noqa: E402

DOSSIER = "src/main/resources/assets/lemopemodv2/textures/screens/livres/"
D = 2
L, H = 392, 232                  # l'image du livre ; la couverture est a 6 unites des bords
PAGES = ((15, 195), (197, 377))  # gauche et droite de chaque page
HAUT, BAS = 13, 217

LIVRES = {
    #            cuir      clair     metal     sombre    gemme     papier    encre     ruban
    "guide":    (0x2F4A3E, 0xFFE9A0, 0xC9983C, 0x5E3E12, 0x2FB58A, 0xEBDDB8, 0x6A4422, 0xA8222E),
    "cuisine":  (0x7A2E1E, 0xFFD6A8, 0xC27C46, 0x55290F, 0xF2B22A, 0xF1E4C4, 0x7A3E22, 0x4F7A2E),
    "bestiaire": (0x5A3A1E, 0xF2D8A0, 0xB08A4A, 0x4A3012, 0xC8481E, 0xEBDDB8, 0x6A4422, 0x2E6A4A),
    "guilde":   (0x1F3358, 0xFFE9A0, 0xD0A040, 0x5E3E12, 0x3C8CE0, 0xEFE4C8, 0x5A4A2A, 0xA8222E),
    "grimoire": (0x1E1638, 0xFFF0B8, 0xCDA24A, 0x54380F, 0x9A5CFF, 0x1A1732, 0xD9B45E, 0x6A3AD0),
}


def degrade(n, graines, seed):
    """Un nuage doux (somme de bruits lisses), entre -1 et 1."""
    rng = np.random.default_rng(seed)
    w, h = n
    t = np.zeros((h, w), dtype=np.float32)
    for taille, force in graines:
        g = rng.integers(0, 256, (max(2, h // taille + 2), max(2, w // taille + 2)), dtype=np.uint8)
        t += (np.asarray(Image.fromarray(g).resize((w, h), Image.BICUBIC), dtype=np.float32) / 127.5 - 1) * force
    return t


def symetrie(m):
    m = ImageChops.lighter(m, m.transpose(Image.FLIP_LEFT_RIGHT))
    return ImageChops.lighter(m, m.transpose(Image.FLIP_TOP_BOTTOM))


def teinter(masque, couleur, a=255):
    im = Image.new("RGBA", masque.size, hexa(couleur))
    im.putalpha(masque.point(lambda v: v * a // 255))
    return im


def reduire(im, w, h):
    return im.resize((int(w * D), int(h * D)), Image.BOX)


# ------------------------------------------------------------------ la couverture
def coins(nom):
    """Les coins de metal (le coin haut gauche ; les autres sont des miroirs)."""
    f = Forme(L, H)
    f.poly([(3, 3), (40, 3), (33, 8), (26, 9.5), (17, 14), (14, 17), (9.5, 26), (8, 33), (3, 40)])
    for s in (0, 1):
        def p(pts):
            return [(b, a) for a, b in pts] if s else pts
        f.pointe(p(courbe((20, 11), (30, 14), (37, 11), (41, 6)) + spirale(38.4, 5.6, 2.8, .7, 0, 1.1, 60)), 2.2, .8)
        f.pointe(p(courbe((38, 5), (48, 3), (54, 5), (62, 5))), 2.2, .5)
        if nom == "grimoire":
            f.poly(p([(27, 9), (34, 17), (24, 12)]))
        elif nom == "guide":
            pts = p([(29, 11)])[0]
            feuille(f, pts[0], pts[1], .7 if not s else math.pi / 2 - .7, 9, 2 if not s else -2)
    return symetrie(f.m)


def fermoirs():
    """Les attaches du dos, en haut et en bas."""
    f = Forme(L, H)
    c = L / 2
    f.poly([(c - 26, 3), (c + 26, 3), (c + 19, 7), (c + 12, 8), (c + 8, 14), (c, 19), (c - 8, 14), (c - 12, 8), (c - 19, 7)])
    for s in (-1, 1):
        f.pointe([(c + s * a, b) for a, b in courbe((14, 6), (24, 10), (32, 9), (36, 5)) + spirale(33.6, 5.4, 2.4, .6, 0, 1, 50)], 1.9, .7)
    return ImageChops.lighter(f.m, f.m.transpose(Image.FLIP_TOP_BOTTOM))


def couverture(nom, cuir, cl, mo, so, ge):
    im = toile(L, H)
    f = Forme(L, H)
    f.d.rounded_rectangle([5 * S, 5 * S, (L - 5) * S, (H - 5) * S], 7 * S, fill=255)
    base = f.m
    # cuir : grain et veinures
    n = (L * 4, H * 4)
    t = degrade(n, ((90, 10), (24, 7), (5, 7), (2, 5)), 11)
    c = np.array(hexa(cuir)[:3], dtype=np.float32)
    rgb = c * (1 + t[..., None] / 75)
    yy, xx = np.mgrid[0:n[1], 0:n[0]].astype(np.float32)
    bord = np.minimum(np.minimum(xx, n[0] - xx), np.minimum(yy, n[1] - yy)) / 4
    rgb *= (.62 + .38 * np.clip(bord / 16, 0, 1))[..., None]
    peau = Image.fromarray(np.clip(rgb, 0, 255).astype(np.uint8), "RGB").resize(im.size, Image.BILINEAR).convert("RGBA")
    peau.putalpha(base)
    im.alpha_composite(peau)
    # filet de metal autour
    f = Forme(L, H)
    f.d.rounded_rectangle([4 * S, 4 * S, (L - 4) * S, (H - 4) * S], 8 * S, fill=255)
    f.d.rounded_rectangle([int(6.4 * S), int(6.4 * S), int((L - 6.4) * S), int((H - 6.4) * S)], int(5.6 * S), fill=0)
    im.alpha_composite(metal(f.m, cl, mo, so, biseau=.7, contour=.7))
    return im


# ------------------------------------------------------------------ les pages
def pages(nom, papier, encre):
    k = 4
    im = Image.new("RGBA", (L * k, H * k), (0, 0, 0, 0))
    sombre = nom == "grimoire"
    pc = np.array(hexa(papier)[:3], dtype=np.float32)
    # l'epaisseur du livre : des feuillets qui depassent
    d = ImageDraw.Draw(im)
    for i in range(6, 0, -1):
        for g, (x0, x1) in enumerate(PAGES):
            v = (.62 + .1 * (i % 2)) if not sombre else (.9 + .5 * (i % 2))
            c = tuple(int(min(255, q * v)) for q in (pc if not sombre else np.array([150, 116, 60]) * .75)) + (255,)
            a = x0 - i * .55 if g == 0 else x0
            b = x1 if g == 0 else x1 + i * .55
            d.rectangle([a * k, (HAUT + i * .2) * k, b * k, (BAS + i * .55) * k], fill=c)
    for g, (x0, x1) in enumerate(PAGES):
        w, h = (x1 - x0) * k, (BAS - HAUT) * k
        yy, xx = np.mgrid[0:h, 0:w].astype(np.float32)
        u = xx / w if g == 0 else 1 - xx / w     # 0 = bord exterieur, 1 = reliure
        t = degrade((w, h), ((220, 7), (70, 5), (14, 2.5), (1, 2)), 21 + g)
        # courbure : la page bombe puis plonge dans la reliure
        lum = 1 + .05 * np.sin(u * math.pi) - .42 * np.clip((u - .84) / .16, 0, 1) ** 2 - .07 * np.clip((.06 - u) / .06, 0, 1)
        by = np.minimum(yy, h - 1 - yy) / k
        bx = u * w / k
        vieux = np.clip(1 - np.minimum(by, bx) / 13, 0, 1) ** 2
        rgb = (pc + t[..., None] * (1 if not sombre else .5)) * lum[..., None]
        if sombre:
            # un ciel de nuit : nebuleuse et poussiere d'etoiles
            neb = degrade((w, h), ((260, .7), (110, .5), (40, .25)), 31 + g)
            rgb += np.clip(neb, 0, 1)[..., None] * np.array([34, 14, 58]) + np.clip(-neb, 0, 1)[..., None] * np.array([2, 18, 34])
            rgb -= vieux[..., None] * np.array([10, 9, 14])
            rng = np.random.default_rng(5 + g)
            for _ in range(170):
                a, b, f = int(rng.integers(6, w - 6)), int(rng.integers(6, h - 6)), rng.random() ** 3
                rgb[b, a] += 150 * f + 25
                if f > .6:
                    for q in (1, 2, 3):
                        for da, db in ((q, 0), (-q, 0), (0, q), (0, -q)):
                            rgb[b + db, a + da] += 90 * f / q
        else:
            rgb -= vieux[..., None] * np.array([30, 40, 52])
            # quelques taches de vieillesse
            rng = np.random.default_rng(9 + g)
            for _ in range(5):
                a, b, r = rng.integers(0, w), rng.integers(0, h), rng.integers(14, 60)
                e = np.hypot(xx - a, yy - b) / r
                rgb -= (np.exp(-((e - 1) / .14) ** 2) * 3 + np.clip(1 - e, 0, 1) * 5)[..., None] * np.array([.6, .9, 1.2])
        im.paste(Image.fromarray(np.clip(rgb, 0, 255).astype(np.uint8), "RGB"), (x0 * k, HAUT * k))
    return im


def encres(nom, encre):
    """Le cadre imprime sur chaque page : double filet et volutes dans les coins."""
    f = Forme(L, H)
    for x0, x1 in PAGES:
        a, b, c, d = x0 + 4, HAUT + 4, x1 - 4, BAS - 4
        r = 7
        for e, q in ((0, .55), (2, .3)):
            for p in ([(a + r, b + e), (c - r, b + e)], [(a + r, d - e), (c - r, d - e)], [(a + e, b + r), (a + e, d - r)], [(c - e, b + r), (c - e, d - r)]):
                f.trait(p, q)
        for sx, x in ((1, a), (-1, c)):
            for sy, y in ((1, b), (-1, d)):
                f.trait([(x + sx * u, y + sy * v) for u, v in ((r, 0), (r, 2), (2, r), (0, r))], .5)
                for s in (0, 1):
                    p = courbe((3.4, 3.4), (7, 5), (9, 3.6), (13, 4.4)) + spirale(11.9, 5.9, 1.7, .4, -.8, .9, 40)
                    f.pointe([(x + sx * (v if s else u), y + sy * (u if s else v)) for u, v in p], .9, .35)
                f.rond(x + sx * 2.8, y + sy * 2.8, .95)
        # fleuron du bas, autour du numero de page
        m = (x0 + x1) / 2
        for s in (-1, 1) if nom != "grimoire" or x0 < 100 else ():   # la barre de mana est a droite dans le grimoire
            f.pointe([(m + s * u, BAS - 14 + v) for u, v in courbe((15, 0), (24, -4), (32, 4), (44, 0))], 1, .3)
            f.poly([(m + s * 13, BAS - 14), (m + s * 15, BAS - 15.4), (m + s * 17, BAS - 14), (m + s * 15, BAS - 12.6)])
    if nom == "grimoire":
        # constellations gravees
        for x0, x1 in PAGES:
            cx, cy = (x0 + x1) / 2, (HAUT + BAS) / 2 + 2
            for r, q in ((78, .3), (74, .2), (50, .22)):
                f.d.ellipse([(cx - r) * S, (cy - r) * S, (cx + r) * S, (cy + r) * S], outline=95, width=int(q * S))
            for i in range(36):
                w = i * math.pi / 18
                f.trait([(cx + 74 * math.cos(w), cy + 74 * math.sin(w)), (cx + (78 if i % 3 else 81) * math.cos(w), cy + (78 if i % 3 else 81) * math.sin(w))], .3, 95)
            for i in range(9):
                w, v = i * 2 * math.pi / 9, (i + 4) % 9 * 2 * math.pi / 9
                f.trait([(cx + 50 * math.cos(w), cy + 50 * math.sin(w)), (cx + 50 * math.cos(v), cy + 50 * math.sin(v))], .22, 60)
    return teinter(f.m, encre, 175 if nom != "grimoire" else 200)


# ------------------------------------------------------------------ les pieces detachees
def pieces(planche, nom, cl, mo, so, ge, encre):
    def poser(im, x, y, w, h):
        planche.paste(reduire(im, w, h), (int(x * D), int(y * D)))

    # onglet 30x20 (blanc, a teinter), vers la gauche puis vers la droite
    f = Forme(30, 20).poly([(30, 1), (5, 1), (1.4, 4), (1.4, 16), (5, 19), (30, 19)])
    im = metal(f.m, (255, 255, 255), (214, 214, 214), (120, 120, 120), bord=(20, 14, 12, 255), biseau=.9, contour=.8)
    g = Forme(30, 20).poly([(30, 3), (6, 3), (3.4, 5), (3.4, 15), (6, 17), (30, 17)])
    g.poly([(30, 3.6), (6.3, 3.6), (4, 5.3), (4, 14.7), (6.3, 16.4), (30, 16.4)], 0)
    im.alpha_composite(teinter(g.m, 0x000000, 90))
    poser(im, 400, 0, 30, 20)
    poser(im.transpose(Image.FLIP_LEFT_RIGHT), 432, 0, 30, 20)

    # medaillon 52x52
    f = Forme(52, 52)
    for i in range(16):
        a = i * math.pi / 8
        f.rond(26 + 22.6 * math.cos(a), 26 + 22.6 * math.sin(a), 1.7 if i % 2 else 2.4)
    f.rond(26, 26, 22.6).rond(26, 26, 18, 0)
    im = toile(52, 52)
    fond = Forme(52, 52).rond(26, 26, 19).m
    yy, xx = np.mgrid[0:52 * S, 0:52 * S]
    r = np.clip(np.hypot(xx / S - 26, yy / S - 24) / 20, 0, 1)
    v = (np.array([46, 38, 52]) * (1 - r)[..., None] + np.array([10, 8, 14]) * r[..., None]).astype(np.uint8)
    coeur = Image.fromarray(v, "RGB").convert("RGBA")
    coeur.putalpha(fond)
    im.alpha_composite(coeur)
    im.alpha_composite(metal(f.m, cl, mo, so, biseau=.9, contour=.8))
    f = Forme(52, 52).rond(26, 26, 20.9).rond(26, 26, 20.4, 0)
    im.alpha_composite(teinter(f.m, so[0] << 16 | so[1] << 8 | so[2], 200))
    for a in range(4):
        gemme(im, 26 + 22.6 * math.cos(a * math.pi / 2), 26 + 22.6 * math.sin(a * math.pi / 2), 2.4, ge)
    poser(im, 400, 24, 52, 52)

    # case 24x24 (roue des sorts)
    im = toile(24, 24)
    f = Forme(24, 24).poly([(4, 1), (20, 1), (23, 4), (23, 20), (20, 23), (4, 23), (1, 20), (1, 4)])
    f.poly([(5, 3), (19, 3), (21, 5), (21, 19), (19, 21), (5, 21), (3, 19), (3, 5)], 0)
    fond = Forme(24, 24).poly([(4, 2), (20, 2), (22, 4), (22, 20), (20, 22), (4, 22), (2, 20), (2, 4)])
    im.alpha_composite(teinter(fond.m, 0x0E0B16))
    im.alpha_composite(metal(f.m, cl, mo, so, biseau=.6, contour=.6))
    poser(im, 456, 24, 24, 24)

    # gemmes de rang 12x12 : bronze, argent, or, amethyste
    for i, (c, n) in enumerate(((0xC07A46, 1), (0xB9C6D8, 2), (0xF2BE3A, 3), (0xB45CFF, 4))):
        im = toile(12, 12)
        gemme(im, 6, 6, 4.4, c)
        poser(im, 456 + (i % 4) * 13, 52, 12, 12)

    # fleuron 100x12 (blanc, a teinter)
    f = Forme(100, 12)
    f.poly([(50, 1.6), (54.4, 6), (50, 10.4), (45.6, 6)]).poly([(50, 4), (52, 6), (50, 8), (48, 6)], 0)
    for s in (-1, 1):
        f.pointe([(50 + s * a, b) for a, b in courbe((6, 6), (14, .6), (20, 11), (29, 6)) + courbe((29, 6), (36, 4), (42, 6), (49, 6))], 1.5, .25)
        f.pointe([(50 + s * a, b) for a, b in courbe((12, 5), (17, 1), (21, 2.4), (20, 4.4))], 1, .5)
        f.pointe([(50 + s * a, b) for a, b in courbe((19, 7.4), (24, 11), (29, 9.6), (27, 7.8))], 1, .5)
    poser(teinter(f.m, 0xFFFFFF), 400, 80, 100, 12)

    # grand cercle runique 100x100 (blanc, a teinter)
    f = Forme(100, 100)
    for r, e in ((49, .9), (45.6, .35), (38, .35), (36.6, .8), (20, .5)):
        f.rond(50, 50, r)
        f.rond(50, 50, r - e, 0)
    for q in range(3):
        p = [(50 + 36.4 * math.cos(k * math.pi / 2 + q * math.pi / 6), 50 + 36.4 * math.sin(k * math.pi / 2 + q * math.pi / 6)) for k in range(4)]
        f.trait(p + [p[0]], .4)
    f.rond(50, 50, 19.4, 0)
    f.d.ellipse([(50 - 19.8) * S, (50 - 19.8) * S, (50 + 19.8) * S, (50 + 19.8) * S], outline=255, width=int(.5 * S))
    runes = (((0, -3), (0, 3)), ((-1.4, -3), (1.4, 0), (-1.4, 3)), ((-1.5, 3), (0, -3), (1.5, 3)), ((-1.4, -3), (-1.4, 3), (1.4, -1), (-1.4, -1)),
             ((-1.5, -3), (1.5, 3)), ((1.4, -3), (-1.4, -1), (1.4, 1), (-1.4, 3)), ((-1.4, 3), (-1.4, -3), (1.4, 3), (1.4, -3)))
    for i in range(28):
        a = i * 2 * math.pi / 28
        cx, cy, ca, sa = 50 + 41.8 * math.cos(a), 50 + 41.8 * math.sin(a), math.cos(a + math.pi / 2), math.sin(a + math.pi / 2)
        if i % 7 == 0:
            f.poly([(50 + r * math.cos(a + w), 50 + r * math.sin(a + w)) for r, w in ((45, 0), (41.8, .05), (38.6, 0), (41.8, -.05))])
        else:
            f.trait([(cx + .8 * (u * ca - v * sa), cy + .8 * (u * sa + v * ca)) for u, v in runes[i % 7]], .55)
    poser(teinter(f.m, 0xFFFFFF), 400, 96, 100, 100)

    # encadre de lettrine 26x26 (blanc, a teinter)
    f = Forme(26, 26).rect(0, 0, 26, 26).rect(1, 1, 25, 25, 0).rect(2, 2, 24, 24).rect(2.5, 2.5, 23.5, 23.5, 0)
    for sx, x in ((1, 2.5), (-1, 23.5)):
        for sy, y in ((1, 2.5), (-1, 23.5)):
            for s in (0, 1):
                p = courbe((0, 0), (5, 1), (8, 1), (8, 4)) + spirale(6.4, 4, 1.6, .4, 0, .9, 30)
                f.pointe([(x + sx * (v if s else u), y + sy * (u if s else v)) for u, v in p], .8, .5)
    poser(teinter(f.m, 0xFFFFFF), 400, 200, 26, 26)

    # fleche de page 16x12 (blanche, vers la droite puis vers la gauche)
    f = Forme(16, 12).pointe(courbe((1, 6), (4, 4.6), (7, 6.8), (10, 6)), .6, 1.6).poly([(8.6, 1.4), (15, 6), (8.6, 10.6), (10.4, 6)])
    im = teinter(f.m, 0xFFFFFF)
    poser(im, 430, 200, 16, 12)
    poser(im.transpose(Image.FLIP_LEFT_RIGHT), 448, 200, 16, 12)

    # loupe, maison, signet, etoile 12x12 (blancs)
    a = Forme(12, 12).rond(4.8, 4.8, 3.9).rond(4.8, 4.8, 2.6, 0).trait([(7.6, 7.6), (10.6, 10.6)], 1.7)
    b = Forme(12, 12).poly([(6, .8), (11.6, 6), (10, 6), (10, 11), (7.3, 11), (7.3, 7.6), (4.7, 7.6), (4.7, 11), (2, 11), (2, 6), (.4, 6)])
    c = Forme(12, 12).poly([(3, .8), (9, .8), (9, 11), (6, 8.4), (3, 11)])
    e = Forme(12, 12).poly([(6 + (5.6 if k % 2 == 0 else 2) * math.sin(k * math.pi / 4), 6 - (5.6 if k % 2 == 0 else 2) * math.cos(k * math.pi / 4)) for k in range(8)])
    for i, g in enumerate((a, b, c, e)):
        poser(teinter(g.m, 0xFFFFFF), 430 + i * 14, 214, 12, 12)


def fabriquer(nom):
    cuir, cl, mo, so, ge, papier, encre, ruban = LIVRES[nom]
    cl, mo, so = hexa(cl), hexa(mo), hexa(so)
    im = couverture(nom, cuir, cl, mo, so, ge)
    im.alpha_composite(pages(nom, papier, encre).resize(im.size, Image.BILINEAR))
    im.alpha_composite(encres(nom, encre))
    # la reliure entre les pages
    g = Forme(L, H)
    g.rect(PAGES[0][1], HAUT, PAGES[1][0], BAS + 3)
    im.alpha_composite(teinter(g.m, 0x0C0807, 230))
    # le signet de soie qui sort en bas
    f = Forme(L, H).poly([(214, BAS - 1), (224, BAS - 1), (224, H - .5), (219, H - 4.5), (214, H - .5)])
    r = hexa(ruban)
    im.alpha_composite(metal(f.m, tuple(min(255, v + 60) for v in r[:3]), r, tuple(v // 2 for v in r[:3]), biseau=1.2, contour=.6))
    # metal
    im.alpha_composite(metal(ImageChops.lighter(coins(nom), fermoirs()), cl, mo, so, biseau=1, contour=.9))
    for x in (10.5, L - 10.5):
        for y in (10.5, H - 10.5):
            gemme(im, x, y, 4, ge, nom != "cuisine")
    for y in (9.6, H - 9.6):
        gemme(im, L / 2, y, 3.8, ge, nom != "cuisine")
    planche = Image.new("RGBA", (512 * D, 256 * D), (0, 0, 0, 0))
    planche.paste(reduire(im, L, H), (0, 0))
    pieces(planche, nom, cl, mo, so, ge, encre)
    os.makedirs(DOSSIER, exist_ok=True)
    planche.save(DOSSIER + nom + ".png")
    print(DOSSIER + nom + ".png")


if __name__ == "__main__":
    for n in sys.argv[1:] or LIVRES:
        fabriquer(n)
