"""Scorpion geant : la monture du clan des fennecs.

Deux souches : le scorpion d'os (carapace blanchie, fissuree, yeux d'ame bleus) des terres squelettes,
et le scorpion de braise (chitine noire calcinee, fissures et dard incandescents) des terres de feu.
Carapace en plaques qui se chevauchent (chaque tergite est incline), queue en anneaux qui s'affinent,
pinces massives a doigt mobile, huit pattes articulees.
Sauvage il est nu : la selle et les sacoches sont dans un modele a part (GeckoLib ne cache pas les os en jeu).
Unites : pixels, sol a y = 0, l'avant vers -Z. Siege : y = SIEGE_Y, z = SIEGE_Z.
"""
import math
import commun  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame

SIEGE_Y = 14.0
SIEGE_Z = -4.0
SOUCHES = ['os', 'braise', 'sable', 'nuit']


def cote(s):
    return 'l' if s > 0 else 'r'


def scorpion(m, selle=False):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 10, 0])
    c = 'corps'
    # ---------------------------------------------------------------- cephalothorax (bouclier avant, qui s'abaisse vers la bouche)
    m.cube(c, [-6.8, 8.0, -14.0], [13.6, 5.0, 11.0], 's_shell')
    lame(m, c, [0, 8.4, -14.0], 10.4, 4.2, 4.4, 's_shell', rot=(0, 0, 0))
    m.cube(c, [-5.0, 8.2, -17.6], [10.0, 3.6, 3.8], 's_shell', pivot=[0, 12, -14], rotation=[16, 0, 0])
    m.cube(c, [-1.2, 12.6, -13.0], [2.4, 1.0, 9.0], 's_shell_dark')          # crete mediane
    m.cube(c, [-6.0, 7.2, -14.0], [12.0, 1.2, 10.4], 's_belly')
    # yeux : deux grands sur un tubercule, trois petits de chaque cote
    m.cube(c, [-1.6, 13.0, -12.4], [3.2, 1.2, 2.4], 's_shell_dark')
    for s in (1, -1):
        box(m, c, s, 0.3, 13.6, -12.6, 1.1, 1.0, 1.0, 's_eye')
        for k in range(3):
            box(m, c, s, 4.6 - k * 0.3, 11.6 - k * 0.3, -16.4 + k * 0.9, 0.8, 0.7, 0.7, 's_eye')
    # cheliceres (petites pinces de la bouche)
    for s in (1, -1):
        m.horn(c, P(s, 1.4, 9.8, -18.2), [s * 0.2, -0.3, -1], 2.6, 1.4, 's_sting', bend=(s * -0.2, -0.1, 0), parts=2)
    # ---------------------------------------------------------------- mesosoma : sept tergites inclines qui se chevauchent
    larg = [14.0, 15.0, 15.6, 15.4, 14.4, 12.6, 10.4]
    for k, w in enumerate(larg):
        z = -4.2 + k * 2.7
        hh = 5.0 - k * 0.25
        m.cube(c, [-w / 2, 8.0 + k * 0.15, z], [w, hh, 3.4], 's_shell', pivot=[0, 8.0, z], rotation=[-7, 0, 0])
        m.cube(c, [-w / 2 + 1.0, 7.0 + k * 0.1, z], [w - 2.0, 1.4, 3.0], 's_belly')
        m.cube(c, [-0.9, 12.6 + k * 0.05, z + 0.4], [1.8, 0.8, 2.4], 's_shell_dark', pivot=[0, 8.0, z], rotation=[-7, 0, 0])
        for s in (1, -1):
            box(m, c, s, w / 2 - 0.4, 9.0, z + 0.4, 0.8, 2.0, 2.4, 's_joint')       # membrane des flancs
    # ---------------------------------------------------------------- jonction abdomen -> queue : deux anneaux qui s'affinent et remontent
    for k, (w, hh, rx) in enumerate(((9.6, 4.8, -12), (7.4, 4.4, -24), (6.0, 4.4, -34))):
        z = 14.4 + k * 2.4
        y = 8.4 + k * 0.9
        m.cube(c, [-w / 2, y, z], [w, hh, 3.4], 's_shell', pivot=[0, y, z], rotation=[rx, 0, 0])
        m.cube(c, [-w / 2 + 0.6, y - 0.6, z + 0.2], [w - 1.2, 1.0, 3.0], 's_belly', pivot=[0, y, z], rotation=[rx, 0, 0])
        m.cube(c, [-0.8, y + hh - 0.3, z + 0.4], [1.6, 0.7, 2.6], 's_shell_dark', pivot=[0, y, z], rotation=[rx, 0, 0])
    # ---------------------------------------------------------------- queue (metasoma) : cinq anneaux qui montent en arc, puis le dard
    par, z0, y0 = c, 21.0, 11.0
    secs = [(5.4, 6.2), (5.0, 5.8), (4.6, 5.6), (4.4, 5.6), (4.2, 6.0)]
    rots = [-42, -38, -40, -38, -34]
    for k, ((w, L), r) in enumerate(zip(secs, rots)):
        nom = 'queue%d' % (k + 1)
        m.bone(nom, par, [0, y0, z0 - 1.0], [r, 0, 0])
        m.cube(nom, [-w / 2, y0 - w * 0.45, z0 - 1.0], [w, w * 0.9, L], 's_shell')
        m.cube(nom, [-w / 2 + 0.6, y0 - w * 0.45 - 0.3, z0 - 0.6], [w - 1.2, 0.6, L - 0.8], 's_belly')
        for s in (1, -1):
            box(m, nom, s, w / 2 - 1.6, y0 + w * 0.45 - 0.2, z0 - 0.6, 0.8, 0.8, L - 0.6, 's_shell_dark')  # carenes
        m.cube(nom, [-w / 2 + 0.4, y0 - w * 0.4, z0 + L - 1.6], [w - 0.8, w * 0.8, 1.0], 's_joint')
        par, z0 = nom, z0 + L - 1.0
    m.bone('dard', par, [0, y0, z0 - 0.6], [-30, 0, 0])
    m.cube('dard', [-2.3, y0 - 2.0, z0 - 0.6], [4.6, 4.2, 5.0], 's_shell')           # vesicule a venin
    m.cube('dard', [-1.8, y0 - 2.4, z0 + 0.2], [3.6, 1.0, 3.6], 's_belly')
    m.horn('dard', [0, y0 - 0.4, z0 + 4.2], [0, -0.5, 1], 6.0, 2.0, 's_dard', bend=(0, -0.45, -0.25), parts=4)
    # ---------------------------------------------------------------- pinces (pedipalpes)
    for s in (1, -1):
        bras, main, doigt = 'pince_' + cote(s), 'chela_' + cote(s), 'doigt_' + cote(s)
        m.bone(bras, c, P(s, 5.0, 10.0, -15.0), [0, s * 30, 0])
        _, coude = m.segment(bras, P(s, 5.0, 10.0, -15.0), [s * 1, 0.25, -0.3], 6.4, 2.6, 2.4, 's_shell')
        _, poignet = m.segment(bras, coude, [s * 0.15, 0.1, -1], 5.6, 2.8, 2.6, 's_shell')
        m.bone(main, bras, poignet, [0, s * -38, 0])
        x, y, z = poignet
        m.cube(main, [x - 2.6, y - 2.0, z - 6.6], [5.2, 4.4, 7.0], 's_shell')        # « main » renflee
        m.cube(main, [x - 2.0, y + 2.2, z - 5.8], [4.0, 0.7, 5.4], 's_shell_dark')
        m.horn(main, [x + s * 1.2, y + 0.2, z - 6.4], [s * -0.1, 0, -1], 6.6, 2.2, 's_shell', bend=(s * -0.12, 0, 0), parts=4)
        m.bone(doigt, main, [x - s * 1.2, y + 0.2, z - 6.0], [0, s * 14, 0])
        m.horn(doigt, [x - s * 1.2, y + 0.2, z - 6.0], [s * 0.15, 0, -1], 6.2, 2.0, 's_shell', bend=(s * 0.15, 0, 0), parts=4)
        # dents sur le bord interieur
        for k in range(3):
            box(m, main, s, -1.4 * s * s - 0.2, y - 0.2, z - 8.4 - k * 1.4, 0.6, 0.8, 0.6, 's_bone') if False else None
    # ---------------------------------------------------------------- huit pattes
    for i, (z, yaw) in enumerate(((-11.5, -38), (-8.0, -14), (-4.5, 12), (-1.0, 36))):
        for s in (1, -1):
            f, t = 'patte%d_%s' % (i + 1, cote(s)), 'pattebas%d_%s' % (i + 1, cote(s))
            a = math.radians(yaw)
            dx, dz = math.cos(a), math.sin(a)
            hanche = P(s, 6.0, 9.6, z)
            m.bone(f, c, hanche)
            _, genou = m.segment(f, hanche, [s * dx, 0.5, dz], 7.6, 2.4, 2.2, 's_shell')
            m.bone(t, f, genou)
            _, cheville = m.segment(t, genou, [s * dx * 0.7, -1.0, dz * 0.7], 7.0, 1.9, 1.7, 's_shell')
            _, bout = m.segment(t, cheville, [s * dx * 0.9, -1.0, dz * 0.9], 3.6, 1.3, 1.2, 's_joint')
            m.horn(t, bout, [s * dx * 0.5, -1, dz * 0.5], 1.8, 0.9, 's_sting', parts=1)
    if selle:
        harnais(m, selle)
    return m


