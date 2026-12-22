"""Les betes du peuple des feuilles : moineau geant, scolopendre, araignee-loup (montures) et le colibri geant (libre)."""
import math
import matieres_feuilles  # noqa: F401
import formes_epique as FE
from formes_epique import plume
from formes_feuilles import Model, S, add, sub, norme, barre, bloc, chaine, pave, paire, cote, feuille, agrandir

# vol sur place : corps redresse, bec a l'horizontale, queue pendante
HOVER = {'corps': (42, 0, 0, 0, 6, 0), 'cou': (-22, 0, 0, 0, 0, 0), 'tete': (-20, 0, 0, 0, 0, 0), 'queue': (-10, 0, 0, 0, 0, 0),
         'aile_l': (0, 0, 24, 0, 0, 0), 'aile_r': (0, 0, -24, 0, 0, 0), 'aile3_l': (0, 0, 10, 0, 0, 0), 'aile3_r': (0, 0, -10, 0, 0, 0)}
RANGS = {
    'moineau': dict(nom='Moineau géant', e=1.55, vue=(42, -8), caches=('aile',)),
    'scolopendre': dict(nom='Scolopendre', e=1.25, vue=(58, -30)),
    'araignee': dict(nom='Araignée-loup', e=1.35, vue=(30, -24)),
    'colibri': dict(nom='Colibri géant', e=1.3, pose=HOVER, vue=(38, -6)),
}
CLASSES = list(RANGS)


def selle(m, os_, c, w, L, incl=0.0, mats=('v_f_hetre', 'v_f_lance')):
    """Selle de feuilles : tapis de grandes feuilles, siege d'ecorce, pommeau en bourgeon."""
    x, y, z = c
    m.bone('harnais', os_, c)
    h = 'harnais'
    for s in (1, -1):
        for k in range(3):
            feuille(m, h, [x, y + 0.5, z - L * 0.32 + k * L * 0.32], [s, 0.1, (k - 1) * 0.25], [0, 1, 0], w * 0.95, L * 0.5, mats[k % 2], 4, (0, -0.42, 0))
    r = (incl, 0, 0)
    pave(m, h, [x, y + 1.0, z], [w * 0.42, 1.2, L * 0.7], 'v_bois', r)
    pave(m, h, [x, y + 1.9, z + L * 0.02], [w * 0.36, 0.9, L * 0.5], 'v_mousse', r)
    pave(m, h, [x, y + 2.4, z + L * 0.36], [w * 0.40, 2.8, 1.1], 'v_bois', (incl - 14, 0, 0))
    m.horn(h, [x, y + 1.4, z - L * 0.34], [0, 1, -0.3], 3.6, 1.3, 'v_bois', bend=(0, 0, 0.3), parts=3)
    pave(m, h, [x, y + 5.2, z - L * 0.36], [1.5, 1.9, 1.5], 'v_pollen', (0, 45, 0))
    return h


def petales(m, os_, c, axe, r, mat='v_p_rose', L=3.0):
    """Petite fleur-clochette suspendue (lanterne)."""
    for k in range(5):
        a = k * 2 * math.pi / 5
        o = [math.sin(a), 0, math.cos(a)]
        feuille(m, os_, add(c, o, 0.3), add(axe, o, 0.4), o, L, r, mat, 2, [o[0] * 0.2, 0, o[2] * 0.2])
    pave(m, os_, add(c, axe, 1.4), [0.9, 1.2, 0.9], 'v_pollen')


