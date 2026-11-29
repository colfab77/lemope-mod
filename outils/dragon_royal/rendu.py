"""Petit moteur de rendu (sans carte graphique) pour les apercus des modeles."""
import math
import numpy as np
from PIL import Image, ImageFilter


def view_matrix(yaw, pitch):
    """Camera orthographique. yaw 0 = on regarde la bete de face (depuis -Z)."""
    a, b = math.radians(yaw), math.radians(pitch)
    # rotation monde -> camera : d'abord yaw autour de Y, puis pitch autour de X
    Ry = np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]])
    Rx = np.array([[1, 0, 0], [0, math.cos(b), -math.sin(b)], [0, math.sin(b), math.cos(b)]])
    return Rx @ Ry


def render(quads, textures, size, yaw, pitch, glow_textures=None, bg=None, fit=None, ss=2):
    """quads : liste de (4 sommets, 4 uv, id_texture). Renvoie une image PIL RGBA."""
    W, H = size[0] * ss, size[1] * ss
    V = view_matrix(yaw, pitch)
    allv = np.array([v for q in quads for v in q[0]], float)
    cam = allv @ V.T
    if fit is None:
        lo, hi = cam.min(0), cam.max(0)
        fit = (lo, hi)
    lo, hi = fit
    sc = min(W * 0.9 / (hi[0] - lo[0]), H * 0.86 / (hi[1] - lo[1]))
    cx, cy = (lo[0] + hi[0]) / 2, (lo[1] + hi[1]) / 2

    color = np.zeros((H, W, 3), float)
    glowbuf = np.zeros((H, W, 3), float)
    zbuf = np.full((H, W), -1e9)
    covered = np.zeros((H, W), bool)
    light = np.array([0.35, 0.85, -0.45])
    light /= np.linalg.norm(light)
    light2 = np.array([-0.5, 0.3, 0.6])
    light2 /= np.linalg.norm(light2)

    texs = [t.astype(float) for t in textures]
    glows = [g.astype(float) if g is not None else None for g in (glow_textures or [None] * len(textures))]
    for verts, uvs, tid in quads:
        P = np.array(verts, float)
        C = P @ V.T
        n = np.cross(P[1] - P[0], P[2] - P[0])
        if np.linalg.norm(n) < 1e-9:
            n = np.cross(P[2] - P[0], P[3] - P[0])
        nn = np.linalg.norm(n)
        if nn < 1e-9:
            continue
        n = n / nn
        lam = 0.5 + 0.38 * abs(np.dot(n, light)) + 0.14 * abs(np.dot(n, light2))
        sx = (C[:, 0] - cx) * sc + W / 2
        sy = H / 2 - (C[:, 1] - cy) * sc
        sz = -C[:, 2]  # plus grand = plus proche (on regarde vers +Z camera)
        tex = texs[tid]
        gl = glows[tid]
        th, tw = tex.shape[:2]
        UV = np.array(uvs, float)
        for tri in ((0, 1, 2), (0, 2, 3)):
            x0, x1, x2 = sx[list(tri)]
            y0, y1, y2 = sy[list(tri)]
            minx, maxx = int(max(0, math.floor(min(x0, x1, x2)))), int(min(W - 1, math.ceil(max(x0, x1, x2))))
            miny, maxy = int(max(0, math.floor(min(y0, y1, y2)))), int(min(H - 1, math.ceil(max(y0, y1, y2))))
            if minx > maxx or miny > maxy:
                continue
            den = (y1 - y2) * (x0 - x2) + (x2 - x1) * (y0 - y2)
            if abs(den) < 1e-9:
                continue
            ys, xs = np.mgrid[miny:maxy + 1, minx:maxx + 1]
            px, py = xs + 0.5, ys + 0.5
            w0 = ((y1 - y2) * (px - x2) + (x2 - x1) * (py - y2)) / den
            w1 = ((y2 - y0) * (px - x2) + (x0 - x2) * (py - y2)) / den
            w2 = 1 - w0 - w1
            inside = (w0 >= -1e-4) & (w1 >= -1e-4) & (w2 >= -1e-4)
            if not inside.any():
                continue
            z = w0 * sz[tri[0]] + w1 * sz[tri[1]] + w2 * sz[tri[2]]
            u = w0 * UV[tri[0], 0] + w1 * UV[tri[1], 0] + w2 * UV[tri[2], 0]
            v = w0 * UV[tri[0], 1] + w1 * UV[tri[1], 1] + w2 * UV[tri[2], 1]
            ui = np.clip(np.floor(u).astype(int), 0, tw - 1)
            vi = np.clip(np.floor(v).astype(int), 0, th - 1)
            texel = tex[vi, ui]
            ok = inside & (texel[..., 3] > 25)
            sub = zbuf[miny:maxy + 1, minx:maxx + 1]
            ok &= z > sub + 1e-4
            if not ok.any():
                continue
            sub[ok] = z[ok]
            cb = color[miny:maxy + 1, minx:maxx + 1]
            cb[ok] = texel[ok][:, :3] * lam
            covered[miny:maxy + 1, minx:maxx + 1] |= ok
            gb = glowbuf[miny:maxy + 1, minx:maxx + 1]
            if gl is not None:
                g = gl[vi, ui]
                gm = ok & (g[..., 3] > 0)
                gb[ok] = 0
                gb[gm] = g[gm][:, :3]
                cb[gm] = np.maximum(cb[gm], g[gm][:, :3])
            else:
                gb[ok] = 0

    # fond
    if bg is None:
        yy = np.linspace(0, 1, H)[:, None, None]
        bgc = np.array([30, 26, 38]) * (1 - yy) + np.array([10, 9, 14]) * yy
        bgc = np.repeat(bgc, W, 1)
    else:
        bgc = bg
    img = np.where(covered[..., None], color, bgc)
    # halo des yeux et de l'ame
    if glowbuf.max() > 0:
        gim = Image.fromarray(np.clip(glowbuf, 0, 255).astype(np.uint8))
        halo = np.array(gim.filter(ImageFilter.GaussianBlur(10 * ss)), float) * 1.6
        halo2 = np.array(gim.filter(ImageFilter.GaussianBlur(3 * ss)), float) * 0.8
        img = img + halo + halo2
    img = np.clip(img, 0, 255).astype(np.uint8)
    out = Image.fromarray(img).resize(size, Image.LANCZOS)
    return out, fit
