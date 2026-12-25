"""La tenue du samourai des tortues : modele, textures, icones, modeles d'objets et recettes.

    python3 outils/samourai/fabriquer.py             # ecrit dans le mod
    python3 outils/samourai/fabriquer.py --apercu    # planche dans /tmp/samourai.png

Les boites, l'atlas et la peinture viennent du moteur de outils/armure_papillon. Ici : la silhouette choisie par le proprietaire
(« Le samourai des tortues »), le lotus geant de l'abri et la planche du jardin.
"""
import importlib.util as iu
import json
import math
import os
import sys

import numpy as np
from PIL import Image

ICI = os.path.dirname(os.path.abspath(__file__))
R = os.path.abspath(os.path.join(ICI, '..', '..'))
RES = os.path.join(R, 'src/main/resources')
TEX = os.path.join(RES, 'assets/lemopemodv2/textures')
JAVA = os.path.join(R, 'src/main/java/net/mcreator/lemopemod/tortue/client/SamouraiModele.java')
sp = iu.spec_from_file_location('papillon', os.path.join(R, 'outils/armure_papillon/fabriquer.py'))
F = iu.module_from_spec(sp)
sp.loader.exec_module(F)
Piece, bruit = F.Piece, F.bruit
F.SANS_TRAIT = {'cara', 'pat_rond', 'petale', 'grand_bas', 'grand_haut'}

CU, CU_C, CU_S = (206, 112, 66), (250, 178, 124), (138, 66, 40)
PAT, PAT_S = (96, 188, 160), (44, 118, 104)
ORANGE, ORANGE_C, ORANGE_S = (232, 84, 18), (255, 140, 48), (150, 44, 12)
VERT, VERT_S = (34, 150, 62), (18, 96, 44)
CREME, CREME_S = (240, 214, 150), (176, 138, 82)
LO_S, LO, LO_C = (190, 24, 150), (250, 76, 214), (255, 200, 246)


def plat(c, P, Pg, clair=None):
    """Couleur franche : très peu de grain, un peu plus claire en haut."""
    h = (P[:, 1] - P[:, 1].min()) / max(1e-6, np.ptp(P[:, 1]))
    b = np.repeat(np.array(c, float)[None], len(P), 0) * (1.08 - 0.2 * h)[:, None]
    b *= (0.965 + 0.07 * bruit(Pg, 2.5, 3))[:, None]
    if clair is not None and np.ptp(P[:, 1]) > 0.5:
        b[P[:, 1] < P[:, 1].min() + 0.45] = clair
    return b


def petale(P, n):
    x = P[:, 0]
    y = P[:, 1]
    demi = max(1e-6, np.abs(x).max())
    h = (y.max() - y) / max(1e-6, np.ptp(y))
    prof = np.where(h < 0.55, 0.66 + 0.34 * np.sin(h / 0.55 * math.pi / 2), np.sqrt(np.clip(1 - ((h - 0.55) / 0.47) ** 2, 0, 1)))
    ok = np.abs(x) / demi <= prof + 0.02
    c = F.melange(LO_S, LO, 0.2 + h * 1.2)
    c = F.melange(c, LO_C, np.clip((h - 0.66) * 2.6, 0, 1))
    ner = (np.abs(x) < 0.09 * demi) & (h < 0.8)
    c[ner] = c[ner] * 0.84
    if abs(n[0][1]) > 0.9:
        ok[:] = False
    return np.concatenate([c, np.where(ok, 255, 0)[:, None]], 1)


def grand_petale(P, bas):
    """Petale de l'abri : le bas est plein, le haut finit en pointe claire."""
    h = (P[:, 1].max() - P[:, 1]) / max(1e-6, np.ptp(P[:, 1]))
    x = np.abs(P[:, 0]) / 6.5
    if bas:
        ok = x <= 0.6 + 0.4 * np.sin(h * math.pi / 2) + 0.02
        c = F.melange(LO_S, LO, 0.1 + h)
    else:
        ok = x <= np.sqrt(np.clip(1 - h ** 2, 0, 1)) + 0.02
        c = F.melange(LO, LO_C, h * 1.1)
    c = c * (0.92 + 0.14 * bruit(P, 1.2, 4))[:, None]
    ner = np.abs((P[:, 0] * 0.42) % 1 - 0.5) < 0.09
    c[ner] = c[ner] * 0.86
    return np.concatenate([c, np.where(ok, 255, 0)[:, None]], 1)


