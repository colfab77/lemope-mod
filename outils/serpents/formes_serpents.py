"""Formes communes des grands serpents : corps en anneaux qui suit un chemin, tete, plumes, ailes emplumees."""
import math
import chemins_serpents  # noqa: F401
from geo import rot_matrix, matmul, matvec
from dragon import box, P

ID = [[1, 0, 0], [0, 1, 0], [0, 0, 1]]


def transpose(a):
    return [[a[j][i] for j in range(3)] for i in range(3)]


def euler(M):
    """Angles (rx, ry, rz) tels que M = Rz * Ry * Rx."""
    ry = math.asin(max(-1, min(1, -M[2][0])))
    return [math.degrees(a) for a in (math.atan2(M[2][1], M[2][2]), ry, math.atan2(M[1][0], M[0][0]))]


def orient(sens, lacet, montee, roulis=0):
    """Orientation absolue d'un anneau : lacet (+ vers la gauche), montee (+ vers le haut)."""
    return matmul(rot_matrix(0, lacet, 0), matmul(rot_matrix(-sens * montee, 0, 0), rot_matrix(0, 0, roulis)))


def chaine(m, parent, G0, prefixe, y0, z0, sens, segs, monde):
    """Chaine d'os droite au repos (axe z), pliee par ses rotations. segs = [(longueur, lacet, montee)] absolus.
    monde = position reelle du depart. Renvoie [(os, z debut, z fin, orientation, position reelle)] et l'etat final."""
    out, prev, G, z, p = [], parent, G0, z0, list(monde)
    for i, sg in enumerate(segs):
        L, la, mo = sg[:3]
        Gi = orient(sens, la, mo, sg[3] if len(sg) > 3 else 0)
        n = '%s%d' % (prefixe, i + 1)
        m.bone(n, prev, [0, y0, z], [round(a, 3) for a in euler(matmul(transpose(G), Gi))])
        z1 = z + sens * L
        out.append((n, z, z1, Gi, list(p)))
        d = matvec(Gi, [0, 0, sens * L])
        p = [p[k] + d[k] for k in range(3)]
        prev, G, z = n, Gi, z1
    return out, (prev, G, z, p)


def au_sol(rayons, longueurs, lacets, y):
    """Montee de chaque anneau pour que le ventre reste pose au sol pendant que le corps s'affine."""
    segs = []
    for i, L in enumerate(longueurs):
        cible = rayons[i + 1]
        mo = math.degrees(math.asin(max(-0.9, min(0.9, (cible - y) / L))))
        y = y + L * math.sin(math.radians(mo))
        segs.append((L, lacets[i], mo))
    return segs


def anneau(m, os, y0, za, zb, w, h, dos='dos', flanc='flanc', ventre='ventre', crete=None, haut=0, pli=3.0, tuiles=1, leve=9, cote=None):
    """Un anneau du corps, taille en facettes : coeur, flancs, toit de deux grandes ecailles inclinees, plaques du ventre."""
    a, b = min(za, zb), max(za, zb)
    L = b - a
    m.cube(os, [-w * 0.36, y0 - h * 0.46, a - pli], [w * 0.72, h * 0.9, L + 2 * pli], flanc)
    m.cube(os, [-w * 0.5, y0 - h * 0.3, a - pli * 0.5], [w, h * 0.46, L + pli], flanc)
    m.cube(os, [-w * 0.32, y0 - h * 0.53, a - pli], [w * 0.64, h * 0.12, L + 2 * pli], ventre)
    pas = L / tuiles
    for k in range(tuiles):
        z = a + k * pas - 1
        for s in (1, -1):
            m.mirror_group('toit_%s_%d' % (os, k))
            box(m, os, s, 0, y0 + h * 0.44, z, w * 0.56, max(1.2, h * 0.1), pas * 1.25, dos,
                pivot=P(s, 0, y0 + h * 0.5, z), rotation=[-leve, 0, -s * 32])
            # ecailles de flanc, ouvertes vers l'arriere : la silhouette est crantee
            m.mirror_group('cote_%s_%d' % (os, k))
            box(m, os, s, w * 0.47, y0 - h * 0.02, z, max(1.2, w * 0.07), h * 0.34, pas * 1.12, cote or dos, pivot=P(s, w * 0.47, y0 + h * 0.2, z), rotation=[0, s * 8, s * 14])
            m.mirror_group(None)
        if crete:
            m.horn(os, [0, y0 + h * 0.46, z + pas * 0.45], [0, 1, 0.75], haut, max(1.6, w * 0.17), crete, bend=(0, -0.12, 0.2), parts=2)


