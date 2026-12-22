"""Images des animations : python3 outils/egypte/voir_anims.py FICHIER.png nom anim:t1,t2,... [anim:...]   (depuis la racine)"""
import sys
import fabriquer
from anims import pose
from formes_egypte import agrandir
from voir_commun import peint, vue, planche

f, e, an, _ = fabriquer.PEUPLE[sys.argv[2]]
m = f()
tex = peint(m)
agrandir(m, e)
A = an(e)
connus = {b.name for b in m.bones}
for n, d in A.items():
    inconnus = set(d['bones']) - connus
    if inconnus:
        print('OS INCONNUS', n, inconnus)
cases = []
for s in sys.argv[3:]:
    nom, ts = s.split(':')
    for t in ts.split(','):
        cases.append(('%s %s' % (nom, t), vue(m, pose(A[nom], float(t)), [], 50, -8, (300, 300), tex)))
planche(sys.argv[1], cases, 6)
