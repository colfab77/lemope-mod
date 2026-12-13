"""Alambics et chaudrons refaits (retour du 12 decembre 2026 : « probleme de modele et de texture », « texture trop cra-cra »).

- Alambic d'herboriste : petit, de laboratoire : ballon de verre vert sur un trepied de laiton, rechaud a flamme, ballon receveur.
- Alambic de cuivre : grand (2 blocs de haut), foyer de briques, cuve en cuivre lisse, chapiteau, col de cygne
  qui descend dans un tonneau refroidisseur.
- Chaudron d'herboriste : fonte noire lisse, ventru, sur 3 pieds.
- Chaudron a fromage : cuivre lisse avec cerclage de laiton, sur un petit support de fer.

Textures propres (peu de bruit) dans textures/blocks/machines/. Appele par agriculture/fabriquer2.py et cuisine/fabriquer.py.

    python3 outils/cuisine/machines.py [dossier]   (depuis la racine ; planche d'apercu si un dossier est donne)
"""
import json
import os
import random
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'agriculture'))
from pixel import Toile, ramp  # noqa: E402

RACINE = os.path.abspath(os.path.join(ICI, '..', '..'))
A = os.path.join(RACINE, 'src/main/resources/assets/lemopemodv2')
TEX = os.path.join(A, 'textures/blocks/machines')
P = 'lemopemodv2:blocks/machines/'

CUIVRE = ramp('#c8743e', ecart=0.18)
LAITON = ramp('#d0a848', ecart=0.18)
FONTE = ramp('#3e3e48', ecart=0.22)
FER = ramp('#8a8a94', ecart=0.15)
VERRE = ramp('#7ec8a0', ecart=0.2)
BRIQUE = ramp('#9a4a34', ecart=0.15)
MORTIER = ramp('#b0a690', ecart=0.1)
CHENE = ramp('#9a7044', ecart=0.18)
FEU = ['#7a1a08', '#c83a10', '#f07a20', '#f8c040', '#fff0a0']


# ------------------------------------------------------------------ textures
def lisse(rp, graine, rivets=None, bandes=True):
    """Metal lisse : degrade doux du haut (clair) vers le bas, quelques reflets, rangees de rivets optionnelles."""
    r = random.Random(graine)
    t = Toile()
    for y in range(16):
        base = 3 if y < 3 else (2 if y < 12 else 1)
        for x in range(16):
            i = base
            if bandes and x in (3, 4) and 2 < y < 13:
                i = min(4, base + 1)  # reflet vertical
            t.put(x, y, rp[i])
    if rivets is not None:
        for y in rivets:
            for x in range(1, 16, 4):
                t.put(x, y, rp[4]); t.put(x + 1, y, rp[0])
    return t


def cerclage(rp, bande, graine):
    """Metal lisse avec un cerclage de laiton en haut et en bas."""
    t = lisse(rp, graine, bandes=True)
    for y in (0, 1, 14, 15):
        for x in range(16):
            t.put(x, y, bande[4 if y in (0, 14) else 2])
    for x in range(2, 16, 5):
        t.put(x, 1, bande[0]); t.put(x, 15, bande[0])
    return t


def verre():
    t = Toile()
    for y in range(16):
        for x in range(16):
            t.put(x, y, VERRE[2] if y > 5 else VERRE[3])  # liquide en bas, air clair en haut
    for y in range(6, 16):
        t.put(0, y, VERRE[1]); t.put(15, y, VERRE[1])
    for x in range(16):
        t.put(x, 6, VERRE[4])  # surface du liquide
    for y in range(2, 10):
        t.put(3, y, (235, 250, 240))  # reflet
    t.put(4, 2, (235, 250, 240))
    for (x, y) in ((9, 11), (11, 9), (7, 13)):
        t.put(x, y, VERRE[4])  # bulles
    return t


