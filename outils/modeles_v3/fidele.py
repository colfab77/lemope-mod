"""Versions V2 « fideles » : on repart du modele du joueur (memes cubes, memes couleurs, memes noms d'os)
et on l'ameliore seulement :

  * texture redessinee en plus fine (x2 ou x4) a partir de SA texture : relief, ombres douces,
    contours entre les zones de couleur, petit grain ;
  * quelques cubes de detail ajoutes (couronne, griffes, cotes...), peints dans ses couleurs ;
  * calque lumineux (_glow) pour les yeux et les gemmes.

Les anciens modeles Java (ModelRenderer) sont gardes en texte dans anciens/ pour pouvoir refaire les V2.
"""
import os
import math
import numpy as np
from PIL import Image
import commun
import matieres  # noqa: F401  (peintures des matieres riches)
import ancien_geo
import ancien_java
from geo import Model, Cube, FACES, face_dims

ANCIENS = os.path.join(commun.ICI, 'anciens')


class Fidele:
    """Un modele ancien + sa texture, pret a etre ameliore."""

    def __init__(self, nom, source, texture, k=None):
        self.nom = nom
        if source.endswith('.java.txt'):
            src = open(os.path.join(ANCIENS, source)).read()
            import re
            tw = re.search(r'textureWidth = (\d+)', src)
            th = re.search(r'textureHeight = (\d+)', src)
            self.W, self.H = (int(tw.group(1)) if tw else 64), (int(th.group(1)) if th else 32)
            self.m = ancien_java.charger(os.path.join(ANCIENS, source), nom)
        else:
            import json
            g = json.load(open(os.path.join(commun.ASSETS, 'geo', source + '.geo.json')))['minecraft:geometry'][0]['description']
            self.W, self.H = g['texture_width'], g['texture_height']
            self.m = ancien_geo.charger(os.path.join(commun.ASSETS, 'geo', source + '.geo.json'), nom)
        self.m.name = nom
        img = Image.open(os.path.join(commun.ASSETS, 'textures/entities', texture)).convert('RGBA')
        self.src_scale = img.size[0] / self.W  # pixels de la texture par unite d'UV
        self.k = k or max(2, int(round(256 / self.W)))
        self.k = max(self.k, int(math.ceil(self.src_scale)))
        # texture d'origine, mise a l'echelle k (pixels nets)
        self.ancienne = np.array(img.resize((self.W * self.k, self.H * self.k), Image.NEAREST)).astype(float)
        self.details = []      # (cube, couleurs)
        self.glow_regles = []  # fonctions (rgb ancien) -> masque

    # ------------------------------------------------------------------ details
    def cube(self, bone, origin, size, couleur, motif='uni', glow=False, **kw):
        """Ajoute un cube de detail. couleur : (r, g, b). motif : uni, raye, ecaille, degrade."""
        c = Cube(list(origin), list(size), 'detail', **kw)
        c.couleur, c.motif, c.lumineux = couleur, motif, glow
        self.m.by_name[bone].cubes.append(c)
        self.details.append(c)
        return c

    @staticmethod
    def matiere(nom, rgb, lumineux=False):
        """Nouvelle matiere unie (grain, ombres) dans la couleur du joueur, utilisable avec m.cube / box / segment."""
        import texture
        texture.PAL[nom] = tuple(rgb)
        if lumineux:
            texture.GLOW.add(nom)
        return nom

    def os(self, nom, parent, pivot, rotation=(0, 0, 0)):
        return self.m.bone(nom, parent, list(pivot), list(rotation))

    def lueur(self, regle):
        """regle(rgb, a) -> masque booleen des pixels anciens qui brillent."""
        self.glow_regles.append(regle)

    # ------------------------------------------------------------------ texture
    def _ranger_details(self):
        x, y, rowh = 0, self.H, 0
        rects = []
        # tous les cubes ajoutes : ceux de f.cube (couleur du joueur) et ceux faits avec les outils du Model
        # (m.cube, m.segment, m.horn, box...) qui portent une matiere de matieres.py
        self.details = [c for b in self.m.bones for c in b.cubes if c.mat != 'old']
        for c in self.details:
            for f in (c.faces or list(FACES)):
                w, h = face_dims(c, f)
                if w <= 0 or h <= 0:
                    continue
                rects.append((c, f, max(1, math.ceil(w - 1e-6)), max(1, math.ceil(h - 1e-6))))
        rects.sort(key=lambda r: (-r[3], -r[2]))
        for c, f, w, h in rects:
            if x + w > self.W:
                x, y, rowh = 0, y + rowh, 0
            c.uv[f] = ((x, y), face_dims(c, f))
            x += w
            rowh = max(rowh, h)
        Ht = y + rowh + 1
        H2 = self.H
        while H2 < Ht:
            H2 += max(16, self.H // 4)
        return rects, H2

    def fabriquer(self, seed=7, grain=0.045, contours=60):
        rects, H2 = self._ranger_details()
        k = self.k
        base = np.zeros((H2 * k, self.W * k, 4), float)
        base[:self.H * k] = self.ancienne
        glow = np.zeros_like(base)
        rng = np.random.RandomState(seed)
        # details : couleur unie peinte dans l'atlas (en unites d'UV)
        import texture
        for c, f, w, h in rects:
            (u, v), _ = c.uv[f]
            zone = base[v * k:(v + h) * k, u * k:(u + w) * k]
            if c.mat != 'detail':
                # matiere riche (robe dechiree, or, os, lueur...) : peinte en 1x puis agrandie
                im1 = np.zeros((h, w, 4), float)
                gl1 = np.zeros((h, w, 4), float)
                texture.paint_face(im1, gl1, c, f, 0, 0, w, h)
                zone[...] = np.repeat(np.repeat(im1, k, 0), k, 1)
                glow[v * k:(v + h) * k, u * k:(u + w) * k] = np.repeat(np.repeat(gl1, k, 0), k, 1)
                continue
            col = np.array(c.couleur, float)
            yy, xx = np.mgrid[0:h * k, 0:w * k]
            if c.motif == 'raye':
                fac = np.where((yy // k) % 2 == 0, 1.0, 0.82)
            elif c.motif == 'ecaille':
                fac = np.where(((xx // (2 * k)) + (yy // (2 * k))) % 2 == 0, 1.0, 0.88)
            elif c.motif == 'plaques':
                # ecailles : petites plaques de 2 texels avec un joint sombre
                bx = (yy % (2 * k) == 0) | (((xx + ((yy // (2 * k)) % 2) * k) % (3 * k)) == 0)
                fac = np.where(bx, 0.72, 1.0) * np.where(((xx // (2 * k)) + (yy // (2 * k))) % 2 == 0, 1.0, 0.93)
            elif c.motif == 'degrade':
                fac = 1.12 - 0.3 * yy / max(1, h * k - 1)
            else:
                fac = np.ones_like(yy, float)
            zone[..., :3] = col * fac[..., None]
            zone[..., 3] = 255
            if c.lumineux:
                g = glow[v * k:(v + h) * k, u * k:(u + w) * k]
                g[..., :3] = np.minimum(255, col * 1.2)
                g[..., 3] = 255
        out = base.copy()
        # toutes les faces (anciennes + details) : relief, contours, grain
        faces = []
        for b in self.m.bones:
            for c in b.cubes:
                if c.mat not in ('old', 'detail'):
                    continue
                for f, ((u, v), (w, h)) in c.uv.items():
                    faces.append((f, u, v, abs(w), abs(h), min(u, u + w), min(v, v + h)))
        for f, u, v, w, h, u0, v0 in faces:
            x0, y0 = int(round(u0 * k)), int(round(v0 * k))
            x1, y1 = int(round((u0 + w) * k)), int(round((v0 + h) * k))
            if x1 - x0 < 1 or y1 - y0 < 1:
                continue
            src = base[y0:y1, x0:x1]
            rgb = src[..., :3].copy()
            hh, ww = rgb.shape[:2]
            # degrade vertical doux (lumiere d'en haut) sur les cotes, plus sombre dessous
            if f in ('up',):
                g = np.full(hh, 1.05)
            elif f in ('down',):
                g = np.full(hh, 0.86)
            else:
                g = np.linspace(1.06, 0.9, hh)
            rgb *= g[:, None, None]
            # contours entre zones de couleur (sur l'ancienne grille, pas sur le grain)
            lum = rgb.mean(2)
            bord = np.zeros((hh, ww), bool)
            if contours and hh > k:
                d = np.abs(src[k:, :, :3] - src[:-k, :, :3]).sum(2) > contours
                plus_sombre = lum[k:] < lum[:-k]
                bord[k:] |= d & plus_sombre
                bord[:-k] |= d & ~plus_sombre
            if contours and ww > k:
                d = np.abs(src[:, k:, :3] - src[:, :-k, :3]).sum(2) > contours
                plus_sombre = lum[:, k:] < lum[:, :-k]
                bord[:, k:] |= d & plus_sombre
                bord[:, :-k] |= d & ~plus_sombre
            # on ne garde qu'une ligne d'un pixel fin, cote sombre
            rgb[bord] *= 0.8
            # liseré sombre autour de la face, reflet clair en haut
            if hh >= 2 * k and ww >= 2 * k:
                rgb[-1, :] *= 0.72
                rgb[:, 0] *= 0.82
                rgb[:, -1] *= 0.82
                rgb[0, :] = np.minimum(255, rgb[0, :] * 1.1)
            # grain : par pixel fin + leger par texel
            n = rng.normal(0, 1, (hh, ww))
            rgb *= (1 + grain * n)[..., None]
            # un peu plus de couleur
            m = rgb.mean(2, keepdims=True)
            rgb = m + (rgb - m) * 1.1
            out[y0:y1, x0:x1, :3] = np.clip(rgb, 0, 255)
        # lueurs demandees sur l'ancienne texture
        if self.glow_regles:
            a = base[:self.H * k]
            masque = np.zeros(a.shape[:2], bool)
            for r in self.glow_regles:
                masque |= r(a[..., :3], a[..., 3])
            masque &= a[..., 3] > 0
            glow[:self.H * k][masque] = np.concatenate([np.minimum(255, out[:self.H * k][masque][:, :3] * 1.3),
                                                        np.full((masque.sum(), 1), 255.)], 1)
        out[base[..., 3] == 0] = 0
        self.H2 = H2
        self.img = out.astype(np.uint8)
        self.glow = glow.astype(np.uint8)
        return self.img, self.glow

    def ecrire(self, bornes=(4, 4), glow=True):
        import geo
        A = commun.ASSETS
        Image.fromarray(self.img, 'RGBA').save(os.path.join(A, 'textures/entities/%s.png' % self.nom))
        if glow:
            Image.fromarray(self.glow, 'RGBA').save(os.path.join(A, 'textures/entities/%s_glow.png' % self.nom))
        geo.export_geo(self.m, self.W, self.H2, os.path.join(A, 'geo/%s.geo.json' % self.nom), bounds=bornes)
        print('%s : %d os, %d cubes (+%d details), texture %dx%d (x%d)' % (
            self.nom, len(self.m.bones), sum(len(b.cubes) for b in self.m.bones), len(self.details),
            self.img.shape[1], self.img.shape[0], self.k))

    def quads(self, pose=None):
        """Pour l'apercu : uv en pixels de la nouvelle texture."""
        import geo
        k = self.k
        return [(v, [(a * k, b * k) for a, b in uv], 0) for v, uv, c in geo.world_quads(self.m, pose)]


def ancien_quads(source, texture):
    """Le modele d'origine, tel quel, pour les comparaisons."""
    f = Fidele('ancien', source, texture)
    k = f.k
    tex = f.ancienne.astype(np.uint8)
    import geo
    return [(v, [(a * k, b * k) for a, b in uv], 0) for v, uv, c in geo.world_quads(f.m)], tex


# ---------------------------------------------------------------------- outils communs aux V2
def teinte(f, bone, i=0, face='north'):
    """Couleur moyenne d'une face d'un cube du modele d'origine (pour peindre les details dans SES couleurs)."""
    c = f.m.by_name[bone].cubes[i]
    (u, v), (w, h) = c.uv[face]
    k = f.k
    x0, x1 = sorted((u * k, (u + w) * k))
    y0, y1 = sorted((v * k, (v + h) * k))
    z = f.ancienne[int(y0):max(int(y0) + 1, int(y1)), int(x0):max(int(x0) + 1, int(x1))]
    z = z[z[..., 3] > 0]
    return tuple(int(a) for a in z[:, :3].mean(0)) if len(z) else (128, 128, 128)


def rouge(rgb, a):
    return (rgb[..., 0] > 110) & (rgb[..., 1] < 45) & (rgb[..., 2] < 60) & (rgb[..., 0] > 3 * rgb[..., 1])


def violet(rgb, a):
    return (rgb[..., 2] > 130) & (rgb[..., 0] > 90) & (rgb[..., 1] < 60)


def _vec(x):
    if isinstance(x, dict):
        x = x.get('vector', x.get('post', [0, 0, 0]))
        if isinstance(x, dict):
            x = x.get('vector', [0, 0, 0])
    return [float(a) if not isinstance(a, str) else 0.0 for a in x]


def _canal(ch, t):
    if isinstance(ch, list) or (isinstance(ch, dict) and 'vector' in ch):
        return _vec(ch)
    ks = sorted((float(k), _vec(v)) for k, v in ch.items())
    if t <= ks[0][0]:
        return ks[0][1]
    for (t0, a), (t1, b) in zip(ks, ks[1:]):
        if t0 <= t <= t1:
            q = (t - t0) / (t1 - t0) if t1 > t0 else 0
            return [a[i] + (b[i] - a[i]) * q for i in range(3)]
    return ks[-1][1]


def pose(anim, t):
    """Pose (pour les apercus) d'une animation GeckoLib, y compris celles du joueur (valeurs fixes, listes)."""
    out = {}
    for bone, ch in anim.get('bones', {}).items():
        r = _canal(ch['rotation'], t) if 'rotation' in ch else (0, 0, 0)
        p = _canal(ch['position'], t) if 'position' in ch else (0, 0, 0)
        out[bone] = (-r[0], -r[1], r[2], -p[0], p[1], p[2])
    return out


def cles(d):
    """{temps: (x, y, z)} -> piste GeckoLib (valeurs Bedrock telles quelles)."""
    if isinstance(d, tuple):
        d = {0: d}
    return {'%.2f' % t: {'vector': list(v), 'easing': 'easeInOutSine'} for t, v in sorted(d.items())}


def anim(longueur, boucle, os_):
    """os_ : {nom: {'rot': {t: v}, 'pos': {t: v}}} en valeurs Bedrock (comme dans Blockbench)."""
    a = {'animation_length': longueur, 'bones': {}}
    if boucle is True:
        a['loop'] = True
    elif boucle == 'hold':
        a['loop'] = 'hold_on_last_frame'
    for n, ch in os_.items():
        b = {}
        if 'rot' in ch:
            b['rotation'] = cles(ch['rot'])
        if 'pos' in ch:
            b['position'] = cles(ch['pos'])
        a['bones'][n] = b
    return a


def anims_du_joueur(nom):
    import json
    return json.load(open(os.path.join(commun.ASSETS, 'animations', nom + '.animation.json')))['animations']


def ecrire_anims(nom, A):
    import json
    with open(os.path.join(commun.ASSETS, 'animations', nom + '.animation.json'), 'w') as fh:
        json.dump({'format_version': '1.8.0', 'animations': A}, fh, indent=1)


def ajouter_racine(f, nom='racine', pivot=(0, 0, 0)):
    """Ajoute un os racine au-dessus des os de premier niveau (pour faire tomber tout le corps d'un bloc)."""
    hauts = [b for b in f.m.bones if not b.parent]
    r = f.m.bone(nom, None, list(pivot))
    f.m.bones.remove(r)
    f.m.bones.insert(0, r)
    for b in hauts:
        b.parent = nom
    return r


def boites(f):
    """Boite englobante (monde, au repos) de chaque os, cubes tournes compris : pour placer les ajouts."""
    import geo
    import collections
    bb = collections.defaultdict(list)
    for v, uv, c in geo.world_quads(f.m):
        for b in f.m.bones:
            if c in b.cubes:
                bb[b.name] += v
                break
    return {n: (np.array(p).min(0).round(1), np.array(p).max(0).round(1)) for n, p in bb.items()}


def cadre(f, nom, bone, cube=None, pivot=None, rotation=None):
    """Nouvel os enfant de `bone`, tourne comme `cube` (un cube tourne du modele d'origine) :
    on y place les ajouts dans le repere « a plat » de ce cube."""
    if cube is not None:
        pivot, rotation = cube.pivot or [0, 0, 0], cube.rotation or [0, 0, 0]
    return f.m.bone(nom, bone, list(pivot or [0, 0, 0]), list(rotation or [0, 0, 0]))
