"""Planches d'apercu du peuple des feuilles et du clan des champignons.

    python3 outils/feuilles/voir.py DOSSIER [toutes | peuples | montures | portraits | vues | essai:NOM[,NOM] | tour:NOM | anim:NOM/idle,walk]     (depuis la racine)
"""
import os
import sys
from concurrent.futures import ProcessPoolExecutor
import numpy as np
from PIL import Image, ImageDraw, ImageFont
import matieres_feuilles as MF
import dense2
import texture
import geo
import feuillus
import champignons
import montures
import anims
import anim_feuilles as AF
from geo import Model
from rendu import render, view_matrix

FOND = (56, 60, 66)
TXT = (244, 226, 180)
POLICE = '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
NOMS = {'joueur': 'Joueur'}
for M_ in (feuillus, champignons, montures):
    NOMS.update({k: v['nom'] for k, v in M_.RANGS.items()})


def police(t):
    return ImageFont.truetype(POLICE, t)


def construire(nom):
    if nom == 'joueur':
        m, k = Model('joueur'), 0.9
        m.bone('root', None, [0, 0, 0])
        for (x, y, z, a, b, c, mat) in ((-4, 0, -2, 8, 12, 4, 'v_j_bas'), (-8, 12, -2, 16, 12, 4, 'v_j_haut'), (-4, 24, -4, 8, 8, 8, 'v_j_peau')):
            m.cube('root', [x * k, y * k, z * k], [a * k, b * k, c * k], mat)
        return m
    for M_ in (feuillus, champignons, montures):
        if nom in M_.RANGS:
            return M_.build(nom)
    raise KeyError(nom)


def une(a):
    """(nom, yaw, pitch, taille, echelle ou None) -> image, cadree dans taille ou a l'echelle donnee (px par unite)"""
    nom, yaw, pitch, taille, ech = a
    m = construire(nom)
    MF.robe(nom)
    W, H, pl = dense2.pack(m, W=1024, D=2)
    img, gl = texture.paint(m, W, H, pl)
    gl = gl.copy()
    gl[..., :3] = (gl[..., :3] * 0.45).astype(gl.dtype)                 # le jeu n'a pas de halo
    R = montures.RANGS.get(nom, {})
    caches = R.get('caches', ())
    def visible(b):
        while b:
            if b.name.startswith(caches or ('#',)):
                return False
            b = m.by_name[b.parent] if b.parent else None
        return True
    garde = {id(c) for b in m.bones if visible(b) for c in b.cubes}
    q = [(v, uv, 0) for v, uv, c in geo.world_quads(m, R.get('pose')) if id(c) in garde]
    if ech:
        cam = np.array([v for t in q for v in t[0]]) @ view_matrix(yaw, pitch).T
        lo, hi = cam.min(0), cam.max(0)
        taille = (int((hi[0] - lo[0]) * ech / 0.9 + 2), int((hi[1] - lo[1]) * ech / 0.86 + 2))
    im = render(q, [img], taille, yaw, pitch, glow_textures=[gl], bg=FOND)[0].convert('RGB')
    P = np.array([v for t in q for v in t[0]])
    t = (P.max(0) - P.min(0)) / 16
    print('%-12s %4d cubes, %3d os, texture %dx%d, blocs L%.1f H%.1f P%.1f, sol %.2f' % (
        nom, len(garde), len(m.bones), W, H, t[0], t[1], t[2], P[:, 1].min()), flush=True)
    return im


def lancer(jobs):
    with ProcessPoolExecutor(4) as ex:
        return list(ex.map(une, jobs))


def rogne(im):
    a = np.where((np.abs(np.array(im, int) - FOND).max(2) > 10))
    return im.crop((a[1].min(), a[0].min(), a[1].max() + 1, a[0].max() + 1))


