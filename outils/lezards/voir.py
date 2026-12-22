"""Planches d'apercu du peuple des lezards.

    python3 outils/lezards/voir.py DOSSIER [clan] [vues:RANG] [robes] [crapaud] [hydre]
"""
import os
import sys
import numpy as np
from concurrent.futures import ProcessPoolExecutor
from PIL import Image, ImageDraw
import chemins  # noqa: F401
import matieres_lezards as ML
import dense2
import texture
import geo
from rendu import render, view_matrix
from apercus import police
import homme_lezard as lezard
import crapaud as mod_crapaud
import hydre as mod_hydre
import monture_lezard as mod_monture
import anim_lezards
import anims

FOND = (50, 58, 62)
TXT = (244, 220, 160)


def peint(m, robe, D=2):
    ML.robe(robe)
    W, H, pl = dense2.pack(m, W=1024, D=D)
    return texture.paint(m, W, H, pl)


def quads(m, pose=None):
    return [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose)]


def _une(a):
    q, img, gl, taille, yaw, pitch, fit, t = a
    im = render(q, [img], taille, yaw, pitch, glow_textures=[gl], fit=fit, bg=FOND)[0]
    ImageDraw.Draw(im).text((16, 12), t, fill=TXT, font=police(20))
    return im


def planche(dossier, nom, L, taille, cols=None, commun=True):
    """L : [(titre, quads, image, lueur, yaw, pitch)] ; commun : meme echelle pour tous."""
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
    # chaque rangee est rognee a la hauteur utile (le vide au-dessus et au-dessous part)
    rangs = []
    for r in range(0, len(ims), cols):
        rang = Image.new('RGB', (taille[0] * cols, taille[1]), FOND)
        for i, im in enumerate(ims[r:r + cols]):
            rang.paste(im, (i * taille[0], 0))
        plein = np.where((np.abs(np.array(rang, int)[45:] - FOND).max(2) > 12).any(1))[0]
        haut, bas = 45 + plein[0], 45 + plein[-1]
        coupe = Image.new('RGB', (rang.width, bas - haut + 75), FOND)
        coupe.paste(rang.crop((0, 0, rang.width, 45)), (0, 0))
        coupe.paste(rang.crop((0, haut, rang.width, bas + 1)), (0, 50))
        rangs.append(coupe)
    o = Image.new('RGB', (rangs[0].width, sum(x.height for x in rangs)), FOND)
    y = 0
    for x in rangs:
        o.paste(x, (0, y))
        y += x.height
    f = os.path.join(dossier, nom + '.png')
    o.save(f)
    print('->', f, o.size)


def clan(d, yaw=32, nom='lezards_clan'):
    L = []
    for r in lezard.CLASSES:
        m = lezard.build(r)
        img, gl = peint(m, lezard.RANGS[r]['robe'])
        L.append((lezard.RANGS[r]['nom'], quads(m), img, gl, yaw, -7))
    planche(d, nom, L, (640, 760), cols=3)


def vues(d, rang):
    m = lezard.build(rang)
    img, gl = peint(m, lezard.RANGS[rang]['robe'])
    q = quads(m)
    planche(d, rang + '_vues', [(n, q, img, gl, y, p) for n, y, p in (('face', 0, -5), ('trois quarts', 35, -8), ('profil', 90, -3), ('dos', 205, -10))], (520, 720))


EN_SELLE = {'cuisse_l': (62, 0, 34, 0, 0, 0), 'cuisse_r': (62, 0, -34, 0, 0, 0), 'tibia_l': (-26, 0, 0, 0, 0, 0), 'tibia_r': (-26, 0, 0, 0, 0, 0),
            'queue1': (24, 0, 0, 0, 0, 0), 'bras_l': (20, 0, 26, 0, 0, 0), 'arme_g': (-20, 0, -26, 0, 0, 0)}


def monte(monture, qm, rang, dy, dz):
    """Quads d'une monture et de son cavalier, avec les deux textures collees l'une sous l'autre."""
    m = lezard.build(rang)
    img, gl = peint(m, lezard.RANGS[rang]['robe'])
    hip = m.by_name['bassin'].pivot[1]
    H0 = monture[0].shape[0]
    qc = [([[a[0], a[1] + dy - hip, a[2] + dz] for a in v], [(uu, vv + H0) for uu, vv in uv], 0) for v, uv, _ in quads(m, EN_SELLE)]
    return qm + qc, np.vstack([monture[0], img]), np.vstack([monture[1], gl])


def crapaud(d):
    L = []
    for niv, robe, t in ((0, 'marecage', 'Crapaud-Tonnerre (sauvage)'), (1, 'lagune', 'Avec sa selle'), (2, 'corail', 'Harnais de guerre')):
        m = mod_crapaud.build(niv)
        img, gl = peint(m, robe)
        L.append((t, quads(m), img, gl, 35, -10))
    m = mod_crapaud.build(2)
    pt = peint(m, 'venin')
    q, img, gl = monte(pt, quads(m), 'jaguar', *mod_crapaud.SIEGE)
    L.append(('Monté par un Guerrier-Jaguar', q, img, gl, 35, -10))
    planche(d, 'crapaud', L, (800, 620), cols=2)


