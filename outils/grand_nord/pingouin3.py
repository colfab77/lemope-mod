"""Pingouin, version 3 (description du proprietaire, 20 decembre) :
taille d'un manchot empereur, tres colore et beau (dos bleu nuit, bandes turquoise irisees, gorge et
joues dorees, ventre blanc), grosse crete de plumes rouges, grand et gros bec qui s'ouvre en quatre
« petales » symetriques (dents en rangs, gueule rouge).  Mignon de pres, torpille effrayante a la chasse.
Bebe : petit duvet gris clair a masque blanc, gros yeux, petite houppe rouge, bec en deux."""
import math
import nord  # noqa: F401
import matieres_nord as MN
import simple
from geo import Model
from dragon import box, P
from formes import chanfrein, lame, fuseau, ovoide

MN.ROBES['pingouin3'] = ((36, 50, 96), (22, 28, 56), (246, 246, 240), (18, 18, 28), (200, 40, 50), (255, 200, 40),
                         (246, 170, 40), (60, 44, 40), (20, 24, 46), (246, 246, 240))
MN.ROBES['pingouin3_bebe'] = ((196, 198, 206), (150, 152, 164), (246, 246, 242), (40, 40, 50), (200, 60, 60), (255, 200, 40),
                              (90, 80, 80), (70, 60, 60), (120, 124, 136), (232, 232, 236))


def teinte(robe):
    def f():
        MN.variante(robe)
        simple.teinte(oeil=(255, 196, 40), blanc=(250, 250, 246), peau=(36, 50, 96) if robe == 'pingouin3' else (196, 198, 206))
    return f


def petale(m, b, base, pointe, larg, cote, mat='g_or', n=6):
    """Petale plat (face d'une pyramide) qui va de la base (milieu du bord) a la pointe, de plus en plus etroit."""
    d = [pointe[i] - base[i] for i in range(3)]
    L = math.sqrt(sum(x * x for x in d))
    for k in range(n):
        t = (k + 0.5) / n
        p = [base[i] + d[i] * k / n for i in range(3)]
        w = max(0.5, larg * (1 - t))
        mm = mat if k < n - 1 else 'g_crete2'
        if cote:
            m.segment(b, p, d, L / n + 0.3, 1.0, w, mm)
        else:
            m.segment(b, p, d, L / n + 0.3, w, 1.0, mm)


def bec4(m, h, y, z, L, r):
    pointe = [0, y, z - L]
    for nom, (dx, dy) in (('bec_haut', (0, 1)), ('bec_bas', (0, -1)), ('bec_cote_l', (1, 0)), ('bec_cote_r', (-1, 0))):
        base = [dx * r, y + dy * r, z]
        m.bone(nom, h, base)
        ins = [pointe[i] * 0.98 + base[i] * 0.02 for i in range(3)]
        petale(m, nom, base, ins, 2 * r, bool(dx))
        # rang de dents sur la face interieure
        d = [pointe[i] - base[i] for i in range(3)]
        for k in range(4):
            t = 0.12 + k * 0.2
            p = [base[i] + d[i] * t - dx * 0.5 * (1 - t) - 0 for i in range(3)]
            p[1] -= dy * 0.5 * (1 - t)
            for e in (-1, 1):
                q = list(p)
                if dx:
                    q[1] += e * r * 0.45 * (1 - t)
                else:
                    q[0] += e * r * 0.45 * (1 - t)
                m.horn(nom, q, [-dx, -dy, -0.2], 1.4 - k * 0.2, 0.5, 'k_tooth', parts=1)
    m.cube(h, [-r * 0.9, y - r * 0.9, z + 0.2], [r * 1.8, r * 1.8, 1.4], 'g_gueule')


