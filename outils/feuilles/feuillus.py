"""Le peuple des feuilles (la cour des Hautes-Feuilles) : grands, fins et nobles, plus hauts que le joueur.

build(rang) : lancier, duelliste, tireur (sarbacane), mage (magie de la vie), reine (la femme-fleur).
Memes noms d'os que les autres peuples (bassin, torse, cou, tete, bras, avbras, main, cuisse, tibia, pied, arme, arme_g)."""
import copy
import math
import matieres_feuilles  # noqa: F401
from formes_feuilles import (Model, Arme, S, add, sub, norme, croix, bloc, barre, chaine, pave, paire, cote, feuille, ronde, agrandir)

CORPS = dict(
    colonne=[(17.0, 0.3, 4.6, 3.4), (20.4, 0.0, 3.7, 2.9), (23.8, -0.4, 5.4, 3.7), (27.0, 0.0, 6.4, 3.4)],
    hanche=(1.7, 17.0, 0.3), genou=(2.4, 9.4, -1.0), cheville=(2.5, 1.8, 0.8), epaule=(4.2, 27.0, 0.1),
    main_l=(6.6, 17.6, -5.6), main_r=(7.2, 19.0, -4.6), coude_l=(1.9, -0.8, 2.4), coude_r=(1.9, -0.8, 2.4),
    bras=(2.1, 1.8, 1.9, 1.5), jambe=(2.6, 2.0, 2.0, 1.5), poing=1.8, tete=(32.9, -0.7), jambes=True)
RANGS = {
    'lancier': dict(nom='Garde-lance', e=1.10, main_l=(7.4, 20.4, -5.0), main_r=(7.4, 20.6, -4.2)),
    'duelliste': dict(nom='Duelliste', soulier='v_bois', e=1.10, main_r=(7.0, 21.0, -6.4), main_l=(6.4, 18.6, 3.6), coude_l=(3.2, 0.2, 1.8)),
    'tireur': dict(nom='Tireur à la sarbacane', e=1.05, main_l=(0.9, 29.2, -12.6), main_r=(1.0, 30.0, -7.0),
                   coude_l=(3.0, -2.6, 1.0), coude_r=(4.4, -2.6, 0.6)),
    'mage': dict(nom='Mage de la vie', e=1.12, main_l=(8.2, 22.6, -7.0), main_r=(7.6, 21.0, -4.6), coude_l=(2.6, -2.6, 1.4), jambes=False),
    'reine': dict(nom='Reine-Fleur', e=1.32, main_l=(8.2, 22.4, -5.4), main_r=(8.4, 21.6, -4.4), coude_l=(2.2, -2.0, 1.6), jambes=False),
}
CLASSES = list(RANGS)
TETE = 0.88                                                             # petite tete, silhouette elancee


def H_(d, s):
    return S(s, d['main_l' if s > 0 else 'main_r'])


def coude(d, s):
    E, H, o = S(s, d['epaule']), H_(d, s), S(s, d['coude_l' if s > 0 else 'coude_r'])
    return [(E[i] + H[i]) / 2 + o[i] for i in range(3)]


def corps(m, d):
    c = d['colonne']
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, c[0][0], c[0][1]])
    m.bone('torse', 'bassin', [0, c[0][0] + 1, c[0][1]])
    pave(m, 'bassin', [0, c[0][0] - 0.2, c[0][1]], [c[0][2], 3.0, c[0][3]], 'v_peau')
    for i in range(3):
        barre(m, 'torse', [0, c[i][0], c[i][1]], [0, c[i + 1][0], c[i + 1][1]], (c[i][2] + c[i + 1][2]) / 2, (c[i][3] + c[i + 1][3]) / 2, 'v_peau', rab=0.35)
    ep = d['epaule']
    for s in (1, -1):
        k = cote(s)
        barre(m, 'torse', [0, c[3][0] + 0.6, 0.2], S(s, add(ep, [0, 0.3, 0])), 2.0, 2.0, 'v_peau', u=(0, 1, 0))
        barre(m, 'torse', [0, 26.6, -1.9], S(s, (3.6, 27.6, -1.4)), 0.6, 0.7, 'v_peau2', u=(0, 1, 0))      # clavicules
        E, C, H = S(s, ep), coude(d, s), H_(d, s)
        b0, b1, b2, b3 = d['bras']
        m.bone('bras_' + k, 'torse', E)
        m.bone('avbras_' + k, 'bras_' + k, C)
        m.bone('main_' + k, 'avbras_' + k, H)
        dv, fv = sub(C, E), sub(H, C)
        pave(m, 'bras_' + k, E, [b0 * 1.12] * 3, 'v_peau')
        barre(m, 'bras_' + k, E, add(E, dv, 0.6), b0, b0, 'v_peau', rab=0.2)
        barre(m, 'bras_' + k, add(E, dv, 0.5), C, b1, b1, 'v_peau', rab=0.4)
        barre(m, 'avbras_' + k, C, add(C, fv, 0.55), b2, b2, 'v_peau', rab=0.4)
        barre(m, 'avbras_' + k, add(C, fv, 0.5), H, b3, b3, 'v_peau', rab=0.1)
        if not d['jambes']:
            continue
        hx, kn, an = S(s, d['hanche']), S(s, d['genou']), S(s, d['cheville'])
        if s < 0:                                                       # contrapposto : la jambe droite recule un peu
            kn, an = add(kn, [0, 0, 0.8]), add(an, [0, 0, 1.6])
        j0, j1, j2, j3 = d['jambe']
        m.bone('cuisse_' + k, 'bassin', hx)
        m.bone('tibia_' + k, 'cuisse_' + k, kn)
        m.bone('pied_' + k, 'tibia_' + k, an)
        kv, av = sub(kn, hx), sub(an, kn)
        barre(m, 'cuisse_' + k, hx, add(hx, kv, 0.6), j0, j0 * 1.1, 'v_peau', rab=0.3)
        barre(m, 'cuisse_' + k, add(hx, kv, 0.5), kn, j1, j1 * 1.05, 'v_peau', rab=0.4)
        barre(m, 'tibia_' + k, kn, add(kn, av, 0.55), j2, j2 * 1.15, 'v_peau', rab=0.3)
        barre(m, 'tibia_' + k, add(kn, av, 0.5), an, j3, j3, 'v_peau', rab=0.4)
        pave(m, 'pied_' + k, add(an, [0, -1.0, -0.5]), [1.9, 1.6, 3.2], d.get('soulier', 'v_tige'))
        bloc(m, 'pied_' + k, add(an, [0, -1.2, -1.8]), [s * 0.12, 0.02, -1], [0, 1, 0], 2.4, 1.5, 1.1, d.get('soulier', 'v_tige'))
        m.horn('pied_' + k, add(an, [s * 0.25, -1.1, -3.9]), [s * 0.12, 0.2, -1], 2.0, 0.9, d.get('soulier', 'v_tige'), bend=(0, 0.35, 0), parts=3)
    m.bone('arme', 'main_r', H_(d, -1))
    m.bone('arme_g', 'main_l', H_(d, 1))


