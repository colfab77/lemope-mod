"""Les alchimistes du lotus (Laboratoire de la cite) : le corps exact des tortues du Sanctuaire Verdoyant (outils/tortues/modele.py),
meme peau, meme carapace orange (elle ne change jamais), avec un habit et des outils d'alchimiste.
planche : python3 outils/peuples_cite/tortue_cite.py sortie.png   (depuis la racine)"""
import os
import sys
from PIL import Image, ImageDraw, ImageFont

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'tortues'))
from modele import faces  # noqa: E402
import fabriquer as F  # noqa: E402
from fabriquer import hx, nuance, uni, paille, osier, bouquet, bois, T  # noqa: E402

LUEURS = {'4DF2C0', 'B8FFE8', 'FFB43C', 'FFE9A0', '6CB8FF', 'D4ECFF', 'E070FF', 'F8D0FF'}


def cuivre(f, x, y, l, h, al):
    bord = f not in ('haut', 'bas') and y in (0, h - 1)
    return nuance(hx('8A4726' if bord else 'D07C46'), 1 + al.uniform(-.09, .09))


def potion(c, clair):
    """un flacon : le verre en haut, le liquide qui brille en bas."""
    def m(f, x, y, l, h, al):
        if f == 'haut' or (f != 'bas' and y < h * .35):
            return nuance(hx('CFEDE6'), 1 + al.uniform(-.05, .05))
        return ('lueur', hx(clair if al.random() < .2 else c))
    return m


