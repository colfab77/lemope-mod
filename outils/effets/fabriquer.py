"""Icones des effets (18 x 18, fond transparent, comme celles de Minecraft) : retour du 12 decembre (« textures des effets pas belles »).

    python3 outils/effets/fabriquer.py [dossier]   (depuis la racine ; planche avant/apres si un dossier est donne)
"""
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'agriculture'))
from pixel import Toile, ramp  # noqa: E402

RACINE = os.path.abspath(os.path.join(ICI, '..', '..'))
TEX = os.path.join(RACINE, 'src/main/resources/assets/lemopemodv2/textures/mob_effect')

OS = ramp('#d8d2bc', ecart=0.15)
OR = ramp('#e8b830', ecart=0.2)
VIOLET = ramp('#8a4ac8', ecart=0.22)
VERT_N = ramp('#58e070', ecart=0.2)
FER = ramp('#9aa0b0', ecart=0.18)
FEUILLE = ramp('#4a9a34', ecart=0.22)
OUBLI = ramp('#b070e0', ecart=0.2)
LUNE = ramp('#d8e4f8', ecart=0.15)
NOIX = ramp('#8a5a32', ecart=0.2)
CHAIR = ramp('#f4f0e4', ecart=0.1)
POMME = ramp('#5a2a5a', ecart=0.25)
ROUGE = ramp('#d83838', ecart=0.2)


def grille(lignes, x0, y0):
    """Pixels '#' d'une grille de texte, decalee en (x0, y0)."""
    pts = []
    for y, l in enumerate(lignes):
        for x, c in enumerate(l):
            if c != '.':
                pts.append((x0 + x, y0 + y))
    return pts


CRANE = ['...######...',
         '.##########.',
         '############',
         '############',
         '##..####..##',
         '#....##....#',
         '#....##....#',
         '##..#..#..##',
         '.####..####.',
         '..########..',
         '..#.#.#.#...',
         '...######...']

BOUCLIER = ['############',
            '############',
            '############',
            '############',
            '############',
            '############',
            '.##########.',
            '.##########.',
            '..########..',
            '...######...',
            '....####....',
            '.....##.....']

OS_CROISE = ['##.........##',
             '###.......###',
             '.###.....###.',
             '..###...###..',
             '...###.###...',
             '....#####....',
             '.....###.....',
             '....#####....',
             '...###.###...',
             '..###...###..',
             '.###.....###.',
             '###.......###',
             '##.........##']

COTES = ['....####....',
         '..###..###..',
         '.##.####.##.',
         '##..####..##',
         '#..######..#',
         '#.##.##.##.#',
         '#.#..##..#.#',
         '#.##.##.##.#',
         '#.#..##..#.#',
         '#.##.##.##.#',
         '.#..####..#.',
         '..##....##..']

COURONNE = ['#..#..#..#',
            '##.##.##.#',
            '##########',
            '##########']

EPEE = ['...........##',
        '..........###',
        '.........###.',
        '........###..',
        '.......###...',
        '......###....',
        '.#...###.....',
        '.##.###......',
        '..####.......',
        '...##........',
        '..####.......',
        '.##..##......',
        '##...........']

FEUILLE_ORTIE = ['......#......',
                 '.....###.....',
                 '..#.#####.#..',
                 '..#########..',
                 '.###########.',
                 '..#########..',
                 '.###########.',
                 '..#########..',
                 '..#########..',
                 '...#######...',
                 '....#####....',
                 '......#......',
                 '......#......',
                 '......#......']

FLEUR = ['....##....',
         '...####...',
         '##.####.##',
         '###.##.###',
         '.###..###.',
         '.###..###.',
         '###.##.###',
         '##.####.##',
         '...####...',
         '....##....']

CROISSANT = ['....#####...',
             '..####......',
             '.####.......',
             '####........',
             '####........',
             '####........',
             '####........',
             '#####.......',
             '.#####......',
             '..#######...',
             '....#####...']

NOIX_COCO = ['...######...',
             '.##########.',
             '############',
             '############',
             '############',
             '############',
             '.##########.',
             '..########..']

POMME_G = ['.....#......',
           '.....##.....',
           '..###.####..',
           '.##########.',
           '############',
           '############',
           '############',
           '############',
           '.##########.',
           '.##########.',
           '..###..###..']


def toile():
    return Toile(18, 18)


def fini(t):
    t.contour(fonce=0.3)
    return t


def crane(t, rp, x0=3, y0=3, yeux=None):
    t.forme(grille(CRANE, x0, y0), rp, reflet=[(x0 + 2, y0 + 2), (x0 + 3, y0 + 1)])
    if yeux:
        for (x, y) in ((x0 + 2, y0 + 5), (x0 + 3, y0 + 5), (x0 + 8, y0 + 5), (x0 + 9, y0 + 5)):
            t.put(x, y, yeux)
    return t


def armure_base():
    t = toile()
    t.forme(grille(BOUCLIER, 3, 3), FER, reflet=[(4, 4), (5, 4), (4, 5)])
    bouclier = set(grille(BOUCLIER, 3, 3))
    t.forme([p for p in grille(OS_CROISE, 3, 2) if p in bouclier], OS)
    return fini(t)