def poing(m, d, s, axe):
    k, H, p = 'main_' + cote(s), H_(d, s), d['poing']
    fv = norme(sub(H, coude(d, s)))
    a = norme(axe)
    bloc(m, k, add(add(H, fv, -0.1), a, -p * 0.5), a, fv, p, p * 0.9, p * 0.85, 'v_peau')
    t = norme(croix(a, fv))
    for i in range(4):
        q = add(add(H, a, (i - 1.5) * p * 0.26), fv, p * 0.42)
        bloc(m, k, add(q, t, -p * 0.55), t, fv, p * 1.1, p * 0.22, p * 0.4, 'v_peau2')


def paume(m, d, s, vers, haut):
    """Main ouverte et elegante : doigts longs, vers et haut (dos de la main) donnes."""
    k, H, p = 'main_' + cote(s), H_(d, s), d['poing']
    v = norme(vers)
    lat = norme(croix(v, haut))
    bloc(m, k, add(H, v, -0.3), v, haut, p * 0.95, p * 0.95, p * 0.5, 'v_peau')
    for i in range(4):
        q = add(add(H, v, p * 0.55), lat, (i - 1.5) * p * 0.26)
        dr = norme(add(v, lat, (i - 1.5) * 0.16))
        bloc(m, k, q, dr, haut, p * (0.62 + 0.1 * (i in (1, 2))), p * 0.2, p * 0.24, 'v_peau')
        bloc(m, k, add(q, dr, p * 0.6), add(dr, haut, -0.35), haut, p * 0.5, p * 0.18, p * 0.2, 'v_peau2')
    bloc(m, k, add(H, lat, p * 0.45 * (1 if s > 0 else -1)), add(v, lat, 0.9 * (1 if s > 0 else -1)), haut, p * 0.7, p * 0.24, p * 0.26, 'v_peau')


def tete(m, d, oeil='v_oeil', levre='v_levre', oreille='v_f_hetre', doux=False):
    y, z = d['tete']
    c = [0, y, z]
    q = lambda *a: add(c, a)
    m.bone('cou', 'torse', [0, 27.6, 0.1])
    barre(m, 'cou', [0, 27.2, 0.2], q(0, -2.2, 0.8), 1.9, 1.9, 'v_peau2', rab=0.3)
    m.bone('tete', 'cou', q(0, -2.8, 0.8))
    h = 'tete'
    pave(m, h, q(0, 1.0, 0), [4.8, 4.2, 5.0], 'v_peau')
    pave(m, h, q(0, -1.4, -0.2), [4.2, 1.6, 4.5], 'v_peau')
    pave(m, h, q(0, -2.6, -0.8), [3.0, 1.2, 3.4], 'v_peau')
    pave(m, h, q(0, -3.3, -1.5), [1.6, 0.8, 1.9], 'v_peau')
    barre(m, h, q(0, 1.0, -2.45), q(0, -0.75, -2.95), 0.6, 0.6, 'v_peau')                       # nez fin
    for s in (1, -1):
        pave(m, h, q(s * 1.3, 0.35, -2.46), [1.9, 1.15, 0.3], 'v_noir', (0, 0, s * 11))         # grands yeux en amande
        pave(m, h, q(s * 1.25, 0.32, -2.58), [1.45, 0.8, 0.3], oeil, (0, 0, s * 11))
        pave(m, h, q(s * 1.2, 1.35, -2.55), [2.0, 0.35, 0.4], 'v_peau2', (0, 0, -s * 5))
        feuille(m, h, q(s * 2.3, 0.4, 0.2), [s * 0.8, 0.5, 0.62], [s * 0.3, 0, -1], 5.8, 2.1, oreille, 2, (0, 0.18, 0.1))   # oreille-feuille
        feuille(m, h, q(s * 2.4, 0.1, 0.4), [s * 0.7, 0.25, 0.7], [s * 0.3, 0, -1], 4.0, 1.6, oreille)
    pave(m, h, q(0, -1.75, -2.5), [1.2, 0.3, 0.3], levre)
    if doux:
        pave(m, h, q(0, -1.98, -2.52), [0.8, 0.3, 0.36], levre)
    return c


def meche(m, c, p, d, L, larg, mat, n=3, courbe=(0, -0.35, 0.05), face=None, os_='tete'):
    q = add(c, p)
    feuille(m, os_, q, d, face or [p[0], 0.8, p[2]], L, larg, mat, n, courbe)


def chevelure(m, c, mats, L=9.0, rangs=3, larg=2.6, chute=-0.4):
    """Cheveux de feuilles couchees : du front vers la nuque."""
    for r in range(rangs):
        for k in range(5):
            x = (k - 2) / 2.0
            y = 3.1 - abs(x) * 0.7 - r * 0.25
            z = -2.2 + r * 2.0 + abs(x) * 0.5
            meche(m, c, [x * 2.1, y, z], [x * 0.5, 0.28 - r * 0.1, 1], L - r * 0.8 - abs(x), larg, mats[(r + k) % len(mats)], 3, (0, chute, 0.0), [x * 0.6, 1, -0.2])
    for r in range(3):                                                  # nuque
        for k in range(5):
            x = (k - 2) * 1.15
            feuille(m, 'tete', add(c, [x, 2.6 - r * 1.7, 2.7]), [x * 0.10, -1, 0.42], [x * 0.2, 0.3, 1], L * 0.62, larg, mats[(r + k) % len(mats)], 2, (0, 0, -0.1))
    for s in (1, -1):
        for k in range(3):
            meche(m, c, [s * 2.65, 2.2 - k * 1.2, -0.4 + k * 0.9], [s * 0.25, -0.35, 1], L * 0.8, larg * 0.9, mats[k % len(mats)], 2, (0, chute * 0.8, 0), [s, 0.3, 0])


