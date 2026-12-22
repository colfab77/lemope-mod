"""Formes communes aux geants et aux trolls : meches en manteau, tresses, mains a cinq doigts, bouclier de planches."""
import math
import matieres_geants  # noqa: F401
from formes_epique import P, cote, plume, chaine  # noqa: F401


def bloc(m, b, centre, taille, mat, rot=None, **kw):
    """Pave donne par son centre, tourne autour de ce centre."""
    o = [centre[i] - taille[i] / 2 for i in range(3)]
    if rot:
        kw.update(pivot=list(centre), rotation=list(rot))
    return m.cube(b, o, list(taille), mat, **kw)


def manteau(m, b, centre, rx, rz, n, L, larg, mats, evase=0.22, a0=0, a1=360, decale=0.0):
    """Rang de meches (ou de pans) qui pendent autour d'un axe vertical (angle 0 = dos, 180 = face)."""
    for k in range(n):
        t = math.radians(a0 + (a1 - a0) * (k + 0.5 + decale) / n)
        si, co = math.sin(t), math.cos(t)
        x = math.copysign(abs(si) ** 0.65, si) * rx
        z = math.copysign(abs(co) ** 0.65, co) * rz
        plume(m, b, [centre[0] + x, centre[1] - (k % 2) * 0.7, centre[2] + z], [si * evase, -1, co * evase], L * (1.0 if k % 2 else 0.9), larg, mats[k % len(mats)])


def ceinture(m, b, centre, rx, rz, h, mat, ep=1.0, n=14):
    """Anneau de plaques autour du corps."""
    for k in range(n):
        t0, t1 = 2 * math.pi * k / n, 2 * math.pi * (k + 1) / n
        q = [[centre[0] + math.copysign(abs(math.sin(t)) ** 0.7, math.sin(t)) * rx, centre[1], centre[2] + math.copysign(abs(math.cos(t)) ** 0.7, math.cos(t)) * rz] for t in (t0, t1)]
        d = [q[1][i] - q[0][i] for i in range(3)]
        L = math.sqrt(sum(x * x for x in d))
        m.segment(b, [q[0][i] - d[i] / L * 0.3 for i in range(3)], d, L + 0.6, ep, h, mat)


def tresse(m, b, p, d, L, e, mat, bout, anneau='v_or', noeuds=5, courbe=(0, 0, 0)):
    """Natte epaisse : noeuds en losange qui alternent, bague, puis toupet libre."""
    p, d = list(p), list(d)
    pas = L / noeuds
    for k in range(noeuds):
        g = math.sqrt(sum(x * x for x in d))
        u = [x / g for x in d]
        w = e * (1 - 0.09 * k)
        m.segment(b, p, u, pas + 0.5, w, w * 0.8, mat, roll=(16 if k % 2 else -16))
        p = [p[i] + u[i] * pas for i in range(3)]
        d = [u[i] + courbe[i] for i in range(3)]
    w = e * (1 - 0.09 * noeuds)
    if anneau:
        m.segment(b, p, u, 1.8, w + 0.7, w + 0.5, anneau)
    q = [p[i] + u[i] * 1.2 for i in range(3)]
    for ro in (0, 90):
        plume(m, b, q, u, e * 1.7, w * 1.6, bout, roll=ro)
    return p


def poing(m, b, s, c, mats, e=1.0):
    """Main fermee sur un manche vertical passant par c (dans le repere du bras, doigts vers l'avant)."""
    peau, ongle = mats
    x, y, z = c
    bloc(m, b, [x + s * 1.9 * e, y, z + 0.4], [3.0 * e, 6.8 * e, 6.4 * e], peau)               # paume, dos de la main dehors
    for k in range(4):
        yk = y + (1.5 - k) * 1.75 * e
        bloc(m, b, [x + s * 0.4 * e, yk, z - 3.4 * e], [5.4 * e, 1.65 * e, 2.0 * e], peau)      # premiere phalange, devant
        bloc(m, b, [x - s * 2.2 * e, yk, z - 1.5 * e], [1.8 * e, 1.55 * e, 4.0 * e], peau)      # retour des doigts
    bloc(m, b, [x - s * 0.6 * e, y + 3.4 * e, z + 1.6 * e], [4.6 * e, 2.1 * e, 2.6 * e], peau, (0, s * 22, 0))
    bloc(m, b, [x - s * 2.6 * e, y + 3.4 * e, z - 0.4 * e], [1.7 * e, 1.9 * e, 3.2 * e], peau)
    bloc(m, b, [x - s * 3.4 * e, y + 3.5 * e, z - 0.8 * e], [0.4 * e, 1.3 * e, 1.6 * e], ongle)


