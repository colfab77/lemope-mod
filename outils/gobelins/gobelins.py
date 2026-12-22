"""Le clan de la Main Rouge : quatre castes de gobelins, trois de hobgobelins et leur roi.

build(rang) rend le modele ; chaque caste = un corps, une tete et un equipement (kit_...)."""
import copy
import math
import matieres_gobelins as MG
import corps_gobelins as C
from formes_gobelins import (Model, S, add, sub, norme, croix, bloc, barre, chaine, pan, pave, paire, crane, maillons, cote, agrandir)


class Arme(object):
    """Repere d'une arme : origine dans la main, axe du manche, sens du tranchant."""

    def __init__(self, m, os_, H, axe, fil):
        self.m, self.o, self.H = m, os_, list(H)
        self.d = norme(axe)
        n = croix(fil, self.d)
        self.n = norme(n)
        self.f = croix(self.d, self.n)

    def q(self, t, f=0.0, n=0.0):
        return [self.H[i] + self.d[i] * t + self.f[i] * f + self.n[i] * n for i in range(3)]

    def b(self, t0, t1, larg, ep, mat, f=0.0, n=0.0, pente=0.0):
        """Troncon de t0 a t1 ; larg le long du tranchant, ep en travers ; pente : devers vers le tranchant."""
        d = add(self.d, self.f, pente)
        return bloc(self.m, self.o, self.q(t0, f, n), d, self.f, t1 - t0, ep, larg, mat)

    def pic(self, t, f, n, d, L, base, mat, parts=3, courbe=(0, 0, 0)):
        v = [self.d[i] * d[0] + self.f[i] * d[1] + self.n[i] * d[2] for i in range(3)]
        c = [self.d[i] * courbe[0] + self.f[i] * courbe[1] + self.n[i] * courbe[2] for i in range(3)]
        return self.m.horn(self.o, self.q(t, f, n), v, L, base, mat, bend=c, parts=parts)


def ceinture(m, d, mat='g_cuir', boucle='g_fer'):
    y, z, w, e = d['colonne'][0]
    pave(m, 'bassin', [0, y + 0.8, z], [w + 0.7, 1.4, e + 0.7], mat)
    pave(m, 'bassin', [0, y + 0.8, z - e / 2 - 0.5], [1.8, 1.8, 0.6], boucle)


def pagne(m, d, L, mat='g_haillon', larg=0.7, arriere=True, cotes=True):
    y, z, w, e = d['colonne'][0]
    pan(m, 'bassin', [0, y + 0.6, z - e / 2 - 0.45], [0, -1, -0.10], [0, 0, -1], L, w * larg, mat)
    if arriere:
        pan(m, 'bassin', [0, y + 0.6, z + e / 2 + 0.45], [0, -1, 0.16], [0, 0, 1], L * 0.9, w * larg, mat)
    if cotes:
        for s in (1, -1):
            pan(m, 'bassin', [s * (w / 2 + 0.4), y + 0.6, z], [s * 0.22, -1, 0], [s, 0, 0], L * 0.75, e * 0.9, mat)


def cape(m, d, L, larg, mat, haut=None, n=3, ecart=0.12, os_='torse'):
    """Cape en lais qui se chevauchent."""
    y, z, w, e = d['colonne'][3]
    hy, hz = haut or (y + 0.6, z + e / 2 + 0.8)
    for i in range(n):
        x = (i - (n - 1) / 2) * larg / n
        pan(m, os_, [x, hy, hz + (i % 2) * 0.3], [x * ecart * 0.4, -1, 0.2], [0, 0, 1], L * (1 - 0.08 * ((i * 2) % 3)), larg / n * 1.25, mat)


def bandage(m, d, os_, a, b, ep, mat='g_bande', n=3):
    for i in range(n):
        t = (i + 0.5) / n
        p = [a[k] + (b[k] - a[k]) * t for k in range(3)]
        dv = norme(sub(b, a))
        bloc(m, os_, add(p, dv, -0.35), add(dv, [0.12 * (-1) ** i, 0, 0.1]), [0, 0, -1], 0.75, ep, ep, mat)


def avbras(m, d, s, t0, t1, ep, mat):
    A, B = C.coude(d, s), S(s, d['main_l' if s > 0 else 'main_r'])
    v = sub(B, A)
    barre(m, 'avbras_' + cote(s), add(A, v, t0), add(A, v, t1), ep, ep, mat)


def tibia(m, d, s, t0, t1, ep, mat):
    A, B = S(s, d['genou']), S(s, d['cheville'])
    v = sub(B, A)
    barre(m, 'tibia_' + cote(s), add(A, v, t0), add(A, v, t1), ep, ep * 1.1, mat)


# ================================================================== gobelins
def kit_larbin(m, d, c):
    """Larbin : le plus bas du clan.  Marmite cabossee en casque, hotte de butin, vieux hachoir, fer de bagnard."""
    q = lambda *a: add(c, a)
    ceinture(m, d, 'g_corde', 'g_corde')
    pagne(m, d, 5.2)
    # marmite de travers, avec son anse
    h = 'tete'
    r = [6, 0, -9]
    for w, l, y, hh in ((7.6, 5.6, 4.0, 2.4), (5.6, 7.4, 4.0, 2.4), (6.6, 6.4, 5.6, 1.4)):
        pave(m, h, q(0.3, y, 0.5), [w, hh, l], 'g_fer2', r)
    pave(m, h, q(0.3, 2.9, 0.5), [8.4, 0.7, 7.6], 'g_fer', r)
    chaine(m, h, [q(-3.9, 3.7, 0.4), q(-5.0, 5.6, 0.4), q(-3.2, 7.4, 0.4)], [(0.7, 0.7)] * 2, 'g_fer2')
    pave(m, h, q(2.0, 4.6, -3.2), [1.5, 1.2, 0.5], 'g_noir', r)
    # hotte de butin : sac rapiece, bougeoir, os, poele, planche
    t = 'torse'
    m.bone('hotte', t, [0, 13, 1.6])
    b = 'hotte'
    pave(m, b, [0, 13.2, 5.0], [7.6, 8.4, 6.2], 'g_sac', (-14, 0, 5))
    pave(m, b, [0.4, 11.4, 6.0], [8.6, 5.0, 6.4], 'g_sac', (-14, 0, 5))
    pave(m, b, [-0.6, 18.0, 4.2], [4.6, 2.0, 4.0], 'g_sac', (-14, 8, 5))
    pave(m, b, [-0.6, 17.2, 4.4], [5.2, 0.8, 4.6], 'g_corde', (-14, 8, 5))
    barre(m, b, [1.8, 16.4, 5.0], [4.0, 23.0, 6.2], 0.9, 0.9, 'g_or', rab=0)          # chandelier vole
    pave(m, b, [4.1, 23.2, 6.3], [2.6, 0.6, 2.6], 'g_or', (0, 20, -14))
    pave(m, b, [4.4, 24.4, 6.4], [1.1, 2.0, 1.1], 'g_bande', (0, 0, -14))
    m.horn(b, [-2.0, 16.4, 5.4], [-0.5, 1, 0.1], 7.0, 1.4, 'g_os', bend=(-0.12, 0, 0), parts=4)
    a = [-4.6, 11.6, 6.4]                                                             # poele accrochee
    barre(m, b, [-4.5, 16.4, 5.6], [-4.9, 12.6, 6.4], 0.5, 0.9, 'g_fer2')
    for w, hh in ((4.4, 2.6), (2.6, 4.4), (3.7, 3.7)):
        pave(m, b, a, [0.8, w, hh], 'g_fer2', (0, 0, -8))
    crane(m, b, [4.9, 10.8, 5.2], 0.95, (1, 0.1, -0.35))
    for s in (1, -1):                                                                 # bretelles
        chaine(m, t, [[s * 2.6, 17.0, 1.0], [s * 2.5, 16.4, -4.0], [s * 2.9, 12.2, -3.9], [s * 3.4, 9.6, 0.6]], [(0.9, 0.5)] * 3, 'g_cuir')
    # fer au pied, chaine cassee
    tibia(m, d, 1, 0.72, 1.0, 2.7, 'g_fer2')
    maillons(m, 'tibia_l', [4.6, 2.0, 0.8], [6.6, 0.5, 2.2], 4, 0.9)
    bandage(m, d, 'avbras_l', C.coude(d, 1), d['main_l'], 2.5)
    # hachoir ebreche
    H = S(-1, d['main_r'])
    A = Arme(m, 'arme', H, [-0.12, 0.8, -0.62], [0, -0.62, -0.8])
    A.b(-2.4, 2.4, 1.0, 1.0, 'g_bois')
    A.b(1.8, 2.6, 1.5, 1.4, 'g_corde')
    A.b(2.4, 9.4, 3.4, 0.5, 'g_lame', f=0.9)
    A.b(2.8, 5.2, 0.6, 0.36, 'g_fil', f=2.8)
    A.b(6.0, 9.2, 0.6, 0.36, 'g_fil', f=2.8)
    A.b(9.2, 10.2, 2.0, 0.5, 'g_lame', f=0.3)
    C.poing(m, d, -1, A.d)
    C.serre(m, d, 1)


