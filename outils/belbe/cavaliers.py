"""Les cavaliers du Belbe : la tortue lanciere (rare) et le chevalier squelettique.

Chaque cavalier est un groupe d'os fils du `corps` du Belbe : il suit donc tous ses mouvements.
Unites : pixels, avant = -Z. La selle est a y = 21.
"""
import math
import commun  # noqa: F401
from belbe import bx, belbe, animations as belbe_anims
from anims import anim
import belbe as bb


def _arm(m, bone_u, bone_f, parent, s, mat_u, mat_f, mat_hand, shoulder, elbow_dy=-4.6, rest_u=(0, 0, 0), rest_f=(0, 0, 0), w=2.8):
    sx, sy, sz = shoulder
    m.bone(bone_u, parent, [s * sx, sy, sz], rest_u)
    bx(m, bone_u, s, 0, sx - 1.4, sy - 4.8, sz - 1.4, w, 4.8 + 0.8, w, mat_u)
    m.bone(bone_f, bone_u, [s * sx, sy + elbow_dy, sz], rest_f)
    bx(m, bone_f, s, 0, sx - 1.3, sy + elbow_dy - 4.4, sz - 1.3, w - 0.2, 4.6, w - 0.2, mat_f)
    bx(m, bone_f, s, 0, sx - 1.5, sy + elbow_dy - 5.8, sz - 1.5, w + 0.2, 1.8, w + 0.2, mat_hand)


# ====================================================================== la tortue lanciere
def tortue(m, corps):
    t = 't_tronc'
    m.bone(t, corps, [0, 21, 1])
    m.cube(t, [-4.5, 19.6, -2.6], [9, 3.6, 6], 't_cloth')
    m.cube(t, [-4.8, 22.4, -2.9], [9.6, 1.4, 6.6], 't_gold')
    m.cube(t, [-4.4, 23.8, -2.3], [8.8, 7.6, 4.8], 't_skin')
    m.cube(t, [-3.9, 24, -3.1], [7.8, 7, 1], 't_plast')
    m.cube(t, [-0.5, 24, -3.4], [1, 7, 0.4], 't_gold')
    m.cube(t, [-5, 23.4, 2.4], [10, 9.6, 1.8], 't_plast')       # carapace
    m.cube(t, [-5.3, 22.6, 2.2], [10.6, 1.4, 2.4], 't_gold')
    m.cube(t, [-5.3, 32.2, 2.2], [10.6, 1.0, 2.4], 't_gold')
    m.cube(t, [-1.6, 31.2, -1.2], [3.2, 1.6, 3.4], 't_skin_dark')
    m.cube(t, [-2.5, 33.0, 3.6], [5, 1.4, 0.8], 't_gold')
    for s in (1, -1):
        bx(m, t, s, 0, 3.8, 30.6, -2.6, 3.8, 2.2, 5.4, 't_gold')          # epaulieres
        bx(m, t, s, 0, 4.6, 29.6, -2.4, 2.2, 1.2, 5, 't_gem')
    # selle fixe sous le cavalier
    m.bone('t_tete', t, [0, 32, -0.6])
    h = 't_tete'
    m.cube(h, [-3.4, 32, -3.4], [6.8, 5.8, 6.6], 't_skin')
    m.cube(h, [-2.1, 32.2, -6.8], [4.2, 2.6, 3.6], 't_beak')
    m.cube(h, [-1.8, 31.6, -6.4], [3.6, 0.8, 3.2], 't_beak')
    for s in (1, -1):
        bx(m, h, s, 0, 1.0, 34.4, -3.8, 1.7, 1.7, 0.5, 't_eye')
        bx(m, h, s, 0, 1.5, 34.5, -4.0, 0.8, 1.2, 0.3, 't_pupil')
        bx(m, h, s, 0, 0.7, 36.2, -3.9, 2.8, 0.8, 0.6, 't_skin_dark')      # sourcil
        bx(m, h, s, 0, 3.4, 36.6, -2.6, 0.8, 2.4, 3.6, 't_gold')           # jugulaires du casque
    m.cube(h, [-3.9, 36.8, -3.9], [7.8, 1.8, 7.6], 't_gold')
    m.cube(h, [-0.7, 38.6, -3.7], [1.4, 2.6, 7.2], 't_gold')
    m.cube(h, [-0.9, 36.6, -4.2], [1.8, 1.8, 0.5], 't_gem')
    # bras gauche : tient les renes ; bras droit : lance a la hanche, pointee devant
    _arm(m, 't_bras_l', 't_avbras_l', t, 1, 't_skin', 't_skin', 't_skin_dark', (5.8, 30, 0), rest_u=(40, 0, 6), rest_f=(40, 0, 0))
    _arm(m, 't_bras_r', 't_avbras_r', t, -1, 't_skin', 't_skin', 't_skin_dark', (5.8, 30, 0), rest_u=(70, 0, -6), rest_f=(20, 0, 0))
    # lance : manche de bois, pointe d'acier, fanion ; calee sous le bras droit, pointee devant (fils du tronc)
    m.bone('t_lance', t, [-5.8, 28.2, -8.5], [-8, 0, 0])
    m.cube('t_lance', [-6.3, 27.7, -34], [1, 1, 42], 't_wood')
    m.cube('t_lance', [-6.4, 27.6, -26.5], [1.2, 1.2, 3], 't_gold')
    m.segment('t_lance', [-5.8, 28.2, -34], [0, 0, -1], 8, 1.8, 1.8, 't_steel')
    m.cube('t_lance', [-5.9, 28.0, -29.5], [0.2, 5, 7], 't_gem')               # fanion
    # jambes : a califourchon, mollets le long du Belbe
    for s in (1, -1):
        nom = 't_jambe' + ('_l' if s > 0 else '_r')
        m.bone(nom, t, [s * 4.6, 21, 0.6])
        bx(m, nom, s, 0, 3.2, 19.4, -2.8, 3.4, 3.2, 7, 't_skin')
        bx(m, nom, s, 0, 6.3, 12.2, -1.6, 2.8, 8.6, 3, 't_skin')
        bx(m, nom, s, 0, 6.1, 11.2, -1.8, 3.2, 1.6, 3.4, 't_gold')
        bx(m, nom, s, 0, 6.2, 10.0, -4.0, 3, 1.8, 5.2, 't_skin_dark')
    return 't_tronc'


