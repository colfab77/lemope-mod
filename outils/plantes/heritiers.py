"""L'enfant du chef des Piquants (futur cactus gardien) : trois propositions, chacune en quatre ages (g = 0 pousse ... 3 adulte)."""
import math
import numpy as np
from geo import Model
from formes_plantes import seg, pic, tube, feuille, fleur, raquette, cote
from matieres_plantes import P
import texture

P.update({
    'p_astro': ('cactus', (74, 122, 134), (168, 208, 196), (255, 255, 250)),
    'p_astro_cote': ('liane', (196, 226, 214), (122, 170, 172)),
    'p_jade': ('cactus', (40, 122, 84), (142, 206, 128), (255, 244, 206)),
    'p_corail': ('cactus', (226, 58, 74), (255, 146, 100), (255, 232, 168)),
    'p_corail2': ('cactus', (236, 110, 40), (255, 200, 92), (255, 246, 206)),
    'p_neige': ('cactus', (150, 168, 128), (206, 214, 172), (255, 250, 236)),
    'p_p_lune': ('petale', (255, 236, 160), (226, 240, 255), (168, 206, 255), 'lueur'),
    'p_p_nuit': ('petale', (62, 60, 140), (44, 42, 112), (240, 200, 104), ''),
    'p_p_peche': ('petale', (255, 150, 110), (255, 196, 150), (255, 240, 206), ''),
    'p_p_lilas': ('petale', (255, 226, 130), (176, 116, 226), (232, 200, 255), ''),
    'p_bleu': ('rosee', (70, 130, 255), (206, 232, 255)),
    'p_vert': ('rosee', (40, 200, 130), (200, 255, 216)),
    'p_ambre': ('rosee', (255, 150, 40), (255, 236, 160)),
    'p_joue': ('laque', (255, 150, 160), (246, 128, 146)),
    'p_blanc': ('laque', (255, 255, 255), (236, 240, 250)),
    'p_manteau': ('tissu', (150, 28, 60), (250, 204, 96), (96, 32, 120)),
})
for _n, _d in P.items():
    texture.PAL[_n] = _d[1]


def anneau(m, b, y, r, h, mat, n=12, ep=0.8, y2=None, **kw):
    tube(m, b, [[0, y, 0], [0, y + h, 0]], [r, r], n, mat, ep=ep, **kw)


def visage(m, b, y, z, iris, ecart=3.1, e=1.0, clin=0.0):
    """Grands yeux brillants, joues roses et petit sourire ; z = avant du visage."""
    for s in (1, -1):
        x = s * ecart
        m.cube(b, [x - 1.25 * e, y - 0.1 * e, z - 0.55], [2.5 * e, 4.4 * e, 1.0], 'e_vide')              # coins arrondis : trois rectangles
        m.cube(b, [x - 1.8 * e, y + 0.75 * e, z - 0.5], [3.6 * e, 2.7 * e, 1.0], 'e_vide')
        m.cube(b, [x - 1.6 * e, y + 0.3 * e, z - 0.52], [3.2 * e, 3.6 * e, 1.0], 'e_vide')
        m.cube(b, [x - 1.35 * e, y + 0.8 * e, z - 0.75], [2.7 * e, 1.3 * e, 0.6], iris)                  # iris, en bas de l'oeil
        m.cube(b, [x - 0.9 * e, y + 0.3 * e, z - 0.72], [1.8 * e, 0.6 * e, 0.6], iris)
        m.cube(b, [x - 1.2 * e + (0.2 if s > 0 else 0), y + 2.3 * e, z - 0.8], [1.3 * e, 1.3 * e, 0.6], 'p_blanc')    # reflets
        m.cube(b, [x + 0.5 * e, y + 0.8 * e, z - 0.95], [0.7 * e, 0.7 * e, 0.6], 'p_blanc')
        m.cube(b, [x + s * 1.9 * e - 1.0, y - 1.3 * e, z + 0.1], [2.0, 1.1, 0.7], 'p_joue')
    m.cube(b, [-0.8, y - 0.9 * e, z - 0.3], [1.6, 0.6, 0.7], 'e_vide')
    for s in (1, -1):
        m.cube(b, [s * 1.05 - 0.35, y - 0.45 * e, z - 0.3], [0.7, 0.6, 0.7], 'e_vide')


