"""Mimique : le coffre qui mord.  Ferme, c'est un coffre ordinaire a l'echelle du jeu (14 x 14 x 14).
Reveille : il se dresse sur des pattes de bois tordu, le couvercle devient une machoire, la langue sort.
Os caches quand il dort : patte_*, bras_*, langue1, yeux.  Tout le reste rentre dans la caisse."""
import math
from geo import Model
from formes_fab import P, cote, membre, poutre, corne

AV = (0, 0, -1)
H = (0, 1, 0)
HAUT = 9.0                                                                     # hauteur gagnee par les pattes au reveil


def build():
    m = Model('mimique')
    m.bone('root', None, [0, 0, 0])
    c = 'corps'
    y0 = HAUT
    m.bone(c, 'root', [0, y0, 0])
    # caisse creuse : 14 x 10 x 14
    m.cube(c, [-7, y0, -7], [14, 10, 1.6], 'c_bois')
    m.cube(c, [-7, y0, 5.4], [14, 10, 1.6], 'c_bois')
    for s in (1, -1):
        m.mirror_group('cote')
        m.cube(c, [5.4 if s > 0 else -7, y0 + 0.01, -6.98], [1.6, 9.98, 13.96], 'c_bois')
        m.mirror_group(None)
    m.cube(c, [-6.9, y0 + 0.05, -6.9], [13.8, 1.6, 13.8], 'c_bois')
    # interieur : gencives, gouffre, tresor
    m.cube(c, [-5.6, y0 + 1.6, -5.6], [11.2, 4.4, 11.2], 'c_vide')
    for (x, z, w, l) in ((-5.6, -5.6, 11.2, 1.7), (-5.6, 3.9, 11.2, 1.7), (-5.6, -4.2, 1.7, 8.4), (3.9, -4.2, 1.7, 8.4)):
        m.cube(c, [x, y0 + 5.4, z], [w, 4.2, l], 'c_chair')
    for i, (x, z, r) in enumerate(((-2.8, 1.5, 20), (1.5, 2.4, -30), (2.8, -0.4, 60), (-0.6, 3.0, 10), (-3.2, -1.2, -50), (0.4, 0.4, 80), (-1.4, -0.4, 35), (3.0, 1.8, 15))):
        m.cube(c, [x - 1.1, y0 + 6.0 + (i % 3) * 0.6, z - 1.1], [2.2, 0.6, 2.2], 'c_piece', pivot=[x, y0 + 6.2, z], rotation=[(i % 3 - 1) * 14, r, (i % 2) * 12])
    # restes d'un aventurier : epee et os
    b = 'restes'
    m.bone(b, c, [2.6, y0 + 7, 2])
    d = [0.40, 1, 0.12]
    f = poutre(m, b, [2.6, y0 + 6, 2.2], d, 3.0, 1.6, 0.6, 'c_acier', AV)
    f = poutre(m, b, f, d, 0.9, 4.6, 1.2, 'c_fer', AV)
    f = poutre(m, b, f, d, 3.0, 1.1, 1.1, 'c_cuir', AV)
    poutre(m, b, f, d, 1.2, 1.7, 1.7, 'c_fer', AV)
    f = poutre(m, b, [-3.4, y0 + 6.4, 2.6], [-0.5, 1, 0.1], 5.4, 1.0, 1.0, 'c_os', AV)
    for q in (-0.7, 0.7):
        m.cube(b, [f[0] + q - 0.7, f[1] - 0.6, f[2] - 0.7], [1.4, 1.4, 1.4], 'c_os')
    # dents du bas : dedans, elles disparaissent quand le couvercle retombe
    dents(m, c, y0 + 9.0, 1, 4.6)
    # ferrures d'angle et fissures
    for s in (1, -1):
        for z in (-7.25, 5.85):
            m.cube(c, [s * 6.55 - 0.7, y0 - 0.1, z], [1.4, 2.6, 1.4], 'c_fer')
    # couvercle-machoire : 14 x 5 x 14, charniere au fond
    k = 'couvercle'
    yc = y0 + 9.6
    m.bone(k, c, [0, yc, 7])
    m.cube(k, [-7, yc + 3.4, -7], [14, 1.6, 14], 'c_bois')
    m.cube(k, [-7, yc, -7.01], [14, 4.98, 1.6], 'c_bois')
    m.cube(k, [-7, yc, 5.41], [14, 4.98, 1.6], 'c_bois')
    for s in (1, -1):
        m.mirror_group('cc')
        m.cube(k, [5.42 if s > 0 else -7.02, yc, -6.99], [1.6, 4.97, 13.98], 'c_bois')
        for z in (-7.25, 5.85):
            m.cube(k, [s * 6.55 - 0.7, yc + 2.8, z], [1.4, 2.4, 1.4], 'c_fer')
        m.mirror_group(None)
    m.cube(k, [-5.5, yc + 1.5, -5.5], [11, 2.0, 11], 'c_chair')
    for i in range(4):                                                         # rides du palais
        m.cube(k, [-4.4 + (i % 2) * 0.4, yc + 1.0, -4.6 + i * 2.4], [8.8 - (i % 2) * 0.8, 0.8, 0.9], 'c_langue')
    dents(m, k, yc + 1.2, -1, 5.0)
    # serrure : elle sert de nez... et de paupiere
    m.cube(k, [-1.4, yc - 2.4, -8.1], [2.8, 4.4, 1.2], 'c_fer')
    m.cube(k, [-0.5, yc - 1.4, -8.35], [1.0, 1.8, 0.4], 'c_vide')
    # yeux : une grappe au fond de la gueule
    yx = 'yeux'
    m.bone(yx, k, [0, yc + 1, 2])
    for (x, dy, z, e) in ((-2.9, -1.7, 1.4, 3.4), (2.6, -1.5, 1.8, 2.8), (0.2, -0.7, 3.0, 2.0), (4.5, -0.3, 2.8, 1.5), (-4.8, 0.1, 2.8, 1.4)):
        m.cube(yx, [x - e / 2, yc + 1.6 + dy - e / 2, z - e / 2], [e, e, e], 'c_oeil', pivot=[x, yc + 1.6 + dy, z], rotation=[-34, x * 3, 0])
        poutre(m, yx, [x, yc + 1.6 + dy + e * 0.55, z + e * 0.7], [0, -0.42, -1], e * 1.35, e * 1.2, 0.8, 'c_chair')
    # bave
    for (x, L) in ((-3.8, 4.2), (1.9, 5.6), (4.6, 3.2)):
        m.cube(yx, [x, yc + 1.2 - L, -4.6], [0.4, L, 0.4], 'c_bave')
    # langue en cinq os
    q = [[0, y0 + 7.0, 2.4], [0, y0 + 10.2, -4.4], [0, y0 + 9.0, -9.8], [0.6, y0 + 3.6, -13.0], [1.6, y0 - 2.6, -14.4], [2.6, y0 - 5.6, -18.6]]
    par = c
    for i in range(5):
        b = 'langue%d' % (i + 1)
        m.bone(b, par, q[i])
        w = (6.0, 5.6, 5.0, 4.2, 3.0)[i]
        membre(m, b, q[i:i + 2], [(w, 1.7 - i * 0.12)], 'c_langue', H, 1.0)
        for s in (1, -1):
            u = [(q[i][j] + q[i + 1][j]) / 2 for j in range(3)]
            corne(m, b, [u[0] + s * w * 0.3, u[1] + 0.5, u[2]], [s * 0.2, 1, -0.4 - i * 0.3], 1.5, 0.8, 'c_chair', n=1)
        par = b
    for s in (1, -1):                                                          # bout fourchu, piece collee
        corne(m, 'langue5', q[5], [s * 0.45, 0.35, -1], 4.6, 1.8, 'c_langue', (0, 0.12, 0), 3, 0.4)
    m.cube('langue4', [0.2, y0 + 0.6, -15.0], [2.4, 2.4, 0.6], 'c_piece', pivot=[1.4, y0 + 1, -14.6], rotation=[14, 0, 25])
    # pattes : racines tordues ferrees, bras avant griffus
    for s in (1, -1):
        for nom, z0, dz, tag in (('patte_av_', -4.4, -1, 'pa'), ('patte_ar_', 4.6, 1, 'pr')):
            b = nom + cote(s)
            m.mirror_group(tag)
            h, g, f = P(s, 5.4, y0 + 1.6, z0), P(s, 11.8, y0 + 5.6, z0 + dz * 3), P(s, 12.8, 1.4, z0 + dz * 6)
            m.bone(b, c, h)
            membre(m, b, [h, g], [(2.6, 2.8)], 'c_racine', H)
            m.bone(b + '2', b, g)
            membre(m, b + '2', [g, f], [(2.0, 2.2)], 'c_racine')
            m.cube(b + '2', [g[0] - 1.7, g[1] - 1.5, g[2] - 1.7], [3.4, 3.2, 3.4], 'c_fer')
            corne(m, b + '2', [g[0], g[1] + 1, g[2]], [s * 0.6, 1, dz * 0.3], 3.6, 1.5, 'c_eclat', n=2)
            for t in (-1, 0, 1):
                corne(m, b + '2', f, [s * (0.5 + 0.35 * t * dz), -0.10, dz * (0.9 - 0.3 * abs(t)) if dz < 0 else 0.9 - 0.3 * abs(t)], 4.4, 1.6, 'c_griffe', (0, -0.16, 0), 3, 0.3)
            m.mirror_group(None)
        # bras avant
        b = 'bras_' + cote(s)
        m.mirror_group('bv')
        h, g, f = P(s, 6.6, y0 + 6.6, -4.6), P(s, 13.6, y0 + 10.6, -9), P(s, 11.4, y0 + 5, -18)
        m.bone(b, c, h)
        membre(m, b, [h, g], [(2.2, 2.4)], 'c_racine', H)
        m.bone(b + '2', b, g)
        membre(m, b + '2', [g, f], [(1.8, 2.0)], 'c_racine', H)
        m.cube(b + '2', [g[0] - 1.4, g[1] - 1.4, g[2] - 1.4], [2.8, 2.8, 2.8], 'c_eclat')
        m.cube(b + '2', [f[0] - 1.9, f[1] - 1.5, f[2] - 1.0], [3.8, 2.8, 2.6], 'c_racine')
        for t in range(4):
            corne(m, b + '2', [f[0] + (t - 1.5) * 1.1, f[1] + 0.3, f[2] - 0.6], [(t - 1.5) * 0.35, 0.25, -1], 6.4, 1.2, 'c_griffe', (0, -0.34, 0.05), 4, 0.3)
        m.mirror_group(None)
    return m


def dents(m, b, y, sens, L):
    """Deux rangs de crocs irreguliers sur trois cotes, plantes en retrait des planches."""
    for i in range(5):
        x = -4.5 + i * 2.1 + (0.9 if sens > 0 else 0)
        if x > 4.9:
            continue
        l = L * (1.0, 0.66, 0.86, 0.6, 1.0)[i]
        corne(m, b, [x, y, -4.9], [x * 0.02, sens, -0.06], l, 1.35, 'c_dent', (0, 0, 0.04), 3, 0.22)
    for s in (1, -1):
        for i in range(4):
            l = L * (0.6, 0.85, 0.55, 0.7)[i]
            corne(m, b, P(s, 4.9, y, -2.8 + i * 2.1 + (0.9 if sens > 0 else 0)), [s * 0.05, sens, 0], l, 1.15, 'c_dent', (-s * 0.03, 0, 0), 3, 0.22)
