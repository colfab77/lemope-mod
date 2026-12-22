"""Le clan des champignons (la Horde de la Moisissure) : trapus, martiaux et crasseux, rivaux du peuple des feuilles.

build(rang) : trouffion, piquier, grenadier, brute, chamane, chef.  Memes noms d'os que les autres peuples, plus 'chapeau'."""
import copy
import math
import random
import matieres_feuilles  # noqa: F401
from feuillus import spirale
from formes_feuilles import (Model, Arme, S, add, sub, norme, croix, bloc, barre, chaine, pan, pave, cote, feuille, disque, crane, maillons,
                             agrandir)

# tronc : (bas, haut, rayon) ; tete : (bas, haut, rayon) sous le chapeau
CORPS = dict(
    tronc=[(6.4, 9.2, 4.6), (9.0, 12.4, 4.2), (12.2, 15.4, 3.8)], tete=(15.0, 22.6, 3.9), hanche=(2.1, 7.4, 0.2), genou=(3.0, 4.4, -0.9), cheville=(3.0, 1.4, 0.6),
    epaule=(4.2, 14.2, 0.0), main_l=(6.6, 9.0, -5.2), main_r=(7.0, 9.4, -4.2), coude=(2.0, -0.6, 2.2), bras=(2.4, 2.0, 2.4, 1.9), jambe=(3.2, 2.7), poing=2.3, pied=(3.2, 4.2), yeux=1.15)
RANGS = {
    'trouffion': dict(nom='Trouffion amanite', e=1.12, main_l=(6.4, 10.6, -6.0)),
    'piquier': dict(nom='Piquier coprin', e=1.18, tronc=[(8.6, 11.0, 3.8), (10.8, 14.6, 3.3), (14.4, 18.4, 3.1)], tete=(18.0, 25.0, 3.3), hanche=(1.8, 9.4, 0.2), genou=(2.6, 5.4, -0.9),
                    cheville=(2.7, 1.4, 0.6), epaule=(3.7, 17.2, 0), main_l=(4.6, 14.6, -7.0), main_r=(6.0, 9.4, -2.8), coude=(2.4, -0.8, 1.8), bras=(2.0, 1.7, 2.0, 1.6), jambe=(2.6, 2.2), poing=2.0),
    'grenadier': dict(nom='Grenadier vesse-de-loup', e=1.14, tronc=[(6.0, 9.4, 5.6), (9.0, 13.4, 6.2), (13.0, 16.2, 5.0)], tete=(15.6, 22.0, 4.4), hanche=(2.6, 7.0, 0.2), genou=(3.6, 4.2, -0.8),
                      cheville=(3.5, 1.4, 0.6), epaule=(5.6, 14.6, 0), main_l=(7.8, 9.4, -6.0), main_r=(9.4, 19.4, -4.0), coude=(2.6, -2.0, 1.4)),
    'brute': dict(nom='Brute cèpe', e=1.38, tronc=[(8.0, 12.0, 6.8), (11.6, 16.6, 7.0), (16.2, 20.4, 6.0)], tete=(19.8, 28.4, 5.4), hanche=(3.4, 9.0, 0.2), genou=(4.6, 5.2, -1.0), cheville=(4.5, 1.7, 0.8),
                  epaule=(7.0, 18.4, 0), main_l=(6.6, 13.0, -10.0), main_r=(8.8, 9.4, -7.4), coude=(5.2, -0.6, 2.6), bras=(4.2, 3.6, 4.6, 3.6), jambe=(4.8, 4.2), poing=3.8, pied=(4.8, 5.8), yeux=1.55),
    'chamane': dict(nom='Chamane mycène', e=1.20, tronc=[(6.6, 10.0, 4.4), (9.8, 13.6, 3.8), (13.4, 16.8, 3.4)], tete=(16.4, 23.8, 3.7), epaule=(3.9, 15.6, 0), main_l=(8.0, 11.8, -6.2), main_r=(7.4, 11.6, -4.6),
                    coude=(2.4, -1.8, 1.6), bras=(2.1, 1.8, 2.1, 1.7), poing=2.0),
    'chef': dict(nom='Maréchal des Moisissures', e=1.62, tronc=[(9.0, 13.0, 6.0), (12.6, 17.6, 5.8), (17.2, 21.8, 5.6)], tete=(21.2, 30.0, 5.0), hanche=(3.0, 10.0, 0.2), genou=(4.2, 5.8, -1.0),
                 cheville=(4.2, 1.7, 0.8), epaule=(6.4, 19.8, 0), main_l=(9.2, 12.4, -5.0), main_r=(9.6, 14.0, -5.6), coude=(3.2, -0.4, 2.4), bras=(3.6, 3.0, 3.8, 2.9), jambe=(4.2, 3.6), poing=3.2, pied=(4.2, 5.2), yeux=1.5),
}
CLASSES = list(RANGS)


def H_(d, s):
    return S(s, d['main_l' if s > 0 else 'main_r'])


def coude(d, s):
    E, H, o = S(s, d['epaule']), H_(d, s), S(s, d['coude'])
    return [(E[i] + H[i]) / 2 + o[i] for i in range(3)]


