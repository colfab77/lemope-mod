"""Biche des Sylves : la monture des elfes.

Fine et haute sur pattes, long cou dresse, petite tete aux grands yeux et aux grandes oreilles,
queue courte au revers blanc, quelques taches claires de faon sur le dos (la marque des biches de la Sylve).
Memes noms d'os que le smilodon des kobolds (elle partage ses animations, plus legeres).
Trois modeles (meme texture) : sauvage, selle elfique (tapis de feuilles, bride fleurie),
caparacon (+ sacoches : le coffre du joueur), avec une guirlande de feuilles et des lanternes-fleurs.
Unites : pixels, sol a y = 0, l'avant vers -Z.
"""
import copy
import math
import chemins  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame, fuseau, ovoide

SIEGE_Y = 30.0   # dessus de la selle (px)
SIEGE_Z = -1.0


def cote(s):
    return 'l' if s > 0 else 'r'


def bete(m):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 24, 0])
    c = 'corps'
    # ---------------------------------------------------------------- tronc fin, poitrail un peu plus haut que la croupe
    ovoide(m, c, [0, 25.0, -11.0], [0, 24.4, 11.0], 4.3, 'f_fur', n=6, ep=1.15, oeuf=-0.15, bouts=0.55)
    ovoide(m, c, [0, 21.4, -8.0], [0, 21.0, 7.0], 3.2, 'f_fur_light', n=4, ep=0.7)               # ventre clair
    m.segment(c, [0, 29.4, -9.0], [0, -0.03, 1], 19.0, 3.0, 0.8, 'f_fur_dark')                   # raie du dos
    # taches de faon sur le dos et les flancs
    for i in range(7):
        for s in (1, -1):
            z = -6.0 + i * 2.6 + (0.9 if s > 0 else 0)
            y = 28.4 - (i % 2) * 1.4
            box(m, c, s, 2.4 + (i % 2) * 0.9, y, z, 0.8, 0.7, 0.9, 'f_mark')
    # ---------------------------------------------------------------- long cou dresse
    m.bone('cou', c, [0, 27.0, -10.0])
    fuseau(m, 'cou', [0, 25.4, -9.6], [0, 36.6, -15.0], 3.0, 2.0, 'f_fur', n=4, ep=1.3)
    fuseau(m, 'cou', [0, 25.0, -11.4], [0, 33.6, -15.6], 1.8, 1.2, 'f_fur_light', n=3, ep=0.8)  # gorge claire
    # ---------------------------------------------------------------- petite tete fine
    m.bone('tete', 'cou', [0, 36.4, -15.0])
    h = 'tete'
    ovoide(m, h, [0, 37.6, -14.0], [0, 36.4, -19.4], 2.5, 'f_fur', n=3, ep=0.95, oeuf=-0.3, bouts=0.6)
    fuseau(m, h, [0, 36.6, -18.6], [0, 35.6, -22.4], 2.6, 1.6, 'f_fur', n=2, ep=0.9)          # chanfrein
    m.cube(h, [-0.9, 35.3, -22.9], [1.8, 1.3, 0.8], 'f_nose')
    m.cube(h, [-1.0, 34.6, -21.6], [2.0, 0.8, 1.8], 'f_fur_light')                              # menton
    for s in (1, -1):
        m.mirror_group('oeil')
        box(m, h, s, 1.75, 37.0, -18.0, 0.3, 1.2, 1.5, 'f_eye')
        box(m, h, s, 1.7, 36.7, -18.3, 0.3, 0.4, 2.0, 'f_fur_light')                            # cernes clairs
        m.mirror_group(None)
    m.bone('machoire', h, [0, 35.4, -17.0])
    m.cube('machoire', [-0.8, 34.8, -21.4], [1.6, 0.6, 4.0], 'f_fur_light')
    # grandes oreilles en cornet, de cote
    for s in (1, -1):
        o = 'oreille_' + cote(s)
        px, py, pz = P(s, 1.8, 39.2, -14.4)
        m.bone(o, h, [px, py, pz], [-10, 0, s * -55])
        m.mirror_group('oreille')
        m.cube(o, [px - 1.0, py - 0.2, pz - 0.3], [2.0, 4.0, 0.6], 'c_ear')
        m.mirror_group(None)
    # ---------------------------------------------------------------- pattes avant longues et fines
    for s in (1, -1):
        e, a, mn = 'epaule_' + cote(s), 'avpatte_' + cote(s), 'main_' + cote(s)
        m.bone(e, c, P(s, 3.0, 24.0, -8.5))
        ovoide(m, e, P(s, 3.0, 27.0, -8.6), P(s, 3.2, 13.0, -8.4), 2.4, 'f_fur', n=3, ep=1.2, bouts=0.5)
        m.bone(a, e, P(s, 3.2, 13.0, -8.4))
        fuseau(m, a, P(s, 3.2, 13.4, -8.4), P(s, 3.2, 2.0, -8.6), 1.4, 1.0, 'f_fur', n=2, ep=1.0)
        m.bone(mn, a, P(s, 3.2, 2.0, -8.6))
        box(m, mn, s, 2.4, 0.0, -9.6, 1.6, 2.2, 1.9, 'f_tip')                                     # sabot fendu
        box(m, mn, s, 2.45, 2.0, -9.2, 1.5, 0.7, 1.4, 'f_fur_light')
    # ---------------------------------------------------------------- pattes arriere : cuisse ronde, jarret haut
    for s in (1, -1):
        cu, ti, pi = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(cu, c, P(s, 3.0, 24.0, 8.0))
        ovoide(m, cu, P(s, 3.0, 27.0, 8.6), P(s, 3.2, 14.0, 7.2), 3.2, 'f_fur', n=4, ep=1.1, oeuf=-0.3, bouts=0.55)
        m.bone(ti, cu, P(s, 3.2, 14.0, 7.2))
        fuseau(m, ti, P(s, 3.2, 14.4, 7.0), P(s, 3.2, 9.0, 10.4), 1.8, 1.2, 'f_fur', n=2, ep=1.0)
        m.bone(pi, ti, P(s, 3.2, 9.0, 10.4))
        fuseau(m, pi, P(s, 3.2, 9.4, 10.4), P(s, 3.2, 2.0, 9.6), 1.2, 1.0, 'f_fur', n=2, ep=1.0)
        box(m, pi, s, 2.4, 0.0, 8.6, 1.6, 2.2, 1.9, 'f_tip')
    # ---------------------------------------------------------------- queue courte, revers blanc
    m.bone('queue1', c, [0, 27.4, 11.2])
    fuseau(m, 'queue1', [0, 27.6, 11.0], [0, 25.4, 14.0], 1.8, 1.2, 'f_fur', n=2, ep=0.6)
    m.cube('queue1', [-0.8, 24.6, 11.6], [1.6, 2.4, 1.0], 'f_fur_light', pivot=[0, 27, 11.6], rotation=[30, 0, 0])
    m.bone('queue2', 'queue1', [0, 25.4, 14.0])
    m.cube('queue2', [-0.5, 24.6, 13.6], [1.0, 1.0, 1.2], 'f_fur_light')