def harnais(m, niveau):
    """niveau 1 : selle de monte ; 2 : selle + sacoches, cage de capture et tapis."""
    m.bone('selle', 'corps', [0, 13.5, SIEGE_Z])
    s_ = 'selle'
    z0 = SIEGE_Z
    m.cube(s_, [-4.2, 13.2, z0 - 4.4], [8.4, 1.6, 8.8], 's_cloth')                   # tapis brode
    m.cube(s_, [-3.4, 14.6, z0 - 3.6], [6.8, 1.4, 7.0], 's_leather')                 # siege
    lame(m, s_, [0, 15.6, z0 + 3.2], 5.4, 2.6, 1.2, 's_leather', rot=(-14, 0, 0))   # troussequin
    m.horn(s_, [0, 15.6, z0 - 3.4], [0, 1, -0.3], 3.0, 1.4, 's_bone', bend=(0, -0.2, -0.3), parts=3)   # pommeau en corne
    for s in (1, -1):
        lame(m, s_, P(s, 4.4, 8.8, z0), 4.6, 5.0, 0.4, 's_cloth', rot=(0, 90, s * 6))   # pans du tapis
        box(m, s_, s, 4.2, 9.6, z0 - 0.6, 0.5, 4.6, 1.2, 's_strap')                       # sangle
        box(m, s_, s, 4.3, 9.0, z0 - 1.4, 1.0, 0.6, 2.8, 's_iron')                        # etrier
        box(m, s_, s, 4.0, 12.4, z0 + 3.6, 1.0, 1.0, 1.0, 's_brass')
    if niveau >= 2:
        for s in (1, -1):
            box(m, s_, s, 6.6, 9.4, z0 + 4.4, 2.4, 4.0, 5.0, 's_leather')                # sacoches
            box(m, s_, s, 6.5, 12.8, z0 + 4.2, 2.6, 0.8, 5.4, 's_strap')
        # cage de capture sanglee derriere la selle
        zc = z0 + 6.2
        m.cube(s_, [-3.6, 13.8, zc], [7.2, 0.8, 6.0], 's_wood')
        m.cube(s_, [-3.6, 20.4, zc], [7.2, 0.8, 6.0], 's_wood')
        for x in (-3.4, -1.7, 0, 1.7, 3.4):
            for z in (zc + 0.2, zc + 5.4):
                m.cube(s_, [x - 0.2, 14.6, z], [0.4, 5.8, 0.4], 's_bone')
        m.segment(s_, [-4.0, 16.0, zc + 3.0], [1, 0, 0], 8.0, 0.4, 0.4, 's_strap')


def build(selle=False):
    m = Model('scorpion_fennec')
    scorpion(m, selle)
    chanfrein(m, seuil=1.8, frac=0.22, maxi=1.4)
    # tout descend de 3 px : le scorpion est bas sur pattes
    for b in m.bones:
        b.pivot[1] -= 3
        for cu in b.cubes:
            cu.origin[1] -= 3
            if cu.pivot:
                cu.pivot = [cu.pivot[0], cu.pivot[1] - 3, cu.pivot[2]]
    return m