def poutre(m, os, p, d, L, w, h, mat, roulis=0, f=1.0):
    """Poutre partant de p dans la direction d, tournee de roulis degres sur son propre axe. Renvoie le bout."""
    n = math.sqrt(sum(x * x for x in d))
    d = [x / n for x in d]
    mo = math.degrees(math.asin(max(-1, min(1, d[1]))))
    la = math.degrees(math.atan2(d[0], d[2]))
    r = [round(x, 3) for x in euler(orient(1, la, mo, roulis))]
    m.cube(os, [p[0] - w / 2, p[1] - h / 2, p[2]], [w, h, L], mat, pivot=list(p), rotation=r)
    return [p[k] + d[k] * L * f for k in range(3)]


def penne(m, os, base, d, L, W, base_mat, bout_mat, bout=0.3, e=1.0, roulis=0):
    """Plume epaisse a facettes : hampe large puis bout d'une autre couleur, un peu plus etroit."""
    p = poutre(m, os, base, d, L * (1 - bout), W, e, base_mat, roulis, 0.97)
    p = poutre(m, os, p, d, L * bout * 0.62, W * 0.8, e * 0.9, bout_mat, roulis, 0.97)
    poutre(m, os, p, d, L * bout * 0.38, W * 0.45, e * 0.8, bout_mat, roulis)


def touffe(m, os, base, d, L, W, mat, bout_mat=None, roulis=0, e=None):
    """Touffe de fourrure en coin : trois blocs qui se resserrent et retombent un peu."""
    d = list(d)
    p = list(base)
    e = e or W * 0.6
    for k, (l, w) in enumerate(((0.45, 1.0), (0.33, 0.72), (0.27, 0.4))):
        p = poutre(m, os, p, d, L * l, W * w, e * w, mat if k < 2 or not bout_mat else bout_mat, roulis, 0.93)
        d[1] -= 0.12


def eventail(m, os, base, n, a0, a1, L, W, couleurs, recul=0.35, bout=0.3, forme=None, e=1.0):
    """Eventail de plumes autour d'un axe z (collerette ou queue). Angles en degres, 0 = vers le haut."""
    for i in range(n):
        t = i / max(1, n - 1)
        a = math.radians(a0 + (a1 - a0) * t)
        l = L * (forme(t) if forme else 1)
        c = couleurs[i % len(couleurs)]
        penne(m, os, [base[0] + math.sin(a) * 2, base[1] + math.cos(a) * 2, base[2] + (i % 2) * 0.7],
              [math.sin(a), math.cos(a), recul], l, W, c[0], c[1], bout, e, roulis=0)


