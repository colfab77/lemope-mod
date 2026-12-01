"""Le mammouth de guerre (v2) : un monstre de guerre a double defense, plus gros et plus brutal que le mastodonte v1.

Enorme bosse au garrot, crane en dome, longue toison qui traine, cicatrices, petits yeux rouges,
deux paires de defenses : les grandes en spirale et une paire basse, droite, pointee vers l'avant comme des lances.

Trois configurations (meme texture) :
- '' : sauvage ;
- '_selle' : harnachement de guerre (frontal a pointes, genouilleres a pointes, anneaux de fer aux defenses,
  chaines et plaques) et la structure de guerre : plateforme de planches, murets, poteaux a cornes, toit de peaux
  en tente, bannieres, echelle de corde, boucliers ronds accroches ;
- '_selle_coffre' : en plus, tambours, brasero, cors de guerre, pointes de fer aux defenses, cargaison, cranes.
Unites : pixels (16 = un bloc), sol a y = 0, l'avant vers -Z.
"""
import math
import outils_porcins  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame, ovoide, fuseau

SIEGE_Y = 98.0
SIEGE_Z = 8.0


def cote(s):
    return 'l' if s > 0 else 'r'


def mammouth(m, niveau=0):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 56, 0])
    c = 'corps'
    # ------------------------------------------------------------------ corps : bosse tres haute, dos en pente
    ovoide(m, c, [0, 60, -42], [0, 52, 36], 28.0, 'f_fur', n=7, ep=1.0, oeuf=-0.35, bouts=0.55)
    ovoide(m, c, [0, 76, -38], [0, 70, 2], 20.0, 'f_fur_dark', n=4, ep=0.9, bouts=0.5)
    # toison qui traine : meches sur les flancs et sous le ventre
    for s in (1, -1):
        for i in range(7):
            z = -32 + i * 10.0
            box(m, c, s, 20.0 - abs(i - 2.5) * 1.0, 24.0, z - 5.5, 2.2, 26.0, 11.0, 'p_wool', pivot=P(s, 21.0, 50.0, z), rotation=[0, 0, s * -8])
    m.cube(c, [-16.0, 26.0, -30.0], [32.0, 9.0, 58.0], 'p_wool')
    for i in range(4):
        m.cube(c, [-18.0 + i * 0.5, 74.0 - i * 4.0, -40.0 + i * 3.0], [36.0 - i, 6.0, 3.0], 'p_wool')     # col de laine
    # ------------------------------------------------------------------ pattes en piliers
    for i, (z, hx) in enumerate(((-22.0, 14.0), (24.0, 13.0))):
        for s in (1, -1):
            haut, bas = ('epaule_', 'avpatte_') if i == 0 else ('cuisse_', 'tibia_')
            hb, bb = haut + cote(s), bas + cote(s)
            m.bone(hb, c, P(s, hx, 50.0, z))
            m.bone(bb, hb, P(s, hx, 26.0, z))
            m.mirror_group('patte%d' % i)
            box(m, hb, s, hx - 8.0, 24.0, z - 8.0, 16.0, 28.0, 16.0, 'f_fur')
            box(m, bb, s, hx - 7.0, 4.0, z - 7.0, 14.0, 23.0, 14.0, 'f_fur')
            box(m, bb, s, hx - 8.6, 4.0, z - 8.6, 17.2, 10.0, 17.2, 'p_wool')
            box(m, bb, s, hx - 7.4, 0.0, z - 7.4, 14.8, 4.0, 14.8, 'p_skin')
            for k in range(3):
                box(m, bb, s, hx - 6.0 + k * 4.2, 0.0, z - 7.9, 3.0, 2.4, 1.0, 'p_hoof')
            m.mirror_group(None)
    # ------------------------------------------------------------------ tete en dome, cicatrices, yeux rouges
    m.bone('tete', c, [0, 68, -46], [8, 0, 0])
    h = 'tete'
    ovoide(m, h, [0, 70, -42], [0, 62, -66], 17.0, 'f_fur', n=4, ep=1.15, bouts=0.6)
    ovoide(m, h, [0, 72, -30], [0, 64, -50], 19.0, 'f_fur_dark', n=3, ep=1.1, bouts=0.75)      # nuque
    ovoide(m, h, [0, 84, -48], [0, 80, -62], 10.0, 'f_fur_dark', n=3, ep=1.0, bouts=0.6)
    m.cube(h, [-10.0, 48.0, -68.0], [20.0, 14.0, 11.0], 'f_fur')
    m.cube(h, [-11.0, 66.0, -66.0], [22.0, 3.0, 4.0], 'f_fur_dark')                          # arcade
    for s in (1, -1):
        m.mirror_group('oeil')
        box(m, h, s, 10.6, 64.0, -63.4, 2.4, 1.6, 1.0, 'p_eye')
        m.mirror_group(None)
        box(m, h, s, 12.6, 62.0, -60.0, 0.6, 9.0, 1.0, 'f_bone')                            # cicatrice
        o = 'oreille_' + cote(s)
        m.bone(o, h, P(s, 14.0, 70.0, -48.0), [0, s * -20, s * -10])
        m.mirror_group('oreille')
        box(m, o, s, 13.0, 61.0, -50.0, 2.0, 13.0, 10.0, 'p_skin')
        box(m, o, s, 14.0, 60.0, -51.0, 2.4, 14.0, 12.0, 'p_wool')
        m.mirror_group(None)
    # trompe en quatre troncons
    par, p = h, [0, 52.0, -68.0]
    for k, (L, r) in enumerate(((13.0, 9.0), (13.0, 7.4), (12.0, 5.8), (10.0, 4.4))):
        nom = 'trompe%d' % (k + 1)
        m.bone(nom, par, p, [6 + k * 6 if k else 0, 0, 0])
        q = [0, p[1] - L, p[2] - 1.0]
        fuseau(m, nom, p, q, r, r * 0.9, 'p_skin', n=2, ep=1.0)
        if k < 2:
            fuseau(m, nom, [0, p[1] + 1, p[2] - 0.6], [0, q[1], q[2] - 0.6], r * 1.1, r * 0.9, 'p_wool', n=1, ep=0.5)
        par, p = nom, q
    m.cube('trompe4', [-2.6, p[1] - 1.0, p[2] - 2.8], [5.2, 2.0, 5.0], 'p_snout')
    m.bone('machoire', h, [0, 50.0, -60.0])
    m.cube('machoire', [-7.0, 43.0, -64.0], [14.0, 6.0, 9.0], 'p_skin')
    # double defense : les grandes en spirale, et une paire basse droite comme des lances
    for s in (1, -1):
        m.mirror_group('defense')
        m.horn(h, P(s, 7.5, 52.0, -64.0), [s * 0.5, -0.9, -0.6], 76.0, 8.0, 'p_tusk', bend=(s * -0.16, 0.36, -0.02), parts=10)
        m.horn(h, P(s, 9.0, 47.0, -64.0), [s * 0.35, -0.15, -1], 36.0, 5.0, 'p_tusk', bend=(s * 0.04, 0.22, 0), parts=6)
        m.mirror_group(None)
    m.bone('queue1', c, [0, 66, 40], [30, 0, 0])
    m.segment('queue1', [0, 66, 39], [0, -0.6, 1], 13.0, 2.6, 2.6, 'p_skin')
    m.bone('queue2', 'queue1', [0, 58, 50])
    fuseau(m, 'queue2', [0, 58, 49.5], [0, 48, 56], 2.6, 4.4, 'p_wool', n=1, ep=1.0)
    if niveau >= 1:
        harnais(m, niveau)
    return m


