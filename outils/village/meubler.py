"""Rend habitables les batiments des niveaux 3 a 5 (niveaux.py) : escaliers, meubles, lits, lumieres, puis verifie et ecrit les plans du mod.

    python3 outils/village/meubler.py [dossier des planches] [batiment...] [3|4|5]      (depuis la racine)

Tout est pose par regles : jamais dans un passage, toujours contre un mur, et on verifie apres chaque meuble qu'on peut encore aller partout.
"""
import os
import random
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fabriquer import A, B, BATIMENTS, MOD, icone, parcours, planche, sombres, verifie  # noqa: E402,F401
from niveaux import AGES, ORDRE, mur, percer  # noqa: E402
from plan import DIRS, OPPOSE  # noqa: E402

HORIZ = [(n, d[0], d[2]) for n, d in DIRS.items()]
LITS = {'maison_a': {3: 5, 4: 6, 5: 8}, 'maison_b': {3: 5, 4: 6, 5: 8}}
# ce que le jeu demande a chaque batiment, au niveau 3, 4 et 5
BESOINS = {
    'maison_a': {'chest': (2, 3, 4), 'furnace': (1, 1, 2), 'crafting_table': (1, 1, 1)},
    'maison_b': {'chest': (2, 3, 4), 'furnace': (1, 1, 2), 'crafting_table': (1, 1, 1)},
    'hotel_de_ville': {'cartography_table': (1, 1, 2), 'lectern': (1, 2, 3), 'chest': (4, 6, 8)},
    'builder': {'crafting_table': (1, 2, 2), 'stonecutter': (1, 2, 3), 'chest': (6, 8, 10)},
    'entrepot': {MOD + 'controleur_tiroirs': (1, 1, 1), MOD + 'garde_manger': (1, 2, 3), 'chest': (22, 28, 36)},
    'bucheron': {'crafting_table': (1, 1, 1), 'stonecutter': (1, 1, 2), 'barrel': (2, 2, 3), 'chest': (3, 4, 6)},
    'fermier': {'composter': (1, 2, 2), 'barrel': (2, 2, 3), 'chest': (3, 4, 6)},
    'eleveur': {'loom': (1, 1, 2), 'cauldron': (2, 2, 2), 'chest': (3, 4, 6), 'hay_block': (4, 6, 8)},
    'mineur': {'blast_furnace': (2, 3, 4), 'chest': (3, 4, 6)},
    'pecheur': {'smoker': (1, 2, 2), 'barrel': (4, 5, 6), 'chest': (3, 4, 6), 'campfire': (1, 1, 1)},
    'garde': {'bell': (1, 1, 1), 'target': (1, 1, 2), 'smithing_table': (1, 1, 1), 'grindstone': (1, 1, 1), 'chest': (3, 4, 5)},
}
DECOR = {
    'maison_a': ('bookshelf', 'barrel', 'table', 'flower', 'bookshelf'), 'maison_b': ('bookshelf', 'barrel', 'table', 'flower', 'loom'),
    'hotel_de_ville': ('bookshelf', 'bookshelf', 'table', 'flower', 'bookshelf', 'banner'), 'builder': ('barrel', 'cartography_table', 'table', 'planks', 'bookshelf'),
    'entrepot': ('barrel', 'barrel', 'hay_block'), 'bucheron': ('log', 'barrel', 'table', 'log'), 'fermier': ('hay_block', 'barrel', 'table', 'composter'),
    'eleveur': ('hay_block', 'wool', 'barrel', 'table'), 'mineur': ('stone', 'barrel', 'table', 'anvil'), 'pecheur': ('barrel', 'table', 'barrel', 'bookshelf'),
    'garde': ('barrel', 'table', 'target', 'hay_block'),
}
TAPIS = {'hotel_de_ville': 'blue', 'maison_a': 'red', 'maison_b': 'green', 'garde': 'red', 'builder': 'orange'}


