"""Dessin des objets (graines, recoltes, plats, elixirs, outils) en 16x16."""
from pixel import Toile, ramp, ellipse, mix, hx


def ascii(t, lignes, pal, dx=0, dy=0):
    for y, l in enumerate(lignes):
        for x, ch in enumerate(l):
            if ch in pal and pal[ch] is not None:
                t.put(x + dx, y + dy, pal[ch])


def fini(t, fonce=0.35):
    t.contour(fonce=fonce)
    return t


# --- graines ----------------------------------------------------------------
GRAINES_POS = ((4, 5), (9, 3), (11, 8), (5, 10), (9, 12))


def graines(rp, forme='grain', n=4, marque=None):
    """Petit tas de graines ; forme : grain (ovale), plat (large), rond, long, pointu."""
    t = Toile()
    pos = GRAINES_POS[:n]
    for (x, y) in pos:
        if forme == 'grain':
            pts = [(x, y), (x + 1, y), (x, y + 1), (x + 1, y + 1), (x, y + 2), (x + 1, y + 2)]
        elif forme == 'plat':
            pts = [(x, y), (x + 1, y), (x + 2, y), (x, y + 1), (x + 1, y + 1), (x + 2, y + 1)]
        elif forme == 'rond':
            pts = [(x, y), (x + 1, y), (x, y + 1), (x + 1, y + 1)]
        elif forme == 'long':
            pts = [(x, y), (x + 1, y + 1), (x + 1, y + 2), (x + 2, y + 3), (x, y + 1)]
        elif forme == 'pointu':
            pts = [(x + 1, y), (x, y + 1), (x + 1, y + 1), (x, y + 2), (x + 1, y + 2), (x + 2, y + 2)]
        elif forme == 'coeur':
            pts = [(x, y), (x + 2, y), (x, y + 1), (x + 1, y + 1), (x + 2, y + 1), (x + 1, y + 2)]
        t.forme(pts, rp)
        t.put(x, y, rp[4])
        if marque:
            t.put(x + 1, y + 1, marque)
    return fini(t)


# --- fioles (elixirs, tisanes) -----------------------------------------------
FIOLE = [
    "......cc........",
    ".....cCCc.......",
    ".....cCCc.......",
    "......gg........",
    "......gG........",
    ".....gLLg.......",
    "....gLLLLg......",
    "...gLLLLLLg.....",
    "...gLLLLLLg.....",
    "...gLLLLLLg.....",
    "....gLLLLg......",
    ".....gggg.......",
]


def fiole(liquide, bouchon='#9a6a3a', bulles=True, etoiles=None):
    t = Toile()
    L = ramp(liquide, ecart=0.22)
    B = ramp(bouchon)
    G = ramp('#cfe6f0')
    pal = {'c': B[1], 'C': B[3], 'g': G[2], 'G': G[4]}
    ascii(t, FIOLE, pal, dx=1, dy=2)
    corps = [(x + 1, y + 2) for y, l in enumerate(FIOLE) for x, ch in enumerate(l) if ch == 'L']
    t.forme(corps, L)
    # haut du corps = verre vide (meniscus), reflet du verre
    for (x, y) in corps:
        if y == 7:
            t.put(x, y, G[3])
    t.put(5, 9, G[4]); t.put(5, 10, G[4]); t.put(6, 8, (255, 255, 255))
    if bulles:
        t.put(8, 11, L[4]); t.put(7, 12, L[3])
    if etoiles:
        for p in etoiles:
            t.put(p[0], p[1], (255, 255, 240))
    return fini(t, 0.3)


# --- bols (soupes, plats) ------------------------------------------------------
BOL = [
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "..ssssssssssss..",
    ".sSSSSSSSSSSSSs.",
    ".bbbbbbbbbbbbbb.",
    "..bBBBBBBBBBBb..",
    "..bbBBBBBBBBbb..",
    "...bbbBBBBbbb...",
    "....bbbbbbbb....",
    "......bbbb......",
]


