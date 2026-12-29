"""Planches des versions village : python3 outils/peuples_cite/planches.py DOSSIER [rat fennec porcin tortue]"""
import math
import os
import pickle
import subprocess
import sys
import tempfile
from multiprocessing.pool import ThreadPool

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'aubains'))
import chemins_aubains  # noqa: E402,F401
import scene as S  # noqa: E402
from apercus2 import ecrit  # noqa: E402
from rendu import render  # noqa: E402
from PIL import Image  # noqa: E402

FICHES = {'rat': ('Le Récupérateur (rat)', 'Atelier-terrier'), 'fennec': ('Le Maître de caravane (fennec)', 'Comptoir caravanier'),
          'porcin': ('Le Maître fumeur (porcin)', 'Fumoir et halle de guerre'), 'tortue': ("L'Alchimiste du lotus (tortue)", 'Laboratoire')}


def tourne(q, x=0, z=0, ry=0):
    a = math.radians(ry); c, s = math.cos(a), math.sin(a)
    return [([[p[0] * c + p[2] * s + x, p[1], -p[0] * s + p[2] * c + z] for p in v], uv, ch) for v, uv, ch in q]


def image(lots, yaw, pitch, taille):
    q, T, G = [], [], []
    for i, (qq, t, g) in enumerate(lots):
        g = g.copy(); g[..., :3] = (g[..., :3] * .4).astype(g.dtype)
        T.append(t); G.append(g); q += [(v, uv, i) for v, uv, _ in qq]
    return render(q, T, taille, yaw, pitch, glow_textures=G, bg=S.FOND)[0].convert('RGB')


def joueur():
    j = S.joueur([0, 0, 0]); t = S.peint(j)
    return [(v, uv, ('joueur',)) for v, uv in S.quads(S.acteur(j, t))], t[0], t[1]


def charge(e, d):
    def un(v):
        f = '%s/%s%d.pkl' % (d, e, v)
        subprocess.run([sys.executable, os.path.join(ICI, 'tirer.py'), e, str(v), f], check=True)
        return pickle.load(open(f, 'rb'))
    return ThreadPool(4).map(un, range(4))


def fiche(e, d, tmp):
    V = charge(e, tmp)
    o = Image.new('RGB', (1900, 1330), S.FOND)
    q, t, g = V[0]
    tete = [x for x in q if any(n in ('cou', 'tete') for n in x[2]) or ('torse' in x[2] and not any(n.startswith(('hotte', 'bras')) for n in x[2]))]
    for i, (yaw, p, qq) in enumerate(((34, -8, q), (90, -4, q), (150, -12, q), (28, -4, tete))):
        o.paste(image([(qq, t, g)], yaw, p, (475, 640)), (i * 475, 60))
    pas = {'rat': 26, 'fennec': 27, 'porcin': 44, 'tortue': 27}[e]
    j = joueur()
    o.paste(image([(tourne(a, (i - 2) * pas, 0, 28), b, c) for i, (a, b, c) in enumerate(V)] + [(tourne(j[0], 1.9 * pas), j[1], j[2])], 4, -6, (1900, 590)), (0, 740))
    ecrit(o, (18, 10), FICHES[e][0], s=26); ecrit(o, (18, 44), FICHES[e][1], (240, 190, 90), 18)
    ecrit(o, (18, 712), 'Quatre variantes, à la même échelle que le joueur (à droite)', s=20)
    o.save('%s/cite_%s.png' % (d, e))


if __name__ == '__main__':
    d = sys.argv[1]; os.makedirs(d, exist_ok=True)
    with tempfile.TemporaryDirectory() as tmp:
        for e in sys.argv[2:] or list(FICHES):
            fiche(e, d, tmp)
