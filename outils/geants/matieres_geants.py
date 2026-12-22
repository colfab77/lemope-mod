"""Matieres des geants vikings (v_...) et des trolls (t_...).

On reprend les types de matieres_epique (poil, meche, peau, corne, metal, bois, cuir, glace, lueur, plume...) et on ajoute :
- maille (anneaux), lamelle (petites plaques lacees), tissu (carreaux tisses), galon (bande brodee a noeuds nordiques) ;
- rune (metal grave de runes lumineuses), pigment (dessin sur fond vide : spirales, entrelacs ; lueur en option) ;
- ecu (face peinte d'un bouclier rond), voile (toile rayee, bas dechire), regard (oeil enfonce, iris allume) ;
- mousse (coussin vert aux bords irreguliers), roche (blocs fissures, lichen), ecorce, chapeau (champignon a pois), planche.
"""
import numpy as np
import chemins_geants  # noqa: F401
import matieres_epique
import texture
from texture import noise2
from matieres_epique import _fonce as F, _axe, _mix, SIDE

M = {}


def pose(d):
    M.update(d)
    for n, v in d.items():
        texture.PAL[n] = v[1]


def poils(p, dos, clair, bout):
    """Une chevelure ou une fourrure : volume et trois sortes de meches."""
    return {p: ('poil', dos, F(dos, 0.62)), p + '_m': ('meche', F(dos, 0.8), dos, clair), p + '_c': ('meche', dos, clair, bout), p + '_t': ('tresse', clair, F(dos, 0.62))}


def peaux(p, base, clair, ombre, froid):
    return {p: ('peau', base, F(base, 0.86)), p + '_c': ('peau', clair, base), p + '_o': ('peau', ombre, F(ombre, 0.8)), p + '_r': ('peau', froid, base)}


COMMUN = {
    'v_fer': ('metal', (96, 102, 118), (196, 206, 222)), 'v_fer2': ('metal', (58, 62, 76), (132, 140, 158)), 'v_acier': ('metal', (150, 160, 178), (238, 244, 252)),
    'v_or': ('metal', (206, 148, 48), (255, 232, 140)), 'v_or2': ('metal', (140, 88, 32), (220, 164, 72)), 'v_galon_or': ('galon', (172, 116, 36), (255, 222, 122)),
    'v_maille': ('maille', (108, 114, 130), (44, 48, 60)), 'v_lamelle': ('lamelle', (118, 124, 142), (54, 40, 36), (206, 148, 48)),
    'v_cuir': ('cuir', (92, 56, 38), (52, 30, 22)), 'v_cuir2': ('cuir', (58, 40, 34), (30, 20, 18)), 'v_sangle': ('cuir', (124, 78, 46), (70, 40, 26)),
    'v_toile': ('tissu', (126, 104, 78), (96, 76, 58), (150, 128, 98)), 'v_bois': ('bois', (110, 74, 46), (68, 42, 28)), 'v_bois2': ('bois', (76, 50, 36), (44, 28, 22)),
    'v_os': ('corne', (198, 180, 142), (244, 234, 208)), 'v_os2': ('corne', (120, 98, 78), (198, 180, 142)), 'v_dent': ('corne', (240, 228, 196), (200, 172, 120)),
    'v_ongle': ('corne', (92, 78, 72), (46, 38, 40)), 'v_vide': ('peau', (20, 14, 18), (8, 6, 10)), 'v_gueule': ('peau', (130, 34, 40), (80, 14, 26)), 'v_langue': ('peau', (200, 84, 88), (160, 50, 62)),
    'v_glace': ('glace', (150, 206, 238), (240, 252, 255)), 'v_corde': ('corde', (170, 140, 92), (104, 78, 46)), 'v_rouille': ('metal', (92, 66, 58), (168, 124, 96)),
    'v_neige': ('duvet', (238, 244, 252), (198, 214, 234)),
}
pose(COMMUN)
texture.PAL['v_iris'] = (120, 220, 255)
_suivant = texture.paint_face


