"""Les pillards corbeaux : humanoides a tete de corbeau, pattes d'oiseau, bras emplumes et manteau de plumes
dont le bas part en fumee.  Quatre rangs : rodeur, harponneur, enfumeuse, roi.

Unites du modele : 50 de haut environ ; l'echelle du jeu est dans ECHELLE.  Sol a y = 0, avant vers -Z, cote +1 = '_l'."""
import math
from geo import Model
import matieres_corbeaux  # noqa: F401
from formes_epique import P, cote, plume, chaine
from corbeau_geant import volute

ECHELLE = {'rodeur': 0.62, 'harponneur': 0.68, 'enfumeuse': 0.64, 'roi': 0.86}
AX = 7.6                                                                 # ecart des epaules


def base(rang):
    m = Model('pillard_' + rang)
    fort = {'rodeur': 0.92, 'harponneur': 1.12, 'enfumeuse': 0.9, 'roi': 1.16}[rang]
    m.bone('root', None, [0, 0, 0])
    b = 'bassin'
    m.bone(b, 'root', [0, 23, 1.5])
    m.segment(b, [0, 20.5, 2.6], [0, 1, -0.12], 6.5, 8.6 * fort, 6.4, 'k_corps')
    for s in (1, -1):                                                    # pattes d'oiseau en trois parties
        c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        hx = 3.0 * fort
        m.mirror_group('pt')
        m.bone(c, b, P(s, hx, 22, 1.5))
        chaine(m, c, [P(s, hx, 23.5, 2.2), P(s, hx + .4, 18, -0.6), P(s, hx + .6, 13.6, -2.4)], [(5.4, 6.4), (4.0, 4.6)], ['k_corps', 'k_corps2'])
        for k in range(3):
            plume(m, c, P(s, hx + 2.5, 21.4 - k * 1.2, 4.0 - k * 2.2), [s * 0.08, -1, -0.32], 9.6, 3.2, 'k_pl', droit=True)
        for k in range(2):
            plume(m, c, P(s, hx - 0.8 + k * 1.9, 20, -1.6 + 0.2 * k), [s * 0.03, -1, -0.22], 8.4, 2.8, 'k_pl2')
        m.bone(t, c, P(s, hx + .6, 13.8, -2.2))
        m.segment(t, P(s, hx + .6, 14.4, -2.6), [0, -1, 0.72], 9.6, 2.2, 2.4, 'k_patte')
        m.bone(p, t, P(s, hx + .6, 6.6, 3.0))
        m.segment(p, P(s, hx + .6, 7.4, 3.2), [0, -1, -0.34], 7.4, 1.9, 2.0, 'k_patte')
        for k in (-1, 0, 1):
            m.segment(p, P(s, hx + .6 + k * .5, 0.8, 1.2), [s * k * 0.45, 0, -1], 4.6, 1.4, 1.5, 'k_patte')
            m.horn(p, P(s, hx + .6 + k * 2.4, 0.9, -3.0), [s * k * 0.45, 0.1, -1], 2.8, 1.3, 'k_serre', bend=(0, -0.45, 0), parts=2)
        m.horn(p, P(s, hx + .6, 0.9, 1.4), [0, 0.05, 1], 3.6, 1.3, 'k_serre', bend=(0, -0.2, 0), parts=2)
        m.mirror_group(None)
    # torse voute
    t = 'torse'
    m.bone(t, b, [0, 26, 1.5])
    chaine(m, t, [[0, 24.4, 1.8], [0, 30.5, 1.0], [0, 38.0, -1.8]], [(9.4 * fort, 7.0), (12.0 * fort, 8.6)], 'k_corps')
    for r in range(3):                                                   # jabot
        for k in range(4 - r % 2):
            x = (k - (3 - r % 2) / 2) * 2.6 * fort
            plume(m, t, [x, 37.4 - r * 3.2, -6.2 + r * 1.0], [x * 0.04, -1, 0.02 + r * 0.05], 7.0, 3.2, 'k_pl2' if r % 2 == 0 else 'k_pl')
    # cou, barbe et tete
    m.bone('cou', t, [0, 37, -2])
    chaine(m, 'cou', [[0, 36, -1.4], [0, 41, -4.4], [0, 44.5, -5.4]], [(7.4, 7.4), (6.4, 6.6)], ['k_corps', 'k_tete'])
    for r in range(3):
        for k in range(4 - (r == 2)):
            x = (k - (3 - (r == 2)) / 2) * 1.9
            plume(m, 'cou', [x, 43.4 - r * 2.2, -9.0 + r * 1.2 + abs(x) * 0.35], [x * 0.12, -1, -0.3 + r * 0.1], 6.0 + r * .5, 2.2, 'k_pl2' if (r + k) % 2 else 'k_pl', roll=x * 6)
    h = 'tete'
    m.bone(h, 'cou', [0, 44, -5])
    m.segment(h, [0, 46.6, -3.4], [0, -0.04, -1], 8.6, 7.0, 6.4, 'k_tete')
    m.segment(h, [0, 49.6, -2.8], [0, -0.18, -1], 8.4, 5.6, 1.9, 'k_tete')
    m.segment(h, [0, 45.4, -11.0], [0, 0, -1], 1.8, 5.6, 4.6, 'k_corps2')
    for s in (1, -1):
        m.mirror_group('t')
        m.cube(h, [3.35 if s > 0 else -3.7, 45.6, -11.4], [0.35, 3.2, 4.4], 'k_vide')
        m.cube(h, [3.55 if s > 0 else -3.9, 46.3, -10.7], [0.35, 1.8, 2.1], 'k_oeil')
        m.cube(h, [3.75 if s > 0 else -4.1, 46.3, -9.9], [0.35, 1.8, 0.6], 'k_vide')
        m.segment(h, P(s, 3.4, 48.6, -12.0), [s * 0.10, 0.26, 1], 7.4, 1.4, 1.2, 'k_corps2')
        for k in range(3):
            plume(m, h, P(s, 3.5, 48 - k * 1.7, -6.4), [s * 0.34, 0.02 - k * 0.3, 1], 6.8, 2.8, 'k_pl', droit=True)
        for k in range(2):
            plume(m, h, P(s, 1.0 + k * 0.9, 47.8 - k * 0.8, -11.8), [s * 0.05, -0.1, -1], 4.4 - k * .5, 1.6, 'k_pl', roll=s * (14 + 26 * k))
        m.mirror_group(None)
    chaine(m, h, [[0, 46.4, -11.6], [0, 46.5, -15.6], [0, 45.8, -20], [0, 44.2, -23.4], [0, 42.0, -25.4]], [(4.8, 4.0), (4.0, 3.8), (3.0, 3.1), (2.0, 2.2)], 'k_bec', chev=.6)
    m.segment(h, [0, 48.0, -12], [0, -0.02, -1], 7.4, 1.9, 1.3, 'k_bec2')
    m.bone('machoire', h, [0, 44.4, -10.6])
    chaine(m, 'machoire', [[0, 43.9, -11.0], [0, 43.7, -15.6], [0, 43.1, -20.6]], [(3.6, 1.6), (2.4, 1.3)], 'k_bec2', chev=.5)
    m.cube('machoire', [-1.2, 44.5, -18.6], [2.4, 0.3, 7.2], 'k_gueule')
    # bras : epaule, avant-bras emplume, main a serres
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        x = AX * fort
        m.mirror_group('br')
        m.bone(a, t, P(s, x, 35.6, -1))
        m.segment(a, P(s, x, 37.2, -1), [0, -1, 0], 9.4, 4.0, 4.4, 'k_corps')
        for k in range(3):
            plume(m, a, P(s, x + 2.2, 37.2, -2.8 + k * 1.9), [s * 0.12, -1, 0.1], 7.6, 2.6, 'k_pl2', droit=True)
        m.bone(f, a, P(s, x, 28.4, -1))
        m.segment(f, P(s, x, 29, -1), [0, -1, 0], 8.6, 3.0, 3.3, 'k_corps2')
        for k in range(4):                                               # manche de plumes qui fume
            plume(m, f, P(s, x + 0.9 + (k % 2) * 0.3, 28.6 - k * 2.0, 0.6), [s * 0.05, -0.75, 1], 9.6 - k * .6, 3.0, 'k_plb', droit=True, roll=s * 6)
        m.bone(mn, f, P(s, x, 20.6, -1))
        m.cube(mn, [s * x - 1.5, 17.8, -2.7], [3.0, 3.2, 3.4], 'k_patte')
        for k in range(3):
            m.horn(mn, P(s, x + 0.9, 18.6, -2.3 + k * 1.25), [-s * 0.12, -1, -0.05], 3.8, 1.1, 'k_serre', bend=(-s * 0.35, 0, 0), parts=3)
        m.horn(mn, P(s, x - 1.0, 19.4, -2.4), [-s * .5, -1, -0.5], 2.8, 1.0, 'k_serre', parts=2)
        m.mirror_group(None)
    m.bone('arme', 'main_r', [-AX * fort, 18.0, -1])
    m.bone('arme_g', 'main_l', [AX * fort, 18.0, -1])
    # queue courte
    m.bone('queue', b, [0, 22, 5])
    for k in range(5):
        q = k - 2
        plume(m, 'queue', [q * 1.4, 23, 4.6], [q * 0.14, -0.62, 1], 15 - abs(q) * 1.4, 4.0, 'k_plb', roll=-q * 7)
    return m, fort