def corps(m, d):
    T = d['tronc']
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, T[0][0] + 1, 0])
    m.bone('torse', 'bassin', [0, T[0][1], 0])
    for i, (y0, y1, r) in enumerate(T):
        disque(m, 'bassin' if i == 0 else 'torse', [0, (y0 + y1) / 2, 0], r, y1 - y0 + 0.3, 'v_peau')
    disque(m, 'bassin', [0, T[0][0] - 0.2, 0], T[0][2] * 0.82, 1.2, 'v_peau2')
    for s in (1, -1):
        k = cote(s)
        E, C, H = S(s, d['epaule']), coude(d, s), H_(d, s)
        b0, b1, b2, b3 = d['bras']
        m.bone('bras_' + k, 'torse', E)
        m.bone('avbras_' + k, 'bras_' + k, C)
        m.bone('main_' + k, 'avbras_' + k, H)
        dv, fv = sub(C, E), sub(H, C)
        pave(m, 'bras_' + k, E, [b0 * 1.2] * 3, 'v_peau', (0, 0, s * 20))
        barre(m, 'bras_' + k, E, add(E, dv, 0.6), b0, b0, 'v_peau', rab=0.3)
        barre(m, 'bras_' + k, add(E, dv, 0.5), C, b1, b1, 'v_peau', rab=0.4)
        barre(m, 'avbras_' + k, C, add(C, fv, 0.6), b2, b2, 'v_peau', rab=0.5)
        barre(m, 'avbras_' + k, add(C, fv, 0.5), H, b3, b3, 'v_peau', rab=0.2)
        hx, kn, an = S(s, d['hanche']), S(s, d['genou']), S(s, d['cheville'])
        j0, j1 = d['jambe']
        m.bone('cuisse_' + k, 'bassin', hx)
        m.bone('tibia_' + k, 'cuisse_' + k, kn)
        m.bone('pied_' + k, 'tibia_' + k, an)
        barre(m, 'cuisse_' + k, hx, kn, j0, j0 * 1.1, 'v_peau', rab=0.6)
        barre(m, 'tibia_' + k, kn, an, j1, j1 * 1.1, 'v_peau', rab=0.5)
        w, L = d['pied']
        x, y, z = an
        pave(m, 'pied_' + k, [x, w * 0.3, z - 0.3], [w, w * 0.6, L * 0.85], 'v_peau2')
        for i in (-1, 0, 1):                                            # orteils-racines
            dr = [s * 0.14 + i * 0.42, -0.05, -1]
            m.horn('pied_' + k, [x + i * w * 0.32, w * 0.26, z - L * 0.4], dr, L * 0.75, w * 0.4, 'v_peau', bend=(i * 0.1, 0, 0), parts=3)
        m.horn('pied_' + k, [x, w * 0.24, z + L * 0.2], [s * 0.3, -0.05, 1], L * 0.5, w * 0.36, 'v_peau2', parts=2)
    m.bone('arme', 'main_r', H_(d, -1))
    m.bone('arme_g', 'main_l', H_(d, 1))


def poing(m, d, s, axe):
    k, H, p = 'main_' + cote(s), H_(d, s), d['poing']
    fv = norme(sub(H, coude(d, s)))
    a = norme(axe)
    bloc(m, k, add(add(H, fv, -0.1), a, -p * 0.55), a, fv, p * 1.1, p, p * 0.9, 'v_peau')
    t = norme(croix(a, fv))
    for i in range(3):                                                  # trois gros doigts
        q = add(add(H, a, (i - 1) * p * 0.36), fv, p * 0.46)
        bloc(m, k, add(q, t, -p * 0.6), t, fv, p * 1.2, p * 0.32, p * 0.46, 'v_peau2')


def tete(m, d, oeil='v_oeil_spore', bouche=True, dents=7, sourcil=True, rng=3):
    y0, y1, r = d['tete']
    e = d['yeux']
    m.bone('tete', 'torse', [0, y0 + 0.6, 0])
    h = 'tete'
    disque(m, h, [0, (y0 + y1) / 2, 0], r, y1 - y0 + 0.4, 'v_peau')
    c = [0, y0 + (y1 - y0) * 0.52, -r]
    q = lambda *a: add(c, a)
    R = random.Random(rng)
    pave(m, h, q(0, 0.3 * e, 0.4), [r * 1.35, (y1 - y0) * 0.7, 1.4], 'v_peau')
    for s in (1, -1):
        pave(m, h, q(s * 1.45 * e, 0.8 * e, -0.38), [2.1 * e, 1.5 * e, 0.4], 'v_noir', (0, 0, s * 8))
        t = e * (1.0 if s > 0 else 0.86)
        pave(m, h, q(s * 1.35 * e, 0.7 * e, -0.55), [1.35 * t, 0.85 * t, 0.4], oeil, (0, 0, s * 14))
        if sourcil:
            barre(m, h, q(s * 0.2, 1.25 * e, -0.7), q(s * 2.7 * e, 2.25 * e, -0.3), 1.3 * e, 1.0 * e, 'v_peau2', u=(0, 1, 0))
        barre(m, h, q(s * 0.5, -0.5 * e, -0.4), q(s * 2.3 * e, -0.2 * e, -0.2), 0.8 * e, 0.8 * e, 'v_peau2', u=(0, 1, 0))           # poches sous les yeux
    if bouche:
        w = r * 1.25
        pave(m, h, q(0, -1.7 * e, -0.35), [w, 1.5 * e, 0.5], 'v_gueule', (0, 0, -3))
        for i in range(dents):
            x = (i + 0.5) / dents * w - w / 2
            haut = i % 2 == 0
            m.horn(h, q(x, (-1.05 if haut else -2.4) * e, -0.6), [R.uniform(-0.2, 0.2), -1 if haut else 1, -0.05], R.uniform(0.7, 1.4) * e, 0.62 * e, 'v_dent', parts=2)
        m.bone('machoire', h, q(0, -2.2 * e, 1.0))
        pave(m, 'machoire', q(0, -2.8 * e, -0.45), [w * 1.05, 1.0 * e, 1.5], 'v_peau2', (0, 0, -3))
    return c


def chapeau(m, d, R, H, mat, sous='v_lamelles', bord=1.4, verrues=0, incl=(0, 0, 0), etages=5, mat_v='v_verrue', graine=1, forme=2.0, parent='tete', nom='chapeau', base=None, mou=0.55):
    """Chapeau en dome : tranches octogonales, bord qui retombe, dessous a lamelles, verrues en relief."""
    y = d['tete'][1]
    b = base or [0, y - 0.4, 0]
    m.bone(nom, parent, b, incl)
    disque(m, nom, add(b, [0, 0.3, 0]), R * 0.90, 0.9, sous)
    for i in range(etages):
        u = i / float(etages)
        r = R * (1 - u ** forme) ** (1.0 / forme)
        disque(m, nom, add(b, [0, 0.9 + H * (u + 0.5 / etages), 0]), r, H / etages + 0.25, mat)
    if bord:
        for k in range(8):
            a = math.radians(k * 45)
            o = [math.sin(a), 0, -math.cos(a)]
            av = 0.55 if k in (0, 1, 7) else 1.0                        # le bord se releve devant le visage
            bloc(m, nom, [b[0] + o[0] * R * 0.90, b[1] + 1.7, b[2] + o[2] * R * 0.90], [o[0] * mou / av, -1, o[2] * mou / av], o, (bord + 1.3) * av, R * 0.80, 1.0, mat)
    rg = random.Random(graine)
    fait = []
    for _ in range(verrues * 8):
        if len(fait) >= verrues:
            break
        a, u = rg.uniform(0, 2 * math.pi), rg.uniform(0.08, 0.97)
        r = R * (1 - u ** forme) ** (1.0 / forme)
        p = [b[0] + math.sin(a) * r * 0.97, b[1] + 0.9 + H * u, b[2] - math.cos(a) * r * 0.97]
        if any(sum((p[i] - f[i]) ** 2 for i in range(3)) < (R * 0.36) ** 2 for f in fait):
            continue
        fait.append(p)
        t = R * rg.uniform(0.12, 0.23)
        pave(m, nom, p, [t, t * 0.8, t], mat_v, (rg.uniform(-30, 30), math.degrees(-a), rg.uniform(-30, 30)))
    return b


