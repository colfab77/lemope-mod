"""Ecrit dans le mod les chevaliers corrompus, leurs armes, leurs armures et l'armure du guerrier necromancien.

    python3 outils/chevaliers/fabriquer.py        (depuis la racine du depot)

- geo/ + animations/ + textures/entities/chevaliers/ : les quatre chevaliers (GeckoLib) ;
- pieces/*.json + textures/pieces/*.png : armes, ecu et armures, lus par chevalier/client/Pieces.java ;
- models/item, textures/items/chevaliers : modeles d'objets et icones des armures.
"""
import json
import os
import numpy as np
from PIL import Image
import chemins_chevaliers
import matieres_chevaliers  # noqa: F401
import anims
import dense2
import geo
import texture
from geo import Model
from rendu import render
import anim_chevalier
import armes
import chevalier
import necromancien
import porter

A = chemins_chevaliers.ASSETS
MOD = 'lemopemodv2'


def ecrire(chemin, d, **kw):
    p = os.path.join(A, chemin)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w', encoding='utf-8') as fh:
        json.dump(d, fh, ensure_ascii=False, **kw)
        fh.write('\n')


def image(chemin, im):
    p = os.path.join(A, chemin)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    im.save(p, optimize=True)


# ---------------------------------------------------------------- les quatre chevaliers
def creatures():
    for q in chevalier.QUI:
        n = 'chevalier_' + porter.NOMS[q]
        m = chevalier.build(q)
        W, H, pl = dense2.pack(m)
        img, gl = texture.paint(m, W, H, pl)
        image('textures/entities/chevaliers/%s.png' % n, Image.fromarray(img, 'RGBA'))
        image('textures/entities/chevaliers/%s_glow.png' % n, Image.fromarray(gl, 'RGBA'))
        geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % n), bounds=(4, 5) if q == 'boss' else (3, 4))
        anims.export(anim_chevalier.build(q, m), os.path.join(A, 'animations/%s.animation.json' % n))
        print(n, sum(len(b.cubes) for b in m.bones), 'cubes', (W, H))


# ---------------------------------------------------------------- pieces : quads tout faits, par os
def piece(nom, m, vers, os_ignores=()):
    """vers(os, point) : passe du dessin a l'espace du jeu. La texture porte la lueur dans sa moitie basse."""
    W, H, pl = dense2.pack(m)
    img, gl = texture.paint(m, W, H, pl)
    image('textures/pieces/%s.png' % nom, Image.fromarray(np.concatenate([img, gl]), 'RGBA'))
    oss, n = {}, 0
    for b in m.bones:
        if b.name in os_ignores:
            continue
        quads = []
        for c in b.cubes:
            P = {k: np.array(v, float) for k, v in geo.corners(c).items()}
            centre = np.array(c.origin, float) + np.array(c.size, float) / 2
            if c.rotation:
                R, pv = np.array(geo.rot_matrix(*c.rotation), float), np.array(c.pivot, float)
                P = {k: pv + R @ (v - pv) for k, v in P.items()}
                centre = pv + R @ (centre - pv)
            ce = np.array(vers(b, centre))
            for face, (idx, _) in geo.FACES.items():
                if face not in c.uv:
                    continue
                (u, v), (w, h) = c.uv[face]
                x0, y0, x1, y1 = int(u), int(v), int(np.ceil(u + w - 1e-6)), int(np.ceil(v + h - 1e-6))
                if not img[y0:max(y1, y0 + 1), x0:max(x1, x0 + 1), 3].any():
                    continue
                lum = int(gl[y0:max(y1, y0 + 1), x0:max(x1, x0 + 1), 3].any())
                S = [np.array(vers(b, P[i])) for i in idx]
                nn = np.cross(S[1] - S[0], S[2] - S[0])
                if np.linalg.norm(nn) < 1e-9:
                    continue
                nn = nn / np.linalg.norm(nn)
                milieu = sum(S) / 4
                if np.dot(nn, milieu - ce) < 0:              # la face regarde toujours vers l'exterieur
                    nn = -nn
                q = [lum] + [round(float(x), 3) for x in nn]
                for s, (a, bb) in zip(S, geo.QUAD_UV):
                    q += [round(float(x), 3) for x in s] + [round((u + a * w) / W, 5), round((v + bb * h) / (2 * H), 5)]
                quads.append(q)
                n += 1
        oss[b.name] = {'quads': quads}
        if b.parent:
            par = m.by_name[b.parent]
            oss[b.name].update(parent=b.parent, pivot=[b.pivot[0] - par.pivot[0], -(b.pivot[1] - par.pivot[1]), b.pivot[2] - par.pivot[2]],
                               rotation=[-b.rotation[0], b.rotation[1], -b.rotation[2]])
    ecrire('pieces/%s.json' % nom, {'texture': '%s:textures/pieces/%s.png' % (MOD, nom), 'os': oss}, separators=(',', ':'))
    print('piece', nom, n, 'faces', (W, 2 * H))


