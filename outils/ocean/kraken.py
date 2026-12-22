"""Le Kraken : seigneur des abysses.  Manteau blinde de plaques couvertes de bernacles, couronne de cornes de corail,
deux yeux de poulpe qui brulent, bec noir au milieu d'une gueule dentee, huit bras a ventouses relies par un voile et
deux grands tentacules de chasse a massue crochue.  Il porte ses trophees : une ancre et sa chaine, un mat brise.

Chaque bras est dessine droit devant (vers -Z) dans un os tourne autour de l'axe du corps : pour l'animer, il suffit de
plier bras<i>_<1..5>_<cote> sur X (+ = la pointe monte).  Unites : pixels avant agrandissement (voir ECHELLE)."""
import math
import matieres_ocean  # noqa: F401
from geo import Model
from formes_epique import P, cote
from formes_ocean import lame, plan, tronc

ECHELLE = 3.0
AXE_Z = 4.0                                                          # axe autour duquel rayonnent les bras
BRAS = {1: 20, 2: 62, 3: 108, 4: 154}                                # angle de chaque paire a partir de l'avant
#            elevation de chaque troncon (degres), de la base a la pointe
PROFILS = {
    1: (-34, -30, -14, 8, 34, 58, 74, 92, 124, 168),
    2: (-46, -38, -16, 0, 10, 28, 52, 78, 112, 160),
    3: (-52, -36, -12, 0, 2, 4, 14, 36, 72, 124),
    4: (-52, -34, -10, 0, 0, 2, 8, 22, 54, 100),
}
DERIVE = {1: 3, 2: -5, 3: 6, 4: -6}                                  # le bras se courbe aussi sur le cote


def vec(phi, lac=0.0):
    p, l_ = math.radians(phi), math.radians(lac)
    return [math.sin(l_) * math.cos(p), math.sin(p), -math.cos(p) * math.cos(l_)]


def avance(p, d, L):
    return [p[i] + d[i] * L for i in range(3)]


