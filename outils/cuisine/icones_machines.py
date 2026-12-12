"""Icones d'inventaire (16x16, a plat comme le chaudron et l'alambic de Minecraft) des machines de cuisine et d'herboriste.
Les modeles 3D de ces blocs n'ont pas de vue d'inventaire : on les reconnaissait mal (retour du 12 decembre 2026).

    python3 outils/cuisine/icones_machines.py        (depuis la racine ; aussi appele par fabriquer.py et agriculture/fabriquer2.py)
    python3 outils/cuisine/icones_machines.py <dossier>   (planche d'apercu agrandie en plus)
"""
import json
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'agriculture'))
from pixel import Toile, ramp, ellipse  # noqa: E402

RACINE = os.path.abspath(os.path.join(ICI, '..', '..'))
A = os.path.join(RACINE, 'src/main/resources/assets/lemopemodv2')
TEX = os.path.join(A, 'textures/items/machines')

FONTE = ramp('#3c3c44', ecart=0.25)
CUIVRE = ramp('#c06a3a', ecart=0.2)
EPICEA = ramp('#7a5634', ecart=0.2)
CHENE = ramp('#a07848', ecart=0.2)
FER = ramp('#8a8a94', ecart=0.15)
VERRE = [(150, 190, 200), (180, 215, 225), (210, 235, 240), (235, 250, 252), (255, 255, 255)]


def fini(t):
    t.contour(fonce=0.35)
    return t


def rect(t, x0, y0, x1, y1, c):
    for x in range(x0, x1 + 1):
        for y in range(y0, y1 + 1):
            t.put(x, y, c)


def marmite(t, cx, haut, bas, rx, rp, pieds=True):
    """Corps de marmite ventru, ombre de gauche (clair) a droite (sombre)."""
    for y in range(haut, bas + 1):
        f = (y - haut) / max(1, bas - haut)
        r = rx - (1.6 * f * f if f > 0.5 else 0) + (0.5 if 0.2 < f < 0.7 else 0)
        for x in range(round(cx - r), round(cx + r) + 1):
            k = 3 if x < cx - r * 0.45 else 1 if x > cx + r * 0.5 else 2
            t.put(x, y, rp[k])
    if pieds:
        for x in (round(cx - rx + 1), round(cx + rx - 1)):
            t.put(x, bas + 1, rp[0])


def chaudron_herboriste():
    t = Toile()
    marmite(t, 7.5, 6, 13, 6, FONTE)
    rect(t, 1, 5, 14, 5, FONTE[3])                     # rebord
    L = ramp('#4fa860')
    for x in range(2, 14):
        t.put(x, 6, L[3] if x % 3 else L[4])            # tisane verte
    t.ligne([(5, 4), (6, 2), (8, 1)], ramp('#3f8a2e')[2])  # feuille qui depasse
    t.put(7, 2, ramp('#3f8a2e')[3])
    t.put(10, 3, L[4]); t.put(11, 1, L[3])             # vapeur
    return fini(t)


def alambic_herboriste():
    t = Toile()
    marmite(t, 6, 9, 14, 4, CUIVRE)                    # bouilloire en cuivre
    t.forme(ellipse(6, 5.5, 3, 3.2), VERRE)            # ballon de verre
    for (x, y) in ((5, 6), (6, 7), (7, 6)):
        t.put(x, y, ramp('#6ab06a')[3])                 # herbes dans le verre
    t.ligne([(9, 4), (12, 5), (13, 8)], CUIVRE[1])     # col qui descend
    rect(t, 12, 9, 14, 13, VERRE[1])                   # fiole de recueil
    rect(t, 12, 11, 14, 13, ramp('#5fbf7f')[3])
    t.put(13, 8, VERRE[2])
    return fini(t)


def buche_culture():
    t = Toile()
    E = ramp('#5a3e26', ecart=0.25)
    for x in range(1, 15):
        for y in range(8, 14):
            t.put(x, y, E[3] if y == 8 else E[1] if y == 13 else E[2 if (x + y) % 4 else 1])
    B = ramp('#c09a64')
    t.forme(ellipse(2, 10.5, 1.6, 2.8), B)             # bout de la buche (cernes)
    t.put(2, 10, B[1]); t.put(2, 11, B[1])
    C = ramp('#8a4a24', ecart=0.25)
    P = ramp('#e8dcc0')
    for cx, cy, r in ((6, 5, 2.6), (11, 6, 2.0)):      # deux cepes sur la buche
        for x in range(round(cx - 0.8), round(cx + 0.8) + 1):
            for y in range(cy + 1, 8):
                t.put(x, y, P[2] if x <= cx else P[1])
        t.forme(ellipse(cx, cy, r, r * 0.65), C)
    return fini(t)


def sechoir():
    t = Toile()
    for x in (1, 14):                                  # montants
        rect(t, x, 2, x, 15, EPICEA[2 if x == 1 else 1])
    for y in (2, 7, 12):                               # traverses et grilles
        rect(t, 1, y, 14, y, EPICEA[3])
        for x in range(2, 14):
            t.put(x, y + 1, (190, 180, 150) if x % 2 else (150, 140, 110))
    tr = [ramp('#d86a2a')[3], ramp('#c03a2a')[2], ramp('#d8a84a')[3]]
    for i, (x, y) in enumerate(((3, 5), (6, 5), (9, 5), (12, 5), (4, 10), (8, 10), (11, 10))):
        t.put(x, y, tr[i % 3]); t.put(x + 1, y, tr[i % 3]); t.put(x, y + 1, tr[(i + 1) % 3])
    return fini(t)


