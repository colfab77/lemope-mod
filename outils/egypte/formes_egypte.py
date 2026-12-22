"""Formes du peuple d'Egypte : volumes a huit pans, khepesh, ankh, nemes, bouclier au scarabee, crane."""
import math
import matieres_egypte  # noqa: F401
from formes_epique import P, cote, plume, chaine, agrandir  # noqa: F401


def seg(m, b, p, q, w, h, mat, plus=0.4, **kw):
    d = [q[k] - p[k] for k in range(3)]
    L = math.sqrt(sum(x * x for x in d))
    p = [p[k] - d[k] / L * plus / 2 for k in range(3)]
    return m.segment(b, p, d, L + plus, w, h, mat, **kw)[0]


def octo(m, b, p, q, w, h, mat, plus=0.6, k=0.7):
    """Volume a huit pans : deux poutres croisees."""
    seg(m, b, p, q, w, h * k, mat, plus)
    seg(m, b, p, q, w * k, h, mat, plus - 0.1)


def bloc(m, b, c, t, mat, rot=None, **kw):
    """Cube donne par son centre et sa taille."""
    o = [c[k] - t[k] / 2 for k in range(3)]
    return m.cube(b, o, list(t), mat, **(dict(pivot=list(c), rotation=list(rot)) if rot else {}), **kw)


def khepesh(m, b, p, u, v, e=1.0, lame='g_acier', manche='g_cuir', garde='e_or', larg=3.0):
    """Epee-faucille.  p : milieu de la poignee, u : sens de la lame, v : cote du tranchant (u et v dans un plan vertical)."""
    def q(a, c):
        return [p[k] + (u[k] * a + v[k] * c) * e for k in range(3)]
    seg(m, b, q(-3.4, 0), q(3.2, 0), 1.3 * e, 1.5 * e, manche)
    seg(m, b, q(-4.8, 0.2), q(-3.2, 0), 2.0 * e, 2.4 * e, garde)
    seg(m, b, q(3.0, -0.3), q(4.4, -0.3), 2.2 * e, 4.0 * e, garde)
    pts = [(4.2, 0), (10, -0.6), (13, 1.6), (17, 3.6), (21.5, 3.6), (25.4, 1.4), (28, -2.2)]
    ep = [1.7, 2.4, larg, larg * 1.12, larg, larg * 0.6]
    for i, (x, y) in enumerate(zip(pts, pts[1:])):
        seg(m, b, q(*x), q(*y), 0.9 * e, ep[i] * e, lame, 0.9 * e)
        if i >= 2:                                                    # tranchant plus fin, dos dore
            seg(m, b, q(x[0], x[1] + ep[i] * 0.55), q(y[0], y[1] + ep[i] * 0.55), 0.4 * e, 1.3 * e, 'e_or' if lame != 'g_acier' else 'g_acier', 0.9 * e)
        if i in (0, 1):
            seg(m, b, q(x[0], x[1] - ep[i] * 0.3), q(y[0], y[1] - ep[i] * 0.3), 1.3 * e, 0.8 * e, garde, 0.5 * e)


def ankh(m, b, c, e, mat, coeur=None):
    """Croix de vie dans le plan (x, y) ; c : croisement des branches."""
    x, y, z = c
    seg(m, b, [x, y, z], [x, y - 7 * e, z], 1.6 * e, 1.5 * e, mat)
    for s in (1, -1):
        seg(m, b, [x, y, z], [x + s * 4.2 * e, y, z], 1.5 * e, 1.6 * e, mat)
        bloc(m, b, [x + s * 4.4 * e, y, z], [1.2 * e, 2.6 * e, 1.8 * e], mat)
        pts = [(0.4, 0.4), (2.6, 3.4), (3.0, 6.2), (1.6, 8.4), (0, 9.0)]
        for p, q in zip(pts, pts[1:]):
            seg(m, b, [x + s * p[0] * e, y + p[1] * e, z], [x + s * q[0] * e, y + q[1] * e, z], 1.5 * e, 1.4 * e, mat, 0.9 * e)
    if coeur:
        bloc(m, b, [x, y + 5.2 * e, z], [3.0 * e, 3.0 * e, 1.0 * e], coeur, (0, 0, 45))


