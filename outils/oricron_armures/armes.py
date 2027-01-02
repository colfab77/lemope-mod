"""Epee et lance d'oricron, assorties aux deux armures (validees par le proprietaire, avec une garde basse et etroite sur l'epee).
Tout autre changement se montre d'abord en image. Ses anciens modeles restent dans le mod (fichiers *_ancien) :
    /give @p lemopemodv2:lame_oricron{CustomModelData:1}

Gardes de ses modeles : lame rouge a base en queue d'hirondelle, longue ame sable, emeraude, trois barreaux rouges a
bouts noirs, garde d'os, poignee noire annelee ; pour la lance, le grand Y sable et l'emeraude suspendue.
Couleurs relevees sur ses textures. Ni flammes ni or vif.

Usage (depuis la racine) : python3 outils/oricron_armures/armes.py           ecrit les deux armes dans le mod
                           python3 outils/oricron_armures/armes.py <dossier> dessine la planche avant / apres
"""
import json
import os
import sys

import numpy as np
from PIL import Image, ImageDraw

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'armes_armures'))
import apercus as A  # noqa: E402

ROUGE_NOIR, ROUGE, ROUGE_VIF = (82, 34, 38), (126, 57, 58), (168, 88, 82)
SABLE_OMBRE, SABLE, SABLE_VIF = (184, 138, 100), (241, 195, 146), (255, 222, 184)
OS_OMBRE, OS, OS_VIF = (160, 146, 134), (223, 209, 195), (246, 238, 228)
TAUPE_OMBRE, TAUPE, TAUPE_VIF = (66, 50, 50), (128, 106, 96), (158, 136, 124)
NOIR_OMBRE, NOIR, NOIR_CLAIR = (28, 23, 26), (50, 46, 50), (84, 82, 94)
VERT_OMBRE, VERT, VERT_VIF = (6, 78, 38), (13, 126, 54), (110, 214, 140)
BLANC_OMBRE, BLANC, BLANC_VIF = (150, 164, 172), (216, 226, 226), (240, 246, 246)
MATIERES = {'rouge': (ROUGE_NOIR, ROUGE, ROUGE_VIF), 'lame': (ROUGE_NOIR, ROUGE, ROUGE_VIF), 'sable': (SABLE_OMBRE, SABLE, SABLE_VIF),
            'os': (OS_OMBRE, OS, OS_VIF), 'grave': (TAUPE_OMBRE, TAUPE, TAUPE_VIF), 'noir': (NOIR_OMBRE, NOIR, NOIR_CLAIR),
            'emeraude': (VERT_OMBRE, VERT, VERT_VIF), 'crin': (BLANC_OMBRE, BLANC, BLANC_VIF)}
PX = 4        # pixels de texture par unite
TAILLE = 256