def kit_rodeur(m, d, c):
    """Rodeur : chasseur masque d'un crane de loup, peau de bete sur le dos, arc de cornes."""
    q = lambda *a: add(c, a)
    h, t = 'tete', 'torse'
    ceinture(m, d)
    pagne(m, d, 4.8)
    # capuche en peau de loup, oreilles dressees, crane en visiere
    pave(m, h, q(0, 3.2, 1.0), [7.6, 2.0, 6.6], 'g_loup')
    pave(m, h, q(0, 0.4, 4.0), [7.2, 5.6, 1.4], 'g_loup')
    pave(m, h, q(0, 3.7, -2.9), [4.2, 2.0, 4.2], 'g_crane', (8, 0, 0))
    pave(m, h, q(0, 3.0, -6.4), [2.7, 1.5, 4.0], 'g_crane', (12, 0, 0))
    pave(m, h, q(0, 3.4, -8.5), [1.4, 0.8, 0.5], 'g_noir', (12, 0, 0))
    for s in (1, -1):
        pave(m, h, q(s * 1.75, 4.1, -4.0), [0.9, 1.1, 1.5], 'g_noir')
        m.horn(h, q(s * 1.0, 2.4, -7.8), [0, -1, -0.1], 1.9, 0.7, 'g_dent', parts=2)
        m.horn(h, q(s * 1.1, 2.3, -6.4), [0, -1, 0], 1.0, 0.5, 'g_dent', parts=1)
        bloc(m, h, q(s * 2.2, 4.0, 1.4), [s * 0.35, 1, 0.1], [0, 0, -1], 2.6, 2.0, 0.8, 'g_loup')
        bloc(m, h, q(s * 3.0, 6.3, 1.6), [s * 0.3, 1, 0.1], [0, 0, -1], 1.5, 1.0, 0.7, 'g_loup')
    # pelage : meches sur les epaules et le dos
    for r in range(4):
        for k in range(5):
            x = (k - 2) * 1.7 + (r % 2) * 0.6
            pan(m, t, [x, 17.2 - r * 2.0, 0.2 + r * 0.75 - abs(x) * 0.10], [x * 0.14, -1, 0.55], [0, 0.3, 1], 4.8, 2.7, 'g_m_loup')
    for s in (1, -1):
        for k in range(3):
            pan(m, 'bras_' + cote(s), add(S(s, d['epaule']), [s * 0.6, 1.4, (k - 1) * 1.2]), [s * 0.9, -0.8, (k - 1) * 0.3], [s * 0.6, 1, 0], 3.6, 2.2, 'g_m_loup')
        avbras(m, d, s, 0.35, 0.95, 2.5, 'g_cuir')
        tibia(m, d, s, 0.35, 0.95, 2.5, 'g_loup')
    for i in range(5):                                                                 # collier de crocs
        m.horn(t, [(i - 2) * 1.0, 13.9 - (2 - abs(i - 2)) * 0.4, -5.0], [0, -1, -0.2], 1.6, 0.6, 'g_dent', parts=2)
    # carquois et fleches a plumes noires
    e0, e1 = [3.4, 10.0, 3.4], [-1.4, 18.0, 3.6]
    barre(m, t, e0, e1, 2.6, 2.6, 'g_cuir')
    v = norme(sub(e1, e0))
    bloc(m, t, add(e1, v, -0.8), v, [0, 0, -1], 1.0, 3.0, 3.0, 'g_fer2')
    for i, (x, z) in enumerate(((-0.7, -0.6), (0.6, -0.5), (0.0, 0.6), (0.8, 0.8))):
        p = add(e1, [x, 0, z])
        bloc(m, t, p, v, [0, 0, -1], 3.6 + i % 2, 0.35, 0.35, 'g_bois')
        for f in ([0, 0, 1], croix(v, [0, 0, 1])):
            pan(m, t, add(p, v, 1.4 + i % 2), v, f, 2.6, 1.6, 'g_pl_rouge' if i == 2 else 'g_pl_noire')
    # arc : deux cornes liees, corde, fleche prete
    H = d['main_l']
    A = Arme(m, 'arme_g', H, [0.16, 1, -0.10], [0.1, 0, -1])
    A.b(-1.8, 1.8, 1.1, 1.1, 'g_corde')
    bouts = []
    for k in (1, -1):
        p, dv = A.q(1.4 * k), [A.d[i] * k + A.f[i] * 0.42 for i in range(3)]
        for i in range(5):
            w = 1.3 - i * 0.17
            L = 1.85
            bloc(m, 'arme_g', p, dv, A.f, L + 0.3, w, w * 1.15, 'g_os' if i > 1 else 'g_griffe')
            p = add(p, norme(dv), L)
            dv = add(norme(dv), A.f, -0.36)
        bouts.append(p)
        pave(m, 'arme_g', p, [1.0, 0.8, 1.0], 'g_corde')
        if k > 0:
            pan(m, 'arme_g', p, [0, -1, 0.15], [1, 0, 0], 3.4, 1.4, 'g_pl_rouge')
    Hr = S(-1, d['main_r'])
    barre(m, 'arme_g', bouts[0], bouts[1], 0.22, 0.22, 'g_bande')
    C.poing(m, d, 1, A.d)
    B = Arme(m, 'arme', Hr, [0.35, -0.75, -0.65], [0, 0, -1])                          # fleche tenue pointe en bas
    B.b(-4.6, 5.8, 0.4, 0.4, 'g_bois')
    B.b(5.6, 7.6, 1.4, 0.4, 'g_lame')
    B.b(7.4, 8.4, 0.7, 0.36, 'g_lame')
    for f in (B.f, B.n):
        pan(m, 'arme', B.q(-1.8), [-x for x in B.d], f, 3.0, 1.7, 'g_pl_noire')
    C.poing(m, d, -1, B.d)


