"""Planches avant / apres des poteries, lanternes et de la pousse de palmier.

Usage : python3 outils/poteries/voir.py <dossier_sortie>
(l'"avant" est relu dans git, version de la branche main)
"""
import io
import json
import os
import subprocess
import sys

import numpy as np
from PIL import Image, ImageDraw

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'dragon_royal'))
sys.path.insert(0, os.path.join(ICI, '..', 'armes_armures'))
sys.path.insert(0, ICI)
import apercus as A  # noqa: E402
from rendu import render  # noqa: E402
import atelier  # noqa: E402
import importlib.util as iu  # noqa: E402

sp = iu.spec_from_file_location('poteries_fab', os.path.join(ICI, 'fabriquer.py'))
F = iu.module_from_spec(sp)
sp.loader.exec_module(F)
REF = 'origin/main'
CHEMIN = 'src/main/resources/assets/lemopemodv2/'


def git(chemin):
    return subprocess.run(['git', 'show', REF + ':' + CHEMIN + chemin], capture_output=True, check=True,
                          cwd=atelier.RACINE).stdout


def ancien(modele, texture):
    d = json.loads(git('models/custom/%s.json' % modele))
    img = np.array(Image.open(io.BytesIO(git('textures/blocks/%s.png' % texture))).convert('RGBA'))
    return atelier.quads(d, img), img


def vue(q, img, taille, fit=None):
    r, fit = render(q, [img], taille, 30, -22, bg=A.fond_clair(*taille), fit=fit)
    return r, fit


def planche_blocs(sortie):
    res = F.tout(ecrire=False)
    W, H = 300, 330
    out = Image.new('RGB', (W * len(res), 2 * H + 90), (18, 16, 24))
    d = ImageDraw.Draw(out)
    for i, ((bloc, nom, q1, img1), o) in enumerate(zip(res, F.OBJETS)):
        q0, img0 = ancien(o[1], o[2])
        # meme echelle pour l'avant et l'apres
        a, fit = vue(q1, img1, (W - 10, H - 10))
        b, _ = vue(q0, img0, (W - 10, H - 10), fit=None)
        out.paste(b, (i * W + 5, 40))
        out.paste(a, (i * W + 5, 40 + H + 10))
        d.text((i * W + 10, 10), nom, fill=(255, 220, 160), font=A.police(17))
    d.text((8, 2 * H + 58), 'en haut : avant    en bas : après', fill=(190, 180, 200), font=A.police(18))
    out.save(sortie)


def planche_palmier(sortie):
    avant = Image.open(io.BytesIO(git('textures/blocks/palmierplant.png'))).convert('RGBA')
    apres = Image.open(os.path.join(atelier.ASSETS, 'textures/blocks/palmierplant.png')).convert('RGBA')
    out = Image.new('RGBA', (820, 360), (18, 16, 24, 255))
    d = ImageDraw.Draw(out)
    for k, im in enumerate((avant, apres)):
        x = 20 + k * 410
        fond = Image.new('RGBA', (256, 256), (60, 56, 70, 255))
        fond.alpha_composite(im.resize((256, 256), Image.NEAREST))
        out.alpha_composite(fond, (x, 60))
        case = Image.new('RGBA', (72, 72), (139, 139, 139, 255))
        case.alpha_composite(im.resize((64, 64), Image.NEAREST), (4, 4))
        out.alpha_composite(case, (x + 270, 60))
        d.text((x, 20), ('avant', 'après')[k], fill=(255, 220, 160), font=A.police(22))
        d.text((x + 270, 140), 'dans\nl\'inventaire', fill=(190, 180, 200), font=A.police(13))
    out.convert('RGB').save(sortie)


if __name__ == '__main__':
    dossier = sys.argv[1] if len(sys.argv) > 1 else '/tmp/poteries'
    os.makedirs(dossier, exist_ok=True)
    planche_blocs(os.path.join(dossier, 'poteries_avant_apres.png'))
    planche_palmier(os.path.join(dossier, 'pousse_palmier_avant_apres.png'))
    print('ok')