def main_ouverte(m, b, s, c, mats, e=1.0, L=1.0, griffes=False):
    """Main pendante a quatre doigts et un pouce, legerement repliee vers l'avant."""
    peau, clair, ongle = mats
    x, y, z = c
    bloc(m, b, [x, y - 2.6 * e, z], [3.0 * e, 6.0 * e, 7.0 * e], peau)
    for k in range(4):
        zz = z + (-2.7 + k * 1.8) * e
        l1, l2 = 4.2 * e * L * (1, 1.12, 1.05, .85)[k], 3.4 * e * L * (1, 1.12, 1.05, .85)[k]
        _, f = m.segment(b, [x, y - 5.2 * e, zz], [s * 0.10, -1, (k - 1.5) * 0.10 - 0.05], l1 + 0.3, 1.9 * e, 1.7 * e, peau)
        _, g = m.segment(b, f, [-s * 0.42, -1, (k - 1.5) * 0.05 - 0.06], l2, 1.7 * e, 1.5 * e, clair)
        if griffes:
            m.horn(b, g, [-s * 0.5, -1, -0.1], 2.4 * e, 1.3 * e, ongle, parts=2)
        else:
            bloc(m, b, [g[0] + s * 0.75 * e, g[1] + 1.0 * e, g[2]], [0.4 * e, 1.5 * e, 1.2 * e], ongle)
    _, f = m.segment(b, [x - s * 0.8 * e, y - 1.6 * e, z - 3.0 * e], [-s * 0.45, -0.8, -0.85], 3.8 * e * L, 2.1 * e, 2.0 * e, peau)
    _, g = m.segment(b, f, [-s * 0.3, -1, -0.35], 2.8 * e * L, 1.8 * e, 1.7 * e, clair)
    if griffes:
        m.horn(b, g, [-s * 0.3, -1, -0.2], 2.2 * e, 1.3 * e, ongle, parts=2)


def bouclier(m, b, c, R, mat, dos='v_bois', fer='v_fer', umbo='v_or', n=9, breches=()):
    """Bouclier rond de planches, face vers -Z, centre en c ; breches : planches dont le bas est casse."""
    x, y, z = c
    l = 2 * R / n
    for k in range(n):
        u = (k + 0.5) * l - R
        H = math.sqrt(max(0, R * R - (abs(u) - l * 0.2) ** 2))
        bas = H * (0.55 if k in breches else 1)
        m.cube(b, [x + u - l / 2 + 0.06, y - bas, z - 0.5 + (k % 2) * 0.12], [l - 0.12, H + bas, 1.0], dos)
    m.cube(b, [x - R, y - R, z - 0.75], [2 * R, 2 * R, 0.1], mat, faces=['north'])
    N = 18
    for k in range(N):
        a0, a1 = 2 * math.pi * k / N, 2 * math.pi * (k + 1) / N
        p, q = [x + math.sin(a0) * R, y + math.cos(a0) * R, z - 0.1], [x + math.sin(a1) * R, y + math.cos(a1) * R, z - 0.1]
        d = [q[i] - p[i] for i in range(3)]
        m.segment(b, p, d, math.dist(p, q) + 0.3, 1.8, 1.5, fer)
        if k % 3 == 0:
            bloc(m, b, [x + math.sin(a0) * (R - 0.1), y + math.cos(a0) * (R - 0.1), z - 0.9], [1.5, 1.5, 1.0], umbo, (0, 0, -math.degrees(a0)))
    r = R * 0.26
    for ro in (0, 45):
        bloc(m, b, [x, y, z - 1.2], [2 * r, 2 * r, 1.4], fer, (0, 0, ro))
        bloc(m, b, [x, y, z - 2.2], [1.35 * r, 1.35 * r, 1.6], umbo, (0, 0, ro))
    m.horn(b, [x, y, z - 2.8], [0, 0, -1], r * 0.9, r * 0.7, umbo, parts=2)
