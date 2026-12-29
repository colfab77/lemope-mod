"""Planches du set 2 : python3 outils/aubains/apercus2.py DOSSIER [clans metiers tous]"""
import multiprocessing
import os
import sys
from PIL import Image, ImageDraw, ImageFont
import aubains as A
import variantes as V
import voir as VE
from apercus import moi
from scene import scene, acteur, peint, FOND

NOMS = {'corbeau': ('Corbeaux pillards', 'éclaireur'), 'sirene': ('Sirènes du lagon', 'pêcheur'), 'tortue': ('Peuple tortue', 'soigneur, maître du thé'), 'arkhan': ("Cour d'Arkhangrad", 'intendant'),
        'batisseur': ('Né sur un chantier', 'bâtisseur'), 'fermier': ('Né dans un champ', 'fermier'), 'mineur': ('Né sous la terre', 'mineur'), 'eleveur': ('Né dans une bergerie', 'éleveur')}
LOTS = {'clans': ('Quatre clans déjà en jeu', ['corbeau', 'sirene', 'tortue', 'arkhan']), 'metiers': ('Quatre inédits, chacun fait pour un métier', ['batisseur', 'fermier', 'mineur', 'eleveur'])}
CACHE = {'cornu': ('cuisse', 'pagne', 'manteau', 'arme'), 'masque': ('cuisse', 'robe', 'arme', 'hotte'), 'fele': ('cuisse', 'pagne', 'manteau', 'arme', 'grue')}


def un(n, x=0, z=0, ry=0):
    m = V.TOUTES[n]()
    typ = V.CORPS[n]
    return acteur(m, peint(m), A.pose(typ), (), A.ECHELLE[typ], (x, 0, z), (0, ry, 0))


def ecrit(im, xy, t, c=(226, 234, 246), s=22):
    ImageDraw.Draw(im).text(xy, t, fill=c, font=ImageFont.truetype(VE.POLICE, s))


def colonne(n, d):
    a = un(n)
    b = dict(a, caches=CACHE[V.CORPS[n]])
    o = Image.new('RGB', (560, 1650), FOND)
    for y, yaw, p, act, H in ((60, 32, -8, a, 680), (740, 40, -4, b, 440), (1180, 148, -10, a, 460)):
        o.paste(scene([act], yaw, p, (560, H)).convert('RGB'), (0, y))
    ecrit(o, (18, 8), NOMS[n][0]); ecrit(o, (18, 36), NOMS[n][1], (240, 190, 90), 18)
    o.save('%s/_%s.png' % (d, n))


def tous(d):
    ims = []
    for q, xs in (('clans', (-66, -26, 18, 56)), ('metiers', (-66, -22, 18, 54))):
        im = scene([un(n, x, 0, 26) for n, x in zip(LOTS[q][1], xs)] + [moi(88)], 4, -6, (1900, 860), fit=None).convert('RGB')
        ecrit(im, (16, 12), LOTS[q][0] + ' (le joueur est à droite)')
        ims.append(im)
    o = Image.new('RGB', (1900, 1720), FOND)
    for k, im in enumerate(ims):
        o.paste(im, (0, k * 860))
    o.save(d + '/set2_tous.png')


if __name__ == '__main__':
    d = sys.argv[1]
    os.makedirs(d, exist_ok=True)
    quoi = sys.argv[2:] or ['clans', 'metiers', 'tous']
    lots = [multiprocessing.Process(target=colonne, args=(n, d)) for q in quoi if q in LOTS for n in LOTS[q][1]]
    if 'tous' in quoi:
        lots.append(multiprocessing.Process(target=tous, args=(d,)))
    [x.start() for x in lots]; [x.join() for x in lots]
    for q in quoi:
        if q in LOTS:
            o = Image.new('RGB', (2240, 1650), FOND)
            for i, n in enumerate(LOTS[q][1]):
                f = '%s/_%s.png' % (d, n)
                o.paste(Image.open(f), (i * 560, 0)); os.remove(f)
            o.save('%s/set2_%s.png' % (d, q))
    sys.exit(any(x.exitcode for x in lots))
