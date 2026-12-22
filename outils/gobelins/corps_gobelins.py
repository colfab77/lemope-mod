"""Corps communs : le gobelin (petit, voute, grosse tete, longues oreilles) et le hobgobelin (grand, epais, defenses).

Memes noms d'os que les rats, fennecs et lezards : bassin, torse, cou, tete, machoire, oreille, bras, avbras, main,
cuisse, tibia, pied, arme (main droite), arme_g (main gauche).  Avant vers -Z, cote +1 = '_l', 16 px = un bloc."""
from formes_gobelins import S, add, sub, barre, bloc, chaine, pave, paire, pan, cote, norme, croix

GOBELIN = dict(
    colonne=[(8.0, 0.8, 5.0, 4.0), (10.6, -0.2, 5.6, 5.0), (13.6, -1.4, 6.4, 4.8), (15.8, -2.8, 5.0, 3.8)],
    ventre=(10.4, -2.9, 4.4, 4.2, 1.4), hanche=(2.0, 8.2, 0.6), genou=(3.5, 4.9, -1.6), cheville=(3.0, 1.5, 0.8),
    epaule=(3.9, 14.6, -1.6), main_l=(6.6, 7.4, -4.6), main_r=(6.6, 7.4, -4.6), coude=(1.7, -0.2, 2.2),
    bras=(2.3, 2.0, 2.5, 1.7), jambe=(2.9, 2.3, 2.1, 1.6), poing=2.1, pied=(2.3, 3.4), cou=3.0, tete=(18.2, -4.8), e=0.86)
HOB = dict(
    colonne=[(14.6, 0.6, 6.6, 4.8), (17.6, 0.3, 6.2, 4.6), (21.4, -0.3, 8.8, 5.8), (25.6, -0.8, 9.4, 5.6)],
    ventre=None, hanche=(2.5, 15.0, 0.5), genou=(3.9, 8.6, -1.4), cheville=(3.6, 2.2, 1.0),
    epaule=(5.9, 24.6, -0.4), main_l=(8.8, 13.6, -4.4), main_r=(8.8, 13.6, -4.4), coude=(1.8, 0.0, 2.4),
    bras=(3.7, 3.1, 3.7, 2.6), jambe=(4.0, 3.2, 3.2, 2.4), poing=2.9, pied=(3.2, 4.4), cou=4.2, tete=(29.6, -2.8), e=0.98)


def coude(d, s):
    E, H, o = S(s, d['epaule']), S(s, d['main_l' if s > 0 else 'main_r']), S(s, d['coude'])
    return [(E[i] + H[i]) / 2 + o[i] for i in range(3)]