def selle(m):
    m.bone('selle', 'corps', [0, SIEGE_Y, SIEGE_Z])
    s_ = 'selle'
    z0, y0 = SIEGE_Z, SIEGE_Y - 1.4
    # tapis de feuilles sous une selle souple de cuir clair, troussequin en bois vivant
    m.cube(s_, [-5.6, y0 - 0.6, z0 - 5.0], [11.2, 1.0, 10.0], 'e_cloth2')
    for s in (1, -1):
        for i in range(4):
            lame(m, s_, P(s, 5.4, y0 - 0.2, z0 - 4.0 + i * 2.6), 2.4, 4.6, 0.3, 'e_leaf', rot=(180, 0, s * -18))
    m.cube(s_, [-3.4, y0 + 0.4, z0 - 3.4], [6.8, 1.0, 6.8], 'f_leather')
    lame(m, s_, [0, y0 + 1.2, z0 + 3.0], 5.4, 2.0, 0.8, 'e_vwood', rot=(-18, 0, 0))
    m.horn(s_, [0, y0 + 1.2, z0 - 3.2], [0, 1, -0.5], 2.6, 1.0, 'e_vwood', bend=(0, -0.3, -0.2), parts=3)
    for s in (1, -1):
        box(m, s_, s, 5.0, 17.4, z0 - 0.6, 0.4, 11.0, 1.2, 'f_strap', pivot=P(s, 5.2, 28.0, z0), rotation=[0, 0, s * -6])
        box(m, s_, s, 5.6, 17.0, z0 - 1.2, 0.8, 0.5, 2.4, 'c_trim')                              # etrier d'or
    # bride fleurie : licol fin, petites fleurs, renes
    m.cube(s_, [-1.6, 36.4, -21.0], [3.2, 0.4, 0.5], 'f_strap')
    for s in (1, -1):
        box(m, s_, s, 1.4, 35.0, -21.0, 0.4, 2.0, 0.5, 'f_strap')
        box(m, s_, s, 1.55, 37.6, -17.0, 0.6, 0.8, 0.8, 'e_flower')
        m.segment(s_, P(s, 1.6, 35.6, -20.6), [s * 0.08, -0.25, 1], 20.0, 0.25, 0.25, 'f_strap')