# ================================================================== moineau
def moineau():
    m = Model('moineau_geant')
    m.bone('root', None, [0, 0, 0])
    c = 'corps'
    m.bone(c, 'root', [0, 14, 2])
    chaine(m, c, [[0, 14.5, 15], [0, 14.6, 9], [0, 14.8, 1], [0, 16.6, -6], [0, 19.6, -10.5]],
           [(8, 7), (13, 12), (15.4, 14.6), (13, 12.6)], ['v_moineau', 'v_moineau', 'v_moineau', 'v_moineau_joue'], u=(0, 1, 0))
    pave(m, c, [0, 9.0, 0.5], [11, 4, 12], 'v_moineau_joue')
    pave(m, c, [0, 14.4, 1], [16.6, 9, 11], 'v_moineau')
    pave(m, c, [0, 21.6, 1.5], [11, 2, 14], 'v_moineau_brun', (10, 0, 0))
    for r in range(4):                                                  # manteau brun raye de noir
        for k in range(4 + r % 2):
            x = (k - (3 + r % 2) / 2) * 3.2
            plume(m, c, [x, 24.0 - r * 1.3 - abs(x) * 0.12, -6 + r * 4.2], [x * 0.04, -0.16, 1], 9.0, 3.8, 'v_pl_noir' if (k + r) % 2 else 'v_pl_brun', roll=x * -5)
    for r in range(5):                                                  # bavette noire puis poitrail clair
        n = (5, 6, 7, 7, 6)[r]
        for k in range(n):
            x = (k - (n - 1) / 2) * 2.4
            plume(m, c, [x, 24.0 - r * 3.0, -16.6 + max(0, r - 1) * 1.1 + abs(x) * 0.36], [x * 0.05, -1, 0.02 + r * 0.12], 6.6, 3.6, 'v_pl_bavette' if r < 3 and abs(x) < 4.4 - r * 1.3 else 'v_pl_clair')
    for s in (1, -1):                                                   # flancs duveteux
        for r in range(2):
            for k in range(3):
                plume(m, c, S(s, [7.4 - r * 1.4, 11.4 - r * 2.6, -5 + k * 4.6]), [s * 0.12, -0.55, 1], 7.4, 3.8, 'v_pl_clair', droit=True, roll=s * 12)
    # tete ronde
    m.bone('cou', c, [0, 20, -9])
    pave(m, 'cou', [0, 22, -10.4], [11, 6, 9], 'v_moineau_joue', (18, 0, 0))
    h = 'tete'
    m.bone(h, 'cou', [0, 23, -10])
    q = lambda *a: [a[0], 27 + a[1], -12 + a[2]]
    pave(m, h, q(0, 0, 0), [10.4, 7.4, 10.0], 'v_moineau_joue')
    pave(m, h, q(0, 0.4, 0.4), [11.4, 4.8, 7.6], 'v_moineau_joue')
    pave(m, h, q(0, 0.2, 3.6), [9.4, 7.0, 4.6], 'v_moineau_brun')
    pave(m, h, q(0, 3.4, -0.2), [9.8, 2.4, 10.4], 'v_moineau_gris')
    pave(m, h, q(0, 2.4, -4.4), [5.6, 2.6, 1.8], 'v_moineau_gris')
    pave(m, h, q(0, 4.8, 0.6), [7.2, 1.2, 7.2], 'v_moineau_gris')
    pave(m, h, q(0, -2.9, -3.0), [7.4, 2.4, 5.4], 'v_moineau_noir')                            # gorge noire
    for s in (1, -1):
        pave(m, h, q(s * 5.35, 2.2, 1.2), [1.0, 2.0, 8.6], 'v_moineau_brun')                   # bandeau marron
        pave(m, h, q(s * 4.7, 1.0, -3.6), [1.6, 1.9, 3.6], 'v_moineau_noir')                   # trait de l'oeil
        pave(m, h, q(s * 5.0, 1.2, -3.3), [1.6, 2.7, 2.7], 'v_perle')
        pave(m, h, q(s * 5.8, -1.6, 0.9), [0.5, 2.2, 2.6], 'v_moineau_noir')                   # tache de la joue
        plume(m, h, q(s * 4.8, 3.2, -3.4), [s * 0.2, 0.12, 1], 6.4, 2.4, 'v_pl_brun', roll=s * -20)
        plume(m, h, q(s * 4.4, -1.4, 3.4), [s * 0.45, -0.3, 1], 6.0, 3.2, 'v_pl_clair', droit=True)
    for k in range(5):                                                  # petite huppe ebouriffee
        x = (k - 2) * 1.6
        plume(m, h, q(x, 5.2, -1.5 + (k % 2) * 1.6), [x * 0.12, 0.42, 1], 6.4, 2.6, 'v_pl_noir' if k % 2 else 'v_pl_brun', roll=x * -10)
    chaine(m, h, [q(0, 0.7, -4.4), q(0, 0.4, -7.4), q(0, -0.1, -9.8)], [(5.0, 3.6), (3.4, 2.4)], 'v_bec_gris', u=(0, 1, 0))
    m.horn(h, q(0, -0.1, -9.4), [0, -0.3, -1], 3.4, 2.1, 'v_bec_gris', parts=2)
    m.bone('machoire', h, q(0, -0.8, -4.4))
    chaine(m, 'machoire', [q(0, -1.3, -4.4), q(0, -1.1, -7.0), q(0, -0.9, -9.0)], [(4.2, 1.9), (2.4, 1.3)], 'v_bec_gris', u=(0, 1, 0))
    for s in (1, -1):
        b = 'pliee_' + cote(s)                                          # aile repliee, barre blanche
        m.bone(b, c, S(s, [7, 21, -5]))
        for k in range(5):
            plume(m, b, S(s, [8.8, 12.2 + k * 1.9, 2.0]), [s * -0.10, -0.06 + k * 0.03, 1], 17.5 - k * 0.6, 3.4, 'v_pl_noir' if k % 2 else 'v_pl_brun', droit=True, roll=s * 8)
        for k in range(5):
            plume(m, b, S(s, [9.2, 12.0 + k * 2.1, -3.0]), [s * -0.02, -0.16 + k * 0.03, 1], 11.0, 3.6, 'v_pl_brun', droit=True, roll=s * 8)
        for k in range(5):
            plume(m, b, S(s, [9.5, 12.8 + k * 2.0, -4.6]), [s * 0.0, -0.22 + k * 0.03, 1], 6.6, 3.4, 'v_pl_clair', droit=True, roll=s * 8)
        for k in range(4):
            plume(m, b, S(s, [9.7, 14.4 + k * 2.0, -8.0]), [s * 0.02, -0.25 + k * 0.03, 1], 7.0, 3.6, 'v_pl_brun', droit=True, roll=s * 8)
        bloc(m, b, S(s, [8.4, 21.4, -8.6]), [0, -0.12, 1], [0, 1, 0], 11, 2.2, 5.0, 'v_moineau_brun')
        FE.aile(m, s, c, S(s, [6, 21, -5]), (12, 14, 12), (15, 17, 21), ('v_pl_brun', 'v_pl_clair', 'v_pl_brun', 'v_pl_noir'), 'v_moineau_brun', ep_os=3.2)
        p = 'patte_' + cote(s)
        m.bone(p, 'root', S(s, [4, 9, 2]))
        barre(m, p, S(s, [4, 10, 3]), S(s, [4.2, 6.2, 1.2]), 4.4, 5.0, 'v_moineau')
        barre(m, p, S(s, [4.2, 6.6, 1.4]), S(s, [4.3, 1.0, 2.6]), 1.6, 1.6, 'v_patte')
        for k in (-1, 0, 1):
            dr = norme([s * 0.1 + k * 0.42, 0, -1])
            bloc(m, p, [s * 4.3, 0.9, 2.6], dr, [0, 1, 0], 5.6, 1.3, 1.3, 'v_patte')
            m.horn(p, add([s * 4.3, 0.9, 2.6], dr, 5.4), [dr[0], -0.25, dr[2]], 2.0, 0.9, 'v_griffe', parts=2)
        bloc(m, p, [s * 4.3, 0.9, 2.6], [0, 0, 1], [0, 1, 0], 4.0, 1.2, 1.2, 'v_patte')
        m.horn(p, [s * 4.3, 0.9, 6.4], [0, -0.25, 1], 1.8, 0.8, 'v_griffe', parts=2)
    m.bone('queue', c, [0, 15, 14])
    for k in range(7):
        x = k - 3
        plume(m, 'queue', [x * 1.0, 16.0 - abs(x) * 0.3, 13], [x * 0.09, 0.10, 1], 16 - abs(x) * 0.6, 3.6, 'v_pl_noir' if k % 2 else 'v_pl_brun', roll=x * -5)
    # harnachement : selle, renes de liane, lanternes-fleurs
    b = selle(m, c, [0, 23.6, 2.0], 11, 11, 8)
    m.bone('harnais_tete', h, q(0, 0, 0))                               # a part : le moineau sauvage n'a ni selle ni renes
    for s in (1, -1):
        chaine(m, b, [S(s, [6.4, 23.2, 0]), S(s, [8.9, 16, -1]), S(s, [7.6, 8.4, -0.5]), [0, 6.6, -0.5]], [(1.4, 0.7)] * 3, 'v_liane')
        petales(m, b, S(s, [6.6, 24.6, -7.6]), [s * 0.4, -1, -0.3], 2.4)
    for s in (1, -1):
        chaine(m, 'harnais_tete', [q(0, -4.4, -2.0), q(s * 5.9, -3.0, -1.8), q(s * 5.9, 1.0, 2.6), q(s * 5.2, 4.6, 3.0), q(0, 5.2, 3.0)], [(0.8, 0.8)] * 4, 'v_liane')
        pave(m, 'harnais_tete', q(s * 6.0, -2.8, -1.7), [0.7, 1.6, 1.6], 'v_or', (45, 0, 0))
    pave(m, 'harnais_tete', q(0, 5.4, 3.0), [1.8, 1.0, 1.8], 'v_or', (0, 45, 0))
    return m


