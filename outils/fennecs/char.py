"""Char a voile des dunes : vehicule des fennecs, en os et toile.

Quille en os d'une bete geante, essieu arriere et deux grandes roues a rayons en os, roue avant directrice,
mat, bome et grande voile triangulaire (la teinte de la voile change : 4 skins).
Deux modeles : simple (un siege) et cargo (deux sieges, caisses, jarres et ballots sanglés).
Unites : pixels, sol a y = 0, l'avant vers -Z.
"""
import math
import commun  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame

SIEGE_Y = 9.5
# poste de pilotage a l'arriere, pres des roues arriere (comme le premier char)
SIEGE_Z = 6.0
# siege a gauche ou a droite (choisi en jeu avec un baton) : ecart en pixels. En jeu, x > 0 du modele est a DROITE du char
# (constate en jeu) : gauche = -SIEGE_COTE. Garder en accord avec DesertBetes.CharAVoile.SIEGE_COTE.
SIEGE_COTE = 6.5
# deuxieme place (cargo, baliste des pirates) : derriere le pilote
PASSAGER_Z = 14.0
SKINS = ['garance', 'indigo', 'safran', 'os']


def roue(m, nom, parent, centre, R, larg):
    m.bone(nom, parent, centre)
    cx, cy, cz = centre
    n = 10
    corde = 2 * R * math.sin(math.pi / n) + 0.6
    for i in range(n):
        a = 2 * math.pi * (i + 0.5) / n
        py, pz = cy + math.sin(a) * R, cz + math.cos(a) * R
        m.cube(nom, [cx - larg / 2, py - 0.9, pz - corde / 2], [larg, 1.8, corde], 's_bone', pivot=[cx, py, pz],
               rotation=[-math.degrees(a) + 90, 0, 0])
    for i in range(5):
        a = 2 * math.pi * i / 5
        m.segment(nom, [cx, cy, cz], [0, math.sin(a), math.cos(a)], R - 0.6, 0.8, 0.8, 's_wood' if i % 2 else 's_bone')
    m.cube(nom, [cx - larg / 2 - 0.6, cy - 1.6, cz - 1.6], [larg + 1.2, 3.2, 3.2], 's_brass')


