"""Planches d'apercu : python3 outils/epique/voir.py DOSSIER [puffle|escargot|phenix]   (depuis la racine)"""
import os
import sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont
import matieres_epique  # noqa: F401
import dense2
import texture
import geo
from geo import Model
from rendu import render
import puffle
import escargot
import phenix
import loup
import hippo2
import abominotouffe

FOND = (56, 62, 74)
POLICE = '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'


def sexe(v, nom, vec):   # une rotation pour les deux cotes, en miroir
    v[nom + '_l'] = vec
    v[nom + '_r'] = (vec[0], -vec[1], -vec[2], -vec[3], vec[4], vec[5])


def joueur(pied, e=1.0):
    """Silhouette d'un joueur (1,8 bloc) pour l'echelle."""
    m = Model('joueur')
    m.bone('root', None, [0, 0, 0])
    x, y, z = pied
    for (ox, oy, oz, sx, sy, sz, mat) in ((-4, 0, -2, 8, 12, 4, 'e_manteau2'), (-8, 12, -2, 16, 12, 4, 'e_joueur'), (-4, 24, -4, 8, 8, 8, 'e_tete')):
        k = 0.9 * e
        m.cube('root', [x + ox * k, y + oy * k, z + oz * k], [sx * k, sy * k, sz * k], mat)
    return m


for n_, c_ in (('e_manteau2', (60, 60, 120)), ('e_joueur', (60, 160, 160)), ('e_tete', (200, 150, 120))):
    matieres_epique.MATIERES[n_] = ('peau', c_, tuple(int(x * 0.85) for x in c_))
    texture.PAL[n_] = c_


def peint(m):
    W, H, pl = dense2.pack(m, D=2)
    return texture.paint(m, W, H, pl)


def vue(m, pose, caches, yaw, pitch, taille, tex, compagnon=None):
    def visible(b):
        while b:
            if any(b.name.startswith(x) for x in caches):
                return False
            b = m.by_name[b.parent] if b.parent else None
        return True
    garde = {id(c) for b in m.bones if visible(b) for c in b.cubes}
    q = [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose) if id(c) in garde]
    def doux(g):                                     # le jeu n'a pas de halo : on l'attenue dans l'apercu
        g = g.copy()
        g[..., :3] = (g[..., :3] * 0.4).astype(g.dtype)
        return g
    T, G = [tex[0]], [doux(tex[1])]
    if compagnon:
        i, g = peint(compagnon)
        q += [(v, uv, 1) for v, uv, c in geo.world_quads(compagnon)]
        T.append(i)
        G.append(doux(g))
    return render(q, T, taille, yaw, pitch, glow_textures=G, bg=FOND)[0]


