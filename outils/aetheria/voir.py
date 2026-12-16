"""Planches d'apercu d'Aetheria.

    python3 outils/aetheria/voir.py DOSSIER [vues] [tenues] [portrait] [poses] [combat]
"""
import os
import sys
import numpy as np
from PIL import Image, ImageDraw
import chemins_aetheria  # noqa: F401
import matieres_aetheria as MA
import dense2
import texture
import geo
import anims
from rendu import render, view_matrix
from apercus import police
import aetheria
import anim_aetheria

FOND = (52, 56, 66)
TXT = (240, 214, 150)
dense2.FIN.update({'a_gear': 4, 'a_lace': 4, 'a_eye': 6, 'a_hair': 3})
ARMURE = ('armure_torse', 'armure_bras_l', 'armure_bras_r', 'armure_avbras_l', 'armure_avbras_r', 'armure_bassin',
          'armure_tibia_l', 'armure_tibia_r', 'armure_pied_l', 'armure_pied_r')
ARMEE = ('poignees',)
PAISIBLE = ('arme', 'arme_g')
TENUE = {'v': 'cuivre'}


def _cache(c):
    return tuple(c) + (() if TENUE['v'] == 'cuivre' else ARMURE)


def peint(m, tenue='cuivre'):
    TENUE['v'] = tenue
    W, H, pl = dense2.pack(m)
    MA.variante(tenue)
    return texture.paint(m, W, H, pl)


def quads(m, pose=None, cacher=PAISIBLE):
    ids = {id(c) for b in _cache(cacher) for c in m.by_name[b].cubes}
    return [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose) if id(c) not in ids]


def titre(im, s, taille=20):
    ImageDraw.Draw(im).text((14, 10), s, fill=TXT, font=police(taille))


def sauver(o, dossier, nom):
    f = os.path.join(dossier, nom + '.png')
    o.save(f)
    print('->', f)


def vues(dossier, tenue='cuivre'):
    m = aetheria.build()
    img, gl = peint(m, tenue)
    q = quads(m)
    o = Image.new('RGB', (480 * 4, 820), FOND)
    for i, (n, y, p) in enumerate((('face', 0, -5), ('trois quarts', 35, -8), ('profil', 90, -3), ('dos', 200, -10))):
        im = render(q, [img], (480, 820), y, p, glow_textures=[gl], bg=FOND)[0]
        titre(im, 'Aetheria - %s' % n)
        o.paste(im, (i * 480, 0))
    sauver(o, dossier, 'aetheria_vues_%s' % tenue)



def portrait(dossier, tenue='cuivre'):
    m = aetheria.build()
    img, gl = peint(m, tenue)
    q = quads(m)
    tete = {'tete', 'machoire', 'cou'}
    sel = [(v, uv, 0) for v, uv, c in geo.world_quads(m) if any(c is cc for b in tete for cc in m.by_name[b].cubes)]
    o = Image.new('RGB', (520 * 3, 520), FOND)
    for i, (y, p) in enumerate(((0, -4), (30, -6), (75, -4))):
        V = view_matrix(y, p)
        Pp = np.array([v for t in sel for v in t[0]]) @ V.T
        lo, hi = Pp.min(0), Pp.max(0)
        im = render(q, [img], (520, 520), y, p, glow_textures=[gl], fit=(lo, hi), bg=FOND)[0]
        o.paste(im, (i * 520, 0))
    titre(o, 'Aetheria - visage (iris d\'or allumes, chignons cercles de cuivre, col Ligavox)')
    sauver(o, dossier, 'aetheria_portrait')


def tenues(dossier):
    m = aetheria.build()
    o = Image.new('RGB', (520 * 3, 820), FOND)
    for i, t in enumerate(MA.ORDRE):
        img, gl = peint(m, t)
        im = render(quads(m), [img], (520, 820), 30, -7, glow_textures=[gl], bg=FOND)[0]
        titre(im, {'atelier': "Tenue d'atelier", 'generale': 'Tenue de generale', 'cuivre': 'Avec son armure (objet)'}[t])
        o.paste(im, (i * 520, 0))
    sauver(o, dossier, 'aetheria_tenues')


def poses(dossier, liste, nom, tenue='cuivre', yaw=35):
    m = aetheria.build()
    img, gl = peint(m, tenue)
    A = anim_aetheria.build()
    items = []
    for an, tt, arme, lib in liste:
        pose = anims.pose(A[an], tt)
        items.append((lib, quads(m, pose, cacher=ARMEE if arme else PAISIBLE)))
    V = view_matrix(yaw, -6)
    Pp = np.array([v for it in items for qq in it[1] for v in qq[0]]) @ V.T
    fit = (Pp.min(0), Pp.max(0))
    o = Image.new('RGB', (460 * len(items), 780), FOND)
    for i, (lib, q) in enumerate(items):
        im = render(q, [img], (460, 780), yaw, -6, glow_textures=[gl], fit=fit, bg=FOND)[0]
        titre(im, lib, 18)
        o.paste(im, (i * 460, 0))
    sauver(o, dossier, nom)


VIE = [('idle', 1.5, False, 'Repos (main sur la hanche)'), ('walk', 0.25, False, 'Marche'), ('analyse', 1.2, False, 'Analyse (scan des iris)'),
       ('faction', 1.0, True, 'Tient la position'), ('veille', 0.5, False, 'Desactivee (a genoux)'), ('salut', 1.0, True, 'Salut a la rapiere')]
COMBAT = [('garde', 0.5, True, 'En garde (deux rapieres)'), ('attack', 0.22, True, 'Estocade droite'), ('attack', 0.5, True, 'Revers gauche'),
          ('fente', 0.35, True, 'Fente (botte rapide)'), ('death', 1.0, False, 'Hors service')]

if __name__ == '__main__':
    d = sys.argv[1]
    os.makedirs(d, exist_ok=True)
    for w in sys.argv[2:] or ['vues', 'tenues', 'portrait', 'poses', 'combat']:
        if w == 'vues':
            vues(d)
        elif w == 'tenues':
            tenues(d)
        elif w == 'portrait':
            portrait(d)
        elif w == 'poses':
            poses(d, VIE, 'aetheria_poses_vie')
        elif w == 'faction':
            poses(d, [('faction', 1.0, True, 'Tient la position (armure)'), ('faction', 2.5, True, 'Tient la position (scan)')],
                  'aetheria_faction', yaw=30)
            poses(d, [('faction', 1.0, True, 'Tient la position (atelier)')], 'aetheria_faction_atelier', tenue='atelier', yaw=30)
        elif w == 'monte':
            poses(d, [('monte', 0.5, False, 'A cheval (face)'), ('monte', 0.5, False, 'A cheval (profil)')], 'aetheria_monte', yaw=20)
            poses(d, [('monte', 0.5, False, 'A cheval (profil)')], 'aetheria_monte_profil', yaw=90)
        elif w == 'combat':
            poses(d, COMBAT, 'aetheria_poses_combat', yaw=50)
