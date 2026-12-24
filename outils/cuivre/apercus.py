"""Planches d'apercu du cuivre (a montrer au proprietaire).

    python3 outils/cuivre/apercus.py <dossier de sortie>      (depuis la racine du depot)

Avant/apres : passer --avant <dossier assets d'une ancienne version> pour la colonne « avant ».
"""
import json
import os
import sys

from PIL import Image, ImageDraw, ImageFont

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'aliments'))
import rendu  # noqa: E402

A = 'src/main/resources/assets/lemopemodv2'
_charger = rendu.charger_modele


def charger(assets, nom):
    d = json.load(open(os.path.join(assets, 'models', nom + '.json')))
    p = d.get('parent', '')
    if p in ('block/cube_all', 'minecraft:block/cube_all', 'block/cube', 'minecraft:block/cube'):
        t = d['textures']
        tex = {k: t.get('all', t.get(k)) for k in ('north', 'south', 'east', 'west', 'up', 'down')}
        tex = {k: (v or t.get('north')) for k, v in tex.items()}
        return [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {k: {'texture': '#' + k} for k in tex}}], tex
    return _charger(assets, nom)


rendu.charger_modele = charger

try:
    POLICE = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', 15)
    PETITE = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 13)
except Exception:
    POLICE = PETITE = None


def icone(assets, tex, taille=96):
    im = Image.open(os.path.join(assets, 'textures', tex + '.png')).convert('RGBA')
    if im.height > im.width:
        im = im.crop((0, 0, im.width, im.width))
    return im.resize((taille, taille), Image.NEAREST)


def planche(cases, chemin, cols, taille=200, titre=None):
    """cases : liste de (image, legende)."""
    rows = (len(cases) + cols - 1) // cols
    hautt = 34 if titre else 0
    out = Image.new('RGB', (cols * taille, hautt + rows * (taille + 24)), (46, 52, 64))
    d = ImageDraw.Draw(out)
    if titre:
        d.text((10, 8), titre, fill=(255, 220, 160), font=POLICE)
    for i, (im, leg) in enumerate(cases):
        x, y = (i % cols) * taille, hautt + (i // cols) * (taille + 24)
        if im is not None:
            im = im.copy()
            im.thumbnail((taille - 10, taille - 10), Image.NEAREST)
            out.paste(im, (x + (taille - im.width) // 2, y + (taille - im.height) // 2), im)
        d.text((x + 6, y + taille + 2), leg, fill=(235, 235, 235), font=PETITE)
    out.save(chemin)


def modele(assets, nom, taille=300, yaw=-35):
    return rendu.rendre(assets, nom, taille, yaw=yaw)


def main():
    sortie = sys.argv[1] if len(sys.argv) > 1 else '/tmp/cuivre'
    avant = sys.argv[sys.argv.index('--avant') + 1] if '--avant' in sys.argv else None
    os.makedirs(sortie, exist_ok=True)

    # 1. les trois alambics (avant / apres)
    noms = [('block/alambic', 'Alambic (le premier)'), ('block/alambic_herboriste', "Alambic d'herboriste"),
            ('block/alambic_cuivre', 'Alambic de cuivre')]
    cases = []
    if avant:
        for n, l in noms:
            cases.append((modele(avant, n, yaw=145 if n == 'block/alambic' else -35), 'AVANT : ' + l))
    for n, l in noms:
        cases.append((modele(A, n, yaw=145 if n == 'block/alambic' else -35), 'APRÈS : ' + l))
    planche(cases, os.path.join(sortie, 'alambics_avant_apres.png'), 3, 320, 'Les trois alambics')
    # l'Alambic sous plusieurs angles
    planche([(modele(A, 'block/alambic', 320, y), l) for y, l in [(145, 'Trois-quarts (devant)'), (180, 'Face'), (90, 'Côté'), (-35, 'Arrière')]],
            os.path.join(sortie, 'alambic_nouveau_vues.png'), 4, 320, 'Nouvel Alambic : fourneau de briques, chaudière, col de cygne, tonneau')

    # 2. le cuivre de base (avant / apres)
    base = [('blocks/texture_block_de_cuivre', 'Minerai de cuivre'), ('items/cooperingot', 'Lingot de cuivre'),
            ('blocks/block_de_cuivre', 'Bloc de cuivre'), ('blocks/cultures/cuivre', 'Cuivre martelé (alambics)')]
    cases = []
    if avant:
        cases += [(icone(avant, t, 128), 'AVANT : ' + l) for t, l in base]
    cases += [(icone(A, t, 128), 'APRÈS : ' + l) for t, l in base]
    planche(cases, os.path.join(sortie, 'cuivre_textures_avant_apres.png'), 4, 180, 'Textures du cuivre')

    # 3. les nouveautes
    cases = [(modele(A, 'block/' + n, 220), l) for n, l in [
        ('cuivre_taille', 'Cuivre taillé'), ('cuivre_taille_terni', '... terni'), ('cuivre_taille_oxyde', '... oxydé'),
        ('cuivre_taille_vert', '... vert-de-gris'), ('lanterne_cuivre', 'Lanterne de cuivre'), ('lanterne_cuivre_pendue', 'Lanterne (pendue)'),
        ('veilleuse_cuivre', 'Veilleuse de cuivre'), ('veilleuse_cuivre_pendue', 'Veilleuse (pendue)'),
        ('cloche_cuivre', 'Cloche de cuivre'), ('paratonnerre', 'Paratonnerre'), ('gouttiere_cuivre', 'Gouttière de cuivre'),
        ('bloc_bronze', 'Bloc de bronze')]]
    planche(cases, os.path.join(sortie, 'cuivre_nouveaux_blocs.png'), 4, 220, 'Nouveaux blocs de cuivre')
    objets = ['lingot_bronze', 'epee_bronze', 'pioche_bronze', 'hache_bronze', 'pelle_bronze', 'houe_bronze', 'casque_bronze',
              'plastron_bronze', 'jambieres_bronze', 'bottes_bronze']
    cases = [(icone(A, 'items/cuivre/' + o, 112), o.replace('_', ' ')) for o in objets]
    for c in (1, 2):
        im = Image.open(os.path.join(A, 'textures/models/armor/bronze_layer_%d.png' % c)).convert('RGBA')
        cases.append((im.resize((256, 128), Image.NEAREST), 'armure (couche %d)' % c))
    planche(cases, os.path.join(sortie, 'bronze_objets.png'), 6, 160, 'Bronze : cuivre + étain')
    print('apercus dans', sortie)


if __name__ == '__main__':
    main()
