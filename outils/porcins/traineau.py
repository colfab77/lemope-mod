"""Le traineau de guerre du clan porcin : os, cuir et chair, tire par deux sangliers de guerre.

Deux patins faits de cotes de mammouth qui se relevent devant en defenses, un plancher de planches et d'os,
des flancs en peaux tendues et cousues sur une carcasse de cotes, des quartiers de chair ficeles (les vivres
de la horde), une figure de proue en crane de mammouth, une plateforme de pilote a l'arriere, une banniere
de peau peinte et des cranes. Devant, deux sangliers de guerre sous un joug d'os, relies par des traits de chaine.

Trois configurations (meme texture) :
- '' : le traineau seul (un pilote) ;
- '_selle' : traineau de raid (pointes sur les flancs, brasero, deux places) ;
- '_selle_coffre' : traineau de butin (coffres, ballots, chair, cranes trophees ; cargaison).
Unites : pixels, sol a y = 0, l'avant vers -Z.
"""
import math
import outils_porcins  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame
import sanglier

SIEGE_Y = 20.0
SIEGE_Z = 30.0
E_SANGLIER = 0.85
X_SANGLIER = 15.0
Z_SANGLIER = -56.0
PREFIXES = ('sg_l_', 'sg_r_')


def cote(s):
    return 'l' if s > 0 else 'r'


