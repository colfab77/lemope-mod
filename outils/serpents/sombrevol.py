"""Sombrevol : la grande chauve-souris de monte des vampires (d'apres roman_brunelia/Sombrevol.png).

Fourrure noire herissee, oreilles immenses, nez en feuille, crocs, ailes de cuir a quatre doigts veinees de sang.
Au sol elle marche sur ses poignets, les doigts replies vers l'arriere, comme une vraie chauve-souris.
Les ailes sont construites a plat vers +x ; anim_sombrevol les pose. Os d'une aile : aile1 (bras), aile2 (avant-bras),
aile3 (main), doigt1 a doigt4, voile1 et voile2 (peau du bras jusqu'au flanc, qui se resserre quand l'aile se plie)."""
import math
import matieres_serpents as mat
from geo import Model
from dragon import box, P
import formes_serpents as F
import formes_quadrupedes as Q

NOM = 'dragon_sombrevol'
PAL = {
    'dos': ('poil', (40, 38, 48), (18, 16, 22), (92, 88, 108)),
    'flanc': ('poil', (32, 30, 38), (14, 12, 18), (70, 66, 82)),
    'cote': ('poil', (46, 43, 54), (22, 20, 28), (100, 95, 114)),
    'ventre': ('poil', (70, 62, 72), (40, 34, 42), (112, 102, 114)),
    'mufle': ('plaque', (62, 50, 58), (30, 22, 28), (110, 90, 100)),
    'bras': ('plaque', (38, 35, 44), (18, 16, 22), (88, 82, 100)),
    'peau': ('cuir', (58, 42, 50), (30, 21, 28), (112, 28, 40)),
    'conque': ('ventre', (156, 112, 116), (84, 52, 60), (196, 156, 156)),
    'corne': ('corne', (44, 40, 48), (20, 18, 24), (190, 184, 192)),
    'griffe': ('corne', (60, 56, 64), (30, 28, 34), (222, 216, 220)),
    'oeil': ('lueur', (255, 40, 36), (190, 8, 16), (255, 170, 130)),
    'creux': ('uni', (10, 8, 12)), 'bouche': ('uni', (128, 44, 66)), 'langue': ('uni', (190, 92, 112)),
    'dent': ('uni', (240, 236, 226)),
    'selle_cuir': ('tissu', (96, 56, 36), (66, 36, 24), (140, 88, 54)),
    'selle_drap': ('tissu', (52, 14, 24), (30, 8, 16), (160, 136, 142)),
    'selle_metal': ('metal', (176, 178, 190), (90, 92, 106), (240, 242, 250)),
}
# robes tirees au sort par le jeu (la premiere est la noire) : fourrure sombre, claire, et peau des ailes
ROBES = (None,
         dict(poil=(72, 50, 38), peau=(64, 42, 34), veine=(150, 84, 44)),
         dict(poil=(88, 88, 98), peau=(62, 62, 72), veine=(126, 130, 150)),
         dict(poil=(40, 24, 30), peau=(92, 18, 30), veine=(196, 44, 50)),
         dict(poil=(196, 188, 194), peau=(136, 104, 116), veine=(190, 60, 78)))

EPAULE = (8, 33, -12)
BRAS, AVBRAS, DOIGT = 21, 30, 52
DOIGTS = ((8, 1.0), (33, 1.1), (60, 1.0), (88, 0.82))


def robe(i):
    """Palette de la robe i."""
    pal = dict(PAL)
    r = ROBES[i]
    if r:
        p = r['poil']

        def ton(k):
            return tuple(min(255, int(c * k)) for c in p)
        for n, a, b, c in (('dos', 1, 0.45, 1.6), ('flanc', 0.82, 0.38, 1.3), ('cote', 1.12, 0.5, 1.7), ('ventre', 1.4, 0.8, 1.9), ('bras', 0.86, 0.4, 1.5)):
            pal[n] = (PAL[n][0], ton(a), ton(b), ton(c))
        pal['peau'] = ('cuir', r['peau'], tuple(int(c * 0.5) for c in r['peau']), r['veine'])
    return pal