def pieds(m, x, r, haut, mat, orteil='p_epine_or'):
    for s in (1, -1):
        j = 'jambe_' + cote(s)
        m.bone(j, 'root', [s * x, haut, 0])
        tube(m, j, [[s * x, 0.5, 0], [s * x, haut + 0.6, 0]], [r, r * 0.9], 6, mat, ep=1.0, cle='jj')
        seg(m, j, [s * x, 0.9, r + 0.3], [s * x, 0.9, -r - 1.4], r * 2.1, 1.8, mat)
        for k in (-1, 1):
            pic(m, j, [s * x + k * r * 0.6, 0.7, -r - 1.3], [k * 0.2, 0, -1], 1.0, 0.7, orteil)


def bras(m, b, x, y, mat, L=4.6, r=1.35, leve=0.0):
    """Deux bras potelés ; rend la position des mains."""
    mains = {}
    for s in (1, -1):
        n = 'bras_' + cote(s)
        m.bone(n, b, [s * x, y, 0])
        q = [s * (x + L * 0.75), y - 1.6 + leve, -2.4]
        tube(m, n, [[s * (x - 0.6), y, 0], [s * (x + L * 0.5), y - 0.9 + leve * 0.4, -0.8], q], [r, r * 1.1, r], 6, mat, ep=0.9, cle='br')
        m.cube(n, [q[0] - r, q[1] - r, q[2] - r], [2 * r] * 3, mat)
        mains[s] = q
    return mains


def cotes(m, b, prof, n, mat, bouffettes, pas=2.6, phase=0.5, e=1.5, saute=()):
    """Aretes arrondies en etoile le long du corps, avec des bouffettes de laine.  prof = [(y, r), ...]."""
    for k in range(n):
        if k in saute:
            continue
        a = 2 * math.pi * (k + phase) / n
        o = np.array([math.sin(a), 0, -math.cos(a)])
        pts = [np.array([0, y, 0]) + o * (r + 0.4) for y, r in prof]
        for p, q in zip(pts, pts[1:]):
            seg(m, b, p, q, e, 1.4, mat, n=o, plus=0.5)
            L = np.linalg.norm(q - p)
            for j in range(max(1, int(L / pas))):
                c = p + (q - p) * (j + 0.5) / max(1, int(L / pas)) + o * 0.6
                m.cube(b, [c[0] - 0.55, c[1] - 0.55, c[2] - 0.55], [1.1, 1.1, 1.1], bouffettes)


# ------------------------------------------------------------------ A : le prince de lune (astrophytum et fleur de nuit)
def lune(g=3):
    m = Model('heritier_lune')
    m.bone('root', None, [0, 0, 0])
    pieds(m, 2.7, 1.6, 3.2, 'p_astro')
    c = 'corps'
    m.bone(c, 'root', [0, 3.2, 0])
    prof = [(2.6, 3.6), (4.6, 6.4), (8.5, 7.6), (12.5, 7.2), (15.6, 5.0), (17.0, 2.0)]
    tube(m, c, [[0, y, 0] for y, _ in prof], [r for _, r in prof], 10, 'p_astro', ep=1.4, cle='lc')
    cotes(m, c, prof[1:5], 7, 'p_astro_cote', 'p_blanc', phase=0.5)
    visage(m, c, 8.0, -8.0, 'p_bleu', ecart=2.9, e=1.05)
    mains = bras(m, c, 7.2, 8.4, 'p_astro')
    if g == 0:                                                           # bouton de fleur ferme
        for k in range(6):
            a = 2 * math.pi * k / 6
            feuille(m, c, [math.sin(a) * 1.4, 16.6, math.cos(a) * 1.4], [math.sin(a) * 0.35, 1, math.cos(a) * 0.35], [-math.sin(a), 0.2, -math.cos(a)], 5.5, 3.2, 'p_p_lune', parts=2, courbe=-14)
        return m
    fleur(m, c, [0, 16.8, 0.6], [0, 1, 0.12], [0, 5.0, 7.0, 9.0][g], 'p_p_lune', n=9, rangs=min(3, g + 1), ouverture=0.45)
    if g >= 2:                                                           # diademe
        anneau(m, c, 14.4, 6.4, 1.1, 'e_or', n=14, ep=0.7)
        for k, h in ((-2, 1.8), (-1, 2.8), (0, 4.2), (1, 2.8), (2, 1.8)):
            a = math.radians(k * 22)
            p = [math.sin(a) * 6.6, 15.2, -math.cos(a) * 6.6]
            pic(m, c, p, [math.sin(a) * 0.25, 1, -math.cos(a) * 0.25], h, 1.2, 'e_or', parts=2)
        m.cube(c, [-0.9, 14.0, -7.6], [1.8, 1.8, 1.0], 'p_bleu', pivot=[0, 14.9, -7.1], rotation=[0, 0, 45])
    # cape de petales de nuit
    n = 7 if g < 3 else 9
    m.bone('cape', c, [0, 13, 5])
    for r_ in range(1 if g < 3 else 2):
        for k in range(n):
            a = math.radians(-105 + 210 * k / (n - 1))
            o = np.array([math.sin(a), 0, math.cos(a)])
            feuille(m, 'cape', o * (6.6 + r_ * 0.5) + [0, 13.6 - r_ * 0.3, 0], o * (0.42 + 0.14 * r_) + [0, -1, 0], o, (5.0 if g == 1 else 8.0) + g * 0.7 - r_ * 3.6, 5.6, 'p_p_nuit', parts=3, courbe=-6)
    if g >= 2:                                                           # sceptre : un croissant d'or
        b, s = 'sceptre', -1
        x, y, z = mains[s]
        m.bone(b, 'bras_r', [x, y, z])
        H = 15 if g == 2 else 20
        seg(m, b, [x, 0.4, z], [x, H, z], 1.0, 1.0, 'e_bois')
        R = 2.6 if g == 2 else 4.0
        pts = [np.array([x + R * math.sin(math.radians(t)), H + R - R * math.cos(math.radians(t)), z]) for t in range(-140, 141, 28)]
        for i, (p, q) in enumerate(zip(pts, pts[1:])):
            e = 1.7 - abs(i - 4.5) * 0.24
            seg(m, b, p, q, e, e, 'e_or', n=(0, 0, -1), plus=0.4)
        m.cube(b, [x - 1, H + R - 1, z - 1], [2, 2, 2], 'p_bleu', pivot=[x, H + R, z], rotation=[0, 0, 45])
    return m


