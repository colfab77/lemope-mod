"""Le char squelettique : carrosse funebre noir et or, attele a deux Belbes squelettiques.

Unites : pixels, avant = -Z, sol a y = 0. L'origine est au centre de la cabine (c'est la que s'assoit le joueur).
Le coffre est a l'arriere (+Z) : un clic droit derriere le char l'ouvre.
"""
import math
import commun  # noqa: F401
from geo import Model
import belbe as bb
from belbe import bx
from anims import anim


def roue(m, nom, parent, cx, cy, cz, r, larg=3.0, rayons=4):
    """Roue a rayons, os `nom` pivote autour de son moyeu (axe X)."""
    m.bone(nom, parent, [cx, cy, cz])
    s = 1 if cx > 0 else -1
    ox = cx - larg / 2
    m.cube(nom, [ox - 0.8, cy - 2.4, cz - 2.4], [larg + 1.6, 4.8, 4.8], 'c_gold')           # moyeu
    for k in range(rayons):
        m.cube(nom, [ox + 0.4, cy - 1, cz - r + 1.2], [larg - 0.8, 2, 2 * r - 2.4], 'c_wood',
               pivot=[cx, cy, cz], rotation=[k * 180 / rayons, 0, 0])
    n = 14
    seg = 2 * math.pi * (r - 1.2) / n + 0.8
    for k in range(n):
        m.cube(nom, [ox - 0.3, cy + r - 2.6, cz - seg / 2], [larg + 0.6, 2.6, seg], 'c_rim', pivot=[cx, cy, cz], rotation=[k * 360 / n, 0, 0])
    for k in range(n):  # bandage de fer
        m.cube(nom, [ox - 0.5, cy + r - 0.9, cz - seg / 2], [larg + 1.0, 0.9, seg], 'c_iron', pivot=[cx, cy, cz], rotation=[k * 360 / n, 0, 0])


def build():
    m = Model('char_squelettique')
    m.bone('all', None, [0, 0, 0])
    # ---------------------------------------------------------------- chassis et roues
    m.bone('chassis', 'all', [0, 10, 0])
    m.cube('chassis', [-13, 8, -30], [26, 3, 56], 'c_wood')
    m.cube('chassis', [-14.2, 7.4, -30], [1.2, 4.2, 56], 'c_iron')
    m.cube('chassis', [14.2 - 1.2, 7.4, -30], [1.2, 4.2, 56], 'c_iron')
    m.cube('chassis', [-17, 14.4, 20], [34, 2, 2.4], 'c_iron')                      # essieu arriere
    m.cube('chassis', [-15, 10.4, -35], [30, 2, 2.4], 'c_iron')                     # essieu avant
    m.cube('chassis', [-12, 4.6, 14], [24, 3, 5], 'c_black')                        # marche arriere
    m.cube('chassis', [-3.4, 8, -36], [6.8, 3.2, 8], 'c_black2')
    for s in (1, -1):
        roue(m, 'roue_ar_' + ('l' if s > 0 else 'r'), 'all', s * 17.6, 16, 21.2, 16)
        roue(m, 'roue_av_' + ('l' if s > 0 else 'r'), 'all', s * 15.6, 11, -34, 11, rayons=3)
    # ---------------------------------------------------------------- cabine
    m.bone('cabine', 'all', [0, 11, 0])
    c = 'cabine'
    m.cube(c, [-13.5, 11, -27], [27, 13, 43], 'c_black')                            # caisse
    m.cube(c, [-14, 22.6, -27.5], [28, 1.4, 44], 'c_gold')
    m.cube(c, [-14, 11, -27.5], [28, 1.2, 44], 'c_gold')
    m.cube(c, [-12.5, 12, -26], [25, 12, 41], 'c_cloth')                            # interieur
    m.cube(c, [-11.5, 12.2, -5.6], [23, 3.2, 12], 'c_cloth')                        # banquette ou s'assoit le joueur
    m.cube(c, [-11.5, 15.4, 4.2], [23, 8, 2.2], 'c_cloth')
    for z in (-27, -6, 14):                                                         # montants
        for s in (1, -1):
            bx(m, c, s, 0, 11.6, 24, z, 2.2, 17, 2.2, 'c_black2')
    for s in (1, -1):
        bx(m, c, s, 0, 11.8, 38.6, -27, 2.0, 1.6, 43, 'c_gold')
        bx(m, c, s, 0, 13.6, 14, -20, 0.6, 7, 12, 'c_gold', faces=['east' if s > 0 else 'west'])  # portieres : cadre dore
    m.cube(c, [-14.6, 40, -29], [29.2, 2.4, 47], 'c_black')                          # toit
    m.cube(c, [-11, 42.2, -25], [22, 2.4, 39], 'c_black2')
    m.cube(c, [-8, 44.4, -21], [16, 1.6, 31], 'c_black')
    m.cube(c, [-15, 39.6, -29.4], [30, 1, 1.2], 'c_gold')
    m.cube(c, [-15, 39.6, 17.2], [30, 1, 1.2], 'c_gold')
    m.cube(c, [-2.2, 46, -8], [4.4, 4.4, 4.4], 'c_bone')                             # crane au sommet
    for s in (1, -1):
        bx(m, c, s, 0, 0.5, 48.0, -8.2, 1.2, 1.2, 0.5, 'c_soul')
        for z in (-29.6, 16.2):                                                       # lanternes d'ame
            bx(m, c, s, 0, 11.2, 33, z, 3.2, 5, 3.2, 'c_gold')
            bx(m, c, s, 0, 11.8, 33.8, z + 0.5, 2.0, 3.4, 2.2, 'c_soul')
            bx(m, c, s, 0, 11.4, 38.2, z + 0.2, 2.8, 1.2, 2.8, 'c_black')
    # siege du cocher (devant) : on y voit l'avant du joueur
    m.cube(c, [-10, 20.6, -36], [20, 2.2, 9], 'c_wood')
    m.cube(c, [-10, 22.6, -36.6], [20, 6, 1.6], 'c_cloth')
    m.cube(c, [-11, 12.4, -39.5], [22, 1.6, 7], 'c_wood')
    # coffre arriere
    m.bone('coffre', 'cabine', [0, 13, 24])
    m.cube('coffre', [-12, 11.6, 15.4], [24, 10, 11], 'c_wood')
    m.cube('coffre', [-12.6, 21, 15], [25.2, 2.2, 12], 'c_black2')
    for x in (-8, 6):
        m.cube('coffre', [x, 11.2, 14.8], [2.4, 11, 12.4], 'c_iron')
    m.cube('coffre', [-1.4, 16.4, 26.6], [2.8, 3.6, 0.8], 'c_gold')
    m.cube('coffre', [-3, 22.2, 17], [6, 2, 6], 'c_bone')
    # ---------------------------------------------------------------- attelage : timon, joug, traits
    m.bone('attelage', 'all', [0, 14, -36])
    m.cube('attelage', [-1.4, 13.6, -90], [2.8, 2.8, 56], 'c_wood')
    m.cube('attelage', [-25, 17.6, -88], [50, 2, 2.4], 'c_wood')
    for s in (1, -1):
        bx(m, 'attelage', s, 0, 17.6, 12.6, -86, 0.9, 0.9, 52, 'b_strap')
        bx(m, 'attelage', s, 0, 4.6, 14.6, -86, 0.9, 0.9, 52, 'b_strap')
    # ---------------------------------------------------------------- les deux Belbes
    m.bone('creature', 'all', [0, 0, 0])
    for pref, ox in (('g_', 11), ('d_', -11)):
        bb.belbe(m, 'creature', pref=pref, ox=ox, oz=-78, selle=False, coffres=False)
        co = pref + 'corps'
        m.cube(co, [ox - 6.5, 11, -78 - 8], [13, 9.6, 2.4], 'b_strap')           # collier d'epaule
        m.cube(co, [ox - 6.6, 14, -78 - 8.4], [13.2, 1.4, 3.2], 'c_gold')
        m.cube(co, [ox - 6.6, 11, -78 + 1.5], [13.2, 9.6, 1.8], 'b_strap')       # sangle
        m.cube(pref + 'tete', [ox - 3.6, 22.4, -78 - 29.7], [7.2, 0.8, 8.4], 'c_iron')  # chanfrein
    return m