class Meubleur:
    def __init__(self, p, nom, n):
        self.p, self.nom, self.n = p, nom, n
        self.alea = random.Random(nom + str(n))
        self.garde = set()   # les cases a laisser libres : pieds et sorties d'escalier, portes
        self.maj()

    def maj(self):
        self.vus, self.debout, self.passe = parcours(self.p)
        self.facile = parcours(self.p, False)[0]   # sans echelle : les habitants n'y grimpent pas

    def couvert(self, q):
        p = self.p
        return (q[0], p.sol, q[2]) in p.b and any((q[0], h, q[2]) in p.b for h in range(q[1] + 2, p.taille[1]))

    # ---------------------------------------------------------------- les etages

    def pieces(self):
        """Les endroits fermes ou l'on tiendrait debout, mais qu'on n'atteint pas encore."""
        p, tout, r = self.p, set(), []
        for x in range(p.taille[0]):
            for z in range(p.taille[2]):
                for y in range(p.sol + 1, p.taille[1]):
                    q = (x, y, z)
                    if q not in self.vus and self.debout(q) and self.couvert(q):
                        tout.add(q)
        while tout:
            f = [tout.pop()]
            c = set(f)
            while f:
                x, y, z = f.pop()
                for _, a, b in HORIZ:
                    for h in (-1, 0, 1):
                        q = (x + a, y + h, z + b)
                        if q in tout:
                            tout.discard(q)
                            c.add(q)
                            f.append(q)
            if len(c) >= 5 and self.fermee(c):
                r.append(c)
        return sorted(r, key=lambda c: (min(q[1] for q in c), -len(c)))

    def fermee(self, c):
        """Dedans : l'air ne sort pas du terrain."""
        p = self.p
        f, v = list(c), set(c)
        while f:
            x, y, z = f.pop()
            for _, a, b in HORIZ:
                q = (x + a, y, z + b)
                if not p.dedans(q):
                    return False
                if q not in v and (q not in p.b or self.passe(q)):
                    v.add(q)
                    f.append(q)
            if len(v) > 900:
                return False
        return True

    def plancher(self, q):
        n = self.p.nom_en(q)
        return n.endswith('_planks') or n in ('polished_andesite', 'chiseled_stone_bricks')

    def monter(self, piece):
        """Un escalier droit si possible, sinon une echelle."""
        p, mieux = self.p, None
        for (x, y0, z) in self.vus:
            if (x, y0, z) in self.garde or not self.couvert((x, y0, z)) or (x, y0, z) in p.b:
                continue
            for F in {q[1] - 1 for q in piece}:
                n = F - y0 + 1
                if not 2 <= n <= 8:
                    continue
                for nom, a, b in HORIZ:
                    if (x - a, y0, z - b) not in self.vus or (x + a * n, F + 1, z + b * n) not in piece:
                        continue
                    ok, mur_ = True, 0
                    for i in range(n):
                        q = (x + a * i, y0 + i, z + b * i)
                        if q in p.b and not (i == n - 1 and self.plancher(q)):
                            ok = False
                            break
                        for h in range(1, 4 if i < n - 1 else 3):
                            t = (q[0], q[1] + h, q[2])
                            if t in p.b and not (t[1] == F and self.plancher(t)):
                                ok = False
                        mur_ += p.plein((q[0] + b, q[1], q[2] + a)) or p.plein((q[0] - b, q[1], q[2] - a))
                        if not ok:
                            break
                    if ok:
                        note = mur_ * 2 - n - (0 if mur_ >= n - 1 else 6)
                        if mieux is None or note > mieux[0]:
                            mieux = (note, 'escalier', x, y0, z, a, b, n, nom, F)
        if mieux is None:
            for (x, y0, z) in self.vus:
                if (x, y0, z) in self.garde or not self.couvert((x, y0, z)) and (self.nom != 'bucheron' or not p.dedans((x, y0, z))) or (x, y0, z) in p.b:
                    continue
                for F in {q[1] - 1 for q in piece}:
                    if not 2 <= F - y0 + 1 <= 24 or (x, F + 1, z) not in piece:
                        continue
                    if any((x, h, z) in p.b and not self.plancher((x, h, z)) for h in range(y0, F + 1)):
                        continue
                    for nom, a, b in HORIZ:
                        if all(p.plein((x - a, h, z - b)) for h in range(y0, F + 1)) and self.debout((x + a, F + 1, z + b)):
                            note = -(F - y0) - 3 * ((x + a, y0, z + b) not in self.vus) + sum(p.plein((x + i, y0, z + j)) for _, i, j in HORIZ)
                            if mieux is None or note > mieux[0]:
                                mieux = (note, 'echelle', x, y0, z, a, b, F - y0 + 1, nom, F)
        if mieux is None:
            return False
        _, genre, x, y0, z, a, b, n, nom, F = mieux
        if genre == 'escalier':
            for i in range(n):
                p.set(x + a * i, y0 + i, z + b * i, B + '_stairs', facing=nom)
                if i < n - 1:
                    if (x + a * i, F, z + b * i) in p.b and F > y0 + i:
                        p.b.pop((x + a * i, F, z + b * i))
            self.garde |= {(x - a, y0, z - b), (x - 2 * a, y0, z - 2 * b), (x + a * n, F + 1, z + b * n), (x + a * (n + 1), F + 1, z + b * (n + 1))}
            for i in range(n):   # rien au bord du trou, ni sous les premieres marches
                self.garde.add((x + a * i, y0, z + b * i))
        else:
            for h in range(y0, F + 1):
                p.set(x, h, z, 'ladder', facing=nom, waterlogged=False)
            self.garde |= {(x + a, y0, z + b), (x + a, F + 1, z + b), (x, F + 1, z)}
        return True

    def percee(self, piece):
        """Une ouverture dans le mur entre un endroit qu'on atteint et cette piece."""
        p, mieux = self.p, None
        cx, cz = sum(q[0] for q in piece) / len(piece), sum(q[2] for q in piece) / len(piece)
        for (x, y, z) in self.vus:
            if not self.couvert((x, y, z)) or p.nom_en((x, y - 1, z)).endswith('_stairs') or p.nom_en((x, y, z)) == 'ladder':
                continue
            for _, a, b in HORIZ:
                for k in (2, 3, 4, 5):
                    if (x + a * k, y, z + b * k) not in piece:
                        continue
                    mil = [(x + a * i, y, z + b * i) for i in range(1, k)]
                    if any((q[0], y - 1, q[2]) not in p.b or p.nom_en(q) in ('chest', 'ladder', MOD + 'hotel_de_ville') or not p.plein((q[0], y - 1, q[2])) for q in mil):
                        break
                    noms = [p.nom_en((q[0], y + h, q[2])) for q in mil for h in (0, 1)]
                    if any('stairs' in m or 'door' in m or 'ladder' in m or 'hotel' in m for m in noms):
                        break
                    tenu = all((q[0], y + 2, q[2]) in p.b for q in mil)
                    note = -4 * k - 3 * sum('log' in m for m in noms) - 2 * sum('pane' in m for m in noms) - .5 * (abs(x - cx) + abs(z - cz)) + 3 * tenu - y * .5
                    if mieux is None or note > mieux[0]:
                        mieux = (note, mil, y, a, b)
                    break
        if mieux is None:
            return False
        _, mil, y, a, b = mieux
        larges = [0]
        if len(piece) >= 30:   # une grande salle merite une grande ouverture
            for c in (-1, 1):
                if all((q[0] + b * c, y - 1, q[2] + a * c) in p.b and 'log' not in p.nom_en((q[0] + b * c, y, q[2] + a * c)) and 'hotel' not in p.nom_en((q[0] + b * c, y, q[2] + a * c)) for q in mil):
                    larges.append(c)
        for q in mil:
            for c in larges:
                for h in (0, 1):
                    p.b.pop((q[0] + b * c, y + h, q[2] + a * c), None)
                self.garde.add((q[0] + b * c, y, q[2] + a * c))
        for i in (0, len(mil) + 1):
            self.garde.add((mil[0][0] + a * (i - 1), y, mil[0][2] + b * (i - 1)))
        p.fen = [f_ for f_ in p.fen if f_[:3] not in {(q[0], y + h, q[2]) for q in mil for h in (0, 1)}]
        return True

    def etages(self):
        rates = []
        for _ in range(40):
            self.maj()
            l = self.pieces()
            fait = False
            for c in l:
                if self.percee(c) or self.monter(c):
                    fait = True
                    break
            if not fait:
                rates = [(min(q[1] for q in c), len(c)) for c in l if len(c) > 12 and (min(q[1] for q in c) < 30 or self.nom == 'garde') or min(q[1] for q in c) < 9 and len(c) > 6]   # un petit comble ferme ne gene personne
                break
        self.maj()
        return rates

    # ---------------------------------------------------------------- les meubles

    def places(self, haut=1):
        """Les cases libres, dedans, contre un mur : (case, cote ou regarde le meuble)."""
        p, r = self.p, []
        for q in self.vus:
            x, y, z = q
            if q in p.b or q in self.garde or not self.couvert(q) or any((x, y + h, z) in p.b for h in range(1, haut + 1)):
                continue
            if any(p.nom_en((x + a, y + h, z + b)).endswith(('_door', 'ladder')) for _, a, b in HORIZ for h in (0, -1)):
                continue
            d = p.nom_en((x, y - 1, z))
            if d.endswith(('_stairs', '_slab')) or d in ('ladder', 'air') or not p.plein((x, y - 1, z)):
                continue
            for nom, a, b in HORIZ:
                m = (x - a, y, z - b)
                if p.plein(m) and m in p.b and (x + a, y, z + b) in self.vus and p.nom_en(m) not in ('chest', 'barrel', 'hay_block', 'bookshelf'):
                    r.append((q, nom))
        r.sort()
        self.alea.shuffle(r)
        return r

    def essaie(self, blocs):
        """Pose, sauf si cela coupe un passage."""
        p = self.p
        if any(q in p.b or not p.dedans(q) or q in self.garde for q, _, _ in blocs):
            return False
        for q, n, e in blocs:
            p.set(*q, n, **e)
        vus, d, pa = parcours(p)
        pris = {q for q, _, _ in blocs}
        perdu = [q for q in self.vus - vus if q not in pris and (q[0], q[1] + 1, q[2]) not in pris]
        if any(n.endswith('_bed') and not any((q[0] + a, q[1], q[2] + b) in vus for _, a, b in HORIZ) for q, n, _ in blocs):
            perdu = True
        if perdu:
            for q, _, _ in blocs:
                p.b.pop(q)
            return False
        self.vus, self.debout, self.passe = vus, d, pa
        return True

    def bloc(self, q, f, n):
        """Un meuble d'apres son nom."""
        x, y, z = q
        dessus = (x, y + 1, z)
        court = n.split(':')[-1]
        if court in ('chest',):
            return [(q, n, dict(facing=f, type='single', waterlogged=False))]
        if court in ('furnace', 'smoker', 'blast_furnace'):
            return [(q, n, dict(facing=f, lit=False))]
        if court in ('stonecutter', 'loom'):
            return [(q, n, dict(facing=f))]
        if court == 'lectern':
            return [(q, n, dict(facing=f, has_book=False, powered=False))]
        if court == 'barrel':
            l = [(q, n, dict(facing='up', open=False))]
            if self.alea.random() < .4 and self.p.nom_en((x, y + 2, z)) == 'air':
                l.append((dessus, n, dict(facing=f, open=False)))
            return l
        if court == 'cauldron':
            return [(q, n, dict(level=3))]
        if court == 'composter':
            return [(q, n, dict(level=4))]
        if court == 'bell':
            return [(q, n, dict(attachment='floor', facing=f, powered=False))]
        if court == 'grindstone':
            return [(q, n, dict(face='floor', facing=f))]
        if court == 'hay_block':
            return [(q, n, dict(axis='y'))]
        if court == 'target':
            return [(q, n, dict(power=0))]
        if court == 'bookshelf':
            return [(q, n, {}), (dessus, n, {})]
        if court == 'log':
            return [(q, A + '_log', dict(axis='x' if f in ('north', 'south') else 'z'))]
        if court == 'planks':
            return [(q, B + '_planks', {}), (dessus, B + '_slab', {})]
        if court == 'wool':
            return [(q, self.alea.choice(('white', 'brown', 'green')) + '_wool', {})]
        if court == 'stone':
            return [(q, self.alea.choice(('iron_ore', 'coal_ore', 'cobblestone')), {})]
        if court == 'flower':
            return [(q, B + '_planks', {}), (dessus, 'potted_' + self.alea.choice(('poppy', 'fern', 'oxeye_daisy', 'cornflower')), {})]
        if court == 'table':
            return [(q, A + '_fence', {}), (dessus, TAPIS.get(self.nom, 'brown') + '_carpet', {})]
        if court == 'banner':
            return [(dessus, 'blue_wall_banner', dict(facing=f))]
        if court == 'anvil':
            return [(q, 'smithing_table', {})]
        if court in ('controleur_tiroirs', 'garde_manger'):
            return [(q, n, dict(self.modele(n), facing=f))]
        return [(q, n, {})]

    def modele(self, n):
        """L'etat d'un bloc du mod, repris du niveau 2."""
        import plan
        v = plan.lire('src/main/resources/data/lemopemodv2/structures/village/entrepot_2.nbt')
        return next(dict(e) for b, e in v.b.values() if b == n)

    def meuble(self, n, k=1, bas=False):
        """k exemplaires de ce meuble ; bas : le plus pres possible de l'entree. Rend combien il en manque."""
        while k > 0:
            l = self.places()
            if n.endswith('chest'):
                l = [(q, f) for q, f in l if (q[0], q[1] + 1, q[2]) not in self.p.b]
            if bas and n != 'bell':
                self.facile = parcours(self.p, False)[0]
                l = [t for t in l if t[0] in self.facile] or l
                l.sort(key=lambda t: t[0][1])
            if n == 'bell':
                l.sort(key=lambda t: -t[0][1])
            if not any(self.essaie(self.bloc(q, f, n)) for q, f in l[:120]):
                return k
            k -= 1
        return 0

    def lits(self, k):
        while k > 0:
            fait = False
            self.facile = parcours(self.p, False)[0]
            pl = self.places()
            for q, f in sorted([t for t in pl if t[0] in self.facile], key=lambda t: -min(t[0][1], self.p.sol + 5)) + sorted([t for t in pl if t[0] not in self.facile]):
                x, y, z = q
                for nom, a, b in HORIZ:
                    t = (x + a, y, z + b)
                    if t not in self.vus or not self.p.plein((x + a, y - 1, z + b)) or not (self.p.plein((x + 2 * a, y, z + 2 * b)) or self.p.plein((x + b + a, y, z + a + b))):
                        continue
                    c = self.alea.choice(('red', 'blue', 'green', 'white')) + '_bed'
                    if (x, y + 1, z) not in self.p.b and (t[0], y + 1, t[2]) not in self.p.b and self.essaie(
                            [(q, c, dict(facing=nom, part='foot', occupied=False)), (t, c, dict(facing=nom, part='head', occupied=False))]):
                        fait = True
                        break
                if fait:
                    break
            if not fait:
                return k
            k -= 1
        return 0

    # ---------------------------------------------------------------- la lumiere

    def lumieres(self):
        p = self.p
        for _ in range(400):
            self.maj()
            l = sombres(p, self.vus)
            if not l:
                return
            s = set(l)
            l.sort(key=lambda q: (-sum(abs(q[0] - r[0]) + abs(q[1] - r[1]) + abs(q[2] - r[2]) <= 6 for r in s), q))
            fait = False
            for x, y, z in l:
                c = next((h for h in range(y + 2, y + 9) if (x, h, z) in p.b), None)
                if c is None or p.nom_en((x, c, z)).endswith(('_carpet', 'lantern', '_door', 'ladder', '_pane', '_bed', '_trapdoor')):
                    continue
                if c - 1 >= y + 2 and (x, c - 1, z) not in p.b:
                    bas = min(c - 1, y + 4)
                    for h in range(bas + 1, c):
                        p.set(x, h, z, 'chain', axis='y', waterlogged=False)
                    p.set(x, bas, z, 'lantern', hanging=True, waterlogged=False)
                    fait = True
                else:
                    for nom, a, b in HORIZ:
                        if p.plein((x - a, y + 1, z - b)) and (x, y + 1, z) not in p.b:
                            p.set(x, y + 1, z, 'wall_torch', facing=nom)
                            fait = True
                            break
                if fait:
                    break
            if not fait:   # une lanterne posee au sol, dans un coin
                for q in l:
                    if q not in p.b and q not in self.garde and p.plein((q[0], q[1] - 1, q[2])):
                        p.set(*q, 'lantern', hanging=False, waterlogged=False)
                        fait = True
                        break
            if not fait:   # une torche sur un mur tout proche (sous un porche, par exemple)
                for x, y, z in l:
                    for dx, dz in ((a, b) for a in range(-2, 3) for b in range(-2, 3)):
                        for nom, a, b in HORIZ:
                            t = (x + dx, y + 1, z + dz)
                            if not fait and p.dedans(t) and t not in p.b and p.plein((t[0] - a, t[1], t[2] - b)):
                                p.set(*t, 'wall_torch', facing=nom)
                                fait = True
                    if fait:
                        break
            if not fait:
                return

    def milieu(self):
        """Le centre des grandes salles : des tables avec leurs bancs, ou des piles de tonneaux."""
        for q in sorted(self.vus, key=lambda q: (q[1], q[0] % 5, q[2] % 5, q)):
            x, y, z = q
            libre = lambda a, b: (x + a, y, z + b) in self.vus and (x + a, y, z + b) not in self.p.b and (x + a, y, z + b) not in self.garde and self.p.plein((x + a, y - 1, z + b))
            if not self.couvert(q) or not all(libre(a, b) for a in range(-2, 3) for b in range(-2, 3)):
                continue
            c = TAPIS.get(self.nom, 'brown') + '_carpet'
            if self.nom in ('entrepot', 'eleveur', 'fermier', 'mineur', 'bucheron'):
                l = [((x + a, y, z), 'barrel', dict(facing='up', open=False)) for a in (0, 1)] + [((x, y + 1, z), 'barrel', dict(facing='north', open=False))]
            else:
                l = [((x + a, y, z), A + '_fence', {}) for a in (-1, 0, 1)] + [((x + a, y + 1, z), c, {}) for a in (-1, 0, 1)]
                l += [((x + a, y, z + b), B + '_stairs', dict(facing='south' if b > 0 else 'north')) for a in (-1, 1) for b in (-1, 1)]
            if all((t[0][0], t[0][1] + 1, t[0][2]) not in self.p.b for t in l):
                self.essaie(l)

    def decor(self):
        """Des meubles selon la place : une piece vide fait triste, une piece pleine ne se traverse plus."""
        dedans = [q for q in self.vus if self.couvert(q)]
        k = len(dedans) // 11
        for i in range(k):
            self.meuble(DECOR[self.nom][i % len(DECOR[self.nom])])
        c = TAPIS.get(self.nom)
        if not c:
            return
        for y in sorted({q[1] for q in dedans}):   # un tapis au milieu des grandes pieces
            s = {q for q in self.vus if q[1] == y and q not in self.p.b and q not in self.garde and self.couvert(q) and self.p.plein((q[0], y - 1, q[2]))}
            coeur = [q for q in s if all((q[0] + a, y, q[2] + b) in s for a in (-1, 0, 1) for b in (-1, 0, 1))]
            for q in coeur:
                self.p.set(*q, c + '_carpet')
        self.maj()


