"""Fabrique les grandes betes « epiques » en jeu : modeles, textures (et calque lumineux), animations.

    python3 outils/epique/fabriquer.py            (depuis la racine du depot)
"""
import os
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
import anim_epique as AE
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


def exporter(m, nom, e, animations, bornes, variantes=(('', ()),)):
    W, H, pl = dense2.pack(m, D=2)
    img, gl = texture.paint(m, W, H, pl)
    Image.fromarray(img, 'RGBA').save(os.path.join(A, 'textures/entities/texture_%s.png' % nom), optimize=True)
    gl[gl[..., 3] == 0] = 0
    Image.fromarray(gl, 'RGBA').save(os.path.join(A, 'textures/entities/texture_%s_glow.png' % nom), optimize=True)
    agrandir(m, e)
    for suffixe, caches in variantes:
        tous = sans(m, caches) if caches else m.bones
        geo.export_geo(m, W, H, os.path.join(A, 'geo/%s%s.geo.json' % (nom, suffixe)), bounds=bornes)
        m.bones = tous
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


def main():
    bave()
    exporter(puffle.build(), 'polar_puffle', 1.25, AE.puffle(1.25), (12, 7))
    exporter(escargot.build(), 'escargot_polaire', 1.4, AE.escargot(1.4), (8, 6),
             (('', ('harnais', 'coffre')), ('_selle', ('coffre',)), ('_selle_coffre', ())))
    exporter(phenix.build(), 'cigogne_phenix', 5.0, AE.phenix(5.0), (90, 40))


if __name__ == '__main__':
    main()