def lotus(f, x, y, l, h, al):
    if f == 'haut':
        return hx('FFD75E') if l // 3 <= x < l - l // 3 and h // 3 <= y < h - h // 3 else hx('FF7BE6')
    if f == 'bas':
        return hx('2E8B3A')
    if y == 0 and x % 2:
        return None
    return hx(['FFB4F2', 'FF5CE6', 'EC2CC8', 'C61AA6'][min(3, y * 4 // h)])


def feuille(f, x, y, l, h, al):
    if f in ('haut', 'bas'):
        cx, cy = abs(x - l / 2 + .5), abs(y - h / 2 + .5)
        if cx + cy > l * .78 or (cx < 1 and y > h * .62):
            return None                                                     # rond, avec l'entaille du nenuphar
        return hx('74C760') if cx < 1 or cy < 1 or abs(cx - cy) < .6 else nuance(hx('2E8B3A'), 1 + al.uniform(-.08, .08))
    return hx('1E6B2C') if 2 < x < l - 3 else None


def lunettes(f, x, y, l, h, al):
    if f == 'avant' and 0 < y < h - 1 and x % 5 in (1, 2, 3):
        return hx('BFF4FF') if x % 5 == 1 else hx('4FB6D8')
    return cuivre(f, x, y, l, h, al)


def barbe(f, x, y, l, h, al):
    if f not in ('haut', 'bas') and y >= h - 3 and abs(x - l / 2 + .5) > (h - y) * .9:
        return None
    return nuance(hx('EFEBE0'), .84 if x % 2 else 1)


def sangle(f, x, y, l, h, al):
    if f == 'avant' and abs(x - l / 2 + .5) < 1.5:
        return hx('F2C84B')
    return nuance(hx('5A3318'), 1 + al.uniform(-.08, .08))


def livre(f, x, y, l, h, al):
    if f in ('haut', 'bas', 'gauche'):
        return hx('F1E4C2')
    return hx('F2C84B') if x in (0, l - 1) and y in (0, h - 1) or (f == 'avant' and abs(x - l / 2 + .5) + abs(y - h / 2 + .5) < 2) else hx('7A2436')


vert, ambre, bleu, violet = potion('4DF2C0', 'B8FFE8'), potion('FFB43C', 'FFE9A0'), potion('6CB8FF', 'D4ECFF'), potion('E070FF', 'F8D0FF')


def ceinture(a, b, c):
    return [('corps', -3.5, -5, -2.3, 7, 1, 5, sangle), ('corps', -3, -4.4, -3, 1, 2, 1, a), ('corps', -1.5, -4.4, -3.2, 1, 2, 1, b), ('corps', 2, -4.4, -3, 1, 2, 1, c)]


def fiole(piece, x, y, z, m):
    return [(piece, x, y, z, 2, 3, 2, m), (piece, x + .5, y - 1, z + .5, 1, 1, 1, uni('8A5A30'))]


# nom : (titre, couleurs du tissu et du plastron, [(piece, x, y, z, l, h, p, motif)])
CITE = {
    'lotus': ('Alchimiste', {'tissu': '4FA79A', 'ceinture': 'B8763A'}, ceinture(vert, ambre, violet) + [
        ('tete', -4.5, -5, -4.5, 9, 1, 9, paille), ('tete', -3, -6, -3, 6, 1, 6, paille), ('tete', -1.5, -7, -1.5, 3, 1, 3, paille), ('tete', -1.5, -9, -1.5, 3, 2, 3, lotus),
        ('carapace', -3, -8, 4, 5, 5, 3, cuivre), ('carapace', -2, -9, 4.5, 3, 1, 2, cuivre), ('carapace', -1, -12, 5, 1, 3, 1, cuivre), ('carapace', 0, -12, 5, 3, 1, 1, cuivre),
        ('carapace', 2, -11, 4, 3, 4, 3, vert)] + fiole('main_d', -2, 1, -4, vert)),
    'herbes': ('Herboriste', {'tissu': 'C9D77A', 'ceinture': '4E7A35'}, ceinture(vert, vert, ambre) + [
        ('tete', -5, -5, -5, 10, 1, 10, feuille), ('tete', 0, -7, -3, 3, 2, 3, lotus),
        ('carapace', -3, -8, 4, 6, 6, 3, osier), ('carapace', -3, -10, 4, 6, 2, 3, bouquet),
        ('main_g', -1, 2, -5, 3, 2, 3, bois), ('main_g', 0, -1, -4, 1, 3, 1, uni('D9CDB4'))] + fiole('main_d', -2, 1, -4, ambre)),
    'verre': ('Souffleuse de verre', {'tissu': 'D9A05B', 'ceinture': '6A3B22'}, ceinture(bleu, ambre, bleu) + [
        ('tete', -2.5, -5.2, -2.5, 5, 1, 5, sangle), ('tete', -2.5, -5.6, -3, 5, 2, 1, lunettes), ('tete', -1, -7, -.5, 2, 2, 2, lotus),
        ('carapace', -3, -10, 4, 6, 6, 5, bleu), ('carapace', -1.5, -12, 5, 3, 2, 3, cuivre), ('carapace', -3.5, -4, 3.8, 7, 1, 5, cuivre),
        ('main_d', -1, -5, -3, 1, 12, 1, cuivre), ('main_d', -2, -8, -4, 3, 3, 3, ambre)]),
    'maitre': ('Vieux maître', {'tissu': '7B5AA6', 'ceinture': 'C7962E'}, ceinture(violet, bleu, vert) + [
        ('tete', -2, -1, -3.6, 4, 5, 1, barbe), ('tete', -2.6, -4, -2.6, 2, 1, 1, uni('EFEBE0')), ('tete', .6, -4, -2.6, 2, 1, 1, uni('EFEBE0')),
        ('tete', -3, -5, -3, 6, 1, 6, F.coiffe), ('tete', -2, -7, -2, 4, 2, 4, F.coiffe), ('tete', -1.5, -9, -1.5, 3, 2, 3, lotus),
        ('corps', -4, -10, -2, 8, 2, 5, F.col_chamane), ('main_g', 0, 0, -5, 4, 5, 1, livre),
        ('main_d', -1, -7, -3, 1, 14, 1, bois), ('main_d', -2, -10, -4, 3, 3, 3, violet)]),
}


def ranger(extra):
    """Une place dans la texture pour chaque boite (plan de 64 de large, sous le corps de base)."""
    out, x, y, rang = {}, 0, 36, 0
    for i in sorted(range(len(extra)), key=lambda i: -(extra[i][5] + extra[i][6])):
        _, _, _, _, w, h, d, _ = extra[i]
        if x + 2 * (w + d) > 64:
            x, y, rang = 0, y + rang, 0
        out[i] = (x, y); x += 2 * (w + d); rang = max(rang, h + d)
    return [out[i] for i in range(len(extra))], y + rang


def faire(nom):
    """-> boites (comme modele.py : piece, u, v, x, y, z, l, h, p), texture, lueur, hauteur du plan"""
    _, couleurs, extra = CITE[nom]
    uv, bas = ranger(extra)
    haut = 64 if bas <= 64 else 128
    base = Image.open(T + 'entities/texture_tortue_pets_habiller.png').convert('RGBA')
    base.paste((0, 0, 0, 0), (0, 72, 128, 128))
    F.teinter(base, couleurs)
    img = Image.new('RGBA', (128, haut * 2), (0, 0, 0, 0)); img.paste(base, (0, 0))
    glow = Image.new('RGBA', img.size, (0, 0, 0, 0))
    boites = []
    for (p, x, y, z, w, h, d, motif), (u, v) in zip(extra, uv):
        b = (p, u, v, x, y, z, w, h, d); boites.append(b)
        braises = []

        def peint(f, i, j, l, hh, al):
            c = motif(f, i, j, l, hh, al)
            if c and c[0] == 'lueur':
                fu, fv = faces(u, v, w, h, d)[f][:2]
                braises.append((fu * 2 + i, fv * 2 + j, c[1])); return c[1]
            return c
        F.peindre(img, b, peint)
        for i, j, c in braises:
            img.putpixel((i, j), c + (255,)); glow.putpixel((i, j), c + (255,))
    return boites, img, glow, haut


def planche(sortie):
    sys.argv = ['voir', os.devnull + '.png']
    import types
    src = open(os.path.join(ICI, '..', 'tortues', 'voir.py'), encoding='utf-8').read().rsplit('main(sys.argv[1])', 1)[0]
    V = types.ModuleType('voir'); exec(src, V.__dict__)
    lots = [('Marchande du Sanctuaire (déjà en jeu)', V.tortue(None))]
    ouvre = Image.open
    for n, (titre, _, _) in CITE.items():
        boites, img, _, _ = faire(n)
        V.EXTRA[n] = boites
        V.Image = types.SimpleNamespace(open=lambda *_a, _i=img: _i, new=Image.new)
        lots.append((titre, V.tortue(n)))
        V.Image = Image
    assert Image.open is ouvre
    o = Image.new('RGBA', (2000, 1000), (56, 62, 74, 255)); d = ImageDraw.Draw(o)
    f = lambda s: ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', s)
    d.text((20, 14), 'Les alchimistes du lotus (tortues de la cité) : le corps des tortues du Sanctuaire Verdoyant', font=f(26), fill='white')
    for k, (titre, q) in enumerate(lots):
        d.text((k * 400 + 200, 76), titre, font=f(17), fill=(240, 190, 90), anchor='mm')
        for j, lacet in enumerate((28, 208)):
            o.alpha_composite(V.rendre(q, lacet, -14, 18, (400, 440), (200, 385)), (k * 400, 90 + j * 445))
    o.convert('RGB').save(sortie)


if __name__ == '__main__':
    planche(sys.argv[1])
