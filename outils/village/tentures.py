"""Les trois tentures de soie de la Filature : images, modeles, butins et noms.

    python3 outils/village/tentures.py [apercu.png]        (depuis la racine du depot)

Chaque tenture a quatre parties (seul, haut, milieu, bas) : posees l'une sous l'autre, elles n'en font qu'une. Code : village/Tenture.java.
"""
import importlib.util
import json
import sys

spec = importlib.util.spec_from_file_location('utilitaires', 'outils/utilitaires/fabriquer.py')
u = importlib.util.module_from_spec(spec)
spec.loader.exec_module(u)

P = (0, 0, 16, 16)
OR = [(112, 74, 24), (160, 112, 38), (206, 156, 62), (244, 208, 116)]
# fond (sombre, moyen, clair), bordure, araignee, marque sur son dos
SORTES = {'veuve': ('Tenture de la Veuve', [(96, 14, 20), (126, 20, 26), (150, 30, 32)], (24, 18, 24), (20, 16, 22), (232, 196, 90)),
          'argiope': ("Tenture de l'Argiope", [(196, 140, 24), (222, 168, 40), (240, 196, 72)], (40, 28, 18), (34, 24, 18), (250, 240, 210)),
          'fantome': ('Tenture du Fantôme', [(38, 52, 84), (50, 68, 106), (66, 88, 130)], (210, 222, 236), (226, 234, 244), (110, 190, 226))}
ARAIGNEE = ["................", "...#........#...", "..#..........#..", "..#..#.##.#..#..", "...##.####.##...", "......####......", "..###.####.###..", ".#...######...#.",
            "....###oo###....", "..##.##oo##.##..", ".#...######...#.", ".#..#.####.#..#.", "...#...##...#...", "...#........#...", "....#......#....", "................"]


def dessin(sorte, part):
    _, fond, bord, bete, marque = SORTES[sorte]

    def f(x, y):
        # la pointe du bas, avec sa frange doree
        creux = 11 + min(x, 15 - x) // 2 if part in ('seul', 'bas') else 99
        if y > creux + 1:
            return None
        if y == creux + 1:
            return OR[2 if x % 2 else 1]
        if y == creux:
            return bord
        if x in (0, 15) or part in ('seul', 'haut') and y == 0:
            return bord
        if x in (1, 14) or part in ('seul', 'haut') and y == 1:
            return OR[2 if (x + y) % 4 else 3]
        if part in ('seul', 'milieu'):
            c = ARAIGNEE[y + 1 if part == 'seul' and y < 15 else y][x]
            if c == '#':
                return bete
            if c == 'o':
                return marque
        elif part == 'haut':  # une toile qui descend de la barre
            dx, dy = x - 7.5, y - 1
            r = (dx * dx + dy * dy) ** 0.5
            if abs(dx) < 0.6 or abs(abs(dx) - dy) < 0.6 or abs(r - 5) < 0.45 or abs(r - 9) < 0.45 or abs(r - 13) < 0.45:
                return tuple((a + b * 2) // 3 for a, b in zip(fond[2], marque))
        elif y in (3, 7) and x % 2 == 0 or y == 5 and x % 4 == 1:
            return marque
        return fond[0 if (x + y * 3) % 7 == 0 else 2 if (x * 5 + y) % 6 == 0 else 1]
    return f


def pieces(part):
    e = []
    if part in ('seul', 'bas'):  # des lés de plus en plus longs vers le milieu
        for x in range(0, 16, 2):
            bas = 16 - (11 + min(x, 14 - x) // 2 + 2)
            e.append(u.cube((x, max(0, bas), 15), (x + 2, 16, 15.8), 't'))
    else:
        e.append(u.cube((0, 0, 15), (16, 16, 15.8), 't'))
    if part in ('seul', 'haut'):
        e.append(u.cube((0, 14.5, 14), (16, 16, 15.9), 'b', (0, 6, 16, 8)))
    return e


def main():
    u.image('tenture_barre', u.matiere(OR + [(255, 236, 170)], 7))
    noms = {}
    for s in SORTES:
        n = 'tenture_' + s
        noms['block.lemopemodv2.' + n] = SORTES[s][0]
        v = {}
        for part in ('seul', 'haut', 'milieu', 'bas'):
            u.image('%s_%s' % (n, part), dessin(s, part))
            u.modele('%s_%s' % (n, part), pieces(part), {'t': '%s_%s' % (n, part), 'b': 'tenture_barre'}, '%s_%s' % (n, part))
            for d, r in u.ROT.items():
                v['facing=%s,part=%s' % (d, part)] = dict({'model': '%sblock/%s_%s' % (u.M, n, part)}, **({'y': r} if r else {}))
        u.ecrire(u.A + '/blockstates/%s.json' % n, {'variants': v})
        u.ecrire(u.A + '/models/item/%s.json' % n, {'parent': 'item/generated', 'textures': {'layer0': '%sblocks/utilitaires/%s_seul' % (u.M, n)}})
        u.ecrire(u.D + '/loot_tables/blocks/%s.json' % n, {'type': 'minecraft:block', 'pools': [{
            'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': u.M + n}],
            'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
    p = u.A + '/lang/en_us.json'
    with open(p, encoding='utf-8') as f:
        d = json.load(f)
    d.update(noms)
    u.ecrire(p, d)
    if len(sys.argv) > 1:
        from PIL import Image
        out = Image.new('RGB', (640, 520), (120, 116, 108))
        for i, s in enumerate(SORTES):
            for y, part in ((0, 'haut'), (1, 'milieu'), (2, 'bas')):
                im = Image.open(u.A + '/textures/blocks/utilitaires/tenture_%s_%s.png' % (s, part)).resize((160, 160), 0)
                out.paste(im, (20 + i * 210, 20 + y * 160))
        out.save(sys.argv[1])


if __name__ == '__main__':
    main()