def ceinture(m, d, mat='v_liane', boucle='v_or'):
    y, z, w, e = d['colonne'][0]
    pave(m, 'bassin', [0, y + 1.0, z], [w + 0.5, 1.0, e + 0.5], mat, (0, 0, 3))
    pave(m, 'bassin', [0, y + 1.3, z], [w + 0.4, 0.8, e + 0.6], mat, (0, 0, -4))
    pave(m, 'bassin', [0, y + 1.1, z - e / 2 - 0.4], [1.3, 1.3, 0.5], boucle, (0, 0, 45))


def cuirasse(m, d, mat, mat2, rangs=4):
    """Ecailles de feuilles qui montent du ventre aux epaules."""
    for r in range(rangs):
        y = 21.6 + r * 2.0
        w = (2.3, 2.6, 3.0, 3.2)[r]
        ronde(m, 'torse', [0, y + 1.0, -0.15], w, (1.9, 2.1, 2.3, 2.1)[r], 8, 3.9, 2.9, mat if r % 2 else mat2, dehors=0.16, dec=0.5 * (r % 2))


def epauliere(m, d, s, mats, L=6.0, larg=3.6, n=3, or_=True):
    k, E = 'bras_' + cote(s), S(s, d['epaule'])
    for i in range(n):
        for j in (-1, 0, 1):
            p = add(E, [s * (-0.8 + i * 0.4), 1.8 - i * 1.0, j * 1.1])
            feuille(m, k, p, [s * 1, 0.35 - i * 0.35, j * 0.55], [-s * 0.2, 1, 0], L - i * 0.6 - abs(j) * 0.8, larg, mats[i % len(mats)], 3, (s * -0.05, -0.38, 0))
    if or_:
        pave(m, k, add(E, [-s * 0.6, 1.7, 0]), [1.5, 0.8, 1.5], 'v_or', (0, 45, 0))


def bracelet(m, d, s, mat='v_f_hetre', n=5):
    C, H = coude(d, s), H_(d, s)
    v = sub(H, C)
    k = 'avbras_' + cote(s)
    for t in (0.42, 0.86):
        barre(m, k, add(C, v, t), add(C, v, t + 0.08), 2.1, 2.1, 'v_or')
    n_ = norme(v)
    for i in range(n):
        a = i * 2 * math.pi / n
        x = norme(croix(n_, [0, 1, 0.1]))
        o = add([x[j] * math.cos(a) for j in range(3)], croix(n_, x), math.sin(a))
        feuille(m, k, add(add(C, v, 0.88), o, 0.95), add([-x_ for x_ in n_], o, 0.22), o, 5.4, 2.0, mat, 2)


def jambiere(m, d, s, mat='v_f_hetre'):
    kn, an = S(s, d['genou']), S(s, d['cheville'])
    if s < 0:
        kn, an = add(kn, [0, 0, 0.8]), add(an, [0, 0, 1.6])
    k = 'tibia_' + cote(s)
    for i, x in enumerate((-0.7, 0.7, 0)):
        feuille(m, k, add(an, [x, 0.6, -1.35 - 0.12 * i]), sub(add(kn, [x * 1.2, 2.0, -0.9]), an), [0, 0, -1], 10.0 - 1.2 * (i < 2), 2.3, mat, 2, (0, 0, -0.06))
    barre(m, k, add(an, [0, 1.2, 0]), add(an, [0, 2.0, 0]), 2.2, 2.2, 'v_or')
    barre(m, k, add(kn, [0, -1.6, 0]), add(kn, [0, -0.9, 0]), 2.7, 2.8, 'v_or')


def jupe(m, d, etages, os_='bassin'):
    """etages : (y, rx, rz, nombre, longueur, largeur, matiere, dehors, morceaux, courbe)"""
    for i, (y, rx, rz, nb, L, larg, mat, dh, n, cb) in enumerate(etages):
        ronde(m, os_, [0, y, 0.3], rx, rz, nb, L, larg, mat, dh, -1.0, n, cb, dec=0.5 * (i % 2), var=0.12)


