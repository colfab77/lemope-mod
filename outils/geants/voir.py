"""Planches des geants et des trolls : python3 outils/geants/voir.py DOSSIER   (depuis la racine)"""
import importlib.util
import os
import sys
from multiprocessing import Pool
from PIL import Image
import matieres_geants  # noqa: F401
import vikings
import trolls
_s = importlib.util.spec_from_file_location('voir_epique', os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'epique', 'voir.py'))
V = importlib.util.module_from_spec(_s)
_s.loader.exec_module(V)

# nom : (fabrique, agrandissement en jeu, titre)
TOUS = {
    'jarl': (vikings.jarl, 1.5, 'Le Jarl'), 'guerriere': (vikings.guerriere, 1.36, 'La Guerrière au bouclier'), 'berserker': (vikings.berserker, 1.4, "Le Berserker à l'ancre"),
    'mousse': (trolls.mousse, 1.15, 'Troll moussu'), 'deux': (trolls.deux, 1.25, 'Troll à deux têtes'), 'marais': (trolls.marais, 1.0, 'Troll passeur'),
}
T = (640, 720)


def r(x=0, y=0, z=0, px=0, py=0, pz=0):
    return (x, y, z, px, py, pz)


MARCHE = {'cuisse_l': r(26), 'tibia_l': r(-20), 'cuisse_r': r(-20), 'tibia_r': r(-14), 'pied_r': r(10), 'torse': r(-5, 7), 'cou': r(4, -6), 'bras_l': r(-20), 'cape': r(-10)}
POSES = {
    'jarl': ('coup de hache', {'torse': r(-8, 20), 'cou': r(6, -16), 'bras_r': r(120, 0, -14), 'avbras_r': r(6), 'arme': r(-22, 0, -14), 'bras_l': r(34, 0, 8), 'avbras_l': r(20), 'machoire': r(-9),
                              'cuisse_l': r(24), 'tibia_l': r(-24), 'cuisse_r': r(-18), 'cape': r(-16)}),
    'guerriere': ('charge à la lance', {'torse': r(-16, 18), 'cou': r(14, -16), 'bras_r': r(8, 0, 4), 'avbras_r': r(24), 'arme': r(-76, 0, -14), 'bras_l': r(30), 'avbras_l': r(-14),
                                   'cuisse_l': r(36), 'tibia_l': r(-34), 'cuisse_r': r(-26), 'tibia_r': r(-16), 'cape': r(-30), 'voile': r(40)}),
    'berserker': ('fracas de l’ancre', {'torse': r(12, 10), 'cou': r(4, -8), 'tete': r(6), 'machoire': r(-12), 'bras_r': r(140, 0, -20), 'avbras_r': r(20), 'arme': r(-138, 0, -14), 'bras_l': r(20, 0, 46),
                                      'avbras_l': r(10), 'cuisse_l': r(16), 'tibia_l': r(-16), 'cuisse_r': r(-10), 'cape': r(-14)}),
    'mousse': ('coup de souche', {'torse': r(16, 12), 'cou': r(-8, -8), 'machoire': r(-24), 'bras_r': r(120, 0, -24), 'avbras_r': r(10), 'arme': r(-112, 0, -14), 'bras_l': r(-14, 0, 34), 'avbras_l': r(10), 'cuisse_l': r(14), 'tibia_l': r(-14),
                                  'queue': r(30)}),
    'deux': ('les deux têtes se disputent', {'cou': r(0, -34, 4), 'cou2': r(6, 40, 4), 'machoire': r(-26), 'machoire2': r(-14), 'tete2': r(8), 'bras_l': r(6, 0, 40), 'avbras_l': r(34), 'torse': r(2)}),
    'marais': ('il réclame le péage', {'bras_l': r(52, 0, 44), 'avbras_l': r(-6), 'main_l': r(20, 0, -20), 'tete': r(0, 0, 10), 'machoire': r(-12), 'cou': r(6), 'lanterne': r(8)}),
}


def _vue(job):
    nom, pierre, pose, yaw, pitch, avec, cadre = job
    f, e, _ = TOUS[nom]
    m = f(True) if pierre else f()
    k = 1 if cadre is None else cadre[2]                              # gros plan : rendu agrandi puis recadre
    im = V.vue(m, pose, [], yaw, pitch, (T[0] * k, T[1] * k), V.peint(m), V.joueur([(38 if e > 1.3 else 30) + 14 / e, 0, -18 / e], 1 / e) if avec else None)
    if cadre:
        x, y = int(cadre[0] * T[0] * k - T[0] / 2), int(cadre[1] * T[1] * k - T[1] / 2)
        im = im.crop((x, y, x + T[0], y + T[1]))
    return im


