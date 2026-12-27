"""Blocs des peuples, a partir des textures dessinees par le proprietaire (20 decembre 2026).

34 textures 16x16 (elfes d'Argentfeuille, nains, rats, nids de dragons, Orient, Grand Nord, fennecs) deviennent des
blocs, avec leurs variantes : escaliers, dalles, murets, barrieres et portillons, tapis, panneaux.
Ce script ecrit tout : textures, modeles, etats de bloc, butins, recettes, etiquettes, noms, et la liste Java
`deco/ListeBlocsPeuples.java` lue par `deco/BlocsPeuples.java`.

    python3 outils/blocs_peuples/fabriquer.py   (depuis la racine)

Les blocs du cercle eveille des elfes (pierre_sylve, bois_sylve, portail_sylve) reprennent aussi ces dessins :
c'est outils/elfes/seves.py qui les ecrit, en lisant tuiles.py.
"""
import colorsys
import json
import math
import os
import random
import sys

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from tuiles import tuile, part_de_blanc  # noqa: E402

A = 'src/main/resources/assets/lemopemodv2/'
D = 'src/main/resources/data/lemopemodv2/'
M = 'src/main/resources/data/minecraft/'
J = 'src/main/java/net/mcreator/lemopemod/deco/'
MOD = 'lemopemodv2:'


def ecrire(chemin, obj):
    os.makedirs(os.path.dirname(chemin), exist_ok=True)
    with open(chemin, 'w', encoding='utf-8') as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write('\n')


