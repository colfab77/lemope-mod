"""Planches d'apercu du clan des kobolds et de leurs smilodons.

    python3 outils/kobolds/voir.py DOSSIER [clan] [vues:RANG] [pelages:RANG] [smilodon] [poses]
"""
import os
import sys
import numpy as np
from PIL import Image, ImageDraw
import chemins  # noqa: F401
import matieres_kobolds as MK
import dense2
import texture
import geo
from rendu import render, view_matrix
from apercus import police
import kobold
import smilodon
import smilodon_feroce

FOND = (56, 62, 74)
TXT = (220, 230, 245)
dense2.FIN.update({'c_mane': 3, 'c_mane_tuft': 4, 'f_ear_h': 5, 'c_ear': 5})


def peint(m, robe, smi=False, feroce=False):
    W, H, pl = dense2.pack(m, D=2)
    if smi:
        MK.variante_smilodon(robe, feroce)
    else:
        MK.variante(robe)
    img, gl = texture.paint(m, W, H, pl)
    return img, gl


def quads(m, pose=None):
    return [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose)]


def titre(im, s, taille=20):
    ImageDraw.Draw(im).text((16, 12), s, fill=TXT, font=police(taille))


def rangee(dossier, nom, modeles, yaw=30, pitch=-6, larg=480, haut=760):
    """modeles : [(titre, modele, image, lueur, pose)]"""
    V = view_matrix(yaw, pitch)
    Q = [quads(m, p) for _, m, _, _, p in modeles]
    Pp = np.array([v for q in Q for qq in q for v in qq[0]]) @ V.T
    fit = (Pp.min(0), Pp.max(0))
    o = Image.new('RGB', (larg * len(modeles), haut), FOND)
    for i, (t, m, img, gl, p) in enumerate(modeles):
        im = render(Q[i], [img], (larg, haut), yaw, pitch, glow_textures=[gl], fit=fit, bg=FOND)[0]
        titre(im, t)
        o.paste(im, (i * larg, 0))
    f = os.path.join(dossier, nom + '.png')
    o.save(f)
    print('->', f)


def clan(dossier, yaw=30, nom='kobolds_clan'):
    L = []
    for i, r in enumerate(kobold.CLASSES):
        m = kobold.build(r)
        img, gl = peint(m, MK.ORDRE[i % 4])
        L.append((kobold.RANGS[r][3], m, img, gl, None))
    rangee(dossier, nom, L, yaw=yaw, larg=400, haut=700)


def vues(dossier, rang):
    m = kobold.build(rang)
    img, gl = peint(m, 'loup')
    L = [('%s - %s' % (kobold.RANGS[rang][3], n), m, img, gl, None) for n in ('trois quarts', 'profil', 'face', 'dos')]
    V = (('trois quarts', 35, -8), ('profil', 90, -3), ('face', 0, -5), ('dos', 200, -10))
    o = Image.new('RGB', (520 * 4, 760), FOND)
    q = quads(m)
    for i, (n, y, p) in enumerate(V):
        im = render(q, [img], (520, 760), y, p, glow_textures=[gl], bg=FOND)[0]
        titre(im, L[i][0])
        o.paste(im, (i * 520, 0))
    f = os.path.join(dossier, rang + '_vues.png')
    o.save(f)
    print('->', f)


def pelages(dossier, rang):
    m = kobold.build(rang)
    L = []
    for p in MK.ORDRE:
        img, gl = peint(m, p)
        L.append(('%s - %s' % (kobold.RANGS[rang][3], p), m, img, gl, None))
    rangee(dossier, rang + '_pelages', L)


def smilo(dossier):
    L = []
    for i, (n, niv) in enumerate((('sauvage', 0), ('selle', 1), ('harnais de guerre', 2))):
        m = smilodon.build(niv)
        img2, gl2 = peint(m, MK.ORDRE_SMILODON[i], smi=True)
        L.append(('Smilodon - %s (%s)' % (n, MK.ORDRE_SMILODON[i]), m, img2, gl2, None))
    rangee(dossier, 'smilodon_configs', L, yaw=40, pitch=-10, larg=640, haut=520)
    m = smilodon.build(0)
    L = []
    for r in MK.ORDRE_SMILODON:
        img, gl = peint(m, r, smi=True)
        L.append(('Smilodon - %s' % r, m, img, gl, None))
    rangee(dossier, 'smilodon_pelages', L, yaw=60, pitch=-8, larg=560, haut=460)


if __name__ == '__main__':
    d = sys.argv[1]
    os.makedirs(d, exist_ok=True)
    what = sys.argv[2:] or ['clan']
    if 'clan' in what:
        clan(d)
    if 'face' in what:
        clan(d, yaw=0, nom='kobolds_face')
    if 'smilodon' in what:
        smilo(d)
    for w in what:
        if w.startswith('vues:'):
            vues(d, w[5:])
        if w.startswith('pelages:'):
            pelages(d, w[8:])