def _runes(rng, w, h, xx, yy, bord):
    """Colonne ou ligne de vraies runes (fut vertical et une ou deux branches obliques)."""
    m = np.zeros((h, w), bool)
    vert = h >= w
    L, l = (h, w) if vert else (w, h)
    g = np.zeros((L, l), bool)
    c = l // 2
    pas = 7
    for y0 in range(2, L - 6, pas):
        g[y0:y0 + 5, c - 1] = True
        k = rng.randint(4)
        for i in range(3):
            for dx, dy in (((0, i), (0, i + 2)), ((0, i), (0, 4 - i)), ((0, 2 - i), (0, 4 - i)), ((0, i), (-2, i)))[k]:
                x_, y_ = c + dx + (i if dx == 0 else 0), y0 + dy
                if 0 <= x_ < l and 0 <= y_ < L:
                    g[y_, x_] = True
    m = g if vert else np.rot90(g)[:h, :w]
    return m & (bord > 0)


def paint_face(img, glow, c, f, u, v, w, h):
    if c.mat not in M:
        return _suivant(img, glow, c, f, u, v, w, h)
    d = M[c.mat]
    typ = d[0]
    a, b = np.array(d[1], float), np.array(d[2], float)
    rng = np.random.RandomState((c.seed * 31 + sum(ord(x) for x in f) * 7) % 2**31)
    yy, xx = np.mgrid[0:h, 0:w]
    gx, gy = (xx + 0.5) / w, (yy + 0.5) / h
    bord = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    grain = rng.rand(h, w) - 0.5
    n = noise2(w, h, c.seed * 13 + 1, 5)
    n2 = noise2(w, h, c.seed * 7 + 3, 2.2)
    A = np.broadcast_to(a, (h, w, 3))
    alpha, lum = np.full((h, w), 255.0), np.zeros((h, w), bool)
    cote = f in SIDE
    t, s = _axe(f, w, h)
    if typ == 'maille':
        q = ((xx + (yy // 2 % 2)) % 2 == 0)
        col = np.where((q ^ (yy % 2 == 0))[..., None], a * (0.8 + 0.4 * n[..., None]), b)
        col = np.where(((yy % 2 == 0) & q)[..., None], np.minimum(a * 1.35 + 10, 255), col)
        col = col * (1.12 - gy * 0.32 if cote else np.ones((h, w)))[..., None]
    elif typ == 'lamelle':                                           # plaques en rangs decales, lacet et rivet dore
        ry, x_ = yy % 7, (xx + (yy // 7 % 2) * 2) % 5
        col = _mix(np.broadcast_to(np.minimum(a * 1.3 + 14, 255), (h, w, 3)), a * 0.66, ry / 6.0) * (0.9 + 0.25 * n)[..., None]
        col = np.where(((x_ == 0) | (ry == 6))[..., None], b, col)
        col = np.where(((x_ == 2) & (ry == 1))[..., None], np.array(d[3], float), col)
        col = col * (1.1 - gy * 0.22 if cote else np.ones((h, w)))[..., None]
    elif typ == 'tissu':
        cl = np.array(d[3], float)
        X, Y = (xx + c.seed) % 12, (yy + c.seed * 3) % 12
        col = np.array(A)
        ba, bb_ = X < 4, Y < 4
        col = np.where((ba ^ bb_)[..., None], (a + b) / 2, col)
        col = np.where((ba & bb_)[..., None], b, col)
        col = np.where(((X == 8) | (Y == 8))[..., None], col * 0.5 + cl * 0.5, col)
        col = col * (1 + 0.07 * (((xx + yy) % 2) * 2 - 1) + np.sin(xx * 0.7 + c.seed) * 0.07)[..., None]
        if len(d) > 4:                                               # bas effrange
            lim = 1 - 0.16 * noise2(max(w, h), 1, c.seed * 5, 1.3)[0][(xx if f in ('up', 'down') else yy)]
            alpha = np.where(t <= lim, 255.0, 0.0)
            col = np.where((np.abs(t - 0.82) < 0.05)[..., None], cl, col)
    elif typ == 'galon':                                             # entrelacs clair sur fond sombre, lisere
        q, r_, L, l = (xx, yy, w, h) if w >= h else (yy, xx, h, w)
        k = (r_ + 0.5) / l * 2 - 1
        o1, o2 = np.sin(q * 0.785) * 0.62, np.sin(q * 0.785 + np.pi) * 0.62
        ep_ = max(0.24, 1.2 / l)
        col = np.array(A * 0.62)
        col = np.where((np.abs(k - o1) < ep_)[..., None], b * 0.84, col)
        col = np.where((np.abs(k - o2) < ep_)[..., None], b, col)
        if l >= 6:
            col = np.where(((r_ == 0) | (r_ == l - 1))[..., None], b * 0.92, col)
        col = col * (1 + grain * 0.08)[..., None]
    elif typ == 'rune':
        diag = np.clip(1 - np.abs((gx + gy) * 0.8 - 0.6) * 3.2, 0, 1)
        lu = np.array(d[3], float)
        col = _mix(A * (1.06 - gy * 0.22)[..., None], b, diag * 0.55)
        col = np.where((bord == 0)[..., None], col * 0.62, col) * (1 + grain * 0.1)[..., None]
        if min(w, h) >= 5 and max(w, h) >= 9:
            lum = _runes(rng, w, h, xx, yy, bord)
            col = np.where(lum[..., None], lu, col)
    elif typ == 'pigment':                                           # d[3] : motif ; d[4] : lueur
        X, Y = gx * 2 - 1, gy * 2 - 1
        r, ang = np.hypot(X, Y), np.arctan2(Y, X)
        e_ = 2.0 / max(5, min(w, h))
        mo = d[3]
        if mo == 'spirale':
            m = (np.abs(((r * 2.6 - ang / (2 * np.pi)) % 1) - 0.5) < 0.20) & (r < 0.95)
        elif mo == 'entrelacs':
            k = np.sin(gy * np.pi * 3.0) * 0.62
            m = (np.abs(X - k) < e_ * 1.1) | (np.abs(X + k) < e_ * 1.1)
            m |= (np.abs(np.abs(X) - 0.92) < e_ * 0.6)
        elif mo == 'bandes':                                         # griffures en chevrons
            m = ((yy + np.abs(xx - w // 2) // 1) % 6 < 2) & (np.abs(X) < 0.95)
        else:                                                        # arbre : racines et branches
            br = np.abs(np.abs(X) - np.abs((Y * 2.2) % 1.1 - 0.1) * (0.5 + 0.5 * np.abs(Y))) < e_ * 0.8
            m = (np.abs(X) < e_ * 0.9) | (br & (np.abs(Y) > 0.12)) | (np.abs(r - 0.93) < e_ * 0.7)
        col = _mix(np.array(A), b, np.clip(n * 1.2 - 0.2, 0, 1))
        alpha = np.where(m, 255.0, 0.0)
        if len(d) > 4:
            lum = m
    elif typ == 'ecu':                                               # quartiers courbes, dragon enroule, usure
        cl, or_ = np.array(d[3], float), np.array(d[4], float)
        X, Y = gx * 2 - 1, gy * 2 - 1
        r, ang = np.hypot(X, Y), np.arctan2(Y, X)
        q = np.floor((ang + r * 1.1) / (np.pi / 3)).astype(int) % 2
        col = np.where((q == 0)[..., None], a, b)
        tour = np.abs(r - (0.62 + 0.10 * np.sin(ang * 6))) < 0.045
        tour2 = np.abs(r - (0.62 - 0.10 * np.sin(ang * 6))) < 0.045
        col = np.where((tour | tour2)[..., None], or_, col)
        col = np.where(((np.abs(r - 0.42) < 0.03) | (np.abs(r - 0.82) < 0.03))[..., None], cl, col)
        us = noise2(w, h, c.seed + 5, 3)
        planche_ = (xx % max(5, w // 9)) == 0
        col = np.where((planche_ | (us > 0.80))[..., None], col * 0.6 + np.array([80, 54, 38.]) * 0.4, col) * (0.88 + 0.26 * n + grain * 0.08)[..., None]
        rayure = np.abs((X * 0.8 + Y * 1.7 - 0.3)) < 0.025
        col = np.where((rayure & (np.abs(X) < 0.5))[..., None], np.array([54, 36, 28.]), col)
        alpha = np.where(r <= 1.0, 255.0, 0.0)
    elif typ == 'voile':
        ra = ((xx if d[3] == 'x' else yy) // 9) % 2 == 0
        col = np.where(ra[..., None], a, b) * (0.86 + 0.26 * n + 0.05 * ((xx + yy) % 2))[..., None]
        e_ = noise2(w, 1, c.seed * 5, 3)[0][xx]
        lim = 1 - 0.34 * e_ * np.abs(np.sin(xx * 0.33 + c.seed))
        trou = noise2(w, h, c.seed * 3 + 9, 5) > 0.88
        alpha = np.where((gy <= lim) & ~trou, 255.0, 0.0)
        col = np.where(((lim - gy) * h < 2)[..., None], col * 0.7, col)
    elif typ == 'regard':                                            # blanc terni, iris lumineux, pupille ronde, ombre de la paupiere
        ir = np.array(d[3], float)
        cx = (w - 1) / 2
        r = np.hypot(xx - cx, yy - (h - 1) / 2)
        R = min(w, h) * d[4]
        col = np.array(A) * (0.95 + 0.1 * n)[..., None]
        iris = r <= R
        col = np.where(iris[..., None], _mix(np.broadcast_to(ir, (h, w, 3)), np.minimum(ir * 1.3 + 40, 255), np.clip(1 - r / R, 0, 1)), col)
        pup = np.maximum(np.abs(xx - cx), np.abs(yy - (h - 1) / 2)) <= max(0.6, R * 0.40)
        col = np.where(pup[..., None], np.array([16, 12, 18.]), col)
        col = np.where((yy == 0)[..., None], col * 0.5, col)
        lum = iris & ~pup & (yy > 0)
    elif typ == 'mousse':
        cl = np.array(d[3], float)
        q = noise2(w, h, c.seed * 9 + 4, 1.6)
        col = _mix(np.array(A), b, np.clip(1.3 - q * 1.6, 0, 1))
        col = np.where((q > 0.72)[..., None], cl, col)
        col = np.where((q > 0.93)[..., None], np.minimum(cl * 1.3 + 20, 255), col)
        if cote:
            col = col * (1.1 - gy * 0.4)[..., None]
            lim = 1 - 0.5 * noise2(w, 1, c.seed * 5 + ord(f[0]), 1.3)[0][xx]
            alpha = np.where(gy <= lim, 255.0, 0.0)
        elif f == 'down':
            alpha[:] = 0
    elif typ == 'roche':
        li = np.array(d[3], float)
        col = _mix(A * (0.82 + 0.4 * n)[..., None], b, np.clip((noise2(w, h, c.seed * 7 + 3, 5) - 0.55) * 2.2, 0, 1) * 0.6) * (1 + grain * 0.07)[..., None]
        fis = np.abs(noise2(w, h, c.seed * 3 + 1, 8) - 0.5) < 0.022
        if min(w, h) >= 12:                                           # fissures sur les grands blocs seulement
            col = np.where(fis[..., None], col * 0.35 + b * 0.5, col)
        col = np.where((bord == 0)[..., None], np.where(((yy == 0) | (f == 'up'))[..., None], np.minimum(col * 1.22 + 8, 255), col * 0.76), col)
        dep = noise2(w, h, c.seed * 9 + 5, 5) > (0.62 if f == 'up' else 0.80)
        col = np.where(dep[..., None], col * 0.3 + li * 0.7, col)
        if cote:
            col = col * (1.08 - gy * 0.22)[..., None]
    elif typ == 'ecorce':
        q, r_ = (xx, yy) if abs(t[0, 0] - t[-1, 0]) > abs(t[0, 0] - t[0, -1]) else (yy, xx)
        on = np.sin(q * 1.5 + np.sin(r_ * 0.5 + c.seed) * 1.3 + c.seed)
        col = _mix(np.array(A), b, np.clip(on * 1.4 - 0.2, 0, 1)) * (0.9 + 0.2 * n + grain * 0.14)[..., None]
        col = np.where((on < -0.86)[..., None], np.minimum(a * 1.3 + 10, 255), col)
    elif typ == 'chapeau':
        col = A * (0.9 + 0.2 * n)[..., None]
        po = noise2(w, h, c.seed * 11, 2.0) > 0.70
        if f == 'down':
            col = np.where(((xx % 2) == 0)[..., None], b, b * 0.8)
        else:
            col = np.where(po[..., None], b, col)
            if cote:
                col = col * (1.08 - gy * 0.3)[..., None]
        if len(d) > 3:
            lum = po & (f != 'down') if d[3] == 'pois' else np.ones((h, w), bool)
    elif typ == 'corde':
        q = (xx + yy) % 4
        col = np.where((q == 0)[..., None], b, A * (1 + (q == 2) * 0.14)[..., None])
    elif typ == 'tresse':                                            # brins en V
        q = (t * max(w, h) + np.abs(s) * min(w, h) * 0.5).astype(int) % 5
        ombre = np.where(q == 0, 0.62, 1.1 - 0.06 * q) * np.where(np.abs(s) < 1.0 / max(2, min(w, h)), 0.82, 1.0) * (1.06 - 0.20 * np.abs(s))
        col = A * (ombre * (1 + grain * 0.06))[..., None]
    else:                                                            # type d'origine : on le peint tel quel
        matieres_epique.MATIERES[c.mat] = d
        return _suivant(img, glow, c, f, u, v, w, h)
    img[v:v + h, u:u + w, :3] = np.clip(col, 0, 255)
    img[v:v + h, u:u + w, 3] = alpha
    if lum.any():
        lum = lum & (alpha > 0)
        glow[v:v + h, u:u + w, :3] = np.where(lum[..., None], np.clip(col, 0, 255), 0)
        glow[v:v + h, u:u + w, 3] = np.where(lum, 255, 0)


texture.paint_face = paint_face


def petrifie(vert=(104, 124, 72)):
    """Au soleil, un troll devient pierre : toutes ses matieres t_ passent a la roche, les lueurs s'eteignent."""
    for n, d in list(M.items()):
        if n[0] != 't' and not n.startswith('v_'):
            continue
        g = sum(d[1]) / 3 * 0.45 + 62
        c1 = (int(g * 0.98), int(g), int(g * 1.02))
        if d[0] in ('meche', 'plume'):
            M[n] = (d[0], F(c1, 0.72), c1, F(c1, 1.18)) + (() if d[0] == 'meche' else ())
        elif d[0] == 'mousse':
            continue
        elif d[0] == 'regard':
            M[n] = ('roche', F(c1, 0.8), F(c1, 0.5), F(c1, 0.8))
        elif d[0] == 'pigment':
            M[n] = ('pigment', F(c1, 0.6), F(c1, 0.6), d[3])
        else:
            M[n] = ('roche', c1, F(c1, 0.62), vert if n.startswith('t_') else c1)
