"""Les 15 plantes « du potager » (2e lot) : 4 stades chacune."""
import math
from pixel import Toile, ramp, ellipse
from plantes import toile, tige, feuille, tampon, lame, pousse, fruit_rond, VERT, VERT_JEUNE, VERT_FONCE, VERT_GRIS, TIGE


def fraise(s):
    """Fraisier : touffe basse a feuilles trilobees, fleurs blanches puis fraises rouges qui pendent."""
    t = toile()
    V = ramp('#4c9a34')
    if s == 0:
        pousse(t, 8, VERT_JEUNE, 2)
        return t
    for x, d in ((6, -1), (10, 1), (8, 1), (3, -1), (13, 1)):
        if s == 1 and x in (3, 13):
            continue
        tampon(t, x, 14 - (0 if x in (3, 13) else 1), 'ronde' if s > 1 else 'petite', d, V)
    if s == 2:
        for (x, y) in ((4, 9), (11, 8)):
            t.forme([(x, y), (x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)], ramp('#f4f2ea', ecart=0.1))
            t.put(x, y, ramp('#f2d23a')[3])
    if s == 3:
        R = ramp('#e2283a', ecart=0.22)
        for (x, y) in ((2, 12), (6, 10), (11, 11), (14, 12), (8, 13)):
            t.put(x, y - 1, V[3])
            t.forme([(x - 1, y), (x, y), (x + 1, y), (x - 1, y + 1), (x, y + 1), (x + 1, y + 1), (x, y + 2)], R)
            t.put(x - 1, y, R[4]); t.put(x + 1, y + 1, ramp('#f2e070')[3])
    return t


