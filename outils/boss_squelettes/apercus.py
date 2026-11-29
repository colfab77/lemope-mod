"""Images : ancien modele a gauche, nouveau a droite, puis les attaques du nouveau."""
import os
import numpy as np
from PIL import Image, ImageDraw, ImageFont
import commun
import geo
import anims
import ancien_geo
from rendu import render, view_matrix

TITRES = {'geant_os': ('Ancien Géant squelette', "Nouveau : le Géant d'Os"),
          'reine_squelettes': ('Ancienne Reine', 'Nouvelle : la Reine des Squelettes')}
POSES = {'geant_os': [('slam', 0.95, 'Ecrasement (annonce)'), ('slam', 1.25, 'Ecrasement (impact)'), ('sweep', 0.85, 'Balayage'),
                      ('throw', 0.5, 'Lancer de baril'), ('stomp', 0.7, 'Seisme'), ('death', 3.0, 'Mort')],
         'reine_squelettes': [('dash', 0.9, 'Danse des lames'), ('spin', 1.6, 'Valse macabre'), ('cast', 0.9, 'Sentence de la Reine'),
                              ('summon', 0.9, 'Garde d\'honneur'), ('attack', 0.35, 'Coup de glaive'), ('death', 3.0, 'Mort')]}


def police(t):
    f = '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
    return ImageFont.truetype(f, t) if os.path.exists(f) else ImageFont.load_default()


def quads(m, p=None):
    return [(v, uv, 0) for v, uv, c in geo.world_quads(m, p)]


def faire(nom, m, img, glow, A, ancien, ancienne_tex, dossier):
    os.makedirs(dossier, exist_ok=True)
    vieux = ancien_geo.charger(os.path.join(commun.ASSETS, 'geo', ancien + '.geo.json'))
    vtex = np.array(Image.open(os.path.join(commun.ASSETS, 'textures/entities', ancienne_tex)).convert('RGBA'))
    F = police(26)
    vq, nq = quads(vieux), quads(m)
    # meme echelle pour l'ancien et le nouveau : on voit la difference de taille
    for vue, yaw, pitch in (('face', 0, 8), ('trois_quarts', 35, 14), ('profil', 90, 5)):
        V = view_matrix(yaw, pitch)
        P = np.array([v for q in vq + nq for v in q[0]]) @ V.T
        lo, hi = P.min(0), P.max(0)
        out = Image.new('RGB', (1800, 900))
        for k, (q, t, g) in enumerate(((vq, vtex, None), (nq, img, glow))):
            c = (P.min(0) + P.max(0)) / 2
            im, _ = render(q, [t], (900, 900), yaw, pitch, glow_textures=[g], fit=(lo, hi))
            out.paste(im, (900 * k, 0))
        d = ImageDraw.Draw(out)
        d.text((24, 18), TITRES[nom][0], fill=(230, 220, 200), font=F)
        d.text((924, 18), TITRES[nom][1], fill=(255, 190, 120), font=F)
        d.line([(900, 0), (900, 900)], fill=(80, 70, 90), width=2)
        out.save(os.path.join(dossier, '%s_comparaison_%s.png' % (nom, vue)))
    # planche des attaques
    poses = POSES[nom]
    Q = [quads(m, anims.pose(A[a], t)) for a, t, _ in poses]
    V = view_matrix(35, 12)
    P = np.array([v for q in Q for qq in q for v in qq[0]]) @ V.T
    fit = (P.min(0), P.max(0))
    out = Image.new('RGB', (600 * 3, 700 * 2))
    for i, (q, (_, _, titre)) in enumerate(zip(Q, poses)):
        im, _ = render(q, [img], (600, 700), 35, 12, glow_textures=[glow], fit=fit)
        ImageDraw.Draw(im).text((20, 16), titre, fill=(255, 210, 160), font=police(24))
        out.paste(im, ((i % 3) * 600, (i // 3) * 700))
    out.save(os.path.join(dossier, '%s_attaques.png' % nom))
    big, _ = render(nq, [img], (1400, 1400), 30, 12, glow_textures=[glow])
    big.save(os.path.join(dossier, '%s_nouveau.png' % nom))
    print('apercus', nom)
