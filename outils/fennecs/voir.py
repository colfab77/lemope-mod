"""Images du clan des fennecs (et de leurs scorpions) pour valider la vision."""
import os
import sys
import numpy as np
from PIL import Image, ImageDraw
import commun  # noqa
import matieres
import geo, texture, anims, dense2
from rendu import render, view_matrix
from apercus import police
import fennec

FOND = (24, 20, 26)
TXT = (235, 200, 150)


def peint(m, pel='sable', tis='indigo', car=None):
    W, H, pl = dense2.pack(m)
    matieres.variante(pel, tis)
    if car:
        matieres.carapace(car)
    return texture.paint(m, W, H, pl)


def quads(m, tid=0, pose=None, dy=0.0, dz=0.0):
    return [([[x, y + dy, z + dz] for x, y, z in v], uv, tid) for v, uv, c in geo.world_quads(m, pose)]


def titre(im, s, taille=26):
    ImageDraw.Draw(im).text((18, 14), s, fill=TXT, font=police(taille))


def planche(fichier, elems, larg, haut, cols):
    """elems : [(quads, textures, glows, yaw, pitch, titre)]"""
    rangs = (len(elems) + cols - 1) // cols
    o = Image.new('RGB', (larg * cols, haut * rangs), FOND)
    for i, (q, ts, gs, yaw, pitch, t) in enumerate(elems):
        im = render(q, ts, (larg, haut), yaw, pitch, glow_textures=gs, bg=FOND)[0]
        titre(im, t, 24)
        o.paste(im, ((i % cols) * larg, (i // cols) * haut))
    o.save(fichier)
    print('->', fichier)


VAR = {'eclaireur': ('sable', 'indigo'), 'pisteur': ('rouille', 'sang'), 'trappeur': ('cendre', 'ocre'), 'marchand': ('sable', 'sang'),
       'chef': ('nuit', 'indigo')}
NOMS = {'eclaireur': 'Eclaireur (longue-vue, arc)', 'pisteur': 'Pisteur (masque d\'os, javelots)', 'trappeur': 'Trappeur (filet, cage)',
        'marchand': 'Marchand (ballot, lanterne)', 'chef': 'Chef de caravane'}


def classes(dossier):
    E = []
    Q, T, G = [], [], []
    for cl in fennec.CLASSES:
        m = fennec.build(cl)
        img, gl = peint(m, *VAR[cl])
        Q.append(quads(m)), T.append(img), G.append(gl)
    V = view_matrix(30, -8)
    Pp = np.array([v for q in Q for qq in q for v in qq[0]]) @ V.T
    fit = (Pp.min(0), Pp.max(0))
    o = Image.new('RGB', (560 * 5, 800), FOND)
    for i, cl in enumerate(fennec.CLASSES):
        im = render(Q[i], [T[i]], (560, 800), 30, -8, glow_textures=[G[i]], fit=fit, bg=FOND)[0]
        titre(im, NOMS[cl], 22)
        o.paste(im, (i * 560, 0))
    o.save(os.path.join(dossier, 'fennecs_classes.png'))


def vues(dossier, cl='eclaireur'):
    m = fennec.build(cl)
    img, gl = peint(m, *VAR[cl])
    q = quads(m)
    E = [(q, [img], [gl], y, p, '%s - %s' % (NOMS[cl].split(' (')[0], n)) for n, y, p in
         (('trois quarts', 35, -10), ('profil', 90, -4), ('face', 0, -6), ('dos', 200, -12))]
    planche(os.path.join(dossier, 'fennec_%s_vues.png' % cl), E, 700, 820, 4)


def pelages(dossier):
    m = fennec.nu()
    E = []
    for p in matieres.ORDRE_PELAGES:
        img, gl = peint(m, p, 'indigo')
        E.append((quads(m), [img], [gl], 35, -10, 'Pelage ' + p))
    planche(os.path.join(dossier, 'fennecs_pelages.png'), E, 600, 760, 4)


if __name__ == '__main__':
    d = sys.argv[1]
    os.makedirs(d, exist_ok=True)
    what = sys.argv[2:] or ['classes', 'vues', 'pelages']
    if 'classes' in what:
        classes(d)
    if 'vues' in what:
        vues(d)
    if 'pelages' in what:
        pelages(d)


def scorpions(dossier):
    import scorpion, anims
    E = []
    for car in scorpion.SOUCHES:
        m = scorpion.build()
        img, gl = peint(m, car=car)
        for n, y, p in (('trois quarts', 35, -20), ('profil', 90, -4)):
            E.append((quads(m), [img], [gl], y, p, 'Scorpion %s (sauvage) - %s' % ("d'os" if car == 'os' else 'de braise', n)))
    planche(os.path.join(dossier, 'scorpions.png'), E, 800, 640, 2)


def chef_monte(dossier, car='braise'):
    import scorpion
    sc = scorpion.build(selle=2)
    ch = fennec.build('chef')
    i1, g1 = peint(sc, car=car)
    i2, g2 = peint(ch, *VAR['chef'], car=car)
    # le chef assis (jambes un peu ecartees) : pose simple
    pose = {'cuisse_l': (-70, 0, -20, 0, 0, 0), 'cuisse_r': (-70, 0, 20, 0, 0, 0), 'tibia_l': (60, 0, 0, 0, 0, 0), 'tibia_r': (60, 0, 0, 0, 0, 0)}
    q = quads(sc, 0) + quads(ch, 1, pose, dy=scorpion.SIEGE_Y - 9.0, dz=scorpion.SIEGE_Z)
    E = [(q, [i1, i2], [g1, g2], y, p, 'Chef de caravane sur scorpion de %s - %s' % (car, n)) for n, y, p in
         (('trois quarts', 35, -16), ('profil', 90, -4), ('face', -20, -10), ('dos', 210, -18))]
    planche(os.path.join(dossier, 'chef_scorpion_%s.png' % car), E, 900, 760, 2)


def oreilles(dossier):
    rows = []
    for mode, nom in (('plans', 'A - deux feuilles (actuel)'), ('rect', 'B - pave de 1 px seul'), ('mixte', 'C - pave de 1 px + feuilles')):
        fennec.OREILLE[0] = mode
        m = fennec.build('eclaireur')
        img, gl = peint(m, *VAR['eclaireur'])
        q = quads(m)
        for vue, y, p in (('trois quarts', 35, -10), ('profil', 90, -4), ('face', 0, -6)):
            rows.append((q, [img], [gl], y, p, '%s - %s' % (nom, vue)))
    planche(os.path.join(dossier, 'oreilles_3_options.png'), rows, 640, 640, 3)