def myrtille(s):
    """Myrtillier : petit buisson ligneux, baies bleu nuit poudrees."""
    t = toile()
    B = ramp('#6a4a3a')
    V = ramp('#3f8a4a')
    if s == 0:
        pousse(t, 8, V, 3)
        return t
    h = {1: 6, 2: 10, 3: 11}[s]
    for x, c in ((4, -1.5), (8, 0), (12, 1.5)):
        p = tige(t, x, h - abs(x - 8) // 3, c, B)
        for i in range(1, len(p), 2):
            d = 1 if (i + x) % 4 < 2 else -1
            tampon(t, p[i][0] + d, p[i][1], 'petite', d, V)
    if s >= 2:
        col = ramp('#8fb0d8') if s == 2 else ramp('#3a4a9a', ecart=0.25)
        pos = ((3, 7), (7, 5), (11, 8), (13, 5), (6, 10), (10, 3)) if s == 3 else ((4, 8), (11, 6), (8, 4))
        for (x, y) in pos:
            t.forme([(x, y), (x + 1, y), (x, y + 1), (x + 1, y + 1)], col)
            t.put(x, y, col[4])
    return t


def bulbe(t, x, y, rp, w=2.2, h=1.8):
    t.forme(ellipse(x, y, w, h), rp)
    t.put(round(x - w * 0.5), round(y - h * 0.4), rp[4])


def oignon(s):
    """Oignon : fanes tubulaires bleu-vert, bulbe dore qui sort de terre."""
    t = toile()
    F = ramp('#5a9a6a')
    if s == 0:
        for x in (6, 9):
            lame(t, x, 3, 0, F)
        return t
    h = {1: 7, 2: 10, 3: 9}[s]
    for x, c in ((3, -1), (6, -0.5), (8, 0), (10, 0.5), (13, 1)):
        lame(t, x, h - (abs(x - 8) // 2), c * (2.5 if s == 3 else 1), F if s < 3 else ramp('#8a9a5a'))
    if s >= 2:
        for x in (4, 12) if s == 2 else (4, 8, 12):
            bulbe(t, x, 14, ramp('#d8a040', ecart=0.22), 2.2 if s == 3 else 1.6, 1.6)
    return t


def ail(s):
    """Ail : feuilles plates, hampe qui s'enroule, tetes blanc-rose."""
    t = toile()
    F = ramp('#6aa060')
    if s == 0:
        for x in (7, 10):
            lame(t, x, 3, 0.5, F)
        return t
    h = {1: 7, 2: 11, 3: 11}[s]
    for x, c in ((3, -1.5), (7, -1), (9, 1), (13, 1.5)):
        lame(t, x, h - 3, c, F)
    if s >= 2:
        pts = [(8 + round(2 * math.sin(i * 0.7)), 15 - i) for i in range(h)]
        t.ligne(pts, F[2])
        x, y = pts[-1]
        t.forme([(x, y - 1), (x - 1, y), (x, y), (x + 1, y)], ramp('#e0e0d0') if s == 2 else ramp('#d8b0e0'))
    if s == 3:
        for x in (4, 12):
            bulbe(t, x, 14, ramp('#f0e8e0', ecart=0.12), 1.8, 1.5)
            t.put(x, 13, ramp('#c88ab0')[2])
    return t


def chou(s):
    """Chou : feuilles cireuses bleu-vert qui se referment en une grosse pomme."""
    t = toile()
    E = ramp('#6aa88a', ecart=0.2)
    C = ramp('#a8d89a')
    if s == 0:
        tampon(t, 7, 15, 'petite', -1, E)
        tampon(t, 9, 15, 'petite', 1, E)
        return t
    if s == 1:
        tampon(t, 7, 15, 'moyenne', -1, E)
        tampon(t, 9, 15, 'moyenne', 1, E)
        return t
    r = 3.0 if s == 2 else 4.2
    tampon(t, 4, 15, 'grande', -1, E)
    tampon(t, 12, 15, 'grande', 1, E)
    t.forme(ellipse(8, 15 - r, r + 1, r), E)
    t.forme(ellipse(8, 15 - r, r - 0.6, r - 1), C)
    t.ligne([(8, round(15 - 2 * r + 1)), (8, 14)], C[1])
    t.put(6, round(15 - r) - 1, C[4])
    return t


def mais(s):
    """Mais : grandes tiges a larges feuilles, epis jaunes dans leurs spathes, panache au sommet."""
    t = toile()
    V = ramp('#5aa83a') if s < 3 else ramp('#8aa84a')
    if s == 0:
        pousse(t, 7, VERT_JEUNE, 3)
        return t
    h = {1: 7, 2: 12, 3: 15}[s]
    for x in (3, 8, 13):
        p = tige(t, x, h - (0 if x == 8 else 1), 0, V)
        for i in range(2, len(p) - 2, 3):
            d = 1 if (i // 3 + x) % 2 else -1
            tampon(t, p[i][0] + d, p[i][1], 'tombante', d, V)
        if s >= 2:
            x2, y2 = p[-1]
            t.put(x2 - 1, y2, ramp('#d8c070')[3]); t.put(x2 + 1, y2, ramp('#d8c070')[2]); t.put(x2, y2 - 1, ramp('#e8d890')[3])
        if s == 3:
            J = ramp('#f2c832', ecart=0.22)
            y = 7
            t.forme([(x + 1, y), (x + 2, y), (x + 1, y + 1), (x + 2, y + 1), (x + 1, y + 2), (x + 2, y + 2), (x + 1, y + 3)], J)
            t.put(x + 1, y, J[4]); t.put(x + 3, y + 1, V[3]); t.put(x + 3, y + 2, V[2])
    return t


def haricot(s):
    """Haricot grimpant : liane sur une rame, feuilles en coeur, cosses vertes pendantes."""
    t = toile()
    R = ramp('#a07848')
    V = ramp('#4fa03a')
    if s == 0:
        pousse(t, 8, VERT_JEUNE, 3)
        return t
    h = {1: 7, 2: 12, 3: 14}[s]
    for x in (4, 12):
        t.ligne([(x, 15), (x, 15 - h)], R[2])
        pts = [(x + round(1.3 * math.sin(i * 0.9)), 15 - i) for i in range(h)]
        for (a, b) in pts:
            if (a, b) not in t.px:
                t.put(a, b, V[1])
        for i in range(2, h, 3):
            d = 1 if i % 2 else -1
            tampon(t, pts[i][0] + d, pts[i][1], 'ronde' if s > 1 else 'petite', d, V)
        if s == 3:
            C = ramp('#7ac040')
            for i in (4, 8, 11):
                if i < h:
                    a, b = pts[i]
                    t.forme([(a + 2, b), (a + 2, b + 1), (a + 2, b + 2), (a + 3, b + 3)], C)
        if s == 2:
            t.put(pts[-2][0] + 1, pts[-2][1], ramp('#f0f0f0')[3])
    return t


def radis(s):
    """Radis : petite rosette, racine rose-rouge qui depasse."""
    t = toile()
    V = ramp('#5aa83a')
    if s == 0:
        pousse(t, 8, VERT_JEUNE, 2)
        return t
    for x in ((8,) if s == 1 else (4, 11)):
        tampon(t, x - 1, 13, 'moyenne' if s > 1 else 'petite', -1, V)
        tampon(t, x + 1, 13, 'moyenne' if s > 1 else 'petite', 1, V)
        t.ligne([(x, 14), (x, 11)], V[2])
        if s >= 2:
            r = 1.6 if s == 2 else 2.2
            t.forme(ellipse(x, 15 - r + 1, r, r - 0.2), ramp('#e0406a', ecart=0.22))
            t.put(x - 1, 14 - round(r) + 1, (255, 200, 210))
    return t


def orge(s):
    """Orge : epis barbus qui s'inclinent, vert puis blond."""
    t = toile()
    V = VERT_JEUNE if s < 3 else ramp('#b0a050')
    if s == 0:
        for x, h in ((5, 3), (8, 4), (11, 3)):
            lame(t, x, h, 0, VERT_JEUNE)
        return t
    hs = {1: 6, 2: 11, 3: 13}[s]
    for i, x in enumerate((2, 5, 8, 11, 14)):
        p = lame(t, x, hs - (i % 2) * 2, (1 if s == 3 else 0.4) * (1 if i % 2 else -1) * 0 + (1.5 if s == 3 else 0), V)
        if s >= 2:
            E = ramp('#c8c060') if s == 2 else ramp('#e8c870', ecart=0.2)
            x2, y2 = p[-1]
            for k in range(4):
                t.put(x2, y2 + k, E[3] if k % 2 == 0 else E[2])
            # barbes
            for k in range(3):
                t.put(x2 - 1, y2 - 1 - k, E[1] if s == 3 else E[2])
                t.put(x2 + 1, y2 - 1 - k, E[4] if s == 3 else E[3])
    return t


def coton(s):
    """Cotonnier : arbuste aux feuilles lobees, capsules qui s'ouvrent en boules blanches."""
    t = toile()
    B = ramp('#7a5a3a')
    V = ramp('#4f8a3a')
    if s == 0:
        pousse(t, 8, VERT_JEUNE, 3)
        return t
    h = {1: 7, 2: 11, 3: 12}[s]
    for x, c in ((4, -1), (8, 0), (12, 1)):
        p = tige(t, x, h - abs(x - 8) // 3, c, B)
        for i in range(2, len(p) - 1, 3):
            d = 1 if (i // 3 + x) % 2 else -1
            tampon(t, p[i][0] + d, p[i][1], 'moyenne', d, V)
        x2, y2 = p[-1]
        if s == 2:
            t.forme([(x2, y2), (x2, y2 - 1), (x2 + 1, y2)], ramp('#6a8a3a'))
        if s == 3:
            t.forme(ellipse(x2, y2 - 1, 1.7, 1.5), ramp('#f4f2ec', ecart=0.1))
            t.put(x2 - 1, y2 + 1, ramp('#6a4a2a')[2]); t.put(x2 + 1, y2 + 1, ramp('#6a4a2a')[2])
    return t


def lin(s):
    """Lin : tiges fines et droites, petites fleurs bleu ciel."""
    t = toile()
    V = ramp('#6aa860')
    if s == 0:
        for x in (6, 8, 10):
            lame(t, x, 3, 0, VERT_JEUNE)
        return t
    hs = {1: 6, 2: 11, 3: 13}[s]
    for i, x in enumerate((1, 4, 6, 9, 11, 14)):
        p = lame(t, x, hs - (i % 3), 0, V)
        for k in range(2, len(p) - 1, 3):
            t.put(x + (1 if k % 2 else -1), p[k][1], V[3])
        if s >= 2:
            x2, y2 = p[-1]
            if s == 2:
                t.put(x2, y2 - 1, ramp('#6a9ad8')[2])
            else:
                t.forme([(x2, y2 - 2), (x2 - 1, y2 - 1), (x2 + 1, y2 - 1), (x2, y2 - 1)], ramp('#6aa8f0', ecart=0.2))
                t.put(x2, y2 - 1, ramp('#f2e070')[3])
    return t


def camomille(s):
    """Camomille : feuillage plumeux, petites marguerites blanches a coeur jaune."""
    t = toile()
    V = ramp('#7ab04a')
    if s == 0:
        pousse(t, 8, VERT_JEUNE, 2)
        return t
    hs = {1: 6, 2: 10, 3: 11}[s]
    for i, x in enumerate((2, 5, 8, 11, 14)):
        p = lame(t, x, hs - (i % 2) * 2, (1 if i % 2 else -1) * 0.6, V)
        for k in range(1, len(p) - 1, 2):
            t.put(p[k][0] + (1 if k % 4 == 1 else -1), p[k][1], V[3])
        if s >= 2:
            x2, y2 = p[-1]
            if s == 2:
                t.put(x2, y2 - 1, ramp('#e0e070')[2])
            else:
                t.forme([(x2, y2 - 2), (x2 - 1, y2 - 1), (x2 + 1, y2 - 1), (x2, y2)], ramp('#f6f6f0', ecart=0.08))
                t.put(x2, y2 - 1, ramp('#f2c832')[3])
    return t


def the(s):
    """Theier : arbuste dense aux feuilles vernissees, pousses tendres au sommet."""
    t = toile()
    B = ramp('#6a4a2a')
    V = ramp('#2f7a3a', ecart=0.22)
    J = ramp('#8ad04a')
    if s == 0:
        pousse(t, 8, J, 3)
        return t
    h = {1: 6, 2: 9, 3: 11}[s]
    for x, c in ((4, -1), (8, 0), (12, 1)):
        tige(t, x, 4, c * 0.5, B)
    r = {1: (3.5, 2.5), 2: (5.5, 3.5), 3: (6.8, 4.4)}[s]
    cy = 15 - 3 - r[1]
    t.forme(ellipse(8, cy, r[0], r[1]), V)
    for (dx, dy) in ((-3, -1), (2, -2), (0, 1), (4, 1), (-5, 1)):
        if (8 + dx, round(cy + dy)) in t.px:
            t.put(8 + dx, round(cy + dy), V[3])
    if s == 3:
        for (dx) in (-5, -2, 1, 4):
            y = round(cy - r[1])
            t.forme([(8 + dx, y), (8 + dx, y - 1), (9 + dx, y - 1)], J)
    return t


def houblon(s):
    """Houblon : liane grimpante sur une ficelle, cones vert pale en grappes."""
    t = toile()
    V = ramp('#4f9a3a')
    if s == 0:
        pousse(t, 8, VERT_JEUNE, 3)
        return t
    h = {1: 8, 2: 14, 3: 15}[s]
    for x in (4, 11):
        t.ligne([(x, 15), (x, 0)], ramp('#c8b080')[2])
        pts = [(x + round(1.2 * math.sin(i * 1.0)), 15 - i) for i in range(h)]
        for (a, b) in pts:
            t.put(a, b, V[1])
        for i in range(1, h, 3):
            d = 1 if i % 2 else -1
            tampon(t, pts[i][0] + d, pts[i][1], 'dentelee' if s > 1 else 'petite', d, V)
        if s == 3:
            C = ramp('#b8d870', ecart=0.18)
            for i in (5, 9, 13):
                a, b = pts[i]
                t.forme([(a + 2, b), (a + 1, b + 1), (a + 2, b + 1), (a + 3, b + 1), (a + 2, b + 2)], C)
    return t


def raisin(s):
    """Vigne : sarment tordu, feuilles decoupees, grappes violettes."""
    t = toile()
    B = ramp('#6a4a32')
    V = ramp('#5a9a3a')
    if s == 0:
        pousse(t, 8, VERT_JEUNE, 3)
        return t
    h = {1: 7, 2: 11, 3: 12}[s]
    pts = [(8 + round(1.5 * math.sin(i * 0.6)), 15 - i) for i in range(h)]
    for (a, b) in pts:
        t.put(a, b, B[2])
    top = pts[-1]
    t.ligne([top, (3, top[1] + 1), (1, top[1] + 3)], B[2])
    t.ligne([top, (13, top[1] + 1), (15, top[1] + 3)], B[2])
    for (x, y, d) in ((3, top[1] + 1, -1), (12, top[1] + 1, 1), (8, top[1] - 1, 1), (6, top[1] + 4, -1), (10, top[1] + 4, 1)):
        tampon(t, x, y, 'dentelee' if s > 1 else 'petite', d, V)
    if s >= 2:
        col = ramp('#9ac860') if s == 2 else ramp('#6a2a8a', ecart=0.25)
        for (gx, gy) in ((4, top[1] + 4), (12, top[1] + 4)):
            n = 3 if s == 2 else 4
            pts2 = []
            for j in range(n):
                w = n - j
                for i in range(w):
                    pts2.append((gx - w // 2 + i, gy + j))
            t.forme(pts2, col)
            t.put(gx - 1, gy, col[4])
    return t


POTAGER = {'fraise': fraise, 'myrtille': myrtille, 'oignon': oignon, 'ail': ail, 'chou': chou, 'mais': mais, 'haricot': haricot,
           'radis': radis, 'orge': orge, 'coton': coton, 'lin': lin, 'camomille': camomille, 'the': the, 'houblon': houblon, 'raisin': raisin}