def tete(m, parent, y, z, w, h, L, dos='dos', flanc='flanc', ventre='ventre', os_mat='corne', oeil='oeil', gueule=22, incl=0, crocs=9, nom='tete',
         joue=16, langue=True, nez=0.42):
    """Tete de vipere en fer de lance, tout en facettes : crane, joues ecartees, museau en coin, arcades menacantes,
    machoire ouverte, crochets et langue fourchue. z = arriere du crane, la tete part vers -z."""
    m.bone(nom, parent, [0, y, z], [incl, 0, 0])
    t = nom
    # crane, puis museau en trois paliers qui se resserrent
    m.cube(t, [-w * 0.42, y - h * 0.12, z - L * 0.5], [w * 0.84, h * 0.56, L * 0.5 + 3], flanc)
    m.cube(t, [-w * 0.33, y - h * 0.12, z - L * 0.78], [w * 0.66, h * 0.44, L * 0.32], flanc)
    m.cube(t, [-w * nez * 0.6, y - h * 0.12, z - L], [w * nez * 1.2, h * 0.32, L * 0.26], flanc)
    # toit du crane incline vers le nez
    m.cube(t, [-w * 0.24, y + h * 0.36, z - L * 0.98], [w * 0.48, h * 0.12, L * 0.95], dos, pivot=[0, y + h * 0.44, z - L * 0.3], rotation=[-9, 0, 0])
    m.cube(t, [-w * 0.3, y + h * 0.4, z - L * 0.42], [w * 0.6, h * 0.14, L * 0.44], dos)
    m.cube(t, [-w * 0.36, y - h * 0.16, z - L * 0.96], [w * 0.72, h * 0.06, L * 0.9], 'bouche', )
    # nez en coin
    m.cube(t, [-w * nez * 0.44, y - h * 0.12, z - L * 1.07], [w * nez * 0.88, h * 0.2, L * 0.1], flanc)
    m.cube(t, [-w * nez * 0.3, y + h * 0.02, z - L * 1.06], [w * nez * 0.6, h * 0.14, L * 0.12], dos)
    for s in (1, -1):
        m.mirror_group(nom)
        # joues : glandes a venin, plus larges a l'arriere, coupees en biseau
        for j, (lz, lg) in enumerate(((0.52, 0.32), (0.24, 0.26))):
            box(m, t, s, w * (0.2 - 0.01 * j), y - h * (0.14 - 0.03 * j), z - L * lz, w * 0.3, h * (0.44 - 0.08 * j), L * lg, flanc,
                pivot=P(s, w * 0.4, y, z - L * lz), rotation=[0, s * (joue if j == 0 else -joue * 0.6), 0])
        box(m, t, s, w * 0.24, y + h * 0.27, z - L * 0.52, w * 0.3, h * 0.13, L * 0.56, dos, pivot=P(s, w * 0.4, y + h * 0.3, z - L * 0.52), rotation=[-6, s * joue * 0.6, -s * 16])
        # flanc du museau en coin, l'oeil enfonce dedans sous une arcade qui descend vers le nez
        rep = dict(pivot=P(s, w * 0.24, y, z - L * 1.0), rotation=[0, s * 13, 0])
        box(m, t, s, w * 0.14, y - h * 0.13, z - L * 1.0, w * 0.2, h * 0.38, L * 0.5, flanc, **rep)
        oe = dict(pivot=P(s, w * 0.24, y, z - L * 1.0), rotation=[-13, s * 13, 0])
        d = L * 0.07
        box(m, t, s, w * 0.3, y + h * 0.05 - d, z - L * 0.78, w * 0.055, h * 0.2, L * 0.27, 'creux', **oe)
        box(m, t, s, w * 0.31, y + h * 0.085 - d, z - L * 0.75, w * 0.06, h * 0.12, L * 0.2, oeil, **oe)
        # arcade epaisse qui surplombe l'oeil et se finit en pointe
        box(m, t, s, w * 0.2, y + h * 0.235, z - L * 0.88, w * 0.25, h * 0.13, L * 0.46, dos, pivot=P(s, w * 0.36, y + h * 0.3, z - L * 0.5), rotation=[-13, s * 11, -s * 10])
        m.horn(t, P(s, w * 0.42, y + h * 0.36, z - L * 0.5), [s * 0.5, 0.35, 1], L * 0.24, h * 0.14, os_mat, parts=2)
        # narine
        box(m, t, s, w * 0.1, y + h * 0.13, z - L * 1.02, w * 0.07, h * 0.08, L * 0.05, 'creux')
        # crochets puis dents
        m.horn(t, P(s, w * 0.2, y - h * 0.12, z - L * 0.9), [0, -1, 0.12], crocs, w * 0.1, 'dent', bend=(0, 0, 0.22), parts=3)
        for k in range(4):
            box(m, t, s, w * (0.27 + 0.025 * k), y - h * 0.12 - crocs * 0.28, z - L * (0.74 - k * 0.1), max(1, w * 0.045), crocs * 0.3, max(1, w * 0.045), 'dent')
        m.mirror_group(None)
    g = nom + '_machoire'
    m.bone(g, t, [0, y - h * 0.14, z - L * 0.12], [-gueule, 0, 0])
    m.cube(g, [-w * 0.4, y - h * 0.4, z - L * 0.5], [w * 0.8, h * 0.24, L * 0.5], flanc)
    m.cube(g, [-w * 0.3, y - h * 0.38, z - L * 0.78], [w * 0.6, h * 0.2, L * 0.32], flanc)
    m.cube(g, [-w * 0.21, y - h * 0.35, z - L * 0.96], [w * 0.42, h * 0.16, L * 0.22], flanc)
    m.cube(g, [-w * 0.25, y - h * 0.44, z - L * 0.88], [w * 0.5, h * 0.08, L * 0.86], ventre)
    m.cube(g, [-w * 0.26, y - h * 0.2, z - L * 0.78], [w * 0.52, h * 0.05, L * 0.7], 'bouche')
    for s in (1, -1):
        m.mirror_group(g)
        box(m, g, s, w * 0.15, y - h * 0.2, z - L * 0.93, max(1, w * 0.06), crocs * 0.42, max(1, w * 0.06), 'dent')
        for k in range(4):
            box(m, g, s, w * (0.24 + 0.02 * k), y - h * 0.18, z - L * (0.74 - k * 0.12), max(1, w * 0.04), crocs * 0.26, max(1, w * 0.04), 'dent')
        m.mirror_group(None)
    if langue:
        l = nom + '_langue'
        m.bone(l, g, [0, y - h * 0.16, z - L * 0.5], [-4, 0, 0])
        m.cube(l, [-w * 0.05, y - h * 0.17, z - L * 1.2], [w * 0.1, 1, L * 0.75], 'langue')
        for s in (1, -1):
            m.horn(l, P(s, w * 0.02, y - h * 0.17 + 0.5, z - L * 1.18), [s * 0.45, 0.1, -1], L * 0.3, max(1.2, w * 0.06), 'langue', bend=(s * 0.1, 0.2, 0), parts=2)
    return t, g