def disque(m, b, c, r, mat, tour='e_or', ep=1.4):
    x, y, z = c
    for w, h in ((2, 0.9), (1.5, 1.5), (0.9, 2)):
        m.cube(b, [x - r * w / 2, y - r * h / 2, z - ep / 2], [r * w, r * h, ep], mat)
    if tour:
        for k in range(12):
            a = math.radians(k * 30 + 15)
            p = [x + math.sin(a - 0.27) * r * 1.08, y + math.cos(a - 0.27) * r * 1.08, z]
            q = [x + math.sin(a + 0.27) * r * 1.08, y + math.cos(a + 0.27) * r * 1.08, z]
            seg(m, b, p, q, ep * 1.4, 1.0, tour, 0.3)


def ousekh(m, b, y, z, r, rp, mat='g_ousekh', rangs=1, tombe=0.55, L=5.0, n=12):
    """Large collier : couronne de plaques autour du cou, penchees vers l'exterieur.  r : rayon en x, rp : en z."""
    for i in range(n):
        a = 2 * math.pi * (i + 0.5) / n
        x, zz = math.sin(a), math.cos(a)
        larg = 2 * math.pi * (r + 2.4) / n * 1.06
        for j in range(rangs):
            p = [x * (r + j * L * 0.8), y - j * L * tombe * 0.75, z + zz * (rp + j * L * 0.6)]
            m.segment(b, p, [x, -tombe, zz * 0.8], L, larg * (1 + j * 0.3), 0.9, mat)


def nemes(m, h, y, z, w, d, haut, mat='g_nemes', bord='e_or', pans=9.0, evase=1.5):
    """Coiffe rayee de pharaon.  (y, z) : haut du front ; w : largeur de la tete ; d : profondeur."""
    m.cube(h, [-w / 2 - 0.9, y - 0.2, z - 0.9], [w + 1.8, 1.7, d * 0.7], bord)                       # bandeau
    m.cube(h, [-w / 2 - 0.5, y + 1.0, z], [w + 1, haut * 0.6, d + 0.6], mat)
    m.cube(h, [-w / 2 + 0.7, y + 1.0 + haut * 0.55, z + 1], [w - 1.4, haut * 0.45, d - 1.6], mat)
    m.cube(h, [-w / 2 - 0.2, y - pans, z + d * 0.55], [w + 0.4, pans + 1.4, d * 0.45], mat)           # nuque
    for s in (1, -1):
        m.mirror_group('nemes')
        for i in range(3):                                            # ailes evasees de part et d'autre du visage
            q = P(s, w / 2 + 0.2 + i * evase, y + 0.8 - i * 1.4, z + d * 0.42 + i * 0.4)
            m.segment(h, q, [s * (0.34 - i * 0.05), -1, -0.02], pans * (1.0 - i * 0.12), 1.8 + (2 - i) * 0.3, d * (0.62 - i * 0.1), mat)
        m.segment(h, P(s, w / 2 + 0.6, y - pans + 1.8, z + d * 0.2), [s * -0.12, -1, -0.18], pans * 0.95, w * 0.3, 1.5, mat)   # pan sur la poitrine
        m.segment(h, P(s, w / 2 + 0.6 - pans * 0.1, y - pans * 1.8 + 1.2, z + d * 0.02), [s * -0.12, -1, -0.18], 1.3, w * 0.33, 1.9, bord)
        m.mirror_group(None)
    octo(m, h, [0, y - pans + 1, z + d * 0.9], [0, y - pans * 1.9, z + d * 1.05], w * 0.34, w * 0.3, mat)        # tresse du dos
    bloc(m, h, [0, y - pans * 1.95, z + d * 1.06], [w * 0.4, 1.4, w * 0.36], bord)


def uraeus(m, h, p, e=1.0, mat='e_or', oeil='g_soleil'):
    x, y, z = p
    pts = [[x, y - 1.4 * e, z + 0.4 * e], [x, y + 1.0 * e, z - 1.5 * e], [x, y + 3.6 * e, z - 1.3 * e], [x, y + 5.2 * e, z - 2.0 * e]]
    for a, b in zip(pts, pts[1:]):
        seg(m, h, a, b, 1.3 * e, 1.3 * e, mat, 0.4 * e)
    m.cube(h, [x - 1.6 * e, y + 1.4 * e, z - 1.2 * e], [3.2 * e, 2.8 * e, 0.7 * e], 'g_lapis')
    m.cube(h, [x - 0.8 * e, y + 4.6 * e, z - 4.0 * e], [1.6 * e, 1.2 * e, 2.6 * e], mat)
    m.cube(h, [x - 0.95 * e, y + 5.1 * e, z - 3.5 * e], [1.9 * e, 0.5 * e, 0.8 * e], oeil)


