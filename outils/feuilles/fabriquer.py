"""Fabrique le peuple des feuilles et le clan des champignons en jeu : modeles, textures (et lueurs), animations, objets.

    python3 outils/feuilles/fabriquer.py [NOM ...] [objets]        (depuis la racine du depot ; sans rien : tout)
"""
import os
import sys
from concurrent.futures import ProcessPoolExecutor
from PIL import Image
import chemins_feuilles
import matieres_feuilles as MF
import dense2
import texture
import geo
import anims
import feuillus
import champignons
import montures
import anim_feuilles
import objets_feuilles

A = chemins_feuilles.ASSETS
TEX = os.path.join(A, 'textures/entities/feuilles')
BORNES = {'reine': (6, 6), 'brute': (7, 6), 'chef': (9, 8), 'moineau': (14, 8), 'scolopendre': (13, 5), 'araignee': (9, 5), 'colibri': (15, 9)}


def sans(m, prefixe):
    """Le modele sans certains os (GeckoLib ne cache pas un harnais a la volee) ; rend la liste complete."""
    retires = set()
    for b in m.bones:
        if b.name.startswith(prefixe) or b.parent in retires:
            retires.add(b.name)
    tous, m.bones = m.bones, [b for b in m.bones if b.name not in retires]
    return tous


def un(n):
    M_ = next(x for x in (feuillus, champignons, montures) if n in x.RANGS)
    nom = {feuillus: 'feuille_', champignons: 'champignon_', montures: 'feuillage_'}[M_] + n
    m = M_.build(n)
    MF.robe(n)
    W, H, pl = dense2.pack(m, W=1024, D=2)
    for suf, im in zip(('', '_glow'), texture.paint(m, W, H, pl)):
        if suf:
            im[im[..., 3] == 0] = 0
        Image.fromarray(im, 'RGBA').save(os.path.join(TEX, '%s_0%s.png' % (nom, suf)), optimize=True)
    selle = M_ is montures and n != 'colibri'
    for suf, caches in (('', ('harnais',)), ('_selle', None)) if selle else (('', None),):
        tous = sans(m, caches) if caches else m.bones
        geo.export_geo(m, W, H, os.path.join(A, 'geo/%s%s.geo.json' % (nom, suf)), bounds=BORNES.get(n, (5, 5)))
        m.bones = tous
    anims.export(anim_feuilles.animations(n), os.path.join(A, 'animations/%s.animation.json' % nom))
    return '%-24s %3d os %4d cubes, texture %dx%d' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H)


def main():
    os.makedirs(TEX, exist_ok=True)
    tout = feuillus.CLASSES + champignons.CLASSES + montures.CLASSES
    noms = [n for n in sys.argv[1:] if n in tout] or ([] if 'objets' in sys.argv else tout)
    if not sys.argv[1:] or 'objets' in sys.argv:
        objets_feuilles.main(A)
    with ProcessPoolExecutor(4) as ex:
        for s in ex.map(un, noms):
            print(s, flush=True)


if __name__ == '__main__':
    main()
