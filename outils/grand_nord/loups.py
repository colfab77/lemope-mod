"""Loup licorne (Amarok des neiges, corne de glace au front, compagnon apprivoisable)
et Volf (meme base, sans corne, plus grand et sombre, grandes ailes de plumes : boss de zone volant)."""
import math
import nord  # noqa: F401
from geo import Model
from dragon import box, P, scale_bones
from formes import chanfrein, lame, fuseau, ovoide
from base import cote, pattes_avant, pattes_arriere

H = 19.0     # garrot


def loup(m, volf=False):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 16, 0])
    c = 'corps'
    # tronc : poitrail profond, ventre rentre (silhouette de grand loup)
    ovoide(m, c, [0, 17.0, -12.0], [0, 16.0, 11.0], 6.2, 'f_fur', n=6, ep=1.15, oeuf=-0.45, bouts=0.55)
    ovoide(m, c, [0, 12.6, -10.0], [0, 13.6, 4.0], 4.0, 'f_fur_light', n=3, ep=0.8, oeuf=-0.3)
    m.segment(c, [0, 22.6, -11.0], [0, -0.12, 1], 20.0, 4.6, 1.0, 'f_fur_dark')            # echine
    for i in range(5):                                                                        # crete de poils du dos
        lame(m, c, [0, 22.4 - i * 0.4, -10.0 + i * 4.2], 3.4, 3.0 - i * 0.3, 0.8, 'f_fur_dark', rot=(-60, 0, 0))
    for i in range(5):                                                                        # franges du ventre
        for s in (1, -1):
            lame(m, c, P(s, 3.0, 11.6, -9.0 + i * 3.4), 2.6, 2.6, 0.5, 'f_fur_light', rot=(180, 0, s * 14))
    # cou et collerette epaisse (criniere de l'Amarok)
    m.bone('cou', c, [0, 20.0, -12.0])
    ovoide(m, 'cou', [0, 19.0, -10.0], [0, 22.0, -18.0], 5.4, 'f_fur', n=3, ep=1.0, bouts=0.8)
    for i in range(11):
        a = -170 + i * 34
        x = -math.sin(math.radians(a)) * 5.8
        y = 20.6 + math.cos(math.radians(a)) * 5.4
        lame(m, 'cou', [x, y, -13.0], 3.6, 4.6, 0.8, 'c_mane_tuft', rot=(-66, 0, a))
    m.cube('cou', [-4.4, 14.4, -17.0], [8.8, 5.0, 6.0], 'c_mane')
    # tete : crane large, long museau
    m.bone('tete', 'cou', [0, 22.6, -17.0])
    h = 'tete'
    ovoide(m, h, [0, 24.4, -15.6], [0, 23.4, -22.8], 4.2, 'f_fur', n=4, ep=0.95, oeuf=-0.4, bouts=0.6)
    m.cube(h, [-3.0, 25.8, -22.0], [6.0, 1.2, 4.4], 'f_fur_dark')                            # front
    fuseau(m, h, [0, 23.2, -21.6], [0, 22.6, -28.6], 4.2, 2.8, 'f_fur_light', n=3, ep=0.75)   # museau
    m.cube(h, [-1.1, 22.8, -29.2], [2.2, 1.4, 1.0], 'f_nose')
    for s in (1, -1):
        box(m, h, s, 1.4, 24.6, -22.8, 1.6, 0.8, 0.3, 'f_eye', pivot=P(s, 2.2, 25.0, -22.6), rotation=[0, s * -16, s * 6])
        box(m, h, s, 1.1, 25.5, -23.0, 2.2, 0.6, 1.0, 'f_fur_dark')
        lame(m, h, P(s, 3.6, 21.6, -19.0), 2.4, 3.6, 1.0, 'f_fur', rot=(20, 0, s * -80))    # joues touffues
        m.horn(h, P(s, 1.2, 22.0, -27.4), [0, -1, -0.1], 1.8, 0.6, 'k_tooth', parts=1)       # crocs
    m.bone('machoire', h, [0, 22.0, -19.0])
    fuseau(m, 'machoire', [0, 21.8, -19.0], [0, 21.8, -27.6], 3.2, 2.2, 'f_fur_light', n=2, ep=0.5)
    lame(m, 'machoire', [0, 19.8, -21.0], 3.0, 2.4, 0.8, 'f_fur_light', rot=(150, 0, 0))     # barbiche
    for s in (1, -1):
        o = 'oreille_' + cote(s)
        px, py, pz = P(s, 2.6, 27.0, -17.4)
        m.bone(o, h, [px, py, pz], [-8, s * -10, s * -16])
        m.cube(o, [px - 1.3, py - 0.4, pz - 0.4], [2.6, 4.2, 0.8], 'c_ear')
    if not volf:
        # la corne de glace, torsadee (anneaux plus clairs qui luisent)
        m.bone('corne', h, [0, 26.6, -21.0])
        bout = m.horn('corne', [0, 26.4, -21.0], [0, 0.75, -0.66], 11.0, 2.4, 'k_ice', bend=(0, 0.05, 0.04), parts=5)
        for k in range(4):
            t = (k + 0.6) / 5
            y, z = 26.4 + 0.75 * 11 * t * 0.75, -21.0 - 0.66 * 11 * t * 0.75
            m.cube('corne', [-1.3 + t * 0.6, y, z - 0.4], [2.6 - t * 1.2, 0.6, 0.8], 'k_ice_glow', pivot=[0, y, z],
                   rotation=[-40, k * 45, 0])
    # pattes
    pattes_avant(m, 4.2, 18.0, -9.0, 2.6)
    pattes_arriere(m, 3.8, 17.0, 8.0, 2.6)
    for s in (1, -1):
        lame(m, 'epaule_' + cote(s), P(s, 4.2, 9.6, -7.6), 2.8, 3.6, 0.5, 'f_fur_light', rot=(160, 0, 0))
    # queue en panache
    m.bone('queue1', c, [0, 19.0, 11.0])
    fuseau(m, 'queue1', [0, 19.0, 10.6], [0, 16.6, 16.6], 2.8, 3.6, 'f_fur', n=2, ep=1.0, gonfle=0.6)
    m.bone('queue2', 'queue1', [0, 16.6, 16.6])
    fuseau(m, 'queue2', [0, 16.6, 16.4], [0, 13.6, 21.6], 3.6, 1.6, 'f_fur_light', n=2, ep=1.0, gonfle=0.6)