def armure_squelettique():
    t = toile()
    t.forme(grille(COTES, 3, 3), OS, reflet=[(7, 3), (8, 3)])
    return fini(t)


def armure_roi():
    t = toile()
    crane(t, OS, 3, 6)
    t.forme(grille(COURONNE, 4, 2), OR, reflet=[(4, 2), (7, 2), (10, 2), (13, 2)])
    for x in (6, 11):
        t.put(x, 5, ROUGE[3])
    return fini(t)


def necromancien():
    t = toile()
    crane(t, VIOLET, 3, 3, yeux=VERT_N[4])
    return fini(t)


def guerrier_necromancien():
    t = toile()
    t.forme(grille(EPEE, 3, 2), FER, reflet=[(15, 2), (14, 3), (13, 4)])
    for (x, y) in grille(EPEE[9:], 3, 11):
        t.put(x, y, VIOLET[2])
    t.put(5, 12, VERT_N[4])
    return fini(t)


def ortie():
    t = toile()
    t.forme(grille(FEUILLE_ORTIE, 2, 2), FEUILLE, reflet=[(8, 4), (7, 5)])
    for y in range(4, 12):
        t.put(8, y, FEUILLE[1])  # nervure
    for (x, y) in ((4, 6), (12, 6), (5, 9), (11, 9)):
        t.put(x, y, (235, 245, 220))  # poils piquants
    return fini(t)


def oubli():
    t = toile()
    t.forme(grille(FLEUR, 4, 4), OUBLI, reflet=[(8, 4), (4, 6)])
    for (x, y) in ((8, 8), (9, 8), (8, 9), (9, 9)):
        t.put(x, y, OR[3])
    # spirale de l'oubli autour
    for (x, y) in ((2, 3), (3, 2), (14, 2), (15, 3), (15, 14), (14, 15), (2, 14), (3, 15)):
        t.put(x, y, OUBLI[4])
    return fini(t)


def fleur_lune():
    t = toile()
    t.forme(grille(CROISSANT, 3, 3), LUNE, reflet=[(5, 4), (4, 5)])
    for (x, y) in ((12, 10), (13, 9), (14, 10), (13, 11), (12, 12), (14, 12)):
        t.put(x, y, (240, 240, 255))
    t.put(13, 10, OR[4])
    for (x, y) in ((13, 4), (11, 6), (15, 6)):
        t.put(x, y, LUNE[4])  # etoiles
    return fini(t)


def playa():
    t = toile()
    t.forme(grille(NOIX_COCO, 3, 7), NOIX)
    for x in range(5, 13):
        t.put(x, 7, CHAIR[3])
    for x in range(4, 14):
        t.put(x, 8, CHAIR[2])
    for (x, y) in ((11, 6), (12, 5), (12, 4), (13, 3), (14, 2)):
        t.put(x, y, ROUGE[3] if y % 2 else (240, 240, 240))  # paille
    t.put(7, 3, OR[4]); t.put(6, 4, OR[3]); t.put(8, 4, OR[3]); t.put(7, 5, OR[2])  # petit soleil
    return fini(t)


def pomme_macabre():
    t = toile()
    t.forme(grille(POMME_G, 3, 3), POMME, reflet=[(5, 6), (5, 7)])
    t.put(8, 3, FEUILLE[1]); t.put(8, 4, FEUILLE[1]); t.put(10, 4, FEUILLE[3])
    for (x, y) in ((7, 8), (10, 8), (8, 11), (9, 11)):
        t.put(x, y, VERT_N[4])  # petit crane lumineux
    return fini(t)


ICONES = {
    'effect_armure_squelette_de_base': armure_base,
    'effect_armure_squelettique': armure_squelettique,
    'effect_armure_roi_squelette': armure_roi,
    'effect_necromancien': necromancien,
    'effect_guerrier_necromancien': guerrier_necromancien,
    'effectortie': ortie,
    'effectdelafleuredeloublie': oubli,
    'effectpotiondelafleuredelune': fleur_lune,
    'effectplaya': playa,
    'pomme_macabre_effect': pomme_macabre,
}


def main():
    sortie = sys.argv[1] if len(sys.argv) > 1 else None
    avant = {}
    if sortie:
        from PIL import Image
        for n in ICONES:
            p = os.path.join(TEX, n + '.png')
            if os.path.exists(p):
                avant[n] = Image.open(p).convert('RGBA')
    for n, f in ICONES.items():
        f().image().save(os.path.join(TEX, n + '.png'))
    if sortie:
        from PIL import Image
        os.makedirs(sortie, exist_ok=True)
        out = Image.new('RGBA', (len(ICONES) * 80, 164), (50, 55, 65, 255))
        for i, n in enumerate(ICONES):
            if n in avant:
                out.paste(avant[n].resize((72, 72), Image.NEAREST), (i * 80 + 4, 4))
            im = Image.open(os.path.join(TEX, n + '.png')).convert('RGBA').resize((72, 72), Image.NEAREST)
            out.paste(im, (i * 80 + 4, 88), im)
        out.save(os.path.join(sortie, 'effets_avant_apres.png'))


if __name__ == '__main__':
    main()