def char(m, niveau=1, x0=0.0):
    m.bone('root', None, [0, 0, 0])
    m.bone('chassis', 'root', [0, 7, 0])
    c = 'chassis'
    # ---------------------------------------------------------------- quille : une enorme cote d'os, et le plancher
    m.segment(c, [0, 6.6, -24.0], [0, 0.04, 1], 44.0, 3.4, 3.0, 's_bone')
    m.horn(c, [0, 7.4, -24.0], [0, 0.6, -1], 7.0, 3.0, 's_bone', bend=(0, 0.3, 0.2), parts=3)       # proue recourbee
    m.cube(c, [-4.6, 7.6, -2.0], [9.2, 1.0, 16.0], 's_wood')                                         # plancher
    for z in (-1.6, 3.0, 7.6, 12.2):
        m.cube(c, [-4.9, 7.4, z], [9.8, 1.4, 0.8], 's_strap')
    # essieu arriere (un os long) et entretoises
    m.segment(c, [-17.0, 6.0, 8.0], [1, 0, 0], 34.0, 2.6, 2.6, 's_bone')
    for s in (1, -1):
        m.segment(c, [0, 7.0, -10.0], [s * 1, -0.04, 1.0], 25.0, 1.6, 1.6, 's_wood')
        lame(m, c, P(s, 5.0, 8.4, 6.0), 0.6, 3.0, 12.0, 's_cloth', rot=(0, 0, s * -20))                # bords en toile
    # fourche de la roue avant
    m.bone('fourche', c, [0, 7.0, -21.0])
    for s in (1, -1):
        m.segment('fourche', P(s, 1.6, 8.0, -21.0), [0, -1, -0.2], 4.0, 0.8, 1.0, 's_iron')
    roue(m, 'roue_avant', 'fourche', [0, 4.6, -21.8], 4.4, 1.6)
    for s in (1, -1):
        roue(m, 'roue_' + ('l' if s > 0 else 'r'), c, P(s, 17.0, 6.0, 8.0), 6.0, 2.0)
    # ---------------------------------------------------------------- siege du pilote
    z0 = SIEGE_Z
    # le plancher deborde des deux cotes (postes a gauche et a droite), tenu par des jambes de force
    for sd in (1, -1):
        box(m, c, sd, 4.6, 7.6, z0 - 3.6, SIEGE_COTE + 3.8 - 4.6, 1.0, 7.4, 's_wood')
        for dz in (-3.0, 3.0):
            m.segment(c, [sd * 1.0, 6.6, z0 + dz], [sd, 0.35, 0], SIEGE_COTE + 2.0, 0.9, 0.9, 's_bone')
    # le siege, a la place choisie (x0) : memes cubes, seule la position change (meme texture)
    m.cube(c, [x0 - 3.4, 8.6, z0 - 3.0], [6.8, 1.4, 6.0], 's_leather')
    lame(m, c, [x0, 9.8, z0 + 3.0], 6.4, 4.0, 1.0, 's_leather', rot=(-14, 0, 0))
    m.segment(c, [x0, 10.0, z0 - 4.0], [-0.45 if x0 > 0 else 0.45 if x0 < 0 else 0, 0.5, -1], 9.0, 0.6, 0.6, 's_wood')  # barre (vers la fourche)
    # ---------------------------------------------------------------- mat, bome et voile
    m.bone('mat', c, [0, 8.0, -6.0])
    m.segment('mat', [0, 7.6, -6.0], [0, 1, 0.02], 52.0, 1.6, 1.6, 's_bone')
    m.cube('mat', [-1.2, 58.8, -7.2], [2.4, 1.4, 2.4], 's_brass')
    lame(m, 'mat', [0, 60.0, -6.0], 0.3, 3.0, 5.0, 'c_sail', rot=(0, 0, 0))                          # flamme en tete de mat
    m.bone('voile', 'mat', [0, 14.0, -5.6])
    m.segment('voile', [0, 14.0, -5.6], [0, -0.02, 1], 26.0, 1.2, 1.2, 's_wood')                    # bome
    # voile triangulaire en bandes, usee : bord libre dechiquete, bandes un peu de travers (la toile pend),
    # pieces rapiecees cousues par-dessus, ligatures de corde au mat ; la toile reste fine, de cote
    hb = 5.6
    usure = [0.0, -1.6, 0.8, -2.4, 0.4, -1.2, -0.6, 0.2]
    pente = [0, 1.2, -0.8, 1.6, -1.0, 0.6, 2.2, -1.4]
    for k in range(8):
        y = 15.0 + k * hb
        L = 25.0 * (1 - k / 8.4) + usure[k]
        m.cube('voile', [-0.25, y, -5.2], [0.5, hb + 0.2, L], 'c_sail', pivot=[0, y, -5.2], rotation=[pente[k], 0, 0])
    # pieces rapiecees (autre toile, cousue en relief des deux cotes)
    for (y, z, hh, ll) in ((19.0, 4.0, 4.6, 6.0), (31.5, -1.0, 3.6, 5.0), (40.0, 2.4, 3.0, 3.6)):
        m.cube('voile', [-0.45, y, z], [0.9, hh, ll], 'c_patch')
    # lambeaux qui pendent du bord libre
    for (y, z, ll) in ((16.0, 19.6, 4.0), (27.0, 13.8, 3.2), (38.5, 7.6, 2.6)):
        m.segment('voile', [0, y, z], [0, -1, 0.35], ll, 0.2, 1.4, 'c_sail')
    m.segment('voile', [0, 15.0, 19.4], [0, 1, -0.53], 47.0, 0.4, 0.4, 's_strap')                  # chute (bord libre)
    # ligatures de corde qui tiennent la voile au mat, et un hauban
    for k in range(6):
        m.cube('mat', [-1.0, 17.0 + k * 7.0, -6.8], [2.0, 0.8, 2.0], 'c_rope')
    m.segment('mat', [0, 56.0, -6.0], [0, -1, -0.62], 50.0, 0.3, 0.3, 'c_rope')
    if niveau >= 2:
        cargo(m)


def cargo(m):
    """Deuxieme siege, caisses et jarres sanglees sur l'arriere."""
    c = 'chassis'
    z1 = PASSAGER_Z
    m.cube(c, [-3.4, 8.6, z1 - 2.4], [6.8, 1.4, 5.6], 's_leather')
    lame(m, c, [0, 9.8, z1 + 3.0], 6.4, 3.4, 1.0, 's_leather', rot=(-14, 0, 0))
    for s in (1, -1):
        box(m, c, s, 6.0, 8.0, 4.0, 5.0, 4.6, 5.0, 's_wood')                                         # caisses
        box(m, c, s, 6.2, 12.6, 4.4, 4.6, 0.6, 4.2, 's_strap')
        box(m, c, s, 7.0, 8.0, 10.0, 3.0, 5.6, 3.0, 's_bone')                                         # jarre
        box(m, c, s, 7.5, 13.6, 10.5, 2.0, 1.2, 2.0, 's_bone')
        m.segment(c, P(s, 6.0, 9.6, 14.6), [s * 1, 0, 0], 5.4, 2.8, 2.8, 'c_canvas')                 # ballot roule
    m.cube(c, [-2.0, 8.6, 18.0], [4.0, 3.0, 4.0], 's_leather')


def build(niveau=1, x0=0.0):
    m = Model('char_a_voile')
    char(m, niveau, x0)
    chanfrein(m, seuil=1.8, frac=0.2, maxi=1.0)
    return m
