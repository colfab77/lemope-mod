"""Objets du 2e lot : potager, outils, engrais, miels, essences, et textures des nouveaux blocs."""
from pixel import Toile, ramp, ellipse, hx, mix
from objets import ascii, fini, graines, fiole, bol, feuille_dentelee


def rond(rp, cx=8, cy=9, rx=5, ry=5, reflet=True):
    t = Toile()
    t.forme(ellipse(cx, cy, rx, ry), rp)
    if reflet:
        t.put(round(cx - rx * 0.5), round(cy - ry * 0.5), rp[4])
    return t


def queue(t, x, y, n=2):
    V = ramp('#4f9a2c')
    t.forme([(x, y), (x - 1, y - 1), (x + 1, y - 1)][:n + 1], V)


def o_fraise():
    t = Toile()
    R = ramp('#e2283a', ecart=0.22)
    pts = [(x, y) for y in range(5, 15) for x in range(16) if abs(x - 7.5) <= 5.2 - max(0, y - 8) * 0.85]
    t.forme(pts, R)
    for (x, y) in ((5, 7), (9, 8), (7, 10), (4, 9), (10, 11), (7, 12), (11, 6)):
        t.put(x, y, ramp('#f2e070')[3])
    V = ramp('#4f9a2c')
    ascii(t, ["v.V.v", ".vVv.", "..v.."], {'v': V[2], 'V': V[3]}, dx=5, dy=2)
    t.put(5, 6, R[4])
    return fini(t)


def o_myrtille():
    t = Toile()
    B = ramp('#3a4a9a', ecart=0.25)
    for (x, y, r) in ((5, 9, 2.5), (10, 8, 2.5), (8, 12, 2.5)):
        t.forme(ellipse(x, y, r, r), B)
        t.put(x - 1, y - 1, B[4]); t.put(x, y - 2, B[1])
    return fini(t)


def o_oignon():
    t = Toile()
    O = ramp('#d8a040', ecart=0.22)
    t.forme(ellipse(8, 10, 5, 4.5), O)
    t.forme([(8, 5), (7, 4), (8, 4), (8, 3), (9, 2)], O)
    for x in (6, 10):
        t.ligne([(x, 7), (x, 13)], O[1])
    t.ligne([(7, 15), (9, 15)], ramp('#e8d8b0')[2])
    t.put(5, 8, O[4])
    return fini(t)


def o_ail():
    t = Toile()
    A = ramp('#f0e8e0', ecart=0.12)
    t.forme(ellipse(8, 10, 5, 4.2), A)
    t.forme([(8, 5), (8, 4), (8, 3), (7, 2)], A)
    for x in (5, 8, 11):
        t.ligne([(x, 7), (x, 13)], ramp('#c88ab0')[2])
    t.put(6, 8, A[4])
    return fini(t, 0.5)


def o_chou():
    t = Toile()
    E = ramp('#6aa88a', ecart=0.2)
    C = ramp('#a8d89a')
    t.forme(ellipse(8, 9, 6.5, 5.5), E)
    t.forme(ellipse(8, 8, 4, 3.5), C)
    t.ligne([(8, 5), (8, 12)], C[1])
    t.ligne([(4, 9), (7, 12)], E[1]); t.ligne([(12, 9), (9, 12)], E[1])
    t.put(6, 6, C[4])
    return fini(t)


def o_mais():
    t = Toile()
    J = ramp('#f2c832', ecart=0.22)
    V = ramp('#8ab04a')
    epi = [(x, y) for y in range(2, 13) for x in range(16) if abs(x - (7 + (y - 2) * 0.1)) <= 2.2 - (0.8 if y < 4 else 0)]
    t.forme(epi, J)
    for y in range(3, 12, 2):
        t.put(7, y, J[1]); t.put(9, y + 1, J[1])
    t.ligne([(4, 14), (5, 7), (6, 4)], V[2]); t.ligne([(12, 14), (11, 8), (10, 6)], V[3])
    t.ligne([(5, 15), (9, 13)], V[1])
    return fini(t)


