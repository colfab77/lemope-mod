"""Serpent-dragon a plumes, dans l'esprit du Quetzalcoatl : corps d'emeraude en vol, deux grandes ailes d'ara,
masque de jade a degres, coiffe de plumes en soleil et longue traine de quetzal."""
import matieres_serpents as mat
from geo import Model
from dragon import box, P
import formes_serpents as F

NOM = 'serpent_plumes'
PAL = {
    'dos': ('ecaille', (18, 128, 92), (6, 62, 58), (84, 220, 140)),
    'dos2': ('ecaille', (198, 34, 38), (104, 12, 26), (255, 104, 70)),
    'flanc': ('ecaille', (14, 98, 100), (6, 48, 60), (52, 178, 160)),
    'ventre': ('ventre', (240, 190, 70), (166, 92, 26), (255, 232, 146)),
    'jade': ('plaque', (70, 186, 142), (18, 84, 74), (180, 246, 204)),
    'or': ('metal', (236, 180, 50), (146, 88, 20), (255, 238, 150)),
    'corne': ('corne', (40, 32, 44), (18, 14, 22), (232, 190, 90)),
    'p_vert': ('plume', (22, 150, 92), (8, 86, 66), (110, 232, 140)),
    'p_bleu': ('plume', (22, 92, 190), (12, 46, 116), (80, 176, 246)),
    'p_turq': ('plume', (24, 174, 178), (10, 104, 122), (130, 244, 230)),
    'p_rouge': ('plume', (208, 32, 36), (124, 12, 26), (255, 104, 70)),
    'p_or': ('plume', (246, 178, 42), (190, 104, 20), (255, 232, 130)),
    'p_nuit': ('plume', (26, 28, 58), (12, 12, 32), (70, 84, 150)),
    'oeil': ('lueur', (255, 214, 60), (255, 150, 20), (255, 246, 170)),
    'joyau': ('lueur', (60, 240, 200), (20, 150, 140), (190, 255, 236)),
    'creux': ('uni', (14, 16, 24)), 'bouche': ('uni', (140, 26, 44)), 'langue': ('uni', (214, 50, 80)),
    'dent': ('uni', (246, 238, 214)),
}


