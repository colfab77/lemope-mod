"""Les Aubains, futurs habitants de la cite : trois directions de design (cornu, masque, fele), cinq naissances.
Unites : 50 de haut environ, sol a y = 0, avant vers -Z, cote +1 = '_l'.  Rien n'est exporte dans le mod."""
import math
import matieres_aubains as MA
from geo import Model
from formes_epique import P, cote, plume, chaine
from pillard import lame_courbe, bourse, volute

ECHELLE = {'cornu': 0.62, 'masque': 0.62, 'fele': 0.70}
# variantes.py ajoute ses propres pousses et outils ici
POUSSES, OUTILS = {}, {}
METIER = {'foret': 'hache', 'neige': 'hallebarde', 'desert': 'balance', 'spores': 'louche', 'cendre': 'marteau'}


def losange(m, b, x, y, z, e, mat):
    m.cube(b, [x - e / 2, y - e / 2, z - .5], [e, e, 1.0], mat, pivot=[x, y, z], rotation=[0, 0, 45])


def jupe(m, b, y, rx, rz, L, angles, larg, mat, ev=.16, ep=.5, z0=1.5, dent=0):
    """Pans de tissu autour du corps ; 0 = derriere, 180 = devant."""
    for i, a in enumerate(angles):
        r = math.radians(a)
        s, c = math.sin(r), math.cos(r)
        m.segment(b, [s * rx, y, z0 + c * rz], [s * ev, -1, c * ev], L - (i % 2) * dent, larg, ep, mat if isinstance(mat, str) else mat[i % len(mat)])


def champignon(m, b, p, d, L, e):
    _, f = m.segment(b, p, d, L, e * .34, e * .34, 'a_trait')
    f = list(f)
    m.segment(b, f, d, e * .26, e, e, 'a_chapeau')
    m.segment(b, [f[i] + d[i] * e * .22 for i in range(3)], d, e * .24, e * .66, e * .66, 'a_chapeau')
    m.segment(b, [f[i] - d[i] * .3 for i in range(3)], d, .4, e * .8, e * .8, 'a_lueur')


def pousse(m, b, p, d, nom, e=1.0, k=5):
    """Le trait du biome qui sort du corps : rameau, cristaux, ecailles, champignons ou plumes qui fument."""
    n = math.sqrt(sum(x * x for x in d)); d = [x / n for x in d]
    for i in range(k):
        a = i * 2.4
        q = [d[0] + math.cos(a) * .55, d[1] + math.sin(a * 1.3) * .3, d[2] + math.sin(a) * .55]
        o = [p[0] + math.cos(a) * 1.3 * e, p[1], p[2] + math.sin(a) * 1.5 * e]
        L = (6.5 + (i * 7 % 4)) * e
        if nom == 'foret':
            _, f = m.segment(b, o, q, L, 1.1 * e, 1.1 * e, 'a_trait')
            for j in range(3):
                plume(m, b, [o[t] + (f[t] - o[t]) * (.4 + .3 * j) for t in range(3)], [q[0] + math.cos(a + j * 2) * .9, q[1], q[2] + math.sin(a + j * 2) * .9], 4.6 * e, 2.8 * e, 'a_feuille', roll=j * 40)
        elif nom == 'neige':
            m.horn(b, o, q, L * 1.25, 2.7 * e, 'a_trait' if i % 2 else 'a_trait2', parts=3)
        elif nom == 'desert':
            m.horn(b, o, q, L * .8, 2.6 * e, 'k_os', parts=3, bend=(0, -.12, .1))
        elif nom == 'spores':
            nq = math.sqrt(sum(x * x for x in q))
            champignon(m, b, o, [x / nq for x in q], L * .55, (3.2 + i % 3 * 1.1) * e)
        elif nom in POUSSES:
            POUSSES[nom](m, b, o, q, L, e, i)
        elif nom == 'cendre':
            plume(m, b, o, q, L * 1.6, 3.6 * e, 'a_flamme', roll=i * 50)


def cornes(m, h, nom, y, z, x=2.6, e=1.0):
    """Une paire de cornes par biome."""
    for s in (1, -1):
        m.mirror_group('cn')
        o = P(s, x, y, z)
        if nom == 'foret':                                               # bois courts, tailles comme des branches cassees
            a = o
            for j, (d, L, w) in enumerate((([.75, .7, .35], 5, 1.9), ([.35, 1, .2], 5.5, 1.6), ([-.15, 1, -.25], 5, 1.2))):
                _, f = m.segment(h, a, P(s, *d), L * e, w * e, w * e, 'a_trait')
                f = list(f)
                m.segment(h, f, P(s, .9 - j * .5, .35, -.7), (4.2 - j * .7) * e, 1.0 * e, 1.0 * e, 'a_trait2')
                for q in range(2):
                    plume(m, h, f, P(s, .8 - q, .2 - q * .5, .6 - q * .3), 3.6 * e, 2.2 * e, 'a_feuille', roll=q * 50)
                a = f
        elif nom == 'neige':                                             # eventail de lames de glace
            for j, (d, L) in enumerate((([.35, 1, .25], 13), ([.75, .85, .5], 10.5), ([1, .4, .7], 7.5))):
                m.horn(h, P(s, x + j * .5, y - j * 1.3, z + j), P(s, *d), L * e, (2.5 - j * .3) * e, 'a_trait' if j % 2 else 'a_trait2', parts=4)
        elif nom == 'desert':                                            # cornes en crochet vers l'avant, baguees d'or
            p, d = o, [s * .9, .35, .75]
            for j in range(8):
                w = 2.9 * (1 - j * .1) * e
                _, f = m.segment(h, p, d, 2.7 * e, w, w, 'k_or' if j in (1, 4) else 'k_os')
                p = [p[t] + (f[t] - p[t]) * .86 for t in range(3)]
                d = [d[0] + s * (-.02 if j < 3 else -.10), d[1] + (-.32 if j < 5 else .25), d[2] - .34]
        elif nom == 'spores':                                            # moignons coiffes de champignons
            _, f = m.segment(h, o, P(s, .6, 1, .2), 4.5 * e, 1.9 * e, 1.9 * e, 'a_trait')
            champignon(m, h, list(f), P(s, .3, .95, 0), 1.2 * e, 5.4 * e)
            champignon(m, h, P(s, x + .8, y - 1, z + 2.6), P(s, .7, .7, .3), 2.6 * e, 3.6 * e)
        elif nom == 'cendre':                                            # longues cornes d'obsidienne, bout de braise
            f = m.horn(h, o, P(s, .55, .65, .7), 15 * e, 2.6 * e, 'a_trait', bend=(-s * .07, .16, .02), parts=5)
            m.segment(h, f, P(s, .1, 1, .6), 2.2 * e, .8 * e, .8 * e, 'a_lueur')
        m.mirror_group(None)


