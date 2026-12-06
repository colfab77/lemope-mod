"""Planches d'apercu pour le joueur (nouvelles plantes, avant/apres, arbre des croisements).
Usage : python3 outils/agriculture/apercus.py <dossier>"""
import os
import sys
from PIL import Image, ImageDraw, ImageFont

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ICI)
from plantes import NOUVELLES, ANCIENNES  # noqa: E402
from objets import NOUVEAUX_OBJETS, ANCIENS_OBJETS  # noqa: E402

RACINE = os.path.abspath(os.path.join(ICI, '..', '..'))
A = os.path.join(RACINE, 'src/main/resources/assets/lemopemodv2/textures')
POLICE = '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'


def f(t):
    return ImageFont.truetype(POLICE, t)


def case(im, z, plante=True):
    c = Image.new('RGB', (16 * z, 16 * z), (118, 160, 205) if plante else (70, 74, 88))
    d = ImageDraw.Draw(c)
    if plante:
        d.rectangle([0, 15 * z, 16 * z, 16 * z], fill=(96, 62, 36))
    g = im.resize((16 * z, 16 * z), Image.NEAREST)
    c.paste(g, (0, 0), g)
    return c


NOUV = [('avoine', 'Avoine dorée', 'Base', ['graine_avoine', 'avoine', 'pain_avoine', 'bouillie_avoine']),
        ('tomate', 'Tomate rubis', 'Base', ['graine_tomate', 'tomate', 'soupe_tomate']),
        ('lavande', 'Lavande', 'Base', ['graine_lavande', 'brin_lavande', 'tisane_lavande']),
        ('piment', 'Piment de braise', 'Base', ['graine_piment', 'piment_braise', 'chili_braise']),
        ('courge', 'Courge lanterne', 'Hybride', ['graine_courge', 'courge_lanterne', 'soupe_courge']),
        ('sauge', "Sauge d'argent", 'Hybride', ['graine_sauge', 'feuille_sauge', 'elixir_sauge']),
        ('belladone', 'Belladone', 'Hybride', ['graine_belladone', 'baie_belladone', 'gouttes_belladone']),
        ('lys_givre', 'Lys de givre', 'Hybride', ['graine_lys_givre', 'petale_givre', 'elixir_givre']),
        ('orchidee', 'Orchidée arcanique', 'Rare', ['graine_orchidee', 'pollen_arcanique', 'elixir_arcanique']),
        ('rose_dragon', 'Rose-dragon', 'Rare', ['graine_rose_dragon', 'petale_ecarlate', 'elixir_dragon'])]


def planche_nouvelles(chemin):
    z = 6
    W = 300 + 4 * (16 * z + 10) + 30 + 4 * (16 * z + 10)
    H = 90 + len(NOUV) * (16 * z + 14)
    im = Image.new('RGB', (W, H), (34, 38, 48))
    d = ImageDraw.Draw(im)
    d.text((20, 18), "10 nouvelles plantes : 4 stades, graine, récolte, plat ou élixir", fill=(245, 235, 205), font=f(30))
    d.text((300, 62), "stade 1        stade 2        stade 3        mûre", fill=(190, 190, 200), font=f(18))
    d.text((300 + 4 * (16 * z + 10) + 30, 62), "graine         récolte        plat / élixir", fill=(190, 190, 200), font=f(18))
    y = 90
    couleurs = {'Base': (140, 200, 110), 'Hybride': (110, 180, 240), 'Rare': (220, 130, 255)}
    for k, nom, pal, objs in NOUV:
        d.text((20, y + 30), nom, fill=(240, 240, 240), font=f(24))
        d.text((20, y + 62), pal, fill=couleurs[pal], font=f(20))
        x = 300
        for s in range(4):
            im.paste(case(NOUVELLES[k](s).image(), z), (x, y))
            x += 16 * z + 10
        x += 30
        for o in objs:
            im.paste(case(NOUVEAUX_OBJETS[o]().image(), z, False), (x, y))
            x += 16 * z + 10
        y += 16 * z + 14
    im.save(chemin)