def peindre_point(mat, P, n, Pg):
    N = len(P)
    x, y = Pg[:, 0], Pg[:, 1]
    if mat == 'petale':
        return petale(P, n)
    if mat in ('grand_bas', 'grand_haut'):
        return grand_petale(P, mat == 'grand_bas')
    if mat == 'cu':
        b = plat(CU, P, Pg, CU_C)
    elif mat == 'cu_s':
        b = plat(CU_S, P, Pg)
    elif mat in ('pat', 'pat_rond'):
        b = plat(PAT, P, Pg)
    elif mat == 'pat_s':
        b = plat(PAT_S, P, Pg)
    elif mat == 'vert':
        b = plat(VERT_S, P, Pg)
    elif mat == 'creme':
        b = plat(CREME, P, Pg)
    elif mat == 'cara':  # écailles de la carapace : une au centre, les autres en rayons
        b = plat(ORANGE, P, Pg)
        dx, dy = x / F.CARA[0], (y - F.CARA[2]) / F.CARA[1]
        r, a = np.hypot(dx, dy), np.arctan2(dy, dx)
        sect = (a / (2 * math.pi) * 6) % 1
        ray = (np.minimum(sect, 1 - sect) * r * 6 < 0.30) & (r > 0.44)
        cer = np.abs(r - 0.46) < 0.055
        b = F.melange(b, ORANGE_C, np.clip(1 - np.abs(r - 0.24) * 5, 0, 0.7))
        b = F.melange(b, ORANGE_C, np.clip(1 - np.abs(r - 0.72) * 6, 0, 0.6))
        b[ray | cer] = ORANGE_S
    elif mat == 'lame':  # petites lames lacées, bien rangées
        b = plat(CU, P, Pg)
        v = (P[:, 1] - P[:, 1].min()) / 1.5
        u = P[:, 0] if abs(n[0][0]) < 0.5 else P[:, 2]
        b = b * (1.12 - 0.34 * (v % 1))[:, None]
        b[(v % 1) > 0.70] = CU_S
        b[((v % 1) < 0.34) & (np.abs((u / 2) % 1 - 0.5) < 0.13)] = PAT
    elif mat == 'echarpe':
        b = plat(ORANGE, P, Pg)
    elif mat == 'bande':  # bandes de tissu autour des jambes
        b = plat(CREME, P, Pg)
        b[((P[:, 1] + 0.3 * P[:, 0]) % 1.4) < 0.45] = CREME_S
    elif mat == 'cuir':
        b = plat((96, 58, 34), P, Pg)
    elif mat == 'coeur':
        b = plat((255, 214, 90), P, Pg)
    else:
        raise KeyError(mat)
    return np.concatenate([b, np.full((N, 1), 255.0)], 1)


F.peindre_point = peindre_point


# ------------------------------------------------------------------ la tenue
def rond(c, ra, rb, z0, ep, mat):
    """Disque en boîtes, posé dans le dos."""
    out = []
    for i, (fa, fb) in enumerate(((0.46, 1), (0.74, 0.86), (0.92, 0.62), (1, 0.34))):
        a, b, d = ra * fa, rb * fb, 0.012 * i
        out.append((c[0] - a, c[1] - b, z0 + d, 2 * a, 2 * b, ep - 2 * d, mat))
    return out


def dome(c, ra, rb, z0, prof, n, bord='pat_rond'):
    out = rond(c, ra + 0.5, rb + 0.5, z0, 0.9, bord)
    for k in range(n):
        t = (k + 0.5) / n
        f = math.sqrt(1 - (t * 0.93) ** 2)
        out += rond(c, ra * f, rb * f, z0 + 0.7 + prof * k / n, prof / n + 0.05, 'cara')
    return out


