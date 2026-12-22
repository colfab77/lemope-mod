"""Hippo des sables : colosse embusque.  Son dos porte des dalles de gres et les restes d'un obelisque : enfoui, il
ressemble a une petite ruine... dont les yeux s'ouvrent.  Memes os que l'ancien (anim_nord.quadrupede(dodo, lourd))."""
import math
from geo import Model
from formes_epique import P, cote, chaine


def build():
    m = Model('hippodesable')
    m.bone('root', None, [0, 0, 0])
    c = 'corps'
    m.bone(c, 'root', [0, 20, 0])
    chaine(m, c, [[0, 21, 27], [0, 22, 17], [0, 23, 2], [0, 24, -13], [0, 24, -24]], [(24, 21), (32, 28), (35, 31), (30, 28)], 'e_cuir_sable')
    m.cube(c, [-13, 6.4, -20], [26, 4, 40], 'e_cuir_ventre')
    for s in (1, -1):                                                     # cuirasse des flancs : plaques en tuiles
        m.mirror_group('pl')
        for r in range(3):
            for k in range(5):
                z = -22 + k * 9.6 + (r % 2) * 3
                x = (15.4, 17.6, 17.8, 16.4, 13.4)[k] - (2.6 if r == 2 else 0)
                m.cube(c, [s * x - 1.2, 13 + r * 7.4, z], [2.4, 9.0, 10.4], 'e_plaque', pivot=P(s, x, 21 + r * 7, z + 5), rotation=[-6, s * 5, s * (6 + r * 11)])
                if r == 2 or (r + k) % 2 == 0:
                    m.horn(c, P(s, x + 1, 18 + r * 7.4, z + 5), [s * 1, 0.5 + r * 0.3, 0.5], 4.6 + r, 2.6, 'e_ivoire_dent', parts=2)
        m.mirror_group(None)
    m.segment(c, [0, 37.4, -23], [0, -0.05, 1], 48, 25, 2.0, 'e_cuir_dos')
    # dos : dalles de gres disjointes, obelisque brise, colonne couchee
    for (x, y, z, w, h, l, rx, ry, rz) in ((-5, 37.5, -19, 13, 4, 11, -8, 12, -6), (7, 37.6, -10, 12, 4.4, 12, 6, -16, 8), (-7, 38.4, -3, 12, 4.4, 12, 4, 20, -10),
                                           (5, 38, 5, 14, 4, 11, -5, 8, 5), (-6, 36.6, 14, 12, 3.6, 10, 8, -14, -6), (7, 35.6, 19, 10, 3.4, 9, 10, 18, 8)):
        m.cube(c, [x - w / 2, y - h / 2, z - l / 2], [w, h, l], 'e_gres', pivot=[x, y, z], rotation=[rx, ry, rz])
    m.segment(c, [-6, 37, -3], [-0.16, 1, 0.24], 11, 8.4, 8.4, 'e_gres_rune')
    m.segment(c, [-3, 40.4, -9], [1, 0.05, -0.5], 9, 6.2, 5.4, 'e_gres_rune')
    m.segment(c, [6, 38, 6], [0.3, 1, -0.2], 9, 6.6, 6.6, 'e_gres_rune')
    m.segment(c, [2, 38.6, 17], [1, 0.12, 0.3], 11, 6, 6, 'e_gres')
    for k in range(4):                                                    # epines entre les dalles
        m.horn(c, [(-1) ** k * 1.4, 37.6 - k * 0.3, -22 + k * 13], [0, 1, 0.6], 9 - k, 4.0, 'e_ivoire_dent', parts=3)
    # cou et tete colossale
    m.bone('cou', c, [0, 25, -22])
    chaine(m, 'cou', [[0, 24, -20], [0, 24, -33]], [(28, 24)], 'e_cuir_sable')
    for k in range(3):
        m.segment('cou', [0, 35.6 - k * 0.5, -21 - k * 4.4], [0, 0.35, -1], 6, 24 - k * 2, 2.4, 'e_plaque')
    for s in (1, -1):                                                     # replis du cou
        m.mirror_group('co')
        for k in range(3):
            m.segment('cou', P(s, 13.6 - k * 0.5, 35, -23.5 - k * 3.6), [s * 0.05, -1, 0.1], 22 - k * 2, 2.6, 3.0, 'e_cuir_dos')
        m.mirror_group(None)
    h = 'tete'
    m.bone(h, 'cou', [0, 27, -31])
    m.cube(h, [-13, 21, -47], [26, 14.5, 17], 'e_cuir_sable')
    m.segment(h, [0, 30.0, -45.6], [0, -0.2, -1], 21, 24, 11, 'e_cuir_sable')                    # museau
    m.cube(h, [-13.6, 19.6, -69], [27.2, 9.4, 11], 'e_cuir_sable')                                    # babine carree
    m.cube(h, [-11.6, 19.0, -67.4], [23.2, 1, 36], 'e_gueule')
    m.segment(h, [0, 36.4, -31], [0, -0.05, -1], 15, 17, 2.6, 'e_plaque')                         # plaque frontale
    m.segment(h, [0, 35.0, -45], [0, -0.26, -1], 15, 10, 2.4, 'e_plaque')
    m.horn(h, [0, 31.4, -61], [0, 1, 0.12], 13, 5.6, 'e_ivoire_dent', bend=(0, 0, 0.16), parts=4)       # corne de nez
    m.horn(h, [0, 34.6, -51.6], [0, 1, 0.3], 7.5, 4.2, 'e_ivoire_dent', bend=(0, 0, 0.16), parts=3)
    j = 'machoire'
    m.bone(j, h, [0, 20, -34])
    chaine(m, j, [[0, 14.4, -32], [0, 13.4, -50], [0, 13.0, -68]], [(22, 9.6), (25, 9.2)], 'e_cuir_sable')
    m.cube(j, [-10.6, 17.4, -66.4], [21.2, 1.4, 33], 'e_gueule')
    m.segment(j, [0, 19.2, -40], [0, -0.02, -1], 19, 9, 1.8, 'e_langue')
    m.cube(h, [-7, 19.4, -36], [14, 7, 2], 'e_braise')                                                 # fond de gorge incandescent
    for k in range(5):
        m.horn(j, [-6.4 + k * 3.2, 17.6, -67], [0, 1, -0.1], 4.0, 2.2, 'e_ivoire_dent', parts=2)
    for s in (1, -1):
        m.mirror_group('te')
        # yeux hauts, dans des tourelles de cuir : ils depassent quand il est enfoui
        o = 'oeil_' + cote(s)
        m.bone(o, h, P(s, 8.6, 34.5, -40))
        m.segment(o, P(s, 8.4, 33.6, -39.4), [s * 0.16, 1, 0], 6.4, 6.4, 7.4, 'e_cuir_sable')
        m.cube(o, [s * 9.6 - 2.0, 36.0, -43.8], [4, 2.8, 1.0], 'e_oeil_braise')
        m.cube(o, [s * 12.8 - 0.5, 36.0, -42.2], [1.0, 2.8, 4.0], 'e_oeil_braise')
        m.segment(o, P(s, 9.6, 40.0, -35.0), [s * 0.02, -0.14, -1], 10.4, 8.6, 2.2, 'e_plaque')
        m.horn(o, P(s, 11.6, 40.4, -37), [s * 0.7, 1, 0.6], 6, 2.6, 'e_ivoire_dent', parts=2)
        # machoire : os saillants, balafres et plaques de menton ; levre superieure retroussee sur les crocs
        m.segment(j, P(s, 12.4, 15.6, -34), [0, -0.06, -1], 30, 2.4, 4.4, 'e_cuir_dos')
        for k in range(3):
            m.horn(j, P(s, 12.6, 12.4 - k * 0.2, -40 - k * 9), [s, -0.35, 0.35], 6.4 - k, 3.4, 'e_ivoire_dent', parts=2)
            m.cube(h, [s * 13.6 - 0.4, 22.6, -66.6 + k * 2.6], [0.8, 5.4 - k, 1.0], 'e_gueule', pivot=P(s, 13.6, 25, -65 + k * 2.6), rotation=[24, 0, 0])
        m.segment(h, P(s, 12.6, 28.6, -69.4), [s * 0.02, 0.12, 1], 24, 2.6, 2.6, 'e_cuir_dos')
        m.segment(h, P(s, 8.2, 33.8, -48), [s * -0.03, -0.24, -1], 18, 3.0, 3.0, 'e_cuir_dos')
        # narines
        m.cube(h, [s * 7.4 - 2.6, 28.4, -68.4], [5.2, 2.8, 6], 'e_cuir_sable')
        m.cube(h, [s * 7.4 - 1.4, 30.0, -69.0], [2.8, 1.6, 3.6], 'e_vide')
        # defenses : deux immenses en bas, sabres en haut
        m.horn(j, P(s, 11.0, 16.0, -65), [s * 0.42, 1, -0.5], 23, 6.0, 'e_ivoire_dent', bend=(s * -0.05, 0.02, 0.17), parts=6)
        m.horn(j, P(s, 12.0, 16.6, -56), [s * 0.5, 1, -0.1], 9, 4.0, 'e_ivoire_dent', bend=(s * -0.1, 0, 0.1), parts=3)
        m.horn(h, P(s, 9.0, 20.4, -67.4), [s * 0.12, -1, -0.2], 9.5, 3.8, 'e_ivoire_dent', bend=(0, 0, 0.14), parts=3)
        for k in range(4):
            m.horn(h, P(s, 12.0, 20.0, -62 + k * 6), [s * 0.1, -1, 0], 4.4, 2.6, 'e_ivoire_dent', parts=2)
        m.segment(h, P(s, 13.2, 30, -34), [s * 0.04, -0.36, -1], 18, 2.0, 10, 'e_plaque')                 # joue
        q = 'oreille_' + cote(s)
        m.bone(q, h, P(s, 12, 33, -33))
        m.segment(q, P(s, 12, 33, -33), [s * 1, 0.5, 0.4], 6, 3.6, 1.6, 'e_cuir_sable')
        m.mirror_group(None)
        # pattes en piliers
        for nom, z, av in (('epaule', -15, True), ('cuisse', 17, False)):
            a, b, d = nom + '_' + cote(s), ('avpatte_' if av else 'tibia_') + cote(s), ('main_' if av else 'pied_') + cote(s)
            m.mirror_group('p' + nom)
            m.bone(a, c, P(s, 11.4, 19, z))
            m.segment(a, P(s, 11.8, 24, z), [0, -1, 0], 15, 12, 14, 'e_cuir_sable')
            m.segment(a, P(s, 17.8, 23, z), [s * 0.04, -1, 0], 10, 2.4, 11, 'e_plaque')
            m.horn(a, P(s, 18.6, 19, z), [s, 0.3, 0.1], 5, 3.6, 'e_ivoire_dent', parts=2)
            m.bone(b, a, P(s, 11.8, 10, z))
            m.segment(b, P(s, 11.8, 11, z), [0, -1, 0], 8.4, 9.6, 10.6, 'e_cuir_sable')
            m.bone(d, b, P(s, 11.8, 4, z))
            m.cube(d, [s * 11.8 - 6, 0, z - 7], [12, 4.4, 13], 'e_cuir_sable')
            for k in range(4):
                m.horn(d, P(s, 11.8 + (k - 1.5) * 3, 1.8, z - 6.4), [0, -0.2, -1], 4, 2.8, 'e_griffe', parts=2)
            m.mirror_group(None)
    m.bone('queue1', c, [0, 26, 27])
    chaine(m, 'queue1', [[0, 26, 26], [0, 21, 35]], [(8, 7)], 'e_cuir_sable')
    m.bone('queue2', 'queue1', [0, 21, 35])
    chaine(m, 'queue2', [[0, 21, 34.6], [0, 14, 42]], [(6, 5.4)], 'e_plaque')
    for s in (1, -1):
        m.horn('queue2', P(s, 2.4, 15.6, 41), [s, 0.2, 0.6], 6.4, 2.8, 'e_ivoire_dent', parts=2)
        m.horn('queue2', P(s, 2.4, 18.6, 37.6), [s, 0.5, 0.4], 5.4, 2.4, 'e_ivoire_dent', parts=2)
    return m
