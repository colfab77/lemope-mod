"""Abominotouffe, version 2 : on garde le modele d'origine du mod (gros bloc de laine blanche, petite
frimousse devant, touffes sur les cotes, pattes rouges a frise) et on l'ameliore : plus grande, laine qui
pend en franges, petit mufle, petites cornes qui sortent de la laine, touffes sur le dos, queue pompon.
Tondue : meme bete, corps de peau rose-beige a poil ras ; petit : version bebe toute ronde."""
import nord  # noqa: F401
import simple
from geo import Model
from dragon import box, P, scale_bones

COULEURS = dict(laine=(240, 238, 230), laine2=(222, 220, 212), frange=(232, 230, 222), motif=(150, 52, 40), motif2=(232, 196, 120),
                sabot=(70, 52, 44), peau=(214, 170, 150), peau2=(200, 150, 132), poil=(206, 168, 146), nez=(120, 70, 66),
                oeil=(40, 30, 30), corne=(226, 212, 176), blanc=(250, 250, 250), joue=(236, 150, 150))


def teinte():
    simple.teinte(**COULEURS)


def bete(m, laine=True):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 10, 0])
    c = 'corps'
    if laine:
        m.cube(c, [-10.5, 5, -14], [21, 16, 27], 's_laine')
        m.cube(c, [-10.6, 2, -14.1], [21.2, 3, 27.2], 's_frange')                    # franges qui pendent
        for s in (1, -1):                                                            # grosses touffes des cotes (comme l'origine)
            box(m, c, s, 10.5, 9, -13, 4, 10, 10, 's_laine2')
            box(m, c, s, 10.5, 8, 2, 3, 9, 8, 's_laine2')
        for k, (x, z, t) in enumerate(((-5, -9, 7), (2, -2, 8), (-4, 5, 7))):        # touffes du dos
            m.cube(c, [x, 21, z], [t, 3, t], 's_laine2')
    else:
        m.cube(c, [-8, 6, -12], [16, 12, 23], 's_poil')
        m.cube(c, [-7, 18, -11], [14, 1, 21], 's_poil')
        for x, z in ((-4, -8), (1, -2), (-3, 4)):                                    # restes de laine
            m.cube(c, [x, 18.5, z], [4, 1.5, 4], 's_laine2')
    # tete : boule de laine devant, frimousse, mufle, petites cornes
    m.bone('tete', c, [0, 14, -13])
    h = 'tete'
    av = -17.5 if laine else -15.5
    m.cube(h, [-7, 7, av], [14, 12, 5], 's_laine' if laine else 's_poil')
    m.cube(h, [-4, 8, av - 0.4], [8, 6, 0.5], 's_peau')                               # visage
    m.cube(h, [-2.5, 7, av - 2.4], [5, 3.6, 2.4], 's_peau2')                          # mufle
    for s in (1, -1):
        box(m, h, s, 0.6, 9.6, av - 2.5, 0.8, 0.8, 0.2, 's_nez')
        box(m, h, s, 1.4, 11.6, av - 0.6, 1.6, 1.6, 0.4, 's_oeil')
        box(m, h, s, 2.4, 9.4, av - 0.5, 1.4, 0.8, 0.2, 's_joue')
        box(m, h, s, 6, 15, av + 1, 3, 1.6, 1.6, 's_corne')                           # cornes qui sortent de la laine
        box(m, h, s, 8.4, 15.6, av + 0.8, 1.4, 3, 1.4, 's_corne', pivot=P(s, 8.4, 15.6, av + 1.5), rotation=[-20, 0, s * -20])
        box(m, h, s, 7, 12, av + 1.5, 2.5, 1, 2, 's_peau')                            # oreilles
    if laine:
        m.cube(h, [-5, 17, av - 0.6], [10, 3, 4], 's_frange')                         # frange sur le front
    # pattes rouges a frise (le motif de l'origine) et sabots
    for nom, x, z in (('jambe_av', 5.5, -9), ('jambe_ar', 5.5, 8)):
        for s in (1, -1):
            b = nom + ('_l' if s > 0 else '_r')
            m.bone(b, c, P(s, x, 8, z))
            box(m, b, s, x - 2.5, 1.5, z - 2.5, 5, 7, 5, 's_motif')
            box(m, b, s, x - 2.7, 0, z - 2.7, 5.4, 1.6, 5.4, 's_sabot')
    m.bone('queue', c, [0, 14, 13])
    m.cube('queue', [-2, 11, 13], [4, 4, 4], 's_laine2' if laine else 's_poil')


def build(variante='laine'):
    m = Model('abominotouffe' + ('' if variante == 'laine' else '_' + variante))
    bete(m, laine=variante != 'tondu')
    if variante == 'petit':
        scale_bones(m, ['tete'], m.by_name['tete'].pivot, 1.3)
        for b in m.bones:
            if b.name.startswith('jambe'):
                scale_bones(m, [b.name], b.pivot, 1.15)
        scale_bones(m, [b.name for b in m.bones], [0, 0, 0], 0.45)
        m.by_name['root'].pivot = [0, 0, 0]
    return m