def adulte(m):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 4, 0])
    c = 'corps'
    ovoide(m, c, [0, 2.6, 0.8], [0, 18.0, -0.4], 6.8, 'f_fur', n=6, ep=1.0, oeuf=-0.3, bouts=0.5)
    ovoide(m, c, [0, 3.4, -2.6], [0, 16.0, -2.8], 6.1, 's_blanc', n=5, ep=1.0, oeuf=-0.3, bouts=0.5)
    # gorge doree qui se fond dans le blanc
    lame(m, c, [0, 14.0, -6.9], 5.0, 2.4, 0.5, 'g_or', rot=(14, 0, 0))
    lame(m, c, [0, 12.8, -7.2], 3.0, 1.4, 0.5, 'g_or', rot=(10, 0, 0))
    # bandes turquoise irisees entre le dos et le ventre
    for s in (1, -1):
        for k in range(4):
            lame(m, c, P(s, 5.4 - abs(k - 1.5) * 0.4, 5.0 + k * 3.0, -3.2), 1.2, 3.4, 0.5, 'g_turq', rot=(0, s * 60, 0))
    # tete
    m.bone('tete', c, [0, 16.6, -1.0])
    h = 'tete'
    ovoide(m, h, [0, 16.0, 0.2], [0, 24.0, -1.4], 4.9, 'f_fur', n=4, ep=1.0, oeuf=-0.2, bouts=0.55)
    for s in (1, -1):
        lame(m, h, P(s, 3.9, 17.4, -1.0), 2.6, 3.4, 0.6, 'g_or', rot=(10, s * 80, s * -10))       # taches dorees des joues
        box(m, h, s, 2.2, 22.0, -3.6, 3.4, 0.9, 0.6, 'g_turq', pivot=P(s, 4.0, 22.4, -3.4), rotation=[0, s * -40, 0])                                  # masque turquoise
        box(m, h, s, 2.6, 19.4, -3.9, 2.8, 2.8, 0.5, 's_oeil', pivot=P(s, 4.0, 20.8, -3.6), rotation=[0, s * -40, 0])   # gros yeux dores
    # grosse crete de plumes rouges en eventail (de l'avant du crane vers l'arriere)
    for k in range(7):
        z = -2.6 + k * 1.1
        a = -6 - k * 13
        L = 6.0 + (3 - abs(k - 3)) * 1.6
        lame(m, h, [0, 23.4 - k * 0.15, z], 2.6 - k * 0.12, L, 0.6, 'g_crete', rot=(a, 0, 0))
        lame(m, h, [0, 23.4 - k * 0.15, z], 1.2, L + 1.2, 0.5, 'g_crete2', rot=(a - 4, 0, 0))
    for s in (1, -1):
        for k in range(4):
            lame(m, h, P(s, 1.4, 23.0, -1.6 + k * 1.4), 2.0, 5.4 - k * 0.7, 0.5, 'g_crete' if k % 2 == 0 else 'g_crete2',
                 rot=(-18 - k * 16, 0, s * (44 - k * 4)))
    bec4(m, h, 18.8, -4.2, 8.0, 2.5)
    # nageoires bleu nuit bordees de turquoise
    for s in (1, -1):
        a = 'aile_' + ('l' if s > 0 else 'r')
        m.bone(a, c, P(s, 6.0, 15.0, -0.6), [0, 0, s * -8])
        lame(m, a, P(s, 6.3, 15.0, -0.6), 3.6, 11.0, 1.0, 'f_fur', rot=(180, 0, s * -6))
        lame(m, a, P(s, 6.9, 15.0, -0.6), 0.8, 10.4, 1.1, 'g_turq', rot=(180, 0, s * -6))
        p = 'patte_' + ('l' if s > 0 else 'r')
        m.bone(p, 'root', P(s, 2.6, 3.4, 0.0))
        box(m, p, s, 1.6, 1.0, -1.0, 2.0, 3.0, 2.0, 'f_fur_dark')
        box(m, p, s, 0.6, 0.0, -4.4, 4.0, 1.0, 5.0, 'g_or')
        for k in range(3):
            m.horn(p, P(s, 1.2 + k * 1.4, 0.4, -4.4), [0, -0.2, -1], 1.0, 0.5, 'f_claw', parts=1)
    m.bone('queue', c, [0, 4.0, 5.6])
    lame(m, 'queue', [0, 4.0, 5.4], 3.6, 4.2, 0.8, 'f_fur_dark', rot=(-118, 0, 0))


def bebe(m):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 2, 0])
    c = 'corps'
    ovoide(m, c, [0, 1.2, 0.4], [0, 8.0, -0.2], 3.9, 'f_fur', n=4, ep=1.0, bouts=0.55)
    ovoide(m, c, [0, 2.0, -1.0], [0, 7.0, -1.2], 2.8, 'f_fur_light', n=3, ep=1.0, bouts=0.5)
    m.bone('tete', c, [0, 7.6, -0.4])
    h = 'tete'
    ovoide(m, h, [0, 7.2, 0.2], [0, 14.0, -0.8], 4.0, 'f_fur', n=4, ep=1.0, bouts=0.6)
    for s in (1, -1):
        box(m, h, s, 0.2, 9.0, -4.3, 3.2, 3.6, 0.6, 'f_fur_light')                         # masque blanc
        box(m, h, s, 0.8, 10.4, -4.6, 2.2, 2.2, 0.4, 's_oeil')
    for k in range(3):                                                                     # petite houppe rouge
        lame(m, h, [0, 13.6, -1.2 + k * 0.8], 1.4, 2.4 - k * 0.4, 0.5, 'g_crete', rot=(-10 - k * 25, 0, 0))
    m.bone('bec_haut', h, [0, 9.6, -3.8])
    m.horn('bec_haut', [0, 9.6, -3.8], [0, -0.3, -1], 2.8, 1.7, 'g_or', parts=2)
    m.bone('bec_bas', h, [0, 8.7, -3.6])
    m.horn('bec_bas', [0, 8.7, -3.6], [0, 0.2, -1], 2.4, 1.4, 'g_or', parts=2)
    m.cube(h, [-0.9, 8.6, -4.0], [1.8, 1.4, 0.6], 'g_gueule')
    for s in (1, -1):
        a = 'aile_' + ('l' if s > 0 else 'r')
        m.bone(a, c, P(s, 3.4, 6.8, -0.2), [0, 0, s * -20])
        lame(m, a, P(s, 3.6, 7.0, -0.2), 1.8, 4.2, 0.6, 'f_fur', rot=(180, 0, s * -10))
        p = 'patte_' + ('l' if s > 0 else 'r')
        m.bone(p, 'root', P(s, 1.4, 1.6, 0.0))
        box(m, p, s, 0.4, 0.0, -2.6, 2.2, 0.8, 3.0, 'f_fur_dark')
        box(m, p, s, 0.9, 0.6, -0.8, 1.2, 1.4, 1.2, 'f_fur_dark')


def build(petit=False):
    m = Model('pinguin_bebe' if petit else 'pinguin')
    (bebe if petit else adulte)(m)
    chanfrein(m, seuil=1.6, frac=0.22, maxi=1.0, sauf=('f_eye', 's_oeil', 'g_gueule', 'g_or', 'g_bleu', 'g_crete', 'g_crete2',
                                                         'g_turq', 'k_tooth'))
    return m