ANC = [('ortie', 'Ortie', 'ortie_phase2', ['ortieseed', 'feuilleortie', 'fibreortie', 'soupeortie']),
       ('mandragore', 'Mandragore', 'mangragore_phase2', ['mandragoreseed', 'mandragoreitem']),
       ('chevrefeuille', 'Chèvrefeuille', 'chevrefeille_phase3', ['chevrefeilleseed', 'feuille_chevrefeille', 'fleure_chevrefeille']),
       ('fleur_lune', 'Fleur de lune', 'fleure_de_lune_phase2', ['fleuredeluneseed', 'fleuredelunefruit', 'potiondefleurdelune']),
       ('fleur_etoile', "Fleur d'étoile", 'fleure_etoile_phase_2', ['grainefleureetoile', 'fruitfleureetoile']),
       ('gingembre', 'Gingembre', 'gingembre_phase2', ['gingembre']),
       ('menthe', 'Menthe', 'menthe_phase1', ['menthegraine', 'menthefeuille', 'medicamentalamenthe']),
       ('picenli', 'Pissenlit', 'picenli_phase_2', ['grainepicenlie', 'latexpicenlie', 'caffetdepicenlie', 'saladepicenlie', 'soupedepicenlie']),
       ('plante_dragon', 'Plante du dragon', 'platedudragon_phase1', ['grainedefleurededragon', 'gemdelafleurededragon']),
       ('riz', 'Riz', 'riz_phase3', ['rizseed', 'riz', 'rizbolle']),
       ('tige_or', "Tige d'or", 'tige_dor_phase1', ['tigedorfruit', 'racinedetigedor']),
       ('salade', 'Salade', 'salade_stage2', ['saladeseed', 'salade', 'saladesalade']),
       ('plantain', 'Plantain', 'plantain', ['plantainseed', 'feuilleplantain', 'saladedeplantain', 'essencedeplantain'])]

ANCIENS_TEX = {'ortieseed': 'ortie_seed', 'feuilleortie': 'feille_ortie', 'fibreortie': 'fibre_ortie', 'soupeortie': 'soupe_hortie',
               'mandragoreseed': 'mangragore_seed', 'mandragoreitem': 'mangragore', 'chevrefeilleseed': 'graine_de_chevrefeille',
               'feuille_chevrefeille': 'chevrefeille_feuille', 'fleure_chevrefeille': 'chevrefeille_fleure', 'fleuredeluneseed': 'fleure_de_lune_seed',
               'fleuredelunefruit': 'fleure_de_lune_fruit', 'potiondefleurdelune': 'potion_de_fleure_de_lune', 'grainefleureetoile': 'graine_fleure_etoile',
               'fruitfleureetoile': 'fruit_fleure_etoile', 'gingembre': 'gingembre', 'menthegraine': 'graine_menthe', 'menthefeuille': 'menthe_feuille',
               'medicamentalamenthe': 'medicament_a_la_menthe', 'grainepicenlie': 'graine_picenli', 'latexpicenlie': 'latex_picenlie',
               'caffetdepicenlie': 'caffe_de_picenlie', 'saladepicenlie': 'salade_picenli', 'soupedepicenlie': 'soupe_picenli',
               'grainedefleurededragon': 'grainedefleurededragon', 'gemdelafleurededragon': 'gem_de_la_fleure_de_dragon', 'rizseed': 'riz_seed',
               'riz': 'riz', 'rizbolle': 'bolle_de_riz', 'tigedorfruit': 'tige_dor_fruit', 'racinedetigedor': 'racine_dor_fruit',
               'saladeseed': 'salade_seed', 'salade': 'salade', 'saladesalade': 'salade_salade', 'plantainseed': 'graine_plantain',
               'feuilleplantain': 'feuille_plantain', 'saladedeplantain': 'salade_de_plantain', 'essencedeplantain': 'huille_essenciel_de_plantain',
               'gogifruit': 'baie_de_gogi'}


def ancien(chemin):
    im = Image.open(chemin).convert('RGBA')
    w, h = im.size
    if h > w:
        im = im.crop((0, 0, w, w))
    return im.resize((16, 16), Image.NEAREST) if im.size != (16, 16) else im


