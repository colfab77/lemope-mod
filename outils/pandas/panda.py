"""Le peuple panda : armee du bambou, culture sino-nippone.
Cinq rangs : sentinelle, lutteur, maitre du the, eclaireuse (panda roux) et general.
Os aux memes noms que les autres peuples (fennecs, rats, felins).  Avant vers -Z, cote +1 = '_l'."""
import math
import chemins  # noqa: F401
from geo import Model
from formes_epique import P, cote, plume

RANGS = {   # espece, largeur, echelle en jeu, nom
    'sentinelle': ('geant', 1.0, 0.86, 'Sentinelle de bambou'),
    'lutteur': ('geant', 1.16, 0.96, 'Lutteur du mont'),
    'maitre_the': ('geant', 0.98, 0.82, 'Maître du thé'),
    'eclaireuse': ('roux', 0.74, 0.76, 'Éclaireuse (panda roux)'),
    'general': ('geant', 1.12, 1.02, 'Général au tigre'),
}
PEAUX = {
    'geant': dict(corps='p_blanc', haut='p_noir', membre='p_noir', tete='p_blanc', oreille='p_noir', m_corps='p_m_blanc', m_haut='p_m_noir',
                  m_membre='p_m_noir', joue='p_m_blanc', museau='p_blanc', tache='p_noir'),
    'roux': dict(corps='p_noir', haut='p_roux', membre='p_noir', tete='p_roux', oreille='p_roux', m_corps='p_m_noir', m_haut='p_m_roux',
                 m_membre='p_m_noir', joue='p_m_blanc', museau='p_blanc', tache='p_roux'),
}


def bloc(m, b, s, x0, y, z, w, h, d, mat, **kw):
    """Cube dont x0 est le bord interieur du cote +1, repete en miroir du cote -1."""
    return m.cube(b, [x0 if s > 0 else -x0 - w, y, z], [w, h, d], mat, **kw)


# ====================================================================== corps
def corps(m, espece, k, nu=False, leve=0, robe=False):
    p = PEAUX[espece]
    m.bone('root', None, [0, 0, 0])
    b, t = 'bassin', 'torse'
    m.bone(b, 'root', [0, 13, 0])
    m.cube(b, [-7.4 * k, 9.4, -5.6], [14.8 * k, 6, 12], p['corps'])
    m.bone(t, b, [0, 15, 0])
    m.cube(t, [-7.8 * k, 13, -7.0], [15.6 * k, 12, 13.6], p['corps'])
    m.cube(t, [-8.8 * k, 14.4, -5.4], [17.6 * k, 8.6, 10.8], p['corps'])
    m.cube(t, [-6.2 * k, 13.8, -8.6], [12.4 * k, 9, 3], p['corps'])
    m.cube(t, [-7.4 * k, 24, -5.8], [14.8 * k, 6.4, 11.4], p['haut'])
    m.cube(t, [-5.8 * k, 29.6, -4.8], [11.6 * k, 2.8, 9.4], p['haut'])
    for r in range(3 if nu else 1):                                    # poitrail et flancs touffus
        for i in range(4 - r % 2):
            x = (i - (3 - r % 2) / 2) * 3.6 * k
            plume(m, t, [x, 27.0 - r * 3.4, -6.4 - r * 0.9], [x * 0.04, -1, -0.16 + r * 0.1], 5.6, 4.2, p['m_haut'] if r == 0 else p['m_corps'])
    for s in (1, -1):
        m.mirror_group('fl')
        for r in range(2 if nu else 0):
            for i in range(3):
                plume(m, t, P(s, 8.8 * k, 21.5 - r * 4.2, -3.4 + i * 3.6), [s * 0.12, -1, 0.2], 5.4, 4.4, p['m_corps'], droit=True)
        m.mirror_group(None)
    # jambes courtes et solides
    hx = 4.7 * k
    for s in (1, -1):
        c, ti, pi = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        w = 7.0 * min(k, 1.05)
        m.bone(c, b, P(s, hx, 13, 0))
        m.bone(ti, c, P(s, hx, 7, 0))
        m.bone(pi, ti, P(s, hx, 2.6, 0.6))
        m.mirror_group('ja')
        bloc(m, c, s, hx - w / 2, 6, -4.2, w, 8, 8.6, p['membre'])
        bloc(m, ti, s, hx - w * 0.44, 1.6, -3.3, w * 0.88, 5.6, 7, p['membre'])
        for i in range(0 if robe else 3):
            plume(m, c, P(s, hx + w / 2, 8.4, -2.6 + i * 2.8), [s * 0.2, -1, 0.15], 5, 3.6, p['m_membre'], droit=True)
        bloc(m, pi, s, hx - w / 2, 0, -6.8, w, 2.8, 10.4, p['membre'])
        for i in range(4):
            x = hx + (i - 1.5) * w * 0.25
            m.cube(pi, [s * x - 0.8, 0, -7.8], [1.6, 2.0, 1.6], p['membre'])
            m.horn(pi, P(s, x, 0.9, -7.6), [0, -0.2, -1], 1.9, 0.9, 'p_griffe', parts=2)
        m.mirror_group(None)
    # bras
    ax = 9.6 * k
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        w = 6.0 * min(1.1, max(k, 0.84))
        m.bone(a, t, P(s, ax - 1, 28.6, 0))
        m.bone(f, a, P(s, ax + 0.4, 21, 0))
        m.bone(mn, f, P(s, ax + 0.4, 13.6, 0))
        m.mirror_group('br')
        bloc(m, a, s, ax - w / 2, 20.4, -3.4, w, 9.8, 6.8, p['membre'])
        bloc(m, a, s, ax - w / 2 - 1.2, 25.4, -3.0, w + 0.6, 5.6, 6.0, p['haut'])
        bloc(m, f, s, ax - w / 2 + 0.2, 13.4, -3.2, w * 1.04, 7.8, 6.4, p['membre'])
        for i in range(3):
            plume(m, f, P(s, ax + 0.4 + (i - 1) * 1.9, 18.6 - abs(i - 1), 3.2), [s * (i - 1) * 0.15, -1, 0.7], 6.0, 3.6, p['m_membre'])
        bloc(m, mn, s, ax - w / 2 + 0.6, 9.4, -3.0, w * 0.92, 4.6, 6.0, p['membre'])
        for i in range(4):
            bloc(m, mn, s, ax - w / 2 + 0.9 + i * w * 0.215, 8.2, -3.7, w * 0.19, 3.2, 3.0, p['membre'])
            m.horn(mn, P(s, ax - w / 2 + 1.5 + i * w * 0.215, 8.7, -3.0), [0, -1, 0.1], 1.7, 0.8, 'p_griffe', parts=2)
        m.mirror_group(None)
    m.bone('arme', 'main_r', [-(ax + 0.4), 10.6, -1.0])
    m.bone('arme_g', 'main_l', [ax + 0.4, 10.6, -1.0])
    tete(m, espece, p, leve)
    return dict(k=k, hx=hx, ax=ax, p=p)