def cape(m, larg, haut, L, rangs=3, mats=('k_pl2', 'k_pl', 'k_plb'), n=6, ecart=0.05):
    """Manteau de plumes du dos : trois rangs qui se recouvrent, puis des volutes de fumee."""
    b = 'cape'
    m.bone(b, 'torse', [0, haut, 3.4])
    for r in range(rangs):
        nn = n - (r % 2)
        for k in range(nn):
            q = (k - (nn - 1) / 2) / (n / 2)
            plume(m, b, [q * larg / 2, haut - (rangs - 1 - r) * L * 0.0 - r * L * 0.24, 4.6 + 0.4 * (rangs - r) - q * q * 2.6 + (k % 2) * .25],
                  [q * larg * ecart, -1, 0.17], L * (0.42 if r < rangs - 1 else 0.62), larg / n * 1.75, mats[min(r, len(mats) - 1)], roll=-q * 26)
    m.bone('cape_fumee', b, [0, haut - L * 0.8, 7])
    for k in range(4):
        q = (k - 1.5) / 1.5
        volute(m, 'cape_fumee', [q * larg * 0.42, haut - L * 0.70, 6.6 - q * q * 1.6], [q * 0.32, -1, 0.22], L * 0.5, 7.5, n=2, base=k * 25)


def ceinture(m, fort, boucle='k_or'):
    b = 'bassin'
    m.cube(b, [-5.0 * fort, 23.6, -2.4], [10 * fort, 2.0, 8.0], 'k_cuir')
    m.cube(b, [-1.5, 23.2, -3.0], [3.0, 2.8, 0.9], boucle)


