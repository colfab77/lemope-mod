"""Formes communes des dragons a quatre pattes : torse en sections, pattes a trois os, feuilles et petales."""
import math
import chemins_serpents  # noqa: F401
from dragon import box, P
import formes_serpents as F


def torse(m, os, sections, dos='dos', flanc='flanc', ventre='ventre', cote=None, tuiles=2, leve=11):
    """sections = [(z avant, z arriere, hauteur du centre, largeur, epaisseur)]"""
    for i, (za, zb, y, w, h) in enumerate(sections):
        n0 = m.by_name[os].cubes
        avant = len(n0)
        F.anneau(m, os, y, za, zb, w, h, dos=dos, flanc=flanc, ventre=ventre, cote=cote, tuiles=tuiles, leve=leve, pli=2)
        # chaque section a sa propre texture
        for c in n0[avant:]:
            if c.uvkey:
                c.uvkey = (i,) + tuple(c.uvkey)


def patte(m, parent, pre, pts, ep, chair='flanc', plaque='dos', griffe='corne', doigts=4, pied=(15, 13), griffes=11, eperon=9, ouvert=46, e_griffe=4.2, sol=0):
    """Patte (deux cotes). pts = epaule, coude, poignet (cote gauche) ; le pied est pose au sol sous le poignet.
    Trois os sans rotation au repos : epaule, avant-bras, pied."""
    for s in (1, -1):
        c = 'l' if s > 0 else 'r'
        A, B, C = [P(s, *p) for p in pts]
        n = ['%s%d_%s' % (pre, i, c) for i in (1, 2, 3)]
        m.bone(n[0], parent, A)
        m.bone(n[1], n[0], B)
        m.bone(n[2], n[1], C)
        m.mirror_group(pre)
        for os, p, q, e0, e1 in ((n[0], A, B, ep[0], ep[1]), (n[1], B, C, ep[1] * 0.92, ep[2])):
            d = [q[k] - p[k] for k in range(3)]
            L = math.sqrt(sum(x * x for x in d))
            u = [x / L for x in d]
            deb = [p[k] - u[k] * e0 * 0.3 for k in range(3)]
            F.poutre(m, os, deb, d, L * 0.62 + e0 * 0.3, e0 * 0.86, e0 * 1.08, chair)
            F.poutre(m, os, [p[k] + d[k] * 0.45 for k in range(3)], d, L * 0.55 + e1 * 0.35, e1 * 0.9, e1 * 1.08, chair)
            # ecailles d'armure en tuiles sur l'exterieur du membre
            for k in range(3):
                t = 0.02 + k * 0.3
                e = e0 + (e1 - e0) * t
                b = [p[j] + d[j] * t for j in range(3)]
                b[0] += s * e * 0.42
                F.poutre(m, os, b, [u[0] + s * 0.16, u[1], u[2]], L * 0.4, max(1.4, e * 0.16), e * (0.98 - 0.1 * k), plaque)
        # eperon du coude
        if eperon:
            m.horn(n[1], [B[0] + s * ep[1] * 0.2, B[1] + 1, B[2] + ep[1] * (0.4 if pre == 'avant' else -0.35)], [s * 0.45, 0.45, 1 if pre == 'avant' else -0.8], eperon, ep[1] * 0.36, griffe, bend=(0, 0.1, 0), parts=3)
        # pied : paume en deux blocs, doigts ouverts, griffes crochues
        os = n[2]
        pw, pl = pied
        F.poutre(m, os, C, [0, sol + 4 - C[1], -2], C[1] - sol - 2, ep[2] * 0.95, ep[2] * 1.02, chair)
        m.cube(os, [C[0] - pw * 0.42, sol + 0.4, C[2] - pl * 0.55], [pw * 0.84, 5.4, pl], chair)
        m.cube(os, [C[0] - pw * 0.34, sol + 5, C[2] - pl * 0.42], [pw * 0.68, 3, pl * 0.7], plaque, pivot=[C[0], sol + 6, C[2]], rotation=[-12, 0, 0])
        for k in range(doigts):
            a = math.radians(-ouvert / 2 + ouvert * k / (doigts - 1))
            dx, dz = math.sin(a), -math.cos(a)
            b = [C[0] + dx * pw * 0.42, sol + 3.6, C[2] - pl * 0.38 + (1 - math.cos(a)) * 4]
            ed = pw / doigts * 0.95
            f = F.poutre(m, os, b, [dx, -0.06, dz], pl * 0.46, ed, 4.6, chair)
            m.horn(os, [f[0], f[1] + 0.8, f[2]], [dx, 0.18, dz], griffes, min(e_griffe, ed), griffe, bend=(0, -0.34, 0), parts=3)
        m.mirror_group(None)


