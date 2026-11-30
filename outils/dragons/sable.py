"""Le Dragon de Sable : seigneur des deserts, sans pattes, porte par quatre ailes.

Corps de serpent ailé : poitrail cuirasse, cou dresse, tete couronnee de cornes (deux grandes cornes
balayees, une couronne d'epines, une corne sur le nez), deux paires d'ailes (la grande devant, la petite derriere),
et une tres longue queue qui traine au sol puis se dresse, terminee par une pointe en fer de lance.
Bronze noirci et or terni, membranes ambre veinees d'or.
"""
import commun  # noqa: F401
import matieres
from geo import Model
from dragon import box, P, scale_bones
from formes import arrondir, troncon, cote, membrane, scallop, norm

NOM = 'dragon_sable'
CY = 60   # hauteur de l'axe du cou et de la tete


def aile(m, c, pre, s, ex, ey, ez, k):
    """Une aile (k = taille relative) : bras, avant-bras et trois doigts, membrane entre eux.
    Renvoie le contour de la membrane (cote gauche)."""
    a1, a2 = pre + '1_' + cote(s), pre + '2_' + cote(s)
    m.bone(a1, c, P(s, ex, ey, ez), [0, 0, 0])
    xc = ex + 30 * k
    xp = xc + 28 * k
    m.bone(a2, a1, P(s, xc, ey, ez), [0, 0, 0])
    m.mirror_group(pre)
    box(m, a1, s, ex, ey - 3, ez - 3, xc - ex + 1, 6, 6, 'ecaille')
    box(m, a1, s, ex + 2, ey - 3.5, ez - 3.5, 12 * k, 7, 7, 'ecaille_clair')
    m.horn(a1, P(s, xc - 1, ey + 2, ez + 1), [s * 0.5, 0.5, 1], 10 * k, 3, 'corne', parts=3)
    box(m, a2, s, xc - 1, ey - 2.5, ez - 2.5, xp - xc + 2, 5, 5, 'ecaille')
    m.horn(a2, P(s, xp, ey + 1, ez - 2), [s * 0.4, 0.3, -1], 12 * k, 3, 'griffe', bend=(0, -0.08, 0), parts=3)
    tips = []
    for j, (d, L) in enumerate((([1, 0, -0.12], 40), ([0.72, 0, 0.7], 44), ([0.25, 0, 1], 38))):
        dd = norm(d)
        _, end = m.segment(a2, P(s, xp, ey, ez), [s * dd[0], 0, dd[2]], L * k, 3 - j * 0.4, 3 - j * 0.4, 'ecaille')
        m.horn(a2, end, [s * dd[0], 0, dd[2]], 6 * k, 2, 'griffe', parts=2)
        tips.append((s * end[0], end[2]))
    m.mirror_group(None)
    return a1, a2, xc, xp, tips