def animations():
    def a(length, loop, bones):
        return anim(length, loop, bones, ())
    A = {}
    bg, bd = bb.animations('g_', 0.0), bb.animations('d_', 0.5)
    for nom in ('idle', 'walk'):
        A[nom] = bg[nom]
        A[nom]['bones'].update(bd[nom]['bones'])
    d = 0.9
    A['walk']['bones'].update(a(d, True, {
        'roue_ar_l': {'rot': {0: (0, 0, 0), d: (-360, 0, 0)}}, 'roue_ar_r': {'rot': {0: (0, 0, 0), d: (-360, 0, 0)}},
        'roue_av_l': {'rot': {0: (0, 0, 0), d: (-720, 0, 0)}}, 'roue_av_r': {'rot': {0: (0, 0, 0), d: (-720, 0, 0)}},
        'cabine': {'pos': {0: (0, 0.5, 0), 0.225: (0, -0.2, 0), 0.45: (0, 0.5, 0), 0.675: (0, -0.2, 0), 0.9: (0, 0.5, 0)},
                   'rot': {0: (0.8, 0, 0.7), 0.45: (-0.5, 0, -0.7), 0.9: (0.8, 0, 0.7)}},
        'coffre': {'rot': {0: (0, 0, 0), 0.45: (1.2, 0, 0), 0.9: (0, 0, 0)}},
        'attelage': {'rot': {0: (0, 0.8, 0), 0.45: (0, -0.8, 0), 0.9: (0, 0.8, 0)}},
    })['bones'])
    A['idle']['bones'].update(a(3.2, True, {
        'cabine': {'rot': {0: (0, 0, 0), 1.6: (0.3, 0, 0.3), 3.2: (0, 0, 0)}},
        'coffre': {'rot': {0: (0, 0, 0), 1.6: (0.6, 0, 0), 3.2: (0, 0, 0)}},
    })['bones'])
    return A
