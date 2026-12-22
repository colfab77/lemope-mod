"""Planches d'apercu des corbeaux pillards : python3 outils/corbeaux/apercus.py DOSSIER [peuple|corbeau|cavaliers|rangs|anim:RANG/geste|anim:fumecorbeau/geste|anim:selle:RANG/geste]"""
import multiprocessing
import os
import sys
from scene import scene, acteur, planche, peint, point, joueur
import corbeau_geant
import matieres_corbeaux as MC
import pillard
import poses

E_CORBEAU = 1.4
NOMS = {'rodeur': 'Rôdeur (voleur)', 'harponneur': 'Harponneur (cavalier)', 'enfumeuse': 'Enfumeuse (chamane)', 'roi': 'Roi Charognard (chef)'}


def monte(c, tc, rang, m, t, pose, caches, pos=(0, 0, 0), rot=(0, 0, 0)):
    """Un corbeau et son cavalier assis sur la selle."""
    e = pillard.ECHELLE[rang]
    hanche = [0, 21.0, 2.4]
    s = point(c, pose, 'harnais_corps', [0, 35.6, 0.8], E_CORBEAU, pos, rot)
    h = point(m, None, 'root', hanche, e, (0, 0, 0), rot)
    return [acteur(c, tc, pose, caches, E_CORBEAU, pos, rot), acteur(m, t, poses.assis(rang), (), e, [a - b for a, b in zip(s, h)], rot)]


def peuple(d):
    ac, xs = [], {'enfumeuse': (-68, 0), 'rodeur': (-33, -16), 'roi': (8, 0), 'harponneur': (52, -8)}
    for r, (x, z) in xs.items():
        m = pillard.RANGS[r]()
        ac.append(acteur(m, peint(m), poses.debout(r), (), pillard.ECHELLE[r], (x, 0, z), (0, 30, 0)))
    j = joueur([0, 0, 0])
    ac.append(acteur(j, peint(j), None, (), 1, (84, 0, -10)))
    planche(d + '/pillards_groupe.png', [("Les corbeaux pillards, à la même échelle (le joueur est à droite)", scene(ac, 6, -6, (1900, 1000)))], 1)


def corbeau(d):
    c = corbeau_geant.build()
    T = (760, 600)
    v, sol, vol = poses.vol(), ['aile'], ['pliee']
    nu = ['harnais']
    j = joueur([0, 0, 0], 1)
    t = peint(c)
    cases = [('Fumecorbeau équipé', scene([acteur(c, t, None, sol, E_CORBEAU), acteur(j, peint(j), None, (), 1, (66, 0, -14))], 38, -10, T)),
             ('sauvage, profil', scene([acteur(c, t, None, sol + nu)], 90, -3, T)), ('tête', scene([acteur(c, t, None, ['aile', 'pliee', 'queue', 'patte', 'harnais'])], 48, -6, T)),
             ('en vol', scene([acteur(c, t, v, vol + nu)], 40, -26, T)), ('en vol, dessus', scene([acteur(c, t, v, vol + nu)], 205, -52, T))]
    ouvert = {'machoire': (-22, 0, 0, 0, 0, 0), 'tete': (14, 0, 0, 0, 0, 0), 'cou': (-12, 0, 0, 0, 0, 0)}
    cases.append(('il croasse', scene([acteur(c, t, ouvert, sol + nu)], 62, -5, T)))
    for nom, titre in (('mantele', 'plumage gris (corneille)'), ('spectre', 'plumage blanc (très rare)')):
        MC.plumage(nom)
        t = peint(c)
        cases.append((titre, scene([acteur(c, t, None, sol + nu)], 38, -9, T)))
    cases.append(('plumage blanc, en vol', scene([acteur(c, t, v, vol + nu)], 40, -26, T)))
    MC.plumage('braise')
    planche(d + '/fumecorbeau.png', cases, 3)