def planche(f, cases, cols):
    """cases : [(titre, image)] de meme taille."""
    w, h = cases[0][1].size
    rows = (len(cases) + cols - 1) // cols
    o = Image.new('RGB', (w * cols, h * rows), FOND)
    for i, (t, im) in enumerate(cases):
        ImageDraw.Draw(im).text((16, 12), t, fill=(226, 234, 246), font=ImageFont.truetype(POLICE, 20))
        o.paste(im, (i % cols * w, i // cols * h))
    o.save(f)
    print('->', f, o.size)


def poses():
    vol = {'corps': (-14, 0, 0, 0, 4, 0), 'cou': (34, 0, 0, 0, 0, 0), 'tete': (-18, 0, 0, 0, 0, 0)}
    sexe(vol, 'patte', (-78, 0, 0, 0, 2, 2))
    sexe(vol, 'aile', (0, 0, 14, 0, 0, 0))
    sexe(vol, 'aile3', (0, 0, -16, 0, 0, 0))
    peche = {'machoire': (-24, 0, 0, 0, 0, 0), 'tete': (12, 0, 0, 0, 0, 0)}
    ph = {'cou': (10, 0, 0, 0, 0, 0), 'cou2': (0, 0, 0, 0, 0, 0)}
    sexe(ph, 'aile', (0, 0, 16, 0, 0, 0))
    sexe(ph, 'aile2', (0, 0, -8, 0, 0, 0))
    sexe(ph, 'aile3', (0, 0, -14, 0, 0, 0))
    sexe(ph, 'cuisse', (-70, 0, 0, 0, 0, 0))
    sexe(ph, 'tibia', (-14, 0, 0, 0, 0, 0))
    sexe(ph, 'pied', (-60, 0, 0, 0, 0, 0))
    for g in 'lcr':
        for t, a in ((1, 6), (2, 5), (3, -7), (4, -9)):
            ph['traine%d_%s' % (t, g)] = (a, 0, 0, 0, 0, 0)
    return vol, peche, ph


def mesure(m, pose, caches, e):
    pts = np.array([v for q in geo.world_quads(m, pose) if not any(q[2] in b.cubes for b in m.bones if b.name.startswith(caches)) for v in q[0]])
    t = (pts.max(0) - pts.min(0)) * e / 16
    print('taille en blocs (largeur, hauteur, longueur) :', np.round(t, 1))


def main(d, quoi):
    vol, peche, ph = poses()
    os.makedirs(d, exist_ok=True)
    if 'puffle' in quoi:
        m = puffle.build(); t = peint(m)
        mesure(m, None, ('aile',), 1.25); mesure(m, vol, ('pliee',), 1.25)
        T = (640, 620)
        J = joueur([26, 0, 4], 1 / 1.25)
        planche(d + '/polar_puffle.png', [
            ('Polar Puffle (au sol)', vue(m, None, ['aile'], 38, -8, T, t, J)), ('profil', vue(m, None, ['aile'], 90, -3, T, t)),
            ('face', vue(m, None, ['aile'], 0, -4, T, t)), ('bec ouvert', vue(m, peche, ['aile'], 60, -4, T, t)),
            ('en vol', vue(m, vol, ['pliee'], 40, -24, T, t)), ('en vol, dessus', vue(m, vol, ['pliee'], 205, -48, T, t))], 3)
        print(sum(len(b.cubes) for b in m.bones), t[0].shape)
    if 'escargot' in quoi:
        m = escargot.build(); t = peint(m)
        mesure(m, None, ('harnais',), 1.4)
        T = (640, 560)
        J = joueur([26, 0, -14], 1 / 1.4)
        planche(d + '/escargot_polaire.png', [
            ('Escargot polaire (sauvage)', vue(m, None, ['harnais'], 38, -10, T, t, J)), ('profil', vue(m, None, ['harnais'], 90, -3, T, t)),
            ('face', vue(m, None, ['harnais'], 0, -5, T, t)), ('equipe : selle, coffre, lanternes', vue(m, None, [], 38, -10, T, t)),
            ('equipe, profil', vue(m, None, [], 90, -3, T, t)), ('dos', vue(m, None, ['harnais'], 215, -14, T, t))], 3)
        print(sum(len(b.cubes) for b in m.bones), t[0].shape)
    if 'phenix' in quoi:
        m = phenix.build(); t = peint(m)
        mesure(m, ph, ('rien',), 5)
        J = joueur([0, 53, 4], 1 / 5)
        T = (960, 640)
        planche(d + '/cigogne_phenix.png', [
            ('Cigogne-phenix (en vol)', vue(m, ph, [], 40, -26, T, t, J)), ('profil', vue(m, ph, [], 90, -6, T, t)),
            ('vue de dessus', vue(m, ph, [], 150, -62, T, t)), ('buste', vue(m, ph, ['traine', 'aile', 'cuisse', 'queue'], 42, -4, T, t))], 2)
        print(sum(len(b.cubes) for b in m.bones), t[0].shape)

    if 'loup' in quoi or 'volf' in quoi:
        for nom, volf, e, robes in (('loup', False, 1.35, ('neige', 'argent', 'creme', 'nuit', 'aurore')), ('volf', True, 1.8, ('', '_roux', '_acier', '_cendre', '_sang'))):
            if nom not in quoi:
                continue
            robes = [('volf' if volf else 'licorne_') + r for r in robes]
            m = loup.build(volf)
            matieres_epique.robe(robes[0])
            t = peint(m)
            mesure(m, None, ('rien',), e)
            T = (640, 560)
            J = joueur([22 if not volf else 30, 0, -14], 1 / e)
            crie = {'machoire': (-44, 0, 0, 0, 0, 0), 'tete': (14, 0, 0, 0, 0, 0)}
            volp = {}
            if volf:
                sexe(volp, 'aile', (0, 0, 50, 0, 0, 0)); sexe(volp, 'aile2', (0, 0, 14, 0, 0, 0)); sexe(volp, 'aile3', (0, 0, 8, 0, 0, 0))
            titre = 'Volf' if volf else 'Loup a corne'
            cases = [(titre, vue(m, volp, [], 38, -8, T, t, J)), ('profil', vue(m, volp, [], 90, -3, T, t)),
                     ('face' if not volf else 'vue de dessus', vue(m, volp, [], 0 if not volf else 205, -4 if not volf else -48, T, t)),
                     ('gueule ouverte', vue(m, crie, ['aile'], 55, -4, T, t))]
            for r in robes[1:]:
                matieres_epique.robe(r)
                cases.append((r.split('_')[-1] + (' (rare)' if r == robes[-1] else ''), vue(m, volp, [], 40, -8, T, peint(m))))
            planche(d + ('/volf.png' if volf else '/loup_a_corne.png'), cases, 4)
            print(sum(len(b.cubes) for b in m.bones), t[0].shape)
    if 'hippo' in quoi:
        m = hippo2.build(); t = peint(m); T = (760, 560)
        mesure(m, None, ('rien',), 1.3)
        ouvre = {'machoire': (-34, 0, 0, 0, 0, 0), 'tete': (16, 0, 0, 0, 0, 0)}
        enfoui = {'corps': (0, 0, 0, 0, -34.6, 0)}
        planche(d + '/hippo_des_sables.png', [
            ('Hippo des sables', vue(m, None, [], 38, -10, T, t, joueur([34, 0, -40], 1 / 1.3))), ('profil', vue(m, None, [], 90, -3, T, t)),
            ('face', vue(m, None, [], 0, -4, T, t)), ('gueule ouverte', vue(m, ouvre, [], 40, -4, T, t)),
            ('dos', vue(m, None, [], 215, -24, T, t)), ('embusque sous le sable', vue(m, enfoui, ['epaule', 'cuisse', 'machoire', 'queue'], 30, -14, T, t, sable()))], 3)
        print(sum(len(b.cubes) for b in m.bones), t[0].shape)
    if 'abomino' in quoi:
        m = abominotouffe.build(); t = peint(m); T = (640, 560)
        mesure(m, None, ('rien',), 1.0)
        n = abominotouffe.build(True); u = peint(n)
        planche(d + '/abominotouffe.png', [
            ('Abominotouffe', vue(m, None, [], 36, -12, T, t, joueur([34, 0, -14]))), ('profil', vue(m, None, [], 90, -3, T, t)),
            ('face', vue(m, None, [], 0, -4, T, t)), ('tondue', vue(n, None, [], 36, -12, T, u)), ('tondue, profil', vue(n, None, [], 90, -3, T, u)),
            ('dos', vue(m, None, [], 215, -20, T, t))], 3)
        print(sum(len(b.cubes) for b in m.bones), t[0].shape)


def sable():
    m = Model('sable')
    m.bone('root', None, [0, 0, 0])
    m.cube('root', [-30, -44, -76], [60, 44, 112], 'e_gres')
    return m


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2:] or ['puffle', 'escargot', 'phenix'])