def tete(m, espece, p, leve):
    roux = espece == 'roux'
    m.bone('cou', 'torse', [0, 30.5, -0.6])
    m.cube('cou', [-4.4, 29.4, -4.0], [8.8, 4, 7.6], p['haut'])
    h = 'tete'
    m.bone(h, 'cou', [0, 32, -1])
    e = 0.92 if roux else 1.0
    L = 7.0 * e
    m.cube(h, [-L, 31.4, -8.4], [2 * L, 10.4, 12], p['tete'])
    m.cube(h, [-L - 1.1, 32.2, -6.8], [2 * L + 2.2, 7.4, 8.8], p['tete'])
    m.cube(h, [-L + 1.4, 41.4, -7.2], [2 * L - 2.8, 1.5, 9.2], p['tete'])
    m.cube(h, [-L + 1.6, 33, 3.2], [2 * L - 3.2, 7.4, 1.6], p['tete'])
    m.cube(h, [-3.5, 31.8, -11.8], [7.0, 4.2, 4], p['museau'])                # museau
    m.cube(h, [-2.4, 35.6, -10.9], [4.8, 1.8, 3], p['museau'] if not roux else 'p_roux_c')
    m.cube(h, [-1.6, 34.8, -12.5], [3.2, 1.7, 1.4], 'p_nez')
    m.cube(h, [-0.25, 33.2, -12.0], [0.5, 1.8, 0.4], 'p_nez')
    m.bone('machoire', h, [0, 32.2, -7.6])
    m.cube('machoire', [-2.9, 30.7, -11.2], [5.8, 1.5, 4.6], p['museau'])
    for s in (1, -1):
        m.mirror_group('te')
        r = [0, 0, s * 24]
        if roux:                                                       # joues et sourcils blancs, larmes rousses
            bloc(m, h, s, 2.6, 32.0, -8.9, 4.6, 4.0, 1.0, 'p_blanc')
            bloc(m, h, s, 1.8, 39.0, -8.8, 3.0, 1.7, 0.8, 'p_blanc', pivot=P(s, 3.3, 39.8, -8.5), rotation=[0, 0, s * 16])
            m.segment(h, P(s, 3.8, 37.0, -9.1), [s * 0.45, -1, 0], 5.4, 1.4, 0.5, 'p_roux')
        else:
            bloc(m, h, s, 1.7, 34.8, -9.0, 4.0, 4.8, 1.0, p['tache'], pivot=P(s, 3.7, 37.2, -8.6), rotation=r)
            bloc(m, h, s, 2.9, 33.8, -8.9, 3.4, 2.2, 0.9, p['tache'], pivot=P(s, 4.2, 35, -8.6), rotation=r)
        bloc(m, h, s, 2.5, 36.4, -9.4, 2.2, 1.6, 0.6, 'p_oeil_or' if roux else 'p_oeil')
        m.segment(h, P(s, 1.8, 38.0, -9.3), [s * 1, 0.34, 0], 3.8, 1.0, 1.1, p['tache'])                  # paupiere severe
        for i in range(4):                                             # favoris
            plume(m, h, P(s, L + 0.7, 38.6 - i * 2.1, -5.4 + (i % 2)), [s * (0.6 - i * 0.06), -0.25 - i * 0.24, 0.8], 6.4 + (i % 2), 4.2,
                  p['joue'] if not roux or i > 0 else 'p_m_roux', droit=True, roll=s * 10)
        plume(m, h, P(s, L - 0.6, 32.6, -7.4), [s * 0.4, -1, 0.25], 4.6, 4.4, p['joue'])
        o = 'oreille_' + cote(s)
        q = P(s, L - 1.2, 41.0, -2.4)
        m.bone(o, h, q, [0, 0, s * -20])
        y0 = leve
        if roux:                                                       # grandes oreilles pointues bordees de blanc
            for (y, w, l) in ((40.4, 6.0, 3.0), (43.2, 4.6, 2.2), (45.2, 3.0, 1.8), (46.8, 1.5, 1.4)):
                m.cube(o, [q[0] - w / 2, y, -2.6], [w, l, 1.4], 'p_blanc')
                m.cube(o, [q[0] - w / 2 + 0.7, y - 0.2, -3.0], [max(0.6, w - 1.4), l - 0.2, 2.2], 'p_roux')
            m.cube(o, [q[0] - 1.1, 41.0, -3.4], [2.2, 3.4, 0.5], 'p_noir')
        else:
            m.cube(o, [q[0] - 2.6, 40.6 + y0, -3.4], [5.2, 3.4, 2.2], 'p_noir')
            m.cube(o, [q[0] - 1.9, 43.8 + y0, -3.2], [3.8, 1.2, 1.9], 'p_noir')
            m.cube(o, [q[0] - 1.5, 41.2 + y0, -3.7], [3.0, 2.4, 0.5], 'p_coussin')
        m.mirror_group(None)
    for i in range(3):                                                 # toupet
        plume(m, h, [(i - 1) * 2.4, 42.6, -5.6], [(i - 1) * 0.3, 1, 0.9], 4.4, 3.4, 'p_m_blanc' if not roux else 'p_m_roux')
    for i in range(5):                                                 # fourrure de nuque
        plume(m, h, [(i - 2) * 2.6, 35.4 - abs(i - 2) * 0.5, 4.4], [(i - 2) * 0.12, -1, 0.5], 6, 4.4, p['joue'] if not roux else 'p_m_roux')


