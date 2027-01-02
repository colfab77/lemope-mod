"""L'armure en bronze (aventurier antique, visuel valide le 30 decembre 2026) : modele, texture et icones.

    python3 outils/bronze/fabriquer.py                 # ecrit dans le mod
    python3 outils/bronze/fabriquer.py SORTIE.png      # seulement une planche d'apercu

Moteur et couleurs communes : outils/samourai/fabriquer.py. Recettes et noms : outils/cuivre/fabriquer.py.
"""
import importlib.util as iu
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw

ICI = os.path.dirname(os.path.abspath(__file__))
R = os.path.abspath(os.path.join(ICI, '..', '..'))
sp = iu.spec_from_file_location('samourai', os.path.join(R, 'outils/samourai/fabriquer.py'))
S = iu.module_from_spec(sp)
sp.loader.exec_module(S)
for _d in ('dragon_royal', 'armes_armures'):
    sys.path.insert(0, os.path.join(R, 'outils', _d))
import apercus as A  # noqa: E402
from rendu import render  # noqa: E402

F, Piece, plat, paire = S.F, S.Piece, S.plat, S.paire
F.SANS_TRAIT = {'crin'}
BR_S, BR, BR_C = (104, 68, 30), (178, 124, 54), (244, 208, 128)
VDG = (92, 158, 134)
CUIR, CUIR_S, CUIR_C = (112, 66, 38), (66, 38, 24), (156, 100, 60)
LIN, LIN_S = (206, 186, 146), (150, 126, 90)
CRIN, CRIN_S = (164, 44, 34), (96, 22, 24)


def bronze(P, Pg, vieux=1.0):
    """Bronze martele : petits creux irreguliers, haut poli, vert-de-gris dans le bas et les creux."""
    b = plat(BR, P, Pg)
    n = F.bruit(Pg, 1.7, 11)
    b = F.melange(b, BR_C, np.clip((n - 0.58) * 1.3, 0, 0.3))
    b = F.melange(b, BR_S, np.clip((0.42 - n) * 1.3, 0, 0.3))
    h = (P[:, 1] - P[:, 1].min()) / max(1e-6, np.ptp(P[:, 1]))
    if np.ptp(P[:, 1]) > 1.2:  # liseres : clair en haut, sombre en bas
        b[h < 0.5 / np.ptp(P[:, 1])] = F.melange(BR, BR_C, 0.6)
        b[h > 1 - 0.5 / np.ptp(P[:, 1])] = BR_S
    v = F.bruit(Pg, 2.2, 29) + 0.5 * h ** 2
    return F.melange(b, VDG, np.clip((v - 0.98) * 4, 0, 0.6) * vieux)


def peindre_point(mat, P, n, Pg):
    y = P[:, 1]
    u = P[:, 0] if abs(n[0][0]) < 0.5 else P[:, 2]
    if mat == 'bronze':
        b = bronze(P, Pg)
    elif mat == 'poli':  # bords et boucles
        b = F.melange(bronze(P, Pg, 0), BR_C, 0.45)
    elif mat == 'lame':  # bord du bas souligne
        b = bronze(P, Pg)
        b[y > y.max() - 0.5] = BR_C
    elif mat == 'cuir':
        b = plat(CUIR, P, Pg, CUIR_C)
    elif mat == 'cuir_s':
        b = plat(CUIR_S, P, Pg)
    elif mat == 'lin':
        b = plat(LIN, P, Pg)
        b[(u % 2) < 0.5] = b[(u % 2) < 0.5] * 0.9
    elif mat == 'laniere':  # lanieres du jupon : cuir cloute de bronze
        b = plat(CUIR, P, Pg, CUIR_C)
        m = np.abs(u - (u.max() + u.min()) / 2)
        b[m > np.ptp(u) / 2 - 0.3] = CUIR_S
        b[(m < 0.55) & (((y - y.min()) % 2.4) > 1.3)] = BR_C
        b[y > y.max() - 1.0] = BR
    elif mat == 'lacet':  # cuir lace
        b = plat(CUIR, P, Pg)
        b[((y + 0.5 * u) % 1.8) < 0.5] = LIN_S
    elif mat == 'crin':
        b = plat(CRIN, P, Pg)
        b = F.melange(b, CRIN_S, np.clip(np.abs(((Pg[:, 2] + 0.25 * Pg[:, 1]) % 1.5) - 0.75) * 1.3 - 0.2, 0, 0.8))
    elif mat == 'noir':
        b = plat((38, 26, 20), P, Pg)
    else:
        raise KeyError(mat)
    return np.concatenate([b, np.full((len(P), 1), 255.0)], 1)