def bol(soupe, morceaux=(), bois='#8a5a32'):
    t = Toile()
    S = ramp(soupe, ecart=0.18)
    W = ramp(bois)
    pal = {'s': S[2], 'S': S[3], 'b': W[1], 'B': W[2]}
    ascii(t, BOL, pal, dy=1)
    t.put(3, 10, W[3]); t.put(4, 10, W[3]); t.put(3, 11, W[3])
    for (x, y, c) in morceaux:
        t.put(x, y, c)
    return fini(t, 0.35)


# =============================================================================
# OBJETS DES NOUVELLES PLANTES
# =============================================================================

def o_avoine():
    """Botte d'epis d'avoine doree."""
    t = Toile()
    O = ramp('#e2b44a', ecart=0.2)
    T = ramp('#b9933a')
    for (x0, x1) in ((5, 3), (7, 7), (9, 11)):
        t.ligne([(x0 + 1, 15), (x1 + 1, 6)], T[2])
    for (x, y) in ((3, 2), (7, 1), (11, 2)):
        for k in range(4):
            t.forme([(x - 1, y + k * 2), (x, y + k * 2), (x + 1, y + k * 2 + 1)], O)
        t.put(x, y - 1, O[4])
    lien = ramp('#7a4a2a')
    t.ligne([(5, 11), (10, 11)], lien[2])
    return fini(t)


def o_tomate():
    t = Toile()
    R = ramp('#e0342a', ecart=0.22)
    t.forme(ellipse(7.5, 9, 5.5, 4.8), R)
    t.forme([(5, 6), (6, 7), (4, 8)], R)  # cote de la tomate
    t.put(4, 7, R[4]); t.put(5, 6, R[4]); t.put(4, 8, R[3])
    V = ramp('#4f9a2c')
    ascii(t, [".v.v.", "vvVvv", "..v.."], {'v': V[2], 'V': V[3]}, dx=5, dy=3)
    t.put(7, 2, V[1]); t.put(8, 1, V[2])
    return fini(t)