def planche_avant_apres(chemin):
    z = 5
    cw = 16 * z + 8
    W = 260 + 6 * cw + 40 + 6 * cw
    H = 100 + len(ANC) * (16 * z + 12)
    im = Image.new('RGB', (W, H), (34, 38, 48))
    d = ImageDraw.Draw(im)
    d.text((20, 18), "Plantes déjà présentes : avant / après", fill=(245, 235, 205), font=f(30))
    d.text((260, 64), "AVANT (plante mûre + objets)", fill=(230, 140, 120), font=f(20))
    d.text((260 + 6 * cw + 40, 64), "APRÈS (plante mûre + objets)", fill=(140, 220, 130), font=f(20))
    y = 100
    for k, nom, tex, objs in ANC:
        d.text((20, y + 30), nom, fill=(240, 240, 240), font=f(22))
        x = 260
        im.paste(case(ancien(os.path.join(A, 'blocks', tex + '.png')), z), (x, y))
        x += cw
        for o in objs[:5]:
            im.paste(case(ancien(os.path.join(A, 'items', ANCIENS_TEX[o] + '.png')), z, False), (x, y))
            x += cw
        x = 260 + 6 * cw + 40
        fn, n = ANCIENNES[k]
        im.paste(case(fn(n - 1).image(), z), (x, y))
        x += cw
        for o in objs[:5]:
            im.paste(case(ANCIENS_OBJETS[o]().image(), z, False), (x, y))
            x += cw
        y += 16 * z + 12
    im.save(chemin)


def planche_stades_anciennes(chemin):
    z = 5
    cw = 16 * z + 8
    W = 260 + 4 * cw
    H = 70 + len(ANC) * (16 * z + 12)
    im = Image.new('RGB', (W, H), (34, 38, 48))
    d = ImageDraw.Draw(im)
    d.text((20, 18), "Stades redessinés", fill=(245, 235, 205), font=f(28))
    y = 70
    for k, nom, _, _ in ANC:
        d.text((20, y + 30), nom, fill=(240, 240, 240), font=f(22))
        fn, n = ANCIENNES[k]
        x = 260
        for s in range(n):
            im.paste(case(fn(s).image(), z), (x, y))
            x += cw
        y += 16 * z + 12
    im.save(chemin)


ARBRE = [('ble', 'riz', 'avoine', 30), ('carotte', 'betterave', 'tomate', 30), ('menthe', 'picenli', 'lavande', 30), ('gingembre', 'tomate', 'piment', 25),
         ('tomate', 'fleur_lune', 'courge', 20), ('lavande', 'menthe', 'sauge', 25), ('ortie', 'mandragore', 'belladone', 20),
         ('fleur_etoile', 'lavande', 'lys_givre', 20), ('lys_givre', 'sauge', 'orchidee', 10), ('piment', 'plante_dragon', 'rose_dragon', 10)]
NOMS = {'ble': 'Blé', 'riz': 'Riz', 'carotte': 'Carotte', 'betterave': 'Betterave', 'menthe': 'Menthe', 'picenli': 'Pissenlit', 'gingembre': 'Gingembre',
        'fleur_lune': 'Fleur de lune', 'ortie': 'Ortie', 'mandragore': 'Mandragore', 'fleur_etoile': "Fleur d'étoile", 'plante_dragon': 'Plante du dragon'}
NOMS.update({k: n for k, n, _, _ in NOUV})


def icone_plante(k):
    if k in NOUVELLES:
        return NOUVELLES[k](3).image()
    if k in ANCIENNES:
        fn, n = ANCIENNES[k]
        return fn(n - 1).image()
    van = {'ble': 'wheat_stage7', 'carotte': 'carrots_stage3', 'betterave': 'beetroots_stage3'}
    t = Image.new('RGBA', (16, 16))
    d = ImageDraw.Draw(t)
    col = {'ble': (220, 190, 80), 'carotte': (240, 140, 40), 'betterave': (170, 40, 60)}[k]
    for x in (3, 7, 11):
        d.line([(x, 15), (x, 6)], fill=(80, 150, 50))
        d.rectangle([x - 1, 4, x + 1, 7], fill=col)
    return t


