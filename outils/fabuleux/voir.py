"""Planches d'apercu : python3 outils/fabuleux/voir.py DOSSIER [griffon|garou|minotaure|mimique|groupe]   (depuis la racine)"""
import os
import sys
import formes_fab  # noqa: F401
import matieres_fab as MF
import voir_epique as VE
import griffon
import loup_garou
import minotaure
import mimique
from voir_epique import vue, peint, planche, joueur, sexe, mesure


def os_(d, **k):
    """Pose : tete=(rx, ry, rz) ou 6 valeurs ; 'bras=' applique le miroir aux deux cotes, 'bras_l=' un seul."""
    for n, v in k.items():
        v = tuple(v) + (0,) * (6 - len(v))
        if d is not None and n.endswith('__'):
            sexe(d, n[:-2], v)
        else:
            d[n] = v
    return d


def pose(**k):
    return os_({}, **k)


def p_griffon():
    vol = pose(corps=(6, 0, 0), aile__=(0, 0, 24), aile2__=(0, 0, -4), aile3__=(0, 0, -14), epaule__=(-42, 0, 0), avpatte__=(66, 0, 0), main__=(-52, 0, 0),
               cuisse__=(-46, 0, 0), tibia__=(-10, 0, 0), pied__=(-34, 0, 0), cou=(-14, 0, 0), tete=(8, 0, 0), queue1=(10, 0, 0))
    cabre = pose(corps=(38, 0, 0, 0, 5, 0), cou=(-22, 0, 0), tete=(-18, 0, 0), machoire=(-26, 0, 0), aile__=(0, 0, 44), aile2__=(0, 0, 8), epaule_l=(44, 0, 0), avpatte_l=(-20, 0, 0),
                 epaule_r=(20, 0, 0), avpatte_r=(-46, 0, 0), cuisse__=(-30, 0, 0), tibia__=(-8, 0, 0), queue1=(-30, 0, 0))
    return vol, cabre


def p_garou():
    hurle = pose(torse=(24, 0, 0), cou=(24, 0, 0), tete=(34, 0, 0), machoire=(-34, 0, 0), bras__=(-14, 0, 30), avbras__=(26, 0, 0), main__=(18, 0, 0), oreille__=(-20, 0, 0))
    griffe = pose(torse=(-6, -22, 0), machoire=(-36, 0, 0), bras_r=(118, 0, -14), avbras_r=(34, 0, 0), main_r=(-20, 0, 0), bras_l=(-26, 0, 22), avbras_l=(30, 0, 0),
                  cuisse_l=(26, 0, 0), cuisse_r=(-24, 0, 0), tete=(4, 14, 0))
    course = pose(corps=(-58, 0, 0, 0, -3.5, 0), torse=(-10, 0, 0), cou=(34, 0, 0), tete=(26, 0, 0), machoire=(-22, 0, 0), bras_l=(98, 0, 6), avbras_l=(-16, 0, 0), main_l=(30, 0, 0),
                  bras_r=(38, 0, -6), avbras_r=(26, 0, 0), main_r=(-10, 0, 0), cuisse_l=(84, 0, 0), cuisse_r=(28, 0, 0), tibia_r=(-20, 0, 0), queue1=(50, 0, 0))
    return hurle, griffe, course


def p_mino():
    repos = pose(bras_r=(16, 0, -6), avbras_r=(8, 0, 0), bras_l=(-4, 0, 6))
    charge = pose(corps=(-34, 0, 0, 0, -1, 0), torse=(-12, 0, 0), cou=(-10, 0, 0), tete=(-10, 0, 0), bras_r=(-20, 0, -26), avbras_r=(20, 0, 0), bras_l=(-10, 0, 26), avbras_l=(40, 0, 0),
                  cuisse_l=(62, 0, 0), tibia_l=(-24, 0, 0), cuisse_r=(-4, 0, 0), tibia_r=(-10, 0, 0), queue1=(60, 0, 0))
    abat = pose(torse=(10, 14, 0), cou=(-8, 0, 0), tete=(6, 0, 0), machoire=(-24, 0, 0), bras_r=(150, 0, -10), avbras_r=(26, 0, 0), main_r=(-14, 0, 0), bras_l=(30, 0, 30), avbras_l=(44, 0, 0),
                cuisse_l=(24, 0, 0), cuisse_r=(-18, 0, 0))
    return repos, charge, abat