def aile(m, parent):
    bx, by, bz = EPAULE
    for s in (1, -1):
        c = 'l' if s > 0 else 'r'
        n1, n2, n3 = ['aile%d_%s' % (i, c) for i in (1, 2, 3)]
        xe, xw = bx + BRAS, bx + BRAS + AVBRAS
        m.bone(n1, parent, P(s, bx, by, bz))
        m.bone(n2, n1, P(s, xe, by, bz))
        m.bone(n3, n2, P(s, xw, by, bz))
        m.mirror_group('aile')
        # bras fourre et muscle, avant-bras osseux
        box(m, n1, s, bx - 3, by - 4, bz - 4, BRAS * 0.6 + 3, 8, 8.6, 'flanc')
        box(m, n1, s, bx + BRAS * 0.4, by - 2.9, bz - 3, BRAS * 0.6 + 1.5, 5.8, 6, 'flanc')
        for k in range(3):
            F.touffe(m, n1, P(s, bx + 1 + k * 5, by + 2, bz - 2), [s * 1, 0.35, 0.25 + 0.2 * k], 10, 5, 'dos')
        box(m, n2, s, xe - 2.6, by - 2.8, bz - 2.8, 6, 5.6, 5.6, 'bras')
        box(m, n2, s, xe + 2, by - 1.9, bz - 2, AVBRAS - 2, 3.8, 4, 'bras')
        box(m, n2, s, xe + 5, by - 2.4, bz - 2.6, AVBRAS * 0.5, 4.8, 3, 'bras', pivot=P(s, xe + 5, by, bz), rotation=[0, s * 3, 0])
        m.horn(n2, P(s, xe, by + 1, bz + 1), [-s * 0.5, 0.35, 0.9], 9, 3, 'corne', bend=(0, 0.1, 0), parts=3)
        # poignet : trois pouces griffus, qui portent la bete au sol
        box(m, n2, s, xw - 2.6, by - 2.6, bz - 3, 5, 5.2, 5.6, 'bras')
        for a, L in ((-0.6, 7), (0, 9), (0.6, 7)):
            m.horn(n2, P(s, xw, by + a * 3, bz - 2.4), [s * 0.35, a, -1], L, 2.7, 'griffe', bend=(s * 0.28, 0, 0.12), parts=3)
        # doigts ; chacun porte la peau tendue jusqu'au suivant
        for i, (a, l) in enumerate(DOIGTS):
            os = 'doigt%d_%s' % (i + 1, c)
            m.bone(os, n3, P(s, xw, by, bz))
            ar = math.radians(a)
            y = by - 0.5 * i
            m.horn(os, P(s, xw, y, bz), [s * math.cos(ar), 0, math.sin(ar)], DOIGT * l, 2.6, 'bras', bend=(-s * 0.05 * math.sin(ar), -0.02, 0.05), parts=4)
            if i + 1 == len(DOIGTS):
                break
            a2, l2 = DOIGTS[i + 1]
            pans = 3
            for j in range(pans):
                t = (j + 0.5) / pans
                am = math.radians(a + (a2 - a) * t)
                L = DOIGT * (l + (l2 - l) * t) * (0.94 - 0.27 * math.sin(math.pi * t))
                W = 2 * L * math.tan(math.radians(a2 - a) / pans / 2)
                d = [s * math.cos(am), 0, math.sin(am)]
                p = F.poutre(m, os, P(s, xw, y - 0.3 - 0.14 * (j % 2), bz), d, L * 0.5, W * 0.62, 0.6, 'peau', 0, 0.98)
                F.poutre(m, os, p, d, L * 0.5, W * 1.05, 0.6, 'peau', 0)
        # peau du bras jusqu'au flanc, en festons
        fin = DOIGT * DOIGTS[-1][1] * 0.93
        for k, (os, x0, lg, n, l0, l1) in enumerate((('voile1_' + c, bx, BRAS, 4, 30, 33), ('voile2_' + c, xe, AVBRAS, 6, 33, fin))):
            m.bone(os, n1 if k == 0 else n2, P(s, x0, by, bz))
            for i in range(n):
                t = (i + 0.5) / n
                L = (l0 + (l1 - l0) * t) * (1 - 0.16 * math.sin(math.pi * t))
                box(m, os, s, x0 + lg * i / n - 0.3, by - 0.9 - 0.14 * (i % 2), bz, lg / n + 0.6, 0.6, L, 'peau')
        m.mirror_group(None)


