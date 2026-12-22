"""Le Lezard de guerre : le lezard a collerette des fennecs, achete par le peuple des lezards et harnache a sa facon.

Le corps est celui de outils/fennecs/lezard.py (memes os, donc memes animations), un peu plus grand et plus massif.
niveau 0 : nu ; 1 : selle tissee, bride et collier de turquoise ; 2 : harnais de guerre (or, plumes, obsidienne).
"""
import math
import chemins  # noqa: F401
import desert  # noqa: F401  (peint les ecailles et la collerette du lezard des fennecs)
import texture
import matieres_lezards as ML
import lezard as fennecs
from geo import Model
from dragon import box, P
from formes import chanfrein, lame
from homme_lezard import cote, plume, eventail, echelle

K = 1.25
SIEGE = (16.4 * K, 2.0 * K)      # hauteur et recul de l'assise
#          ecailles, dos, ventre, voile, rayons, oeil, robe du harnais
ROBES = {
    'jade': ((62, 140, 92), (24, 72, 62), (212, 210, 150), (232, 100, 40), (250, 206, 96), (255, 190, 40), 'emeraude'),
    'corail': ((192, 74, 54), (96, 28, 40), (242, 210, 164), (28, 150, 156), (236, 190, 84), (120, 255, 220), 'corail'),
    'quetzal': ((40, 118, 150), (18, 52, 92), (198, 216, 200), (30, 168, 104), (244, 184, 60), (255, 160, 50), 'lagune'),
    'obsidienne': ((66, 60, 80), (28, 24, 40), (150, 134, 136), (196, 36, 52), (255, 150, 60), (255, 80, 50), 'obsidienne'),
}


def robe(nom):
    r = ROBES[nom]
    ML.robe(r[6])
    desert.ETAT['braise'] = False
    texture.PAL.update(zip(('l_scale', 'l_scale_dark', 'l_belly', 'l_frill', 'l_frill_edge', 'l_eye'), r))


def rayon(s, ang):
    """Bout d'un rayon de la collerette et rotation d'une plume qui le prolonge (voir la collerette du modele des fennecs)."""
    a = math.radians(ang)
    L = 7.6 - abs(ang - 30) * 0.02
    d = [s * math.cos(a) * 0.4, math.sin(a) * 0.4, 1]
    n = math.sqrt(sum(x * x for x in d))
    p = [s * math.cos(a) * 4.0, 13.6 + math.sin(a) * 4.0, -14.4]
    return [p[i] + d[i] / n * L for i in range(3)], (math.degrees(math.atan2(1, 0.4)), 0, -s * (90 - ang))


def selle(m):
    m.bone('selle', 'corps', [0, 14.5, 2.0])
    b, z = 'selle', 2.0
    m.cube(b, [-5.6, 13.9, z - 5.2], [11.2, 1.0, 10.6], 'l_tissu')
    for s in (1, -1):
        lame(m, b, P(s, 5.4, 14.4, z), 10.2, 9.0, 0.5, 'l_tissu', rot=(180, 90, s * 30))
        box(m, b, s, 6.9, 5.4, z - 3.0, 0.7, 7.6, 1.0, 'l_cuir', pivot=P(s, 6.8, 13.0, z), rotation=[0, 0, s * -10])
        box(m, b, s, 7.6, 4.8, z - 3.4, 1.0, 1.0, 2.2, 'l_orp')
    m.cube(b, [-3.4, 14.8, z - 3.6], [6.8, 1.6, 7.4], 'l_cuir')
    lame(m, b, [0, 15.4, z + 3.8], 6.8, 5.4, 1.2, 'l_cuir', rot=(18, 0, 0))
    lame(m, b, [0, 19.6, z + 5.1], 7.4, 1.6, 1.6, 'l_orp', rot=(18, 0, 0))
    m.cube(b, [-2.4, 15.2, z - 5.0], [4.8, 2.8, 1.6], 'l_orp')
    m.cube(b, [-0.8, 17.4, z - 4.9], [1.6, 1.6, 1.2], 'l_turq', pivot=[0, 18.2, z - 4.3], rotation=[0, 0, 45])
    # bride et collier
    m.cube('tete', [-2.9, 12.9, -22.4], [5.8, 3.4, 1.0], 'l_orp')
    for s in (1, -1):
        m.polyline('cou', [P(s, 3.0, 14.4, -21.6), P(s, 4.6, 15.6, -14.0), P(s, 3.0, 17.4, -4.6)], 0.4, 0.4, 'l_cuir')
    m.cube('cou', [-4.9, 8.6, -11.6], [9.8, 8.4, 1.6], 'l_turq')
    m.cube('cou', [-5.1, 8.0, -10.4], [10.2, 9.2, 1.0], 'l_orp')