def queue_courte(m, k):
    m.bone('queue1', 'bassin', [0, 12.6, 6])
    m.cube('queue1', [-2.2, 10.8, 5.8], [4.4, 3.8, 2.4], 'p_blanc')
    for i in range(3):
        plume(m, 'queue1', [(i - 1) * 1.4, 13.8, 7.2], [(i - 1) * 0.3, -0.7, 0.8], 4.4, 3.6, 'p_m_blanc')


def queue_annelee(m):
    """Grosse queue touffue du panda roux, en anneaux clairs et sombres."""
    pts = [[0, 12, 5], [0, 11.6, 10.5], [0, 13.4, 16], [0, 17.4, 20], [0, 22.6, 21.6], [0, 27.4, 20.4]]
    tail = (3.6, 4.6, 5.4, 5.6, 4.6)
    par = 'bassin'
    for i, (p, q) in enumerate(zip(pts, pts[1:])):
        b = 'queue%d' % (i + 1)
        m.bone(b, par, p)
        par = b
        d = [q[j] - p[j] for j in range(3)]
        L = math.sqrt(sum(x * x for x in d))
        g = [x / L for x in d]
        e = tail[i]
        for j in range(2):
            z = [p[n] + g[n] * L * j / 2 for n in range(3)]
            m.segment(b, z, d, L / 2 + 0.3, e, e, 'p_roux' if j == 0 else 'p_roux_c')
            for r in range(6):
                a = math.radians(r * 60 + j * 30)
                v = [0, -g[2], g[1]]
                rad = [math.cos(a) if n == 0 else v[n] * math.sin(a) for n in range(3)]
                plume(m, b, [z[n] + rad[n] * e * 0.46 for n in range(3)], [g[n] + rad[n] * 0.5 for n in range(3)], 4.4, 3.8,
                      'p_m_roux' if j == 0 else 'p_m_blanc', droit=abs(math.cos(a)) > 0.6)


# ====================================================================== equipement
def chapeau(m, b, c, R, H, mat='p_paille', n=12, bord=True):
    """Chapeau conique : n pans triangulaires en paille tressee, pointe et jonc du bord."""
    L = math.hypot(R, H)
    larg = 2 * (R + 0.2) * math.tan(math.pi / n)
    for i in range(n):
        a = 2 * math.pi * (i + 0.5) / n
        d = [math.sin(a) * R, -H, math.cos(a) * R]
        m.segment(b, [c[0], c[1] + H, c[2]], d, L, larg, 0.4, mat, faces=['up', 'down'])
        if bord:
            r = R * math.cos(math.pi / n) * 1.03
            q = [c[0] + math.sin(a) * r, c[1], c[2] + math.cos(a) * r]
            m.segment(b, [q[0] - math.cos(a) * larg / 2, q[1], q[2] + math.sin(a) * larg / 2], [math.cos(a), 0, -math.sin(a)], larg, 0.7, 0.7, 'p_bambou_or')
    m.cube(b, [c[0] - 0.9, c[1] + H - 1.2, c[2] - 0.9], [1.8, 2.0, 1.8], 'p_or')


def epauliere(m, s, d, mat, rangs=4, larg=8.4, lis='p_or'):
    """Sode : grandes plaques lamellaires qui se recouvrent sur le bras."""
    a, x = 'bras_' + cote(s), d['ax'] + 3.1
    m.mirror_group('sode')
    for i in range(rangs):
        y, dx = 28.6 - i * 2.7, i * 0.75
        bloc(m, a, s, x + dx - 0.6, y - 3.4, -larg / 2 - i * 0.15, 1.0, 3.8, larg + i * 0.3, mat, pivot=P(s, x + dx, y, 0), rotation=[0, 0, s * 17])
    bloc(m, a, s, x - 3.4, 30.2, -larg / 2 - 0.2, 4.6, 1.1, larg + 0.4, lis, pivot=P(s, x, 30.4, 0), rotation=[0, 0, s * -22])
    for z in (-1, 1):
        m.segment(a, P(s, x - 0.6, 30.6, z * larg * 0.4), [s * 0.25, -1, 0], 4.6, 0.7, 0.7, 'p_corde_r')
    m.mirror_group(None)


def plastron(m, d, mat, y0=13.6, rangs=4):
    """Do lamellaire : trois pans devant, trois derriere, en rangs qui se recouvrent."""
    k = d['k']
    for i in range(rangs):
        y = y0 + i * 4.0
        gonfle = (1.3, 1.6, 0.7, -0.6)[i]
        z = 8.1 + gonfle
        m.cube('torse', [-5.4 * k, y, -z - 0.6], [10.8 * k, 4.6, 1.2], mat, pivot=[0, y + 4, -z], rotation=[-5, 0, 0])
        m.cube('torse', [-9.0 * k, y, 6.3 + min(gonfle, 0) * 0.4], [18.0 * k, 4.6, 1.2], mat, pivot=[0, y + 4, 6.6], rotation=[5, 0, 0])
        for s in (1, -1):
            m.mirror_group('pl%d' % i)
            q = P(s, 5.2 * k, y, -z)
            Lz = 6.4
            m.cube('torse', [q[0] if s > 0 else q[0] - Lz, y, -z - 0.6], [Lz, 4.6, 1.2], mat, pivot=q, rotation=[0, s * -42, 0])
            if i < 3:
                bloc(m, 'torse', s, 9.0 * k, y, -4.2, 0.9, 4.6, 10.6, mat)
            m.mirror_group(None)


def tassettes(m, d, mat, rangs=3, n=7, y=13.4, sauf=()):
    """Kusazuri : pans lamellaires qui pendent en corolle autour des hanches."""
    k = d['k']
    for i in range(n):
        if i in sauf:
            continue
        a = 2 * math.pi * i / n
        ry = -math.degrees(a)
        for r in range(rangs):
            R = 8.6 + r * 0.95
            c = [math.sin(a) * R * k * 1.03, y - r * 2.7, -math.cos(a) * R * 0.98 + 0.2]
            w = 6.6 + r * 0.5
            m.cube('bassin', [c[0] - w / 2, c[1] - 3.4, c[2] - 0.45], [w, 3.7, 0.9], mat, pivot=c, rotation=[0, ry, 0])