def cavaliers(d):
    c = corbeau_geant.build()
    h, r = pillard.harponneur(), pillard.rodeur()
    tc, th, tr = peint(c), peint(h), peint(r)
    v = poses.vol()
    T = (950, 640)
    sol = monte(c, tc, 'harponneur', h, th, poses.repos(), ['aile'])
    air = monte(c, tc, 'harponneur', h, th, v, ['pliee'])
    planche(d + '/cavaliers.png', [('Cavalier au sol', scene(sol, -42, -10, T)), ('profil', scene(sol, 90, -4, T)), ("à l'attaque", scene(air, -46, -16, T)),
                                   ('vu de derrière', scene(air, -146, -30, T))], 2)
    raid = []
    haut = {**v, 'aile_l': (0, 0, 30, 0, 0, 0), 'aile_r': (0, 0, -30, 0, 0, 0)}
    bas = {**v, 'aile_l': (0, 0, -8, 0, 0, 0), 'aile_r': (0, 0, 8, 0, 0, 0)}
    for (x, y, z, p, rang, m, t, ry) in ((0, 0, -60, haut, 'harponneur', h, th, 0), (-135, 26, 80, bas, 'rodeur', r, tr, 6), (140, 44, 70, v, 'harponneur', h, th, -8)):
        raid += monte(c, tc, rang, m, t, p, ['pliee'], (x, y, z), (0, ry, 0))
    planche(d + '/raid.png', [('Un raid : ils attaquent en bande', scene(raid, -30, -14, (1900, 900)))], 1)


def rangs(d):
    cases = []
    T = (475, 620)
    for r, f in pillard.RANGS.items():
        m = f()
        t = peint(m)
        p = poses.debout(r)
        for y, pi, n in ((34, -8, NOMS[r]), (90, -3, 'profil'), (150, -10, 'dos')):
            cases.append((n, scene([acteur(m, t, p)], y, pi, T)))
        cases.append(('buste', scene([acteur(m, t, p, ['cuisse', 'pagne', 'queue', 'arme', 'cape_fumee', 'cape', 'butin'])], 44, -5, T)))
    planche(d + '/pillards_detail_1.png', cases[:8], 4)
    planche(d + '/pillards_detail_2.png', cases[8:], 4)


def film(d, spec, n=6):
    """Un geste en n images : anim:rodeur/attack, anim:fumecorbeau/vol, ou anim:selle:harponneur/tir (par-dessus la pose en selle)."""
    import anims
    import anim_corbeaux
    qui, nom = spec.split('/')
    selle, rang = qui.startswith('selle:'), qui.split(':')[-1]
    bete = rang == 'fumecorbeau'
    m = corbeau_geant.build() if bete else pillard.RANGS[rang]()
    t, e = peint(m), E_CORBEAU if bete else pillard.ECHELLE[rang]
    A = anim_corbeaux.fumecorbeau(e) if bete else anim_corbeaux.pillards(rang)
    L, cases = A[nom]['animation_length'], []
    vol = bete and nom in ('vol', 'plane', 'pique')
    for yaw, pitch in ((35, -8), (90, -3)):
        for i in range(n):
            x = L * i / (n - 1)
            p = {**(anims.pose(A['monte'], 0.5) if selle else {}), **anims.pose(A[nom], x)}
            p = {k: v[:3] + tuple(q / e for q in v[3:]) for k, v in p.items()}        # les positions du fichier sont a l'echelle du jeu
            cases.append(('%s %.2f' % (nom, x), scene([acteur(m, t, p, ('harnais', 'pliee' if vol else 'aile') if bete else (), e)], yaw, pitch, (330, 360))))
    planche('%s/anim_%s_%s.png' % (d, qui.replace(':', '_'), nom), cases, n)


if __name__ == '__main__':
    os.makedirs(sys.argv[1], exist_ok=True)
    quoi = sys.argv[2:] or ['peuple', 'corbeau', 'cavaliers', 'rangs']
    lots = [multiprocessing.Process(target=film if q.startswith('anim:') else globals()[q], args=(sys.argv[1],) + ((q[5:],) if q.startswith('anim:') else ())) for q in quoi]
    for x in lots:
        x.start()
    for x in lots:
        x.join()
    sys.exit(any(x.exitcode for x in lots))