# ----------------------------------------------------------------------------- la liste des blocs
# id, forme, matiere, theme, lumiere, variantes, textures, nom, complement (pour nommer les variantes)
# formes : cube, buche (cote + dessus), feuilles, paille (amortit les chutes)
# variantes : esc (escalier), dalle, muret, barriere (+ portillon), tapis, vitre (panneau fin)
BLOCS = [
    # --- Elfes, foret d'Argentfeuille
    ('buche_argentfeuille', 'buche', 'bois', 'elfes', 0, [], ('tronc_argentfeuille', 'tronc_argentfeuille_dessus'), "Bûche d'argentfeuille", None),
    ('bois_argentfeuille', 'buche', 'bois', 'elfes', 0, [], ('tronc_argentfeuille', 'tronc_argentfeuille'), "Bois d'argentfeuille", None),
    ('planches_argentfeuille', 'cube', 'bois', 'elfes', 0, ['esc', 'dalle', 'barriere'], 'planches_argentfeuille', "Planches d'argentfeuille", "en argentfeuille"),
    ('feuilles_argentfeuille', 'feuilles', 'feuilles', 'elfes', 0, [], 'feuilles_argentfeuille', "Feuilles d'argentfeuille", None),
    # --- Nains, la grande montagne
    ('brique_forteresse_naine', 'cube', 'pierre', 'nains', 0, ['esc', 'dalle', 'muret'], 'brique_forteresse_naine', "Briques de forteresse naine", "en briques naines"),
    ('pierre_runique_gravee', 'cube', 'pierre', 'nains', 7, [], 'pierre_runique_gravee', "Pierre runique gravée", None),
    ('buche_pin_de_fer', 'buche', 'bois_dur', 'nains', 0, [], ('tronc_pin_de_fer', 'pin_de_fer_dessus'), "Bûche de pin de fer", None),
    ('bois_pin_de_fer', 'buche', 'bois_dur', 'nains', 0, [], ('tronc_pin_de_fer', 'tronc_pin_de_fer'), "Bois de pin de fer", None),
    ('planches_pin_de_fer', 'cube', 'bois_dur', 'nains', 0, ['esc', 'dalle', 'barriere'], 'planches_pin_de_fer', "Planches de pin de fer", "en pin de fer"),
    ('dalle_de_forge', 'cube', 'pierre', 'nains', 6, ['esc', 'dalle'], 'dalle_de_forge', "Dalle de forge", "de forge"),
    ('grille_rivets', 'cube', 'metal', 'nains', 0, ['dalle'], 'grille_rivets', "Plaque de fer rivetée", "en fer riveté"),
    # --- Rats, Terres de Secheresse
    ('terre_craquelee_rouge', 'cube', 'terre', 'rats', 0, ['dalle'], 'terre_craquelee_rouge', "Terre craquelée rouge", "de terre craquelée"),
    ('planches_recup', 'cube', 'bois', 'rats', 0, ['esc', 'dalle', 'barriere'], 'planches_recup', "Planches de récup", "en planches de récup"),
    ('tole_rouillee', 'cube', 'metal', 'rats', 0, ['esc', 'dalle'], 'tole_rouillee', "Tôle rouillée", "en tôle rouillée"),
    ('caisse_poudre', 'cube', 'bois', 'rats', 0, [], 'caisse_poudre', "Caisse de poudre", None),
    # --- Dragons, nids et repaires
    ('ecailles_dragon', 'cube', 'ecailles', 'dragons', 0, ['esc', 'dalle'], 'ecailles_dragon', "Écailles de dragon", "en écailles de dragon"),
    ('ecailles_dragon_feu', 'cube', 'ecailles', 'dragons', 0, ['esc', 'dalle'], 'ecailles_dragon_feu', "Écailles de dragon de feu", "en écailles de feu"),
    ('ecailles_dragon_glace', 'cube', 'ecailles', 'dragons', 0, ['esc', 'dalle'], 'ecailles_dragon_glace', "Écailles de dragon de glace", "en écailles de glace"),
    ('ecailles_dragon_eau', 'cube', 'ecailles', 'dragons', 0, ['esc', 'dalle'], 'ecailles_dragon_eau', "Écailles de dragon d'eau", "en écailles d'eau"),
    ('ecailles_dragon_acier', 'cube', 'ecailles', 'dragons', 0, ['esc', 'dalle'], 'ecailles_dragon_acier', "Écailles de dragon d'acier", "en écailles d'acier"),
    ('roche_de_nid', 'cube', 'pierre', 'dragons', 0, ['esc', 'dalle', 'muret'], 'roche_de_nid', "Roche de nid", "en roche de nid"),
    ('os_geant', 'buche', 'os', 'dragons', 0, [], ('os_geant', 'os_geant_dessus'), "Os géant", None),
    ('paille_de_nid', 'paille', 'paille', 'dragons', 0, [], 'paille_de_nid', "Paille de nid", None),
    # --- Orient
    ('bambou_geant', 'buche', 'bambou', 'orient', 0, [], ('bambou_geant', 'bambou_geant_dessus'), "Bambou géant", None),
    ('planches_bambou', 'cube', 'bambou', 'orient', 0, ['esc', 'dalle', 'barriere'], 'planches_bambou', "Planches de bambou", "en bambou"),
    ('tuile_toit', 'cube', 'pierre', 'orient', 0, ['esc', 'dalle'], 'tuile_toit', "Tuiles de temple", "en tuiles de temple"),
    ('papier_shoji', 'cube', 'papier', 'orient', 0, ['vitre'], 'papier_shoji', "Paroi shoji", "shoji"),
    ('gravier_ratisse', 'cube', 'gravier', 'orient', 0, ['dalle'], 'gravier_ratisse', "Gravier ratissé", "de gravier ratissé"),
    # --- Grand Nord
    ('glace_ancienne', 'cube', 'glace', 'nord', 0, ['esc', 'dalle'], 'glace_ancienne', "Glace ancienne", "en glace ancienne"),
    ('brique_de_neige', 'cube', 'neige', 'nord', 0, ['esc', 'dalle', 'muret'], 'brique_de_neige', "Briques de neige", "en briques de neige"),
    ('buche_sapin_neige', 'buche', 'bois', 'nord', 0, [], ('tronc_sapin_neige', 'sapin_neige_dessus'), "Bûche de sapin enneigé", None),
    ('bois_sapin_neige', 'buche', 'bois', 'nord', 0, [], ('tronc_sapin_neige', 'tronc_sapin_neige'), "Bois de sapin enneigé", None),
    ('fourrure_yeti', 'cube', 'laine', 'nord', 0, ['tapis'], 'fourrure_yeti', "Fourrure de yéti", "en fourrure de yéti"),
    # --- Desert des fennecs
    ('gres_dunes_taille', 'cube', 'pierre', 'fennecs', 0, ['esc', 'dalle', 'muret'], 'gres_dunes_taille', "Grès des dunes taillé", "en grès des dunes"),
    ('toile_tente_fennec', 'cube', 'laine', 'fennecs', 0, ['esc', 'dalle', 'tapis'], 'toile_tente_fennec', "Toile de tente fennec", "en toile fennec"),
    ('tapis_fennec', 'cube', 'laine', 'fennecs', 0, ['tapis'], 'tapis_fennec', "Bloc de tapis fennec", "fennec"),
]
VARIANTES = {  # suffixe de l'id, debut du nom
    'esc': ('_escalier', 'Escalier'), 'dalle': ('_dalle', 'Dalle'), 'muret': ('_muret', 'Muret'),
    'barriere': ('_barriere', 'Barrière'), 'portillon': ('_portillon', 'Portillon'),
    'tapis': ('_tapis', 'Tapis'), 'vitre': ('_vitre', 'Panneau'),
}
TOURNES = set()   # blocs poses dans 4 orientations au hasard (outils/blocs_biomes)
PREFIXE = 'peuples_'   # debut du nom des fichiers de recettes
NOMS_SPECIAUX = {'dalle_de_forge_dalle': 'Demi-dalle de forge'}
BOIS = ('bois', 'bois_dur', 'bambou')
TAILLEUR = ('pierre', 'ecailles', 'neige', 'glace')   # variantes aussi au tailleur de pierre


def variantes(b):
    out = []
    for v in b[5]:
        out.append(v)
        if v == 'barriere':
            out.append('portillon')
    return out


def vid(b, v):
    return b[0] + VARIANTES[v][0]


def vnom(b, v):
    i = vid(b, v)
    return NOMS_SPECIAUX.get(i, VARIANTES[v][1] + ' ' + b[8])


# ----------------------------------------------------------------------------- textures
def lum(c):
    return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]


