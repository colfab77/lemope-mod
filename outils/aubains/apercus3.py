"""Planches des quatre nouvelles especes : python3 outils/aubains/apercus3.py DOSSIER [arachne encrier veilleur lievre]"""
import multiprocessing
import os
import sys
from PIL import Image
import especes as E
from apercus import moi
from apercus2 import ecrit
from scene import scene, acteur, peint, FOND

TITRES = {'arachne': ('Les Arachnes', 'tisserandes : Filature'), 'encrier': ('Les Encriers', 'savants : Bibliothèque'), 'veilleur': ('Les Veilleurs', 'allumeurs de réverbères : Tour-lanterne'), 'lievre': ('Les Lièvres', 'coursiers : Relais de poste')}
VARS = {'arachne': 'Veuve, Argiope et Fantôme', 'encrier': 'Pourpre, Nautile et Abysse', 'veilleur': 'Ambre, Feu follet et Spectre', 'lievre': 'Garenne, Boréal et Cornu'}
CACHE = {'arachne': ('patte', 'abdomen', 'arme', 'petit'), 'encrier': ('jambe', 'arme', 'tent', 'bassin_'), 'veilleur': ('arme', 'main', 'avbras'), 'lievre': ('cuisse', 'manteau', 'arme', 'echarpe')}


def un(e, v, x=0, z=0, ry=0):
    m = E.TOUTES[e](v)
    return acteur(m, peint(m), E.pose(e), (), E.ECHELLE[e], (x, 0, z), (0, ry, 0))


def fiche(e, d):
    a = un(e, E.VARIANTES[e][0])
    o = Image.new('RGB', (1900, 1330), FOND)
    for i, (yaw, p, act) in enumerate(((34, -8, a), (90, -4, a), (150, -12, a), (28, -4, dict(a, caches=CACHE[e])))):
        o.paste(scene([act], yaw, p, (475, 640)).convert('RGB'), (i * 475, 60))
    pas = {'arachne': 48, 'encrier': 44, 'veilleur': 34, 'lievre': 34}[e]
    o.paste(scene([un(e, v, (i - 1.5) * pas, 0, 28) for i, v in enumerate(E.VARIANTES[e])] + [moi(1.4 * pas + 6)], 4, -6, (1900, 590)).convert('RGB'), (0, 740))
    ecrit(o, (18, 10), TITRES[e][0], s=26); ecrit(o, (18, 44), TITRES[e][1], (240, 190, 90), 18)
    ecrit(o, (18, 712), 'Trois variantes : ' + VARS[e] + ' (le joueur est à droite)', s=20)
    o.save('%s/espece_%s.png' % (d, e))


if __name__ == '__main__':
    d = sys.argv[1]
    os.makedirs(d, exist_ok=True)
    lots = [multiprocessing.Process(target=fiche, args=(e, d)) for e in sys.argv[2:] or list(E.TOUTES)]
    [x.start() for x in lots]; [x.join() for x in lots]
    sys.exit(any(x.exitcode for x in lots))
