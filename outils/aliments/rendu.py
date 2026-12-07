"""Petit rendu 3/4 (orthographique) des modeles de blocs JSON de Minecraft.

Usage : python3 rendu.py <dossier assets/lemopemodv2> sortie.png nom_modele [nom_modele...]
Un nom peut etre 'block/pain' ou 'custom/pain'. Sert seulement aux apercus.
"""
import json, math, os, sys
from PIL import Image, ImageDraw, ImageFont

OMBRE = {'up': 1.0, 'down': 0.5, 'north': 0.8, 'south': 0.8, 'east': 0.62, 'west': 0.62}


def charger_modele(assets, nom):
    d = json.load(open(os.path.join(assets, 'models', nom + '.json')))
    tex = {}
    elems = None
    while True:
        for k, v in d.get('textures', {}).items():
            tex.setdefault(k, v)
        if elems is None and 'elements' in d:
            elems = d['elements']
        p = d.get('parent')
        if not p or not p.startswith('lemopemodv2:'):
            break
        d = json.load(open(os.path.join(assets, 'models', p.split(':')[1] + '.json')))
    return elems or [], tex


def image_tex(assets, tex, ref):
    seen = 0
    while ref.startswith('#') and seen < 5:
        ref = tex.get(ref[1:], '')
        seen += 1
    if ':' in ref:
        ref = ref.split(':')[1]
    ch = os.path.join(assets, 'textures', ref + '.png')
    if not os.path.exists(ch):
        return None
    im = Image.open(ch).convert('RGBA')
    if im.height > im.width:  # texture animee : premiere image
        im = im.crop((0, 0, im.width, im.width))
    return im


def rot(p, r):
    if not r:
        return p
    a = math.radians(r['angle'])
    o = r['origin']
    x, y, z = p[0] - o[0], p[1] - o[1], p[2] - o[2]
    c, s = math.cos(a), math.sin(a)
    if r['axis'] == 'y':
        x, z = x * c + z * s, -x * s + z * c
    elif r['axis'] == 'x':
        y, z = y * c - z * s, y * s + z * c
    else:
        x, y = x * c - y * s, x * s + y * c
    return (x + o[0], y + o[1], z + o[2])


def coins_face(f, t, nom):
    x1, y1, z1 = f
    x2, y2, z2 = t
    # (haut-gauche, haut-droite, bas-gauche) dans l'ordre des uv
    return {
        'north': ((x2, y2, z1), (x1, y2, z1), (x2, y1, z1)),
        'south': ((x1, y2, z2), (x2, y2, z2), (x1, y1, z2)),
        'west': ((x1, y2, z1), (x1, y2, z2), (x1, y1, z1)),
        'east': ((x2, y2, z2), (x2, y2, z1), (x2, y1, z2)),
        'up': ((x1, y2, z1), (x2, y2, z1), (x1, y2, z2)),
        'down': ((x1, y1, z2), (x2, y1, z2), (x1, y1, z1)),
    }[nom]


def uv_auto(f, t, nom):
    x1, y1, z1 = f
    x2, y2, z2 = t
    return {'north': [16 - x2, 16 - y2, 16 - x1, 16 - y1], 'south': [x1, 16 - y2, x2, 16 - y1],
            'west': [z1, 16 - y2, z2, 16 - y1], 'east': [16 - z2, 16 - y2, 16 - z1, 16 - y1],
            'up': [x1, z1, x2, z2], 'down': [x1, 16 - z2, x2, 16 - z1]}[nom]