def paire(p, nom):
    return [p, F.miroir(p, nom)]


def samourai():
    F.CARA = (4.6, 5.2, 5.0)
    tete = Piece('armorHead', (0, 0, 0), boites=[
        (-4.6, -8.8, -4.6, 9.2, 3.4, 9.2, 'cu'), (-3.6, -9.8, -3.6, 7.2, 1.1, 7.2, 'cu'), (-2.2, -10.5, -2.2, 4.4, 0.8, 4.4, 'pat'),
        (-4.9, -5.9, -5.9, 9.8, 0.9, 2.4, 'pat'), (-3.4, -2.9, -4.9, 6.8, 3.1, 1.0, 'cu_s'), (-1.6, -2.4, -5.3, 3.2, 0.7, 0.6, 'creme')])
    tete.enfants.append(Piece('nuque', (0, -5.6, 3.6), (0.5, 0, 0), boites=[(-5.4, 0, 0, 10.8, 5.0, 0.7, 'lame')]))
    for s in (-1, 1):
        tete.enfants.append(Piece('joue' + ('D' if s < 0 else 'G'), (s * 4.3, -5.6, 0), (0, 0, -s * 0.48), boites=[(-0.35, 0, -2.6, 0.7, 4.8, 6.4, 'lame')]))
    for k, (a, h) in enumerate(((0, 5.4), (-0.5, 5.0), (0.5, 5.0), (-1.0, 4.4), (1.0, 4.4))):
        tete.enfants.append(Piece('cimier%d' % k, (math.sin(a) * 0.7, -6.6, -5.3 - 0.08 * (2 - abs(a) * 2)), (0, 0, a), boites=[(-1.35, -h, -0.12, 2.7, h, 0.24, 'petale')]))
    tete.boites.append((-0.9, -7.2, -5.9, 1.8, 1.6, 0.7, 'coeur'))
    corps = Piece('armorBody', (0, 0, 0), boites=[
        (-4.6, -0.3, -2.8, 9.2, 2.2, 5.4, 'vert'), (-4.7, 1.8, -3.0, 9.4, 7.6, 5.6, 'lame'), (-3.9, -0.4, -3.1, 1.5, 2.8, 0.8, 'echarpe'), (2.4, -0.4, -3.1, 1.5, 2.8, 0.8, 'echarpe')]
                  + dome((0, 5.0), 4.6, 5.2, 2.5, 2.8, 4))
    bras = Piece('armorRightArm', (-5, 2, 0), boites=[(-3.3, -2.2, -2.3, 4.6, 7.2, 4.6, 'vert'), (-3.6, 4.6, -2.6, 5.0, 4.8, 5.2, 'cu')])
    sode = Piece('sodeD', (-3.3, -2.8, 0), (0, 0, 0.24), boites=[(-0.8, 0, -3.6, 0.9, 1.0, 7.2, 'pat'), (-0.7, 0.9, -3.5, 0.8, 7.6, 7.0, 'lame'), (-0.8, 8.4, -3.6, 0.9, 0.7, 7.2, 'echarpe')])
    bras.enfants = [sode]
    ceint = Piece('armorBelt', (0, 0, 0), boites=[(-4.9, 9.2, -3.2, 9.8, 1.7, 6.0, 'echarpe'), (-1.2, 9.0, -3.8, 2.4, 2.1, 0.8, 'coeur')])
    for k, (x, z, ax, az) in enumerate(((-2.6, -2.9, -0.16, 0), (2.6, -2.9, -0.16, 0), (-2.6, 2.9, 0.16, 0), (2.6, 2.9, 0.16, 0))):
        ceint.enfants.append(Piece('kusa%d' % k, (x, 10.8, z), (ax, 0, az), boites=[(-2.3, 0, -0.3, 4.6, 6.0, 0.6, 'lame'), (-2.4, 6.0, -0.35, 4.8, 0.6, 0.7, 'echarpe')]))
    jambe = Piece('armorRightLeg', (-1.9, 12, 0), boites=[(-2.3, -0.2, -2.3, 4.6, 7.6, 4.6, 'vert')])
    botte = Piece('armorRightBoot', (-1.9, 12, 0), boites=[(-2.5, 7.0, -2.5, 5.0, 5.1, 5.0, 'bande'), (-1.8, 5.8, -3.1, 3.6, 4.9, 0.8, 'cu'), (-2.4, 10.8, -3.4, 4.8, 1.3, 1.0, 'cuir')])
    return [tete, corps] + paire(bras, 'armorLeftArm') + [ceint] + paire(jambe, 'armorLeftLeg') + paire(botte, 'armorLeftBoot')