F.peindre_point = peindre_point


def armure():
    tete = Piece('armorHead', (0, 0, 0), boites=[
        (-4.6, -8.6, -4.6, 9.2, 3.4, 9.2, 'bronze'), (-3.7, -9.3, -3.7, 7.4, 0.8, 7.4, 'bronze'),
        (-4.8, -5.6, -4.9, 9.6, 0.9, 9.7, 'poli'),
        (-4.6, -4.8, 1.0, 9.2, 4.3, 3.6, 'bronze'), (-4.9, -1.0, 3.6, 9.8, 0.9, 1.9, 'poli'),
        (-0.6, -5.2, -5.2, 1.2, 3.2, 0.8, 'poli')])
    for s in (-1, 1):  # les joues, qui avancent vers le menton
        x = -4.75 if s < 0 else 3.75
        tete.boites += [(x, -4.8, -4.0, 1.0, 3.4, 5.0, 'bronze'), (x, -1.4, -4.7, 1.0, 1.9, 3.6, 'lame'), (x - 0.1 * (s < 0), -4.3, -0.6, 1.1, 1.0, 1.0, 'poli')]
    tete.boites.append((-0.7, -10.2, -4.9, 1.4, 1.4, 10.0, 'poli'))
    for k in range(9):  # la crete de crin
        z = -5.4 + 1.3 * k
        h = 3.3 * math.sin(math.radians(48 + 13 * k)) + 0.3
        tete.boites.append((-0.5, -10.0 - h, z, 1.0, h + (0 if k < 7 else 1.6 * (k - 6)), 1.32, 'crin'))
    corps = Piece('armorBody', (0, 0, 0), boites=[
        (-4.3, -0.2, -2.4, 8.6, 11.6, 4.8, 'lin'),
        (-4.6, 1.2, -2.8, 9.2, 7.4, 5.6, 'bronze'),
        (-4.0, 1.7, -3.3, 3.8, 3.0, 0.8, 'lame'), (0.2, 1.7, -3.3, 3.8, 3.0, 0.8, 'lame'),
        (-2.6, 5.1, -3.1, 2.4, 2.9, 0.6, 'bronze'), (0.2, 5.1, -3.1, 2.4, 2.9, 0.6, 'bronze'),
        (-4.8, 8.2, -3.0, 9.6, 0.8, 6.0, 'poli'),
        (-4.2, -0.5, -2.9, 1.8, 2.2, 5.8, 'cuir'), (2.4, -0.5, -2.9, 1.8, 2.2, 5.8, 'cuir'),
        (-3.8, 1.0, -3.5, 1.0, 1.0, 0.8, 'poli'), (2.8, 1.0, -3.5, 1.0, 1.0, 0.8, 'poli')])
    # la sangle en travers, qui tient l'epauliere
    corps.enfants = [Piece('sangle_av', (-3.6, 0.6, -3.5), (0, 0, -0.80), boites=[(-0.8, 0, -0.2, 1.6, 10.2, 0.5, 'cuir_s'), (-1.1, 4.6, -0.4, 2.2, 1.8, 0.5, 'poli')]),
                     Piece('sangle_ar', (-3.6, 0.6, 2.9), (0, 0, -0.80), boites=[(-0.8, 0, -0.2, 1.6, 10.2, 0.5, 'cuir_s')])]
    bras = Piece('armorRightArm', (-5, 2, 0), boites=[
        (-3.3, -2.2, -2.3, 4.6, 4.4, 4.6, 'lin'), (-3.4, 4.6, -2.4, 4.8, 4.6, 4.8, 'lacet'),
        (-3.8, 5.0, -1.8, 0.7, 3.8, 3.6, 'bronze'), (-3.5, 8.8, -2.5, 5.0, 0.7, 5.0, 'poli')])
    deux = paire(bras, 'armorLeftArm')
    # une seule epauliere, a droite : trois lames qui se chevauchent et un rebord qui protege le cou
    deux[0].enfants.append(Piece('epaule', (-1.0, -2.4, 0), (0, 0, 0.16), boites=[
        (-2.9, -1.1, -3.1, 4.6, 2.4, 6.2, 'bronze'), (-3.5, 0.6, -3.3, 3.2, 2.0, 6.6, 'lame'), (-3.8, 2.3, -3.0, 2.8, 2.0, 6.0, 'lame'),
        (1.0, -2.7, -2.7, 0.8, 2.6, 5.4, 'poli'), (-1.6, -1.6, -0.8, 1.6, 0.7, 1.6, 'poli')]))
    deux[1].enfants.append(Piece('lien', (0, 0, 0), boites=[(-1.6, 1.4, -2.5, 5.0, 1.0, 5.0, 'cuir')]))  # simple lien de cuir a gauche
    ceint = Piece('armorBelt', (0, 0, 0), boites=[(-4.7, 9.0, -2.9, 9.4, 2.0, 5.8, 'cuir_s'), (-1.3, 8.8, -3.5, 2.6, 2.4, 0.8, 'poli'), (-0.6, 9.5, -3.7, 1.2, 1.0, 0.4, 'noir')])
    for k in range(4):
        x = -3.45 + 2.3 * k
        for z, a in ((-2.7, -0.14), (2.7, 0.14)):
            ceint.enfants.append(Piece('lan%d%d' % (k, z > 0), (x, 10.8, z), (a, 0, 0), boites=[(-1.05, 0, -0.2, 2.1, 5.2 + 0.6 * (k in (1, 2)), 0.45, 'laniere')]))
    jambe = Piece('armorRightLeg', (-1.9, 12, 0), boites=[(-2.3, -0.2, -2.3, 4.6, 6.4, 4.6, 'lin')])
    jambe.enfants = [Piece('cote%dD' % k, (-2.4, -1.0, z), (0, 0, 0.14), boites=[(-0.2, 0, -1.05, 0.45, 5.0, 2.1, 'laniere')]) for k, z in enumerate((-1.2, 1.2))]
    botte = Piece('armorRightBoot', (-1.9, 12, 0), boites=[
        (-2.4, 6.6, -2.4, 4.8, 5.5, 4.8, 'lacet'), (-2.5, 10.9, -3.4, 5.0, 1.3, 5.9, 'cuir_s'),
        (-1.9, 5.6, -3.0, 3.8, 5.4, 0.9, 'bronze'), (-1.5, 4.4, -3.3, 3.0, 2.0, 1.0, 'poli'), (-2.6, 7.2, -2.6, 5.2, 0.7, 5.2, 'cuir')])
    return [tete, corps] + deux + [ceint] + paire(jambe, 'armorLeftLeg') + paire(botte, 'armorLeftBoot')