def pagne(m, fort, mat, L=12, cotes=True):
    b = 'bassin'
    m.bone('pagne', b, [0, 24, -2.6])
    m.segment('pagne', [0, 24, -2.9], [0, -1, -0.06], L, 4.6 * fort, 0.5, mat)
    if cotes:
        for s in (1, -1):
            m.mirror_group('pg')
            m.segment('pagne', P(s, 3.7 * fort, 24, -2.5), [s * 0.14, -1, 0.02], L * .78, 3.6, 0.45, mat, roll=-s * 14)
            m.segment(b, P(s, 5.1 * fort, 24, 1.6), [s * 0.2, -1, 0.06], L * .8, 0.45, 6.0, mat)
            m.mirror_group(None)


def bourse(m, b, x, y, z, e=1.0):
    m.cube(b, [x - 1.6 * e, y - 3.4 * e, z - 1.4 * e], [3.2 * e, 3.2 * e, 2.8 * e], 'k_sac')
    m.cube(b, [x - 1.0 * e, y - 0.4 * e, z - 0.9 * e], [2.0 * e, 1.0 * e, 1.8 * e], 'k_corde')


def anneau(m, b, x, y, z, e=1.0):
    m.cube(b, [x - 1.1 * e, y - 1.1 * e, z - .3], [2.2 * e, 2.2 * e, 0.6], 'k_or', pivot=[x, y, z], rotation=[0, 0, 45])


def lame_courbe(m, b, p, d, bend, L, larg, n, mat='k_lame', ep=0.6, roll=0):
    """Lame faite de troncons qui s'incurvent et s'affinent ; tranche claire a l'interieur."""
    p, d = list(p), list(d)
    for i in range(n):
        w = larg * (1 - 0.75 * (i / n) ** 1.4)
        _, f = m.segment(b, p, d, L / n + .35, ep, w, mat, roll=roll)
        k = (L / n) / (L / n + .35)
        p = [p[j] + (f[j] - p[j]) * k for j in range(3)]
        d = [d[j] + bend[j] for j in range(3)]
    return p


