"""Un batiment en blocs : pose, raccords (escaliers, barrieres, vitres), lecture et ecriture des fichiers .nbt de structure."""
import gzip
import struct

VERSION = 2586  # Minecraft 1.16.5
DIRS = {'north': (0, 0, -1), 'south': (0, 0, 1), 'west': (-1, 0, 0), 'east': (1, 0, 0)}
OPPOSE = {'north': 'south', 'south': 'north', 'west': 'east', 'east': 'west'}
GAUCHE = {'north': 'west', 'west': 'south', 'south': 'east', 'east': 'north'}  # sens inverse des aiguilles d'une montre
AIR = ('minecraft:air', ())


class Plan:
    """sol = la couche posee au niveau de l'herbe. La facade regarde le nord."""

    def __init__(self, nom, taille, sol=0):
        self.nom, self.taille, self.sol = nom, taille, sol
        self.b = {}

    def dedans(self, p):
        return all(0 <= p[i] < self.taille[i] for i in range(3))

    def set(self, x, y, z, bloc, **etat):
        if not self.dedans((x, y, z)):
            raise ValueError('%s : %s hors du plan en %s' % (self.nom, bloc, (x, y, z)))
        if ':' not in bloc:
            bloc = 'minecraft:' + bloc
        self.b[(x, y, z)] = (bloc, tuple(sorted((k, str(v).lower()) for k, v in etat.items())))

    def boite(self, x0, y0, z0, x1, y1, z1, bloc, **etat):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                for z in range(z0, z1 + 1):
                    self.set(x, y, z, bloc, **etat)

    def vide(self, x0, y0, z0, x1, y1, z1):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                for z in range(z0, z1 + 1):
                    self.b.pop((x, y, z), None)

    def nom_en(self, p):
        return self.b.get(p, AIR)[0].split(':')[1]

    def etat_en(self, p):
        return dict(self.b.get(p, AIR)[1])

    def porte(self, x, y, z, bois, facing, hinge='left'):
        for moitie, dy in (('lower', 0), ('upper', 1)):
            self.set(x, y + dy, z, bois + '_door', facing=facing, half=moitie, hinge=hinge, open=False, powered=False)

    def lit(self, x, y, z, facing, couleur='red'):
        """x, y, z = le pied ; facing = vers la tete."""
        d = DIRS[facing]
        self.set(x, y, z, couleur + '_bed', facing=facing, part='foot', occupied=False)
        self.set(x + d[0], y, z + d[2], couleur + '_bed', facing=facing, part='head', occupied=False)

    # ---------------------------------------------------------------- raccords

    def plein(self, p):
        n = self.nom_en(p)
        return p in self.b and not any(k in n for k in (
            'stairs', 'slab', 'fence', 'wall', 'pane', 'door', 'torch', 'lantern', 'ladder', 'bed', 'carpet', 'chest', 'bell', 'campfire',
            'lectern', 'chain', 'button', 'plate', 'air', 'pot', 'stonecutter', 'bars', 'banner', 'sign', 'water', 'leaves', 'hotel_de_ville', '_escalier', '_dalle',
            'grindstone', 'anvil', 'relais', 'lily', 'brewing', 'cauldron', 'composter'))

    def raccords(self):
        for p, (bloc, etat) in list(self.b.items()):
            n, e = bloc.split(':')[1], dict(etat)
            if n.endswith('_stairs'):
                e.setdefault('half', 'bottom')
                e['shape'] = self._forme(p, e)
                e['waterlogged'] = 'false'
            elif n.endswith('_fence') or n.endswith('_pane') or n.endswith('_bars'):
                genre = '_fence' if n.endswith('_fence') else None
                for d, v in DIRS.items():
                    q = (p[0] + v[0], p[1], p[2] + v[2])
                    m = self.nom_en(q)
                    lie = self.plein(q) or (m.endswith('_fence') if genre else m.endswith('_pane') or m.endswith('_bars'))
                    e[d] = str(lie).lower()
                e['waterlogged'] = 'false'
            elif n.endswith('_slab'):
                e.setdefault('type', 'bottom')
                e['waterlogged'] = 'false'
            else:
                continue
            self.b[p] = (bloc, tuple(sorted(e.items())))
        return self

    def _escalier(self, p, half):
        if self.nom_en(p).endswith('_stairs'):
            e = self.etat_en(p)
            if e.get('half', 'bottom') == half:
                return e['facing']
        return None

    def _forme(self, p, e):
        """La meme regle que le jeu (StairsBlock.getShapeProperty)."""
        f, half = e['facing'], e['half']

        def a_cote(d):
            v = DIRS[d]
            return (p[0] + v[0], p[1], p[2] + v[2])

        def libre(d):
            return self._escalier(a_cote(d), half) != f

        axe = lambda d: d in ('north', 'south')
        g = self._escalier(a_cote(f), half)
        if g and axe(g) != axe(f) and libre(OPPOSE[g]):
            return 'outer_left' if g == GAUCHE[f] else 'outer_right'
        g = self._escalier(a_cote(OPPOSE[f]), half)
        if g and axe(g) != axe(f) and libre(g):
            return 'inner_left' if g == GAUCHE[f] else 'inner_right'
        return 'straight'

    # ---------------------------------------------------------------- fichiers

    def ecrire(self, chemin):
        palette, blocs = [], []
        for y in range(self.taille[1]):
            for z in range(self.taille[2]):
                for x in range(self.taille[0]):
                    b = self.b.get((x, y, z))
                    if b is None:
                        if y <= self.sol:
                            continue  # le terrain reste comme il est
                        b = AIR
                    if b not in palette:
                        palette.append(b)
                    blocs.append(((x, y, z), palette.index(b)))

        def texte(s):
            s = s.encode()
            return struct.pack('>H', len(s)) + s

        def champ(t, nom, v):
            return bytes([t]) + texte(nom) + v

        def liste(t, l):
            return bytes([t]) + struct.pack('>i', len(l)) + b''.join(l)

        def entiers(l):
            return liste(3, [struct.pack('>i', i) for i in l])

        pal = []
        for nom, etat in palette:
            v = champ(8, 'Name', texte(nom))
            if etat:
                v += champ(10, 'Properties', b''.join(champ(8, k, texte(w)) for k, w in etat) + b'\0')
            pal.append(v + b'\0')
        bl = [champ(9, 'pos', entiers(p)) + champ(3, 'state', struct.pack('>i', s)) + b'\0' for p, s in blocs]
        corps = (champ(9, 'size', entiers(self.taille)) + champ(9, 'entities', liste(10, [])) + champ(9, 'blocks', liste(10, bl))
                 + champ(9, 'palette', liste(10, pal)) + champ(3, 'DataVersion', struct.pack('>i', VERSION)) + b'\0')
        with open(chemin, 'wb') as f:
            f.write(gzip.compress(b'\x0a\0\0' + corps, mtime=0))


