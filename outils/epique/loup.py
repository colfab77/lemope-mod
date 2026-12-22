"""Loup a corne (Amarok des neiges, compagnon du joueur) et Volf (Fenrir aile, boss de zone).
Meme base : grand loup anguleux, poitrail profond, criniere en couronnes de meches.  Les os portent les memes noms
que les quadrupedes du Grand Nord (anim_nord.quadrupede et volf)."""
import math
from geo import Model
from formes_epique import P, cote, plume, chaine, aile


def couronne(m, b, centre, r, n, L, larg, mats, monte=0.45, a0=-180, a1=180, ry=1.0):
    """Couronne de meches autour d'un axe z : elles partent vers l'arriere et s'ecartent."""
    for k in range(n):
        a = a0 + (a1 - a0) * (k + 0.5) / n
        t = math.radians(a)
        p = [centre[0] - math.sin(t) * r, centre[1] + math.cos(t) * r * ry, centre[2] + (k % 2) * 0.8]
        plume(m, b, p, [0, monte, 1], L * (1.0 if k % 2 else 0.86), larg, mats[k % len(mats)], roll=a)


def pattes(m, volf):
    for s in (1, -1):
        e, a, mn = 'epaule_' + cote(s), 'avpatte_' + cote(s), 'main_' + cote(s)
        m.mirror_group('av')
        m.bone(e, 'corps', P(s, 5.6, 24, -9))
        m.segment(e, P(s, 6.0, 28.5, -8), [0, -1, -0.12], 11, 4.6, 9.0, 'w_flanc')
        m.segment(e, P(s, 6.2, 19.5, -9), [0, -1, 0.14], 8.5, 4.0, 5.6, 'w_flanc')
        m.bone(a, e, P(s, 6.2, 12.4, -8))
        m.segment(a, P(s, 6.2, 13.4, -8), [0, -1, -0.10], 10.6, 3.0, 3.6, 'w_ventre' if not volf else 'w_dos')
        for k in range(3):                                            # fanons au coude
            plume(m, a if k else e, P(s, 6.2, 15.4 - k * 2.6, -6.4), [0, -0.9, 0.75], 6.4 - k, 3.4, 'w_m_ventre')
        m.bone(mn, a, P(s, 6.2, 3.2, -9))
        m.cube(mn, [s * 6.2 - 2.5, 0, -13.4], [5, 2.8, 6.6], 'w_flanc' if not volf else 'w_griffe')
        for k in range(4):
            x = 6.2 + (k - 1.5) * 1.35
            m.cube(mn, [s * x - 0.6, 0, -14.6], [1.2, 2.0, 2.2], 'w_ventre' if not volf else 'w_griffe')
            m.horn(mn, P(s, x, 1.0, -14.4), [0, -0.25, -1], 2.4 if not volf else 3.6, 0.9, 'w_griffe', parts=2)
        m.mirror_group('gl')
        m.segment(e, P(s, 8.6, 28.4, -8), [0, -1, -0.12], 7.6, 0.3, 7.6, 'w_glyphe', faces=['east', 'west'])
        m.mirror_group('ar')
        cu, ti, pi = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(cu, 'corps', P(s, 4.8, 24, 11))
        m.segment(cu, P(s, 5.0, 27, 12.5), [0, -1, -0.36], 12.5, 4.6, 10.0, 'w_flanc')
        m.segment(cu, P(s, 5.2, 18, 8.4), [0, -1, -0.16], 5.6, 3.8, 6.4, 'w_flanc')
        for k in range(3):                                            # culotte : longues meches derriere la cuisse
            plume(m, cu, P(s, 5.8, 24.5 - k * 4.0, 15.4 - k * 1.6), [s * 0.14, -0.8, 1], 9.0 - k, 5.6, ('w_m_dos', 'w_m_flanc', 'w_m_ventre')[k], droit=True)
            plume(m, cu, P(s, 5.0, 24.5 - k * 4.0, 15.4 - k * 1.6), [s * 0.10, -0.8, 1], 9.0 - k, 5.0, ('w_m_dos', 'w_m_flanc', 'w_m_ventre')[k])
            plume(m, cu, P(s, 7.4, 27.0 - k * 1.2, 8.4 + k * 3.2), [s * 0.05, -0.75, 0.8], 8.6, 5.0, ('w_m_flanc', 'w_m_dos', 'w_m_flanc')[k], droit=True)
        m.segment(cu, P(s, 7.7, 20.4, 9.6), [0, -1, -0.3], 5.6, 0.3, 5.6, 'w_glyphe', faces=['east', 'west'])
        m.bone(ti, cu, P(s, 5.2, 13.4, 7))
        m.segment(ti, P(s, 5.2, 14.6, 6.6), [0, -0.8, 1], 9.4, 3.0, 3.8, 'w_flanc')
        plume(m, ti, P(s, 5.2, 10.6, 12.6), [0, -0.25, 1], 5.4, 3.4, 'w_m_flanc')
        m.bone(pi, ti, P(s, 5.2, 8.6, 13.6))
        m.segment(pi, P(s, 5.2, 9.6, 13.8), [0, -1, -0.22], 8.4, 2.4, 2.8, 'w_ventre' if not volf else 'w_dos')
        m.cube(pi, [s * 5.2 - 2.2, 0, 7.6], [4.4, 2.4, 6.0], 'w_flanc' if not volf else 'w_griffe')
        for k in range(3):
            x = 5.2 + (k - 1) * 1.4
            m.horn(pi, P(s, x, 1.0, 7.8), [0, -0.25, -1], 2.8, 1.0, 'w_griffe', parts=2)
        m.mirror_group(None)