# ================================================================== colibri
def colibri():
    m = Model('colibri_geant')
    m.bone('root', None, [0, 0, 0])
    c = 'corps'
    m.bone(c, 'root', [0, 16, 0])
    chaine(m, c, [[0, 15.6, 14], [0, 15.6, 8], [0, 16, 1], [0, 17, -6], [0, 18.6, -11]],
           [(5.6, 5), (8.6, 8), (10.6, 10.4), (9, 9)], ['v_iris_bleu', 'v_iris_vert', 'v_iris_vert', 'v_iris_vert'], u=(0, 1, 0))
    chaine(m, c, [[0, 12.6, 10], [0, 11.4, 2], [0, 12.6, -6]], [(6.6, 3), (8.0, 3)], 'v_iris_blanc', u=(0, 1, 0))
    for r in range(6):                                                  # dos en ecailles de plumes
        for k in range(3 + r % 2):
            x = (k - (2 + r % 2) / 2) * 2.8
            plume(m, c, [x, 22.6 - r * 0.45 - abs(x) * 0.2, -9 + r * 3.4], [x * 0.03, -0.06, 1], 6.6, 3.4, 'v_pl_bleu' if r > 4 else 'v_pl_vert', roll=x * -7)
    for r in range(3):
        for k in range(4):
            x = (k - 1.5) * 2.2
            plume(m, c, [x, 13.4 - r * 1.4 + 1, -9.6 + r * 4.0], [x * 0.05, -0.35, 1], 6.4, 3.2, 'v_pl_clair')
    m.bone('cou', c, [0, 18, -10])
    pave(m, 'cou', [0, 19.8, -12.6], [7.6, 7.6, 7], 'v_iris_vert', (24, 0, 0))
    h = 'tete'
    m.bone(h, 'cou', [0, 21, -14])
    q = lambda *a: [a[0], 23 + a[1], -17 + a[2]]
    pave(m, h, q(0, 0, 0), [7.6, 7.0, 8.4], 'v_iris_vert')
    pave(m, h, q(0, 0.3, 0.2), [8.4, 4.8, 6.4], 'v_iris_vert')
    pave(m, h, q(0, 3.8, 0), [5.6, 1.2, 6.2], 'v_iris_bleu')
    for s in (1, -1):
        pave(m, h, q(s * 4.0, 0.6, -1.6), [0.8, 2.6, 2.8], 'v_moineau_noir')
        pave(m, h, q(s * 4.25, 0.7, -1.6), [0.7, 2.0, 2.0], 'v_perle')
        pave(m, h, q(s * 4.15, 1.4, 1.0), [0.6, 1.1, 2.4], 'v_iris_blanc')                     # virgule blanche
        for k in range(4):                                                                     # huppe-couronne
            plume(m, h, q(s * (0.8 + k * 0.9), 3.8 - k * 0.5, -1 + k * 0.8), [s * (0.10 + k * 0.16), 0.7 - k * 0.2, 1], 11.0 - k * 1.2, 2.6, 'v_pl_rubis' if k % 2 == 0 else 'v_pl_bleu', roll=s * -18 * k, droit=k < 2)
    for r in range(4):                                                  # gorge de rubis, en eventail
        n = 5 + r % 2
        for k in range(n):
            x = (k - (n - 1) / 2) * (1.6 + r * 0.22)
            plume(m, h if r < 2 else 'cou', q(x, -2.0 - r * 2.0, -3.6 + r * 0.9 + abs(x) * 0.25), [x * 0.10, -1, 0.42], 5.8 + r * 0.7, 2.9, 'v_pl_rubis')
    chaine(m, h, [q(0, 0.4, -3.8), q(0, 0.2, -10), q(0, -0.6, -17), q(0, -1.8, -23)], [(2.2, 1.6), (1.6, 1.2), (1.1, 0.9)], 'v_bec_gris', u=(0, 1, 0))
    m.bone('machoire', h, q(0, -0.6, -3.8))
    chaine(m, 'machoire', [q(0, -0.9, -3.8), q(0, -0.9, -10), q(0, -1.5, -17), q(0, -2.5, -22)], [(1.9, 0.9), (1.4, 0.7), (0.9, 0.6)], 'v_bec_gris', u=(0, 1, 0))
    for s in (1, -1):
        FE.aile(m, s, c, S(s, [4.4, 20.6, -6]), (8, 10, 18), (13, 17, 24), ('v_pl_vert', 'v_pl_bleu', 'v_pl_bleu', 'v_pl_vert'), 'v_iris_vert', ep_os=2.6, nb=(4, 5, 9))
        p = 'patte_' + cote(s)
        m.bone(p, c, S(s, [2.2, 11.6, 6]))
        barre(m, p, S(s, [2.2, 12, 6]), S(s, [2.2, 9.6, 7.4]), 1.8, 1.8, 'v_iris_blanc')
        for k in (-1, 0, 1):
            m.horn(p, S(s, [2.2 + k * 0.6, 9.8, 7.4]), [k * 0.4, -0.6, 0.9], 3.0, 0.8, 'v_griffe', bend=(0, 0.1, -0.3), parts=2)
    m.bone('queue', c, [0, 15.6, 13])
    for k in range(7):
        x = k - 3
        plume(m, 'queue', [x * 0.8, 16 - abs(x) * 0.25, 12], [x * 0.15, -0.02, 1], 17 - abs(x), 3.6, 'v_pl_bleu' if k % 2 else 'v_pl_vert', roll=x * -7)
    for s in (1, -1):                                                   # deux longs filets termines en raquette
        n = 'filet_' + cote(s)
        m.bone(n, 'queue', S(s, [2, 15.6, 14]))
        p, dv = S(s, [2, 15.8, 14]), [s * 0.12, -0.02, 1]
        for i in range(7):
            L = 6.0
            m.segment(n, p, dv, L + 0.3, 0.8, 0.6, 'v_griffe')
            for t in (1, -1):
                if i > 0:
                    plume(m, n, add(p, dv, 1.0), [dv[0] + t * 0.5, dv[1], 1], 4.4, 1.8, 'v_pl_queue')
            p = add(p, norme(dv), L)
            dv = norme([dv[0] + s * 0.10, dv[1] + 0.05, dv[2]])
        plume(m, n, add(p, dv, -2), dv, 14, 9.0, 'v_pl_queue', roll=s * 6)
        plume(m, n, add(add(p, dv, 1), [0, 0.35, 0]), dv, 9, 5.4, 'v_pl_rubis', roll=s * 6)
    return m


