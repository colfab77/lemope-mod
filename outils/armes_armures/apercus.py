"""Planches d'apercu des armes et armures actuelles du mod (rendu logiciel).

Lit directement :
- les armures : modeles Java (ModelRenderer) definis dans les fichiers item/*Item.java ;
- les armes : modeles JSON Blockbench (models/custom/*.json) ou icones 2D.

Usage : python3 outils/armes_armures/apercus.py <dossier_sortie>
"""
import json
import math
import os
import re
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'dragon_royal'))
from rendu import render, view_matrix  # noqa: E402

RACINE = os.path.abspath(os.path.join(ICI, '..', '..'))
ASSETS = os.path.join(RACINE, 'src/main/resources/assets/lemopemodv2')
ITEMS_JAVA = os.path.join(RACINE, 'src/main/java/net/mcreator/lemopemod/item')


def police(t):
    f = '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
    return ImageFont.truetype(f, t) if os.path.exists(f) else ImageFont.load_default()


def tex(chemin):
    return np.array(Image.open(chemin).convert('RGBA'))


def ressource(ref, dossier='textures'):
    ns, p = ref.split(':') if ':' in ref else ('minecraft', ref)
    return os.path.join(ASSETS, dossier, p)


# ---------------------------------------------------------------- matrices
def rx(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])


def ry(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])


def rz(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])


# ---------------------------------------------------------------- modeles Java
STANDARD = {'Head': (0, 0, 0), 'Body': (0, 0, 0), 'RightArm': (-5, 2, 0), 'LeftArm': (5, 2, 0),
            'RightLeg': (-1.9, 12, 0), 'LeftLeg': (1.9, 12, 0)}


def classe_java(src, nom):
    i = src.index('class %s ' % nom)
    j = src.find('public static class', i + 10)
    return src[i:j if j > 0 else len(src)]


def boite_mc(x1, y1, z1, w, h, d, u, v, infl, mirror, sx, sy):
    """Les 6 faces d'une boite ModelRenderer (espace modele MC, Y vers le bas), avec UV en pixels."""
    x2, y2, z2 = x1 + w, y1 + h, z1 + d
    x1, y1, z1, x2, y2, z2 = x1 - infl, y1 - infl, z1 - infl, x2 + infl, y2 + infl, z2 + infl
    if mirror:
        x1, x2 = x2, x1
    f4 = u; f5 = f4 + d; f6 = f5 + w; f7 = f6 + w; f8 = f6 + d; f9 = f8 + w
    f10 = v; f11 = f10 + d; f12 = f11 + h
    V = {0: (x1, y1, z1), 1: (x2, y1, z1), 2: (x2, y2, z1), 3: (x1, y2, z1),
         4: (x1, y1, z2), 5: (x2, y1, z2), 6: (x2, y2, z2), 7: (x1, y2, z2)}
    faces = [((5, 1, 2, 6), (f8, f6, f11, f12)), ((0, 4, 7, 3), (f5, f4, f11, f12)),
             ((5, 4, 0, 1), (f6, f5, f10, f11)), ((2, 3, 7, 6), (f7, f6, f11, f10)),
             ((1, 0, 3, 2), (f6, f5, f11, f12)), ((4, 5, 6, 7), (f9, f8, f11, f12))]
    out = []
    for idx, (ua, ub, va, vb) in faces:
        uv = [(ua, va), (ub, va), (ub, vb), (ua, vb)]
        uv = [(a * sx, b * sy) for a, b in uv]
        out.append(([V[k] for k in idx], uv))
    return out


