"""Apercus des nouvelles betes du desert."""
import os
import sys
import commun  # noqa
import desert
import texture, dense2
from voir import quads, planche


def peint(m, bete, skin, D=2):
    W, H, pl = dense2.pack(m, D=D)
    desert.skin(bete, skin)
    return texture.paint(m, W, H, pl)


def scarabee(d):
    import scarabee as sc
    E = []
    for niv, nom in ((1, 'selle'), (2, 'caravane'), (3, 'marchand')):
        m = sc.build(niv)
        img, gl = peint(m, 'scarabee', sc.SKINS[niv % 4])
        E.append((quads(m), [img], [gl], 35, -18, 'Scarabee de bat - %s' % nom))
    m = sc.build(2)
    img, gl = peint(m, 'scarabee', 'carmin')
    E.append((quads(m), [img], [gl], 200, -14, 'caravane - arriere'))
    planche(os.path.join(d, 'scarabee_configs.png'), E, 820, 680, 2)
    E = []
    m = sc.build(0)
    for s in sc.SKINS:
        img, gl = peint(m, 'scarabee', s)
        E.append((quads(m), [img], [gl], 35, -18, s))
    planche(os.path.join(d, 'scarabee_skins.png'), E, 600, 500, 4)



def peint_f(m, pel, tis='sang'):
    import matieres
    W, H, pl = dense2.pack(m)
    matieres.variante(pel, tis)
    desert.skin('char', 'garance')
    return texture.paint(m, W, H, pl)


def gerboise(d):
    import gerboise as g
    E = []
    for niv, nom in ((0, 'sauvage'), (1, 'selle'), (2, 'messager')):
        m = g.build(niv)
        img, gl = peint_f(m, g.PELAGES[niv])
        E.append((quads(m), [img], [gl], 35, -14, 'Gerboise de course - %s' % nom))
    m = g.build(2)
    img, gl = peint_f(m, 'albinos')
    E.append((quads(m), [img], [gl], 90, -4, 'messager - profil'))
    planche(os.path.join(d, 'gerboise_configs.png'), E, 820, 680, 2)



def ver(d):
    import ver as v
    m = v.build()
    E = []
    for i, s in enumerate(v.SKINS):
        img, gl = peint(m, 'ver', s, D=1)
        E.append((quads(m), [img], [gl], (30, 90, 20, 200)[i], (-8, -4, -20, -10)[i], 'Ver des sables - %s' % s))
    planche(os.path.join(d, 'ver.png'), E, 700, 900, 4)



def ver_anim(d):
    import ver as v, anim_desert, anims
    A = anim_desert.ver()
    m = v.build()
    img, gl = peint(m, 'ver', 'dune', D=1)

    def hors_sable(q):
        return [x for x in q if max(p[1] for p in x[0]) > 0.3]
    E = []
    for nom, t in (('surgir', 0.95), ('idle', 1.0), ('attack', 0.35), ('attack', 0.62), ('cri', 1.0), ('death', 3.0)):
        E.append((hors_sable(quads(m, 0, anims.pose(A[nom], t))), [img], [gl], 40, -8, '%s t=%.2f' % (nom, t)))
    planche(os.path.join(d, 'ver_anim.png'), E, 560, 760, 6)
    E = []
    T = anim_desert.BOND_T
    for f in (0.08, 0.2, 0.32, 0.45, 0.6, 0.75):
        E.append((hors_sable(quads(m, 0, anims.pose(A['bond'], T * f))), [img], [gl], 90, -6, 'bond %d%%' % (f * 100)))
    planche(os.path.join(d, 'ver_bond.png'), E, 700, 520, 3)


def lezard(d):
    import lezard as lz
    E = []
    for i, s in enumerate(lz.SKINS):
        m = lz.build(i % 2)
        img, gl = peint(m, 'lezard', s)
        E.append((quads(m), [img], [gl], 35, -14, 'Lezard - %s%s' % (s, ' (selle)' if i % 2 else '')))
    planche(os.path.join(d, 'lezard.png'), E, 700, 520, 2)



def char(d):
    import char as ch
    E = []
    for i, s in enumerate(ch.SKINS):
        m = ch.build(1 + i % 2)
        img, gl = peint(m, 'char', s)
        E.append((quads(m), [img], [gl], (35, 200, 90, 330)[i], -12, 'Char a voile - %s%s' % (s, ' (cargo)' if i % 2 else '')))
    planche(os.path.join(d, 'char.png'), E, 600, 800, 4)


def char_pirate(d):
    import char_pirate as cp
    E = []
    for i, s in enumerate(cp.SKINS):
        m = cp.build(1 + i % 2)
        img, gl = peint(m, 'char_pirate', s)
        E.append((quads(m), [img], [gl], (35, 210, 120, 320)[i], -12, 'Char pirate - %s%s' % (s, ' (baliste)' if i % 2 else ' (pillard)')))
    planche(os.path.join(d, 'char_pirate.png'), E, 640, 800, 4)


if __name__ == '__main__':
    d = sys.argv[1]
    os.makedirs(d, exist_ok=True)
    for w in sys.argv[2:]:
        globals()[w](d)
