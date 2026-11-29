"""Apercus des V2 fideles : le modele d'origine a gauche, la V2 a droite, puis des poses."""
import os
import numpy as np
from PIL import Image, ImageDraw
import fidele
from apercus import police
from rendu import render, view_matrix


def comparaison(nom, f, src, tex, dossier, titre, vues=(('trois_quarts', 35, 14), ('face', 0, 8), ('dos', 200, 14))):
    vq, vt = fidele.ancien_quads(src, tex)
    nq = f.quads()
    F = police(26)
    ims = []
    for vue, yaw, pitch in vues:
        V = view_matrix(yaw, pitch)
        P = np.array([v for q in vq + nq for v in q[0]]) @ V.T
        lo, hi = P.min(0), P.max(0)
        out = Image.new('RGB', (1600, 800))
        for k, (q, t, g) in enumerate(((vq, vt, None), (nq, f.img, f.glow))):
            im, _ = render(q, [t], (800, 800), yaw, pitch, glow_textures=[g], fit=(lo, hi))
            out.paste(im, (800 * k, 0))
        d = ImageDraw.Draw(out)
        d.text((24, 18), 'Ton modele', fill=(230, 220, 200), font=F)
        d.text((824, 18), titre, fill=(255, 190, 120), font=F)
        d.line([(800, 0), (800, 800)], fill=(80, 70, 90), width=2)
        out.save(os.path.join(dossier, '%s_%s.png' % (nom, vue)))
        ims.append(out)
    return ims


def poses(nom, f, A, liste, dossier, yaw=35, pitch=14):
    F = police(22)
    n = len(liste)
    out = Image.new('RGB', (420 * n, 520))
    allq = []
    qs = []
    for a, t, titre in liste:
        q = f.quads(fidele.pose(A[a], t))
        qs.append(q)
        allq += q
    V = view_matrix(yaw, pitch)
    P = np.array([v for q in allq for v in q[0]]) @ V.T
    fit = (P.min(0), P.max(0))
    for i, ((a, t, titre), q) in enumerate(zip(liste, qs)):
        im, _ = render(q, [f.img], (420, 520), yaw, pitch, glow_textures=[f.glow], fit=fit)
        out.paste(im, (420 * i, 0))
        ImageDraw.Draw(out).text((14 + 420 * i, 12), titre, fill=(240, 220, 190), font=F)
    out.save(os.path.join(dossier, '%s_poses.png' % nom))


POSES = {
    'empereur': [('idle', 1.0, 'Repos'), ('attack', 1.0, 'Attaque'), ('cast', 0.7, 'Sentence'), ('lances', 0.9, "Lances d'os"),
                 ('summon', 0.8, 'Garde royale'), ('royaume', 1.5, 'Royaume des morts'), ('death', 3.0, 'Mort')],
    'tortue_reine': [('idle', 1.0, 'Repos'), ('walk', 0.25, 'Marche'), ('attack', 0.3, 'Sceptre leve'), ('attack', 0.5, 'Coup'),
                     ('sneak', 0, 'Cachee'), ('death', 2.0, 'Mort')],
}
TITRES = {'empereur': "V2 : l'Empereur", 'tortue_reine': 'V2 : la Reine tortue', 'tortue_robe': 'V2 : la Reine (robe)',
          'igrogne': "V2 : l'Igrogne", 'beezdardar': 'V2 : le Beezdardar', 'mouton': 'V2 : le Mouton verdoyant',
          'mouton_tondu': 'V2 : le Mouton tondu'}


def tout(faits, dossier):
    os.makedirs(dossier, exist_ok=True)
    for nom, (f, A, src, tex) in faits.items():
        comparaison(nom, f, src, tex, dossier, TITRES.get(nom, nom))
        if nom in POSES:
            poses(nom, f, A, POSES[nom], dossier)
POSES.update({
    'igrogne': [('idle', 1.0, 'Repos'), ('walk', 0.25, 'Marche'), ('attack', 0.5, 'Attaque'), ('sneak', 0.5, 'A l\'affut'), ('death', 1.6, 'Mort')],
    'beezdardar': [('idle', 0.2, 'Vol'), ('walk', 0.2, 'Marche'), ('attack', 0.3, 'Dard'), ('death', 1.4, 'Mort')],
    'mouton': [('idle', 3.0, 'Il broute'), ('walk', 0.25, 'Marche'), ('attack', 0.5, 'Coup de cornes'), ('death', 1.4, 'Mort')],
})