def loup(m, volf):
    m.bone('root', None, [0, 0, 0])
    c = 'corps'
    m.bone(c, 'root', [0, 22, 0])
    chaine(m, c, [[0, 24, 17], [0, 23.4, 8], [0, 23, -3], [0, 24, -14]], [(10, 11), (9, 10.5), (13, 15.5)], ['w_dos', 'w_flanc', 'w_flanc'])
    m.segment(c, [0, 30.6, -13], [0, -0.09, 1], 29, 6.0, 2.0, 'w_dos')
    m.cube(c, [-4.6, 14.4, -13.4], [9.2, 3, 12], 'w_ventre')
    # flancs : trois rangs de longues meches couchees ; dos : meches herissees
    for s in (1, -1):
        m.mirror_group('fl')
        for r in range(3):
            for k in range(6):
                z = -9 + k * 4.4 + (r % 2) * 1.6
                x = (6.7, 6.6, 5.6, 4.9, 5.2, 5.4)[k] + (2 - r) * 0.12
                plume(m, c, P(s, x, 18.6 + r * 3.9, z), [s * 0.06, -0.55 + r * 0.1, 1], 9.5, 5.4, ('w_m_ventre', 'w_m_flanc', 'w_m_dos')[r],
                      droit=True, roll=s * 8)
        for k in range(5):                                             # ventre qui pend
            plume(m, c, P(s, 3.2, 16.4 + k * 0.7, -9 + k * 4), [s * 0.12, -1, 0.7], 6.5 - k * 0.5, 4.4, 'w_m_ventre')
        m.mirror_group(None)
    for k in range(7):
        plume(m, c, [0, 31.4 - k * 0.35, -9 + k * 4.0], [0, 0.55, 1], 8.6 - k * 0.4, 5.0, 'w_m_dos')
        plume(m, c, [0, 31.0 - k * 0.35, -8 + k * 4.0], [0, 0.8, 1], 7.4 - k * 0.5, 5.0, 'w_m_dos', droit=True)
    # cou bas et puissant, criniere en trois couronnes
    m.bone('cou', c, [0, 25, -12])
    chaine(m, 'cou', [[0, 24.5, -10], [0, 28, -19], [0, 30.5, -24]], [(11, 12.5), (8.6, 9.4)], 'w_flanc')
    mats = ('w_m_flanc', 'w_m_ventre') if not volf else ('w_m_dos', 'w_pl_dos')
    couronne(m, 'cou', [0, 25.6, -13], 7.2, 15, 15, 6.0, mats, 0.34, ry=1.1)
    couronne(m, 'cou', [0, 27.4, -17], 6.4, 14, 13.5, 5.6, ('w_m_ventre', 'w_m_dos') if not volf else ('w_pl_flanc', 'w_m_dos'), 0.48, ry=1.05)
    couronne(m, 'cou', [0, 29.4, -21], 5.0, 12, 11, 4.8, mats, 0.66)
    for k in range(3):                                                  # jabot
        for i in range(3 - k % 2):
            x = (i - (2 - k % 2) / 2) * 3.4
            plume(m, 'cou', [x, 23.4 - k * 3.2, -22.6 + k * 3.8], [x * 0.05, -1, 0.35], 9, 4.8, 'w_m_ventre')
            plume(m, 'cou', [x, 23.0 - k * 3.2, -21.0 + k * 3.8], [x * 0.05, -1, 0.5], 8, 5.0, 'w_m_ventre', droit=True)
    # tete en coin : crane plat, arcades en lame, long museau
    h = 'tete'
    m.bone(h, 'cou', [0, 30, -23])
    m.cube(h, [-4.4, 27.6, -30.4], [8.8, 7.0, 9], 'w_flanc')
    m.segment(h, [0, 34.6, -22], [0, -0.14, -1], 9.4, 6.4, 1.6, 'w_dos')
    chaine(m, h, [[0, 31.8, -29.6], [0, 31.0, -35], [0, 30.2, -40]], [(5.8, 4.6), (4.6, 3.6)], ['w_flanc', 'w_ventre'], chev=0.5)
    m.segment(h, [0, 34.0, -29.6], [0, -0.16, -1], 10.4, 2.6, 1.0, 'w_dos')
    m.cube(h, [-1.6, 30.8, -41.2], [3.2, 2.0, 1.8], 'w_nez')
    m.bone('machoire', h, [0, 28.6, -28])
    j = 'machoire'
    chaine(m, j, [[0, 27.8, -27.4], [0, 27.4, -33], [0, 27.2, -38.6]], [(5.4, 2.4), (3.8, 1.9)], 'w_ventre', chev=0.4)
    m.cube(j, [-1.9, 28.6, -38.0], [3.8, 0.5, 10], 'w_gueule')
    m.cube(h, [-2.1, 28.9, -39.0], [4.2, 0.5, 10], 'w_gueule')
    plume(m, j, [0, 26.6, -32], [0, -1, 0.7], 5.6, 3.8, 'w_m_ventre')
    for s in (1, -1):
        m.mirror_group('te')
        m.cube(h, [2.7 if s > 0 else -4.9, 31.9, -31.0], [2.2, 1.5, 2.6], 'w_lueur', pivot=P(s, 4.0, 32.4, -30), rotation=[-10, 0, s * 14])
        m.cube(h, [3.5 if s > 0 else -4.95, 31.85, -31.1], [1.45, 1.6, 0.8], 'w_nez', pivot=P(s, 4.0, 32.4, -30), rotation=[-10, 0, s * 14])
        m.segment(h, P(s, 1.8, 33.6, -33.6), [s * 0.34, 0.34, 1], 9.4, 2.0, 1.5, 'w_dos')                 # arcade
        for k in range(3):                                                # joues
            plume(m, h, P(s, 4.2, 32.4 - k * 2.2, -27.6), [s * 0.45, 0.1 - k * 0.38, 1], 8.6 - k * 0.6, 4.2, ('w_m_dos', 'w_m_flanc', 'w_m_ventre')[k], droit=True)
        m.horn(h, P(s, 1.7, 29.4, -38.8), [s * 0.06, -1, 0.05], 3.8, 1.1, 'w_croc', parts=2)
        for k in range(3):
            m.horn(h, P(s, 2.2 + k * 0.2, 29.0, -36.2 + k * 2.0), [0, -1, 0], 1.5, 0.7, 'w_croc', parts=1)
        m.horn(j, P(s, 1.3, 28.0, -37.8), [s * 0.1, 1, 0], 2.6, 0.9, 'w_croc', parts=2)
        o = 'oreille_' + cote(s)
        q = P(s, 3.4, 34.2, -23.4)
        m.bone(o, h, q)
        d = [s * 0.42, 1.0, 0.42]
        for i, (l0, l1, e_) in enumerate(((0, 3.6, 4.4), (3.2, 6.2, 3.3), (5.8, 8.4, 2.1), (8.0, 10.2, 1.0))):
            g = math.sqrt(d[0] ** 2 + 1 + d[2] ** 2)
            m.segment(o, [q[j] + d[j] / g * l0 for j in range(3)], d, l1 - l0, e_, 1.5 - i * 0.25, 'w_dos')
            if i < 3:
                m.segment(o, [q[j] + d[j] / g * (l0 + 0.4) + (0, 0, -0.35)[j] for j in range(3)], d, l1 - l0, e_ * 0.55, 1.4 - i * 0.25, 'w_ventre')
        plume(m, o, [q[0], q[1], q[2] + 0.8], [s * 0.5, 0.7, 1], 7.0, 4.4, 'w_m_flanc')
        m.mirror_group(None)
    pattes(m, volf)
    # queue en grand panache
    m.bone('queue1', c, [0, 26, 16])
    chaine(m, 'queue1', [[0, 26, 15.5], [0, 25, 25]], [(4.4, 4.4)], 'w_dos')
    m.bone('queue2', 'queue1', [0, 25, 25])
    chaine(m, 'queue2', [[0, 25, 24.6], [0, 21.5, 34]], [(4.0, 4.0)], 'w_flanc')
    if not volf:
        couronne(m, 'queue1', [0, 25.6, 18], 1.8, 7, 12, 5.0, ('w_m_dos', 'w_m_flanc'), 0.34)
        couronne(m, 'queue2', [0, 25, 24], 1.9, 8, 13, 5.4, ('w_m_flanc', 'w_m_ventre'), 0.30)
        couronne(m, 'queue2', [0, 22.6, 30], 1.6, 7, 13, 5.0, ('w_m_ventre',), 0.12)
    else:
        couronne(m, 'queue1', [0, 25.6, 18], 1.8, 7, 11, 4.6, ('w_m_dos', 'w_m_flanc'), 0.34)
        for k in range(7):
            x = k - 3
            plume(m, 'queue2', [x * 0.5, 23.6, 28], [x * 0.16, -0.30, 1], 21 - abs(x) * 1.6, 5.4, 'w_pl_bout' if k % 2 else 'w_pl_dos', roll=x * -5)