# ------------------------------------------------------------------ B : l'infante corail (cactus de lune greffe, ombrelle-fleur)
def corail(g=3):
    m = Model('heritier_corail')
    m.bone('root', None, [0, 0, 0])
    pieds(m, 2.2, 1.4, 3.0, 'p_jade')
    c = 'corps'
    m.bone(c, 'root', [0, 3.0, 0])
    tube(m, c, [[0, y, 0] for y in (2.4, 4.0, 8.0, 12.0, 14.0)], [3.4, 5.4, 5.8, 5.6, 4.6], 9, 'p_jade', ep=1.3, cle='cc')
    visage(m, c, 8.6, -6.3, 'p_vert', ecart=2.6, e=1.0)
    mains = bras(m, c, 5.6, 7.4, 'p_jade', L=4.4, r=1.2, leve=0.6)
    h = 'tete'                                                           # la boule de corail, comme un turban
    m.bone(h, c, [0, 13, 0])
    R = [4.6, 5.8, 6.9, 7.8][g]
    prof = [(12.2, R * 0.62), (13.4, R * 0.93), (13.0 + R * 0.55, R * 1.05), (13.2 + R * 0.95, R * 0.86), (13.2 + R * 1.25, R * 0.42)]
    tube(m, h, [[0, y, 0.4] for y, _ in prof], [r for _, r in prof], 11, 'p_corail', ep=1.4, cle='cb', piques=(3.0, 1.3, 'p_epine_or'))
    haut = prof[-1][0]
    if g == 0:
        seg(m, h, [0, haut - 0.4, 0.4], [0, haut + 2.0, 0.4], 2.2, 2.2, 'p_ambre')
        return m
    fleur(m, h, [0, haut, 0.2], [0, 1, -0.2], [0, 3.6, 4.6, 5.6][g], 'p_p_peche', n=8, rangs=2)
    petits = [(62, 0.5, 2.3), (-70, 0.62, 2.0), (160, 0.5, 2.6), (-20, 1.0, 1.5), (110, 0.95, 1.7)][:g + 2]   # rejetons ronds
    for a, k, r in petits:
        a = math.radians(a)
        o = np.array([math.sin(a), 0, -math.cos(a)])
        p = o * R * 1.05 + [0, 13 + R * k, 0.4]
        r *= 0.7 + 0.1 * g
        d = o + np.array([0, 0.5, 0])
        d /= np.linalg.norm(d)
        tube(m, h, [p - d * r * 0.6, p + d * r * 0.4, p + d * r * 1.3, p + d * r * 1.8], [r * 0.7, r, r * 0.9, r * 0.35], 7, 'p_corail2', ep=0.9, cle='cp')
    # jupe de petales et collier
    for rg in range(1 if g == 1 else 2):
        n = 11
        for k in range(n):
            a = 2 * math.pi * (k + rg * 0.5) / n
            o = np.array([math.sin(a), 0, -math.cos(a)])
            feuille(m, c, o * (5.4 + rg * 0.3) + [0, 6.4 - rg * 0.2, 0], o * (0.75 + rg * 0.35) + [0, -1, 0], o + [0, 0.4, 0], 5.4 - rg * 1.6, 4.4, ('p_p_peche', 'p_p_feu')[rg], parts=2, courbe=10)
    anneau(m, c, 5.4, 6.3, 1.1, 'e_or', n=12, ep=0.7)
    m.cube(c, [-1.0, 4.2, -8.2], [2.0, 2.0, 1.0], 'p_vert', pivot=[0, 5.2, -7.7], rotation=[0, 0, 45])
    if g >= 2:
        for s in (1, -1):                                                # pendants d'or
            seg(m, h, [s * R * 0.92, 14.2, -2.2], [s * R * 0.98, 11.2, -2.4], 0.6, 0.6, 'e_or')
            m.cube(h, [s * R * 0.98 - 0.8, 9.8, -3.2], [1.6, 1.6, 1.6], 'p_ambre')
        b = 'ombrelle'                                                   # une grande fleur retournee : ombrelle, lance et bouclier
        x, y, z = mains[-1]
        m.bone(b, 'bras_r', [x, y, z])
        H = 17 if g == 2 else 27
        d = np.array([-0.16, 1, 0.04])
        p0, p1 = np.array([x, y, z]) - d * 6, np.array([x, y, z]) + d * (H - y)
        seg(m, b, p0, p1, 0.9, 0.9, 'e_or')
        pic(m, b, p1, d, 3.4, 1.4, 'p_epine_or', parts=3)
        if g == 2:
            for k in range(7):
                a = 2 * math.pi * k / 7
                feuille(m, b, p1 + [math.sin(a) * 0.4, -0.4, math.cos(a) * 0.4], [math.sin(a) * 0.3, -1, math.cos(a) * 0.3], [math.sin(a), 0, math.cos(a)], 7, 3.4, 'p_p_feu', parts=2, courbe=-10)
        else:
            for rg, (n, L, mat) in enumerate(((11, 9.5, 'p_p_feu'), (9, 6.4, 'p_p_peche'))):
                for k in range(n):
                    a = 2 * math.pi * (k + rg * 0.4) / n
                    o = np.array([math.sin(a), 0, math.cos(a)])
                    feuille(m, b, p1 + [0, rg * 0.5 - 0.6, 0] + o * 0.4, o + [0, -0.12, 0], [0, 1, 0], L, L * 0.6, mat, parts=3, courbe=14)
                    if rg == 0:
                        e = p1 + o * 8.4 + [0, -4.6, 0]
                        m.cube(b, [e[0] - 0.5, e[1] - 1.2, e[2] - 0.5], [1, 1.4, 1], 'p_ambre')
    return m