def main_(m, b, p, d, s, mat, ongle, e=1.0, ouverte=False):
    """Main : paume et quatre doigts replies (ou ouverts)."""
    n = math.sqrt(sum(x * x for x in d))
    d = [x / n for x in d]
    q = [p[k] + d[k] * 3.0 * e for k in range(3)]
    seg(m, b, p, q, 2.6 * e, 3.2 * e, mat)
    for i in range(3):
        o = (i - 1) * 1.1 * e
        a = [q[0], q[1] + o * abs(d[2]), q[2] + o * abs(d[1])]
        if ouverte:
            f = [d[0] + s * 0.1, d[1] + 0.5 * (i - 1) * abs(d[2]) + 0.15, d[2] + 0.5 * (i - 1) * abs(d[1])]
            _, r = m.segment(b, a, f, 2.6 * e, 0.9 * e, 0.9 * e, mat)
            m.horn(b, r, [f[0], f[1] + 0.3, f[2]], 2.2 * e, 0.8 * e, ongle, parts=2)
        else:
            _, r = m.segment(b, a, [d[0] - s * 0.8, d[1], d[2]], 1.9 * e, 1.0 * e, 1.0 * e, mat)
            m.segment(b, r, [-s, -d[1] * 0.6, -d[2] * 0.6], 1.6 * e, 0.9 * e, 0.9 * e, ongle)
    m.segment(b, [p[0] - s * 1.2 * e, p[1] + 0.4 * e, p[2] - 0.6 * e], [d[0] - s * 0.6, d[1] * 0.7 + 0.2, d[2] - 0.5], 2.6 * e, 1.0 * e, 1.0 * e, mat)


def crane(m, h, y, z, e=1.0, os_='g_os', oeil='g_oeil_ame', dents='g_os2'):
    """Crane decharne.  (y, z) : base arriere de la machoire haute ; largeur 8 e, regard vers -z."""
    def c(b, x0, y0, z0, w, hh, d, mat, rot=None):
        o = [x0 * e, y + y0 * e, z + z0 * e]
        t = [w * e, hh * e, d * e]
        m.cube(b, o, t, mat, **(dict(pivot=[o[k] + t[k] / 2 for k in range(3)], rotation=rot) if rot else {}))
    c(h, -3.9, 3.0, -8.0, 7.8, 5.4, 8.4, os_)
    c(h, -3.2, 7.8, -7.2, 6.4, 1.2, 7.0, os_)
    c(h, -4.3, 5.6, -8.6, 8.6, 1.5, 3.0, os_)                          # arcade
    c(h, -3.3, 3.2, -8.2, 6.6, 2.6, 0.6, 'g_noir')                     # orbites
    c(h, -0.7, 2.6, -8.9, 1.4, 3.4, 1.2, os_)
    c(h, -0.65, 1.7, -8.7, 1.3, 1.4, 0.8, 'g_noir')
    c(h, -2.9, 0.2, -8.3, 5.8, 2.6, 6.0, os_)
    c(h, -2.4, -0.6, -8.4, 4.8, 1.0, 0.7, dents)
    c(h, -2.3, -0.9, -7.6, 4.6, 1.4, 5.4, 'g_noir')
    m.bone('machoire', h, [0, y + 1.4 * e, z - 2.6 * e])
    c('machoire', -2.2, -1.4, -7.5, 4.4, 0.7, 5.0, 'g_noir')
    c('machoire', -2.7, -2.7, -8.2, 5.4, 1.6, 5.4, os_)
    c('machoire', -2.2, -1.5, -8.1, 4.4, 1.0, 0.7, dents)
    for s in (1, -1):
        m.mirror_group('cr')
        c(h, 2.0 if s > 0 else -3.2, 3.8, -8.6, 1.2, 1.2, 0.6, oeil)
        seg(m, h, P(s, 3.6 * e, y + 3.0 * e, z - 7.6 * e), P(s, 4.1 * e, y + 2.4 * e, z - 3.4 * e), 1.1 * e, 1.5 * e, os_)      # pommette
        seg(m, 'machoire', P(s, 2.6 * e, y + 1.6 * e, z - 2.8 * e), P(s, 2.5 * e, y - 2.0 * e, z - 4.0 * e), 1.0 * e, 1.8 * e, os_)
        m.mirror_group(None)
