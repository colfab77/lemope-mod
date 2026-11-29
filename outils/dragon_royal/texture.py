"""Range chaque face du modele dans la texture et la peint (style pixel Minecraft)."""
import math
import random
import numpy as np
from geo import face_dims, FACES

PAL = {
    # couleurs de base (R, G, B)
    'bone': (214, 204, 178),
    'bone_dark': (168, 152, 122),
    'skull': (205, 196, 170),
    'teeth': (226, 214, 160),
    'horn': (44, 38, 46),
    'claw': (30, 27, 33),
    'flesh': (98, 40, 52),
    'flesh_torn': (88, 38, 50),
    'membrane': (78, 62, 82),
    'armor': (34, 34, 42),
    'iron': (70, 70, 78),
    'gold': (196, 150, 52),
    'gem': (90, 255, 210),
    'banner': (96, 18, 26),
    'socket': (14, 10, 16),
    'eye': (110, 255, 220),
    'soul_core': (40, 190, 170),
    'soul_bright': (150, 255, 235),
}
GLOW = {'eye', 'gem', 'soul_core', 'soul_bright'}


def pack(model, start_w=512):
    """Rangement en etageres. Retourne (largeur, hauteur) de la texture."""
    rects = []
    shared = {}
    for b in model.bones:
        for c in b.cubes:
            faces = c.faces or list(FACES)
            for f in faces:
                w, h = face_dims(c, f)
                if w <= 0 or h <= 0:
                    continue
                key = (c.uvkey, f) if c.uvkey else None
                rects.append((c, f, max(1, math.ceil(w - 1e-6)), max(1, math.ceil(h - 1e-6)), key))
    rects.sort(key=lambda r: (-r[3], -r[2]))
    W = start_w
    x = y = rowh = 0
    placed = {}
    paint_list = []
    for c, f, w, h, key in rects:
        if key and key in placed:
            u, v, pw, ph = placed[key]
            c.uv[f] = ((u, v), face_dims(c, f))
            continue
        if x + w > W - 2:
            x = 0
            y += rowh
            rowh = 0
        u, v = x, y
        x += w
        rowh = max(rowh, h)
        if key:
            placed[key] = (u, v, w, h)
        c.uv[f] = ((u, v), face_dims(c, f))
        paint_list.append((c, f, u, v, w, h))
    H = y + rowh + 2
    Hp = 1
    while Hp < H:
        Hp *= 2
    return W, Hp, paint_list


def noise2(w, h, seed, scale):
    rng = np.random.RandomState(seed % 2**31)
    gw, gh = max(2, int(w / scale) + 2), max(2, int(h / scale) + 2)
    g = rng.rand(gh, gw)
    ys = np.linspace(0, gh - 1.001, h)
    xs = np.linspace(0, gw - 1.001, w)
    y0 = ys.astype(int)
    x0 = xs.astype(int)
    fy = (ys - y0)[:, None]
    fx = (xs - x0)[None, :]
    a = g[y0][:, x0]
    b = g[y0][:, x0 + 1]
    c = g[y0 + 1][:, x0]
    d = g[y0 + 1][:, x0 + 1]
    return a * (1 - fx) * (1 - fy) + b * fx * (1 - fy) + c * (1 - fx) * fy + d * fx * fy