# ------------------------------------------------------------------ C : le dauphin de laine (vieil homme des Andes, la barbe du colosse)
def laine(g=3):
    m = Model('heritier_laine')
    m.bone('root', None, [0, 0, 0])
    pieds(m, 2.8, 1.7, 3.0, 'p_neige')
    c = 'corps'
    m.bone(c, 'root', [0, 3.0, 0])
    prof = [(2.6, 3.8), (4.4, 6.0), (8.4, 7.0), (12.6, 6.8), (15.8, 5.2), (17.6, 2.0)]
    tube(m, c, [[0, y, 0] for y, _ in prof], [r for _, r in prof], 10, 'p_neige', ep=1.4, cle='nc')
    visage(m, c, 8.4, -7.5, 'p_ambre', ecart=2.9, e=1.05)
    # toison : rangs de meches, ouverte autour du visage
    for rg, (y, r, L) in enumerate(((16.9, 3.0, 5.4), (15.2, 5.6, 5.6), (12.4, 7.0, 5.6), (9.4, 7.4, 5.4), (6.6, 7.0, 4.4))):
        n = 13 if rg else 9
        for k in range(n):
            a = 2 * math.pi * (k + 0.5 * (rg % 2)) / n
            o = np.array([math.sin(a), 0, -math.cos(a)])
            devant = -o[2]
            if rg >= 2 and devant > 0.62 and rg < 4:
                continue
            l = L * (0.55 if rg < 2 and devant > 0.7 else 1)
            feuille(m, c, o * r + [0, y, 0], o * (0.75 if rg < 2 else 0.42) + [0, -1 if rg else -0.35, 0], o + [0, 0.3, 0], l, 4.4, 'p_barbe')
    for s in (1, -1):                                                    # deux petites pousses rondes, comme des oreilles
        o = 'oreille_' + cote(s)
        m.bone(o, c, [s * 4.6, 15.8, 0])
        t = 0.75 + 0.1 * g
        d = np.array([s * 0.55, 1, 0]) * t
        p = np.array([s * 4.2, 15.4, 0.4])
        tube(m, o, [p, p + d * 2.4, p + d * 4.6, p + d * 5.8], [1.8 * t, 2.5 * t, 2.2 * t, 0.9 * t], 7, 'p_neige', ep=1.0, cle='or', piques=(2.2, 1.2, 'p_epine_or'))
        if g:
            fleur(m, o, p + d * 5.6, d, 2.2 + 0.7 * g, 'p_p_lilas', n=7, rangs=2)
    if g == 0:
        for k in range(5):
            a = 2 * math.pi * k / 5
            feuille(m, c, [math.sin(a) * 0.6, 17.2, math.cos(a) * 0.6], [math.sin(a) * 0.3, 1, math.cos(a) * 0.3], [-math.sin(a), 0.2, -math.cos(a)], 4.2, 2.6, 'p_p_lilas', parts=2, courbe=-12)
        bras(m, c, 6.8, 7.4, 'p_neige')
        return m
    mains = bras(m, c, 6.8, 7.4, 'p_neige', L=5.6, r=1.4)
    # manteau royal, col de laine, medaillon du chef
    anneau(m, c, 4.6, 8.0, 1.0, 'e_or', n=12, ep=0.6) if g == 1 else None
    if g >= 2:
        tube(m, c, [[0, 7.2, 0], [0, 4.6, 0], [0, 1.8 if g == 3 else 3.0, 0]], [7.9, 8.8, 9.4], 12, 'p_manteau', ep=0.6, cle='mt')
        for k in range(14):
            a = 2 * math.pi * k / 14
            o = np.array([math.sin(a), 0, -math.cos(a)])
            feuille(m, c, o * 7.4 + [0, 7.6, 0], o * 1.3 + [0, -1, 0], o + [0, 1, 0], 3.0, 3.8, 'p_barbe')
    m.cube(c, [-1.6, 2.8, -10.4 if g >= 2 else -9.0], [3.2, 3.2, 1.0], 'e_or', pivot=[0, 4.4, -9.8], rotation=[0, 0, 45])
    m.cube(c, [-1.0, 3.4, -11.0 if g >= 2 else -9.6], [2.0, 2.0, 1.0], 'p_ambre')
    if g >= 2:                                                           # couronne d'epines d'or posee sur la laine
        anneau(m, c, 17.2, 3.7, 1.2, 'e_or', n=10, ep=0.7)
        for k in range(7):
            a = 2 * math.pi * k / 7
            pic(m, c, [math.sin(a) * 3.7, 18.2, -math.cos(a) * 3.7], [math.sin(a) * 0.3, 1, -math.cos(a) * 0.3], 3.4 if g == 3 else 2.4, 1.1, 'e_or', parts=2)
        fleur(m, c, [0, 17.8, 0], [0, 1, 0], 3.2, 'p_p_lilas', n=7, rangs=2, ouverture=0.9)
        # la plus grande epine du colosse, montee en lance
        x, y, z = mains[-1]
        m.bone('lance', 'bras_r', [x, y, z])
        H = 14 if g == 2 else 20
        seg(m, 'lance', [x, 0.4, z], [x, H, z], 1.2, 1.2, 'e_bois')
        pic(m, 'lance', [x, H - 0.6, z], [0, 1, 0], 8 if g == 3 else 5.5, 2.4, 'p_epine_or', parts=4)
        fleur(m, 'lance', [x, H - 0.8, z], [0, 1, 0], 3.0, 'p_p_lilas', n=6, rangs=1, ouverture=0.3)
        for k in (-1, 1):
            feuille(m, 'lance', [x, H - 1.6, z + k * 0.6], [0.15 * k, -1, 0.35 * k], [-1, 0, 0], 6, 2.4, 'p_p_lilas')
    return m
