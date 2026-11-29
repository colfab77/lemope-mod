"""Images : ancien modele a gauche, nouveau a droite, puis une planche des poses du nouveau."""
import os
import numpy as np
from PIL import Image, ImageDraw, ImageFont
import commun  # noqa: F401
import geo
import anims
import ancien_geo
from rendu import render, view_matrix


def police(t):
    f = '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
    return ImageFont.truetype(f, t) if os.path.exists(f) else ImageFont.load_default()


def quads(m, p=None):
    return [(v, uv, 0) for v, uv, c in geo.world_quads(m, p)]


def comparaison(nom, m, img, glow, ancien, ancienne_tex, titres, dossier, vues=(('face', 0, 8), ('trois_quarts', 35, 14), ('profil', 90, 5))):
    os.makedirs(dossier, exist_ok=True)
    vieux = ancien if not isinstance(ancien, str) else ancien_geo.charger(os.path.join(commun.ASSETS, 'geo', ancien + '.geo.json'))
    vtex = np.array(Image.open(os.path.join(commun.ASSETS, 'textures/entities', ancienne_tex)).convert('RGBA'))
    F = police(26)
    vq, nq = quads(vieux), quads(m)
    for vue, yaw, pitch in vues:
        V = view_matrix(yaw, pitch)
        P = np.array([v for q in vq + nq for v in q[0]]) @ V.T
        lo, hi = P.min(0), P.max(0)
        out = Image.new('RGB', (1800, 900))
        for k, (q, t, g) in enumerate(((vq, vtex, None), (nq, img, glow))):
            im, _ = render(q, [t], (900, 900), yaw, pitch, glow_textures=[g], fit=(lo, hi))
            out.paste(im, (900 * k, 0))
        d = ImageDraw.Draw(out)
        d.text((24, 18), titres[0], fill=(230, 220, 200), font=F)
        d.text((924, 18), titres[1], fill=(255, 190, 120), font=F)
        d.line([(900, 0), (900, 900)], fill=(80, 70, 90), width=2)
        out.save(os.path.join(dossier, '%s_comparaison_%s.png' % (nom, vue)))


def planche(nom, m, img, glow, A, poses, dossier, yaw=35, pitch=12, suffixe='attaques'):
    os.makedirs(dossier, exist_ok=True)
    Q = [quads(m, anims.pose(A[a], t)) for a, t, _ in poses]
    V = view_matrix(yaw, pitch)
    P = np.array([v for q in Q for qq in q for v in qq[0]]) @ V.T
    fit = (P.min(0), P.max(0))
    n = len(poses)
    cols = 3 if n > 4 else n
    rows = (n + cols - 1) // cols
    out = Image.new('RGB', (600 * cols, 700 * rows))
    for i, (q, (_, _, titre)) in enumerate(zip(Q, poses)):
        im, _ = render(q, [img], (600, 700), yaw, pitch, glow_textures=[glow], fit=fit)
        ImageDraw.Draw(im).text((20, 16), titre, fill=(255, 210, 160), font=police(24))
        out.paste(im, ((i % cols) * 600, (i // cols) * 700))
    out.save(os.path.join(dossier, '%s_%s.png' % (nom, suffixe)))


def grand(nom, m, img, glow, dossier, yaw=30, pitch=12, taille=(1400, 1400)):
    big, _ = render(quads(m), [img], taille, yaw, pitch, glow_textures=[glow])
    big.save(os.path.join(dossier, '%s_nouveau.png' % nom))
