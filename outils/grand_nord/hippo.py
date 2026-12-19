"""Hippo des sables : predateur qui attend enfoui dans le sable ; seuls ses yeux sur tiges et ses
narines depassent.  Corps de tonneau, peau epaisse couleur sable, enorme gueule a defenses."""
import nord  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame, fuseau, ovoide
from base import cote, pattes_avant, pattes_arriere


def build():
    m = Model('hippodesable')
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 10, 0])
    c = 'corps'
    ovoide(m, c, [0, 12.0, -13.0], [0, 12.0, 13.0], 9.0, 'g_peau', n=6, ep=0.95, oeuf=0.1, bouts=0.62)
    ovoide(m, c, [0, 7.0, -10.0], [0, 7.4, 9.0], 6.0, 'f_fur_light', n=3, ep=0.7, bouts=0.7)        # ventre
    for k in range(6):                                                                              # sable colle sur le dos
        m.cube(c, [-4.0 + (k % 3) * 2.6, 19.4 - (k % 2) * 0.4, -10.0 + k * 3.8], [3.4, 0.8, 3.0], 'g_sable')
    for k in range(4):                                                                              # plaques dorsales
        lame(m, c, [0, 20.0, -8.0 + k * 5.0], 3.6, 2.0, 1.4, 'f_fur_dark', rot=(-20, 0, 0))
    m.bone('cou', c, [0, 13.0, -13.0])
    ovoide(m, 'cou', [0, 13.0, -11.0], [0, 12.6, -17.0], 7.4, 'g_peau', n=2, ep=0.9, bouts=0.85)
    m.bone('tete', 'cou', [0, 13.0, -17.0])
    h = 'tete'
    # crane plat et large, museau en pelle
    m.cube(h, [-6.6, 11.0, -27.0], [13.2, 6.0, 11.0], 'g_peau')
    m.cube(h, [-7.4, 9.6, -33.0], [14.8, 6.0, 7.0], 'g_peau')
    m.cube(h, [-5.0, 16.6, -24.0], [10.0, 1.4, 7.0], 'f_fur_dark')
    for s in (1, -1):
        # yeux sur tiges qui depassent du sable
        o = 'oeil_' + cote(s)
        px, py, pz = P(s, 3.6, 17.0, -21.0)
        m.bone(o, h, [px, py, pz], [10, 0, s * -10])
        m.segment(o, [px, py, pz], [s * 0.15, 1, 0.1], 5.0, 1.6, 1.6, 'g_peau')
        m.cube(o, [px - 1.4, py + 4.6, pz - 1.4], [2.8, 2.8, 2.8], 'f_fur_light')
        m.cube(o, [px - 0.8, py + 5.2, pz - 1.6], [1.6, 1.6, 0.4], 'f_eye')
        m.cube(o, [px - 1.6, py + 6.8, pz - 1.6], [3.2, 0.8, 3.2], 'f_fur_dark')                  # paupiere
        # narines en bosses sur le dessus du museau
        box(m, h, s, 1.4, 15.6, -32.0, 2.4, 1.4, 2.4, 'g_peau')
        box(m, h, s, 1.9, 16.8, -31.4, 1.4, 0.3, 1.2, 'f_nose')
        # petites oreilles
        oo = 'oreille_' + cote(s)
        qx, qy, qz = P(s, 5.4, 17.0, -18.0)
        m.bone(oo, h, [qx, qy, qz], [0, 0, s * -30])
        m.cube(oo, [qx - 1.0, qy - 0.2, qz - 0.4], [2.0, 2.4, 0.8], 'c_ear')
        # defenses du haut
        m.horn(h, P(s, 5.2, 10.6, -31.6), [s * 0.1, -1, -0.1], 3.4, 1.4, 'f_claw', parts=2)
    # gueule : machoire enorme (ouverture a 80 degres), dents en rangee, defenses du bas
    m.bone('machoire', h, [0, 10.4, -20.0])
    j = 'machoire'
    m.cube(j, [-7.0, 5.4, -33.0], [14.0, 4.4, 13.0], 'g_peau')
    m.cube(j, [-6.0, 9.6, -32.0], [12.0, 0.6, 11.0], 'g_gueule')
    for k in range(5):
        m.horn(j, [-4.8 + k * 2.4, 9.8, -32.0], [0, 1, 0.05], 1.6, 0.8, 'f_claw', parts=1)
    for s in (1, -1):
        m.horn(j, P(s, 6.0, 9.4, -31.0), [s * 0.2, 1, -0.2], 6.0, 2.0, 'f_claw', bend=(0, 0, 0.1), parts=3)
    m.cube(h, [-6.0, 10.6, -32.4], [12.0, 0.6, 10.0], 'g_gueule')
    pattes_avant(m, 5.6, 10.0, -8.0, 3.2, sabot='f_fur_dark')
    pattes_arriere(m, 5.6, 10.0, 8.0, 3.2, sabot='f_fur_dark')
    m.bone('queue1', c, [0, 14.0, 13.0])
    fuseau(m, 'queue1', [0, 14.0, 13.0], [0, 11.0, 17.0], 2.4, 1.4, 'g_peau', n=2)
    m.bone('queue2', 'queue1', [0, 11.0, 17.0])
    lame(m, 'queue2', [0, 11.0, 16.8], 2.6, 2.4, 0.6, 'f_fur_dark', rot=(-130, 0, 0))
    chanfrein(m, seuil=1.6, frac=0.2, maxi=1.2, sauf=('f_eye', 'f_nose', 'c_ear', 'g_gueule', 'g_sable'))
    return m