# ------------------------------------------------------------------ icones
S.PAL.update({'k': (58, 34, 18), 'b': BR, 'B': (212, 162, 86), 'C': BR_C, 's': BR_S, 'g': VDG, 'u': CUIR, 'U': CUIR_S, 'l': LIN, 'L': LIN_S,
              'r': CRIN, 'R': CRIN_S, 'q': (206, 74, 56)})
ICONES = {
    'casque_bronze': [
        '.....RRRRRR.....', '...RRqrqrqrRR...', '..RqrqrqrqrqrR..', '..RrRkkkkkkRrR..', '..RkBCCBBbbskR..', '..kBCBBbbbbbsk..', '.kBCBbbBbbbbssk.', '.kBBbbbbbBbbbsk.',
        '.kCCCCCCCCCCCCk.', '.kssskkCBkksssk.', '.kBbk..CB..kbsk.', '.kBbk..Cs..kbgk.', '.kBbk..kk..kbsk.', '.kCBbk....kbBsk.', '..kCCk....kBsk..', '...kk......kk...'],
    'plastron_bronze': [
        '..........kkkk..', '.kkkk..kkkCBBbk.', 'kllllkkUUkbBbbsk', 'klLllUulUUCCCCCk', 'kllUUllUUBbBbbsk', 'kULkkCCUUbBCCCCk', '.kk.kBUUbBbskksk', '....kUUCbbbsk...',
        '...kUUCCbBbsk...', '...kUbBbbbbsk...', '....kBbbsbgsk...', '....kbbbsbbgk...', '....kCCCCCCCk...', '....klLllLllk...', '....kllLlllLk...', '.....kkkkkkk....'],
    'jambieres_bronze': [
        '................', '..kkkkkkkkkkkk..', '..kUUUUCCUUUUk..', '..kuuuUCkCUuuk..', '..kUUUUCCCUUUk..', '..kuCukuukuCuk..', '..kuCukCukuCuk..', '..kuukuCukuuuk..',
        '..kuCukuukuCuk..', '..kBBkBBBBkBBk..', '..kkkkkkkkkkkk..', '..kllLk..kllLk..', '..klLlk..klLlk..', '..kllLk..kllLk..', '..kkkkk..kkkkk..', '................'],
    'bottes_bronze': [
        '................', '................', '..kkkkk..kkkkk..', '.kCCCCk..kCCCCk.', '.kBBbsk..kBBbsk.', '.kUBbUk..kUBbUk.', '.kLBbuk..kuBbLk.', '.kuBbLk..kLBbuk.',
        '.kLBbuk..kuBbLk.', '.kuBbLk..kLBbuk.', '.kLbsuk..kubsLk.', '.kugsLk..kLsguk.', 'kkUUUUk..kUUUUkk', 'kUUUUUk..kUUUUUk', 'kkkkkkk..kkkkkkk', '................'],
}
JAVA = os.path.join(R, 'src/main/java/net/mcreator/lemopemod/cuivre/client/BronzeModele.java')