def anim_tortue():
    def a(length, loop, bones):
        return anim(length, loop, bones, ())
    out = {}
    base = {
        'idle': ({'t_tronc': {'rot': {0: (0, 0, 0), 1.6: (1.5, 0, 0), 3.2: (0, 0, 0)}},
                  't_tete': {'rot': {0: (0, 0, 0), 1.2: (-2, 10, 0), 2.4: (-2, -8, 0), 3.2: (0, 0, 0)}},
                  't_lance': {'rot': {0: (0, 0, 0), 1.6: (1.5, 1, 0), 3.2: (0, 0, 0)}}}),
        'walk': ({'t_tronc': {'rot': {0: (0, 0, 2), 0.45: (0, 0, -2), 0.9: (0, 0, 2)}},
                  't_tete': {'rot': {0: (0, 3, 0), 0.45: (0, -3, 0), 0.9: (0, 3, 0)}},
                  't_lance': {'rot': {0: (1, 0, 0), 0.45: (-1, 0, 0), 0.9: (1, 0, 0)}}}),
        'run': ({'t_tronc': {'rot': {0: (6, 0, 2), 0.26: (6, 0, -2), 0.52: (6, 0, 2)}},
                 't_tete': {'rot': {0: (-5, 0, 0), 0.52: (-5, 0, 0)}},
                 't_lance': {'rot': {0: (2, 0, 0), 0.26: (-3, 0, 0), 0.52: (2, 0, 0)}}}),
        'attack': ({'t_tronc': {'rot': {0: (0, 0, 0), 0.2: (-6, 12, 0), 0.4: (10, -8, 0), 0.8: (0, 0, 0)}},
                    't_bras_r': {'rot': {0: (0, 0, 0), 0.2: (-24, 0, 0), 0.4: (22, 0, 0), 0.8: (0, 0, 0)}},
                    't_lance': {'rot': {0: (0, 0, 0), 0.2: (-8, 0, 0), 0.4: (8, 0, 0), 0.8: (0, 0, 0)},
                                'pos': {0: (0, 0, 0), 0.2: (0, 0, 6), 0.4: (0, 0, -12), 0.8: (0, 0, 0)}},
                    't_tete': {'rot': {0: (0, 0, 0), 0.4: (8, 0, 0), 0.8: (0, 0, 0)}}}),
        'cri': ({'t_tronc': {'rot': {0: (0, 0, 0), 0.4: (-8, 0, 0), 1.0: (-8, 0, 0), 1.4: (0, 0, 0)}},
                 't_bras_r': {'rot': {0: (0, 0, 0), 0.4: (-50, 0, 0), 1.0: (-50, 0, 0), 1.4: (0, 0, 0)}},
                 't_lance': {'rot': {0: (0, 0, 0), 0.4: (-26, 0, 0), 1.0: (-26, 0, 0), 1.4: (0, 0, 0)}},
                 't_tete': {'rot': {0: (0, 0, 0), 0.4: (14, 0, 0), 1.0: (14, 0, 0), 1.4: (0, 0, 0)}}}),
        'death': ({'t_tronc': {'rot': {0: (0, 0, 0), 0.6: (-14, 0, 24), 1.3: (-24, 0, 34)}},
                   't_tete': {'rot': {0: (0, 0, 0), 1.3: (10, 0, 12)}},
                   't_bras_r': {'rot': {0: (0, 0, 0), 1.3: (-30, 0, 20)}},
                   't_lance': {'rot': {0: (0, 0, 0), 1.3: (-14, 0, 0)}}}),
    }
    for nom, bones in base.items():
        loop = nom in ('idle', 'walk', 'run')
        length = {'idle': 3.2, 'walk': 0.9, 'run': 0.52, 'attack': 0.8, 'cri': 1.4, 'death': 1.3}[nom]
        out[nom] = (length, loop if loop else ('hold' if nom == 'death' else False), bones)
    return out