def aile(m, parent, pre, base, taille, couleurs, repos, W=5.0, n_mains=7, n_avant=6, n_bras=4, os_mat='flanc'):
    """Aile emplumee (deux cotes), en trois os, construite a plat vers +x : remiges epaisses, puis deux rangs de couvertures.
    couleurs = [(hampe, bout) des remiges, des grandes couvertures, des petites]. repos = rotations des trois os (cote gauche)."""
    k = taille
    LB, LA, LM = 22 * k, 30 * k, 24 * k
    bx, by, bz = base
    for s in (1, -1):
        c = 'l' if s > 0 else 'r'
        n1, n2, n3 = ['%s%d_%s' % (pre, i, c) for i in (1, 2, 3)]
        r = [[a, s * b, s * g] for a, b, g in repos]
        m.bone(n1, parent, P(s, bx, by, bz), r[0])
        m.bone(n2, n1, P(s, bx + LB, by, bz), r[1])
        m.bone(n3, n2, P(s, bx + LB + LA, by, bz), r[2])
        m.mirror_group(pre)
        box(m, n1, s, bx - 2, by - 3 * k, bz - 3 * k, LB + 3, 6 * k, 6 * k, os_mat)
        box(m, n2, s, bx + LB - 2, by - 2.4 * k, bz - 2.6 * k, LA + 3, 4.8 * k, 5.2 * k, os_mat)
        box(m, n3, s, bx + LB + LA - 1, by - 1.8 * k, bz - 2 * k, LM * 0.8, 3.6 * k, 4 * k, os_mat)
        # griffe du poignet
        m.horn(n3, P(s, bx + LB + LA, by, bz - 2 * k), [s * 0.4, 0.3, -1], 9 * k, 3 * k, 'corne', bend=(s * 0.2, -0.2, 0.1), parts=3)

        def rang(os, x0, long, n, ang0, ang1, L0, L1, cou, dy, larg, zoff=0.0):
            for i in range(n):
                t = (i + 0.5) / n
                a = math.radians(ang0 + (ang1 - ang0) * t)
                # petite marche en hauteur d'une plume a l'autre : elles se chevauchent sans se confondre
                penne(m, os, P(s, x0 + long * t, by + dy - 0.22 * (i % 2), bz + zoff), [s * math.sin(a), 0, math.cos(a)],
                      (L0 + (L1 - L0) * t) * k, larg * k, cou[0], cou[1], 0.3, 1.0)
        R, G, Pt = couleurs
        rang(n1, bx, LB, n_bras, -6, 2, 30, 36, R, -0.8, W * 1.5)
        rang(n2, bx + LB, LA, n_avant, 2, 16, 38, 48, R, -0.8, W * 1.35)
        rang(n3, bx + LB + LA, LM * 0.75, n_mains, 18, 80, 54, 56, R, -0.8, W * 1.3)
        rang(n1, bx, LB, n_bras, -4, 2, 20, 22, G, 0.7, W * 1.45)
        rang(n2, bx + LB, LA, n_avant, 2, 14, 24, 28, G, 0.7, W * 1.25)
        rang(n3, bx + LB + LA, LM * 0.7, n_mains - 1, 18, 78, 30, 28, G, 0.7, W * 1.15)
        for os, x0, lg, n, a0, a1, l0, l1 in ((n1, bx, LB, n_bras, -4, 2, 17, 19), (n2, bx + LB, LA, n_avant, 2, 14, 21, 24), (n3, bx + LB + LA, LM * 0.7, n_mains - 1, 18, 78, 26, 24)):
            rang(os, x0, lg, n, a0, a1, l0, l1, G, -2.2, W * 1.3)
        rang(n1, bx, LB, n_bras + 1, -2, 2, 11, 12, Pt, 2.0, W * 1.1)
        rang(n2, bx + LB, LA, n_avant + 1, 2, 12, 13, 14, Pt, 2.0, W)
        rang(n3, bx + LB + LA, LM * 0.66, n_mains - 2, 18, 74, 15, 13, Pt, 2.0, W)
        m.mirror_group(None)


