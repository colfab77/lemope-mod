"""Planche du yeti cyclope : python3 outils/epique/voir_yeti.py DOSSIER   (depuis la racine)"""
import os
import sys
from multiprocessing import Pool
import yeti_corne as Y
from voir import sexe, vue, peint, planche, joueur, mesure  # noqa: E402


def doigts(v, plie, c='lr', ecart=0):
    for s in c:
        k_ = 1 if s == 'l' else -1
        for d in range(1, 5):
            v['doigt%da_%s' % (d, s)] = ((2.5 - d) * ecart, 0, -k_ * plie * 0.5, 0, 0, 0)
            for p in 'bc':
                v['doigt%d%s_%s' % (d, p, s)] = (0, 0, -k_ * plie, 0, 0, 0)


def poses():
    marche = {'torse': (-5, 6, 0, 0, 0, 0), 'cou': (4, -5, 0, 0, 0, 0), 'cuisse_l': (30, 0, 0, 0, 0, 0), 'tibia_l': (-22, 0, 0, 0, 0, 0), 'pied_l': (2, 0, 0, 0, 0, 0),
              'cuisse_r': (-22, 0, 0, 0, 0, 0), 'tibia_r': (-14, 0, 0, 0, 0, 0), 'pied_r': (12, 0, 0, 0, 0, 0),
              'bras_l': (-24, 0, 0, 0, 0, 0), 'avbras_l': (8, 0, 0, 0, 0, 0), 'bras_r': (26, 0, 0, 0, 0, 0), 'avbras_r': (16, 0, 0, 0, 0, 0), 'bassin': (0, 0, 0, 0, -1.4, 0)}
    doigts(marche, 10)
    griffe = {'torse': (-10, -16, 0, 0, 0, 0), 'cou': (8, 12, 0, 0, 0, 0), 'machoire': (-22, 0, 0, 0, 0, 0), 'cuisse_l': (22, 0, 0, 0, 0, 0), 'tibia_l': (-24, 0, 0, 0, 0, 0),
              'cuisse_r': (-16, 0, 0, 0, 0, 0), 'bras_l': (128, 0, 34, 0, 0, 0), 'avbras_l': (34, 0, 0, 0, 0, 0), 'main_l': (-24, 0, 0, 0, 0, 0),
              'bras_r': (34, 0, -16, 0, 0, 0), 'avbras_r': (34, 0, 0, 0, 0, 0)}
    doigts(griffe, 14, ecart=9)
    cri = {'torse': (10, 0, 0, 0, 0, 0), 'cou': (10, 0, 0, 0, 0, 0), 'tete': (12, 0, 0, 0, 0, 0), 'machoire': (-34, 0, 0, 0, 0, 0)}
    sexe(cri, 'bras', (24, 0, 62, 0, 0, 0))
    sexe(cri, 'avbras', (30, 0, 26, 0, 0, 0))
    doigts(cri, -4, ecart=10)
    return marche, griffe, cri


def _vue(job):
    pelage, pose, yaw, pitch, avec, cadre = job
    Y.pelage(pelage)
    m = Y.build()
    k = 1 if cadre is None else cadre[2]                              # gros plan : rendu agrandi puis recadre
    im = vue(m, pose, [], yaw, pitch, (T[0] * k, T[1] * k), peint(m), joueur([36, 0, -10]) if avec else None)
    if cadre:
        x, y = int(cadre[0] * T[0] * k - T[0] / 2), int(cadre[1] * T[1] * k - T[1] / 2)
        im = im.crop((x, y, x + T[0], y + T[1]))
    return im


T = (640, 720)


def main(d):
    os.makedirs(d, exist_ok=True)
    m = Y.build()
    peint(m)                                                          # pose les UV, necessaires a la mesure
    mesure(m, None, ('rien',), 1.0)
    marche, griffe, cri = poses()
    cases = [('Yéti cyclope, pelage brun', ('brun', None, 34, -6, True, None)), ('face', ('brun', None, 0, -3, False, None)), ('profil', ('brun', None, 90, -3, False, None)),
             ('dos', ('brun', None, 208, -10, False, None)), ('marche', ('brun', marche, 52, -4, False, None)), ('coup de griffes', ('brun', griffe, 30, -4, False, None)),
             ('cri', ('brun', cri, 20, -3, False, None)), ('la tête de près', ('brun', None, 24, -3, False, (0.44, 0.33, 3))),
             ('la main de près', ('brun', None, 62, -4, False, (0.36, 0.80, 3))),
             ('pelage nuit', ('nuit', None, 34, -6, False, None)), ('pelage cendre', ('cendre', None, 34, -6, False, None)), ('pelage roux', ('roux', None, 34, -6, False, None))]
    with Pool() as p:
        images = p.map(_vue, [c[1] for c in cases], chunksize=1)
    planche(d + '/yeti_cyclope.png', [(c[0], im) for c, im in zip(cases, images)], 4)
    print(sum(len(b.cubes) for b in m.bones), 'cubes', len(m.bones), 'os')


if __name__ == '__main__':
    main(sys.argv[1])
