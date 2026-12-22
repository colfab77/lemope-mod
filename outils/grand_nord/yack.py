"""Yack (ancien abominotouffe version 3, renomme le 21 decembre : l'abominotouffe d'origine revient a cote).
Version 3 (description du proprietaire, 20 decembre) :
grosse bete entre la vache laineuse et le bison, assez cubique, plus grande que le joueur et massive,
cornes torsadees enroulees comme un belier.  (Images de reference : grand boeuf blanc tres poilu, tete
basse au visage sombre, bosse sur le garrot, longues franges, pattes sombres a sabots, queue touffue.)
Tondue : meme bete, laine coupee ras (on voit le corps) ; petit : veau tout rond, bourgeons de cornes."""
import math
import nord  # noqa: F401
import matieres_nord as MN
from geo import Model
from dragon import box, P, scale_bones
from formes import chanfrein, lame, fuseau, ovoide
from base import cote, pattes_avant, pattes_arriere

#  laine, ombre, clair, bout, oreille, yeux, nez, sabots, motif, laine pendante
MN.ROBES['abomino3'] = ((232, 226, 210), (74, 62, 56), (246, 242, 232), (40, 32, 30), (150, 110, 100), (24, 20, 18),
                        (46, 38, 36), (52, 44, 40), (200, 190, 170), (236, 230, 214))
MN.ROBES['abomino3_tondu'] = ((232, 226, 210), (74, 62, 56), (246, 242, 232), (40, 32, 30), (150, 110, 100), (24, 20, 18),
                              (46, 38, 36), (52, 44, 40), (200, 190, 170), (206, 196, 176))


def teinte(robe):
    return lambda: MN.variante(robe)


def corne_belier(m, b, s, x, y, z, tours=1.15, R=5.2, ep=2.8):
    """Corne de belier : spirale qui part du haut du crane, recule, descend et revient vers l'avant,
    en s'ecartant de la tete ; stries de torsade (matiere g_corne)."""
    pts = []
    n = 14
    for k in range(n + 1):
        t = k / n
        a = math.radians(-60 + t * 360 * tours)          # angle autour de l'axe X (cote de la tete)
        r = R * (1 - 0.55 * t)
        pts.append([s * (x + t * 8.0 + (1 - math.cos(a)) * 1.6), y + math.cos(a) * r - R * 0.5, z + math.sin(a) * r * 0.85 + R * 0.6])
    for k in range(n):
        p, q = pts[k], pts[k + 1]
        d = [q[i] - p[i] for i in range(3)]
        L = math.sqrt(sum(v * v for v in d))
        w = ep * (1 - 0.6 * k / n)
        m.segment(b, p, d, L + 0.5, w, w, 'g_corne')