def ceinture(m, d, mat='p_corde', e=2.6, shide=True, y=13.8, r=1.0):
    """Corde sacree tressee, noeud devant, papiers plies en eclair."""
    k, n = d['k'], 16

    def pt(i):
        a = 2 * math.pi * i / n
        sx, cz = math.sin(a), math.cos(a)
        g = (abs(sx) ** 3 + abs(cz) ** 3) ** (-1 / 3)                  # carre arrondi
        return [sx * g * 9.7 * k * r, y - 0.9 * cz, -cz * g * 9.6 * r + 0.2]
    for i in range(n):
        p, q = pt(i), pt(i + 1)
        v = [q[j] - p[j] for j in range(3)]
        g = e + 0.6 * (i % 2)
        m.segment('bassin', [p[j] - v[j] * 0.08 for j in range(3)], v, math.sqrt(sum(x * x for x in v)) * 1.16, g, g, mat)
    z = pt(0)[2]
    m.cube('bassin', [-2.2, y - 2.9, z - e / 2 - 1.2], [4.4, 4.0, 3.0], mat)
    for s in (1, -1):
        m.segment('bassin', [s * 1.4, y - 2, z - e / 2], [s * (0.95 if shide else 0.3), -1, -0.12], 7.6, 1.7, 1.7, mat)
        m.segment('bassin', [s * 1.2, y - 0.6, z - e / 2 - 0.2], [s, 0.5, -0.1], 4.6, 2.2, 1.6, mat)
    if shide:
        for i in (2, 14, 5, 11):
            p = pt(i)
            a = 2 * math.pi * i / n
            for j in range(3):
                dx = (j % 2) * 1.0 - 0.5
                m.cube('bassin', [p[0] - 1 + dx, p[1] - 3.2 - j * 1.9 - e / 2 + 1, p[2] - 0.15], [2.0, 2.0, 0.3], 'p_shide', pivot=[p[0], p[1], p[2]],
                       rotation=[0, -math.degrees(a), 0])


def lanterne(m, b, c, e=1.0, mat='p_papier'):
    x, y, z = c
    m.segment(b, [x, y + 3.6 * e, z], [0, 1, 0], 2.4 * e, 0.4, 0.4, 'p_corde_r')
    m.cube(b, [x - 1.2 * e, y + 2.6 * e, z - 1.2 * e], [2.4 * e, 1.0 * e, 2.4 * e], 'p_bambou_noir')
    m.cube(b, [x - 1.7 * e, y - 1.7 * e, z - 1.7 * e], [3.4 * e, 4.4 * e, 3.4 * e], mat)
    m.cube(b, [x - 2.1 * e, y - 1.0 * e, z - 2.1 * e], [4.2 * e, 3.0 * e, 4.2 * e], mat)
    m.cube(b, [x - 1.2 * e, y - 2.5 * e, z - 1.2 * e], [2.4 * e, 0.9 * e, 2.4 * e], 'p_bambou_noir')
    m.segment(b, [x, y - 2.4 * e, z], [0, -1, 0], 3.2 * e, 1.2 * e, 0.3, 'p_frange')


def etendard(m, d, x, mat, H=30):
    """Sashimono : hampe de bambou dans le dos, longue banniere verticale."""
    b = 'etendard' + ('' if x == 0 else '_l' if x > 0 else '_r')
    m.bone(b, 'torse', [x, 20, 8.6], [9, 0, x * -1.6])
    m.segment(b, [x, 14, 8.8], [0, 1, 0], H + 10, 1.3, 1.3, 'p_bambou')
    m.segment(b, [x - 0.8, 12 + H + 10, 8.8], [1, 0, 0], 11.8, 0.9, 0.9, 'p_bambou')
    m.cube(b, [x + 0.7, 14 + 13, 8.7], [10, H - 6, 0.35], mat)
    m.horn(b, [x, 13.6 + H + 10, 8.8], [0, 1, 0], 3, 1.4, 'p_or', parts=2)
    m.cube(b, [x - 1.6, 15, 7.4], [3.2, 6, 2.6], 't_harnais')


def feuilles(m, b, p, d, n=3, L=6):
    for i in range(n):
        a = (i - (n - 1) / 2) * 0.55
        plume(m, b, p, [d[0] + a, d[1] - abs(a) * 0.3, d[2] + 0.25 * (i % 2)], L * (1 - 0.12 * abs(i - (n - 1) / 2)), 2.0, 'p_feuille')


def protections(m, d, mat, jambes=True):
    """Brassards et jambieres : tiges de bambou fendues, liees de corde rouge."""
    for s in (1, -1):
        m.mirror_group('prot')
        f, t = 'avbras_' + cote(s), 'tibia_' + cote(s)
        for i in range(4):
            m.segment(f, P(s, d['ax'] + 3.7, 13.6, -2.7 + i * 1.8), [s * 0.05, 1, 0], 7.6, 1.5, 1.7, mat)
        for y in (15, 18.8):
            bloc(m, f, s, d['ax'] - 3.1, y, -3.7, 7.6, 1.0, 7.4, 'p_corde_r')
        if jambes:
            for i in range(4):
                m.segment(t, P(s, d['hx'] - 2.7 + i * 1.8, 1.8, -3.9), [0, 1, 0], 6.8, 1.7, 1.4, mat)
            bloc(m, t, s, d['hx'] - 3.7, 4.4, -4.8, 7.4, 1.0, 8.6, 'p_corde_r')
        m.mirror_group(None)


