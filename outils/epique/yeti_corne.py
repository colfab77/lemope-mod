"""Yeti cyclope : la deuxieme espece que les aventuriers appellent « yeti », sans aucun lien avec le Grand Yeti.

Le Grand Yeti est blanc, trapu, a deux cornes de glace et marche sur ses poings.  Celui-ci est haut, voute, debout sur deux jambes,
couvert d'un long poil sombre au bout givre : un seul oeil, une seule corne, et des mains immenses aux doigts interminables.
"""
import math
import matieres_epique
import texture
from geo import Model
from formes_epique import P, cote, plume, chaine

#        dos, flanc, ventre, bout des meches, peau, peau claire, iris, coeur de l'iris
PELAGES = {
    'brun': ((50, 36, 34), (92, 66, 54), (142, 108, 84), (214, 214, 220), (74, 78, 98), (112, 116, 136), (236, 128, 20), (255, 224, 110)),
    'nuit': ((26, 28, 44), (50, 56, 82), (88, 98, 130), (190, 208, 232), (92, 74, 88), (134, 112, 122), (206, 40, 40), (255, 160, 96)),
    'cendre': ((92, 92, 98), (142, 142, 146), (188, 186, 184), (240, 242, 246), (62, 60, 72), (98, 94, 106), (70, 170, 60), (220, 255, 130)),
    'roux': ((86, 34, 18), (146, 66, 30), (196, 116, 62), (240, 214, 180), (66, 62, 74), (104, 96, 106), (70, 150, 236), (206, 244, 255)),
}


def pelage(nom):
    dos, flanc, ventre, bout, peau, clair, iris, coeur = PELAGES[nom]
    f = matieres_epique._fonce
    d = {
        'y_dos': ('poil', dos, f(dos, 0.6)), 'y_flanc': ('poil', flanc, f(flanc, 0.66)), 'y_ventre': ('poil', ventre, f(ventre, 0.72)),
        'y_m_dos': ('meche', f(dos, 0.8), dos, flanc), 'y_m_flanc': ('meche', dos, flanc, ventre), 'y_m_ventre': ('meche', flanc, ventre, bout),
        'y_m_givre': ('meche', dos, flanc, bout),
        'y_peau': ('peau', peau, f(peau, 0.72)), 'y_clair': ('peau', clair, peau), 'y_ride': ('peau', f(peau, 0.62), f(peau, 0.45)),
        'y_corne': ('corne', (250, 242, 222), (222, 202, 164)), 'y_corne2': ('corne', (206, 186, 150), (150, 122, 96)), 'y_corne3': ('corne', (92, 82, 84), (54, 46, 54)),
        'y_ongle': ('corne', (70, 60, 62), (24, 20, 26)), 'y_dent': ('corne', (238, 226, 196), (184, 156, 108)),
        'y_blanc': ('peau', (226, 212, 186), (196, 150, 126)), 'y_iris': ('iris', iris, coeur, (14, 8, 12)),
        'y_vide': ('peau', (24, 12, 18), (12, 6, 10)), 'y_gueule': ('peau', (136, 34, 44), (84, 14, 28)),
        'y_glace': ('glace', (160, 214, 240), (240, 252, 255)), 'y_bois': ('bois', (122, 88, 54), (76, 52, 34)),
        'y_plume': ('plume', (190, 60, 50), (214, 90, 70), (240, 230, 220)),
    }
    matieres_epique.MATIERES.update(d)
    for n, v in d.items():
        texture.PAL[n] = v[1]


pelage('brun')


def manteau(m, b, centre, rx, rz, n, L, larg, mats, evase=0.22, a0=0, a1=360, decale=0.0):
    """Rang de meches qui pendent autour d'un axe vertical (angle 0 = dos, 180 = face)."""
    for k in range(n):
        t = math.radians(a0 + (a1 - a0) * (k + 0.5 + decale) / n)
        si, co = math.sin(t), math.cos(t)
        x = math.copysign(abs(si) ** 0.65, si) * rx
        z = math.copysign(abs(co) ** 0.65, co) * rz
        mat = mats(math.degrees(t) % 360, k) if callable(mats) else mats[k % len(mats)]
        plume(m, b, [centre[0] + x, centre[1] - (k % 2) * 0.9, centre[2] + z], [si * evase, -1, co * evase], L * (1.0 if k % 2 else 0.88), larg, mat)


