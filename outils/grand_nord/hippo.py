"""Hippo des sables (version 2, retour du 21 decembre : un gros monstre, formes anguleuses, hard fantasy).
Predateur colossal qui attend enfoui dans le sable : seuls ses yeux sur tiges et ses narines depassent.
Corps en blocs massifs, cuirasse de plaques osseuses sur le dos et les flancs, enorme gueule carree a
defenses, pattes en piliers.  Unites : pixels, sol a y = 0, l'avant vers -Z ; tout est agrandi a la fin."""
import nord  # noqa: F401
from geo import Model
from dragon import box, P, scale_bones
from formes import chanfrein, lame
from base import cote

K = 1.9   # taille finale (le modele est dessine a l'echelle d'un gros boeuf puis agrandi)


def pilier(m, parent, nom, s, x, y, z, l, p, avant):
    """Patte en pilier : cuisse carree, genou, pied large a quatre ongles."""
    h1, h2, h3 = nom + '_' + cote(s), ('avpatte_' if avant else 'tibia_') + cote(s), ('main_' if avant else 'pied_') + cote(s)
    m.bone(h1, parent, P(s, x, y, z))
    box(m, h1, s, x - l / 2, y * 0.45, z - p / 2, l, y * 0.55 + 2, p, 'g_peau')
    box(m, h1, s, x + l / 2 - 0.4, y * 0.55, z - p / 2 + 0.6, 0.8, y * 0.35, p - 1.2, 'f_fur_dark')      # plaque de genou
    m.bone(h2, h1, P(s, x, y * 0.45, z))
    box(m, h2, s, x - l * 0.42, 2.4, z - p * 0.42, l * 0.84, y * 0.45 - 2.0, p * 0.84, 'g_peau')
    m.bone(h3, h2, P(s, x, 2.4, z))
    box(m, h3, s, x - l * 0.55, 0, z - p * 0.62, l * 1.1, 2.6, p * 1.15, 'f_fur_dark')
    for k in range(4):
        dx = (k - 1.5) * l * 0.26
        box(m, h3, s, x + dx - 0.6, 0, z - p * 0.62 - 1.0, 1.2, 1.4, 1.2, 'f_claw')