def guerre(m):
    h, b = 'tete', 'selle'
    # chanfrein d'or a joyau, gerbe de plumes
    m.cube(h, [-2.9, 17.0, -19.6], [5.8, 1.2, 5.2], 'l_or')
    m.cube(h, [-1.9, 16.1, -23.4], [3.8, 1.0, 4.2], 'l_or', pivot=[0, 16.4, -20], rotation=[-9, 0, 0])
    m.cube(h, [-1.0, 17.4, -20.2], [2.0, 2.0, 1.0], 'l_lueur', pivot=[0, 18.4, -19.8], rotation=[0, 0, 45])
    m.horn(h, [0, 16.8, -22.6], [0, 1, 0.1], 3.6, 1.4, 'l_obsi', bend=(0, 0, 0.3), parts=3)
    eventail(m, h, [0, 17.0, -15.0], 9, -58, 58, 0.8, 2.2, 6.6, ['l_plumer', 'l_plumeo', 'l_plumev'], tilt=44, bombe=0.4)
    for s in (1, -1):
        # une plume au bout de chaque rayon : la collerette ouverte devient un soleil de plumes
        for i, ang in enumerate((96, 74, 52, 30, 8, -14, -36)):
            p, rot = rayon(s, ang)
            plume(m, 'collerette_' + cote(s), p, 2.6, 5.4, ('l_plumev', 'l_plumer')[i % 2], rot=rot)
        # epaulieres d'or, lames d'obsidienne et plumes
        f, pv = 'patte1_' + cote(s), P(s, 8.6, 9.0, -6.6)
        box(m, f, s, 5.8, 10.0, -9.6, 5.4, 1.4, 5.8, 'l_or', pivot=pv, rotation=[0, 0, s * -10])
        for i in range(3):
            m.horn(f, P(s, 7.2 + i * 1.6, 11.0 - i * 0.3, -6.8), [s * 0.5, 1, 0.2], 2.8, 1.2, 'l_obsi', parts=2)
        for i in range(4):
            plume(m, f, P(s, 10.8, 10.0, -9.0 + i * 1.6), 2.0, 5.0, ('l_plumeo', 'l_plumer')[i % 2], rot=(0, 90, s * -(180 - 28)))
        # sacoches et boucliers aux flancs
        box(m, b, s, 7.0, 6.2, 6.2, 2.8, 4.8, 4.6, 'l_cuir', pivot=P(s, 7, 11, 8), rotation=[0, 0, s * 8])
        box(m, b, s, 6.8, 10.4, 6.0, 3.2, 1.2, 5.0, 'l_orp', pivot=P(s, 7, 11, 8), rotation=[0, 0, s * 8])
    # lames d'obsidienne sur la croupe et la queue, anneau d'or a plumes
    for i in range(2):
        lame(m, 'corps', [0, 13.4 - i, 9.6 + i * 3.0], 1.0, 5.0 - i * 0.6, 2.8, 'l_obsi', rot=(34, 0, 0))
    for i in range(2):
        lame(m, 'queue1', [0, 11.6 - i * 0.9, 15.6 + i * 3.6], 0.9, 4.2 - i * 0.6, 2.4, 'l_obsi', rot=(38, 0, 0))
    m.cube('queue3', [-2.9, 2.4, 32.6], [5.8, 5.8, 2.2], 'l_or')
    eventail(m, 'queue3', [0, 5.4, 34.4], 5, -70, 70, 1.6, 2.0, 5.4, ['l_plumeo', 'l_plumer'], tilt=52, bombe=0.2)


def build(niveau=0):
    m = Model('lezard_de_guerre')
    fennecs.lezard(m, 0)
    if niveau:
        selle(m)
    if niveau == 2:
        guerre(m)
    echelle(m, K)
    peau = {'l_scale', 'l_belly', 'l_scale_dark'}
    return chanfrein(m, seuil=2.0, frac=0.18, maxi=1.4, sauf={c.mat for b in m.bones for c in b.cubes} - peau)