def lance(m, x):
    a, z = 'arme', -1.0
    m.segment(a, [x, -9, z], [0, 1, 0], 51, 1.5, 1.5, 'p_bambou')
    m.cube(a, [x - 1.1, 41, z - 1.1], [2.2, 2.4, 2.2], 'p_or')
    for i in range(6):                                                 # gland de crin rouge
        r = math.radians(i * 60)
        plume(m, a, [x, 41.4, z], [math.sin(r) * 0.55, -1, math.cos(r) * 0.55], 6.4, 2.8, 'p_frange_m')
    for i, (y, w, L) in enumerate(((43.2, 2.2, 2.2), (45.0, 3.8, 3.4), (48.0, 3.0, 3.2), (50.8, 1.8, 2.6), (53.0, 0.8, 1.8))):
        m.cube(a, [x - 0.35, y, z - w / 2], [0.7, L, w], 'p_acier')
    m.cube(a, [x - 0.5, 44.6, z - 0.5], [1.0, 4.6, 1.0], 'p_jade_vif')
    for s in (1, -1):                                                  # croc lateral
        m.horn(a, [x, 44.4, z + s * 0.8], [0, 0.35, s], 3.8, 1.1, 'p_acier', bend=(0, 0.35, 0), parts=3)
    m.horn(a, [x, -8.8, z], [0, -1, 0], 2.4, 1.3, 'p_or', parts=2)


# ====================================================================== rangs
def kit_sentinelle(m, d):
    plastron(m, d, 'p_lames')
    tassettes(m, d, 'p_lames')
    ceinture(m, d, 'p_corde_r', 1.8, shide=False, r=1.06)
    protections(m, d, 'p_bambou')
    for s in (1, -1):
        epauliere(m, s, d, 'p_lames')
    chapeau(m, 'tete', [0, 40.4, -2.4], 13.4, 7.6)
    for s in (1, -1):
        m.segment('tete', P(s, 7.4, 40.6, -5.6), [s * -0.38, -1, -0.05], 11, 0.7, 0.7, 'p_corde_r')
    feuilles(m, 'tete', [4.4, 44.6, -8.0], [0.5, 1, -0.2], 3, 6.4)
    etendard(m, d, -1.5, 'p_etendard', 42)
    m.cube('torse', [-6, 28.6, -6.6], [12, 2.6, 2.2], 'p_soie_rouge')
    lance(m, -(d['ax'] + 0.4))


def kit_lutteur(m, d):
    """Torse nu : corde sacree, tablier brode, gantelets et socques de bambou geant, collier de perles."""
    ceinture(m, d, 'p_corde', 3.6)
    m.cube('bassin', [-5.4, 2.6, -11.2], [10.8, 9.6, 0.5], 'p_etendard', pivot=[0, 12, -11], rotation=[-5, 0, 0])
    m.cube('bassin', [-5.4, 0.9, -11.0], [10.8, 2.2, 0.3], 'p_frange', pivot=[0, 12, -11], rotation=[-5, 0, 0])
    m.cube('bassin', [-5, 3.4, 8.8], [10, 9, 0.5], 'p_soie_rouge', pivot=[0, 12, 9], rotation=[5, 0, 0])
    for i in range(11):                                                # collier : grosses perles laquees
        a = math.radians(-125 + i * 25)
        p = [math.sin(a) * 9.4, 28.6 - 5.6 * max(0, math.cos(a)), -5.2 - 3.6 * max(-0.6, math.cos(a))]
        e = 3.4 if i == 5 else 2.4
        m.cube('torse', [p[0] - e / 2, p[1] - e / 2, p[2] - e / 2], [e, e, e], 'p_jade' if i == 5 else 'p_laque' if i % 2 else 'p_or', pivot=p, rotation=[0, 0, 45 if i == 5 else 20 * i])
    for s in (1, -1):                                                  # gantelets : fagots de bambou geant cercles d'or
        m.mirror_group('gan')
        f, x = 'avbras_' + cote(s), d['ax'] + 0.4
        for i in range(10):
            a = 2 * math.pi * i / 10
            m.segment(f, P(s, x + math.sin(a) * 4.5, 21.8, math.cos(a) * 4.7), [0, -1, 0], 14.4 + (i % 3) * 1.2, 2.9, 2.9, 'p_bambou' if i % 3 else 'p_bambou_or')
        for y in (10.6, 18.0):
            for i in range(8):
                a = 2 * math.pi * i / 8
                m.cube(f, [s * x + math.sin(a) * 5.9 - 2.5, y, math.cos(a) * 6.1 - 0.5], [5.0, 1.6, 1.0], 'p_or', pivot=[s * x + math.sin(a) * 5.9, y, math.cos(a) * 6.1], rotation=[0, math.degrees(a), 0])
        bloc(m, 'avbras_' + cote(s), s, x - 2.6, 5.8, -2.6, 5.2, 2.4, 5.2, 'p_jade_vif')
        bloc(m, 'pied_' + cote(s), s, d['hx'] - 3.8, 1.2, -4.6, 7.6, 1.0, 2, 'p_corde_r')
        for i in range(3):                                             # bandages de cheville
            bloc(m, 'tibia_' + cote(s), s, d['hx'] - 3.6, 2.4 + i * 1.5, -3.8 + (i % 2) * 0.2, 7.2, 1.2, 7.8, 'p_corde')
        m.mirror_group(None)
        plume(m, 'tete', P(s, 1.4, 42.4, 0.4), [s * 0.5, 0.5, 1], 9, 3.0, 'p_frange_m')
    m.cube('tete', [-2.4, 42.4, -2.8], [4.8, 3.6, 4.6], 'p_m_chignon')                                # chignon de lutteur
    m.cube('tete', [-1.7, 45.6, -4.2], [3.4, 1.8, 5.6], 'p_m_chignon')
    m.cube('tete', [-2.6, 43.4, -3.0], [5.2, 1.2, 5.0], 'p_corde_r')
    for s in (1, -1):                                                  # nuages de jade sur les epaules
        m.mirror_group('tat')
        bloc(m, 'bras_' + cote(s), s, d['ax'] + 3.5, 22.6, -3.2, 0.2, 6.4, 6.4, 'p_nuage', faces=['east', 'west'])
        m.mirror_group(None)


