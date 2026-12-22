"""Petite bibliotheque pour fabriquer un modele GeckoLib (.geo.json) en Python.

On dessine dans « l'espace GeckoLib » (celui du jeu) : +Y en haut, l'avant de
la bete vers -Z, rotations en degres, sens direct, appliquees dans l'ordre
X puis Y puis Z. A l'export on passe dans le format Bedrock/Blockbench
(x miroir, rotations X et Y inversees), exactement ce que GeckoLib relit.
"""
import math
import json


def rot_matrix(rx, ry, rz):
    """Matrice 3x3 (liste de listes) = Rz * Ry * Rx, angles en degres."""
    ax, ay, az = (math.radians(a) for a in (rx, ry, rz))
    cx, sx, cy, sy, cz, sz = math.cos(ax), math.sin(ax), math.cos(ay), math.sin(ay), math.cos(az), math.sin(az)
    Rx = [[1, 0, 0], [0, cx, -sx], [0, sx, cx]]
    Ry = [[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]
    Rz = [[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]]
    return matmul(Rz, matmul(Ry, Rx))


def matmul(a, b):
    return [[sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)] for i in range(3)]


def matvec(m, v):
    return [sum(m[i][k] * v[k] for k in range(3)) for i in range(3)]


class Cube:
    def __init__(self, origin, size, mat, pivot=None, rotation=None, faces=None, seed=0, uvkey=None, mask=None):
        self.origin = list(origin)
        self.size = list(size)
        self.mat = mat
        self.pivot = pivot
        self.rotation = rotation
        # faces visibles : None = toutes. Pour les plans, une seule face.
        self.faces = faces
        self.seed = seed
        self.uvkey = uvkey
        self.mask = mask  # fonction (u01, v01) -> bool, pour les plans dechires
        self.uv = {}


class Bone:
    def __init__(self, name, parent, pivot, rotation=(0, 0, 0)):
        self.name = name
        self.parent = parent
        self.pivot = list(pivot)
        self.rotation = list(rotation)
        self.cubes = []


class Model:
    def __init__(self, name):
        self.name = name
        self.bones = []
        self.by_name = {}
        self._seed = 1
        self.key_prefix = None
        self.key_count = 0

    def mirror_group(self, prefix):
        """Les cubes crees ensuite partagent leur texture avec ceux du meme groupe."""
        self.key_prefix = prefix
        self.key_count = 0

    def bone(self, name, parent, pivot, rotation=(0, 0, 0)):
        b = Bone(name, parent, pivot, rotation)
        self.bones.append(b)
        self.by_name[name] = b
        return b

    def cube(self, bone, origin, size, mat, **kw):
        self._seed += 1
        kw.setdefault('seed', self._seed)
        if self.key_prefix is not None and 'uvkey' not in kw:
            kw['uvkey'] = (self.key_prefix, self.key_count)
            self.key_count += 1
        c = Cube(origin, size, mat, **kw)
        self.by_name[bone].cubes.append(c)
        return c

    def segment(self, bone, start, direction, length, w, h, mat, roll=0, **kw):
        """Poutre partant de `start` dans la direction donnee (section w x h)."""
        dx, dy, dz = direction
        n = math.sqrt(dx * dx + dy * dy + dz * dz)
        dx, dy, dz = dx / n, dy / n, dz / n
        a = -math.degrees(math.asin(max(-1, min(1, dy))))
        b = math.degrees(math.atan2(dx, dz))
        origin = [start[0] - w / 2, start[1] - h / 2, start[2]]
        c = self.cube(bone, origin, [w, h, length], mat, pivot=list(start), rotation=[a, b, roll], **kw)
        end = [start[0] + dx * length, start[1] + dy * length, start[2] + dz * length]
        return c, end

    def polyline(self, bone, points, w, h, mat, **kw):
        for p, q in zip(points, points[1:]):
            d = [q[i] - p[i] for i in range(3)]
            L = math.sqrt(sum(x * x for x in d))
            self.segment(bone, p, d, L + 0.6, w, h, mat, **kw)

    def horn(self, bone, start, direction, length, base, mat='horn', bend=(0, 0, 0), parts=4, **kw):
        """Corne effilee : plusieurs troncons de plus en plus fins qui se courbent."""
        p = list(start)
        d = list(direction)
        for i in range(parts):
            t = i / parts
            s = base * (1 - 0.72 * t)
            L = length / parts + 0.4
            _, end = self.segment(bone, p, d, L, s, s, mat, **kw)
            p = [p[k] + (end[k] - p[k]) * (length / parts) / L for k in range(3)]
            d = [d[k] + bend[k] for k in range(3)]
        return p


# ---------------------------------------------------------------------------
# Les 6 faces d'un cube, avec la facon dont GeckoLib y pose la texture.
# Pour chaque face : 4 sommets (indices dans P1..P8) et leur (u, v) dans le
# rectangle (0/1 = debut/fin).  Recopie de GeoCube/GeoQuad (GeckoLib 3).
#   P1=(x0,y0,z0) P2=(x0,y0,z1) P3=(x0,y1,z0) P4=(x0,y1,z1)
#   P5=(x1,y0,z0) P6=(x1,y0,z1) P7=(x1,y1,z0) P8=(x1,y1,z1)
# (x0 = cote x minimum dans l'espace du jeu)
QUAD_UV = [(1, 0), (0, 0), (0, 1), (1, 1)]
FACES = {
    'up': ([4, 8, 7, 3], ('x', 'z')),
    'down': ([1, 5, 6, 2], ('x', 'z')),
    'north': ([3, 7, 5, 1], ('x', 'y')),
    'south': ([8, 4, 2, 6], ('x', 'y')),
    'west': ([4, 3, 1, 2], ('z', 'y')),
    'east': ([7, 8, 6, 5], ('z', 'y')),
}
# nom de face dans le fichier <-> face dans l'espace du jeu (x miroir)
FILE_FACE = {'up': 'up', 'down': 'down', 'north': 'north', 'south': 'south', 'west': 'east', 'east': 'west'}


