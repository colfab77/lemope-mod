"""Planches d'apercu du peuple des grenouilles.

    python3 outils/grenouilles/voir.py DOSSIER [clan] [vues:RANG] ...
"""
import os
import sys
import numpy as np
from concurrent.futures import ProcessPoolExecutor
from PIL import Image, ImageDraw
import chemins_grenouilles  # noqa: F401
import matieres_grenouilles as MG
import dense2
import texture
import geo
from rendu import render, view_matrix
from apercus import police
import homme_grenouille as HG
import libellule as LB

FOND = (46, 54, 66)
TXT = (206, 236, 226)


def peint(m, robe=None, lib=None, D=2):
    if robe:
        MG.robe(robe)
    if lib:
        MG.robe_libellule(lib)
    W, H, pl = dense2.pack(m, W=1024, D=D)
    return texture.paint(m, W, H, pl)


def quads(m, pose=None, dv=0, dx=0, dy=0, dz=0):
    return [([[a[0] + dx, a[1] + dy, a[2] + dz] for a in v], [(p, q + dv) for p, q in uv], 0) for v, uv, _ in geo.world_quads(m, pose)]


def coller(*L):
    """Plusieurs (modele, (image, lueur), pose, dx, dy, dz) dans une seule scene."""
    q, im, gl, dv = [], [], [], 0
    for m, (i, g), pose, dx, dy, dz in L:
        q += quads(m, pose, dv, dx, dy, dz)
        im.append(i)
        gl.append(g)
        dv += i.shape[0]
    return q, np.vstack(im), np.vstack(gl)


def _une(a):
    q, img, gl, taille, yaw, pitch, fit, t = a
    im = render(q, [img], taille, yaw, pitch, glow_textures=[gl], fit=fit, bg=FOND)[0]
    ImageDraw.Draw(im).text((16, 12), t, fill=TXT, font=police(20))
    return im


def planche(dossier, nom, L, taille, cols=None, commun=True):
    """L : [(titre, quads, image, lueur, yaw, pitch)] ; commun : meme echelle pour toutes les cases."""
    lims = []
    for _, q, _, _, y, p in L:
        c = np.array([v for t in q for v in t[0]]) @ view_matrix(y, p).T
        lims.append((c.min(0), c.max(0)))
    if commun:
        ht = max(b[1] - a[1] for a, b in lims)
        lg = max(b[0] - a[0] for a, b in lims)
        lims = [(np.array([(a[0] + b[0] - lg) / 2, a[1], 0]), np.array([(a[0] + b[0] + lg) / 2, a[1] + ht, 0])) for a, b in lims]
    jobs = [(q, i, g, taille, y, p, f, t) for (t, q, i, g, y, p), f in zip(L, lims)]
    with ProcessPoolExecutor(4) as ex:
        ims = list(ex.map(_une, jobs))
    cols = cols or len(ims)
    rangs = []
    for r in range(0, len(ims), cols):                                # chaque rangee est rognee a la hauteur utile
        rang = Image.new('RGB', (taille[0] * cols, taille[1]), FOND)
        for i, im in enumerate(ims[r:r + cols]):
            rang.paste(im, (i * taille[0], 0))
        plein = np.where((np.abs(np.array(rang, int)[45:] - FOND).max(2) > 12).any(1))[0]
        haut, bas = 45 + plein[0], 45 + plein[-1]
        coupe = Image.new('RGB', (rang.width, bas - haut + 85), FOND)
        coupe.paste(rang.crop((0, 0, rang.width, 45)), (0, 0))
        coupe.paste(rang.crop((0, haut, rang.width, bas + 1)), (0, 55))
        rangs.append(coupe)
    o = Image.new('RGB', (rangs[0].width, sum(x.height for x in rangs)), FOND)
    y = 0
    for x in rangs:
        o.paste(x, (0, y))
        y += x.height
    f = os.path.join(dossier, nom + '.png')
    o.save(f)
    print('->', f, o.size)


def clan(d, yaw=30):
    L = []
    for r in HG.CLASSES:
        m = HG.build(r)
        img, gl = peint(m, HG.RANGS[r]['robe'])
        L.append((HG.RANGS[r]['nom'], quads(m), img, gl, yaw, -8))
    planche(d, 'grenouilles_clan', L, (640, 700), cols=3)


def vues(d, rang):
    m = HG.build(rang)
    img, gl = peint(m, HG.RANGS[rang]['robe'])
    q = quads(m)
    planche(d, rang + '_vues', [(n, q, img, gl, y, p) for n, y, p in (('face', 0, -5), ('trois quarts', 35, -8), ('profil', 90, -3), ('dos', 205, -10))], (520, 640))