def kit_egorgeur(m, d, c):
    """Egorgeur : cape a capuche, visage bande, deux lames courbes au tranchant empoisonne, fioles a la ceinture."""
    q = lambda *a: add(c, a)
    h, t = 'tete', 'torse'
    ceinture(m, d, 'g_cuir2')
    pagne(m, d, 5.6, 'g_nuit')
    # capuche : toit, joues, pointe qui retombe
    pave(m, h, q(0, 3.6, 0.6), [7.8, 1.4, 6.8], 'g_nuit_p', (5, 0, 0))
    pave(m, h, q(0, 4.7, 1.2), [5.4, 1.4, 5.0], 'g_nuit_p', (5, 0, 0))
    pave(m, h, q(0, 0.6, 3.9), [7.8, 6.0, 1.6], 'g_nuit_p')
    barre(m, h, q(-3.7, 3.6, -2.8), q(3.7, 3.6, -2.8), 1.5, 1.8, 'g_nuit_p', u=(0, 1, 0))
    chaine(m, h, [q(0, 4.2, 3.6), q(0, 4.0, 6.4), q(0, 2.0, 8.2), q(0, -0.4, 8.6)], [(3.8, 3.2), (2.6, 2.2), (1.5, 1.3)], 'g_nuit_p', u=(0, 1, 0))
    for s in (1, -1):
        barre(m, h, q(s * 3.8, 3.4, -2.2), q(s * 3.7, -3.0, -0.6), 1.9, 0.9, 'g_nuit_p', u=(s, 0, 0))
    # bandeau sur le bas du visage
    pave(m, h, q(0, -1.6, -1.9), [6.0, 1.7, 4.4], 'g_bande', (0, 0, 3))
    pave(m, 'machoire', q(0, -3.2, -1.4), [5.0, 1.5, 4.8], 'g_bande', (0, 0, -4))
    # mantelet et cape en lambeaux
    pave(m, t, [0, 16.0, -1.6], [9.6, 1.6, 7.0], 'g_nuit_p', (-20, 0, 0))
    for k in range(5):
        x = (k - 2) * 2.0
        pan(m, t, [x, 16.4, 1.9 + (k % 2) * 0.3], [x * 0.10, -1, 0.32], [0, 0, 1], 13.4 - (k * 2 % 3), 3.0, 'g_nuit')
    for s in (1, -1):
        for k in range(3):
            pan(m, 'bras_' + cote(s), add(S(s, d['epaule']), [s * 1.4, 1.0, (k - 1) * 1.5]), [s * 0.55, -1, 0], [s, 0.4, 0], 4.2, 2.0, 'g_nuit')
        bandage(m, d, 'avbras_' + cote(s), C.coude(d, s), S(s, d['main_l']), 2.6, n=4)
        bandage(m, d, 'tibia_' + cote(s), S(s, d['genou']), S(s, d['cheville']), 2.6, n=3)
    # baudrier de fioles
    barre(m, t, [-3.2, 15.0, -4.6], [3.0, 9.2, -3.8], 1.2, 0.6, 'g_cuir2')
    for i in range(3):
        p = [-2.0 + i * 1.9, 13.6 - i * 1.8, -5.0 + i * 0.35]
        pave(m, t, p, [1.0, 1.8, 1.0], 'g_fiole', (0, 0, 12))
        pave(m, t, add(p, [0.2, 1.2, 0]), [0.6, 0.6, 0.6], 'g_corde', (0, 0, 12))
    for s, b in ((-1, 'arme'), (1, 'arme_g')):
        H = S(s, d['main_l' if s > 0 else 'main_r'])
        A = Arme(m, b, H, [s * 0.30, 0.45, -1], [0, -1, -0.45])
        A.b(-1.6, 1.5, 0.9, 0.9, 'g_cuir2')
        A.pic(-1.6, 0, 0, (-1, 0, 0), 1.4, 1.1, 'g_os', parts=2)
        A.b(1.4, 2.1, 3.4, 1.1, 'g_os')
        f = 0.0
        for i, (L, w, p) in enumerate(((2.6, 2.1, 0.0), (2.4, 1.9, 0.18), (2.2, 1.5, 0.42), (1.8, 0.9, 0.7))):
            t0 = 2.0 + (0, 2.5, 4.8, 6.7)[i]
            A.b(t0, t0 + L + 0.2, w, 0.5, 'g_lame', f=f, pente=p)
            A.b(t0, t0 + L + 0.2, 0.5, 0.56, 'g_venin', f=f + w / 2, pente=p)
            f += p * L
        C.poing(m, d, s, A.d)