def caparacon(m):
    """Caparacon des cavaliers elfes (+ sacoches : le joueur y met un coffre)."""
    s_ = 'selle'
    z0 = SIEGE_Z
    for s in (1, -1):
        # pans d'etoffe brodee sur les flancs, bordes de feuilles
        box(m, s_, s, 5.2, 18.6, -9.0, 0.4, 8.6, 18.0, 'e_cloth', pivot=P(s, 5.4, 28, 0), rotation=[0, 0, s * -8])
        # sacoches de cuir
        box(m, s_, s, 5.0, 23.0, z0 + 4.6, 2.2, 3.8, 4.0, 'f_leather')
        box(m, s_, s, 5.1, 26.4, z0 + 4.4, 2.2, 0.5, 4.4, 'e_vwood')
        # lanterne-fleur pendue a la selle
        box(m, s_, s, 5.8, 24.0, z0 - 4.2, 0.9, 1.4, 0.9, 'e_bloom')
    # guirlande de feuilles autour du poitrail
    m.bone('armure_cou', 'cou', [0, 27.0, -11.0])
    for i in range(7):
        a = -70 + i * 23
        x = math.sin(math.radians(a)) * 3.3
        lame(m, 'armure_cou', [x, 26.4 - abs(x) * 0.3, -12.6 + abs(x) * 0.4], 1.6, 2.8, 0.3, 'e_leaf' if i % 2 else 'e_leaf2', rot=(170, 0, -a * 0.6))
    # tetiere : frontal d'argent en feuille et petite gemme
    m.bone('armure_tete', 'tete', [0, 37.0, -18.0])
    m.cube('armure_tete', [-1.1, 37.4, -21.2], [2.2, 0.4, 4.4], 'c_metal', pivot=[0, 37.4, -19], rotation=[-12, 0, 0])
    m.cube('armure_tete', [-0.4, 37.8, -19.0], [0.8, 0.8, 0.5], 'c_gem')


def build(niveau=0):
    m = Model('biche_sylve')
    bete(m)
    if niveau >= 1:
        selle(m)
    if niveau >= 2:
        caparacon(m)
    chanfrein(m, seuil=1.6, frac=0.22, maxi=1.0, sauf=('f_eye', 'f_nose', 'c_ear', 'f_mark', 'e_leaf', 'e_leaf2', 'e_flower', 'e_bloom', 'c_gem'))
    return m


def tailler(full, partiel):
    """Copie du modele complet ou chaque os garde seulement les cubes du modele partiel (meme texture)."""
    m = copy.deepcopy(full)
    noms = {b.name: b for b in partiel.bones}
    m.bones = [b for b in m.bones if b.name in noms]
    for b in m.bones:
        b.cubes = b.cubes[:len(noms[b.name].cubes)]
    m.by_name = {b.name: b for b in m.bones}
    return m