def face_dims(c, f):
    sx, sy, sz = c.size
    a, b = FACES[f][1]
    d = {'x': sx, 'y': sy, 'z': sz}
    return d[a], d[b]


def corners(c):
    x0, y0, z0 = c.origin
    x1, y1, z1 = x0 + c.size[0], y0 + c.size[1], z0 + c.size[2]
    return {1: (x0, y0, z0), 2: (x0, y0, z1), 3: (x0, y1, z0), 4: (x0, y1, z1),
            5: (x1, y0, z0), 6: (x1, y0, z1), 7: (x1, y1, z0), 8: (x1, y1, z1)}


def bone_transforms(model, pose=None):
    """Pour chaque os : fonction qui envoie un point (repos) vers sa position posee.
    pose = {os: (rx, ry, rz, px, py, pz)} ajoute aux rotations de repos."""
    pose = pose or {}
    T = {}

    def get(b):
        if b.name in T:
            return T[b.name]
        rx, ry, rz = b.rotation
        px = py = pz = 0
        ech = (1, 1, 1)
        if b.name in pose:
            p = pose[b.name]
            rx, ry, rz = rx + p[0], ry + p[1], rz + p[2]
            px, py, pz = p[3], p[4], p[5]
            ech = p[6:9] if len(p) > 6 else ech
        M = rot_matrix(rx, ry, rz)
        piv = b.pivot
        parent = get(model.by_name[b.parent]) if b.parent else None

        def f(v, M=M, piv=piv, parent=parent, off=(px, py, pz), ech=ech):
            w = matvec(M, [(v[k] - piv[k]) * ech[k] for k in range(3)])
            w = [w[0] + piv[0] + off[0], w[1] + piv[1] + off[1], w[2] + piv[2] + off[2]]
            return parent(w) if parent else w
        T[b.name] = f
        return f
    for b in model.bones:
        get(b)
    return T


def world_quads(model, pose=None):
    """Liste de (sommets 3D, uv en texels, materiau, normale approx) pour l'apercu."""
    T = bone_transforms(model, pose)
    out = []
    for b in model.bones:
        f = T[b.name]
        for c in b.cubes:
            P = corners(c)
            if c.rotation:
                M = rot_matrix(*c.rotation)
                pv = c.pivot
                P = {k: [a + bb for a, bb in zip(matvec(M, [v[0] - pv[0], v[1] - pv[1], v[2] - pv[2]]), pv)] for k, v in P.items()}
            for face, (idx, _) in FACES.items():
                if face not in c.uv:
                    continue
                (u, v), (w, h) = c.uv[face]
                verts = [f(P[i]) for i in idx]
                uvs = [(u + a * w, v + bb * h) for a, bb in QUAD_UV]
                out.append((verts, uvs, c))
    return out


def export_geo(model, tex_w, tex_h, path, bounds=(12, 8)):
    bones = []
    for b in model.bones:
        jb = {'name': b.name}
        if b.parent:
            jb['parent'] = b.parent
        jb['pivot'] = [r(-b.pivot[0]), r(b.pivot[1]), r(b.pivot[2])]
        if any(b.rotation):
            jb['rotation'] = [r(-b.rotation[0]), r(-b.rotation[1]), r(b.rotation[2])]
        cubes = []
        for c in b.cubes:
            jc = {'origin': [r(-(c.origin[0] + c.size[0])), r(c.origin[1]), r(c.origin[2])],
                  'size': [r(s) for s in c.size]}
            if c.rotation:
                jc['pivot'] = [r(-c.pivot[0]), r(c.pivot[1]), r(c.pivot[2])]
                jc['rotation'] = [r(-c.rotation[0]), r(-c.rotation[1]), r(c.rotation[2])]
            uv = {}
            for face in FACES:
                ff = FILE_FACE[face]
                if face in c.uv:
                    (u, v), (w, h) = c.uv[face]
                    uv[ff] = {'uv': [u, v], 'uv_size': [w, h]}
                else:
                    # face cachee : on la pose sur un texel transparent
                    uv[ff] = {'uv': [tex_w - 1, tex_h - 1], 'uv_size': [0.01, 0.01]}
            jc['uv'] = uv
            cubes.append(jc)
        if cubes:
            jb['cubes'] = cubes
        bones.append(jb)
    geo = {'format_version': '1.12.0', 'minecraft:geometry': [{
        'description': {'identifier': 'geometry.' + model.name, 'texture_width': tex_w, 'texture_height': tex_h,
                        'visible_bounds_width': bounds[0], 'visible_bounds_height': bounds[1],
                        'visible_bounds_offset': [0, bounds[1] / 2 - 1, 0]},
        'bones': bones}]}
    with open(path, 'w') as fh:
        json.dump(geo, fh, separators=(',', ':'))


def r(x):
    x = round(x, 3)
    return int(x) if x == int(x) else x
