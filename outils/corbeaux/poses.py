"""Poses des apercus (degres ; + sur X = bras vers l'avant)."""
from scene import miroir


def vol():
    p = {'corps': (2, 0, 0, 0, 0, 0), 'cou': (-26, 0, 0, 0, 0, 0), 'tete': (20, 0, 0, 0, 0, 0), 'queue': (5, 0, 0, 0, 0, 0)}
    miroir(p, 'patte', (-60, 0, 0, 0, 2, 2)); miroir(p, 'aile', (0, 0, 14, 0, 0, 0)); miroir(p, 'aile3', (0, 0, -14, 0, 0, 0))
    return p


def debout(rang):
    p = {'tete': (0, 0, 0, 0, 0, 0)}
    if rang == 'rodeur':
        p.update({'torse': (-10, 0, 0, 0, 0, 0), 'cou': (8, 0, 0, 0, 0, 0), 'bras_r': (18, 0, -22, 0, 0, 0), 'avbras_r': (62, 0, 0, 0, 0, 0), 'arme': (-40, 0, 0, 0, 0, 0),
                  'bras_l': (-14, 0, 30, 0, 0, 0), 'avbras_l': (54, 0, 0, 0, 0, 0), 'arme_g': (-10, 0, 0, 0, 0, 0),
                  'cuisse_l': (22, 0, 0, 0, 0, 0), 'cuisse_r': (-14, 0, 0, 0, 0, 0)})
    else:
        p.update({'bras_r': (14, 0, -16, 0, 0, 0), 'avbras_r': (56, 0, 8, 0, 0, 0), 'arme': (-70, 0, 8, 0, 0, 0), 'bras_l': (-4, 0, 14, 0, 0, 0), 'avbras_l': (22, 0, 0, 0, 0, 0)})
    if rang == 'enfumeuse':
        p.update({'bras_l': (30, 0, 26, 0, 0, 0), 'avbras_l': (70, 0, 0, 0, 0, 0), 'arme_g': (80, 0, 0, 0, 0, 0)})
    return p


def repos():
    return {'cou': (-24, 0, 0, 0, 0, 0), 'tete': (22, 0, 0, 0, 0, 0)}


def assis(rang='harponneur'):
    """A cheval sur le corbeau : cuisses ecartees, harpon en avant."""
    p = {'torse': (-6, 0, 0, 0, 0, 0), 'cou': (8, 0, 0, 0, 0, 0), 'bras_r': (112, 0, -38, 0, 0, 0), 'avbras_r': (34, 0, 0, 0, 0, 0), 'arme': (-226, 0, 0, 0, 0, 0),
         'bras_l': (44, 0, 6, 0, 0, 0), 'avbras_l': (34, 0, 0, 0, 0, 0), 'pagne': (50, 0, 0, 0, 0, 0), 'cape': (-24, 0, 0, 0, 0, 0), 'cape_fumee': (-20, 0, 0, 0, 0, 0)}
    miroir(p, 'cuisse', (34, 0, 34, 0, 0, 0)); miroir(p, 'tibia', (-30, 0, -26, 0, 0, 0)); miroir(p, 'pied', (10, 0, 0, 0, 0, 0))
    return p