def brique_foyer(bouche):
    t = Toile()
    for y in range(16):
        for x in range(16):
            rang = y // 4
            dx = (x + (4 if rang % 2 else 0)) % 8
            if y % 4 == 3 or dx == 7:
                t.put(x, y, MORTIER[2])
            else:
                t.put(x, y, BRIQUE[2 if (x // 8 + rang) % 2 else 3] if y % 4 else BRIQUE[3])
    if bouche:
        for y in range(7, 16):
            for x in range(4, 12):
                if y == 7 and x in (4, 11):
                    continue
                t.put(x, y, (24, 16, 14))
        for (x, y, c) in ((5, 14, 1), (6, 13, 2), (7, 12, 3), (8, 13, 2), (9, 12, 3), (10, 14, 1), (7, 14, 2), (8, 11, 4), (6, 15, 1), (9, 15, 1),
                          (7, 13, 3), (8, 12, 3), (8, 14, 2)):
            t.put(x, y, FEU[c])
    return t


def bois_tonneau():
    t = Toile()
    for y in range(16):
        for x in range(16):
            t.put(x, y, CHENE[0] if x % 4 == 3 else CHENE[2 + (1 if x % 4 == 0 else 0)])
    for y in (2, 3, 12, 13):
        for x in range(16):
            t.put(x, y, FER[2 if y in (2, 12) else 1])
    return t


def dessus_tonneau():
    t = Toile()
    for y in range(16):
        for x in range(16):
            t.put(x, y, CHENE[0] if y % 4 == 3 else CHENE[3])
    for i in range(16):
        t.put(i, 0, FER[1]); t.put(i, 15, FER[1]); t.put(0, i, FER[1]); t.put(15, i, FER[1])
    return t


def foyer_fonte():
    t = lisse(FONTE, 8, rivets=(1, 14), bandes=False)
    for y in range(5, 13):
        for x in range(4, 12):
            t.put(x, y, (24, 16, 14))
    for x in range(3, 13):
        t.put(x, 4, FONTE[4]); t.put(x, 13, FONTE[0])
    for (x, y, c) in ((5, 12, 1), (6, 11, 2), (7, 10, 3), (8, 11, 2), (9, 10, 3), (10, 12, 1), (7, 12, 2), (8, 9, 4), (7, 11, 3), (8, 10, 3),
                      (9, 12, 2), (6, 12, 1)):
        t.put(x, y, FEU[c])
    return t


def flamme():
    t = Toile()
    for (x, y, c) in ((7, 15, 1), (8, 15, 1), (7, 14, 2), (8, 14, 2), (6, 15, 0), (9, 15, 0), (7, 13, 3), (8, 13, 2), (7, 12, 4), (8, 12, 3),
                      (7, 11, 3), (8, 10, 3), (7, 10, 4), (8, 11, 4), (7, 9, 4), (6, 14, 1), (9, 14, 1)):
        t.put(x, y, FEU[c])
    return t


TEXTURES = {
    'cuivre': lambda: lisse(CUIVRE, 1, rivets=(1, 14)),
    'cuivre_lisse': lambda: lisse(CUIVRE, 2),
    'cuivre_cercle': lambda: cerclage(CUIVRE, LAITON, 3),
    'laiton': lambda: lisse(LAITON, 4),
    'fonte': lambda: lisse(FONTE, 5),
    'fonte_bord': lambda: lisse(FONTE, 6, rivets=(1,)),
    'fer': lambda: lisse(FER, 7, bandes=False),
    'verre': verre,
    'brique': lambda: brique_foyer(False),
    'foyer': lambda: brique_foyer(True),
    'tonneau': bois_tonneau,
    'tonneau_dessus': dessus_tonneau,
    'flamme': flamme,
    'foyer_fonte': foyer_fonte,
}


# ------------------------------------------------------------------ modeles
FACES = ('north', 'south', 'east', 'west', 'up', 'down')


def _uv(f, t, nom):
    x1, y1, z1 = f
    x2, y2, z2 = t
    u = {'north': [16 - x2, 16 - y2, 16 - x1, 16 - y1], 'south': [x1, 16 - y2, x2, 16 - y1],
         'west': [z1, 16 - y2, z2, 16 - y1], 'east': [16 - z2, 16 - y2, 16 - z1, 16 - y1],
         'up': [x1, z1, x2, z2], 'down': [x1, 16 - z2, x2, 16 - z1]}[nom]
    # les pieces au-dessus du 1er bloc (y > 16) : on ramene les uv dans la texture
    for a, b in ((0, 2), (1, 3)):
        if u[a] < 0 or u[b] > 16:
            h = min(16, u[b] - u[a])
            d = u[a] % 16
            if d + h > 16:
                d = 16 - h
            u[a], u[b] = d, d + h
    return u


def el(a, b, tex, faces=FACES):
    d = {'from': list(a), 'to': list(b), 'faces': {}}
    for f in faces:
        nom = tex[f] if isinstance(tex, dict) else tex
        if nom is None:
            continue
        d['faces'][f] = {'texture': '#' + nom, 'uv': _uv(a, b, f)}
    return d


def couche(y0, y1, r, tex, cx=8, cz=8, faces=FACES):
    """Tranche carree centree (cx, cz), demi-largeur r."""
    return el((cx - r, y0, cz - r), (cx + r, y1, cz + r), tex, faces)


def ventre(y0, rayons, tex, cx=8, cz=8):
    """Corps arrondi par tranches : rayons = [(hauteur, demi-largeur), ...] de bas en haut."""
    e = []
    y = y0
    for h, r in rayons:
        e.append(couche(y, y + h, r, tex, cx, cz))
        y += h
    return e, y


def tex_de(*noms):
    d = {n: P + n for n in noms}
    d['particle'] = P + noms[0]
    return d


def alambic_herboriste():
    t = tex_de('laiton', 'verre', 'fer', 'flamme', 'tonneau_dessus')
    e = [el((2, 0, 2), (14, 1, 14), 'tonneau_dessus')]  # planchette
    # rechaud a alcool + flamme
    e.append(couche(1, 3, 2, 'laiton', 6, 8))
    e.append(el((5, 3, 8), (7, 7, 8), 'flamme', ('north', 'south')))
    e.append(el((6, 3, 7), (6, 7, 9), 'flamme', ('east', 'west')))
    # trepied de laiton
    for (x, z) in ((3, 5), (9, 5), (6, 11)):
        e.append(el((x - 0.5, 1, z - 0.5), (x + 0.5, 7, z + 0.5), 'laiton'))
    e.append(el((2.5, 7, 4.5), (9.5, 7.5, 11.5), 'laiton', ('up', 'down', 'north', 'south', 'east', 'west')))
    # ballon de verre (rond par tranches) + col qui part en biais vers le receveur
    b, y = ventre(7.5, [(1, 2), (1.5, 3), (2, 3.5), (1.5, 3), (1, 2)], 'verre', 6, 8)
    e += b
    e.append(couche(y, y + 2, 1, 'verre', 6, 8))
    e.append(el((6, y + 1, 7.5), (11, y + 2, 8.5), 'verre'))
    e.append(el((10.5, y - 3, 7.5), (11.5, y + 1, 8.5), 'verre'))
    # ballon receveur sur sa cale
    e.append(couche(1, 3, 2, 'fer', 12, 8))
    r, _ = ventre(3, [(1, 1.5), (2, 2.5), (1, 1.5), (1, 0.75)], 'verre', 12, 8)
    e += r
    return t, e


def alambic_cuivre():
    """Alambic a serpentin (retour du 13 decembre : « trop ressemblant au premier, je verrais un alambic en spirale ») :
    a gauche le foyer de fonte et la cuve, a droite un grand serpentin de cuivre qui descend en spirale autour d'une tige de fer."""
    t = tex_de('cuivre', 'cuivre_lisse', 'fonte', 'foyer_fonte', 'fer')
    e = [el((0.5, 0, 3), (9.5, 5, 13), {'north': 'foyer_fonte', 'south': 'fonte', 'east': 'fonte', 'west': 'fonte', 'up': 'fonte', 'down': 'fonte'})]
    c, y = ventre(5, [(1, 3.5), (2, 4.25), (3, 4.5), (2, 4.25), (1, 3.5), (1, 2.5)], 'cuivre_lisse', 5, 8)
    e += c
    h, y = ventre(y, [(1.5, 2), (1.5, 2.5), (1, 2), (1, 1)], 'cuivre', 5, 8)
    e += h
    haut = 26
    e.append(couche(y, haut, 0.75, 'cuivre_lisse', 5, 8))  # col
    e.append(el((4.25, haut - 1, 7.25), (13.75, haut, 8.75), 'cuivre_lisse'))  # bras vers le serpentin
    # tige de fer et socle du serpentin
    e.append(el((12.5, 0, 7.5), (13.5, haut, 8.5), 'fer'))
    e.append(el((10, 0, 5), (16, 1, 11), 'fonte'))
    e.append(el((12.5, haut - 1.5, 7.25), (13.75, haut, 8.75), 'cuivre_lisse'))
    # le serpentin : une helice de petits tubes (16 par tour) qui descend autour de la tige
    import math
    cx, cz, r = 13, 8, 2.4
    yy, k = haut - 1.5, 0
    while yy > 2.5:
        a = k * 2 * math.pi / 16
        x, z = cx + r * math.cos(a), cz + r * math.sin(a)
        e.append(el((round(x - 0.75, 2), round(yy - 0.75, 2), round(z - 0.75, 2)), (round(x + 0.75, 2), round(yy + 0.75, 2), round(z + 0.75, 2)), 'cuivre'))
        yy -= 0.33
        k += 1
    # robinet de sortie
    e.append(el((12.5, 2, 3), (13.5, 3, 5), 'fer'))
    e.append(el((12.5, 1, 3), (13.5, 2, 4), 'fer'))
    return t, e


def chaudron_herboriste(liquide):
    t = tex_de('fonte', 'fonte_bord')
    e = []
    for (x, z) in ((3, 3), (12, 3), (7.5, 13)):
        e.append(el((x, 0, z), (x + 1.5, 2, z + 1.5), 'fonte'))
    e.append(couche(2, 3, 5, 'fonte'))
    # parois ventrues : 4 murs par tranche (le haut reste ouvert)
    for (y0, y1, r) in ((3, 5, 6.5), (5, 10, 7), (10, 12, 6.5)):
        e += murs(y0, y1, r, 1.5, 'fonte')
    e += murs(12, 13, 7, 1.5, 'fonte_bord')  # rebord
    if liquide:
        t['l'] = 'lemopemodv2:blocks/cultures/' + liquide
        e.append(el((3, 11, 3), (13, 11.5, 13), 'l', ('up',)))
    return t, e


def murs(y0, y1, r, ep, tex, cx=8, cz=8):
    a, b = cx - r, cx + r
    return [el((a, y0, a), (b, y1, a + ep), tex), el((a, y0, b - ep), (b, y1, b), tex),
            el((a, y0, a + ep), (a + ep, y1, b - ep), tex), el((b - ep, y0, a + ep), (b, y1, b - ep), tex)]


def chaudron_fromage(i):
    t = tex_de('cuivre_cercle', 'fer', 'laiton')
    e = [el((2, 0, 2), (3, 3, 3), 'fer'), el((13, 0, 2), (14, 3, 3), 'fer'), el((2, 0, 13), (3, 3, 14), 'fer'), el((13, 0, 13), (14, 3, 14), 'fer'),
         el((2, 3, 2), (14, 3.5, 14), 'fer')]
    e.append(couche(3.5, 4.5, 5.5, 'cuivre_cercle'))
    e += murs(4.5, 11, 6.5, 1, 'cuivre_cercle')
    e += murs(11, 12, 7, 1.5, 'laiton')
    # anses
    e.append(el((0.5, 9, 7), (1, 10, 9), 'laiton'))
    e.append(el((15, 9, 7), (15.5, 10, 9), 'laiton'))
    if i:
        t['l'] = 'lemopemodv2:blocks/cuisine/chaudron_fromage_%d' % i
        e.append(el((2.5, 9.5, 2.5), (13.5, 10, 13.5), 'l', ('up',)))
    return t, e


# ------------------------------------------------------------------ ecriture
def w(chemin, d):
    with open(chemin, 'w', encoding='utf-8') as f:
        json.dump(d, f, ensure_ascii=False, indent=2)


def textures():
    os.makedirs(TEX, exist_ok=True)
    for nom, fab in TEXTURES.items():
        fab().image().save(os.path.join(TEX, nom + '.png'))


def ecrire_alambic_herboriste():
    t, e = alambic_herboriste()
    w(os.path.join(A, 'models/block/alambic_herboriste.json'), {'textures': t, 'elements': e})


def ecrire_alambic_cuivre():
    t, e = alambic_cuivre()
    w(os.path.join(A, 'models/block/alambic_cuivre.json'), {'textures': t, 'elements': e})


def ecrire_chaudron_herboriste():
    for i, liq in enumerate((None, 'eau_chaudron', 'potion_chaudron')):
        t, e = chaudron_herboriste(liq)
        w(os.path.join(A, 'models/block/chaudron_herboriste_%d.json' % i), {'textures': t, 'elements': e})


def ecrire_chaudron_fromage():
    for i in range(5):
        t, e = chaudron_fromage(i)
        w(os.path.join(A, 'models/block/chaudron_fromage_%d.json' % i), {'textures': t, 'elements': e})


# bulle d'aide (Maj sur l'objet), lue par client/AideMachines.java
AIDE = {
    'maj': 'Maj : comment s\'en servir',
    'alambic_cuivre': ['Distille les boissons fortes (eau-de-vie, whisky...).', 'Pose-le sur une source de chaleur : feu, feu de camp,',
                       'lave, magma ou four allumé.', 'Clic droit : ouvre l\'alambic (boisson + bouteilles).', '30 secondes par bouteille.',
                       'Il faut 1 bloc libre au-dessus.', 'Recettes : livre de cuisine, chapitre Boissons.'],
    'alambic_herboriste': ['Tire des essences des plantes, pour les élixirs.', 'Pose-le sur un feu.', 'Clic droit : ouvre l\'alambic (plante + fiole vide).',
                           'Recettes : guide, chapitre Agriculture.'],
    'chaudron_herboriste': ['Fait des potions et des tisanes.', '1. Pose-le sur un feu, remplis-le d\'eau.', '2. Jette 3 ingrédients dedans.',
                            '3. Récupère 3 doses avec des fioles.', 'Tisane : 2 lavande, camomille ou thé + miel.'],
    'chaudron_fromage': ['Fait le caillé, la base des fromages.', '1. Pose-le sur un feu (feu de camp, lave, magma...).',
                         '2. Verse le lait, ajoute la présure.', '3. Main vide : 2 caillés, à mettre au moule.'],
    'alambic': ['Le premier alambic.', 'Pose l\'ingrédient et le récipient, puis allume.', 'Recettes : livre de cuisine, chapitre Machines.'],
    'baratte': ['Clic droit avec un seau de lait,', 'puis 5 clics droits main vide : de la crème.', 'Un tour de plus : du beurre.'],
    'cuve_brassage': ['Bière, hydromel, cidre, vin.', '1. Seau d\'eau.  2. Les ingrédients un par un.', '3. 5 minutes de fermentation.',
                      '4. Remplis 3 bouteilles.'],
    'tonneau_garde': ['Fait vieillir 16 bouteilles d\'une même boisson.', 'Vieille à 3 jours, légendaire à 10.'],
    'etagere_affinage': ['Affine 4 fromages jeunes.', 'Au mieux en cave : sous terre, sombre et frais.', 'Au chaud ou au soleil : ils moisissent !'],
    'atelier_cuisine': ['Tous les plats du mod se préparent ici.', 'Clique sur un plat, puis sur Cuisiner.', 'Il prend les ingrédients dans ton sac',
                        'et dans les coffres et tiroirs à 5 blocs.', 'Il faut 2 x 2 blocs libres.'],
}


def langue():
    chemin = os.path.join(A, 'lang/en_us.json')
    with open(chemin, encoding='utf-8') as f:
        noms = json.load(f)
    for k in [k for k in noms if k.startswith('aide.lemopemodv2.')]:
        del noms[k]
    for nom, lignes in AIDE.items():
        if isinstance(lignes, str):
            noms['aide.lemopemodv2.' + nom] = lignes
        else:
            for i, l in enumerate(lignes):
                noms['aide.lemopemodv2.%s.%d' % (nom, i + 1)] = l
    with open(chemin, 'w', encoding='utf-8') as f:
        json.dump(noms, f, ensure_ascii=False, indent=2)


def tout():
    langue()
    textures()
    ecrire_alambic_herboriste()
    ecrire_alambic_cuivre()
    ecrire_chaudron_herboriste()
    ecrire_chaudron_fromage()


if __name__ == '__main__':
    tout()
    if len(sys.argv) > 1:
        sys.path.insert(0, os.path.join(ICI, '..', 'cuivre'))
        sys.argv = sys.argv[:2]
        import apercus as ap
        rel = os.path.relpath(A, os.getcwd())
        # apercu du grand alambic : modele reduit (le rendu ne cadre qu'un bloc)
        t, e = alambic_cuivre()
        for x in e:
            x['from'] = [8 + (x['from'][0] - 8) * 0.62, x['from'][1] * 0.62 - 2, 8 + (x['from'][2] - 8) * 0.62]
            x['to'] = [8 + (x['to'][0] - 8) * 0.62, x['to'][1] * 0.62 - 2, 8 + (x['to'][2] - 8) * 0.62]
        tmp = os.path.join(A, 'models/block/_apercu_tmp.json')
        w(tmp, {'textures': t, 'elements': e})
        grand = [(ap.modele(rel, 'block/_apercu_tmp', 300, yaw=a), 'Alambic de cuivre (2 blocs)') for a in (-35, 145)]
        os.remove(tmp)
        cases = grand + [(ap.modele(rel, 'block/' + n, 300, yaw=-35), l) for n, l in (
            ('alambic', 'Alambic (inchangé)'), ('alambic_herboriste', "Alambic d'herboriste"),
            ('chaudron_fromage_2', 'Chaudron à fromage'), ('chaudron_herboriste_1', "Chaudron d'herboriste"))]
        ap.planche(cases, os.path.join(sys.argv[1], 'machines_apres.png'), 6, taille=240)
