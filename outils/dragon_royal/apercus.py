"""Images de comparaison : ancien dragon a gauche, nouveau a droite."""
import os
import numpy as np
from PIL import Image, ImageDraw, ImageFont
import geo
import ancien
import animations
from rendu import render

RACINE = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
JAVA = os.path.join(RACINE, 'src/main/java/net/mcreator/lemopemod/entity/renderer/DragonsqueletteRenderer.java')
OLD_TEX = os.path.join(RACINE, 'src/main/resources/assets/lemopemodv2/textures/entities/texture_dragon_fini.png')

VUES = [('face', 0, 8), ('profil', 90, 4), ('trois_quarts', 35, 22), ('dessus', 20, 70)]


def nouveaux_quads(m, pose=None):
    return [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose)]


def police(t):
    for f in ('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',):
        if os.path.exists(f):
            return ImageFont.truetype(f, t)
    return ImageFont.load_default()


def faire(m, img, glow, dossier):
    os.makedirs(dossier, exist_ok=True)
    old_q = ancien.quads(JAVA)
    old_tex = np.array(Image.open(OLD_TEX).convert('RGBA'))
    new_q = nouveaux_quads(m)
    F = police(26)
    for nom, yaw, pitch in VUES:
        a, _ = render(old_q, [old_tex], (900, 700), yaw, pitch)
        b, _ = render(new_q, [img], (900, 700), yaw, pitch, glow_textures=[glow])
        out = Image.new('RGB', (1800, 700))
        out.paste(a, (0, 0))
        out.paste(b, (900, 0))
        d = ImageDraw.Draw(out)
        d.text((24, 18), 'Ancien dragon', fill=(230, 220, 200), font=F)
        d.text((924, 18), 'Nouveau : Dragon Squelette Royal', fill=(150, 255, 230), font=F)
        d.line([(900, 0), (900, 700)], fill=(80, 70, 90), width=2)
        out.save(os.path.join(dossier, 'comparaison_%s.png' % nom))
        print('apercu', nom)
    # grande image du nouveau, dans plusieurs poses
    for nom, an, t, yaw, pitch in (('pose_repos', 'idle', 0, 35, 15), ('pose_vol', 'fly', 0.8, 30, 25),
                                   ('pose_souffle', 'breath', 1.0, 60, 10), ('pose_mort', 'death', 3.0, 35, 20)):
        q = nouveaux_quads(m, animations.pose(an, t))
        b, _ = render(q, [img], (1400, 900), yaw, pitch, glow_textures=[glow])
        b.save(os.path.join(dossier, 'nouveau_%s.png' % nom))
        print('apercu', nom)
    b, _ = render(new_q, [img], (1800, 1100), 30, 18, glow_textures=[glow])
    b.save(os.path.join(dossier, 'nouveau_dragon_royal.png'))
