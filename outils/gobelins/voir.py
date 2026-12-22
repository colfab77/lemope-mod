"""Planches d'apercu du clan de la Main Rouge.

    python3 outils/gobelins/voir.py DOSSIER [clan] [portraits] [toutes_vues] [vues:RANG[,RANG]] [anim:RANG/walk,attack]     (depuis la racine)
"""
import os
import sys
from concurrent.futures import ProcessPoolExecutor
import numpy as np
from PIL import Image, ImageDraw, ImageFont
import matieres_gobelins as MG
import dense2
import texture
import geo
import gobelins
import anim_gobelins
import anims
from geo import Model
from rendu import render, view_matrix

FOND = (56, 60, 66)
TXT = (244, 222, 170)
POLICE = '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'


def police(t):
    return ImageFont.truetype(POLICE, t)


def peint(m, robe):
    MG.robe(robe)
    W, H, pl = dense2.pack(m, W=1024, D=2)
    return texture.paint(m, W, H, pl)


def joueur():
    m = Model('joueur')
    m.bone('root', None, [0, 0, 0])
    k = 0.9
    for (x, y, z, a, b, c, mat) in ((-4, 0, -2, 8, 12, 4, 'g_j_bas'), (-8, 12, -2, 16, 12, 4, 'g_j_haut'), (-4, 24, -4, 8, 8, 8, 'g_j_peau')):
        m.cube('root', [x * k, y * k, z * k], [a * k, b * k, c * k], mat)
    return m


def quads(m, pose=None):
    return [(v, uv, 0) for v, uv, _ in geo.world_quads(m, pose)]


def une(a):
    """(rang, yaw, pitch, taille, px_par_unite ou None) -> image RGBA rognee ou cadree"""
    rang, yaw, pitch, taille, ech = a
    m = joueur() if rang == 'joueur' else gobelins.build(rang)
    img, gl = peint(m, 'larbin' if rang == 'joueur' else rang)
    gl = gl.copy()
    gl[..., :3] = (gl[..., :3] * 0.5).astype(gl.dtype)                  # le jeu n'a pas de halo
    q = quads(m)
    fit = None
    if ech:
        cam = np.array([v for t in q for v in t[0]]) @ view_matrix(yaw, pitch).T
        lo, hi = cam.min(0), cam.max(0)
        taille = (int((hi[0] - lo[0]) * ech / 0.9 + 2), int((hi[1] - lo[1]) * ech / 0.86 + 2))
    im = render(q, [img], taille, yaw, pitch, glow_textures=[gl], bg=FOND, fit=fit)[0].convert('RGB')
    n = sum(len(b.cubes) for b in m.bones)
    ys = np.array([v[1] for t in q for v in t[0]])
    tete = m.by_name.get('tete')
    print('%-10s %4d cubes, texture %dx%d, haut %.2f blocs, tete a %.2f' % (rang, n, img.shape[1], img.shape[0], ys.max() / 16, tete.pivot[1] / 16 if tete else 0), flush=True)
    return im


def lancer(jobs):
    with ProcessPoolExecutor(4) as ex:
        return list(ex.map(une, jobs))