def corne_torsadee(m, b, base, d, L, courbe, n=11):
    """Grande corne : deux torons de cristal enroules autour d'un coeur lumineux, qui se rejoignent en pointe."""
    p, d = list(base), list(d)
    for k in range(n):
        t = k / n
        l = L / n
        g = math.sqrt(sum(x * x for x in d))
        u = [x / g for x in d]
        q = [p[i] + u[i] * l for i in range(3)]
        m.segment(b, p, u, l + 0.3, 1.5 * (1 - t) + 0.3, 1.5 * (1 - t) + 0.3, 'w_lueur')
        for i in range(2):
            a, a2 = k * 0.85 + i * math.pi, (k + 1) * 0.85 + i * math.pi
            r, r2 = 1.25 * (1 - t) + 0.1, 1.25 * (1 - t - 1 / n) + 0.1
            # repere autour de l'axe : x monde et la normale dans le plan yz
            v = [0, -u[2], u[1]]
            A = [p[j] + (math.cos(a) if j == 0 else 0) * r + v[j] * math.sin(a) * r for j in range(3)]
            B = [q[j] + (math.cos(a2) if j == 0 else 0) * r2 + v[j] * math.sin(a2) * r2 for j in range(3)]
            e = 2.3 * (1 - t) + 0.5
            m.segment(b, A, [B[j] - A[j] for j in range(3)], l + 0.7, e, e, 'w_lame')
        p = q
        d = [u[i] + courbe[i] for i in range(3)]