def ailes(m):
    """Grandes ailes de plumes ouvertes (le Volf vole tout le temps)."""
    for s in (1, -1):
        a, b = 'aile_' + cote(s), 'aile2_' + cote(s)
        m.bone(a, 'corps', P(s, 4.0, 21.6, -7.0), [0, 0, s * -8])
        m.segment(a, P(s, 4.0, 21.6, -7.0), [s * 1, 0.18, 0.1], 14.0, 2.0, 1.6, 'f_fur_dark')
        m.bone(b, a, P(s, 17.6, 24.0, -5.6))
        m.segment(b, P(s, 17.6, 24.0, -5.6), [s * 1, -0.05, 0.25], 13.0, 1.4, 1.2, 'f_fur_dark')
        # rangee de couvertures (courtes) puis grandes remiges qui pendent vers l'arriere
        for k in range(6):
            x = 5.0 + k * 2.2
            lame(m, a, P(s, x, 21.6 + k * 0.38, -6.4 + k * 0.1), 2.6, 7.0 + k * 0.4, 0.4, 'g_aile', rot=(96, 0, s * 4))
            lame(m, a, P(s, x, 22.2 + k * 0.38, -6.6 + k * 0.1), 2.4, 3.6, 0.45, 'g_plume', rot=(90, 0, s * 4))
        for k in range(7):
            x = 18.4 + k * 1.8
            lame(m, b, P(s, x, 24.0 - k * 0.08, -5.4 + k * 0.42), 2.3, 9.0 + k * 0.6, 0.4, 'g_aile', rot=(98 - k * 4, s * k * -5, s * 4))
        lame(m, b, P(s, 30.0, 23.4, -2.4), 2.0, 10.0, 0.4, 'g_aile', rot=(80, s * -40, 0))   # pointe


