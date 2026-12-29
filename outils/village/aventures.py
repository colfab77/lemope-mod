"""La taverne et la maison de guilde, niveaux 1 a 5 : formes, meubles, verification, plans du mod et vignettes.

    python3 outils/village/aventures.py [dossier des planches] [taverne|guilde] [1..5]      (depuis la racine)

Memes regles que meubler.py : tout est pose sans jamais couper un passage.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import meubler as m  # noqa: E402
from fabriquer import A, B, BATIMENTS, RESSOURCES, cheminee, icone, lanterne, planche, tonneau  # noqa: E402
from niveaux import ORDRE, chapeau, corbeaux, corps, drapeau, entree, pose, tour  # noqa: E402
from plan import Plan  # noqa: E402

TERRAINS = {'taverne': (15, 13), 'guilde': (17, 17)}


def plan(nom, n, haut):
    t = TERRAINS[nom]
    p = Plan(nom, (t[0], haut, t[1]), sol=0)
    p.fen, p.n = [], n
    return p


def enseigne(p, x, y, z, couleur):
    """Une potence et sa toile, devant la facade."""
    pose(p, x, y, z, A + '_fence')
    pose(p, x, y - 1, z, couleur + '_wool')
    pose(p, x, y - 2, z, couleur + '_wool')


def terrasse(p, xs, z):
    for x in xs:
        tonneau(p, x, 1, z)
        pose(p, x, 2, z, 'brown_carpet')


def taverne(n):
    p = plan('taverne', n, 44)
    if n == 1:
        corps(p, 1, 3, 13, 11, 0, [(4, 'pierre', 0)], 'x', lucs=[(-1, 4), (-1, 10)])
        cheminee(p, 14, 7, 0, 12)
    elif n == 2:
        corps(p, 1, 3, 13, 11, 0, [(4, 'pierre', 0), (4, 'planches', 0)], 'x', lucs=[(-1, 4), (-1, 10)])
        cheminee(p, 14, 7, 0, 16)
    elif n == 3:
        corps(p, 1, 3, 13, 11, 0, [(4, 'pierre', 0), (4, 'chaux', 1)], 'x', lucs=[(-1, 3), (-1, 11)])
        corps(p, 5, 2, 9, 6, 0, [(4, 'pierre', 0), (4, 'chaux', 0), (3, 'chaux', 0)], 'z')
        cheminee(p, 14, 7, 0, 18)
    elif n == 4:
        corps(p, 1, 3, 13, 11, 0, [(5, 'briques', 0), (4, 'chaux', 1), (4, 'chaux', 0)], 'x', lucs=[(-1, 4), (-1, 10)])
        cheminee(p, 14, 8, 0, 22)
        cheminee(p, 0, 8, 0, 22)
    else:
        corps(p, 1, 3, 11, 11, 0, [(5, 'briques', 0), (5, 'chaux', 1), (4, 'chaux', 0)], 'x', lucs=[(-1, 4)])
        tour(p, 11, 6, 3, 0, 22, lambda y: 'briques' if y < 11 else 'chaux')
        chapeau(p, 11, 6, 3, 23, (1, 2, 3, 2), or_=True)
        cheminee(p, 0, 8, 0, 23)
    x = 5 if n == 5 else 7
    entree(p, x, 2 if n == 3 else 3, 0, double=False)
    enseigne(p, x + 2, 4, 1, 'yellow')
    terrasse(p, (1, 3) if n < 5 else (1, 2), 1)
    return p


def guilde(n):
    p = plan('guilde', n, 52)
    if n == 1:
        corps(p, 2, 4, 14, 15, 0, [(5, 'pierre', 0)], 'z', lucs=[(-1, 10), (1, 10)])
        cheminee(p, 15, 10, 0, 15)
    elif n == 2:
        corps(p, 2, 4, 14, 15, 0, [(5, 'pierre', 0), (4, 'planches', 0)], 'z', lucs=[(-1, 10), (1, 10)])
        cheminee(p, 15, 10, 0, 19)
    elif n == 3:
        corps(p, 2, 4, 14, 15, 0, [(5, 'pierre', 0), (4, 'chaux', 1)], 'z', lucs=[(-1, 10), (1, 10)])
        tour(p, 13, 5, 2, 0, 20, lambda y: 'pierre' if y < 6 else 'chaux')
        chapeau(p, 13, 5, 2, 21, (2, 3, 2))
    elif n == 4:
        corps(p, 2, 4, 14, 15, 0, [(5, 'briques', 0), (5, 'briques', 0), (4, 'chaux', 0)], 'z', lucs=[(-1, 10), (1, 10)])
        for x in (3, 13):
            tour(p, x, 5, 2, 0, 20, 'briques')
            chapeau(p, x, 5, 2, 21, (2, 3, 2))
    else:
        corps(p, 2, 4, 14, 15, 0, [(5, 'briques', 0), (5, 'briques', 0), (4, 'chaux', 0)], 'z', lucs=[(-1, 10), (1, 10)])
        for x in (3, 13):
            tour(p, x, 5, 2, 0, 25, lambda y: 'briques' if y < 20 else 'chaux')
            chapeau(p, x, 5, 2, 26, (2, 3, 3), or_=True)
            drapeau(p, x, 36, 5, 'red', 1 if x < 8 else -1)
    entree(p, 8, 4, 0)
    enseigne(p, 6, 4, 2, 'red')
    enseigne(p, 10, 4, 2, 'red')
    p.set(2, 1, 1, 'hay_block', axis='y')
    p.set(2, 2, 1, 'target', power=0)
    p.set(14, 1, 1, 'hay_block', axis='y')
    p.set(14, 2, 1, 'target', power=0)
    return p


FORMES = {'taverne': taverne, 'guilde': guilde}
ORDRE.update(FORMES)
for k, t in TERRAINS.items():
    BATIMENTS.setdefault(k, (None, k, t))
m.BESOINS.update({
    'taverne': {'smoker': (1, 2, 2, 3, 3), 'barrel': (3, 4, 5, 6, 8), 'chest': (2, 3, 4, 5, 6)},
    'guilde': {'lectern': (1, 1, 1, 2, 2), 'cartography_table': (1, 1, 1, 1, 2), 'smithing_table': (1, 1, 1, 1, 1), 'grindstone': (1, 1, 1, 1, 1), 'chest': (2, 3, 4, 5, 6)},
})
m.DECOR.update({'taverne': ('barrel', 'table', 'flower', 'barrel'), 'guilde': ('bookshelf', 'target', 'table', 'barrel', 'banner')})
m.TAPIS.update({'taverne': 'yellow', 'guilde': 'red'})
# les lits de la guilde sont ceux des aventuriers
LITS = {'guilde': {1: 3, 2: 4, 3: 6, 4: 8, 5: 10}}
m.LITS.update(LITS)


def main():
    sortie = sys.argv[1] if len(sys.argv) > 1 else '/mnt/project-files/village/taverne_guilde/'
    noms = [a for a in sys.argv[2:] if a in FORMES] or list(FORMES)
    ns = [int(a) for a in sys.argv[2:] if a.isdigit()] or [1, 2, 3, 4, 5]
    os.makedirs(sortie, exist_ok=True)
    erreurs = 0
    for nom in noms:
        cases = []
        for n in ns:
            p, pb, dedans = m.batir(nom, n)
            erreurs += len(pb)
            print('%-8s %d %-13s %5d blocs, %4d cases dedans  %s' % (nom, n, p.taille, len(p.b), dedans, ' ; '.join(pb) or 'ok'), flush=True)
            if not pb:
                p.ecrire(os.path.join(RESSOURCES, 'data/lemopemodv2/structures/village/%s_%d.nbt' % (nom, n)))
                if n == 1:
                    icone(p, os.path.join(RESSOURCES, 'assets/lemopemodv2/textures/screens/village/%s.png' % nom))
            cases.append(('Niveau %d' % n, p))
        planche(cases, os.path.join(sortie, nom + '.png'), 5, 10, [{'az': 38, 'el': 24}])
        planche(cases, os.path.join(sortie, nom + '_dedans.png'), 5, 10, [{'az': 38, 'el': 50, 'coupe': 3}])
    return erreurs


if __name__ == '__main__':
    sys.exit(1 if main() else 0)
