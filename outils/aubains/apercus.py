"""Planches des Aubains : python3 outils/aubains/apercus.py DOSSIER [compare rue cornu masque fele]"""
import multiprocessing
import os
import sys
import aubains as A
from scene import scene, acteur, planche, peint, joueur

HEROS = {'cornu': 'foret', 'masque': 'spores', 'fele': 'neige'}
TITRES = {'cornu': 'A. Les Cornus', 'masque': 'B. Les Masqués', 'fele': 'C. Les Fêlés'}
LIGNE = [('foret', 'forêt, charpentier'), ('neige', 'neige, garde'), ('desert', 'désert, marchand'), ('spores', 'spores, cuisinier'), ('cendre', 'cendre, forgeron')]


def un(typ, nom, x=0, z=0, ry=0, e=None, enfant=False):
    m = A.TYPES[typ](nom, not enfant)
    return acteur(m, peint(m), A.pose(typ, enfant), ('hotte', 'lanterne') if enfant else (), (e or 1) * A.ECHELLE[typ], (x, 0, z), (0, ry, 0))


def moi(x, z=0):
    j = joueur([0, 0, 0])
    return acteur(j, peint(j), None, (), 1, (x, 0, z))


def rogne(im, cotes=True):
    """Coupe le vide autour de l'image, en gardant la place du titre."""
    from PIL import Image, ImageChops
    x0, y0, x1, y1 = ImageChops.difference(im.convert('RGB'), Image.new('RGB', im.size, im.getpixel((2, 2))[:3])).getbbox()
    return im.crop((max(0, x0 - 40) if cotes else 0, max(0, y0 - 60), min(im.width, x1 + 40) if cotes else im.width, min(im.height, y1 + 30)))


def compare(d):
    ac = [un(t, HEROS[t], x, 0, 30) for t, x in (('cornu', -46), ('masque', -8), ('fele', 34))] + [moi(68)]
    planche(d + '/0_les_trois.png', [('Trois directions pour les Aubains, à la même échelle (le joueur est à droite)', rogne(scene(ac, 6, -6, (2100, 1300))))], 1)


def detail(d, typ):
    from PIL import Image
    a = un(typ, HEROS[typ])
    T = (475, 640)
    b = dict(a, caches=('cuisse', 'pagne', 'manteau', 'robe', 'arme', 'hotte', 'lanterne'))
    planche(d + '/h.png', [(TITRES[typ], scene([a], 34, -8, T)), ('profil', scene([a], 90, -3, T)), ('de dos', scene([a], 150, -10, T)), ('visage', scene([b], 30, -4, T))], 4)
    pas = {'cornu': 28, 'masque': 31, 'fele': 35}[typ]
    ac = [un(typ, n, (i - 3) * pas, 0, 28) for i, (n, _) in enumerate(LIGNE)] + [un(typ, HEROS[typ], 2 * pas - 4, -8, 28, .55, True), moi(2.85 * pas, 0)]
    planche(d + '/l.png', [('Né en forêt (charpentier), dans la neige (garde), au désert (marchand), dans les spores (cuisinier), dans la cendre (forgeron), puis un enfant et le joueur', rogne(scene(ac, 4, -5, (1900, 900)), False))], 1)
    h, l = Image.open(d + '/h.png'), Image.open(d + '/l.png')
    o = Image.new('RGB', (1900, h.height + l.height)); o.paste(h, (0, 0)); o.paste(l, (0, h.height))
    o.save('%s/%s.png' % (d, typ))
    os.remove(d + '/h.png'); os.remove(d + '/l.png')