# ------------------------------------------------------------------------------------------------ rangs
def rodeur():
    """Rodeur : capuche de cuir, long foulard rouge, deux serres d'acier, sac de butin qui deborde."""
    m, f = base('rodeur')
    cape(m, 13, 37, 25)
    ceinture(m, f)
    pagne(m, f, 'k_nuit', 10)
    # baudrier et poignards de jet
    m.segment('torse', [5.4, 37.4, -6.9], [-1, -1.15, 0.10], 15.5, 2.0, 0.7, 'k_cuir')
    for k in range(4):
        x, y = 3.4 - k * 2.1, 35.6 - k * 2.4
        m.segment('torse', [x, y, -7.5 + k * .2], [-.3, -1, 0], 3.6, 0.8, 0.5, 'k_fer')
        m.cube('torse', [x - .5, y - .2, -7.9 + k * .2], [1, 1.1, .8], 'k_or2')
    bourse(m, 'bassin', 4.4, 24, -3.0)
    bourse(m, 'bassin', -4.2, 24.2, -3.0, 0.8)
    # capuche a pointe et lunettes de vol
    h = 'tete'
    m.segment(h, [0, 50.2, -10.2], [0, 0.12, 1], 5.6, 7.6, 1.4, 'k_capuche')
    m.segment(h, [0, 50.4, -5.0], [0, -0.06, 1], 6.6, 9.0, 2.0, 'k_capuche')
    m.segment(h, [0, 47.0, -0.6], [0, -0.22, 1], 4.2, 7.6, 7.4, 'k_capuche')
    m.segment(h, [0, 47.2, 2.4], [0, -0.55, 1], 4.4, 5.0, 4.8, 'k_capuche')
    m.segment(h, [0, 45.4, 5.4], [0, -1.1, 1], 4.0, 2.8, 2.8, 'k_capuche')
    for s in (1, -1):
        m.mirror_group('cap')
        m.segment(h, P(s, 4.3, 46.8, -7.2), [s * -0.02, -0.02, 1], 8.0, 1.0, 7.0, 'k_capuche')
        m.segment(h, P(s, 4.0, 43.4, -5.4), [s * -0.02, -0.3, 1], 6.0, 1.0, 4.0, 'k_capuche')
        m.segment(h, P(s, 3.9, 49.4, -10.4), [s * 0.04, -0.42, 1], 4.4, 0.9, 1.4, 'k_capuche')
        m.cube(h, [3.75 if s > 0 else -4.85, 45.6, -11.4], [1.1, 3.4, 3.4], 'k_or2')
        m.cube(h, [4.65 if s > 0 else -5.05, 46.2, -10.8], [0.4, 2.2, 2.2], 'k_oeil')
        m.mirror_group(None)
    m.cube(h, [-4.95, 46.6, -8.0], [9.9, 1.2, 7.6], 'k_cuir')
    for k in range(3):
        plume(m, h, [3.6, 50.2, -4 + k * 1.5], [0.35, 0.8 - k * .2, 0.9], 10 - k, 3.0, ('k_plb', 'k_pl2', 'k_pl')[k], droit=True)
    # foulard
    m.cube('cou', [-4.8, 38.4, -8.4], [9.6, 3.2, 9.6], 'k_capuche')
    m.cube('cou', [-4.2, 36.6, -8.8], [8.4, 2.4, 3.0], 'k_capuche')
    m.bone('foulard1', 'cou', [2.6, 40, 1])
    m.bone('foulard2', 'foulard1', [4.4, 38.4, 11.4])
    for (x, dy, r) in ((1.6, -0.12, 12), (4.0, -0.30, -14)):
        m.segment('foulard1', [x, 40, 0.6], [0.16, dy, 1], 11.4, 3.2, 0.4, 'k_rouge2', roll=r)
        m.segment('foulard2', [x + 1.8, 40 + dy * 11, 11.4], [0.24, dy * .2, 1], 12.5, 3.4, 0.4, 'k_rouge', roll=r + 14)
    # sac de butin
    b = 'butin'
    m.bone(b, 'torse', [0, 34, 5])
    m.cube(b, [-6.6, 23.2, 6.0], [10.6, 7.4, 7.4], 'k_sac')
    m.cube(b, [-5.8, 22.2, 6.8], [9.0, 10.4, 5.8], 'k_sac')
    m.cube(b, [-7.4, 24.2, 7.0], [12.2, 5.0, 5.4], 'k_sac')
    m.segment(b, [-0.8, 33.4, 9.2], [0.1, 1, -0.1], 2.2, 5.4, 4.6, 'k_corde')
    m.segment(b, [0.6, 34.6, 9.0], [0.35, 1, -0.1], 5.4, 0.9, 0.9, 'k_or')
    m.cube(b, [1.0, 38.8, 6.9], [3.4, 2.8, 3.4], 'k_or')
    m.segment(b, [-2.6, 34.4, 9.4], [-0.5, 1, 0.2], 9.5, 1.8, 0.7, 'k_lame')
    m.segment(b, [-4.2, 34.8, 10.0], [-0.9, 0.55, 0], 1.0, 1.0, 1.0, 'k_or')
    m.segment(b, [-2.2, 34.6, 7.4], [0.0, 1, -0.2], 4.6, 1.8, 1.8, 'k_os')
    # deux grandes serres d'acier (karambits)
    for s, a in ((-1, 'arme'), (1, 'arme_g')):
        x = s * AX * f
        m.segment(a, [x, 18.8, 1.4], [0, 0, -1], 6.0, 1.3, 1.5, 'k_cuir')
        m.cube(a, [x - .9, 17.7, -5.4], [1.8, 2.2, 1.0], 'k_or2')
        m.cube(a, [x - .5, 17.6, 1.2], [1.0, 2.4, 2.4], 'k_fer2')
        lame_courbe(m, a, [x, 18.8, -5.2], [0, 0.35, -1], (0, -0.42, 0.10), 15, 3.2, 6)
    return m


