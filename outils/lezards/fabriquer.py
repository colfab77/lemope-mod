"""Fabrique le peuple des lezards : modeles, textures (variantes et lueurs), animations.

    python3 outils/lezards/fabriquer.py        (depuis la racine du depot)

Hommes-lezards : un modele par rang, trois robes chacun, animations communes (lezards_tribu).
Lezard de guerre et crapaud-tonnerre : modele nu, « _selle » et « _selle_coffre » (harnais de guerre), meme texture.
Hydre du Marais : un modele, quatre robes.
"""
import os
from concurrent.futures import ProcessPoolExecutor
from PIL import Image
import chemins
import matieres_lezards as ML
import texture
import geo
import anims
import dense2
import homme_lezard
import crapaud
import hydre
import monture_lezard
import anim_lezards

A = chemins.ASSETS
SORTIE = os.path.join(A, 'textures/entities/lezards')
ROBES_RANGS = {'eclaireur': ('emeraude', 'marecage', 'corail'), 'jaguar': ('ocre', 'emeraude', 'corail'), 'aigle': ('lagune', 'albatre', 'corail'),
               'gardien': ('marecage', 'obsidienne', 'lagune'), 'pretre': ('corail', 'albatre', 'emeraude'), 'empereur': ('obsidienne', 'albatre', 'emeraude')}
ROBES_CRAPAUD = ('marecage', 'lagune', 'corail', 'venin')
ROBES_HYDRE = ('venin', 'emeraude', 'obsidienne', 'lagune')


def tailler(full, partiel):
    """Modele complet ou chaque os ne garde que les cubes du modele partiel : meme texture pour toutes les configurations."""
    import copy
    m = copy.deepcopy(full)
    noms = {b.name: b for b in partiel.bones}
    m.bones = [b for b in m.bones if b.name in noms]
    for b in m.bones:
        b.cubes = b.cubes[:len(noms[b.name].cubes)]
    m.by_name = {b.name: b for b in m.bones}
    return m


def ecrire(nom, full, configs, robes, peindre, W, D, bornes):
    W, H, pl = dense2.pack(full, W=W, D=D)
    for i, r in enumerate(robes):
        peindre(r)
        for suffixe, img in zip(('', '_glow'), texture.paint(full, W, H, pl)):
            Image.fromarray(img, 'RGBA').save(os.path.join(SORTIE, '%s_%d%s.png' % (nom, i, suffixe)), optimize=True)
    for suffixe, partiel in configs:
        geo.export_geo(tailler(full, partiel), W, H, os.path.join(A, 'geo/%s%s.geo.json' % (nom, suffixe)), bounds=bornes)
    return '%s : %d os, %d cubes, texture %dx%d' % (nom, len(full.bones), sum(len(b.cubes) for b in full.bones), W, H)


def rang(r):
    m = homme_lezard.build(r)
    return ecrire('lezard_' + r, m, [('', m)], ROBES_RANGS[r], ML.robe, 1024, 2, (5, 5))


def bete(nom):
    if nom == 'hydre':
        m = hydre.build()
        return ecrire('hydre_du_marais', m, [('', m)], ROBES_HYDRE, ML.robe, 1024, 1, (18, 12))
    mod, robes, peindre = {'crapaud_tonnerre': (crapaud, ROBES_CRAPAUD, ML.robe),
                           'lezard_de_guerre': (monture_lezard, tuple(monture_lezard.ROBES), monture_lezard.robe)}[nom]
    return ecrire(nom, mod.build(2), [('', mod.build(0)), ('_selle', mod.build(1)), ('_selle_coffre', mod.build(2))], robes, peindre, 1024, 2, (7, 6))


def main():
    os.makedirs(SORTIE, exist_ok=True)
    with ProcessPoolExecutor(4) as ex:
        for f in [ex.submit(bete, n) for n in ('hydre', 'crapaud_tonnerre', 'lezard_de_guerre')] + [ex.submit(rang, r) for r in homme_lezard.CLASSES]:
            print(f.result())
    for nom, an in (('lezards_tribu', anim_lezards.hommes()), ('lezard_de_guerre', anim_lezards.monture(monture_lezard.K)),
                    ('crapaud_tonnerre', anim_lezards.crapaud()), ('hydre_du_marais', anim_lezards.hydre())):
        anims.export(an, os.path.join(A, 'animations/%s.animation.json' % nom))


if __name__ == '__main__':
    main()
