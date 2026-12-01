"""Planches d'apercu du clan porcin.

    python3 outils/porcins/voir.py DOSSIER [clan] [vues:RANG] [pelages:RANG] [configs] [betes]
"""
import os
import sys
import numpy as np
from PIL import Image, ImageDraw
import outils_porcins  # noqa: F401
import matieres_porcins as MP
import dense2
import texture
import geo
from rendu import render, view_matrix
from apercus import police
import porcin

FOND = (54, 60, 70)
TXT = (235, 220, 190)


def peint(m, peindre):
    W, H, pl = dense2.pack(m)
    peindre()
    img, gl = texture.paint(m, W, H, pl)
    return img, gl


def quads(m, pose=None):
    return [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose)]


def titre(im, s, taille=20):
    ImageDraw.Draw(im).text((16, 12), s, fill=TXT, font=police(taille))


def planche(fichier, items, yaw=30, pitch=-6, larg=520, haut=860, meme_echelle=True):
    """items : [(modele, peindre, titre, pose)]"""
    Q, T, G = [], [], []
    for m, p, _, pose in items:
        img, gl = peint(m, p)
        Q.append(quads(m, pose)), T.append(img), G.append(gl)
    V = view_matrix(yaw, pitch)
    fit = None
    if meme_echelle:
        Pp = np.array([v for q in Q for qq in q for v in qq[0]]) @ V.T
        fit = (Pp.min(0), Pp.max(0))
    o = Image.new('RGB', (larg * len(items), haut), FOND)
    for i, it in enumerate(items):
        im = render(Q[i], [T[i]], (larg, haut), yaw, pitch, glow_textures=[G[i]], fit=fit, bg=FOND)[0]
        titre(im, it[2])
        o.paste(im, (i * larg, 0))
    o.save(fichier)
    print('->', fichier)


def vues(fichier, m, p, nom, larg=600, haut=820):
    img, gl = peint(m, p)
    q = quads(m)
    o = Image.new('RGB', (larg * 4, haut), FOND)
    for i, (n, y, pp) in enumerate((('trois quarts', 35, -8), ('profil', 90, -3), ('face', 0, -5), ('dos', 200, -10))):
        im = render(q, [img], (larg, haut), y, pp, glow_textures=[gl], bg=FOND)[0]
        titre(im, '%s - %s' % (nom, n))
        o.paste(im, (i * larg, 0))
    o.save(fichier)
    print('->', fichier)


def pel(p):
    return lambda: MP.variante(p)


