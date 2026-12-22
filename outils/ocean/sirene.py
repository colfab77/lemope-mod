"""Les Sirenes du lagon : peuple adulte et fier, vetu de cuirasses de coquillage.

- chanteuse : longue chevelure de feu, couronne de corail et de perles, robe d'ecailles a col montant, voiles qui
  flottent, lyre taillee dans une coquille dont les cordes sont de lumiere ;
- gardienne : heaume a crete de nageoire, spallieres de nacre, trident d'orichalque et bouclier-coquille.

Os : corps > torse > cou > tete > (machoire absente : le visage est peint), bras/avbras/main, queue1..6, palme1/2,
cheveux1..3, meche*_*, hanche.  Unites : deux fois la taille du jeu (voir ECHELLE)."""
import math
import matieres_ocean  # noqa: F401
from geo import Model
from formes_epique import P, cote
from formes_ocean import lame, plan, tronc

ECHELLE = 0.56


def queue(m):
    """Queue en S : descend sous la taille, puis part vers l'arriere ; grande palme horizontale a deux lobes."""
    pts = [(0, 47, 0), (0, 40, -1.4), (0, 33, -1.8), (0, 26.4, -0.4), (0, 20.6, 3), (0, 16, 8), (0, 13, 14), (0, 12, 20.4), (0, 14, 26.4), (0, 18, 31)]
    lar = [(10.4, 8.4), (12, 10), (11.6, 10), (10.4, 9.4), (9, 8.4), (7.6, 7.2), (6.2, 6), (4.9, 4.8), (3.8, 3.6)]
    nom = 'corps'
    for i, (p, q) in enumerate(zip(pts, pts[1:])):
        if i % 2 == 0:
            n2 = 'queue%d' % (i // 2 + 1)
            m.bone(n2, nom, list(p))
            nom = n2
        d = [q[k] - p[k] for k in range(3)]
        L = math.sqrt(sum(x * x for x in d))
        w, h = lar[i]
        av = (0, -d[2], d[1])                                         # le ventre
        tronc(m, nom, p, d, L, w, h, 's_ec', 's_ec', rab=1.4, haut=av)
        g = math.sqrt(sum(x * x for x in d))
        a = [x / g for x in av]
        # plastron clair du ventre, arete dorsale
        o = [p[k] + a[k] * h * 0.47 for k in range(3)]
        lame(m, nom, o, d, L * 0.94, w * 0.5, 0.9, 's_ec2', haut=av)
        o = [p[k] - a[k] * h * 0.46 for k in range(3)]
        if i > 0:
            f = [d[k] / g * 0.9 - a[k] for k in range(3)]
            plan(m, nom, o, f, 8.6 - i * 0.45, 5.4, 's_voile', haut=(1, 0, 0))
        # rang de grandes ecailles sur les flancs
        for s in (1, -1):
            o = [s * w * 0.5, p[1] + d[1] * 0.2, p[2] + d[2] * 0.2]
            lame(m, nom, o, [s * 0.12, d[1] / g, d[2] / g], L * 0.86, 0.8, h * 0.4, 's_ec2', haut=av)
    # palme
    fin = pts[-1]
    m.bone('palme1', nom, list(fin))
    lame(m, 'palme1', fin, (0, 0.9, 1), 4, 3.4, 2.8, 's_ec_s')
    for s in (1, -1):
        c = 'palme2_' + cote(s)
        m.bone(c, 'palme1', P(s, 6, fin[1] + 4, fin[2] + 8))
        for k in range(7):
            u = k / 6.0
            a = math.radians(8 + 74 * u)
            L = 30 - 10 * abs(u - 0.42) * 2
            d = [s * math.sin(a), 0.95 - 0.35 * u, math.cos(a) * 0.8]
            o = [s * 0.8, fin[1] + 0.6 + 0.16 * k, fin[2] + 1.4]
            plan(m, 'palme1', o, d, L * 0.6, 5.0 + 1.6 * u, 's_voile2', haut=(0, 1, -0.7))
            lame(m, 'palme1', o, d, L * 0.5, 0.9, 0.9, 's_ec_s')
            e = [o[j] + d[j] * L * 0.42 for j in range(3)]
            plan(m, c, e, [d[0], d[1] - 0.16, d[2] + 0.1], L * 0.72, 7.6, 's_voile', haut=(0, 1, -0.6))


def hanches(m, garde):
    """Ceinture de nacre et longs voiles de hanche, comme une jupe ouverte."""
    b = 'corps'
    m.cube(b, [-6.2, 45.6, -5.4], [12.4, 2.6, 10.8], 's_or')
    m.cube(b, [-1.9, 44.4, -6.6], [3.8, 4.4, 1.6], 's_nacre')
    m.cube(b, [-0.9, 45.8, -7.0], [1.8, 1.8, 0.8], 's_lum', pivot=[0, 46.7, -6.8], rotation=[0, 0, 45])
    for s in (1, -1):
        h = 'hanche_' + cote(s)
        m.bone(h, b, P(s, 5.4, 46, 1))
        for k in range(5):
            u = k / 4.0
            o = P(s, 5.9 - 0.5 * abs(u - 0.4), 46, -4 + 8.6 * u)
            d = P(s, 0.52, -1, -0.12 + 0.62 * u)
            L = (17 if garde else 21) + 5 * u
            e = plan(m, h, o, d, L * 0.55, 5.6, 's_voile2', haut=P(s, 1, 0.5, 0))
            e = [o[j] + (e[j] - o[j]) * 0.86 for j in range(3)]
            plan(m, h, e, [d[0] * 1.25, d[1], d[2] + 0.2], L * 0.62, 6.8, 's_voile', haut=P(s, 1, 0.5, 0))
        if garde:                                                    # tassettes de nacre
            for k in range(3):
                lame(m, h, P(s, 6.3 - k * 0.1, 46.4, -3.4 + k * 3.4), P(s, 0.42, -1, -0.05 + 0.1 * k), 8.4, 4.0, 1.0, 's_nacre', haut=P(s, 1, 0.4, 0))
        for k in range(3):                                           # rangs de perles
            m.cube(b, [s * (2.6 + k * 1.5) - 0.65, 44.2 - (1 - abs(k - 1)) * 0.7, -6.3], [1.3, 1.3, 1.3], 's_perle')


def buste(m, garde):
    t = 'torse'
    m.bone(t, 'corps', [0, 48, 0])
    tronc(m, t, [0, 47, 0], [0, 1, 0], 9, 8.6, 6.6, 's_tissu', haut=(0, 0, -1))
    tronc(m, t, [0, 54.6, 0], [0, 1, 0], 8.6, 12, 7.8, 's_tissu', haut=(0, 0, -1))
    m.cube(t, [-6.8, 61, -3], [13.6, 2.6, 6], 's_tissu')
    # cuirasse : grande coquille d'un seul tenant sur la poitrine, lames en dessous
    for k in range(5):
        x = (k - 2) * 2.5
        lame(m, t, [x * 0.45, 54.0, -4.0 + abs(k - 2) * 0.3], [x * 0.085, 1, -0.10], 8.8 - abs(k - 2) * 0.7, 2.9, 1.5, 's_nacre', haut=(x * 0.12, 0, -1))
    for k in range(3):
        m.cube(t, [-3.9 + k * 0.35, 51.8 - k * 1.9, -4.5 + k * 0.25], [7.8 - k * 0.7, 2.2, 1.4], 's_or' if k == 0 else 's_nacre')
    m.cube(t, [-1.2, 52.6, -5.5], [2.4, 2.4, 1.2], 's_lum', pivot=[0, 53.8, -5], rotation=[0, 0, 45])
    m.cube(t, [-6.3, 60.4, -4.5], [12.6, 1.3, 9], 's_or')
    # dos : arete de nageoires
    for k in range(4):
        plan(m, t, [0, 50 + k * 3.4, 3.4], (0, 0.75, 1), 9 - abs(k - 2) * 1.2, 4.6, 's_voile', haut=(1, 0, 0))
    # cou, col montant de corail et de perles
    m.bone('cou', t, [0, 63, 0])
    m.cube('cou', [-1.9, 62, -1.9], [3.8, 5.4, 3.8], 's_peau')
    m.cube('cou', [-2.7, 63.2, -2.7], [5.4, 1.5, 5.4], 's_or')
    for k in range(5):
        m.cube('cou', [-2.9 + k * 1.2, 62.2 - (2 - abs(k - 2)) * 0.5, -3.5], [1.1, 1.1, 1.1], 's_perle')
    for s in (1, -1):
        for k in range(4):                                           # collerette de voile derriere la nuque
            plan(m, 'cou', P(s, 1.6 + k * 0.5, 62.4, 2.4 - k * 0.5), P(s, 0.22 + 0.32 * k, 1, 0.62 - 0.1 * k), 9.6 - k * 1.1, 4, 's_voile2', haut=(0, -0.4, 1))


def tete(m, garde):
    h = 'tete'
    m.bone(h, 'cou', [0, 67, 0])
    m.cube(h, [-5, 67, -5.2], [10, 11, 9.8], 's_visage')
    m.cube(h, [-3.2, 66.2, -4.8], [6.4, 1.4, 6], 's_peau')
    m.cube(h, [-0.5, 69.7, -5.8], [1, 2.2, 0.8], 's_peau')
    for s in (1, -1):                                                # oreilles-nageoires
        o = 'oreille_' + cote(s)
        m.bone(o, h, P(s, 5, 72, -1))
        for k in range(4):
            plan(m, o, P(s, 5.0, 71 + k * 0.6, -1), P(s, 1, -0.32 + 0.4 * k, 0.55), 9.5 - abs(k - 2) * 1.2, 3.6, 's_voile', haut=(0, 0.35, -1))
        lame(m, o, P(s, 4.8, 71.6, -1.2), P(s, 1, 0.45, 0.5), 5, 1, 1, 's_or')
        m.cube(o, [s * 6.2 - 0.6, 67.4, -2.2], [1.2, 1.2, 1.2], 's_perle')
    # chevelure : calotte, frange, puis longues meches ondulees
    m.cube(h, [-5.5, 76.2, -5.6], [11, 2.8, 11], 's_cheveu')
    m.cube(h, [-4.4, 78.4, -4.4], [8.8, 1.2, 8.8], 's_cheveu')
    m.cube(h, [-5.6, 67.6, 0.2], [11.2, 9.4, 5.4], 's_cheveu')
    for s in (1, -1):
        m.cube(h, [s * 5.2 - 0.6, 69.5, -4.8], [1.2, 7.4, 6], 's_cheveu')
        lame(m, h, P(s, 0.6, 78.2, -5.6), P(s, 1, -0.62, -0.02), 6.0, 1.0, 2.2, 's_cheveu', haut=(0, 1, 0))
        # meche devant l'epaule
        b1, b2 = 'meche1_' + cote(s), 'meche2_' + cote(s)
        m.bone(b1, h, P(s, 5.4, 72, -4))
        q = P(s, 5.6, 75, -4.6)
        for k, (dx, dz, L) in enumerate(((0.16, -0.10, 7), (0.10, -0.04, 7), (-0.10, 0.02, 7), (0.10, 0.02, 7), (0.16, 0.08, 5))):
            if k == 2:
                m.bone(b2, b1, list(q))
            q2 = lame(m, b1 if k < 2 else b2, q, P(s, dx, -1, dz), L + 0.4, 2.7 - 0.36 * k, 2.3 - 0.36 * k, 's_cheveu' if k % 2 else 's_cheveu2', haut=(0, 0, -1))
            q = q2
        if not garde:
            m.cube(b2, [q[0] - 0.9, q[1] + 4, q[2] - 0.9], [1.8, 1.2, 1.8], 's_or')
    # grande nappe dans le dos : trois etages, flottante
    n = 5 if garde else 7
    parent = h
    for e in range(3):
        nom = 'cheveux%d' % (e + 1)
        y0, z0 = 74 - e * 10.4, 4.2 + e * 2.6
        m.bone(nom, parent, [0, y0, z0])
        parent = nom
        for k in range(n):
            x = (k - (n - 1) / 2.0) * (9.4 / n)
            wx = math.sin(k * 2.1 + e * 1.7)
            o = [x * (1 + 0.16 * e), y0 + 0.8, z0 + (0.5 if k % 2 else -0.3)]
            d = [x * 0.045 + wx * 0.09, -1, 0.27 + 0.10 * math.cos(k * 1.9 + e)]
            w = 2.7 - 0.45 * e
            if e == 2 and garde:
                continue
            q = lame(m, nom, o, d, 6.4, w, w * 0.9, 's_cheveu' if (k + e) % 2 else 's_cheveu2', haut=(0, 0, 1))
            lame(m, nom, q, [d[0] - wx * 0.16, -1, d[2] - 0.12], 5.6, w * 0.86, w * 0.76, 's_cheveu' if (k + e) % 2 else 's_cheveu2', haut=(0, 0, 1))
            if e == (1 if garde else 2):
                q = [q[0], q[1] - 4.4, q[2] + 0.4]
                plan(m, nom, q, [d[0] + wx * 0.2, -1, 0.35], 9 + 3 * (k % 3), 2.8, 's_ruban', haut=(0, 0.3, 1))
    if garde:
        heaume(m, h)
    else:
        couronne(m, h)


def couronne(m, h):
    m.cube(h, [-5.8, 76.6, -6.0], [11.6, 1.5, 11.6], 's_or')
    m.cube(h, [-1.3, 75.8, -6.9], [2.6, 2.6, 1.2], 's_lum', pivot=[0, 77.1, -6.3], rotation=[0, 0, 45])
    for k in range(7):
        a = math.radians(-78 + 26 * k)
        g = 3 - abs(k - 3)
        q, d = [5.6 * math.sin(a), 78, -5.4 * math.cos(a)], [math.sin(a) * 0.42, 1, -math.cos(a) * 0.22]
        n = 2 + (g > 0) + (g > 2)
        for t in range(n):
            e = 1.5 - 0.3 * t
            q2 = m.segment(h, q, d, 2.9, e, e, 'o_corail')[1]
            if t == n - 2 and k % 2:
                m.segment(h, q2, [d[0] + 0.7, 0.8, d[2]], 2.0, 0.7, 0.7, 'o_corail')
            q, d = q2, [d[0] * 0.8 + (0.18 if t % 2 else -0.14), 1, d[2] * 0.7]
        m.cube(h, [q[0] - 0.75, q[1] - 0.3, q[2] - 0.75], [1.5, 1.5, 1.5], 's_perle' if k % 2 else 's_lum')


def heaume(m, h):
    """Heaume ouvert : bandeau d'or, visiere en coquille relevee, joues, haute crete de nageoire."""
    m.cube(h, [-6, 75.4, -6.2], [12, 2.2, 12.4], 's_or')
    m.cube(h, [-5.8, 77.2, -5.8], [11.6, 2.6, 11.8], 's_nacre')
    m.cube(h, [-4.4, 79.4, -4.6], [8.8, 1.5, 9.4], 's_nacre')
    lame(m, h, [0, 74.6, -6.4], (0, 1, 0.3), 8, 3, 1.2, 's_or', haut=(0, 0, -1))
    m.cube(h, [-1.0, 77.2, -7.0], [2, 2, 1], 's_lum', pivot=[0, 78.2, -6.5], rotation=[0, 0, 45])
    for s in (1, -1):
        lame(m, h, P(s, 5.7, 77, -3.4), P(s, 0.03, -1, -0.16), 8.6, 1.2, 3.4, 's_nacre', haut=(0, 0, -1))
        lame(m, h, P(s, 5.4, 77.6, -5.4), P(s, 0.5, 0.75, 0.5), 7, 1.5, 1.5, 's_or')
    for k in range(9):
        a = math.radians(66 - 21 * k)
        o = [0, 78.6 - max(0, k - 5) * 2.0, -4.4 + min(k, 5) * 1.9]
        d = [0, math.sin(a) + 0.35, max(-0.3, math.cos(a)) if k < 3 else 0.55 + 0.12 * (k - 3)]
        plan(m, h, o, d, 11.5 - abs(k - 3) * 0.8, 4.2, 's_voile', haut=(1, 0, 0))
        lame(m, h, o, d, 5.6, 0.8, 0.8, 's_or')


def bras(m, garde, pose):
    """pose[cote] = (direction du bras, direction de l'avant-bras) : le repos est deja vivant."""
    for s in (1, -1):
        c = cote(s)
        a, f, mn = 'bras_' + c, 'avbras_' + c, 'main_' + c
        ep = P(s, 7.0, 61.4, 0)
        d1, d2 = pose[c]
        m.bone(a, 'torse', ep)
        co = lame(m, a, ep, d1, 9.6, 3.3, 3.3, 's_tissu', haut=(0, 0, -1))
        m.bone(f, a, co)
        po = lame(m, f, co, d2, 8.8, 2.8, 2.8, 's_peau', haut=(0, 0.3, -1))
        g = math.sqrt(sum(x * x for x in d2))
        u2 = [x / g for x in d2]
        # canon d'avant-bras : metal, nacre, nageoire de l'avant-bras
        lame(m, f, [co[j] + u2[j] * 2.6 for j in range(3)], d2, 5.6, 3.6, 3.6, 's_or' if garde else 's_tissu', haut=(0, 0.3, -1))
        lame(m, f, [co[j] + u2[j] * 7.4 for j in range(3)], d2, 1.0, 4.0, 4.0, 's_or', haut=(0, 0.3, -1))
        for k in range(3):
            o = [co[j] + u2[j] * (1.4 + 2.2 * k) for j in range(3)]
            plan(m, f, o, [s * 0.9 - u2[0] * 0.6, 0.25 - u2[1] * 0.7, 0.35 - u2[2] * 0.6], 7.4 - k * 0.9, 3.4, 's_voile', haut=(0.2, 0.3, 1))
        m.bone(mn, f, po)
        lame(m, mn, po, d2, 3.2, 2.7, 2.4, 's_peau', haut=(0, 1, -0.4))
        # spalliere : coquille en eventail
        n = 3 if garde else 2
        for e in range(n):
            for k in range(5):
                v = k - 2
                o = P(s, 6.0 + e * 0.6, 63.6 - e * 2.6, v * 0.7)
                lame(m, a, o, P(s, 1, 0.12 - 0.55 * e - 0.2 * abs(v) * 0.5, v * 0.30), (7.4 if garde else 5.2) - e * 0.6 - abs(v) * 0.6, 2.3, 1.1, 's_nacre' if e != 1 else 's_or', haut=P(s, 0.4, 1, 0))
        if garde:
            for k in range(3):
                m.segment(a, P(s, 7.6, 64.4, -1.6 + k * 1.6), P(s, 0.55, 1, -0.3 + 0.3 * k), 5.4 - abs(k - 1), 1.1, 1.1, 'o_corail')
        yield c, mn, po, u2


def lyre(m, mn, p):
    """Lyre : coquille Saint-Jacques en caisse, bras de corail, cordes de lumiere."""
    b = 'lyre'
    x, y, z = p[0] + 1.6, p[1] + 1.0, p[2] - 2.6
    m.bone(b, mn, [x, y, z])
    for k in range(7):
        a = math.radians(-66 + 22 * k)
        lame(m, b, [x, y - 6.0, z], [math.sin(a), math.cos(a) * 0.92, 0], 6.4, 2.6, 1.6, 's_nacre', haut=(0, 0, -1))
    m.cube(b, [x - 2.2, y - 7.4, z - 1.1], [4.4, 2.0, 2.2], 's_or')
    for s in (1, -1):
        q, d = [x + s * 4.2, y - 2, z], [s * 0.5, 1, 0]
        for t in range(4):
            q = m.segment(b, q, d, 3.6, 1.6 - 0.2 * t, 1.6 - 0.2 * t, 's_or')[1]
            d = [d[0] - s * 0.34, 1, 0]
        m.cube(b, [q[0] - 1, q[1] - 0.4, q[2] - 1], [2, 2, 2], 's_perle')
    m.cube(b, [x - 5.0, y + 9.0, z - 0.7], [10, 1.4, 1.4], 's_or')
    for k in range(5):
        m.cube(b, [x - 2.5 + k * 1.2 - 0.12, y - 2.0, z - 1.0], [0.3, 11.4, 0.3], 's_lum')


def trident(m, mn, p):
    b = 'arme'
    x, y, z = p
    z -= 1.0
    m.bone(b, mn, [x, y, z])
    m.cube(b, [x - 0.75, y - 34, z - 0.75], [1.5, 66, 1.5], 's_or2')
    for k in (-20, -3, 3, 22):
        m.cube(b, [x - 1.15, y + k, z - 1.15], [2.3, 1.2, 2.3], 's_or')
    m.segment(b, [x, y - 34, z], [0, -1, 0], 4, 1.6, 1.6, 's_nacre')
    h = y + 31
    m.cube(b, [x - 1.6, h - 1, z - 1.3], [3.2, 3.4, 2.6], 's_or')
    m.cube(b, [x - 1.1, h - 0.3, z - 1.9], [2.2, 2.2, 3.8], 's_lum', pivot=[x, h + 0.8, z], rotation=[0, 0, 45])
    q = m.segment(b, [x, h + 2, z], [0, 1, 0], 9, 1.8, 1.4, 's_or')[1]
    m.segment(b, q, [0, 1, 0], 5, 1.1, 0.9, 's_nacre')
    for s in (1, -1):
        q = m.segment(b, [x, h + 1, z], [s, 0.35, 0], 5, 1.7, 1.4, 's_or')[1]
        q = m.segment(b, q, [s * 0.12, 1, 0], 8, 1.6, 1.3, 's_or')[1]
        m.segment(b, q, [-s * 0.16, 1, 0], 4.4, 1.0, 0.9, 's_nacre')
        m.segment(b, [x + s * 4.8, h + 3.6, z], [s, -0.7, 0], 3, 1, 1, 's_or')
    for k, L in enumerate((13, 10)):                                 # rubans d'algue
        plan(m, b, [x + 0.4, h - 2, z], [0.35 + 0.3 * k, -1, 0.5], L, 2.6, 's_voile', haut=(0.6, 0, 1))


def bouclier(m, f, p):
    """Grande coquille Saint-Jacques portee sur l'avant-bras."""
    b = 'bouclier'
    x, y, z = p[0] + 1.6, p[1] - 0.6, p[2] - 3.0
    m.bone(b, f, [x, y, z])
    for k in range(9):
        a = math.radians(-100 + 25 * k)
        L = 11.6 - abs(k - 4) * 0.55
        o = [x + math.sin(a) * 0.8, y - 3.4, z - 0.2 - 0.5 * (k % 2)]
        q = lame(m, b, o, [math.sin(a), math.cos(a), -0.16], L * 0.6, 3.6, 1.5, 's_nacre', haut=(0, 0, -1))
        lame(m, b, q, [math.sin(a), math.cos(a), 0.22], L * 0.46, 5.0, 1.3, 's_nacre', haut=(0, 0, -1))
        q = [o[0] + math.sin(a) * L * 0.98, o[1] + math.cos(a) * L * 0.98, o[2] + 0.1]
        lame(m, b, q, [math.sin(a), math.cos(a), 0.2], 1.4, 5.4, 1.7, 's_or', haut=(0, 0, -1))
    m.cube(b, [x - 3.4, y - 7.4, z - 2], [6.8, 4.4, 2.6], 's_or')
    m.cube(b, [x - 1.5, y - 6.2, z - 3], [3, 3, 1.6], 's_lum', pivot=[x, y - 4.7, z - 2.2], rotation=[0, 0, 45])


def build(garde=False):
    m = Model('sirene_gardienne' if garde else 'sirene_chanteuse')
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 47, 0])
    queue(m)
    hanches(m, garde)
    buste(m, garde)
    tete(m, garde)
    if garde:
        pose = {'r': ((-0.75, -0.75, -0.1), (-0.35, 0.35, -1)), 'l': ((0.62, -1, -0.15), (-0.1, 0.05, -1))}
    else:
        pose = {'r': ((-0.6, -1, -0.35), (0.42, 0.42, -1)), 'l': ((0.8, -0.9, -0.2), (0.45, 0.25, -1))}
    for c, mn, po, u in bras(m, garde, pose):
        main_ = [po[j] + u[j] * 1.8 for j in range(3)]
        if garde and c == 'r':
            trident(m, mn, main_)
        elif garde:
            bouclier(m, 'avbras_l', main_)
        elif c == 'l':
            lyre(m, mn, main_)
    return m


if __name__ == '__main__':
    for g in (False, True):
        k = build(g)
        print(k.name, len(k.bones), sum(len(b.cubes) for b in k.bones))