def etagere_affinage():
    t = Toile()
    for x in (1, 14):
        rect(t, x, 1, x, 15, EPICEA[2 if x == 1 else 1])
    for y in (7, 14):
        rect(t, 1, y, 14, y, EPICEA[3])
        rect(t, 1, y + 1, 14, y + 1, EPICEA[0])
    F = ramp('#e8c45a', ecart=0.15)
    for cx, cy in ((5, 5), (10.5, 5), (7.5, 12)):      # meules de fromage
        t.forme(ellipse(cx, cy, 2.6, 1.6), F)
        t.put(round(cx) - 1, cy, ramp('#c89a3a')[1])
    return fini(t)


def chaudron_fromage():
    t = Toile()
    marmite(t, 7.5, 6, 13, 6, CUIVRE)
    rect(t, 1, 5, 14, 5, CUIVRE[4])
    for x in range(2, 14):
        t.put(x, 6, (250, 248, 238) if x % 4 else (232, 228, 214))  # lait
    rect(t, 6, 14, 9, 14, ramp('#e0602a')[3])          # braises dessous
    t.put(7, 15, ramp('#ffb84d')[3]); t.put(8, 15, ramp('#e0602a')[2])
    t.ligne([(1, 6), (0, 8), (1, 10)], CUIVRE[1])     # anses
    t.ligne([(14, 6), (15, 8), (14, 10)], CUIVRE[1])
    return fini(t)


def baratte():
    t = Toile()
    for y in range(5, 16):
        r = 3.5 + (y - 5) * 0.12
        for x in range(round(7.5 - r), round(7.5 + r) + 1):
            t.put(x, y, CHENE[3] if x < 6 else CHENE[1] if x > 9 else CHENE[2])
    for y in (7, 13):
        for x in range(3, 13):
            if t.get(x, y):
                t.put(x, y, FER[2])
    rect(t, 4, 4, 11, 4, CHENE[4])                     # couvercle
    rect(t, 7, 0, 8, 3, ramp('#d8b884')[2])            # manche du piston
    t.put(7, 0, ramp('#d8b884')[3])
    return fini(t)


def cuve_brassage():
    t = Toile()
    for y in range(6, 15):
        for x in range(1, 15):
            t.put(x, y, CHENE[3] if x < 4 else CHENE[1] if x > 11 else CHENE[2 if x % 3 else 1])
    for y in (8, 12):
        rect(t, 1, y, 14, y, FER[2])
    rect(t, 2, 5, 13, 5, ramp('#c88a2a')[3])           # biere ambree
    M = ramp('#f8f4e8', ecart=0.08)
    for x in range(2, 14):
        if x % 3:
            t.put(x, 4, M[3])                           # mousse
    t.put(5, 3, M[4]); t.put(9, 3, M[3])
    rect(t, 6, 15, 9, 15, CHENE[0])                    # pied
    return fini(t)


def alambic_cuivre():
    t = Toile()
    marmite(t, 6, 8, 14, 5, CUIVRE)                    # grosse panse
    t.forme(ellipse(6, 5.5, 3.2, 2.6), CUIVRE)         # dome en oignon
    t.put(5, 4, CUIVRE[4]); t.put(4, 10, CUIVRE[4])
    rect(t, 6, 1, 6, 3, CUIVRE[2])                     # col
    t.ligne([(7, 1), (10, 1), (12, 3), (13, 6)], CUIVRE[2])  # col de cygne
    for y in (7, 9, 11):                               # serpentin
        rect(t, 12, y, 15, y, CUIVRE[3 if y != 9 else 1])
    rect(t, 2, 15, 10, 15, FONTE[2])                   # foyer
    return fini(t)


ICONES = {
    'chaudron_herboriste': chaudron_herboriste,
    'alambic_herboriste': alambic_herboriste,
    'buche_culture': buche_culture,
    'sechoir': sechoir,
    'etagere_affinage': etagere_affinage,
    'chaudron_fromage': chaudron_fromage,
    'baratte': baratte,
    'cuve_brassage': cuve_brassage,
    'alambic_cuivre': alambic_cuivre,
}


def modele(nom):
    """Modele d'objet a plat ; dans la main, il se tient comme un objet normal."""
    chemin = os.path.join(A, 'models/item', nom + '.json')
    with open(chemin, 'w', encoding='utf-8') as f:
        json.dump({'parent': 'item/generated', 'textures': {'layer0': 'lemopemodv2:items/machines/' + nom}}, f, indent=2, ensure_ascii=False)
        f.write('\n')


def ecrire_tout(noms=None):
    os.makedirs(TEX, exist_ok=True)
    for nom in (noms or ICONES):
        ICONES[nom]().image().save(os.path.join(TEX, nom + '.png'))
        modele(nom)


def planche(dossier):
    from PIL import Image, ImageDraw
    n = len(ICONES)
    im = Image.new('RGBA', (n * 136 + 8, 170), (198, 198, 198, 255))
    d = ImageDraw.Draw(im)
    for i, nom in enumerate(ICONES):
        x = 8 + i * 136
        d.rectangle([x, 8, x + 127, 135], fill=(139, 139, 139, 255))
        ic = ICONES[nom]().image().resize((128, 128), Image.NEAREST)
        im.alpha_composite(ic, (x, 8))
        d.text((x, 144), nom.replace('_', ' '), fill=(40, 40, 40, 255))
    os.makedirs(dossier, exist_ok=True)
    im.save(os.path.join(dossier, 'icones_machines.png'))


if __name__ == '__main__':
    ecrire_tout()
    if len(sys.argv) > 1:
        planche(sys.argv[1])
    print('%d icones de machines' % len(ICONES))
