"""Fabrique le clan des fennecs et leurs scorpions : modeles, textures (variantes), animations, icones.

    python3 outils/fennecs/fabriquer.py        (depuis la racine du depot)

Fennecs : un modele par metier, 12 textures (4 pelages x 3 tissus, indice = pelage * 3 + tissu, comme les rats)
et un calque lumineux. Animations : celles de la tribu des rats (memes noms d'os).
Scorpions : un modele nu (sauvage), un avec selle, un avec selle + sacoches et cage (GeckoLib ne cache pas
les os en jeu : le jeu choisit le fichier), 2 souches (0 = os, 1 = braise) + calques lumineux.
"""
import os
from PIL import Image
import commun
import matieres
import texture
import geo
import anims
import dense2
import fennec
import scorpion
import anim_scorpion
import anim_rat
import anim_fennec


def variantes():
    for p in matieres.ORDRE_PELAGES:
        for t in matieres.ORDRE_TISSUS:
            yield p, t


def main():
    A = commun.ASSETS
    dt = os.path.join(A, 'textures/entities/fennecs')
    os.makedirs(dt, exist_ok=True)
    for cl in fennec.CLASSES:
        m = fennec.build(cl)
        nom = 'fennec_' + cl
        W, H, pl = dense2.pack(m)
        matieres.carapace('braise' if cl == 'chef' else 'os')
        for i, (p, t) in enumerate(variantes()):
            matieres.variante(p, t)
            img, glow = texture.paint(m, W, H, pl)
            Image.fromarray(img, 'RGBA').save(os.path.join(dt, '%s_%d.png' % (nom, i)), optimize=True)
        Image.fromarray(glow, 'RGBA').save(os.path.join(dt, '%s_glow.png' % nom), optimize=True)
        geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % nom), bounds=(4, 4))
        print('%s : %d os, %d cubes, texture %dx%d' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))
    anims.export(anim_fennec.build(), os.path.join(A, 'animations/fennec_tribu.animation.json'))
    ds = os.path.join(A, 'textures/entities/scorpion')
    os.makedirs(ds, exist_ok=True)
    full = scorpion.build(selle=2)
    W, H, pl = dense2.pack(full, D=2)
    for i, souche in enumerate(scorpion.SOUCHES):
        matieres.variante('sable', 'sang')
        matieres.carapace(souche)
        img, glow = texture.paint(full, W, H, pl)
        Image.fromarray(img, 'RGBA').save(os.path.join(ds, 'scorpion_fennec_%d.png' % i), optimize=True)
        Image.fromarray(glow, 'RGBA').save(os.path.join(ds, 'scorpion_fennec_%d_glow.png' % i), optimize=True)
    # les trois modeles partagent la texture : on enleve des os du modele complet
    import copy
    for suffixe, garde in (('', 0), ('_selle', 1), ('_selle_coffre', 2)):
        m = copy.deepcopy(full)
        if garde < 2:
            sel = m.by_name['selle']
            if garde == 0:
                m.bones = [b for b in m.bones if b.name != 'selle']
            else:
                sel.cubes = sel.cubes[:NB_SELLE[0]]
        geo.export_geo(m, W, H, os.path.join(A, 'geo/scorpion_fennec%s.geo.json' % suffixe), bounds=(6, 5))
    anims.export(anim_scorpion.build(), os.path.join(A, 'animations/scorpion_fennec.animation.json'))
    print('scorpion : %d os, %d cubes, texture %dx%d' % (len(full.bones), sum(len(b.cubes) for b in full.bones), W, H))
    import objets
    objets.faire(A)


NB_SELLE = [0]

if __name__ == '__main__':
    # nombre de cubes de la selle simple (avant les sacoches et la cage), mesure sur un modele a niveau 1
    s1 = scorpion.build(selle=1)
    NB_SELLE[0] = len(s1.by_name['selle'].cubes)
    main()