def poses(dossier):
    """Poses d'animation du smilodon et un dresseur en selle (verifie la hauteur du siege)."""
    import anims
    import anim_smilodon
    import anim_kobold
    AS = anim_smilodon.build()
    AK = anim_kobold.build()
    full = smilodon.build(2)
    img, gl = peint(full, 'givre', smi=True)
    ko = kobold.build('dresseur')
    kimg, kgl = peint(ko, 'roux')
    SIEGE = 1.70 - 0.30   # getMountedYOffset du smilodon + getYOffset du kobold (blocs)
    vues_ = [('repos', 'idle', 0.0), ('marche', 'walk', 0.3), ('galop', 'sprint', 0.12), ('bond', 'saut', 0.6),
             ('coup de sabres', 'attack', 0.3), ('rugissement', 'cri', 0.8)]
    o = Image.new('RGB', (560 * 3, 460 * 2), FOND)
    for i, (t, an, tm) in enumerate(vues_):
        q = quads(full, anims.pose(AS[an], tm))
        qk = [([[v[0], v[1] + SIEGE * 16, v[2] + 0] for v in vv], uv, 1) for vv, uv, _ in
              [(v, uv, c) for v, uv, c in geo.world_quads(ko, anims.pose(AK['monte'], 0.0))]] if i == 0 else []
        im = render(q + qk, [img, kimg], (560, 460), 55, -8, glow_textures=[gl, kgl], bg=FOND)[0]
        titre(im, 'Smilodon - ' + t + (' (dresseur en selle)' if i == 0 else ''))
        o.paste(im, ((i % 3) * 560, (i // 3) * 460))
    f = os.path.join(dossier, 'smilodon_poses.png')
    o.save(f)
    print('->', f)


if __name__ == '__main__' and 'poses' in sys.argv[2:]:
    poses(sys.argv[1])


def feroce(dossier):
    import anims
    import anim_smilodon
    import anim_kobold
    AS = anim_smilodon.build_feroce()
    AK = anim_kobold.build()
    L = []
    for i, (n, niv) in enumerate((('sauvage', 0), ('selle', 1), ('harnais de guerre', 2))):
        m = smilodon_feroce.build(niv)
        img, gl = peint(m, MK.ORDRE_FEROCE[i], smi=True, feroce=True)
        L.append(('Smilodon feroce - %s (%s)' % (n, MK.ORDRE_FEROCE[i]), m, img, gl, None))
    rangee(dossier, 'feroce_configs', L, yaw=40, pitch=-10, larg=640, haut=540)
    m = smilodon_feroce.build(0)
    L = []
    for r in MK.ORDRE_FEROCE:
        img, gl = peint(m, r, smi=True, feroce=True)
        L.append(('Smilodon feroce - %s' % r, m, img, gl, None))
    rangee(dossier, 'feroce_pelages', L, yaw=60, pitch=-8, larg=560, haut=480)
    # vues + comparaison avec la premiere version
    img, gl = peint(m, 'fauve', smi=True, feroce=True)
    old = smilodon.build(0)
    oimg, ogl = peint(old, 'fauve', smi=True)
    o = Image.new('RGB', (600 * 4, 540), FOND)
    for i, (n, y, p) in enumerate((('trois quarts', 35, -8), ('profil', 90, -3), ('face', 0, -5))):
        im = render(quads(m), [img], (600, 540), y, p, glow_textures=[gl], bg=FOND)[0]
        titre(im, 'Smilodon feroce - ' + n)
        o.paste(im, (i * 600, 0))
    V = view_matrix(90, -3)
    q1, q2 = quads(old), quads(m)
    Pp = np.array([v for q in q1 + q2 for v in q[0]]) @ V.T
    fit = (Pp.min(0), Pp.max(0))
    im = render(q1, [oimg], (600, 540), 90, -3, glow_textures=[ogl], bg=FOND, fit=fit)[0]
    im2 = render(q2, [img], (600, 540), 90, -3, glow_textures=[gl], bg=FOND, fit=fit)[0]
    c = Image.new('RGB', (600, 540), FOND)
    c.paste(im.resize((300, 270)), (0, 135))
    c.paste(im2.resize((300, 270)), (300, 135))
    titre(c, 'ancienne / nouvelle (meme echelle)')
    o.paste(c, (1800, 0))
    f = os.path.join(dossier, 'feroce_vues.png')
    o.save(f)
    print('->', f)
    # poses, avec un chef en selle sur la premiere
    full = smilodon_feroce.build(2)
    img, gl = peint(full, 'givre', smi=True, feroce=True)
    ko = kobold.build('chef')
    kimg, kgl = peint(ko, 'neige')
    SIEGE = 1.80 - 0.30
    vues_ = [('repos', 'idle', 0.0), ('marche', 'walk', 0.3), ('galop', 'sprint', 0.12), ('bond', 'saut', 0.3),
             ('coup de sabres', 'attack', 0.3), ('rugissement', 'cri', 0.8)]
    o = Image.new('RGB', (560 * 3, 480 * 2), FOND)
    for i, (t, an, tm) in enumerate(vues_):
        q = quads(full, anims.pose(AS[an], tm))
        qk = [([[v[0], v[1] + SIEGE * 16, v[2]] for v in vv], uv, 1) for vv, uv, _ in
              geo.world_quads(ko, anims.pose(AK['monte'], 0.0))] if i == 0 else []
        im = render(q + qk, [img, kimg], (560, 480), 55, -8, glow_textures=[gl, kgl], bg=FOND)[0]
        titre(im, 'Smilodon feroce - ' + t + (' (chef en selle)' if i == 0 else ''))
        o.paste(im, ((i % 3) * 560, (i // 3) * 480))
    f = os.path.join(dossier, 'feroce_poses.png')
    o.save(f)
    print('->', f)


if __name__ == '__main__' and 'feroce' in sys.argv[2:]:
    feroce(sys.argv[1])
