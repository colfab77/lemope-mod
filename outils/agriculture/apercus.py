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
