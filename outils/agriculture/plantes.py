"""Dessin des stades de croissance de chaque plante (textures 16x16 de blocs)."""
import math
import random
from pixel import Toile, ramp, ellipse, mix, hx

# --- verts communs -------------------------------------------------------
VERT = ramp('#4f9a2c')        # vert feuille franc
VERT_JEUNE = ramp('#78c23a')  # pousse tendre
VERT_FONCE = ramp('#2f6e2a')  # vert sombre (ortie, belladone)
VERT_GRIS = ramp('#7f9a6a')   # vert gris (sauge, lavande)
VERT_BLEU = ramp('#4f8f7a')   # vert bleute (lys, fleur de lune)
TIGE = ramp('#5a8a2a')
SOL = ramp('#5b3b22')


def toile():
    return Toile()


def tige(t, x0, h, courbe=0.0, rp=TIGE, y0=15, ton=2):
    """Tige verticale de hauteur h depuis le sol ; courbe = decalage horizontal du sommet."""
    pts = []
    for i in range(h):
        f = i / max(1, h - 1)
        x = x0 + courbe * (f ** 1.6)
        pts.append((round(x), y0 - i))
    for i, (x, y) in enumerate(pts):
        t.put(x, y, rp[ton] if i % 4 != 3 else rp[ton - 1])
    return pts


def feuille(t, x, y, d, n, rp, monte=0.6, epais=True):
    """Feuille en diagonale partant de (x, y) vers la direction d (-1 / +1), longueur n."""
    pts = []
    for i in range(1, n + 1):
        px = x + d * i
        py = y - round(i * monte)
        pts.append((px, py))
    for i, (px, py) in enumerate(pts):
        bout = i == len(pts) - 1
        t.put(px, py, rp[3] if not bout else rp[2])
        if epais and 0 < i < len(pts) - 1:
            t.put(px, py + 1, rp[1])
    return pts


# Tampons de feuilles (orientees vers la droite ; d=-1 les retourne). '#' = pixel, l'ombrage est automatique.
TAMPONS = {
    'petite': [".#", "##"],
    'moyenne': ["..##", ".###", "##.."],
    'grande': ["...##", "..###", ".####", "###..", "#...."],
    'ronde': [".##.", "####", ".##."],
    'ovale': [".###", "####", "###."],
    'tombante': ["##..", ".###", "...#"],
    'dentelee': ["..#.#", ".####", "####.", "#.#.."],
}


def tampon(t, x, y, nom, d, rp, contour=False):
    """Pose un tampon de feuille dont le coin bas-gauche (point d'attache) est en (x, y)."""
    lignes = TAMPONS[nom]
    h = len(lignes)
    pts = []
    for j, l in enumerate(lignes):
        for i, ch in enumerate(l):
            if ch == '#':
                pts.append((x + d * i, y - (h - 1) + j))
    t.forme(pts, rp, contour=contour)
    return pts


def lame(t, x0, h, courbe, rp, y0=15):
    """Lame d'herbe (cereales, riz, gingembre) : fine, courbee, plus claire en haut."""
    pts = []
    for i in range(h):
        f = i / max(1, h - 1)
        pts.append((round(x0 + courbe * f * f), y0 - i))
    for i, (x, y) in enumerate(pts):
        f = i / max(1, len(pts) - 1)
        t.put(x, y, rp[1] if f < 0.3 else (rp[2] if f < 0.75 else rp[3]))
    return pts


def pousse(t, x=7, rp=VERT_JEUNE, h=3):
    """Stade 0 generique : petite pousse a deux cotyledons."""
    for i in range(h):
        t.put(x, 15 - i, rp[1] if i == 0 else rp[2])
    top = 15 - h + 1
    t.put(x - 1, top - 1, rp[3])
    t.put(x - 2, top - 1, rp[2])
    t.put(x + 1, top - 1, rp[3])
    t.put(x + 2, top - 2, rp[2])
    t.put(x - 1, top, rp[1])
    t.put(x + 1, top, rp[1])


def fruit_rond(t, cx, cy, r, rp, reflet=True):
    s = ellipse(cx, cy, r, r)
    t.forme(s, rp)
    if reflet:
        t.put(round(cx - r * 0.45), round(cy - r * 0.45), rp[4])


# =========================================================================
# NOUVELLES PLANTES
# =========================================================================

