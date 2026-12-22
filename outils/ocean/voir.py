"""Planches d'apercu : python3 outils/ocean/voir.py DOSSIER [kraken|sirenes]   (depuis la racine)"""
import importlib.util
import os
import sys
import matieres_ocean as MO
import kraken
import sirene

# le voir.py des betes epiques porte le meme nom : on le charge par son chemin
_s = importlib.util.spec_from_file_location('voir_epique', os.path.join(MO.chemins_ocean.ICI, '..', 'epique', 'voir.py'))
V = importlib.util.module_from_spec(_s)
_s.loader.exec_module(V)
MO.maj()


def pose_kraken(cibles):
    """cibles : {paire de bras: 5 elevations voulues} ; on en deduit la rotation de chaque os."""
    p = {}
    for i, c in cibles.items():
        prof = kraken.PROFILS[i]
        avant = 0
        for k in range(5):
            delta = c[k] - prof[2 * k]
            for s in 'lr':
                p['bras%d_%d_%s' % (i, k + 1, s)] = (delta - avant, 0, 0, 0, 0, 0)
            avant = delta
    return p


def nage_kraken():
    p = pose_kraken({1: (-66, -80, -92, -84, -66), 2: (-60, -76, -90, -96, -84), 3: (-60, -78, -94, -88, -70), 4: (-62, -80, -92, -100, -90)})
    p['corps'] = (-62, 0, 0, 0, 30, 0)
    for s in 'lr':
        for k, a in enumerate((-60, -40, -30, -10, 6)):
            p['chasse%d_%s' % (k + 1, s)] = (a, 0, 0, 0, 0, 0)
    return p


def nage_sirene():
    p = {'corps': (-66, 0, 0, 0, 0, 0), 'tete': (34, 0, 0, 0, 0, 0), 'cou': (18, 0, 0, 0, 0, 0), 'cheveux1': (-30, 0, 0, 0, 0, 0), 'meche1_l': (-62, 0, 14, 0, 0, 0), 'meche1_r': (-62, 0, -14, 0, 0, 0)}
    for k, a in enumerate((8, 14, 20, 22, 14)):
        p['queue%d' % (k + 1)] = (a, 0, 0, 0, 0, 0)
    p['palme1'] = (34, 0, 0, 0, 0, 0)
    return p


def planche_kraken(d):
    MO.kraken('abysse'); MO.maj()
    m = kraken.build(); t = V.peint(m)
    V.mesure(m, None, ('rien',), kraken.ECHELLE)
    T = (900, 700)
    buste = ['bras', 'voile', 'chasse']
    cases = [('Kraken des abysses (petit bonhomme = un joueur)', V.vue(m, None, [], 36, -10, T, t, V.joueur([-6, 5, -84], 1 / kraken.ECHELLE))),
             ('face', V.vue(m, None, [], 0, -4, T, t)), ('tête et gueule (bec ouvert)', V.vue(m, {'bec_h': (14, 0, 0, 0, 0, 0), 'bec_b': (-26, 0, 0, 0, -1, 0)}, buste, 40, -4, T, t)),
             ('nage', V.vue(m, nage_kraken(), [], 62, -14, T, t)), ('profil', V.vue(m, None, [], 90, -4, T, t)), ('dos', V.vue(m, None, [], 205, -24, T, t))]
    V.planche(d + '/kraken.png', cases, 3)
    cases = []
    for r, titre in (('abysse', 'des abysses'), ('corail', 'de corail'), ('spectral', 'spectral (rare)')):
        MO.kraken(r); MO.maj()
        cases.append((titre, V.vue(m, None, [], 30, -8, (700, 620), V.peint(m))))
    V.planche(d + '/kraken_couleurs.png', cases, 3)


def planche_sirenes(d):
    T = (640, 800)
    haut = ['queue', 'palme', 'hanche', 'lyre', 'arme', 'bouclier']
    MO.sirene('lagon'); MO.maj()
    cases, mods = [], {}
    for g, nom in ((False, 'Sirène chanteuse'), (True, 'Sirène gardienne')):
        m = mods[g] = sirene.build(g); t = V.peint(m)
        V.mesure(m, None, ('arme',), sirene.ECHELLE)
        cases += [(nom, V.vue(m, None, [], 32, -8, T, t, V.joueur([46 if g else -42, 8, -4], 1 / sirene.ECHELLE))),
                  ('buste', V.vue(m, None, haut, 14, -3, T, t)), ('profil', V.vue(m, None, [], 90, -4, T, t)), ('dos', V.vue(m, None, [], 205, -14, T, t))]
    V.planche(d + '/sirenes.png', cases, 4)
    cases = [('nage', V.vue(mods[True], nage_sirene(), ['arme', 'bouclier'], 60, -12, T, V.peint(mods[True])))]
    for r, titre in (('abysses', 'des abysses'), ('nacre', 'nacrée (rare)')):
        MO.sirene(r); MO.maj()
        for g in (False, True):
            cases.append((('gardienne ' if g else 'chanteuse ') + titre, V.vue(mods[g], None, [], 28, -8, T, V.peint(mods[g]))))
    V.planche(d + '/sirenes_couleurs.png', cases, 5)


if __name__ == '__main__':
    os.makedirs(sys.argv[1], exist_ok=True)
    for q in sys.argv[2:] or ['kraken', 'sirenes']:
        {'kraken': planche_kraken, 'sirenes': planche_sirenes}[q](sys.argv[1])