def recolorer(im, sombre, clair, contraste=1.0):
    """Garde le dessin (la lumiere de chaque pixel) et change la couleur : degrade de `sombre` a `clair`."""
    a = np.asarray(im).astype(float)
    l = a[..., 0] * 0.299 + a[..., 1] * 0.587 + a[..., 2] * 0.114
    t = (l - l.min()) / max(1.0, l.max() - l.min())
    t = np.clip((t - 0.5) * contraste + 0.5, 0, 1)
    out = np.zeros_like(a)
    for k in range(3):
        out[..., k] = sombre[k] + (clair[k] - sombre[k]) * t
    out[..., 3] = a[..., 3]
    return Image.fromarray(out.astype('uint8'), 'RGBA')


ECAILLES = {  # sombre, clair
    'feu': ((70, 14, 8), (255, 168, 60)),
    'glace': ((40, 70, 112), (226, 246, 255)),
    'eau': ((10, 40, 66), (96, 206, 200)),
    'acier': ((38, 42, 52), (200, 208, 218)),
}


def moyenne(im, zone=None):
    a = np.asarray(im).reshape(-1, 4)[:, :3].astype(float)
    return tuple(int(v) for v in a.mean(0))


def melange(c1, c2, t):
    return tuple(int(c1[k] + (c2[k] - c1[k]) * t) for k in range(3))


def dessus_tronc(cote, coeur, cerne, rnd, neige=False):
    """Dessus d'une buche : bord en ecorce (pris sur le cote), cernes en carres arrondis, coeur au centre."""
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5)) * 0.7 + math.hypot(x - 7.5, y - 7.5) * 0.3
            if x in (0, 15) or y in (0, 15):
                c = cote.getpixel((x, (y * 5) % 16))[:3]
                if neige and rnd.random() < 0.45:
                    c = (232, 240, 248)
            else:
                t = 0.5 + 0.5 * math.cos(d * 2.1)
                c = melange(coeur, cerne, t * 0.8)
                if d < 1.4:
                    c = melange(cerne, (0, 0, 0), 0.15)
            j = rnd.randint(-5, 5)
            im.putpixel((x, y), tuple(max(0, min(255, v + j)) for v in c) + (255,))
    return im


def dessus_os(rnd):
    """Coupe d'un os geant : ivoire, moelle plus sombre au centre (comme le bloc d'os)."""
    ivoire, ombre, moelle = (232, 224, 200), (190, 178, 150), (168, 142, 112)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if x in (0, 15) or y in (0, 15):
                c = ombre
            elif d < 2.6:
                c = moelle
            elif d < 3.6:
                c = ombre
            else:
                c = ivoire
            j = rnd.randint(-6, 6)
            im.putpixel((x, y), tuple(max(0, min(255, v + j)) for v in c) + (255,))
    return im


def dessus_bambou(cote, rnd):
    """Bout d'une tige de bambou geant : anneau vert (pris sur le cote), paroi claire, creux sombre."""
    vert = moyenne(cote)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d > 7.2:
                c = melange(vert, (0, 0, 0), 0.35)
            elif d > 6.0:
                c = vert
            elif d > 4.4:
                c = (206, 200, 140)
            else:
                c = (92, 98, 50)
            j = rnd.randint(-5, 5)
            im.putpixel((x, y), tuple(max(0, min(255, v + j)) for v in c) + (255,))
    return im


def feuilles(im):
    """Le blanc de la planche = les trous entre les feuilles (transparents, comme les feuilles du jeu)."""
    trous = part_de_blanc('feuilles_argentfeuille')
    out = im.copy()
    for y in range(16):
        for x in range(16):
            if trous.getpixel((x, y)) > 110:
                out.putpixel((x, y), (0, 0, 0, 0))
    return out


def palette(im):
    """Sombre, moyen, clair : pris dans le dessin (10e, 50e et 90e centiles de lumiere)."""
    a = np.asarray(im).reshape(-1, 4)[:, :3].astype(float)
    o = a[np.argsort(a @ np.array([0.299, 0.587, 0.114]))]
    return [tuple(int(v) for v in o[int(len(o) * q)]) for q in (0.08, 0.5, 0.92)]


def tuiles_toit(dessin, rnd):
    """Tuiles rondes de temple : le dessin a 16 pixels perd ses arrondis, on les redessine avec ses couleurs.
    Deux tuiles de 8 pixels par rang, decalees d'un rang a l'autre, bord du bas sombre, reflet en haut."""
    sombre, moyen, clair = palette(dessin)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            r, ly = y // 4, y % 4
            lx = (x + 4 * (r % 2)) % 8
            if (ly == 3 and 1 <= lx <= 6) or (ly == 2 and lx in (0, 7)) or (ly == 3 and lx in (0, 7)):
                c = sombre
            elif ly == 0 and 2 <= lx <= 5:
                c = clair
            elif ly == 1 and lx in (1, 2):
                c = melange(moyen, clair, 0.5)
            else:
                c = melange(moyen, sombre, 0.15 * ly)
            j = rnd.randint(-4, 4)
            im.putpixel((x, y), tuple(max(0, min(255, v + j)) for v in c) + (255,))
    return im