def jambe(m, s):
    c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
    m.mirror_group('ja')
    m.bone(c, 'bassin', P(s, 5.6, 32, 1), (0, 0, s * 3))
    m.segment(c, P(s, 5.6, 34, 1), [s * 0.10, -1, -0.20], 17.5, 8.6, 10, 'y_flanc')
    for r in range(3):
        manteau(m, c, P(s, 5.8 + r * 0.5, 34 - r * 4.4, 0.6 - r * 0.9), 4.6, 5.4, 8, 10.5, 5.6, ('y_m_flanc', 'y_m_dos') if r < 2 else ('y_m_ventre', 'y_m_flanc'), 0.16,
                decale=0.5 * (r % 2))
    m.bone(t, c, P(s, 7.2, 18, -2.4))
    m.segment(t, P(s, 7.2, 19, -2.6), [s * 0.02, -1, 0.26], 15.5, 6.0, 6.8, 'y_flanc')
    for r in range(2):
        manteau(m, t, P(s, 7.3, 17.4 - r * 4.4, -2.0 + r * 1.2), 3.6, 4.0, 7, 9.4 - r, 5.0, ('y_m_dos', 'y_m_flanc') if r == 0 else ('y_m_givre', 'y_m_ventre'), 0.26, decale=0.5 * r)
    m.bone(p, t, P(s, 7.4, 4.4, 1.2), (0, 0, -s * 3))
    m.cube(p, [s * 7.6 - 3.8, 0, -6.4], [7.6, 3.8, 11.4], 'y_peau')
    m.cube(p, [s * 7.6 - 3.2, 3.2, -4.4], [6.4, 1.8, 7.4], 'y_dos')
    for k in range(4):                                                # orteils ; le gros cote interieur
        x = 7.6 + (k - 1.5) * 2.0
        g = 1.0 if k else 1.25
        m.segment(p, P(s, x, 1.5, -5.6), [s * (k - 1.5) * 0.07, -0.06, -1], 4.6 * g, 1.8 * g, 2.6 * g, 'y_clair')
        m.horn(p, P(s, x + (k - 1.5) * 0.3, 1.5, -9.6 * (1 + 0.1 * (k == 0))), [0, -0.28, -1], 2.8, 1.5, 'y_ongle', parts=2)
    for k in range(3):                                                # poils sur le cou-de-pied
        plume(m, p, P(s, 7.6 + (k - 1) * 2.2, 5.4, -3.0), [s * (k - 1) * 0.15, -0.55, -1], 5.2, 3.4, 'y_m_givre')
    m.mirror_group(None)


def doigt(m, s, main, k, base, d, longs, ep):
    """Doigt en trois phalanges articulees (os a, b, c), jointures noueuses, ongle long."""
    par, p = main, list(base)
    for i, L in enumerate(longs):
        n = 'doigt%d%s_%s' % (k, 'abc'[i], cote(s))
        m.bone(n, par, p)
        g = math.sqrt(sum(x * x for x in d[i]))
        u = [x / g for x in d[i]]
        e = ep * (1 - 0.14 * i)
        m.segment(n, [p[j] - u[j] * 0.5 for j in range(3)], u, 1.9, e + 0.55, e + 0.55, 'y_ride')          # jointure
        _, fin = m.segment(n, p, u, L + 0.3, e, e, 'y_peau' if i < 2 else 'y_clair')
        p, par = [p[j] + u[j] * L for j in range(3)], n
    m.horn(par, [p[j] - u[j] * 0.6 for j in range(3)], u, 5.0, ep * 0.72, 'y_ongle', bend=(0, -0.05, 0.16), parts=3)


