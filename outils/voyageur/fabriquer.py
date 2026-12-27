"""La tenue du voyageur au lotus : modele, texture, feuille flottante, icones, modeles d'objets et recettes.

    python3 outils/voyageur/fabriquer.py             # ecrit dans le mod
    python3 outils/voyageur/fabriquer.py --apercu    # planche dans /tmp/voyageur.png

Silhouette choisie par le proprietaire (« Le voyageur au lotus »). Couleurs et outils communs : outils/samourai/fabriquer.py.
"""
import importlib.util as iu
import math
import os
import sys

import numpy as np
from PIL import Image

ICI = os.path.dirname(os.path.abspath(__file__))
R = os.path.abspath(os.path.join(ICI, '..', '..'))
JAVA = os.path.join(R, 'src/main/java/net/mcreator/lemopemod/tortue/client/VoyageurModele.java')
sp = iu.spec_from_file_location('samourai', os.path.join(R, 'outils/samourai/fabriquer.py'))
S = iu.module_from_spec(sp)
sp.loader.exec_module(S)
F, Piece, plat, paire = S.F, S.Piece, S.plat, S.paire
F.SANS_TRAIT = {'feuille_ronde', 'petale', 'petale_bas'}
FEUILLE, FEUILLE_S, NERVURE = (58, 146, 74), (40, 108, 56), (128, 206, 116)


def plein(b):
    return np.concatenate([b, np.full((len(b), 1), 255.0)], 1)


def peindre_point(mat, P, n, Pg):
    x, z = Pg[:, 0], Pg[:, 2]
    if mat == 'petale':
        return S.petale(P, n)
    if mat == 'petale_bas':  # un petale de la cape : la pointe en bas
        return S.petale(P * np.array([1, -1, 1]), n)
    if mat == 'cu':
        return plein(plat(S.CU, P, Pg, S.CU_C))
    if mat == 'pat':
        return plein(plat(S.PAT, P, Pg))
    if mat == 'echarpe':
        return plein(plat(S.ORANGE, P, Pg))
    if mat == 'cuir':
        return plein(plat((96, 58, 34), P, Pg))
    if mat == 'coeur':
        return plein(plat((255, 214, 90), P, Pg))
    if mat == 'ecaille':  # rangees d'ecailles de cuivre
        b = plat(S.CU, P, Pg)
        v = ((P[:, 1] - P[:, 1].min()) / 1.9) % 1
        b = b * (1.12 - 0.26 * v)[:, None]
        b[v > 0.76] = S.CU_S
        b[v < 0.24] = S.CU_C
        return plein(b)
    if mat == 'tissu':
        b = plat((52, 92, 78), P, Pg)
        b[P[:, 1] > P[:, 1].max() - 0.5] = S.PAT
        return plein(b)
    if mat == 'bande':
        b = plat(S.CREME, P, Pg)
        b[((P[:, 1] + 0.3 * P[:, 0]) % 1.4) < 0.45] = S.CREME_S
        return plein(b)
    b = plat(FEUILLE, P, Pg)
    if mat == 'feuille_ronde':
        r, a = np.hypot(x, z), np.arctan2(z, x)
        sect = (a / (2 * math.pi) * 10) % 1
        b[(np.minimum(sect, 1 - sect) * r < 0.42) & (r > 1.2)] = NERVURE
        b[r > 8.1] = FEUILLE_S
    elif mat == 'feuille':
        b[np.abs(P[:, 0] - P[:, 0].mean()) < 0.26] = NERVURE
    else:
        raise KeyError(mat)
    return plein(b)


F.peindre_point = peindre_point


# ------------------------------------------------------------------ la tenue
def plateau(ra, y0, ep):
    """Disque a plat, en boites."""
    out = []
    for i, (fa, fb) in enumerate(((0.46, 1), (0.74, 0.86), (0.92, 0.62), (1, 0.34))):
        a, b, d = ra * fa, ra * fb, 0.012 * i
        out.append((-a, y0 + d, -b, 2 * a, ep - 2 * d, 2 * b, 'feuille_ronde'))
    return out


