"""Les quatre lits de l'hotel de ville, ceux des premiers habitants, a chaque niveau (et un tonneau de pain au premier).

Relit les plans hotel_de_ville_<n>.nbt et y pose quatre lits aux places libres (jamais sur un passage : on doit pouvoir
aller partout comme avant). Des le niveau 3 ils sont a l'etage, le rez-de-chaussee reste libre ; on y monte par l'echelle.
A relancer apres fabriquer.py, niveau2.py ou meubler.py ; un plan qui a deja ses lits a l'etage ne change pas.
    python3 outils/village/lits_mairie.py        (depuis la racine)
"""
import sys
import plan
from fabriquer import parcours

DOSSIER = 'src/main/resources/data/lemopemodv2/structures/village/hotel_de_ville_%d.nbt'
NOMBRE = 4
# niveaux 1 et 2 (sans etage : une grande salle) : places choisies a la main (tete, sens du pied vers la tete)
CHOISIS = {1: [((2, 1, 4), 'north'), ((3, 1, 4), 'north'), ((11, 1, 4), 'north'), ((12, 1, 4), 'north')],
           2: [((6, 1, 5), 'west'), ((16, 1, 5), 'east'), ((6, 1, 17), 'west'), ((16, 1, 17), 'east')]}
MOUS = ('carpet', 'air', 'torch', '_banner', 'button', 'sign')


def passe(p, q):
    n = p.nom_en(q)
    return q not in p.b or n.endswith('_door') or any(m in n for m in MOUS)


def debout(p, q):
    x, y, z = q
    return y > 0 and p.dedans(q) and passe(p, q) and passe(p, (x, y + 1, z)) and not passe(p, (x, y - 1, z)) and not any(
        k in p.nom_en((x, y - 1, z)) for k in ('fence', 'wall', 'lantern', 'pane', '_bed', 'pot'))


def atteints(p, depart):
    """Tout ce qu'on atteint a pied ; des le niveau 3, par les echelles aussi."""
    if p.taille[0] > 23:
        return parcours(p)[0]
    vus, file = {depart}, [depart]
    while file:
        x, y, z = file.pop()
        for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            for dy in (0, 1, -1):
                q = (x + a, y + dy, z + b)
                if q in vus or not debout(p, q):
                    continue
                if dy == 1 and not passe(p, (x, y + 2, z)) or dy == -1 and not passe(p, (q[0], q[1] + 2, q[2])):
                    continue
                vus.add(q)
                file.append(q)
    return vus


def porte(p):
    return min((q for q in p.b if p.nom_en(q).endswith('_door') and p.etat_en(q)['half'] == 'lower' and q[1] == 1), key=lambda q: q[2])


def lits(p):
    return sum(1 for q in p.b if p.nom_en(q).endswith('_bed')) // 2


def libre(p, q):
    return q not in p.b and (q[0], q[1] + 1, q[2]) not in p.b and p.plein((q[0], q[1] - 1, q[2]))


def tete_de(q, f):
    d = plan.DIRS[f]
    return (q[0] + d[0], q[1], q[2] + d[2])


def chercher(p):
    poses, depart = [], porte(p)
    x0, x1 = min(q[0] for q in p.b), max(q[0] for q in p.b)
    while len(poses) < NOMBRE:
        avant, mieux = atteints(p, depart), None
        for pied in avant:
            for f in plan.DIRS:
                tete = tete_de(pied, f)
                if not libre(p, pied) or not libre(p, tete) or not p.plein(tete_de(tete, f)) or not 5 <= pied[1] <= 8:
                    continue
                if any(p.nom_en(tete_de(q, d)).endswith('_door') for q in (pied, tete) for d in plan.DIRS):
                    continue
                couvert = any((pied[0], y, pied[2]) in p.b for y in range(pied[1] + 2, p.taille[1]))
                murs = sum(p.plein(tete_de(q, d)) for q in (pied, tete) for d in plan.DIRS)
                pres = sum(1 for (t, _) in poses if t[1] == tete[1] and abs(t[0] - tete[0]) + abs(t[2] - tete[2]) <= 6)
                if not couvert:
                    continue
                note = (pres, murs, -tete[0], -tete[2], f)
                if mieux is not None and note <= mieux[0]:
                    continue
                q = plan.Plan(p.nom, p.taille, p.sol)
                q.b = dict(p.b)
                q.lit(*pied, f)
                if atteints(q, depart) >= avant - {pied, tete}:
                    mieux = (note, pied, tete, f)
        if mieux is None:
            raise SystemExit('%s : pas de place pour le lit %d' % (p.nom, len(poses) + 1))
        p.lit(*mieux[1], mieux[3])
        poses.append((mieux[2], mieux[3]))
    return poses


def main():
    for n in range(1, 6):
        p = plan.lire(DOSSIER % n, 'hotel_de_ville_%d' % n)
        if n > 2:  # les anciens lits du rez-de-chaussee s'en vont
            for q in [q for q in p.b if p.nom_en(q).endswith('_bed') and q[1] < 4]:
                del p.b[q]
        if lits(p) >= NOMBRE:
            print(p.nom, ': deja', lits(p), 'lits')
            continue
        avant = atteints(p, porte(p))
        if n in CHOISIS:
            for tete, f in CHOISIS[n]:
                pied = tete_de(tete, plan.OPPOSE[f])
                assert libre(p, tete) and libre(p, pied), (n, tete)
                p.lit(*pied, f)
            poses = CHOISIS[n]
            if n == 1:  # le pain des premiers jours
                assert libre(p, (10, 1, 12))
                p.set(10, 1, 12, 'barrel', facing='north', open=False)
        else:
            poses = chercher(p)
        occupes = {t for t, _ in poses} | {tete_de(t, plan.OPPOSE[f]) for t, f in poses} | {(10, 1, 12)}
        assert atteints(p, porte(p)) >= avant - occupes, 'un lit bloque un passage au niveau %d' % n
        p.ecrire(DOSSIER % n)
        print(p.nom, ':', poses, len(avant), 'cases atteintes')


if __name__ == '__main__':
    main()