def console(m, os_, p, d, u, L, larg, ep=1.1):
    """Polypore : demi-disque qui pousse vers d ; deux etages."""
    n = norme(croix(u, d))
    for x, l, w in ((0, L, 0.52), (0.36, L * 0.84, 0.34), (-0.36, L * 0.84, 0.34)):
        bloc(m, os_, add(p, n, x * larg), d, u, l, larg * w, ep, 'v_console')
    bloc(m, os_, add(p, norme(u), ep * 0.7), d, u, L * 0.62, larg * 0.62, ep * 0.8, 'v_console')


def ceinture(m, d, mat='v_cuir', boucle='v_fer'):
    y0, y1, r = d['tronc'][0]
    disque(m, 'bassin', [0, y1 - 0.4, 0], r * 1.06, 1.5, mat)
    pave(m, 'bassin', [0, y1 - 0.4, -r * 1.06 - 0.2], [2.2, 2.2, 0.7], boucle)


def pagne(m, d, L, mat='v_haillon', n=7):
    y0, y1, r = d['tronc'][0]
    for k in range(n):
        a = math.radians(k * 360 / n)
        o = [math.sin(a), 0, -math.cos(a)]
        pan(m, 'bassin', [o[0] * r * 1.08, y1 - 0.8, o[2] * r * 1.08], [o[0] * 0.22, -1, o[2] * 0.22], o, L * (1 - 0.12 * (k % 3)), r * 0.95, mat)


def trophee(m, os_, c, n=3, L=5.0, mats=('v_f_brune', 'v_f_automne', 'v_f_chene')):
    """Feuilles arrachees a l'ennemi, liees par une corde."""
    pave(m, os_, c, [1.2, 0.9, 0.9], 'v_corde')
    for i in range(n):
        x = (i - (n - 1) / 2.0) * 0.5
        feuille(m, os_, c, [x, -1, -0.1], [0.1, 0, -1], L - (i % 2) * 0.8, 2.6, mats[i % len(mats)], 2, (0, 0, 0.1))


def petits(m, os_, p, mat, tailles=(1.0, 0.7, 0.6), dirs=((0, 1, 0), (0.7, 0.8, 0.2), (-0.6, 0.9, -0.2)), pied='v_peau'):
    """Bouquet de petits champignons."""
    for t, dv in zip(tailles, dirs):
        dv = norme(dv)
        u = croix(dv, [0.3, 0.1, 1])
        bloc(m, os_, p, dv, u, 2.4 * t, 0.9 * t, 0.9 * t, pied)
        q = add(p, dv, 2.2 * t)
        bloc(m, os_, q, dv, u, 0.9 * t, 2.9 * t, 2.9 * t, mat)
        bloc(m, os_, add(q, dv, 0.8 * t), dv, u, 0.8 * t, 1.9 * t, 1.9 * t, mat)


# ================================================================== castes
def kit_trouffion(m, d):
    """Trouffion : la pietaille.  Amanite tue-mouches cabossee, bouclier-polypore, gourdin cloute."""
    tete(m, d)
    b = chapeau(m, d, 8.6, 6.0, 'v_cap_rouge', bord=1.6, verrues=15, incl=(11, 0, 6), graine=4)
    bloc(m, 'chapeau', add(b, [3.4, 5.8, -3.0]), [-0.5, 1, 0.3], [0, 0, -1], 6.0, 0.6, 0.6, 'v_bois')         # flechette plantee dans le chapeau
    feuille(m, 'chapeau', add(b, [1.4, 9.6, -1.9]), [-0.5, 1, 0.3], [0, 0, -1], 3.4, 1.8, 'v_f_fougere')
    pave(m, 'chapeau', add(b, [-4.6, 4.6, -4.6]), [3.6, 2.6, 0.6], 'v_fer2', (-28, 40, 0))                   # rustine de fer
    for k in range(10):                                                 # anneau dechire autour du cou
        a = math.radians(k * 36)
        o = [math.sin(a), 0, -math.cos(a)]
        pan(m, 'torse', [o[0] * 3.7, 15.2, o[2] * 3.7], [o[0] * 0.55, -1, o[2] * 0.55], o, 3.6, 2.9, 'v_jupon')
    ceinture(m, d, 'v_corde', 'v_souche2')
    pagne(m, d, 5.0)
    trophee(m, 'bassin', [-2.4, 8.2, -5.0], 3, 4.4)
    barre(m, 'torse', [3.6, 14.8, -3.0], [-4.2, 9.2, -4.0], 1.3, 0.6, 'v_cuir')
    barre(m, 'torse', [3.6, 14.8, 3.0], [-4.2, 9.2, 4.0], 1.3, 0.6, 'v_cuir')
    for s in (1, -1):
        C, H = coude(d, s), H_(d, s)
        for t in (0.35, 0.55, 0.75):
            p = add(C, sub(H, C), t)
            bloc(m, 'avbras_' + cote(s), p, add(norme(sub(H, C)), [0.1, 0.12, 0]), [0, 0, -1], 0.8, 2.7, 2.7, 'v_bande')
    # gourdin : branche, champignons parasites, clous
    A = Arme(m, 'arme', H_(d, -1), [-0.10, 1, -0.42], [1, 0, -0.3])
    A.b(-3.2, 4.0, 1.4, 1.4, 'v_souche')
    A.b(3.6, 8.6, 2.6, 2.6, 'v_souche')
    A.b(8.0, 13.0, 3.8, 3.8, 'v_souche')
    A.b(12.6, 13.6, 2.8, 2.8, 'v_souche2')
    A.b(8.4, 9.4, 4.3, 4.3, 'v_fer2')
    for t, f, n in ((10.4, 1, 0), (12.0, 1, 0.3), (11.2, -1, 0.2), (10.2, 0.2, 1), (12.0, 0, -1), (6.0, -1, 0)):
        A.pic(t, f * 1.4, n * 1.4, (0.15, f, n), 3.0, 0.9, 'v_lame', parts=2)
    poing(m, d, -1, A.d)
    # bouclier : grand polypore
    H = add(H_(d, 1), [0.4, 0, -1.4])
    nrm = norme([0.28, 0.05, -1])
    for i, (r, e) in enumerate(((6.4, 1.1), (5.0, 1.0), (3.2, 1.0))):
        disque(m, 'arme_g', add(add(H, nrm, i * 0.8), [0, 0.6 - i * 0.8, 0]), r, e, 'v_polypore', nrm)
    q = add(H, nrm, 2.4)
    for k in range(5):
        a = math.radians(-60 + 72 * k)
        m.horn('arme_g', add(q, [math.sin(a) * 3.8, math.cos(a) * 3.8, -0.6 + math.sin(a)]), add(nrm, [math.sin(a) * 0.3, math.cos(a) * 0.3, 0]), 2.2, 1.1, 'v_lame', parts=2)
    pave(m, 'arme_g', add(q, [0, -1.0, 0]), [2.4, 2.4, 1.2], 'v_fer', (0, 16, 45))
    poing(m, d, 1, [0, 1, 0])