def retourner(p):
    b = [(-(x + w), y, z, w, h, d, m) for x, y, z, w, h, d, m in p.boites]
    return Piece(p.nom, (-p.pivot[0],) + tuple(p.pivot[1:]), (p.rot[0], -p.rot[1], -p.rot[2]), boites=b)


def en_jeu(pieces):
    """La planche montre le modele comme dans un miroir : pour garder en jeu l'image validee, l'epauliere et la sangle changent de cote."""
    par = {p.nom: p for p in pieces}
    d, g, c = par['armorRightArm'], par['armorLeftArm'], par['armorBody']
    d.enfants, g.enfants = [retourner(e) for e in g.enfants], [retourner(e) for e in d.enfants]
    c.enfants = [retourner(e) for e in c.enfants]
    return pieces


def construire(jeu=False):
    F.TW, F.TH = 256, 256
    pieces = en_jeu(armure()) if jeu else armure()
    pos = F.ranger(F.toutes(pieces))
    return pieces, pos, F.peindre(pieces, pos)


def ecrire():
    """Le modele Java reprend l'habillage de celui du samourai (sans son cimier)."""
    pieces, pos, img = construire(True)
    Image.fromarray(img).save(os.path.join(S.TEX, 'entities/armure_bronze.png'))
    for nom, l in ICONES.items():
        S.dessin(l).save(os.path.join(S.TEX, 'items/cuivre', nom + '.png'))
    champs, corps = F.java_modele(pieces, pos)
    src = open(os.path.join(ICI, 'BronzeModele.java.modele')).read()
    os.makedirs(os.path.dirname(JAVA), exist_ok=True)
    with open(JAVA, 'w') as fo:
        fo.write(src.replace('// CHAMPS', '\n'.join(l[1:] for l in champs).strip()).replace('// BOITES', '\n'.join(l[1:] for l in corps).strip()))


def main(sortie):
    pieces, pos, img = construire()
    peau = np.zeros((4, 4, 4), np.uint8)
    peau[:] = (150, 122, 104, 255)
    out = Image.new('RGB', (1800, 1240), (24, 22, 20))
    d = ImageDraw.Draw(out)
    corps = A.mannequin(1)

    def vue(q, tex, x, y, w, h, yaw, titre, pit=-12):
        out.paste(render(q, tex, (w, h), yaw, pit, bg=A.fond_clair(w, h))[0].convert('RGB'), (x, y))
        d.text((x + 14, y + 10), titre, font=A.police(24), fill=(250, 226, 170))

    neuf = F.quads(pieces, pos, 0)
    vue(neuf + corps, [img, peau], 10, 10, 640, 800, 28, 'La nouvelle armure')
    vue(neuf + corps, [img, peau], 660, 10, 560, 800, 72, 'De côté')
    vue(neuf + corps, [img, peau], 1230, 10, 560, 800, 152, 'De dos')
    for i, l in enumerate(ICONES.values()):
        ic = S.dessin(l).resize((160, 160), Image.NEAREST)
        out.paste(ic, (20 + 170 * (i % 2), 850 + 180 * (i // 2)), ic)
    par = {}
    for p in pieces:
        c = {'armorHead': 'Casque', 'armorBody': 'Plastron', 'armorRightArm': 'Plastron', 'armorLeftArm': 'Plastron', 'armorBelt': 'Jambières',
             'armorRightLeg': 'Jambières', 'armorLeftLeg': 'Jambières'}.get(p.nom, 'Bottes')
        par.setdefault(c, []).append(p)
    for i, c in enumerate(('Casque', 'Plastron', 'Jambières', 'Bottes')):
        vue(F.quads(par[c], pos, 0), [img], 370 + 356 * i, 820, 352, 410, 28, c, -16)
    out.save(sortie)


if __name__ == '__main__':
    main(sys.argv[1]) if len(sys.argv) > 1 else ecrire()