def lire(chemin, nom=None):
    """Un fichier .nbt de structure (les notres ou ceux du bloc de structure)."""
    with gzip.open(chemin) as f:
        o = f.read()
    i = [0]

    def u(fmt):
        v = struct.unpack_from(fmt, o, i[0])[0]
        i[0] += struct.calcsize(fmt)
        return v

    def texte():
        n = u('>H')
        i[0] += n
        return o[i[0] - n:i[0]].decode('utf8', 'replace')

    def valeur(t):
        if t in (1, 2, 3, 4, 5, 6):
            return u({1: '>b', 2: '>h', 3: '>i', 4: '>q', 5: '>f', 6: '>d'}[t])
        if t == 7:
            return [u('>b') for _ in range(u('>i'))]
        if t == 8:
            return texte()
        if t == 9:
            e = u('>b')
            return [valeur(e) for _ in range(u('>i'))]
        if t == 10:
            d = {}
            while True:
                e = u('>b')
                if e == 0:
                    return d
                k = texte()
                d[k] = valeur(e)
        return [u('>i' if t == 11 else '>q') for _ in range(u('>i'))]

    u('>b')
    texte()
    d = valeur(10)
    p = Plan(nom or chemin, tuple(d['size']))
    for b in d['blocks']:
        q = d['palette'][b['state']]
        if q['Name'] not in ('minecraft:air', 'minecraft:cave_air', 'minecraft:structure_void', 'minecraft:structure_block'):
            p.b[tuple(b['pos'])] = (q['Name'], tuple(sorted(q.get('Properties', {}).items())))
    return p
