"""Le verrat monstre (v2) : la monture des Hures, plus bestiale que le sanglier de guerre de la v1.

Peau nue et marbree, enorme bosse d'epaules couverte de soies noires et d'une rangee de plaques d'os pointues,
tete massive et basse a la gueule ouverte pleine de dents, grandes defenses qui remontent en crochet,
deux cornes d'os sur le groin, petits yeux rouges, pattes avant plus hautes que l'arriere.

Trois configurations (meme texture) :
- '' : sauvage ;
- '_selle' : selle de guerre a pointes, frontal de fer, chaines et plaques de flanc ;
- '_selle_coffre' : en plus, barde lourde, coffres, collier a pointes et trophees de cranes sur des piques.
Unites : pixels (16 = un bloc), sol a y = 0, l'avant vers -Z.
"""
import math
import outils_porcins  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame, ovoide, fuseau

SIEGE_Y = 46.0
SIEGE_Z = 4.0


def cote(s):
    return 'l' if s > 0 else 'r'


def verrat(m, niveau=0):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 28, -4])
    c = 'corps'
    # ------------------------------------------------------------------ corps : avant enorme, arriere plus bas
    ovoide(m, c, [0, 30, -28], [0, 27, 22], 14.0, 'h_skin', n=6, ep=1.05, oeuf=-0.4, bouts=0.5)
    ovoide(m, c, [0, 39, -25], [0, 35, 4], 12.0, 'h_dark', n=4, ep=0.9, bouts=0.55)          # bosse
    ovoide(m, c, [0, 21, -20], [0, 21, 14], 8.6, 'h_belly', n=4, ep=0.5, bouts=0.5)
    ovoide(m, c, [0, 42, -24], [0, 38, -2], 9.0, 'f_fur_dark', n=3, ep=0.7, bouts=0.6)      # toison du garrot
    # creete de soies et plaques d'os pointues le long de l'echine
    for i in range(9):
        z = -30 + i * 5.0
        y = 48.0 - max(0, i - 2) * 1.8 - (2 - i) * 1.2 * (i < 2)
        lame(m, c, [0, y - 3.0, z], 2.4, max(3.0, 9.0 - abs(i - 2) * 0.9), 5.0, 'p_bristle', rot=(30, 0, 0))
        if i % 2 == 0 and i < 8:
            m.horn(c, [0, y - 1.0, z + 1.0], [0, 1, 0.5], 7.0 - i * 0.5, 3.0, 'f_bone', bend=(0, 0, 0.2), parts=3)
    # ------------------------------------------------------------------ pattes : avant hautes et epaisses
    for i, (z, y0, hx) in enumerate(((-17.0, 26.0, 9.0), (13.0, 23.0, 8.0))):
        for s in (1, -1):
            haut, bas = ('epaule_', 'avpatte_') if i == 0 else ('cuisse_', 'tibia_')
            hb, bb = haut + cote(s), bas + cote(s)
            m.bone(hb, c, P(s, hx, y0, z))
            m.bone(bb, hb, P(s, hx, 12.0, z))
            m.mirror_group('patte%d' % i)
            w1 = 10.0 if i == 0 else 9.0
            box(m, hb, s, hx - w1 / 2, 11.0, z - 5.0, w1, y0 - 8.0, 10.0, 'h_skin')
            box(m, bb, s, hx - 3.5, 3.0, z - 3.5, 7.0, 9.4, 7.0, 'h_skin')
            box(m, bb, s, hx - 4.0, 2.6, z - 4.0, 8.0, 3.0, 8.0, 'f_fur_dark')                # fanon
            for ddx in (-1.6, 1.6):
                box(m, bb, s, hx + ddx - 1.5, 0.0, z - 4.8, 3.0, 3.0, 5.6, 'p_hoof')
            box(m, bb, s, hx - 1.2, 1.4, z + 2.8, 2.4, 1.6, 1.6, 'p_hoof')                 # ergot
            m.mirror_group(None)
    # ------------------------------------------------------------------ tete massive, tres basse
    m.bone('cou', c, [0, 30, -30])
    ovoide(m, 'cou', [0, 31, -26], [0, 27, -37], 11.0, 'h_skin', n=3, ep=1.0, bouts=0.8)
    m.bone('tete', 'cou', [0, 27, -36], [12, 0, 0])
    h = 'tete'
    m.cube(h, [-8.0, 19.0, -47.0], [16.0, 14.0, 12.0], 'h_skin')                              # crane
    m.cube(h, [-7.0, 32.0, -46.0], [14.0, 2.0, 10.0], 'h_dark')
    m.cube(h, [-8.4, 29.0, -48.4], [16.8, 3.2, 2.4], 'h_dark')                               # arcade
    m.cube(h, [-6.2, 20.0, -56.0], [12.4, 10.6, 9.0], 'h_skin')                              # groin
    m.cube(h, [-5.2, 20.4, -60.0], [10.4, 8.6, 4.0], 'h_skin')
    m.cube(h, [-4.8, 28.4, -59.0], [9.6, 2.0, 11.0], 'h_dark')                               # rides
    m.cube(h, [-5.0, 20.6, -61.2], [10.0, 8.0, 1.4], 'p_snout')
    # dents du haut
    for x in (-4.0, -1.4, 1.4, 4.0):
        m.cube(h, [x - 0.7, 18.6, -60.4], [1.4, 1.6, 1.0], 'p_tusk')
    for s in (1, -1):
        m.mirror_group('oeil')
        box(m, h, s, 5.6, 27.0, -48.3, 2.0, 1.4, 0.6, 'p_eye')
        m.mirror_group(None)
        box(m, h, s, 7.4, 19.4, -46.0, 2.0, 8.0, 9.0, 'h_skin')                            # bajoues
        lame(m, h, P(s, 8.6, 22.0, -42.0), 5.0, 5.0, 1.2, 'p_bristle', rot=(16, 0, s * -120))
        # petites defenses du haut, en crochet vers le haut
        m.horn(h, P(s, 5.4, 22.0, -58.0), [s * 1, 0.3, 0.1], 8.0, 2.4, 'p_tusk', bend=(0, 0.5, 0.2), parts=4)
    # deux cornes d'os sur le groin, une creete de soies sur le crane
    m.horn(h, [0, 30.0, -56.0], [0, 1, -0.4], 8.0, 3.4, 'f_bone', bend=(0, 0, 0.3), parts=3)
    m.horn(h, [0, 31.4, -49.0], [0, 1, -0.1], 5.0, 2.6, 'f_bone', bend=(0, 0, 0.2), parts=2)
    for i in range(4):
        lame(m, h, [0, 33.0, -45.0 + i * 3.0], 1.6, 7.0 - i, 4.0, 'p_bristle', rot=(36, 0, 0))
    # gueule ouverte : machoire, dents, grandes defenses qui remontent en crochet
    m.bone('machoire', h, [0, 20.0, -44.0], [12, 0, 0])
    j = 'machoire'
    m.cube(j, [-6.0, 14.6, -59.0], [12.0, 4.4, 15.0], 'h_skin')
    m.cube(j, [-5.0, 13.6, -56.0], [10.0, 1.4, 10.0], 'h_dark')
    m.cube(j, [-5.0, 18.6, -58.0], [10.0, 0.6, 12.0], 'f_ear_in')                             # langue / gencive
    for x in (-4.2, -1.4, 1.4, 4.2):
        m.cube(j, [x - 0.7, 18.8, -58.8], [1.4, 1.6, 1.0], 'p_tusk')
    for s in (1, -1):
        m.mirror_group('defense')
        m.horn(j, P(s, 5.6, 17.6, -56.0), [s * 0.3, 1, -0.55], 26.0, 4.6, 'p_tusk', bend=(s * -0.04, 0, 0.32), parts=7)
        m.mirror_group(None)
    for s in (1, -1):
        o = 'oreille_' + cote(s)
        px, py, pz = P(s, 6.6, 33.0, -40.0)
        m.bone(o, h, [px, py, pz], [-20, s * -40, s * -60])
        m.cube(o, [px - 2.8, py, pz - 0.7], [5.6, 3.0, 1.4], 'h_skin')
        m.cube(o, [px - 2.0, py + 3.0, pz - 0.6], [4.0 if s > 0 else 2.4, 2.8, 1.2], 'h_skin')
        m.cube(o, [px - 1.0, py + 5.8, pz - 0.5], [2.0, 2.0, 1.0], 'h_dark')
        m.cube(o, [px - 1.8, py + 0.4, pz - 0.8], [3.6, 4.0, 0.2], 'f_ear_in')
    # queue
    m.bone('queue1', c, [0, 31, 22], (40, 0, 0))
    m.segment('queue1', [0, 31, 21], [0, 0, 1], 6.0, 2.0, 2.0, 'h_skin')
    m.bone('queue2', 'queue1', [0, 31, 27])
    fuseau(m, 'queue2', [0, 31, 26.5], [0, 31, 33], 2.0, 3.6, 'p_bristle', n=1, ep=1.0)
    if niveau >= 1:
        selle(m, niveau)
    return m