def rue(d):
    """Les trois lignees ensemble, sur une place pavee avec un etal et un reverbere."""
    from geo import Model
    import random
    import matieres_aubains as MA
    MA.naissance('desert')
    m, g = Model('place'), random.Random(4)
    m.bone('root', None, [0, 0, 0])
    c = lambda x, y, z, a, b, l, mat, **k: m.cube('root', [x, y, z], [a, b, l], mat, **k)
    for i in range(-6, 6):
        for j in range(-4, 5):
            y = g.choice((0, .3, .6))
            c(i * 16 + (j % 2) * 8, -3 + y, j * 14, 15.6, 3, 13.6, 'a_pierre2' if g.random() < .7 else 'a_pierre')
    for x in (-34, 26):                                                  # etal
        for z in (34, 58):
            c(x, 0, z, 2.4, 38, 2.4, 'k_bois')
    c(-36, 12, 33, 66, 2.4, 27, 'k_bois'); c(-33, 0, 36, 60, 12, 2, 'k_bois')
    for k in range(9):
        m.segment('root', [-32 + k * 7.4, 41, 62], [0, -.28, -1], 38, 7.4, .8, 'a_tissu_net' if k % 2 else 'a_papier')
        m.segment('root', [-32 + k * 7.4, 30.6, 25.4], [0, -1, 0], 6, 7.4, .6, 'a_tissu_net' if k % 2 else 'a_papier')
    for k in range(6):
        c(-30 + k * 9.6, 14.4, 38, 7, 4, 9, 'k_sac' if k % 2 else 'k_cuir')
        for q in range(4):
            c(-29.4 + k * 9.6 + q % 2 * 3, 18, 39 + q // 2 * 3.4, 2.8, 2.4, 2.8, ('k_or', 'k_rubis', 'k_emeraude', 'k_os', 'k_saphir', 'k_braise')[k])
    for x in (-78, 72):                                                 # reverberes
        c(x - 3, 0, 27, 6, 4, 6, 'k_fer2'); c(x - 1.2, 4, 28.8, 2.4, 48, 2.4, 'k_fer2'); c(x - 3.6, 52, 26.4, 7.2, 1.6, 7.2, 'k_or2'); c(x - 2.6, 53.6, 27.4, 5.2, 7, 5.2, 'k_braise')
        c(x - 4, 60.4, 26, 8, 1.6, 8, 'k_or2'); c(x - 2, 62, 28, 4, 2.6, 4, 'k_or2')
    ac = [acteur(m, peint(m))]
    for t, n, x, z, ry, e, k in (('fele', 'neige', -74, 2, 26, 1, 1), ('cornu', 'spores', -46, 0, -22, 1, 0), ('masque', 'desert', -22, -4, 32, 1, 1), ('cornu', 'neige', -4, -34, 24, .55, 2),
                                 ('cornu', 'foret', 6, 8, -26, 1, 0), ('fele', 'cendre', 38, 2, 22, 1, 1), ('masque', 'spores', 30, -36, 24, .55, 2), ('cornu', 'desert', 60, -14, 30, 1, 1), ('masque', 'cendre', 84, -6, 24, 1, 1)):
        a = un(t, n, x, z, ry, e, k == 2)
        if k == 0:                                                       # mains libres : on voit le visage
            a['m'].by_name['arme'].cubes[:] = []
        ac.append(a)
    planche(d + '/0_dans_la_cite.png', [('Et si la cité mélangeait les trois ? (décor simple, juste pour l’ambiance)', rogne(scene(ac, 8, -14, (2600, 1700))))], 1)


def lance(d, q):
    if q == 'rue':
        return rue(d)
    if q == 'compare':
        return compare(d)
    s = d + '/_' + q
    os.makedirs(s, exist_ok=True)
    detail(s, q)
    os.replace('%s/%s.png' % (s, q), '%s/%s.png' % (d, {'cornu': 'A_cornus', 'masque': 'B_masques', 'fele': 'C_feles'}[q])); os.rmdir(s)


if __name__ == '__main__':
    os.makedirs(sys.argv[1], exist_ok=True)
    lots = [multiprocessing.Process(target=lance, args=(sys.argv[1], q)) for q in sys.argv[2:] or ['compare', 'rue', 'cornu', 'masque', 'fele']]
    [x.start() for x in lots]; [x.join() for x in lots]
    sys.exit(any(x.exitcode for x in lots))
