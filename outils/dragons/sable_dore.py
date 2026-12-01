"""Le Dragon de Sable : seigneur dore des deserts, sans pattes, porte par quatre ailes frangees.

Long corps serpentin d'or vieilli tachete de noir, deux paires d'ailes aux membranes creme frangees et bordees de rouge,
tete au bec crochu coiffee de deux cornes de belier rouge sang qui s'enroulent, collerette de nageoires,
longue queue qui s'enroule au bout, bordee d'une frange.
"""
import commun  # noqa: F401
import matieres
from geo import Model
from dragon import box, P, scale_bones
from formes import arrondir, troncon, cote, membrane, scallop, plume
import math

NOM = 'dragon_dore'
CY = 60   # hauteur de l'axe du cou et de la tete


# bras-ailes : (x, y, z de l'epaule, taille, lacet au repos : + vers l'avant)
# la paire avant part haut sur le poitrail, la paire arriere plus bas sur les flancs
AILES = {'ailA': (8, 63, -16, 1.0, 16), 'ailB': (8.5, 53, 10, 0.86, -24)}
# corps et queue elargis
LARGEUR = 1.35
# longueurs du bras et de l'avant-bras (px, pour la taille 1)
BRAS, AVANT_BRAS = 42, 48


# doigts de la main en eventail : angle depuis l'axe du bras (degres, + vers l'arriere)
DOIGTS = [0, 20, 40, 60, 80, 100]
# longueur des doigts (toile de la main agrandie)
DOIGT = 1.5
RAYONS = DOIGTS


def rayon(pre, j, s):
    return '%sr%d_%s' % (pre, j, cote(s))


def elargir(m, noms, kx):
    """Elargit (en x) les os nommes : les blocs droits sont etires, les blocs tournes (cornes, nageoires) ecartes."""
    for b in m.bones:
        if b.name not in noms:
            continue
        for cu in b.cubes:
            if cu.rotation and any(abs(r) > 0.01 for r in cu.rotation):
                dx = (cu.pivot[0] if cu.pivot else cu.origin[0] + cu.size[0] / 2) * (kx - 1)
                cu.origin = [cu.origin[0] + dx, cu.origin[1], cu.origin[2]]
                if cu.pivot:
                    cu.pivot = [cu.pivot[0] + dx, cu.pivot[1], cu.pivot[2]]
            else:
                cu.origin = [cu.origin[0] * kx, cu.origin[1], cu.origin[2]]
                cu.size = [cu.size[0] * kx, cu.size[1], cu.size[2]]


def anneaux(m, bone, s, x0, x1, y, z, t0, t1, pas=8.0):
    """Membre segmente : troncons qui s'affinent, separes par des anneaux plus sombres et un peu plus gros."""
    n = max(2, int(round((x1 - x0) / pas)))
    L = (x1 - x0) / n
    for i in range(n):
        t = t0 + (t1 - t0) * (i + 0.5) / n
        x = x0 + i * L
        box(m, bone, s, x, y - t / 2, z - t / 2, L - 1.0, t, t, 'ecaille_clair')
        box(m, bone, s, x + L - 1.4, y - t / 2 - 0.5, z - t / 2 - 0.5, 1.8, t + 1, t + 1, 'ecaille')


def dents(a, b, centre, n=4, creux=0.22, pointe=0.04):
    """Bord dentele entre deux pointes de doigts : alternance de creux (tires vers le poignet) et de petites dents."""
    pts = []
    for i in range(1, 2 * n):
        t = i / (2 * n)
        x, z = a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t
        arc = math.sin(math.pi * t)
        k = (creux if i % 2 else pointe) * (0.5 + arc)
        pts.append((x + (centre[0] - x) * k, z + (centre[1] - z) * k))
    return pts