def rendre(assets, nom, taille=256, yaw=-35, pitch=30, angle=None):
    elems, tex = charger_modele(assets, nom)
    ya, pa = math.radians(yaw), math.radians(pitch)
    S = taille / 26.0

    def proj(p):
        x, y, z = p[0] - 8, p[1] - 8, p[2] - 8
        x, z = x * math.cos(ya) - z * math.sin(ya), x * math.sin(ya) + z * math.cos(ya)
        y, z = y * math.cos(pa) - z * math.sin(pa), y * math.sin(pa) + z * math.cos(pa)
        return (taille / 2 + x * S, taille * 0.55 - y * S, -z)

    faces = []
    for e in elems:
        for fn, fd in e.get('faces', {}).items():
            img = image_tex(assets, tex, fd.get('texture', ''))
            if img is None:
                continue
            c = [rot(p, e.get('rotation')) for p in coins_face(e['from'], e['to'], fn)]
            P = [proj(p) for p in c]
            # normale ecran (face vue ?)
            ax, ay = P[1][0] - P[0][0], P[1][1] - P[0][1]
            bx, by = P[2][0] - P[0][0], P[2][1] - P[0][1]
            cr = ax * by - ay * bx
            if cr <= 1e-6:
                continue
            depth = sum(p[2] for p in P) / 3 + (P[1][2] + P[2][2] - P[0][2]) / 3
            uv = fd.get('uv') or uv_auto(e['from'], e['to'], fn)
            faces.append((depth, P, uv, fd.get('rotation', 0), img, OMBRE[fn]))
    import numpy as np
    col = np.zeros((taille, taille, 4), np.uint8)
    zb = np.full((taille, taille), 1e9)
    for _, P, uv, r, img, sh in faces:
        W, H = img.size
        arr = np.asarray(img).astype(np.float32)
        arr[..., :3] *= sh
        u1, v1, u2, v2 = uv[0] * W / 16, uv[1] * H / 16, uv[2] * W / 16, uv[3] * H / 16
        tc = [(u1, v1), (u2, v1), (u2, v2), (u1, v2)]
        k = (r // 90) % 4
        tc = tc[k:] + tc[:k]
        T0, T1, T3 = tc[0], tc[1], tc[3]
        e1 = (P[1][0] - P[0][0], P[1][1] - P[0][1])
        e2 = (P[2][0] - P[0][0], P[2][1] - P[0][1])
        det = e1[0] * e2[1] - e1[1] * e2[0]
        xs = [P[0][0], P[1][0], P[2][0], P[0][0] + e1[0] + e2[0]]
        ys = [P[0][1], P[1][1], P[2][1], P[0][1] + e1[1] + e2[1]]
        x0, x1 = max(0, int(min(xs))), min(taille - 1, int(max(xs)) + 1)
        y0, y1 = max(0, int(min(ys))), min(taille - 1, int(max(ys)) + 1)
        if x1 <= x0 or y1 <= y0:
            continue
        Y, X = np.mgrid[y0:y1 + 1, x0:x1 + 1] + 0.5
        dx, dy = X - P[0][0], Y - P[0][1]
        a = (dx * e2[1] - dy * e2[0]) / det
        b = (dy * e1[0] - dx * e1[1]) / det
        ins = (a >= -1e-3) & (a <= 1.001) & (b >= -1e-3) & (b <= 1.001)
        d = P[0][2] + a * (P[1][2] - P[0][2]) + b * (P[2][2] - P[0][2])
        tu = T0[0] + a * (T1[0] - T0[0]) + b * (T3[0] - T0[0])
        tv = T0[1] + a * (T1[1] - T0[1]) + b * (T3[1] - T0[1])
        iu = np.clip(np.floor(np.minimum(tu, np.nextafter(max(T0[0], T1[0]), 0) if False else tu)).astype(int), 0, W - 1)
        iv = np.clip(np.floor(tv).astype(int), 0, H - 1)
        iu = np.clip(np.where(tu >= W, W - 1, iu), 0, W - 1)
        px = arr[iv, iu]
        ok = ins & (px[..., 3] > 100) & (d < zb[y0:y1 + 1, x0:x1 + 1] - 1e-4)
        zb[y0:y1 + 1, x0:x1 + 1][ok] = d[ok]
        col[y0:y1 + 1, x0:x1 + 1][ok] = np.concatenate([np.clip(px[..., :3], 0, 255), np.full(px.shape[:2] + (1,), 255)], -1)[ok].astype(np.uint8)
    im = Image.fromarray(col, 'RGBA')
    return im


def planche(assets, noms, chemin, taille=256, titres=None, cols=None):
    cols = cols or min(len(noms), 6)
    rows = (len(noms) + cols - 1) // cols
    out = Image.new('RGB', (cols * taille, rows * (taille + 26)), (52, 58, 70))
    d = ImageDraw.Draw(out)
    try:
        f = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', 16)
    except Exception:
        f = None
    for i, n in enumerate(noms):
        x, y = (i % cols) * taille, (i // cols) * (taille + 26)
        r = rendre(assets, n, taille)
        out.paste(r, (x, y), r)
        d.text((x + 8, y + taille + 3), (titres[i] if titres else n.split('/')[-1]), fill=(235, 235, 235), font=f)
    out.save(chemin)


if __name__ == '__main__':
    planche(sys.argv[1], sys.argv[3:], sys.argv[2])
