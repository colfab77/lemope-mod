"""Decoupe des textures 16x16 dessinees par le proprietaire (20 decembre 2026).

La planche `sources/planche_gemini.jpeg` (1024x1024) contient 34 cases de 6x6 ; chaque case est un dessin de 16x16
pixels agrandi (environ 8,7 pixels d'ecran par pixel).
`tronc_argentfeuille.png` et `ecailles_dragon.png` ont aussi ete envoyes a part, en 16x16 ; ils sont gardes dans
sources/ mais on prend ceux de la grande planche, plus proches de la description (ecorce argentee, ecailles en eventail).

    from tuiles import tuile ; tuile('planches_bambou')  ->  Image RGBA 16x16
"""
import os

from PIL import Image, ImageFilter

ICI = os.path.dirname(os.path.abspath(__file__))
SOURCES = os.path.join(ICI, 'sources')

# ordre des cases de la planche, ligne par ligne
PLANCHE = [
    ['tronc_argentfeuille', 'tronc_argentfeuille_dessus', 'planches_argentfeuille', 'feuilles_argentfeuille', 'bois_blanchi_glyphe', 'pierre_sylve'],
    ['portail_autel', 'brique_forteresse_naine', 'pierre_runique_gravee', 'tronc_pin_de_fer', 'planches_pin_de_fer', 'dalle_de_forge'],
    ['grille_rivets', 'terre_craquelee_rouge', 'planches_recup', 'tole_rouillee', 'caisse_poudre', 'ecailles_dragon'],
    ['roche_de_nid', 'os_geant', 'paille_de_nid', 'bambou_geant', 'planches_bambou', 'tuile_toit'],
    ['papier_shoji', 'gravier_ratisse', 'glace_ancienne', 'brique_de_neige', 'givrelithe', 'tronc_sapin_neige'],
    ['fourrure_yeti', 'gres_dunes_taille', 'toile_tente_fennec', 'tapis_fennec'],
]
A_PART = ()   # textures a prendre dans un fichier 16x16 a part plutot que sur la planche

_X0, _PAS, _COTE = 16, 170.6, 139   # position de la premiere case, ecart entre cases, taille d'une case (pixels)
_planche = None
_cache = {}


def _case(ligne, col):
    """Reduction de la case en 16x16 : moyenne de chaque gros pixel, puis un peu de nettete pour garder les fentes et les joints."""
    global _planche
    if _planche is None:
        _planche = Image.open(os.path.join(SOURCES, 'planche_gemini.jpeg')).convert('RGB')
    x0, y0 = int(_X0 + col * _PAS), int(_X0 + ligne * _PAS)
    case = _planche.crop((x0, y0, x0 + _COTE, y0 + _COTE))
    return case.resize((16, 16), Image.BOX).filter(ImageFilter.UnsharpMask(1, 120, 0)).convert('RGBA')


def part_de_blanc(nom):
    """Pour chaque pixel 16x16 : la part de fond blanc dans la case (sert aux trous des feuilles)."""
    for l, rang in enumerate(PLANCHE):
        if nom in rang:
            tuile(nom)
            x0, y0 = int(_X0 + rang.index(nom) * _PAS), int(_X0 + l * _PAS)
            case = _planche.crop((x0, y0, x0 + _COTE, y0 + _COTE)).convert('L')
            blanc = case.point(lambda v: 255 if v > 232 else 0)
            return blanc.resize((16, 16), Image.BOX)
    raise KeyError(nom)


def tuile(nom):
    """La texture 16x16 de ce nom (une copie, qu'on peut modifier)."""
    if nom not in _cache:
        if nom in A_PART:
            _cache[nom] = Image.open(os.path.join(SOURCES, nom + '.png')).convert('RGBA')
        else:
            for l, rang in enumerate(PLANCHE):
                if nom in rang:
                    _cache[nom] = _case(l, rang.index(nom))
                    break
            else:
                raise KeyError(nom)
    return _cache[nom].copy()


def noms():
    return [n for rang in PLANCHE for n in rang]