def bras(m, s):
    b, v, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
    m.mirror_group('br')
    m.bone(b, 'torse', P(s, 11.5, 57.5, -1), (0, 0, s * 8))
    m.cube(b, [s * 13.2 - 4.6, 52.6, -6.4], [9.2, 8.8, 10.6], 'y_dos', pivot=P(s, 13.2, 57, -1), rotation=[0, 0, -s * 14])
    m.segment(b, P(s, 13.2, 57, -1), [s * 0.24, -1, 0.10], 17.5, 6.6, 7.4, 'y_flanc')
    for r in range(3):
        manteau(m, b, P(s, 13.4 + r * 1.0, 60.4 - r * 5.0, -1 + r * 0.4), 5.0 - r * 0.5, 5.4 - r * 0.6, 9, 12, 6.0,
                (('y_m_dos',), ('y_m_flanc', 'y_m_dos'), ('y_m_givre', 'y_m_flanc'))[r], 0.24, decale=0.5 * (r % 2))
    m.bone(v, b, P(s, 17.2, 41, 0.6), (14, 0, 0))
    m.segment(v, P(s, 17.2, 42.4, 0.8), [s * 0.02, -1, -0.38], 17, 5.4, 6.0, 'y_flanc')
    for r in range(3):                                                # longues franges de l'avant-bras
        manteau(m, v, P(s, 17.3, 41.4 - r * 4.2, 0.4 - r * 1.6), 3.4, 3.6, 8, 10.5 + r * 0.6, 5.0, (('y_m_dos', 'y_m_flanc'), ('y_m_flanc',), ('y_m_givre', 'y_m_ventre'))[r],
                0.24, decale=0.5 * (r % 2))
    for k in range(4):                                                # voile de poils sous l'avant-bras
        plume(m, v, P(s, 17.4, 40 - k * 3.4, 3.0 - k * 1.2), [0, -1, 0.55], 11 - k * 0.6, 5.0, 'y_m_givre', droit=True)
    m.mirror_group('mn')
    m.bone(mn, v, P(s, 17.5, 26.6, -5.4), (-8, 0, 0))
    m.segment(mn, P(s, 17.5, 28.0, -5.0), [0, -1, -0.22], 4.4, 4.6, 5.0, 'y_peau')
    m.segment(mn, P(s, 17.6, 24.6, -5.8), [0, -1, -0.22], 7.4, 3.4, 8.4, 'y_peau')                         # paume, dos de la main dehors
    m.segment(mn, P(s, 16.0, 24.0, -5.9), [0, -1, -0.22], 6.2, 0.8, 6.8, 'y_clair')
    for k in range(4):                                                # quatre doigts en eventail (de l'index, devant, au petit doigt)
        z = -11.0 + k * 2.55
        o = (1.5 - k) * -0.15
        L = (1.0, 1.10, 1.04, 0.86)[k]
        doigt(m, s, mn, k + 1, P(s, 17.6, 17.8 + (0.5 if k in (0, 3) else 0), z), ([s * 0.16, -1, o - 0.10], [s * 0.02, -1, o * 0.6 - 0.10], [-s * 0.20, -1, -0.06]),
              (6.4 * L, 5.4 * L, 3.6 * L), 2.0)
    doigt(m, s, mn, 5, P(s, 15.8, 23.0, -9.4), ([-s * 0.42, -0.75, -0.8], [-s * 0.16, -1, -0.45], [0, -1, 0.0]), (5.0, 4.2, 3.0), 2.1)   # pouce
    for k in range(3):                                                # poils sur le dos de la main
        plume(m, mn, P(s, 19.6, 26.4, -8.6 + k * 2.8), [s * 0.16, -1, -0.2 + k * 0.05], 6.4, 3.6, 'y_m_givre', droit=True)
    m.mirror_group(None)