def fleur(nom, pivot, ouvert, e):
    r = Piece(nom, pivot, boites=[(-0.7 * e, -0.9 * e, -0.7 * e, 1.4 * e, 0.9 * e, 1.4 * e, 'coeur')])
    for rang, (n, haut, larg, angle, dep) in enumerate(((8, 3.4, 2.1, 1.2, 0), (6, 3.1, 1.9, 0.68, 0.5))):
        for k in range(n):
            t = 2 * math.pi * (k + dep) / n
            d = 0.55 * e * (0.5 + 0.5 * ouvert)
            r.enfants.append(Piece('%s%d_%d' % (nom, rang, k), (-math.sin(t) * d, 0, -math.cos(t) * d), (0.1 + (angle - 0.1) * ouvert, t, 0),
                                   boites=[(-larg / 2 * e, -haut * e, -0.1, larg * e, haut * e, 0.2, 'petale')]))
    return r


CAPE = 7


def voyageur(ouverture=0.0):
    """ouverture : 0 la cape tombe, 1 elle s'ouvre pour planer (pour l'apercu ; en jeu, VoyageurModele.cape)."""
    tete = Piece('armorHead', (0, 0, 0), boites=plateau(8.8, -7.0, 0.6) + plateau(6.6, -8.2, 1.3) + plateau(4.5, -9.4, 1.3) + plateau(2.4, -10.5, 1.2) + [
        (-4.4, -2.2, -4.5, 8.8, 2.3, 9.0, 'echarpe'), (-4.4, -7.0, -4.4, 0.7, 5.0, 0.7, 'cuir'), (3.7, -7.0, -4.4, 0.7, 5.0, 0.7, 'cuir')])
    tete.enfants = [fleur('chapeau', (0, -10.3, 0), 0.4, 0.75)]
    corps = Piece('armorBody', (0, 0, 0), boites=[
        (-4.4, -0.2, -2.5, 8.8, 11.4, 5.0, 'tissu'), (-3.6, 1.8, -3.1, 7.2, 5.6, 0.8, 'ecaille'), (-3.2, 1.8, 2.3, 6.4, 5.6, 0.6, 'ecaille')])
    for k in range(CAPE):  # la cape : de longs petales qui tombent
        t = math.radians(105 + k * 25)
        dos = max(0.0, -math.cos(t))
        corps.enfants.append(Piece('cape%d' % k, (-math.sin(t) * 4.2, -0.4, 2.7 + 0.1 * (k % 2)), (-(0.5 - 0.2 * dos) * (1 - ouverture) - 1.4 * ouverture, t, 0), boites=[
            (-2.5, 0, -0.12 - 0.02 * (k % 2), 5.0, 9.0 + 8.0 * dos, 0.24, 'petale_bas')]))
    bras = Piece('armorRightArm', (-5, 2, 0), boites=[(-3.3, -2.2, -2.3, 4.6, 6.2, 4.6, 'tissu'), (-3.5, 5.2, -2.5, 4.9, 4.0, 5.0, 'ecaille'), (-3.6, 9.0, -2.6, 5.1, 0.7, 5.2, 'pat')])
    ceint = Piece('armorBelt', (0, 0, 0), boites=[(-4.6, 8.6, -2.8, 9.2, 2.4, 5.6, 'echarpe'), (-1.1, 8.7, -3.4, 2.2, 2.2, 0.8, 'coeur')])
    for k, (x, z, a) in enumerate(((-2.7, -2.6, 0.12), (2.7, -2.6, 0.12), (-2.4, 2.6, -0.12), (2.4, 2.6, -0.12))):
        ceint.enfants.append(Piece('pan%d' % k, (x, 10.8, z), (-a, 0, 0), boites=[(-2.1, 0, -0.2, 4.2, 6.8, 0.4, 'feuille'), (-1.3, 6.8, -0.2, 2.6, 1.2, 0.4, 'feuille')]))
    jambe = Piece('armorRightLeg', (-1.9, 12, 0), boites=[(-2.3, -0.2, -2.3, 4.6, 5.0, 4.6, 'tissu'), (-2.2, 4.8, -2.2, 4.4, 4.0, 4.4, 'bande')])
    botte = Piece('armorRightBoot', (-1.9, 12, 0), boites=[(-2.5, 9.2, -2.5, 5.0, 2.9, 5.0, 'cu'), (-2.3, 10.7, -3.5, 4.6, 1.4, 1.1, 'cu')])
    return [tete, corps] + paire(bras, 'armorLeftArm') + [ceint] + paire(jambe, 'armorLeftLeg') + paire(botte, 'armorLeftBoot')