# ------------------------------------------------------------------ le lotus geant et le jardin
def lotus_geant():
    """Un petale en deux morceaux : memes boites que client/LotusRendu.java (texture 64 x 32)."""
    F.TW, F.TH = 64, 32
    bas = Piece('bas', (0, 0, 0), boites=[(-6.5, -20, -0.3, 13, 20, 0.6, 'grand_bas')])
    haut = Piece('haut', (0, 0, 0), boites=[(-6.5, -22, -0.3, 13, 22, 0.6, 'grand_haut')])
    return Image.fromarray(F.peindre([bas, haut], {id(bas.boites[0]): (0, 0), id(haut.boites[0]): (29, 0)}))


def jardin():
    """Treize carres de 16 : l'herbe, cinq iris, le lotus, les six avalvivants (ordre de tortue/Avalvivant.java)."""
    out = Image.new('RGBA', (13 * 16, 16))
    al = np.random.RandomState(5)
    h = np.zeros((16, 16, 4), np.uint8)
    h[..., 3] = 255
    h[..., :3] = np.clip(np.array((92, 172, 66)) + al.randint(-16, 17, (16, 16, 1)) * np.array((1, 1.2, 0.8)), 0, 255)
    for _ in range(7):  # quelques petales tombes
        h[al.randint(16), al.randint(16), :3] = LO_C
    out.paste(Image.fromarray(h), (0, 0))
    noms = ['iris_' + k for k in ('rose', 'jaune', 'bleu', 'blanche', 'orange')] + ['fleure_de_lotus'] + [
        'plante_avalvivant' + k for k in ('_jaune', '_bleu', '_violette', '_rouge', '_blanche', 'noir')]
    for i, n in enumerate(noms):
        out.paste(Image.open(os.path.join(TEX, 'blocks', n + '.png')).convert('RGBA'), (16 * (i + 1), 0))
    return out


# ------------------------------------------------------------------ icones
PAL = {'k': (72, 32, 22), 'c': CU, 'C': CU_C, 's': CU_S, 'p': PAT, 'P': PAT_S, 'o': ORANGE, 'O': ORANGE_S, 'v': VERT_S, 'V': VERT,
       'l': LO, 'L': LO_C, 'm': LO_S, 'n': (92, 8, 74), 'y': (240, 170, 40), 'Y': (255, 224, 110), 'b': CREME, 'B': CREME_S, 'g': (30, 98, 50),
       'G': (74, 164, 78)}