FERME = ('patte', 'bras', 'langue', 'yeux', 'restes')


def p_mimique():
    dort = pose(corps=(0, 0, 0, 0, -mimique.HAUT, 0))
    guette = pose(corps=(0, 0, 0, 0, -mimique.HAUT, 0), couvercle=(14, 0, 0))
    eveil = pose(couvercle=(52, 0, 0))
    mord = pose(corps=(-12, 0, 0, 0, 2, -3), couvercle=(76, 0, 0), langue1=(12, 0, 0), langue2=(18, 0, 0), langue3=(34, 0, 0), langue4=(36, 0, 0), langue5=(10, 0, 0), bras__=(26, 14, 0), bras_l2=(18, 0, 0))
    return dort, guette, eveil, mord


def main(d, quoi):
    os.makedirs(d, exist_ok=True)
    tous = not quoi
    if tous or 'griffon' in quoi:
        MF.griffon('royal')
        m = griffon.build(); t = peint(m); vol, cabre = p_griffon(); T = (720, 620)
        SAUV, SOL, VOL = ['harnais', 'bride', 'plastron'], ['aile'], ['pliee']
        mesure(m, None, tuple(SAUV + SOL), 1.2); mesure(m, vol, ('pliee',), 1.2)
        cases = [('Griffon royal, sellé', vue(m, None, SOL, 38, -9, T, t, joueur([27, 0, -8], 1 / 1.2))), ('profil', vue(m, None, SOL, 90, -3, T, t)), ('sauvage, face', vue(m, None, SOL + SAUV, 12, -4, T, t)),
                 ('en vol', vue(m, vol, VOL, 40, -20, T, t)), ('en vol, dessus', vue(m, vol, VOL, 205, -52, T, t)), ('cabré, il crie', vue(m, cabre, VOL + SAUV, 50, -4, T, t))]
        for r, n in (('orage', "plumage d'orage"), ('neige', 'plumage de neige'), ('braise', 'plumage de braise (rare)')):
            MF.griffon(r)
            cases.append((n, vue(m, None, SOL, 38, -9, T, peint(m))))
        planche(d + '/griffon.png', cases, 3)
        MF.griffon('royal')
        print(sum(len(b.cubes) for b in m.bones), t[0].shape)
    if tous or 'garou' in quoi:
        MF.garou('ombre')
        m = loup_garou.build(); t = peint(m); hurle, griffe, course = p_garou(); T = (640, 620)
        mesure(m, None, ('rien',), 1.0)
        cases = [('Loup-garou', vue(m, None, [], 35, -7, T, t, joueur([30, 0, -4]))), ('face', vue(m, None, [], 0, -3, T, t)), ('profil', vue(m, None, [], 90, -3, T, t)), ('dos', vue(m, None, [], 210, -10, T, t)),
                 ('hurle à la lune', vue(m, hurle, [], 62, -3, T, t)), ('coup de griffes', vue(m, griffe, [], 30, -5, T, t)), ('course à quatre pattes', vue(m, course, [], 58, -8, T, t)),
                 ('la tête de près', vue(m, pose(machoire=(-26, 0, 0)), ['torse_', 'bras', 'cuisse', 'queue', 'corps_'], 42, -4, T, t, None, ('tete', 'cou')))]
        for r, n in (('brun', 'pelage brun'), ('gris', 'pelage gris'), ('blanc', 'alpha blanc (rare)')):
            MF.garou(r)
            cases.append((n, vue(m, None, [], 35, -7, T, peint(m))))
        cases.append(('alpha, hurle', vue(m, hurle, [], 40, -3, T, peint(m))))
        planche(d + '/loup_garou.png', cases, 4)
        MF.garou('ombre')
        print(sum(len(b.cubes) for b in m.bones), t[0].shape)
    if tous or 'minotaure' in quoi:
        MF.taureau('brun')
        m = minotaure.build(); t = peint(m); repos, charge, abat = p_mino(); T = (680, 660)
        mesure(m, None, ('hache',), 1.0)
        cases = [('Minotaure', vue(m, repos, [], 32, -7, T, t, joueur([40, 0, 0]))), ('face', vue(m, repos, [], 0, -3, T, t)), ('profil', vue(m, repos, [], -90, -3, T, t)), ('dos', vue(m, repos, [], 205, -10, T, t)),
                 ('charge, cornes en avant', vue(m, charge, [], 50, -6, T, t)), ('la hache s\'abat', vue(m, abat, [], 28, -4, T, t)), ('la tête de près', vue(m, pose(machoire=(-12, 0, 0)), [], 34, -4, T, t, None, ('tete', 'cou'))),
                 ('sans hache', vue(m, None, ['hache'], -36, -7, T, t))]
        for r, n in (('noir', 'pelage noir'), ('roux', 'pelage roux'), ('pale', 'ancien, pâle (rare)')):
            MF.taureau(r)
            cases.append((n, vue(m, repos, [], 32, -7, T, peint(m))))
        cases.append(('ancien, la hache s\'abat', vue(m, abat, [], 28, -4, T, peint(m))))
        planche(d + '/minotaure.png', cases, 4)
        MF.taureau('brun')
        print(sum(len(b.cubes) for b in m.bones), t[0].shape)
    if tous or 'mimique' in quoi:
        MF.coffre('chene')
        m = mimique.build(); t = peint(m); dort, guette, eveil, mord = p_mimique(); T = (600, 580)
        mesure(m, None, ('rien',), 1.0)
        J = joueur([24, 0, 4])
        cases = [('endormie : un simple coffre', vue(m, dort, FERME, 35, -20, T, t, J)), ('elle guette', vue(m, guette, FERME[:3] + ('restes',), 28, -12, T, t)), ('réveillée', vue(m, eveil, [], 35, -14, T, t, J)), ('face', vue(m, eveil, [], 0, -8, T, t)),
                 ('profil', vue(m, eveil, [], 90, -5, T, t)), ('elle mord', vue(m, mord, [], 48, -10, T, t)), ('dans la gueule', vue(m, mord, [], 12, -30, T, t, None, ('corps', 'couvercle', 'yeux', 'restes', 'langue'))), ('dos', vue(m, eveil, [], 215, -16, T, t))]
        for r, n in (('donjon', 'coffre du donjon'), ('abysse', 'coffre englouti'), ('tresor', 'coffre au trésor (rare)')):
            MF.coffre(r)
            u = peint(m)
            cases.append((n, vue(m, eveil, [], 35, -14, T, u)))
        cases.append(('au trésor, endormie', vue(m, dort, FERME, 35, -20, T, u)))
        planche(d + '/mimique.png', cases, 4)
        MF.coffre('chene')
        print(sum(len(b.cubes) for b in m.bones), t[0].shape)

    if tous or 'groupe' in quoi:
        groupe(d + '/groupe.png')