def bras(m, s, i, prof, derive, n=10, L0=9.6, ep0=8.6, ep1=1.5):
    c = cote(s)
    base = 'bras%d_%s' % (i, c)
    m.bone(base, 'corps', [0, 33, AXE_Z], [0, -s * BRAS[i], 0])
    p = [0, 33, AXE_Z - 9.5]
    nom, lac = base, 0.0
    for k in range(n):
        u = k / (n - 1.0)
        if k % 2 == 0:
            nouv = 'bras%d_%d_%s' % (i, k // 2 + 1, c)
            m.bone(nouv, nom, list(p))
            nom = nouv
        lac += s * derive * (0.4 + u)
        d = vec(prof[k], lac)
        L = L0 * (1 - 0.3 * u)
        e = ep0 + (ep1 - ep0) * u ** 0.85
        mat = 'k_dos' if k < 5 else 'k_flanc' if k < 8 else 'k_bout'
        tronc(m, nom, p, d, L, e, e, mat, 'k_flanc' if k < 6 else 'k_bout')
        # dessous : bande de chair claire et deux rangs de ventouses
        bas = vec(prof[k] - 90, lac)
        cote_ = [-d[2], 0, d[0]]
        g = math.hypot(cote_[0], cote_[2]) or 1
        cote_ = [x / g for x in cote_]
        q = avance(p, bas, e * 0.36)
        m.segment(nom, q, d, L + 0.2, e * 0.74, e * 0.34, 'k_ventre' if k < 8 else 'k_bout')
        for r in range(2):
            for t in (1, -1):
                tv = max(0.7, e * 0.36 * (1 - 0.05 * r))
                o = avance(avance(avance(p, d, L * (0.28 + 0.46 * r)), bas, e * 0.5), cote_, t * e * 0.2)
                m.segment(nom, o, bas, 0.9 * tv / 2 + 0.3, tv, tv, 'k_vent', faces=['south', 'east', 'west', 'up', 'down'])
        if k in (0, 1, 2, 3) or (k == 5 and i < 3):                    # echine : plaques puis epines
            haut = [-x for x in bas]
            o = avance(avance(p, d, L * 0.25), haut, e * 0.44)
            m.segment(nom, o, [d[j] * 0.8 + haut[j] * 0.6 for j in range(3)], 5.4 - k * 0.6, e * 0.62, 1.5, 'o_plaque')
            m.segment(nom, avance(o, haut, 0.6), [d[j] * 0.35 + haut[j] for j in range(3)], 4.6 - k * 0.5, 1.2, 1.2, 'o_corail')
        p = avance(p, d, L)
    # voile entre ce bras et le suivant
    if i < 4:
        w = 'voile%d_%s' % (i, c)
        mi = (BRAS[i] + BRAS[i + 1]) / 2.0
        m.bone(w, 'corps', [0, 33, AXE_Z], [0, -s * mi, 0])
        q = [0, 32, AXE_Z - 9]
        for lac in (-17, 0, 17):
            plan(m, w, q, vec(-40 + abs(lac) * 0.2, lac), 25, 9.4, 'k_web', haut=(lac * 0.01, 1, -0.8))


def chasse(m, s):
    """Grand tentacule de chasse : fin, leve tres haut, termine par une massue a crochets."""
    c = cote(s)
    nom = 'chasse_' + c
    m.bone(nom, 'corps', [0, 36, AXE_Z], [0, -s * 42, 0])
    p, lac = [0, 35, AXE_Z - 10], 0.0
    prof = (-18, 6, 34, 58, 74, 84, 88, 84, 70, 44)
    for k in range(10):
        u = k / 9.0
        if k % 2 == 0:
            n2 = 'chasse%d_%s' % (k // 2 + 1, c)
            m.bone(n2, nom, list(p))
            nom = n2
        lac += s * (-6 if k < 5 else 5)
        d = vec(prof[k], lac)
        e = 4.8 - 2.2 * u
        tronc(m, nom, p, d, 10.6, e, e, 'k_dos' if k < 4 else 'k_flanc' if k < 8 else 'k_bout', 'k_flanc')
        if k % 2:                                                    # anneaux lumineux
            m.segment(nom, avance(p, d, 4), d, 1.0, e + 0.5, e + 0.5, 'k_lum')
        p = avance(p, d, 10.6)
    m.bone('massue_' + c, nom, list(p))
    b = 'massue_' + c
    for k, (L, w) in enumerate(((5, 5.4), (7, 8.6), (6, 7.0), (6, 4.2), (4, 2.0))):
        phi = 34 - k * 13
        d, bas = vec(phi, lac), vec(phi - 90, lac)
        m.segment(b, avance(p, d, -0.4), d, L + 0.8, w, w * 0.52, 'k_bout')
        m.segment(b, avance(p, bas, w * 0.2), d, L, w * 0.8, w * 0.3, 'k_ventre')
        cote_ = [-d[2], 0, d[0]]
        for t in (1, -1):
            if k < 4:
                o = [p[j] + d[j] * L * 0.5 + bas[j] * w * 0.3 + cote_[j] * t * w * 0.24 for j in range(3)]
                m.segment(b, o, bas, 1.2, w * 0.3, w * 0.3, 'k_vent', faces=['south', 'east', 'west', 'up', 'down'])
                o = [p[j] + d[j] * L * 0.5 + cote_[j] * t * w * 0.46 for j in range(3)]
                f = [cote_[j] * t * 0.9 + d[j] * 0.7 + bas[j] * 0.3 for j in range(3)]
                q = m.segment(b, o, f, 3.4, 1.4, 1.4, 'o_dent')[1]
                m.segment(b, q, [f[j] * 0.4 + bas[j] + d[j] * 0.3 for j in range(3)], 2.8, 0.9, 0.9, 'o_dent')
        p = avance(p, d, L)


def tete(m):
    b = 'tete'
    m.bone(b, 'corps', [0, 40, 4])
    m.cube(b, [-12, 33, -8], [24, 17, 24], 'k_dos')
    m.cube(b, [-14, 36, -5], [28, 12, 18], 'k_dos')
    m.cube(b, [-9, 45, -10.5], [18, 8, 22], 'k_flanc')
    m.cube(b, [-7, 37, -10.6], [14, 9, 4], 'k_flanc')
    # front : arete de plaques entre les yeux
    for k, (y, z, w) in enumerate(((44.5, -12.2, 5), (48.4, -11.6, 7), (52.2, -9.4, 9))):
        m.cube(b, [-w / 2, y, z], [w, 4.6, 2.2], 'o_plaque', pivot=[0, y, z], rotation=[16 + k * 12, 0, 0])
    m.cube(b, [-1.4, 46.2, -13.2], [2.8, 2.8, 1.6], 'k_lum', pivot=[0, 47.6, -12.4], rotation=[16, 0, 45])
    for s in (1, -1):
        # oeil : globe saillant dans une orbite lourde, arcade de corne
        o = 'oeil_' + cote(s)
        m.bone(o, b, P(s, 11, 43, -7))
        r = [0, s * -34, 0]
        pv = P(s, 11, 43, -7)
        m.cube(o, [pv[0] - 5, 37.6, -11], [10, 10.8, 7], 'k_flanc', pivot=pv, rotation=r)
        m.cube(o, [pv[0] - 3.9, 39, -11.7], [7.8, 7.6, 1.0], 'o_oeil', pivot=pv, rotation=r)
        m.cube(o, [pv[0] - 5.2, 46.2, -13.2], [10.4, 2.4, 5.6], 'o_plaque', pivot=pv, rotation=[0, s * -34, s * 13])
        m.cube(o, [pv[0] - 4.8, 36.8, -12.2], [9.6, 2.2, 3], 'k_dos', pivot=pv, rotation=[0, s * -34, s * -5])
        # couronne : cornes de corail ramifiees
        for (x, y, z, dx, dy, dz, L) in ((9, 50, -5, 0.5, 1, -0.35, 11), (12.4, 48, 1, 0.9, 0.9, 0.0, 13), (12.4, 46, 8, 1, 0.55, 0.45, 11)):
            q, d = P(s, x, y, z), P(s, dx, dy, dz)
            for t in range(4):
                e = 3.0 - 0.65 * t
                q2 = m.segment(b, q, d, L / 4 + 0.6, e, e, 'o_corail')[1]
                if t in (1, 2):
                    m.segment(b, q2, [d[0] + s * (0.7 if t == 1 else -0.6), d[1] * 0.6, d[2] - 0.5], L * 0.26, 1.2, 1.2, 'o_corail')
                q = q2
                d = [d[0] * 0.75, d[1] + 0.25, d[2]]
            m.segment(b, q, d, 1.6, 1.3, 1.3, 'k_lum')
        # branchies : fentes lumineuses
        for k in range(3):
            m.cube(b, [s * 14.05 - 0.3, 38.4, 2.4 + k * 3.2], [0.6, 7.4 - k, 1.0], 'k_lum', pivot=P(s, 14, 42, 3 + k * 3.2), rotation=[-14, 0, 0])
    # gueule : anneau de chair, dents, bec noir
    m.cube(b, [-8, 25.4, -11.4], [16, 11.6, 10], 'k_ventre')
    m.cube(b, [-6.2, 26.6, -11.9], [12.4, 9.2, 1], 'k_gueule')
    for k in range(10):
        a = math.radians(36 * k + 18)
        x, y = 6.0 * math.cos(a), 31.2 + 4.6 * math.sin(a)
        m.segment(b, [x, y, -11.8], [-math.cos(a) * 0.55, -math.sin(a) * 0.55, -0.7], 2.8, 1.3, 1.3, 'o_dent')
    for k in range(8):                                               # palpes : petite barbe de chair autour de la gueule
        x = -7.4 + k * 2.11
        q, d = [x, 26.4 - (k % 2) * 0.8, -11], [x * 0.05, -0.7, -0.75]
        for t in range(3):
            q = m.segment(b, q, d, 3.0, 2.0 - t * 0.5, 2.0 - t * 0.5, 'k_ventre' if t < 2 else 'k_bout')[1]
            d = [d[0] * 1.2, d[1] + (0.1 if k % 2 else -0.15), d[2] + 0.12]
    m.bone('bec_h', b, [0, 33.5, -10])
    for k, (L, w, y) in enumerate(((4.4, 7.6, 0.6), (4, 5.8, 0.2), (3.6, 3.8, -1.2), (2.6, 2.0, -3.4))):
        m.segment('bec_h', [0, 33 + y, -10.4 - k * 3.3], [0, -0.1 - 0.34 * k, -1], L, w, 4.8 - k * 0.9, 'o_bec')
    m.bone('bec_b', b, [0, 28.6, -10])
    for k, (L, w) in enumerate(((4.4, 6.2), (3.6, 4.2), (2.4, 2.4))):
        m.segment('bec_b', [0, 27.8 + k * 0.7, -10.4 - k * 3.4], [0, 0.12 + 0.25 * k, -1], L, w, 3 - k * 0.6, 'o_bec')


def manteau(m):
    pts = [(0, 48, 5), (0, 58, 9), (0, 69, 14.5), (0, 80, 21), (0, 90, 29), (0, 97.5, 38), (0, 101.5, 46)]
    dim = [(27, 25), (32, 30), (31, 29), (26, 24), (18, 17), (9, 9)]
    nom = 'corps'
    for i, (p, q) in enumerate(zip(pts, pts[1:])):
        if i % 2 == 0:
            n2 = 'manteau%d' % (i // 2 + 1)
            m.bone(n2, 'tete' if i == 0 else nom, list(p))
            nom = n2
        d = [q[k] - p[k] for k in range(3)]
        L = math.sqrt(sum(x * x for x in d))
        d = [x / L for x in d]
        w, h = dim[i]
        tronc(m, nom, p, d, L, w, h, 'k_dos', 'k_flanc' if i > 3 else 'k_dos', rab=2)
        av, ar = [0, d[2], -d[1]], [0, -d[2], d[1]]                   # vers l'avant / le dos
        if i < 5:
            # cuirasse : tuiles de coquille qui se chevauchent, sur l'avant et les epaules
            for x, wt, dec in ((2, 0.36, 0.0), (-2, 0.36, 0.0), (1, 0.42, 0.37), (-1, 0.42, 0.37), (0, 0.5, 0.52)):
                n_ = [x * 0.62, av[1] * (1 - abs(x) * 0.42), av[2] * (1 - abs(x) * 0.42)]
                o = [x * w * (0.35 if abs(x) == 1 else 0.262), p[1] - d[1] + av[1] * h * dec, p[2] - d[2] + av[2] * h * dec]
                dt = [n_[j] * 0.2 + d[j] for j in range(3)]
                lame(m, nom, o, dt, L * (1.42 if x == 0 else 1.3), w * wt, 1.0, 'k_tuile', haut=n_)
                o2 = [o[j] + n_[j] * 0.7 for j in range(3)]
                lame(m, nom, o2, dt, L * 1.12, 1.6, 1.6, 'o_plaque', haut=n_)
            for k in range(2):                                      # epine dorsale
                o = [0, p[1] + d[1] * L * (0.2 + 0.5 * k) + ar[1] * h * 0.47, p[2] + d[2] * L * (0.2 + 0.5 * k) + ar[2] * h * 0.47]
                e = m.segment(nom, o, [0, d[1] * 0.5 + ar[1], d[2] * 0.5 + ar[2]], 5.4 - i * 0.6, 2.6, 2.6, 'o_corail')[1]
                m.segment(nom, e, [0, d[1] + ar[1] * 0.7, d[2] + ar[2] * 0.7], 4 - i * 0.5, 1.4, 1.4, 'o_corail')
        for s in (1, -1):                                           # bernacles
            for k in range(3):
                a = 0.2 + 0.28 * k
                o = [s * w * 0.49, p[1] + d[1] * L * a + (k - 1) * 2.2 * av[1], p[2] + d[2] * L * a + (k - 1) * 4.2]
                t = (3.4, 2.4, 1.8)[(k + i) % 3]
                if i < 5:
                    m.segment(nom, o, [s, 0.2, 0.1 * (k - 1)], t * 0.8, t, t, 'o_bernacle')
                    m.segment(nom, [o[0] + s * t * 0.7, o[1] + 0.1, o[2]], [s, 0.2, 0], 0.5, t * 0.5, t * 0.5, 'e_vide')
    # grandes nageoires du manteau : deux ailes de raie
    for s in (1, -1):
        b1, b2 = 'aileron_' + cote(s), 'aileron2_' + cote(s)
        m.bone(b1, 'manteau2', P(s, 13, 78, 20))
        m.bone(b2, b1, P(s, 27, 88, 22))
        for k in range(7):
            u = k / 6.0
            o = P(s, 11.5 - u * 6.5, 68 + 29 * u, 15 + 22 * u)
            a = math.radians(-6 + 62 * u)
            d = P(s, math.cos(a), math.sin(a) * 0.86, math.sin(a) * 0.5 + 0.1)
            L = 19 + 13 * math.sin(math.pi * (0.2 + 0.62 * u))
            nf = (0, -0.55, 0.84)
            plan(m, b1, o, d, L * 0.66, 9.6, 'k_web', haut=nf)
            lame(m, b1, o, d, L * 0.7, 1.7 - u * 0.5, 1.7 - u * 0.5, 'k_flanc', haut=nf)
            g = math.sqrt(sum(x * x for x in d))
            e = [o[j] + d[j] / g * L * 0.5 for j in range(3)]
            d2 = [d[0] * 0.96, d[1] + 0.12, d[2] + 0.12]
            plan(m, b2, e, d2, L * 0.72, 11.5, 'k_voile', haut=nf, ep=0.5)


def trophees(m):
    """Ancre prise dans ses plaques et sa chaine, mat brise d'un navire plante dans le dos."""
    b = 'trophee'
    m.bone(b, 'manteau1', [0, 60, 10])
    # chaine : fait le tour du manteau en biais
    pts = []
    for k in range(25):
        a = 2 * math.pi * k / 24
        r = 1.0 / max(abs(math.cos(a)) / 17.2 + abs(math.sin(a)) * 0.018, abs(math.sin(a)) / 17.4 + abs(math.cos(a)) * 0.018)
        x, z = r * math.sin(a), -r * math.cos(a)
        pts.append([x, 63 - z * 0.42 + x * 0.34, 11.6 + z * 0.96])
    for k, (p, q) in enumerate(zip(pts, pts[1:])):
        d = [q[j] - p[j] for j in range(3)]
        L = math.sqrt(sum(x * x for x in d))
        w, h = (3.4, 1.3) if k % 2 else (1.3, 3.4)
        m.segment(b, p, d, L + 0.9, w, h, 'o_ancre')
    # ancre pendue sur le flanc gauche
    m.bone('ancre', b, [18, 68, 8])
    a = 'ancre'
    m.segment(a, [18.4, 69, 6], [0.12, -1, -0.1], 22, 2.4, 2.4, 'o_ancre')
    m.segment(a, [19.0, 65.6, 0.4], [0, 0, 1], 11, 1.8, 1.8, 'o_mat')
    m.segment(a, [18.4, 71, 6], [0, -1, 0], 3, 3.6, 1.2, 'o_ancre')
    for t in (1, -1):
        o = [20.8, 47.4, 4 - t * 0.2]
        e = m.segment(a, o, [0, 0.3, t], 6, 2.4, 2.4, 'o_ancre')[1]
        e = m.segment(a, e, [0, 1, t * 0.7], 4.6, 2.0, 2.0, 'o_ancre')[1]
        m.segment(a, [e[0], e[1] - 1.6, e[2] - t * 1.2], [0, 1, t * 0.2], 3.4, 1.4, 3.6, 'o_ancre')
    # mat brise, vergue et voile en lambeaux
    m.bone('mat', 'manteau2', [-9, 80, 26])
    v = 'mat'
    m.segment(v, [-7, 76, 24], [-0.42, 1, 0.34], 40, 2.8, 2.8, 'o_mat')
    m.segment(v, [-22, 106.5, 34.6], [-0.42, 1, 0.34], 5, 1.4, 1.4, 'o_mat')
    m.segment(v, [-31, 98, 30.5], [1, 0.36, 0.12], 27, 1.8, 1.8, 'o_mat')
    m.cube(v, [-29, 79, 31], [23, 21, 0.4], 'o_toile', pivot=[-18, 101, 31], rotation=[8, -8, 20], faces=['north', 'south'])
    for y in (0.36, 0.44):
        m.segment(v, [-7 - 0.42 * 36 * y, 76 + 36 * y, 24 + 0.34 * 36 * y], [-0.42, 1, 0.34], 1.0, 3.6, 3.6, 'o_ancre')
    # algues qui pendent
    for (x, y, z, L) in ((-26, 98, 30, 16), (12, 82, 7, 14), (-14, 62, 0, 13), (15.6, 60, 18, 15)):
        plan(m, 'manteau2' if y > 80 else 'manteau1', [x, y, z], [0.05 * (1 if x > 0 else -1), -1, 0.08], L, 3.4, 'o_algue', haut=(0.6 if x > 0 else -0.6, 0, -1))


def build():
    m = Model('kraken')
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 36, AXE_Z])
    tronc(m, 'corps', [0, 25, AXE_Z], [0, 1, 0.01], 14, 25, 23, 'k_dos', rab=0)
    tete(m)
    manteau(m)
    trophees(m)
    for i in BRAS:
        for s in (1, -1):
            prof = PROFILS[i] if s > 0 else [x + (4 if k > 4 else 0) - (8 if k > 7 else 0) for k, x in enumerate(PROFILS[i])]
            bras(m, s, i, prof, DERIVE[i] if s > 0 else -DERIVE[i] * 0.6)
    for s in (1, -1):
        chasse(m, s)
    return m


if __name__ == '__main__':
    k = build()
    print(len(k.bones), sum(len(b.cubes) for b in k.bones))
