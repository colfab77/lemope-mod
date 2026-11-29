"""Ecrit les modeles de bloc (alambic, autel, tablette tortue) en JSON Minecraft 1.16."""
import json, sys, os
OUT = sys.argv[1]
T = 'lemopemodv2:blocks/lemope_meubles/'

def wrap(a, b):
    # ramene un intervalle de uv dans 0..16 en gardant sa taille
    size = b - a
    if size > 16: return 0, 16
    while a < 0: a += 16; b += 16
    while b > 16: a -= 16; b -= 16
    return a, b

def uv(face, f, t):
    x1, y1, z1 = f; x2, y2, z2 = t
    if face == 'north': u = (16 - x2, 16 - x1); v = (16 - y2, 16 - y1)
    elif face == 'south': u = (x1, x2); v = (16 - y2, 16 - y1)
    elif face == 'west': u = (z1, z2); v = (16 - y2, 16 - y1)
    elif face == 'east': u = (16 - z2, 16 - z1); v = (16 - y2, 16 - y1)
    elif face == 'up': u = (x1, x2); v = (z1, z2)
    else: u = (x1, x2); v = (16 - z2, 16 - z1)
    u = wrap(*u); v = wrap(*v)
    return [round(u[0], 3), round(v[0], 3), round(u[1], 3), round(v[1], 3)]

def box(f, t, tex, faces=None, rot=None, uvs=None, name=None):
    faces = faces or {}
    e = {'from': f, 'to': t, 'faces': {}}
    if name: e['name'] = name
    for face in ('north', 'east', 'south', 'west', 'up', 'down'):
        tx = faces.get(face, tex)
        if tx is None: continue
        e['faces'][face] = {'uv': (uvs or {}).get(face, uv(face, f, t)), 'texture': '#' + tx}
    if rot: e['rotation'] = rot
    return e

def write(name, textures, elements, particle):
    model = {'parent': 'block/block', 'ambientocclusion': False,
             'textures': dict({'particle': T + particle}, **{k: T + v for k, v in textures.items()}), 'elements': elements}
    with open(os.path.join(OUT, name + '.json'), 'w') as fh:
        json.dump(model, fh, indent=1)

# ------------------------------------------------ ALAMBIC (face avant = nord, tourne par l'etat "facing")
write('alambic', {'cuivre': 'alambic_cuivre', 'tuyau': 'alambic_tuyau', 'verre': 'alambic_verre', 'bois': 'alambic_bois',
                  'foyer': 'alambic_foyer'}, [
    box([1, 0, 1], [15, 3, 15], 'bois', faces={'north': 'foyer'}, uvs={'north': [1, 3, 15, 13]}, name='foyer'),
    box([2, 3, 2], [10, 10, 10], 'cuivre', name='chaudiere'),
    box([3, 10, 3], [9, 11, 9], 'tuyau', name='collet'),
    box([4, 11, 4], [8, 13, 8], 'cuivre', name='dome'),
    box([5, 13, 5], [7, 16, 7], 'tuyau', name='col'),
    box([5, 16, 5], [13.5, 17, 7], 'tuyau', name='col de cygne'),
    box([12, 9, 5], [13.5, 16, 7], 'tuyau', name='descente'),
    box([10.5, 3, 3.5], [14.5, 9, 8.5], 'verre', faces={'up': 'tuyau', 'down': 'tuyau'}, name='recipient'),
    box([1.5, 3, 11.5], [4.5, 7, 14.5], 'verre', faces={'up': 'tuyau', 'down': 'tuyau'}, name='fiole'),
], 'alambic_cuivre')

# ------------------------------------------------ AUTEL DU NECROMANCIEN
els = [
    box([0, 0, 0], [16, 2, 16], 'pierre', name='socle'),
    box([1, 2, 1], [15, 4, 15], 'pierre', name='marche'),
    box([4, 4, 4], [12, 10, 12], 'os', faces={'up': None, 'down': None}, name='colonne'),
    box([1, 10, 1], [15, 13, 15], 'runes', faces={'up': 'pierre', 'down': 'pierre'}, name='table'),
    box([6, 13, 7], [10, 16.5, 10.5], 'crane_cote', faces={'north': 'crane'}, uvs={'north': [0, 0, 16, 16]}, name='crane'),
]
for i, (x, z) in enumerate([(1.5, 1.5), (13, 1.5), (1.5, 13), (13, 13)]):
    els.append(box([x, 13, z], [x + 1.5, 15.5, z + 1.5], 'bougie', name='bougie%d' % i))
    els.append(box([x + 0.5, 15.5, z + 0.5], [x + 1, 16.5, z + 1], 'flamme', name='flamme%d' % i))
write('autelnecromancien', {'pierre': 'autel_pierre', 'runes': 'autel_runes', 'os': 'autel_os', 'crane': 'autel_crane',
                            'crane_cote': 'autel_crane_cote', 'bougie': 'autel_bougie', 'flamme': 'autel_flamme'}, els, 'autel_pierre')

# ------------------------------------------------ TABLETTE ANCIENNE SUR SUPPORT (face gravee vers le joueur = nord)
write('tabletteanciennetortueavecsupport', {'gres': 'tablette_gres', 'jade': 'tablette_jade', 'face': 'tablette_face',
                                            'dos': 'tablette_dos'}, [
    box([3, 0, 3], [13, 2, 13], 'gres', name='socle'),
    box([5, 2, 5], [11, 3, 11], 'jade', name='anneau'),
    box([6, 3, 6], [10, 10, 10], 'gres', name='pied'),
    box([4, 10, 4], [12, 11.5, 12], 'jade', name='chapiteau'),
    box([2, 11.5, 7], [14, 24.5, 9], 'dos', faces={'north': 'face'}, uvs={'north': [0, 0, 16, 16], 'south': [0, 0, 16, 16]},
        rot={'angle': 22.5, 'axis': 'x', 'origin': [8, 11.5, 8]}, name='tablette'),
    box([1.5, 11.5, 6.5], [2.5, 25, 9.5], 'jade', rot={'angle': 22.5, 'axis': 'x', 'origin': [8, 11.5, 8]}, name='bord gauche'),
    box([13.5, 11.5, 6.5], [14.5, 25, 9.5], 'jade', rot={'angle': 22.5, 'axis': 'x', 'origin': [8, 11.5, 8]}, name='bord droit'),
], 'tablette_gres')
print('ok')