if __name__ == '__main__':
    d = sys.argv[1]
    os.makedirs(d, exist_ok=True)
    what = sys.argv[2:] or ['clan']
    if 'clan' in what:
        planche(os.path.join(d, 'clan_porcin.png'),
                [(porcin.build(r), pel(MP.PORCINS[i % 4]), porcin.RANGS[r][5], None) for i, r in enumerate(porcin.CLASSES)])
    if 'configs' in what:
        planche(os.path.join(d, 'clan_porcin_configs.png'),
                [(porcin.build(r, '_b'), pel(MP.PORCINS[(i + 2) % 4]), '%s (%s)' % (porcin.RANGS[r][5].split(' (')[0], porcin.CONFIGS[r][1]), None)
                 for i, r in enumerate(porcin.CLASSES)])
    for w in what:
        if w.startswith('vues:'):
            r, _, c = w[5:].partition(',')
            c = '_b' if c else ''
            vues(os.path.join(d, r + c + '_vues.png'), porcin.build(r, c), pel('brun'), porcin.RANGS[r][5])
        if w.startswith('pelages:'):
            r = w[8:]
            planche(os.path.join(d, r + '_pelages.png'), [(porcin.build(r), pel(p), 'pelage ' + p, None) for p in MP.PORCINS])
    if 'sanglier' in what:
        import sanglier
        planche(os.path.join(d, 'sanglier_configs.png'),
                [(sanglier.build(n), pel(MP.PORCINS[n]), t, None) for n, t in ((0, 'sauvage'), (1, 'selle de guerre'), (2, 'selle, coffres, collier'))],
                larg=900, haut=700)
        vues(os.path.join(d, 'sanglier_vues.png'), sanglier.build(1), pel('brun'), 'Sanglier de guerre', larg=800, haut=700)
    if 'mastodonte' in what:
        import mastodonte
        planche(os.path.join(d, 'mastodonte_configs.png'),
                [(mastodonte.build(n), (lambda p: lambda: MP.laine(p))(MP.LAINES[n]), t, None) for n, t in ((0, 'sauvage'), (1, 'cuirasse et tour'), (2, 'tour armee, cargaison'))],
                larg=900, haut=900)
        vues(os.path.join(d, 'mastodonte_vues.png'), mastodonte.build(2), lambda: MP.laine('brun'), 'Mastodonte de guerre', larg=800, haut=800)
    if 'traineau' in what:
        import traineau
        planche(os.path.join(d, 'traineau_configs.png'),
                [(traineau.build(n), (lambda p: lambda: MP.traineau(p, MP.PORCINS[n]))(MP.SKINS_TRAINEAU[n]), t, None)
                 for n, t in ((0, 'traineau de guerre'), (1, 'traineau de raid'), (2, 'traineau de butin'))],
                larg=900, haut=700)
        vues(os.path.join(d, 'traineau_vues.png'), traineau.build(1), lambda: MP.traineau('sang', 'brun'), 'Traineau de guerre', larg=900, haut=700)
    # ------------------------------------------------------------------ v2 : les Hures
    import hure

    def hp(p):
        return lambda: MP.hure(p)
    if 'hures' in what:
        planche(os.path.join(d, 'hures.png'),
                [(hure.build(r), hp(MP.LES_HURES[i % 4]), hure.RANGS[r][5], None) for i, r in enumerate(hure.CLASSES)])
    if 'hures_b' in what:
        planche(os.path.join(d, 'hures_configs.png'),
                [(hure.build(r, '_b'), hp(MP.LES_HURES[(i + 2) % 4]), '%s (%s)' % (hure.RANGS[r][5], hure.CONFIGS[r][1]), None)
                 for i, r in enumerate(hure.CLASSES)])
    for w in what:
        if w.startswith('hvues:'):
            r, _, c = w[6:].partition(',')
            c = '_b' if c else ''
            vues(os.path.join(d, 'hure_' + r + c + '_vues.png'), hure.build(r, c), hp('rose'), hure.RANGS[r][5])
        if w.startswith('hpelages:'):
            r = w[9:]
            planche(os.path.join(d, 'hure_' + r + '_pelages.png'), [(hure.build(r), hp(p), 'peau ' + p, None) for p in MP.LES_HURES])
    if 'verrat' in what:
        import verrat
        planche(os.path.join(d, 'verrat_configs.png'),
                [(verrat.build(n), hp(MP.LES_HURES[n]), t, None) for n, t in ((0, 'sauvage'), (1, 'selle de guerre'), (2, 'barde lourde, trophees'))],
                larg=900, haut=760)
        vues(os.path.join(d, 'verrat_vues.png'), verrat.build(1), hp('brun'), 'Verrat monstre', larg=800, haut=760)
    if 'mammouth' in what:
        import mammouth
        lp = lambda p: lambda: MP.laine_guerre(p)  # noqa: E731
        planche(os.path.join(d, 'mammouth_configs.png'),
                [(mammouth.build(n), lp(MP.LAINES[n]), t, None) for n, t in ((0, 'sauvage'), (1, 'structure de guerre'), (2, 'tambours, brasero, cargaison'))],
                larg=1000, haut=1000)
        vues(os.path.join(d, 'mammouth_vues.png'), mammouth.build(2), lp('brun'), 'Mammouth de guerre', larg=900, haut=900)