def kit_maitre(m, d):
    """Robe de soie, theiere de fonte geante sur le dos (sa vapeur soigne), baton de bambou a lanterne."""
    k = d['k']
    m.cube('torse', [-8.2 * k, 13, -8.9], [16.4 * k, 16.8, 1.1], 'p_soie_verte', pivot=[0, 14, -8], rotation=[-6, 0, 0])
    m.cube('torse', [-9.4 * k, 13, -5.8], [18.8 * k, 17.4, 12.8], 'p_soie_verte')
    for s in (1, -1):                                                  # col croise
        m.segment('torse', P(s, 6.2, 31, -11.0 - 0.2 * s), [-s * 0.55, -1, 0.11], 15.5 if s > 0 else 13, 3.2, 1.0, 'p_soie_creme')
    ceinture(m, d, 'p_corde_r', 2.2, shide=False)
    for i, (y, w, h_) in enumerate(((7.4, 17.8, 6.4), (1.6, 19.6, 6.4))):
        m.cube('bassin', [-w / 2 * k, y, -8.0 - i * 0.9], [w * k, h_, 15.4 + i * 1.8], 'p_soie_verte' if i == 0 else 'p_soie_creme')
    m.cube('bassin', [-3.4, 1.4, -10], [6.8, 11.6, 0.6], 'p_etendard_v', pivot=[0, 13, -9.6], rotation=[-2, 0, 0])
    for s in (1, -1):                                                  # larges manches
        m.mirror_group('man')
        a, f = 'bras_' + cote(s), 'avbras_' + cote(s)
        bloc(m, a, s, d['ax'] - 4.2, 20, -4, 8.0, 11.4, 8, 'p_soie_verte')
        bloc(m, f, s, d['ax'] - 4.0, 14.6, -4.6, 8.4, 7.2, 10.6, 'p_soie_verte')
        bloc(m, f, s, d['ax'] - 4.4, 13.2, -5.0, 9.2, 1.8, 12.0, 'p_soie_creme')
        for i in range(2):                                             # longs sourcils et moustaches de sage
            m.horn('tete', P(s, 5.0, 39.2 - i * 6, -9.2 - i * 2), [s * 0.9, -0.25 - i * 0.5, -0.1], 9, 1.4, 'p_shide', bend=(0, -0.55, 0.05), parts=5)
        m.mirror_group(None)
    for i in range(5):                                                 # barbiche
        plume(m, 'machoire', [(i - 2) * 1.1, 31.2, -10.4 + abs(i - 2) * 0.4], [(i - 2) * 0.06, -1, -0.12], 9 - abs(i - 2) * 1.4, 2.4, 'p_m_blanc')
    chapeau(m, 'tete', [0, 41.2, -2.4], 9.6, 5.4, 'p_paille2')
    # theiere : cuve octogonale, bec, anse de bambou, couvercle, braises dessous
    b = 'theiere'
    m.bone(b, 'torse', [0, 20, 8])
    c = [0, 23.5, 15.4]
    for y, r, h_ in ((-6.6, 5.4, 2.2), (-4.6, 7.4, 3.2), (-1.6, 8.0, 4.0), (2.2, 6.6, 2.2)):
        for i in range(4):
            w = 2 * r * math.tan(math.pi / 8)
            m.cube(b, [c[0] - w / 2, c[1] + y, c[2] - r], [w, h_, 2 * r], 'p_fonte', pivot=c, rotation=[0, i * 45, 0])
    for i in range(8):                                                 # ceinture de clous d'or
        a = math.radians(i * 45)
        q = [c[0] + math.sin(a) * 8.0, c[1] + 0.4, c[2] + math.cos(a) * 8.0]
        m.cube(b, [q[0] - 0.9, q[1] - 0.9, q[2] - 0.9], [1.8, 1.8, 1.8], 'p_or', pivot=q, rotation=[0, i * 45, 45])
    m.cube(b, [-4.4, c[1] + 4.2, c[2] - 4.4], [8.8, 1.2, 8.8], 'p_or')
    m.cube(b, [-3.2, c[1] + 5.2, c[2] - 3.2], [6.4, 1.6, 6.4], 'p_fonte')
    m.cube(b, [-1.2, c[1] + 6.6, c[2] - 1.2], [2.4, 2.2, 2.4], 'p_jade_vif')
    m.horn(b, [7.0, c[1] - 1.6, c[2]], [1, 0.45, 0], 9.6, 3.4, 'p_fonte', bend=(-0.12, 0.35, 0), parts=5)
    for s in (1, -1):
        m.segment(b, [s * 6.4, c[1] + 2.6, c[2]], [s * 0.1, 1, 0], 8.6, 1.3, 1.3, 'p_bambou_or')
        m.segment('torse', [s * 5.4, 30.8, -6.8], [s * 0.06, 0.02, 1], 15, 1.6, 0.8, 't_harnais')
        m.segment('torse', [s * 5.4, 30.8, -7.2], [s * 0.1, -1, -0.1], 12, 1.6, 0.8, 't_harnais')
    m.segment(b, [-7.6, c[1] + 10.8, c[2]], [1, 0, 0], 15.2, 1.6, 1.6, 'p_bambou_or')
    m.cube(b, [-5.4, c[1] - 9.4, c[2] - 5.4], [10.8, 2.9, 10.8], 'p_bambou_noir')
    m.cube(b, [-4.4, c[1] - 7.6, c[2] - 5.7], [8.8, 0.9, 11.4], 'e_braise')
    m.bone('vapeur', b, [12, c[1] + 6, c[2]])
    for i, (x, y, e) in enumerate(((13.6, 6.5, 4.6), (15.4, 11.6, 6.4), (13.0, 17.2, 5.2), (16.2, 21.6, 3.4))):
        m.cube('vapeur', [x - e / 2, c[1] + y - e / 2, c[2]], [e, e, 0.2], 'p_vapeur', faces=['north', 'south'], pivot=[x, c[1] + y, c[2]], rotation=[0, i * 12, i * 40])
        m.cube('vapeur', [x, c[1] + y - e / 2, c[2] - e / 2], [0.2, e, e], 'p_vapeur', faces=['east', 'west'])
    # baton a crosse et lanterne
    x = -(d['ax'] + 0.4)
    m.segment('arme', [x, -9.4, -1], [0, 1, 0], 53, 1.7, 1.7, 'p_bambou_noir')
    m.horn('arme', [x, 43, -1], [0, 1, -0.4], 12, 1.9, 'p_bambou_noir', bend=(0, -0.55, -0.42), parts=6)
    m.cube('arme', [x - 1.2, 41, -2.2], [2.4, 1.6, 2.4], 'p_or')
    feuilles(m, 'arme', [x, 43.4, -0.6], [0, 0.9, 0.9], 3, 6)
    lanterne(m, 'arme', [x, 36.6, -9.6], 1.35)