class Arme:
    """Arme en vraies boites (modele JSON), avec des pieces tournees de 22,5 ou 45 degres : des contours nets, sans escaliers.
    x se mesure depuis l'axe de l'arme ; la pointe est vers -z ; sym : ajoute la piece en miroir."""

    def __init__(self, axe, y=1.0):
        self.axe, self.y, self.pieces = axe, y, []

    def boite(self, x1, x2, z1, z2, ep, mat, rot=0, autour=None, sym=True, axe='y', dy=0.0):
        for sg in ((1, -1) if sym else (1,)):
            a, b = sorted((sg * x1, sg * x2))
            # une epaisseur un peu differente par piece : deux faces ne se battent jamais au meme niveau
            e = ep + 0.004 * (len(self.pieces) % 23)
            o = autour or ((x1 + x2) / 2, (z1 + z2) / 2)
            self.pieces.append((a, b, z1, z2, e, mat, rot * (sg if axe == 'y' else 1), (sg * o[0], o[1]), axe, dy))

    def centre(self, l, z1, z2, ep, mat):
        self.boite(-l, l, z1, z2, ep, mat, sym=False)

    def biseau(self, x, z, longueur, largeur, ep, mat, rot=22.5):
        """Piece dont le bord exterieur part de (x, z) et s'ecarte de l'axe en allant vers la poignee."""
        self.boite(x - largeur, x, z, z + longueur, ep, mat, rot, (x, z))

    def losange(self, z, cote, ep, mat, x=0.0):
        self.boite(x - cote / 2, x + cote / 2, z - cote / 2, z + cote / 2, ep, mat, 45, sym=x != 0)

    def construire(self):
        img = np.zeros((TAILLE, TAILLE, 4), np.uint8)
        cx = cy = haut = 0
        elements = []
        for n, (x1, x2, z1, z2, ep, mat, rot, o, axe, dy) in sorted(enumerate(self.pieces), key=lambda t: -(t[1][3] - t[1][2])):
            w, d, h = (max(1, int(round(v * PX))) for v in (x2 - x1, z2 - z1, ep))
            L, H = w + h, max(d, 1) + h
            if cx + L > TAILLE:
                cx, cy, haut = 0, cy + haut, 0
            assert cy + H <= TAILLE, 'texture pleine'
            haut = max(haut, H)
            img[cy:cy + d, cx:cx + w] = face(mat, w, d, n)
            img[cy:cy + d, cx + w:cx + w + h] = face(mat, h, d, n, 0.90)
            img[cy + d:cy + d + h, cx:cx + w] = face(mat, w, h, n, 0.84)
            k = 16.0 / TAILLE
            dessus = [cx * k, cy * k, (cx + w) * k, (cy + d) * k]
            cote = [(cx + w) * k, cy * k, (cx + w + h) * k, (cy + d) * k]
            bout = [cx * k, (cy + d) * k, (cx + w) * k, (cy + d + h) * k]
            e = {'from': [round(self.axe + x1, 3), round(self.y + dy - ep / 2, 3), round(z1, 3)],
                 'to': [round(self.axe + x2, 3), round(self.y + dy + ep / 2, 3), round(z2, 3)],
                 'faces': {c: dict(uv=u, texture='#0', **r) for c, u, r in (
                     ('up', dessus, {}), ('down', dessus, {}), ('north', bout, {}), ('south', bout, {}),
                     ('east', cote, {'rotation': 90}), ('west', cote, {'rotation': 90}))}}
            if rot:
                e['rotation'] = {'angle': rot, 'axis': axe, 'origin': [round(self.axe + o[0], 3), self.y + dy, round(o[1], 3)]}
            elements.append(e)
            cx += L
        return elements, img