def harponneur():
    """Harponneur : le cavalier.  Heaume de fer a bec, epaulieres en cranes de corbeau, cotte cloutee, long harpon barbele et sa corde."""
    m, f = base('harponneur')
    cape(m, 15, 37, 24)
    ceinture(m, f, 'k_fer')
    pagne(m, f, 'k_rouge', 13)
    t = 'torse'
    for r in range(3):                                                   # plastron a lames
        w = (11.6, 10.6, 9.4)[r] * f
        m.segment(t, [0, 37.0 - r * 3.8, -6.8 + r * 0.9], [0, -1, 0.14], 4.4, w, 1.2, 'k_fer2' if r % 2 else 'k_fer')
    m.cube(t, [-1.8, 32.6, -8.2], [3.6, 3.6, 1.0], 'k_or', pivot=[0, 34.4, -7.6], rotation=[0, 0, 45])
    m.cube(t, [-1.0, 33.4, -8.7], [2.0, 2.0, 1.0], 'k_braise', pivot=[0, 34.4, -8.2], rotation=[0, 0, 45])
    m.cube(t, [-6.4 * f, 26.4, -3.4], [12.8 * f, 1.4, 8.6], 'k_cuir')
    for s in (1, -1):
        # epauliere : crane de corbeau, bec vers l'exterieur
        a = 'bras_' + cote(s)
        x = AX * f
        m.mirror_group('ep')
        m.segment(a, P(s, x - 2.6, 38.4, -1), [s, -0.18, 0], 7.4, 7.4, 4.8, 'k_os2')
        chaine(m, a, [P(s, x + 4.2, 37.2, -1), P(s, x + 8.4, 36.0, -1), P(s, x + 11.4, 33.0, -1)], [(4.0, 3.0), (2.4, 2.2)], 'k_os')
        for z in (-4.9, 2.5):
            m.cube(a, [s * (x + 2.4) - 1.0, 36.6, z], [2.0, 2.0, 0.5], 'k_vide')
        for k in range(4):
            plume(m, a, P(s, x + 1.6, 36.2, -4.2 + k * 2.1), [s * 0.42, -1, (k - 1.5) * .06], 9.5, 2.8, 'k_plb' if k % 2 else 'k_pl', droit=True)
        for k in range(3):
            m.segment(a, P(s, x - 1.4 + k * 2, 40.4 - k * .4, -1), [s * (0.2 + k * .2), 1, .1], 4.4 - k * .6, 1.0, 1.0, 'k_fer')
        m.mirror_group('br2')
        m.segment('avbras_' + cote(s), P(s, x, 28.0, -1), [0, -1, 0], 6.4, 4.2, 4.5, 'k_fer2')
        for k in range(2):
            m.cube('avbras_' + cote(s), [s * x - 2.4, 26.2 - k * 4.0, -3.5], [4.8, 1.0, 5.0], 'k_or2')
        m.segment('tibia_' + cote(s), P(s, 3 * f + .6, 13.6, -3.4), [0, -1, 0.72], 7.0, 3.0, 1.2, 'k_fer')
        m.mirror_group(None)
    # heaume
    h = 'tete'
    m.segment(h, [0, 50.6, -2.6], [0, -0.16, -1], 9.6, 7.4, 1.1, 'k_fer')
    m.segment(h, [0, 49.3, -11.8], [0, -0.12, -1], 6.4, 4.6, 1.0, 'k_fer')
    m.segment(h, [0, 48.5, -17.8], [0, -0.55, -1], 5.6, 2.8, 0.9, 'k_or2')
    m.segment(h, [0, 47.0, -2.2], [0, -0.3, 1], 1.6, 7.4, 7.0, 'k_fer2')
    for s in (1, -1):
        m.mirror_group('hm')
        m.segment(h, P(s, 4.0, 49.4, -12.2), [s * 0.03, 0.06, 1], 11, 1.0, 1.6, 'k_fer')
        m.segment(h, P(s, 4.0, 45.2, -7.6), [s * 0.03, 0.02, 1], 6.2, 1.0, 5.4, 'k_fer2')
        m.segment(h, P(s, 3.9, 44.4, -11.8), [s * 0.02, 0.05, 1], 5.0, 0.9, 1.6, 'k_fer')
        lame_courbe(m, h, P(s, 4.0, 50.0, -5.0), [s * .8, 0.5, 0.5], (-s * .12, .12, .12), 9, 2.4, 4, ep=.7)
        m.mirror_group(None)
    for k in range(6):                                                   # cimier rouge et noir en brosse
        a = math.radians(82 - k * 16)
        plume(m, h, [0, 51.4 - k * .35, -8.8 + k * 1.5], [0, math.sin(a), math.cos(a)], 9.5 + 2.5 * math.sin(k / 5 * 3.1), 3.0, 'k_plb2' if k % 2 else 'k_plb', droit=True)
    # rouleau de corde a la hanche
    for k in range(8):
        an = math.radians(k * 45)
        m.segment('bassin', [-6.4 * f, 19.6 + math.cos(an) * 3.4, 1.4 + math.sin(an) * 3.4], [0, -math.sin(an), math.cos(an)], 3.0, 1.6, 1.4, 'k_corde')
    bourse(m, 'bassin', 4.6, 24, -3.0)
    # harpon
    a = 'arme'
    x = -AX * f
    m.segment(a, [x, -4, -1], [0, 1, 0], 52, 1.3, 1.3, 'k_bois')
    m.cube(a, [x - 1.0, 14.8, -2.0], [2.0, 6.4, 2.0], 'k_cuir')
    m.horn(a, [x, -3.4, -1], [0, -1, 0], 4.0, 1.6, 'k_fer', parts=2)
    m.cube(a, [x - 1.3, 45.6, -2.3], [2.6, 3.4, 2.6], 'k_or2')
    m.segment(a, [x, 48.6, -1], [0, 1, 0], 8.0, 1.2, 3.4, 'k_lame')
    m.segment(a, [x, 56.2, -1], [0, 1, 0], 4.4, 1.0, 2.4, 'k_lame')
    m.segment(a, [x, 60.2, -1], [0, 1, 0], 3.4, 0.8, 1.2, 'k_lame')
    for s in (1, -1):
        for y, L in ((56.4, 6.4), (52.0, 5.0)):
            lame_courbe(m, a, [x, y, -1 + s * .9], [0, -0.75, s], (0, -0.4, 0), L, 1.9, 3, ep=.8)
    for k, z in enumerate((-1.8, 0.4)):
        m.segment(a, [x + .4, 45.8 - k, z], [0.25, -1, -.2 + k * .5], 9.5, 2.0, 0.4, 'k_rouge2')
    for k in range(4):
        m.cube(a, [x - 1.0, 38.0 + k * 1.7, -2.0], [2.0, 1.0, 2.0], 'k_corde')
    return m


