"""Un modele par processus (les boites a outils des especes ont des noms en commun) :
python3 outils/peuples_cite/tirer.py espece variante sortie.pkl"""
import importlib
import pickle
import sys

mod = importlib.import_module(sys.argv[1] + '_cite')
m = mod.faire(int(sys.argv[2]))
import geo  # noqa: E402
import texture  # noqa: E402
W, H, pl = mod.pack(m)
img, glow = texture.paint(m, W, H, pl)
os_de = {id(c): b for b in m.bones for c in b.cubes}


def chemin(b):
    o = []
    while b:
        o.append(b.name); b = m.by_name[b.parent] if b.parent else None
    return tuple(o)


ch = {b.name: chemin(b) for b in m.bones}
q = [([list(map(float, p)) for p in v], [list(map(float, p)) for p in uv], ch[os_de[id(c)].name]) for v, uv, c in geo.world_quads(m, mod.POSE)]
bas = min(p[1] for v, _, c in q if any(n.startswith('pied') for n in c) for p in v)
q = [([[p[0], p[1] - bas, p[2]] for p in v], uv, c) for v, uv, c in q]
pickle.dump((q, img, glow), open(sys.argv[3], 'wb'))
print(sys.argv[1], sys.argv[2], len(m.bones), 'os', sum(len(b.cubes) for b in m.bones), 'cubes', W, H)
