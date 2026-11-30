"""Fabrique la tribu des rats : modeles, 12 textures par rat (4 pelages x 3 vetements), animations.

    python3 outils/rats/fabriquer.py                    (depuis la racine du depot)
    python3 outils/rats/fabriquer.py --apercus DOSSIER
"""
import os
import sys
import commun
import matieres
from PIL import Image
import texture
import geo
import anims
import dense
import rat
import anim_rat


def variantes():
    """Ordre des variantes, le meme que RatTribuEntity : indice = pelage * 3 + vetement."""
    for f in matieres.ORDRE_FOURRURES:
        for t in matieres.ORDRE_TISSUS:
            yield f, t


def main():
    A = commun.ASSETS
    os.makedirs(os.path.join(A, 'textures/entities/rats'), exist_ok=True)
    for cl in rat.CLASSES + ['monture', 'vautour']:
        m = rat.monture() if cl == 'monture' else rat.vautour() if cl == 'vautour' else rat.build(cl)
        nom = 'vautour_guerre' if cl == 'vautour' else 'rat_' + cl
        W, H, pl = dense.pack(m)
        for i, (f, t) in enumerate(variantes()):
            matieres.variante(f, t)
            img, glow = texture.paint(m, W, H, pl)
            Image.fromarray(img, 'RGBA').save(os.path.join(A, 'textures/entities/rats/%s_%d.png' % (nom, i)), optimize=True)
        Image.fromarray(glow, 'RGBA').save(os.path.join(A, 'textures/entities/rats/%s_glow.png' % nom), optimize=True)
        if cl == 'general':
            import copy
            from voir_gv import garder
            for mq in range(4):
                mm = garder(copy.deepcopy(m), None, oeil=not mq & 2, balafres=bool(mq & 1))
                geo.export_geo(mm, W, H, os.path.join(A, 'geo/%s_m%d.geo.json' % (nom, mq)), bounds=(4, 3))
        else:
            geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % nom), bounds=(4, 3))
        print('%s : %d os, %d cubes, texture %dx%d' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))
    # le grand vautour de guerre : 1 texel par pixel (il est immense), plumages propres a lui
    import grand_vautour, anim_grand
    m = grand_vautour.build()
    W, H, pl = dense.pack(m, W=512, D=1)
    for i, (f, t) in enumerate(variantes()):
        grand_vautour.variante(f, t)
        img, glow = texture.paint(m, W, H, pl)
        Image.fromarray(img, 'RGBA').save(os.path.join(A, 'textures/entities/rats/grand_vautour_%d.png' % i), optimize=True)
    Image.fromarray(glow, 'RGBA').save(os.path.join(A, 'textures/entities/rats/grand_vautour_glow.png'), optimize=True)
    # un fichier par plateforme x marques (le jeu choisit le bon : cacher des os en jeu ne marchait pas)
    import copy
    from voir_gv import garder, CONFIGS
    # (marques : 0 = intact, 1 = balafre et borgne)
    for c in range(len(grand_vautour.COMBOS)):
        for mq in range(2):
            mm = garder(copy.deepcopy(m), grand_vautour.nacelles(c), oeil=not mq, balafres=bool(mq))
            geo.export_geo(mm, W, H, os.path.join(A, 'geo/grand_vautour_c%d_m%d.geo.json' % (c, mq)), bounds=(8, 8))
    anims.export(anim_grand.build(), os.path.join(A, 'animations/grand_vautour.animation.json'))
    print('grand_vautour : %d os, %d cubes, texture %dx%d' % (len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))
    anims.export(anim_rat.build(), os.path.join(A, 'animations/rat_tribu.animation.json'))
    anims.export(anim_rat.build_monture(), os.path.join(A, 'animations/rat_monture.animation.json'))
    anims.export(anim_rat.build_vautour(), os.path.join(A, 'animations/vautour_guerre.animation.json'))
    import objets
    objets.faire(A)
    if '--apercus' in sys.argv:
        import apercus_rats
        apercus_rats.faire(sys.argv[sys.argv.index('--apercus') + 1])


if __name__ == '__main__':
    main()