def kit_piquier(m, d):
    """Piquier : coprin noir d'encre, haut et maigre ; son chapeau-cloche fond en gouttes.  Longue pique a trophees."""
    tete(m, d, 'v_oeil_rouge', dents=6, sourcil=False)
    b = [0, d['tete'][1] - 1.0, 0]
    m.bone('chapeau', 'tete', b, (8, 0, -4))
    for i, (r, h) in enumerate(((5.0, 2.8), (4.9, 3.0), (4.6, 3.0), (4.0, 2.8), (3.1, 2.4), (1.9, 1.6))):       # cloche haute
        y = b[1] + 0.6 + sum(((2.8, 3.0, 3.0, 2.8, 2.4, 1.6)[:i])) + h / 2
        disque(m, 'chapeau', [0, y, 0], r, h + 0.2, 'v_cap_encre')
    disque(m, 'chapeau', [0, b[1] + 0.3, 0], 4.5, 0.8, 'v_lamelles_sombre')
    for r in range(4):                                                  # meches retroussees du coprin chevelu
        n = 10 - r
        for k in range(n):
            a = math.radians((k + 0.5 * (r % 2)) * 360.0 / n)
            o = [math.sin(a), 0, -math.cos(a)]
            R = (5.0, 4.9, 4.5, 3.6)[r]
            pan(m, 'chapeau', [o[0] * R, b[1] + 4.6 + r * 3.0, o[2] * R], [o[0] * 0.42, -1, o[2] * 0.42], add(o, [0, 0.3, 0]), 3.6, 2.8, 'v_jupon')
    for k in range(12):                                                 # l'encre coule du bord
        a = math.radians(k * 30)
        o = [math.sin(a), 0, -math.cos(a)]
        pan(m, 'chapeau', [o[0] * 5.1, b[1] + 1.8, o[2] * 5.1], [o[0] * 0.06, -1, o[2] * 0.06], o, (3.4 if k in (0, 1, 2, 10, 11) else 8.4) - (k % 3), 2.8, 'v_encre')
    ceinture(m, d, 'v_cuir', 'v_fer2')
    pagne(m, d, 7.4, 'v_haillon3')
    # plastron de ferraille et col
    for i in range(3):
        disque(m, 'torse', [0, 12.4 + i * 2.0, 0], 3.75 - i * 0.08, 1.7, 'v_fer2' if i % 2 else 'v_fer')
    for s in (1, -1):
        E = S(s, d['epaule'])
        for i in range(3):
            bloc(m, 'bras_' + cote(s), add(E, [s * (-0.8 + i * 0.7), 1.6 - i * 0.9, 0]), [s, -0.35 - i * 0.2, 0], [0, 1, 0], 2.8, 4.0 - i * 0.4, 0.8, 'v_fer' if i % 2 else 'v_fer2')
        m.horn('bras_' + cote(s), add(E, [s * 0.6, 1.6, 0]), [s * 0.7, 1, 0.2], 3.4, 1.1, 'v_lame', parts=2)
    # longue pique tenue a deux mains
    H1, H2 = H_(d, 1), H_(d, -1)
    A = Arme(m, 'arme', H2, sub(H1, H2), [0, 1, 0])
    A.b(-15, 24, 0.95, 0.95, 'v_souche')
    for t in (-15.4, -4, 14, 22.4):
        A.b(t, t + 1.4, 1.5, 1.5, 'v_fer2')
    A.b(23.6, 29, 2.4, 0.7, 'v_lame')
    A.b(28.8, 32.4, 1.5, 0.6, 'v_lame')
    A.b(32.2, 34.6, 0.7, 0.5, 'v_lame')
    for f in (1, -1):
        A.pic(24.0, f * 0.8, 0, (-0.1, f, 0), 3.6, 1.2, 'v_lame', parts=3, courbe=(0.3, 0, 0))
    for i, mat in enumerate(('v_f_automne', 'v_f_hetre', 'v_f_erable')):                                # feuilles embrochees
        p = A.q(26.6 - i * 1.8)
        feuille(m, 'arme', add(p, [0, 1.6, 0]), [0.25 * (i - 1), -1, 0.1], A.d, 6.4, 4.2, mat, 2, (0, 0, 0.12))
    p = A.q(19.5)
    pan(m, 'arme', add(p, [0, -0.5, 0]), [0, -1, 0.05], croix(A.d, [0, 1, 0]), 8.0, 5.0, 'v_haillon2')
    crane(m, 'arme', add(A.q(15.6), [0, -1.8, 0]), 0.95, (0.3, 0, -1))
    poing(m, d, -1, A.d)
    poing(m, d, 1, A.d)