def enfumeuse():
    """Enfumeuse : chamane au masque d'os, robe de plumes, encensoir pendu a un baton-perchoir ; la fumee lui obeit."""
    m, f = base('enfumeuse')
    cape(m, 14, 37.5, 29, n=7)
    ceinture(m, f, 'k_os2')
    pagne(m, f, 'k_nuit', 17)
    b, t, h = 'bassin', 'torse', 'tete'
    for s in (1, -1):                                                    # jupe de longues plumes
        m.mirror_group('jp')
        for k in range(4):
            plume(m, b, P(s, 5.2, 24, -1.6 + k * 2.2), [s * 0.30, -1, (k - 1) * .12], 19, 4.2, 'k_plb' if k % 2 else 'k_plb2', droit=True)
        for k in range(3):                                               # ruff d'epaules
            for zz, L, l, mt in ((1.0, 14.5, 5.2, 'k_plb2'), (-0.4, 10.5, 4.6, 'k_pl'), (-1.6, 7.0, 4.0, 'k_pl2')):
                plume(m, t, P(s, 3.4 + k * 1.2, 38.8 - k * .9, zz), [0, 1, .34 + zz * .1], L, l, mt, roll=-s * (42 + k * 30))
        m.mirror_group(None)
    # colliers : osselets, breloques brillantes
    for k in range(7):
        q = k - 3
        x, y, z = q * 1.7, 34.6 + abs(q) * 1.1, -8.0 + abs(q) * .8
        if k % 2:
            anneau(m, t, x, y - 1, z, .9)
        else:
            m.horn(t, [x, y, z], [q * .05, -1, 0], 5.2 - abs(q) * .6, 1.3, 'k_os', parts=3)
    m.cube(t, [-5.2, 36.6, -7.4], [10.4, 0.8, 1.0], 'k_corde')
    # masque : crane de rapace pose sur la tete, trois yeux de braise
    m.segment(h, [0, 49.8, -4.0], [0, -0.14, -1], 9.4, 8.0, 3.6, 'k_os2')
    m.segment(h, [0, 47.8, -12.8], [0, -0.1, -1], 4.2, 5.2, 3.4, 'k_os2')
    chaine(m, h, [[0, 47.8, -16.6], [0, 47.0, -21.4], [0, 44.4, -25.4], [0, 40.6, -27.2]], [(4.4, 3.4), (3.4, 2.9), (2.2, 2.2)], 'k_os')
    m.cube(h, [-1.1, 49.6, -13.8], [2.2, 2.2, 1.2], 'k_braise', pivot=[0, 50.7, -13.2], rotation=[-8, 0, 45])
    for s in (1, -1):
        m.mirror_group('mq')
        m.cube(h, [3.7 if s > 0 else -4.3, 45.5, -12.0], [0.6, 4.1, 3.8], 'k_vide')
        m.cube(h, [4.1 if s > 0 else -4.5, 47.2, -11.2], [0.4, 1.7, 2.0], 'k_oeil')
        m.segment(h, P(s, 4.0, 45.6, -8.6), [s * .04, -.1, 1], 5.0, 0.9, 3.0, 'k_os2')
        m.horn(h, P(s, 3.2, 51.0, -6.0), [s * .75, 0.75, .3], 13, 2.0, 'k_os', bend=(-s * .22, .12, .05), parts=5)
        m.segment(h, P(s, 7.0, 54.0, -4.8), [0, -1, 0], 3.6, .35, .35, 'k_corde')
        anneau(m, h, s * 7.0, 49.6, -4.8, .9)
        for k in range(4):
            plume(m, h, P(s, 2.2 + k * .5, 51 - k * 1.2, -3.4), [s * (.15 + k * .16), 0.85 - k * .33, 1], 12 - k, 3.2, 'k_plb2' if k % 2 else 'k_plb', droit=True)
        m.mirror_group(None)
    # baton-perchoir et encensoir
    a = 'arme'
    x = -AX * f
    m.segment(a, [x, -5, -1], [0, 1, 0], 58, 1.5, 1.5, 'k_bois')
    m.cube(a, [x - 1.1, 15, -2.1], [2.2, 5.6, 2.2], 'k_rouge2')
    p = [x, 52.6, -1]
    for d, L in (([0, .55, -1], 5), ([0, -0.15, -1], 5), ([0, -1, -.5], 3)):
        _, p = m.segment(a, p, d, L, 1.3, 1.3, 'k_bois')
        p = list(p)
    m.segment(a, [x, 52, -1], [0, .7, 1], 7, 1.1, 1.1, 'k_bois')
    m.segment(a, [x, 46, -1], [.5, .7, .3], 5, .9, .9, 'k_bois')
    m.bone('encensoir', a, p)
    e = 'encensoir'
    q = [p[0], p[1] - 8.5, p[2]]
    for i in (-1, 1):
        m.segment(e, p, [i * .25, -1, 0], 7.4, .4, .4, 'k_or2')
        m.segment(e, p, [0, -1, i * .25], 7.4, .4, .4, 'k_or2')
    m.cube(e, [q[0] - 2.6, q[1] - 3.6, q[2] - 2.6], [5.2, 1.6, 5.2], 'k_or2')
    m.cube(e, [q[0] - 2.1, q[1] - 2.0, q[2] - 2.1], [4.2, 2.2, 4.2], 'k_braise')
    for i in (-1, 1):
        for jj in (-1, 1):
            m.cube(e, [q[0] + i * 2.1 - .5, q[1] - 2.2, q[2] + jj * 2.1 - .5], [1, 2.6, 1], 'k_or2')
    m.cube(e, [q[0] - 2.8, q[1] + .2, q[2] - 2.8], [5.6, 1.0, 5.6], 'k_or2')
    m.cube(e, [q[0] - 1.6, q[1] + 1.2, q[2] - 1.6], [3.2, 1.2, 3.2], 'k_or2')
    m.horn(e, [q[0], q[1] - 3.4, q[2]], [0, -1, 0], 3, 1.6, 'k_or2', parts=2)
    volute(m, e, [q[0], q[1] - 1, q[2]], [-.10, 1, .28], 21, 9, n=3)
    volute(m, e, [q[0], q[1] - 1, q[2]], [.25, .8, .7], 14, 7, n=2, base=40)
    # boule de fumee dans la main gauche
    g = 'arme_g'
    x = AX * f
    m.cube(g, [x - 1.1, 13.0, -2.1], [2.2, 2.2, 2.2], 'k_braise', pivot=[x, 14.1, -1], rotation=[45, 0, 45])
    for k in range(5):
        an = math.radians(k * 72)
        volute(m, g, [x, 14, -1], [math.cos(an) * .8, -.55, math.sin(an) * .8], 9.5, 5.5, n=2, base=k * 30)
    for k in range(4):
        bourse(m, b, (4.4, -4.4, 2.2, -2.2)[k], 23.8, -3.2, .75)
    return m