ICONES = {
    'samourai_tortue_helmet': [
        '......nLLn......', '...nnnLllLnnn...', '..nLLlLllLlLLn..', '..nLllnllnllLn..', '...nllmllmlln...', '..kkmmmyymmmkk..', '.kCCcmmYYmmcCCk.', '.kCccccccccccsk.',
        'PppppppppppppppP', '.kPPPPPPPPPPPPk.', 'kcpk........kpck', 'kspkk......kkpsk', 'kcpkskkkkkkskpck', 'kspk.ksbbsk.kpsk', 'kook.kssssk.kook', '.kk...kkkk...kk.'],
    'samourai_tortue_chestplate': [
        '................', '.PPP.kk..kk.PPP.', 'PpppPvokkovPpppP', 'kcpckvovvovkcpck', 'kspskvoVVovkspsk', 'kcpckcccccckcpck', 'kspskpcpcpckspsk', 'kcpcksssssskcpck',
        'kooskcccccckoosk', '.kkkkpcpcpckkkk.', '....ksssssskk...', '....kcccccck....', '....kpcpcpck....', '....kooYYook....', '....kOOyyOOk....', '.....kkkkkk.....'],
    'samourai_tortue_leggings': [
        '................', '..kkkkkkkkkkkk..', '..kooooYYooook..', '..kOOOOyyOOOOk..', '..kcccckkcccck..', '..kpcpckkpcpck..', '..ksssskkssssk..', '..kcccckkcccck..',
        '..kpcpckkpcpck..', '..kooookkooook..', '..kvvvk..kvvvk..', '..kvVvk..kvVvk..', '..kvvvk..kvvvk..', '..kvvvk..kvvvk..', '..kkkkk..kkkkk..', '................'],
    'samourai_tortue_boots': [
        '................', '................', '................', '..kkkkk..kkkkk..', '..kCCck..kcCCk..', '..kCcck..kccCk..', '.kbcccBkkBcccbk.', '.kBcccbkkbcccBk.',
        '.kbcccBkkBcccbk.', '.kBcssbkkbsscBk.', '.kbbbbBkkBbbbbk.', 'kkkkkkBkkBkkkkkk', 'kOOOOkbkkbkOOOOk', 'kkkkkkkkkkkkkkkk', '................', '................'],
    'ecaille_cuivre': [
        '................', '.....PPPPPP.....', '...PPppppppPP...', '..PpkkkkkkkkpP..', '..PkCCCCCccckP..', '.PpkCCccccccspP.', '.PkCCkkkkkkcskP.', '.PkCckCCcckcskP.',
        '.PkCckCccskcskP.', '.PkcckccsskcskP.', '..PkckkkkkkskP..', '..PkcccccsssPP..', '...PkccssskP....', '....PkssskP.....', '.....PkkkP......', '......PPP.......'],
    'coeur_lotus': [
        '.......nn.......', '......nLLn......', '..nn..nLLn..nn..', '.nLLnnLllLnnLLn.', '.nLllnLllLnllLn.', '.nLlllnllnlllLn.', '..nllyyyyyylln..', '.nnlyyYYYYyylnn.',
        'nLlnyYYLLYYynlLn', '.nllyyYYYYyylln.', '..nmmyyyyyymmn..', '...nmmmmmmmmn...', '..ggnnnnnnnngg..', '.gGGGGGGGGGGGGg.', '..gggGGGGGGggg..', '.....gggggg.....'],
}
VEILLE = {  # le petit lotus de l'ecran : ouvert (tout va bien), ferme (un mort approche)
    'ouvert': [
        '................', '.......nn.......', '......nLLn......', '..nn.nLllLn.nn..', '.nLLnnLllLnnLLn.', '.nLllnLllLnllLn.', '.nLlllnllnlllLn.', '..nllllYYlllln..',
        'nnnnllYYYYllnnnn', 'nLLllmyYYymllLLn', '.nllllmyymlllln.', '..nnmmmmmmmmnn..', '.gGGnnnnnnnnGGg.', '..ggGGGGGGGGgg..', '....gggggggg....', '................'],
    'ferme': [
        '.......kk.......', '......kmmk......', '......kmmk......', '.....kmllmk.....', '.....kmllmk.....', '....kmmllmmk....', '....kmlnnlmk....', '...kmmlnnlmmk...',
        '...kmmlnnlmmk...', '...kmmmnnmmmk...', '...kmmmnnmmmk...', '....kmmmmmmk....', '.....kgggggk....', '......kggk......', '......kggk......', '.......kk.......'],
}


def dessin(lignes):
    im = Image.new('RGBA', (16, 16))
    for y, l in enumerate(lignes):
        assert len(l) == 16, (y, l)
        for x, c in enumerate(l):
            if c != '.':
                im.putpixel((x, y), tuple(PAL[c]) + (255,))
    return im