def build(volf=False):
    m = Model('volf' if volf else 'loup_licorn')
    loup(m, volf)
    if volf:
        ailes(m)
        # cicatrices et yeux rouges : la bete marquee des hauteurs
        for s in (1, -1):
            m.horn('tete', P(s, 2.4, 25.6, -18.6), [s * 0.5, 0.7, 0.6], 3.0, 1.0, 'k_horn', bend=(0, -0.2, 0.2), parts=2)
    # retour en jeu (21 decembre) : plus gros et imposants
    noms = [b.name for b in m.bones]
    scale_bones(m, noms, [0, 0, 0], 1.75 if volf else 1.4)
    m.by_name['root'].pivot = [0, 0, 0]
    chanfrein(m, seuil=1.6, frac=0.22, maxi=1.2, sauf=('f_eye', 'f_nose', 'c_mane', 'c_mane_tuft', 'c_ear', 'k_ice_glow', 'g_aile', 'g_plume'))
    return m


# ------------------------------------------------------------------ pelages (4 courants + 1 rare « chroma »)
import matieres_nord as MN  # noqa: E402
import texture  # noqa: E402

#  fourrure, dos, ventre, bout, oreille, yeux, truffe, griffes, motif, criniere
MN.ROBES.update({
    'loup_licorne_argent': ((168, 172, 180), (110, 114, 126), (226, 228, 232), (50, 54, 66), (140, 116, 124), (150, 220, 255),
                            (36, 38, 46), (50, 52, 60), (90, 96, 110), (214, 218, 226)),
    'loup_licorne_creme': ((226, 210, 178), (176, 150, 112), (246, 238, 220), (90, 70, 50), (170, 120, 110), (255, 210, 110),
                           (60, 44, 36), (70, 56, 46), (150, 120, 90), (246, 236, 214)),
    'loup_licorne_nuit': ((56, 64, 92), (30, 34, 56), (120, 132, 168), (14, 16, 30), (90, 70, 100), (140, 240, 255),
                          (16, 18, 28), (24, 26, 40), (20, 24, 44), (170, 184, 220)),
    'loup_licorne_aurore': ((150, 220, 214), (70, 150, 170), (226, 250, 246), (60, 40, 110), (190, 120, 200), (255, 140, 240),
                            (40, 30, 70), (50, 40, 80), (110, 70, 170), (240, 200, 250)),
    'volf_roux': ((132, 72, 42), (80, 40, 24), (200, 150, 110), (30, 18, 14), (120, 70, 60), (255, 170, 40),
                  (24, 16, 14), (36, 26, 22), (60, 30, 20), (170, 110, 70)),
    'volf_acier': ((116, 122, 134), (70, 74, 86), (176, 182, 192), (24, 26, 32), (110, 90, 96), (120, 220, 255),
                   (22, 24, 30), (34, 36, 44), (50, 54, 64), (150, 156, 170)),
    'volf_cendre': ((206, 204, 198), (150, 148, 144), (236, 234, 230), (60, 58, 56), (150, 120, 120), (255, 90, 60),
                    (40, 38, 38), (56, 54, 54), (120, 118, 114), (226, 224, 220)),
    'volf_sang': ((112, 20, 28), (54, 8, 14), (176, 60, 60), (16, 6, 8), (90, 20, 30), (255, 220, 80),
                  (12, 6, 8), (20, 10, 12), (40, 6, 10), (150, 40, 44)),
})
ROBES_LOUP = ['loup_licorne', 'loup_licorne_argent', 'loup_licorne_creme', 'loup_licorne_nuit', 'loup_licorne_aurore']
ROBES_VOLF = ['volf', 'volf_roux', 'volf_acier', 'volf_cendre', 'volf_sang']


def teinte(robe):
    def f():
        MN.variante(robe)
        P = texture.PAL
        if robe == 'loup_licorne_aurore':          # corne d'aurore : rose et violet
            P['k_ice'], P['k_ice_glow'] = (230, 150, 240), (255, 120, 230)
        elif robe == 'loup_licorne_nuit':
            P['k_ice'], P['k_ice_glow'] = (120, 140, 240), (90, 200, 255)
        else:
            P['k_ice'], P['k_ice_glow'] = (170, 222, 244), (70, 170, 235)
        if robe == 'volf_sang':
            P['g_aile'], P['g_plume'] = (90, 16, 24), (40, 6, 10)
    return f