def sur_joueur(b, p):
    """Espace des modeles de joueur : y vers le bas, origine a l'articulation."""
    return [p[0] - b.pivot[0], -(p[1] - b.pivot[1]), p[2] - b.pivot[2]]


def en_main(b, p):
    """Espace des objets : la lame debout (y), son tranchant vers -x, la main a l'origine."""
    return [p[2], p[1], -p[0]]


# ---------------------------------------------------------------- armes
def modele_objet(nom, m, main):
    """models/item : le rendu est fait par RenduPiece ; seules les poses sont ici."""
    P = np.array([en_main(None, v) for q in geo.world_quads(m) for v in q[0]])
    a = np.radians(-45)
    r = np.array([[np.cos(a), -np.sin(a)], [np.sin(a), np.cos(a)]])
    Q = P[:, :2] @ r.T
    lo, hi = Q.min(0), Q.max(0)
    e = round(15.0 / max(hi - lo), 3)
    c = -(lo + hi) / 2 * e
    gui = {'rotation': [0, 0, -45], 'translation': [round(c[0], 2), round(c[1], 2), 0], 'scale': [e] * 3}
    e2 = e * 1.05
    fixe = {'rotation': [0, 180, 45], 'translation': [0, 0, 0], 'scale': [e2] * 3}
    y, t, t1 = main
    ecrire('models/item/%s.json' % nom, {
        'parent': 'builtin/entity', 'gui_light': 'front',
        'textures': {'particle': MOD + ':items/chevaliers/particule'},
        'display': {
            'thirdperson_righthand': {'rotation': [0, -90, 8], 'translation': [0, y, 0.5], 'scale': [t] * 3},
            'thirdperson_lefthand': {'rotation': [0, 90, -8], 'translation': [0, y, 0.5], 'scale': [t] * 3},
            'firstperson_righthand': {'rotation': [0, -90, 20], 'translation': [1.1, 2.6, 1.1], 'scale': [t1] * 3},
            'firstperson_lefthand': {'rotation': [0, 90, -20], 'translation': [1.1, 2.6, 1.1], 'scale': [t1] * 3},
            'ground': {'rotation': [0, 0, -45], 'translation': [0, 2, 0], 'scale': [0.42] * 3},
            'gui': gui, 'fixed': fixe}}, indent=1)


ARMES = {'fauchard': (armes.fauchard, (0, 0.95, 0.5)), 'knighthammerdroned': (armes.marteau, (0, 0.95, 0.6)),
         'knightsworddroned': (armes.epee, (1, 0.9, 0.62)), 'parjure': (armes.parjure, (2, 1.0, 0.62))}


