"""Images de la tribu des rats : les classes, les variantes, les poses, le chef sur sa monture."""
import os
import numpy as np
from PIL import Image, ImageDraw
import commun  # noqa
import matieres
import geo, texture, anims, dense
from rendu import render, view_matrix
from apercus import police
import rat, anim_rat

FOND = (24, 20, 26)
TXT = (235, 200, 150)


def peint(m, f, t):
    W, H, pl = dense.pack(m)
    matieres.variante(f, t)
    return texture.paint(m, W, H, pl)


def quads(m, tid=0, pose=None, dy=0.0):
    return [([[x, y + dy, z] for x, y, z in v], uv, tid) for v, uv, c in geo.world_quads(m, pose)]


def titre(im, s, taille=26):
    ImageDraw.Draw(im).text((18, 14), s, fill=TXT, font=police(taille))


def chef_monte(f='blanc', t='rouge'):
    mo, ch = rat.monture(), rat.build('chef')
    i1, g1 = peint(mo, f, t)
    i2, g2 = peint(ch, f, t)
    pose = anims.pose(anim_rat.build()['monte'], 0)
    q = quads(mo, 0) + quads(ch, 1, pose, dy=0.7 * 16)
    return q, [i1, i2], [g1, g2]


def faire(dossier):
    os.makedirs(dossier, exist_ok=True)
    A = anim_rat.build()
    noms = {'soldat': 'Soldat (epee, bouclier)', 'assassin': 'Assassin (dagues)', 'chaman': 'Chaman (baton, potions)',
            'chef': 'Chef de guerre (naginata)', 'mousquetaire': 'Mousquetaire (essai)'}
    VAR = {'soldat': ('gris', 'rouge'), 'assassin': ('noir', 'vert'), 'chaman': ('brun', 'sable'), 'chef': ('blanc', 'rouge'),
           'mousquetaire': ('gris', 'sable')}
    # 1. les classes cote a cote, a la meme echelle
    Q, T, G = [], [], []
    for cl in rat.CLASSES:
        m = rat.build(cl)
        img, gl = peint(m, *VAR[cl])
        Q.append(quads(m)), T.append(img), G.append(gl)
    V = view_matrix(30, 8)
    P = np.array([v for q in Q for qq in q for v in qq[0]]) @ V.T
    fit = (P.min(0), P.max(0))
    o = Image.new('RGB', (560 * 5, 760), FOND)
    for i, cl in enumerate(rat.CLASSES):
        im = render(Q[i], [T[i]], (560, 760), 30, 8, glow_textures=[G[i]], fit=fit, bg=FOND)[0]
        titre(im, noms[cl], 24)
        o.paste(im, (i * 560, 0))
    o.save(os.path.join(dossier, 'rats_les_classes.png'))
    # 2. le chef sur son rat geant, sous 4 angles
    q, ts, gs = chef_monte()
    o = Image.new('RGB', (800 * 4, 800), FOND)
    for k, (vue, yaw) in enumerate((('Trois quarts', 35), ('Profil', 90), ('Face', 0), ('Dos', 200))):
        im = render(q, ts, (800, 800), yaw, 10, glow_textures=gs, bg=FOND)[0]
        titre(im, 'Chef sur sa monture - ' + vue)
        o.paste(im, (800 * k, 0))
    o.save(os.path.join(dossier, 'rats_chef_monture.png'))
    big = render(q, ts, (1300, 1100), 32, 10, glow_textures=gs, bg=FOND)[0]
    big.save(os.path.join(dossier, 'rats_chef_monture_grand.png'))
    # 3. les 12 variantes (le soldat)
    m = rat.build('soldat')
    peint(m, 'gris', 'rouge')
    q = quads(m)
    o = Image.new('RGB', (400 * 6, 480 * 2), FOND)
    k = 0
    for f in matieres.ORDRE_FOURRURES:
        for t in matieres.ORDRE_TISSUS:
            img, gl = peint(m, f, t)
            im = render(q, [img], (400, 480), 30, 8, glow_textures=[gl], bg=FOND)[0]
            titre(im, '%s / %s' % (f, t), 22)
            o.paste(im, ((k % 6) * 400, (k // 6) * 480))
            k += 1
    o.save(os.path.join(dossier, 'rats_variantes.png'))
    # 4. les poses
    POSES = [('soldat', 'run', 0.0, 'Course a quatre pattes'), ('soldat', 'attack', 0.25, 'Soldat : coup d\'epee'),
             ('soldat', 'bloque', 0.6, 'Soldat : parade'), ('assassin', 'affut', 0.0, 'Assassin : a l\'affut'),
             ('assassin', 'attack_dague', 0.3, 'Assassin : coup dans le dos'), ('chaman', 'sort', 0.4, 'Chaman : sort'),
             ('chef', 'attack_naginata', 0.35, 'Chef : moulinet'), ('mousquetaire', 'tir', 0.9, 'Mousquetaire : en joue'),
             ('mousquetaire', 'recharge', 1.0, 'Mousquetaire : recharge')]
    o = Image.new('RGB', (600 * 3, 560 * 3), FOND)
    for i, (cl, an, t, s) in enumerate(POSES):
        m = rat.build(cl)
        img, gl = peint(m, *VAR[cl])
        q = quads(m, 0, anims.pose(A[an], t))
        im = render(q, [img], (600, 560), 55, 10, glow_textures=[gl], bg=FOND)[0]
        titre(im, s, 24)
        o.paste(im, ((i % 3) * 600, (i // 3) * 560))
    o.save(os.path.join(dossier, 'rats_poses.png'))
    print('apercus rats ->', dossier)


def vautour(dossier):
    """Le vautour de guerre : repos, vol, plane, pique, et en vol avec son rat mousquetaire."""
    os.makedirs(dossier, exist_ok=True)
    AV, AR = anim_rat.build_vautour(), anim_rat.build()
    v = rat.vautour()
    iv, gv = peint(v, 'brun', 'rouge')
    mq = rat.build('mousquetaire')
    im_, gm = peint(mq, 'gris', 'rouge')
    VUES = [('Au repos', None, 0, 35), ('En vol', 'vol', 0.0, 30), ('Plane', 'plane', 0.0, 20), ('Pique, serres en avant', 'pique', 0.35, 60)]
    o = Image.new('RGB', (700 * 3, 640 * 2), FOND)
    for i, (t, an, tt, yaw) in enumerate(VUES):
        q = quads(v, 0, anims.pose(AV[an], tt) if an else None)
        im = render(q, [iv], (700, 640), yaw, 12, glow_textures=[gv], bg=FOND)[0]
        titre(im, 'Vautour de guerre - ' + t)
        o.paste(im, ((i % 3) * 700, (i // 3) * 640))
    # en vol avec son cavalier : le rat est assis sur la selle (1,42 bloc au-dessus des pattes)
    for k, (t, yaw) in enumerate((('Avec son cavalier', 35), ('Avec son cavalier, de profil', 90))):
        q = quads(v, 0, anims.pose(AV['vol'], 0.1)) + quads(mq, 1, anims.pose(AR['monte'], 0), dy=1.42 * 16 + 2)
        im = render(q, [iv, im_], (700, 640), yaw, 12, glow_textures=[gv, gm], bg=FOND)[0]
        titre(im, t)
        o.paste(im, ((4 + k) % 3 * 700, (4 + k) // 3 * 640))
    o.save(os.path.join(dossier, 'vautour_guerre.png'))
    # le mousquetaire qui vise (nouvelle animation)
    m = rat.build('mousquetaire')
    img, gl = peint(m, 'brun', 'vert')
    o = Image.new('RGB', (600 * 3, 560), FOND)
    for i, (t, s) in enumerate(((0.4, 'Il épaule'), (1.2, 'Il vise (la meche fume)'), (1.65, 'Feu !'))):
        q = quads(m, 0, anims.pose(AR['tir'], t))
        im = render(q, [img], (600, 560), 70, 8, glow_textures=[gl], bg=FOND)[0]
        titre(im, s, 24)
        o.paste(im, (i * 600, 0))
    o.save(os.path.join(dossier, 'mousquetaire_vise.png'))
