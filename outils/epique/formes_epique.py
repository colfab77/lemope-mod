"""Formes communes : plumes decoupees, chaines anguleuses, ailes ouvertes."""
import math
import matieres_epique  # noqa: F401


def P(s, x, y, z):
    return [s * x, y, z]


def cote(s):
    return 'l' if s > 0 else 'r'


def plume(m, b, p, d, L, larg, mat, roll=0, droit=False):
    """Plume plate de p vers d.  droit=False : large a l'horizontale ; True : sur la tranche (cretes, flancs)."""
    if droit:
        return m.segment(b, p, d, L, 0.3, larg, mat, roll=roll, faces=['east', 'west'])[1]
    return m.segment(b, p, d, L, larg, 0.3, mat, roll=roll, faces=['up', 'down'])[1]


def chaine(m, b, pts, tailles, mats, chev=0.8):
    """Volume anguleux : une poutre par troncon ; tailles = [(largeur, hauteur)], mats = une matiere ou une liste."""
    for i, (p, q) in enumerate(zip(pts, pts[1:])):
        d = [q[k] - p[k] for k in range(3)]
        L = math.sqrt(sum(x * x for x in d))
        n = [x / L for x in d]
        w, h = tailles[i]
        m.segment(b, [p[k] - n[k] * chev / 2 for k in range(3)], d, L + chev, w, h, mats if isinstance(mats, str) else mats[i])


def aile(m, s, parent, ep, longs, plumes, mats, os_mat, ep_os=3.0, montee=0.12, nb=(5, 6, 8), pas_couv=0.5):
    """Aile ouverte en 3 os (aile, aile2, aile3).  longs : longueur des 3 parties ; plumes : longueur des remiges
    (interieur, milieu, bout) ; mats = (petite couverture, grande couverture, remige du bras, remige du bout)."""
    pc, gc, rb, rm = mats
    noms = [n + '_' + cote(s) for n in ('aile', 'aile2', 'aile3')]
    recul = (-0.16, 0.1, 0.45)
    p, par, x_tot = list(ep), parent, sum(longs)
    fait = 0.0
    for i, nom in enumerate(noms):
        m.bone(nom, par, p)
        d = [s, montee * (1 - i * 0.5), recul[i]]
        L = longs[i]
        e = ep_os * (1 - 0.28 * i)
        _, fin = m.segment(nom, p, d, L + 0.6, e, e * 0.8, os_mat)
        for k in range(nb[i]):
            u = (k + 0.5) / nb[i]
            q = [p[j] + (fin[j] - p[j]) * u for j in range(3)]
            g = (fait + L * u) / x_tot                                   # 0 a l'epaule, 1 au bout
            Lr = plumes[0] + (plumes[1] - plumes[0]) * g if i < 2 else plumes[1] + (plumes[2] - plumes[1]) * math.sin(u * math.pi * 0.62)
            ang = 0.05 + 0.12 * g if i < 2 else 0.18 + u ** 1.3 * 1.75          # les doigts du bout s'ouvrent vers l'exterieur
            dr = [s * math.sin(min(ang, 1.5)), -0.04 + 0.02 * (k % 2), math.cos(min(ang, 1.5))]
            larg = L / nb[i] * (1.5 if i < 2 else 1.75)
            y = -0.35 * (k % 2)
            plume(m, nom, [q[0], q[1] - 0.6 + y, q[2]], dr, Lr, larg, rm if i == 2 else rb)
            plume(m, nom, [q[0], q[1] + 0.2 + y, q[2]], dr, Lr * 0.6, larg * 0.95, gc, roll=s * 3)
            plume(m, nom, [q[0], q[1] + 0.9 + y, q[2]], dr, Lr * 0.36, larg * 0.9, pc, roll=s * 3)
        fait += L
        p, par = fin, nom
    return p


def agrandir(m, e):
    for b in m.bones:
        b.pivot = [x * e for x in b.pivot]
        for c in b.cubes:
            c.origin = [x * e for x in c.origin]
            c.size = [x * e for x in c.size]
            if c.pivot:
                c.pivot = [x * e for x in c.pivot]
    return m