def oreille(m, t, y, z):
    """Conque immense : lame de fourrure bordee, creux nervure de rose, pointe effilee."""
    for s in (1, -1):
        o = 'oreille_' + ('l' if s > 0 else 'r')
        b = P(s, 5.4, y + 5, z - 6)
        m.bone(o, t, b)
        m.mirror_group('oreille')
        d = [s * 0.42, 1, 0.3]
        Q.feuille(m, o, b, d, 32, 12.5, 'dos', roulis=-s * 34, e=1.6, courbe=0.02, formes=((0.16, 0.62), (0.26, 1.0), (0.26, 0.86), (0.18, 0.56), (0.14, 0.26)))
        Q.feuille(m, o, [b[0], b[1] + 0.8, b[2] - 1.4], d, 28, 9, 'conque', roulis=-s * 34, e=1, courbe=0.02, formes=((0.18, 0.6), (0.28, 1.0), (0.28, 0.82), (0.2, 0.46)))
        # tragus et poils a la base
        m.horn(o, P(s, 5, y + 5.4, z - 8.4), [s * 0.3, 1, -0.25], 10, 2.6, 'conque', parts=3)
        F.touffe(m, o, P(s, 8.6, y + 4, z - 5), [s * 1, 0.5, 0.5], 10, 5, 'cote')
        m.mirror_group(None)


def selle(m, parent, y, z):
    """Selle de cuir brun de la meme taille que celle du dragon nocturne, sangle, poitrail et etriers d'argent."""
    Q.selle(m, parent, y, z, 8.6, 9.6, 11)
    for s in (1, -1):
        m.mirror_group('sangle')
        box(m, 'selle', s, 10.4, 18.6, z - 2, 1, y - 18, 3, 'selle_cuir')
        F.poutre(m, 'selle', P(s, 10.8, y - 8, z - 9), [-s * 0.32, -0.36, -1], 14, 2.4, 1, 'selle_cuir', 90)
        m.mirror_group(None)
    m.cube('selle', [-11, 18, z - 2], [22, 1, 3], 'selle_cuir')