def build(volf=False):
    m = Model('volf' if volf else 'loup_licorn')
    loup(m, volf)
    h, c = 'tete', 'corps'
    if not volf:
        m.bone('corne', h, [0, 34.4, -29])
        corne_torsadee(m, 'corne', [0, 34.0, -29.4], [0, 0.62, -0.8], 22, (0, 0.05, 0.025))
        for k in range(5):                                                # collier d'eclats a la base de la corne
            a = math.radians(-80 + k * 40)
            m.horn('corne', [math.sin(a) * 2.0, 34.4 + 0.5 * math.cos(a), -29.0 + math.cos(a) * 1.6], [math.sin(a) * 0.8, 0.8, 0.2 + math.cos(a) * 0.6], 3.6, 1.2, 'w_lame', parts=2)
        for s in (1, -1):                                                 # eclats de glace aux epaules
            m.mirror_group('ec')
            for (x, y, z, d, L, e) in ((6.8, 29.6, -10, (.5, 1, .8), 9.5, 2.4), (7.6, 28, -6.5, (.7, .8, 1), 7.5, 2.0), (7.4, 28.4, -12.6, (.8, .8, .3), 6, 1.8)):
                m.horn('epaule_' + cote(s), P(s, x, y, z), [s * d[0], d[1], d[2]], L, e, 'w_lame', parts=3)
            m.mirror_group(None)
        return m
    # ------------------------------------------------------------------ Volf : cornes de belier, collier brise, ailes
    for s in (1, -1):
        m.mirror_group('vo')
        m.horn(h, P(s, 3.4, 34.4, -26.5), [s * 0.7, 0.75, 0.5], 16, 3.4, 'w_corne', bend=(s * 0.02, -0.10, 0.22), parts=7)
        m.horn(h, P(s, 4.4, 31.6, -26), [s * 0.9, 0.05, 0.3], 9, 2.2, 'w_corne', bend=(0, -0.12, -0.24), parts=5)
        # fers brises aux pattes avant
        a = 'avpatte_' + cote(s)
        m.cube(a, [s * 6.2 - 2.4, 5.0, -11.4], [4.8, 2.6, 5.4], 'e_fer')
        for k in range(3):
            m.cube(a, [s * 8.9 - 0.4, 3.6 - k * 1.9, -9.4 + (k % 2) * 0.5], [0.8 + (k % 2) * 0.8, 2.2, 1.6 - (k % 2) * 0.8], 'e_fer')
        # ailes : bien en arriere des epaules, plumes vers l'arriere
        m.mirror_group('ai')
        aile(m, s, c, P(s, 5.0, 30, -5), (19, 22, 18), (22, 27, 36), ('w_pl_flanc', 'w_pl_dos', 'w_pl_bout', 'w_pl_bout'), 'w_dos', ep_os=4.4,
             nb=(5, 6, 8))
        m.horn('aile2_' + cote(s), P(s, 24, 32.6, -8.4), [s * 0.3, 0.5, -1], 6, 2.0, 'w_griffe', parts=3)
        m.mirror_group(None)
    # collier de Fenrir : anneau de fer runique, chaine rompue
    for k in range(10):
        a = math.radians(k * 36)
        p = [math.sin(a) * 7.6, 26.6 + math.cos(a) * 8.0, -15.6]
        m.cube('cou', [p[0] - 2.7, p[1] - 1.2, p[2] - 2.0], [5.4, 2.4, 4.4], 'e_fer', pivot=p, rotation=[0, 0, -k * 36])
        if k % 2 == 0:
            q = [math.sin(a) * 8.6, 26.6 + math.cos(a) * 9.0, -15.6]
            m.cube('cou', [q[0] - 0.9, q[1] - 0.9, q[2] - 0.9], [1.8, 1.8, 1.8], 'w_lueur', pivot=q, rotation=[0, 0, -k * 36 + 45])
    for k in range(5):
        m.cube('cou', [-1.2 + 0.7 * (k % 2), 15.8 - k * 2.4, -17.4 + 0.7 * ((k + 1) % 2)], [2.4 - 1.4 * (k % 2), 3.0, 1.0 + 1.4 * (k % 2)], 'e_fer')
    for k in range(5):                                                    # epines d'os sur l'echine
        m.horn(c, [0, 31.6, -8 + k * 5.4], [0, 1, 0.7], 6.4 - k * 0.6, 2.2, 'w_corne', parts=2)
    return m