def clan(d, ech=11.0, nom='1_clan_a_la_meme_echelle'):
    """Tout le clan sur une seule ligne de sol, avec un joueur."""
    ordre = ['joueur'] + gobelins.CLASSES
    ims = lancer([(r, 30, -5, None, ech) for r in ordre])
    noms = ['Joueur'] + [gobelins.RANGS[r]['nom'] for r in gobelins.CLASSES]
    noms = [n.replace(' hobgobelin', '\nhobgobelin') for n in noms]
    rangs = [(0, 5), (5, 9)]
    coupes = []
    for im in ims:
        a = np.where((np.abs(np.array(im, int) - FOND).max(2) > 10))
        coupes.append(im.crop((a[1].min(), a[0].min(), a[1].max() + 1, a[0].max() + 1)))
    larg = max(sum(coupes[i].width + 50 for i in range(a, b)) for a, b in rangs) + 50
    lignes = []
    for a, b in rangs:
        ht = max(coupes[i].height for i in range(a, b)) + 100
        L = Image.new('RGB', (larg, ht), FOND)
        jeu = (larg - sum(coupes[i].width for i in range(a, b))) // (b - a + 1)
        x = jeu
        dr = ImageDraw.Draw(L)
        for i in range(a, b):
            L.paste(coupes[i], (x, ht - 80 - coupes[i].height))
            dr.multiline_text((x + coupes[i].width // 2, ht - 66), noms[i], fill=TXT, font=police(22), anchor='ma', align='center')
            x += coupes[i].width + jeu
        lignes.append(L)
    assembler(d, nom, lignes, 'Le clan de la Main Rouge (tous à la même échelle)')


def assembler(d, nom, lignes, titre):
    o = Image.new('RGB', (max(l.width for l in lignes), sum(l.height for l in lignes) + 60), FOND)
    ImageDraw.Draw(o).text((24, 16), titre, fill=TXT, font=police(30))
    y = 60
    for l in lignes:
        o.paste(l, (0, y))
        y += l.height
    f = os.path.join(d, nom + '.png')
    o.save(f)
    print('->', f, o.size)


def grille(ims, titres, cols):
    w, h = ims[0].size
    lignes = []
    for r in range(0, len(ims), cols):
        L = Image.new('RGB', (w * cols, h + 40), FOND)
        for i, im in enumerate(ims[r:r + cols]):
            L.paste(im, (i * w, 40))
            ImageDraw.Draw(L).text((i * w + 16, 10), titres[r + i], fill=TXT, font=police(22))
        lignes.append(L)
    return lignes


def portraits(d, taille=(620, 700)):
    G, H = gobelins.CLASSES[:4], gobelins.CLASSES[4:]
    ims = lancer([(r, 32, -6, taille, None) for r in gobelins.CLASSES])
    n = lambda L: [gobelins.RANGS[r]['nom'] for r in L]
    assembler(d, '2_gobelins', grille(ims[:4], n(G), 2), 'Les gobelins, de près')
    assembler(d, '3_hobgobelins_et_roi', grille(ims[4:], n(H), 2), 'Les hobgobelins et le roi, de près')


def vues(d, rangs, taille=(440, 500), nom=None):
    rangs = rangs.split(',')
    V = (('face', 0, -4), ('profil', 90, -3), ('dos', 205, -10))
    ims = lancer([(r, y, p, taille, None) for r in rangs for _, y, p in V])
    t = ['%s, %s' % (gobelins.RANGS[r]['nom'].replace(' hobgobelin', ''), v[0]) for r in rangs for v in V]
    assembler(d, nom or 'vues_' + '_'.join(rangs), grille(ims, t, 6 if len(rangs) > 1 else 3), 'Face, profil et dos')


def _pose(a):
    rang, nom, t, yaw, taille, fit = a
    m = gobelins.build(rang)
    img, gl = peint(m, rang)
    q = quads(m, anims.pose(anim_gobelins.animations(rang)[nom], t))
    return render(q, [img], taille, yaw, -6, glow_textures=[gl], bg=FOND, fit=fit, ss=1)[0].convert('RGB')


def anim(d, spec, taille=(300, 320), pas=5):
    """anim:rang/nom,nom : une rangee par animation, plusieurs instants, cadre fixe."""
    rang, noms = spec.split('/')
    noms = noms.split(',')
    A = anim_gobelins.animations(rang)
    m = gobelins.build(rang)
    peint(m, rang)
    H = max(v[1] for t in quads(m) for v in t[0])
    fit = (np.array([-H * 0.75, -H * 0.12, 0]), np.array([H * 0.75, H * 1.35, 0]))
    jobs, titres = [], []
    for n in noms:
        L = A[n]['animation_length']
        for k in range(pas):
            t = L * k / pas if A[n].get('loop') is True else L * (k + 0.7) / pas
            jobs.append((rang, n, t, 60, taille, fit))
            titres.append('%s %.2f' % (n, t))
    with ProcessPoolExecutor(4) as ex:
        ims = list(ex.map(_pose, jobs))
    assembler(d, 'anim_' + rang, grille(ims, titres, pas), rang)


if __name__ == '__main__':
    D = sys.argv[1]
    os.makedirs(D, exist_ok=True)
    for x in sys.argv[2:] or ['clan', 'portraits']:
        if x.startswith('vues:'):
            vues(D, x[5:])
        elif x.startswith('anim:'):
            anim(D, x[5:])
        elif x == 'toutes_vues':
            vues(D, ','.join(gobelins.CLASSES[:4]), nom='4_gobelins_face_profil_dos')
            vues(D, ','.join(gobelins.CLASSES[4:]), nom='5_hobgobelins_face_profil_dos')
        else:
            globals()[x](D)