def build():
    mat.palette(PAL)
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    y0 = 40
    m.bone('corps', 'root', [0, y0, 0])
    segs = [(14, 0, -6), (14, 8, -20), (14, 24, -34), (14, 44, -40), (14, 58, -30), (13, 50, -10), (13, 24, 8), (12, -10, 14), (12, -38, 8), (12, -48, -8),
            (11, -34, -22), (11, -8, -26)]
    larg = [19, 19, 18.5, 18, 17, 16, 15, 14, 12.8, 11.4, 10, 8.6]
    q, fin = F.chaine(m, 'corps', F.ID, 'queue', y0, 0, 1, segs, (0, y0, 0))
    for i, (os, za, zb, _, _) in enumerate(q):
        w = larg[i]
        F.anneau(m, os, y0, za, zb, w, w * 0.92, dos='dos2' if i % 4 == 2 else 'dos', tuiles=2)
        # crete de plumes qui diminue le long du dos
        for k in range(2):
            z = za + 2 + k * 7
            F.penne(m, os, [0, y0 + w * 0.42, z], [0, 1, 0.95], 17 - i * 0.7, 3.4, *(('p_rouge', 'p_or') if (i + k) % 2 else ('p_turq', 'p_bleu')), roulis=90)
        # petites pennes couchees sur les flancs
        for s in (1, -1):
            m.mirror_group('flanc%d' % i)
            F.penne(m, os, P(s, w * 0.46, y0 + w * 0.12, za + 3), [s * 0.5, 0.05, 1], 13, 4, 'p_vert', 'p_or', roulis=s * 70)
            m.mirror_group(None)
        if i in (4, 8):
            m.cube(os, [-w * 0.56, y0 - w * 0.52, za + 4], [w * 1.12, w * 1.02, 4], 'or')
            for s in (1, -1):
                box(m, os, s, w * 0.53, y0 - 2, za + 3.6, 1.4, 4, 4.8, 'joyau')
    # traine : longues plumes de quetzal
    b, _, z, _ = fin
    m.bone('traine', b, [0, y0, z], [-6, 0, 0])
    m.cube('traine', [-5, y0 - 5, z - 3], [10, 10, 5], 'or')
    for s in (1, -1):
        m.mirror_group('traine')
        for k, (a, up, L) in enumerate(((0.10, 0.1, 74), (0.3, 0.16, 62), (0.52, 0.06, 50), (0.8, 0.2, 36))):
            F.penne(m, 'traine', P(s, 1.5 + k * 0.6, y0 - k * 0.5, z), [s * a, up, 1], L, 6.4 - k * 0.5, 'p_vert' if k % 2 == 0 else 'p_turq', 'p_bleu' if k % 2 == 0 else 'p_rouge', bout=0.22)
        for k in range(3):
            F.penne(m, 'traine', P(s, 3, y0 + 2 - k * 2, z), [s * (0.7 + 0.35 * k), 0.5 - 0.5 * k, 1], 20, 4.6, 'p_rouge', 'p_or', roulis=s * 40)
        m.mirror_group(None)

    # ailes accrochees au premier anneau du cou
    cs = [(14, 0, 8), (13, 0, 24), (13, -4, 42), (12, -4, 50), (12, 0, 40), (10, 0, 20)]
    cl = [20, 19, 17.5, 16, 15, 14.5]
    c, fin = F.chaine(m, 'corps', F.ID, 'cou', y0, 0, -1, cs, (0, y0, 0))
    for i, (os, za, zb, _, _) in enumerate(c):
        w = cl[i]
        F.anneau(m, os, y0, za, zb, w, w * 0.94, dos='dos2' if i % 4 == 2 else 'dos', tuiles=2)
        for k in range(2):
            F.penne(m, os, [0, y0 + w * 0.42, zb + 2 + k * 6], [0, 1, 0.95], 17, 3.4, *(('p_rouge', 'p_or') if (i + k) % 2 else ('p_turq', 'p_bleu')), roulis=90)
    F.aile(m, 'cou1', 'aile', (6, y0 + 3, -8), 1.2, [('p_bleu', 'p_nuit'), ('p_or', 'p_vert'), ('p_rouge', 'p_or')],
           [(20, 12, 44), (0, -10, -16), (0, -8, -14)], os_mat='dos2')
    # plastron de jade
    m.cube('cou2', [-8, y0 - 11.4, -26], [16, 2.6, 10], 'jade')
    m.cube('cou2', [-5, y0 - 12.8, -25], [10, 2.4, 8], 'or')
    m.cube('cou2', [-2.4, y0 - 13.8, -23.4], [4.8, 2.4, 4.8], 'joyau')

    b, _, z, _ = fin
    y = y0 + 1
    t, g = F.tete(m, b, y, z + 2, 21, 18, 34, gueule=24, incl=-26, crocs=8, joue=11, nez=0.46)
    # coiffe en soleil derriere le crane : trois rangs
    n = 13
    F.eventail(m, t, [0, y + 2, z + 3], n, -128, 128, 40, 6.2, [('p_vert', 'p_bleu'), ('p_turq', 'p_rouge')], recul=0.62, forme=lambda u: 1.0 - 0.42 * abs(2 * u - 1))
    F.eventail(m, t, [0, y + 2, z + 0.5], n - 2, -118, 118, 27, 5.4, [('p_or', 'p_rouge'), ('p_rouge', 'p_or')], recul=0.5, forme=lambda u: 1.0 - 0.3 * abs(2 * u - 1))
    F.eventail(m, t, [0, y + 2, z - 2], n - 4, -105, 105, 16, 4.6, [('p_nuit', 'p_turq')], recul=0.42)
    # masque de jade a degres
    m.cube(t, [-6, y + 7.4, z - 30], [12, 2.4, 10], 'jade', pivot=[0, y + 8, z - 10], rotation=[-9, 0, 0])
    m.cube(t, [-4.4, y + 9.4, z - 28], [8.8, 2.4, 7], 'jade', pivot=[0, y + 8, z - 10], rotation=[-9, 0, 0])
    m.cube(t, [-2.8, y + 11.4, z - 26.5], [5.6, 2.2, 4], 'or', pivot=[0, y + 8, z - 10], rotation=[-9, 0, 0])
    m.cube(t, [-7.4, y + 9, z - 13], [14.8, 3, 9], 'jade')
    m.cube(t, [-5, y + 11.6, z - 11.5], [10, 3, 7], 'or')
    m.cube(t, [-2.2, y + 12, z - 12.4], [4.4, 4.4, 4], 'joyau')
    for s in (1, -1):
        m.mirror_group('masque')
        m.horn(t, P(s, 6, y + 9, z - 8), [s * 0.45, 0.65, 1], 25, 4.6, 'corne', bend=(s * 0.05, 0.12, -0.06), parts=5)
        # disques d'oreille et pendants
        box(m, t, s, 11.4, y - 4, z - 6, 2.6, 7, 7, 'or')
        box(m, t, s, 13.4, y - 2.4, z - 4.4, 1.4, 3.8, 3.8, 'joyau')
        F.penne(m, t, P(s, 12.8, y - 3, z - 2), [s * 0.2, -1, 0.35], 17, 4, 'p_rouge', 'p_or', roulis=0)
        m.mirror_group(None)
    # barbe de plumes sous la machoire
    for k in range(-1, 2):
        F.penne(m, g, [k * 3.2, y - 7.6, z - 20 + abs(k) * 4], [k * 0.2, -1, 0.7], 13 - abs(k) * 3, 3.2, 'p_turq', 'p_or')
    return m