def o_lavande():
    """Brins de lavande lies."""
    t = Toile()
    V = ramp('#8b5fd0', ecart=0.22)
    T = ramp('#7f9a6a')
    for (xb, xt) in ((6, 3), (8, 8), (10, 12)):
        t.ligne([(xb, 15), (xt, 7)], T[2])
        for k in range(6):
            y = 6 - k
            x = xt + (1 if xt > 8 else (-1 if xt < 8 else 0)) * (k // 3)
            t.put(x, y, V[3] if k % 2 == 0 else V[2])
            if k % 2:
                t.put(x - 1, y, V[1]); t.put(x + 1, y, V[2])
    t.ligne([(6, 12), (10, 12)], ramp('#e8d8b0')[3])
    return fini(t)


def o_piment():
    t = Toile()
    R = ramp('#ea3d1a', ecart=0.22)
    corps = [(9, 4), (10, 4), (8, 5), (9, 5), (10, 5), (8, 6), (9, 6), (10, 6), (7, 7), (8, 7), (9, 7), (6, 8), (7, 8), (8, 8), (9, 8),
             (5, 9), (6, 9), (7, 9), (8, 9), (4, 10), (5, 10), (6, 10), (7, 10), (3, 11), (4, 11), (5, 11), (2, 12), (3, 12)]
    t.forme(corps, R)
    t.put(8, 6, R[4]); t.put(7, 8, R[4]); t.put(9, 5, R[4])
    V = ramp('#4f9a2c')
    ascii(t, ["..vv", ".vVv", "v..."], {'v': V[2], 'V': V[3]}, dx=9, dy=1)
    # petite flamme a la pointe
    t.put(1, 13, ramp('#ffb030')[3]); t.put(1, 12, ramp('#ffd060')[3])
    return fini(t)


def o_courge():
    t = Toile()
    O = ramp('#ff9226', ecart=0.22)
    c = ellipse(8, 9.5, 6, 4.8)
    t.forme(c, O)
    for x in (5, 8, 11):
        for y in range(6, 14):
            if (x, y) in set(c):
                t.put(x, y, O[1])
    L = ramp('#ffe066')
    t.forme([(7, 9), (9, 9), (8, 10), (6, 11), (7, 11), (9, 11), (10, 11)], L)  # visage de lanterne qui brille
    t.put(8, 11, L[4])
    T = ramp('#5f7a33')
    t.forme([(8, 4), (8, 3), (9, 2), (7, 4)], T)
    return fini(t)


def o_sauge():
    t = Toile()
    A = ramp('#a2bba8', ecart=0.16)
    f = [(x, y) for (x, y) in ellipse(8, 8, 3.2, 6) if True]
    # feuille ovale inclinee : on cisaille l'ellipse
    pts = [(round(x + (8 - y) * 0.45), y) for (x, y) in f]
    t.forme(pts, A)
    t.ligne([(5, 14), (8, 8), (11, 2)], A[1])
    t.ligne([(3, 15), (5, 14)], ramp('#6f8a60')[2])
    t.put(6, 6, A[4]); t.put(7, 4, A[4])
    return fini(t)


def o_belladone():
    t = Toile()
    N = ramp('#3d2c52', ecart=0.32)
    T = ramp('#4f6a2a')
    t.ligne([(8, 1), (8, 4), (5, 7)], T[2])
    t.ligne([(8, 4), (11, 7)], T[2])
    t.forme([(6, 1), (7, 1), (7, 2), (9, 1), (10, 2)], ramp('#2f6e2a'))
    for (x, y) in ((4, 9), (11, 9), (7, 11)):
        t.forme(ellipse(x, y, 2.2, 2.2), N)
        t.put(x - 1, y - 1, (210, 200, 240))
    return fini(t)


def o_givre():
    """Petale de givre : cristal-petale bleu glace."""
    t = Toile()
    G = ramp('#bfeaff', ecart=0.16)
    pts = [(8, 1), (7, 2), (8, 2), (9, 2), (6, 3), (7, 3), (8, 3), (9, 3), (10, 3)]
    for y in range(4, 11):
        w = 3 if y < 8 else 3 - (y - 7)
        for x in range(8 - w, 8 + w + 1):
            pts.append((x, y))
    pts += [(8, 11), (8, 12), (8, 13)]
    t.forme(pts, G)
    t.ligne([(8, 3), (8, 12)], ramp('#5cc2ff')[3])
    for (x, y) in ((3, 2), (13, 4), (12, 12), (3, 10)):
        t.put(x, y, (235, 250, 255))
    return fini(t, 0.5)


def o_pollen():
    """Pollen arcanique : petit tas de poudre violette etincelante."""
    t = Toile()
    V = ramp('#b45cff', ecart=0.22)
    Tq = ramp('#45e0d0')
    tas = [(x, y) for (x, y) in ellipse(8, 12, 6, 2.6)] + [(x, y) for (x, y) in ellipse(8, 10, 3.5, 2.4)]
    t.forme(tas, V)
    for (x, y) in ((6, 9), (10, 11), (4, 12), (8, 13), (12, 12)):
        t.put(x, y, Tq[3])
    for (x, y) in ((8, 3), (4, 5), (12, 5), (8, 6)):
        t.put(x, y, Tq[4])
    t.put(8, 2, (255, 255, 255)); t.put(7, 3, Tq[2]); t.put(9, 3, Tq[2]); t.put(8, 4, Tq[2])
    return fini(t)


def o_petale_ecarlate():
    t = Toile()
    R = ramp('#d42628', ecart=0.22)
    pts = ellipse(8, 8, 5, 5.5)
    pts = [p for p in pts if not (p[1] < 5 and abs(p[0] - 8) < 1)]  # encoche en coeur
    t.forme(pts, R)
    t.ligne([(8, 13), (8, 7)], R[1])
    t.forme([(8, 9), (7, 10), (9, 10), (8, 11)], ramp('#ffb03a'))
    t.put(5, 6, R[4])
    return fini(t)


def o_pain_avoine():
    t = Toile()
    P = ramp('#c88a42', ecart=0.2)
    pts = ellipse(8, 9, 6.5, 3.8)
    t.forme(pts, P)
    for x in (5, 8, 11):
        t.put(x, 7, P[0]); t.put(x + 1, 8, P[1])
    for (x, y) in ((4, 8), (7, 10), (10, 9), (12, 10)):
        t.put(x, y, ramp('#f0d890')[3])
    return fini(t)


def o_bouillie():
    return bol('#efe2c0', ((6, 7, hx('#c8a050')), (9, 8, hx('#c8a050')), (11, 7, hx('#8b5fd0')), (4, 8, hx('#c8a050'))))


def o_soupe_tomate():
    return bol('#d8402a', ((6, 7, hx('#ffe8d0')), (10, 8, hx('#4f9a2c')), (8, 7, hx('#ff7050'))))


def o_chili():
    return bol('#a8321e', ((5, 7, hx('#5a3a22')), (8, 8, hx('#ea3d1a')), (10, 7, hx('#5a3a22')), (12, 8, hx('#ffb030'))))


def o_soupe_courge():
    return bol('#ffaa3a', ((6, 7, hx('#fff0b0')), (9, 8, hx('#e07a20')), (11, 7, hx('#6a9a3a'))))


def o_tuteur():
    t = Toile()
    B = ramp('#a07848')
    for x in (4, 11):
        t.ligne([(x, 2), (x, 15)], B[2])
        t.put(x, 2, B[4])
    t.ligne([(2, 6), (13, 6)], B[3])
    t.ligne([(2, 11), (13, 11)], B[1])
    F = ramp('#d8c088')
    for (x, y) in ((4, 6), (11, 6), (4, 11), (11, 11)):
        t.put(x, y, F[2])
    return fini(t)


def o_loupe():
    t = Toile()
    M = ramp('#c9a24a')
    V = ramp('#a8d8f0', ecart=0.12)
    t.forme(ellipse(6, 6, 3.2, 3.2), V)
    anneau = set(ellipse(6, 6, 4.6, 4.6)) - set(ellipse(6, 6, 3.2, 3.2))
    t.forme(list(anneau), M)
    t.put(4, 4, (255, 255, 255)); t.put(5, 4, V[4])
    t.ligne([(9, 10), (13, 14)], ramp('#6a3e22')[2])
    t.ligne([(10, 10), (14, 14)], ramp('#6a3e22')[1])
    # petite feuille dans le verre
    t.put(6, 7, ramp('#4f9a2c')[3]); t.put(7, 6, ramp('#4f9a2c')[2])
    return fini(t)


NOUVEAUX_OBJETS = {
    'graine_avoine': lambda: graines(ramp('#d8b860'), 'long'),
    'graine_tomate': lambda: graines(ramp('#e8d8a0'), 'plat'),
    'graine_lavande': lambda: graines(ramp('#5a4a3a'), 'rond', 5),
    'graine_piment': lambda: graines(ramp('#f0c070'), 'coeur'),
    'graine_courge': lambda: graines(ramp('#f5ecc8', ecart=0.12), 'pointu', 3),
    'graine_sauge': lambda: graines(ramp('#6a5a48'), 'rond', 5, marque=hx('#c0d0c0')),
    'graine_belladone': lambda: graines(ramp('#4a3a5a'), 'grain'),
    'graine_lys_givre': lambda: graines(ramp('#9ad8f0', ecart=0.16), 'pointu', 4),
    'graine_orchidee': lambda: graines(ramp('#8a4ad0'), 'rond', 5, marque=hx('#45e0d0')),
    'graine_rose_dragon': lambda: graines(ramp('#8a2a1e'), 'pointu', 4, marque=hx('#ffb03a')),
    'avoine': o_avoine, 'tomate': o_tomate, 'brin_lavande': o_lavande, 'piment_braise': o_piment, 'courge_lanterne': o_courge,
    'feuille_sauge': o_sauge, 'baie_belladone': o_belladone, 'petale_givre': o_givre, 'pollen_arcanique': o_pollen,
    'petale_ecarlate': o_petale_ecarlate,
    'pain_avoine': o_pain_avoine, 'bouillie_avoine': o_bouillie, 'soupe_tomate': o_soupe_tomate, 'chili_braise': o_chili,
    'soupe_courge': o_soupe_courge,
    'tisane_lavande': lambda: fiole('#a77ae0'),
    'elixir_sauge': lambda: fiole('#d0e8e0', bouchon='#c0c8d0'),
    'gouttes_belladone': lambda: fiole('#3d2c52', bouchon='#5a3a22'),
    'elixir_givre': lambda: fiole('#7ad0ff', bouchon='#e0f4ff', etoiles=((3, 3), (13, 6))),
    'elixir_arcanique': lambda: fiole('#b45cff', bouchon='#45e0d0', etoiles=((3, 4), (13, 3), (12, 9))),
    'elixir_dragon': lambda: fiole('#e0301e', bouchon='#2a1e2a', etoiles=((13, 5),)),
    'tuteur': o_tuteur, 'loupe_herboriste': o_loupe,
}


# =============================================================================
# OBJETS DES PLANTES DEJA PRESENTES (redessines)
# =============================================================================

def feuille_dentelee(couleur, nervure=None, dentelee=True):
    t = Toile()
    V = ramp(couleur, ecart=0.2)
    pts = []
    for y in range(1, 14):
        f = (y - 1) / 12
        w = max(0, round(4.2 * (1 - abs(f - 0.45) * 1.9)))
        cx = 8 - (y - 7) * 0.5
        for x in range(round(cx - w), round(cx + w) + 1):
            pts.append((x, y))
    if dentelee:
        pts = [p for p in pts if not ((p[0] + p[1]) % 3 == 0 and ((p[0] - 1, p[1]) not in pts or (p[0] + 1, p[1]) not in pts))]
    t.forme(pts, V)
    t.ligne([(4, 15), (6, 12), (11, 2)], nervure or V[1])
    t.put(7, 6, V[4]); t.put(6, 8, V[4])
    return fini(t)


def o_fibre_ortie():
    t = Toile()
    F = ramp('#8aa060', ecart=0.18)
    for k, (a, b) in enumerate(((2, 3), (4, 2), (6, 2), (8, 3))):
        t.ligne([(a, b), (a + 4, b + 5), (a + 5, b + 11)], F[2 + (k % 2)])
    L = ramp('#c8a060')
    t.ligne([(5, 9), (11, 8)], L[3]); t.ligne([(5, 10), (11, 9)], L[1])
    return fini(t)


def o_mandragore():
    """Racine de mandragore a visage, feuilles sur la tete."""
    t = Toile()
    P = ramp('#c09060', ecart=0.2)
    corps = ellipse(8, 9, 3.6, 4.5)
    t.forme(corps, P)
    t.ligne([(6, 13), (5, 15)], P[1]); t.ligne([(10, 13), (11, 15)], P[1])
    t.ligne([(5, 9), (3, 11)], P[2]); t.ligne([(11, 9), (13, 11)], P[2])
    N = ramp('#3a2418')
    t.put(7, 8, N[1]); t.put(9, 8, N[1])
    t.forme([(7, 10), (8, 10), (9, 10), (8, 11)], ramp('#5a2a22'))
    F = ramp('#4f8a3a')
    ascii(t, ["v.....v", ".vV.Vv.", "..vVv..", "...v..."], {'v': F[2], 'V': F[3]}, dx=5, dy=1)
    return fini(t)


def o_fleur_chevrefeuille():
    t = Toile()
    C = ramp('#f5e6b0', ecart=0.14)
    R = ramp('#f08aa8')
    for (x0, y0, x1, y1, c) in ((8, 13, 3, 3, C), (8, 13, 8, 2, R), (8, 13, 13, 4, C)):
        t.ligne([(x0, y0), (x1, y1)], c[2])
        t.ligne([(x0 + 1, y0), (x1 + 1, y1)], c[3])
        t.forme([(x1 - 1, y1 - 1), (x1 + 2, y1 - 1), (x1, y1 - 1)], c)
        t.put(x1, y1 - 2, ramp('#f2c04a')[3])
    V = ramp('#5d9a3a')
    t.forme([(7, 13), (8, 13), (9, 13), (8, 14), (8, 15)], V)
    return fini(t)


def o_fruit_lune():
    """Fruit de lune : croissant nacre qui luit."""
    t = Toile()
    L = ramp('#eef2ff', ecart=0.14)
    disque = set(ellipse(7, 8, 5.5, 5.5))
    creux = set(ellipse(10, 6, 4.4, 4.4))
    t.forme(list(disque - creux), L)
    t.put(3, 7, (255, 255, 255))
    for (x, y) in ((12, 12), (13, 3), (10, 13)):
        t.put(x, y, ramp('#c9d6ff')[3])
    return fini(t, 0.45)


def o_fruit_etoile():
    t = Toile()
    E = ramp('#fff3b0', ecart=0.16)
    pts = [(8, 1), (8, 2), (7, 3), (8, 3), (9, 3), (7, 4), (8, 4), (9, 4)]
    for x in range(2, 15):
        pts.append((x, 5))
    for x in range(4, 13):
        pts.append((x, 6))
    for x in range(5, 12):
        pts += [(x, 7), (x, 8)]
    pts += [(4, 9), (5, 9), (6, 9), (7, 9), (9, 9), (10, 9), (11, 9), (12, 9), (4, 10), (5, 10), (11, 10), (12, 10), (3, 11), (4, 11), (12, 11),
            (13, 11)]
    t.forme(pts, E)
    t.forme([(7, 6), (8, 6), (9, 6), (8, 7)], ramp('#ffd040'))
    t.put(7, 5, (255, 255, 255))
    return fini(t, 0.45)


def o_gingembre():
    t = Toile()
    G = ramp('#d9b070', ecart=0.2)
    pts = ellipse(6, 10, 4, 2.5) + ellipse(11, 8, 2.5, 2) + ellipse(4, 6, 1.6, 2.2) + ellipse(12, 12, 2, 1.5)
    t.forme(pts, G)
    for (x, y) in ((5, 10), (9, 9), (11, 7)):
        t.put(x, y, G[1])
    t.put(4, 4, ramp('#e87a9a')[3]); t.put(11, 6, ramp('#e87a9a')[2])
    return fini(t)


def o_medicament_menthe():
    """Petit flacon de pommade verte."""
    t = Toile()
    P = ramp('#e8ecf0', ecart=0.12)
    t.forme([(x, y) for x in range(4, 12) for y in range(6, 14)], P)
    t.forme([(x, y) for x in range(3, 13) for y in range(3, 6)], ramp('#4fc04a'))
    E = ramp('#f5f0d8')
    t.forme([(x, y) for x in range(5, 11) for y in range(8, 12)], E)
    t.forme([(7, 9), (8, 9), (7, 10), (8, 10), (9, 9)], ramp('#4fc04a'))
    return fini(t)


def o_latex():
    t = Toile()
    L = ramp('#f2f0e0', ecart=0.12)
    t.forme(ellipse(8, 10, 4.5, 3.5) + [(8, 5), (8, 6), (7, 6), (9, 6)], L)
    t.put(6, 8, (255, 255, 255))
    return fini(t, 0.5)


def o_cafe():
    """Tasse de cafe de pissenlit."""
    t = Toile()
    T = ramp('#e8e0d0', ecart=0.12)
    t.forme([(x, y) for x in range(3, 12) for y in range(6, 14) if not (y == 13 and x in (3, 11))], T)
    t.forme([(12, 8), (13, 8), (13, 9), (13, 10), (12, 11)], T)
    t.forme([(x, 6) for x in range(4, 11)] + [(x, 7) for x in range(4, 11)], ramp('#6a3e22'))
    for (x, y) in ((5, 4), (6, 3), (8, 4), (9, 2)):
        t.put(x, y, ramp('#d0d8e0')[3])
    t.put(7, 10, ramp('#ffd02a')[3]); t.put(8, 10, ramp('#ffd02a')[2])
    return fini(t)


def o_gemme_dragon():
    t = Toile()
    R = ramp('#d0201e', ecart=0.25)
    pts = [(x, y) for y in range(3, 13) for x in range(16) if abs(x - 7.5) <= (y - 2) * 0.9 and abs(x - 7.5) <= (13 - y) * 0.7 + 1]
    t.forme(pts, R)
    t.ligne([(5, 6), (7, 4)], (255, 190, 180))
    t.ligne([(7, 7), (8, 12)], R[1])
    return fini(t, 0.4)


def o_riz():
    """Petit tas de grains de riz blanc."""
    t = Toile()
    B = ramp('#f2efe2', ecart=0.1)
    tas = ellipse(8, 11, 6, 3) + ellipse(8, 9, 3.5, 2.5)
    t.forme(tas, B)
    for (x, y) in ((5, 11), (8, 9), (10, 12), (7, 12), (11, 10)):
        t.put(x, y, B[1])
    return fini(t, 0.5)


def o_bol_riz():
    t = bol('#f5f2e8', ((5, 7, hx('#ffffff')), (8, 7, hx('#e0dccc')), (11, 7, hx('#ffffff'))))
    # baguettes
    t.ligne([(12, 1), (8, 7)], ramp('#a0623a')[2])
    t.ligne([(14, 2), (9, 7)], ramp('#a0623a')[3])
    return t


def o_fruit_or():
    t = Toile()
    O = ramp('#ffd640', ecart=0.22)
    t.forme(ellipse(8, 9, 4.2, 5), O)
    t.put(6, 6, (255, 255, 230)); t.put(6, 7, O[4])
    t.forme([(8, 3), (8, 4), (9, 2)], ramp('#e0a820'))
    for (x, y) in ((2, 3), (13, 4), (13, 13), (2, 13)):
        t.put(x, y, ramp('#fff0a0')[3])
    return fini(t)


def o_racine_or():
    t = Toile()
    O = ramp('#e0a820', ecart=0.22)
    t.ligne([(4, 2), (6, 6), (7, 10), (9, 14)], O[2])
    t.ligne([(5, 2), (7, 6), (8, 10), (10, 14)], O[3])
    t.ligne([(7, 8), (11, 9), (13, 12)], O[2])
    t.ligne([(6, 6), (3, 8), (2, 11)], O[1])
    t.put(5, 3, O[4])
    return fini(t)


def o_salade():
    t = Toile()
    V = ramp('#7ccc4a', ecart=0.2)
    C = ramp('#c8ec7a')
    t.forme(ellipse(8, 9, 6.5, 5.5), V)
    t.forme(ellipse(8, 8, 3.8, 3.3), C)
    t.ligne([(8, 5), (8, 11)], C[3])
    for (x, y) in ((3, 10), (12, 10), (5, 13), (11, 13)):
        t.put(x, y, V[1])
    t.put(6, 6, C[4])
    return fini(t)


def o_essence_plantain():
    return fiole('#a8c050', bouchon='#c8a060')


def o_baie_gogi():
    t = Toile()
    R = ramp('#e8402a', ecart=0.22)
    for (x, y) in ((4, 9), (9, 6), (11, 11)):
        pts = [(x, y), (x + 1, y), (x - 1, y + 1), (x, y + 1), (x + 1, y + 1), (x + 2, y + 1), (x, y + 2), (x + 1, y + 2)]
        pts = [(round(a + (b - y) * 0.4), b) for (a, b) in ellipse(x, y + 1, 1.5, 2.2)]
        t.forme(pts, R)
        t.put(x, y, R[4])
    t.ligne([(5, 7), (8, 3), (10, 5)], ramp('#5a7a2a')[2])
    t.ligne([(8, 3), (11, 9)], ramp('#5a7a2a')[2])
    return fini(t)


def o_salade_plat(base, extras):
    return bol(base, extras, bois='#b8a080')


def o_potion_lune():
    return fiole('#c9d6ff', bouchon='#2c2f4a', etoiles=((3, 3), (13, 5)))


ANCIENS_OBJETS = {
    'ortieseed': lambda: graines(ramp('#5a6a3a'), 'rond', 5),
    'feuilleortie': lambda: feuille_dentelee('#3f8a32'),
    'fibreortie': o_fibre_ortie,
    'soupeortie': lambda: bol('#4f8a32', ((5, 7, hx('#2f6e2a')), (9, 8, hx('#8ac05a')), (11, 7, hx('#2f6e2a')))),
    'mandragoreseed': lambda: graines(ramp('#8a6a9a'), 'grain'),
    'mandragoreitem': o_mandragore,
    'chevrefeilleseed': lambda: graines(ramp('#8a5a3a'), 'plat'),
    'feuille_chevrefeille': lambda: feuille_dentelee('#6aaa3a', dentelee=False),
    'fleure_chevrefeille': o_fleur_chevrefeuille,
    'fleuredeluneseed': lambda: graines(ramp('#c0c8e8', ecart=0.14), 'pointu', 4),
    'fleuredelunefruit': o_fruit_lune,
    'potiondefleurdelune': o_potion_lune,
    'grainefleureetoile': lambda: graines(ramp('#3a3480', ecart=0.25), 'rond', 5, marque=hx('#fff3b0')),
    'fruitfleureetoile': o_fruit_etoile,
    'gingembre': o_gingembre,
    'menthegraine': lambda: graines(ramp('#4a3a2a'), 'rond', 5),
    'menthefeuille': lambda: feuille_dentelee('#4fc04a'),
    'medicamentalamenthe': o_medicament_menthe,
    'grainepicenlie': lambda: graines(ramp('#a08a5a'), 'long', 4),
    'latexpicenlie': o_latex,
    'caffetdepicenlie': o_cafe,
    'saladepicenlie': lambda: o_salade_plat('#6aaa3a', ((5, 7, hx('#ffd02a')), (8, 8, hx('#ffd02a')), (11, 7, hx('#3f8a32')))),
    'soupedepicenlie': lambda: bol('#c8b040', ((5, 7, hx('#ffd02a')), (9, 8, hx('#6aaa3a')), (11, 7, hx('#ffe870')))),
    'grainedefleurededragon': lambda: graines(ramp('#3a1e2a', ecart=0.3), 'pointu', 4, marque=hx('#d0201e')),
    'gemdelafleurededragon': o_gemme_dragon,
    'rizseed': lambda: graines(ramp('#c8b070'), 'long', 4),
    'riz': o_riz,
    'rizbolle': o_bol_riz,
    'tigedorfruit': o_fruit_or,
    'racinedetigedor': o_racine_or,
    'saladeseed': lambda: graines(ramp('#d8d0b0', ecart=0.12), 'pointu', 5),
    'salade': o_salade,
    'saladesalade': lambda: o_salade_plat('#7ccc4a', ((5, 7, hx('#c8ec7a')), (8, 8, hx('#4f9a2c')), (11, 7, hx('#c8ec7a')))),
    'plantainseed': lambda: graines(ramp('#6a4a2a'), 'grain'),
    'feuilleplantain': lambda: feuille_dentelee('#5a9a3a', dentelee=False),
    'saladedeplantain': lambda: o_salade_plat('#5a9a3a', ((5, 7, hx('#8ac05a')), (8, 8, hx('#e0342a')), (11, 7, hx('#8ac05a')))),
    'essencedeplantain': o_essence_plantain,
    'gogifruit': o_baie_gogi,
}