def corps(m, d, griffes=True, dos='g_peau'):
    c = d['colonne']
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, c[0][0], c[0][1]])
    m.bone('torse', 'bassin', [0, c[0][0] + 0.8, c[0][1]])
    pave(m, 'bassin', [0, c[0][0] - 0.3, c[0][1]], [c[0][2], 2.8, c[0][3]], 'g_peau')
    pts = [[0, y, z] for y, z, _, _ in c]
    for i in range(3):
        barre(m, 'torse', pts[i], pts[i + 1], c[i][2], c[i][3], 'g_peau', rab=0.35)
        # ventre clair, pose sur l'avant
        n = croix([1, 0, 0], norme(sub(pts[i + 1], pts[i])))
        n = [x * (-1 if n[2] > 0 else 1) for x in n]
        f = c[i][3] / 2
        barre(m, 'torse', add(pts[i], n, f), add(pts[i + 1], n, f), c[i][2] * (0.62, 0.66, 0.42)[i], 0.7, 'g_ventre', rab=0.1)
    if d.get('ventre'):
        y, z, w, h, e = d['ventre']
        pave(m, 'torse', [0, y, z], [w, h, e], 'g_ventre')
        pave(m, 'torse', [0, y - 0.3, z - e * 0.55], [w * 0.62, h * 0.62, 0.6], 'g_ventre')
    for i in range(1, 4):                                               # vertebres saillantes
        y, z, w, h = c[i]
        bloc(m, 'torse', [0, y, z + h * 0.42], [0, 0.35, 1], [0, 1, 0], 1.3, 1.2, 1.5, 'g_peau2')
    # epaules : trapezes
    m.mirror_group('trap')
    ep = d['epaule']
    for s in (1, -1):
        m.key_count = 0
        barre(m, 'torse', [0, c[3][0] + 0.2, c[3][1] + 0.4], add(S(s, ep), [0, 0.4, 0]), d['bras'][0] * 1.0, d['bras'][0] * 0.9, 'g_peau', u=(0, 1, 0))
    m.mirror_group('membres')
    for s in (1, -1):
        m.key_count = 0
        k = cote(s)
        E, C, H = S(s, ep), coude(d, s), S(s, d['main_l' if s > 0 else 'main_r'])
        b0, b1, b2, b3 = d['bras']
        m.bone('bras_' + k, 'torse', E)
        m.bone('avbras_' + k, 'bras_' + k, C)
        m.bone('main_' + k, 'avbras_' + k, H)
        dv = sub(C, E)
        pave(m, 'bras_' + k, E, [b0 * 1.12] * 3, 'g_peau')
        barre(m, 'bras_' + k, E, add(E, dv, 0.62), b0, b0 * 1.05, 'g_peau', rab=0.2)
        barre(m, 'bras_' + k, add(E, dv, 0.5), C, b1, b1, 'g_peau', rab=0.3)
        fv = sub(H, C)
        barre(m, 'avbras_' + k, C, add(C, fv, 0.55), b2, b2 * 0.94, 'g_peau', rab=0.3)
        barre(m, 'avbras_' + k, add(C, fv, 0.5), H, b3, b3 * 0.95, 'g_peau', rab=0.1)
        m.horn('avbras_' + k, add(C, norme(fv), -0.2), [s * 0.2, 0.1, 1], b3 * 0.9, b3 * 0.7, 'g_peau2', parts=2)
        hx, kn, an = S(s, d['hanche']), S(s, d['genou']), S(s, d['cheville'])
        j0, j1, j2, j3 = d['jambe']
        m.bone('cuisse_' + k, 'bassin', hx)
        m.bone('tibia_' + k, 'cuisse_' + k, kn)
        m.bone('pied_' + k, 'tibia_' + k, an)
        kv, av = sub(kn, hx), sub(an, kn)
        barre(m, 'cuisse_' + k, hx, add(hx, kv, 0.65), j0, j0 * 1.15, 'g_peau', rab=0.4)
        barre(m, 'cuisse_' + k, add(hx, kv, 0.55), kn, j1, j1 * 1.05, 'g_peau', rab=0.4)
        pave(m, 'tibia_' + k, add(kn, [0, 0, -j1 * 0.4]), [j1 * 0.72, j1 * 0.8, 0.9], 'g_peau2')
        barre(m, 'tibia_' + k, kn, add(kn, av, 0.55), j2, j2 * 1.15, 'g_peau', rab=0.2)
        barre(m, 'tibia_' + k, add(kn, av, 0.5), an, j3, j3, 'g_peau', rab=0.3)
        w, L = d['pied']
        x, y, z = an
        pave(m, 'pied_' + k, [x, 0.75 * w / 2.3, z - 0.3], [w, 1.5 * w / 2.3, L * 0.8], 'g_peau')
        for i in (-1, 0, 1):
            dr = [s * 0.12 + i * 0.3, 0, -1]
            p = [x + i * w * 0.33, 0.55 * w / 2.3, z - L * 0.5]
            bloc(m, 'pied_' + k, p, dr, [0, 1, 0], L * 0.52, w * 0.33, 1.0 * w / 2.3, 'g_peau')
            m.horn('pied_' + k, add(p, norme(dr), L * 0.46), [dr[0], -0.12, -1], w * 0.42, w * 0.24, 'g_griffe', parts=2)
    m.mirror_group(None)
    m.bone('arme', 'main_r', S(-1, d['main_r']))
    m.bone('arme_g', 'main_l', S(1, d['main_l']))