def tete(m):
    h = 'tete'
    m.bone('cou', 'torse', [0, 58, -4])
    m.segment('cou', [0, 56.5, -3], [0, 0.42, -1], 9, 10, 10.5, 'y_dos')
    m.bone(h, 'cou', [0, 60, -9])
    m.cube(h, [-6.4, 57.4, -19], [12.8, 12.4, 13], 'y_flanc')
    m.cube(h, [-5.0, 69.2, -17], [10, 2.0, 10], 'y_dos')
    m.cube(h, [-5.6, 56.8, -20.2], [11.2, 11.6, 1.8], 'y_peau')
    # l'oeil unique : orbite, globe, iris (os a part, il suit le regard), paupieres
    Y, Z = 64.2, -20.2
    m.cube(h, [-4.7, Y - 4.3, Z - 0.5], [9.4, 8.6, 1.0], 'y_ride')
    m.cube(h, [-3.9, Y - 3.5, Z - 1.1], [7.8, 7.0, 1.4], 'y_blanc')
    m.bone('iris', h, [0, Y, Z + 3])
    m.cube('iris', [-3.0, Y - 3.0, Z - 1.4], [6.0, 6.0, 0.3], 'y_iris', faces=['north'])
    m.bone('paupiere', h, [0, Y + 4.5, Z])                              # l'animation l'etire vers le bas pour cligner
    m.cube('paupiere', [-4.4, Y + 2.3, Z - 1.9], [8.8, 2.2, 2.4], 'y_clair')
    m.bone('paupiere_bas', h, [0, Y - 3.4, Z])
    m.cube('paupiere_bas', [-4.2, Y - 4.3, Z - 1.7], [8.4, 1.4, 2.2], 'y_clair')
    for k, l in enumerate((8.0, 6.6)):                                # cernes sous l'oeil
        m.cube(h, [-l / 2, Y - 5.5 - k * 1.0, Z - 0.7 + k * 0.2], [l, 0.5, 0.8], 'y_ride')
    # nez ecrase, large gueule
    m.cube(h, [-2.6, 56.6, -22.2], [5.2, 2.6, 2.6], 'y_ride')
    m.cube(h, [-1.6, 58.6, -21.6], [3.2, 1.4, 1.8], 'y_peau')
    m.cube(h, [-6.0, 54.8, -20.8], [12, 2.6, 11], 'y_clair')
    m.cube(h, [-4.4, 54.5, -20.0], [8.8, 0.6, 7], 'y_gueule')
    j = 'machoire'
    m.bone(j, h, [0, 56, -10])
    m.cube(j, [-6.4, 49.8, -21.6], [12.8, 4.2, 12.4], 'y_peau')
    m.cube(j, [-4.8, 53.9, -20.6], [9.6, 0.5, 8], 'y_gueule')
    m.cube(j, [-2.2, 54.1, -19.8], [4.4, 0.9, 8.6], 'e_langue')
    m.cube(j, [-6.7, 52.6, -22.0], [13.4, 1.4, 1.8], 'y_ride')
    for s in (1, -1):
        m.mirror_group('te')
        m.segment(h, P(s, 0.0, 68.0, -21.0), [s, 0.34, 0.14], 8.2, 3.8, 2.6, 'y_peau')                          # arcade qui se releve
        m.segment(h, P(s, 0.0, 69.4, -21.4), [s, 0.34, 0.14], 8.0, 3.4, 1.6, 'y_flanc')
        m.cube(h, [s * 5.4 - 1.0, 57.0, -21.0], [2.0, 5.4, 1.8], 'y_clair', pivot=P(s, 5.4, 59, -20), rotation=[0, 0, s * 16])   # pommettes
        m.cube(h, [s * 1.5 - 0.6, 57.0, -22.4], [1.2, 1.1, 0.4], 'y_vide')
        m.cube(j, [s * 5.7 - 0.6, 53.4, -20.6], [1.2, 1.8, 10.4], 'y_ride')                                    # commissure, ferme le cote de la gueule
        m.horn(j, P(s, 5.4, 53.0, -21.6), [s * 0.75, 1, -0.45], 8.6, 2.3, 'y_dent', bend=(-s * 0.30, 0.1, 0.12), parts=4)          # defenses du bas
        for k in range(3):
            m.horn(j, P(s, 0.9 + k * 1.5, 53.6, -21.4), [0, 1, 0], 1.3 + (k == 1) * 0.9, 0.9, 'y_dent', parts=1)
            m.horn(h, P(s, 0.9 + k * 1.6, 55.2, -20.2), [0, -1, 0], 1.6 + (k == 2) * 1.6, 1.1, 'y_dent', parts=2)
        # oreilles tombantes, dechirees
        o = 'oreille_' + cote(s)
        m.bone(o, h, P(s, 6.2, 67, -13))
        for i, (l, e_) in enumerate(((4.4, 4.2), (4.0, 3.0), (3.2, 1.6))):
            q = P(s, 7.0 + (0, 4.2, 8.0)[i], 67 + (0, 0.9, 0.7)[i], -13 + i * 1.0)
            m.segment(o, q, [s, (0.22, -0.05, -0.5)[i], 0.22], l, 1.2, e_, 'y_peau')
            if i < 2:
                m.segment(o, [q[0], q[1], q[2] - 0.35], [s, (0.22, -0.05)[i], 0.22], l, 0.9, e_ * 0.5, 'y_ride')
        plume(m, o, P(s, 8.0, 67.6, -12.4), [s, -0.35, 0.35], 9.0, 4.0, 'y_m_flanc')
        # longues meches qui encadrent la face
        for k in range(4):
            plume(m, h, P(s, 6.0 + (k % 2) * 0.7, 69.0 - k * 1.8, -18.4 + k * 2.8), [s * (0.34 + 0.05 * k), -1, 0.05 * k], 15.5 - k * 0.6, 5.0, ('y_m_flanc', 'y_m_dos')[k % 2], droit=k == 0)
            plume(m, h, P(s, 6.6, 61.0 - k * 0.8, -17.6 + k * 2.6), [s * 0.3, -1, 0.1 * k], 12.5, 4.8, ('y_m_ventre', 'y_m_givre')[k % 2])
        m.mirror_group(None)
    # barbe : trois rangs qui tombent du menton
    for r in range(3):
        n = 5 - r
        for k in range(n):
            x = (k - (n - 1) / 2) * 2.8
            plume(m, j, [x, 51.6 - r * 1.2, -21.4 + r * 3.2], [x * 0.05, -1, -0.16 + r * 0.1], 11.5 + r * 2.6 - abs(x) * 0.5, 4.2, ('y_m_givre', 'y_m_ventre', 'y_m_flanc')[r])
    for x, L in ((-3.4, 5.2), (0.6, 7.0), (3.8, 4.4)):                # glacons pris dans la barbe
        m.horn(j, [x, 50.2, -22.0], [0, -1, 0.0], L, 1.3, 'y_glace', parts=3)
    # criniere sur la nuque
    for r in range(4):
        for k in range(5):
            x = (k - 2) * 3.0
            plume(m, h, [x, 71.4 - r * 1.2, -13 + r * 3.0], [x * 0.10, 0.30 - r * 0.3, 1], 11 + r * 1.0, 5.2, ('y_m_dos', 'y_m_flanc')[(r + k) % 2], roll=-x * 5)
    corne(m, h)