def batir(nom, n):
    """Le plan complet d'un batiment, et la liste de ce qui ne va pas."""
    import plan
    p = ORDRE[nom](n)
    for q, v in list(p.b.items()):
        if v[0] == 'minecraft:CHAUX':
            mur(p, *q, 'chaux')
    percer(p)
    if nom == 'mineur':   # le puits, comme aux autres niveaux
        v = plan.lire('src/main/resources/data/lemopemodv2/structures/village/mineur_2.nbt')
        for x in range(4, 9):
            for z in range(4, 9):
                for y in (0, 1):
                    p.b.pop((x, y, z), None)
                    if (x, y, z) in v.b:
                        p.b[(x, y, z)] = v.b[(x, y, z)]
    p.taille = (p.taille[0], max(q[1] for q in p.b) + 2, p.taille[2])
    if nom == 'bucheron' and n == 5:   # l'echelle de la cabane, le long de l'arbre
        for y in range(1, 18):
            for z in ((12,) if y < 3 else (11,)):
                p.set(3, y, z, 'ladder', facing='south', waterlogged=False)
    m = Meubleur(p, nom, n)
    m.garde |= {(x, y + h, z + b) for (x, y, z), v in p.b.items() if v[0].endswith('_door') for b in (-1, 1, 2) for h in (0,)}
    pb = []
    rates = [c for c in m.etages() if not (nom == 'eleveur' and c[0] >= 7)]   # son grenier sous le toit reste ferme
    if rates:
        pb.append('pieces fermees %s' % rates)
    i = n - 3 if nom not in ('taverne', 'guilde') else n - 1
    lits = LITS.get(nom, {}).get(n, 0)
    r = m.lits(lits)
    if r:
        pb.append('%d lits sans place' % r)
    for b, k in BESOINS[nom].items():
        deja = sum(v[0].split(':')[1] == b.split(':')[-1] for v in p.b.values())
        if b == 'campfire' and deja:
            continue
        r = m.meuble(b, max(0, k[i] - deja), bas=b != 'chest')
        if r:
            pb.append('%d %s sans place' % (r, b))
    m.milieu()
    m.decor()
    m.lumieres()
    p.taille = (p.taille[0], max(q[1] for q in p.b) + 1, p.taille[2])
    p.raccords()
    pb += verifie(p, BATIMENTS[nom][2], {b.split(':')[-1]: k[i] for b, k in BESOINS[nom].items()}, lits)
    return p, pb, len([q for q in m.vus if m.couvert(q)])


def main():
    sortie = sys.argv[1] if len(sys.argv) > 1 else '/mnt/project-files/village/niveaux_3_4_5_meubles/'
    noms = [a for a in sys.argv[2:] if a in ORDRE] or list(ORDRE)
    ns = [int(a) for a in sys.argv[2:] if a.isdigit()] or [3, 4, 5]
    os.makedirs(sortie, exist_ok=True)
    erreurs = 0
    for nom in noms:
        for n in ns:
            p, pb, dedans = batir(nom, n)
            erreurs += len(pb)
            print('%-15s %d %-13s %5d blocs, %4d cases dedans  %s' % (nom, n, p.taille, len(p.b), dedans, ' ; '.join(pb) or 'ok'), flush=True)
            if not pb:
                p.ecrire('src/main/resources/data/lemopemodv2/structures/village/%s_%d.nbt' % (nom, n))
            p.ecrire(os.path.join(sortie, '%s_%d.nbt' % (nom, n)))
    return erreurs


if __name__ == '__main__':
    sys.exit(1 if main() else 0)
