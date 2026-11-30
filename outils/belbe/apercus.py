"""Images d'apercu (rendu logiciel) : planches de pelages, poses."""
import os
import numpy as np
from PIL import Image, ImageDraw, ImageFont
import geo
import anims
from rendu import render, view_matrix


def police(t):
    f = '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
    return ImageFont.truetype(f, t) if os.path.exists(f) else ImageFont.load_default()


def quads(m, p=None):
    return [(v, uv, 0) for v, uv, c in geo.world_quads(m, p)]


def belbe(m, imgs, A, dossier, vues=((35, 14),), prefixe='belbe'):
    os.makedirs(dossier, exist_ok=True)
    q = quads(m)
    for i, (yaw, pitch) in enumerate(vues):
        out = Image.new('RGB', (4 * 450, 2 * 400))
        V = view_matrix(yaw, pitch)
        P = np.array([v for qq in q for v in qq[0]]) @ V.T
        fit = (P.min(0), P.max(0))
        for k, (nom, (img, glow)) in enumerate(imgs.items()):
            im, _ = render(q, [img], (450, 400), yaw, pitch, glow_textures=[glow], fit=fit)
            ImageDraw.Draw(im).text((12, 8), nom, fill=(255, 220, 160), font=police(24))
            out.paste(im, ((k % 4) * 450, (k // 4) * 400))
        out.save(os.path.join(dossier, '%s_pelages_%d.png' % (prefixe, i)))
    img, glow = list(imgs.values())[0]
    poses = [('idle', 0.0), ('walk', 0.1), ('run', 0.1), ('attack', 0.4), ('cri', 0.7), ('death', 1.3)]
    Q = [quads(m, anims.pose(A[a], t)) for a, t in poses]
    V = view_matrix(90, 6)
    P = np.array([v for qq in Q for q2 in qq for v in q2[0]]) @ V.T
    fit = (P.min(0), P.max(0))
    out = Image.new('RGB', (3 * 600, 2 * 420))
    for k, (qq, (a, t)) in enumerate(zip(Q, poses)):
        im, _ = render(qq, [img], (600, 420), 90, 6, glow_textures=[glow], fit=fit)
        ImageDraw.Draw(im).text((12, 8), a, fill=(255, 220, 160), font=police(24))
        out.paste(im, ((k % 3) * 600, (k // 3) * 420))
    out.save(os.path.join(dossier, '%s_poses.png' % prefixe))


def cavalier(nom, m, imgs, A, dossier):
    os.makedirs(dossier, exist_ok=True)
    img, glow = list(imgs.values())[0]
    poses = [('idle', 0.0, 35), ('walk', 0.1, 35), ('attack', 0.4, 35), ('attack', 0.2, 90), ('cri', 0.7, 35), ('death', 1.3, 35)]
    Q = [quads(m, anims.pose(A[a], t)) for a, t, y in poses]
    out = Image.new('RGB', (3 * 600, 2 * 560))
    for k, (qq, (a, t, y)) in enumerate(zip(Q, poses)):
        im, _ = render(qq, [img], (600, 560), y, 10, glow_textures=[glow])
        ImageDraw.Draw(im).text((12, 8), a, fill=(255, 220, 160), font=police(24))
        out.paste(im, ((k % 3) * 600, (k // 3) * 560))
    out.save(os.path.join(dossier, '%s_poses.png' % nom))
    if len(imgs) > 1:
        q = quads(m)
        out = Image.new('RGB', (3 * 450, 2 * 450))
        for k, (n_, (i2, g2)) in enumerate(imgs.items()):
            im, _ = render(q, [i2], (450, 450), 35, 10, glow_textures=[g2])
            out.paste(im, ((k % 3) * 450, (k // 3) * 450))
        out.save(os.path.join(dossier, '%s_pelages.png' % nom))


def char(m, img, glow, A, dossier):
    out = Image.new('RGB', (3 * 700, 2 * 520))
    vues = [(35, 14, 'idle', 0.0), (35, 14, 'walk', 0.2), (90, 6, 'walk', 0.5), (160, 14, 'idle', 0.0), (0, 10, 'idle', 0.0), (60, 30, 'idle', 0.0)]
    for k, (y, p, a_, t) in enumerate(vues):
        im, _ = render(quads(m, anims.pose(A[a_], t)), [img], (700, 520), y, p, glow_textures=[glow])
        ImageDraw.Draw(im).text((12, 8), a_, fill=(255, 220, 160), font=police(24))
        out.paste(im, ((k % 3) * 700, (k // 3) * 520))
    out.save(os.path.join(dossier, 'char_apercu.png'))
