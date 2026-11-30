"""Fabrique le Belbe (oiseau coureur), ses cavaliers, et les Wylkroms (quadrupedes) avec leur chevalier, leur tortue et leur char.

    python3 outils/belbe/fabriquer.py                       (depuis la racine du depot)
    python3 outils/belbe/fabriquer.py --apercus DOSSIER
"""
import os
import sys
import commun
import peinture_belbe as pb
from PIL import Image
import texture
import geo
import anims
import belbe
import oiseau
import dromaxe as dro
import cavaliers
import formes_douces
import char


def sortir(nom, m, W, H, plist, pelages, bornes, A, dossier_tex='textures/entities/belbe', suffixe=''):
    a = commun.ASSETS
    os.makedirs(os.path.join(a, dossier_tex), exist_ok=True)
    imgs = {}
    for k, pel in enumerate(pelages):
        pb.set_pelage(pel)
        img, glow = texture.paint(m, W, H, plist)
        imgs[pel] = (img, glow)
        Image.fromarray(img, 'RGBA').save(os.path.join(a, dossier_tex, '%s_%d.png' % (nom, k)))
        Image.fromarray(glow, 'RGBA').save(os.path.join(a, dossier_tex, '%s_%d_glow.png' % (nom, k)))
    geo.export_geo(m, W, H, os.path.join(a, 'geo/%s.geo.json' % nom), bounds=bornes)
    anims.export(A, os.path.join(a, 'animations/%s.animation.json' % nom))
    print('%s : %d os, %d cubes, texture %dx%d, %d pelages' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H, len(pelages)))
    return imgs


ORDRE_D = dro.PELAGES                                                             # Dromaxe : couleurs du desert
ORDRE_W = ['bleu', 'vert', 'rouge', 'dore', 'nuit', 'blanc', 'os', 'ancien']       # Wylkroms : 7 = pelage historique du Belbe
TEX_D, TEX_W = 'textures/entities/dromaxe', 'textures/entities/wylkroms'


EQUIPEMENT = ('selle', 'coffre_l', 'coffre_r')


def sans_os(path_in, path_out, retirer):
    """Copie d'un .geo.json sans certains os (et leurs enfants) : GeckoLib ne cache pas les os a la volee en jeu,
    on change donc de modele selon l'equipement (nu, selle, selle + coffres)."""
    import json
    d = json.load(open(path_in))
    for g in d['minecraft:geometry']:
        out = set(retirer)
        changed = True
        while changed:
            changed = False
            for b in g['bones']:
                if b.get('parent') in out and b['name'] not in out:
                    out.add(b['name'])
                    changed = True
        g['bones'] = [b for b in g['bones'] if b['name'] not in out]
    with open(path_out, 'w') as fh:
        json.dump(d, fh, indent=1)


def variantes_equipement(nom, coffres):
    """nom.geo.json (complet) -> nom_selle[_coffre].geo.json ; nom.geo.json devient la bete nue (a l'etat sauvage)."""
    g = os.path.join(commun.ASSETS, 'geo/%s.geo.json')
    if coffres:
        sans_os(g % nom, g % (nom + '_selle_coffre'), ())
        sans_os(g % nom, g % (nom + '_selle'), ('coffre_l', 'coffre_r'))
    else:
        sans_os(g % nom, g % (nom + '_selle'), ('coffre_l', 'coffre_r'))
    sans_os(g % nom, g % nom, EQUIPEMENT)


def decaler_z(m, dz):
    """Avance tout le modele de dz pixels (la selle de l'oiseau est ainsi centree sur l'entite, la ou le cavalier est pose)."""
    for b in m.bones:
        b.pivot[2] += dz
        for c in b.cubes:
            c.origin[2] += dz
            if c.pivot is not None:
                c.pivot[2] += dz


def modele(nom, fabrique, dz=0.0):
    m = geo.Model(nom)
    m.bone('root', None, [0, 0, 0])
    fabrique(m)
    if dz:
        decaler_z(m, dz)
    return m