# ================================================================== castes
def kit_lancier(m, d):
    """Garde-lance : la troupe de la cite.  Cuirasse d'ecailles de hetre, bouclier-lierre, lance a longue feuille."""
    c = tete(m, d)
    q = lambda *a: add(c, a)
    cuirasse(m, d, 'v_f_hetre', 'v_f_sombre')
    ceinture(m, d)
    jupe(m, d, [(18.4, 2.6, 2.0, 9, 7.4, 3.0, 'v_f_sombre', 0.28, 2, 0.10), (18.8, 2.7, 2.1, 8, 4.8, 2.8, 'v_f_lance', 0.42, 2, 0.12)])
    for s in (1, -1):
        epauliere(m, d, s, ('v_f_hetre', 'v_f_sombre', 'v_f_lance'))
        bracelet(m, d, s)
        jambiere(m, d, s)
    # casque : trois grandes feuilles couchees, nasal et bandeau d'or
    h = 'tete'
    pave(m, h, q(0, 2.5, 0.1), [5.5, 1.0, 5.7], 'v_or')
    pave(m, h, q(0, 3.3, 0.3), [4.8, 1.0, 5.0], 'v_tige')
    m.horn(h, q(0, 2.6, -2.9), [0, 1, -0.35], 3.0, 1.2, 'v_or', bend=(0, 0, 0.35), parts=3)
    for x, L, w in ((0, 12.5, 4.6), (1.3, 10.5, 3.4), (-1.3, 10.5, 3.4)):
        feuille(m, h, q(x, 3.4 - abs(x) * 0.2, -2.9), [x * 0.18, 0.9, 0.55], [x * 0.5, 0.6, -1], L, w, 'v_f_hetre' if x == 0 else 'v_f_lance', 4, (0, -0.30, 0.22))
    for s in (1, -1):
        feuille(m, h, q(s * 2.65, 2.4, -1.0), [s * 0.04, -1, -0.18], [s, 0, -0.2], 5.2, 2.6, 'v_f_sombre', 2, (-s * 0.06, 0, 0))
        for k in range(3):
            feuille(m, h, q(s * 2.4, 2.6 - k * 0.4, 1.0 + k * 0.7), [s * 0.35, -0.2 - k * 0.2, 1], [s, 0.4, 0], 6.4 - k, 2.4, 'v_f_sombre', 2, (0, -0.3, 0))
    # lance
    A = Arme(m, 'arme', H_(d, -1), [0.03, 1, -0.05], [1, 0, -0.25])
    A.b(-19.5, 17.0, 0.85, 0.85, 'v_bois')
    for t in (-19.8, -1.8, 1.6, 14.0):
        A.b(t, t + 0.8, 1.25, 1.25, 'v_or')
    A.b(-1.0, 1.6, 1.05, 1.05, 'v_liane')
    A.lame(16.8, 13.0, 5.2, 'v_f_lame', n=1)
    for s in (1, -1):
        feuille(m, 'arme', A.q(16.4), A.v(0.5, s), A.n, 5.0, 2.4, 'v_f_hetre', 3, A.v(-0.5, 0))
        feuille(m, 'arme', A.q(14.6), A.v(-0.6, s * 0.4, 0.4), A.v(0, s, 0.4), 4.2, 1.8, 'v_f_lance', 2, A.v(-0.2, 0))
    poing(m, d, -1, A.d)
    # bouclier : grande feuille de lierre pliee sur sa nervure
    B = Arme(m, 'arme_g', add(H_(d, 1), [0.6, 0, -2.2]), [0.0, -1, -0.06], [1, 0, -0.22])
    for s in (1, -1):
        for e, mat, L, w in ((0.0, 'v_f_lierre', 19.0, 13.0), (0.5, 'v_f_sombre', 16.0, 9.6)):
            nn = B.v(0.0, -s * 0.16, 1)
            nn = nn if nn[2] < 0 else [-x for x in nn]
            feuille(m, 'arme_g', add(B.q(-7.4 + e * 2, s * w / 4 * 0.94), nn, e if mat == 'v_f_lierre' else -0.6), B.d, nn, L, w / 2, mat, 1, (0, 0, 0), (0, 1) if s > 0 else (-1, 0))
    for t0, w in ((-7.8, 1.2), (-2.5, 1.0), (3.0, 0.7)):
        bloc(m, 'arme_g', add(B.q(t0), [0, 0, -1.5]), B.d, [0, 0, -1], 5.6, w, 0.8, 'v_nerf')
    pave(m, 'arme_g', add(B.q(-3.2), [0, 0, -2.0]), [2.6, 2.6, 0.9], 'v_or', (0, 0, 45))
    pave(m, 'arme_g', add(B.q(-3.2), [0, 0, -2.5]), [1.3, 1.3, 0.9], 'v_seve', (0, 0, 45))
    poing(m, d, 1, B.d)


def kit_duelliste(m, d):
    """Duelliste : noble d'automne.  Longue cape de feuilles d'erable, epee en feuille d'iris, main dans le dos."""
    c = tete(m, d, oreille='v_f_or')
    q = lambda *a: add(c, a)
    cuirasse(m, d, 'v_f_brune', 'v_f_automne')
    ceinture(m, d, 'v_bois')
    jupe(m, d, [(18.6, 2.6, 2.0, 7, 9.5, 3.4, 'v_f_brune', 0.20, 2, 0.08), (18.9, 2.7, 2.1, 7, 5.0, 3.0, 'v_f_or', 0.34, 2, 0.10)])
    for s in (1, -1):
        bracelet(m, d, s, 'v_f_automne', 4)
        jambiere(m, d, s, 'v_f_brune')
    epauliere(m, d, -1, ('v_f_or', 'v_f_erable', 'v_f_automne'), 6.6, 4.2)
    chevelure(m, c, ('v_f_erable', 'v_f_automne', 'v_f_or'), 8.5, 3)
    # meche frontale et diademe
    feuille(m, 'tete', q(0.6, 3.2, -2.6), [0.5, 0.5, -0.6], [0, 1, -0.6], 4.6, 2.2, 'v_f_erable', 3, (0.2, -0.55, 0.05))
    pave(m, 'tete', q(0, 2.1, 0), [5.3, 0.6, 5.5], 'v_or')
    for x, L in ((0, 2.6), (1.1, 1.8), (-1.1, 1.8)):
        m.horn('tete', q(x, 2.2, -2.8), [x * 0.15, 1, -0.2], L, 0.6, 'v_or', parts=2)
    # col dresse et cape : rangs d'erable qui se chevauchent
    for k in range(7):
        a = math.radians(60 + k * 40)
        feuille(m, 'torse', [math.sin(a) * 2.4, 27.4, -math.cos(a) * 1.7 + 0.3], [math.sin(a) * 0.75, 1, -math.cos(a) * 0.75], [math.sin(a), -0.5, -math.cos(a)], 4.6, 3.2, 'v_f_automne' if k % 2 else 'v_f_or')
    m.bone('cape', 'torse', [0, 27.4, 2.0])
    mats = ('v_f_erable', 'v_f_automne', 'v_f_erable', 'v_f_or')
    for r in range(6):
        y = 7.4 + r * 3.7
        z = 6.6 - r * 0.85
        nb = 6 if r % 2 else 5
        for k in range(nb):
            x = (k - (nb - 1) / 2) * (3.0 - r * 0.22)
            feuille(m, 'cape', [x, y + 3.6, z - abs(x) * 0.12], [x * 0.03, -1, 0.24], [x * 0.05, 0.1, 1], 7.2, 4.4, mats[(r + k) % 4], 2, (0, 0, 0.05))
    pave(m, 'torse', [3.0, 26.6, -2.2], [1.5, 1.5, 0.6], 'v_or', (0, 0, 45))
    barre(m, 'torse', [3.2, 26.6, -2.2], [-3.4, 27.6, -1.6], 0.5, 0.5, 'v_or', u=(0, 1, 0))
    # epee-iris en garde
    A = Arme(m, 'arme', H_(d, -1), [-0.10, 0.9, -0.46], [-1, -0.1, 0.1])
    A.b(-2.8, 1.6, 0.9, 0.9, 'v_liane')
    m.horn('arme', A.q(-2.6), A.v(-1, 0.1), 1.8, 1.0, 'v_or', bend=A.v(0, 0.4), parts=2)
    for s in (1, -1):
        m.horn('arme', A.q(1.6), A.v(0.25, s), 3.4, 0.9, 'v_or', bend=A.v(s * 0.35 + 0.1, 0), parts=3)
        feuille(m, 'arme', A.q(1.8), A.v(0.7, s * 0.7), A.n, 3.6, 2.0, 'v_f_or', 2, A.v(0.2, 0))
    A.lame(2.0, 19.5, 3.6, 'v_f_iris', 'v_or', 4, (0, 0.035, 0))
    poing(m, d, -1, A.d)
    # main gauche dans le dos, a la maniere des escrimeurs
    paume(m, d, 1, [-0.8, 0.2, 0.3], [0, 0, 1])