def roi():
    """Le Roi Charognard : chef des pillards.  Couronne faite d'epees volees, manteau royal dechire, col de plumes geant,
    un oeil perdu remplace par un rubis, et une grande faux-sabre."""
    m, f = base('roi')
    b, t, h = 'bassin', 'torse', 'tete'
    # manteau royal vole, par-dessus la cape de plumes
    cape(m, 19, 37, 31, n=7, ecart=.03)
    for k in range(5):
        q = (k - 2) / 2
        m.segment('cape', [q * 7.6, 38, 7.4 - q * q * 1.6], [q * 0.22, -1, 0.26], 27 - (k % 2) * 3, 5.2, 0.5, 'k_royal', roll=-q * 22)
    ceinture(m, f)
    pagne(m, f, 'k_royal', 15)
    m.cube(b, [-5.4 * f, 25.4, -2.7], [10.8 * f, 1.0, 8.6], 'k_or')
    # cuirasse d'or cabossee, colliers empiles
    for r in range(3):
        w = (12.6, 11.4, 10.0)[r] * f
        m.segment(t, [0, 37.4 - r * 3.7, -6.9 + r * .8], [0, -1, .13], 4.4, w, 1.3, 'k_or' if r % 2 == 0 else 'k_fer2')
    m.cube(t, [-1.7, 31.6, -8.4], [3.4, 3.4, 1.4], 'k_or', pivot=[0, 33.3, -7.8], rotation=[0, 0, 45])
    m.cube(t, [-1.1, 32.2, -9.0], [2.2, 2.2, 1.4], 'k_rubis', pivot=[0, 33.3, -8.4], rotation=[0, 0, 45])
    for k in range(9):
        q = k - 4
        x, y, z = q * 1.7, 34.8 + abs(q) * .85, -9.0 + abs(q) * .75
        if k % 3 == 1:
            m.cube(t, [x - .8, y - 1.6, z - .5], [1.6, 1.8, 1.2], ('k_saphir', 'k_emeraude', 'k_rubis')[k // 3])
        else:
            anneau(m, t, x, y - .6, z, .85)
    # col : grand eventail de plumes claires et de fumee
    m.bone('col', t, [0, 38, 2])
    for k in range(11):
        an = math.radians(-100 + k * 20)
        p = [math.sin(an) * 5.4, 37.6 + math.cos(an) * 2.8, 2.2]
        r = -math.degrees(an)
        plume(m, 'col', p, [0, 1, .42], 21 - abs(k - 5) * .5, 6.4, 'k_plb2', roll=r)
        plume(m, 'col', [p[0], p[1], p[2] - .8], [0, 1, .26], 14.5, 5.4, 'k_pl', roll=r)
        plume(m, 'col', [p[0], p[1], p[2] - 1.6], [0, 1, .10], 9.5, 4.6, 'k_pl2', roll=r)
    for s in (1, -1):
        a = 'bras_' + cote(s)
        x = AX * f
        m.mirror_group('ep')
        for k in range(3):
            m.segment(a, P(s, x - 2.8 + k * 1.4, 39.6 - k * 2.0, -1), [s, -0.30 - k * .16, 0], 7.4 - k * .6, 8.6 - k * .7, 1.4, 'k_or' if k != 1 else 'k_or2')
        m.horn(a, P(s, x + 2.4, 39.4, -1), [s * .7, 1, 0], 7.5, 2.0, 'k_os', bend=(-s * .22, 0, 0), parts=4)
        for k in range(4):
            plume(m, a, P(s, x + 2.6, 35.6, -4.4 + k * 2.2), [s * .3, -1, (k - 1.5) * .07], 10.5, 3.0, 'k_plb' if k % 2 else 'k_plb2', droit=True)
        m.mirror_group('br2')
        m.segment('avbras_' + cote(s), P(s, x, 28.0, -1), [0, -1, 0], 6.6, 4.3, 4.6, 'k_or2')
        for k in range(3):
            m.cube('avbras_' + cote(s), [s * x - 2.5, 27.0 - k * 2.6, -3.6], [5.0, 0.9, 5.2], 'k_or')
        m.segment('tibia_' + cote(s), P(s, 3 * f + .6, 13.6, -3.5), [0, -1, 0.72], 7.4, 3.2, 1.3, 'k_or')
        m.mirror_group(None)
    # couronne d'epees volees
    m.bone('couronne', h, [0, 51, -6])
    c = 'couronne'
    m.cube(c, [-4.6, 49.8, -11.2], [9.2, 2.2, 10.4], 'k_or')
    m.cube(c, [-1.2, 49.6, -12.2], [2.4, 2.4, 1.4], 'k_rubis', pivot=[0, 50.8, -11.5], rotation=[0, 0, 45])
    lames = [(0, -10.6, 12.5), (3.6, -9.4, 9.5), (-3.6, -9.4, 9.5), (4.4, -5.4, 11), (-4.4, -5.4, 11), (3.4, -1.4, 8.5), (-3.4, -1.4, 8.5), (0, -.8, 10)]
    for i, (x, z, L) in enumerate(lames):
        d = [x * .055, 1, (z + 6) * .05]
        n = math.sqrt(sum(v * v for v in d))
        d = [v / n for v in d]
        m.segment(c, [x, 51.4, z], d, 2.4, 1.0, 1.0, 'k_cuir')
        g = [x + d[0] * 2.6, 51.4 + d[1] * 2.6, z + d[2] * 2.6]
        m.cube(c, [g[0] - 1.7, g[1] - .4, g[2] - .6], [3.4, .9, 1.2], 'k_or2' if i % 2 else 'k_or')
        m.segment(c, g, d, L - 3, 2.0, .6, 'k_lame')
        m.segment(c, [g[j] + d[j] * (L - 3.2) for j in range(3)], d, 1.8, 1.0, .5, 'k_lame')
    # oeil droit creve : cache d'or et rubis ; balafre sur le bec
    m.cube(h, [-4.6, 45.2, -11.8], [0.9, 3.8, 4.2], 'k_or2')
    m.cube(h, [-5.1, 46.0, -10.8], [0.8, 2.2, 2.2], 'k_rubis')
    m.segment(h, [0, 47.3, -16.4], [0, -.12, -1], 1.2, 4.5, 3.6, 'k_or')
    m.segment(h, [0, 46.7, -19.4], [0, -.3, -1], 1.0, 3.6, 3.2, 'k_or')
    # trophees de ceinture
    for x in (-5.6, 5.6):
        m.segment(b, [x, 24, -2.6], [0, -1, 0], 3, .4, .4, 'k_corde')
        m.cube(b, [x - 1.6, 18.4, -4.2], [3.2, 3.0, 3.2], 'k_os2')
        m.cube(b, [x - 1.1, 17.4, -4.0], [2.2, 1.2, 2.4], 'k_os2')
        for i in (-.9, .4):
            m.cube(b, [x + i - .1, 19.4, -4.4], [.8, .9, .3], 'k_vide')
    bourse(m, b, 3.0, 23.6, -3.6, 1.0)
    # faux-sabre
    a = 'arme'
    x = -AX * f
    m.segment(a, [x, -4, -1], [0, 1, 0], 50, 1.6, 1.6, 'k_bois')
    m.cube(a, [x - 1.2, 12.6, -2.2], [2.4, 10.0, 2.4], 'k_cuir')
    m.horn(a, [x, -3, -1], [0, -1, 0], 5, 2.0, 'k_or2', parts=2)
    for y in (24, 34, 43):
        m.cube(a, [x - 1.3, y, -2.3], [2.6, 1.4, 2.6], 'k_or')
    # douille en tete de corbeau, lame qui sort du bec
    m.bone('faux', a, [x, 46, -1], [0, 42, 0])                           # tournee vers l'exterieur, le visage reste degage
    a = 'faux'
    m.cube(a, [x - 2.0, 44.4, -3.8], [4.0, 5.0, 6.4], 'k_bec2')
    for i in (-1, 1):
        m.cube(a, [x + i * 2.0 - .3, 46.4, -2.6], [.6, 1.4, 1.6], 'k_braise')
        for k in range(3):
            plume(m, a, [x + i * 1.2, 48.6 - k * 1.4, 2.0], [i * .3, .5 - k * .35, 1], 9 - k, 2.6, 'k_plb2' if k % 2 else 'k_plb', droit=True)
    lame_courbe(m, a, [x, 47.4, -3.4], [0, .42, -1], (0, -.24, .07), 32, 6.2, 9, ep=.8)
    lame_courbe(m, a, [x, 45.8, -3.8], [0, .16, -1], (0, -.24, .07), 24, 2.0, 8, mat='k_lame_or', ep=1.1)
    return m


RANGS = {'rodeur': rodeur, 'harponneur': harponneur, 'enfumeuse': enfumeuse, 'roi': roi}