def bouclier(m, bone, cx, cy, cz, s, R=5.0):
    """Bouclier rond de peau et bois accroche au flanc (face vers l'exterieur)."""
    box(m, bone, s, cx, cy - R, cz - R * 0.6, 0.8, R * 2, R * 1.2, 'p_hide')
    box(m, bone, s, cx, cy - R * 0.6, cz - R, 0.8, R * 1.2, R * 2, 'p_hide')
    box(m, bone, s, cx + 0.6, cy - 1.2, cz - 1.2, 0.8, 2.4, 2.4, 'c_metal')
    box(m, bone, s, cx - 0.1, cy - R * 0.2, cz - R, 0.9, R * 0.4, R * 2, 'p_paint')


def harnais(m, niveau):
    c = 'corps'
    m.bone('selle', c, [0, SIEGE_Y, SIEGE_Z])
    s_ = 'selle'
    # chaines et plaques cloutees sur les flancs, poitrail a pointes
    for s in (1, -1):
        for i in range(3):
            z = -34 + i * 15.0
            box(m, s_, s, 24.0 - abs(i - 1) * 1.4, 44.0, z - 7.0, 1.6, 24.0, 14.0, 'c_metal', pivot=P(s, 25, 68, z), rotation=[0, 0, s * -10])
            m.horn(s_, P(s, 26.6 - abs(i - 1) * 1.4, 56.0, z), [s * 1, 0.1, 0], 7.0, 2.8, 'c_metal2', parts=2)
        box(m, s_, s, 23.6, 36.0, -42.0, 1.4, 1.6, 56.0, 'c_chain')
    m.cube(s_, [-20.0, 42.0, -52.0], [40.0, 24.0, 2.0], 'c_metal')
    for x in (-12, 0, 12):
        m.horn(s_, [x, 54.0, -52.0], [0, 0.1, -1], 7.0, 2.8, 'c_metal2', parts=2)
    # genouilleres a pointes (sur le haut des pattes avant et arriere)
    for bas, z, hx in (('avpatte_', -22.0, 14.0), ('tibia_', 24.0, 13.0)):
        for s in (1, -1):
            b = bas + cote(s)
            box(m, b, s, hx - 7.6, 18.0, z - 8.2, 15.2, 9.0, 1.4, 'c_metal')
            m.horn(b, P(s, hx, 22.5, z - 8.4), [0, 0.2, -1], 5.0, 2.4, 'c_metal2', parts=2)
    # frontal a pointes, anneaux aux defenses
    m.bone('casque', 'tete', [0, 76, -56])
    m.cube('casque', [-13.0, 64.0, -69.0], [26.0, 18.0, 2.4], 'c_metal')
    m.cube('casque', [-11.0, 80.0, -66.0], [22.0, 4.0, 16.0], 'c_metal')
    m.horn('casque', [0, 82.0, -66.0], [0, 1, -0.5], 14.0, 4.4, 'c_metal2', bend=(0, 0, 0.12), parts=3)
    for s in (1, -1):
        m.horn('casque', P(s, 10.0, 80.0, -64.0), [s * 0.6, 1, -0.2], 9.0, 3.2, 'c_metal2', parts=2)
        m.horn('casque', P(s, 12.4, 70.0, -69.0), [s * 0.8, 0.2, -1], 6.0, 2.6, 'c_metal2', parts=2)
        box(m, 'casque', s, 9.6, 63.6, -69.4, 4.0, 1.2, 0.4, 'p_eye')
        box(m, 'tete', s, 7.4 + 1.6, 44.6, -70.0, 4.0, 4.0, 3.0, 'c_metal')                # anneau de defense
    # ------------------------------------------------------------------ structure de guerre
    y = SIEGE_Y - 8.0
    m.cube(s_, [-26.0, y - 6.0, -30.0], [52.0, 3.0, 64.0], 'c_cloth')                         # tapis
    for s in (1, -1):
        box(m, s_, s, 25.0, y - 30.0, -30.0, 1.6, 25.0, 64.0, 'c_cloth', pivot=P(s, 26, y - 5, 0), rotation=[0, 0, s * -6])
    m.cube(s_, [-22.0, y - 3.0, -22.0], [44.0, 4.0, 50.0], 's_wood')                          # plancher
    for z in (-21.0, 26.0):
        m.cube(s_, [-23.0, y - 4.0, z - 1.0], [46.0, 2.0, 2.0], 'f_wood')
    for s in (1, -1):
        box(m, s_, s, 20.0, y + 1.0, -20.0, 1.6, 8.0, 46.0, 's_wood')                          # murets
        box(m, s_, s, 20.2, y + 8.6, -20.4, 1.6, 1.2, 46.8, 'f_bone')
    m.cube(s_, [-20.0, y + 1.0, -21.6], [40.0, 8.0, 1.6], 's_wood')
    m.cube(s_, [-20.0, y + 1.0, 25.0], [40.0, 6.0, 1.6], 's_wood')
    # poteaux d'angle, cornes au sommet
    for x in (-20.5, 20.5):
        for z in (-20.5, 25.5):
            m.segment(s_, [x, y + 1.0, z], [0, 1, 0], 30.0, 2.4, 2.4, 'f_wood')
            m.horn(s_, [x, y + 31.0, z], [math.copysign(0.6, x), 1, math.copysign(0.3, z)], 7.0, 2.2, 'p_tusk', bend=(0, 0, 0.1), parts=3)
    # toit de peaux en tente : deux pans en pente, faitage d'os
    for s in (1, -1):
        box(m, s_, s, 0.0, y + 39.4, -23.0, 26.0, 1.2, 51.0, 'p_hide', pivot=P(s, 0, y + 40.0, 0), rotation=[0, 0, s * -24])
    m.segment(s_, [0, y + 40.6, -24.0], [0, 0, 1], 53.0, 1.8, 1.8, 'f_bone')
    # bannieres a l'arriere
    for x in (-20.5, 20.5):
        m.segment(s_, [x, y + 31.0, 25.5], [0, 1, 0], 18.0, 1.2, 1.2, 'f_wood')
        m.cube(s_, [x - 0.4, y + 34.0, 26.4], [0.8, 14.0, 11.0], 'c_cloth')
        m.cube(s_, [x - 0.5, y + 38.0, 28.0], [1.0, 6.0, 7.0], 'p_paint')
    # echelle de corde sur le flanc gauche
    for dz in (-4.0, 4.0):
        m.segment(s_, [27.0, y - 4.0, dz], [0.05, -1, 0], 52.0, 0.8, 0.8, 'f_rope')
    for i in range(8):
        m.cube(s_, [27.0 + i * 0.3 - 0.6, y - 8.0 - i * 6.0, -4.6], [1.2, 1.0, 9.2], 'f_wood')
    # boucliers ronds accroches aux murets
    for s in (1, -1):
        for z in ((-10.0, 12.0) if s < 0 else (-12.0, 14.0)):
            bouclier(m, s_, 21.6, y + 4.4, z, s)
    if niveau >= 2:
        # tambours, brasero, cors, cargaison, cranes, pointes aux defenses
        m.cube(s_, [-14.0, y + 1.0, 12.0], [9.0, 9.0, 9.0], 'p_hide')
        m.cube(s_, [-14.4, y + 9.6, 11.6], [9.8, 1.0, 9.8], 'f_wood')
        m.cube(s_, [6.0, y + 1.0, -14.0], [7.0, 4.0, 7.0], 'c_metal')
        m.cube(s_, [6.6, y + 5.0, -13.4], [5.8, 2.6, 5.8], 'p_ember')
        for s in (1, -1):
            m.horn(s_, P(s, 20.5, y + 10.0, -20.5), [s * 0.4, 0.3, -1], 12.0, 3.4, 'p_tusk', bend=(0, 0.3, 0.1), parts=4)
            for k in range(2):
                box(m, s_, s, 25.6, 62.0 + k * 10.0, 6.0, 7.0, 9.0, 13.0, 's_wood' if k == 0 else 's_leather', pivot=P(s, 25, 68, 12), rotation=[0, 0, s * -10])
            for z in (-20.5, 25.5):
                m.cube(s_, [s * 20.5 - 1.8, y + 24.0, z - 1.8], [3.6, 3.4, 3.6], 'f_bone')
            # pointes de fer sur les grandes defenses
            m.horn('tete', P(s, 10.0, 46.0, -70.0), [s * 0.4, 0.3, -1], 6.0, 2.4, 'c_metal2', parts=2)


VIVES = ('f_eye', 'p_eye', 'p_ember', 'c_gem')


def build(niveau=0):
    m = Model('mammouth_guerre')
    mammouth(m, niveau)
    return chanfrein(m, seuil=2.0, frac=0.2, maxi=2.4, sauf=VIVES)