# ================================================================== scolopendre
def scolopendre(n=15):
    m = Model('scolopendre')
    m.bone('root', None, [0, 0, 0])
    P = []
    for k in range(n + 1):                                              # la tete se dresse, la queue ondule
        haut = 5.2 + 15.0 * max(0.0, 1 - k / 4.6) ** 1.4
        P.append([6.4 * math.sin(k * 0.62 - 0.3) * min(1.0, k / 4.0), haut, -34 + k * 6.0 + (2.5 if k == 0 else 0)])
    par = 'root'
    ordre = list(range(n))
    for k in ordre:
        b = 'anneau%d' % (k + 1)
        m.bone(b, par, P[k])
        par = b
        p, q = P[k], P[k + 1]
        d = norme(sub(q, p))
        w = 11.6 - 1.0 * (k == 0) - max(0, k - 9) * 0.6
        lat = norme([d[2], 0, -d[0]])
        ht = norme([-d[0] * d[1], 1 - d[1] * d[1], -d[2] * d[1]])
        L = math.sqrt(sum(x * x for x in sub(q, p)))
        bloc(m, b, add(add(p, ht, 1.3), d, -0.9), d, ht, L + 1.6, w, 2.8, 'v_chitine')
        bloc(m, b, add(add(p, ht, 2.6), d, -0.4), d, ht, L + 0.6, w * 0.58, 1.3, 'v_chitine')
        bloc(m, b, add(p, ht, -0.7), d, ht, L, w * 0.74, 2.2, 'v_chitine2')
        for s in (1, -1):
            e = add(p, lat, s * w * 0.42)
            bloc(m, b, add(add(e, ht, 1.2), d, L * 0.15), add(d, lat, s * 0.10), add(ht, lat, s * 0.7), L * 0.9, 1.8, 1.4, 'v_chitine_or')   # bord dore
            # patte : hanche, genou haut, pointe au sol
            ph = math.sin(k * 1.25 + (0 if s > 0 else 2.4)) * 2.6
            j = 'pattes%d_%s' % (k + 1, cote(s))
            m.bone(j, b, add(e, d, L * 0.5))
            a0 = add(add(e, d, L * 0.5), ht, -0.2)
            if k == n - 1:                                              # derniere paire : longues, trainees en arriere
                pts = [a0, add(add(a0, lat, s * 3.4), d, 4.5), add(add(a0, lat, s * 5.4), d, 11), add(add(a0, lat, s * 5.6), d, 18)]
                pts[1][1] += 2.0
                pts[3][1] = 1.0
            else:
                g = add(add(a0, lat, s * 4.6), d, ph * 0.4)
                g[1] += 2.0
                t = add(add(a0, lat, s * 8.0), d, ph)
                t[1] = max(2.4, a0[1] - 2.4) if a0[1] > 9 else 2.8
                z = add(add(a0, lat, s * 9.6), d, ph * 1.3)
                z[1] = max(0.0, a0[1] - 6.0) if a0[1] > 9 else 0.1
                pts = [a0, g, t, z]
            chaine(m, j, pts, [(2.2, 2.2), (1.8, 1.8), (1.1, 1.1)], ['v_chitine_or', 'v_chitine_or', 'v_griffe'], u=(0, 1, 0.01))
    # tete
    p = P[0]
    d = norme(sub(P[0], P[1]))
    d = norme([d[0], d[1] * 0.1 - 0.12, d[2]])
    h = 'tete'
    m.bone(h, 'anneau1', p)
    q = lambda x, y, z: [p[0] + x, p[1] + y, p[2] - z]
    pave(m, h, q(0, 1.4, 2.6), [9.0, 3.0, 7.0], 'v_chitine_or', (6, 0, 0))
    pave(m, h, q(0, 2.9, 2.4), [6.2, 1.2, 5.4], 'v_chitine', (6, 0, 0))
    pave(m, h, q(0, 0.8, 6.0), [6.4, 2.2, 2.4], 'v_chitine_or', (14, 0, 0))
    pave(m, h, q(0, -1.0, 2.8), [6.6, 2.4, 5.6], 'v_chitine2')
    for s in (1, -1):
        for (x, y, z, t) in ((3.5, 2.0, 5.4, 1.5), (4.3, 1.4, 4.2, 1.2), (3.9, 0.7, 5.6, 1.0)):
            pave(m, h, q(s * x, y, z), [t, t, t], 'v_perle_ambre')
        b = 'croc_' + cote(s)                                           # forcipules : pinces a venin
        m.bone(b, h, q(s * 4.4, -1, 1))
        chaine(m, b, [q(s * 3.6, -1.4, 0.0), q(s * 6.6, -1.6, 3.4), q(s * 5.8, -2.2, 7.4), q(s * 2.6, -2.8, 10.4)], [(3.0, 2.8), (2.5, 2.3), (1.7, 1.6)], ['v_chitine', 'v_chitine_or', 'v_griffe'], u=(0, 1, 0))
        m.horn(b, q(s * 2.8, -2.8, 10.2), [-s * 0.9, -0.2, -0.5], 2.8, 1.2, 'v_griffe', parts=2)
        pave(m, b, q(s * 1.0, -3.2, 11.2), [0.7, 1.0, 0.7], 'v_seve')
        b = 'antenne_' + cote(s)
        m.bone(b, h, q(s * 2.4, 2.0, 6.4))
        m.horn(b, q(s * 2.4, 2.0, 6.4), [s * 0.45, 0.75, -1], 24, 1.7, 'v_antenne', bend=(s * 0.10, -0.13, 0.02), parts=9)
        m.horn(h, q(s * 1.2, -1.8, 6.6), [s * 0.1, -0.8, -0.6], 2.4, 1.0, 'v_griffe', parts=2)
    # selle sur l'anneau 5, renes vers les pinces
    i = 5
    c = add(P[i], [0, 3.0, 2.6])
    b = selle(m, 'anneau%d' % (i + 1), c, 10, 9.5)
    for s in (1, -1):
        chaine(m, b, [add(c, S(s, [4.6, -0.2, 0])), add(c, S(s, [5.6, -2.8, 0])), add(c, S(s, [3.6, -5.4, 0])), add(c, [0, -5.8, 0])], [(1.5, 0.6)] * 3, 'v_liane', u=(1, 0, 0.2))
        petales(m, b, add(c, S(s, [3.8, 0.6, 5.6])), [s * 0.5, -1, 0.4], 2.4, 'v_p_or')
    return m


