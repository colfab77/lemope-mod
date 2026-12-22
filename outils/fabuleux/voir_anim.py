"""Planche des animations : python3 outils/fabuleux/voir_anim.py DOSSIER griffon|garou|bucheron|minotaure|mimique [animation ...]"""
import os
import sys
import formes_fab  # noqa: F401
import matieres_fab as MF
import anim_fab as AF
import griffon
import loup_garou
import bucheron
import minotaure
import mimique
from PIL import Image, ImageDraw
from voir_epique import vue, peint

BETES = {
    'griffon': (griffon, lambda m: AF.griffon(m, 1.2), 1.2, 'royal', MF.griffon), 'garou': (loup_garou, AF.garou, 1.0, 'ombre', MF.garou), 'bucheron': (bucheron, lambda m: AF.bucheron(m, 0.94), 0.94, 'brun', MF.homme),
    'minotaure': (minotaure, AF.minotaure, 1.0, 'brun', MF.taureau), 'mimique': (mimique, lambda m: AF.mimique(m, mimique.HAUT), 1.0, 'chene', MF.coffre),
}


def main(d, nom, choix, n=6, T=(300, 270)):
    os.makedirs(d, exist_ok=True)
    M, faire, e, robe, teindre = BETES[nom]
    teindre(robe)
    m = AF.prete(M.build())
    A = faire(m)
    tex = peint(m)
    noms = choix or list(A)
    im = Image.new('RGB', (T[0] * n, T[1] * len(noms)))
    print({a: round(AF.bas(m, AF.pose_a(A[a], 0, e)[0], ('',)), 1) for a in A})
    for j, a in enumerate(noms):
        L = A[a]['animation_length']
        for i in range(n):
            t = L * i / (n if A[a].get('loop') is True else n - 1)
            pose, caches = AF.pose_a(A[a], t, e)
            y = AF.bas(m, pose, ('',))
            v = vue(m, pose, caches, 62, -8, T, tex)
            ImageDraw.Draw(v).text((6, 4), '%s %.2f s  bas %.1f' % (a, t, y), fill=(230, 236, 246))
            im.paste(v, (i * T[0], j * T[1]))
    im.save('%s/anim_%s%s.png' % (d, nom, '_' + choix[0] if choix else ''))


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2], sys.argv[3:])