def bras_aile(m, c, pre, s, ex, ey, ez, k, lacet):
    """Bras-aile : bras puis avant-bras longs et segmentes, coude a eperon, et une main en eventail de cinq doigts
    (la toile est surtout au bout, comme une main palmee). Construit a plat vers +x ; les animations le levent.
    Renvoie le poignet et les pointes des doigts (cote gauche)."""
    n1, n2, n3 = ['%s%d_%s' % (pre, i, cote(s)) for i in (1, 2, 3)]
    xe = ex + BRAS * k
    xw = xe + AVANT_BRAS * k
    m.bone(n1, c, P(s, ex, ey, ez), [0, s * lacet, 0])
    m.bone(n2, n1, P(s, xe, ey, ez), [0, 0, 0])
    m.bone(n3, n2, P(s, xw, ey, ez), [0, 0, 0])
    m.mirror_group(pre)
    # epaule : grosse articulation en boule
    box(m, n1, s, ex - 3, ey - 5.5 * k, ez - 5.5 * k, 9 * k, 11 * k, 11 * k, 'ecaille')
    anneaux(m, n1, s, ex + 4, xe, ey, ez, 8.5 * k, 6.5 * k)
    # coude : rotule et eperon rouge vers l'arriere
    box(m, n2, s, xe - 3.5, ey - 4.2 * k, ez - 4.2 * k, 7, 8.4 * k, 8.4 * k, 'ecaille')
    m.horn(n2, P(s, xe, ey, ez + 3 * k), [s * -0.3, 0.05, 1], 11 * k, 3.2, 'griffe', bend=(0, 0, 0), parts=3)
    anneaux(m, n2, s, xe + 3, xw - 1, ey, ez, 6.5 * k, 5.0 * k)
    # poignet / paume
    box(m, n3, s, xw - 3, ey - 3.5 * k, ez - 4 * k, 8, 7 * k, 9 * k, 'ecaille')
    tips = []
    for j, deg in enumerate(DOIGTS):
        r = rayon(pre, j, s)
        m.bone(r, n3, P(s, xw + 2, ey, ez), [0, 0, 0])
        ang = math.radians(deg)
        d = [math.cos(ang), 0, math.sin(ang)]
        L = (98 - 6 * j) * DOIGT * k
        e = (3.6 - 0.12 * j) * k
        o = P(s, xw + 2, ey, ez)
        _, mid = m.segment(r, o, [s * d[0], 0, d[2]], L * 0.5, e, e, 'ecaille')
        _, end = m.segment(r, mid, [s * d[0], 0, d[2]], L * 0.5, e * 0.7, e * 0.7, 'ecaille')
        # jointure du doigt
        m.segment(r, [mid[0] - s * d[0] * 1.2, mid[1], mid[2] - d[2] * 1.2], [s * d[0], 0, d[2]], 2.4, e * 1.25, e * 1.25, 'ecaille_clair')
        m.horn(r, end, [s * d[0], -0.15, d[2]], 8 * k, 2.6, 'griffe', bend=(0, -0.08, 0), parts=2)
        tips.append((s * end[0], end[2]))
    m.mirror_group(None)
    return xw, xe, tips