def poing(m, d, s, axe):
    """Main serree sur un manche dirige selon axe."""
    k, H, p = 'main_' + cote(s), S(s, d['main_l' if s > 0 else 'main_r']), d['poing']
    fv = norme(sub(H, coude(d, s)))
    a = norme(axe)
    pave_ = lambda q, L, l, e, mat='g_peau': bloc(m, k, add(q, a, -L / 2), a, fv, L, l, e, mat)
    pave_(add(H, fv, -0.2), p * 1.05, p * 0.95, p * 0.9)
    t = norme(croix(a, fv))
    for i in range(4):                                                  # doigts replies
        q = add(add(H, a, (i - 1.5) * p * 0.27), fv, p * 0.42)
        bloc(m, k, add(q, t, -p * 0.55), t, fv, p * 1.1, p * 0.24, p * 0.42, 'g_peau2')
    bloc(m, k, add(add(H, a, p * 0.5), t, -s * p * 0.5), add(fv, a, 0.4), a, p * 0.7, p * 0.32, p * 0.32, 'g_peau')


def serre(m, d, s, ouv=0.35):
    """Main libre, doigts crochus ecartes."""
    k, H, p = 'main_' + cote(s), S(s, d['main_l' if s > 0 else 'main_r']), d['poing']
    fv = norme(sub(H, coude(d, s)))
    fv = norme(add(fv, [0, -0.5, 0]))
    bloc(m, k, add(H, fv, -0.3), fv, [s, 0, 0], p * 0.95, p * 0.95, p * 0.55, 'g_peau')
    lat = norme(croix(fv, [s, 0, 0]))
    for i in range(4):
        q = add(add(H, fv, p * 0.6), lat, (i - 1.5) * p * 0.27)
        dr = norme(add(add(fv, lat, (i - 1.5) * ouv), [-s, 0, 0], 0.15))
        bloc(m, k, q, dr, [s, 0, 0], p * 0.62, p * 0.24, p * 0.3, 'g_peau')
        q2 = add(q, dr, p * 0.56)
        d2 = norme(add(dr, [-s, 0, 0], 0.55))
        bloc(m, k, q2, d2, [s, 0, 0], p * 0.4, p * 0.22, p * 0.26, 'g_peau2')
        m.horn(k, add(q2, d2, p * 0.36), add(d2, [-s, 0, 0], 0.3), p * 0.5, p * 0.2, 'g_griffe', parts=2)


def oreille(m, c, s, L, h, dr=(1, 0.28, 0.42), anneaux=1, entaille=True, base=(3.0, 0.5, 0.3)):
    b = 'oreille_' + cote(s)
    p = add(c, S(s, base))
    m.bone(b, 'tete', p)
    d = norme(S(s, dr))
    face = norme(S(s, (0.45, 0.0, -1)))
    haut = [0, 1, 0]
    # quatre troncons : large au milieu, pointe qui retombe
    for i, (l, hh, e) in enumerate(((0.24, 0.72, 1.1), (0.28, 1.0, 0.9), (0.26, 0.74, 0.7), (0.30, 0.38, 0.5))):
        long_, H = L * l, h * hh
        bloc(m, b, add(p, d, -0.2), d, haut, long_ + 0.4, e, H, 'g_peau')
        if i < 3:
            bloc(m, b, add(add(p, face, e * 0.5), d, 0.2), d, haut, long_, 0.3, H * 0.56, 'g_conque')
        if i == 1 and entaille:
            bloc(m, b, add(add(p, d, long_ * 0.3), [0, -H * 0.5, 0]), d, haut, long_ * 0.35, e * 0.9, 0.9, 'g_peau2')
        if i == 2:
            for j in range(anneaux):
                q = add(add(p, d, long_ * (0.1 + 0.45 * j)), [0, -H * 0.5 - 0.35, 0])
                pave(m, b, q, [0.4, 1.3, 1.1], 'g_or')
        p = add(p, d, long_)
        d = norme(add(d, [0, -0.17, 0.10]))


