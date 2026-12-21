"""Planches a montrer : armure de givrelithe et armes Oricron, avant / apres.

Usage (depuis la racine) : python3 outils/givrelithe_oricron/planche.py <dossier_sortie>
"""
import os
import sys

import numpy as np
from PIL import Image, ImageDraw

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ICI)
import armes as W  # noqa: E402
import armure as G  # noqa: E402
import minerai as M  # noqa: E402
import apercus as A  # noqa: E402
from rendu import render  # noqa: E402

GRIS = np.full((4, 4, 4), [70, 66, 78, 255], np.uint8)
FOND, TITRE, TEXTE = (18, 16, 24), (255, 220, 160), (205, 196, 218)


def sans_fond(q, imgs, taille, yaw, pit):
    a = np.array(render(q, imgs, taille, yaw, pit, bg=np.zeros((taille[1] * 2, taille[0] * 2, 3)))[0]).astype(float)
    b = np.array(render(q, imgs, taille, yaw, pit, bg=np.full((taille[1] * 2, taille[0] * 2, 3), 255.0))[0]).astype(float)
    al = np.clip(255 - (b - a).mean(-1), 0, 255)
    c = np.clip(a / np.maximum(al[..., None] / 255, 1e-3), 0, 255)
    return Image.fromarray(np.dstack([c, np.where(al > 100, 255, 0)]).astype(np.uint8), 'RGBA')


def icones_armure(taille=64):
    """Icones d'inventaire : la vraie piece, vue de trois quarts."""
    m, tout, pos, img = G.construire()
    pieces = {'casque_givrelithe': m['tete'], 'plastron_givrelithe': m['corps'],
              'pentalon_givrelithe': m['ceinture'] + m['jambes'], 'botte_givrelithe': m['bottes']}
    return {n: sans_fond(G.F.quads(p, pos, 0), [img], (taille, taille), 28, 14) for n, p in pieces.items()}


def case(ic, t=92):
    c = Image.new('RGBA', (t, t), (139, 139, 139, 255))
    ic = ic.resize((t - 8, t - 8), Image.NEAREST if ic.size[0] <= 32 else Image.LANCZOS)
    c.alpha_composite(ic, (4, 4))
    return c.convert('RGB')


def planche_armure(sortie):
    m, tout, pos, img = G.construire()
    H, L = 620, 430
    out = Image.new('RGB', (330 + 4 * L, 60 + H + 190), FOND)
    d = ImageDraw.Draw(out)
    d.text((14, 12), 'Armure de givrelithe', fill=TITRE, font=A.police(32))
    q, im = A.armure('GivrelithearmureArmorItem')
    out.paste(render(q, im, (310, H), 35, 8, bg=A.fond_clair(310, H))[0], (0, 60))
    d.text((12, 70), 'Avant', fill=TITRE, font=A.police(22))
    q = G.F.quads(tout, pos, 0) + A.mannequin(1)
    for k, (yaw, pit, nom) in enumerate([(0, 6, 'Après : face'), (35, 8, 'trois quarts'), (145, 12, 'dos, trois quarts'), (180, 6, 'dos')]):
        out.paste(render(q, [img, GRIS], (L, H), yaw, pit, bg=A.fond_clair(L, H))[0], (330 + k * L, 60))
        d.text((342 + k * L, 70), nom, fill=TITRE, font=A.police(22))
    y = 60 + H + 20
    d.text((14, y), 'Dans l\'inventaire', fill=TITRE, font=A.police(20))
    for k, ic in enumerate(icones_armure().values()):
        out.paste(case(ic, 112), (14 + k * 124, y + 34))
    for k, l in enumerate(['Acier noir gelé et liserés d\'argent, éclats de givrelithe sur la couronne, les épaules et le dos.',
                           'Cœur de yéti serti dans le plastron, manteau et pagne en fourrure de yéti.',
                           'Heaume fermé aux yeux de glace, cornes, cape avec une grande rune.']):
        d.text((560, y + 40 + k * 32), l, fill=TEXTE, font=A.police(19))
    out.save(os.path.join(sortie, 'armure_givrelithe.png'))


def couchee(q):
    return [([(v[2], -v[0], v[1]) for v in vs], uv, t) for vs, uv, t in q]


def planche_oricron(sortie):
    L, H = 640, 330
    out = Image.new('RGB', (400 + 2 * L, 60 + 2 * (H + 10) + 230), FOND)
    d = ImageDraw.Draw(out)
    d.text((14, 12), 'Armes et minerai d\'Oricron', fill=TITRE, font=A.police(32))
    for r, (item, nom) in enumerate([('lame_oricron', 'Lame'), ('lanceoricron', 'Lance')]):
        y = 60 + r * (H + 10)
        q, im = A.modele_json('item/' + item)
        out.paste(render(couchee(q), im, (390, H), 0, 0, bg=A.fond_clair(390, H))[0], (0, y))
        d.text((12, y + 8), nom + ', avant', fill=TITRE, font=A.police(20))
        mod, tex = W.construire(item)
        q = couchee(W.quads(mod))
        for k, (yaw, pit) in enumerate([(0, 0), (32, 34)]):
            out.paste(render(q, [np.array(tex)], (L, H), yaw, pit, bg=A.fond_clair(L, H))[0], (400 + k * L, y))
        d.text((412, y + 8), nom + ', après', fill=TITRE, font=A.police(20))
    y = 60 + 2 * (H + 10) + 14
    for k, ((n, ic), nom) in enumerate(zip(M.construire().items(), ('Minerai', 'Oricron brut', 'Lingot'))):
        d.text((14 + k * 190, y), nom, fill=TITRE, font=A.police(20))
        out.paste(case(ic, 168), (14 + k * 190, y + 32))
    for k, l in enumerate(['Couleurs d\'origine gardées : rouge sang, ivoire, émeraude.',
                           'Lame : acier rouge plissé, gorge d\'émeraude, garde en cornes d\'ivoire.',
                           'Lance : fer en feuille avec deux ailes, crin rouge, talon d\'ivoire.',
                           'Minerai, brut et lingot : nouveaux, ils n\'existaient pas dans le mod.']):
        d.text((610, y + 44 + k * 36), l, fill=TEXTE, font=A.police(20))
    out.save(os.path.join(sortie, 'oricron.png'))


if __name__ == '__main__':
    s = sys.argv[1] if len(sys.argv) > 1 else '/tmp/givrelithe_oricron'
    os.makedirs(s, exist_ok=True)
    planche_armure(s)
    planche_oricron(s)
