"""Les tortues de metier : boites du modele (memes nombres que src/.../tortue/client/TortueMetierRendu.java).
Une boite : (piece, u, v, x, y, z, largeur, hauteur, profondeur). Texture 128x128 pour un plan de 64x64 (2 pixels par unite).
Reperes de Minecraft : y vers le bas, le sol est a y = 24, l'avant est z negatif."""

# piece : (pivot, angle x)
PIECES = {'carapace': ((0, 24, 0), 0), 'tete': ((0, 14, 0), 0), 'bras_g': ((3, 16, 0), -30), 'bras_d': ((-3, 16, 0), -30),
          'main_g': ((3, 16, 0), 0), 'main_d': ((-3, 16, 0), 0), 'jambe_d': ((2, 21, 0), 0), 'jambe_g': ((-2, 21, 0), 0), 'corps': ((0, 24, 0), 0)}

BASE = [('carapace', 0, 18, -3, -9, 3, 6, 6, 1), ('carapace', 0, 9, -4, -10, 2, 8, 8, 1), ('tete', 0, 0, -2, -4, -2, 4, 4, 4),
        ('tete', 16, 0, -1, -2, -3, 2, 2, 1), ('tete', 18, 10, -1, -4, 2, 2, 3, 1), ('tete', 17, 5, -1, -5, -1, 2, 1, 3),
        ('bras_g', 6, 28, 0, 0, 0, 1, 4, 2), ('bras_d', 29, 0, -1, 0, 0, 1, 4, 2), ('jambe_d', 0, 25, -5, 0, -1, 2, 3, 2),
        ('jambe_g', 23, 24, 3, 0, -1, 2, 3, 2), ('corps', 29, 6, -1, -10, 0, 2, 1, 2), ('corps', 13, 24, -2, -9, -2, 4, 5, 1),
        ('corps', 15, 15, -3, -9, -1, 6, 6, 3)]

EXTRA = {
    # chapeau de paille a fleurs, panier de fleurs au bras
    'tortue_jardiniere': [('tete', 0, 36, -4, -5, -4, 8, 1, 8), ('tete', 0, 46, -2, -7, -2, 4, 2, 4), ('tete', 17, 46, 2, -7, -3, 2, 2, 2),
                          ('main_g', 34, 36, 0, 3, -4, 3, 2, 4), ('main_g', 34, 43, 0, 1, -4, 3, 2, 4), ('main_g', 50, 36, 1, 0, -3, 1, 4, 1)],
    # coiffe de plumes, baton au lotus
    'tortue_chamane': [('tete', 0, 36, -3, -5, -3, 6, 2, 6), ('tete', 26, 36, -3, -10, 0, 6, 5, 0), ('main_d', 40, 36, -1, -6, -3, 1, 13, 1),
                       ('main_d', 46, 36, -2, -9, -4, 3, 3, 3), ('corps', 0, 46, -4, -10, -2, 8, 2, 5)],
    # beret et col de laine verdoyante, houlette
    'tortue_bergere': [('tete', 0, 36, -3, -6, -3, 6, 2, 6), ('tete', 26, 36, 1, -7, -1, 2, 1, 2), ('corps', 0, 46, -4, -10, -3, 8, 3, 6),
                       ('main_d', 40, 36, -1, -8, -3, 1, 15, 1), ('main_d', 46, 36, -1, -10, -5, 1, 2, 3), ('main_d', 46, 42, -1, -8, -6, 1, 2, 1)],
}


def faces(u, v, w, h, d):
    """Rectangles de texture d'une boite (plan 64x64), comme ModelRenderer."""
    return {'haut': (u + d, v, w, d), 'bas': (u + d + w, v, w, d), 'droite': (u, v + d, d, h), 'avant': (u + d, v + d, w, h),
            'gauche': (u + d + w, v + d, d, h), 'arriere': (u + d + w + d, v + d, w, h)}