def ecailles(dessin, rnd):
    """Ecailles en eventail, qui se recouvrent : 2 ecailles de 8 pixels par rang, rangs tous les 4 pixels et decales.
    Chaque ecaille a un bord sombre arrondi en bas, un liseré clair juste au-dessus et une arete au milieu.
    (Le dessin reduit a 16 pixels devenait un damier : on le redessine avec ses couleurs.)"""
    sombre, moyen, clair = palette(dessin)
    grille = [[None] * 16 for _ in range(48)]   # 3 hauteurs de bloc, on garde celle du milieu (raccord parfait)
    # du bas vers le haut : l'ecaille du dessus recouvre celle du dessous
    for r in range(11, -1, -1):
        for k in range(2):
            cx = k * 8 + 4 * (r % 2) + 3.5
            haut = r * 4
            for dy in range(8):
                for dx in range(-4, 4):
                    u = (dx + 0.5) / 4.0          # -1..1
                    bas = 4 + 3.6 * math.sqrt(max(0.0, 1 - u * u))   # bord arrondi
                    if dy > bas:
                        continue
                    if dy > bas - 1:
                        c = sombre
                    elif dy > bas - 2:
                        c = melange(moyen, clair, 0.7)
                    elif abs(u) < 0.2:
                        c = melange(moyen, clair, 0.3)
                    else:
                        c = melange(moyen, sombre, 0.25 * (1 - dy / 8.0))
                    if haut + dy < 48:
                        grille[haut + dy][int(cx + dx + 0.5) % 16] = c
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            c = grille[16 + y][x] or moyen
            j = rnd.randint(-4, 4)
            im.putpixel((x, y), tuple(max(0, min(255, v + j)) for v in c) + (255,))
    return im


def shoji(dessin, rnd):
    """Papier tendu sur une grille de bois fin, 4 carreaux par cote (reduit, le dessin perdait ses barreaux)."""
    sombre, moyen, clair = palette(dessin)
    bois = sombre
    papier = melange(clair, (255, 248, 232), 0.3)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            if x % 4 == 0 or y % 4 == 0:
                c = melange(bois, (0, 0, 0), 0.12) if (x == 0 or y == 0) else bois
            else:
                c = papier if (x % 4, y % 4) != (3, 3) else melange(papier, bois, 0.12)
            j = rnd.randint(-3, 3)
            im.putpixel((x, y), tuple(max(0, min(255, v + j)) for v in c) + (255,))
    return im


def gravier_ratisse(dessin, rnd):
    """Jardin zen : lignes ratissees en vagues paralleles (le dessin a 16 pixels les perdait)."""
    sombre, moyen, clair = palette(dessin)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            v = math.sin(2 * math.pi * (y + 1.6 * math.sin(2 * math.pi * x / 16)) / 4)
            c = melange(moyen, sombre, 0.7) if v > 0.55 else clair if v < -0.6 else moyen
            if rnd.random() < 0.12:
                c = melange(c, sombre, 0.3)
            j = rnd.randint(-4, 4)
            im.putpixel((x, y), tuple(max(0, min(255, v2 + j)) for v2 in c) + (255,))
    return im