def kit_tireur(m, d):
    """Tireur : chasseur cache sous une capuche de fougeres, longue sarbacane de bambou, epines a la ceinture."""
    c = tete(m, d, oreille='v_f_fougere')
    q = lambda *a: add(c, a)
    cuirasse(m, d, 'v_f_chene', 'v_f_sombre', 4)
    ceinture(m, d, 'v_liane', 'v_bois')
    jupe(m, d, [(18.6, 2.6, 2.0, 9, 6.6, 3.0, 'v_f_chene', 0.30, 2, 0.08), (18.9, 2.7, 2.1, 6, 7.4, 2.8, 'v_f_fougere', 0.55, 3, 0.10)])
    for s in (1, -1):
        jambiere(m, d, s, 'v_f_chene')
        bracelet(m, d, s, 'v_f_chene', 4)
        for i in range(3):                                              # fougeres d'epaule
            for j in (-1, 0, 1):
                feuille(m, 'bras_' + cote(s), add(S(s, d['epaule']), [0, 1.5 - i * 0.7, j]), [s, 0.55 - i * 0.4, j * 0.7 + 0.3], [-s * 0.3, 1, 0], 7.6 - i, 3.0, 'v_f_fougere', 4, (0, -0.42, 0))
    # capuche : grandes frondes de l'avant vers l'arriere
    for k in range(7):
        x = (k - 3) / 3.0
        feuille(m, 'tete', q(x * 2.7, 3.3 - x * x * 1.6, -2.4 + abs(x) * 0.4), [x * 0.55, 0.5, -0.5], [x * 0.7, 1, -0.3], 3.4, 2.4, 'v_f_fougere', 2, (0, -0.4, 0))
        feuille(m, 'tete', q(x * 2.6, 3.2 - x * x * 1.5, -2.2), [x * 0.5, 0.35, 1], [x * 0.8, 1, 0], 14.0 - abs(x) * 2, 3.4, 'v_f_fougere' if k % 2 else 'v_f_chene', 5, (0, -0.42, -0.06))
    pave(m, 'tete', q(0, 2.6, 0.5), [5.2, 1.6, 5.0], 'v_liane')
    pave(m, 'tete', q(0, 0.4, 2.6), [5.0, 4.6, 0.8], 'v_liane')
    for s in (1, -1):                                                   # crosses de fougere enroulees, comme des antennes
        p, dv = q(s * 1.5, 3.2, -1.8), [s * 0.45, 1, -0.1]
        for i in range(9):
            L = 1.5 - i * 0.09
            w = 0.85 - i * 0.05
            _, p2 = m.segment('tete', p, dv, L + 0.2, w, w, 'v_tige')
            p = add(p, norme(dv), L)
            a = -0.62 if i > 2 else -0.14
            dv = [dv[0], dv[1] * math.cos(a) - dv[2] * math.sin(a) * -1, dv[2] * math.cos(a) - dv[1] * math.sin(a)]
        pave(m, 'tete', p, [0.8, 0.8, 0.8], 'v_seve')
    # peinture de chasse
    for s in (1, -1):
        for k in range(2):
            pave(m, 'tete', q(s * 1.7, -0.75 - k * 0.7, -2.72), [1.5, 0.35, 0.3], 'v_liane', (0, 0, s * 14))
    # sarbacane : de la bouche vers l'avant
    b = add([0, 30.1, 0.1], sub(q(0, -1.7, -2.9), [0, 30.1, 0.1]), TETE)
    A = Arme(m, 'arme', b, sub(add(H_(d, 1), [-0.9, 0, 0]), b), [0, 1, 0])
    A.b(-0.4, 1.0, 1.5, 1.5, 'v_or')
    t = 0.8
    for L in (5.4, 5.0, 4.6, 4.2, 3.8):
        A.b(t, t + L, 1.15, 1.15, 'v_bambou')
        A.b(t + L - 0.3, t + L + 0.3, 1.45, 1.45, 'v_liane')
        t += L
    A.b(t, t + 1.4, 1.7, 1.7, 'v_or')
    A.b(t + 1.3, t + 1.5, 0.8, 0.8, 'v_noir')
    for k in range(4):
        a = k * math.pi / 2 + 0.6
        o = A.v(0, math.cos(a), math.sin(a))
        feuille(m, 'arme', add(A.q(t - 1.0), o, 0.8), add(A.v(-1), o, 0.55), o, 4.4, 1.6, 'v_f_fougere', 2)
    feuille(m, 'arme', A.q(14.6, -0.6), A.v(0.1, -1, 0.2), A.n, 4.6, 2.0, 'v_f_chene', 2, (0, -0.2, 0.2))
    poing(m, d, 1, A.d)
    poing(m, d, -1, A.d)
    # carquois d'epines venimeuses
    m.bone('carquois', 'bassin', [-3.4, 17.6, 1.4])
    bloc(m, 'carquois', [-3.6, 18.4, 1.0], [-0.24, -1, 0.35], [-1, 0, 0], 6.2, 2.4, 2.4, 'v_bambou')
    for t_ in (0.2, 5.6):
        bloc(m, 'carquois', add([-3.6, 18.4, 1.0], norme([-0.24, -1, 0.35]), t_), [-0.24, -1, 0.35], [-1, 0, 0], 0.7, 2.8, 2.8, 'v_liane')
    for i, (x, z) in enumerate(((-0.6, -0.5), (0.5, -0.4), (0, 0.5), (0.6, 0.6))):
        p = [-3.5 + x, 18.2, 1.0 + z]
        bloc(m, 'carquois', p, [0.2, 1, -0.3], [0, 0, 1], 2.4, 0.35, 0.35, 'v_bois')
        pave(m, 'carquois', add(p, norme([0.2, 1, -0.3]), 2.6), [0.8, 0.8, 0.8], 'v_seve' if i % 2 else 'v_seve')


