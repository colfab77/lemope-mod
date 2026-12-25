"""Apiculture : textures et modeles des insectes, du filet, des cadres, rayons, miels et produits ; recettes ; tags de fleurs.
Usage : python3 outils/agriculture/apiculture.py"""
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ICI)
from pixel import Toile, ramp, ellipse  # noqa: E402
from objets import ascii, fini  # noqa: E402
from objets2 import pot  # noqa: E402
import fabriquer as F  # noqa: E402

A = F.A
DATA = os.path.join(F.RACINE, 'src/main/resources/data')
D = os.path.join(DATA, 'lemopemodv2/recipes')


# --- insectes (calque 0 teinte par l'espece, calque 1 : ailes, rayures, yeux) ---
def corps(reine):
    t = Toile()
    G = ramp('#e8e8e8', ecart=0.12)
    if reine:
        t.forme(ellipse(8, 10, 3, 4.6), G)
    else:
        t.forme(ellipse(8, 10, 2.5, 3.6), G)
    t.forme(ellipse(8, 5, 2, 1.6), G)
    return fini(t, 0.5)


def details(reine):
    t = Toile()
    aile = ramp('#d8ecff', ecart=0.1)
    for (cx, cy) in ((4.5, 7), (11.5, 7)):
        t.forme(ellipse(cx, cy, 2.6, 2.0), aile)
    noir = (34, 26, 20)
    bas = 14 if reine else 13
    for y in range(9, bas, 2):
        for x in range(6, 11):
            if (x - 8) ** 2 / 9 + (y - 10) ** 2 / 21 <= 1:
                t.put(x, y, noir)
    t.put(7, 5, noir)
    t.put(9, 5, noir)
    if reine:
        ascii(t, ["o.o.o", "ooooo"], {'o': (242, 196, 64)}, dx=6, dy=1)
    else:
        t.put(6, 3, noir)
        t.put(10, 3, noir)
    return t


def filet():
    t = Toile()
    M = ramp('#8a6236')
    t.ligne([(2, 14), (9, 7)], M[2])
    t.ligne([(3, 14), (10, 7)], M[1])
    N = ramp('#eeeeee', ecart=0.1)
    pts = ellipse(11, 5, 4, 4)
    for (x, y) in pts:
        bord = (x - 11) ** 2 + (y - 5) ** 2 >= 9
        t.put(x, y, N[1] if bord else (N[3] if (x + y) % 2 else None))
    return fini(t)


