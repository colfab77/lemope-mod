"""Rangement de texture a 2 texels par pixel de modele (les rats sont petits : il faut plus de detail)."""
import math
import commun  # noqa
from geo import face_dims, FACES

D = 2


def pack(model, W=256, D=None):
    D = D or globals()['D']
    rects = []
    for b in model.bones:
        for c in b.cubes:
            for f in (c.faces or list(FACES)):
                w, h = face_dims(c, f)
                if w <= 0 or h <= 0:
                    continue
                key = (c.uvkey, f) if c.uvkey else None
                rects.append((c, f, max(1, math.ceil(w * D - 1e-6)), max(1, math.ceil(h * D - 1e-6)), key))
    rects.sort(key=lambda r: (-r[3], -r[2]))
    x = y = rowh = 0
    placed, paint_list = {}, []
    for c, f, w, h, key in rects:
        fw, fh = face_dims(c, f)
        if key and key in placed:
            u, v = placed[key]
            c.uv[f] = ((u, v), (fw * D, fh * D))
            continue
        if x + w > W - 2:
            x, y, rowh = 0, y + rowh, 0
        u, v = x, y
        x += w
        rowh = max(rowh, h)
        if key:
            placed[key] = (u, v)
        c.uv[f] = ((u, v), (fw * D, fh * D))
        paint_list.append((c, f, u, v, w, h))
    H = y + rowh + 2
    Hp = 1
    while Hp < H:
        Hp *= 2
    return W, Hp, paint_list
