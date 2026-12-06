"""Planches d'apercu des elfes de la Sylve et de leurs biches.

    python3 outils/elfes/voir.py DOSSIER [peuple] [vues:RANG] [saisons:RANG] [biche] [attaque:RANG/ANIM]
"""
import os
import sys
import numpy as np
from PIL import Image, ImageDraw
import chemins  # noqa: F401
import matieres_elfes as ME
import dense2
import texture
import geo
from rendu import render, view_matrix
from apercus import police
import elfe

FOND = (58, 66, 62)
TXT = (235, 225, 180)
dense2.FIN.update({'e_leaf': 3, 'e_leaf2': 3, 'e_flower': 3, 'e_hair': 3})


def peint(m, saison):
    W, H, pl = dense2.pack(m)
    ME.variante(saison)
    return texture.paint(m, W, H, pl)


def quads(m, pose=None, cacher=()):
    ids = {id(c) for b in cacher for c in m.by_name[b].cubes}
    return [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose) if id(c) not in ids]


def titre(im, s, taille=20):
    ImageDraw.Draw(im).text((14, 10), s, fill=TXT, font=police(taille))


def rangee(dossier, nom, items, yaw=30, pitch=-6, larg=440, haut=760):
    """items : liste de (titre, quads, texture, lueur) rendus a la meme echelle."""
    V = view_matrix(yaw, pitch)
    Pp = np.array([v for it in items for qq in it[1] for v in qq[0]]) @ V.T
    fit = (Pp.min(0), Pp.max(0))
    o = Image.new('RGB', (larg * len(items), haut), FOND)
    for i, (t, q, img, gl) in enumerate(items):
        im = render(q, [img], (larg, haut), yaw, pitch, glow_textures=[gl], fit=fit, bg=FOND)[0]
        titre(im, t)
        o.paste(im, (i * larg, 0))
    f = os.path.join(dossier, nom + '.png')
    o.save(f)
    print('->', f)


def peuple(dossier, saison='printemps', yaw=30):
    items = []
    for r in elfe.CLASSES:
        m = elfe.build(r)
        img, gl = peint(m, saison)
        items.append((elfe.RANGS[r][3], quads(m), img, gl))
    rangee(dossier, 'elfes_%s_%d' % (saison, yaw), items, yaw=yaw)


def vues(dossier, rang):
    m = elfe.build(rang)
    img, gl = peint(m, 'printemps')
    q = quads(m)
    items = [('%s - %s' % (elfe.RANGS[rang][3], n), q, img, gl) for n in ('trois quarts', 'profil', 'face', 'dos')]
    o = Image.new('RGB', (520 * 4, 800), FOND)
    for i, (n, y, p) in enumerate((('trois quarts', 35, -8), ('profil', 90, -3), ('face', 0, -5), ('dos', 200, -10))):
        im = render(q, [img], (520, 800), y, p, glow_textures=[gl], bg=FOND)[0]
        titre(im, '%s - %s' % (elfe.RANGS[rang][3], n))
        o.paste(im, (i * 520, 0))
    f = os.path.join(dossier, 'elfe_%s_vues.png' % rang)
    o.save(f)
    print('->', f)


def saisons(dossier, rang):
    m = elfe.build(rang)
    items = []
    for s in ME.ORDRE:
        img, gl = peint(m, s)
        items.append(('%s - %s' % (elfe.RANGS[rang][3].split(' (')[0], s), quads(m), img, gl))
    rangee(dossier, 'elfe_%s_saisons' % rang, items)


def portrait(dossier, rang, saison='printemps'):
    m = elfe.build(rang)
    img, gl = peint(m, saison)
    q = quads(m)
    o = Image.new('RGB', (500 * 2, 500), FOND)
    for i, (y, p) in enumerate(((20, -4), (60, -4))):
        # cadrage sur la tete : on ne garde que les os de la tete
        tete = {'tete', 'oreille_l', 'oreille_r', 'machoire', 'cou'}
        qq = [(v, uv, 0) for v, uv, c in geo.world_quads(m) if any(c is cc for b in tete for cc in m.by_name[b].cubes)]
        V = view_matrix(y, p)
        Pp = np.array([v for t in qq for v in t[0]]) @ V.T
        im = render(q, [img], (500, 500), y, p, glow_textures=[gl], fit=(Pp.min(0), Pp.max(0)), bg=FOND)[0]
        o.paste(im, (i * 500, 0))
    f = os.path.join(dossier, 'elfe_%s_portrait.png' % rang)
    o.save(f)
    print('->', f)


if __name__ == '__main__':
    d = sys.argv[1]
    os.makedirs(d, exist_ok=True)
    for w in sys.argv[2:] or ['peuple']:
        if w == 'peuple':
            peuple(d)
        elif w.startswith('peuple:'):
            peuple(d, w[7:])
        elif w.startswith('vues:'):
            vues(d, w[5:])
        elif w.startswith('saisons:'):
            saisons(d, w[8:])
        elif w.startswith('portrait:'):
            portrait(d, w[9:])


def _biche(niv, robe):
    import biche
    full = biche.build(2)
    W, H, pl = dense2.pack(full, D=2)
    ME.variante_biche(robe)
    img, gl = texture.paint(full, W, H, pl)
    return biche.tailler(full, biche.build(niv)), img, gl


def biches(dossier):
    items = []
    for i, r in enumerate(ME.ORDRE_BICHE):
        m, img, gl = _biche(i % 3, r)
        items.append(('Biche %s (%s)' % (r, ('sauvage', 'selle', 'caparacon')[i % 3]), quads(m), img, gl))
    rangee(dossier, 'biches', items, yaw=55, pitch=-8, larg=560, haut=620)


def cavalier(dossier, rang='chevalier', saison='printemps', robe='fauve'):
    import anims
    import biche
    from anim_rat import build as build_rat
    mb, ib, gb = _biche(2, robe)
    me = elfe.build(rang)
    ie, ge = peint(me, saison)
    pose = anims.pose(build_rat()['monte'], 0.0)
    ech = elfe.RANGS[rang][0]
    dy = biche.SIEGE_Y + 0.4 - 15 * ech
    qe = [([(x, y + dy, z + biche.SIEGE_Z) for x, y, z in v], uv, 1) for v, uv, c in geo.world_quads(me, pose)]
    q = quads(mb) + qe
    o = Image.new('RGB', (700 * 2, 760), FOND)
    for i, (y, p) in enumerate(((50, -8), (100, -4))):
        im = render(q, [ib, ie], (700, 760), y, p, glow_textures=[gb, ge], bg=FOND)[0]
        titre(im, '%s sur sa biche' % elfe.RANGS[rang][3])
        o.paste(im, (i * 700, 0))
    f = os.path.join(dossier, 'cavalier_%s.png' % rang)
    o.save(f)
    print('->', f)


if __name__ == '__main__':
    for w in sys.argv[2:]:
        if w == 'biches':
            biches(sys.argv[1])
        elif w.startswith('cavalier'):
            cavalier(sys.argv[1], *(w.split(':')[1:] or []))