def spirale(m, os_, A, t0, t1, r0, r1, tours, ep, mat, n=16):
    pts = []
    for i in range(n + 1):
        u = i / n
        a = u * tours * 2 * math.pi
        r = r0 + (r1 - r0) * u
        pts.append(A.q(t0 + (t1 - t0) * u, math.cos(a) * r, math.sin(a) * r))
    for i, (p, q) in enumerate(zip(pts, pts[1:])):
        e = ep * (1 - 0.4 * i / n)
        barre(m, os_, p, q, e, e, mat, rab=0.15)
    return pts[-1]


def kit_mage(m, d):
    """Mage de la vie : ecorce de bouleau, longs cheveux de saule, baton vivant dont le bourgeon garde une lumiere."""
    c = tete(m, d, 'v_oeil_vie', 'v_levre', 'v_f_saule', True)
    q = lambda *a: add(c, a)
    # robe : corolle retournee, trois etages de longues feuilles
    pave(m, 'bassin', [0, 12.5, 0.3], [4.4, 9.0, 3.8], 'v_liane')
    pave(m, 'bassin', [0, 5.0, 0.3], [5.4, 9.0, 4.8], 'v_liane')
    jupe(m, d, [(9.6, 3.2, 2.9, 13, 9.9, 3.8, 'v_f_sombre', 0.20, 2, 0.10), (14.2, 2.9, 2.5, 12, 10.0, 3.6, 'v_f_lance', 0.24, 3, 0.05),
                (18.6, 2.6, 2.1, 10, 8.4, 3.2, 'v_f_saule', 0.28, 3, 0.05)])
    cuirasse(m, d, 'v_f_saule', 'v_f_lance')
    ceinture(m, d, 'v_or', 'v_seve')
    # tablier d'ecorce de bouleau grave de seve
    for i, (y, w) in enumerate(((16.4, 3.0), (12.6, 2.7), (8.8, 2.2))):
        bloc(m, 'bassin', [0, y + 1.6, -2.6 - i * 0.75], [0, -1, -0.20], [0, 0, -1], 4.2, w, 0.6, 'v_bouleau')
        pave(m, 'bassin', [0, y - 0.3, -3.35 - i * 0.75], [0.8, 0.8, 0.4], 'v_seve', (0, 0, 45))
    for s in (1, -1):
        epauliere(m, d, s, ('v_f_saule', 'v_f_lance'), 5.4, 3.0, 2)
        # manches : longues feuilles tombantes
        C, H = coude(d, s), H_(d, s)
        for i in range(4):
            p = add(C, sub(H, C), 0.15 + i * 0.2)
            for j in (-1, 1):
                feuille(m, 'avbras_' + cote(s), add(p, [j * 0.8, 0, 0]), [j * 0.18, -1, 0.35], [j, 0, 0.2], 9.0 - i * 1.4, 2.6, 'v_f_saule' if i % 2 else 'v_f_lance', 3, (0, 0, 0.08))
        bracelet(m, d, s, 'v_f_saule', 0)
    # cheveux de saule jusqu'a la taille
    for r in range(3):
        for k in range(9):
            a = math.radians(-128 + k * 32) + math.pi
            o = [math.sin(a), 0, -math.cos(a)]
            feuille(m, 'tete', q(o[0] * (1.2 + r * 0.6), 3.2 - r * 0.35, 0.2 + o[2] * (1.2 + r * 0.6)), [o[0] * 0.75, 0.35 - r * 0.2, o[2] * 0.75], add(o, [0, 1.4, 0]),
                    19.0 - r * 3.4 - (3 if abs(k - 4) > 3 else 0), 1.9, 'v_f_saule' if (k + r) % 2 else 'v_f_saule2', 6, (o[0] * -0.12, -0.62, o[2] * -0.10))
    pave(m, 'tete', q(0, 2.9, 0.1), [5.2, 1.0, 5.4], 'v_tige')
    for k in range(6):                                                  # nuque
        x = (k - 2.5) * 0.95
        feuille(m, 'tete', q(x, 2.6, 2.75 + 0.1 * (k % 2)), [x * 0.05, -1, 0.10], [x * 0.2, 0, 1], 13.0 - (k % 2), 1.9, 'v_f_saule' if k % 2 else 'v_f_saule2', 3)
    # couronne de rameaux de bouleau, bourgeons
    pave(m, 'tete', q(0, 2.4, 0), [5.5, 0.6, 5.7], 'v_bouleau')
    for s in (1, -1):
        p = m.horn('tete', q(s * 1.8, 2.9, -1.6), [s * 0.5, 1, 0.1], 8.0, 1.1, 'v_bouleau', bend=(s * 0.10, -0.05, 0.12), parts=4)
        pave(m, 'tete', p, [0.9, 1.3, 0.9], 'v_seve', (0, 0, -s * 25))
        for (x, y, z), dv, L in (((2.8, 5.4, -1.4), (1, 0.5, -0.2), 3.6), ((3.4, 7.4, -0.9), (0.1, 1, -0.4), 3.2)):
            e = m.horn('tete', q(s * x, y, z), [s * dv[0], dv[1], dv[2]], L, 0.7, 'v_bouleau', parts=2)
            pave(m, 'tete', e, [0.7, 1.0, 0.7], 'v_seve')
            feuille(m, 'tete', q(s * x, y, z), [s * 0.9, 0.7, 0.6], [0, 1, -0.4], 3.0, 1.5, 'v_f_lance')
    pave(m, 'tete', q(0, 2.5, -2.9), [1.0, 1.4, 0.5], 'v_seve', (0, 0, 45))
    # baton vivant
    A = Arme(m, 'arme', H_(d, -1), [0.02, 1, -0.05], [0, 0, -1])
    A.b(-20.5, -6, 1.3, 1.3, 'v_bouleau')
    A.b(-6.4, 6, 1.15, 1.15, 'v_bouleau', f=0.2)
    A.b(5.6, 13, 1.0, 1.0, 'v_bouleau')
    spirale(m, 'arme', A, -18, 12, 1.0, 0.8, 4, 0.6, 'v_tige', 30)
    for k in range(4):                                                  # quatre branches ferment une cage autour du bourgeon
        a = k * math.pi / 2 + 0.4
        o = A.v(0, math.cos(a), math.sin(a))
        p, dv = A.q(12.4), add(A.d, o, 1.1)
        for i in range(5):
            _, _ = m.segment('arme', p, dv, 2.3, 0.95 - i * 0.13, 0.95 - i * 0.13, 'v_bouleau')
            p = add(p, norme(dv), 2.1)
            dv = add(norme(dv), o, -0.48)
        feuille(m, 'arme', A.q(12.6), add(A.v(0.3), o, 1), add(A.d, o, -0.3), 5.0, 2.6, 'v_f_hetre', 3, A.v(-0.45))
    pave(m, 'arme', A.q(16.6), [2.4, 3.4, 2.4], 'v_seve', (0, 45, 0))
    pave(m, 'arme', A.q(16.6), [1.6, 4.6, 1.6], 'v_seve')
    for k in range(4):
        a = k * math.pi / 2
        o = A.v(0, math.cos(a), math.sin(a))
        feuille(m, 'arme', add(A.q(14.0), o, 0.9), add(A.v(1), o, 0.35), o, 4.4, 2.4, 'v_p_or', 2, add([0, 0, 0], o, -0.35))
    poing(m, d, -1, A.d)
    # main ouverte : une pousse nait dans la paume
    paume(m, d, 1, [0.25, 0.25, -1], [0, -1, -0.2])
    H = add(H_(d, 1), [0.2, 1.2, -1.2])
    m.bone('pousse', 'main_l', H)
    m.horn('pousse', H, [0, 1, 0], 3.6, 0.6, 'v_tige', bend=(0.12, 0, 0), parts=3)
    for s in (1, -1):
        feuille(m, 'pousse', add(H, [0.2, 2.2, 0]), [s, 0.55, -0.1], [-s * 0.3, 1, 0], 3.4, 2.0, 'v_f_lame', 2, (0, -0.25, 0))
    pave(m, 'pousse', add(H, [0.5, 4.4, 0]), [1.4, 1.4, 1.4], 'v_seve', (45, 0, 45))
    for i, (x, y, z) in enumerate(((-2.4, 3.0, -1.0), (2.8, 5.2, 0.8), (-1.2, 6.6, 0.6), (1.6, 7.8, -1.2), (-3.0, 5.4, 1.4))):
        m.bone('graine%d' % (i + 1), 'pousse', add(H, [x, y, z]))
        pave(m, 'graine%d' % (i + 1), add(H, [x, y, z]), [0.55] * 3, 'v_pollen', (45, 0, 45))