def avoine(s):
    """Avoine doree : touffe de lames, puis tiges hautes avec epillets pendants dores."""
    t = toile()
    if s == 0:
        for x, h, c in ((5, 3, -1), (7, 4, 0.5), (9, 3, 1), (11, 2, 1)):
            lame(t, x, h, c, VERT_JEUNE)
        return t
    vert = VERT_JEUNE if s < 3 else ramp('#a3a84a')
    hauteurs = {1: (5, 7, 6, 5), 2: (9, 11, 10, 9), 3: (12, 14, 13, 12)}[s]
    xs = (2, 6, 10, 14)
    for x, h, c in zip(xs, hauteurs, (-1, 1, -1, 1)):
        lame(t, x, h, 0, vert)
        tampon(t, x, 14, 'petite', -c, vert)
        if h > 6:
            tampon(t, x, 15 - h // 2, 'tombante', c, vert)
    if s >= 2:
        or_ = ramp('#e2b44a') if s == 3 else ramp('#b5c45a')
        for x, h in zip(xs, hauteurs):
            top = 15 - h + 1
            n = 3 if s == 3 else 2
            for k in range(n):
                y = top + 1 + k * 2
                t.put(x - 1, y, or_[3]); t.put(x - 1, y + 1, or_[1])
                t.put(x + 1, y + 1, or_[3]); t.put(x + 1, y + 2, or_[1])
            t.put(x, top, or_[2]); t.put(x, top - 1, or_[4] if s == 3 else or_[3])
    return t


def tomate(s):
    """Tomate rubis : plant buissonnant, fleurs jaunes puis tomates rouges brillantes."""
    t = toile()
    if s == 0:
        pousse(t, 5, VERT_JEUNE, 3)
        pousse(t, 11, VERT_JEUNE, 2)
        return t
    h = {1: 7, 2: 12, 3: 13}[s]
    for x, c in ((3, -0.5), (8, 0), (13, 0.5)):
        p = tige(t, x, h - abs(x - 8) // 3, c, TIGE)
        for i in range(2, len(p) - 1, 3):
            d = -1 if (i // 3) % 2 else 1
            tampon(t, p[i][0] + d, p[i][1], 'moyenne' if s > 1 else 'petite', d, VERT)
    if s == 2:
        jaune = ramp('#f2d23a')
        for (x, y) in ((3, 7), (9, 4), (13, 8), (6, 10)):
            t.forme([(x, y), (x + 1, y), (x, y + 1)], jaune)
    if s == 3:
        rouge = ramp('#e0342a', ecart=0.22)
        for (x, y, r) in ((3, 9, 1.3), (7, 5, 1.3), (11, 9, 1.5), (13, 4, 1.1), (7, 12, 1.2)):
            fruit_rond(t, x, y, r, rouge)
            t.put(x, y - round(r) - 1, VERT[3])
    return t


def lavande(s):
    """Lavande : touffe gris-vert, puis epis violets."""
    t = toile()
    if s == 0:
        for x, h, c in ((6, 3, -1), (8, 4, 0), (10, 3, 1)):
            lame(t, x, h, c, VERT_GRIS)
        return t
    h = {1: 6, 2: 11, 3: 13}[s]
    xs = (1, 4, 7, 10, 13)
    for i, x in enumerate(xs):
        hh = h - (i % 2) * 2
        c = (-1, 1)[i % 2] * 0.6
        p = lame(t, x, hh, c, VERT_GRIS)
        tampon(t, x, 14, 'petite', -1 if i % 2 else 1, VERT_GRIS)
        if s >= 2:
            vi = ramp('#8b5fd0', ecart=0.22) if s == 3 else ramp('#9a90b4')
            n = 6 if s == 3 else 3
            for k in range(n):
                x2, y2 = p[-1 - k]
                t.put(x2, y2, vi[3] if k % 2 == 0 else vi[2])
                if s == 3 and k % 2 == 1:
                    t.put(x2 + (1 if k % 4 == 1 else -1), y2, vi[1])
            if s == 3:
                t.put(p[-1][0], p[-1][1] - 1, vi[4])
    return t


def piment(s):
    """Piment de braise : petit plant sombre, piments qui passent du vert au rouge braise."""
    t = toile()
    if s == 0:
        pousse(t, 8, VERT_JEUNE, 3)
        return t
    h = {1: 7, 2: 10, 3: 11}[s]
    for x, c in ((4, -1), (8, 0), (12, 1)):
        p = tige(t, x, h - abs(x - 8) // 3, c, ramp('#4a6e22'))
        for i in range(2, len(p) - 1, 3):
            d = -1 if (i // 3) % 2 else 1
            tampon(t, p[i][0] + d, p[i][1], 'moyenne' if s > 1 else 'petite', d, VERT_FONCE if s < 3 else VERT)
    if s >= 2:
        col = ramp('#5da12f') if s == 2 else ramp('#ea3d1a', ecart=0.22)
        pos = ((2, 7), (6, 4), (10, 8), (13, 5), (6, 10)) if s == 3 else ((3, 8), (10, 7), (12, 4))
        for (x, y) in pos:
            t.put(x, y - 1, VERT[3])
            t.forme([(x, y), (x + 1, y), (x, y + 1), (x + 1, y + 1), (x, y + 2), (x + 1, y + 3)], col)
            if s == 3:
                t.put(x, y, col[4])
    return t


def courge(s):
    """Courge lanterne : vigne rampante, grandes feuilles, courge orange qui brille de l'interieur."""
    t = toile()
    vrille = ramp('#5f9a33')
    if s == 0:
        pousse(t, 7, VERT_JEUNE, 2)
        return t
    t.ligne([(0, 14), (4, 13), (8, 14), (12, 13), (15, 14)], vrille[2])
    if s == 1:
        tampon(t, 3, 13, 'grande', 1, VERT)
        tampon(t, 12, 13, 'moyenne', -1, VERT)
        return t
    tampon(t, 0, 13, 'grande', 1, VERT)
    tampon(t, 15, 13, 'grande', -1, VERT)
    if s == 2:
        tampon(t, 5, 11, 'moyenne', 1, VERT)
        fl = ramp('#f2b638')
        t.forme([(8, 7), (7, 8), (8, 8), (9, 8), (8, 9)], fl)
        t.ligne([(8, 13), (8, 10)], vrille[2])
        fruit_rond(t, 11, 12, 1.4, ramp('#a3b54a'))
    if s == 3:
        orange = ramp('#ff9226', ecart=0.22)
        c = ellipse(8, 11, 4.5, 3.5)
        t.forme(c, orange)
        for y in range(8, 15):
            for x in (5, 11):
                if (x, y) in set(c):
                    t.put(x, y, orange[1])
        lueur = ramp('#ffe066')
        t.forme([(7, 11), (8, 11), (9, 11), (8, 12), (8, 10)], lueur)
        t.put(8, 11, (255, 250, 200))
        t.put(8, 7, vrille[1]); t.put(8, 6, vrille[2]); t.put(9, 5, vrille[3])
        tampon(t, 9, 6, 'moyenne', 1, VERT)
    return t


def sauge(s):
    """Sauge d'argent : feuilles ovales argentees, epis de fleurs bleu pale."""
    t = toile()
    ARG = ramp('#a2bba8', ecart=0.15)
    if s == 0:
        pousse(t, 7, ARG, 3)
        return t
    h = {1: 6, 2: 10, 3: 13}[s]
    for x, c in ((3, -0.5), (8, 0), (13, 0.5)):
        p = tige(t, x, h - (2 if x != 8 else 0), c, ramp('#6f8a60'))
        for i in range(1, len(p) - 2, 3):
            d = 1 if (i // 3 + x) % 2 else -1
            tampon(t, p[i][0] + d, p[i][1], 'ovale' if s > 1 else 'petite', d, ARG)
        if s == 3:
            bl = ramp('#8fb2ff', ecart=0.2)
            x2, y2 = p[-1]
            t.forme([(x2, y2 - 1), (x2 - 1, y2), (x2, y2), (x2 + 1, y2), (x2, y2 + 1), (x2 - 1, y2 + 2), (x2 + 1, y2 + 2)], bl)
    return t


def belladone(s):
    """Belladone : plante sombre, fleurs en cloche violet-brun, baies noires luisantes."""
    t = toile()
    if s == 0:
        pousse(t, 8, VERT_FONCE, 3)
        return t
    h = {1: 7, 2: 11, 3: 13}[s]
    for x, c in ((3, -0.5), (8, 0), (13, 0.5)):
        p = tige(t, x, h - abs(x - 8) // 3, c, ramp('#5a4038'))
        for i in range(2, len(p) - 1, 3):
            d = -1 if (i // 3) % 2 else 1
            tampon(t, p[i][0] + d, p[i][1], 'ovale' if s > 1 else 'petite', d, VERT_FONCE)
    if s == 2:
        cl = ramp('#8a4a7e')
        for (x, y) in ((3, 4), (8, 2), (13, 5)):
            t.forme([(x, y), (x - 1, y + 1), (x, y + 1), (x + 1, y + 1)], cl)
    if s == 3:
        noir = ramp('#3d2c52', ecart=0.32)
        for (x, y) in ((2, 6), (7, 2), (12, 4), (10, 9), (4, 11)):
            t.put(x, y - 1, VERT_FONCE[3])
            t.forme([(x, y), (x + 1, y), (x, y + 1), (x + 1, y + 1)], noir)
            t.put(x, y, (200, 190, 230))
    return t


def lys_givre(s):
    """Lys de givre : feuilles bleu-vert fines, fleur en trompette blanc-cyan cristalline."""
    t = toile()
    if s == 0:
        for x, h, c in ((7, 3, -1), (9, 4, 1)):
            lame(t, x, h, c, VERT_BLEU)
        return t
    h = {1: 6, 2: 9, 3: 10}[s]
    for x, hh, c in ((3, h - 3, -2), (13, h - 3, 2), (5, h - 4, -1), (11, h - 4, 1)):
        lame(t, x, max(3, hh), c, VERT_BLEU)
    p = tige(t, 8, h, 0, ramp('#4f7f6a'))
    tampon(t, 7, 13, 'moyenne', -1, VERT_BLEU)
    tampon(t, 9, 12, 'moyenne', 1, VERT_BLEU)
    if s >= 2:
        x, y = p[-1]
        if s == 2:
            t.forme([(x, y - 1), (x, y - 2), (x - 1, y - 1)], ramp('#bfe9ff'))
        else:
            gl = ramp('#d6f3ff', ecart=0.14)
            pet = [(x, y - 1), (x - 1, y - 2), (x, y - 2), (x + 1, y - 2), (x - 2, y - 3), (x + 2, y - 3), (x - 1, y - 3), (x + 1, y - 3),
                   (x - 3, y - 4), (x + 3, y - 4), (x - 2, y - 4), (x + 2, y - 4), (x, y - 4), (x, y - 5), (x - 3, y - 5), (x + 3, y - 5)]
            t.forme(pet, gl)
            c = ramp('#5cc2ff')
            t.put(x, y - 3, c[2]); t.put(x, y - 2, c[3])
            for (a, b) in ((x - 5, y - 6), (x + 5, y - 3), (x + 4, y - 7), (x - 5, y - 1)):
                t.put(a, b, (225, 248, 255))
    return t


def orchidee(s):
    """Orchidee arcanique : larges feuilles en eventail, fleurs violettes lumineuses a coeur turquoise."""
    t = toile()
    F = ramp('#3f7a5a')
    if s == 0:
        pousse(t, 8, F, 2)
        return t
    tampon(t, 7, 14, 'grande', -1, F)
    tampon(t, 9, 14, 'grande', 1, F)
    if s == 1:
        return t
    T = ramp('#4a6a3a')
    t.ligne([(8, 14), (8, 7), (7, 5)], T[2])
    t.ligne([(8, 12), (5, 10), (3, 10)], T[2])
    t.ligne([(8, 11), (11, 9), (12, 9)], T[2])
    vi = ramp('#b45cff', ecart=0.22)
    tq = ramp('#45e0d0')
    fleurs = ((3, 8), (12, 7), (7, 3)) if s == 3 else ((3, 8), (12, 7))
    for (x, y) in fleurs:
        if s == 2:
            t.forme([(x, y), (x, y - 1)], vi)
            continue
        motif = ["#...#", "##.##", ".#o#.", "#####", ".#.#."]
        pet = [(x - 2 + i, y - 2 + j) for j, l in enumerate(motif) for i, ch in enumerate(l) if ch != '.']
        t.forme(pet, vi)
        t.put(x, y, tq[4]); t.put(x, y + 1, tq[3])
    return t


def rose_dragon(s):
    """Rose-dragon : tige epineuse rouge sombre, feuilles bronze, fleur ecarlate a coeur de braise."""
    t = toile()
    T = ramp('#6a2e24')
    F = ramp('#5f6e2c')
    if s == 0:
        pousse(t, 8, ramp('#6a7a2a'), 3)
        return t
    h = {1: 7, 2: 11, 3: 12}[s]
    for x, c, hh in ((4, -0.5, h - 3), (8, 0, h), (12, 0.5, h - 2)):
        p = tige(t, x, hh, c, T)
        for i in range(1, len(p) - 1, 2):
            t.put(p[i][0] + (1 if i % 4 == 1 else -1), p[i][1], T[4])
        for i in range(2, len(p) - 2, 4):
            d = 1 if i % 8 == 2 else -1
            tampon(t, p[i][0] + d, p[i][1], 'moyenne', d, F)
        if (s >= 2 and x == 8) or s == 3:
            x2, y2 = p[-1]
            rouge = ramp('#d42628', ecart=0.22)
            if s == 2:
                t.forme([(x2, y2 - 1), (x2, y2 - 2)], rouge)
            else:
                grand = x == 8
                fl = ellipse(x2, y2 - 2, 2.0 if grand else 1.4, 1.7 if grand else 1.2)
                t.forme(fl, rouge)
                t.put(x2, y2 - 2, ramp('#ffb03a')[3])
                if grand:
                    t.put(x2 - 1, y2 - 3, rouge[4]); t.put(x2 + 1, y2 - 1, rouge[0]); t.put(x2 + 1, y2 - 3, rouge[1])
    return t


NOUVELLES = {
    'avoine': avoine, 'tomate': tomate, 'lavande': lavande, 'piment': piment, 'courge': courge,
    'sauge': sauge, 'belladone': belladone, 'lys_givre': lys_givre, 'orchidee': orchidee, 'rose_dragon': rose_dragon,
}


# =========================================================================
# PLANTES DEJA PRESENTES (redessinees, memes blocs)
# =========================================================================

def ortie(s):
    """Ortie : tiges droites, feuilles dentelees vert sombre, chatons pendants a maturite. 3 stades."""
    t = toile()
    if s == 0:
        pousse(t, 6, VERT_FONCE, 3)
        pousse(t, 11, VERT_FONCE, 2)
        return t
    h = 9 if s == 1 else 14
    for x, hh in ((3, h - 2), (8, h), (13, h - 1)):
        p = tige(t, x, hh, 0, ramp('#3f6a2a'))
        for i in range(2, len(p) - 1, 3):
            for d in (-1, 1):
                tampon(t, p[i][0] + d, p[i][1], 'dentelee' if s == 2 and i < len(p) - 3 else 'petite', d, VERT_FONCE)
        t.put(p[-1][0], p[-1][1] - 1, VERT_FONCE[3])
        if s == 2:
            ch = ramp('#a8b86a')
            for i in range(4, len(p) - 1, 3):
                t.put(p[i][0] - 1, p[i][1] + 1, ch[3])
                t.put(p[i][0] - 1, p[i][1] + 2, ch[2])
    return t


def mandragore(s):
    """Mandragore : rosette de larges feuilles fripees, puis fleurs violettes en cloche et sommet de racine visible."""
    t = toile()
    F = ramp('#4f8a3a')
    if s == 0:
        pousse(t, 8, F, 2)
        return t
    if s == 1:
        tampon(t, 7, 14, 'moyenne', -1, F)
        tampon(t, 9, 14, 'moyenne', 1, F)
        tampon(t, 8, 13, 'petite', 1, F)
        return t
    # racine qui depasse du sol (tete de la mandragore)
    peau = ramp('#b58a5a')
    t.forme(ellipse(8, 14, 2.6, 1.6), peau)
    t.put(7, 14, ramp('#3a2418')[1]); t.put(9, 14, ramp('#3a2418')[1])
    tampon(t, 7, 12, 'grande', -1, F)
    tampon(t, 9, 12, 'grande', 1, F)
    tampon(t, 7, 10, 'moyenne', -1, F)
    tampon(t, 9, 9, 'moyenne', 1, F)
    t.ligne([(8, 12), (8, 5)], ramp('#4a6a2a')[2])
    vi = ramp('#8a5ac8')
    for (x, y) in ((8, 4), (5, 6), (11, 5)):
        t.forme([(x, y), (x - 1, y + 1), (x, y + 1), (x + 1, y + 1)], vi)
    return t


def chevrefeuille(s):
    """Chevrefeuille : liane qui s'enroule sur un tuteur, fleurs en tube creme et rose. 3 stades."""
    t = toile()
    bois = ramp('#8a6a44')
    V = ramp('#5d9a3a')
    if s == 0:
        pousse(t, 8, VERT_JEUNE, 3)
        return t
    h = 8 if s == 1 else 14
    # liane en zigzag
    pts = []
    for i in range(h):
        x = 8 + round(2.2 * math.sin(i * 0.9))
        pts.append((x, 15 - i))
    for i, (x, y) in enumerate(pts):
        t.put(x, y, bois[2] if i % 3 else bois[1])
    pts2 = [(4 + round(1.5 * math.sin(i * 1.1 + 1)), 15 - i) for i in range(h - 3)]
    pts3 = [(12 + round(1.5 * math.sin(i * 1.1 + 2)), 15 - i) for i in range(h - 2)]
    for pp in (pts2, pts3):
        for i, (x, y) in enumerate(pp):
            t.put(x, y, bois[2])
    for pp in (pts, pts2, pts3):
        for i in range(2, len(pp), 3):
            d = 1 if i % 2 else -1
            tampon(t, pp[i][0] + d, pp[i][1], 'ovale' if s == 2 else 'petite', d, V)
    if s == 2:
        creme = ramp('#f5e6b0')
        rose = ramp('#f08aa8')
        for (x, y, c) in ((8, 2, creme), (4, 5, rose), (12, 4, creme), (10, 8, rose), (5, 9, creme), (13, 10, rose)):
            t.forme([(x, y), (x + 1, y - 1), (x - 1, y - 1), (x, y + 1)], c)
            t.put(x, y + 1, ramp('#f2c04a')[3])
    return t


def fleur_lune(s):
    """Fleur de lune : tige noire bleutee, feuilles argentees, fleur en croissant de lune blanc qui luit. 3 stades."""
    t = toile()
    N = ramp('#2c2f4a')
    A = ramp('#8a9ab8', ecart=0.16)
    if s == 0:
        pousse(t, 8, A, 3)
        return t
    h = 7 if s == 1 else 9
    p = tige(t, 8, h, 0, N)
    tampon(t, 7, 14, 'moyenne', -1, A)
    tampon(t, 9, 13, 'moyenne', 1, A)
    if s == 1:
        t.forme([(8, 8), (7, 8), (8, 7)], ramp('#d8e0f0'))
        return t
    tampon(t, 7, 11, 'petite', -1, A)
    x, y = p[-1]
    lune = ramp('#eef2ff', ecart=0.12)
    disque = set(ellipse(x, y - 3, 3.2, 3.2))
    creux = set(ellipse(x + 2, y - 4, 2.6, 2.6))
    t.forme(list(disque - creux), lune)
    t.put(x - 2, y - 5, (255, 255, 255))
    for (a, b) in ((x + 4, y - 7), (x + 5, y - 2), (x - 5, y - 6)):
        t.put(a, b, ramp('#c9d6ff')[3])
    return t


def fleur_etoile(s):
    """Fleur d'etoile : buisson bleu nuit constelle de points, etoile blanche a cinq branches au sommet. 3 stades."""
    t = toile()
    B = ramp('#2e2a6a', ecart=0.25)
    if s == 0:
        t.forme(ellipse(8, 14, 2, 1.2), B)
        return t
    if s == 1:
        t.forme(ellipse(8, 13, 4, 2.4), B)
        t.put(7, 12, (220, 220, 255))
        return t
    t.forme(ellipse(8, 12, 5.5, 3.5), B)
    for (a, b) in ((5, 11), (10, 10), (7, 14), (12, 13), (4, 13)):
        t.put(a, b, (210, 215, 255))
    t.ligne([(8, 9), (8, 6)], B[1])
    et = ramp('#fff8d8', ecart=0.12)
    x, y = 8, 3
    t.forme([(x, y - 2), (x, y - 1), (x - 1, y), (x, y), (x + 1, y), (x - 2, y), (x + 2, y), (x - 3, y), (x + 3, y), (x - 1, y + 1),
             (x + 1, y + 1), (x - 2, y + 2), (x + 2, y + 2)], et)
    t.put(x, y, ramp('#ffd84a')[3])
    return t


def gingembre(s):
    """Gingembre : tiges en roseau avec feuilles alternes, rhizome visible au pied a maturite. 3 stades."""
    t = toile()
    V = ramp('#4f9a3c')
    if s == 0:
        for x, h, c in ((7, 3, -1), (9, 3, 1)):
            lame(t, x, h, c, VERT_JEUNE)
        return t
    h = 8 if s == 1 else 13
    for x, c in ((3, -1), (8, 0), (13, 1)):
        p = lame(t, x, h - abs(x - 8) // 3, c * 0.5, V)
        for i in range(2, len(p) - 1, 2):
            d = 1 if i % 4 == 2 else -1
            tampon(t, p[i][0] + d, p[i][1], 'tombante', d, V)
    if s == 2:
        r = ramp('#d9b070')
        t.forme([(5, 15), (6, 15), (7, 14), (8, 15), (9, 15), (10, 14), (11, 15)], r)
        t.put(7, 14, ramp('#e87a9a')[3])
    return t


def menthe(s):
    """Menthe : tiges carrees, feuilles opposees vert vif, epis lilas. 2 stades."""
    t = toile()
    V = ramp('#4fc04a', ecart=0.2)
    if s == 0:
        pousse(t, 5, V, 3)
        pousse(t, 11, V, 4)
        return t
    for x, hh in ((3, 9), (8, 12), (13, 10)):
        p = tige(t, x, hh, 0, ramp('#4a8a3a'))
        for i in range(2, len(p) - 1, 3):
            d = 1 if (i // 3 + x) % 2 else -1
            tampon(t, p[i][0] + d, p[i][1], 'ovale', d, V)
            t.put(p[i][0] - d, p[i][1] - 1, V[3])
        li = ramp('#c9a8e8')
        x2, y2 = p[-1]
        t.forme([(x2, y2 - 1), (x2, y2), (x2 - 1, y2 + 1), (x2 + 1, y2 + 1)], li)
    return t


def picenli(s):
    """Pissenlit : rosette de feuilles dentelees, puis fleurs jaunes ebouriffees et un bouton, puis boules de graines a aigrettes. 3 stades."""
    t = toile()
    V = ramp('#4f9a34', ecart=0.22)
    F = ramp('#6aa84a')
    # rosette : quatre feuilles couchees, en dents de lion
    for pts in (((7, 15), (5, 13), (2, 12), (0, 13)), ((8, 15), (10, 13), (13, 12), (15, 13)), ((7, 15), (6, 13), (4, 10)), ((8, 15), (9, 13), (11, 10))):
        l = t.ligne(pts, lambda i, n: V[1 if i < n / 3 else 2 if i < 2 * n / 3 else 3])
        for k, (x, y) in enumerate(l[1:-1]):
            if k % 2 == 0:
                t.put(x, y + 1, V[1])
            elif y - 1 > 8:
                t.put(x, y - 1, V[3])
    if s == 0:
        t.put(7, 13, V[3]); t.put(8, 12, V[4]); t.put(8, 13, V[2]); t.put(7, 14, V[2])
        return t
    t.ligne([(8, 14), (8, 6)], lambda i, n: F[2 if i % 3 else 3])
    t.ligne([(6, 14), (4, 9)], F[2])
    if s == 1:
        J = ramp('#ffc81e', ecart=0.16)
        for (x, y, r) in ((8, 4, 3), (4, 8, 2)):
            t.forme(ellipse(x, y, r, r - 0.6), J)
            for dx in range(-r, r + 1, 2):  # petales ebouriffes
                t.put(x + dx, y - r + (abs(dx) + 1) // 2, J[4])
                t.put(x + dx, y + r - 1 - abs(dx) // 2, J[1])
            t.put(x, y, J[0]); t.put(x - 1, y, J[1]); t.put(x, y - 1, J[4])
            t.put(x, y + r, F[1])
        t.ligne([(10, 14), (12, 10)], F[2])  # un bouton encore ferme
        t.forme([(12, 9), (12, 8), (13, 9)], F)
        t.put(12, 7, J[3])
        return t
    B = ramp('#e8ecec', ecart=0.12)
    G = ramp('#8a7448')
    for (x, y, r) in ((8, 4, 4), (4, 8, 3)):
        for (a, b) in ellipse(x, y, r, r):
            d = max(abs(a - x), abs(b - y))
            if (a + b) % 2 == 0 or d < r - 1:  # aigrettes : le bord est en pointilles
                t.put(a, b, B[4 if b < y else 3 if d else 2])
        for dx, dy in ((0, 0), (1, 0), (0, 1), (-1, 0), (0, -1)):
            t.put(x + dx, y + dy, G[2 if dx or dy else 1])
    for (x, y) in ((13, 5), (15, 2)):  # deux graines qui s'envolent
        t.put(x, y, B[4]); t.put(x - 1, y - 1, B[3]); t.put(x, y + 1, G[2])
    return t


def plante_dragon(s):
    """Plante du dragon : tiges noires en forme de cornes, coeur rouge rubis qui brille. 2 stades."""
    t = toile()
    N = ramp('#2a1e2a', ecart=0.3)
    R = ramp('#d0201e', ecart=0.25)
    if s == 0:
        t.ligne([(7, 15), (6, 12), (5, 10)], N[2])
        t.ligne([(9, 15), (10, 12), (11, 10)], N[2])
        t.put(5, 9, N[3]); t.put(11, 9, N[3])
        return t
    # cornes noires qui s'ecartent puis se recourbent
    t.ligne([(7, 15), (5, 11), (3, 6), (3, 3), (4, 1)], N[2])
    t.ligne([(6, 15), (4, 11), (2, 6), (2, 3)], N[1])
    t.ligne([(9, 15), (11, 11), (13, 6), (13, 3), (12, 1)], N[2])
    t.ligne([(10, 15), (12, 11), (14, 6), (14, 3)], N[3])
    for (x, y, d) in ((4, 8, -1), (12, 8, 1), (5, 12, -1), (11, 12, 1)):
        t.put(x + d, y, N[3]); t.put(x + 2 * d, y - 1, N[4])
    # coeur rubis
    g = [(8, 7), (7, 8), (8, 8), (9, 8), (6, 9), (7, 9), (8, 9), (9, 9), (10, 9), (7, 10), (8, 10), (9, 10), (8, 11)]
    t.forme(g, R)
    t.put(7, 8, (255, 200, 190))
    t.ligne([(8, 12), (8, 15)], N[2])
    return t


def riz(s):
    """Riz : touffes de lames fines, panicules qui s'inclinent et dorent. 4 stades."""
    t = toile()
    V = ramp('#5aaa3a')
    hauteurs = {0: 4, 1: 8, 2: 12, 3: 13}[s]
    xs = (1, 4, 7, 10, 13, 15) if s else (5, 7, 9, 11)
    for i, x in enumerate(xs):
        c = (-1.5, 1.5)[i % 2] if s < 3 else 2.5
        p = lame(t, x, hauteurs - (i % 2) * 2, c, V if s < 3 else ramp('#8aa64a'))
        if s >= 2:
            g = ramp('#d8d090') if s == 2 else ramp('#e8c860', ecart=0.2)
            x2, y2 = p[-1]
            n = 3 if s == 2 else 5
            for k in range(n):
                xx = x2 + (k if s == 3 else 0)
                t.put(xx, y2 + k, g[3] if k % 2 == 0 else g[2])
                if k % 2:
                    t.put(xx - 1, y2 + k, g[1])
    return t


def tige_or(s):
    """Tige d'or : tige doree en spirale, puis fruit d'or rayonnant. 2 stades."""
    t = toile()
    O = ramp('#e0a820', ecart=0.22)
    h = 7 if s == 0 else 11
    pts = [(8 + round(1.5 * math.sin(i * 0.8)), 15 - i) for i in range(h)]
    for i, (x, y) in enumerate(pts):
        t.put(x, y, O[2] if i % 2 else O[3])
    for i in range(2, len(pts) - 1, 3):
        d = 1 if i % 2 else -1
        tampon(t, pts[i][0] + d, pts[i][1], 'petite', d, O)
    if s == 1:
        x, y = pts[-1]
        f = ellipse(x, y - 2, 1.8, 2.3)
        t.forme(f, ramp('#ffd640', ecart=0.2))
        t.put(x - 1, y - 3, (255, 255, 220))
        for (a, b) in ((x - 3, y - 5), (x + 3, y - 4), (x - 4, y - 1), (x + 3, y)):
            t.put(a, b, ramp('#fff0a0')[3])
    return t


def salade(s):
    """Salade : rosette qui grossit jusqu'a une belle pomme de laitue. 3 stades."""
    t = toile()
    V = ramp('#7ccc4a', ecart=0.2)
    C = ramp('#c8ec7a')
    if s == 0:
        tampon(t, 7, 15, 'petite', -1, V)
        tampon(t, 9, 15, 'petite', 1, V)
        return t
    if s == 1:
        tampon(t, 7, 15, 'moyenne', -1, V)
        tampon(t, 9, 15, 'moyenne', 1, V)
        t.forme(ellipse(8, 13, 1.5, 1.5), C)
        return t
    t.forme(ellipse(8, 12, 6, 3.6), V)
    t.forme(ellipse(8, 11, 3.6, 2.6), C)
    for x in (4, 6, 10, 12):
        t.put(x, 13, V[1])
    t.ligne([(8, 9), (8, 13)], C[3])
    t.put(6, 10, C[4])
    return t


def plantain(s=0):
    """Plantain : rosette de larges feuilles nervurees et epis bruns dresses."""
    t = toile()
    V = ramp('#5a9a3a')
    tampon(t, 7, 15, 'grande', -1, V)
    tampon(t, 9, 15, 'grande', 1, V)
    tampon(t, 8, 13, 'moyenne', 1, V)
    B = ramp('#8a7448')
    for (x, h) in ((5, 10), (9, 12), (12, 9)):
        t.ligne([(x, 14), (x, 15 - h + 4)], ramp('#7a9a4a')[2])
        for k in range(4):
            t.put(x, 15 - h + k, B[3] if k % 2 else B[2])
        t.put(x, 15 - h - 1, ramp('#f0ecd0')[3])
    return t


ANCIENNES = {
    'ortie': (ortie, 3), 'mandragore': (mandragore, 3), 'chevrefeuille': (chevrefeuille, 3), 'fleur_lune': (fleur_lune, 3),
    'fleur_etoile': (fleur_etoile, 3), 'gingembre': (gingembre, 3), 'menthe': (menthe, 2), 'picenli': (picenli, 3),
    'plante_dragon': (plante_dragon, 2), 'riz': (riz, 4), 'tige_or': (tige_or, 2), 'salade': (salade, 3), 'plantain': (plantain, 1),
}
