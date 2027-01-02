"""Les vrais rangements de l'entrepot, des le niveau 2 : coffres ameliores a la place des coffres simples, et un mur de tiroirs
a la place d'une partie des tonneaux du bas (seulement ceux dont la face est libre et qu'on atteint a pied).

Relit entrepot_<n>.nbt. A relancer apres niveau2.py ou meubler.py ; relance sur un plan deja fait, il ne change rien.
    python3 outils/village/rangements.py        (depuis la racine)
"""
import plan
from fabriquer import MOD, parcours

DOSSIER = 'src/main/resources/data/lemopemodv2/structures/village/entrepot_%d.nbt'
COFFRES = {2: 'cuivre', 3: 'fer', 4: 'or', 5: 'mithril'}
# nombre de tiroirs voulus : simples, doubles (ceux du plan comptent)
TIROIRS = {2: (6, 2), 3: (10, 8), 4: (12, 12), 5: (16, 16)}


def faces(p, vus, q):
    r = []
    for d, (a, _, c) in plan.DIRS.items():
        s = (q[0] + a, q[1], q[2] + c)
        if s not in p.b and any((s[0], s[1] - k, s[2]) in vus for k in (0, 1)):
            r.append(d)
    return r


def main():
    for n in COFFRES:
        p = plan.lire(DOSSIER % n, 'entrepot_%d' % n)
        vus = parcours(p)[0]
        coffres = [q for q in p.b if p.nom_en(q) in ('chest', 'trapped_chest')]
        for q in coffres:
            p.set(*q, MOD + 'coffre_' + COFFRES[n], facing=p.etat_en(q)['facing'])
        poses = []
        for sorte, k in zip(('tiroir_simple', 'tiroir_double'), TIROIRS[n]):
            k -= sum(1 for q in p.b if p.nom_en(q) == sorte)
            libres = sorted((q for q in p.b if p.nom_en(q) == 'barrel' and faces(p, vus, q)), key=lambda q: (q[1], q[2], q[0]))
            for q in libres[:max(0, k)]:
                f, la = faces(p, vus, q), p.etat_en(q)['facing']
                p.set(*q, MOD + sorte, facing=la if la in f else f[0])
                poses.append(q)
        assert parcours(p)[0] >= vus, 'un passage est bouche au niveau %d' % n
        p.ecrire(DOSSIER % n)
        print(p.nom, ':', len(coffres), 'coffres changes,', len(poses), 'tiroirs poses, du niveau', min((q[1] for q in poses), default=0), 'a', max((q[1] for q in poses), default=0))


if __name__ == '__main__':
    main()
