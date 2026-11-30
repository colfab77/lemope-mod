"""Petit solveur : cherche les rotations d'os qui amenent des points du modele a des positions voulues."""
import random
import commun  # noqa
import geo


def resoudre(m, os_libres, cibles, depart=None, fixe=None, iters=4000, pas=30.0, graine=1):
    """os_libres : liste de noms ; cibles : [(os, point_repos, voulu, poids)] ; renvoie {os: (rx, ry, rz)}."""
    R = random.Random(graine)
    x = {b: list((depart or {}).get(b, (0, 0, 0))) for b in os_libres}
    fixe = fixe or {}

    def cout(x):
        pose = dict(fixe)
        for b, r in x.items():
            pose[b] = (r[0], r[1], r[2], 0, 0, 0)
        T = geo.bone_transforms(m, pose)
        e = 0
        for b, p, v, w in cibles:
            q = T[b](p)
            e += w * sum((q[i] - v[i]) ** 2 for i in range(3) if v[i] is not None)
        return e
    best = cout(x)
    for it in range(iters):
        p = pas * (1 - it / iters) + 0.5
        b = R.choice(os_libres)
        k = R.randrange(3)
        old = x[b][k]
        x[b][k] = old + R.uniform(-p, p)
        c = cout(x)
        if c < best:
            best = c
        else:
            x[b][k] = old
    return {b: tuple(round(v, 1) for v in r) for b, r in x.items()}, best
