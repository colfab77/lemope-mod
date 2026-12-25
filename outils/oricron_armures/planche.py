"""Planche a montrer : les deux armures d'oricron, celles du jeu a cote des nouveaux dessins.

Usage (depuis la racine) : python3 outils/oricron_armures/planche.py <dossier_sortie>
"""
import io
import os
import re
import subprocess
import sys

import numpy as np
from PIL import Image, ImageDraw

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ICI)
sys.path.insert(0, os.path.join(ICI, '..', 'armes_armures'))
import armures as O  # noqa: E402
import apercus as A  # noqa: E402

GRIS = np.full((4, 4, 4), [70, 66, 78, 255], np.uint8)
FOND, TITRE, TEXTE = (18, 16, 24), (255, 220, 160), (205, 196, 218)


AVANT = '86eb7cb4'  # la derniere version du mod avec les anciennes armures


def ancien(chemin):
    return subprocess.check_output(['git', 'show', AVANT + ':' + os.path.relpath(chemin, A.RACINE)], cwd=A.RACINE)


def en_jeu(fichier):
    """Quads de l'armure telle qu'elle etait dans le jeu (lit les classes Java et leurs textures)."""
    src = ancien(os.path.join(A.ITEMS_JAVA, fichier + '.java')).decode('utf-8')
    q, imgs = [], []
    for bloc in re.split(r'elements\.items\.add', src)[1:]:
        im = np.array(Image.open(io.BytesIO(ancien(os.path.join(A.ASSETS, 'textures/entities', re.search(r'textures/entities/(\w+)\.png', bloc).group(1) + '.png')))).convert('RGBA'))
        imgs.append(im)
        for c, r in re.findall(r'new (Model\w+)\(\)\.(\w+);', bloc):
            s, jambe = src, {'Leftboots': 'LeftLeg', 'Rightboots': 'RightLeg'}.get(r)
            if jambe:  # les bottes se posent comme une jambe
                s = re.sub(r'\b%s\b' % jambe, 'Autre' + jambe, A.classe_java(src, c))
                s, r = re.sub(r'\b%s\b' % r, jambe, s), jambe
            q += A.modele_java(s, c, [r], len(imgs) - 1, (im.shape[1], im.shape[0]))
    return q + A.mannequin(len(imgs)), imgs + [GRIS]


def planche(sortie, numero, nom, fichier, titre, lignes):
    L, H, T = 430, 700, 104
    out = Image.new('RGB', (6 * L + 20, T + H + 30 + 34 * len(lignes)), FOND)
    d = ImageDraw.Draw(out)
    d.text((16, 10), titre, fill=TITRE, font=A.police(34))
    d.text((16, 62), 'Ancien modèle', fill=TEXTE, font=A.police(26))
    d.text((2 * L + 36, 62), 'Nouveau dessin', fill=TEXTE, font=A.police(26))
    q, im = en_jeu(fichier)
    m, tout, pos, img = O.construire(nom)
    n = O.F.quads(tout, pos, 0) + A.mannequin(1)
    vues = [(q, im, 0, 6), (q, im, 35, 8), (n, [img, GRIS], 0, 6), (n, [img, GRIS], 35, 8), (n, [img, GRIS], 145, 12), (n, [img, GRIS], 180, 6)]
    for k, (qq, ii, yaw, pit) in enumerate(vues):
        out.paste(A.render(qq, ii, (L, H), yaw, pit, bg=A.fond_clair(L, H))[0], (k * L + (20 if k > 1 else 0), T))
    for k, li in enumerate(lignes):
        d.text((16, T + H + 16 + k * 34), li, fill=TEXTE, font=A.police(22))
    out.save(os.path.join(sortie, 'oricron_armure_%d.png' % numero))


if __name__ == '__main__':
    s = sys.argv[1] if len(sys.argv) > 1 else '/tmp/oricron_armures'
    os.makedirs(s, exist_ok=True)
    planche(s, 1, 'croisee', 'ArmureOricronItem', 'Oricron, armure 1, avec tes couleurs',
            ['Gardé : tes deux grands ornements de heaume, à la même place et à la même taille, le plumet blanc et noir, le tissu blanc.',
             'Couleurs prises sur ton ancien modèle : rouge brique, sable, taupe, blanc, émeraude, mauve. Plus de flammes ni de lave.',
             'Nouveau : heaume fermé, croix et émeraude sur le plastron, épaulières à étages, mailles, éperons.'])
    planche(s, 2, 'garde', 'ArmureOricron2Item', 'Oricron, armure 2, avec tes couleurs',
            ['Même dessin que celui que tu as validé, repeint avec les couleurs de ton ancien modèle :',
             'rouge brique, ardoise, taupe, émeraude, mauve. Plus de doré ni de braises.'])