def kit_eclaireuse(m, d):
    """Panda roux : tenue legere, echarpe au vent, grand arc asymetrique, carquois de bambou."""
    k = d['k']
    plastron(m, d, 'p_lames_or', 15.4, 3)
    tassettes(m, d, 'p_lames_or', 2, 7)
    ceinture(m, d, 'p_corde_r', 1.6, shide=False, r=1.06)
    protections(m, d, 'p_bambou_or')
    epauliere(m, 1, d, 'p_lames_or', 3, 7.2)
    m.cube('torse', [-6.2, 28.4, -6.8], [12.4, 3.6, 12.2], 'p_soie_bleue')                            # echarpe
    m.bone('echarpe', 'torse', [-3, 30, 5.4])
    for i in range(4):
        y = (0, -0.6, 0.4, 0.2)[i]
        m.segment('echarpe', [-3.4 - i * 0.7, 30 - i * 1.4 + y, 5 + i * 5], [-0.14, -0.28 + 0.14 * (i % 2), 1], 5.4, 5.0 - i * 0.3, 0.5, 'p_soie_bleue', roll=-18 + i * 9)
    # bandeau de guerre et masque releve
    m.cube('tete', [-7.0, 39.8, -9.0], [14.0, 1.8, 12.8], 'p_soie_bleue')
    for s in (1, -1):
        m.segment('tete', [s * 0.8, 40.6, 4.0], [s * 0.35, -0.35, 1], 8, 1.8, 0.4, 'p_soie_bleue', roll=60)
    # carquois : tube de bambou geant, fleches empennees
    m.bone('carquois', 'torse', [3, 22, 8], [0, 0, -28])
    m.segment('carquois', [2, 12.6, 9.8], [0, 1, 0], 16, 4.4, 4.4, 'p_bambou')
    for y in (15, 25):
        m.cube('carquois', [-0.6, y, 7.2], [5.2, 1.2, 5.2], 'p_corde_r')
    for i in range(5):
        x, z = 2 + (i % 3 - 1) * 1.2, 9.8 + (i // 3 - 0.5) * 1.6
        m.segment('carquois', [x, 28, z], [0, 1, 0], 6.6 + i % 2, 0.5, 0.5, 'p_bambou_or')
        plume(m, 'carquois', [x, 30.6 + i % 2, z], [0, 1, 0], 5, 2.6, 'p_pl_fleche')
        plume(m, 'carquois', [x, 30.6 + i % 2, z], [0, 1, 0], 5, 2.6, 'p_pl_fleche', droit=True)
    m.segment('torse', [6.2 * k, 29.8, -7.6], [-0.75, -1, -0.12], 17, 1.4, 0.7, 't_harnais')
    # grand arc : prise au tiers bas, deux courbures
    x, a = d['ax'] + 0.4, 'arme_g'
    pts = [(-13, 1.6), (-9.6, -1.8), (-3, -4.0), (4, -3.0), (10.6, -2.4), (17, -4.0), (25, -6.0), (33, -5.0), (39, -1.4), (42.6, 3.0)]
    Q = [[x, y, z - 0.6] for y, z in pts]
    for i, (p, q) in enumerate(zip(Q, Q[1:])):
        v = [q[j] - p[j] for j in range(3)]
        e = 1.8 - 0.8 * abs(i - 4) / 5
        m.segment(a, p, v, math.sqrt(sum(t * t for t in v)) + 0.6, e, e + 0.2, 'p_bambou_noir' if i in (0, 8) else 'p_bambou')
        if i % 2:
            m.cube(a, [p[0] - 1.1, p[1] - 0.6, p[2] - 1.2], [2.2, 1.2, 2.4], 'p_corde_r')
    m.segment(a, Q[0], [Q[-1][j] - Q[0][j] for j in range(3)], math.hypot(55.6, 1.4), 0.35, 0.35, 'p_shide')
    m.cube(a, [x - 1.2, 8.8, -4.2], [2.4, 4.4, 2.4], 'p_corde_r')


def kit_general(m, d):
    """Armure noire et or, casque a grand cimier de bambou dore, deux etendards, fauchard a croissant de jade."""
    k = d['k']
    plastron(m, d, 'p_lames_noir')
    tassettes(m, d, 'p_lames_noir', 4)
    ceinture(m, d, 'p_corde', 3.0, r=1.08)
    protections(m, d, 'p_bambou_or')
    m.cube('torse', [-3.4, 20.0, -11.0], [6.8, 6.8, 1.0], 'p_or', pivot=[0, 23.4, -10.5], rotation=[0, 0, 45])           # miroir de coeur
    m.cube('torse', [-1.8, 21.6, -11.7], [3.6, 3.6, 1.0], 'p_jade_vif', pivot=[0, 23.4, -11.2], rotation=[0, 0, 45])
    m.cube('torse', [-7.4, 28.8, -7.0], [14.8, 2.8, 13], 'p_soie_rouge')
    for s in (1, -1):
        epauliere(m, s, d, 'p_lames_rouge', 5, 10.6)
        m.mirror_group('tig')                                          # griffes de tigre sur les epaules
        for i in range(3):
            m.horn('bras_' + cote(s), P(s, d['ax'] + 1.2, 31, -3.4 + i * 3.4), [s * 0.7, 1, 0], 6.4, 2.0, 'p_or', bend=(s * -0.25, 0.1, 0), parts=4)
        m.mirror_group(None)
    # casque : calotte cannelee, couvre-nuque en corolle, cimier
    h = 'tete'
    m.cube(h, [-7.6, 39.8, -9.2], [15.2, 2.8, 13.4], 'p_lames_noir')
    m.cube(h, [-6.2, 42.4, -7.8], [12.4, 2.2, 10.8], 'p_fonte')
    m.cube(h, [-4.2, 44.4, -5.8], [8.4, 1.6, 7], 'p_fonte')
    m.cube(h, [-1.2, 45.6, -3.6], [2.4, 2.2, 2.4], 'p_or')
    m.segment(h, [0, 39.6, -9.0], [0, -0.12, -1], 3.6, 14.4, 0.8, 'p_laque')
    for i in range(7):
        a = math.radians(-105 + i * 35)
        for r in range(3):
            c = [math.sin(a) * (8.6 + r * 1.5), 40.4 - r * 2.3, -2.4 + math.cos(a) * (7.4 + r * 1.5)]
            m.cube(h, [c[0] - 3.3 - r * 0.4, c[1] - 2.8, c[2] - 0.4], [6.6 + r * 0.8, 3.2, 0.8], 'p_lames_rouge' if r == 1 else 'p_lames_noir', pivot=c, rotation=[0, math.degrees(a), 0])
    m.cube(h, [-2.4, 40.4, -10.6], [4.8, 4.8, 1.0], 'p_or', pivot=[0, 42.8, -10], rotation=[0, 0, 45])
    m.cube(h, [-1.2, 41.6, -11.2], [2.4, 2.4, 1.0], 'p_jade_vif', pivot=[0, 42.8, -10], rotation=[0, 0, 45])
    for s in (1, -1):                                                  # cimier : deux grandes cannes de bambou en croissant
        m.mirror_group('cim')
        m.horn(h, P(s, 1.6, 43.4, -9.8), [s * 1, 0.55, 0], 19, 2.6, 'p_or', bend=(s * -0.16, 0.3, 0.03), parts=7)
        feuilles(m, h, P(s, 5.6, 46.2, -9.4), [s * 0.3, 1, 0], 3, 7)
        m.mirror_group(None)
        m.segment(h, P(s, 7.4, 39, -7), [s * -0.42, -1, -0.05], 10.4, 0.9, 0.9, 'p_corde_r')
        etendard(m, d, s * 5.6, 'p_etendard' if s > 0 else 'p_etendard_v', 32)
    # cape
    m.bone('cape', 'torse', [0, 29, 7.6])
    for i, (y, w) in enumerate(((20.4, 14.6), (11.4, 16.6), (2.6, 18.8))):
        m.cube('cape', [-w / 2, y, 8.0 + i * 1.1], [w, 9.4, 0.6], 'p_soie_rouge', pivot=[0, y + 9, 8], rotation=[7, 0, 0])
    # fauchard : hampe noire, tete de tigre doree, lame en croissant a coeur de jade
    x, a, z = -(d['ax'] + 0.4), 'arme', -1.0
    m.segment(a, [x, -9.4, z], [0, 1, 0], 50, 1.9, 1.9, 'p_bambou_noir')
    m.cube(a, [x - 1.9, 38.6, z - 2.4], [3.8, 4.2, 4.6], 'p_or')
    m.cube(a, [x - 1.4, 39.2, z - 4.0], [2.8, 2.4, 2.0], 'p_or')
    for i in range(6):
        r = math.radians(i * 60)
        plume(m, a, [x, 38.8, z], [math.sin(r) * 0.5, -1, math.cos(r) * 0.5], 8, 3.2, 'p_frange_m')
    p, v = [x, 42.4, z], [0, 1, -0.05]
    for i in range(8):
        L, w = 3.0, (4.6, 6.0, 7.0, 7.2, 6.6, 5.4, 3.8, 2.0)[i]
        _, q = m.segment(a, p, v, L + 0.8, 0.8, w, 'p_acier')
        m.segment(a, [p[0], p[1], p[2] - w * 0.16], v, L + 0.6, 1.1, 1.1, 'p_jade_vif')
        g = math.sqrt(sum(t * t for t in v))
        p = [p[j] + v[j] / g * L for j in range(3)]
        v = [0, v[1] - 0.035 * i, v[2] - 0.05 - 0.055 * i]
    m.horn(a, [x, 49, z + 2.4], [0, 0.5, 1], 5, 1.6, 'p_acier', bend=(0, 0.35, 0), parts=3)
    m.horn(a, [x, -9, z], [0, -1, 0], 4, 2.2, 'p_or', parts=3)


KITS = dict(sentinelle=kit_sentinelle, lutteur=kit_lutteur, maitre_the=kit_maitre, eclaireuse=kit_eclaireuse, general=kit_general)


def build(rang, kit=True):
    espece, k, _, _ = RANGS[rang]
    m = Model('panda_' + rang)
    d = corps(m, espece, k, nu=rang == 'lutteur' or not kit, robe=kit and rang == 'maitre_the', leve={'sentinelle': 3.2, 'maitre_the': 2.0, 'general': 3.4}.get(rang, 0) if kit else 0)
    if espece == 'roux':
        queue_annelee(m)
    elif rang != 'maitre_the' or not kit:                              # sous la robe, elle ne se voit pas
        queue_courte(m, k)
    if kit:
        KITS[rang](m, d)
    return m


# poses d'apercu : (rx, ry, rz, px, py, pz) ; rx > 0 leve le bras vers l'avant
def pose(rang):
    R = {'bras_r': (34, 0, -12, 0, 0, 0), 'avbras_r': (44, 0, 8, 0, 0, 0), 'main_r': (0, 0, 0, 0, 0, 0), 'arme': (-78, 0, 5, 0, 0, 0),
         'bras_l': (12, 0, 10, 0, 0, 0), 'avbras_l': (28, 0, -6, 0, 0, 0), 'cuisse_l': (0, 0, 4, 0, 0, 0), 'cuisse_r': (0, 0, -4, 0, 0, 0)}
    if rang == 'lutteur':
        R.update({'bras_r': (24, 0, -26, 0, 0, 0), 'avbras_r': (52, 0, 20, 0, 0, 0), 'bras_l': (40, 0, 24, 0, 0, 0), 'avbras_l': (64, 0, -18, 0, 0, 0)})
    if rang == 'eclaireuse':
        R.update({'bras_l': (46, 0, 34, 0, 0, 0), 'avbras_l': (24, 0, 0, 0, 0, 0), 'arme_g': (-66.3, -31.7, -13.0, 0, 0, 0), 'bras_r': (10, 0, -10, 0, 0, 0), 'avbras_r': (30, 0, 0, 0, 0, 0)})
    return R