def o_haricots():
    t = Toile()
    C = ramp('#7ac040', ecart=0.2)
    for (x0, y0) in ((3, 4), (7, 3), (10, 6)):
        pts = [(x0 + round(i * 0.3), y0 + i) for i in range(9)] + [(x0 + 1 + round(i * 0.3), y0 + i) for i in range(1, 8)]
        t.forme(pts, C)
        for i in (2, 4, 6):
            t.put(x0 + 1 + round(i * 0.3), y0 + i, C[3])
    return fini(t)


def o_radis():
    t = Toile()
    R = ramp('#e0406a', ecart=0.22)
    t.forme(ellipse(8, 10, 4.2, 3.8), R)
    t.ligne([(8, 14), (8, 15)], ramp('#f0e0e0')[3])
    V = ramp('#5aa83a')
    ascii(t, ["v...v", ".v.v.", "..V.."], {'v': V[2], 'V': V[3]}, dx=6, dy=2)
    t.put(6, 8, (255, 210, 220))
    return fini(t)


def o_orge():
    t = Toile()
    E = ramp('#e8c870', ecart=0.2)
    for (x, y) in ((4, 3), (8, 2), (12, 3)):
        for k in range(5):
            t.forme([(x, y + k * 1.5), (x + 1, y + k * 1.5)], E)
        for k in range(4):
            t.put(x - 1, y - 1 - k, E[1]); t.put(x + 2, y - 1 - k, E[3])
        t.ligne([(x, y + 8), (8, 15)], ramp('#b09a4a')[2])
    return fini(t)


def o_coton():
    t = Toile()
    B = ramp('#f4f2ec', ecart=0.1)
    for (x, y, r) in ((6, 7, 3), (10, 7, 3), (8, 10, 3.3)):
        t.forme(ellipse(x, y, r, r), B)
    for (x, y) in ((4, 12), (12, 12), (8, 14)):
        t.forme([(x, y), (x + 1, y), (x, y + 1)], ramp('#6a4a2a'))
    t.put(5, 5, (255, 255, 255))
    return fini(t, 0.55)


def o_lin():
    t = Toile()
    L = ramp('#c8b888', ecart=0.15)
    for k in range(5):
        t.ligne([(3 + k * 2, 2), (5 + k, 14)], L[2 + (k % 2)])
    t.ligne([(4, 9), (12, 9)], ramp('#6aa8f0')[2])
    return fini(t)


def o_camomille():
    t = Toile()
    W = ramp('#f6f6f0', ecart=0.08)
    J = ramp('#f2c832', ecart=0.2)
    for (x, y) in ((5, 5), (11, 7), (7, 11)):
        pet = [(x - 2, y), (x + 2, y), (x, y - 2), (x, y + 2), (x - 1, y - 1), (x + 1, y - 1), (x - 1, y + 1), (x + 1, y + 1)]
        t.forme(pet, W)
        t.forme([(x, y), (x + 1, y), (x, y + 1)][:1], J)
        t.put(x, y, J[3])
    t.ligne([(7, 13), (6, 15)], ramp('#7ab04a')[2])
    return fini(t, 0.5)


def o_the():
    return feuille_dentelee('#2f7a3a', dentelee=False)


def o_houblon():
    t = Toile()
    C = ramp('#b8d870', ecart=0.2)
    for (x, y) in ((5, 6), (11, 7), (8, 11)):
        pts = [(x, y - 2), (x - 1, y - 1), (x, y - 1), (x + 1, y - 1), (x - 1, y), (x, y), (x + 1, y), (x - 1, y + 1), (x, y + 1), (x + 1, y + 1),
               (x, y + 2)]
        t.forme(pts, C)
        t.put(x - 1, y, C[1]); t.put(x + 1, y + 1, C[1])
    t.ligne([(5, 3), (8, 2), (11, 4)], ramp('#4f9a3a')[2])
    return fini(t)


def o_raisin():
    t = Toile()
    P = ramp('#6a2a8a', ecart=0.25)
    for j, w in enumerate((5, 5, 4, 3, 2, 1)):
        for i in range(w):
            x = 8 - w + i * 2 + 1
            y = 4 + j * 2
            t.forme([(x, y), (x + 1, y), (x, y + 1), (x + 1, y + 1)], P)
            t.put(x, y, P[4])
    t.ligne([(8, 1), (8, 3)], ramp('#6a4a32')[2])
    t.forme([(9, 1), (10, 1), (10, 2), (11, 2)], ramp('#5a9a3a'))
    return fini(t)


