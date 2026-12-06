"""Les grandes plantes (mais, haricot, cotonnier, houblon, vigne) : stades 3 et 4 dessines sur 16x32,
puis coupes en deux textures (bas = <nom>_<s>.png, haut = <nom>_<s>_haut.png)."""
import math
from pixel import Toile, ramp, ellipse
from plantes import tige, tampon

B = 31  # le sol, en bas de la grande toile


def grande():
    return Toile(16, 32)


def mais(s):
    """Mais : trois grandes tiges, larges feuilles retombantes, epis dans leurs spathes, panache dore."""
    t = grande()
    V = ramp('#5aa83a') if s == 2 else ramp('#86a84a')
    h = {2: 22, 3: 30}[s]
    for x, dh in ((3, -2), (8, 0), (13, -3)):
        p = tige(t, x, h + dh, 0, V, y0=B)
        for k in range(len(p)):  # tige plus epaisse en bas
            if k < len(p) * 0.6:
                t.put(p[k][0] + 1, p[k][1], V[1])
        for i in range(3, len(p) - 3, 4):
            d = 1 if (i // 4 + x) % 2 else -1
            tampon(t, p[i][0] + (2 if d > 0 else -1), p[i][1], 'tombante', d, V)
        x2, y2 = p[-1]
        P = ramp('#d8b860') if s == 3 else ramp('#c8d880')
        t.put(x2, y2 - 1, P[3])
        t.put(x2 - 1, y2, P[2]); t.put(x2 + 1, y2, P[3])
        t.put(x2 - 2, y2 + 1, P[1]); t.put(x2 + 2, y2 + 1, P[2])
        if s == 3:
            J = ramp('#f2c832', ecart=0.22)
            S = ramp('#a8b860')
            y = y2 + 9
            ex = x + (1 if x < 12 else -2)
            pts = [(ex, y + k) for k in range(4)] + [(ex + 1, y + k) for k in range(1, 4)]
            t.forme(pts, J)
            t.put(ex, y, J[4])
            t.put(ex + 1, y - 1, ramp('#c89a58')[2])  # barbe de l'epi
            t.put(ex - 1 if x < 12 else ex + 2, y + 2, S[2]); t.put(ex - 1 if x < 12 else ex + 2, y + 3, S[1])
        elif s == 2:
            y = y2 + 10
            t.forme([(x + 1, y), (x + 1, y + 1), (x + 1, y + 2)], ramp('#9ac860'))
    return t


def haricot(s):
    """Haricot grimpant : deux rames, liane en spirale, feuilles en coeur, fleurs puis cosses vertes."""
    t = grande()
    R = ramp('#a07848')
    V = ramp('#4fa03a')
    h = {2: 21, 3: 28}[s]
    for x in (4, 12):
        t.ligne([(x, B), (x, B - h - 1)], R[2])
        t.put(x, B - h - 2, R[3])
        pts = [(x + round(1.4 * math.sin(i * 0.8)), B - i) for i in range(h)]
        for (a, b) in pts:
            if (a, b) not in t.px:
                t.put(a, b, V[1])
        for i in range(2, h, 3):
            d = 1 if i % 2 else -1
            tampon(t, pts[i][0] + d, pts[i][1], 'ronde', d, V)
        if s == 2:
            for i in (7, 14, 19):
                a, b = pts[i]
                t.put(a - 1, b, ramp('#f4f0f8')[3]); t.put(a - 1, b - 1, ramp('#e8b8d8')[3])
        if s == 3:
            C = ramp('#7ac040', ecart=0.18)
            for i in (4, 9, 14, 19, 24):
                a, b = pts[i]
                d = 2 if i % 2 else -2
                t.forme([(a + d, b), (a + d, b + 1), (a + d, b + 2), (a + d, b + 3), (a + d + (1 if d > 0 else -1), b + 4)], C)
    return t


def coton(s):
    """Cotonnier : arbuste ramifie, feuilles lobees, capsules qui eclatent en boules blanches."""
    t = grande()
    Bo = ramp('#7a5a3a')
    V = ramp('#4f8a3a')
    h = {2: 19, 3: 24}[s]
    p = tige(t, 8, h, 0, Bo, y0=B)
    for k in range(len(p) // 2):
        t.put(p[k][0] + 1, p[k][1], Bo[1])
    bouts = [p[-1]]
    for i, d in ((5, -1), (9, 1), (13, -1), (17, 1), (20, -1)):
        if i >= len(p) - 1:
            continue
        x0, y0 = p[i]
        n = 5 if i < 15 else 3
        br = [(x0 + d * k, y0 - k // 2) for k in range(1, n + 1)]
        for (a, b) in br:
            t.put(a, b, Bo[2])
        bouts.append(br[-1])
        tampon(t, br[len(br) // 2][0], br[len(br) // 2][1] - 1, 'moyenne', d, V)
    for i in range(3, len(p) - 2, 4):
        d = -1 if i % 8 == 3 else 1
        tampon(t, p[i][0] + d, p[i][1], 'petite', d, V)
    for (x, y) in bouts:
        if s == 2:
            t.forme([(x, y - 1), (x - 1, y - 1), (x, y - 2), (x + 1, y - 1)], ramp('#6a8a3a'))
        else:
            t.forme(ellipse(x, y - 2, 1.6, 1.5), ramp('#f6f4ee', ecart=0.08))
            t.put(x - 1, y, ramp('#6a4a2a')[2]); t.put(x + 1, y, ramp('#6a4a2a')[2])
    return t


def houblon(s):
    """Houblon : deux ficelles jusqu'en haut, liane enroulee, feuilles dentelees, grappes de cones vert pale."""
    t = grande()
    V = ramp('#4f9a3a')
    h = {2: 22, 3: 31}[s]
    for x in (4, 11):
        t.ligne([(x, B), (x, 0)], ramp('#c8b080')[2])
        pts = [(x + round(1.2 * math.sin(i * 1.0)), B - i) for i in range(h)]
        for (a, b) in pts:
            t.put(a, b, V[1])
        for i in range(1, h, 3):
            d = 1 if i % 2 else -1
            tampon(t, pts[i][0] + d, pts[i][1], 'dentelee', d, V)
        if s == 3:
            C = ramp('#b8d870', ecart=0.18)
            for i in (6, 11, 16, 21, 26):
                a, b = pts[i]
                d = 2 if i % 2 == 0 else -2
                t.forme([(a + d, b), (a + d - 1, b + 1), (a + d, b + 1), (a + d + 1, b + 1), (a + d, b + 2), (a + d, b + 3)], C)
    return t


def raisin(s):
    """Vigne : cep tordu sur un echalas, sarments en V, feuilles decoupees, grappes violettes qui pendent."""
    t = grande()
    Bo = ramp('#6a4a32')
    V = ramp('#5a9a3a')
    E = ramp('#b09870')
    t.ligne([(13, B), (13, 6)], E[2])  # echalas
    h = {2: 19, 3: 22}[s]
    pts = [(8 + round(1.5 * math.sin(i * 0.45)), B - i) for i in range(h)]
    for k, (a, b) in enumerate(pts):
        t.put(a, b, Bo[2])
        if k < h * 0.6:
            t.put(a + 1, b, Bo[1])
    top = pts[-1]
    for bx in (1, 15):
        t.ligne([top, ((top[0] + bx) // 2, top[1] - 2), (bx, top[1] + 1)], Bo[2])
    t.ligne([pts[h // 2], (2, pts[h // 2][1] - 3)], Bo[2])
    feuilles = [(3, top[1] - 1, -1), (12, top[1] - 1, 1), (8, top[1] - 2, 1), (5, top[1] + 3, -1), (11, top[1] + 3, 1),
                (3, pts[h // 2][1] - 3, -1), (10, pts[h // 2][1] - 1, 1)]
    for (x, y, d) in feuilles:
        tampon(t, x, y, 'dentelee', d, V)
    col = ramp('#9ac860') if s == 2 else ramp('#6a2a8a', ecart=0.25)
    for (gx, gy) in ((4, top[1] + 5), (12, top[1] + 5), (6, pts[h // 2][1] + 1)):
        n = 3 if s == 2 else 5
        g = []
        for j in range(n):
            w = max(1, (n - j + 1) // 2 + (1 if j < 2 else 0))
            for i in range(w):
                g.append((gx - w // 2 + i, gy + j))
        t.forme(g, col)
        t.put(gx - 1, gy, col[4])
        t.put(gx, gy - 1, Bo[2])
    return t


HAUTES = {'mais': mais, 'haricot': haricot, 'coton': coton, 'houblon': houblon, 'raisin': raisin}


def couper(t):
    """Renvoie (bas, haut) en toiles 16x16."""
    bas, haut = Toile(), Toile()
    for (x, y), c in t.px.items():
        if y >= 16:
            bas.px[(x, y - 16)] = c
        else:
            haut.px[(x, y)] = c
    return bas, haut