def face(mat, w, h, graine, ombre=1.0):
    """Une face peinte : couleur franche, arete claire en haut a gauche, arete sombre en bas a droite."""
    o, c, v = (np.array(k, float) for k in MATIERES[mat])
    j, i = np.mgrid[0:h, 0:w]
    rng = np.random.RandomState(graine)
    g = rng.rand(h // 3 + 1, w // 3 + 1)[j // 3, i // 3]
    rgb = np.repeat(c[None], h * w, 0).reshape(h, w, 3) * (0.95 + 0.09 * g)[..., None]
    if mat == 'grave':
        rgb[(j + np.abs(i - (w - 1) / 2) * 1.0).astype(int) % 7 < 2] = o
    if mat == 'crin':
        rgb = c * (0.82 + 0.22 * rng.rand(w))[i][..., None]
    if min(w, h) >= 3 and mat != 'crin':
        rgb[(i == 0) | (j == 0)] = c + (v - c) * 0.75
        rgb[(i == w - 1) | (j == h - 1)] = c + (o - c) * 0.6
    if mat == 'emeraude' and min(w, h) >= 4:
        rgb[(i + j) < (w + h) * 0.33] = c + (v - c) * 0.55
        rgb[(i + j) > (w + h) * 0.72] = o
        rgb[1:3, 1:3] = 255 * 0.55 + v * 0.45
    return np.dstack([np.clip(rgb * ombre, 0, 255), np.full((h, w), 255)]).astype(np.uint8)


def quads(elements):
    out, k = [], TAILLE / 16.0
    for e in elements:
        R, o = np.eye(3), np.zeros(3)
        if 'rotation' in e:
            r = e['rotation']
            R, o = {'x': A.rx, 'y': A.ry, 'z': A.rz}[r['axis']](np.radians(r['angle'])), np.array(r['origin'], float)
        for nom, f in e['faces'].items():
            u1, v1, u2, v2 = [c * k for c in f['uv']]
            UV = [(u1, v1), (u2, v1), (u2, v2), (u1, v2)]
            r = (f.get('rotation', 0) // 90) % 4
            UV = UV[-r:] + UV[:-r] if r else UV
            out.append(([(-q[0], q[1], q[2]) for q in (R @ (np.array(p, float) - o) + o for p in A.DIRS[nom](e['from'], e['to']))], UV, 0))
    return out


def lame_rouge(a, prof, ep):
    """prof : (z, demi-largeur) des epaulements ; chaque elargissement est un biseau, puis un bord droit."""
    x = 0.0
    for k, (z, l) in enumerate(prof[:-1]):
        lon = (l - x) / 0.3827
        a.biseau(x, z, lon, 0.28 if x == 0 else min(1.6 * x, 1.5), ep, 'lame')
        z2 = z + lon * 0.9239
        a.centre(l, z2 - 0.25, prof[k + 1][0] + 0.9, ep, 'lame')
        a.centre(max(0.3, l * 0.55), z + (l - x), z2, ep, 'lame')
        x = l


def epee():
    a = Arme(7.5)
    # la lame rouge : longue pointe a trois epaulements, ergots, queue d'hirondelle
    lame_rouge(a, [(-15.9, 0.55), (-13.9, 1.15), (-11.4, 1.85), (9.4, 0)], 0.5)
    a.biseau(1.75, -8.4, 3.4, 1.2, 0.46, 'lame')
    a.biseau(1.75, -4.6, 2.2, 0.9, 0.46, 'lame')
    a.biseau(1.75, 3.4, 7.4, 1.9, 0.6, 'lame')
    # filet clair du tranchant
    a.boite(1.6, 2.02, -4.0, 4.4, 0.26, 'sable')
    # l'ame sable, sa gorge gravee, et son evasement autour de l'emeraude
    a.biseau(0.1, -12.0, 2.0, 0.3, 0.95, 'sable')
    a.centre(0.45, -11.0, -10.0, 0.93, 'sable')
    a.centre(0.88, -10.2, 9.2, 0.95, 'sable')
    a.centre(0.42, -9.0, 3.9, 1.12, 'grave')
    a.biseau(0.85, 3.6, 5.4, 1.2, 1.0, 'sable')
    a.losange(6.7, 2.3, 1.5, 'sable')
    a.losange(6.7, 1.6, 1.95, 'emeraude')
    a.losange(6.7, 0.8, 2.25, 'emeraude')
    # talon noir a crans, trois barreaux rouges a bouts noirs
    a.centre(0.95, 9.0, 16.2, 1.2, 'noir')
    for k in range(3):
        z, l = 10.7 + 1.6 * k, 2.9 - 0.3 * k
        a.losange(z, 1.9, 1.35, 'noir')
        a.boite(0.8, l, z - 0.42, z + 0.42, 0.9, 'rouge')
        a.boite(l - 0.1, l + 0.65, z - 0.6, z + 0.6, 1.25, 'noir')
    # garde basse et etroite (choix du proprietaire, deux fois demande) : une traverse d'os, le bout a peine releve,
    # qui ne monte pas le long de la lame et ne depasse pas les barreaux
    a.boite(0.6, 2.9, 15.85, 16.95, 1.25, 'os')
    a.boite(2.45, 3.65, 15.35, 16.4, 1.2, 'os', 45)
    a.boite(2.95, 3.45, 14.75, 15.5, 0.9, 'sable')
    a.losange(16.4, 2.3, 2.1, 'sable')
    a.losange(16.4, 1.4, 2.6, 'emeraude')
    # poignee annelee, pommeau d'os et d'emeraude
    a.centre(0.6, 17.4, 26.6, 1.15, 'noir')
    for k in range(8):
        a.centre(0.8, 18.1 + 1.05 * k, 18.65 + 1.05 * k, 1.45, 'grave' if k % 4 else 'sable')
    a.centre(0.95, 26.3, 27.0, 1.6, 'sable')
    a.losange(28.3, 2.2, 1.7, 'os')
    a.losange(28.3, 1.2, 2.2, 'emeraude')
    a.losange(30.0, 0.9, 1.0, 'noir')
    return a


def lance():
    a = Arme(8.34)
    a.centre(0.3, 0, 30.5, 0.6, 'noir')
    # la pointe, son etranglement, puis la grande fourche
    lame_rouge(a, [(-15.9, 0.55), (-14.2, 1.1), (-10.2, 0)], 0.35)
    a.centre(0.62, -10.2, -8.6, 0.38, 'lame')
    a.biseau(0.62, -9.4, 1.6, 0.6, 0.35, 'lame')
    a.centre(1.2, -8.0, -4.4, 0.38, 'lame')
    a.biseau(1.15, -7.4, 1.8, 0.7, 0.34, 'lame')
    a.biseau(1.2, -5.4, 6.0, 1.05, 0.4, 'lame')
    a.centre(0.28, -13.6, -9.4, 0.55, 'grave')
    a.losange(-13.6, 0.4, 0.55, 'grave')
    # le grand Y sable
    a.biseau(0, -9.0, 1.9, 0.5, 0.7, 'sable')
    a.centre(0.72, -7.3, -4.3, 0.7, 'sable')
    a.biseau(0.72, -5.0, 4.9, 0.7, 0.72, 'sable')
    a.centre(0.27, -7.4, -5.0, 0.9, 'grave')
    # l'emeraude suspendue, retenue par des tirants sable
    a.centre(0.14, -4.6, 0.4, 0.4, 'sable')
    a.boite(0.0, 1.75, -1.35, -1.05, 0.4, 'sable')
    a.boite(0.1, 2.3, 0.0, 0.35, 0.45, 'sable', 22.5, (0.1, 0.2))
    a.losange(-1.9, 1.35, 0.9, 'sable')
    a.losange(-1.9, 1.0, 1.25, 'emeraude')
    a.losange(-1.9, 0.5, 1.45, 'emeraude')
    # douille, bagues, trois barreaux
    a.centre(0.5, 0.2, 5.6, 0.85, 'noir')
    a.centre(0.66, 0.1, 0.6, 1.05, 'sable')
    for k in range(3):
        z, l = 1.5 + 1.3 * k, 1.75 - 0.2 * k
        a.boite(0.3, l, z - 0.22, z + 0.22, 0.55, 'rouge')
        a.boite(l - 0.05, l + 0.32, z - 0.34, z + 0.34, 0.75, 'noir')
    # criniere blanche et noire, comme le plumet des armures
    a.centre(0.68, 5.3, 5.95, 1.1, 'os')
    for x, ln, m in ((0.0, 5.6, 'crin'), (0.34, 4.9, 'noir'), (0.62, 4.0, 'crin')):
        a.boite(x, x + 0.34, 5.8, 5.8 + ln, 0.95 - x * 0.4, m)
    a.boite(0.45, 0.85, 5.9, 9.0, 0.5, 'crin', 22.5, (0.6, 5.9))
    a.boite(0.35, 0.65, 5.9, 10.4, 0.45, 'noir', 22.5, (0.4, 7.4))
    for dy, r in ((0.35, -22.5), (-0.35, 22.5)):
        a.boite(-0.4, 0.4, 5.9, 9.2, 0.3, 'crin', r, (0, 5.9), False, 'x', dy)
    # prise annelee, bagues d'os, talon pointu
    a.centre(0.42, 12.4, 18.6, 0.78, 'noir')
    for k in range(6):
        a.centre(0.5, 12.9 + k, 13.35 + k, 0.92, 'grave')
    for z in (12.2, 18.5, 22.4, 23.2, 24.0):
        a.centre(0.55, z, z + 0.4, 1.0, 'os')
    a.centre(0.62, 27.2, 27.8, 1.1, 'sable')
    a.losange(28.6, 1.1, 0.8, 'os')
    a.losange(28.6, 0.6, 1.05, 'emeraude')
    a.centre(0.22, 29.0, 31.6, 0.45, 'noir')
    return a


def coucher(q):
    return [([(v[2], -v[0], v[1]) for v in vs], uv, t) for vs, uv, t in q]


def planche(sortie):
    L, H, T = 860, 330, 64
    out = Image.new('RGB', (2 * L + 10, T + 4 * (H + 46) + 130), (18, 16, 24))
    d = ImageDraw.Draw(out)
    d.text((16, 12), "Armes d'oricron, validées", fill=(255, 220, 160), font=A.police(32))
    y = T
    for item, nom, f in (('lame_oricron', 'Épée', epee), ('lanceoricron', 'Lance', lance)):
        q, im = A.modele_json('item/' + item + '_ancien')
        elements, tex = f().construire()
        print(nom, len(elements), 'boites')
        for titre, qq, ii in ((nom + ' : ton ancien modèle', q, im), (nom + ' : nouveau modèle', quads(elements), [tex])):
            d.text((16, y + 8), titre, fill=(205, 196, 218), font=A.police(25))
            for k, (yaw, pit) in enumerate([(0, 0), (32, 34)]):
                out.paste(A.render(coucher(qq), ii, (L, H), yaw, pit, bg=A.fond_clair(L, H))[0], (k * (L + 10), y + 42))
            y += H + 46
    for k, li in enumerate(["Gardé : la queue d'hirondelle, l'âme sable, l'émeraude, les trois barreaux, le Y de la lance, tes couleurs.",
                            "Nouveau : le tranchant clair, la gorge gravée, une garde d'os basse et étroite, la crinière blanche et noire",
                            'sur la lance, et une émeraude au pommeau.']):
        d.text((16, y + 12 + k * 34), li, fill=(205, 196, 218), font=A.police(23))
    out.save(os.path.join(sortie, 'oricron_armes.png'))


def ecrire(chemin, d, serre=False):
    with open(os.path.join(A.ASSETS, 'models', chemin), 'w', encoding='utf-8') as f:
        json.dump(d, f, ensure_ascii=False, **({'separators': (',', ':')} if serre else {'indent': 2}))
        f.write('\n')


def vue_a_la_main(prise, taille, rotation=(70, 0, -120)):
    """Vue de l'interieur : l'arme tient dans l'ecran, penchee vers l'avant et tournee pour montrer son plat.
    prise : le point du modele tenu dans la main (il tombe la ou Minecraft place la poignee d'une epee)."""
    v = (np.array(prise, float) / 16 - 0.5) * taille
    x, y, z = np.radians(rotation)
    t = (np.array([0.07, -0.10, 0.07]) - A.rx(x) @ A.ry(y) @ A.rz(z) @ v) * 16
    return {'rotation': list(rotation), 'translation': [round(float(k), 2) for k in t], 'scale': [taille] * 3}


def tenue_de_charge(display):
    """Lance armee (clic droit garde) : le bras monte au-dessus de l'epaule (-180 degres au lieu de -18), ce qui retournait la
    lance vers l'arriere vue de l'exterieur (F5). On la fait basculer d'autant autour du poing, pour qu'elle reste pointee devant."""
    d = dict(display)
    angle = -162
    c, s = np.cos(np.radians(angle)), np.sin(np.radians(angle))
    for cle in ('thirdperson_righthand', 'thirdperson_lefthand'):
        v = d[cle]
        (rx, ry, rz), (tx, ty, tz) = v['rotation'], v['translation']
        d[cle] = dict(v, rotation=[rx + angle, ry, rz], translation=[tx, round(float(ty * c - tz * s), 2), round(float(ty * s + tz * c), 2)])
    return d


def poser():
    """Ecrit les deux armes dans le mod. Vue de l'exterieur, la tenue reste celle des anciens modeles (lance un peu plus longue)."""
    for item, custom, tex, f, vue in (('lame_oricron', 'lame_oricron', 'texture_lame_oricron', epee, vue_a_la_main((7.5, 1, 21.5), 0.5)),
                                    ('lanceoricron', 'lance_oricron', 'texture_lance_oricrons', lance, vue_a_la_main((8.34, 1, 15.5), 0.6))):
        elements, img = f().construire()
        tenue = A.charger_json('custom/' + custom + '_ancien')['display']
        for v in tenue.values():
            if v.get('scale') == [1.5, 1.9, 1.3]:
                v['scale'] = [1.5, 1.9, 1.5]
        tenue['firstperson_righthand'] = tenue['firstperson_lefthand'] = vue
        ecrire('custom/' + custom + '.json', {'credit': 'outils/oricron_armures/armes.py', 'parent': 'block/block', 'texture_size': [TAILLE, TAILLE],
                                              'textures': {'0': 'lemopemodv2:blocks/' + tex}, 'elements': elements, 'display': tenue}, serre=True)
        Image.fromarray(img).save(os.path.join(A.ASSETS, 'textures/blocks', tex + '.png'))
        overrides = [{'predicate': {'custom_model_data': 1}, 'model': 'lemopemodv2:item/' + item + '_ancien'}]
        if item == 'lanceoricron':
            # la lance armee (charge) puis jetee (oricron/LanceJetee.java : la main est vide jusqu'a son retour)
            ancien = A.charger_json('custom/' + custom + '_ancien')
            for suffixe, base, affichage in (('', custom, tenue), ('_ancien', custom + '_ancien', ancien['display'])):
                ecrire('armes/' + item + suffixe + '_charge.json', {'parent': 'lemopemodv2:custom/' + base,
                                                                    'textures': {k: 'lemopemodv2:blocks/' + tex + suffixe for k in ('0', 'particle')},
                                                                    'display': tenue_de_charge(affichage)})
            overrides += [{'predicate': {'lemopemodv2:charge': 1}, 'model': 'lemopemodv2:armes/' + item + '_charge'},
                          {'predicate': {'custom_model_data': 1, 'lemopemodv2:charge': 1}, 'model': 'lemopemodv2:armes/' + item + '_ancien_charge'},
                          {'predicate': {'lemopemodv2:jetee': 1}, 'model': 'lemopemodv2:armes/main_vide'}]
        ecrire('item/' + item + '.json', {'parent': 'lemopemodv2:custom/' + custom, 'textures': {k: 'lemopemodv2:blocks/' + tex for k in ('0', 'particle')},
                                          'overrides': overrides})

if __name__ == '__main__':
    if len(sys.argv) > 1:
        os.makedirs(sys.argv[1], exist_ok=True)
        planche(sys.argv[1])
    else:
        poser()