def kit_chamane(m, d, c):
    """Chamane : ramure et crane de cerf, robe rapiecee, baton-cage d'os ou brule un feu follet."""
    q = lambda *a: add(c, a)
    h, t = 'tete', 'torse'
    ceinture(m, d, 'g_corde', 'g_os')
    pagne(m, d, 7.4, 'g_robe', larg=0.95)
    for s in (1, -1):
        for k in range(2):
            pan(m, 'bassin', [s * (2.0 + k), 8.8, -1.6 + k * 3.8], [s * 0.18, -1, (-0.1, 0.12)[k]], [s * 0.7, 0, (-1, 1)[k]], 6.8, 3.4, 'g_robe')
    # crane de cerf en coiffe
    pave(m, h, q(0, 3.9, 0.2), [6.4, 2.2, 6.4], 'g_crane')
    pave(m, h, q(0, 3.7, -3.9), [3.8, 2.0, 3.2], 'g_crane', (10, 0, 0))
    pave(m, h, q(0, 2.9, -6.6), [2.4, 1.5, 3.6], 'g_crane', (18, 0, 0))
    for s in (1, -1):
        pave(m, h, q(s * 2.4, 4.0, -2.9), [0.9, 1.3, 1.5], 'g_noir')
        pave(m, h, q(s * 2.6, 4.0, -2.9), [0.8, 0.7, 0.8], 'g_follet')
        p, dv = q(s * 2.0, 4.8, 0.6), [s * 0.75, 0.8, 0.45]
        for i, (L, w) in enumerate(((3.4, 1.5), (3.4, 1.25), (3.2, 1.0), (3.0, 0.7))):
            bloc(m, h, p, dv, [0, 0, 1], L + 0.3, w, w, 'g_os')
            nx = add(p, norme(dv), L)
            if i < 3:                                                                    # andouillers
                m.horn(h, nx, [s * 0.25, 1, -0.9 + i * 0.45], 3.4 - i * 0.5, w * 0.85, 'g_os', bend=(0, 0.18, 0.05), parts=3)
            if i == 1:                                                                   # amulettes pendues
                barre(m, h, nx, add(nx, [0, -3.0, 0]), 0.25, 0.25, 'g_corde')
                crane(m, h, add(nx, [0, -3.6, 0]), 0.5)
            p, dv = nx, add(norme(dv), [s * 0.02, 0.32, -0.12])
        for k in range(3):
            pan(m, h, q(s * 3.2, 3.2, 1.0 + k * 1.1), [s * 0.5, -1, 0.5 + k * 0.2], [s, 0.3, 0], 5.6 - k * 0.5, 1.8, 'g_pl_noire' if k % 2 else 'g_pl_rouge')
        # peinture de guerre lumineuse
        pave(m, h, q(s * 2.6, -0.9, -3.35), [0.5, 1.8, 0.4], 'g_follet', (0, 0, s * -12))
        avbras(m, d, s, 0.7, 0.85, 2.3, 'g_or')
        avbras(m, d, s, 0.4, 0.55, 2.7, 'g_corde')
    for k in range(5):                                                                   # collerette de plumes
        a = math.radians(-60 + k * 30)
        pan(m, t, [math.sin(a) * 2.6, 16.6, -0.6 + math.cos(a) * 1.6], [math.sin(a), -0.75, math.cos(a) * 0.9], [0, 1, 0.5], 6.0, 2.8, 'g_pl_noire')
    cape(m, d, 12.0, 8.0, 'g_robe', haut=(15.4, 1.8), n=3)
    for i in range(5):                                                                   # collier : cranes et crocs
        x = (i - 2) * 1.5
        y = 13.7 - (2 - abs(i - 2)) * 0.8
        if i % 2 == 0:
            crane(m, t, [x, y, -5.0], 0.55)
        else:
            m.horn(t, [x, y + 0.6, -4.7], [0, -1, -0.2], 2.0, 0.7, 'g_dent', parts=2)
    # grimoire de peau a la hanche
    pave(m, 'bassin', [3.7, 7.4, 0.4], [1.2, 3.2, 2.6], 'g_cuir', (0, 0, 8))
    pave(m, 'bassin', [3.8, 7.4, 0.2], [0.8, 2.8, 2.7], 'g_bande', (0, 0, 8))
    # baton
    H = S(-1, d['main_r'])
    A = Arme(m, 'arme', H, [0.0, 1, -0.05], [0, 0, -1])
    A.b(-7.2, 3.0, 1.1, 1.1, 'g_bois2')
    A.b(2.8, 9.0, 1.0, 1.0, 'g_bois2', f=0.2, pente=0.05)
    A.b(8.6, 13.2, 1.3, 1.3, 'g_bois2', pente=0.02)
    for tt in (-1.8, 1.8, 9.4, 11.6):
        A.b(tt, tt + 0.8, 1.7, 1.7, 'g_corde')
    crane(m, 'arme', A.q(14.4), 1.35, (0, 0, -1))
    for k in range(6):                                                                   # cage de cotes autour du feu
        a = math.radians(k * 60 + 30)
        ca, sa = math.cos(a), math.sin(a)
        p = A.q(16.0, ca * 1.2, sa * 1.2)
        for L, o in ((2.4, 0.9), (2.4, 0.1), (2.4, -0.55)):
            dv = [A.d[i] + (A.f[i] * ca + A.n[i] * sa) * o for i in range(3)]
            bloc(m, 'arme', p, dv, A.f, L + 0.2, 0.6, 0.6, 'g_os')
            p = add(p, norme(dv), L)
    pave(m, 'arme', A.q(19.2), [1.8, 1.8, 1.8], 'g_follet', (45, 0, 45))
    for f in (A.f, A.n, add(A.f, A.n), add(A.f, A.n, -1)):
        pan(m, 'arme', A.q(17.0), A.d, f, 8.4, 4.4, 'g_feu')
    for k, mt in ((-1, 'g_pl_rouge'), (1, 'g_pl_noire')):
        pan(m, 'arme', A.q(12.6, 0, k * 0.7), [k * -0.35, -1, 0], [0, 0, -1], 5.4, 1.8, mt)
    C.poing(m, d, -1, A.d)
    C.serre(m, d, 1, 0.5)
    # feu follet au creux de la main libre
    L = add(d['main_l'], [0.4, 2.0, -1.2])
    m.bone('follet', 'main_l', L)
    pave(m, 'follet', L, [1.3, 1.3, 1.3], 'g_follet', (45, 0, 45))
    for f in ([1, 0, 0], [0, 0, 1]):
        pan(m, 'follet', add(L, [0, -0.9, 0]), [0, 1, 0], f, 4.2, 2.6, 'g_feu')


# ================================================================== hobgobelins
def spallieres(m, d, mat, s_=(1, -1), k=1.0, pics=2, bord='g_fer2', n=3):
    for s in s_:
        E = S(s, d['epaule'])
        b = 'bras_' + cote(s)
        w = d['bras'][0]
        dv = norme(S(s, (0.75, -0.75, 0)))
        for i in range(n):
            p = add(add(E, [s * (-0.5 + i * 0.25) * k, w * 0.95 * k, 0]), dv, i * 1.7 * k)
            bloc(m, b, p, dv, S(s, (0.75, 0.75, 0)), 2.5 * k, (w * 1.75 - i * 0.5) * k, 0.9, mat)
            bloc(m, b, add(p, dv, 2.1 * k), dv, S(s, (0.75, 0.75, 0)), 0.6 * k, (w * 1.85 - i * 0.5) * k, 1.2, bord)
        for i in range(pics):
            z = (i - (pics - 1) / 2) * w * 0.9 * k
            m.horn(b, add(E, [s * 0.4 * k, w * 1.0 * k, z]), [s * 0.45, 1, 0], 3.6 * k, 1.3 * k, 'g_fer', bend=(s * 0.08, 0, 0), parts=3)


def plastron(m, d, mat='g_fer', e=0.6):
    c = d['colonne']
    t = 'torse'
    y0, y1 = c[2][0] - 1.4, c[3][0] + 0.4
    barre(m, t, [0, y0, c[2][1]], [0, y1, c[3][1]], c[2][2] + e * 1.4, c[2][3] + e * 1.6, mat)
    barre(m, t, [0, y0 + 0.8, c[2][1] - c[2][3] / 2 - e], [0, y1 - 0.4, c[3][1] - c[3][3] / 2 - e], 2.0, 1.2, 'g_fer2')       # arete
    for i in range(2):                                                                     # lames du ventre
        y = c[1][0] + 1.8 - i * 1.7
        pave(m, t, [0, y, c[1][1]], [c[1][2] + e * 1.6 + i * 0.5, 1.5, c[1][3] + e * 1.8 + i * 0.4], mat, (4, 0, 0))


def tassettes(m, d, mat, L=5.0):
    y, z, w, e = d['colonne'][0]
    for s in (1, -1):
        for k, dz in ((0, -1.4), (1, 1.6)):
            bloc(m, 'cuisse_' + cote(s), [s * (w / 2 + 0.1), y + 0.8, z + dz], [s * 0.42, -1, dz * 0.03], [s, 0.4, 0], L, 3.0, 0.7, mat)
            bloc(m, 'cuisse_' + cote(s), add([s * (w / 2 + 0.1), y + 0.8, z + dz], norme([s * 0.42, -1, 0]), L - 0.6), [s * 0.42, -1, 0], [s, 0.4, 0], 0.7, 3.2, 1.0, 'g_fer2')


def jambieres(m, d, mat='g_fer', k=1.25):
    for s in (1, -1):
        tibia(m, d, s, 0.12, 0.95, d['jambe'][2] * k, mat)
        K = S(s, d['genou'])
        pave(m, 'tibia_' + cote(s), add(K, [0, 0.2, -d['jambe'][1] * 0.6]), [d['jambe'][1] * 1.05, 2.6, 1.4], mat, (0, 0, 45))
        m.horn('tibia_' + cote(s), add(K, [0, 0.2, -d['jambe'][1] * 0.8]), [0, 0.15, -1], 1.7, 1.0, 'g_fer2', parts=2)


