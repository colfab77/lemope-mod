"""La pancarte devant chaque batiment de la cite : images et modele. Le texte est ecrit par le jeu (village/client/PancarteRendu.java).

    python3 outils/village/pancarte.py        (depuis la racine du depot)

Code : village/Pancarte.java. La planche va de x = -2 a 18 et de y = 7 a 21, face avant a z = 7.
"""
import importlib.util
import json

spec = importlib.util.spec_from_file_location('utilitaires', 'outils/utilitaires/fabriquer.py')
u = importlib.util.module_from_spec(spec)
spec.loader.exec_module(u)

PLEIN = (0, 0, 16, 16)
LAITON = [(112, 74, 24), (160, 112, 38), (206, 156, 62), (244, 208, 116), (255, 236, 170)]


def main():
    u.image('pancarte_planche', u.planches(u.SOMBRE, 21))
    u.image('pancarte_cadre', u.planches(u.BOIS, 22))
    u.image('pancarte_laiton', u.matiere(LAITON, 23))
    c = u.cube
    e = [c((0, 0, 7.2), (2, 21, 8.8), 'c', (0, 0, 2, 16)), c((14, 0, 7.2), (16, 21, 8.8), 'c', (4, 0, 6, 16)),
         c((-2, 7, 7), (18, 21, 9), 'p', PLEIN),
         # le cadre, un peu devant la planche
         c((-2.6, 20.6, 6.6), (18.6, 22, 9.4), 'c', (0, 0, 16, 2)), c((-2.6, 6, 6.6), (18.6, 7.4, 9.4), 'c', (0, 4, 16, 6)),
         c((-2.6, 7.4, 6.6), (-1.4, 20.6, 9.4), 'c', (0, 0, 2, 16)), c((17.4, 7.4, 6.6), (18.6, 20.6, 9.4), 'c', (4, 0, 6, 16)),
         # le petit toit, et deux clous
         c((-3.4, 22, 5.8), (19.4, 23, 10.2), 'p', (0, 0, 16, 4))]
    for x in (0, 14):
        for y in (6.2, 20.8):
            e.append(c((x + .5, y, 6.3), (x + 1.5, y + 1, 9.7), 'l', (4, 4, 6, 6)))
    u.modele('pancarte_cite', e, {'p': 'pancarte_planche', 'c': 'pancarte_cadre', 'l': 'pancarte_laiton'}, 'pancarte_planche')
    u.ecrire(u.A + '/blockstates/pancarte_cite.json', {'variants': {'facing=' + d: dict({'model': u.M + 'block/pancarte_cite'}, **({'y': r} if r else {})) for d, r in u.ROT.items()}})
    p = u.A + '/lang/en_us.json'
    with open(p, encoding='utf-8') as f:
        d = json.load(f)
    d['block.lemopemodv2.pancarte_cite'] = 'Pancarte'
    u.ecrire(p, d)


if __name__ == '__main__':
    main()