def vesse(m, os_, c, r, mat='v_vesse', trou=True, haut=(0, 1, 0)):
    """Vesse-de-loup : boule poudreuse percee d'un trou qui fume."""
    h = norme(haut)
    for t, k, e in ((0, 1.0, 1.0), (0.55, 0.78, 0.6), (-0.55, 0.78, 0.6)):
        disque(m, os_, add(c, h, t * r), r * k, r * e, mat, h)
    if trou:
        u = [0, 0, 1] if abs(h[2]) < 0.8 else [0, 1, 0]
        bloc(m, os_, add(c, h, r * 0.8), h, u, r * 0.28, r * 0.8, r * 0.8, 'v_noir')
        bloc(m, os_, add(c, h, r * 0.9), h, u, r * 0.26, r * 0.44, r * 0.44, 'v_spore')


def kit_grenadier(m, d):
    """Grenadier : ventru, masque de cuir a groins, hotte de vesses-de-loup ; il en lance une, meche allumee."""
    c = tete(m, d, bouche=False)
    q = lambda *a: add(c, a)
    # masque a spores
    h = 'tete'
    pave(m, h, q(0, -1.3, -0.5), [5.2, 2.8, 1.8], 'v_cuir')
    for s in (1, -1):
        for i, (r, l) in enumerate(((1.5, 1.6), (1.8, 1.2))):
            disque(m, h, q(s * (1.9 + i * 0.6), -1.9 - i * 0.4, -1.8 - i * 1.1), r * 0.75, l, 'v_fer' if i else 'v_fer2', (s * 0.5, -0.35, -1))
        pave(m, h, q(s * 2.7, -2.4, -3.6), [1.1, 1.1, 0.4], 'v_spore', (0, -s * 26, 0))
        barre(m, h, q(s * 2.4, -0.8, 0), q(s * 3.6, 0.4, 4.4), 1.0, 0.5, 'v_cuir', u=(1, 0, 0.1))
    b = chapeau(m, d, 7.2, 4.6, 'v_cap_gren', bord=1.3, verrues=22, incl=(12, 0, -7), graine=8, etages=4)
    ceinture(m, d)
    pagne(m, d, 5.0, 'v_haillon')
    # ventre rapiece et bandouliere de petites vesses
    pts = [[5.0, 16.0, -3.2], [2.2, 13.6, -6.2], [-1.6, 11.2, -6.8], [-5.4, 9.0, -4.6]]
    chaine(m, 'torse', pts, [(1.4, 0.7)] * 3, 'v_cuir')
    for i in range(4):
        t = (i + 0.3) / 4 * 3
        k = min(2, int(t))
        p = add(pts[k], sub(pts[k + 1], pts[k]), t - k)
        vesse(m, 'torse', add(p, [0, -0.6, -1.4]), 1.35, haut=(0.1, 0.5, -1))
    chaine(m, 'torse', [[5.0, 16.0, 3.0], [0, 13.0, 6.4], [-5.4, 9.0, 4.6]], [(1.4, 0.7)] * 2, 'v_cuir')
    # hotte
    m.bone('hotte', 'torse', [0, 13, 5.4])
    g = 'hotte'
    for y in (9.4, 12.6, 15.8):
        disque(m, g, [0, y, 9.0], 5.0 + (y - 9.4) * 0.12, 1.0, 'v_souche2')
    for k in range(8):
        a = math.radians(k * 45 + 22)
        barre(m, g, [math.sin(a) * 4.6, 8.4, 9.0 + math.cos(a) * 4.6], [math.sin(a) * 5.7, 17.2, 9.0 + math.cos(a) * 5.7], 1.1, 0.8, 'v_souche', u=(math.sin(a), 0, math.cos(a)))
    disque(m, g, [0, 12.4, 9.0], 4.3, 8.6, 'v_souche')
    for (x, y, z, r, u) in ((-2.4, 18.0, 7.4, 2.7, (-0.4, 1, -0.3)), (2.6, 18.2, 8.0, 2.4, (0.5, 1, -0.2)), (0.2, 18.6, 11.4, 2.9, (0, 1, 0.4)), (0.4, 21.4, 8.8, 2.2, (0.2, 1, 0))):
        vesse(m, g, [x, y, z], r, haut=u)
    # grenade brandie
    H = H_(d, -1)
    fv = norme(sub(H, coude(d, -1)))
    P = add(H, [0, 3.4, -0.6])
    vesse(m, 'arme', P, 3.6, haut=(-0.25, 1, -0.45))
    for k in range(4):
        a = math.radians(k * 90 + 30)
        barre(m, 'arme', add(P, [math.sin(a) * 3.3, -1.8, -math.cos(a) * 3.3]), add(P, [math.sin(a) * 3.5, 1.6, -math.cos(a) * 3.5]), 0.7, 0.5, 'v_corde', u=(math.sin(a), 0, -math.cos(a)))
    poing(m, d, -1, [1, 0, -0.2])
    for i, (x, y, z, t) in enumerate(((-0.8, 5.0, -2.4, 1.1), (0.9, 6.6, -3.0, 0.9), (-1.6, 8.0, -2.2, 0.8), (0.4, 9.4, -3.6, 0.6), (-0.4, 11.0, -2.6, 0.5))):
        m.bone('spore%d' % (i + 1), 'arme', add(P, [x, y, z]))
        pave(m, 'spore%d' % (i + 1), add(P, [x, y, z]), [t] * 3, 'v_spore', (45, 20 * i, 45))
    # couperet dans l'autre main
    A = Arme(m, 'arme_g', H_(d, 1), [0.12, 0.5, -1], [0, -1, -0.5])
    A.b(-2.4, 2.4, 1.2, 1.2, 'v_souche')
    A.b(2.2, 9.6, 3.6, 0.6, 'v_lame', f=0.7)
    A.b(9.2, 11.0, 2.2, 0.6, 'v_lame', f=0.1)
    poing(m, d, 1, A.d)