def bete(m, laine=True):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 16, 0])
    c = 'corps'
    if laine:
        m.cube(c, [-11.5, 10, -16], [23, 21, 30], 'g_laine')                       # gros bloc de laine
        m.cube(c, [-10, 30, -15.5], [20, 7, 16], 'g_laine')                       # bosse du garrot
        m.cube(c, [-8, 29.6, -1], [16, 3, 12], 'f_fur_light')
        # longues franges qui pendent tout autour
        for s in (1, -1):
            for k in range(7):
                z = -15 + k * 4.2
                lame(m, c, P(s, 11.9, 12.5, z + 2), 4.8, 11.0 + (k % 2) * 1.6, 0.8, 'g_laine', rot=(180, 90, s * 6))
            # poil de yack : trois couches de longues meches sur les flancs
            for r, y in enumerate((31.0, 25.0, 19.0)):
                for k in range(6):
                    z = -14 + k * 5.0 + (r % 2) * 2.0
                    lame(m, c, P(s, 12.0 + r * 0.4, y, z), 5.4, 9.0, 0.7, 'g_laine' if (k + r) % 2 else 'f_fur', rot=(180, 90, s * 10))
        for k in range(5):
            x = -9 + k * 4.5
            lame(m, c, [x, 12.5, 14.2], 4.6, 10.0 + (k % 2), 0.8, 'g_laine', rot=(180, 0, 0))
            lame(m, c, [x, 16.0, -16.4], 4.8, 14.0 + (k % 2) * 1.5, 0.8, 'g_laine', rot=(180, 0, 0))   # plastron
        for k in range(4):                                                     # meches sur le dos
            lame(m, c, [-6 + k * 4, 35.6, -12 + k * 2], 4.0, 3.0, 0.8, 'f_fur_light', rot=(-60, 0, (k - 1.5) * 10))
    else:
        # tondue « coupe de caniche » : corps en laine courte, criniere gardee sur le garrot, le cou et la tete
        m.cube(c, [-10, 11, -15], [20, 18, 28], 'g_laine')
        m.cube(c, [-10.6, 22, -16.4], [21.2, 14, 13], 'f_fur')                  # criniere du garrot
        m.cube(c, [-9, 34, -15.4], [18, 3, 11], 'f_fur_light')
        for s in (1, -1):
            for k in range(3):
                lame(m, c, P(s, 10.8, 22.5, -14 + k * 4.2), 4.4, 7.0, 0.8, 'f_fur', rot=(180, 0, s * -6))
        for k in range(5):
            lame(m, c, [-8 + k * 4, 22.0, -16.8], 4.4, 9.0, 0.8, 'f_fur', rot=(180, 0, 0))
    # cou et tete basse de bison
    m.bone('cou', c, [0, 24, -15])
    m.cube('cou', [-8, 13, -22], [16, 15, 9], 'g_laine')
    m.bone('tete', 'cou', [0, 19, -21])
    h = 'tete'
    m.cube(h, [-6, 10, -29], [12, 11, 9], 'f_fur_dark')
    m.cube(h, [-4.6, 8.4, -32.6], [9.2, 7, 4.2], 'f_fur_dark')                # mufle
    m.cube(h, [-2.6, 11.6, -33.0], [5.2, 2.0, 0.6], 'f_nose')
    for s in (1, -1):
        box(m, h, s, 1.0, 12.4, -33.2, 1.0, 1.0, 0.3, 'f_tip')                 # naseaux
        box(m, h, s, 4.4, 16.0, -28.0, 1.8, 1.2, 0.5, 'f_eye')
        box(m, h, s, 4.2, 16.0, -28.1, 2.2, 0.4, 0.6, 'f_fur_light')           # reflet de l'oeil
        o = 'oreille_' + cote(s)
        px, py, pz = P(s, 6.4, 17.0, -24.0)
        m.bone(o, h, [px, py, pz], [0, 0, s * -60])
        m.cube(o, [px - 1.4, py - 0.4, pz - 0.6], [2.8, 4.4, 1.2], 'f_fur_dark')
        corne_belier(m, h, s, 7.0, 21.0, -24.0, R=7.4, ep=3.6)
    # toupet de laine sur le front et barbe
    m.cube(h, [-6.5, 19, -29.6], [13, 4, 10], 'g_laine')
    for k in range(4):
        lame(m, h, [-4.5 + k * 3, 19.6, -29.8], 3.2, 4.6, 0.6, 'g_laine', rot=(180, 0, (k - 1.5) * 6))
    m.bone('machoire', h, [0, 10, -24])
    m.cube('machoire', [-4, 7.6, -31.8], [8, 1.6, 7], 'f_fur_dark')
    for k in range(3):
        lame(m, 'machoire', [-3 + k * 3, 8.2, -27 + k * 0.4], 3.4, 7.0 - k, 0.6, 'g_laine', rot=(172, 0, (k - 1) * 8))
    # pattes epaisses et sombres, sabots
    pattes_avant(m, 7.0, 14.0, -10.0, 3.8, mat='f_fur_dark', sabot='f_claw')
    pattes_arriere(m, 7.0, 14.0, 9.0, 3.8, mat='f_fur_dark', sabot='f_claw')
    if True:
        for nom in ('epaule', 'cuisse'):
            for s in (1, -1):
                b = nom + '_' + cote(s)
                z = -10.0 if nom == 'epaule' else 9.0
                lame(m, b, P(s, 7.0, 10.0, z - 3.6), 6.0, 5.0, 0.6, 'g_laine', rot=(180, 0, 0))
                lame(m, b, P(s, 9.8, 10.0, z), 6.0, 5.0, 0.6, 'g_laine', rot=(180, s * 90, 0))
    # queue longue a touffe
    m.bone('queue1', c, [0, 29, 14])
    fuseau(m, 'queue1', [0, 29, 14], [0, 22, 19], 2.4, 1.8, 'f_fur_dark', n=2)
    m.bone('queue2', 'queue1', [0, 22, 19])
    fuseau(m, 'queue2', [0, 22, 19], [0, 13, 21], 3.0, 4.4, 'f_fur', n=2, gonfle=1.0)


def build(variante='laine'):
    m = Model('yack' + ('' if variante == 'laine' else '_' + variante))
    bete(m, laine=variante != 'tondu')
    if variante == 'petit':
        h = m.by_name['tete']
        h.cubes = [cc for cc in h.cubes if cc.mat != 'g_corne']
        for s in (1, -1):
            m.horn('tete', P(s, 5.0, 21.0, -24.0), [s, 0.6, 0.3], 2.4, 2.4, 'g_corne', parts=1)
        scale_bones(m, ['tete', 'machoire', 'oreille_l', 'oreille_r'], m.by_name['tete'].pivot, 1.35)
        scale_bones(m, [b.name for b in m.bones], [0, 0, 0], 0.42)
        m.by_name['root'].pivot = [0, 0, 0]
    if variante != 'petit':   # plus gros (retour du 21 decembre)
        scale_bones(m, [b.name for b in m.bones], [0, 0, 0], 1.25)
        m.by_name['root'].pivot = [0, 0, 0]
    chanfrein(m, seuil=1.6, frac=0.16, maxi=1.4, sauf=('f_eye', 'f_nose', 'g_laine', 'g_corne', 'f_fur_light'))
    return m
