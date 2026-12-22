"""Planches a montrer : python3 outils/chevaliers/planches.py DOSSIER"""
import os
import sys
from PIL import Image, ImageDraw
import chemins_chevaliers  # noqa: F401
import anims
import geo
from geo import Model
from rendu import render
from apercus import police
import armes
import chevalier
import anim_chevalier
import necromancien
import voir
from voir import FOND, peint, quads, cadre

OR = (240, 206, 130)
GRIS = (196, 194, 206)
NOMS = {'fauchard': 'Le Faucheur', 'marteau': 'Le Briseur', 'epee': 'Le Porte-Serment', 'boss': 'Le Chevalier Maudit'}
POSES = {'fauchard': [('idle', 1.0, 'Repos'), ('walk', 0.0, 'Marche'), ('attack', 0.35, 'Fauche (élan)'), ('attack', 0.6, 'Fauche (coup)'), ('death', 2.2, 'Mort')],
         'marteau': [('idle', 1.0, 'Repos'), ('walk', 0.0, 'Marche'), ('attack', 0.55, 'Écrasement (élan)'), ('attack', 0.85, 'Écrasement (coup)'), ('death', 1.2, 'Mort (à genoux)')],
         'epee': [('idle', 1.0, 'Repos'), ('walk', 0.0, 'Marche'), ('attack', 0.28, 'Taille (élan)'), ('attack', 0.5, 'Taille (coup)'), ('death', 1.2, 'Mort (à genoux)')],
         'boss': [('charge', 0.0, 'Charge'), ('slam', 0.7, 'Écrasement (élan)'), ('slam', 1.05, 'Écrasement (coup)'), ('griffe', 0.3, 'Coup de serre'), ('rage', 0.8, 'Rage (2e phase)')]}


def texte(im, xy, s, t=22, c=OR):
    ImageDraw.Draw(im).text(xy, s, fill=c, font=police(t))


def groupe(d):
    """Les quatre a la meme echelle, a cote d'un joueur."""
    j = Model('joueur')
    necromancien.mannequin(j)
    L = [('joueur', j)] + [(q, chevalier.build(q)) for q in ('fauchard', 'marteau', 'epee', 'boss')]
    ims = [(q, m) + peint(m) for q, m in L]
    lo, hi = cadre([quads(m) for _, m, _, _ in ims], 28, -4)
    H, pas = 1100, 0.86 * 1100 / (hi[1] - lo[1])
    larg = {'joueur': 260, 'fauchard': 440, 'marteau': 480, 'epee': 460, 'boss': 760}
    o = Image.new('RGB', (sum(larg.values()), H), FOND)
    x = 0
    for q, m, img, gl in ims:
        l1, h1 = cadre([quads(m)], 28, -4)
        w = larg[q] * 0.9 / pas
        cx = (l1[0] + h1[0]) / 2
        fit = ([cx - w / 2, lo[1], 0], [cx + w / 2, hi[1], 0])
        o.paste(render(quads(m), [img], (larg[q], H), 28, -4, glow_textures=[gl], bg=FOND, fit=fit)[0], (x, 0))
        texte(o, (x + 16, H - 44), NOMS.get(q, 'Joueur'), 22)
        x += larg[q]
    texte(o, (18, 14), "L'Ordre du Serment Brisé, chevaliers corrompus (même échelle)", 28)
    o.save(os.path.join(d, '1_ordre_du_serment_brise.png'))


def vues(d, q, n):
    m = chevalier.build(q)
    img, gl = peint(m)
    o = Image.new('RGB', (2080, 900), FOND)
    fits = [cadre([quads(m)], y, -4) for y in (0, 35, 90, 205)]
    for i, y in enumerate((0, 35, 90, 205)):
        o.paste(render(quads(m), [img], (520, 900), y, -4, glow_textures=[gl], bg=FOND, fit=fits[i])[0], (520 * i, 0))
    texte(o, (18, 14), NOMS[q], 28)
    o.save(os.path.join(d, '%d_%s_vues.png' % (n, q)))


def poses(d, q, n, yaw=40):
    m = chevalier.build(q)
    img, gl = peint(m)
    A = anim_chevalier.build(q)
    Q = [quads(m, anims.pose(A[a], t)) for a, t, _ in POSES[q]]
    W = 560
    o = Image.new('RGB', (W * len(Q), 700), FOND)
    fit = cadre(Q, yaw, -4)
    for i, (qd, (_, _, lib)) in enumerate(zip(Q, POSES[q])):
        o.paste(render(qd, [img], (W, 700), yaw, -4, glow_textures=[gl], bg=FOND, fit=fit)[0], (W * i, 0))
        texte(o, (W * i + 14, 12), lib, 21)
    o.save(os.path.join(d, '%d_%s_poses.png' % (n, q)))


def planche_armes(d):
    items = [('Fauchard', armes.fauchard, {}), ('Marteau de combat', armes.marteau, {}), ('Épée de chevalier', armes.epee, {}),
             ('Parjure (espadon du boss)', armes.parjure, {})]
    o = Image.new('RGB', (4 * 500, 900), FOND)
    for i, (nom, fn, kw) in enumerate(items):
        m = Model('arme')
        m.bone('arme', None, [0, 0, 0])
        fn(armes.Pose(m, 'arme', (0, 0, 0)), **kw)
        img, gl = peint(m, 3)
        for k, (y, W) in enumerate(((90, 280), (40, 220))):
            o.paste(render(quads(m), [img], (W, 860), y, -3, glow_textures=[gl], bg=FOND)[0], (500 * i + 280 * k, 40))
        texte(o, (500 * i + 16, 12), nom, 22)
    o.save(os.path.join(d, '6_armes.png'))


def necro(d):
    m = necromancien.build(True)
    img, gl = peint(m, 3)
    o = Image.new('RGB', (2080, 860), FOND)
    for i, y in enumerate((0, 35, 90, 205)):
        o.paste(render(quads(m), [img], (520, 860), y, -4, glow_textures=[gl], bg=FOND, fit=cadre([quads(m)], y, -4))[0], (520 * i, 0))
    texte(o, (18, 14), 'Armure du guerrier nécromancien (sur un joueur)', 28)
    o.save(os.path.join(d, '7_guerrier_necromancien.png'))


if __name__ == '__main__':
    d = sys.argv[1]
    os.makedirs(d, exist_ok=True)
    quoi = sys.argv[2:] or ['groupe', 'vues', 'poses', 'armes', 'necro']
    if 'groupe' in quoi:
        groupe(d)
    for n, q in enumerate(('boss', 'fauchard', 'marteau', 'epee')):
        if 'vues' in quoi:
            vues(d, q, n + 2)
        if 'poses' in quoi:
            poses(d, q, n + 2)
    if 'armes' in quoi:
        planche_armes(d)
    if 'necro' in quoi:
        necro(d)