def kit_brute(m, d):
    """Brute : un cepe enorme.  Epaules couvertes de polypores, mousse, souche cloutee a deux mains."""
    tete(m, d, dents=8, rng=9)
    b = chapeau(m, d, 12.0, 8.0, 'v_cap_brun', 'v_eponge', bord=2.0, incl=(9, 0, 3), etages=6, forme=2.3, mou=0.35)
    disque(m, 'chapeau', add(b, [0, -0.7, 0]), 9.4, 1.6, 'v_eponge')
    for (x, y, z, w, l) in ((-4.0, 8.3, -3.0, 5.0, 4.4), (4.4, 7.4, 3.6, 5.4, 5.0), (7.6, 5.4, -4.0, 4.0, 4.0)):       # mousse
        pave(m, 'chapeau', add(b, [x, y, z]), [w, 1.0, l], 'v_mousse', (0, 30, -x * 2.4))
    petits(m, 'chapeau', add(b, [-4.6, 8.4, -2.6]), 'v_cap_rouge', (1.1, 0.8, 0.7))
    petits(m, 'chapeau', add(b, [5.0, 7.6, 3.0]), 'v_cap_poudre', (1.2, 0.8, 0.9))
    E_ = Arme(m, 'chapeau', add(b, [-6.0, 6.0, -5.0]), [-0.5, 1, -0.3], [1, 0.5, 0])        # epee fichee dans le chapeau
    E_.b(0, 7, 2.0, 0.6, 'v_lame')
    E_.b(6.8, 7.8, 4.6, 1.0, 'v_fer2')
    E_.b(7.6, 10.6, 0.9, 0.9, 'v_cuir')
    ceinture(m, d, 'v_cuir', 'v_fer')
    pagne(m, d, 6.6, 'v_haillon', 9)
    crane(m, 'bassin', [0, 10.8, -8.0], 1.35)
    trophee(m, 'bassin', [4.6, 11.0, -6.4], 3, 5.6)
    trophee(m, 'bassin', [-4.6, 11.0, -6.4], 3, 5.0, ('v_f_hetre', 'v_f_brune', 'v_f_or'))
    # chaines croisees sur le ventre
    maillons(m, 'torse', [5.6, 19.6, -4.6], [-6.4, 12.6, -5.6], 9, 1.5, 'v_fer2')
    for (y, z, w) in ((16.8, -7.2, 5.4), (14.2, -7.3, 4.6)):
        pave(m, 'torse', [0, y, z], [w, 0.8, 0.8], 'v_peau2')                                             # plis du ventre
    for s in (1, -1):
        k = 'bras_' + cote(s)
        E = S(s, d['epaule'])
        for i, (L, w, dy) in enumerate(((8.4, 9.0, 2.6), (7.2, 8.0, 0.4), (5.6, 6.4, -1.8))):              # epauliere de polypores
            console(m, k, add(E, [-s * 1.6, dy, 0]), [s, 0.12 - i * 0.1, -0.1], [-s * 0.1, 1, 0], L, w, 1.4)
        for z in (-1.6, 1.4):
            m.horn(k, add(E, [s * 2.0, 3.4, z]), [s * 0.4, 1, z * 0.12], 4.2, 1.5, 'v_lame', parts=2)
        C, H = coude(d, s), H_(d, s)
        v = sub(H, C)
        for t in (0.30, 0.62):
            barre(m, 'avbras_' + cote(s), add(C, v, t), add(C, v, t + 0.16), 5.2, 5.2, 'v_fer2')
        kn = S(s, d['genou'])
        pave(m, 'tibia_' + cote(s), add(kn, [0, 0, -2.4]), [4.0, 4.0, 1.4], 'v_fer', (0, 0, 45))
    # souche arrachee
    H1, H2 = H_(d, -1), H_(d, 1)
    A = Arme(m, 'arme', H1, sub(H2, H1), [0, 1, 0])
    A.b(-4.6, 17, 2.4, 2.4, 'v_souche')
    A.b(-5.0, -3.6, 3.0, 3.0, 'v_fer2')
    L0 = math.sqrt(sum(x * x for x in sub(H2, H1)))
    for t, r, h, mat in ((L0 + 5.6, 3.2, 3.6, 'v_souche'), (L0 + 10.4, 5.0, 6.8, 'v_souche'), (L0 + 14.2, 4.6, 1.2, 'v_souche2')):
        disque(m, 'arme', A.q(t), r, h, mat, A.d)
    for t in (L0 + 8.0, L0 + 12.4):
        disque(m, 'arme', A.q(t), 5.3, 1.3, 'v_fer2', A.d)
    for t in (L0 + 9.2, L0 + 11.4):
        for k in range(6):
            a = math.radians(k * 60 + (30 if t > L0 + 10 else 0))
            A.pic(t, math.cos(a) * 4.6, math.sin(a) * 4.6, (0, math.cos(a), math.sin(a)), 3.8, 1.4, 'v_lame', parts=2)
    for k in range(5):                                                  # racines arrachees
        a = math.radians(k * 72)
        A.pic(L0 + 14.4, math.cos(a) * 2.8, math.sin(a) * 2.8, (1, math.cos(a) * 0.7, math.sin(a) * 0.7), 5.4, 1.5, 'v_souche', parts=3, courbe=(-0.1, math.cos(a) * 0.2, math.sin(a) * 0.3))
    petits(m, 'arme', A.q(L0 + 7.0, 3.0), 'v_cap_rouge', (1.0, 0.8, 0.6))
    poing(m, d, -1, A.d)
    poing(m, d, 1, A.d)


def cloche(m, os_, b, R, H, dv=(0, 1, 0), tige=0.0, mat='v_cap_bleu'):
    """Mycene : petite cloche lumineuse sur sa tige."""
    dv = norme(dv)
    u = [0, 0, 1]
    if tige:
        bloc(m, os_, b, dv, u, tige, R * 0.32, R * 0.32, 'v_peau')
        b = add(b, dv, tige)
    disque(m, os_, add(b, dv, -H * 0.42), R * 0.9, 0.7, 'v_lamelles_bleu', dv)
    for r, h0, h1 in ((1.0, -0.40, -0.05), (0.86, -0.10, 0.26), (0.62, 0.20, 0.50), (0.32, 0.46, 0.66)):
        disque(m, os_, add(b, dv, H * (h0 + h1) / 2), R * r, H * (h1 - h0) + 0.2, mat, dv)
    return b