def gantelets(m, d, s_=(1, -1), mat='g_fer', k=1.18):
    for s in s_:
        avbras(m, d, s, 0.16, 0.86, d['bras'][2] * k, mat)
        avbras(m, d, s, 0.76, 0.9, d['bras'][2] * k + 0.5, 'g_fer2')


def kit_soldat(m, d, c):
    """Legionnaire : armure de recuperation bien tenue, pavois marque de la Main Rouge, epee crantee."""
    q = lambda *a: add(c, a)
    h, t = 'tete', 'torse'
    plastron(m, d)
    pave(m, t, [0, 26.6, -0.8], [8.4, 1.6, 6.4], 'g_maille')
    ceinture(m, d)
    pagne(m, d, 8.6, 'g_rouge', cotes=False)
    tassettes(m, d, 'g_fer', 5.0)
    spallieres(m, d, 'g_fer', pics=0)
    spallieres(m, d, 'g_fer', (-1,), pics=2, n=1, k=1.06)
    gantelets(m, d)
    jambieres(m, d)
    # casque : calotte, nasal, crete de crin
    pave(m, h, q(0, 3.5, 0.3), [7.2, 2.8, 7.0], 'g_fer')
    pave(m, h, q(0, 5.3, 0.4), [5.0, 1.2, 5.0], 'g_fer')
    pave(m, h, q(0, 2.3, 0.2), [7.7, 0.9, 7.6], 'g_fer2')
    pave(m, h, q(0, 0.7, -3.75), [1.1, 3.6, 0.8], 'g_fer2')
    pave(m, h, q(0, 0.6, 3.5), [6.6, 4.6, 0.9], 'g_maille')
    for s in (1, -1):
        pave(m, h, q(s * 3.35, -0.9, -1.7), [0.8, 4.0, 2.6], 'g_fer', (0, 0, s * -4))
    for i in range(7):
        a = math.radians(125 - i * 24)
        pan(m, h, q(0, 4.6 + 1.0 * math.sin(a), 0.4 - 2.0 * math.cos(a)), [0, math.sin(a), -math.cos(a)], [1, 0, 0], 4.4 - abs(i - 2) * 0.2, 2.6, 'g_pl_rouge')
    # pavois
    H = d['main_l']
    b = 'arme_g'
    F = norme([0.35, 0.05, -1])                                                            # normale du bouclier
    R = norme(croix([0, 1, 0], F))
    U = croix(F, R)
    o = add(H, F, 2.0)
    pt = lambda x, y, z=0.0: [o[i] + R[i] * x + U[i] * y + F[i] * z for i in range(3)]
    for i in range(4):
        x = (i - 1.5) * 2.6
        bloc(m, b, pt(x, -9.0 - (1 - abs(i - 1.5)) * 0.8, -abs(x) * 0.12), U, F, 17.0 + (i % 2) * 0.7, 2.55, 0.9, 'g_bois')
    for y in (-6.6, 5.2):
        bloc(m, b, pt(-5.4, y, 0.5), R, F, 10.8, 1.5, 0.7, 'g_fer')
    bloc(m, b, pt(0, -7.4, 0.62), U, F, 12.0, 8.8, 0.10, 'g_main', faces=['up'])
    for x in (-5.4, 5.4):
        bloc(m, b, pt(x, -9.0, -0.3), U, F, 17.2, 0.9, 1.4, 'g_fer2')
    for x, y in ((-3.9, 8.0), (-1.3, 8.8), (1.3, 8.2), (3.9, 8.6)):
        m.horn(b, pt(x, y), U, 2.6, 1.0, 'g_fer', parts=2)
    for x in (-3.9, 3.9):
        m.horn(b, pt(x, -5.9, 0.8), F, 1.8, 1.1, 'g_fer', parts=2)
        m.horn(b, pt(x, 5.9, 0.8), F, 1.8, 1.1, 'g_fer', parts=2)
    C.poing(m, d, 1, U)
    # epee crantee
    A = Arme(m, 'arme', S(-1, d['main_r']), [-0.10, 1, -0.42], [0, -0.42, -1])
    A.b(-3.2, 2.0, 1.1, 1.1, 'g_cuir2')
    A.b(-4.0, -3.0, 1.7, 1.7, 'g_fer2')
    A.b(1.8, 2.9, 5.0, 1.5, 'g_fer2')
    A.b(2.8, 15.6, 2.6, 0.7, 'g_lame')
    A.b(15.4, 18.0, 1.9, 0.6, 'g_lame', f=0.4)
    A.b(17.8, 19.4, 1.0, 0.5, 'g_lame', f=0.8)
    for i in range(5):
        A.pic(4.6 + i * 2.4, 1.0, 0, (0.7, 1, 0), 1.7, 0.9, 'g_fil', parts=2)
    C.poing(m, d, -1, A.d)


