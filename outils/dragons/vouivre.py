"""La Vouivre : serpent aile des legendes, sans aucune patte.

Long corps de serpent qui ondule au sol, avant du corps dresse comme un cobra, deux grandes ailes de chauve-souris,
capuchon de cobra fait de membranes, tete de vipere aux crochets venimeux, deux cornes balayees,
et au front l'escarboucle : la gemme rouge qui lui sert d'oeil selon les legendes.
Ecailles noires a reflets violets, membranes pourpres veinees de venin vert.
"""
import commun  # noqa: F401
import matieres
from geo import Model
from dragon import box, P, scale_bones
from formes import arrondir, troncon, cote, membrane, scallop, plume
import sable

NOM = 'dragon_vouivre'
QUEUE = 12


def build(selle_visible=True):
    matieres.palette('vouivre')
    matieres.BRAISE[0] = 0.06
    matieres.PLAQUES_LUMINEUSES[0] = False
    matieres.LUEUR_PLUMES[0] = 0.0
    matieres.HAUTEUR[:] = [0.0, 70.0]
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])

    # ------------------------------------------------------------------ poitrail (porte les ailes), pose au sol
    m.bone('corps', 'root', [0, 14, 0])
    c = 'corps'
    troncon(m, c, 15, -20, 14, 22, 21, 0.9, 'ecaille_clair', n=3)
    m.cube(c, [-7.5, 4.2, -20], [15, 1.6, 34], 'ventre')
    m.cube(c, [-6, 25, -18], [12, 1.5, 30], 'ecaille')
    for k, z in enumerate((-2, 4, 10)):
        m.horn(c, [0, 25.5, z], [0, 1, 0.8], 7 - k, 2.8, 'corne', parts=2)

    # ------------------------------------------------------------------ deux grandes ailes (reprises du Dragon de Sable, plus grandes)
    matieres.VEINES[:] = []
    ex, ey, ez = 9, 22, -12
    for s in (1, -1):
        a1, a2, xc, xp, tips = sable.aile(m, c, 'aile', s, ex, ey, ez, 1.9)
    matieres.VEINES[:] = [(abs(xp), ez, abs(t[0]), t[1], 0.5) for t in tips]
    matieres.VEINES.append((xc, ez, xc - 6, ez + 30, 0.3))
    t0, t1, t2 = [(abs(t[0]), t[1]) for t in tips]
    poly = [(ex, ez - 2), (xc, ez - 3), (abs(xp), ez - 2.5), t0, scallop(t0, t1, (abs(xp), ez), 0.25), t1,
            scallop(t1, t2, (abs(xp), ez), 0.25), t2, (xc - 6, ez + 40), (ex + 1, ez + 22)]
    for s in (1, -1):
        membrane(m, s, poly, [('aile1_' + cote(s), ex, xc), ('aile2_' + cote(s), xc, abs(xp) + 120)], ey - 0.4, groupe='mbaile')

    # ------------------------------------------------------------------ cou de cobra dresse, capuchon
    prev, pz, cy = c, -20, 16
    cous = [('cou1', 62, 19, 18), ('cou2', 22, 16.5, 15), ('cou3', -18, 14.5, 13)]
    for k, (n, rx, w, hh) in enumerate(cous):
        m.bone(n, prev, [0, cy, pz], [rx, 0, 0])
        L = 16
        troncon(m, n, cy, pz + 1, pz - L - 1, w, hh, 0.9, 'ecaille_clair')
        m.cube(n, [-w / 2 + 2.5, cy - hh / 2 - 0.8, pz - L + 1], [w - 5, 2, L - 1], 'ventre')
        prev, pz = n, pz - L
    # capuchon : membranes en eventail de chaque cote du haut du cou
    for s in (1, -1):
        m.mirror_group('capuchon')
        for j, (yaw, L) in enumerate(((70, 22), (88, 26), (106, 22), (124, 16))):
            plume(m, 'cou3', P(s, 4, cy + 1, -46 - j * 3.5), s * yaw, 4 - j * 2, L, 9, roll=s * -10, mat='nageoire')
        for j, (yaw, L) in enumerate(((62, 16), (84, 20), (104, 16))):
            plume(m, 'cou2', P(s, 5, cy + 1, -30 - j * 4), s * yaw, 2, L, 8, roll=s * -10, mat='nageoire')
        m.mirror_group(None)

    # ------------------------------------------------------------------ tete de vipere, escarboucle au front
    m.bone('tete', 'cou3', [0, cy, pz], [-66, 0, 0])
    h = 'tete'
    z0 = pz
    m.cube(h, [-9, cy - 6, z0 - 16], [18, 13, 18], 'ecaille_clair')          # crane large (vipere)
    m.cube(h, [-7.5, cy + 6.5, z0 - 15], [15, 2.5, 14], 'ecaille')
    m.cube(h, [-6.5, cy - 5.5, z0 - 30], [13, 9.5, 15], 'ecaille_clair')
    m.cube(h, [-5, cy - 5, z0 - 36], [10, 9, 7], 'ecaille_clair')
    m.cube(h, [-4.5, cy + 3.5, z0 - 34], [9, 2, 20], 'ecaille')
    m.cube(h, [-5.5, cy - 6, z0 - 35], [11, 1, 20], 'bouche')
    # l'escarboucle : gemme rouge enchassee dans une couronne d'os au milieu du front
    m.cube(h, [-3.2, cy + 3.5, z0 - 22], [6.4, 5.6, 6.4], 'masque')        # monte du museau, sans vide dessous
    m.cube(h, [-2.2, cy + 8.6, z0 - 21], [4.4, 2.6, 4.4], 'cristal')
    for s in (1, -1):
        m.mirror_group('tete')
        box(m, h, s, 5, cy + 3, z0 - 24, 5, 4, 11, 'ecaille', pivot=P(s, 7, cy + 5, z0 - 19), rotation=[-6, s * 12, s * -10])
        box(m, h, s, 8.2, cy + 0.5, z0 - 22, 0.8, 3, 5, 'ecaille_sombre')
        box(m, h, s, 8.5, cy + 1.2, z0 - 21.5, 0.6, 1.6, 4, 'oeil')
        m.horn(h, P(s, 6, cy + 7, z0 - 4), [s * 0.4, 0.35, 1], 34, 5.5, 'corne', bend=(s * 0.02, 0.07, -0.03), parts=7)
        m.horn(h, P(s, 8.5, cy + 1, z0 - 4), [s * 0.9, -0.1, 0.9], 16, 3.4, 'corne', parts=4)
        for j in range(3):
            m.horn(h, P(s, 9, cy - 3 - j * 2, z0 - 8 + j * 3), [s * 0.9, -0.3, 0.7], 9 - j * 2, 2.4, 'corne', parts=2)
        # crochets venimeux
        box(m, h, s, 3.6, cy - 12, z0 - 33, 1.3, 6, 1.3, 'dent')
        m.cube(h, [s * 4.25 - 0.4, cy - 12.6, z0 - 32.6], [0.8, 0.8, 0.8], 'magma')
        for j in range(5):
            box(m, h, s, 3.8, cy - 7.4, z0 - 29 + j * 3, 0.9, 1.4, 0.9, 'dent')
        m.mirror_group(None)
    m.bone('machoire', h, [0, cy - 4, z0 - 10], [0, 0, 0])
    j = 'machoire'
    m.cube(j, [-7, cy - 11, z0 - 36], [14, 6, 28], 'ecaille_clair')
    m.cube(j, [-6, cy - 11.5, z0 - 34], [12, 1.4, 24], 'ventre')
    m.cube(j, [-5.5, cy - 5.4, z0 - 35], [11, 0.5, 26], 'bouche')
    m.cube(j, [-1.2, cy - 5.2, z0 - 44], [2.4, 0.8, 20], 'langue')                     # langue fourchue qui sort
    for s in (1, -1):
        m.cube(j, [s * 1.6 - 0.6, cy - 5.2, z0 - 47], [1.2, 0.8, 4], 'langue', pivot=[s * 1, cy - 5, z0 - 44], rotation=[0, s * 20, 0])
    scale_bones(m, ('tete', 'machoire'), [0, cy, z0], 1.4)

    # ------------------------------------------------------------------ tres long corps de serpent (ondule au sol)
    prev, z0, y0 = c, 14, 13
    for i in range(QUEUE):
        n = 'queue%d' % (i + 1)
        t = i / (QUEUE - 1)
        L = 15 - t * 4
        w = 20 - t * 16
        hh = 18 - t * 14.5
        ry = (22, -30, -32, 0, 32, 30, -2, -30, -28, 6, 26, 20)[i]
        m.bone(n, prev, [0, y0 - (18 - hh) / 2 * 0, z0], [0, ry, 0])
        yc = 4 + hh / 2
        troncon(m, n, yc, z0 - 1, z0 + L + 1, w, hh, 0.9, 'ecaille_clair')
        m.cube(n, [-w / 2 + 1.5, 4.1, z0], [w - 3, 1.2, L * 0.92], 'ventre')
        if i % 2 == 0 and w > 6:
            for s in (1, -1):
                box(m, n, s, 1, yc + hh / 2 - 0.8, z0 + 2, 2, 1.6, L * 0.6, 'ecaille_sombre')
        prev, z0 = n, z0 + L
    q = prev
    # dard au bout de la queue
    m.horn(q, [0, 5.5, z0 - 1], [0, 0.2, 1], 14, 4, 'corne', bend=(0, 0.1, 0), parts=4)
    m.cube(q, [-0.6, 6, z0 + 6], [1.2, 1.2, 1.2], 'magma')

    if selle_visible:
        m.bone('selle', c, [0, 26, -10])
        b = 'selle'
        m.cube(b, [-9, 25.6, -18], [18, 0.8, 18], 'tissu_selle')
        m.cube(b, [-7, 26.4, -16], [14, 2.5, 13], 'cuir_selle')
        m.cube(b, [-6, 28.9, -5], [12, 4, 2], 'cuir_selle')
        m.cube(b, [-6, 32.9, -5], [12, 1, 2.4], 'or_selle')
        m.cube(b, [-1.5, 28.9, -17], [3, 3.5, 2], 'or_selle')
        for s in (1, -1):
            m.mirror_group('selle')
            box(m, b, s, 10.6, 12, -13, 0.6, 14, 3, 'cuir_selle')
            box(m, b, s, 10.2, 10, -14, 1.6, 2, 5, 'or_selle')
            m.mirror_group(None)
    return arrondir(m)


if __name__ == '__main__':
    mod = build()
    print(len(mod.bones), 'os', sum(len(x.cubes) for x in mod.bones), 'cubes')