def bord_shoji(papier):
    """Tranche du panneau shoji : le bois du cadre."""
    a = np.asarray(papier).reshape(-1, 4)[:, :3].astype(float)
    sombre = a[a.sum(1).argsort()[: len(a) // 6]].mean(0)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            k = 1.0 + (0.08 if x in (7, 8) else 0) - (0.1 if y % 4 == 0 else 0)
            im.putpixel((x, y), tuple(int(min(255, v * k)) for v in sombre) + (255,))
    return im


def textures():
    T = A + 'textures/blocks/'
    rnd = random.Random(2012)
    faites = {}
    for b in BLOCS:
        tx = b[6] if isinstance(b[6], tuple) else (b[6],)
        for n in tx:
            faites[n] = None
    for n in list(faites):
        if n == 'ecailles_dragon':
            im = ecailles(tuile(n), random.Random(7))
        elif n.startswith('ecailles_dragon_'):
            sombre, clair = ECAILLES[n.rsplit('_', 1)[1]]
            im = recolorer(ecailles(tuile('ecailles_dragon'), random.Random(7)), sombre, clair, 1.0)
        elif n == 'papier_shoji':
            im = shoji(tuile(n), rnd)
        elif n == 'pin_de_fer_dessus':
            cote = tuile('tronc_pin_de_fer')
            im = dessus_tronc(cote, (122, 86, 58), (74, 52, 36), rnd)
        elif n == 'sapin_neige_dessus':
            cote = tuile('tronc_sapin_neige')
            im = dessus_tronc(cote, (170, 128, 82), (112, 80, 50), rnd, neige=True)
        elif n == 'os_geant_dessus':
            im = dessus_os(rnd)
        elif n == 'bambou_geant_dessus':
            im = dessus_bambou(tuile('bambou_geant'), rnd)
        elif n == 'tuile_toit':
            im = tuiles_toit(tuile(n), rnd)
        elif n == 'gravier_ratisse':
            im = gravier_ratisse(tuile(n), rnd)
        elif n == 'feuilles_argentfeuille':
            im = feuilles(tuile(n))
        else:
            im = tuile(n)
        im.save(T + n + '.png')
        faites[n] = im
    bord_shoji(faites['papier_shoji']).save(T + 'papier_shoji_bord.png')
    # le minerai de givrelithe est dessine par outils/givrelithe_armes/minerai.py
    return faites


# ----------------------------------------------------------------------------- modeles et etats
def tx(n):
    return MOD + 'blocks/' + n


def m(n):
    return MOD + 'block/' + n


def modele(nom, parent, **textures):
    ecrire(A + 'models/block/%s.json' % nom, {"parent": parent, "textures": {k: tx(v) for k, v in textures.items()}})


def objet(nom, parent):
    ecrire(A + 'models/item/%s.json' % nom, {"parent": parent})


def etat(nom, obj):
    ecrire(A + 'blockstates/%s.json' % nom, obj)


def faces(t):
    """t = une texture, ou (cote, dessus)."""
    cote, bout = t if isinstance(t, tuple) else (t, t)
    return {'bottom': bout, 'top': bout, 'side': cote}


def escalier(i, t):
    modele(i, 'block/stairs', **faces(t))
    modele(i + '_inner', 'block/inner_stairs', **faces(t))
    modele(i + '_outer', 'block/outer_stairs', **faces(t))
    rot = {'east': 0, 'south': 90, 'west': 180, 'north': 270}
    v = {}
    for f, y0 in rot.items():
        for half in ('bottom', 'top'):
            for shape in ('straight', 'inner_left', 'inner_right', 'outer_left', 'outer_right'):
                mod = i + ('_inner' if shape.startswith('inner') else '_outer' if shape.startswith('outer') else '')
                y = y0
                if half == 'bottom' and shape.endswith('left'):
                    y -= 90
                if half == 'top' and shape.endswith('right'):
                    y += 90
                y %= 360
                e = {"model": m(mod)}
                if half == 'top':
                    e["x"] = 180
                if y:
                    e["y"] = y
                if half == 'top' or y:
                    e["uvlock"] = True
                v['facing=%s,half=%s,shape=%s' % (f, half, shape)] = e
    etat(i, {"variants": v})
    objet(i, m(i))


def dalle(i, base, t):
    modele(i, 'block/slab', **faces(t))
    modele(i + '_top', 'block/slab_top', **faces(t))
    etat(i, {"variants": {"type=bottom": {"model": m(i)}, "type=top": {"model": m(i + '_top')}, "type=double": {"model": m(base)}}})
    objet(i, m(i))


def muret(i, t):
    modele(i + '_post', 'block/template_wall_post', wall=t)
    modele(i + '_side', 'block/template_wall_side', wall=t)
    modele(i + '_side_tall', 'block/template_wall_side_tall', wall=t)
    modele(i + '_inventory', 'block/wall_inventory', wall=t)
    parts = [{"when": {"up": "true"}, "apply": {"model": m(i + '_post')}}]
    for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
        for h, suf in (('low', '_side'), ('tall', '_side_tall')):
            a = {"model": m(i + suf), "uvlock": True}
            if y:
                a["y"] = y
            parts.append({"when": {f: h}, "apply": a})  # en 1.16 : north, east... (pas north_wall)
    etat(i, {"multipart": parts})
    objet(i, m(i + '_inventory'))


def barriere(i, t):
    modele(i + '_post', 'block/fence_post', texture=t)
    modele(i + '_side', 'block/fence_side', texture=t)
    modele(i + '_inventory', 'block/fence_inventory', texture=t)
    parts = [{"apply": {"model": m(i + '_post')}}]
    for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
        a = {"model": m(i + '_side'), "uvlock": True}
        if y:
            a["y"] = y
        parts.append({"when": {f: "true"}, "apply": a})
    etat(i, {"multipart": parts})
    objet(i, m(i + '_inventory'))


def portillon(i, t):
    for suf, par in (('', 'template_fence_gate'), ('_open', 'template_fence_gate_open'), ('_wall', 'template_fence_gate_wall'),
                     ('_wall_open', 'template_fence_gate_wall_open')):
        modele(i + suf, 'block/' + par, texture=t)
    v = {}
    for f, y in (('south', 0), ('west', 90), ('north', 180), ('east', 270)):
        for mur in ('false', 'true'):
            for ouvert in ('false', 'true'):
                suf = ('_wall' if mur == 'true' else '') + ('_open' if ouvert == 'true' else '')
                e = {"model": m(i + suf), "uvlock": True}
                if y:
                    e["y"] = y
                v['facing=%s,in_wall=%s,open=%s' % (f, mur, ouvert)] = e
    etat(i, {"variants": v})
    objet(i, m(i))


def tapis(i, t):
    modele(i, 'block/carpet', wool=t)
    etat(i, {"variants": {"": {"model": m(i)}}})
    objet(i, m(i))


def vitre(i, t, bord):
    for suf, par in (('_post', 'template_glass_pane_post'), ('_side', 'template_glass_pane_side'), ('_side_alt', 'template_glass_pane_side_alt'),
                     ('_noside', 'template_glass_pane_noside'), ('_noside_alt', 'template_glass_pane_noside_alt')):
        modele(i + suf, 'block/' + par, pane=t, edge=bord)
    parts = [{"apply": {"model": m(i + '_post')}},
             {"when": {"north": "true"}, "apply": {"model": m(i + '_side')}},
             {"when": {"east": "true"}, "apply": {"model": m(i + '_side'), "y": 90}},
             {"when": {"south": "true"}, "apply": {"model": m(i + '_side_alt')}},
             {"when": {"west": "true"}, "apply": {"model": m(i + '_side_alt'), "y": 90}},
             {"when": {"north": "false"}, "apply": {"model": m(i + '_noside')}},
             {"when": {"east": "false"}, "apply": {"model": m(i + '_noside_alt')}},
             {"when": {"south": "false"}, "apply": {"model": m(i + '_noside_alt'), "y": 90}},
             {"when": {"west": "false"}, "apply": {"model": m(i + '_noside'), "y": 270}}]
    etat(i, {"multipart": parts})
    ecrire(A + 'models/item/%s.json' % i, {"parent": "item/generated", "textures": {"layer0": tx(t)}})


def modeles():
    for b in BLOCS:
        i, forme, t = b[0], b[1], b[6]
        if forme == 'buche':
            modele(i, 'block/cube_column', side=t[0], end=t[1])
            etat(i, {"variants": {"axis=y": {"model": m(i)}, "axis=z": {"model": m(i), "x": 90},
                                  "axis=x": {"model": m(i), "x": 90, "y": 90}}})
            objet(i, m(i))
            continue
        if forme == 'plante':
            modele(i, 'block/cross', cross=t)
            etat(i, {"variants": {"": {"model": m(i)}}})
            ecrire(A + 'models/item/%s.json' % i, {"parent": "item/generated", "textures": {"layer0": tx(t)}})
            continue
        if isinstance(t, tuple):
            modele(i, 'block/cube_column', side=t[0], end=t[1])
        else:
            modele(i, 'block/leaves' if forme == 'feuilles' else 'block/cube_all', all=t)
        if i in TOURNES:   # sols et roches : 4 orientations au hasard, pour ne pas voir la texture se repeter
            etat(i, {"variants": {"": [{"model": m(i)}] + [{"model": m(i), "y": a} for a in (90, 180, 270)]}})
        else:
            etat(i, {"variants": {"": {"model": m(i)}}})
        objet(i, m(i))
        cote = t[0] if isinstance(t, tuple) else t
        for v in variantes(b):
            j = vid(b, v)
            if v == 'esc':
                escalier(j, t)
            elif v == 'dalle':
                dalle(j, i, t)
            elif v == 'muret':
                muret(j, cote)
            elif v == 'barriere':
                barriere(j, t)
            elif v == 'portillon':
                portillon(j, t)
            elif v == 'tapis':
                tapis(j, t)
            elif v == 'vitre':
                vitre(j, t, 'papier_shoji_bord' if t == 'papier_shoji' else t)


# ----------------------------------------------------------------------------- butins
def butin_simple(i):
    return {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": MOD + i}],
                                                  "conditions": [{"condition": "minecraft:survives_explosion"}]}]}