# --- plats -------------------------------------------------------------------
def pot(couleur, couvercle='#d8c8a8'):
    """Pot de confiture / de miel."""
    t = Toile()
    G = ramp('#d8eef4', ecart=0.12)
    C = ramp(couleur, ecart=0.22)
    t.forme([(x, y) for x in range(4, 12) for y in range(6, 15)], G)
    t.forme([(x, y) for x in range(5, 11) for y in range(8, 14)], C)
    t.forme([(x, y) for x in range(3, 13) for y in range(3, 6)], ramp(couvercle))
    t.ligne([(4, 4), (11, 4)], ramp(couvercle)[3])
    t.put(5, 9, C[4]); t.put(5, 10, C[4])
    return fini(t)


def tarte(couleur, points):
    t = Toile()
    P = ramp('#d89a52', ecart=0.2)
    t.forme(ellipse(8, 9, 7, 4.5), P)
    t.forme(ellipse(8, 8.5, 5.4, 3.2), ramp(couleur, ecart=0.22))
    for (x, y) in points:
        t.put(x, y, ramp(couleur)[4])
    for x in range(3, 14, 3):
        t.put(x, 12, P[1])
    return fini(t)


def o_pop_corn():
    t = Toile()
    R = ramp('#e04040')
    W = ramp('#f2f0e0')
    for y in range(8, 15):
        for x in range(4 + (y - 8) // 3, 13 - (y - 8) // 3):
            t.put(x, y, R[2] if (x // 2) % 2 == 0 else W[2])
    t.forme(ellipse(8, 6, 4.5, 2.6) + [(5, 4), (10, 3), (8, 3)], ramp('#fff8d0', ecart=0.1))
    for (x, y) in ((6, 5), (9, 4), (11, 6)):
        t.put(x, y, ramp('#f2c832')[3])
    return fini(t)


def pain(couleur, motif=()):
    t = Toile()
    P = ramp(couleur, ecart=0.2)
    t.forme(ellipse(8, 9, 6.5, 3.8), P)
    for (x, y, c) in motif:
        t.put(x, y, c)
    for x in (5, 8, 11):
        t.put(x, 7, P[1])
    return fini(t)


def galette():
    t = Toile()
    P = ramp('#d8b070', ecart=0.18)
    t.forme(ellipse(8, 9, 6.5, 5), P)
    for (x, y) in ((5, 7), (9, 6), (11, 10), (6, 11), (8, 9)):
        t.put(x, y, P[1])
    return fini(t)


def toile_lin():
    t = Toile()
    L = ramp('#e8dcc0', ecart=0.12)
    t.forme([(x, y) for x in range(2, 14) for y in range(4, 13)], L)
    for y in range(4, 13, 2):
        for x in range(2, 14, 2):
            t.put(x, y, L[1])
    t.ligne([(2, 12), (13, 12)], L[0])
    t.forme([(12, 3), (13, 3), (13, 4)], ramp('#6aa8f0'))
    return fini(t)


def tasse(couleur, vapeur=True):
    t = Toile()
    T = ramp('#e8e0d0', ecart=0.12)
    t.forme([(x, y) for x in range(3, 12) for y in range(7, 14) if not (y == 13 and x in (3, 11))], T)
    t.forme([(12, 9), (13, 9), (13, 10), (13, 11), (12, 12)], T)
    t.forme([(x, 7) for x in range(4, 11)] + [(x, 8) for x in range(4, 11)], ramp(couleur))
    if vapeur:
        for (x, y) in ((5, 5), (6, 4), (8, 5), (9, 3)):
            t.put(x, y, ramp('#d0d8e0')[3])
    return fini(t)


# --- outils ------------------------------------------------------------------
def o_faucille():
    t = Toile()
    M = ramp('#c8ccd4', ecart=0.15)
    lame_ = [(4, 3), (5, 2), (6, 2), (7, 2), (8, 2), (9, 2), (10, 3), (11, 4), (12, 5), (12, 6), (12, 7), (11, 8), (3, 4), (4, 4), (10, 4),
             (11, 5), (11, 6), (11, 7), (10, 8)]
    t.forme(lame_, M)
    t.ligne([(5, 3), (9, 3)], M[4])
    B = ramp('#8a5a32')
    t.ligne([(10, 9), (6, 13), (4, 15)], B[2])
    t.ligne([(11, 9), (7, 13)], B[1])
    return fini(t)


def o_arrosoir():
    t = Toile()
    M = ramp('#6aa0b8', ecart=0.2)
    t.forme([(x, y) for x in range(4, 11) for y in range(6, 14)], M)
    t.ligne([(10, 9), (13, 6), (14, 5)], M[2]); t.ligne([(10, 10), (13, 7)], M[1])
    t.forme([(14, 4), (15, 4), (15, 5)], M)
    anse = [(4, 6), (3, 5), (3, 4), (4, 3), (5, 3), (6, 3), (7, 3), (8, 4), (8, 5)]
    for (x, y) in anse:
        t.put(x, y, M[1])
    t.ligne([(5, 7), (5, 12)], M[4])
    t.put(15, 6, ramp('#9ad0ff')[3]); t.put(14, 7, ramp('#9ad0ff')[2])
    return fini(t)


def o_sac():
    t = Toile()
    S = ramp('#b89a6a', ecart=0.18)
    t.forme(ellipse(8, 10, 5.5, 4.8) + [(x, y) for x in range(6, 11) for y in range(4, 7)], S)
    t.ligne([(5, 6), (11, 6)], ramp('#6a3e22')[2])
    t.forme([(7, 2), (8, 3), (9, 2)], S)
    for (x, y) in ((6, 10), (9, 9), (10, 12), (7, 12)):
        t.put(x, y, ramp('#d8b860')[3])
    G = ramp('#5aa83a')
    t.forme([(8, 9), (7, 10), (8, 10), (9, 10), (8, 11)], G)
    return fini(t)


def o_herbier():
    t = Toile()
    C = ramp('#4a7a3a', ecart=0.2)
    t.forme([(x, y) for x in range(3, 13) for y in range(2, 15)], C)
    t.ligne([(3, 2), (3, 14)], C[0])
    t.forme([(x, y) for x in range(12, 14) for y in range(3, 14)], ramp('#f0e8d0'))
    F = ramp('#f2c832')
    t.forme([(8, 6), (7, 7), (8, 7), (9, 7), (8, 8)], ramp('#e8e0c8'))
    t.put(8, 7, F[3])
    t.ligne([(8, 9), (8, 12)], ramp('#8ac05a')[3])
    t.put(7, 11, ramp('#8ac05a')[3]); t.put(9, 10, ramp('#8ac05a')[3])
    t.ligne([(5, 2), (5, 14)], ramp('#c9a24a')[2])
    return fini(t)


# --- engrais -----------------------------------------------------------------
def tas(couleur, points=(), pt='#ffffff'):
    t = Toile()
    C = ramp(couleur, ecart=0.2)
    t.forme(ellipse(8, 12, 6, 2.6) + ellipse(8, 10, 4, 2.5) + ellipse(8, 8, 2, 1.8), C)
    for (x, y) in points:
        t.put(x, y, hx(pt) if isinstance(pt, str) else pt)
    return fini(t)


# --- textures de blocs ---------------------------------------------------------
def tex_bruit(base, var=0.12, graine=1):
    import random
    r = random.Random(graine)
    t = Toile()
    R = ramp(base, ecart=var)
    for x in range(16):
        for y in range(16):
            t.put(x, y, R[1 + r.choice((0, 1, 1, 2, 2, 2, 3))] if r.random() < 0.9 else R[r.choice((0, 4))])
    return t


def terreau():
    t = tex_bruit('#4a3020', 0.25, 3)
    for (x, y) in ((3, 4), (11, 9), (6, 12), (13, 2)):
        t.put(x, y, ramp('#8ac05a')[2])
    for (x, y) in ((7, 6), (2, 11), (12, 13)):
        t.put(x, y, ramp('#b89a6a')[3])
    return t


def terreau_laboure():
    t = tex_bruit('#3a2414', 0.25, 4)
    for y in (1, 5, 9, 13):
        for x in range(16):
            t.put(x, y, ramp('#2a180c')[2])
    for (x, y) in ((3, 3), (11, 7), (6, 11)):
        t.put(x, y, ramp('#8ac05a')[2])
    return t


def ruche_cote():
    t = Toile()
    B = ramp('#c8a060', ecart=0.15)
    for x in range(16):
        for y in range(16):
            t.put(x, y, B[2] if (y // 4) % 2 == 0 else B[3])
            if y % 4 == 3:
                t.put(x, y, B[1])
    for x in (0, 15):
        for y in range(16):
            t.put(x, y, ramp('#8a5a32')[2])
    return t


def ruche_haut():
    t = Toile()
    P = ramp('#8a6a4a', ecart=0.15)
    for x in range(16):
        for y in range(16):
            t.put(x, y, P[2] if (x // 4) % 2 == 0 else P[3])
            if x % 4 == 3:
                t.put(x, y, P[1])
    return t


def ruche_face(pleine):
    t = ruche_cote()
    for x in range(5, 11):
        for y in range(9, 12):
            t.put(x, y, (40, 28, 20))
    if pleine:
        M = ramp('#f2a820', ecart=0.2)
        for (x, y) in ((2, 2), (3, 2), (2, 3), (12, 13), (13, 13), (13, 14), (4, 14), (11, 2), (12, 2)):
            t.put(x, y, M[3])
        t.put(2, 2, M[4])
    for (x, y) in ((6, 6), (10, 5)):
        t.put(x, y, (40, 30, 10)); t.put(x + 1, y, (240, 200, 40))
    return t


def cuivre():
    t = tex_bruit('#c87a42', 0.15, 7)
    for y in (3, 11):
        for x in range(16):
            t.put(x, y, ramp('#8a4a22')[2])
    return t


def fonte():
    return tex_bruit('#3a3a42', 0.18, 9)


def liquide(couleur, graine=11):
    t = tex_bruit(couleur, 0.1, graine)
    for (x, y) in ((3, 4), (10, 9), (6, 13)):
        t.put(x, y, ramp(couleur)[4])
    return t


POTAGER_OBJETS = {
    'graine_fraise': lambda: graines(ramp('#f2e070'), 'rond', 5), 'graine_myrtille': lambda: graines(ramp('#5a4a6a'), 'rond', 5),
    'graine_oignon': lambda: graines(ramp('#2a2420', ecart=0.3), 'pointu', 4), 'graine_ail': lambda: graines(ramp('#f0e8e0', ecart=0.12), 'grain', 3),
    'graine_chou': lambda: graines(ramp('#5a3a2a'), 'rond', 5), 'graine_mais': lambda: graines(ramp('#f2c832', ecart=0.2), 'plat', 4),
    'graine_haricot': lambda: graines(ramp('#e8e0c8', ecart=0.12), 'grain', 4, marque=hx('#3a2a1a')),
    'graine_radis': lambda: graines(ramp('#8a4a3a'), 'rond', 5), 'graine_orge': lambda: graines(ramp('#d8c070'), 'long', 4),
    'graine_coton': lambda: graines(ramp('#e8e4dc', ecart=0.1), 'grain', 4, marque=hx('#5a4a3a')),
    'graine_lin': lambda: graines(ramp('#a07848'), 'pointu', 5), 'graine_camomille': lambda: graines(ramp('#c8c098'), 'long', 4),
    'graine_the': lambda: graines(ramp('#6a4a2a'), 'rond', 4, marque=hx('#8ad04a')), 'graine_houblon': lambda: graines(ramp('#7a6a3a'), 'grain', 4),
    'graine_raisin': lambda: graines(ramp('#8a5a3a'), 'pointu', 4),
    'fraise': o_fraise, 'myrtille': o_myrtille, 'oignon': o_oignon, 'gousse_ail': o_ail, 'chou': o_chou, 'epi_mais': o_mais,
    'haricots': o_haricots, 'radis': o_radis, 'orge': o_orge, 'coton': o_coton, 'fibre_lin': o_lin, 'fleur_camomille': o_camomille,
    'feuille_the': o_the, 'cone_houblon': o_houblon, 'grappe_raisin': o_raisin,
    'confiture_fraise': lambda: pot('#d82030'), 'tarte_myrtille': lambda: tarte('#3a4a9a', ((6, 8), (9, 7), (10, 9))),
    'soupe_oignon': lambda: bol('#c89048', ((5, 7, hx('#f0e0b0')), (8, 8, hx('#f0e0b0')), (11, 7, hx('#a06a2a')))),
    'pain_ail': lambda: pain('#d89a52', ((6, 9, hx('#6aa060')), (10, 10, hx('#6aa060')), (8, 8, hx('#f0e8e0')))),
    'soupe_chou': lambda: bol('#9ac878', ((5, 7, hx('#d8f0c0')), (9, 8, hx('#6aa88a')), (11, 7, hx('#f0a040')))),
    'pop_corn': o_pop_corn, 'pain_mais': lambda: pain('#f0c040', ((6, 9, hx('#f8e080')), (10, 10, hx('#f8e080')))),
    'cassoulet': lambda: bol('#a8582a', ((5, 7, hx('#f0e8d0')), (7, 8, hx('#f0e8d0')), (9, 7, hx('#6a3018')), (11, 8, hx('#f0e8d0')))),
    'salade_radis': lambda: bol('#7ccc4a', ((5, 7, hx('#e0406a')), (8, 8, hx('#f8e0e8')), (11, 7, hx('#e0406a'))), bois='#b8a080'),
    'galette_orge': galette, 'toile_lin': toile_lin,
    'tisane_camomille': lambda: tasse('#e8d070'), 'tasse_the': lambda: tasse('#7a8a3a'),
    'jus_raisin': lambda: fiole('#7a2a8a', bouchon='#8a5a32'),
    'riz_saute': lambda: bol('#f0e0b0', ((5, 7, hx('#d8a040')), (8, 8, hx('#6aa060')), (11, 7, hx('#f8f4e8'))), bois='#8a3a2a'),
    'faucille': o_faucille, 'arrosoir': o_arrosoir, 'sac_graines': o_sac, 'herbier': o_herbier,
    'fumier': lambda: tas('#6a4a2a', ((5, 10), (10, 9), (8, 7)), '#8ac05a'),
    'cendre_dragon': lambda: tas('#4a4048', ((5, 11), (9, 9), (11, 12), (7, 8)), '#ff7a2a'),
    'compost_verdoyant': lambda: tas('#4a6a2a', ((5, 10), (10, 9), (8, 7), (12, 12)), '#f080c0'),
    'guano_rat': lambda: tas('#8a8070', ((5, 11), (10, 10)), '#e8e0c0'),
    'miel_fleurs': lambda: pot('#f2a820', '#c89048'), 'miel_lavande': lambda: pot('#c8a0e8', '#8b5fd0'),
    'miel_arcanique': lambda: pot('#b45cff', '#45e0d0'),
    'essence_vie': lambda: fiole('#5ad06a', bouchon='#c8a060', etoiles=((3, 4),)),
    'essence_feu': lambda: fiole('#ff7a1a', bouchon='#3a2a22', etoiles=((13, 4),)),
    'essence_givre': lambda: fiole('#9ae8ff', bouchon='#e0f4ff', etoiles=((3, 3), (13, 5))),
    'essence_arcane': lambda: fiole('#9a4aff', bouchon='#45e0d0', etoiles=((3, 3), (13, 4))),
    'essence_ombre': lambda: fiole('#2a1a3a', bouchon='#5a3a5a', etoiles=((13, 4),)),
}

TEXTURES_BLOCS = {
    'terreau': terreau, 'terreau_laboure': terreau_laboure, 'ruche_cote': ruche_cote, 'ruche_haut': ruche_haut,
    'ruche_face': lambda: ruche_face(False), 'ruche_face_pleine': lambda: ruche_face(True), 'cuivre': cuivre, 'fonte': fonte,
    'eau_chaudron': lambda: liquide('#3a6ad0'), 'potion_chaudron': lambda: liquide('#9a5ad0', 12),
}