def kit_chamane(m, d):
    """Chamane : mycene lumineuse, barbe de mycelium, haillons bleus, baton-racine ou pousse une colonie."""
    c = tete(m, d, 'v_oeil_bleu', dents=5)
    q = lambda *a: add(c, a)
    b = chapeau(m, d, 7.2, 8.4, 'v_cap_bleu', 'v_lamelles_bleu', bord=1.8, incl=(12, 0, -5), etages=6, forme=1.35, mou=0.35, verrues=9, mat_v='v_spore_bleu', graine=5)
    for (x, y, z, R, H, dv, t) in ((5.6, 3.6, -1.6, 2.6, 4.4, (0.8, 0.8, -0.3), 4.0), (-5.0, 4.4, -0.6, 2.2, 3.8, (-0.9, 0.7, -0.2), 4.4), (-3.6, 5.6, 3.6, 2.6, 4.2, (-0.5, 1, 0.6), 4.6),
                                   (3.8, 6.0, 3.0, 1.9, 3.4, (0.5, 1, 0.5), 3.8), (-2.6, 6.8, -3.4, 1.4, 2.6, (-0.3, 1, -0.5), 3.0)):
        cloche(m, 'chapeau', add(b, [x, y, z]), R, H, dv, t)
    for k in range(5):                                                  # barbe de filaments
        x = (k - 2) * 1.1
        pan(m, 'tete', q(x, -3.0, -0.8 + abs(x) * 0.2), [x * 0.08, -1, -0.08], [x * 0.1, 0, -1], 7.6 - abs(x) * 1.2, 1.9, 'v_jupon')
    ceinture(m, d, 'v_corde', 'v_spore_bleu')
    pagne(m, d, 7.6, 'v_haillon3', 9)
    for k in range(9):
        a = math.radians(k * 40 + 20)
        o = [math.sin(a), 0, -math.cos(a)]
        pan(m, 'torse', [o[0] * 3.7, 16.4, o[2] * 3.7], [o[0] * 0.55, -1, o[2] * 0.55], o, 7.0, 3.6, 'v_haillon3')
    for i in range(5):                                                  # collier de petits cranes et de dents
        x = (i - 2) * 1.9
        p = [x, 13.6 + abs(x) * 0.42, -5.2 + abs(x) * 0.36]
        crane(m, 'torse', p, 0.62, (x * 0.12, 0, -1)) if i % 2 == 0 else m.horn('torse', p, [0, -1, -0.1], 2.2, 0.8, 'v_dent', parts=2)
    for s in (1, -1):
        petits(m, 'bras_' + cote(s), add(S(s, d['epaule']), [0, 1.2, 0]), 'v_cap_bleu', (1.1, 0.8, 0.7), ((s * 0.5, 1, 0), (s, 0.6, 0.4), (s * 0.7, 0.8, -0.6)))
        C, H = coude(d, s), H_(d, s)
        for i in range(3):
            p = add(C, sub(H, C), 0.2 + i * 0.25)
            pan(m, 'avbras_' + cote(s), p, [s * 0.1, -1, 0.2], [s, 0, 0.1], 5.4 - i, 3.0, 'v_haillon3')
    # baton
    A = Arme(m, 'arme', H_(d, -1), [-0.04, 1, -0.08], [1, 0, 0])
    A.b(-11.4, 3, 1.4, 1.4, 'v_souche')
    A.b(2.6, 12, 1.2, 1.2, 'v_souche', f=0.2)
    spirale(m, 'arme', A, -10, 13, 1.1, 1.0, 3.5, 0.8, 'v_souche', 26)
    for k in range(4):
        a = math.radians(k * 90 + 20)
        A.pic(11.6, 0, 0, (1, math.cos(a) * 0.9, math.sin(a) * 0.9), 6.4, 1.2, 'v_souche', parts=4, courbe=(0.12, -math.cos(a) * 0.36, -math.sin(a) * 0.36))
    cloche(m, 'arme', A.q(12), 3.8, 6.0, A.d, 5.6)
    cloche(m, 'arme', A.q(9.4), 2.0, 3.4, A.v(0.8, -1, -0.3), 4.0)
    cloche(m, 'arme', A.q(7.4), 1.6, 2.8, A.v(0.6, 1, -0.5), 3.6)
    crane(m, 'arme', add(A.q(8.0), [0, 0, -1.8]), 0.9)
    poing(m, d, -1, A.d)
    # sort : spores qui tournent au-dessus de la main
    H = H_(d, 1)
    poing(m, d, 1, [1, 0, 0.2])
    P = add(H, [0.4, 4.2, -1.0])
    m.bone('sort', 'main_l', P)
    pave(m, 'sort', P, [2.2, 2.2, 2.2], 'v_spore_bleu', (45, 0, 45))
    for k in range(6):
        a = math.radians(k * 60)
        pave(m, 'sort', add(P, [math.sin(a) * 3.4, math.sin(a * 2) * 1.0, math.cos(a) * 3.4]), [0.8] * 3, 'v_spore_bleu', (45, k * 20, 45))