def build(selle_visible=True):
    matieres.palette('sable')
    matieres.BRAISE[0] = 0.08
    matieres.PLAQUES_LUMINEUSES[0] = False
    matieres.LUEUR_PLUMES[0] = 0.0
    matieres.HAUTEUR[:] = [0.0, 80.0]
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])

    # ------------------------------------------------------------------ poitrail (il se tient dresse, sans pattes)
    m.bone('corps', 'root', [0, 56, 0])
    c = 'corps'
    m.cube(c, [-11, 46, -22], [22, 21, 16], 'ecaille_clair')
    m.cube(c, [-10, 45, -7], [20, 19, 16], 'ecaille_clair')
    m.cube(c, [-8.5, 44, 8], [17, 16, 12], 'ecaille_clair')
    m.cube(c, [-8, 44.5, -22], [16, 2, 40], 'ventre')
    m.cube(c, [-8, 50, -24], [16, 14, 3], 'ventre')
    m.cube(c, [-7, 66, -20], [14, 2, 34], 'ecaille')
    for s in (1, -1):
        m.mirror_group('flancs')
        box(m, c, s, 8.5, 52, -20, 4, 13, 14, 'ecaille')
        box(m, c, s, 8, 50, -4, 4, 12, 14, 'ecaille')
        m.mirror_group(None)
    # epines dorsales derriere la selle
    for k, z in enumerate((2, 8, 14)):
        m.horn(c, [0, 66, z], [0, 1, 0.7], 9 - k, 3.6, 'corne', bend=(0, -0.05, 0.08), parts=3)

    # ------------------------------------------------------------------ quatre ailes
    contours = {}
    for s in (1, -1):
        contours['ailA', s] = aile(m, c, 'ailA', s, 9, 64, -14, 1.5)
        contours['ailB', s] = aile(m, c, 'ailB', s, 8, 61, 4, 1.05)
    matieres.VEINES[:] = []
    for pre, (ex, ey, ez) in (('ailA', (9, 64, -14)), ('ailB', (8, 61, 4))):
        a1, a2, xc, xp, tips = contours[pre, 1]
        for t in tips:
            matieres.VEINES.append((xp, ez, t[0], t[1], 0.45))
        matieres.VEINES.append((xc, ez, (xc + tips[2][0]) / 2, tips[2][1] * 0.8 + ez * 0.2, 0.25))
        poly = [(ex, ez - 2), (xc, ez - 3), (xp, ez - 2.5), tips[0], scallop(tips[0], tips[1], (xp, ez), 0.25), tips[1],
                scallop(tips[1], tips[2], (xp, ez), 0.25), tips[2], (xc - 4, ez + 22 * (xc - ex) / 30), (ex + 1, ez + 10)]
        for s in (1, -1):
            a1s, a2s = pre + '1_' + cote(s), pre + '2_' + cote(s)
            membrane(m, s, poly, [(a1s, ex, xc), (a2s, xc, xp + 90)], ey - 0.4, groupe='mb' + pre)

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
        # grandes cornes balayees qui remontent, puis seconde paire en dessous
        m.horn(h, P(s, 6.5, CY + 8, z0 - 6), [s * 0.36, 0.5, 1], 50, 7.5, 'corne', bend=(s * 0.02, 0.08, -0.04), parts=8)
        m.horn(h, P(s, 8.5, CY + 1, z0 - 6), [s * 0.8, -0.1, 1], 28, 5, 'corne', bend=(s * -0.04, 0.06, 0.03), parts=5)
        # couronne d'epines sur le crane et collerette des joues
        for j in range(4):
            m.horn(h, P(s, 4 + j * 0.8, CY + 9, z0 - 16 + j * 4), [s * 0.4, 1, 0.5], 9 - j, 2.8, 'corne', parts=2)
        for j in range(3):
            m.horn(h, P(s, 8.5, CY - 3 - j * 2.5, z0 - 10 + j * 3), [s * 0.8, -0.2 - j * 0.15, 0.8], 13 - j * 2, 3, 'corne', parts=3)
        for j in range(6):
            box(m, h, s, 4, CY - 6.5 - (2.6 if j in (1, 2) else 1.6), z0 - 39 + j * 3.2, 1.1, 2.6 if j in (1, 2) else 1.6, 1.1, 'dent')
        m.mirror_group(None)
    m.horn(h, [0, CY + 5, z0 - 37], [0, 1, -0.15], 12, 4.5, 'corne', bend=(0, -0.04, 0.08), parts=4)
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
              (15, 8.5, 7.5, -8), (14, 7, 6.5, 0), (14, 6, 5.5, -10), (13, 5, 4.5, -20), (12, 4, 3.6, -20)]
    for i, (L, w, hh, rx) in enumerate(queues):
        n = 'queue%d' % (i + 1)
        m.bone(n, prev, [0, y0, z0], [rx, 0, 0])
        troncon(m, n, y0, z0 - 1, z0 + L + 1, w, hh, 0.88, 'ecaille_clair')
        m.cube(n, [-w / 2 + 1.5, y0 - hh / 2 - 0.6, z0], [w - 3, 1.5, L * 0.92], 'ventre')
        if i % 2 == 0:
            m.horn(n, [0, y0 + hh / 2 - 0.5, z0 + L / 2], [0, 1, 0.8], max(3, 8 - i * 0.6), max(1.6, 3.2 - i * 0.18), 'corne', parts=2)
        prev, z0 = n, z0 + L
    q = prev
    # pointe en fer de lance : lame centrale et deux crochets
    m.horn(q, [0, y0, z0 - 1], [0, 0, 1], 18, 6, 'corne', parts=5)
    for s in (1, -1):
        m.mirror_group('lance')
        m.horn(q, P(s, 1.5, y0, z0 - 2), [s * 1, 0, -0.5], 10, 3.4, 'corne', bend=(0, 0, 0.12), parts=3)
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
    return arrondir(m)


if __name__ == '__main__':
    mod = build()
    print(len(mod.bones), 'os', sum(len(x.cubes) for x in mod.bones), 'cubes')
