"""Char a voile des pirates des sables : le meme engin, rafistole et herisse, pour la chasse aux voyageurs.

Sur le char de base (char.py) : faux recourbees aux moyeux des grandes roues (elles tournent avec), eperon de
cotes d'os et crane de bete a la proue, pointes le long des flancs, trophees et grelots pendus a la bome,
totem de cranes et pavillon noir au sommet du mat, et un grand crane peint en travers de la voile.
Deux configurations : pillard (un pilote) et baliste (deuxieme siege, baliste a harpon geant, butin et cage).
Unites : pixels, sol a y = 0, l'avant vers -Z.
"""
import commun  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame
import char as base

SIEGE_Y = base.SIEGE_Y
SIEGE_Z = base.SIEGE_Z
SKINS = ['noire', 'sang', 'rouille', 'os_sale']


def faux(m, roue, s, cx, cy, cz):
    """Deux faux recourbees qui sortent du moyeu, vers l'exterieur : elles tournent avec la roue."""
    for sens in (1, -1):
        _, p = m.segment(roue, [cx + s * 1.6, cy, cz], [s * 1.0, 0.15 * sens, 0.05], 3.2, 1.0, 1.0, 'p_iron')
        _, q = m.segment(roue, p, [s * 0.5, 0.75 * sens, -0.2], 4.6, 0.3, 1.8, 'p_blade')
        m.horn(roue, q, [s * 0.1, 0.3 * sens, -1], 3.6, 1.2, 'p_blade', bend=(0, -0.2 * sens, 0.1), parts=2)