def cadre(bois, cire):
    t = Toile()
    B = ramp(bois)
    C = ramp(cire, ecart=0.18)
    for x in range(3, 13):
        for y in range(2, 15):
            if x in (3, 12) or y in (2, 14):
                t.put(x, y, B[2] if x != 3 and y != 2 else B[3])
            else:
                t.put(x, y, C[3] if (x + (y // 2) % 2) % 2 == 0 else C[2])
    return fini(t)


def rayon(couleur):
    t = Toile()
    C = ramp(couleur, ecart=0.22)
    pts = [(x, y) for y in range(3, 14) for x in range(2, 15) if abs(x - 8) + abs(y - 8) * 0.6 <= 7]
    t.forme(pts, C)
    for (x, y) in pts:
        if (x % 3 == 0 and y % 2 == 0) or (x % 3 == 1 and y % 2 == 1 and x > 3):
            t.put(x, y, C[4])
    for (x, y) in ((5, 6), (9, 5), (11, 9), (6, 11)):
        t.put(x, y, C[1])
    return fini(t)


def cire():
    t = Toile()
    C = ramp('#f2d36a', ecart=0.15)
    t.forme([(x, y) for x in range(3, 13) for y in range(6, 12)], C)
    t.ligne([(3, 6), (12, 6)], C[4])
    t.ligne([(8, 6), (8, 11)], C[1])
    return fini(t)


def ecaille():
    t = Toile()
    for (cx, cy, c) in ((5, 6, '#ff8ac8'), (11, 6, '#b45cff'), (6, 11, '#ffd34a'), (10, 11, '#5ad0ff')):
        t.forme(ellipse(cx, cy, 2.5, 2.5), ramp(c))
        t.put(cx, cy, ramp('#ffffff')[4])
    return fini(t)


def cocon():
    t = Toile()
    S = ramp('#f4f0e2', ecart=0.1)
    t.forme(ellipse(8, 8, 3.6, 5.5), S)
    for y in range(4, 13, 2):
        t.ligne([(5, y), (11, y + 1)], S[1])
    t.ligne([(8, 1), (8, 3)], S[2])
    return fini(t)


def poussiere():
    t = Toile()
    L = ramp('#c8ff50', ecart=0.25)
    t.forme(ellipse(8, 10, 5, 3), L)
    for (x, y) in ((4, 4), (11, 3), (8, 6), (13, 7), (2, 8)):
        t.put(x, y, L[4])
    return fini(t)


def pollen():
    """Un petit tas de pollen dore, avec quelques grains autour."""
    t = Toile()
    P = ramp('#f6c62a', ecart=0.2)
    t.forme(ellipse(8, 11, 5.5, 3), P)
    t.forme(ellipse(8, 9, 3, 2.4), P)
    for (x, y, n) in ((6, 9, 4), (9, 8, 4), (11, 11, 3), (5, 12, 1), (8, 12, 1), (3, 6, 3), (12, 5, 4), (7, 4, 3), (13, 8, 2)):
        t.put(x, y, P[n])
    return fini(t)


def gelee():
    t = Toile()
    G = ramp('#d8eef4', ecart=0.12)
    t.forme([(x, y) for x in range(5, 11) for y in range(5, 14)], G)
    t.forme([(x, y) for x in range(6, 10) for y in range(7, 13)], ramp('#fff2c8', ecart=0.15))
    t.forme([(x, y) for x in range(4, 12) for y in range(3, 5)], ramp('#f2c440'))
    return fini(t)


RAYONS = {'rayon_fleurs': '#f2a820', 'rayon_lavande': '#c8a0e8', 'rayon_arcanique': '#b45cff', 'rayon_sanctuaire': '#3ce080',
          'rayon_givre': '#a8dcff', 'rayon_ambre': '#d8782a', 'rayon_braise': '#e0401c'}
MIELS = {'miel_sanctuaire': ('#5ae08a', '#2e8a4a'), 'miel_givre': ('#bfe8ff', '#6aa8d8'), 'miel_ambre': ('#d8782a', '#8a4a1a'),
         'miel_braise': ('#ff5a2a', '#5a1a0a')}

OBJETS = {'filet_insectes': filet, 'cadre_ruche': lambda: cadre('#9a6a3a', '#d8b070'), 'cadre_cire': lambda: cadre('#9a6a3a', '#f2d36a'),
          'cadre_royal': lambda: cadre('#d9a93a', '#fff2c8'), 'cire_abeille': cire, 'ecaille_papillon': ecaille, 'cocon_soie': cocon,
          'poussiere_luciole': poussiere, 'gelee_royale': gelee, 'pollen_ruche': pollen}
for k, v in RAYONS.items():
    OBJETS[k] = (lambda c: lambda: rayon(c))(v)
for k, (c, cv) in MIELS.items():
    OBJETS[k] = (lambda c, cv: lambda: pot(c, cv))(c, cv)


def recettes():
    I = lambda s: {'tag': s[1:]} if s.startswith('#') else {'item': s if ':' in s else 'lemopemodv2:' + s}  # noqa: E731

    def af(nom, motif, cles, res, n=1):
        F.ecrire_json(os.path.join(D, 'api_%s.json' % nom), {'type': 'minecraft:crafting_shaped', 'pattern': motif,
                                                             'key': {k: I(v) for k, v in cles.items()},
                                                             'result': {'item': res if ':' in res else 'lemopemodv2:' + res, 'count': n}})

    def sf(nom, ing, res, n=1):
        F.ecrire_json(os.path.join(D, 'api_%s.json' % nom), {'type': 'minecraft:crafting_shapeless', 'ingredients': [I(i) for i in ing],
                                                             'result': {'item': res if ':' in res else 'lemopemodv2:' + res, 'count': n}})

    af('filet_insectes', ['  S', ' B ', 'B  '], {'S': 'minecraft:string', 'B': 'minecraft:stick'}, 'filet_insectes')
    af('filet_insectes_lin', ['  T', ' B ', 'B  '], {'T': 'toile_lin', 'B': 'minecraft:stick'}, 'filet_insectes')
    af('cadre_ruche', ['BBB', 'BSB', 'BBB'], {'B': 'minecraft:stick', 'S': 'minecraft:string'}, 'cadre_ruche')
    af('cadre_cire', ['BBB', 'BCB', 'BBB'], {'B': 'minecraft:stick', 'C': 'cire_abeille'}, 'cadre_cire')
    af('cadre_royal', ['OCO', 'CGC', 'OCO'], {'O': 'minecraft:gold_nugget', 'C': 'cire_abeille', 'G': 'gelee_royale'}, 'cadre_royal')
    for r, m in (('rayon_fleurs', 'miel_fleurs'), ('rayon_lavande', 'miel_lavande'), ('rayon_arcanique', 'miel_arcanique'),
                 ('rayon_sanctuaire', 'miel_sanctuaire'), ('rayon_givre', 'miel_givre'), ('rayon_ambre', 'miel_ambre'), ('rayon_braise', 'miel_braise')):
        sf(m + '_rayon', [r, 'minecraft:glass_bottle'], m)
    sf('cire_rayon', ['#lemopemodv2:rayons', '#lemopemodv2:rayons'], 'cire_abeille')
    sf('ficelle_cocon', ['cocon_soie'], 'minecraft:string', 3)
    af('glowstone_luciole', ['PP', 'PP'], {'P': 'poussiere_luciole'}, 'minecraft:glowstone_dust')
    af('bougie_cire', ['C', 'C', 'S'], {'C': 'cire_abeille', 'S': 'minecraft:stick'}, 'minecraft:torch', 8)
    af('rayon_miel_vanilla', ['RR', 'RR'], {'R': '#lemopemodv2:rayons'}, 'minecraft:honeycomb_block')
    F.ecrire_json(os.path.join(DATA, 'lemopemodv2/tags/items/rayons.json'), {'replace': False, 'values': ['lemopemodv2:' + r for r in RAYONS]})


# fleurs du mod reconnues par les abeilles de Minecraft (pollinisation, nids) : entrees optionnelles
FLEURS_MOD = ['irisbleu', 'irisblanche', 'irisjaune', 'irisorange', 'irisrose', 'irisrouge', 'irisverte', 'irisviolette', 'hibiscusbleu',
              'hibiscusrouge', 'plumbagobleu', 'plumbagoviollet_1', 'plumbagoviollet_2', 'avalvivantblanche', 'avalvivantbleu', 'avalvivantjaune',
              'avalvivantnoir', 'avalvivantrouge', 'avalvivantviolet', 'dentecielrouge', 'fleurerose_1', 'fleurerose_2', 'fleuredelotus',
              'fleurdeloublie', 'fleuredegivre', 'fleuredelunephase_2', 'fleureetoilephase_2', 'chevrefeillephase_2', 'piceliphase_2']


def tags():
    vals = [{'id': 'lemopemodv2:' + f, 'required': False} for f in FLEURS_MOD]
    for genre in ('blocks', 'items'):
        F.ecrire_json(os.path.join(DATA, 'minecraft/tags/%s/flowers.json' % genre), {'replace': False, 'values': vals})
    petites = [v for v in vals if not v['id'].endswith('phase_2')]
    F.ecrire_json(os.path.join(DATA, 'minecraft/tags/blocks/small_flowers.json'), {'replace': False, 'values': petites})
    F.ecrire_json(os.path.join(DATA, 'minecraft/tags/items/small_flowers.json'), {'replace': False, 'values': petites})


def main():
    os.makedirs(F.TEX_I, exist_ok=True)
    for reine, nom in ((True, 'insecte_reine'), (False, 'insecte_male')):
        corps(reine).image().save(os.path.join(F.TEX_I, nom + '.png'))
        details(reine).image().save(os.path.join(F.TEX_I, nom + '_details.png'))
        F.ecrire_json(os.path.join(A, 'models/item', nom + '.json'), {'parent': 'item/generated', 'textures': {
            'layer0': 'lemopemodv2:items/cultures/' + nom, 'layer1': 'lemopemodv2:items/cultures/' + nom + '_details'}})
    for nom, f in OBJETS.items():
        f().image().save(os.path.join(F.TEX_I, nom + '.png'))
        F.modele_objet(nom, nom)
    recettes()
    tags()
    print('apiculture ecrite')


if __name__ == '__main__':
    main()
