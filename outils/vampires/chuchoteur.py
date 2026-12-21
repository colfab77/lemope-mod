"""Le Chuchoteur des Ombres : grand-duc violet de Vladislav Sombreflamme, ses yeux et ses oreilles a la cour.
D'apres le dessin (roman_brunelia/Chuchoteur des Ombres.png) : plumage violet sombre en ecailles tachees de noir,
disque facial lilas cercle de noir, aigrettes, yeux pales qui luisent, collier-croissant de metal noir a pointes,
serres noires. Os : root, corps, tete, aile_l/r (+ remiges), queue, patte_l/r.
"""
import chemins_vampires  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein
import matieres_vampires as MV

NOM = 'chuchoteur_ombres'


def cote(s):
    return 'l' if s > 0 else 'r'


def build():
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 4, 0])
    c = 'corps'
    # corps en oeuf : poitrail bombe, dos
    m.cube(c, [-3.6, 3.2, -3.0], [7.2, 8.4, 6.2], 'v_plume')
    m.cube(c, [-3.0, 3.6, -3.5], [6.0, 7.0, 0.6], 'v_duvet')                 # poitrail strie
    m.cube(c, [-3.0, 2.4, -2.4], [6.0, 1.2, 4.8], 'v_plume')
    m.cube(c, [-3.2, 11.2, -2.6], [6.4, 1.2, 5.2], 'v_plume')
    # collier-croissant de metal noir : deux cornes qui remontent vers la face, pointes sur la poitrine
    for s in (1, -1):
        m.segment(c, P(s, 0.6, 7.6, -3.7), [s * 0.7, 1, 0.25], 4.4, 1.0, 0.5, 'v_plate')
        m.horn(c, P(s, 2.9, 11.4, -2.9), [s * 0.2, 1, 0.3], 1.8, 0.7, 'v_plate', parts=2)
        m.horn(c, P(s, 1.3, 7.8, -3.8), [s * 0.3, -1, -0.2], 2.0, 0.7, 'v_plate', parts=2)
    m.cube(c, [-0.8, 7.0, -3.9], [1.6, 1.2, 0.5], 'v_plate')
    m.cube(c, [-0.35, 7.25, -4.1], [0.7, 0.7, 0.3], 'v_gem')
    # queue
    m.bone('queue', c, [0, 3.4, 2.6], [30, 0, 0])
    m.cube('queue', [-2.2, 0.0, 2.2], [4.4, 3.8, 0.8], 'v_plume')
    # tete large et plate du grand-duc
    m.bone('tete', c, [0, 11.6, -0.2])
    h = 'tete'
    m.cube(h, [-3.6, 11.6, -3.0], [7.2, 5.6, 5.8], 'v_plume')
    m.cube(h, [-3.3, 11.9, -3.4], [6.6, 5.0, 0.5], 'v_duvet')                # disque facial lilas
    for s in (1, -1):
        m.mirror_group('oeil')
        box(m, h, s, 0.6, 13.6, -3.7, 2.4, 2.4, 0.3, 'v_cape')               # cercle noir autour de l'oeil
        box(m, h, s, 0.9, 13.9, -3.85, 1.8, 1.8, 0.2, 'v_eye')
        box(m, h, s, 0.4, 15.9, -3.8, 2.8, 0.5, 0.4, 'v_cape', pivot=P(s, 1.6, 16.1, -3.6), rotation=[0, 0, s * -14])   # sourcil fache
        # aigrettes
        m.horn(h, P(s, 2.6, 17.0, -1.6), [s * 0.5, 1, 0.3], 2.4, 1.3, 'v_cape', parts=3)
        m.mirror_group(None)
    m.cube(h, [-0.45, 12.4, -3.95], [0.9, 1.6, 0.8], 'v_shoe')                 # bec
    m.horn(h, [0, 12.6, -3.9], [0, -1, -0.4], 1.0, 0.7, 'v_shoe', parts=2)
    # ailes repliees le long du corps (deployees par l'animation)
    for s in (1, -1):
        a = 'aile_' + cote(s)
        m.bone(a, c, P(s, 3.6, 10.6, 0))
        m.mirror_group('aile')
        box(m, a, s, 3.5, 2.6, -2.6, 0.9, 8.4, 5.6, 'v_plume')
        for i in range(4):
            box(m, a, s, 3.6, 0.6 - i * 0.3, -2.2 + i * 1.3, 0.6, 2.6, 1.2, 'v_cape')   # remiges sombres
        m.mirror_group(None)
    # pattes emplumees, serres noires
    for s in (1, -1):
        p = 'patte_' + cote(s)
        m.bone(p, c, P(s, 1.6, 3.0, -0.6))
        m.mirror_group('patte')
        box(m, p, s, 0.8, 0.6, -1.4, 1.8, 2.6, 1.8, 'v_duvet')
        for k in range(3):
            m.horn(p, P(s, 1.1 + k * 0.5, 0.6, -1.4), [s * (k - 1) * 0.3, -0.3, -1], 1.6, 0.5, 'v_claw', parts=2)
        m.horn(p, P(s, 1.7, 0.6, 0.3), [0, -0.3, 1], 1.2, 0.45, 'v_claw', parts=2)
        m.mirror_group(None)
    return chanfrein(m, seuil=2.4, sauf=MV.VIVES)