# ------------------------------------------------------------------------------------------------ outils des metiers
def fer(m, a, x, y, z, s, e):
    """Fer de hache plein : colonnes de plus en plus hautes, tranchant clair, pointe basse plus longue."""
    for j, (h1, h2) in enumerate(((2.0, 2.2), (2.5, 3.2), (3.4, 4.8), (4.8, 7.2))):
        m.cube(a, [x - .5, y - h2 * e, z - s * (j + 1) * 1.9 * e], [1.0, (h1 + h2) * e, 1.95 * e], 'k_fer')
    m.cube(a, [x - .3, y - 9.4 * e, z - s * 9.2 * e], [.6, 15.8 * e, 1.7 * e], 'k_acier')


def outil(m, nom, x, e=1.0):
    a = 'arme'
    bas = -4
    haut = {'hache': 40, 'hallebarde': 56, 'balance': 48, 'louche': 44, 'marteau': 40}.get(nom, 46)
    m.segment(a, [x, bas, -1], [0, 1, 0], haut - bas, 1.5 * e, 1.5 * e, 'k_bois')
    m.cube(a, [x - 1.1 * e, 15, -1 - 1.1 * e], [2.2 * e, 5.4, 2.2 * e], 'k_cuir')
    m.cube(a, [x - 1.1 * e, bas - .6, -1 - 1.1 * e], [2.2 * e, 2.0, 2.2 * e], 'k_fer')
    if nom == 'hache':
        m.cube(a, [x - 1.4, 35, -2.6], [2.8, 5.4, 3.2], 'k_fer2')
        fer(m, a, x, 37.6, -2.4, 1, 1.0)
        m.horn(a, [x, 37.6, .4], [0, -.12, 1], 6, 2.2, 'k_fer', parts=3)
        for j in range(3):
            m.segment(a, [x + .7, 34.4, -1.6 + j * .7], [.1 + j * .1, -1, .2 * j - .2], 6 + j, 1.4, .3, 'a_feuille')
    elif nom == 'hallebarde':
        m.cube(a, [x - 1.3, 44, -2.3], [2.6, 7, 2.6], 'k_or2')
        m.segment(a, [x, 50, -1], [0, 1, 0], 9, .9, 3.0, 'k_lame'); m.segment(a, [x, 58.4, -1], [0, 1, 0], 4.5, .7, 1.6, 'k_lame')
        fer(m, a, x, 47, -2.0, 1, .85)
        lame_courbe(m, a, [x, 47.4, .2], [0, .25, 1], (0, -.4, 0), 8, 2.2, 4)
        for j in range(3):
            m.segment(a, [x + .5, 43.6, -1.8 + j * .8], [.2, -1, j * .25 - .2], 9 - j, 2.0, .35, 'a_tissu')
    elif nom == 'balance':
        m.cube(a, [x - 1.6, 46, -2.6], [3.2, 2.4, 3.2], 'k_or')
        m.segment(a, [x, 48, -1], [0, 1, 0], 4.5, 1.2, 1.2, 'k_or'); losange(m, a, x, 53.6, -1, 2.6, 'a_lueur')
        for s in (1, -1):
            _, f = m.segment(a, [x, 47.6, -1], [0, .16 * s, s], 9.5, 1.1, 1.1, 'k_or2')
            for i, j in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                m.segment(a, f, [i * .32, -1, j * .32], 8.6, .35, .35, 'k_or2')
            m.cube(a, [f[0] - 3, f[1] - 9.4, f[2] - 3], [6, 1.2, 6], 'k_or')
            if s > 0:
                m.cube(a, [f[0] - 1.6, f[1] - 8.2, f[2] - 1.6], [3.2, 2.6, 3.2], 'k_emeraude', pivot=[f[0], f[1] - 7, f[2]], rotation=[0, 45, 0])
            else:
                for i in range(4):
                    m.cube(a, [f[0] - 1.8 + i % 2 * 1.7, f[1] - 8.2 + i // 3, f[2] - 1.6 + i // 2 * 1.5], [1.6, 1.0, 1.6], 'k_or')
    elif nom == 'louche':
        m.segment(a, [x, 43, -1], [0, .6, -1], 4, 1.4, 1.4, 'k_bois')
        c = [x, 45, -7]
        m.cube(a, [c[0] - 3.2, c[1] - 2.4, c[2] - 3.2], [6.4, 1.2, 6.4], 'a_marmite')
        for i, j, w, l in ((-3.2, -3.2, 1, 6.4), (2.2, -3.2, 1, 6.4), (-2.2, -3.2, 4.4, 1), (-2.2, 2.2, 4.4, 1)):
            m.cube(a, [c[0] + i, c[1] - 1.2, c[2] + j], [w, 2.6, l], 'a_marmite')
        m.cube(a, [c[0] - 2.2, c[1] - .4, c[2] - 2.2], [4.4, 1.0, 4.4], 'a_lueur')
        volute(m, a, [c[0], c[1] + .6, c[2]], [.05, 1, .25], 13, 6)
    elif nom == 'marteau':
        m.cube(a, [x - 3.0, 37, -8], [6.0, 7.0, 13], 'k_fer2')
        m.cube(a, [x - 3.5, 36.5, -9.4], [7.0, 8.0, 3.0], 'k_fer'); m.cube(a, [x - 3.5, 36.5, 3.4], [7.0, 8.0, 3.0], 'k_fer')
        for s in (1, -1):
            m.cube(a, [x + s * 3.05 - .2, 39.2, -5], [.4, 2.6, 7.2], 'a_lueur')
        m.cube(a, [x - 1.6, 34, -2.6], [3.2, 3.2, 3.2], 'k_or2')
    elif nom in OUTILS:
        OUTILS[nom](m, a, x)


def accessoire(m, nom, t, y, z, e=1.0):
    """Ce que chaque metier porte dans le dos."""
    if nom == 'louche':                                                  # marmite
        for (w, hh, dy) in ((9, 8, 0), (11, 5, 1.4), (7, 1.4, 8)):
            m.cube(t, [-w / 2 * e, y - 9 * e + dy * e, z + (5.5 - w / 2) * e], [w * e, hh * e, w * e], 'a_marmite')
        m.cube(t, [-2.4 * e, y + .3 * e, z + 3.1 * e], [4.8 * e, .8 * e, 4.8 * e], 'a_lueur')
        for s in (1, -1):
            m.cube(t, [s * 5.9 * e - .7, y - 5 * e, z + 4 * e], [1.4, 2.6 * e, 3 * e], 'k_or2')
    elif nom == 'balance':                                               # ballots, tapis roules et coffret
        m.cube(t, [-5.5 * e, y - 11 * e, z + .6], [11 * e, 8 * e, 6.5 * e], 'k_cuir')
        m.cube(t, [-4.5 * e, y - 3 * e, z + 1.2], [9 * e, 5 * e, 5.4 * e], 'k_sac')
        m.segment(t, [-8.5 * e, y + 3.6 * e, z + 3.6 * e], [1, 0, 0], 17 * e, 3.6 * e, 3.6 * e, 'a_tissu2_net')
        m.segment(t, [-7.2 * e, y - 12.4 * e, z + 3.6 * e], [1, 0, 0], 14.4 * e, 3.2 * e, 3.2 * e, 'a_tissu_net')
        for x in (-3.4, 2.4):
            m.cube(t, [x * e, y - 12 * e, z + .1], [1.0 * e, 18 * e, 7.6 * e], 'k_or2')
        losange(m, t, 0, y - 7 * e, z + 7.6 * e, 2.6 * e, 'k_or')
    elif nom == 'hallebarde':                                            # bouclier pave de la cite
        for w, hh in ((9, 15), (12, 10)):
            m.cube(t, [-w / 2 * e, y - (12 + hh / 2 - 6) * e, z + 1], [w * e, hh * e, 1.4], 'k_fer')
        m.cube(t, [-.8 * e, y - 12.6 * e, z + 2.2], [1.6 * e, 13 * e, .7], 'k_or2'); m.cube(t, [-5 * e, y - 7 * e, z + 2.2], [10 * e, 1.6 * e, .7], 'k_or2')
        losange(m, t, 0, y - 6.2 * e, z + 3.1, 3.4 * e, 'a_lueur')
    elif nom == 'marteau':                                               # fourneau portatif qui fume
        m.cube(t, [-4 * e, y - 12 * e, z + .6], [8 * e, 11 * e, 6 * e], 'k_fer2')
        m.cube(t, [-2.6 * e, y - 10 * e, z + 6 * e], [5.2 * e, 4.6 * e, 1.2], 'a_lueur')
        for x in (-1.4, .3):
            m.cube(t, [x * e, y - 10.2 * e, z + 6.3 * e], [.9 * e, 5 * e, 1.4], 'k_fer')
        for x in (-2.4, 2.4):
            m.segment(t, [x * e, y - 2 * e, z + 3 * e], [x * .06, 1, .2], (11 + x) * e, 2.0 * e, 2.0 * e, 'k_fer')
            volute(m, t, [x * e * 1.2, y + (8 + x) * e, z + 5 * e], [.1, 1, .5], 11 * e, 5 * e)
    elif nom == 'hache':                                                 # fagot
        for i in range(7):
            m.segment(t, [(-3.6 + i % 4 * 2.3) * e, y - 14 * e, z + (1.6 + i // 4 * 2.3) * e], [(i % 3 - 1) * .08, 1, .05], (17 + i * 3 % 5) * e, 2.0 * e, 2.0 * e, 'a_trait' if i % 2 else 'a_trait2')
        for yy in (-10, -3):
            m.cube(t, [-5 * e, y + yy * e, z + .2], [10 * e, 1.2, 5.6 * e], 'k_corde')


# ------------------------------------------------------------------------------------------------ A. le cornu
def cornu(nom, equipe=True):
    """Fin et nerveux : visage pale en lame, yeux noirs a iris lumineux, criniere manga, sabots, long manteau a haut col."""
    MA.naissance(nom)
    m = Model('aubain_cornu_' + nom)
    m.bone('root', None, [0, 0, 0])
    b, t, h = 'bassin', 'torse', 'tete'
    m.bone(b, 'root', [0, 23, 1.5])
    m.segment(b, [0, 20, 1.5], [0, 1, 0], 6, 8.4, 5.6, 'a_tissu2_net')
    AX = 6.6
    for s in (1, -1):
        c, ti, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.mirror_group('jb')
        m.bone(c, b, P(s, 2.6, 22, 1.5))
        chaine(m, c, [P(s, 2.6, 23, 1.6), P(s, 3.1, 18, -.2), P(s, 3.4, 13, -2.4)], [(5.0, 6.2), (4.0, 4.8)], 'a_tissu2_net')
        m.bone(ti, c, P(s, 3.4, 13.4, -2.2))
        m.segment(ti, P(s, 3.4, 14.2, -3.0), [0, -1, .74], 9.4, 3.0, 3.2, 'a_poil')
        m.cube(ti, [s * 3.4 - 2.0, 11.4, -4.4], [4.0, 2.6, 1.6], 'k_or2')
        for k in range(3):
            plume(m, ti, P(s, 3.4 + (k - 1) * 1.0, 11 - k, .2 + k * 1.2), [s * (k - 1) * .2, -1, .7], 7, 2.6, 'a_cheveu2', droit=k == 1)
        m.bone(p, ti, P(s, 3.4, 6.8, 3.0))
        m.segment(p, P(s, 3.4, 7.8, 3.2), [0, -1, -.30], 6.6, 2.1, 2.3, 'a_poil')
        for k in (-1, 1):
            m.segment(p, P(s, 3.4 + k * .9, 1.1, 2.2), [k * .1, -.05, -1], 4.4, 1.6, 2.2, 'a_sabot')
        m.mirror_group(None)
    m.bone(t, b, [0, 25, 1.5])
    chaine(m, t, [[0, 24, 1.4], [0, 30, .8], [0, 38, 0]], [(7.6, 5.2), (10.2, 6.2)], 'a_tissu_net')
    m.cube(t, [-1.9, 25, -3.4], [3.8, 13, .8], 'a_tissu2_net')
    for k in range(4):
        m.cube(t, [-2.8, 27.4 + k * 2.8, -3.9], [5.6, .7, .8], 'k_or2')
    # ceinture large, noeud et breloques des autres peuples
    m.cube(t, [-4.8, 23.6, -2.6], [9.6, 3.0, 7.8], 'k_cuir'); m.cube(t, [-5.1, 24.6, -2.9], [10.2, 1.0, 8.4], 'a_bande')
    losange(m, t, 0, 25.0, -3.4, 3.0, 'k_or'); losange(m, t, 0, 25.0, -3.8, 1.6, 'a_lueur')
    bourse(m, b, 4.6, 23.6, -2.4, .9)
    m.bone('pagne', b, [0, 24, -2.4])
    m.segment('pagne', [0, 24, -2.8], [0, -1, -.07], 15, 4.6, .5, 'a_tissu2')
    m.bone('manteau', b, [0, 24, 2])
    jupe(m, 'manteau', 25, 4.6, 3.6, 19, [-128, -92, -55, -18, 18, 55, 92, 128], 5.2, 'a_tissu', ev=.24, dent=2.6)
    jupe(m, 'manteau', 25.4, 5.0, 4.0, 9, [-110, -70, -25, 25, 70, 110], 5.6, 'a_tissu', ev=.42, dent=1)
    # col haut et cape courte asymetrique
    for a, L, w in ((-125, 7, 4.6), (-75, 9, 5.4), (-25, 10, 5.6), (25, 10, 5.6), (75, 9, 5.4), (125, 7, 4.6)):
        r = math.radians(a)
        m.segment(t, [math.sin(r) * 4.2, 36.6, .6 + math.cos(r) * 3.6], [math.sin(r) * .42, 1, math.cos(r) * .42], L, w, .7, 'a_tissu_net')
        m.segment(t, [math.sin(r) * (4.2 + .36 * L), 36.6 + L * .88, .6 + math.cos(r) * (3.6 + .36 * L)], [math.sin(r) * .42, 1, math.cos(r) * .42], 1.3, w + .3, 1.0, 'a_bande')
    jupe(m, t, 38, 5.4, 3.4, 13, [-150, -115, -82, -45, -8], 6.0, 'a_tissu2', ev=.34, dent=2)
    m.bone('cou', t, [0, 38, 0])
    m.segment('cou', [0, 36.6, .2], [0, 1, -.16], 7, 3.6, 3.6, 'a_peau2')
    m.cube('cou', [-4.0, 37.6, -4.0], [8.0, 3.0, 7.6], 'a_tissu2_net'); m.cube('cou', [-3.4, 39.8, -3.6], [6.8, 2.2, 6.6], 'a_tissu2_net')
    m.segment('cou', [-2.4, 39.4, -3.9], [-.12, -1, -.12], 11, 2.8, .5, 'a_tissu2')
    # tete : crane etroit, visage en lame
    m.bone(h, 'cou', [0, 42.6, -.6])
    m.cube(h, [-3.6, 44.4, -4.6], [7.2, 7.0, 7.4], 'a_visage')
    m.segment(h, [0, 45.0, -1.6], [0, -.40, -1], 3.9, 4.2, 2.4, 'a_peau')
    m.segment(h, [0, 43.9, -4.4], [0, -1, -.25], 2.2, 2.2, 1.4, 'a_peau2')
    m.segment(h, [0, 43.0, -4.6], [0, -1, .15], 4.6, 1.5, .5, 'a_cheveu')
    m.segment(h, [0, 49.6, -4.4], [0, -1, -.30], 4.0, 1.3, 1.3, 'a_peau')
    m.cube(h, [-1.3, 43.0, -5.9], [2.6, .45, .5], 'a_ombre')
    for s in (1, -1):
        m.mirror_group('tt')
        x0 = 1.0 if s > 0 else -3.5
        m.cube(h, [x0, 46.6, -4.95], [2.5, 1.9, .5], 'a_ombre')
        m.cube(h, [1.5 if s > 0 else -2.7, 46.7, -5.15], [1.2, 1.7, .35], 'a_lueur')
        m.segment(h, P(s, .7, 48.2, -5.0), [s, .30, .06], 3.4, .8, .8, 'a_cheveu2')
        m.segment(h, P(s, 3.6, 45.2, -3.6), [s * .02, .6, 1], 4.0, .7, 2.2, 'a_trait')      # joue prise par le biome
        m.segment(h, P(s, 3.4, 47.6, -.6), [s, -.42, .42], 6.2, 1.0, 2.4, 'a_peau')        # oreille de faon
        m.segment(h, P(s, 8.2, 45.4, 1.5), [s, -.8, .5], 2.6, .8, 1.5, 'a_peau2')
        m.cube(h, [s * 8.4 - .4, 42.6, 1.4], [.8, 2.2, .8], 'k_or')
        m.mirror_group(None)
    # criniere : meches anguleuses rejetees en arriere
    m.cube(h, [-3.9, 49.6, -4.2], [7.8, 2.4, 7.6], 'a_calotte'); m.cube(h, [-3.9, 44.8, 1.0], [7.8, 6.0, 2.4], 'a_calotte')
    for r in range(3):
        for k in range(5):
            q = k - 2
            plume(m, h, [q * 1.5, 51.6 - r * 1.9, -3.4 + r * 2.9], [q * .24, .62 - r * .42, 1], 10 + r * 2.6 - abs(q), 3.6, 'a_cheveu' if (r + k) % 2 else 'a_cheveu2', roll=-q * 16)
    for (x, dx, L) in ((-2.6, -.25, 6.5), (-1.0, -.35, 5.2), (2.4, .3, 7.5), (3.3, .2, 9.5)):
        plume(m, h, [x, 51.8, -4.3], [dx, -1, -.22], L, 2.2, 'a_cheveu', roll=x * 5)
    cornes(m, h, nom, 50.8, -1.2)
    # bras : manches larges, avant-bras droit marque par le biome
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(a, t, P(s, AX, 36, -.5))
        m.segment(a, P(s, AX, 37.6, -.5), [0, -1, 0], 9.4, 4.0, 4.2, 'a_tissu_net')
        m.segment(a, P(s, AX - 2.6, 38.0, -.5), [s, -.35, 0], 6.4, 5.6, 1.2, 'k_cuir')
        m.segment(a, P(s, AX - 1.4, 36.8, -.5), [s, -.6, 0], 6.0, 5.0, 1.0, 'a_bande')
        m.bone(f, a, P(s, AX, 28.6, -.5))
        mt = 'a_trait' if s < 0 else 'a_peau'
        m.segment(f, P(s, AX, 29, -.5), [0, -1, 0], 8.8, 2.6, 2.8, mt)
        if s > 0:
            m.segment(f, P(s, AX, 28.8, -.5), [0, -1, 0], 6, 3.8, 4.0, 'k_cuir'); m.cube(f, [s * AX - 2.2, 25, -2.8], [4.4, .9, 4.6], 'k_or2')
        else:
            pousse(m, f, P(s, AX + .8, 26.4, .8), [s * .8, .5, .7], nom, .62, 4)
        for z in (-1, 1):
            m.segment(a, P(s, AX, 30.4, -.5 + z * 2), [s * .06, -1, z * .32], 7.5, 4.4, .45, 'a_tissu')
        m.bone(mn, f, P(s, AX, 20.4, -.5))
        m.cube(mn, [s * AX - 1.3, 17.8, -1.9], [2.6, 2.8, 2.8], mt)
        for k in range(3):
            m.segment(mn, P(s, AX + .5, 18.4, -1.6 + k * 1.05), [-s * .2, -1, 0], 2.9, .8, .8, mt)
    m.bone('arme', 'main_r', [-AX, 18, -1]); m.bone('arme_g', 'main_l', [AX, 18, -1])
    if equipe:
        outil(m, METIER[nom], -AX)
        if nom != 'neige':
            accessoire(m, METIER[nom], t, 36, 5.4, .8)
    return m


# ------------------------------------------------------------------------------------------------ B. le masque
def masque(nom, equipe=True):
    """Petit et voute : on ne voit jamais son visage.  Masque taille dans sa terre natale, haillons en couches, hotte-maison et lanternes."""
    MA.naissance(nom)
    m = Model('aubain_masque_' + nom)
    m.bone('root', None, [0, 0, 0])
    b, t, h = 'bassin', 'torse', 'tete'
    m.bone(b, 'root', [0, 16, 2])
    m.segment(b, [0, 12, 2.4], [0, 1, 0], 8, 10, 8, 'a_ombre')
    AX = 7.6
    for s in (1, -1):
        c, p = 'cuisse_' + cote(s), 'pied_' + cote(s)
        m.mirror_group('jb')
        m.bone(c, b, P(s, 3.2, 14, 2))
        m.segment(c, P(s, 3.2, 14.6, 2), [0, -1, 0], 12.6, 3.6, 3.8, 'a_main')
        for k in range(4):
            m.cube(c, [s * 3.2 - 2.1, 2.4 + k * 2.2, -.2], [4.2, 1.2, 4.4], 'k_sac')
        m.bone(p, c, P(s, 3.2, 2, 2))
        m.cube(p, [s * 3.2 - 2.0, 0, -2.6], [4.0, 2.2, 6.4], 'a_main')
        for k in (-1, 0, 1):
            m.horn(p, P(s, 3.2 + k * 1.3, .8, -2.2), [k * .25, 0, -1], 3.0, 1.2, 'k_serre', parts=2)
        m.mirror_group(None)
    m.bone(t, b, [0, 18, 2])
    chaine(m, t, [[0, 17, 3], [0, 24, 2.6], [0, 31, -1.6]], [(11, 9), (12.6, 9.6)], 'a_tissu_net')
    # haillons en trois couches
    m.bone('robe', b, [0, 18, 2])
    tour = [-150, -115, -80, -40, 0, 40, 80, 115, 150]
    jupe(m, 'robe', 19, 5.2, 4.6, 16.5, tour, 5.6, 'a_tissu', ev=.22, dent=2.6, z0=2.4)
    jupe(m, 'robe', 23, 5.6, 4.8, 13, [a + 17 for a in tour], 6.0, 'a_tissu2', ev=.27, dent=3, z0=2.2)
    m.segment('robe', [0, 20, -3.2], [0, -1, -.1], 16, 5.4, .5, 'a_papier')
    for k in range(3):
        losange(m, 'robe', 0, 15.6 - k * 4, -4.0 - k * .4, 1.8, 'k_or2')
    jupe(m, t, 31.5, 5.6, 4.6, 12.5, [-155, -118, -80, -40, 0, 40, 80, 118, 155], 6.6, 'a_tissu', ev=.36, dent=2, z0=-.8)
    m.cube(t, [-6.2, 19, -2.9], [12.4, 1.6, 11], 'k_corde')
    # tete en avant, dans la capuche
    m.bone('cou', t, [0, 31, -2])
    m.bone(h, 'cou', [0, 32, -4])
    m.cube(h, [-4.6, 29.4, -9.6], [9.2, 10, 9], 'a_ombre')
    for s in (1, -1):                                                    # capuche ouverte en pans
        m.mirror_group('cp')
        m.segment(h, P(s, 5.4, 34.4, -10.6), [s * -.03, .02, 1], 11, 1.2, 10.6, 'a_tissu_net')
        m.segment(h, P(s, 3.2, 40.4, -11.2), [s * -.04, .10, 1], 11.6, 6.4, 1.2, 'a_tissu_net', roll=-s * 24)
        m.segment(h, P(s, 5.9, 34.2, -11.2), [0, 0, 1], 1.4, 1.4, 11, 'a_bande')
        m.segment(h, P(s, 3.0, 40.9, -11.8), [0, .05, 1], 1.6, 6.8, 1.6, 'a_bande', roll=-s * 24)
        m.mirror_group(None)
    m.segment(h, [0, 36.6, -1.2], [0, .0, 1], 4.5, 10, 9.4, 'a_tissu_net'); m.segment(h, [0, 38.2, 2.4], [0, .25, 1], 4.6, 7, 6, 'a_tissu_net')
    m.segment(h, [0, 39.6, 6.2], [0, -.2, 1], 5, 4, 3.6, 'a_tissu_net'); m.segment(h, [0, 38.6, 10.4], [0, -1, .5], 5, 2.2, 2.2, 'a_tissu_net')
    losange(m, h, 0, 32.4, 13.2, 2.2, 'k_or')
    # masque, different pour chaque naissance
    zf = -11.0
    trou = lambda x, y, w, hh, zz=zf - .6: [(m.cube(h, [s * x - w / 2, y, zz], [w, hh, .8], 'a_ombre'), m.cube(h, [s * x - w / 4, y + hh * .2, zz - .25], [w / 2, hh * .6, .5], 'a_lueur')) for s in (1, -1)]
    if nom == 'foret':                                                   # planche de tronc fendue, barbe de mousse
        m.cube(h, [-4.2, 28.6, zf], [8.4, 11.4, 1.6], 'a_trait'); m.cube(h, [-3.0, 26.6, zf + .1], [6.0, 2.4, 1.4], 'a_trait')
        m.segment(h, [0, 38.6, zf], [0, -1, -.12], 7.0, 1.7, 1.6, 'a_trait2'); trou(2.2, 34, 2.4, 1.8)
        for s in (1, -1):
            m.segment(h, P(s, .7, 36.2, zf - .4), [s, .45, 0], 4.4, 1.2, 1.4, 'a_trait2')
        for k in range(3):
            m.cube(h, [-2.6 + k * 1.9, 29.9 + k % 2 * .5, zf - .3], [1.2, .9, .6], 'a_ombre')
        for k in range(5):
            plume(m, h, [(k - 2) * 1.5, 28.6, zf - .1], [(k - 2) * .1, -1, -.1], 7 - abs(k - 2), 2.4, 'a_feuille')
    elif nom == 'neige':                                                 # heaume de glace a visiere en etrave
        for s in (1, -1):
            m.segment(h, P(s, 4.4, 33.8, zf + 1.6), [-s * 1.2, 0, -1], 5.4, 1.4, 10.4, 'a_trait2')
            m.segment(h, P(s, 4.3, 34.6, zf + .8), [-s * 1.2, .16, -1], 4.6, 1.5, 1.2, 'a_lueur')
            m.segment(h, P(s, 4.6, 38.2, zf + 1.2), [-s * 1.2, 0, -1], 5.6, 1.7, 2.4, 'a_trait')
        m.horn(h, [0, 29.6, zf - 1.2], [0, -1, .15], 7, 2.4, 'a_trait', parts=3)
        m.segment(h, [0, 28.8, zf - 2.0], [0, 1, .02], 10.6, 1.2, 1.4, 'a_trait')
    elif nom == 'desert':                                                # crane de lezard dore
        m.segment(h, [0, 36.4, zf + 2.4], [0, -.10, -1], 7, 8.4, 5.2, 'k_os2'); m.segment(h, [0, 34.6, zf - 3.6], [0, -.22, -1], 7, 5.6, 3.6, 'k_os2')
        m.segment(h, [0, 31.2, zf + 1], [0, -.12, -1], 9.6, 4.8, 1.6, 'k_os')
        for s in (1, -1):
            m.cube(h, [s * 4.2 - .3, 35.2, zf - 2.2], [.7, 2.6, 3.2], 'a_ombre'); m.cube(h, [s * 4.5 - .3, 35.8, zf - 1.5], [.7, 1.4, 1.6], 'a_lueur')
            for k in range(5):
                m.segment(h, P(s, 2.5 - k * .05, 32.9 - k * .1, zf - 2.8 - k * 1.6), [0, -1, 0], 1.7, .8, .8, 'k_os')
            m.segment(h, P(s, 3.8, 39, zf + 1.4), [s * .1, -.05, -1], 5.6, 1.4, 1.2, 'k_or')
    elif nom == 'spores':                                                # masque lisse sous un grand chapeau de champignon
        m.cube(h, [-3.6, 28.6, zf], [7.2, 10, 1.6], 'a_trait'); m.cube(h, [-2.4, 27.2, zf + .1], [4.8, 1.6, 1.4], 'a_trait')
        trou(1.9, 33, 1.8, 3.2); m.cube(h, [-.5, 29.6, zf - .3], [1.0, 1.4, .5], 'a_ombre')
        for s in (1, -1):
            m.cube(h, [s * 1.9 - .4, 30.0, zf - .3], [.8, 2.8, .5], 'a_trait2')
        for w, y, hh in ((21, 39.6, 1.8), (17, 41.4, 2.6), (11, 44, 2.4), (5, 46.4, 2)):
            m.cube(h, [-w / 2, y, -4.6 - w / 2], [w, hh, w], 'a_chapeau', pivot=[0, 40, -4.6], rotation=[7, 0, 5])
        m.cube(h, [-9.5, 39.0, -14.1], [19, .7, 19], 'a_trait', pivot=[0, 40, -4.6], rotation=[7, 0, 5])
        for k in (0, 1, 2, 3, 5, 6, 7):
            r = k * math.pi / 4
            m.segment(h, [math.sin(r) * 9.4, 39.8 - math.cos(r) * -1.1, -4.6 + math.cos(r) * 9.4], [0, -1, 0], 3 + k % 3, .5, .5, 'a_trait')
            m.cube(h, [math.sin(r) * 9.4 - .7, 35.6 - k % 3 + math.cos(r) * 1.1, -5.3 + math.cos(r) * 9.4], [1.4, 1.4, 1.4], 'a_lueur')
    elif nom == 'cendre':                                                # long bec de medecin, plumes de cendre
        m.cube(h, [-4.0, 30.6, zf], [8, 8.6, 1.8], 'k_cuir2'); trou(2.1, 34.4, 2.8, 2.6)
        for s in (1, -1):
            losange(m, h, s * 2.1, 35.7, zf - .2, 3.2, 'k_or2')
        chaine(m, h, [[0, 33.2, zf + .8], [0, 32.6, zf - 5], [0, 30.6, zf - 9.6], [0, 27.4, zf - 12.6]], [(4.4, 4.6), (3.2, 3.6), (2.0, 2.4)], 'k_bec')
        for s in (1, -1):
            for k in range(4):
                plume(m, h, P(s, 5.4, 40 - k * 2.6, -8.6), [s * .55, .5 - k * .28, .9], 11 - k, 3.4, 'a_flamme', droit=True)
    if nom in ('foret', 'neige', 'cendre'):
        cornes(m, h, nom, 41, -6.0, 4.0, .9)
    # bras longs, mains griffues
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.mirror_group('br')
        m.bone(a, t, P(s, AX, 28.4, -1))
        m.segment(a, P(s, AX, 30, -1), [0, -1, 0], 9, 4.4, 4.8, 'a_tissu_net')
        m.bone(f, a, P(s, AX, 21.4, -1))
        m.segment(f, P(s, AX, 22.4, -1), [0, -1, 0], 9.4, 2.4, 2.6, 'a_main')
        for k in range(3):
            m.cube(f, [s * AX - 1.6, 14.6 + k * 2.2, -2.7], [3.2, 1.2, 3.4], 'k_sac')
        for z in (-1, 1):
            m.segment(a, P(s, AX, 23.6, -1 + z * 2.2), [s * .08, -1, z * .3], 7, 5.4, .45, 'a_tissu')
        m.bone(mn, f, P(s, AX, 13.4, -1))
        m.cube(mn, [s * AX - 1.5, 10.8, -2.5], [3.0, 3.0, 3.2], 'a_main')
        for k in range(3):
            m.horn(mn, P(s, AX + .8, 11.4, -2.1 + k * 1.1), [-s * .12, -1, 0], 4.4, 1.0, 'k_serre', bend=(-s * .3, 0, 0), parts=3)
        m.mirror_group(None)
    m.bone('arme', 'main_r', [-AX, 11, -1]); m.bone('arme_g', 'main_l', [AX, 11, -1])
    # hotte-maison : cadre, toit, ballots, lanternes au bout d'une perche
    g = 'hotte'
    m.bone(g, t, [0, 26, 5], [-6, 0, 0])
    for x in (-6, 6):
        m.segment(g, [x, 15, 6], [0, 1, .06], 29, 1.3, 1.3, 'k_bois'); m.segment(g, [x, 15.6, 6], [0, 0, 1], 9, 1.2, 1.2, 'k_bois')
    for y in (15, 25, 34):
        m.cube(g, [-7, y, 5.6 + (y - 15) * .06], [14, 1.2, 1.2], 'k_bois')
    m.cube(g, [-5.6, 16, 7.4], [11.2, 9.0, 7.6], 'k_cuir'); m.cube(g, [-6.0, 21, 7.0], [12, 1.2, 8.4], 'k_or2'); m.cube(g, [-1.2, 19.4, 14.6], [2.4, 2.8, 1.2], 'k_or')
    m.cube(g, [-4.6, 25, 8], [9.4, 6.4, 6.4], 'k_sac'); m.segment(g, [-8.2, 33.4, 10.6], [1, .04, 0], 16.4, 4.0, 4.0, 'a_tissu2_net')
    for x in (-8.4, 7.2):
        m.segment(g, [x, 33.4, 10.6], [1, .04, 0], 1.2, 4.4, 4.4, 'k_or2')
    for s in (1, -1):                                                    # petit toit d'ardoises
        for k in range(3):
            m.segment(g, P(s, .2 + k * 2.7, 46.4 - k * 1.9, 5.2 + k * .1), [0, 0, 1], 11.4, 3.8, .9, 'a_trait2' if nom in ('foret', 'desert') else 'k_fer2', roll=-s * 35)
    m.segment(g, [6, 42, 6.6], [.55, .5, -.6], 13, 1.0, 1.0, 'k_bois')
    q = [6 + .55 * 13 / .955, 42 + .5 * 13 / .955, 6.6 - .6 * 13 / .955]
    m.bone('lanterne', g, q)
    for x, y, zz, e in ((q[0], q[1] - 3, q[2], 1.0), (-7.4, 30, 7, .8)):
        m.segment('lanterne' if x > 0 else g, [x, y + 3, zz], [0, -1, 0], 3.2, .4, .4, 'k_or2')
        bb = 'lanterne' if x > 0 else g
        m.cube(bb, [x - 1.9 * e, y - 1 * e, zz - 1.9 * e], [3.8 * e, 1.1 * e, 3.8 * e], 'k_or2'); m.cube(bb, [x - 1.4 * e, y - 4.6 * e, zz - 1.4 * e], [2.8 * e, 3.6 * e, 2.8 * e], 'a_lueur')
        m.cube(bb, [x - 1.9 * e, y - 5.4 * e, zz - 1.9 * e], [3.8 * e, .9 * e, 3.8 * e], 'k_or2')
        for i in (-1, 1):
            for j in (-1, 1):
                m.cube(bb, [x + i * 1.5 * e - .3, y - 4.8 * e, zz + j * 1.5 * e - .3], [.6, 4 * e, .6], 'k_or2')
    pousse(m, g, [-4.5, 44, 9], [-.3, 1, .1], nom, .8, 4)
    if equipe:
        n0 = len(m.by_name['arme'].cubes)
        outil(m, METIER[nom], -AX, .9)
        for c in m.by_name['arme'].cubes[n0:]:                           # la main est plus basse que chez le cornu
            c.origin[1] -= 4
            if c.pivot:
                c.pivot[1] -= 4
    return m


# ------------------------------------------------------------------------------------------------ C. le fele
def fele(nom, equipe=True):
    """Colosse de pierre pale brise puis recolle a l'or : la terre de naissance a rempli les morceaux qui manquaient."""
    MA.naissance(nom)
    m = Model('aubain_fele_' + nom)
    m.bone('root', None, [0, 0, 0])
    b, t, h = 'bassin', 'torse', 'tete'
    m.bone(b, 'root', [0, 20, 1])
    m.cube(b, [-5.2, 17.6, -2.4], [10.4, 5.4, 7], 'a_pierre2')
    AX = 11.2
    for s in (1, -1):
        c, ti = 'cuisse_' + cote(s), 'tibia_' + cote(s)
        m.bone(c, b, P(s, 3.8, 18, 1))
        m.segment(c, P(s, 3.8, 19.6, 1.2), [s * .06, -1, -.08], 10, 5.6, 6.0, 'a_fele')
        m.bone(ti, c, P(s, 4.4, 10, .4))
        m.segment(ti, P(s, 4.4, 9.8, .6), [0, -1, .02], 8.6, 5.0, 5.4, 'a_fele' if s > 0 else 'a_trait')
        m.segment(ti, P(s, 4.4, 11.2, -3.0), [0, -1, .10], 6.4, 4.4, 1.6, 'k_fer2')
        m.cube(ti, [s * 4.4 - 3.0, 0, -4.4], [6.0, 2.8, 8.2], 'a_pierre2'); m.cube(ti, [s * 4.4 - 3.2, 5.0, -2.8], [6.4, 1.2, 6.6], 'k_cuir')
    # torse en blocs decales, coeur d'or
    m.bone(t, b, [0, 22, 1])
    m.segment(t, [0, 21.6, 1], [0, 1, 0], 7, 9.4, 6.8, 'a_pierre2')
    m.segment(t, [3.7, 27, .2], [.10, 1, -.05], 12.5, 8.6, 9.4, 'a_fele'); m.segment(t, [-4.2, 27.6, .4], [-.12, 1, -.05], 11.6, 8.0, 9.0, 'a_fele')
    m.segment(t, [.2, 27.4, .4], [0, 1, -.03], 11.6, 2.2, 8.2, 'a_lueur')
    m.segment(t, [4.4, 31.6, -4.4], [.05, 1, -.02], 6.4, 7.2, 1.6, 'a_fele'); m.segment(t, [-4.6, 32.4, -4.2], [-.05, 1, -.02], 5.6, 6.6, 1.4, 'a_fele')
    m.segment(t, [0, 35, 3.2], [0, 1, -.22], 6, 13.6, 5, 'a_pierre2')
    # agrafes d'or qui tiennent les morceaux
    for y in (29.4, 33.0, 36.6):
        m.cube(t, [-1.9, y, -5.9], [3.8, 1.0, 1.2], 'k_or')
        for x in (-2.2, 1.4):
            m.cube(t, [x, y - .5, -6.2], [.8, 2.0, 1.4], 'k_or')
    # tenue : tablier de cuir ou pagne, chaine, ceinture de cles
    m.cube(b, [-5.9, 20.6, -3.2], [11.8, 2.6, 8.8], 'k_cuir'); losange(m, b, 0, 21.8, -3.9, 3.8, 'k_or')
    m.bone('pagne', b, [0, 21, -3])
    m.segment('pagne', [0, 21, -3.6], [0, -1, -.05], 14, 6.8, .7, 'a_tissu')
    m.bone('manteau', b, [0, 21, 3])
    jupe(m, 'manteau', 21.6, 5.6, 4.2, 13, [-105, -65, -22, 22, 65, 105], 6.0, ['a_tissu', 'a_tissu2'], ev=.14, dent=2, z0=.8)
    for k in range(7):
        m.cube(t, [6.6 - k * 2.1, 38.0 - k * 2.3, -6.4 - (k in (2, 3, 4)) * .3], [2.2, 1.2, .8], 'k_fer', pivot=[7.6 - k * 2.1, 38.6 - k * 2.3, -6], rotation=[0, 0, 48 + (k % 2) * 40])
    for k in range(3):
        m.segment(b, [-5.2 + k * 1.3, 20.8, -3.8], [(k - 1) * .16, -1, 0], 4.2 + k % 2, .7, .5, 'k_or2'); m.cube(b, [-6.1 + k * 1.4, 15.6 - k % 2, -4.2], [1.5, 1.5, .6], 'k_or')
    # tete : heaume de pierre sans bouche, un tiers manquant repris par le biome
    m.bone('cou', t, [0, 39, -1.6])
    m.segment('cou', [0, 37.6, -1.2], [0, 1, -.35], 4.6, 5.4, 5.2, 'a_lueur' if nom == 'cendre' else 'a_pierre2')
    m.bone(h, 'cou', [0, 41, -3])
    m.cube(h, [-4.0, 41, -7.4], [8.0, 5.0, 7.6], 'a_fele'); m.cube(h, [-1.2, 45.6, -7.8], [5.4, 6.0, 8.0], 'a_fele')
    m.segment(h, [0, 41.6, -5.0], [0, -.75, -1], 4.6, 5.0, 2.8, 'a_pierre')
    m.cube(h, [-4.2, 45.8, -6.6], [3.6, 4.4, 6.6], 'a_trait')
    m.cube(h, [-4.4, 47.8, -8.8], [8.8, 1.8, 2.0], 'a_pierre'); m.segment(h, [0, 50.8, -7.9], [0, -1, -.14], 9.4, 1.6, 1.6, 'a_pierre')
    for s in (1, -1):
        m.cube(h, [.9 if s > 0 else -3.7, 45.8, -7.9], [2.8, 1.9, .5], 'a_ombre'); m.cube(h, [1.3 if s > 0 else -3.1, 46.1, -8.15], [1.8, 1.1, .5], 'a_lueur')
        m.segment(h, P(s, 4.3, 42.0, -6.8), [0, .1, 1], 7, 1.0, 3.2, 'a_pierre')
    m.horn(h, [3.0, 50.8, -3.6], [.55, 1, .35], 7.5, 2.8, 'a_pierre', parts=3)            # une corne de pierre, l'autre repoussee
    pousse(m, h, [-2.6, 49.6, -3.0], [-.45, 1, .2], nom, 1.0, 6)
    # bras : pierre a gauche, geant et natal a droite
    for s in (1, -1):
        gros = s < 0
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        w = 7.0 if gros else 5.2
        mt = 'a_trait' if gros else 'a_fele'
        m.bone(a, t, P(s, AX, 36, -.6))
        m.segment(a, P(s, AX, 38.4, -.6), [0, -1, 0], 12, w, w + .4, mt)
        m.bone(f, a, P(s, AX, 27, -.6))
        m.segment(f, P(s, AX, 28, -.6), [0, -1, 0], 12, w + .8, w + 1.0, mt)
        m.cube(f, [s * AX - w / 2 - .8, 25.4, -w / 2 - 1.4], [w + 1.6, 1.4, w + 1.6], 'k_or2'); m.cube(f, [s * AX - w / 2 - .8, 17.4, -w / 2 - 1.4], [w + 1.6, 1.4, w + 1.6], 'k_or2')
        m.bone(mn, f, P(s, AX, 16.4, -.6))
        m.cube(mn, [s * AX - w * .42, 12.6, -.6 - w * .5], [w * .84, 4.4, w], 'a_trait2' if gros else 'a_pierre2')
        for k in range(3):
            m.segment(mn, P(s, AX + w * .2, 13.4, -.6 + (k - 1) * w * .32), [-s * .3, -1, 0], w * .62, w * .28, w * .26, 'a_trait2' if gros else 'a_pierre2')
        if gros:                                                         # epaule envahie
            m.segment(a, P(s, AX - 4.6, 39.4, -.6), [s, -.10, 0], 9.6, 9.4, 5.0, 'a_trait2')
            pousse(m, a, P(s, AX + .6, 41, -.6), [s * .35, 1, .15], nom, 1.35, 7)
            pousse(m, f, P(s, AX + 3, 23, 1), [s, .35, .4], nom, .8, 4)
        else:                                                            # epauliere de pave et cape courte
            for k in range(3):
                m.segment(a, P(s, AX - 3.8 + k * 1.4, 40.4 - k * 2.3, -.6), [s, -.25 - k * .15, 0], 7.6, 8.6 - k * .6, 1.6, 'k_fer' if k % 2 else 'k_fer2')
            for z in (-1, 0, 1):
                m.segment(a, P(s, AX + 3.4 - abs(z), 36.6, -.6 + z * 3.6), [s * .22, -1, z * .12], 11 - abs(z) * 2, .5, 4.0, 'a_tissu')
    m.bone('arme', 'main_r', [-AX, 13, -1]); m.bone('arme_g', 'main_l', [AX, 13, -1])
    if equipe:
        n0 = len(m.by_name['arme'].cubes)
        outil(m, METIER[nom], -AX, 1.35)
        for c in m.by_name['arme'].cubes[n0:]:
            c.origin[1] -= 1
            if c.pivot:
                c.pivot[1] -= 1
        accessoire(m, METIER[nom], t, 38, 5.6, 1.1)
    return m


TYPES = {'cornu': cornu, 'masque': masque, 'fele': fele}


def pose(typ, enfant=False):
    p = {'bras_r': (14, 0, -14, 0, 0, 0), 'avbras_r': (56, 0, 6, 0, 0, 0), 'arme': (-70, 0, 8, 0, 0, 0), 'bras_l': (-6, 0, 12, 0, 0, 0), 'avbras_l': (24, 0, 0, 0, 0, 0)}
    if typ == 'cornu':
        p.update({'cuisse_l': (10, 0, 0, 0, 0, 0), 'cuisse_r': (-8, 0, 0, 0, 0, 0), 'tete': (-3, 8, 0, 0, 0, 0)})
    elif typ == 'masque':
        p.update({'bras_l': (26, 0, 12, 0, 0, 0), 'avbras_l': (46, 0, 0, 0, 0, 0)})
    else:
        p.update({'bras_r': (6, 0, -10, 0, 0, 0), 'avbras_r': (44, 0, 4, 0, 0, 0), 'arme': (-50, 0, 6, 0, 0, 0), 'bras_l': (-4, 0, 10, 0, 0, 0)})
    if enfant:
        p = {'bras_r': (-10, 0, -12, 0, 0, 0), 'avbras_r': (30, 0, 0, 0, 0, 0), 'bras_l': (20, 0, 118, 0, 0, 0), 'avbras_l': (20, 0, 0, 0, 0, 0), 'tete': (6, 0, 6, 0, 0, 0, 1.35, 1.35, 1.35)}
    return p