EN_SELLE = {'cuisse_l': (0, -34, 14, 0, 0, 0), 'cuisse_r': (0, 34, -14, 0, 0, 0)}
AU_VOL = {'aile_av_l': (0, 0, 20, 0, 0, 0), 'aile_av_r': (0, 0, -20, 0, 0, 0), 'aile_ar_l': (0, 0, -12, 0, 0, 0), 'aile_ar_r': (0, 0, 12, 0, 0, 0),
          'tete': (6, 0, 0, 0, 0, 0), 'abdo1': (-5, 0, 0, 0, 0, 0), 'abdo2': (-5, 0, 0, 0, 0, 0), 'abdo3': (6, 0, 0, 0, 0, 0), 'abdo4': (9, 0, 0, 0, 0, 0)}
for _i in (1, 2, 3):
    for _c, _s in (('l', 1), ('r', -1)):
        AU_VOL['patte%d_%s' % (_i, _c)] = (-14, 0, _s * 8, 0, 0, 0)
        AU_VOL['griffe%d_%s' % (_i, _c)] = (-62, 0, _s * -24, 0, 0, 0)


def monte(niv, rang, lib, pose=None):
    """La libellule et son cavalier dans une seule scene."""
    m = LB.build(niv)
    c = HG.build(rang)
    hip = c.by_name['bassin'].pivot
    return coller((m, peint(m, lib=lib), pose, 0, 0, 0), (c, peint(c, HG.RANGS[rang]['robe'], lib), EN_SELLE, 0, LB.SIEGE[0] - hip[1], LB.SIEGE[1] - hip[2]))


def libellule(d):
    L = []
    for niv, robe, t, pose in ((0, 'jade', 'Libellule des Brumes (sauvage)', None), (1, 'azur', 'Avec sa selle', None), (2, 'rubis', 'Harnais de guerre', None)):
        m = LB.build(niv)
        img, gl = peint(m, lib=robe)
        L.append((t, quads(m, pose), img, gl, 35, -16))
    q, i, g = monte(2, 'chevalier', 'nuit', AU_VOL)
    L.append(('Montée par le Chevalier-Libellule', q, i, g, 38, -10))
    planche(d, 'libellule', L, (960, 700), cols=2)


def libellule_vues(d):
    m = LB.build(0)
    img, gl = peint(m, lib='jade')
    q = quads(m)
    planche(d, 'libellule_vues', [(n, q, img, gl, y, p) for n, y, p in (('face', 0, -5), ('profil', 90, -3), ('dessus', 25, -70))], (700, 560))


def gestes(d, quoi, n=5):
    """Bandes d'images : une ligne par animation (RANG/anim1,anim2)."""
    import anims
    import anim_grenouilles
    rang, noms = quoi.split('/')
    m = HG.build(rang)
    img, gl = peint(m, HG.RANGS[rang]['robe'])
    A, L = anim_grenouilles.hommes(rang), []
    for a in noms.split(','):
        T = A[a]['animation_length']
        for i in range(n):
            t = T * i / (n if A[a].get('loop') is True else n - 1)
            L.append(('%s %.2f' % (a, t), quads(m, anims.pose(A[a], t)), img, gl, 60, -8))
    planche(d, 'gestes_' + rang, L, (300, 300), cols=n)


def mannequin():
    """Un joueur de 32 pixels de haut, pour l'echelle."""
    m = geo.Model('joueur')
    m.bone('root', None, [0, 0, 0])
    for o, t, mat in (((-4, 24, -4), (8, 8, 8), 'g_joueur1'), ((-4, 12, -2), (8, 12, 4), 'g_joueur2'), ((-8, 12, -2), (4, 12, 4), 'g_joueur1'),
                      ((4, 12, -2), (4, 12, 4), 'g_joueur1'), ((-4, 0, -2), (8, 12, 4), 'g_joueur3')):
        m.cube('root', o, t, mat)
    MG.P.update({'g_joueur1': (198, 146, 116), 'g_joueur2': (32, 150, 150), 'g_joueur3': (62, 58, 140)})
    return m


def freres(d):
    """Les deux peuples cote a cote, avec un joueur au milieu."""
    import homme_lezard
    import matieres_lezards
    S = []
    for rang, x in (('gardien', -178), ('jaguar', -122), ('empereur', -58)):
        m = homme_lezard.build(rang)
        matieres_lezards.robe(homme_lezard.RANGS[rang]['robe'])
        S.append((m, peint(m), None, x, 0, 0))
    m = mannequin()
    S.append((m, peint(m), None, 0, 0, 0))
    for rang, x in (('reine', 58), ('chevalier', 116), ('rempart', 178)):
        m = HG.build(rang)
        S.append((m, peint(m, HG.RANGS[rang]['robe'], 'jade'), None, x, 0, 0))
    q, i, g = coller(*S)
    planche(d, 'deux_peuples_freres', [('Lézards (soleil), un joueur pour l\'échelle, grenouilles (lune)', q, i, g, 14, -6)], (1920, 760))


if __name__ == '__main__':
    d = sys.argv[1]
    os.makedirs(d, exist_ok=True)
    for w in sys.argv[2:] or ['clan']:
        if ':' in w:
            globals()[w.split(':')[0]](d, w.split(':', 1)[1])
        else:
            globals()[w](d)
