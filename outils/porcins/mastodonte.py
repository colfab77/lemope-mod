"""Le mastodonte de guerre du clan porcin : un mammouth enorme, couvert de longue laine.

Crane haut en dome, bosse au garrot, dos qui tombe vers l'arriere, longues meches qui pendent sous le ventre
et sur les pattes, petites oreilles, trompe en quatre troncons, grandes defenses en spirale.

Trois configurations (meme texture) :
- '' : sauvage ;
- '_selle' : cuirasse de guerre (frontal, plaques de fer cloutees, jupe de mailles) et tour de guerre en bois et os sur le dos ;
- '_selle_coffre' : en plus, tambours de guerre et brasero sur la tour, cargaison sanglee, bannieres, pointes aux defenses.
Unites : pixels (16 = un bloc), sol a y = 0, l'avant vers -Z.
"""
import math
import outils_porcins  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame, ovoide, fuseau

SIEGE_Y = 92.0
SIEGE_Z = 8.0


def cote(s):
    return 'l' if s > 0 else 'r'


def mastodonte(m, niveau=0):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 52, 0])
    c = 'corps'
    # ------------------------------------------------------------------ corps : bosse haute devant, dos en pente
    ovoide(m, c, [0, 56, -32], [0, 50, 34], 26.0, 'f_fur', n=7, ep=1.0, oeuf=-0.3, bouts=0.55)
    ovoide(m, c, [0, 68, -30], [0, 64, 4], 18.0, 'f_fur_dark', n=4, ep=0.9, bouts=0.5)
    # longue laine qui pend sous le ventre et sur les flancs
    for s in (1, -1):
        for i in range(6):
            z = -28 + i * 10.0
            box(m, c, s, 18.0 - abs(i - 2.5) * 1.0, 26.0, z - 5.5, 2.0, 22.0, 11.0, 'p_wool', pivot=P(s, 19.0, 48.0, z), rotation=[0, 0, s * -8])
    m.cube(c, [-14.0, 28.0, -26.0], [28.0, 8.0, 52.0], 'p_wool')
    # ------------------------------------------------------------------ pattes en piliers
    for i, (z, hx) in enumerate(((-20.0, 13.0), (22.0, 12.0))):
        for s in (1, -1):
            haut, bas = ('epaule_', 'avpatte_') if i == 0 else ('cuisse_', 'tibia_')
            hb, bb = haut + cote(s), bas + cote(s)
            m.bone(hb, c, P(s, hx, 46.0, z))
            m.bone(bb, hb, P(s, hx, 24.0, z))
            m.mirror_group('patte%d' % i)
            box(m, hb, s, hx - 7.0, 22.0, z - 7.0, 14.0, 26.0, 14.0, 'f_fur')
            box(m, bb, s, hx - 6.0, 4.0, z - 6.0, 12.0, 21.0, 12.0, 'f_fur')
            box(m, bb, s, hx - 7.4, 4.0, z - 7.4, 14.8, 9.0, 14.8, 'p_wool')                  # laine des pattes
            box(m, bb, s, hx - 6.4, 0.0, z - 6.4, 12.8, 4.0, 12.8, 'p_skin')                   # pied
            for k in range(3):
                box(m, bb, s, hx - 5.0 + k * 3.6, 0.0, z - 6.9, 2.6, 2.2, 1.0, 'p_hoof')       # ongles
            m.mirror_group(None)
    # ------------------------------------------------------------------ tete : crane en dome, petites oreilles
    m.bone('tete', c, [0, 62, -40], [6, 0, 0])
    h = 'tete'
    ovoide(m, h, [0, 64, -36], [0, 58, -58], 15.0, 'f_fur', n=4, ep=1.15, bouts=0.6)
    ovoide(m, h, [0, 76, -42], [0, 72, -54], 9.0, 'f_fur_dark', n=3, ep=1.0, bouts=0.6)       # dome
    m.cube(h, [-9.0, 46.0, -60.0], [18.0, 12.0, 10.0], 'f_fur')
    for s in (1, -1):
        m.mirror_group('oeil')
        box(m, h, s, 9.4, 61.0, -55.4, 2.0, 1.6, 1.0, 'f_eye')
        box(m, h, s, 8.6, 62.8, -56.0, 3.6, 1.6, 2.4, 'f_fur_dark')
        m.mirror_group(None)
        o = 'oreille_' + cote(s)
        m.bone(o, h, P(s, 13.0, 64.0, -42.0), [0, s * -20, s * -10])
        m.mirror_group('oreille')
        box(m, o, s, 12.0, 56.0, -44.0, 2.0, 12.0, 9.0, 'p_skin')
        box(m, o, s, 13.0, 55.0, -45.0, 2.4, 13.0, 11.0, 'p_wool')
        m.mirror_group(None)
    # trompe en quatre troncons qui pendent et s'enroulent un peu au bout
    par, p = h, [0, 50.0, -60.0]
    for k, (L, r) in enumerate(((12.0, 8.0), (12.0, 6.6), (11.0, 5.2), (9.0, 4.0))):
        nom = 'trompe%d' % (k + 1)
        m.bone(nom, par, p, [6 + k * 6 if k else 0, 0, 0])
        q = [0, p[1] - L, p[2] - 1.0]
        fuseau(m, nom, p, q, r, r * 0.9, 'p_skin', n=2, ep=1.0)
        if k < 2:
            fuseau(m, nom, [0, p[1] + 1, p[2] - 0.6], [0, q[1], q[2] - 0.6], r * 1.1, r * 0.9, 'p_wool', n=1, ep=0.5)
        par, p = nom, q
    m.cube('trompe4', [-2.4, p[1] - 1.0, p[2] - 2.6], [4.8, 2.0, 4.6], 'p_snout')
    m.bone('machoire', h, [0, 48.0, -52.0])
    m.cube('machoire', [-6.0, 42.0, -56.0], [12.0, 5.0, 8.0], 'p_skin')
    # grandes defenses en spirale : vers le bas et l'avant, puis vers le haut et le dedans
    for s in (1, -1):
        m.mirror_group('defense')
        m.horn(h, P(s, 6.5, 50.0, -56.0), [s * 0.5, -0.9, -0.6], 64.0, 7.0, 'p_tusk', bend=(s * -0.16, 0.36, -0.02), parts=9)
        m.mirror_group(None)
    # queue a pinceau
    m.bone('queue1', c, [0, 62, 38], [30, 0, 0])
    m.segment('queue1', [0, 62, 37], [0, -0.6, 1], 12.0, 2.4, 2.4, 'p_skin')
    m.bone('queue2', 'queue1', [0, 55, 47])
    fuseau(m, 'queue2', [0, 55, 46.5], [0, 46, 52], 2.4, 4.0, 'p_wool', n=1, ep=1.0)
    if niveau >= 1:
        cuirasse(m, niveau)
    return m