def selle(m, niveau):
    m.bone('selle', 'corps', [0, SIEGE_Y, SIEGE_Z])
    s_ = 'selle'
    y0, z0 = 41.0, SIEGE_Z
    # peau de bete sur le dos, selle haute de cuir et d'os, pommeau en defense
    m.cube(s_, [-13.0, y0 - 1.0, z0 - 10.0], [26.0, 2.6, 20.0], 'f_fur_dark')
    for s in (1, -1):
        box(m, s_, s, 12.0, y0 - 14.0, z0 - 10.0, 1.2, 13.6, 20.0, 'c_cloth', pivot=P(s, 12.6, y0, z0), rotation=[0, 0, s * -12])
    m.cube(s_, [-6.4, y0 + 1.6, z0 - 6.4], [12.8, 3.0, 12.8], 's_leather')
    m.cube(s_, [-6.4, y0 + 4.2, z0 + 4.4], [12.8, 3.6, 2.2], 's_leather')                  # troussequin
    for s in (1, -1):
        m.horn(s_, P(s, 5.6, y0 + 7.4, z0 + 5.4), [s * 0.3, 1, 0.4], 5.0, 1.6, 'f_bone', parts=2)
    m.horn(s_, [0, y0 + 4.0, z0 - 6.0], [0, 1, -0.4], 7.0, 2.2, 'p_tusk', bend=(0, -0.2, -0.3), parts=3)
    for s in (1, -1):
        box(m, s_, s, 11.6, 22.0, z0 - 1.2, 1.0, 18.0, 2.4, 's_strap', pivot=P(s, 12.0, y0, z0), rotation=[0, 0, s * -14])
        box(m, s_, s, 13.6, 24.0, z0 - 2.4, 1.6, 1.0, 4.8, 's_iron')
        # plaques de fer et chaines sur les flancs
        box(m, s_, s, 13.0, 24.0, z0 - 26.0, 1.4, 12.0, 14.0, 'c_metal', pivot=P(s, 13.2, 36.0, z0 - 19.0), rotation=[0, 0, s * -10])
        m.horn(s_, P(s, 14.6, 30.0, z0 - 19.0), [s * 1, 0.2, 0], 5.0, 2.0, 'c_metal2', parts=2)
        m.horn(s_, P(s, 14.6, 30.0, z0 - 24.0), [s * 1, 0.2, -0.3], 4.0, 1.8, 'c_metal2', parts=2)
        box(m, s_, s, 13.2, 20.0, z0 - 12.0, 1.0, 1.4, 24.0, 'c_chain')
    # frontal de fer a pointes
    m.bone('casque', 'tete', [0, 32, -48])
    m.cube('casque', [-7.0, 30.4, -56.0], [14.0, 2.6, 16.0], 'c_metal')
    m.cube('casque', [-8.6, 22.0, -48.8], [17.2, 10.0, 1.2], 'c_metal')
    for s in (1, -1):
        m.horn('casque', P(s, 6.0, 32.0, -50.0), [s * 0.6, 1, 0.3], 7.0, 2.4, 'c_metal2', bend=(0, 0, 0.2), parts=2)
        box(m, 'casque', s, 4.2, 26.6, -49.1, 2.8, 1.0, 0.4, 'p_eye')                      # fentes
    for s in (1, -1):
        m.segment(s_, P(s, 7.0, 24.0, -58.0), [0, 0.6, 1], 46.0, 0.6, 0.6, 's_strap')
    if niveau >= 2:
        # barde lourde, coffres, collier a pointes, trophees de cranes
        for s in (1, -1):
            box(m, s_, s, 13.8, 26.0, z0 + 4.0, 5.4, 9.0, 10.0, 's_wood')
            box(m, s_, s, 14.0, 26.4, z0 + 4.4, 5.2, 1.2, 9.2, 's_iron')
            box(m, s_, s, 14.0, 32.2, z0 + 4.4, 5.2, 1.2, 9.2, 's_iron')
            box(m, s_, s, 13.0, 27.0, z0 + 15.0, 4.0, 8.0, 7.0, 's_leather')
            box(m, s_, s, 12.6, 30.0, z0 - 14.0, 1.6, 14.0, 12.0, 'c_metal', pivot=P(s, 13.0, 40.0, z0 - 8.0), rotation=[0, 0, s * -10])
        # deux piques a cranes derriere la selle
        for s in (1, -1):
            m.segment(s_, P(s, 7.0, y0 + 2.0, z0 + 9.0), [s * 0.15, 1, 0.25], 26.0, 1.0, 1.0, 'f_wood')
            px = s * (7.0 + 0.15 * 22)
            m.cube(s_, [px - 1.8, y0 + 22.0, z0 + 13.6], [3.6, 3.4, 3.6], 'f_bone')
            m.cube(s_, [px - 1.1, y0 + 23.4, z0 + 13.4], [0.8, 0.8, 0.3], 'f_tip')
            m.cube(s_, [px + 0.3, y0 + 23.4, z0 + 13.4], [0.8, 0.8, 0.3], 'f_tip')
        m.cube(s_, [-6.0, y0 + 16.0, z0 + 12.0], [12.0, 9.0, 0.6], 'c_cloth')
        m.bone('collier', 'cou', [0, 30, -32])
        for i in range(8):
            a = math.radians(-160 + i * 320 / 7)
            px, py = math.sin(a) * 12.0, 30.0 + math.cos(a) * 11.0
            m.cube('collier', [px - 1.8, py - 1.8, -34.0], [3.6, 3.6, 3.6], 'c_metal')
            m.horn('collier', [px, py, -32.2], [math.sin(a), math.cos(a), 0], 5.0, 2.0, 'c_metal2', parts=2)


VIVES = ('f_eye', 'p_eye', 'p_bristle', 'p_ember', 'c_gem', 'f_tip')


def build(niveau=0):
    m = Model('verrat_monstre')
    verrat(m, niveau)
    return chanfrein(m, seuil=1.6, frac=0.22, maxi=1.6, sauf=VIVES)