def planche_croisements(chemin):
    z = 5
    cw = 16 * z
    H = 90 + len(ARBRE) * (cw + 18)
    W = 1250
    im = Image.new('RGB', (W, H), (34, 38, 48))
    d = ImageDraw.Draw(im)
    d.text((20, 18), "Croisements : parent + parent → nouvelle plante (chance par essai)", fill=(245, 235, 205), font=f(28))
    y = 80
    for a, b, c, pct in ARBRE:
        x = 30
        for k in (a, b):
            im.paste(case(icone_plante(k), z), (x, y))
            d.text((x + cw + 10, y + cw // 2 - 12), NOMS[k], fill=(230, 230, 230), font=f(20))
            x += 330
            if k == a:
                d.text((x - 50, y + cw // 2 - 20), "+", fill=(255, 255, 255), font=f(34))
        d.text((x - 40, y + cw // 2 - 20), "→", fill=(255, 220, 120), font=f(34))
        im.paste(case(icone_plante(c), z), (x + 10, y))
        d.text((x + cw + 25, y + cw // 2 - 12), "%s  (%d %%)" % (NOMS[c], pct), fill=(170, 230, 150), font=f(22))
        y += cw + 18
    im.save(chemin)


if __name__ == '__main__':
    dest = sys.argv[1] if len(sys.argv) > 1 else '/tmp'
    os.makedirs(dest, exist_ok=True)
    planche_nouvelles(os.path.join(dest, 'nouvelles_plantes.png'))
    planche_avant_apres(os.path.join(dest, 'avant_apres.png'))
    planche_stades_anciennes(os.path.join(dest, 'stades_plantes_existantes.png'))
    planche_croisements(os.path.join(dest, 'croisements.png'))
    print('apercus dans', dest)


POT = [('fraise', 'Fraisier', 'Base', ['graine_fraise', 'fraise', 'confiture_fraise']),
       ('myrtille', 'Myrtillier', 'Base', ['graine_myrtille', 'myrtille', 'tarte_myrtille']),
       ('oignon', 'Oignon', 'Base', ['graine_oignon', 'oignon', 'soupe_oignon']), ('ail', 'Ail', 'Base', ['graine_ail', 'gousse_ail', 'pain_ail']),
       ('chou', 'Chou', 'Base', ['graine_chou', 'chou', 'soupe_chou']), ('mais', 'Maïs', 'Base', ['graine_mais', 'epi_mais', 'pop_corn', 'pain_mais']),
       ('haricot', 'Haricot', 'Base', ['graine_haricot', 'haricots', 'cassoulet']), ('radis', 'Radis', 'Base', ['graine_radis', 'radis', 'salade_radis']),
       ('orge', 'Orge', 'Base', ['graine_orge', 'orge', 'galette_orge']), ('coton', 'Cotonnier', 'Base', ['graine_coton', 'coton']),
       ('lin', 'Lin', 'Base', ['graine_lin', 'fibre_lin', 'toile_lin']), ('camomille', 'Camomille', 'Base', ['graine_camomille', 'fleur_camomille', 'tisane_camomille']),
       ('the', 'Théier', 'Hybride', ['graine_the', 'feuille_the', 'tasse_the']), ('houblon', 'Houblon', 'Hybride', ['graine_houblon', 'cone_houblon']),
       ('raisin', 'Vigne', 'Hybride', ['graine_raisin', 'grappe_raisin', 'jus_raisin'])]


def planche_potager(chemin):
    from plantes2 import POTAGER
    from objets2 import POTAGER_OBJETS
    z = 5
    cw = 16 * z + 8
    W = 260 + 4 * cw + 30 + 4 * cw
    H = 90 + len(POT) * (16 * z + 10)
    im = Image.new('RGB', (W, H), (34, 38, 48))
    d = ImageDraw.Draw(im)
    d.text((20, 18), "Le potager : 15 plantes (stades, graine, récolte, plats)", fill=(245, 235, 205), font=f(28))
    y = 80
    coul = {'Base': (140, 200, 110), 'Hybride': (110, 180, 240)}
    for k, nom, pal, objs in POT:
        d.text((20, y + 20), nom, fill=(240, 240, 240), font=f(22))
        d.text((20, y + 50), pal, fill=coul[pal], font=f(18))
        x = 260
        for s in range(4):
            im.paste(case(POTAGER[k](s).image(), z), (x, y))
            x += cw
        x += 30
        for o in objs:
            im.paste(case(POTAGER_OBJETS[o]().image(), z, False), (x, y))
            x += cw
        y += 16 * z + 10
    im.save(chemin)


def planche_outils(chemin):
    from objets2 import POTAGER_OBJETS as O, TEXTURES_BLOCS as T
    from objets import fiole
    z = 6
    cw = 16 * z + 12
    groupes = [("Outils", ['faucille', 'arrosoir', 'sac_graines', 'herbier']),
               ("Engrais des peuples", ['fumier', 'cendre_dragon', 'compost_verdoyant', 'guano_rat']),
               ("Miels de la ruche", ['miel_fleurs', 'miel_lavande', 'miel_arcanique']),
               ("Essences (alambic)", ['essence_vie', 'essence_feu', 'essence_givre', 'essence_arcane', 'essence_ombre']),
               ("Blocs (textures)", ['T:terreau', 'T:terreau_laboure', 'T:ruche_face_pleine', 'T:ruche_cote', 'T:cuivre', 'T:fonte'])]
    W = 330 + 6 * cw
    H = 80 + len(groupes) * (16 * z + 20)
    im = Image.new('RGB', (W, H), (34, 38, 48))
    d = ImageDraw.Draw(im)
    d.text((20, 18), "Outils, engrais, miels, essences, blocs", fill=(245, 235, 205), font=f(28))
    y = 76
    for titre, ids in groupes:
        d.text((20, y + 36), titre, fill=(240, 240, 240), font=f(22))
        x = 330
        for i in ids:
            img = T[i[2:]]().image() if i.startswith('T:') else O[i]().image()
            im.paste(case(img, z, False), (x, y))
            x += cw
        y += 16 * z + 20
    im.save(chemin)


def planche_blocs_3d(chemin):
    """Petit rendu en perspective des nouveaux blocs (cube texture) pour donner une idee en jeu."""
    from objets2 import TEXTURES_BLOCS as T
    z = 8

    def cube(haut, gauche, droite):
        s = 16 * z
        im = Image.new('RGBA', (2 * s, 2 * s), (0, 0, 0, 0))
        import numpy as np  # noqa
        for (tex, coins, ombre) in ((haut, [(s, 0), (2 * s, s // 2), (s, s), (0, s // 2)], 1.0),
                                    (gauche, [(0, s // 2), (s, s), (s, 2 * s), (0, 3 * s // 2)], 0.75),
                                    (droite, [(s, s), (2 * s, s // 2), (2 * s, 3 * s // 2), (s, 2 * s)], 0.6)):
            t = tex.resize((s, s), Image.NEAREST)
            t = Image.eval(t.convert('RGB'), lambda v: int(v * ombre)).convert('RGBA')
            (x0, y0), (x1, y1), (x2, y2), (x3, y3) = coins
            # transformation affine : (0,0)->c0, (s,0)->c1, (0,s)->c3
            a = (x1 - x0) / s
            b = (x3 - x0) / s
            c = (y1 - y0) / s
            dd = (y3 - y0) / s
            det = a * dd - b * c
            inv = (dd / det, -b / det, (b * y0 - dd * x0) / det, -c / det, a / det, (c * x0 - a * y0) / det)
            m = Image.new('L', (2 * s, 2 * s), 0)
            ImageDraw.Draw(m).polygon(coins, fill=255)
            w = t.transform((2 * s, 2 * s), Image.AFFINE, inv, Image.NEAREST)
            im.paste(w, (0, 0), m)
        return im
    blocs = [("Terreau labouré", T['terreau_laboure'](), T['terreau'](), T['terreau']()),
             ("Ruche d'herboriste", T['ruche_haut'](), T['ruche_face_pleine'](), T['ruche_cote']())]
    W, H = 900, 420
    im = Image.new('RGB', (W, H), (118, 160, 205))
    d = ImageDraw.Draw(im)
    x = 60
    for nom, h, g, dr in blocs:
        c = cube(h.image(), g.image(), dr.image())
        im.paste(c, (x, 60), c)
        d.text((x + 40, 350), nom, fill=(255, 255, 255), font=f(24))
        x += 420
    im.save(chemin)


if __name__ == '__main__' and len(sys.argv) > 2 and sys.argv[2] == 'potager':
    dest = sys.argv[1]
    planche_potager(os.path.join(dest, 'potager_plantes.png'))
    planche_outils(os.path.join(dest, 'outils_engrais_miels_essences.png'))
    planche_blocs_3d(os.path.join(dest, 'terreau_ruche.png'))
    print('potager ok')