def echelle(d, fichier, titre, rangees, ech, yaw=30, pitch=-5):
    """Rangees de modeles poses sur la meme ligne de sol, tous a la meme echelle."""
    noms = [n for r in rangees for n in r]
    ims = dict(zip(noms, map(rogne, lancer([(n, yaw, pitch, None, ech) for n in noms]))))
    larg = max(sum(ims[n].width + 50 for n in r) for r in rangees) + 50
    lignes = []
    for r in rangees:
        ht = max(ims[n].height for n in r) + 100
        L = Image.new('RGB', (larg, ht), FOND)
        jeu = (larg - sum(ims[n].width for n in r)) // (len(r) + 1)
        x, dr = jeu, ImageDraw.Draw(L)
        for n in r:
            L.paste(ims[n], (x, ht - 80 - ims[n].height))
            dr.text((x + ims[n].width // 2, ht - 62), NOMS[n], fill=TXT, font=police(22), anchor='ma')
            x += ims[n].width + jeu
        lignes.append(L)
    assembler(d, fichier, lignes, titre)


def assembler(d, fichier, lignes, titre):
    o = Image.new('RGB', (max(l.width for l in lignes), sum(l.height for l in lignes) + 60), FOND)
    ImageDraw.Draw(o).text((24, 16), titre, fill=TXT, font=police(30))
    y = 60
    for l in lignes:
        o.paste(l, (0, y))
        y += l.height
    f = os.path.join(d, fichier + '.png')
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


def portraits(d, fichier, titre, noms, cols, taille=(620, 720), yaw=32):
    assembler(d, fichier, grille(lancer([(n,) + montures.RANGS.get(n, {}).get('vue', (yaw, -6)) + (taille, None) for n in noms]), [NOMS[n] for n in noms], cols), titre)


def vues(d, fichier, titre, noms, taille=(440, 480), cols=6):
    V = (('face', 0, -4), ('profil', 90, -3), ('dos', 205, -10))
    ims = lancer([(n, y, p, taille, None) for n in noms for _, y, p in V])
    assembler(d, fichier, grille(ims, ['%s, %s' % (NOMS[n], v[0]) for n in noms for v in V], cols), titre)


PRET = {}                                                               # modele deja peint, partage avec les processus lances ensuite


def preparer(nom):
    m = construire(nom)
    MF.robe(nom)
    W, H, pl = dense2.pack(m, W=1024, D=1)
    PRET[nom] = (m, AF.animations(nom)) + tuple(texture.paint(m, W, H, pl))
    return m


def _pose(a):
    nom, an, t, yaw, taille, fit = a
    m, A, img, gl = PRET[nom]
    A = A[an]
    nul = {b for b, c in A['bones'].items() if c.get('scale', {}).get('0.00', {}).get('vector', [1])[0] < 0.1}
    def cache(b):
        while b:
            if b.name in nul:
                return True
            b = m.by_name[b.parent] if b.parent else None
        return False
    garde = {id(c) for b in m.bones if not cache(b) for c in b.cubes}
    q = [(v, uv, 0) for v, uv, c in geo.world_quads(m, anims.pose(A, t)) if id(c) in garde]
    return render(q, [img], taille, yaw, -8, glow_textures=[gl // 2], bg=FOND, fit=fit, ss=1)[0].convert('RGB')


def anim(d, spec, taille=(300, 300), pas=5, yaw=60):
    """anim:nom/animation,animation : une rangee par animation, plusieurs instants, cadre fixe."""
    nom, noms = spec.split('/')
    m = preparer(nom)
    A = PRET[nom][1]
    P = np.array([v for v_, _, _ in geo.world_quads(m, montures.RANGS.get(nom, {}).get('pose')) for v in v_])
    R = max(P[:, 1].max(), np.abs(P[:, 2]).max() * 1.1, np.abs(P[:, 0]).max() * 1.1)
    fit = (np.array([-R * 0.95, -R * 0.35, 0]), np.array([R * 0.95, R * 1.4, 0]))
    jobs, titres = [], []
    for n in noms.split(','):
        L = A[n]['animation_length']
        for k in range(pas):
            t = L * k / pas if A[n].get('loop') is True else L * (k + 0.7) / pas
            jobs.append((nom, n, t, yaw, taille, fit))
            titres.append('%s %.2f' % (n, t))
    with ProcessPoolExecutor(4) as ex:
        ims = list(ex.map(_pose, jobs))
    assembler(d, 'anim_' + nom, grille(ims, titres, pas), nom)


def toutes(d):
    F, C, B = feuillus.CLASSES, champignons.CLASSES, montures.CLASSES
    echelle(d, '1_feuilles_meme_echelle', 'Le peuple des feuilles (tous à la même échelle)', [['joueur'] + F], 11)
    portraits(d, '2_feuilles_de_pres', 'Le peuple des feuilles, de près', F, 3)
    echelle(d, '3_montures_meme_echelle', 'Les montures et le colibri géant (tous à la même échelle)', [['joueur', 'lancier'] + B[:1] + B[3:], B[1:3]], 8, 40, -14)
    portraits(d, '4_montures_de_pres', 'Les montures et le colibri géant, de près', B, 2, (900, 720), 42)
    echelle(d, '5_champignons_meme_echelle', 'Le clan des champignons (tous à la même échelle)', [['joueur'] + C[:4], C[4:]], 11)
    portraits(d, '6_champignons_de_pres', 'Le clan des champignons, de près', C, 3)
    vues(d, '7_feuilles_face_profil_dos', 'Le peuple des feuilles : face, profil et dos', F)
    vues(d, '8_champignons_face_profil_dos', 'Le clan des champignons : face, profil et dos', C)


if __name__ == '__main__':
    D = sys.argv[1]
    os.makedirs(D, exist_ok=True)
    for x in sys.argv[2:] or ['toutes']:
        if x.startswith('essai:'):
            portraits(D, 'essai', 'essai', x[6:].split(','), 3)
        elif x.startswith('anim:'):
            anim(D, x[5:])
        elif x.startswith('tour:'):
            vues(D, 'tour', 'tour', x[5:].split(','))
        else:
            globals()[x](D)
