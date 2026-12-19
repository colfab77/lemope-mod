"""Le mini yeti : un petit du Grand Yeti (meme fourrure, meme peau bleu nuit, memes cornes de glace),
en version jeune : grosse tete, petites cornes, trois cristaux sur le dos, pas de trophees.

    python3 outils/yeti/mini_yeti.py [--apercus DOSSIER]        (depuis la racine du depot)
"""
import os
import sys
import copy
import commun
import matieres  # noqa: F401
from PIL import Image
import texture
import geo
import anims
import yeti
import anim_yeti
from dragon import scale_bones

NOM = 'mini_yeti'
K = 0.3          # taille par rapport au Grand Yeti
TETE = 1.4       # grosse tete de petit


def build():
    m = yeti.build(jeune=True)
    scale_bones(m, ['tete', 'machoire'], m.by_name['tete'].pivot, TETE)
    noms = [b.name for b in m.bones]
    scale_bones(m, noms, [0, 0, 0], K)
    m.by_name['root'].pivot = [0, 0, 0]
    return m


def _echelle_pos(A, k):
    A = copy.deepcopy(A)
    for an in A.values():
        for ch in an['bones'].values():
            for v in ch.get('position', {}).values():
                v['vector'] = [round(x * k, 2) for x in v['vector']]
    return A


def _vitesse(an, f):
    an = copy.deepcopy(an)
    an['animation_length'] = round(an['animation_length'] / f, 3)
    for ch in an['bones'].values():
        for cle in ('rotation', 'position'):
            if cle in ch:
                ch[cle] = {'%.2f' % (float(t) / f): v for t, v in ch[cle].items()}
    return an


def animations():
    G = _echelle_pos(anim_yeti.build(), K)
    A = {n: G[n] for n in ('idle', 'walk', 'attack', 'death')}
    A['sprint'] = _vitesse(G['walk'], 1.8)
    A['swim'] = _vitesse(G['walk'], 0.8)
    A['sneak'] = _vitesse(G['walk'], 0.6)
    return A


def main():
    A = commun.ASSETS
    m = build()
    W, H, plist = texture.pack(m)
    img, glow = texture.paint(m, W, H, plist)
    Image.fromarray(img, 'RGBA').save(os.path.join(A, 'textures/entities/texture_%s.png' % NOM))
    geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % NOM), bounds=(2, 2))
    anims.export(animations(), os.path.join(A, 'animations/%s.animation.json' % NOM))
    print('%s : %d os, %d cubes, texture %dx%d' % (NOM, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))
    if '--apercus' in sys.argv:
        apercus(m, img, glow, sys.argv[sys.argv.index('--apercus') + 1])


def apercus(m, img, glow, dossier):
    from rendu import render
    from apercus import police
    from PIL import ImageDraw
    os.makedirs(dossier, exist_ok=True)
    g = yeti.build()
    gW, gH, gpl = texture.pack(g)
    gimg, gglow = texture.paint(g, gW, gH, gpl)
    q = [(v, uv, 0) for v, uv, c in geo.world_quads(m)]
    out = Image.new('RGB', (700 * 4, 700), (56, 62, 74))
    for k, (vue, yaw, pitch) in enumerate((('Mini yeti - face', 0, 8), ('trois quarts', 35, 12), ('profil', 90, 5))):
        im, _ = render(q, [img], (700, 700), yaw, pitch, glow_textures=[glow], bg=(56, 62, 74))
        ImageDraw.Draw(im).text((20, 14), vue, fill=(220, 230, 245), font=police(24))
        out.paste(im, (700 * k, 0))
    # a cote du Grand Yeti (meme echelle)
    qg = [(v, uv, 0) for v, uv, c in geo.world_quads(g)]
    qm = [([(x + 40, y, z) for (x, y, z) in v], uv, 1) for v, uv, c in geo.world_quads(m)]
    im, _ = render(qg + qm, [gimg, img], (700, 700), 30, 8, glow_textures=[gglow, glow], bg=(56, 62, 74))
    ImageDraw.Draw(im).text((20, 14), 'avec le Grand Yeti', fill=(220, 230, 245), font=police(24))
    out.paste(im, (2100, 0))
    f = os.path.join(dossier, 'mini_yeti.png')
    out.save(f)
    print('->', f)


if __name__ == '__main__':
    main()