def kit_chef(m, d):
    """Marechal : amanite pourpre couronnee de lames brisees, armure de ferraille, cape de feuilles volees, hache geante."""
    tete(m, d, 'v_oeil_rouge', dents=9, rng=5)
    b = chapeau(m, d, 12.4, 7.6, 'v_cap_roi', 'v_lamelles_sombre', bord=2.6, verrues=20, incl=(9, 0, 0), etages=6, graine=11, mou=0.6)
    # couronne de fer plantee dans la chair du chapeau
    for k in range(12):
        a = math.radians(k * 30 + 15)
        o = [math.sin(a), 0, -math.cos(a)]
        bloc(m, 'chapeau', add(add(add(b, o, 9.2), [0, 6.2, 0]), [-o[2] * 2.5, 0, o[0] * 2.5], -1), [o[2] * -1, 0, o[0]], [0, 1, 0], 5.0, 1.0, 2.0, 'v_fer2')
        L = (9.5, 5.0, 7.0)[k % 3] * (1.15 if k in (0, 11) else 1)
        bloc(m, 'chapeau', add(add(b, o, 9.2), [0, 6.6, 0]), [o[0] * 0.42, 1, o[2] * 0.42], o, L, 1.9, 0.7, 'v_lame')
        m.horn('chapeau', add(add(b, o, 9.2 + L * 0.38), [0, 6.6 + L * 0.9, 0]), [o[0] * 0.42, 1, o[2] * 0.42], 2.4, 1.3, 'v_lame', parts=2)
    crane(m, 'chapeau', add(b, [0, 7.4, -10.6]), 1.6, (0, 0.1, -1))
    for s in (1, -1):                                                   # cranes et feuilles pendus au bord
        maillons(m, 'chapeau', add(b, [s * 10.6, 0.8, -4.4]), add(b, [s * 10.8, -4.0, -4.4]), 4, 1.1)
        crane(m, 'chapeau', add(b, [s * 10.8, -5.4, -4.4]), 0.95, (s * 0.3, 0, -1))
        maillons(m, 'chapeau', add(b, [s * 11.4, 0.8, 1.6]), add(b, [s * 11.6, -2.6, 1.6]), 3, 1.1)
        trophee(m, 'chapeau', add(b, [s * 11.6, -3.2, 1.6]), 3, 5.4)
    # collerette (anneau de l'amanite) et cape de feuilles volees
    for r in range(2):
        for k in range(12):
            a = math.radians(k * 30 + r * 15)
            o = [math.sin(a), 0, -math.cos(a)]
            pan(m, 'torse', [o[0] * 5.2, 21.6 - r * 0.6, o[2] * 5.2], [o[0] * (0.95 - r * 0.35), -0.8, o[2] * (0.95 - r * 0.35)], add(o, [0, 0.8, 0]), 6.0, 4.2, 'v_jupon')
    m.bone('cape', 'torse', [0, 21, 5.4])
    for k in range(5):
        x = (k - 2) * 3.4
        pan(m, 'cape', [x, 21.4, 5.8 - abs(x) * 0.14], [x * 0.03, -1, 0.26], [0, 0, 1], 18.6 - (k % 2) * 1.6, 4.6, 'v_haillon2')
    mats = ('v_f_brune', 'v_f_automne', 'v_f_erable', 'v_f_hetre', 'v_f_chene')
    for r in range(3):
        for k in range(5):
            x = (k - 2) * 3.3 + (r % 2) * 1.4
            feuille(m, 'cape', [x, 21.8 - r * 3.4, 6.6 + r * 0.95 - abs(x) * 0.14], [x * 0.04, -1, 0.30], [0, 0.2, 1], 6.4, 4.4, mats[(k * 2 + r) % 5], 2, (0, 0, 0.06))
    # armure de ferraille
    for i, (y, r) in enumerate(((13.6, 6.3), (15.8, 6.3), (18.0, 6.2))):
        disque(m, 'torse', [0, y, 0], r, 2.0, 'v_fer2' if i % 2 else 'v_fer')
    pave(m, 'torse', [0, 16.6, -6.6], [5.4, 5.4, 1.2], 'v_fer2', (0, 0, 45))
    crane(m, 'torse', [0, 16.8, -7.8], 1.3)
    ceinture(m, d, 'v_cuir', 'v_fer')
    pagne(m, d, 7.4, 'v_haillon2', 9)
    for x in (-3.4, 3.4):
        trophee(m, 'bassin', [x, 12.0, -6.4], 3, 6.0, ('v_f_or', 'v_f_erable', 'v_f_brune'))
    for s in (1, -1):
        k = cote(s)
        E = S(s, d['epaule'])
        for i, (w, L) in enumerate(((7.6, 6.4), (7.0, 5.8), (6.2, 5.2))):
            bloc(m, 'bras_' + k, add(E, [s * (-1.6 + i * 0.7), 3.0 - i * 1.5, 0]), [s, -0.25 - i * 0.22, 0], [0, 1, 0], L, w, 1.3, 'v_fer' if i % 2 else 'v_fer2')
        for z in (-2.2, 0, 2.2):
            m.horn('bras_' + k, add(E, [s * 2.4, 3.2, z]), [s * 0.6, 1, z * 0.12], 5.6 - abs(z), 1.6, 'v_lame', parts=3)
        petits(m, 'bras_' + k, add(E, [-s * 1.4, 3.4, -2.4]), 'v_cap_rouge', (1.0, 0.7, 0.6))
        C, H = coude(d, s), H_(d, s)
        v = sub(H, C)
        barre(m, 'avbras_' + k, add(C, v, 0.12), add(C, v, 0.82), 4.5, 4.5, 'v_fer')
        for t in (0.25, 0.5):
            m.horn('avbras_' + k, add(add(C, v, t), [s * 2.0, 0.4, 0]), [s, 0.5, 0.4], 3.4, 1.3, 'v_lame', parts=2)
        kn, an = S(s, d['genou']), S(s, d['cheville'])
        barre(m, 'tibia_' + k, add(kn, sub(an, kn), 0.1), add(kn, sub(an, kn), 0.9), 4.6, 4.8, 'v_fer2')
        pave(m, 'tibia_' + k, add(kn, [0, 0.2, -2.2]), [3.8, 3.8, 1.4], 'v_fer', (0, 0, 45))
        m.horn('tibia_' + k, add(kn, [0, 0.4, -2.8]), [0, 0.3, -1], 2.8, 1.3, 'v_lame', parts=2)
    # hache geante
    A = Arme(m, 'arme', H_(d, -1), [-0.10, 1, -0.10], [-1, 0, -0.35])
    A.b(-13.0, 22, 1.5, 1.5, 'v_souche')
    for t in (-13.4, -2.6, 2.4, 9.0, 21.4):
        A.b(t, t + 1.4, 2.2, 2.2, 'v_fer2')
    for f in (1, -1):
        g = 1.0 if f > 0 else 0.68
        for (t0, t1, f0, w) in ((12.0, 20.0, 2.2, 3.4), (11.0, 21.0, 4.8 * g + 0.4, 3.0), (9.6, 22.4, 7.2 * g + 0.4, 2.8)):
            A.b(t0, t1, w * (1 if f > 0 else 0.85), 1.2, 'v_fer2', f=f * f0)
        for i, (t0, t1) in enumerate(((8.0, 11.6), (11.2, 16.2), (15.8, 20.8), (20.4, 24.0))):                    # fil courbe
            A.b(t0, t1, 2.2, 0.8, 'v_lame', f=f * (9.0 * g + (0.1, 1.0, 1.0, 0.1)[i]))
    A.pic(22.6, 0, 0, (1, 0, 0), 6.4, 2.0, 'v_lame', parts=3)
    crane(m, 'arme', add(A.q(16.0), [0, 0, -1.6]), 1.25)
    pan(m, 'arme', add(A.q(9.6), [0, 0, -0.9]), [0.1, -1, 0], [0, 0, -1], 8.4, 3.0, 'v_haillon2')
    trophee(m, 'arme', add(A.q(9.0), [-1.2, 0, -0.8]), 3, 6.0)
    poing(m, d, -1, A.d)
    poing(m, d, 1, [0.2, 0.3, -1])


def build(rang):
    d = copy.deepcopy(CORPS)
    d.update(RANGS[rang])
    m = Model('champignon_' + rang)
    corps(m, d)
    globals()['kit_' + rang](m, d)
    return agrandir(m, d['e'])