def pirate(m, niveau=1, x0=0.0):
    base.char(m, 1, x0)
    c = 'chassis'
    # ---------------------------------------------------------------- faux aux roues
    for s in (1, -1):
        faux(m, 'roue_' + ('l' if s > 0 else 'r'), s, s * 17.0, 6.0, 8.0)
    # ---------------------------------------------------------------- eperon et crane de bete a la proue
    for s in (1, -1):
        m.horn(c, P(s, 1.4, 6.0, -23.0), [s * 0.35, -0.1, -1], 9.0, 1.6, 's_bone', bend=(s * 0.1, 0.1, 0), parts=3)
    m.cube(c, [-2.6, 9.4, -26.6], [5.2, 3.6, 4.4], 's_bone')                                          # crane
    m.cube(c, [-2.0, 8.2, -29.4], [4.0, 2.0, 3.2], 's_bone')                                          # museau
    for s in (1, -1):
        box(m, c, s, 0.6, 10.6, -26.8, 1.4, 1.2, 0.3, 'p_ember')                                       # orbites qui luisent
        m.horn(c, P(s, 2.2, 12.4, -25.0), [s * 0.8, 0.5, 0.3], 6.0, 1.4, 's_bone', bend=(0, 0.25, 0.1), parts=3)
    for k in range(3):
        m.cube(c, [-1.6 + k * 1.2, 7.8, -29.2], [0.4, 0.9, 0.4], 's_bone')                           # crocs
    # ---------------------------------------------------------------- pointes le long des flancs, bouclier cloue
    for s in (1, -1):
        for k in range(4):
            m.horn(c, P(s, 4.8, 8.6, -14.0 + k * 4.4), [s, 0.25, -0.2], 3.2, 1.0, 'p_iron', parts=2)
        box(m, c, s, 5.0, 8.6, 1.0, 0.6, 4.4, 4.4, 's_wood')
        box(m, c, s, 5.3, 10.4, 2.8, 0.4, 0.8, 0.8, 'p_iron')
    # ---------------------------------------------------------------- trophees et grelots pendus a la bome
    for z, ll in ((-1.0, 5.0), (4.0, 7.0), (9.0, 4.0), (14.0, 6.0)):
        m.segment('voile', [0, 13.6, z], [0, -1, 0], ll, 0.2, 0.2, 'c_rope')
        if z in (4.0, 14.0):
            m.cube('voile', [-1.0, 13.6 - ll - 1.8, z - 1.0], [2.0, 1.8, 2.0], 's_bone')                # petit crane
            m.cube('voile', [-0.4, 13.6 - ll - 1.0, z - 1.05], [0.8, 0.4, 0.1], 'p_ember')
        else:
            m.cube('voile', [-0.7, 13.6 - ll - 1.2, z - 0.7], [1.4, 1.2, 1.4], 's_brass')               # grelot
    # ---------------------------------------------------------------- grand crane peint en travers de la voile
    m.cube('voile', [-0.6, 20.0, -2.0], [1.2, 15.0, 15.0], 'p_crane')
    # ---------------------------------------------------------------- totem et pavillon noir en haut du mat
    m.cube('mat', [-1.4, 60.4, -7.4], [2.8, 2.6, 2.8], 's_bone')
    for s in (1, -1):
        m.segment('mat', P(s, 0, 61.6, -6.0), [s * 1, 0.9, 0], 4.0, 0.7, 0.7, 's_bone')                # os croises
    m.cube('mat', [-0.15, 50.0, -5.0], [0.3, 10.0, 12.0], 'p_flag')
    # ---------------------------------------------------------------- baliste et butin (deuxieme siege)
    if niveau >= 2:
        z1 = base.PASSAGER_Z
        m.cube(c, [-3.4, 8.6, z1 - 2.4], [6.8, 1.4, 5.6], 's_leather')
        lame(m, c, [0, 9.8, z1 + 3.0], 6.4, 3.4, 1.0, 's_leather', rot=(-14, 0, 0))
        m.bone('baliste', c, [0, 9.0, z1 + 5.5])
        b = 'baliste'
        m.segment(b, [0, 9.0, z1 + 5.5], [0, 1, 0], 7.0, 1.4, 1.4, 's_wood')                          # pied
        m.segment(b, [0, 16.4, z1 + 9.0], [0, 0.12, -1], 14.0, 1.4, 1.2, 's_wood')                    # fut
        for s in (1, -1):                                                                              # arc en cotes d'os
            m.horn(b, P(s, 0.6, 16.6, z1 - 3.0), [s * 1, 0.05, 0.35], 7.0, 1.2, 's_bone', bend=(0, 0, 0.25), parts=3)
            m.segment(b, P(s, 6.2, 16.8, z1 + 0.2), [-s * 1, 0, 0.75], 7.2, 0.2, 0.2, 'c_rope')
        m.segment(b, [0, 17.6, z1 + 8.0], [0, 0.12, -1], 18.0, 0.6, 0.6, 's_wood')                    # harpon
        m.horn(b, [0, 19.8, z1 - 10.0], [0, 0.12, -1], 3.6, 1.6, 'p_blade', parts=2)
        for s in (1, -1):
            m.horn(b, P(s, 0.3, 19.6, z1 - 9.0), [s * 0.7, -0.1, 0.8], 1.8, 0.6, 'p_blade', parts=1)
        for k in range(3):
            m.cube(b, [-1.4 + k * 0.2, 15.0 - k * 0.5, z1 + 6.0], [2.8, 0.6, 2.4], 'c_rope')             # corde enroulee
        # butin : coffre ferre, sacs d'emeraudes, cage avec un prisonnier
        for s in (1, -1):
            box(m, c, s, 5.4, 8.0, 3.0, 5.0, 4.0, 5.0, 's_wood')
            box(m, c, s, 5.4, 10.6, 3.0, 5.0, 0.6, 5.0, 'p_iron')
            box(m, c, s, 6.6, 12.0, 4.2, 2.6, 2.4, 2.6, 's_leather')
            box(m, c, s, 7.4, 14.2, 5.0, 1.0, 0.6, 1.0, 'p_gem')
        for x in (-3.0, -1.0, 1.0, 3.0):
            m.cube(c, [x - 0.2, 8.6, 21.0], [0.4, 6.0, 0.4], 'p_iron')
        m.cube(c, [-3.4, 14.4, 17.0], [6.8, 0.6, 4.6], 'p_iron')
        m.cube(c, [-3.4, 8.2, 17.0], [6.8, 0.6, 4.6], 'p_iron')
        m.cube(c, [-1.4, 8.8, 18.0], [2.8, 3.0, 2.4], 's_cloth')
        m.cube(c, [-0.9, 11.0, 17.95], [0.4, 0.4, 0.1], 'p_ember')
        m.cube(c, [0.5, 11.0, 17.95], [0.4, 0.4, 0.1], 'p_ember')


def build(niveau=1, x0=0.0):
    m = Model('char_pirate')
    pirate(m, niveau, x0)
    chanfrein(m, seuil=1.8, frac=0.2, maxi=1.0)
    return m