def modele_java(src, nom_classe, racines, tid, img_size):
    """Quads (espace monde de rendu) des parties `racines` d'un modele Java."""
    c = classe_java(src, nom_classe)
    tw = float(re.search(r'textureWidth = (\d+)', c).group(1))
    th = float(re.search(r'textureHeight = (\d+)', c).group(1))
    sx, sy = img_size[0] / tw, img_size[1] / th
    piv, rot, enfants, boites = {}, {}, {}, {}
    for n, x, y, z in re.findall(r'(\w+)\.setRotationPoint\(([-\d.E]+)F, ([-\d.E]+)F, ([-\d.E]+)F\)', c):
        piv[n] = (float(x), float(y), float(z))
    for p, e in re.findall(r'(\w+)\.addChild\((\w+)\)', c):
        enfants.setdefault(p, []).append(e)
    for n, a, b, d in re.findall(r'setRotationAngle\((\w+), ([-\d.E]+)F, ([-\d.E]+)F, ([-\d.E]+)F\)', c):
        rot[n] = (float(a), float(b), float(d))
    for n, u, v, args in re.findall(r'(\w+)\.setTextureOffset\((\d+), (\d+)\)\.addBox\(([^)]*)\)', c):
        a = [t.strip().rstrip('F') for t in args.split(',')]
        boites.setdefault(n, []).append((int(u), int(v), [float(t) for t in a[:7]], a[7] == 'true' if len(a) > 7 else False))
    quads = []

    def visite(n, M, T, racine=False):
        p = np.array(STANDARD.get(racine, piv.get(n, (0, 0, 0))) if racine else piv.get(n, (0, 0, 0)), float)
        a = (0, 0, 0) if racine else rot.get(n, (0, 0, 0))
        T2 = T + M @ p
        M2 = M @ rz(a[2]) @ ry(a[1]) @ rx(a[0])
        for u, v, (x, y, z, w, h, d, infl), mir in boites.get(n, []):
            for verts, uv in boite_mc(x, y, z, w, h, d, u, v, infl, mir, sx, sy):
                W = [T2 + M2 @ np.array(q, float) for q in verts]
                quads.append(([(-q[0], 24 - q[1], q[2]) for q in W], uv, tid))
        for e in enfants.get(n, []):
            visite(e, M2, T2)

    for r in racines:
        cle = r.replace('armor', '')
        n = r
        visite(n, np.eye(3), np.zeros(3), racine=cle if cle in STANDARD else False)
    return quads


def mannequin(tid):
    """Corps neutre (gris) sous l'armure, legerement plus petit."""
    parts = {'Head': (-4, -8, -4, 8, 8, 8), 'Body': (-4, 0, -2, 8, 12, 4), 'RightArm': (-3, -2, -2, 4, 12, 4),
             'LeftArm': (-1, -2, -2, 4, 12, 4), 'RightLeg': (-2, 0, -2, 4, 12, 4), 'LeftLeg': (-2, 0, -2, 4, 12, 4)}
    q = []
    for n, (x, y, z, w, h, d) in parts.items():
        px, py, pz = STANDARD[n]
        for verts, uv in boite_mc(x, y, z, w, h, d, 0, 0, -0.05, False, 0, 0):
            q.append(([(-(px + a), 24 - (py + b), pz + c) for a, b, c in verts], [(0, 0)] * 4, tid))
    return q


# ---------------------------------------------------------------- modeles JSON
DIRS = {
    'north': lambda a, b: [(b[0], b[1], a[2]), (a[0], b[1], a[2]), (a[0], a[1], a[2]), (b[0], a[1], a[2])],
    'south': lambda a, b: [(a[0], b[1], b[2]), (b[0], b[1], b[2]), (b[0], a[1], b[2]), (a[0], a[1], b[2])],
    'west': lambda a, b: [(a[0], b[1], a[2]), (a[0], b[1], b[2]), (a[0], a[1], b[2]), (a[0], a[1], a[2])],
    'east': lambda a, b: [(b[0], b[1], b[2]), (b[0], b[1], a[2]), (b[0], a[1], a[2]), (b[0], a[1], b[2])],
    'up': lambda a, b: [(a[0], b[1], a[2]), (b[0], b[1], a[2]), (b[0], b[1], b[2]), (a[0], b[1], b[2])],
    'down': lambda a, b: [(a[0], a[1], b[2]), (b[0], a[1], b[2]), (b[0], a[1], a[2]), (a[0], a[1], a[2])],
}