def crapaud_vues(d):
    m = mod_crapaud.build(1)
    img, gl = peint(m, 'marecage')
    q = quads(m)
    planche(d, 'crapaud_vues', [(n, q, img, gl, y, p) for n, y, p in (('face', 0, -5), ('profil', 90, -3), ('dos', 205, -14))], (640, 520))


def crapaud_monte(d):
    m = mod_crapaud.build(2)
    q, img, gl = monte(peint(m, 'marecage'), quads(m), 'jaguar', *mod_crapaud.SIEGE)
    planche(d, 'crapaud_monte', [('', q, img, gl, 90, -3), ('', q, img, gl, 15, -5)], (900, 700))


def hydre(d):
    m = mod_hydre.build()
    img, gl = peint(m, 'venin', D=1)
    q = quads(m)
    j = lezard.build('jaguar')
    ji, jg = peint(j, 'ocre')
    qj = [([[a[0] + 88, a[1], a[2] - 30] for a in v], [(uu, vv + img.shape[0]) for uu, vv in uv], 0) for v, uv, _ in quads(j)]
    planche(d, 'hydre', [('Hydre du Marais (boss), un guerrier pour l\'échelle', q + qj, np.vstack([img, ji]), np.vstack([gl, jg]), 32, -8)], (1700, 1150))


def hydre_vues(d):
    m = mod_hydre.build()
    L = []
    for n, y, p, r in (('Robe émeraude (face)', 0, -4, 'emeraude'), ('Robe obsidienne (profil)', 90, -4, 'obsidienne'), ('Robe lagune (dos)', 212, -14, 'lagune')):
        img, gl = peint(m, r, D=1)
        L.append((n, quads(m), img, gl, y, p))
    planche(d, 'hydre_vues', L, (900, 800))


def peint_monture(m, robe):
    mod_monture.robe(robe)
    W, H, pl = dense2.pack(m, W=1024, D=2)
    return texture.paint(m, W, H, pl)


def monture(d):
    """Le lezard de guerre (variante du lezard des fennecs) : nu, selle, harnais, monte."""
    A = anim_lezards.monture(mod_monture.K)
    ouverte = anims.pose(A['cri'], 0.6)
    L = []
    for niv, robe, t, pose in ((0, 'quetzal', 'Lézard de guerre (nu)', None), (1, 'corail', 'Avec sa selle', None),
                               (2, 'jade', 'Harnais de guerre', None), (2, 'obsidienne', 'Il menace, collerette ouverte', ouverte)):
        m = mod_monture.build(niv)
        img, gl = peint_monture(m, robe)
        L.append((t, quads(m, pose), img, gl, 35, -12))
    m = mod_monture.build(2)
    q, img, gl = monte(peint_monture(m, 'jade'), quads(m), 'jaguar', *mod_monture.SIEGE)
    L.append(('Monté par un Guerrier-Jaguar', q, img, gl, 40, -8))
    L.append(('', q, img, gl, 90, -3))
    planche(d, 'lezard_de_guerre', L, (820, 620), cols=2)


def _bande(d, nom, m, tex, A, noms, yaw=60, pas=4, taille=(400, 420)):
    """Une rangee par animation, plusieurs instants."""
    L = []
    for n in noms:
        D = A[n]['animation_length']
        for k in range(pas):
            t = D * k / pas if A[n].get('loop') is True else D * (k + 1) / (pas + 0.6)
            L.append(('%s %.2f' % (n, t), quads(m, anims.pose(A[n], t)), tex[0], tex[1], yaw, -6))
    planche(d, nom, L, taille, cols=pas)


def anim_homme(d, spec):
    rang, noms = spec.split('/')
    m = lezard.build(rang)
    _bande(d, 'anim_' + rang, m, peint(m, lezard.RANGS[rang]['robe']), anim_lezards.hommes(), noms.split(','))


def anim_monture(d, spec):
    m = mod_monture.build(1)
    _bande(d, 'anim_monture', m, peint_monture(m, 'jade'), anim_lezards.monture(mod_monture.K), spec.split(','))


def anim_crapaud(d, spec):
    m = mod_crapaud.build(1)
    _bande(d, 'anim_crapaud', m, peint(m, 'marecage'), anim_lezards.crapaud(), spec.split(','))


def anim_hydre(d, spec):
    m = mod_hydre.build()
    _bande(d, 'anim_hydre', m, peint(m, 'venin', D=1), anim_lezards.hydre(), spec.split(','), taille=(620, 480))


if __name__ == '__main__':
    d = sys.argv[1]
    os.makedirs(d, exist_ok=True)
    for w in sys.argv[2:] or ['clan']:
        if ':' in w:
            globals()[w.split(':')[0]](d, w.split(':', 1)[1])
        else:
            globals()[w](d)
