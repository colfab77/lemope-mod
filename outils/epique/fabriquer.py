"""Fabrique les grandes betes « epiques » en jeu : modeles, textures (et calque lumineux), animations.

    python3 outils/epique/fabriquer.py [betes|yeti|yack]     (depuis la racine ; « betes » : loup, Volf, hippo, abominotouffe et yeti ; « yeti » : le yeti cyclope seul)
"""
import os
import sys
import numpy as np
from PIL import Image
import chemins_epique
import matieres_epique  # noqa: F401
import dense2
import texture
import geo
import anims
import puffle
import escargot
import phenix
import loup
import hippo2
import abominotouffe
import yeti_corne
import yack2
import anim_yeti_corne
import anim_epique as AE
import anim_betes as AB
from formes_epique import agrandir

A = chemins_epique.ASSETS


def sans(m, prefixes):
    """Retire des os (et leurs enfants) avant l'export : GeckoLib ne cache pas un equipement a la volee."""
    retires = set()
    for b in m.bones:
        if b.name.startswith(prefixes) or b.parent in retires:
            retires.add(b.name)
    garde, m.bones = m.bones, [b for b in m.bones if b.name not in retires]
    return garde


def exporter(m, nom, e, animations, bornes, variantes=(('', ()),), robes=(('', None),), teindre=None):
    W, H, pl = dense2.pack(m, D=2)
    for suffixe, robe in robes:                                       # une texture (et sa lueur) par pelage
        if robe:
            (teindre or matieres_epique.robe)(robe)
        img, gl = texture.paint(m, W, H, pl)
        Image.fromarray(img, 'RGBA').save(os.path.join(A, 'textures/entities/texture_%s%s.png' % (nom, suffixe)), optimize=True)
        gl[gl[..., 3] == 0] = 0
        Image.fromarray(gl, 'RGBA').save(os.path.join(A, 'textures/entities/texture_%s%s_glow.png' % (nom, suffixe)), optimize=True)
    agrandir(m, e)
    for suffixe, caches in variantes:
        tous = sans(m, caches) if caches else m.bones
        geo.export_geo(m, W, H, os.path.join(A, 'geo/%s%s.geo.json' % (nom, suffixe)), bounds=bornes)
        m.bones = tous
    if animations:
        anims.export(animations, os.path.join(A, 'animations/%s.animation.json' % nom))
    print('%-18s %3d os %4d cubes texture %dx%d' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))


def bave():
    """Texture de la glace baveuse : glace bleutee, voiles de bave luisante et bulles (16 x 16, bords raccordes)."""
    rng = np.random.RandomState(7)
    yy, xx = np.mgrid[0:16, 0:16]
    onde = np.sin((xx + 2 * np.sin(yy * np.pi / 4)) * np.pi / 4) + np.sin((yy + xx) * np.pi / 8)
    c = np.array([132, 176, 226.0]) * (1 + (rng.rand(16, 16) - 0.5) * 0.06)[..., None]
    c = np.where((onde > 0.5)[..., None], c * 0.45 + np.array([150, 232, 226.0]) * 0.55, c)
    c = np.where((onde > 1.35)[..., None], np.array([222, 252, 248.0]), c)
    for x, y in ((3, 11), (10, 4), (13, 13), (6, 2)):
        c[y, x] = (236, 255, 252)
        c[(y + 1) % 16, x] = (96, 170, 196)
    Image.fromarray(np.clip(c, 0, 255).astype(np.uint8)).save(os.path.join(A, 'textures/blocks/glace_baveuse.png'))


SUFFIXES = ('', '_1', '_2', '_3', '_rare')                            # pelages : voir nord/Robes.java


def betes():
    exporter(loup.build(), 'loup_licorn', 1.35, AB.loup(1.35), (9, 6),
             robes=tuple(zip(SUFFIXES, ('licorne_neige', 'licorne_argent', 'licorne_creme', 'licorne_nuit', 'licorne_aurore'))))
    exporter(loup.build(True), 'volf', 1.8, AB.volf(1.8), (26, 14), robes=tuple(zip(SUFFIXES, ('volf', 'volf_roux', 'volf_acier', 'volf_cendre', 'volf_sang'))))
    exporter(hippo2.build(), 'hippodesable', 1.3, AB.hippo(1.3), (12, 7))
    exporter(abominotouffe.build(), 'abominotouffe', 1.0, AB.abomino(1.0), (5, 4))
    exporter(abominotouffe.build(bebe=True), 'abominotouffepet', 0.42, AB.abomino(0.42), (2, 2))
    exporter(abominotouffe.build(True), 'abominotouffe_tondu', 1.0, AB.abomino(1.0), (5, 4))


def yack():
    exporter(yack2.build(), 'yack_givre', 1.0, yack2.animations(1.0), (12, 6))
    exporter(yack2.build(tondu=True), 'yack_givre_tondu', 1.0, None, (12, 6))


def yeti():
    exporter(yeti_corne.build(), 'yeti_corne', 1.0, anim_yeti_corne.yeti(1.0), (8, 9), robes=(('', 'brun'), ('_1', 'nuit'), ('_2', 'cendre'), ('_3', 'roux')),
             teindre=yeti_corne.pelage)


def main():
    if 'yack' in sys.argv:
        yack()
        return
    if 'yeti' in sys.argv:
        yeti()
        return
    betes()
    yeti()
    yack()
    if 'betes' in sys.argv:
        return
    bave()
    exporter(puffle.build(), 'polar_puffle', 1.25, AE.puffle(1.25), (12, 7))
    exporter(escargot.build(), 'escargot_polaire', 1.4, AE.escargot(1.4), (8, 6),
             (('', ('harnais', 'coffre')), ('_selle', ('coffre',)), ('_selle_coffre', ())))
    exporter(phenix.build(), 'cigogne_phenix', 5.0, AE.phenix(5.0), (90, 40))


if __name__ == '__main__':
    main()
