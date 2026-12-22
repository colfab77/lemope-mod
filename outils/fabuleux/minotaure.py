"""Minotaure, gardien du donjon : colosse dresse, bronze vert-de-gris grave d'un labyrinthe, hache double.
Se distingue du Taureau Celeste (quadrupede aile, or et lapis) : debout, brun de terre, une corne brisee, des braises."""
import math
from geo import Model
from formes_fab import P, cote, lame, membre, pelage, poutre, corne, anneau, plus

AV = (0, 0, -1)
H = (0, 1, 0)


def build():
    m = Model('minotaure')
    m.bone('root', None, [0, 0, 0])
    c = 'corps'
    m.bone(c, 'root', [0, 26, 3])
    membre(m, c, [[0, 22, 3.4], [0, 29, 3]], [(14.6, 11)], 't_sombre')
    # ceinture : disque-labyrinthe, lanieres de cuir et pagne
    anneau(m, c, [0, 28.4, 3], [0, 1, 0], 7.4, 10, 3.4, 1.8, 't_cuir', AV)
    anneau(m, c, [0, 28.4, 3], [0, 1, 0], 8.0, 10, 1.0, 1.4, 't_bronze', AV)
    poutre(m, c, [0, 28.6, -4.4], AV, 2.0, 8.8, 8.8, 't_bronze2')
    m.cube(c, [-4.5, 24.1, -7.2], [9, 9, 1.4], 't_rune')
    for k in range(4):
        a = math.radians(45 + k * 90)
        m.cube(c, [math.sin(a) * 6.2 - 1, 28.6 + math.cos(a) * 6.2 - 1, -7.4], [2, 2, 1.8], 't_bronze', pivot=[math.sin(a) * 6.2, 28.6 + math.cos(a) * 6.2, -6.4], rotation=[0, 0, 45])
    for k in range(3):
        lame(m, c, [(k - 1) * 3.2, 25, -5.4 + 0.3 * (k % 2)], [(k - 1) * 0.05, -1, -0.04], AV, 15 - abs(k - 1) * 2, 4.4, 't_pagne')
        lame(m, c, [(k - 1) * 4.2, 26.4, 9.6], [(k - 1) * 0.05, -1, 0.12], (0, 0, 1), 15 - abs(k - 1) * 2, 5, 't_pagne')
    for s in (1, -1):
        m.mirror_group('pt')
        for k in range(4):
            a = math.radians(50 + k * 28)
            n = [s * math.sin(a), 0, -math.cos(a)]
            p = [n[0] * 8.2, 27.4, 3 + n[2] * 7.6]
            f = poutre(m, c, p, [n[0] * 0.25, -1, n[2] * 0.2], 8.6, 3.4, 0.9, 't_cuir', n)
            poutre(m, c, plus(f, (0.3, n), (1.6, H)), [n[0] * 0.25, -1, n[2] * 0.2], 2.6, 2.6, 1.2, 't_bronze', n)
        m.mirror_group(None)
    # torse
    t = 'torse'
    m.bone(t, c, [0, 29, 3])
    membre(m, t, [[0, 28.6, 3], [0, 36, 2]], [(14, 10)], 't_peau')
    membre(m, t, [[0, 35, 2.4], [0, 43, 1], [0, 51, -2]], [(21, 14), (25, 15.6)], ['t_poil', 't_sombre'])
    for r in range(3):
        for s in (1, -1):
            m.mirror_group('ab%d' % r)
            poutre(m, t, P(s, 3.0, 30.4 + r * 2.8, -2.4 - r * 0.35), [0, 1, -0.10], 2.6, 5.2, 1.6, 't_peau', AV)
            m.mirror_group(None)
    for s in (1, -1):
        m.mirror_group('pec')
        poutre(m, t, P(s, 5.4, 38.4, -5.8), [0, 1, -0.28], 9.4, 10.4, 3.4, 't_peau', AV)
        m.mirror_group(None)
    # baudrier et anneau
    poutre(m, t, [-10.4, 49.2, -10.2], [1, -1.0, 0.24], 24, 3.0, 1.0, 't_cuir', AV)
    anneau(m, t, [-0.4, 39.4, -8.6], AV, 2.4, 8, 1.4, 1.2, 't_bronze')
    # criniere : bosse et cascade dans le dos
    for r in range(6):
        nb = 7 - r % 2
        for k in range(nb):
            x = (k - (nb - 1) / 2) * 3.6
            y, z = ((53.6, -5), (53.2, 0), (50, 5.2), (45, 7.6), (40, 8.4), (35.4, 8.2))[r]
            lame(m, t, [x, y - abs(x) * 0.12, z], [x * 0.05, 0.1 - r * 0.32, 0.9], [x * 0.05, 1, 0.3 * r], 11, 5.4, 't_m_sombre' if r % 2 else 't_m')
    for s in (1, -1):
        m.mirror_group('fl')
        for r in range(3):
            for k in range(3):
                lame(m, t, P(s, 10.8 + r * 0.7, 37 + r * 4.4, 7 - k * 4.4), [s * 0.12, -1, 0.15], [s, 0.2, 0], 8, 5.4, 't_m')
        m.mirror_group(None)
    # cou massif et barbe tressee
    m.bone('cou', t, [0, 48, -6])
    membre(m, 'cou', [[0, 47, -3], [0, 50.4, -14]], [(14, 14)], 't_sombre', H)
    for r, (y, z, ray, L) in enumerate(((49, -7, 8.0, 12), (50.2, -11.4, 7.4, 11))):
        for k in range(15):
            a = math.radians(k * 24 + r * 12)
            n = [math.sin(a), math.cos(a), 0]
            bas = n[1] < -0.35
            lame(m, 'cou', [n[0] * ray, y + n[1] * ray, z + (k % 2)], [n[0] * 0.45, n[1] * 0.4 - 0.35 * (1 - abs(n[1])) - (0.6 if bas else 0), 0.3 if bas else 1], [n[0], n[1], -0.4], L if not bas else 5.6, 5.4, 't_m' if (k + r) % 2 else 't_m_sombre')
    h = 'tete'
    m.bone(h, 'cou', [0, 50.6, -13])
    m.cube(h, [-6, 47, -23], [12, 9.6, 11], 't_poil')
    m.cube(h, [-6.6, 54.6, -22.4], [13.2, 3.2, 8], 't_sombre')
    membre(m, h, [[0, 50.6, -22], [0, 48.8, -28], [0, 47.0, -32.6]], [(9.0, 8), (7.8, 6.8)], ['t_poil', 't_poil'], H, 0.8)
    m.cube(h, [-4.3, 44.4, -34.4], [8.6, 5.4, 3.6], 't_mufle')
    lame(m, h, [0, 55.6, -23.6], [0, -0.42, -1], [0, 1, -0.4], 8, 5, 't_tache')
    for k in range(5):                                                         # frange entre les cornes
        x = (k - 2) * 2.4
        lame(m, h, [x, 58, -20.6], [x * 0.06, -0.75, -0.65], [0, 0.6, -1], 7.4 - abs(k - 2), 3.6, 't_m_sombre')
        lame(m, h, [x, 58, -19.6], [x * 0.12, 0.3, 1], [0, 1, 0], 9, 4, 't_m_sombre')
    j = 'machoire'
    m.bone(j, h, [0, 45.6, -20])
    membre(m, j, [[0, 44.4, -18.6], [0, 42.8, -26], [0, 42.2, -32.8]], [(8.0, 4), (6.4, 3)], ['t_poil', 't_clair'], H, 0.6)
    m.cube(j, [-2.8, 44.0, -32.4], [5.6, 0.5, 9], 't_gueule')
    for k in range(4):
        m.cube(j, [-2.9 + k * 1.5, 43.6, -33.2], [1.2, 1.7, 1.0], 't_dent')
    for k in range(3):                                                         # barbe nouee de bronze
        x = (k - 1) * 2.6
        f = corne(m, j, [x, 42, -25 - (k == 1) * 2], [x * 0.03, -1, 0.10], 9 + (k == 1) * 3, 2.4, 't_sombre', n=3, pointe=0.8)
        m.cube(j, [f[0] - 1.4, f[1] - 0.4, f[2] - 1.4], [2.8, 1.8, 2.8], 't_bronze')
        lame(m, j, f, [0, -1, 0.05], AV, 4, 3, 't_m')
    for s in (1, -1):
        m.mirror_group('te')
        m.cube(h, [3.9 if s > 0 else -6.4, 51.6, -24.2], [2.5, 1.7, 2.4], 't_oeil', pivot=P(s, 5, 52.4, -23), rotation=[0, 0, s * 14])
        poutre(m, h, P(s, 2.4, 53.6, -26), [s * 0.46, 0.2, 1], 8, 3.4, 2.4, 't_sombre', H)
        m.cube(h, [s * 3.1 - 0.9, 46.4, -34.9], [1.9, 1.7, 2.4], 't_nez', pivot=P(s, 3.1, 47.2, -34.4), rotation=[0, 0, s * -18])
        # oreilles tombantes
        o = 'oreille_' + cote(s)
        m.bone(o, h, P(s, 6.2, 52.4, -15))
        poutre(m, o, P(s, 6.0, 52.4, -15.4), [s, -0.32, 0.3], 7.6, 3.6, 1.4, 't_poil', (0, 1, -0.6))
        poutre(m, o, P(s, 7.0, 51.8, -15.9), [s, -0.32, 0.3], 6, 2.0, 1.2, 't_mufle', (0, 1, -0.6))
        lame(m, o, P(s, 9, 51, -14.8), [s, -0.8, 0.4], [0, 0.6, -1], 7, 4, 't_m')
        m.mirror_group(None)
        # cornes : grande lyre ; la droite est brisee et cerclee
        if s > 0:
            corne(m, h, P(s, 5.4, 56, -18.6), [s, 0.12, -0.12], 33, 6.2, 't_corne', (-s * 0.13, 0.27, -0.13), 11, 0.2)
        else:
            f = corne(m, h, P(s, 5.4, 56, -18.6), [s, 0.12, -0.12], 15, 6.2, 't_corne', (-s * 0.13, 0.27, -0.13), 5, 0.72)
            for k in range(3):
                corne(m, h, [f[0] + (k - 1) * 1.0, f[1] - 0.4, f[2] + (k % 2) * 0.8], [s * 0.45 + (k - 1) * 0.1, 0.9, -0.4], 2.2 + k % 2 * 1.4, 1.3, 't_corne2', n=1)
        for q, r in ((8.6, 3.8), (12.0, 3.6)):
            m.cube(h, [s * q - 0.8, 56.3 + (q - 8) * 0.16 - r, -19.2 - r + 0.2], [1.6, 2 * r, 2 * r], 't_bronze', pivot=P(s, q, 56.4, -19), rotation=[0, 0, s * (14 if q < 10 else 26)])
    anneau(m, h, [0, 43.4, -35.2], [0, 0.35, -1], 2.4, 8, 0.9, 0.9, 't_bronze', a0=70, a1=290)
    for s in (1, -1):
        # ---------------------------------------------------------------- bras
        b, a, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        ep, co, po = P(s, 14.6, 47.6, -1.4), P(s, 18.6, 35, 1), P(s, 19, 23.6, -5)
        m.mirror_group('br')
        m.bone(b, t, ep)
        membre(m, b, [P(s, 13.6, 50, -1.8), P(s, 16.6, 42, 0), co], [(11, 12), (8.4, 9)], ['t_peau', 't_peau'])
        m.mirror_group(None)
        if s < 0:                                                              # l'epauliere remplace la fourrure a gauche
            pelage(m, b, P(s, 13.6, 52, -1.8), P(s, 17.6, 38, 0.4), 11, 12, ('t_m_sombre', 't_m'), 3, 8, 5.2, ecart=0.10, fin=0.45)
        m.mirror_group('br2')
        m.bone(a, b, co)
        membre(m, a, [co, po], [(8, 8.6)], 't_peau')
        pelage(m, a, co, po, 8, 8.6, 't_m', 2, 6.4, 4.6, ecart=0.16, fin=0.3, faces='SEO')
        n = repere_axe(co, po)
        for q in (0.42, 0.62, 0.82):                                           # canon d'avant-bras grave
            z = [co[i] + (po[i] - co[i]) * q for i in range(3)]
            anneau(m, a, z, n, 4.9 - q * 0.5, 8, 2.3, 1.2, 't_bronze' if q != 0.62 else 't_bronze2', AV)
        poutre(m, a, [co[0], co[1] - 3.4, co[2] - 6.0], n, 9.6, 6.4, 1.6, 't_grecque', (0, 0.3, -1))
        m.bone(mn, a, po)
        poutre(m, mn, P(s, 19, 24.4, -4.6), [0, -1, -0.3], 5.6, 7.6, 6, 't_peau', AV)
        for k in range(4):                                                     # poing ferme autour du manche
            q = 24 - 0.6 * k
            z = -10.4 + k * 0
            m.cube(mn, [s * 19 - 3.6 + k * 1.85, 17.4, -9.8], [1.7, 3.4, 4.6], 't_peau')
            m.cube(mn, [s * 19 - 3.6 + k * 1.85, 16.4, -6.6], [1.7, 2.6, 4.4], 't_mufle')
        poutre(m, mn, P(s, 15.4, 21.6, -5), [-s * 0.1, -0.7, -1], 5, 2.2, 2.4, 't_peau')
        m.mirror_group(None)
        # ---------------------------------------------------------------- pattes de taureau
        cu, ti, pi = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        ha, ge, ja, ch = P(s, 5.6, 25, 3.4), P(s, 8.6, 15.4, -2), P(s, 8.6, 8.6, 6), P(s, 8.6, 3, 3)
        m.mirror_group('ja')
        m.bone(cu, c, ha)
        membre(m, cu, [ha, ge], [(9.4, 11)], 't_poil')
        pelage(m, cu, P(s, 5.8, 25.6, 3.6), ge, 9.4, 11, ('t_m_sombre', 't_m', 't_m'), 4, 7.4, 5.2, ecart=0.10, faces='SEO')
        pelage(m, cu, P(s, 5.8, 25.6, 3.6), ge, 9.4, 11, 't_m_sombre', 2, 6.4, 5.2, ecart=0.06, faces='N', fin=0.4)
        m.bone(ti, cu, ge)
        membre(m, ti, [ge, ja], [(6.4, 7)], 't_poil', H)
        pelage(m, ti, ge, ja, 6.4, 7, 't_m', 3, 6, 4.8, H, ecart=0.14, faces='NEO')
        poutre(m, ti, P(s, 8.6, 21.6, -7.4), [0, -1, 0.10], 10, 7.6, 1.8, 't_grecque', AV)      # genouillere
        corne(m, ti, P(s, 8.6, 17.4, -7.6), [0, 0.3, -1], 4, 2.2, 't_bronze', n=3)
        m.bone(pi, ti, ja)
        membre(m, pi, [ja, ch], [(5, 5.4)], 't_sombre')
        for k in range(10):                                                    # fanons
            an = math.radians(k * 36)
            v = [math.sin(an), 0, math.cos(an)]
            lame(m, pi, [ch[0] + v[0] * 2.6, 6.8 + (k % 2) * 0.7, 3.6 + v[2] * 2.8], [v[0] * 0.42, -1, v[2] * 0.42], v, 6, 3.6, 't_m')
        for q in (-1, 1):
            m.cube(pi, [s * 8.6 + q * 2.05 - 1.95, 0, -3.4], [3.9, 3.6, 8], 't_sabot')
            m.cube(pi, [s * 8.6 + q * 2.05 - 1.8, 0, -4.4], [3.6, 2.2, 1.4], 't_sabot')
        m.mirror_group(None)
    # epauliere gauche : trois lames gravees et des pointes ; a droite, un simple fer brise
    b = 'bras_l'
    for k in range(3):
        poutre(m, b, [(13.4, 18.8, 22.0)[k], (56.6, 53.0, 47.2)[k], -9.2 + k * 0.5], [0, 0, 1], 16 - k, (9.6, 8.6, 8.0)[k], 2.0, 't_rune' if k == 1 else 't_grecque', ((0.22, 0.85, 2.6)[k], 1, 0))
    for k in range(3):
        corne(m, b, [15.4, 56.6, -6.4 + k * 4.8], [0.55, 1, (k - 1) * 0.15], 8 - (k != 1) * 2, 2.6, 't_corne2', (0.06, 0, 0), 4, 0.25)
    anneau(m, 'bras_r', [-17, 41, 0], [-0.25, -1, 0.12], 5.8, 8, 2.6, 1.6, 't_fer', AV)
    for k in range(5):
        l = k % 2
        m.cube('bras_r', [-23.4 - 0.5 * l, 38.4 - k * 2.5, -0.6 - 0.6 * (1 - l)], [1.0 + 1.0 * l, 3.2, 2.2 - 1.2 * l], 't_fer')
    # queue
    m.bone('queue1', c, [0, 26, 8.4])
    membre(m, 'queue1', [[0, 26, 8], [0, 20, 14]], [(2.4, 2.4)], 't_poil', H)
    m.bone('queue2', 'queue1', [0, 20, 14])
    membre(m, 'queue2', [[0, 20, 14], [0, 11, 16]], [(2.0, 2.0)], 't_poil', H)
    pelage(m, 'queue2', [0, 14, 15.4], [0, 10, 16.2], 2, 2, 't_m_sombre', 3, 7, 3.6, H, ecart=0.28)
    hache(m)
    return m