# ====================================================================== le chevalier squelettique
def chevalier(m, corps):
    t = 'k_tronc'
    m.bone(t, corps, [0, 21, 1])
    m.cube(t, [-4, 19.6, -2.4], [8, 3.2, 5.6], 'k_bone')                      # bassin
    m.cube(t, [-4.4, 22, -2.8], [8.8, 1.4, 6.2], 'k_gold')                    # ceinture
    m.cube(t, [-3.4, 23.4, -2.0], [6.8, 8, 4], 'k_bone')                      # cage thoracique
    for y in (24.4, 26.4, 28.4):
        m.cube(t, [-3.9, y, -2.4], [7.8, 0.8, 4.8], 'k_bone')                 # cotes
    m.cube(t, [-4.5, 23.6, -3.2], [9, 6.4, 1.6], 'k_armor')                   # plastron
    m.cube(t, [-0.6, 24.4, -3.6], [1.2, 4.6, 0.5], 'k_gold')
    m.cube(t, [-4.2, 22.8, -3.4], [8.4, 1.2, 1.4], 'k_armor_hi')
    m.cube(t, [-1.6, 31.0, -1.0], [3.2, 1.6, 2.8], 'k_bone')                  # cou
    m.cube(t, [-1, 25.6, -0.2], [2, 5.2, 1.8], 'k_soul', faces=['south'])     # flamme d'ame dans le dos
    for s in (1, -1):
        bx(m, t, s, 0, 3.6, 30.4, -3.0, 4.4, 2.6, 6, 'k_armor_hi')            # epaulieres
        bx(m, t, s, 0, 3.8, 32.8, -2.6, 3.6, 0.8, 5.2, 'k_gold')
        bx(m, t, s, 0, 3.4, 18.8, -3.2, 2.4, 4.4, 6.4, 'k_armor')             # tassettes
    # cape rouge dechiree, sur la croupe
    m.bone('k_cape', t, [0, 31, 2.8], [-6, 0, 0])
    m.cube('k_cape', [-4.6, 17.4, 2.8], [9.2, 14, 0.8], 'k_cloth')
    m.cube('k_cape', [-4.8, 30.4, 2.4], [9.6, 1.4, 1.4], 'k_gold')
    # tete : crane casque a plumet
    m.bone('k_tete', t, [0, 32, -0.4])
    h = 'k_tete'
    m.cube(h, [-3.4, 32, -3.4], [6.8, 6, 6.8], 'k_bone')
    m.cube(h, [-2.4, 31.2, -3.6], [4.8, 1.6, 4.2], 'k_bone')
    for s in (1, -1):
        bx(m, h, s, 0, 0.9, 34.0, -3.7, 1.8, 1.8, 0.5, 'k_soul')
    m.cube(h, [-3.9, 35.6, -3.9], [7.8, 3.4, 7.8], 'k_armor')
    m.cube(h, [-3.9, 35.4, -4.1], [7.8, 0.8, 0.8], 'k_gold')
    m.cube(h, [-0.8, 38.8, -4.4], [1.6, 3, 9.4], 'k_cloth')
    for s in (1, -1):
        bx(m, h, s, 0, 3.4, 33.0, -2.4, 0.8, 3.6, 4.4, 'k_armor')
    # bras : os sous les manches d'acier ; bouclier a gauche, epee a droite
    _arm(m, 'k_bras_l', 'k_avbras_l', t, 1, 'k_bone', 'k_armor', 'k_armor_hi', (5.4, 30, 0), rest_u=(8, 0, 12), rest_f=(25, 0, 0), w=2.4)
    _arm(m, 'k_bras_r', 'k_avbras_r', t, -1, 'k_bone', 'k_armor', 'k_armor_hi', (5.4, 30, 0), rest_u=(10, 0, -10), rest_f=(70, 0, 0), w=2.4)
    m.cube('k_avbras_l', [6.4, 15.4, -3.6], [1.0, 11, 7.2], 'k_armor_hi')
    m.cube('k_avbras_l', [7.4, 19.4, -1.4], [0.5, 3.4, 2.8], 'k_gold')
    m.bone('k_epee', 'k_avbras_r', [-5.4, 21.8, -1], [-70, 0, 0])
    m.cube('k_epee', [-5.9, 21.2, -2.6], [1.2, 1.2, 3.6], 'k_gold')
    m.cube('k_epee', [-6.9, 21.0, -1.2], [3.2, 1.6, 1.0], 'k_gold')
    m.cube('k_epee', [-5.6, 21.4, -0.2], [0.6, 0.6, 0.6], 'k_gold')
    m.cube('k_epee', [-5.7, 21.6, -4.8], [0.8, 0.8, 1.6], 'k_gold')
    m.cube('k_epee', [-5.9, 21.2, -28], [1.2, 1.2, 23], 'k_blade')
    m.cube('k_epee', [-5.6, 21.5, -31], [0.6, 0.6, 3.4], 'k_blade')
    # jambes d'os
    for s in (1, -1):
        nom = 'k_jambe' + ('_l' if s > 0 else '_r')
        m.bone(nom, t, [s * 4.4, 21, 0.4])
        bx(m, nom, s, 0, 3.0, 19.8, -2.6, 2.4, 2.4, 6.4, 'k_bone')
        bx(m, nom, s, 0, 5.8, 12.4, -1.4, 2.4, 8.2, 2.4, 'k_bone')
        bx(m, nom, s, 0, 5.6, 14.0, -1.8, 3.0, 2.6, 3.2, 'k_armor_hi')
        bx(m, nom, s, 0, 5.6, 10.6, -3.6, 3, 1.8, 5, 'k_armor')
    # barde du Belbe : chanfrein sur le museau, plastron sur le poitrail, couverture rouge sur la croupe
    m.cube('tete', [-3.6, 22.8, -29.8], [7.2, 0.8, 8.4], 'k_armor')
    m.cube('tete', [-3.8, 22.7, -29.9], [7.6, 0.4, 0.8], 'k_gold')
    m.cube('corps', [-4.8, 10, -10.2], [9.6, 8, 1.4], 'k_armor')
    m.cube('corps', [-0.6, 11, -10.6], [1.2, 6, 0.5], 'k_gold')
    for s in (1, -1):
        bx(m, 'corps', s, 0, 6.1, 11, -8, 0.6, 7, 12, 'k_cloth', faces=['east' if s > 0 else 'west'])
    return t


