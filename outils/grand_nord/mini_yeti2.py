"""Mini yeti, version 2 : une autre espece de yeti que le Grand Yeti (il vit pres de lui pour sa protection).
On repart du modele d'origine du mod : petit corps-tete de fourrure bleu glace, longues oreilles, grands
yeux bleus, bouche rouge.  Ajouts : ventre clair, franges de poils, petites dents, mains et pieds bleu
nuit, bout des oreilles fonce, touffe sur la tete, queue en pompon.  Pas de cornes ni de cristaux
(ce sont les signes du Grand Yeti)."""
import nord  # noqa: F401
import simple
from geo import Model
from dragon import box, P

COULEURS = dict(fourrure=(178, 226, 240), fourrure2=(150, 206, 228), frange=(196, 234, 246), ventre=(236, 248, 252),
                peau=(70, 96, 150), oeil=(50, 130, 230), bouche=(150, 30, 44), blanc=(250, 250, 250), oreille=(110, 160, 210),
                interieur=(226, 170, 190))


def teinte():
    simple.teinte(**COULEURS)


def build():
    m = Model('mini_yeti')
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 5, 0])
    c = 'corps'
    m.cube(c, [-6, 5, -3.5], [12, 13, 7], 's_fourrure')
    m.cube(c, [-6.1, 3.6, -3.6], [12.2, 1.6, 7.2], 's_frange')
    m.cube(c, [-4, 5.2, -3.8], [8, 3.2, 0.4], 's_ventre')
    m.cube(c, [-2, 18, -2], [4, 1.5, 3], 's_fourrure2')                                # touffe sur la tete
    m.cube(c, [-1, 19.5, -1.5], [2, 1.5, 2], 's_fourrure2', pivot=[0, 19.5, -0.5], rotation=[-25, 0, 0])
    # visage
    for s in (1, -1):
        box(m, c, s, 1.0, 12.4, -3.8, 2.6, 2.6, 0.4, 's_oeil')
        box(m, c, s, 0.8, 15.2, -3.7, 3.0, 0.6, 0.3, 's_fourrure2')                     # sourcils de poils
    m.cube(c, [-0.8, 11.0, -3.9], [1.6, 1.0, 0.4], 's_peau')                            # nez
    m.cube(c, [-1.6, 8.8, -3.9], [3.2, 1.4, 0.4], 's_bouche')
    for s in (1, -1):
        box(m, c, s, 0.6, 9.4, -4.05, 0.6, 0.8, 0.3, 's_blanc')                        # petits crocs
    # longues oreilles (comme l'origine), bout fonce et interieur rose
    for s in (1, -1):
        o = 'oreille_' + ('l' if s > 0 else 'r')
        m.bone(o, c, P(s, 4.5, 17, -0.5), [-20, 0, s * -22])
        box(m, o, s, 3.5, 17, -1.5, 2.4, 7, 2, 's_fourrure')
        box(m, o, s, 3.6, 18, -1.7, 2.2, 5, 0.3, 's_interieur')
        box(m, o, s, 3.5, 24, -1.5, 2.4, 2, 2, 's_oreille')
    # bras courts, mains bleu nuit
    for s in (1, -1):
        b = 'bras_' + ('l' if s > 0 else 'r')
        m.bone(b, c, P(s, 6, 15, 0))
        box(m, b, s, 6, 8, -1.5, 2.6, 7.5, 3, 's_fourrure')
        box(m, b, s, 6.1, 9, -1.6, 2.6, 1.4, 3.2, 's_frange')
        box(m, b, s, 6.2, 6, -1.4, 2.4, 2, 2.8, 's_peau')
        j = 'jambe_' + ('l' if s > 0 else 'r')
        m.bone(j, 'root', P(s, 3, 5, 0))
        box(m, j, s, 1.2, 1.2, -1.8, 3.6, 4, 3.6, 's_fourrure')
        box(m, j, s, 1.0, 0, -3, 4, 1.4, 4.6, 's_peau')
    m.bone('queue', c, [0, 7, 3.5])
    m.cube('queue', [-1.5, 6, 3.4], [3, 3, 2.4], 's_ventre')
    return m
