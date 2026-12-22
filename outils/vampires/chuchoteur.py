"""Le Chuchoteur des Ombres : le grand-duc geant de Lilispera, monture de la cour (on le selle et on le monte).
D'apres le dessin (roman_brunelia/Chuchoteur des Ombres.png) : plumage violet sombre en ecailles tachees de noir,
disque facial lilas cercle de noir, aigrettes, yeux pales qui luisent, collier-croissant de metal noir a pointes,
serres noires. Os : root, corps, tete, aile_l/r (+ remiges), queue, patte_l/r.
"""
import chemins_vampires  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein
from dragon import scale_bones
import matieres_vampires as MV

NOM = 'chuchoteur_ombres'
ECHELLE = 3.0      # monture : environ trois blocs de haut
PENCHE = -32        # corps penche en avant, comme un rapace pret a s'envoler : le dos porte la selle


def cote(s):
    return 'l' if s > 0 else 'r'


def build(selle_visible=True):
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 4, 0], [PENCHE, 0, 0])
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
    m.bone('tete', c, [0, 11.6, -0.2], [-PENCHE, 0, 0])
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
    # grandes ailes (deployees par l'animation) : couvertures violettes, longues remiges sombres au bout
    for s in (1, -1):
        a = 'aile_' + cote(s)
        m.bone(a, c, P(s, 3.6, 10.6, 0))
        m.mirror_group('aile')
        box(m, a, s, 3.5, 1.0, -2.6, 0.9, 10.0, 5.6, 'v_plume')
        box(m, a, s, 3.55, 5.0, -2.8, 0.8, 5.0, 6.0, 'v_duvet')                      # couvertures claires
        for i in range(5):
            box(m, a, s, 3.6, -4.4 + i * 0.35, -2.4 + i * 1.15, 0.6, 6.0, 1.1, 'v_cape')   # remiges sombres
        m.mirror_group(None)
    # pattes emplumees, serres noires
    for s in (1, -1):
        p = 'patte_' + cote(s)
        m.bone(p, c, P(s, 1.6, 3.0, -0.6), [-PENCHE, 0, 0])
        m.mirror_group('patte')
        box(m, p, s, 0.8, 0.6, -1.4, 1.8, 2.6, 1.8, 'v_duvet')
        for k in range(3):
            m.horn(p, P(s, 1.1 + k * 0.5, 0.6, -1.4), [s * (k - 1) * 0.3, -0.3, -1], 1.6, 0.5, 'v_claw', parts=2)
        m.horn(p, P(s, 1.7, 0.6, 0.3), [0, -0.3, 1], 1.2, 0.45, 'v_claw', parts=2)
        m.mirror_group(None)
    if selle_visible:
        selle(m)
    m = chanfrein(m, seuil=2.4, sauf=MV.VIVES)
    scale_bones(m, [b.name for b in m.bones], [0, 0, 0], ECHELLE)
    return m


def selle(m):
    """Petite selle de cuir noir et argent, a la taille du cavalier : un tapis colle au dos, et un siege pose a plat quand
    l'oiseau se penche pour porter (DragonLegendeRendu l'incline alors de 0,9 fois PENCHE en plus)."""
    m.bone('selle', 'corps', [0, 7, 3.2])
    t = 'selle'
    m.cube(t, [-2.5, 4.2, 3.1], [5.0, 5.4, 0.35], 'v_cuir')                       # tapis sur les plumes
    m.cube(t, [-2.7, 9.3, 3.0], [5.4, 0.5, 0.55], 'v_metal')
    m.cube(t, [-2.7, 4.0, 3.0], [5.4, 0.5, 0.55], 'v_metal')
    m.bone('siege', t, [0, 7, 3.2], [61, 0, 0])
    b = 'siege'
    m.cube(b, [-1.3, 6.4, -1.5], [2.6, 1.7, 3.0], 'v_cuir')                       # coussin
    m.cube(b, [-1.0, 5.6, 0.2], [2.0, 1.2, 1.7], 'v_cuir')
    m.cube(b, [-1.3, 8.0, 1.3], [2.6, 1.0, 0.45], 'v_cuir', pivot=[0, 8, 1.4], rotation=[14, 0, 0])      # troussequin
    m.cube(b, [-0.35, 8.0, -1.6], [0.7, 0.9, 0.45], 'v_metal')                     # pommeau
    for s in (1, -1):
        m.mirror_group('selle')
        m.horn(b, P(s, 1.1, 8.8, 1.7), [s * 0.4, 1, 0.4], 0.8, 0.35, 'v_metal', parts=2)
        box(m, b, s, 1.25, 7.0, -0.6, 1.5, 0.25, 1.3, 'v_cuir')                    # quartier
        box(m, b, s, 2.7, 5.2, -0.3, 0.25, 2.0, 0.45, 'v_cuir')                    # etriviere
        box(m, b, s, 2.5, 4.9, -0.45, 0.8, 0.3, 0.8, 'v_metal')                    # etrier
        box(m, t, s, 3.55, 7.8, -2.8, 0.3, 0.6, 6.1, 'v_cuir')                     # sangle
        m.mirror_group(None)