# ------------------------------------------------------------------ la feuille qui pousse sous les pas
def feuille_flottante():
    y, x = np.mgrid[0:16, 0:16]
    dx, dy = x.ravel() - 7.5, y.ravel() - 7.5
    r, a = np.hypot(dx, dy), np.arctan2(dy, dx)
    P = np.stack([dx, dy, 0 * dx], 1)
    c = plat(FEUILLE, P, P) * (0.92 + 0.012 * r)[:, None]
    sect = (a / (2 * math.pi) * 8) % 1
    c[(np.minimum(sect, 1 - sect) * r < 0.42) & (r > 1)] = NERVURE
    c[r > 6.9] = FEUILLE_S
    vu = (r <= 7.9) & ~((np.abs(a - 0.7) * r < 1.0) & (r > 2.5))  # l'encoche du nenuphar
    return Image.fromarray(np.clip(np.concatenate([c, np.where(vu, 255, 0)[:, None]], 1), 0, 255).reshape(16, 16, 4).astype(np.uint8))


PLANTE = 'lemopemodv2:blocks/feuille_voyageuse'


def bloc():
    dessus = {'from': [0, 0.6, 0], 'to': [16, 0.6, 16], 'shade': False, 'faces': {c: {'uv': [0, 0, 16, 16], 'texture': '#feuille'} for c in ('up', 'down')}}
    S.ecrire_json('assets/lemopemodv2/models/block/feuille_voyageuse.json', {'ambientocclusion': False, 'textures': {'particle': PLANTE, 'feuille': PLANTE}, 'elements': [dessus]})
    croix = [{'from': [3.5, 0.6, 7.5], 'to': [11.5, 8.6, 7.5], 'shade': False, 'rotation': {'origin': [7.5, 0, 7.5], 'axis': 'y', 'angle': g},
              'faces': {c: {'uv': [0, 0, 16, 16], 'texture': '#fleur'} for c in ('north', 'south')}} for g in (45, -45)]
    S.ecrire_json('assets/lemopemodv2/models/block/feuille_voyageuse_fleur.json', {
        'ambientocclusion': False, 'textures': {'particle': PLANTE, 'feuille': PLANTE, 'fleur': 'lemopemodv2:blocks/fleure_de_lotus'}, 'elements': [dessus] + croix})
    choix = [{'model': 'lemopemodv2:block/feuille_voyageuse', 'y': y, 'weight': 5} for y in (0, 90, 180, 270)]
    S.ecrire_json('assets/lemopemodv2/blockstates/feuille_voyageuse.json', {'variants': {'': choix + [{'model': 'lemopemodv2:block/feuille_voyageuse_fleur', 'weight': 3}]}})


# ------------------------------------------------------------------ icones
S.PAL.update({'f': FEUILLE, 'F': FEUILLE_S, 'i': NERVURE, 't': (52, 92, 78), 'T': (34, 62, 54), 'K': (18, 46, 30)})
ICONES = {
    'voyageur_tortue_helmet': [
        '................', '.......nn.......', '.....nnLLnn.....', '.....nlLLln.....', '......nyyn......', '.....KKiiKK.....', '...KKffiiffKK...', '..KfiffiiffifK..',
        '.KffiffiiffiffK.', 'KffiffFiiFffiffK', 'KFFFFFFFFFFFFFFK', '.KKKKKKKKKKKKKK.', '...kk......kk...', '...kk......kk...', '....kkkkkkkk....', '.....kOOOOk.....'],
    'voyageur_tortue_chestplate': [
        '................', '..KKKKkOOkKKKK..', '.KttTkooookTttK.', '.KttTkkkkkkTttK.', '.KttkCCCCCCkttK.', '.KppksssssskppK.', '.nKKkCccccCkKKn.', '.nllksssssskLln.',
        'nllLkCccccCkLlln', 'nlLnksssssskmLln', 'nLLnTttttttTnLLn', '.nLnTttttttTnLn.', '..nnTppppppTnn..', '....KKKKKKKK....', '................', '................'],
    'voyageur_tortue_leggings': [
        '................', '..kkkkkkkkkkkk..', '..kooooYYooook..', '..kOOOOyyOOOOk..', '..KffifKKfiffK..', '..KffifKKfiffK..', '..KffifTTfiffK..', '..KffifTTfiffK..',
        '..KFfiKTTKifFK..', '...KFFK..KFFK...', '..kbbbk..kbbbk..', '..kBBbk..kbBBk..', '..kbbbk..kbbbk..', '..kbBBk..kBBbk..', '..kkkkk..kkkkk..', '................'],
    'voyageur_tortue_boots': [
        '................', '................', '................', '................', '..kkkk....kkkk..', '..kbbk....kbbk..', '..kBBk....kBBk..', '..kbbk....kbbk..',
        '.kCCCk....kCCCk.', '.kcccck..kcccck.', 'kCccsck..kcsccCk', 'kcccssk..ksscccK', 'KkkkkkK..KkkkkkK', 'KiffffiKKiffffiK', '.KFFFFFKKFFFFFK.', '..KKKKK..KKKKK..'],
}