# ------------------------------------------------------------------ recettes
E, C, LA = 'lemopemodv2:ecaille_cuivre', 'lemopemodv2:coeur_lotus', 'lemopemodv2:laineverdoyante'
RECETTES = {
    'ecaille_cuivre': (('.L.', 'LPL', '.L.'), {'L': 'lemopemodv2:coopperingot', 'P': 'lemopemodv2:piecetortue'}),
    'coeur_lotus': (('.A.', 'RFM', '.A.'), {'A': ['lemopemodv2:avalvivant' + k for k in ('jaune', 'bleu', 'violet', 'rouge', 'blanche', 'noir')],
                                            'R': 'lemopemodv2:racinedetigedor', 'F': 'lemopemodv2:fleuredelotus', 'M': 'lemopemodv2:miel_sanctuaire'}),
    'samourai_tortue_helmet': (('ECE', 'E.E'), {'E': E, 'C': C}),
    'samourai_tortue_chestplate': (('E.E', 'ECE', 'LEL'), {'E': E, 'C': C, 'L': LA}),
    'samourai_tortue_leggings': (('ECE', 'E.E', 'L.L'), {'E': E, 'C': C, 'L': LA}),
    'samourai_tortue_boots': (('LCL', 'E.E'), {'E': E, 'C': C, 'L': LA}),
}


def ecrire_json(chemin, d):
    with open(os.path.join(RES, chemin), 'w') as fo:
        json.dump(d, fo, indent=2, ensure_ascii=False)
        fo.write('\n')


def construire():
    F.TW, F.TH = 256, 128
    pieces = samourai()
    pos = F.ranger(F.toutes(pieces))
    return pieces, pos, F.peindre(pieces, pos)


def main():
    pieces, pos, img = construire()
    if '--apercu' in sys.argv:
        for d in ('dragon_royal', 'armes_armures'):
            sys.path.insert(0, os.path.join(R, 'outils', d))
        import apercus as A
        from rendu import render
        peau = np.zeros((4, 4, 4), np.uint8)
        peau[:] = (150, 122, 104, 255)
        q = F.quads(pieces, pos, 0) + A.mannequin(1)
        out = Image.new('RGB', (1500, 860), (20, 24, 26))
        for i, a in enumerate((28, 0, 152)):
            out.paste(render(q, [img, peau], (490, 600), a, 10, bg=A.fond_clair(490, 600))[0].convert('RGB'), (5 + 500 * i, 5))
        for i, l in enumerate(list(ICONES.values()) + list(VEILLE.values())):
            ic = dessin(l).resize((176, 176), Image.NEAREST)
            out.paste(ic, (8 + 186 * i, 640), ic)
        out.save('/tmp/samourai.png')
        return
    Image.fromarray(img).save(os.path.join(TEX, 'entities/samourai_tortue.png'))
    lotus_geant().save(os.path.join(TEX, 'entities/lotus_geant.png'))
    jardin().save(os.path.join(TEX, 'entities/jardin_lotus.png'))
    hud = Image.new('RGBA', (32, 16))
    hud.paste(dessin(VEILLE['ouvert']), (0, 0))
    hud.paste(dessin(VEILLE['ferme']), (16, 0))
    hud.save(os.path.join(TEX, 'screens/lotus_veille.png'))
    for nom, l in ICONES.items():
        dessin(l).save(os.path.join(TEX, 'items', nom + '.png'))
        ecrire_json('assets/lemopemodv2/models/item/%s.json' % nom, {'parent': 'item/generated', 'textures': {'layer0': 'lemopemodv2:items/' + nom}})
    for nom, (motif, cle) in RECETTES.items():
        ecrire_json('data/lemopemodv2/recipes/%s.json' % nom, {
            'type': 'minecraft:crafting_shaped', 'pattern': [l.replace('.', ' ') for l in motif],
            'key': {k: [{'item': i} for i in v] if isinstance(v, list) else {'item': v} for k, v in cle.items()},
            'result': {'item': 'lemopemodv2:' + nom, 'count': 1}})
    champs, corps = F.java_modele(pieces, pos)
    src = open(os.path.join(ICI, 'SamouraiModele.java.modele')).read()
    with open(JAVA, 'w') as fo:
        fo.write(src.replace('// CHAMPS', '\n'.join(l[1:] for l in champs).strip()).replace('// BOITES', '\n'.join(l[1:] for l in corps).strip()))


if __name__ == '__main__':
    main()