def repere_axe(p, q):
    return [q[i] - p[i] for i in range(3)]


def hache(m):
    """Labrys : manche a travers le poing droit, deux lames en croissant, coeur de braise."""
    b = 'hache'
    x, y, z = -19, 19, -7.2
    m.bone(b, 'main_r', [x, y, z])
    d = [0, 0.10, -1]                                                          # vers l'avant, le poids en tete
    tete = [x, y + 2.9, z - 29]
    membre(m, b, [[x, y - 1.9, z + 19], tete, [x, y + 3.6, z - 36]], [(2.2, 2.2)] * 2, 't_manche', H)
    for k in range(6):
        m.cube(b, [x - 1.5, y - 1.2 + (5 - k) * 0.0 - 0.3, z + 4 + k * 2.2], [3.0, 2.6, 1.0], 't_cuir')
    m.cube(b, [x - 2, y - 4, z + 18.4], [4, 4, 3], 't_bronze', pivot=[x, y - 2, z + 19], rotation=[0, 0, 45])
    m.cube(b, [x - 2.4, tete[1] - 2.8, tete[2] - 4.2], [4.8, 5.6, 8.4], 't_bronze2')
    m.cube(b, [x - 2.9, tete[1] - 2.0, tete[2] - 2.0], [5.8, 4, 4], 't_oeil', pivot=tete, rotation=[45, 0, 0])
    corne(m, b, [x, tete[1] + 0.8, tete[2] - 6], d, 7, 2.6, 't_acier', n=4, pointe=0.2)
    for s in (1, -1):
        for i in range(7):                                                     # croissant : eclats rayonnants
            a = math.radians((i - 3) * 17)
            u = [0, s * math.cos(a), math.sin(a)]
            p0 = [x, tete[1] + s * 2.4, tete[2] + math.sin(a) * 4]
            L = 9.6 + abs(i - 3) * 1.15
            f = poutre(m, b, p0, u, L, 1.5, 5.6, 't_bronze2' if i % 2 else 't_grecque', (0, 0, 1)) if abs(i - 3) < 3 else poutre(m, b, plus(p0, (3, u)), u, L - 3, 1.4, 5.0, 't_acier', (0, 0, 1))
            poutre(m, b, plus(f, (-0.6, u)), u, 3.4, 0.8, 6.6, 't_acier', (0, 0, 1))
    for k in range(3):
        lame(m, b, [x + (k - 1) * 0.8, tete[1] - 2.6, tete[2] + 6.4], [(k - 1) * 0.15, -1, 0.1], [1, 0, 0.3 * (k - 1)], 11 - k * 2, 2.6, 't_pagne')