def tete_gobelin(m, d, nez=1.0, oreilles=9.5, ouverte=True):
    y, z = d['tete']
    c = [0, y, z]
    q = lambda *a: add(c, a)
    top = d['colonne'][3]
    m.bone('cou', 'torse', [0, top[0], top[1]])
    barre(m, 'cou', [0, top[0] - 0.4, top[1] + 0.2], q(0, -0.6, 1.2), d['cou'], d['cou'], 'g_peau2', rab=0.4)
    m.bone('tete', 'cou', q(0, -1.0, 1.6))
    h = 'tete'
    pave(m, h, q(0, 0.6, 0.4), [6.8, 4.4, 5.8], 'g_peau')
    pave(m, h, q(0, 3.1, 0.6), [5.2, 1.0, 4.4], 'g_peau')
    pave(m, h, q(0, 0.8, 3.6), [5.0, 3.2, 1.0], 'g_peau2')
    paire(m, h, q(2.9, -0.7, -2.2), [1.5, 1.7, 2.4], 'g_peau', (0, -16, 14))      # pommettes
    pave(m, h, q(0, -1.5, -2.6), [4.8, 1.4, 2.2], 'g_peau')                       # levre du haut
    for s in (1, -1):                                                            # arcade en colere, oeil enfonce
        barre(m, h, q(s * 0.4, 1.0, -3.1), q(s * 3.7, 2.4, -2.2), 1.3, 1.1, 'g_peau2', u=(0, 1, 0))
        pave(m, h, q(s * 1.75, 0.55, -2.35), [2.2, 1.5, 0.5], 'g_noir')
        pave(m, h, q(s * 1.75, 0.5, -2.55), [1.5, 1.0, 0.4], 'g_oeil', (0, 0, s * 14))
    chaine(m, h, [q(0, 1.6, -2.3), q(0, 0.7, -4.4 * nez), q(0, -1.0, -6.4 * nez), q(0, -2.4, -6.7 * nez)],
           [(1.4, 1.5), (1.7, 1.7), (1.3, 1.3)], ['g_peau', 'g_nez', 'g_nez'], u=(0, 1, 0.2))
    paire(m, h, q(0.95, -0.5, -4.3), [0.9, 1.0, 1.3], 'g_nez')
    # gueule : dents en desordre
    for x, L in ((-2.0, 1.4), (-1.2, 0.8), (-0.4, 1.1), (0.5, 0.7), (1.3, 1.5), (2.1, 0.9)):
        m.horn(h, q(x, -2.0, -3.3), [x * 0.04, -1, 0.05], L, 0.6, 'g_dent', parts=2)
    pave(m, h, q(0, -2.1, -1.8), [4.0, 1.0, 2.6], 'g_gueule')
    m.bone('machoire', h, q(0, -1.7, 0.6), [-10 if ouverte else 0, 0, 0])
    j = 'machoire'
    pave(m, j, q(0, -3.4, -1.3), [4.4, 1.3, 4.2], 'g_peau')
    pave(m, j, q(0, -2.8, -1.5), [3.6, 0.5, 3.6], 'g_gueule')
    barre(m, j, q(0, -3.4, -2.8), q(0, -4.7, -4.4), 1.9, 1.5, 'g_peau', u=(0, 1, -0.6))
    for x, L in ((-1.7, 1.9), (-0.8, 0.9), (0.2, 1.2), (1.0, 0.8), (1.75, 1.6)):
        m.horn(j, q(x, -2.9, -3.1), [x * 0.08, 1, -0.05], L, 0.6, 'g_dent', parts=2)
    m.mirror_group('oreille')
    for s in (1, -1):
        m.key_count = 0
        oreille(m, c, s, oreilles, 4.2, anneaux=1)
    m.mirror_group(None)
    return c