def build(variante=0):
    mat.palette(robe(int(variante or 0)))
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 30, 0])
    c = 'corps'
    # poitrail enorme (les muscles du vol), taille fine
    Q.torse(m, c, [(-18, -6, 31, 22, 21), (-6, 5, 31, 19.5, 18.5), (5, 14, 30.5, 15, 15), (14, 21, 29.5, 12.5, 12)], cote='cote', leve=13)
    # fourrure en coins qui se chevauchent, le long du dos et des flancs
    m.bone('sans_selle', c, [0, 40, 0])
    for k in range(6):
        z = -15 + k * 6.2
        F.touffe(m, 'sans_selle' if 1 <= k <= 3 else c, [0, 40.4 - k * 0.8, z], [0, 0.55, 1], 13 - k * 0.6, 5, 'dos', 'corne')
        for s in (1, -1):
            m.mirror_group('poils%d' % k)
            w = 10.4 - max(0, k - 1) * 1.05
            if k < 5:
                F.touffe(m, c, P(s, w - 1, 34 - k * 0.6, z), [s * 0.7, 0.1, 1], 11, 5.4, 'cote')
                F.touffe(m, c, P(s, w - 2.4, 26 + k * 0.5, z), [s * 0.5, -0.5, 1], 10, 5, 'flanc')
            m.mirror_group(None)
    # jabot clair, en pointe sur la poitrine
    for k in range(3):
        for i in range(-1, 2):
            F.touffe(m, c, [i * (5 - k * 1.2), 33 - k * 5, -17.5 + k * 0.8], [i * 0.3, -1, -0.45], 11 - k, 6, 'ventre')
    aile(m, c)
    Q.patte(m, c, 'arriere', [(6, 28, 15), (9.5, 18.5, 8), (9, 8.5, 18)], (10.5, 6.4, 4), chair='flanc', plaque='cote', griffe='griffe', pied=(7.6, 7), griffes=6, eperon=5, e_griffe=1.8)
    # courte queue prise dans la peau, entre les pattes
    q, fin = F.chaine(m, c, F.ID, 'queue', 30, 20, 1, [(8, 0, -26), (8, 0, -38)], (0, 30, 20))
    for i, (os, za, zb, _, _) in enumerate(q):
        m.horn(os, [0, 30, za - 1], [0, 0, 1], 10, 4.4 - i * 1.4, 'bras', parts=2)
        for s in (1, -1):
            m.mirror_group('queue%d' % i)
            for k in range(3):
                L = (12, 15, 16)[k] * (1 - 0.35 * i)
                F.poutre(m, os, P(s, 0.4, 29.7 - 0.1 * k, za - 1 + k * 0.6), [s * (0.95 - 0.34 * k), 0, 0.5 + 0.3 * k], L, 5.4, 0.6, 'peau')
            m.mirror_group(None)

    # cou court noye dans la collerette
    k0, fin = F.chaine(m, c, F.ID, 'cou', 33, -15, -1, [(6, 0, 22), (6, 0, 8)], (0, 33, -15))
    for i, (os, za, zb, _, _) in enumerate(k0):
        F.anneau(m, os, 33, za, zb, 16 - i * 1.4, 15 - i, cote='cote', tuiles=1, leve=14, pli=2.4)
        for k in range(9):
            a = math.radians(-128 + 256 * k / 8)
            F.touffe(m, os, [math.sin(a) * (6.6 - i), 33 + math.cos(a) * (6.2 - i), za - 1], [math.sin(a), math.cos(a), 0.85 - i * 0.2], 13 - i * 2, 5.6, 'cote' if (k + i) % 2 else 'dos')
    b, _, z, _ = fin
    y = 33
    t, g = F.tete(m, b, y, z + 2, 18, 16, 19, ventre='flanc', gueule=24, incl=-12, crocs=6.5, joue=12, nez=0.56, langue=False)
    m.cube(g, [-2.4, y - 3.4, z - 14.5], [4.8, 1.4, 12], 'langue', pivot=[0, y - 3, z - 3], rotation=[-5, 0, 0])
    m.cube(g, [-1.6, y - 3, z - 17], [3.2, 1.2, 3.4], 'langue', pivot=[0, y - 3, z - 14], rotation=[8, 0, 0])
    # museau plisse, nez en feuille
    m.cube(t, [-4.6, y + 1.4, z - 18.6], [9.2, 4, 5], 'mufle', pivot=[0, y + 2, z - 16], rotation=[-14, 0, 0])
    m.cube(t, [-3.4, y + 1, z - 19.6], [6.8, 3.4, 3], 'mufle')
    for s in (1, -1):
        m.mirror_group('nez')
        box(m, t, s, 0.9, y + 2, z - 20, 1.7, 1.5, 1, 'creux')
        F.poutre(m, t, P(s, 1.6, y + 4.4, z - 18), [s * 0.34, 1, 0.28], 5.6, 3, 1.1, 'mufle')
        m.horn(t, P(s, 6.4, y - 0.6, z - 6), [s * 1, -0.5, 0.8], 9, 3.4, 'cote', parts=3)
        F.touffe(m, t, P(s, 6, y + 1, z - 4), [s * 1, 0.05, 0.9], 13, 6, 'cote')
        F.touffe(m, t, P(s, 5, y - 5, z - 3), [s * 0.7, -0.6, 0.9], 12, 6, 'flanc')
        m.mirror_group(None)
    m.horn(t, [0, y + 5, z - 17.4], [0, 1, 0.3], 7.6, 3, 'mufle', parts=3)
    for i in range(-1, 2):
        F.touffe(m, t, [i * 3, y + 7, z - 6], [i * 0.25, 0.7, 1], 13, 5.4, 'dos')
    F.touffe(m, g, [0, y - 6.4, z - 8], [0, -1, 0.5], 9, 5, 'ventre')
    oreille(m, t, y, z)
    selle(m, c, 40.4, 1)
    return m