def aile_peau(m, parent, pre, base, taille, repos, peau='peau', os_mat='flanc', griffe='corne', doigts=((12, 1.0), (40, 1.06), (68, 0.92), (94, 0.74)), pans=3, e=0.9, bras=1.0):
    """Aile de chauve-souris (deux cotes), en trois os, construite a plat vers +x : doigts osseux et peau tendue, bord en festons.
    doigts = [(angle depuis l'axe du bras vers l'arriere, longueur relative)]. repos = rotations des trois os (cote gauche)."""
    k = taille
    LB, LA, LD = 20 * k * bras, 26 * k * bras, 50 * k
    bx, by, bz = base
    for s in (1, -1):
        c = 'l' if s > 0 else 'r'
        n1, n2, n3 = ['%s%d_%s' % (pre, i, c) for i in (1, 2, 3)]
        r = [[a, s * b, s * g] for a, b, g in repos]
        m.bone(n1, parent, P(s, bx, by, bz), r[0])
        m.bone(n2, n1, P(s, bx + LB, by, bz), r[1])
        m.bone(n3, n2, P(s, bx + LB + LA, by, bz), r[2])
        m.mirror_group(pre)
        box(m, n1, s, bx - 2, by - 2.6 * k, bz - 2.6 * k, LB + 3, 5.2 * k, 5.2 * k, os_mat)
        box(m, n2, s, bx + LB - 2, by - 2 * k, bz - 2.2 * k, LA + 3, 4 * k, 4.4 * k, os_mat)
        m.horn(n2, P(s, bx + LB, by + k, bz), [-s * 0.3, 0.5, 1], 7 * k, 2.6 * k, griffe, parts=2)
        m.horn(n3, P(s, bx + LB + LA, by, bz - k), [s * 0.5, 0.4, -1], 11 * k, 3.2 * k, griffe, bend=(s * 0.25, -0.2, 0.1), parts=3)
        xw = bx + LB + LA
        # doigts et pans de peau entre eux
        for i, (a, l) in enumerate(doigts):
            ar = math.radians(a)
            m.horn(n3, P(s, xw, by, bz), [s * math.cos(ar), 0.02, math.sin(ar)], LD * l, 2.7 * k, os_mat, bend=(-s * 0.05 * math.sin(ar), -0.03, 0.05), parts=4)
            if i + 1 == len(doigts):
                break
            a2, l2 = doigts[i + 1]
            for j in range(pans):
                t = (j + 0.5) / pans
                am = math.radians(a + (a2 - a) * t)
                L = LD * (l + (l2 - l) * t) * (0.93 - 0.3 * math.sin(math.pi * t))
                W = 2 * L * math.tan(math.radians(a2 - a) / pans / 2)
                d = [s * math.cos(am), -0.02, math.sin(am)]
                # deux longueurs : la peau s'elargit en s'eloignant du poignet
                p = poutre(m, n3, P(s, xw, by - 0.3 - 0.12 * (j % 2), bz), d, L * 0.5, W * 0.62, e, peau, 0, 0.98)
                poutre(m, n3, p, d, L * 0.5, W * 1.04, e, peau, 0)
        # peau du bras jusqu'au corps
        fin = LD * doigts[-1][1] * 0.9
        for os, x0, lg, n, l0, l1 in ((n1, bx, LB, 3, fin * 0.72, fin * 0.66), (n2, bx + LB, LA, 4, fin * 0.68, fin * 0.95)):
            for i in range(n):
                t = (i + 0.5) / n
                L = l0 + (l1 - l0) * t
                box(m, os, s, x0 + lg * i / n - 0.4, by - 0.75 - 0.12 * (i % 2), bz, lg / n + 0.8, e, L, peau)
        m.mirror_group(None)