# ================================================================== araignee-loup
def petite(m, os_, c, e):
    """Bebe araignee accroche au dos de sa mere."""
    pave(m, os_, c, [1.6 * e, 1.2 * e, 1.8 * e], 'v_loup3', (0, 30, 0))
    pave(m, os_, add(c, [0.5 * e, 0.2 * e, 1.5 * e]), [2.0 * e, 1.6 * e, 2.2 * e], 'v_loup', (0, 30, 0))
    for s in (1, -1):
        pave(m, os_, add(c, [s * 0.45 * e - 0.5 * e, 0.3 * e, -0.95 * e]), [0.5 * e, 0.5 * e, 0.3 * e], 'v_perle_ambre', (0, 30, 0))
        for k in range(3):
            barre(m, os_, add(c, [s * 0.6 * e, 0, (k - 1) * 0.6 * e]), add(c, [s * 2.4 * e, -0.5 * e, (k - 1) * 1.6 * e]), 0.4 * e, 0.4 * e, 'v_loup2')


def araignee():
    m = Model('araignee_loup')
    m.bone('root', None, [0, 0, 0])
    c = 'corps'
    m.bone(c, 'root', [0, 11, 0])
    # cephalothorax : bande claire au milieu, flancs sombres
    pave(m, c, [0, 11, -4], [11, 6.4, 15], 'v_loup2')
    pave(m, c, [0, 11.2, -4], [13.2, 4.6, 11], 'v_loup')
    pave(m, c, [0, 14.6, -5], [8.4, 2.4, 12.4], 'v_loup2')
    pave(m, c, [0, 15.6, -5.2], [3.6, 1.4, 12.6], 'v_loup3')
    pave(m, c, [0, 13.6, -11.4], [7.8, 5.8, 3.6], 'v_loup2')
    pave(m, c, [0, 7.6, -3], [7.4, 1.6, 11], 'v_noir')
    # huit yeux : deux grands devant, quatre petits dessous, deux en arriere
    for s in (1, -1):
        pave(m, c, [s * 1.95, 14.6, -13.3], [3.0, 3.0, 0.9], 'v_perle')
        pave(m, c, [s * 1.95, 14.6, -13.6], [1.2, 1.2, 0.9], 'v_perle_ambre')
        for x in (0.85, 2.5):
            pave(m, c, [s * x, 12.2, -13.4], [1.05, 1.05, 0.6], 'v_perle_ambre')
        pave(m, c, [s * 3.4, 16.4, -9.4], [1.8, 1.8, 1.8], 'v_perle_ambre', (0, s * 20, 0))
        # cheliceres et crocs
        b = 'croc_' + cote(s)
        m.bone(b, c, [s * 1.9, 11.4, -12.4])
        barre(m, b, [s * 1.9, 11.6, -12.2], [s * 2.1, 6.6, -14.4], 3.2, 3.4, 'v_loup')
        barre(m, b, [s * 1.9, 11.4, -12.8], [s * 2.0, 8.6, -14.6], 2.2, 2.4, 'v_loup3')
        m.horn(b, [s * 2.1, 6.9, -14.2], [-s * 0.12, -1, -0.25], 4.2, 1.5, 'v_griffe', bend=(-s * 0.06, 0, 0.25), parts=3)
        b = 'palpe_' + cote(s)
        m.bone(b, c, [s * 4.2, 10, -11])
        chaine(m, b, [[s * 4.2, 10, -10.6], [s * 6.0, 11.2, -15.4], [s * 5.4, 6.4, -18.6]], [(2.0, 2.0), (2.2, 2.2)], ['v_loup', 'v_loup2'], u=(0, 1, 0))
        # moustache de poils sur le devant
        for k in range(3):
            feuille(m, c, [s * (1.2 + k * 1.2), 13.4 + k * 0.6, -12.8 + k * 0.5], [s * (0.3 + k * 0.3), 0.9, -0.5], [0, 0.3, -1], 3.8, 1.9, 'v_m_loup') if k == 2 else None
        for k in range(5):
            m.segment(c, [s * 6.2, 12.0, -9.6 + k * 2.6], [s, 0.0, 0.7], 4.6, 0.3, 3.0, 'v_m_loup', faces=['east', 'west'])
            m.segment(c, [s * 4.0, 15.0, -9.6 + k * 2.6], [s * 0.5, 0.5, 1], 4.0, 2.4, 0.3, 'v_m_loup2', faces=['up', 'down'])
    # abdomen : gros oeuf, chevrons clairs
    m.bone('abdomen', c, [0, 11, 4])
    b = 'abdomen'
    chaine(m, b, [[0, 11, 3], [0, 12.4, 7], [0, 13.2, 13], [0, 13, 19], [0, 12, 23.4]], [(7, 6.4), (13, 11), (14.4, 12), (9.6, 8.4)], ['v_loup2', 'v_loup', 'v_loup', 'v_loup2'], u=(0, 1, 0))
    pave(m, b, [0, 13, 12.4], [15.8, 7.6, 9], 'v_loup')
    pave(m, b, [0, 13, 12.6], [11, 14.0, 10], 'v_loup2')
    for k in range(5):
        z = 7.4 + k * 3.4
        for s in (1, -1):
            barre(m, b, [0, 20.1 - abs(k - 1.6) * 0.5, z], [s * (4.4 - k * 0.5), 19.6 - abs(k - 1.6) * 0.5, z + 2.2], 1.3, 0.8, 'v_loup3', u=(0, 1, 0))
    for r in range(4):
        for k in range(6):
            a = math.radians(-100 + k * 40)
            o = [math.sin(a), math.cos(a), 0]
            R = (6.6, 7.2, 6.8, 5.0)[r]
            p = [o[0] * R, 13 + o[1] * R * 0.86, 6.6 + r * 4.4]
            bloc(m, b, p, [o[0] * 0.5, o[1] * 0.5, 1], o, 5.4, 3.8, 0.26, 'v_m_loup' if (r + k) % 2 else 'v_m_loup2', faces=['up', 'down'])
    for s in (1, -1):
        m.horn(b, [s * 1.2, 11.6, 23], [s * 0.2, -0.1, 1], 3.2, 1.5, 'v_loup2', parts=2)
    for (x, y, z, e) in ((-3.4, 20.4, 10.5, 1.15), (3.2, 20.6, 13.6, 1.0), (-0.6, 20.8, 16.8, 1.1), (-6.4, 17.8, 14.0, 0.95), (6.6, 17.6, 9.6, 1.0), (-3.6, 18.8, 19.8, 0.9)):
        petite(m, b, [x, y + 0.6, z], e)
    # huit pattes velues a anneaux clairs
    for s in (1, -1):
        for k, (az, L1, L2) in enumerate(((-52, 14, 15), (-16, 12.5, 13.5), (22, 12.5, 13.5), (56, 15, 17))):
            j = 'patte%d_%s' % (k + 1, cote(s))
            a = math.radians(az)
            o = [s * math.cos(a), 0, math.sin(a)]
            p0 = [s * 4.8, 10, -8.4 + k * 3.4]
            m.bone(j, c, p0)
            p1 = add(p0, o, 3.4)
            p2 = add(p1, add(o, [0, 1.05, 0]), L1 * 0.76)
            p3 = add(p2, add(o, [0, -0.86, 0]), L2 * 0.72)
            p4 = add(p3, o, 4.4)
            p4[1] = 0.6
            chaine(m, j, [p0, p1, p2], [(3.6, 3.6), (3.3, 3.5)], ['v_loup2', 'v_loup'], u=(0, 1, 0))
            m.bone(j + 'b', j, p2)
            mi = [(p2[i] + p3[i]) / 2 for i in range(3)]
            chaine(m, j + 'b', [p2, mi, p3], [(2.9, 3.0), (2.5, 2.5)], ['v_loup3', 'v_loup2'], u=(0, 1, 0))
            barre(m, j + 'b', p3, p4, 1.9, 1.9, 'v_loup', u=(0, 1, 0), rab=0.3)
            m.horn(j + 'b', p4, [o[0], -0.3, o[2]], 1.8, 1.0, 'v_griffe', parts=2)
            v1, v2 = norme(sub(p2, p1)), norme(sub(p3, p2))
            for i in range(3):                                          # touffes sur le dessus et le dessous
                bloc(m, j, add(add(p1, v1, 1 + i * 2.8), [0, 1.4, 0]), add(v1, [0, 0.35, 0]), [0, 1, 0.01], 4.4, 3.4, 0.26, 'v_m_loup2' if i % 2 else 'v_m_loup', faces=['up', 'down'])
                bloc(m, j + 'b', add(add(p2, v2, 0.2 + i * 2.6), [0, 1.3, 0]), add(v2, [0, 0.4, 0]), [0, 1, 0.01], 4.0, 3.0, 0.26, 'v_m_loup' if i % 2 else 'v_m_loup2', faces=['up', 'down'])
    b = selle(m, c, [0, 16.0, -3.4], 11, 8.5, 0, ('v_f_automne', 'v_f_or'))
    for s in (1, -1):
        chaine(m, b, [S(s, [4.0, 16.0, -3.4]), S(s, [7.0, 12, -3.4]), S(s, [5.6, 7.4, -3.4]), [0, 6.6, -3.4]], [(1.4, 0.7)] * 3, 'v_liane', u=(1, 0, 0.1))
        chaine(m, b, [[s * 0.6, 19.6, -6.4], [s * 3.0, 17.6, -11.6], [s * 3.6, 11.4, -14.0]], [(0.6, 0.6)] * 2, 'v_liane', u=(0, 1, 0))
    return m


def build(nom):
    return agrandir(globals()[nom](), RANGS[nom]['e'])
