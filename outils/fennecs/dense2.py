"""Rangement de texture : 2 texels par pixel, et 5 pour les oreilles (plans decoupes : bord net)."""
import math
import commun  # noqa
from geo import face_dims, FACES

FIN = {'f_ear_front': 5, 'f_ear_back': 5, 'f_ear_bloc': 4, 'f_ear_h': 6, 'f_ear_touffe': 6, 'f_ear_pointe': 6}


def pack(model, W=512, D=2):
    rects = []
    for b in model.bones:
        for c in b.cubes:
            d = FIN.get(c.mat, D)
            for f in (c.faces or list(FACES)):
                w, h = face_dims(c, f)
                if w <= 0 or h <= 0:
                    continue
                key = (c.uvkey, f) if c.uvkey else None
                rects.append((c, f, max(1, math.ceil(w * d - 1e-6)), max(1, math.ceil(h * d - 1e-6)), key, d))
    rects.sort(key=lambda r: (-r[3], -r[2]))
    x = y = rowh = 0
    placed, paint_list = {}, []
    for c, f, w, h, key, d in rects:
        fw, fh = face_dims(c, f)
        if key and key in placed:
            u, v = placed[key]
            c.uv[f] = ((u, v), (fw * d, fh * d))
            continue
        if x + w > W - 2:
            x, y, rowh = 0, y + rowh, 0
        u, v = x, y
        x += w
        rowh = max(rowh, h)
        if key:
            placed[key] = (u, v)
        c.uv[f] = ((u, v), (fw * d, fh * d))
        paint_list.append((c, f, u, v, w, h))
    H = y + rowh + 2
    Hp = 1
    while Hp < H:
        Hp *= 2
    return W, Hp, paint_list
