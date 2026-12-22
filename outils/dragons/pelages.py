"""Pelages des dragons : 3 variantes de couleurs par dragon (meme modele, meme placement de texture).

Chaque variante donne une couleur cible par groupe de matieres ; toutes les matieres du groupe sont recolorees en gardant
leur luminosite relative (les ombres, reflets et motifs restent les memes). Fichiers : <nom>_p1.png ... et _p1_glow.png.
En jeu, le pelage est tire au hasard quand le dragon apparait.
"""
import texture

# groupe -> (matiere de reference, matieres recolorees)
GROUPES = {
    'corps': ('ecaille_clair', ('ecaille', 'ecaille_clair', 'ecaille_sombre', 'ventre', 'ventre_sombre', 'nageoire',
                                'plume', 'plume_milieu', 'acier')),
    'membrane': ('membrane', ('membrane',)),
    'accent': ('veine', ('veine', 'magma', 'magma_vif', 'oeil', 'cristal', 'plume_pointe')),
    'corne': ('corne', ('corne', 'corne_pointe', 'griffe', 'masque', 'lame', 'membrane_bord')),
}

# module -> [(nom du pelage, {groupe: couleur cible})]
VARIANTES = {
    'feu': [('Charbon', {'corps': (66, 60, 62), 'accent': (255, 150, 40), 'corne': (30, 26, 26)}),
            ('Or rouge', {'corps': (176, 96, 30), 'accent': (255, 220, 90), 'corne': (60, 30, 20)}),
            ('Flamme bleue', {'corps': (40, 46, 84), 'accent': (80, 170, 255), 'corne': (20, 24, 40), 'membrane': (30, 40, 96)})],
    'glace': [('Blanc polaire', {'corps': (190, 200, 216), 'corne': (70, 90, 120), 'membrane': (150, 170, 204)}),
              ('Aurore', {'corps': (30, 76, 72), 'accent': (120, 255, 170), 'corne': (30, 50, 50), 'membrane': (24, 60, 56)}),
              ('Amethyste', {'corps': (76, 48, 104), 'accent': (210, 140, 255), 'corne': (40, 30, 60), 'membrane': (56, 30, 80)})],
    'acier': [('Bronze', {'corps': (120, 84, 46), 'accent': (255, 170, 60), 'corne': (60, 40, 20)}),
              ('Acier bleui', {'corps': (44, 62, 100), 'accent': (90, 200, 255), 'corne': (24, 30, 44)}),
              ('Fer noir et or', {'corps': (34, 34, 36), 'accent': (255, 200, 70), 'corne': (84, 62, 22)})],
    'jungle': [('Orchidee', {'corps': (96, 52, 96), 'accent': (255, 120, 200), 'corne': (220, 180, 220), 'membrane': (80, 40, 76)}),
               ('Ecorce', {'corps': (96, 70, 42), 'accent': (230, 150, 50), 'corne': (70, 46, 22), 'membrane': (70, 50, 30)}),
               ('Lagon', {'corps': (30, 86, 84), 'accent': (120, 240, 200), 'corne': (210, 168, 40), 'membrane': (26, 70, 68)})],
    'sable': [('Gres rouge', {'corps': (136, 62, 40), 'accent': (255, 140, 60), 'membrane': (120, 50, 30)}),
              ('Obsidienne', {'corps': (44, 40, 50), 'accent': (255, 120, 40), 'corne': (90, 20, 20), 'membrane': (50, 30, 30)}),
              ('Os blanchi', {'corps': (196, 176, 136), 'accent': (255, 220, 120), 'membrane': (170, 140, 96)})],
    'sable_dore': [('Argent', {'corps': (184, 186, 196), 'corne': (40, 60, 150), 'accent': (140, 200, 255), 'membrane': (220, 226, 236)}),
                   ('Bronze sombre', {'corps': (124, 72, 30), 'corne': (40, 20, 16), 'accent': (255, 150, 50), 'membrane': (170, 120, 70)}),
                   ('Ivoire et jade', {'corps': (222, 206, 170), 'corne': (20, 100, 86), 'accent': (90, 255, 200), 'membrane': (240, 232, 210)})],
    'simoun': [('Faucon gris', {'corps': (96, 96, 104), 'corne': (206, 206, 216), 'accent': (255, 180, 80), 'membrane': (150, 150, 160)}),
               ('Rouge du desert', {'corps': (126, 42, 30), 'corne': (224, 174, 40), 'accent': (255, 120, 40), 'membrane': (200, 60, 30)}),
               ('Nuit', {'corps': (44, 40, 66), 'corne': (164, 144, 226), 'accent': (170, 140, 255), 'membrane': (70, 56, 130)})],
    'eau': [('Abysses', {'corps': (22, 26, 56), 'accent': (120, 110, 255), 'membrane': (16, 18, 46)}),
            ('Corail', {'corps': (116, 58, 54), 'accent': (255, 160, 120), 'membrane': (90, 40, 40)}),
            ('Lagon', {'corps': (40, 104, 104), 'accent': (180, 255, 230), 'membrane': (30, 80, 80)})],
    'vouivre': [('Sang', {'corps': (96, 24, 30), 'accent': (255, 80, 60), 'membrane': (70, 14, 18)}),
                ('Venin', {'corps': (32, 66, 42), 'accent': (200, 255, 60), 'membrane': (30, 56, 20)}),
                ('Spectre', {'corps': (124, 128, 146), 'accent': (140, 230, 255), 'membrane': (90, 96, 120)})],
    'wyverne': [('Tempete rouge', {'corps': (86, 42, 46), 'accent': (255, 110, 90), 'membrane': (70, 30, 34)}),
                ('Ciel clair', {'corps': (116, 136, 168), 'accent': (230, 250, 255), 'membrane': (90, 110, 140)}),
                ('Orage violet', {'corps': (64, 46, 92), 'accent': (210, 150, 255), 'membrane': (50, 34, 76)})],
    'nocturn': [('Nuit sans lune', {'corps': (30, 26, 34), 'membrane': (40, 22, 52)}),
                ('Sang royal', {'membrane': (96, 18, 34), 'accent': (255, 60, 70)}),
                ('Ombre pale', {'corps': (84, 76, 96), 'membrane': (70, 50, 90), 'accent': (200, 120, 255)})],
}


def _lum(c):
    return max(1.0, 0.3 * c[0] + 0.59 * c[1] + 0.11 * c[2])


def recolorer(P, cibles):
    """Nouvelle palette : chaque matiere d'un groupe prend la couleur cible, a sa luminosite relative a la reference."""
    Q = dict(P)
    for g, cible in cibles.items():
        ref, mats = GROUPES[g]
        if ref not in P:
            continue
        lr = _lum(P[ref])
        for k in mats:
            if k not in P:
                continue
            f = _lum(P[k]) / lr
            Q[k] = tuple(int(max(0, min(255, round(cible[i] * f)))) for i in range(3))
    return Q


def peindre(m, W, H, plist, cibles):
    """Peint le modele avec la palette recoloree, puis remet la palette d'origine."""
    avant = dict(texture.PAL)
    try:
        texture.PAL.update(recolorer(avant, cibles))
        return texture.paint(m, W, H, plist)
    finally:
        texture.PAL.clear()
        texture.PAL.update(avant)