def corne(m, h):
    """La corne : une seule, enorme, plantee au-dessus de l'oeil, bourrelets de croissance, fendue, givre au pied."""
    b = 'corne'
    m.bone(b, h, [0, 70, -16.5])
    p, d = [0, 69.4, -17.0], [0, 0.95, -0.62]
    n = 11
    for k in range(n):
        t = k / n
        e = 6.0 * (1 - t) ** 0.8 + 0.5
        g = math.sqrt(sum(x * x for x in d))
        u = [x / g for x in d]
        L = 2.7
        m.segment(b, p, u, L + 0.4, e, e, ('y_corne3', 'y_corne2', 'y_corne2', 'y_corne')[min(3, k * 4 // n)])
        if k < 8:
            m.segment(b, [p[i] + u[i] * 0.2 for i in range(3)], u, 0.9, e + 0.8, e + 0.8, 'y_corne3')
        p = [p[i] + u[i] * L for i in range(3)]
        d = [u[0], u[1] + 0.02, u[2] + 0.105]
    for k in range(9):                                                # touffe qui enserre le pied
        a = math.radians(k * 40)
        plume(m, h, [math.sin(a) * 3.2, 69.8, -16.6 + math.cos(a) * 3.2], [math.sin(a) * 0.9, 0.25 if k not in (4, 5) else 0.05, math.cos(a) * 0.9], 5.8, 4.2, ('y_m_dos', 'y_m_flanc')[k % 2])
    for a, L in ((-70, 4.6), (60, 3.6), (150, 5.0), (-140, 3.4)):
        t = math.radians(a)
        m.horn(b, [math.sin(t) * 2.8, 70.6, -17.2 + math.cos(t) * 2.8], [math.sin(t) * 0.6, 1, math.cos(t) * 0.6 - 0.3], L, 1.5, 'y_glace', parts=2)


def build():
    m = Model('yeti_corne')
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 32, 1])
    m.segment('bassin', [0, 30, 1.6], [0, 1, 0], 9, 13.6, 10, 'y_dos')
    m.bone('torse', 'bassin', [0, 38, 1.4])
    chaine(m, 'torse', [[0, 37, 1.6], [0, 47, 1.6], [0, 59, -0.8]], [(14.0, 11.0), (21.0, 14.0)], ['y_flanc', 'y_flanc'])
    m.segment('torse', [0, 58.4, 4.6], [0, 0.30, -1], 11, 19, 6.0, 'y_dos')                       # bosse des epaules

    def robe_torse(r):
        def mat(a, k):
            face = abs(a - 180) < 52
            if r >= 4:
                return 'y_m_givre' if k % 2 else ('y_m_ventre' if face else 'y_m_flanc')
            if face:
                return ('y_m_ventre', 'y_m_flanc')[(k + r) % 2]
            return ('y_m_dos', 'y_m_flanc')[(k + r) % 3 == 0]
        return mat
    for r, (y, rx, rz, z) in enumerate(((60.5, 9.6, 7.0, -0.8), (55.5, 11.0, 7.6, 0.0), (50.5, 9.8, 7.3, 0.8), (45.5, 8.4, 6.6, 1.4), (40.5, 7.6, 6.0, 1.6))):
        manteau(m, 'torse', [0, y, z], rx, rz, 14, 12.5, 6.4, robe_torse(r), 0.22, decale=0.5 * (r % 2))
    manteau(m, 'bassin', [0, 36.6, 1.6], 7.6, 5.8, 12, 11, 6.0, robe_torse(4), 0.20)
    for r in range(3):                                                # poils herisses de la bosse
        for k in range(5):
            x = (k - 2) * 4.0
            plume(m, 'torse', [x, 62.6 - r * 1.4, -3 + r * 3.4], [x * 0.05, 0.42 - r * 0.42, 1], 11, 6.2, ('y_m_dos', 'y_m_flanc')[(r + k) % 2], roll=-x * 3)
    # trois fleches brisees d'aventuriers, oubliees dans le dos
    for (x, y, z, d, L) in ((5.6, 57, 7.2, (.35, .55, 1), 12), (-4.0, 52, 7.6, (-.3, .3, 1), 10), (8.6, 61, 3.0, (.6, .9, .7), 9)):
        g = math.sqrt(sum(v * v for v in d))
        _, f = m.segment('torse', [x, y, z], list(d), L, 0.8, 0.8, 'y_bois')
        q = [f[i] - d[i] / g * 3.4 for i in range(3)]
        for ro in (0, 90):
            m.segment('torse', q, list(d), 3.6, 2.6, 0.2, 'y_plume', roll=ro, faces=['up', 'down'])
    tete(m)
    for s in (1, -1):
        bras(m, s)
        jambe(m, s)
    return m