def kit_reine(m, d):
    """Reine-Fleur : la femme-fleur.  Grande corolle derriere la tete, robe de petales a traine, sceptre-lys."""
    c = tete(m, d, 'v_oeil_rose', 'v_levre_rose', 'v_f_saule', True)
    q = lambda *a: add(c, a)
    # robe : du magenta au blanc, comme une pivoine retournee
    pave(m, 'bassin', [0, 12.0, 0.3], [4.6, 10.0, 4.0], 'v_liane')
    pave(m, 'bassin', [0, 4.6, 0.3], [7.0, 9.0, 6.4], 'v_liane')
    jupe(m, d, [(8.4, 5.0, 4.6, 14, 9.2, 5.8, 'v_p_magenta', 0.44, 2, 0.16), (11.4, 4.2, 3.8, 13, 9.4, 5.4, 'v_p_rose', 0.50, 3, 0.06),
                (14.8, 3.4, 2.9, 11, 9.2, 5.0, 'v_p_rose', 0.52, 3, 0.03), (18.4, 2.7, 2.2, 9, 8.6, 4.6, 'v_p_blanc', 0.50, 3, 0.03)])
    m.bone('traine', 'bassin', [0, 9, 4])
    for r in range(3):                                                  # traine
        for k in range(5):
            x = (k - 2) * 2.4
            feuille(m, 'traine', [x, 8.0 - r * 2.4, 5.0 + r * 3.0], [x * 0.05, -0.62, 1], [0, 1, 0.5], 9.4 - abs(x) * 0.4, 5.0, ('v_p_blanc', 'v_p_rose', 'v_p_magenta')[r], 3, (0, 0.24, 0.1))
    for k in range(7):                                                  # sepales verts a la taille
        a = math.radians(k * 360 / 7)
        feuille(m, 'bassin', [math.sin(a) * 2.7, 19.0, -math.cos(a) * 2.2 + 0.2], [math.sin(a) * 0.6, -1, -math.cos(a) * 0.6], [math.sin(a), 0.4, -math.cos(a)], 6.0, 2.0, 'v_f_lance', 3, (math.sin(a) * 0.2, 0.1, -math.cos(a) * 0.2))
    ceinture(m, d, 'v_or', 'v_pollen')
    # corsage de petales
    for r in range(4):
        y = 22.4 + r * 1.7
        ronde(m, 'torse', [0, y, -0.15], (2.2, 2.5, 2.85, 3.0)[r], (1.8, 2.0, 2.3, 2.1)[r], 8, 4.0, 3.0, ('v_p_magenta', 'v_p_rose', 'v_p_rose', 'v_p_blanc')[r], dehors=0.14, dec=0.5 * (r % 2))
    pave(m, 'torse', [0, 26.6, -2.35], [1.6, 1.6, 0.6], 'v_or', (0, 0, 45))
    pave(m, 'torse', [0, 26.6, -2.7], [0.9, 0.9, 0.5], 'v_pollen', (0, 0, 45))
    for s in (1, -1):                                                   # epaules : petales retrousses, voiles aux bras
        k = 'bras_' + cote(s)
        for i in range(3):
            for j in (-1, 0, 1):
                feuille(m, k, add(S(s, d['epaule']), [-s * 0.4, 1.3 - i * 0.8, j]), [s, 0.6 - i * 0.45, j * 0.7], [-s * 0.3, 1, 0], 6.4 - i * 0.9, 3.8, ('v_p_blanc', 'v_p_rose', 'v_p_magenta')[i], 3, (0, 0.18 - i * 0.12, 0))
        bracelet(m, d, s, 'v_p_blanc', 0)
        C, H = coude(d, s), H_(d, s)
        for i in range(4):
            p = add(C, sub(H, C), 0.1 + i * 0.22)
            for j in (-1, 1):
                feuille(m, 'avbras_' + cote(s), add(p, [j * 0.7, 0, 0]), [j * 0.25, -1, 0.3], [j, 0, 0.2], 9.5 - i * 1.6, 3.2, 'v_p_blanc' if i % 2 else 'v_p_rose', 3, (0, 0, 0.12))
    # corolle : deux couronnes de petales derriere la tete, etamines lumineuses
    m.bone('corolle', 'tete', q(0, 1.0, 2.2))
    for r, (nb, L, w, mat, z, av) in enumerate(((13, 14.5, 6.2, 'v_p_magenta', 3.2, 0.10), (13, 12.0, 5.4, 'v_p_rose', 2.5, -0.08), (11, 9.0, 4.4, 'v_p_blanc', 1.8, -0.30))):
        for k in range(nb):
            a = math.radians(-150 + 300 * k / (nb - 1))
            o = [math.sin(a), math.cos(a), 0]
            feuille(m, 'corolle', q(o[0] * 1.6, 0.8 + o[1] * 1.6, z + 0.1 * (k % 2)), [o[0], o[1], -av], [o[0] * -av, o[1] * -av, -1], L * (1 - 0.18 * (abs(a) > 1.9)), w, mat, 3, (0, 0, -0.12 - 0.05 * r))
    for k in range(9):
        a = math.radians(-88 + k * 22)
        p = m.horn('corolle', q(math.sin(a) * 2.2, 1.6 + math.cos(a) * 1.8, 0.4), [math.sin(a), math.cos(a), -0.12], 5.6 - 1.0 * (k % 2), 0.45, 'v_nerf', parts=3)
        pave(m, 'corolle', p, [0.95, 0.95, 0.95], 'v_pollen', (45, 0, 45))
    for r, (nb, L, w, mat) in enumerate(((9, 6.6, 3.4, 'v_p_rose'), (8, 5.0, 2.8, 'v_p_magenta'), (7, 5.6, 2.2, 'v_f_lance'))):       # revers de la corolle : coeur et calice
        for k in range(nb):
            a = 2 * math.pi * (k + 0.5 * (r % 2)) / nb
            o = [math.sin(a), math.cos(a), 0]
            feuille(m, 'corolle', q(o[0] * 0.3, 0.8 + o[1] * 0.3, 4.6 + r * 0.35 + 0.05 * (k % 2)), [o[0], o[1], -0.16], [o[0] * 0.16, o[1] * 0.16, 1], L, w, mat, 2, (0, 0, -0.12))
    pave(m, 'corolle', q(0, 0.8, 5.2), [2.0, 2.0, 1.4], 'v_tige', (0, 0, 45))
    # chevelure : longs petales
    for r in range(2):
        for k in range(7):
            x = (k - 3) / 3.0
            feuille(m, 'tete', q(x * 2.4, 3.1 - x * x * 1.0 - r * 0.4, -2.0 + r * 1.4 + abs(x)), [x * 0.7, 0.35, 0.8], [x * 0.8, 1, 0], 9.0 - r, 2.8, 'v_p_rose' if (k + r) % 2 else 'v_p_magenta', 4, (0, -0.55, -0.05))
    for s in (1, -1):                                                   # deux meches devant les epaules
        for k in range(2):
            feuille(m, 'tete', q(s * (2.5 + k * 0.2), 2.2 - k, -1.6 + k * 0.9), [s * 0.35, -1, -0.12], [s, 0, -0.5], 13.0 - k * 2, 2.2, 'v_p_rose' if k else 'v_p_magenta', 5, (s * -0.05, 0, -0.04 + 0.03 * k))
    pave(m, 'tete', q(0, 2.7, 0.2), [5.3, 0.8, 5.2], 'v_or')
    for x, L in ((0, 3.2), (1.0, 2.4), (-1.0, 2.4), (1.9, 1.7), (-1.9, 1.7)):
        m.horn('tete', q(x, 2.8, -2.6), [x * 0.16, 1, -0.3], L, 0.7, 'v_or', parts=2)
    pave(m, 'tete', q(0, 2.7, -2.8), [1.0, 1.0, 0.5], 'v_pollen', (0, 0, 45))
    # sceptre-lys
    A = Arme(m, 'arme', H_(d, -1), [0.03, 1, -0.06], [0, 0, -1])
    A.b(-19.0, 12.0, 0.9, 0.9, 'v_tige')
    for t in (-19.4, -8, -1.7, 1.5, 10.8):
        A.b(t, t + 0.7, 1.35, 1.35, 'v_or')
    spirale(m, 'arme', A, -17, 10, 0.8, 0.7, 3, 0.45, 'v_or', 24)
    for k in range(6):
        a = k * math.pi / 3
        o = A.v(0, math.cos(a), math.sin(a))
        feuille(m, 'arme', add(A.q(11.8 - 0.3 * (k % 2)), o, 0.5), add(A.v(1), o, 0.42), o, 9.0, 3.4, 'v_p_blanc' if k % 2 else 'v_p_rose', 4, [x * 0.24 - y * 0.12 for x, y in zip(o, A.d)])
        p = m.horn('arme', A.q(13.0), add(A.v(1), o, 0.24), 5.6, 0.4, 'v_nerf', parts=2)
        pave(m, 'arme', p, [0.8] * 3, 'v_pollen', (45, 0, 45))
    pave(m, 'arme', A.q(14.6), [1.5, 2.8, 1.5], 'v_pollen', (0, 45, 0))
    for t, s in ((6.0, 1), (3.0, -1), (-5.0, 1)):
        feuille(m, 'arme', A.q(t), A.v(0.6, s * 0.8, 0.3), A.v(1, -s * 0.4), 5.0, 2.0, 'v_f_lance', 3, A.v(-0.35))
    poing(m, d, -1, A.d)
    paume(m, d, 1, [0.55, 0.1, -1], [0, 1, 0.1])


def build(rang):
    d = copy.deepcopy(CORPS)
    d.update(RANGS[rang])
    m = Model('feuille_' + rang)
    corps(m, d)
    globals()['kit_' + rang](m, d)
    p = m.by_name['tete'].pivot
    for b in m.bones:                                                   # reduit la tete (et ce qu'elle porte) autour du cou
        if b.name in ('tete', 'corolle'):
            for c in b.cubes:
                c.origin = [p[i] + (c.origin[i] - p[i]) * TETE for i in range(3)]
                c.size = [x * TETE for x in c.size]
                if c.pivot:
                    c.pivot = [p[i] + (c.pivot[i] - p[i]) * TETE for i in range(3)]
            b.pivot = [p[i] + (b.pivot[i] - p[i]) * TETE for i in range(3)]
    return agrandir(m, d['e'])
