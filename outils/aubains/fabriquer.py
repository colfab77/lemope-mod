"""Fabrique les Aubains en jeu : 23 modeles, textures, lueurs, et un jeu d'animations par corps.

    python3 outils/aubains/fabriquer.py            (depuis la racine du depot)
    python3 outils/aubains/fabriquer.py film DOSSIER   planche des animations

L'ordre de APPARENCES est celui de village/Apparence.java : ajouter seulement a la fin (le numero est sauvegarde)."""
import os
import sys
from concurrent.futures import ProcessPoolExecutor
from PIL import Image
import chemins_aubains  # noqa: F401
import anim_aubains
import anims
import aubains as A
import dense2
import geo
import texture
import variantes as V
from formes_epique import agrandir

ICI = os.path.dirname(os.path.abspath(__file__))
ASSETS = os.path.join(ICI, '..', '..', 'src/main/resources/assets/lemopemodv2')
SORTIE = os.path.join(ASSETS, 'textures/entities/aubains')
NAISSANCES = ('foret', 'neige', 'desert', 'spores', 'cendre')
APPARENCES = [(c + '_' + n, c) for c in ('cornu', 'masque', 'fele') for n in NAISSANCES] + [(n, V.CORPS[n]) for n in ('corbeau', 'sirene', 'tortue', 'arkhan', 'batisseur', 'fermier', 'mineur', 'eleveur')]


def modele(nom, corps):
    return V.TOUTES[nom]() if nom in V.TOUTES else A.TYPES[corps](nom.split('_')[1])


def un(x):
    nom, corps = x
    m = modele(nom, corps)
    W, H, pl = dense2.pack(m, D=2)
    img, gl = texture.paint(m, W, H, pl)
    gl[gl[..., 3] == 0] = 0
    for suf, im in (('', img), ('_glow', gl)):
        Image.fromarray(im, 'RGBA').save(os.path.join(SORTIE, nom + suf + '.png'), optimize=True)
    agrandir(m, A.ECHELLE[corps])
    m.name = 'aubain_' + nom
    geo.export_geo(m, W, H, os.path.join(ASSETS, 'geo/aubain_%s.geo.json' % nom), bounds=(5, 5))
    return '%-14s %3d cubes %dx%d' % (nom, sum(len(b.cubes) for b in m.bones), W, H)


def film(d):
    from scene import scene, acteur, peint, FOND
    os.makedirs(d, exist_ok=True)
    for nom, corps in (('cornu_foret', 'cornu'), ('masque_spores', 'masque'), ('fele_neige', 'fele')):
        J = anim_aubains.jeu(corps, 1)
        o = Image.new('RGB', (8 * 230, len(J) * 270), FOND)
        m = modele(nom, corps); t = peint(m)
        for j, (n, a) in enumerate(J.items()):
            for i in range(8):
                p = anims.pose(a, a['animation_length'] * i / 8)
                o.paste(scene([acteur(m, t, p)], 60, -6, (230, 270), fit=((-34, -4, -40), (34, 76, 40))).convert('RGB'), (i * 230, j * 270))
        o.save('%s/film_%s.png' % (d, corps))


def main():
    if sys.argv[1:2] == ['film']:
        return film(sys.argv[2])
    os.makedirs(SORTIE, exist_ok=True)
    for c in ('cornu', 'masque', 'fele'):
        anims.export(anim_aubains.jeu(c, A.ECHELLE[c]), os.path.join(ASSETS, 'animations/aubain_%s.animation.json' % c))
    with ProcessPoolExecutor(4) as ex:
        for r in ex.map(un, APPARENCES):
            print(r)


if __name__ == '__main__':
    main()