def kit_broyeur(m, d, c):
    """Broyeur : colosse a museliere de fer, chaines, marteau taille dans une borne de pierre."""
    q = lambda *a: add(c, a)
    h, t = 'tete', 'torse'
    y, z, w, e = d['colonne'][0]
    ceinture(m, d, 'g_cuir')
    pave(m, 'bassin', [0, y + 2.0, z - 0.2], [w + 1.0, 1.4, e + 1.2], 'g_corde')
    pagne(m, d, 9.0, 'g_haillon', larg=0.6)
    crane(m, 'bassin', [0, y + 0.8, z - e / 2 - 1.0], 1.2)
    # museliere
    j = 'machoire'
    pave(m, j, q(0, -3.3, -1.4), [6.6, 2.8, 5.4], 'g_fer2')
    for i in range(5):
        pave(m, j, q((i - 2) * 1.25, -2.5, -4.5), [0.7, 3.6, 0.7], 'g_fer')
    pave(m, h, q(0, -0.4, 0.5), [6.8, 0.9, 6.4], 'g_cuir2')
    pave(m, h, q(0, 2.9, 0.2), [6.7, 1.2, 6.5], 'g_cuir2')
    for s in (1, -1):
        m.horn(h, q(s * 2.6, 3.6, -0.6), [s * 0.9, 0.5, -0.2], 5.0, 2.0, 'g_os', bend=(s * -0.12, 0.42, -0.16), parts=4)
        pave(m, h, q(s * 2.55, 3.8, -0.6), [2.2, 2.0, 2.4], 'g_fer2', (0, 0, s * -30))
    # chaines croisees sur le torse, anneau
    cy, cz = d['colonne'][2][0], d['colonne'][2][1] - d['colonne'][2][3] / 2 - 0.9
    ex, ey, ez = d['epaule']
    for s in (1, -1):
        maillons(m, t, [s * (ex - 1.2), ey + 2.4, cz + 1.2], [s * 1.0, cy + 0.6, cz - 0.3], 5, 1.5)
        maillons(m, t, [s * 1.0, cy - 0.8, cz - 0.3], [s * (w / 2 + 0.6), y + 3.0, cz + 1.8], 5, 1.5)
        maillons(m, t, [s * (ex - 1.2), ey + 2.4, cz + 1.2], [s * (ex - 2.4), ey + 0.6, cz + 9.4], 5, 1.5)
    for wd, hh in ((3.4, 1.8), (1.8, 3.4), (2.8, 2.8)):
        pave(m, t, [0, cy, cz - 0.4], [wd, hh, 0.9], 'g_fer')
    bloc(m, t, [2.0, cy + 1.0, cz + 0.62], [0, 1, 0], [0, 0, -1], 5.0, 3.8, 0.1, 'g_main', faces=['up'])
    # epaule gauche : roue de chariot en guise de spalliere ; droite : cicatrices de clous
    E = d['epaule']
    b = 'bras_l'
    N = norme([0.8, 0.75, 0])
    K = add(E, N, d['bras'][0] * 0.72)
    X, Y = [0, 0, 1], norme(croix(N, [0, 0, 1]))
    for k in range(8):
        a = math.radians(k * 45)
        r = [X[i] * math.cos(a) + Y[i] * math.sin(a) for i in range(3)]
        tg = [-X[i] * math.sin(a) + Y[i] * math.cos(a) for i in range(3)]
        bloc(m, b, add(add(K, r, 4.4), tg, -2.0), tg, N, 4.0, 1.2, 1.2, 'g_fer2')
        if k % 2 == 0:
            bloc(m, b, K, r, N, 4.4, 1.0, 0.8, 'g_bois')
        else:
            m.horn(b, add(K, r, 4.8), r, 2.4, 1.2, 'g_fer', parts=2)
    m.horn(b, K, N, 3.4, 2.4, 'g_fer', parts=3)
    for i in range(3):
        m.horn('bras_r', add(S(-1, E), [-1.6, 2.4, (i - 1) * 1.7]), [-0.6, 1, 0], 2.6, 0.8, 'g_fer', parts=2)
    for s in (1, -1):
        avbras(m, d, s, 0.30, 0.50, d['bras'][2] * 1.15, 'g_fer2')
        avbras(m, d, s, 0.72, 0.92, d['bras'][2] * 1.05, 'g_fer2')
        tibia(m, d, s, 0.25, 0.95, d['jambe'][2] * 1.2, 'g_ours')
        tibia(m, d, s, 0.45, 0.55, d['jambe'][2] * 1.3, 'g_corde')
    # marteau tenu a deux mains en travers
    A = Arme(m, 'arme', S(-1, d['main_r']), sub(d['main_l'], S(-1, d['main_r'])), [0, 0.25, -1])
    A.b(-9.0, 22.0, 1.6, 1.6, 'g_bois2')
    for tt in (-9.4, 3.0, 9.6, 16.4):
        A.b(tt, tt + 1.4, 2.3, 2.3, 'g_fer2' if tt < 0 else 'g_corde')
    T = 23.6
    A.b(T - 3.4, T + 3.4, 12.6, 6.4, 'g_pierre')
    A.b(T - 2.8, T + 4.0, 9.0, 7.0, 'g_pierre')
    for f in (-3.4, 3.4):
        A.b(T - 3.8, T + 4.4, 1.6, 7.6, 'g_fer', f=f)
    for f in (-1, 1):
        for a_, n_ in ((-1.7, -1.7), (-1.7, 1.7), (1.7, -1.7), (1.7, 1.7)):
            A.pic(T + a_, f * 6.0, n_, (0, f, 0), 2.4, 1.6, 'g_fer', parts=2)
    A.pic(T + 3.8, 0, 0, (1, 0, 0), 3.4, 2.0, 'g_fer', parts=3)
    maillons(m, 'arme', A.q(T - 3.6, 3.4), add(A.q(T - 3.6, 3.4), [1.0, -7.0, 0]), 5, 1.4)
    C.poing(m, d, -1, A.d)
    C.poing(m, d, 1, A.d)


def etendard(m, os_, p, d, L, larg, drap, mat='g_rouge_main'):
    d = norme(d)
    bloc(m, os_, p, d, [0, 0, -1], L, 0.9, 0.9, 'g_bois2')
    T = add(p, d, L - 1.2)
    lat = norme(croix(d, [0, 0, -1]))
    bloc(m, os_, add(T, lat, -larg * 0.62), lat, [0, 1, 0], larg * 1.24, 0.8, 0.8, 'g_bois2')
    pan(m, os_, add(T, [0, 0, -0.6]), [0, -1, 0.06], [0, 0, -1], drap, larg, mat)
    crane(m, os_, add(T, d, 2.0), 0.95)
    m.horn(os_, add(T, d, 3.2), d, 3.2, 1.0, 'g_fer', parts=3)
    for s in (1, -1):
        pan(m, os_, add(T, lat, s * larg * 0.55), [0, -1, 0.1], [0, 0, -1], 4.6, 1.6, 'g_pl_noire')