def les_armes():
    for nom, (fn, main) in ARMES.items():
        m = Model(nom)
        m.bone('arme', None, [0, 0, 0])
        fn(armes.Pose(m, 'arme', (0, 0, 0)))
        piece(nom, m, en_main)
        modele_objet(nom, m, main)
    # l'ecu du Porte-Serment, recentre sur la main, la face vers +x
    src = chevalier.Model('x')
    d = chevalier.corps(src, 'epee')
    chevalier.KITS['epee'](src, d)
    m = Model('ecu')
    m.bone('ecu', None, [0, 0, 0])
    x0 = d['ax'] + 1.9
    for c in src.by_name['ecu'].cubes:
        c.origin = [c.origin[0] - x0, c.origin[1] - 13.5, c.origin[2]]
        if c.pivot:
            c.pivot = [c.pivot[0] - x0, c.pivot[1] - 13.5, c.pivot[2]]
        m.by_name['ecu'].cubes.append(c)
    piece('ecu_serment', m, lambda b, p: list(p))
    commun = {'parent': 'builtin/entity', 'gui_light': 'front', 'textures': {'particle': MOD + ':items/chevaliers/particule'}}
    disp = {'thirdperson_righthand': {'rotation': [90, 0, 0], 'translation': [2.5, 0, 0]},
            'thirdperson_lefthand': {'rotation': [90, 180, 0], 'translation': [2.5, 0, 0]},
            'firstperson_righthand': {'rotation': [0, 80, 0], 'translation': [0, -3, 0], 'scale': [0.6] * 3},
            'firstperson_lefthand': {'rotation': [0, -100, 0], 'translation': [0, -3, 0], 'scale': [0.6] * 3},
            'ground': {'rotation': [0, 0, 90], 'translation': [0, 2, 0], 'scale': [0.45] * 3},
            'gui': {'rotation': [10, -65, 0], 'translation': [0, 0, 0], 'scale': [0.78] * 3},
            'fixed': {'rotation': [0, 90, 0], 'scale': [0.8] * 3}}
    ecrire('models/item/ecu_serment.json', dict(commun, display=disp, overrides=[
        {'predicate': {'blocking': 1}, 'model': MOD + ':item/ecu_serment_garde'}]), indent=1)
    # en garde : la face vers l'avant, le haut vers le haut, devant le bras leve
    garde = dict(disp, thirdperson_righthand={'rotation': [36, 48, 0], 'translation': [4.6, -1.5, -4.2]},
                 thirdperson_lefthand={'rotation': [-144, -48, 180], 'translation': [4.6, -1.5, -4.2]},
                 firstperson_righthand={'rotation': [0, 85, 0], 'translation': [-4, 1, 0], 'scale': [0.7] * 3},
                 firstperson_lefthand={'rotation': [0, -95, 0], 'translation': [-4, 1, 0], 'scale': [0.7] * 3})
    ecrire('models/item/ecu_serment_garde.json', dict(commun, display=garde), indent=1)
    image('textures/items/chevaliers/particule.png', Image.new('RGBA', (16, 16), (84, 84, 96, 255)))


# ---------------------------------------------------------------- armures
MORCEAUX = (('helmet', ('armorHead',)), ('chestplate', ('armorBody', 'cape', 'armorRightArm', 'armorLeftArm')),
            ('leggings', ('armorBelt', 'tabardAv', 'tabardAr', 'armorRightLeg', 'armorLeftLeg')), ('boots', ('armorRightBoot', 'armorLeftBoot')))


def icones(reg, m):
    W, H, pl = dense2.pack(m)
    img, gl = texture.paint(m, W, H, pl)
    gl = gl.copy()
    gl[..., :3] = (gl[..., :3] * 0.4).astype(gl.dtype)
    for morceau, oss in MORCEAUX:
        ids = {id(c) for o in oss if o in m.by_name for c in m.by_name[o].cubes}
        Q = [(v, uv, 0) for v, uv, c in geo.world_quads(m) if id(c) in ids]
        def vue(fond):
            return np.array(render(Q, [img], (256, 256), 28, -12, glow_textures=[gl], bg=fond, ss=1)[0].convert('RGB'), float)
        n, b = vue((0, 0, 0)), vue((255, 255, 255))
        al = 255 - np.clip((b - n).mean(2), 0, 255)
        rgb = np.clip(n / np.maximum(al, 1)[..., None] * 255, 0, 255)
        im = Image.fromarray(np.dstack([rgb, al]).astype(np.uint8), 'RGBA').resize((64, 64), Image.BOX)
        x = np.array(im)
        x[..., 3] = np.where(x[..., 3] > 110, 255, 0)
        image('textures/items/chevaliers/%s_%s.png' % (reg, morceau), Image.fromarray(x, 'RGBA'))
        ecrire('models/item/%s_%s.json' % (reg, morceau), {'parent': 'item/generated', 'textures': {'layer0': '%s:items/chevaliers/%s_%s' % (MOD, reg, morceau)}}, indent=1)


def armures():
    for q in chevalier.QUI:
        reg = 'armure_' + porter.NOMS[q]
        m = porter.build(q)
        piece(reg, m, sur_joueur)
        icones(reg, m)
    m = necromancien.build()
    piece('armureguerriernecomancien', m, sur_joueur)
    icones('armureguerriernecomancien', m)


if __name__ == '__main__':
    creatures()
    les_armes()
    armures()