def traineau(m, niveau=0):
    m.bone('root', None, [0, 0, 0])
    m.bone('chassis', 'root', [0, 8, 10])
    c = 'chassis'
    # ------------------------------------------------------------------ patins : cotes de mammouth relevees devant
    for s in (1, -1):
        m.mirror_group('patin')
        box(m, c, s, 14.0, 0.0, -10.0, 2.6, 2.2, 58.0, 'f_bone')
        p = m.horn(c, P(s, 15.3, 1.2, -10.0), [0, 0.5, -1], 14.0, 2.6, 'f_bone', bend=(0, 0.35, 0.15), parts=4)
        m.horn(c, p, [0, 1, 0.6], 4.0, 1.6, 'p_tusk', parts=2)
        for z in (-4.0, 12.0, 28.0, 42.0):
            box(m, c, s, 14.4, 2.2, z, 1.8, 5.0, 1.8, 'f_bone')                                  # montants
        m.mirror_group(None)
    # ------------------------------------------------------------------ plancher
    m.cube(c, [-16.0, 7.0, -8.0], [32.0, 1.6, 54.0], 's_wood')
    for z in range(-6, 46, 8):
        m.cube(c, [-16.6, 6.6, z], [33.2, 2.2, 1.4], 'f_bone')
    # ------------------------------------------------------------------ flancs : carcasse de cotes et peaux cousues
    for s in (1, -1):
        for i, z in enumerate((-6.0, 4.0, 14.0, 24.0, 34.0)):
            m.horn(c, P(s, 15.6, 8.4, z), [s * 0.25, 1, 0], 13.0 - abs(i - 2) * 1.0, 1.6, 'f_bone', bend=(s * -0.08, 0, 0), parts=3)
        box(m, c, s, 15.8, 8.6, -7.0, 1.0, 9.6, 46.0, 'p_hide', pivot=P(s, 16, 8.6, 0), rotation=[0, 0, s * -10])
        box(m, c, s, 15.4, 17.6, -7.0, 1.6, 1.4, 46.0, 'f_leather', pivot=P(s, 16, 8.6, 0), rotation=[0, 0, s * -10])
    # ------------------------------------------------------------------ proue : crane de mammouth, defenses en eperon
    m.cube(c, [-14.0, 8.6, -10.0], [28.0, 9.0, 2.0], 'p_hide')
    m.bone('proue', c, [0, 14, -12])
    m.cube('proue', [-7.0, 10.0, -20.0], [14.0, 12.0, 10.0], 'f_bone')
    m.cube('proue', [-5.0, 21.0, -18.0], [10.0, 4.0, 7.0], 'f_bone')
    m.cube('proue', [-4.0, 6.0, -22.0], [8.0, 7.0, 4.0], 'f_bone')
    for s in (1, -1):
        box(m, 'proue', s, 2.0, 15.0, -20.3, 3.0, 3.0, 0.6, 'f_tip')                             # orbites
        box(m, 'proue', s, 2.6, 15.6, -20.5, 1.4, 1.2, 0.4, 'p_ember')                           # braises dans les orbites
        m.horn('proue', P(s, 4.0, 9.0, -21.0), [s * 0.4, -0.5, -1], 22.0, 3.4, 'p_tusk', bend=(s * -0.1, 0.32, 0), parts=6)
    # ------------------------------------------------------------------ plateforme du pilote a l'arriere, banc de peaux
    m.cube(c, [-12.0, 8.6, 26.0], [24.0, 5.0, 12.0], 's_wood')
    m.cube(c, [-12.0, 13.6, 26.0], [24.0, 1.6, 12.0], 'c_fur_cape')
    m.cube(c, [-12.0, 13.6, 37.0], [24.0, 10.0, 2.0], 'p_hide')
    for s in (1, -1):
        m.horn(c, P(s, 12.0, 23.0, 38.0), [s * 0.2, 1, 0.3], 7.0, 2.0, 'p_tusk', bend=(0, 0, -0.2), parts=3)
    # ------------------------------------------------------------------ chair : quartiers ficeles au milieu (les vivres)
    m.cube(c, [-8.0, 8.6, 6.0], [7.0, 6.0, 10.0], 'p_flesh', pivot=[-4.5, 8.6, 11], rotation=[0, 18, 0])
    m.cube(c, [1.0, 8.6, 2.0], [7.0, 5.0, 9.0], 'p_flesh', pivot=[4.5, 8.6, 6], rotation=[0, -14, 0])
    m.cube(c, [-3.0, 13.6, 4.0], [6.0, 4.0, 8.0], 'p_flesh')
    m.segment(c, [-6.0, 13.0, 12.0], [1, 0.2, -0.4], 12.0, 0.5, 0.5, 'f_rope')
    # ------------------------------------------------------------------ banniere : hampe d'os, peau peinte, cranes
    m.bone('banniere', c, [-10, 14, 34])
    m.segment('banniere', [-10.0, 13.0, 34.0], [0, 1, 0], 34.0, 1.4, 1.4, 'f_wood')
    m.segment('banniere', [-10.0, 45.0, 34.0], [0, 0, 1], 12.0, 1.0, 1.0, 'f_bone')
    m.cube('banniere', [-10.3, 30.0, 34.6], [0.6, 15.0, 11.0], 'p_hide')
    m.cube('banniere', [-11.6, 46.0, 32.4], [3.2, 3.0, 3.4], 'f_bone')
    for z in (37.0, 42.0):
        m.segment('banniere', [-10.0, 45.0, z], [0, -1, 0], 5.0, 0.3, 0.3, 'f_rope')
        m.cube('banniere', [-11.0, 38.0, z - 1.0], [2.0, 2.0, 2.0], 'f_bone')
    # ------------------------------------------------------------------ attelage : timon d'os, joug, traits de chaine
    m.cube(c, [-1.6, 6.0, -34.0], [3.2, 2.6, 26.0], 'f_bone')
    zj = Z_SANGLIER - 14.0 * E_SANGLIER
    yj = 33.0 * E_SANGLIER
    m.bone('joug', c, [0, yj, zj])
    m.segment('joug', [-(X_SANGLIER + 11.0), yj, zj], [1, 0, 0], 2 * X_SANGLIER + 22.0, 2.6, 2.6, 'f_bone')
    m.polyline('joug', [[0, 7.0, -34.0], [0, yj - 2.0, zj + 2.0]], 2.6, 2.6, 'f_bone')               # timon
    for s in (1, -1):
        m.horn('joug', P(s, X_SANGLIER + 11.0, yj, zj), [s * 0.3, 1, 0], 6.0, 2.2, 'p_tusk', parts=2)
        # traits : des flancs des sangliers jusqu'aux patins
        m.polyline(c, [P(s, X_SANGLIER + 8.0, 17.0, Z_SANGLIER + 2.0), P(s, 15.3, 6.0, -12.0)], 0.9, 0.9, 'c_chain')
    # ------------------------------------------------------------------ les deux sangliers
    for s, pre in ((1, PREFIXES[0]), (-1, PREFIXES[1])):
        sanglier.sanglier(m, 0, e=E_SANGLIER, racine='chassis', dx=s * X_SANGLIER, dz=Z_SANGLIER, pre=pre)
        # harnais de cuir sur le garrot
        cb = pre + 'corps'
        hx = s * X_SANGLIER
        e = E_SANGLIER
        m.cube(cb, [hx - 11.5 * e, 14.0 * e, Z_SANGLIER - 12.0 * e], [23.0 * e, 16.0 * e, 3.0], 's_strap')
        m.cube(cb, [hx - 6.0 * e, 33.0 * e, Z_SANGLIER - 16.0 * e], [12.0 * e, 2.0, 8.0], 's_leather')
    if niveau >= 1:
        # raid : pointes de fer sur les flancs, brasero, deuxieme place
        for s in (1, -1):
            for z in (-2.0, 10.0, 22.0):
                m.horn(c, P(s, 17.6, 12.0, z), [s * 1, 0.2, -0.2], 7.0, 2.0, 'c_metal2', parts=2)
        m.cube(c, [6.0, 8.6, 18.0], [6.0, 4.0, 6.0], 'c_metal')
        m.cube(c, [6.6, 12.6, 18.6], [4.8, 2.4, 4.8], 'p_ember')
        m.cube(c, [-12.0, 8.6, 18.0], [10.0, 4.0, 7.0], 'c_fur_cape')
    if niveau >= 2:
        # butin : coffres, ballots, cranes trophees accroches aux cotes
        m.cube(c, [-14.0, 8.6, -6.0], [10.0, 8.0, 8.0], 's_wood')
        m.cube(c, [-14.2, 12.2, -6.2], [10.4, 1.0, 8.4], 's_iron')
        m.cube(c, [4.0, 8.6, -6.0], [10.0, 7.0, 9.0], 'p_hide')
        m.segment(c, [4.0, 12.0, -1.5], [1, 0, 0], 10.0, 0.6, 9.4, 'f_rope')
        for s in (1, -1):
            for z in (0.0, 20.0):
                box(m, c, s, 17.0, 14.0, z, 3.0, 3.0, 3.4, 'f_bone')
    return m


VIVES = ('f_eye', 'p_bristle', 'p_ember', 'c_gem')


def build(niveau=0):
    m = Model('traineau_guerre')
    traineau(m, niveau)
    return chanfrein(m, seuil=1.6, frac=0.22, maxi=1.6, sauf=VIVES)