def charger_json(ref):
    d = json.load(open(ressource(ref + '.json', 'models')))
    return d


def modele_json(ref_item, image=None):
    """Renvoie (quads, textures) pour un modele d'item JSON (suit le parent custom)."""
    d = charger_json(ref_item)
    textures = dict(d.get('textures', {}))
    elements = d.get('elements')
    tsize = d.get('texture_size')
    p = d.get('parent', '')
    while elements is None and p.startswith('lemopemodv2:'):
        dp = charger_json(p)
        for k, v in dp.get('textures', {}).items():
            textures.setdefault(k, v)
        elements = dp.get('elements')
        tsize = tsize or dp.get('texture_size')
        p = dp.get('parent', '')
    if elements is None:
        return None, textures
    cles = sorted(textures)
    imgs = []
    for k in cles:
        ch = ressource(textures[k].split(':')[-1] + '.png') if ':' in textures[k] else ressource(textures[k] + '.png')
        ch = os.path.join(ASSETS, 'textures', textures[k].split(':')[-1] + '.png')
        if image is not None:
            imgs.append(np.array(image.convert('RGBA')))
        else:
            imgs.append(tex(ch) if os.path.exists(ch) else np.full((16, 16, 4), 255, np.uint8))
    quads = []
    for e in elements:
        a, b = e['from'], e['to']
        R = np.eye(3)
        o = np.zeros(3)
        if 'rotation' in e:
            r = e['rotation']
            ang = math.radians(r['angle'])
            R = {'x': rx, 'y': ry, 'z': rz}[r['axis']](ang)
            o = np.array(r['origin'], float)
        for nom, f in e.get('faces', {}).items():
            t = f.get('texture', '#0').lstrip('#')
            while t in textures and textures[t].startswith('#'):
                t = textures[t].lstrip('#')
            tid = cles.index(t) if t in cles else 0
            img = imgs[tid]
            uv = f.get('uv')
            if uv is None:
                uv = [0, 0, 16, 16]
            # les UV des modeles JSON sont toujours dans l'espace 0-16
            sw = img.shape[1] / 16.0
            sh = img.shape[0] / 16.0
            u1, v1, u2, v2 = uv[0] * sw, uv[1] * sh, uv[2] * sw, uv[3] * sh
            UV = [(u1, v1), (u2, v1), (u2, v2), (u1, v2)]
            k = (f.get('rotation', 0) // 90) % 4
            UV = UV[-k:] + UV[:-k] if k else UV
            verts = [R @ (np.array(q, float) - o) + o for q in DIRS[nom](a, b)]
            # l'espace JSON a Y vers le haut ; on retourne X pour la convention du moteur
            quads.append(([(-q[0], q[1], q[2]) for q in verts], UV, tid))
    return quads, imgs


def icone_plate(chemin, epaisseur=1.0):
    """Item 2D extrude (comme Minecraft) : quads avant/arriere + bords simples."""
    img = tex(chemin)
    h, w = img.shape[:2]
    s = 16.0 / w
    q = []
    z0, z1 = 7.5, 8.5
    q.append(([(16, 16, z0), (0, 16, z0), (0, 0, z0), (16, 0, z0)], [(0, 0), (w, 0), (w, h), (0, h)], 0))
    q.append(([(0, 16, z1), (16, 16, z1), (16, 0, z1), (0, 0, z1)], [(w, 0), (0, 0), (0, h), (w, h)], 0))
    for y in range(h):
        for x in range(w):
            if img[y, x, 3] < 25:
                continue
            X0, X1 = 16 - x * s, 16 - (x + 1) * s
            Y0, Y1 = 16 - y * s, 16 - (y + 1) * s
            uv = [(x + .5, y + .5)] * 4
            if x == 0 or img[y, x - 1, 3] < 25:
                q.append(([(X0, Y0, z0), (X0, Y0, z1), (X0, Y1, z1), (X0, Y1, z0)], uv, 0))
            if x == w - 1 or img[y, x + 1, 3] < 25:
                q.append(([(X1, Y0, z0), (X1, Y0, z1), (X1, Y1, z1), (X1, Y1, z0)], uv, 0))
            if y == 0 or img[y - 1, x, 3] < 25:
                q.append(([(X0, Y0, z0), (X1, Y0, z0), (X1, Y0, z1), (X0, Y0, z1)], uv, 0))
            if y == h - 1 or img[y + 1, x, 3] < 25:
                q.append(([(X0, Y1, z0), (X1, Y1, z0), (X1, Y1, z1), (X0, Y1, z1)], uv, 0))
    return q, [img]


# ---------------------------------------------------------------- planches
FOND = None


def vignette_texture(img, taille):
    im = Image.fromarray(img)
    fond = Image.new('RGBA', im.size, (60, 56, 70, 255))
    case = 4
    d = ImageDraw.Draw(fond)
    for y in range(0, im.size[1], case):
        for x in range(0, im.size[0], case):
            if (x // case + y // case) % 2:
                d.rectangle([x, y, x + case - 1, y + case - 1], fill=(44, 40, 52, 255))
    fond.alpha_composite(im)
    r = min(taille[0] / im.size[0], taille[1] / im.size[1])
    return fond.resize((max(1, int(im.size[0] * r)), max(1, int(im.size[1] * r))), Image.NEAREST).convert('RGB')


def fond_clair(w, h, ss=2):
    yy = np.linspace(0, 1, h * ss)[:, None, None]
    c = np.array([92, 88, 104]) * (1 - yy) + np.array([52, 50, 60]) * yy
    return np.repeat(c, w * ss, 1)


def meilleure_vue(quads):
    P = np.array([v for q in quads for v in q[0]], float)
    best, vue = -1, (0, 0)
    for yaw in range(-90, 91, 15):
        for pitch in range(-90, 91, 15):
            C = P @ view_matrix(yaw, pitch).T
            ext = C.max(0) - C.min(0)
            aire = ext[0] * ext[1] / (1e-3 + ext[2])
            if aire > best:
                best, vue = aire, (yaw, pitch)
    return vue


def carte_arme(nom, sous_titre, quads, imgs, icone=None):
    W, H = 640, 420
    out = Image.new('RGB', (W, H), (18, 16, 24))
    vue = meilleure_vue(quads)
    a, _ = render(quads, imgs, (300, 360), vue[0], vue[1], bg=fond_clair(300, 360))
    b, _ = render(quads, imgs, (200, 360), vue[0] + 40, vue[1] + 15, bg=fond_clair(200, 360))
    out.paste(a, (0, 54))
    out.paste(b, (300, 54))
    t = vignette_texture(imgs[0], (136, 360))
    out.paste(t, (W - t.size[0] - 2, 54))
    d = ImageDraw.Draw(out)
    d.text((10, 6), nom, fill=(255, 220, 160), font=police(22))
    d.text((10, 32), sous_titre, fill=(190, 180, 200), font=police(13))
    return out


def carte_armure(nom, sous_titre, quads, imgs):
    W, H = 900, 470
    out = Image.new('RGB', (W, H), (18, 16, 24))
    allv = np.array([v for q in quads for v in q[0]], float)
    for k, yaw in enumerate((0, 35, 180)):
        im, _ = render(quads, imgs, (250, 400), yaw, 8, bg=fond_clair(250, 400))
        out.paste(im, (k * 250, 54))
    x = 750
    y = 54
    for img in imgs[:-1]:
        t = vignette_texture(img, (140, 130))
        out.paste(t, (x, y))
        y += t.size[1] + 6
    d = ImageDraw.Draw(out)
    d.text((10, 6), nom, fill=(255, 220, 160), font=police(24))
    d.text((10, 34), sous_titre, fill=(190, 180, 200), font=police(13))
    return out


def grille(cartes, colonnes, titre):
    w, h = cartes[0].size
    lignes = (len(cartes) + colonnes - 1) // colonnes
    out = Image.new('RGB', (w * colonnes, 60 + h * lignes), (10, 9, 14))
    d = ImageDraw.Draw(out)
    d.text((14, 12), titre, fill=(240, 200, 120), font=police(30))
    for i, c in enumerate(cartes):
        out.paste(c.resize((w, h)), ((i % colonnes) * w, 60 + (i // colonnes) * h))
    return out


# ---------------------------------------------------------------- donnees
ARMES = [
    # (registre, nom en jeu, degats, obtention)
    ('epeesqueletique', 'Épée Squelettique', 4, 'butin Reine / Géant'),
    ('epeesquelettique_4', 'Charognarde', 8, 'butin Reine / Géant / Empereur'),
    ('epeequeletique_2', "Épée de l'Au-delà", 11.5, 'commerce Empereur, sort'),
    ('epeesqueletiquelegendaire', 'La Reine des Os', 13.5, 'commerce Empereur'),
    ('hachesquelettique', 'Hache Mortuaire', 8, 'commerce Empereur'),
    ('lancesquelettique', 'Galop macabre', 7, 'butin Chevalier squelettique'),
    ('lamedoublefauxnecromancie', 'Les Jumelles Trancheuses', 10, 'commerce Empereur'),
    ('batonnecromancien_1', 'Bâton Nécromancien', 2, 'recette'),
    ('sombredestinee', 'Sombre Destinée', 15.5, 'aucune (créatif)'),
    ('epeeargenteternel', 'Épée Argent éternel', 15.5, 'aucune (créatif)'),
    ('lame_oricron', 'Lame Oricron', 18, 'aucune (créatif)'),
    ('lanceoricron', 'Lance Oricron', 18, 'aucune (créatif)'),
    ('fauchard', 'Fauchard', 2.5, 'aucune (créatif)'),
    ('knightsworddroned', 'Épée de chevalier', 3.5, 'aucune (créatif)'),
    ('knighthammerdroned', 'Marteau de combat', 5, 'aucune (créatif)'),
    ('daguetortue', 'Dague des Tortues', 0, 'commerce Tortues'),
    ('givrelithethinks_sword', 'Épée de Givrelithe', 7, 'recette'),
    ('givrelithethinks_axe', 'Hache de Givrelithe', 4, 'recette'),
    ('batondragon', 'Bâton du Dompteur', '-', 'recette'),
    ('batonpapillonnier', 'Bâton du Papillonnier', '-', 'recette'),
    ('batonpapillon', 'Bâton papillon', '-', 'butin Papillon géant'),
    ('adminweapon', 'Arme admin', 99997, 'aucune (test)'),
]

ARMURES = [
    # (fichier Java, nom, protection totale, obtention)
    ('ArmuresquelettiquedebaseItem', 'Armure squelettique de base', 18, 'commerce Empereur'),
    ('ArmuresqueletteItem', 'Armure squelettique', 24, 'butin Géant squelette'),
    ('ArmureguerriernecomancienItem', 'Armure de guerrier nécromancien', 32, 'butin Reine / Empereur'),
    ('ArmureroidessqueletteItem', 'Armure du roi des squelettes', 47, 'butin Empereur'),
    ('RobenecromancienItem', 'Robe de nécromancien', 23, 'commerce Empereur'),
    ('TetedragonsquellettecasqueItem', 'Casque tête de dragon squelette', 2, 'butin dragons squelettes / recette'),
    ('ArmureOricronItem', 'Armure Oricron (casque 1)', 47, 'aucune (créatif)'),
    ('ArmureOricron2Item', 'Armure Oricron (casque 2)', 47, 'aucune (créatif)'),
    ('GivrelithearmureArmorItem', 'Armure de Givrelithe', 18, 'recette'),
    ('ArmurepapillonItem', 'Armure papillon', 18, 'butin Papillon géant'),
    ('ChapeaudepailleItem', 'Chapeau de paille', 2, 'recette'),
    ('ChapeaudecocoItem', 'Chapeau de coco', 2, 'recette'),
    ('ChapeaudeortieItem', "Chapeau d'ortie", 2, 'recette'),
]


def armure(fichier, dossier_tex=None):
    src = open(os.path.join(ITEMS_JAVA, fichier + '.java')).read()
    blocs = re.split(r'getArmorModel\(', src)[1:]
    imgs, quads = [], []
    for bloc in blocs:
        bloc = bloc[:bloc.find('setRegistryName')]
        slot = re.search(r'setRegistryName|\}', bloc)
        tx = re.search(r'"lemopemodv2:(textures/[^"]+)"', bloc).group(1)
        chem = os.path.join(ASSETS, tx)
        if dossier_tex and os.path.exists(os.path.join(dossier_tex, os.path.basename(tx))):
            chem = os.path.join(dossier_tex, os.path.basename(tx))
        img = tex(chem)
        if not any(np.array_equal(img, i) for i in imgs):
            imgs.append(img)
        tid = next(k for k, i in enumerate(imgs) if np.array_equal(img, i))
        parts = re.findall(r'armorModel\.biped\w+ = new (Model\w+)\(\)\.(\w+);', bloc)
        par_modele = {}
        for m, p in parts:
            par_modele.setdefault(m, []).append(p)
        for m, ps in par_modele.items():
            quads += modele_java(src, m, ps, tid, (img.shape[1], img.shape[0]))
    gris = np.full((4, 4, 4), [70, 66, 78, 255], np.uint8)
    imgs.append(gris)
    quads += mannequin(len(imgs) - 1)
    return quads, imgs


def armure_vanilla(layer1):
    """Casque en armure 'classique' (texture layer_1, boite de tete gonflee de 1)."""
    img = tex(layer1)
    sx, sy = img.shape[1] / 64, img.shape[0] / 32
    q = []
    for verts, uv in boite_mc(-4, -8, -4, 8, 8, 8, 0, 0, 1.0, False, sx, sy):
        q.append(([(-a, 24 - b, c) for a, b, c in verts], uv, 0))
    gris = np.full((4, 4, 4), [70, 66, 78, 255], np.uint8)
    return q + mannequin(1), [img, gris]


def main(sortie):
    os.makedirs(sortie, exist_ok=True)
    cartes = []
    for reg, nom, dmg, obt in ARMES:
        q, imgs = modele_json('item/' + reg)
        if q is None:
            ch = os.path.join(ASSETS, 'textures', imgs['layer0'].split(':')[-1] + '.png')
            q, imgs = icone_plate(ch)
        sous = 'dégâts %s  ·  %s' % (dmg, obt)
        c = carte_arme(nom, sous, q, imgs)
        c.save(os.path.join(sortie, 'arme_%s.png' % reg))
        cartes.append(c)
    for i in range(0, len(cartes), 12):
        grille(cartes[i:i + 12], 4, 'Armes actuelles (%d/%d)' % (i // 12 + 1, (len(cartes) + 11) // 12)).save(
            os.path.join(sortie, 'planche_armes_%d.png' % (i // 12 + 1)))
    cartes = []
    for fichier, nom, prot, obt in ARMURES:
        q, imgs = armure(fichier)
        c = carte_armure(nom, 'protection totale %s  ·  %s' % (prot, obt), q, imgs)
        c.save(os.path.join(sortie, 'armure_%s.png' % fichier.replace('Item', '').lower()))
        cartes.append(c)
    q, imgs = armure_vanilla(os.path.join(ASSETS, 'textures/models/armor/casque_laine_verdoyante_layer_1.png'))
    c = carte_armure('Casque de laine verdoyante', 'protection 2  ·  recette', q, imgs)
    c.save(os.path.join(sortie, 'armure_casquelaineverdoyante.png'))
    cartes.append(c)
    for i in range(0, len(cartes), 6):
        grille(cartes[i:i + 6], 2, 'Armures actuelles (%d/%d)' % (i // 6 + 1, (len(cartes) + 5) // 6)).save(
            os.path.join(sortie, 'planche_armures_%d.png' % (i // 6 + 1)))


if __name__ == '__main__':
    main(sys.argv[1] if len(sys.argv) > 1 else '/tmp/armes_armures')