def feuille(m, os, base, d, L, W, mat, bout_mat=None, roulis=0, e=1.0, courbe=-0.16, formes=((0.2, 0.5), (0.34, 1.0), (0.28, 0.78), (0.2, 0.4))):
    """Feuille ou petale : quatre pans qui s'elargissent puis s'effilent, en se courbant."""
    p, d = list(base), list(d)
    n = math.sqrt(sum(x * x for x in d))
    d = [x / n for x in d]
    for k, (l, w) in enumerate(formes):
        p = F.poutre(m, os, p, d, L * l, W * w, e, bout_mat if bout_mat and k == len(formes) - 1 else mat, roulis, 0.96)
        d[1] += courbe


def pics(m, os, s, pts, mat='corne', parts=3):
    """pts = [(x, y, z, (dx, dy, dz), longueur, epaisseur)] cote gauche."""
    for x, y, z, d, L, e in pts:
        m.horn(os, P(s, x, y, z), [s * d[0], d[1], d[2]], L, e, mat, bend=(0, 0.05, 0.12), parts=parts)


def poutre_axe(m, os, p, d, L, w, h, mat_, a):
    """Poutre dont la largeur reste tangente au cercle d'angle a (autour de z)."""
    n = math.sqrt(sum(x * x for x in d))
    d = [x / n for x in d]
    tx = [math.cos(a), -math.sin(a), 0]
    ny = [d[1] * tx[2] - d[2] * tx[1], d[2] * tx[0] - d[0] * tx[2], d[0] * tx[1] - d[1] * tx[0]]
    M = [[tx[k], ny[k], d[k]] for k in range(3)]
    m.cube(os, [p[0] - w / 2, p[1] - h / 2, p[2]], [w, h, L], mat_, pivot=list(p), rotation=[round(x, 3) for x in F.euler(M)])
    return [p[k] + d[k] * L * 0.95 for k in range(3)]


# matieres de la selle, communes aux quatre dragons
SELLE = {
    'selle_cuir': ('tissu', (92, 54, 34), (62, 34, 24), (136, 84, 50)),
    'selle_drap': ('tissu', (112, 26, 34), (74, 16, 26), (196, 150, 62)),
    'selle_metal': ('metal', (206, 158, 66), (118, 78, 28), (255, 230, 150)),
}


def selle(m, parent, y, z, l, flanc=0, tombe=16):
    """Selle a haut dossier posee a la hauteur y, centree en z, dans son propre os (absent du modele sauvage).
    l = largeur du siege ; flanc = demi-largeur ou pendent les pans du tapis (0 : pas de pans)."""
    b = 'selle'
    m.bone(b, parent, [0, y, z])
    m.cube(b, [-l / 2 - 2, y, z - 12], [l + 4, 1.4, 25], 'selle_drap')
    m.cube(b, [-l / 2, y + 1.4, z - 10], [l, 3, 20], 'selle_cuir')
    m.cube(b, [-l / 2 + 2, y + 4.4, z - 7], [l - 4, 1.2, 13], 'selle_cuir')
    # dossier et pommeau cornus
    m.cube(b, [-l / 2 + 0.6, y + 4, z + 7], [l - 1.2, 8, 3], 'selle_cuir', pivot=[0, y + 4, z + 8], rotation=[14, 0, 0])
    m.cube(b, [-2.2, y + 4, z - 11], [4.4, 5.4, 3], 'selle_metal', pivot=[0, y + 4, z - 9], rotation=[-12, 0, 0])
    for s in (1, -1):
        m.mirror_group('selle')
        m.horn(b, P(s, l / 2 - 2.4, y + 10, z + 10), [s * 0.5, 1, 0.5], 8, 2.6, 'selle_metal', parts=3)
        m.horn(b, P(s, 1.4, y + 8.4, z - 10.5), [s * 0.8, 0.8, -0.3], 5, 2, 'selle_metal', parts=2)
        # etrier
        x = max(l / 2 + 1, flanc)
        if flanc:
            box(m, b, s, l / 2, y, z - 10, flanc - l / 2 + 1, 1.2, 21, 'selle_drap')
            box(m, b, s, flanc, y - tombe, z - 10, 1.2, tombe + 1.2, 21, 'selle_drap')
            m.horn(b, P(s, flanc + 0.6, y - tombe + 1, z), [0, -1, 0], 7, 4, 'selle_metal', parts=2)
        box(m, b, s, x + 1.4, y - 12, z - 3, 1, 14, 2, 'selle_cuir')
        box(m, b, s, x + 0.4, y - 15, z - 4.4, 4, 3, 5, 'selle_metal')
        m.mirror_group(None)
