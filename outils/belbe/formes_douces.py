"""Volumes adoucis (meme methode que les dragons legendaires) : aretes chanfreinees et troncons qui s'affinent."""
from geo import Cube

CHAIR = ('b_hide', 'b_belly', 'b_marks')


def arrondir(m, mats=CHAIR, seuil=3.0):
    """Chaque cube de chair assez gros devient trois cubes emboites (un par axe) qui chanfreinent ses douze aretes."""
    for b in m.bones:
        neuf = []
        for c in b.cubes:
            if c.faces is not None or c.mat not in mats or min(c.size) < seuil:
                neuf.append(c)
                continue
            ch = min(1.5, max(0.5, 0.2 * min(c.size)))
            for i in range(3):
                o, s = list(c.origin), list(c.size)
                for ax in range(3):
                    if ax != i:
                        o[ax] += ch
                        s[ax] -= 2 * ch
                key = (c.uvkey, i) if c.uvkey is not None else None
                neuf.append(Cube(o, s, c.mat, pivot=c.pivot, rotation=c.rotation, faces=None, seed=c.seed * 3 + i, uvkey=key, mask=c.mask))
        b.cubes = neuf
    return m


def troncon(m, bone, xc, yc, za, zb, w, h, f, mat, n=3, dy=0.0):
    """Troncon de queue ou de cou qui s'affine de za (w x h) vers zb (w*f, h*f), en n pieces ; dy = pente totale."""
    for k in range(n):
        g = 1 - (1 - f) * (k + 0.5) / n
        z, z1 = za + (zb - za) * k / n, za + (zb - za) * (k + 1) / n
        a, b = min(z, z1), max(z, z1)
        ww, hh = w * g, h * g
        y = yc + dy * (k + 0.5) / n
        m.cube(bone, [xc - ww / 2, y - hh / 2, a - 0.3], [ww, hh, b - a + 0.6], mat)