def groupe(f):
    """Les quatre betes et un joueur, a la meme echelle."""
    from formes_epique import agrandir
    import geo
    from rendu import render
    from PIL import ImageDraw, ImageFont
    q, T, G = [], [], []
    for m, e, dx, po, ca in ((griffon.build(), 1.2, -78, None, ('aile',)), (loup_garou.build(), 1.0, -28, None, ()), (joueur([0, 0, 0]), 1, -2, None, ()), (minotaure.build(), 1.0, 60, p_mino()[0], ()),
                             (mimique.build(), 1.0, 112, p_mimique()[2], ())):
        t = peint(m)
        agrandir(m, e)
        ote = {id(c) for b in m.bones if b.name.startswith(ca) for c in b.cubes} if ca else set()
        if ca:
            ote |= {id(c) for b in m.bones if b.parent and b.parent.startswith(ca) for c in b.cubes}
        M = geo.rot_matrix(0, 32, 0)
        for v, uv, c in geo.world_quads(m, po):
            if id(c) not in ote:
                q.append(([[a + o for a, o in zip(geo.matvec(M, p), (dx, 0, 0))] for p in v], uv, len(T)))
        g = t[1].copy()
        g[..., :3] = (g[..., :3] * 0.4).astype(g.dtype)
        T.append(t[0])
        G.append(g)
    im = render(q, T, (1800, 760), 0, -6, glow_textures=G, bg=VE.V.FOND)[0]
    ImageDraw.Draw(im).text((16, 12), "Les quatre créatures à la même échelle, à côté d'un joueur", fill=(226, 234, 246), font=ImageFont.truetype(VE.V.POLICE, 20))
    im.save(f)
    print('->', f)


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2:])