CADRES = {'jarl': (0.50, 0.36, 3), 'guerriere': (0.51, 0.45, 4), 'berserker': (0.50, 0.24, 3), 'mousse': (0.44, 0.36, 2), 'deux': (0.52, 0.27, 2), 'marais': (0.38, 0.42, 2)}


def cases(nom):
    troll = nom in ('mousse', 'deux', 'marais')
    titre, pose = POSES[nom]
    marche = {k: v for k, v in MARCHE.items() if not (troll and k in ('torse', 'cou'))}
    c = [(TOUS[nom][2], (nom, 0, None, 30, -6, True, None)), ('face', (nom, 0, None, 0, -3, False, None)), ('profil', (nom, 0, None, 90, -3, False, None)), ('dos', (nom, 0, None, 212, -12, False, None)),
         ('le visage de près', (nom, 0, None, 24, -3, False, CADRES[nom])), (titre, (nom, 0, pose, 34, -4, False, None)), ('marche', (nom, 0, marche, 58, -4, False, None))]
    c.append(('changé en pierre au soleil', (nom, 1, None, 34, -8, False, None)) if troll else ('vu de l’autre côté', (nom, 0, None, -52, -6, False, None)))
    return c


def _seul(job):
    """Une creature a l'echelle commune (pixels par bloc fixes), fond transparent simule par la couleur de fond."""
    nom, ppb = job
    import numpy as np
    from formes_epique import agrandir
    if nom == 'joueur':
        m, t = V.joueur([0, 0, 0]), None
    elif nom == 'yeti':
        import yeti_corne
        m = yeti_corne.build()
    else:
        f, e, _ = TOUS[nom]
        m = agrandir(f(), e)
    t = V.peint(m)
    if nom not in ('joueur', 'yeti'):                                 # agrandir() ne change pas la densite : on repeint a la taille d'origine
        f, e, _ = TOUS[nom]
        n = f()
        t = V.peint(n)
        for b1, b2 in zip(m.bones, n.bones):
            for c1, c2 in zip(b1.cubes, b2.cubes):
                c1.uv = c2.uv
    from rendu import view_matrix
    q = [v for a in V.geo.world_quads(m) for v in a[0]]
    cam = np.array(q) @ view_matrix(26, -5).T
    lo, hi = cam.min(0), cam.max(0)
    w, h = (hi[0] - lo[0]) * ppb / 16, (hi[1] - lo[1]) * ppb / 16
    im = V.vue(m, None, [], 26, -5, (int(w / 0.9) + 1, int(h / 0.86) + 1), t)

    def tenu(b):                                                      # la taille annoncee ne compte pas l'arme
        while b:
            if b.name in ('arme', 'hotte'):
                return True
            b = m.by_name[b.parent] if b.parent else None
    hors = {id(c) for b in m.bones if tenu(b) for c in b.cubes}
    ys = [v[1] for v4, _, c in V.geo.world_quads(m) if id(c) not in hors for v in v4]
    return im, int(h * 0.07 / 0.86), (max(ys) - min(ys)) / 16


def echelle(d, images, noms):
    from PIL import ImageDraw, ImageFont
    H = max(i.size[1] for i, _, _ in images) + 90
    W = sum(int(i.size[0] * 0.97) for i, _, _ in images) + 40
    o = Image.new('RGB', (W, H), V.FOND)
    x, dr = 20, ImageDraw.Draw(o)
    for (im, bas, haut), nom in zip(images, noms):
        o.paste(im, (x, H - 80 - im.size[1] + bas))
        for k, (tx, t) in enumerate(((nom, 20), ('%.1f blocs' % haut, 16))):
            dr.text((x + im.size[0] / 2, H - 62 + k * 26), tx, fill=(236, 226, 190), font=ImageFont.truetype(V.POLICE, t), anchor='ma')
        x += int(im.size[0] * 0.97)
    o.save(d + '/tous_a_l_echelle.png')
    print('->', d + '/tous_a_l_echelle.png', o.size)


def main(d):
    os.makedirs(d, exist_ok=True)
    noms = sys.argv[2:] or list(TOUS)
    jobs = [(n, c) for n in noms for c in cases(n)]
    with Pool() as p:
        im = p.map(_vue, [c[1] for _, c in jobs], chunksize=1)
        for n in noms:
            V.planche('%s/%s.png' % (d, n), [(c[0], i) for (k, c), i in zip(jobs, im) if k == n], 4)
        if len(sys.argv) < 3:
            liste = ['joueur', 'marais', 'mousse', 'deux', 'berserker', 'guerriere', 'jarl']
            titres = {'joueur': 'Joueur'}
            if importlib.util.find_spec('yeti_corne'):
                liste.insert(4, 'yeti')
                titres['yeti'] = 'Yéti cyclope'
            echelle(d, p.map(_seul, [(n, 62) for n in liste], chunksize=1), [titres.get(n) or TOUS[n][2] for n in liste])


if __name__ == '__main__':
    main(sys.argv[1])