def kit_capitaine(m, d, c):
    """Chef de guerre : heaume a cornes, etendards de la Main Rouge dans le dos, fourrure d'ours, guisarme."""
    q = lambda *a: add(c, a)
    h, t = 'tete', 'torse'
    plastron(m, d, 'g_fer2')
    cy, cz = d['colonne'][2][0] + 1.8, d['colonne'][2][1] - d['colonne'][2][3] / 2 - 1.4
    crane(m, t, [0, cy, cz], 1.5)
    for s in (1, -1):
        chaine(m, t, [[s * 1.8, cy + 1.2, cz + 0.4], [s * 4.2, cy + 3.0, cz + 0.9]], [(0.8, 0.6)], 'g_or')
    ceinture(m, d, 'g_cuir', 'g_or')
    pagne(m, d, 9.8, 'g_rouge_main', larg=0.82, cotes=False)
    tassettes(m, d, 'g_fer2', 6.0)
    for i in range(3):                                                                    # cranes a la ceinture
        crane(m, 'bassin', [(3.9, 4.4, -4.2)[i], 14.0 - (i == 1) * 1.8, (-2.2, 0.6, -1.6)[i]], 0.75, ((0.5, 0, -1), (1, 0, 0), (-0.6, 0, -1))[i])
    spallieres(m, d, 'g_fer2', pics=3, bord='g_or', k=1.12)
    gantelets(m, d, mat='g_fer2')
    jambieres(m, d, 'g_fer2', 1.3)
    # col de fourrure et cape
    for r in range(2):
        for k in range(9):
            a = math.radians(-112 + k * 28)
            x, z = math.sin(a), math.cos(a)
            pan(m, t, [x * (3.6 + r * 0.7), 27.4 - r * 0.9, -0.6 + z * (2.4 + r * 0.6)], [x, -0.55 - r * 0.4, z], [x * 0.5, 1, z * 0.5], 4.8, 3.2, 'g_m_ours')
    for k in range(5):
        x = (k - 2) * 2.5
        pan(m, t, [x, 26.0, 3.0 + (k % 2) * 0.35], [x * 0.05, -1, 0.17], [0, 0, 1], 22.0 - (k * 2 % 3), 3.6, 'g_rouge')
    # heaume
    pave(m, h, q(0, 3.6, 0.3), [7.2, 2.6, 7.0], 'g_fer2')
    pave(m, h, q(0, 5.3, 0.6), [5.2, 1.2, 5.4], 'g_fer2')
    pave(m, h, q(0, 2.5, 0.1), [7.8, 0.9, 7.8], 'g_or')
    pave(m, h, q(0, 0.9, 3.5), [7.0, 5.0, 1.0], 'g_fer2')
    barre(m, h, q(0, 5.4, -3.2), q(0, 6.4, 3.4), 1.2, 1.4, 'g_or', u=(0, 1, 0))
    bloc(m, h, q(0, 3.0, -3.8), [0, -1, -0.1], [0, 0, -1], 3.8, 1.3, 0.8, 'g_or')
    for s in (1, -1):
        bloc(m, h, q(s * 3.5, 2.4, -1.8), [s * 0.02, -1, -0.12], [s, 0, 0], 5.8, 3.0, 0.8, 'g_fer2')
        p, dv = q(s * 3.0, 3.9, 0.2), [s, 0.25, -0.1]
        pave(m, h, p, [2.2, 2.6, 2.6], 'g_or', (0, 0, s * 12))
        for i in range(6):                                                                 # grandes cornes de buffle
            w = 2.2 - i * 0.32
            bloc(m, h, p, dv, [0, 0, 1], 2.2, w, w, 'g_griffe' if i > 3 else 'g_os')
            p = add(p, norme(dv), 1.9)
            dv = add(norme(dv), [s * -0.10, 0.42, -0.04])
    for i in range(6):                                                                     # longue queue de crin
        a = math.radians(70 - i * 26)
        pan(m, h, q(0, 6.0 - i * 0.2, 1.8 + i * 0.45), [0, math.sin(a), math.cos(a)], [1, 0, 0], 6.6 + i * 0.3, 3.0, 'g_crin')
    # etendards de dos
    m.bone('etendards', t, [0, 23, 3.4])
    pave(m, 'etendards', [0, 21.6, 3.6], [6.6, 5.0, 1.6], 'g_cuir')
    for s in (1, -1):
        etendard(m, 'etendards', [s * 2.2, 18.4, 4.6], [s * 0.34, 1, 0.06], 27.0, 6.4, 13.0)
    # guisarme : lame en croissant, crochet, queue de loup
    A = Arme(m, 'arme', S(-1, d['main_r']), [-0.04, 1, -0.06], [-0.25, 0, -1])
    A.b(-12.6, 16.4, 1.3, 1.3, 'g_bois2')
    A.pic(-12.4, 0, 0, (-1, 0, 0), 2.6, 1.5, 'g_fer', parts=2)
    for tt in (-4.6, 3.0, 9.0):
        A.b(tt, tt + 1.2, 1.9, 1.9, 'g_cuir')
    A.b(14.8, 17.4, 2.2, 2.2, 'g_or')
    A.b(16.6, 27.0, 2.6, 0.8, 'g_lame', f=0.9)
    f0 = 1.8
    for i, (L, w, p) in enumerate(((2.8, 3.0, 0.5), (3.4, 3.6, 0.12), (3.2, 3.0, -0.2), (3.0, 1.9, -0.55), (2.2, 1.0, -0.8))):
        t0 = 15.6 + (0, 2.7, 6.0, 9.0, 11.6)[i]
        A.b(t0, t0 + L + 0.2, w, 0.65, 'g_lame', f=f0 + 1.0, pente=p)
        A.b(t0, t0 + L + 0.2, 0.6, 0.45, 'g_fil', f=f0 + 1.0 + w / 2, pente=p)
        f0 += p * L
    A.pic(18.6, -0.4, 0, (0.25, -1, 0), 5.6, 1.6, 'g_fer', parts=4, courbe=(-0.35, 0, 0))
    for k in range(4):
        pan(m, 'arme', A.q(14.6, 0.8 * math.cos(k * 1.57), 0.8 * math.sin(k * 1.57)), [0.25 * math.cos(k * 1.57), -1, 0.25 * math.sin(k * 1.57)],
            [math.cos(k * 1.57), 0, math.sin(k * 1.57)], 5.4, 2.4, 'g_crin')
    C.poing(m, d, -1, A.d)
    C.serre(m, d, 1)


def kit_roi(m, d, c):
    """Roi gobelin : couronne d'epees brisees, heaumes d'aventuriers en trophees, manteau d'ours, enorme fendoir."""
    q = lambda *a: add(c, a)
    h, t = 'tete', 'torse'
    y, z, w, e = d['colonne'][0]
    # couronne : bandeau d'or et lames prises aux vaincus
    pave(m, h, q(0, 3.2, 0.2), [7.4, 1.6, 7.2], 'g_or')
    pave(m, h, q(0, 3.2, -3.6), [2.0, 2.0, 0.9], 'g_braise', (0, 0, 45))
    for k in range(9):
        a = math.radians(-160 + k * 40)
        x, zz = math.sin(a), -math.cos(a)
        L = (7.6, 5.2, 6.6, 8.8, 10.4, 8.0, 6.2, 5.6, 7.0)[k]
        p, dv = q(x * 3.4, 3.4, 0.2 + zz * 3.2), [x * 0.42, 1, zz * 0.34]
        fil = norme(croix([0, 1, 0], [x, 0, zz]))
        bloc(m, h, p, dv, fil, L * 0.8, 0.6, 1.8, 'g_lame')
        p2 = add(p, norme(dv), L * 0.78)
        bloc(m, h, p2, dv, fil, L * 0.24, 0.5, 1.1, 'g_fil')
        if k % 2 == 0:                                                                     # garde de l'epee
            bloc(m, h, add(add(p, norme(dv), 1.4), fil, -1.6), fil, dv, 3.2, 0.9, 0.7, 'g_or')
    # barbiche tressee, anneau de nez
    for s in (1, -1):
        chaine(m, 'machoire', [q(s * 1.3, -4.0, -4.0), q(s * 1.6, -6.6, -4.6), q(s * 1.5, -8.8, -4.4)], [(1.2, 1.2), (0.9, 0.9)], 'g_crin')
        pave(m, 'machoire', q(s * 1.6, -6.7, -4.6), [1.5, 0.9, 1.5], 'g_or')
    pave(m, h, q(0, -2.2, -6.2), [1.7, 1.7, 0.4], 'g_or')
    # manteau : col epais, longs pans
    m.bone('manteau', t, [0, 27, 3])
    ex, ey, ez = d['epaule']
    for r in range(3):
        for k in range(11):
            a = math.radians(-125 + k * 25)
            x, zz = math.sin(a), math.cos(a)
            pan(m, 'manteau', [x * (5.4 + r * 1.5), ey + 3.6 - r * 1.3, -0.8 + zz * (3.4 + r * 0.9)], [x, -0.35 - r * 0.35, zz], [x * 0.5, 1, zz * 0.5], 6.0, 4.0, 'g_m_ours')
    for k in range(6):
        x = (k - 2.5) * 3.2
        pan(m, 'manteau', [x, ey + 1.6, 4.8 + (k % 2) * 0.4], [x * 0.03, -1, 0.17], [0, 0, 1], 25.0 - (k * 2 % 3), 4.4, 'g_rouge')
        for r in range(2):
            pan(m, 'manteau', [x, ey - 3 - r * 5, 5.9 + r * 0.9 + (k % 2) * 0.3], [x * 0.03, -1, 0.26], [0, 0, 1], 6.4, 4.0, 'g_m_ours')
    # heaumes-trophees pendus en bandouliere
    cz = d['colonne'][1][1] - d['colonne'][1][3] / 2
    maillons(m, t, [ex - 1.6, ey + 1.6, cz + 0.6], [-w / 2 - 0.4, y + 2.4, cz + 0.2], 11, 1.5, 'g_fer2', fleche=0.6)
    for i, u in enumerate((0.26, 0.55, 0.84)):
        p = [ex - 1.6 + (-w / 2 - 0.4 - ex + 1.6) * u, ey + 1.6 + (y + 2.4 - ey - 1.6) * u - 2.0, cz - 1.3 - 0.4 * (i == 1)]
        if i == 1:
            crane(m, t, p, 1.25)
        else:
            pave(m, t, p, [3.2, 3.2, 3.0], 'g_fer', (0, 12, 8))
            pave(m, t, add(p, [0, 0.0, -1.3]), [2.6, 0.7, 0.8], 'g_noir', (0, 12, 8))
            pave(m, t, add(p, [0, -0.6, -1.5]), [0.5, 2.4, 0.5], 'g_or', (0, 12, 8))
            pan(m, t, add(p, [0, 1.6, 0.4]), [0.2, 0.7, 0.8], [1, 0, 0], 3.2, 1.6, ('g_pl_rouge', '', 'g_pl_noire')[i])
    ceinture(m, d, 'g_cuir', 'g_or')
    for s in (1, -1):
        crane(m, 'bassin', [s * 3.0, y + 0.7, z - e / 2 - 0.9], 0.9)
    pagne(m, d, 10.0, 'g_rouge_main', larg=0.62)
    spallieres(m, d, 'g_fer2', (-1,), pics=3, bord='g_or', k=1.15)
    for s in (1, -1):
        avbras(m, d, s, 0.25, 0.85, d['bras'][2] * 1.14, 'g_fer2')
        avbras(m, d, s, 0.2, 0.32, d['bras'][2] * 1.26, 'g_or')
        avbras(m, d, s, 0.76, 0.88, d['bras'][2] * 1.26, 'g_or')
        A_, B_ = C.coude(d, s), S(s, d['main_l' if s > 0 else 'main_r'])
        for i in range(3):
            m.horn('avbras_' + cote(s), add(add(A_, sub(B_, A_), 0.36 + i * 0.18), [s * d['bras'][2] * 0.5, 0, 0]), [s, 0.3, 0.3], 2.4, 1.1, 'g_fer', parts=2)
        tibia(m, d, s, 0.2, 0.96, d['jambe'][2] * 1.22, 'g_fer2')
        tibia(m, d, s, 0.16, 0.28, d['jambe'][2] * 1.34, 'g_or')
    # fendoir royal, appuye pointe en l'air
    A = Arme(m, 'arme', S(-1, d['main_r']), [-0.20, 1, -0.22], [-0.35, -0.2, -1])
    A.b(-7.0, 7.0, 1.6, 1.6, 'g_cuir2')
    A.pic(-6.8, 0, 0, (-1, 0, 0), 2.8, 2.2, 'g_or', parts=2)
    A.b(6.2, 8.0, 5.4, 2.4, 'g_or')
    crane(m, 'arme', A.q(7.2, 0, 1.6), 1.0, A.n)
    A.b(7.6, 26.0, 6.2, 1.1, 'g_lame', f=1.8)
    A.b(25.6, 29.0, 4.4, 1.0, 'g_lame', f=2.6)
    A.b(28.6, 31.4, 2.2, 0.9, 'g_lame', f=3.6)
    A.b(8.0, 25.0, 1.6, 1.5, 'g_fer2', f=-0.8)
    for tt, L in ((8.4, 4.2), (13.6, 3.0), (17.6, 5.2), (23.6, 5.0)):                        # tranchant ebreche
        A.b(tt, tt + L, 1.0, 0.6, 'g_fil', f=5.2)
    for i in range(3):
        A.pic(11.0 + i * 5.2, -1.4, 0, (0.4, -1, 0), 2.6, 1.5, 'g_fer', parts=2)
    bloc(m, 'arme', A.q(11.4, 2.2, 0.62), A.d, A.n, 7.6, 5.2, 0.1, 'g_main', faces=['up'])
    bloc(m, 'arme', A.q(11.4, 2.2, -0.62), A.d, [-x for x in A.n], 7.6, 5.2, 0.1, 'g_main', faces=['up'])
    C.poing(m, d, -1, A.d)
    C.serre(m, d, 1)


