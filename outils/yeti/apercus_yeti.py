"""Images du Grand Yeti : vues, attaques, taille a cote d'un joueur."""
import os
import numpy as np
from PIL import Image, ImageDraw
import geo
from rendu import render, view_matrix
from apercus import police
import planche


def quads(m, p=None):
    return [(v, uv, 0) for v, uv, c in geo.world_quads(m, p)]


def faire(m, img, glow, dossier):
    os.makedirs(dossier, exist_ok=True)
    q = quads(m)
    big, _ = render(q, [img], (1400, 1400), 30, 12, glow_textures=[glow])
    big.save(os.path.join(dossier, 'grand_yeti_nouveau.png'))
    out = Image.new('RGB', (900 * 4, 900))
    for k, (vue, yaw, pitch) in enumerate((('Face', 0, 8), ('Trois quarts', 35, 14), ('Profil', 90, 5), ('Dos', 180, 10))):
        im, _ = render(q, [img], (900, 900), yaw, pitch, glow_textures=[glow])
        ImageDraw.Draw(im).text((24, 18), vue, fill=(170, 225, 255), font=police(30))
        out.paste(im, (900 * k, 0))
    out.save(os.path.join(dossier, 'grand_yeti_vues.png'))
    planche.faire(os.path.join(dossier, 'grand_yeti_attaques.png'))
    print('apercus grand_yeti')