def build(selle_visible=True):
    matieres.palette('dore')
    matieres.TACHES[0] = True
    matieres.BRAISE[0] = 0.0
    matieres.PLAQUES_LUMINEUSES[0] = False
    matieres.LUEUR_PLUMES[0] = 0.0
    matieres.HAUTEUR[:] = [0.0, 80.0]
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])

    # ------------------------------------------------------------------ poitrail (il se tient dresse, sans pattes)
    m.bone('corps', 'root', [0, 56, 0])
    c = 'corps'
    m.cube(c, [-9.5, 46, -22], [19, 20, 16], 'ecaille_clair')
    m.cube(c, [-8.5, 45.5, -7], [17, 18, 16], 'ecaille_clair')
    m.cube(c, [-7.5, 45, 8], [15, 15, 12], 'ecaille_clair')
    m.cube(c, [-8, 44.5, -22], [16, 2, 40], 'ventre')
    m.cube(c, [-8, 50, -24], [16, 14, 3], 'ventre')
    m.cube(c, [-7, 66, -20], [14, 2, 34], 'ecaille')
    for s in (1, -1):
        m.mirror_group('flancs')
        box(m, c, s, 7.5, 52, -20, 3.5, 12, 14, 'ecaille')
        box(m, c, s, 6.5, 50, -4, 3.5, 11, 14, 'ecaille')
        m.mirror_group(None)
    # epines dorsales derriere la selle
    for k, z in enumerate((2, 8, 14)):
        m.horn(c, [0, 66, z], [0, 1, 0.7], 9 - k, 3.6, 'corne', bend=(0, -0.05, 0.08), parts=3)

    # ------------------------------------------------------------------ quatre bras-ailes : la paire avant haute, l'arriere plus basse
    matieres.VEINES[:] = []
    for pre, (ex, ey, ez, k, lacet) in AILES.items():
        for s in (1, -1):
            xw, xe, tips = bras_aile(m, c, pre, s, ex, ey, ez, k, lacet)
        poignet = (xw + 2, ez)
        for t in tips:
            matieres.VEINES.append((poignet[0], poignet[1], t[0], t[1], 0.4))
        # main palmee : une toile entre chaque paire de doigts, portee par le doigt de derriere, bord dentele
        for j in range(1, len(tips)):
            pan = [poignet, tips[j - 1]] + dents(tips[j - 1], tips[j], poignet) + [tips[j]]
            for s in (1, -1):
                membrane(m, s, pan, [(rayon(pre, j, s), xw - 40, xw + 400)], ey - 0.2 - j * 0.03, step=2.5, groupe='mb%s%d' % (pre, j))
        # grande toile de fuite : de l'eperon rouge du coude jusqu'au dernier doigt, portee par l'avant-bras
        dernier = tips[-1]
        eperon = (xe - 3, ez + 14 * k)
        fuite = [eperon, (xe + 2, ez + 3), (xw + 2, ez + 3), dernier] + dents(dernier, eperon, (xw, ez), n=5, creux=0.16)
        for s in (1, -1):
            membrane(m, s, fuite, [(pre + '2_' + cote(s), xe - 10, xw + 400)], ey + 0.15, step=3.0, groupe='mbf' + pre)
        matieres.VEINES.append((xe, ez + 3, dernier[0], dernier[1], 0.4))

    # ------------------------------------------------------------------ cou dresse
    prev, pz = c, -22
    cous = [('cou1', 44, 17, 16), ('cou2', 12, 15, 14), ('cou3', -8, 13.5, 12.5)]
    for k, (n, rx, w, hh) in enumerate(cous):
        m.bone(n, prev, [0, CY, pz], [rx, 0, 0])
        L = 15
        troncon(m, n, CY, pz + 1, pz - L - 1, w, hh, 0.88, 'ecaille_clair')
        m.cube(n, [-w / 2 + 2.5, CY - hh / 2 - 0.8, pz - L + 1], [w - 5, 2, L - 1], 'ventre')
        m.horn(n, [0, CY + hh / 2 - 0.5, pz - 7], [0, 1, 0.7], 8 - k * 1.5, 3.2, 'corne', parts=2)
        for s in (1, -1):
            m.mirror_group('cou%d' % k)
            m.horn(n, P(s, w / 2 - 1.5, CY + 2, pz - 8), [s * 1, 0.3, 0.7], 6 - k, 2.2, 'corne', parts=2)
            m.mirror_group(None)
        prev, pz = n, pz - L

    # ------------------------------------------------------------------ tete couronnee
    m.bone('tete', 'cou3', [0, CY, pz], [-46, 0, 0])
    h = 'tete'
    z0 = pz
    m.cube(h, [-8.5, CY - 7, z0 - 18], [17, 15, 20], 'ecaille_clair')
    m.cube(h, [-7, CY + 7.5, z0 - 17], [14, 2.5, 16], 'ecaille')
    m.cube(h, [-6.5, CY - 6, z0 - 30], [13, 11, 13], 'ecaille_clair')
    m.cube(h, [-5.5, CY - 5.5, z0 - 41], [11, 9.5, 12], 'ecaille_clair')
    m.cube(h, [-4.5, CY + 3.5, z0 - 40], [9, 2, 22], 'ecaille')
    m.cube(h, [-5, CY - 6.5, z0 - 40], [10, 1, 22], 'bouche')
    m.cube(h, [-4, CY - 6, z0 - 22], [8, 2.5, 6], 'magma')
    for s in (1, -1):
        m.mirror_group('tete')
        box(m, h, s, 5, CY + 3, z0 - 26, 5, 4, 12, 'ecaille', pivot=P(s, 7, CY + 5, z0 - 20), rotation=[-6, s * 10, s * -8])
        box(m, h, s, 8.1, CY + 0.5, z0 - 24, 0.8, 3.4, 6, 'ecaille_sombre')
        box(m, h, s, 8.4, CY + 1.2, z0 - 23.5, 0.6, 1.8, 4.5, 'oeil')
        # cornes de belier : elles partent vers l'arriere puis s'enroulent vers le bas et l'avant
        m.horn(h, P(s, 6.5, CY + 7, z0 - 8), [s * 0.5, 0.7, 1], 40, 7.5, 'corne', bend=(s * 0.05, -0.36, -0.42), parts=11)
        # collerette de nageoires derriere les joues et petites epines du crane
        for j, (yaw, pitch, L) in enumerate(((60, 20, 16), (80, 0, 18), (100, -20, 14))):
            plume(m, h, P(s, 8, CY - 1 - j * 2.5, z0 - 6), s * yaw + s * -20, pitch, L, 7, roll=s * -30, mat='nageoire')
        for j in range(3):
            m.horn(h, P(s, 3.5, CY + 8.5, z0 - 20 + j * 4), [s * 0.3, 1, 0.6], 6 - j, 2.4, 'corne', parts=2)
        for j in range(6):
            box(m, h, s, 4, CY - 6.5 - (2.6 if j in (1, 2) else 1.6), z0 - 39 + j * 3.2, 1.1, 2.6 if j in (1, 2) else 1.6, 1.1, 'dent')
        m.mirror_group(None)
    m.horn(h, [0, CY + 2, z0 - 40], [0, -0.3, -1], 9, 6, 'masque', bend=(0, -0.25, 0.1), parts=4)
    m.horn(h, [0, CY + 5.5, z0 - 28], [0, 1, 0.4], 7, 3, 'corne', parts=2)

    m.bone('machoire', h, [0, CY - 5, z0 - 12], [0, 0, 0])
    j = 'machoire'
    m.cube(j, [-5.5, CY - 13, z0 - 40], [11, 7, 30], 'ecaille_clair')
    m.cube(j, [-4.5, CY - 13.5, z0 - 38], [9, 1.5, 26], 'ventre')
    m.cube(j, [-4.5, CY - 6.4, z0 - 39], [9, 0.5, 28], 'bouche')
    m.cube(j, [-2.5, CY - 6.2, z0 - 34], [5, 1, 18], 'langue')
    for s in (1, -1):
        m.mirror_group('machoire')
        for k in range(6):
            box(m, j, s, 3.4, CY - 6.2, z0 - 38.5 + k * 3.2, 1, 2, 1, 'dent')
        m.horn(j, P(s, 4, CY - 12, z0 - 22), [s * 0.5, -0.6, 0.8], 10, 2.8, 'corne', parts=3)
        m.mirror_group(None)
    m.horn(j, [0, CY - 13, z0 - 38], [0, -1, 0.3], 8, 3, 'corne', parts=2)
    scale_bones(m, ('tete', 'machoire'), [0, CY, z0], 1.2)

    # ------------------------------------------------------------------ tres longue queue : elle descend, traine au sol puis se dresse
    prev, z0, y0 = c, 18, 52
    queues = [(16, 16, 15, 30), (16, 14.5, 13.5, 25), (16, 13, 12, 15), (16, 11.5, 10.5, -30), (15, 10, 9, -32),
              (15, 8.5, 7.5, -8), (14, 7, 6.5, -12), (14, 6, 5.5, -34), (13, 5, 4.5, -48), (12, 4, 3.6, -56)]
    for i, (L, w, hh, rx) in enumerate(queues):
        n = 'queue%d' % (i + 1)
        m.bone(n, prev, [0, y0, z0], [rx, 0, 0])
        troncon(m, n, y0, z0 - 1, z0 + L + 1, w, hh, 0.88, 'ecaille_clair')
        m.cube(n, [-w / 2 + 1.5, y0 - hh / 2 - 0.6, z0], [w - 3, 1.5, L * 0.92], 'ventre')
        # dorsale : une nageoire continue tout le long de la queue
        haut = max(5, 15 - i * 1.0)
        for k in range(0, L, 3):
            plume(m, n, [0, y0 + hh / 2 - 0.8, z0 + k], 0, 58, haut, 3.6, roll=90, mat='nageoire')
        for s in (1, -1):
            m.mirror_group('q%d' % i)
            # piquants rouges sur les flancs
            m.horn(n, P(s, w / 2 - 1, y0 + hh * 0.15, z0 + L * 0.5), [s * 1, 0.25, 0.7], max(3, 9 - i * 0.6), max(1.4, 3 - i * 0.15), 'griffe', parts=2)
            # collerettes : eventails de nageoires autour de la queue
            if i in (1, 5, 8):
                g = 1.0 if i == 1 else 0.8 if i == 5 else 0.6
                for yaw, pitch in ((55, 30), (80, 12), (105, -6), (130, -20)):
                    plume(m, n, P(s, w / 2 - 1.5, y0, z0 + 2), s * yaw, pitch, 18 * g, 8 * g, roll=s * -20, mat='nageoire')
            m.mirror_group(None)
        prev, z0 = n, z0 + L
    q = prev
    # pointe en fer de lance : lame centrale et deux crochets
    m.horn(q, [0, y0, z0 - 1], [0, 0, 1], 10, 4, 'corne', bend=(0, 0.1, 0), parts=3)
    for s in (1, -1):
        m.mirror_group('lance')
        plume(m, q, P(s, 1, y0, z0 - 8), s * 40, 0, 18, 9, mat='nageoire')
        plume(m, q, P(s, 1, y0, z0 - 6), s * 15, 20, 20, 8, mat='nageoire')
        m.mirror_group(None)

    if selle_visible:
        m.bone('selle', c, [0, 68, -14])
        b = 'selle'
        m.cube(b, [-9, 67.6, -22], [18, 0.8, 20], 'tissu_selle')
        m.cube(b, [-7, 68.4, -20], [14, 2.5, 15], 'cuir_selle')
        m.cube(b, [-6, 70.9, -6], [12, 4.5, 2], 'cuir_selle')
        m.cube(b, [-6, 75.4, -6], [12, 1, 2.4], 'or_selle')
        m.cube(b, [-1.5, 70.9, -21], [3, 4, 2], 'or_selle')
        for s in (1, -1):
            m.mirror_group('selle')
            box(m, b, s, 10.6, 52, -16, 0.6, 15, 3, 'cuir_selle')
            box(m, b, s, 10.2, 50, -17, 1.6, 2, 5, 'or_selle')
            m.mirror_group(None)
    elargir(m, ['corps', 'selle'] + ['queue%d' % i for i in range(1, 11)], LARGEUR)
    return arrondir(m)


if __name__ == '__main__':
    mod = build()
    print(len(mod.bones), 'os', sum(len(x.cubes) for x in mod.bones), 'cubes')