def paint_face(img, glow, c, f, u, v, w, h):
    mat = c.mat
    rng = np.random.RandomState(c.seed * 7 + hash(f) % 1000)
    base = np.array(PAL[mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    n1 = noise2(w, h, c.seed * 13 + 1, 3)
    n2 = rng.rand(h, w)
    edge = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    shade = 1.0 + (n1 - 0.5) * 0.25 + (n2 - 0.5) * 0.12

    if mat in ('bone', 'bone_dark', 'skull', 'teeth'):
        # os : bords plus sombres, taches de crasse, fissures
        shade = shade - (edge == 0) * 0.16
        grime = noise2(w, h, c.seed * 5 + 9, 5) > 0.72
        col = col * (1 - grime[..., None] * 0.22) + grime[..., None] * np.array([-8, 4, -6])
        if w > 4 and h > 4:
            for _ in range(max(1, (w * h) // 90)):
                cx, cy = rng.randint(0, w), rng.randint(0, h)
                for _k in range(rng.randint(3, 8)):
                    if 0 <= cx < w and 0 <= cy < h:
                        col[cy, cx] *= 0.62
                    cx += rng.randint(-1, 2)
                    cy += 1
        if mat == 'skull':
            # visage de petit crane
            if w >= 4 and h >= 4 and f in ('north', 'south', 'east', 'west'):
                col[1, 0] = col[1, 3] = PAL['socket']
                col[1, 1] = col[1, 2] = (40, 30, 30)
                col[3, 1:3] = (120, 110, 95)
    elif mat in ('horn', 'claw'):
        g = (yy / max(1, h - 1)) if f in ('north', 'south', 'east', 'west') else xx / max(1, w - 1)
        col = col * (1.25 - 0.35 * g[..., None])
        stripes = (yy % 3 == 0)
        col = col * (1 - stripes[..., None] * 0.15)
        col = col + np.array([12, 0, 18]) * (n1[..., None] > 0.65)
    elif mat in ('flesh', 'flesh_torn'):
        sinew = (np.sin(xx * 1.3 + n1 * 6) > 0.6)
        col = col * (1 - sinew[..., None] * 0.25) + sinew[..., None] * np.array([30, 6, 10])
        rot = noise2(w, h, c.seed * 3 + 2, 2.5) > 0.7
        col = np.where(rot[..., None], np.array([70, 74, 40.0]), col)
        if mat == 'flesh_torn':
            holes = noise2(w, h, c.seed * 11 + 4, 2.2)
            # bas dechire en lambeaux
            tear = (h - 1 - yy) < (noise2(w, 1, c.seed + 77, 1.5)[0][None, :] * h * 0.55)
            alpha = np.where((holes > 0.6) | tear, 0, 255)
    elif mat == 'membrane':
        veins = (np.abs(np.sin((xx + yy * 0.4) * 0.45 + n1 * 4)) < 0.12)
        col = col * (1 - veins[..., None] * 0.35) + veins[..., None] * np.array([20, 0, 10])
        col = col * (1 + (n1[..., None] - 0.5) * 0.4)
        holes = noise2(w, h, c.seed * 17 + 3, 4.0)
        holes2 = noise2(w, h, c.seed * 19 + 5, 1.6)
        alpha = np.where((holes > 0.74) | ((holes > 0.62) & (holes2 > 0.6)), 0, 255)
        # bords de trous brunis
        rim = (holes > 0.58) & (alpha > 0)
        col = np.where(rim[..., None], col * 0.55, col)
    elif mat in ('armor', 'iron'):
        brushed = (n2 - 0.5) * 0.18
        shade = 1 + brushed
        trim = (edge <= (1 if min(w, h) > 5 else 0)) & (min(w, h) > 3)
        col = np.where(trim[..., None], np.array(PAL['gold'], float), col)
        if w > 6 and h > 6:
            for (rx, ry) in ((2, 2), (w - 3, 2), (2, h - 3), (w - 3, h - 3)):
                col[ry, rx] = (120, 96, 50)
            # rune gravee au centre
            cx, cy = w // 2, h // 2
            for d in range(-2, 3):
                if 0 <= cy + d < h:
                    col[cy + d, cx] = (60, 200, 170)
                if 0 <= cx + d < w:
                    col[cy, cx + d] = (60, 200, 170) if abs(d) < 2 else col[cy, cx + d]
    elif mat == 'gold':
        col = col * (1 + (n1[..., None] - 0.5) * 0.35)
        tarn = noise2(w, h, c.seed * 23, 2) > 0.75
        col = np.where(tarn[..., None], np.array([110, 96, 50.0]), col)
        shade = shade - (edge == 0) * 0.15
    elif mat == 'banner':
        col = col * (1 + (n1[..., None] - 0.5) * 0.3)
        border = (edge <= 1) & (yy < h * 0.75)
        col = np.where(border[..., None], np.array(PAL['gold'], float), col)
        # embleme : crane couronne en or
        cx, cy = w / 2, h * 0.36
        dx, dy = (xx + 0.5 - cx), (yy + 0.5 - cy)
        skull = ((dx / 4.5) ** 2 + (dy / 4.2) ** 2 < 1) | ((np.abs(dx) < 2.5) & (dy > 0) & (dy < 6.5))
        eyes = ((np.abs(np.abs(dx) - 1.8) < 1.0) & (np.abs(dy) < 1.0))
        crown = (dy < -4) & (dy > -7.5) & (np.abs(dx) < 4.5) & (((xx % 3) != 1) | (dy > -5.5))
        col = np.where((skull | crown)[..., None], np.array([214, 170, 70.0]), col)
        col = np.where(eyes[..., None], np.array([30, 6, 10.0]), col)
        tear = (h - 1 - yy) < (noise2(w, 1, c.seed + 5, 1.4)[0][None, :] * h * 0.4)
        holes = noise2(w, h, c.seed * 29, 2.5) > 0.8
        alpha = np.where(tear | (holes & (yy > h * 0.55)), 0, 255)
    elif mat in GLOW:
        swirl = np.sin(xx * 0.9 + yy * 0.6 + n1 * 5)
        col = col * (0.85 + 0.25 * swirl[..., None])
        if mat == 'soul_core':
            col = col * (0.7 + 0.5 * noise2(w, h, c.seed + 3, 2.5)[..., None])
    elif mat == 'socket':
        pass

    col = col * shade[..., None]
    col = np.clip(col, 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if mat in GLOW:
        glow[v:v + h, u:u + w, :3] = col
        glow[v:v + h, u:u + w, 3] = 255
    if mat == 'banner':
        pass


def paint(model, W, H, paint_list):
    img = np.zeros((H, W, 4), float)
    glow = np.zeros((H, W, 4), float)
    for c, f, u, v, w, h in paint_list:
        paint_face(img, glow, c, f, u, v, w, h)
    img[H - 2:, W - 2:] = 0
    return img.astype(np.uint8), glow.astype(np.uint8)
