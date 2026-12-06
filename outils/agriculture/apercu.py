"""Planche d'apercu : chaque plante, ses stades, en grand, sur fond de terre."""
import sys
from PIL import Image, ImageDraw, ImageFont


def planche(lignes, chemin, z=8, titre=None):
    """lignes = [(nom, [images 16x16...]), ...]"""
    n = max(len(i) for _, i in lignes)
    W = 230 + n * (16 * z + 14)
    H = (60 if titre else 10) + len(lignes) * (16 * z + 16)
    im = Image.new('RGB', (W, H), (38, 42, 52))
    d = ImageDraw.Draw(im)
    try:
        f = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', 20)
        ft = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', 30)
    except Exception:
        f = ft = None
    y = 10
    if titre:
        d.text((14, 12), titre, fill=(240, 230, 200), font=ft)
        y = 60
    for nom, imgs in lignes:
        d.text((14, y + 16 * z // 2 - 12), nom, fill=(235, 235, 235), font=f)
        x = 230
        for i in imgs:
            fond = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
            case = Image.new('RGB', (16 * z, 16 * z), (92, 120, 150))
            # bande de terre en bas pour les plantes
            dd = ImageDraw.Draw(case)
            dd.rectangle([0, 15 * z, 16 * z, 16 * z], fill=(91, 59, 34))
            case.paste(i.resize((16 * z, 16 * z), Image.NEAREST), (0, 0), i.resize((16 * z, 16 * z), Image.NEAREST))
            im.paste(case, (x, y))
            x += 16 * z + 14
        y += 16 * z + 16
    im.save(chemin)