# ------------------------------------------------------------------ recettes
E, C, L, N, FL = S.E, S.C, S.LA, ['minecraft:lily_pad', 'lemopemodv2:nenuphare'], 'lemopemodv2:fleuredelotus'
RECETTES = {
    'voyageur_tortue_helmet': (('.C.', 'NNN'), {'C': C, 'N': N}),
    'voyageur_tortue_chestplate': (('L.L', 'ECE', 'FFF'), {'L': L, 'E': E, 'C': C, 'F': FL}),
    'voyageur_tortue_leggings': (('LEL', 'N.N', 'L.L'), {'L': L, 'E': E, 'N': N}),
    'voyageur_tortue_boots': (('E.E', 'N.N'), {'E': E, 'N': N}),
}


def construire(ouverture=0.0):
    F.TW, F.TH = 256, 256
    pieces = voyageur(ouverture)
    pos = F.ranger(F.toutes(pieces))
    return pieces, pos, F.peindre(pieces, pos)


def main():
    if '--apercu' in sys.argv:
        for d in ('dragon_royal', 'armes_armures'):
            sys.path.insert(0, os.path.join(R, 'outils', d))
        import apercus as A
        from rendu import render
        peau = np.zeros((4, 4, 4), np.uint8)
        peau[:] = (150, 122, 104, 255)
        out = Image.new('RGB', (1500, 860), (20, 24, 26))
        for i, (a, o) in enumerate(((28, 0), (152, 0), (152, 1))):
            _, _, img = construire()
            pieces = voyageur(o)
            pos = F.ranger(F.toutes(pieces))
            out.paste(render(F.quads(pieces, pos, 0) + A.mannequin(1), [img, peau], (490, 600), a, 10, bg=A.fond_clair(490, 600))[0].convert('RGB'), (5 + 500 * i, 5))
        for i, ic in enumerate([S.dessin(l) for l in ICONES.values()] + [feuille_flottante()]):
            ic = ic.resize((224, 224), Image.NEAREST)
            out.paste(ic, (12 + 250 * i, 620), ic)
        out.save('/tmp/voyageur.png')
        return
    pieces, pos, img = construire()
    Image.fromarray(img).save(os.path.join(S.TEX, 'entities/voyageur_tortue.png'))
    feuille_flottante().save(os.path.join(S.TEX, 'blocks/feuille_voyageuse.png'))
    bloc()
    for nom, l in ICONES.items():
        S.dessin(l).save(os.path.join(S.TEX, 'items', nom + '.png'))
        S.ecrire_json('assets/lemopemodv2/models/item/%s.json' % nom, {'parent': 'item/generated', 'textures': {'layer0': 'lemopemodv2:items/' + nom}})
    for nom, (motif, cle) in RECETTES.items():
        S.ecrire_json('data/lemopemodv2/recipes/%s.json' % nom, {
            'type': 'minecraft:crafting_shaped', 'pattern': [l.replace('.', ' ') for l in motif], 'key': {k: [{'item': i} for i in v] if isinstance(v, list) else {'item': v} for k, v in cle.items()},
            'result': {'item': 'lemopemodv2:' + nom, 'count': 1}})
    champs, corps = F.java_modele(pieces, pos)
    src = open(os.path.join(ICI, 'VoyageurModele.java.modele')).read()
    with open(JAVA, 'w') as fo:
        fo.write(src.replace('// CHAMPS', '\n'.join(l[1:] for l in champs).strip()).replace('// BOITES', '\n'.join(l[1:] for l in corps).strip()))


if __name__ == '__main__':
    main()