def butin_dalle(i):
    return {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": MOD + i, "functions": [
        {"function": "minecraft:set_count", "count": 2, "conditions": [
            {"condition": "minecraft:block_state_property", "block": MOD + i, "properties": {"type": "double"}}]},
        {"function": "minecraft:explosion_decay"}]}]}]}


def butin_feuilles(i):
    return {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": MOD + i, "conditions": [
        {"condition": "minecraft:alternative", "terms": [
            {"condition": "minecraft:match_tool", "predicate": {"item": "minecraft:shears"}},
            {"condition": "minecraft:match_tool", "predicate": {"enchantments": [{"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}]}}]}]}]},
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": "minecraft:stick", "conditions": [
            {"condition": "minecraft:table_bonus", "enchantment": "minecraft:fortune", "chances": [0.02, 0.022222223, 0.025, 0.033333335, 0.1]}]}]}]}


def butins():
    L = D + 'loot_tables/blocks/'
    for b in BLOCS:
        ecrire(L + b[0] + '.json', butin_feuilles(b[0]) if b[1] == 'feuilles' else butin_simple(b[0]))
        for v in variantes(b):
            j = vid(b, v)
            ecrire(L + j + '.json', butin_dalle(j) if v == 'dalle' else butin_simple(j))


# ----------------------------------------------------------------------------- recettes
def item(x):
    return {"tag": x[1:]} if x.startswith('#') else {"item": x if ':' in x else MOD + x}


def forme(nom, motif, cles, res, n=1):
    ecrire(D + 'recipes/%s.json' % (PREFIXE + nom), {"type": "minecraft:crafting_shaped", "pattern": motif,
                                                 "key": {k: item(v) for k, v in cles.items()},
                                                 "result": {"item": res if ':' in res else MOD + res, "count": n}})


def sans_forme(nom, ingr, res, n=1):
    ecrire(D + 'recipes/%s.json' % (PREFIXE + nom), {"type": "minecraft:crafting_shapeless", "ingredients": [item(x) for x in ingr],
                                                 "result": {"item": res if ':' in res else MOD + res, "count": n}})


def tailleur(nom, depuis, res, n=1):
    ecrire(D + 'recipes/%s.json' % (PREFIXE + nom), {"type": "minecraft:stonecutting", "ingredient": item(depuis), "result": MOD + res, "count": n})


def huit_autour(res, tour, centre, n=8):
    forme(res, ["TTT", "TCT", "TTT"], {"T": tour, "C": centre}, res, n)


def recettes():
    huit_autour('buche_argentfeuille', 'minecraft:birch_log', 'minecraft:iron_nugget')
    huit_autour('feuilles_argentfeuille', 'minecraft:birch_leaves', 'minecraft:iron_nugget')
    huit_autour('brique_forteresse_naine', 'minecraft:stone_bricks', 'minecraft:iron_nugget')
    huit_autour('pierre_runique_gravee', 'brique_forteresse_naine', 'minecraft:glowstone_dust')
    huit_autour('buche_pin_de_fer', 'minecraft:spruce_log', 'minecraft:iron_ingot')
    huit_autour('dalle_de_forge', 'minecraft:blackstone', 'minecraft:magma_block')
    huit_autour('grille_rivets', 'minecraft:iron_bars', 'minecraft:iron_ingot')
    huit_autour('terre_craquelee_rouge', 'minecraft:coarse_dirt', 'minecraft:red_dye')
    huit_autour('planches_recup', '#minecraft:planks', 'minecraft:iron_nugget')
    huit_autour('tole_rouillee', 'minecraft:iron_nugget', 'minecraft:brown_dye', 2)
    huit_autour('caisse_poudre', '#minecraft:planks', 'minecraft:gunpowder', 2)
    huit_autour('ecailles_dragon', 'minecraft:polished_basalt', 'minecraft:leather')
    for coul, teinte in (('feu', 'red_dye'), ('glace', 'light_blue_dye'), ('eau', 'blue_dye'), ('acier', 'gray_dye')):
        huit_autour('ecailles_dragon_' + coul, 'ecailles_dragon', 'minecraft:' + teinte)
    huit_autour('roche_de_nid', 'minecraft:blackstone', 'minecraft:flint')
    forme('os_geant', ["BB", "BB"], {"B": 'minecraft:bone_block'}, 'os_geant', 4)
    huit_autour('paille_de_nid', 'minecraft:stick', 'minecraft:hay_block', 4)
    forme('bambou_geant', ["BBB", "BBB", "BBB"], {"B": 'minecraft:bamboo'}, 'bambou_geant', 1)
    sans_forme('planches_bambou', ['bambou_geant'], 'planches_bambou', 4)
    forme('tuile_toit', ["TT", "TT"], {"T": 'minecraft:cyan_terracotta'}, 'tuile_toit', 4)
    huit_autour('papier_shoji', 'minecraft:stick', 'minecraft:paper', 2)
    forme('gravier_ratisse', ["GG", "GG"], {"G": 'minecraft:gravel'}, 'gravier_ratisse', 4)
    forme('glace_ancienne', ["GG", "GG"], {"G": 'minecraft:blue_ice'}, 'glace_ancienne', 4)
    forme('brique_de_neige', ["NN", "NN"], {"N": 'minecraft:snow_block'}, 'brique_de_neige', 4)
    huit_autour('buche_sapin_neige', 'minecraft:spruce_log', 'minecraft:snowball')
    huit_autour('fourrure_yeti', 'minecraft:white_wool', 'minecraft:leather')
    forme('gres_dunes_taille', ["GG", "GG"], {"G": 'minecraft:cut_sandstone'}, 'gres_dunes_taille', 4)
    forme('toile_tente_fennec', ["ROR", "ORO", "ROR"], {"R": 'minecraft:red_wool', "O": 'minecraft:orange_wool'}, 'toile_tente_fennec', 9)
    forme('tapis_fennec', ["RYR", "YRY", "RYR"], {"R": 'minecraft:red_wool', "Y": 'minecraft:yellow_wool'}, 'tapis_fennec', 9)
    # bois : buche -> planches, 4 buches -> bois
    sans_forme('planches_argentfeuille', ['buche_argentfeuille'], 'planches_argentfeuille', 4)
    sans_forme('planches_argentfeuille_bois', ['bois_argentfeuille'], 'planches_argentfeuille', 4)
    sans_forme('planches_pin_de_fer', ['buche_pin_de_fer'], 'planches_pin_de_fer', 4)
    sans_forme('planches_pin_de_fer_bois', ['bois_pin_de_fer'], 'planches_pin_de_fer', 4)
    # les planches de sapin enneige sont dans outils/blocs_biomes/fabriquer.py
    sans_forme('sapin_neige_planches', ['buche_sapin_neige'], 'planches_sapin_neige', 4)
    sans_forme('sapin_neige_planches_bois', ['bois_sapin_neige'], 'planches_sapin_neige', 4)
    for base in ('argentfeuille', 'pin_de_fer', 'sapin_neige'):
        forme('bois_' + base, ["BB", "BB"], {"B": 'buche_' + base}, 'bois_' + base, 3)
    recettes_variantes()


def recettes_variantes():
    for b in BLOCS:
        i = b[0]
        for v in variantes(b):
            j = vid(b, v)
            if v == 'esc':
                forme(j, ["B  ", "BB ", "BBB"], {"B": i}, j, 4)
            elif v == 'dalle':
                forme(j, ["BBB"], {"B": i}, j, 6)
            elif v == 'muret':
                forme(j, ["BBB", "BBB"], {"B": i}, j, 6)
            elif v == 'barriere':
                forme(j, ["BSB", "BSB"], {"B": i, "S": 'minecraft:stick'}, j, 3)
            elif v == 'portillon':
                forme(j, ["SBS", "SBS"], {"B": i, "S": 'minecraft:stick'}, j, 1)
            elif v == 'tapis':
                forme(j, ["BB"], {"B": i}, j, 3)
            elif v == 'vitre':
                forme(j, ["BBB", "BBB"], {"B": i}, j, 16)
            if b[2] in TAILLEUR and v in ('esc', 'dalle', 'muret'):
                tailleur(j + '_tailleur', i, j, 2 if v == 'dalle' else 1)


# ----------------------------------------------------------------------------- etiquettes
def etiquette(chemin, ajouts):
    try:
        with open(chemin, encoding='utf-8') as f:
            d = json.load(f)
    except FileNotFoundError:
        d = {"replace": False, "values": []}
    for a in ajouts:
        if a not in d["values"]:
            d["values"].append(a)
    ecrire(chemin, d)


def etiquettes():
    t = {k: [] for k in ('logs_that_burn', 'planks', 'leaves', 'wooden_stairs', 'wooden_slabs', 'stairs', 'slabs', 'walls',
                         'wooden_fences', 'fence_gates', 'carpets')}
    for b in BLOCS:
        i = MOD + b[0]
        bois = b[2] in BOIS
        if b[1] == 'buche' and b[2] in ('bois', 'bois_dur'):
            t['logs_that_burn'].append(i)
        if b[1] == 'feuilles':
            t['leaves'].append(i)
        if b[0].startswith('planches_'):
            t['planks'].append(i)
        for v in variantes(b):
            j = MOD + vid(b, v)
            if v == 'esc':
                t['wooden_stairs' if bois else 'stairs'].append(j)
            elif v == 'dalle':
                t['wooden_slabs' if bois else 'slabs'].append(j)
            elif v == 'muret':
                t['walls'].append(j)
            elif v == 'barriere':
                t['wooden_fences'].append(j)
            elif v == 'portillon':
                t['fence_gates'].append(j)
            elif v == 'tapis':
                t['carpets'].append(j)
    for nom, ajouts in t.items():
        etiquette(M + 'tags/blocks/%s.json' % nom, ajouts)
        if nom != 'fence_gates':
            etiquette(M + 'tags/items/%s.json' % nom, ajouts)


# ----------------------------------------------------------------------------- noms
def langue():
    p = A + 'lang/en_us.json'
    with open(p, encoding='utf-8') as f:
        d = json.load(f)
    for b in BLOCS:
        d['block.lemopemodv2.' + b[0]] = b[7]
        for v in variantes(b):
            d['block.lemopemodv2.' + vid(b, v)] = vnom(b, v)
    with open(p, 'w', encoding='utf-8') as f:
        json.dump(d, f, indent=2, ensure_ascii=False)
        f.write('\n')


# ----------------------------------------------------------------------------- liste Java
def java(classe='ListeBlocsPeuples', script='outils/blocs_peuples/fabriquer.py'):
    lignes = []
    for b in BLOCS:
        lignes.append('\t\t\t{"%s", "%s", "%s", "%s", "%d", "%s"},' % (b[0], b[1], b[2], b[3], b[4], ','.join(variantes(b))))
    src = ('package net.mcreator.lemopemod.deco;\n\n'
           '/** Ecrit par ' + script + ' : ne pas modifier a la main. */\n'
           'final class ' + classe + ' {\n'
           '\t/** id, forme, matiere, theme, lumiere, variantes (separees par des virgules). */\n'
           '\tstatic final String[][] BLOCS = {\n' + '\n'.join(lignes) + '\n\t};\n\n'
           '\tprivate ' + classe + '() {\n\t}\n}\n')
    os.makedirs(J, exist_ok=True)
    with open(J + classe + '.java', 'w', encoding='utf-8') as f:
        f.write(src)


if __name__ == '__main__':
    textures()
    modeles()
    butins()
    recettes()
    etiquettes()
    langue()
    java()
    n = sum(1 + len(variantes(b)) for b in BLOCS)
    print('%d blocs (%d de base, %d variantes)' % (n, len(BLOCS), n - len(BLOCS)))