# ================================================================== assemblage
def morpho(base, **kw):
    d = copy.deepcopy(base)
    d.update(kw)
    return d


def elargi(base, kx, km, **kw):
    """Corps plus massif : kx = largeur du tronc, km = epaisseur des membres."""
    d = copy.deepcopy(base)
    d['colonne'] = [(y, z, w * kx, h * (1 + (kx - 1) * 0.8)) for y, z, w, h in d['colonne']]
    d['bras'] = tuple(x * km for x in d['bras'])
    d['jambe'] = tuple(x * km for x in d['jambe'])
    d['poing'] *= 1 + (km - 1) * 0.8
    d['pied'] = tuple(x * (1 + (km - 1) * 0.7) for x in d['pied'])
    d['cou'] *= km
    for k in ('hanche', 'genou', 'cheville', 'epaule', 'main_l', 'main_r'):
        d[k] = (d[k][0] * kx,) + tuple(d[k][1:])
    d.update(kw)
    return d


RANGS = {
    'larbin': dict(nom='Larbin', d=morpho(C.GOBELIN, e=0.82, main_r=(6.4, 8.6, -5.4)), kit=kit_larbin, nez=1.05, oreilles=9.0),
    'rodeur': dict(nom='Rôdeur', d=morpho(C.GOBELIN, e=0.88, main_l=(6.2, 11.4, -7.0), main_r=(5.6, 8.0, -4.8), ventre=None), kit=kit_rodeur, nez=0.95, oreilles=10.0),
    'egorgeur': dict(nom='Égorgeur', d=morpho(C.GOBELIN, e=0.88, main_l=(7.2, 9.6, -6.0), main_r=(7.2, 8.8, -6.6), ventre=None), kit=kit_egorgeur, nez=1.0, oreilles=10.0),
    'chamane': dict(nom='Chamane', d=morpho(C.GOBELIN, e=0.94, main_l=(6.8, 10.6, -6.2), main_r=(7.4, 10.4, -6.0)), kit=kit_chamane, nez=1.15, oreilles=9.5),
    'soldat': dict(nom='Légionnaire hobgobelin', d=morpho(C.HOB, main_l=(6.8, 16.6, -6.6), main_r=(9.2, 14.6, -5.0)), kit=kit_soldat, defenses=2.4),
    'broyeur': dict(nom='Broyeur hobgobelin', d=elargi(C.HOB, 1.38, 1.36, e=1.2, main_l=(5.6, 19.2, -9.6), main_r=(9.0, 13.0, -7.4), tete=(29.4, -4.6)), kit=kit_broyeur, defenses=3.6),
    'capitaine': dict(nom='Chef de guerre hobgobelin', d=elargi(C.HOB, 1.1, 1.1, e=1.1, main_r=(10.4, 16.0, -5.4)), kit=kit_capitaine, defenses=3.2),
    'roi': dict(nom='Roi gobelin', d=elargi(C.HOB, 1.46, 1.42, e=1.42, tete=(29.6, -4.8), main_r=(12.4, 15.6, -6.4), main_l=(12.4, 14.4, -4.6),
                                             ventre=(17.4, -4.2, 7.6, 6.8, 2.6)), kit=kit_roi, defenses=3.6, oreilles=12.0, crochu=True),
}
CLASSES = list(RANGS)


def build(rang, echelle=True):
    r = RANGS[rang]
    d = r['d']
    m = Model('gobelin_' + rang)
    C.corps(m, d)
    if rang in ('larbin', 'rodeur', 'egorgeur', 'chamane'):
        c = C.tete_gobelin(m, d, r['nez'], r['oreilles'])
    else:
        c = C.tete_hob(m, d, r.get('oreilles', 6.4), r['defenses'], r.get('crochu', False))
    r['kit'](m, d, c)
    return agrandir(m, d['e']) if echelle else m