def oiseau_selle(m):
    dro.dromaxe(m, 'root')


def oiseau_chevalier(m):
    dro.dromaxe(m, 'root', selle='fixe')
    cavaliers.chevalier(cavaliers.ModelDy(m, dro.SIEGE_Y - 21.0, dro.SIEGE_Z - 0.4), 'corps')
    dro.barde(m)


def wylkroms(m):
    belbe.belbe(m, 'root')


def wylkroms_chevalier(m):
    belbe.belbe(m, 'root', selle='fixe', coffres=False)
    cavaliers.chevalier(m, 'corps')
    cavaliers.barde_wylkroms(m)


def produire(nom, fabrique, pelages, dossier_tex, anims_, bornes, dossier_apercu, apercu, dz=0.0, taille=256, doux=False):
    m = modele(nom, fabrique, dz)
    pb.DOUX[0] = doux
    if doux:
        formes_douces.arrondir(m, formes_douces.CHAIR + ('b_crest',))
    W, H, plist = texture.pack(m, taille)
    imgs = sortir(nom, m, W, H, plist, pelages, bornes, anims_, dossier_tex)
    if dossier_apercu:
        if apercu == 'belbe':
            apercus.belbe(m, imgs, anims_, dossier_apercu, prefixe=nom)
        else:
            apercus.cavalier(nom, m, imgs, anims_, dossier_apercu)


def main():
    global apercus
    dossier = sys.argv[sys.argv.index('--apercus') + 1] if '--apercus' in sys.argv else None
    if dossier:
        import apercus
    # ---- le Belbe bleu (oiseau) et ses variantes
    produire('dromaxe', oiseau_selle, ORDRE_D, TEX_D, dro.animations(), (6, 3), dossier, 'belbe', dz=-dro.SIEGE_Z)
    produire('chevalier_dromaxe', oiseau_chevalier, ['os'], TEX_D,
             cavaliers.fusionner(dro.animations(), cavaliers.anim_chevalier()), (6, 4), dossier, 'cav', dz=-dro.SIEGE_Z)
    variantes_equipement('dromaxe', False)
    # ---- le Belbe bleu d'origine : jamais de selle ni de coffres sur son modele
    sans_os(os.path.join(commun.ASSETS, 'geo/belbe.geo.json'), os.path.join(commun.ASSETS, 'geo/belbe.geo.json'), EQUIPEMENT)
    # ---- le Wylkroms (reptile quadrupede) et ses variantes
    produire('wylkroms', wylkroms, ORDRE_W, TEX_W, belbe.animations(), (4, 3), dossier, 'belbe', doux=True)
    produire('chevalier_wylkroms', wylkroms_chevalier, ['os'], TEX_W,
             cavaliers.fusionner(belbe.animations(), cavaliers.anim_chevalier()), (4, 4), dossier, 'cav', doux=True)
    variantes_equipement('wylkroms', True)
    # ---- le char de Wylkroms (le char squelettique d'origine reste intact)
    m = formes_douces.arrondir(char.build(), formes_douces.CHAIR + ('b_crest',))
    pb.DOUX[0] = True
    W, H, plist = texture.pack(m, 512)
    pb.set_pelage('os')
    img, glow = texture.paint(m, W, H, plist)
    a = commun.ASSETS
    Image.fromarray(img, 'RGBA').save(os.path.join(a, 'textures/entities/texture_char_wylkroms.png'))
    A = char.animations()
    geo.export_geo(m, W, H, os.path.join(a, 'geo/char_wylkroms.geo.json'), bounds=(10, 5))
    anims.export(A, os.path.join(a, 'animations/char_wylkroms.animation.json'))
    print('char_wylkroms : %d os, %d cubes, texture %dx%d' % (len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))
    if dossier:
        apercus.char(m, img, glow, A, dossier)


if __name__ == '__main__':
    main()