def anim_chevalier():
    base = {
        'idle': (3.2, True, {'k_tronc': {'rot': {0: (0, 0, 0), 1.6: (1.5, 0, 0), 3.2: (0, 0, 0)}},
                             'k_tete': {'rot': {0: (0, 0, 0), 1.2: (-2, 12, 0), 2.4: (-2, -12, 0), 3.2: (0, 0, 0)}},
                             'k_cape': {'rot': {0: (0, 0, 0), 1.6: (4, 0, 2), 3.2: (0, 0, 0)}},
                             'k_epee': {'rot': {0: (0, 0, 0), 1.6: (2, 0, 1), 3.2: (0, 0, 0)}}}),
        'walk': (0.9, True, {'k_tronc': {'rot': {0: (0, 0, 2), 0.45: (0, 0, -2), 0.9: (0, 0, 2)}},
                             'k_cape': {'rot': {0: (8, 0, 3), 0.45: (12, 0, -3), 0.9: (8, 0, 3)}},
                             'k_epee': {'rot': {0: (1, 0, 0), 0.45: (-1, 0, 0), 0.9: (1, 0, 0)}}}),
        'run': (0.52, True, {'k_tronc': {'rot': {0: (7, 0, 2), 0.26: (7, 0, -2), 0.52: (7, 0, 2)}},
                             'k_cape': {'rot': {0: (28, 0, 4), 0.26: (34, 0, -4), 0.52: (28, 0, 4)}},
                             'k_tete': {'rot': {0: (-5, 0, 0), 0.52: (-5, 0, 0)}}}),
        # grand coup d'epee de haut en bas, le Belbe se cabre et mord
        'attack': (0.8, False, {'k_tronc': {'rot': {0: (0, 0, 0), 0.2: (-8, 14, 0), 0.4: (12, -10, 0), 0.8: (0, 0, 0)}},
                                'k_bras_r': {'rot': {0: (0, 0, 0), 0.2: (-80, 0, 0), 0.4: (30, 0, 0), 0.8: (0, 0, 0)}},
                                'k_epee': {'rot': {0: (0, 0, 0), 0.2: (-30, 0, 0), 0.4: (26, 0, 0), 0.8: (0, 0, 0)}},
                                'k_cape': {'rot': {0: (0, 0, 0), 0.4: (24, 0, 0), 0.8: (0, 0, 0)}}}),
        'cri': (1.4, False, {'k_tronc': {'rot': {0: (0, 0, 0), 0.4: (-8, 0, 0), 1.0: (-8, 0, 0), 1.4: (0, 0, 0)}},
                             'k_bras_r': {'rot': {0: (0, 0, 0), 0.4: (-70, 0, 0), 1.0: (-70, 0, 0), 1.4: (0, 0, 0)}},
                             'k_epee': {'rot': {0: (0, 0, 0), 0.4: (-20, 0, 0), 1.0: (-20, 0, 0), 1.4: (0, 0, 0)}},
                             'k_tete': {'rot': {0: (0, 0, 0), 0.4: (14, 0, 0), 1.0: (14, 0, 0), 1.4: (0, 0, 0)}}}),
        'death': (1.3, 'hold', {'k_tronc': {'rot': {0: (0, 0, 0), 0.6: (-14, 0, 24), 1.3: (-24, 0, 34)}},
                                'k_tete': {'rot': {0: (0, 0, 0), 1.3: (10, 0, 12)}},
                                'k_bras_r': {'rot': {0: (0, 0, 0), 1.3: (-30, 0, 20)}},
                                'k_cape': {'rot': {0: (0, 0, 0), 1.3: (30, 0, 10)}}}),
    }
    return base


def fusionner(A_belbe, extra):
    """Ajoute aux animations du Belbe les os du cavalier."""
    out = {}
    for nom, A in A_belbe.items():
        out[nom] = A
    for nom, (length, loop, bones) in extra.items():
        if nom not in out:
            continue
        add = anim(length, loop, bones, ())
        out[nom]['bones'].update(add['bones'])
    return out