def cuirasse(m, niveau):
    c = 'corps'
    m.bone('selle', c, [0, SIEGE_Y, SIEGE_Z])
    s_ = 'selle'
    # plaques de fer cloutees sur les flancs et le poitrail, jupe de mailles
    for s in (1, -1):
        for i in range(3):
            z = -30 + i * 14.0
            box(m, s_, s, 22.0 - abs(i - 1) * 1.4, 42.0, z - 6.8, 1.6, 22.0, 13.6, 'c_metal', pivot=P(s, 23, 64, z), rotation=[0, 0, s * -10])
            m.horn(s_, P(s, 24.6 - abs(i - 1) * 1.4, 54.0, z), [s * 1, 0.1, 0], 6.0, 2.6, 'c_metal2', parts=2)
        box(m, s_, s, 21.6, 34.0, -38.0, 1.4, 8.0, 50.0, 'c_chain')
    m.cube(s_, [-18.0, 40.0, -46.0], [36.0, 22.0, 2.0], 'c_metal')                            # poitrail
    for x in (-10, 0, 10):
        m.horn(s_, [x, 51.0, -46.0], [0, 0.1, -1], 6.0, 2.6, 'c_metal2', parts=2)
    # frontal attache a la tete
    m.bone('casque', 'tete', [0, 70, -50])
    m.cube('casque', [-12.0, 60.0, -62.6], [24.0, 16.0, 2.4], 'c_metal')
    m.cube('casque', [-10.0, 74.0, -60.0], [20.0, 4.0, 14.0], 'c_metal')
    m.horn('casque', [0, 76.0, -60.0], [0, 1, -0.4], 12.0, 4.0, 'c_metal2', bend=(0, 0, 0.12), parts=3)
    for s in (1, -1):
        m.horn('casque', P(s, 9.0, 74.0, -58.0), [s * 0.6, 1, -0.2], 8.0, 3.0, 'c_metal2', parts=2)
    # tapis et plancher de la tour, poutres d'os aux coins, garde-corps, toit de peaux
    m.cube(s_, [-22.0, 76.0, -24.0], [44.0, 3.0, 56.0], 'c_cloth')
    for s in (1, -1):
        box(m, s_, s, 21.0, 56.0, -24.0, 1.6, 20.0, 56.0, 'c_cloth', pivot=P(s, 22, 77, 0), rotation=[0, 0, s * -6])
    m.cube(s_, [-17.0, 79.0, -16.0], [34.0, 3.0, 40.0], 's_wood')
    for x in (-15.5, 15.5):
        for z in (-14.5, 22.5):
            m.segment(s_, [x, 82.0, z], [0, 1, 0], 22.0, 2.0, 2.0, 'f_bone')
            m.horn(s_, [x, 104.0, z], [0, 1, 0], 5.0, 2.0, 'p_tusk', parts=2)
    for s in (1, -1):
        box(m, s_, s, 15.0, 82.0, -15.0, 1.4, 7.0, 38.0, 's_wood')                             # garde-corps
        box(m, s_, s, 15.2, 87.6, -15.4, 1.4, 1.0, 38.8, 'f_bone')
    m.cube(s_, [-15.0, 82.0, -16.0], [30.0, 7.0, 1.4], 's_wood')
    m.cube(s_, [-15.0, 82.0, 22.6], [30.0, 7.0, 1.4], 's_wood')
    m.cube(s_, [-17.0, 102.0, -16.0], [34.0, 1.4, 40.0], 'p_hide')                             # toit
    # sangles sous le ventre
    for z in (-6.0, 14.0):
        m.cube(s_, [-24.0, 30.0, z - 1.2], [48.0, 2.0, 2.4], 's_strap')
    if niveau >= 2:
        # tambours de guerre, brasero, bannieres, cargaison, pointes aux defenses
        m.cube(s_, [-12.0, 82.0, 10.0], [8.0, 8.0, 8.0], 'p_hide')
        m.cube(s_, [-12.4, 89.6, 9.6], [8.8, 1.0, 8.8], 'f_wood')
        m.cube(s_, [5.0, 82.0, -10.0], [6.0, 4.0, 6.0], 'c_metal')
        m.cube(s_, [5.6, 86.0, -9.4], [4.8, 2.4, 4.8], 'p_ember')
        for x in (-15.5, 15.5):
            m.segment(s_, [x, 106.0, 22.5], [0, 1, 0], 16.0, 1.2, 1.2, 'f_wood')
            m.cube(s_, [x - 0.4 if x < 0 else x - 0.4, 108.0, 23.2], [0.8, 12.0, 10.0], 'c_cloth')
        for s in (1, -1):
            for k in range(2):
                box(m, s_, s, 23.6, 58.0 + k * 9.0, 4.0, 6.0, 8.0, 12.0, 's_wood' if k == 0 else 's_leather', pivot=P(s, 23, 64, 10), rotation=[0, 0, s * -10])


VIVES = ('f_eye', 'p_ember', 'c_gem')


def build(niveau=0):
    m = Model('mastodonte')
    mastodonte(m, niveau)
    return chanfrein(m, seuil=2.0, frac=0.2, maxi=2.4, sauf=VIVES)