def build():
    m = Model('hippodesable')
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 10, 0])
    c = 'corps'
    # tronc : trois gros blocs (poitrail, ventre, croupe), le dos en pente vers l'arriere
    m.cube(c, [-9.5, 6.0, -14.0], [19, 15, 11], 'g_peau')
    m.cube(c, [-10.0, 5.0, -3.5], [20, 15.5, 11], 'g_peau')
    m.cube(c, [-9.0, 6.0, 7.0], [18, 13.5, 8], 'g_peau')
    m.cube(c, [-8.0, 4.4, -12.0], [16, 2.0, 24], 'f_fur_light')                          # ventre
    # cuirasse : plaques osseuses anguleuses en rangees sur le dos
    for r in range(3):
        for k in range(5):
            x = (r - 1) * 5.6
            y = 20.6 - abs(r - 1) * 1.0 - k * 0.35
            z = -12.0 + k * 5.4
            m.cube(c, [x - 2.4, y, z], [4.8, 1.6, 4.6], 'f_fur_dark', pivot=[x, y, z + 2.3], rotation=[-8, 0, (r - 1) * -14])
            if r == 1:
                lame(m, c, [x, y + 1.4, z + 2.3], 2.6, 3.4 - (k % 2), 1.6, 'f_claw', rot=(-25, 0, 0))   # pointe dorsale
    for s in (1, -1):                                                                          # plaques des flancs
        for k in range(4):
            box(m, c, s, 9.8, 12.0 + (k % 2) * 1.5, -11.0 + k * 6.0, 1.0, 4.5, 5.0, 'f_fur_dark',
                pivot=P(s, 10.3, 14.0, -8.5 + k * 6.0), rotation=[0, 0, s * -8])
    for k in range(7):                                                                         # sable colle sur le dos
        m.cube(c, [-6.0 + (k % 3) * 4.0, 21.8 - (k % 2) * 0.4, -10.0 + k * 3.4], [3.0, 0.8, 2.6], 'g_sable')
    # cou court et tete enorme, carree
    m.bone('cou', c, [0, 14.0, -14.0])
    m.cube('cou', [-8.0, 7.0, -18.0], [16, 13, 5], 'g_peau')
    m.bone('tete', 'cou', [0, 14.0, -18.0])
    h = 'tete'
    m.cube(h, [-8.5, 11.0, -28.0], [17, 8, 11], 'g_peau')                                  # crane plat
    m.cube(h, [-9.5, 9.6, -36.0], [19, 7, 8.4], 'g_peau')                                  # museau en pelle
    m.cube(h, [-6.0, 18.6, -27.0], [12, 1.6, 9], 'f_fur_dark')                             # plaque frontale
    for k in range(3):
        lame(m, h, [(k - 1) * 3.6, 20.0, -24.0 + k * 0.4], 2.4, 3.0, 1.4, 'f_claw', rot=(-35, 0, (k - 1) * -14))
    for s in (1, -1):
        # yeux sur tiges qui depassent du sable, paupiere cornee
        o = 'oeil_' + cote(s)
        px, py, pz = P(s, 4.6, 19.0, -23.0)
        m.bone(o, h, [px, py, pz], [8, 0, s * -10])
        m.cube(o, [px - 1.0, py, pz - 1.0], [2.0, 5.5, 2.0], 'g_peau')
        m.cube(o, [px - 1.8, py + 5.0, pz - 1.8], [3.6, 3.2, 3.6], 'f_fur_light')
        m.cube(o, [px - 1.0, py + 5.8, pz - 2.0], [2.0, 1.8, 0.4], 'f_eye')
        m.cube(o, [px - 2.0, py + 7.6, pz - 2.0], [4.0, 1.0, 4.0], 'f_fur_dark')
        # narines en bosses sur le museau
        box(m, h, s, 1.6, 16.4, -35.0, 3.0, 1.6, 3.0, 'g_peau')
        box(m, h, s, 2.2, 17.8, -34.2, 1.8, 0.3, 1.6, 'f_nose')
        oo = 'oreille_' + cote(s)
        qx, qy, qz = P(s, 7.6, 18.6, -19.5)
        m.bone(oo, h, [qx, qy, qz], [0, 0, s * -30])
        m.cube(oo, [qx - 1.0, qy - 0.2, qz - 0.4], [2.0, 2.6, 0.8], 'c_ear')
        # defenses du haut, longues et anguleuses
        m.horn(h, P(s, 7.6, 10.0, -35.0), [s * 0.1, -1, -0.15], 5.0, 2.0, 'f_claw', parts=2)
        box(m, h, s, 9.4, 11.0, -33.0, 0.8, 4.0, 6.0, 'f_fur_dark')                       # joue cuirassee
    # gueule : machoire enorme, dents en rangee, grandes defenses du bas
    m.bone('machoire', h, [0, 10.6, -20.0])
    j = 'machoire'
    m.cube(j, [-9.0, 4.4, -36.0], [18, 6.0, 16], 'g_peau')
    m.cube(j, [-8.0, 10.2, -35.0], [16, 0.6, 14], 'g_gueule')
    for k in range(7):
        m.horn(j, [-6.6 + k * 2.2, 10.4, -35.0], [0, 1, 0.05], 2.0, 1.0, 'f_claw', parts=1)
    for s in (1, -1):
        m.horn(j, P(s, 7.6, 9.4, -34.0), [s * 0.25, 1, -0.25], 9.0, 2.8, 'f_claw', bend=(0, 0, 0.12), parts=3)
    m.cube(h, [-8.0, 9.4, -35.4], [16, 0.6, 13], 'g_gueule')
    pilier(m, 'corps', 'epaule', 1, 6.6, 12.0, -9.0, 5.6, 5.6, True)
    pilier(m, 'corps', 'epaule', -1, 6.6, 12.0, -9.0, 5.6, 5.6, True)
    pilier(m, 'corps', 'cuisse', 1, 6.6, 12.0, 9.0, 5.6, 5.6, False)
    pilier(m, 'corps', 'cuisse', -1, 6.6, 12.0, 9.0, 5.6, 5.6, False)
    # queue courte et plate, a pointes
    m.bone('queue1', c, [0, 15.0, 15.0])
    m.cube('queue1', [-2.0, 11.0, 14.6], [4, 4, 5], 'g_peau', pivot=[0, 15, 15], rotation=[20, 0, 0])
    m.bone('queue2', 'queue1', [0, 11.0, 19.0])
    m.cube('queue2', [-1.4, 8.4, 18.6], [2.8, 3, 4], 'f_fur_dark', pivot=[0, 11, 19], rotation=[30, 0, 0])
    scale_bones(m, [b.name for b in m.bones], [0, 0, 0], K)
    m.by_name['root'].pivot = [0, 0, 0]
    chanfrein(m, seuil=2.0, frac=0.1, maxi=0.8, sauf=('f_eye', 'f_nose', 'c_ear', 'g_gueule', 'g_sable', 'f_claw'))
    return m