def tete_hob(m, d, oreilles=6.4, defenses=2.8, crochu=False):
    y, z = d['tete']
    c = [0, y, z]
    q = lambda *a: add(c, a)
    top = d['colonne'][3]
    m.bone('cou', 'torse', [0, top[0], top[1]])
    barre(m, 'cou', [0, top[0] - 0.6, top[1]], q(0, -0.8, 0.9), d['cou'], d['cou'] * 1.05, 'g_peau2', rab=0.5)
    m.bone('tete', 'cou', q(0, -1.6, 1.2))
    h = 'tete'
    pave(m, h, q(0, 0.6, 0.2), [6.2, 5.0, 6.0], 'g_peau')
    pave(m, h, q(0, 3.4, 0.4), [5.0, 1.0, 4.6], 'g_peau')
    paire(m, h, q(2.7, -0.4, -2.1), [1.4, 1.5, 2.6], 'g_peau', (0, -14, 10))
    for s in (1, -1):
        barre(m, h, q(s * 0.2, 1.3, -3.2), q(s * 3.4, 2.2, -2.4), 1.5, 1.2, 'g_peau2', u=(0, 1, 0))
        pave(m, h, q(s * 1.65, 0.55, -2.65), [2.0, 1.2, 0.5], 'g_noir')
        pave(m, h, q(s * 1.6, 0.55, -2.85), [1.4, 0.8, 0.4], 'g_oeil', (0, 0, s * 12))
    if crochu:                                                          # le roi garde le grand nez des gobelins
        chaine(m, h, [q(0, 1.8, -2.5), q(0, 1.2, -4.6), q(0, -0.4, -6.2), q(0, -1.9, -6.3)], [(1.6, 1.6), (1.9, 1.8), (1.4, 1.3)], ['g_peau', 'g_nez', 'g_nez'], u=(0, 1, 0.2))
        paire(m, h, q(1.0, -0.2, -4.4), [0.9, 1.1, 1.3], 'g_nez')
    else:
        chaine(m, h, [q(0, 1.5, -2.7), q(0, 0.2, -4.0), q(0, -0.9, -4.0)], [(1.4, 1.3), (2.4, 1.5)], ['g_peau', 'g_nez'], u=(0, 0.4, -1))
    pave(m, h, q(0, -1.4, -2.5), [4.6, 1.2, 2.4], 'g_peau')
    pave(m, h, q(0, -2.0, -1.8), [4.2, 0.8, 3.0], 'g_gueule')
    for x in (-1.5, -0.6, 0.3, 1.2):
        m.horn(h, q(x, -1.9, -3.3), [0, -1, 0], 0.9, 0.6, 'g_dent', parts=1)
    m.bone('machoire', h, q(0, -1.8, 1.0), [-6, 0, 0])
    j = 'machoire'
    pave(m, j, q(0, -3.5, -1.0), [5.8, 2.0, 4.8], 'g_peau')
    pave(m, j, q(0, -3.7, -3.6), [4.2, 1.9, 1.4], 'g_peau')
    pave(m, j, q(0, -2.5, -1.4), [4.4, 0.4, 4.0], 'g_gueule')
    for s in (1, -1):
        m.horn(j, q(s * 1.8, -2.8, -3.9), [s * 0.35, 1, -0.25], defenses, 1.1, 'g_dent', bend=(s * -0.08, 0.1, 0.12), parts=3)
        for x in (0.4, 1.05):
            m.horn(j, q(s * x, -2.8, -4.0), [0, 1, 0], 0.9, 0.55, 'g_dent', parts=1)
    m.mirror_group('oreille')
    for s in (1, -1):
        m.key_count = 0
        oreille(m, c, s, oreilles, 3.8 if crochu else 3.0, dr=(1, 0.4, 0.55), base=(2.8, 0.4, 0.6), anneaux=2 if crochu else 1)
    m.mirror_group(None)
    return c
