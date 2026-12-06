"""Planche avant / apres des armures du lot 1."""
import sys
from PIL import Image, ImageDraw
import apercus as A
from rendu import render
import lot1_armures as L

NOMS = {'ArmuresquelettiquedebaseItem': 'Armure squelettique de base', 'ArmuresqueletteItem': 'Armure squelettique',
        'ArmureguerriernecomancienItem': 'Armure de guerrier nécromancien'}


def planche(dossier, sortie):
    cartes = []
    for f, _ in L.ARMURES:
        q0, i0 = A.armure(f)
        q1, i1 = A.armure(f, dossier)
        out = Image.new('RGB', (1280, 470), (18, 16, 24))
        a, _ = render(q0, i0, (300, 400), 25, 8, bg=A.fond_clair(300, 400))
        out.paste(a, (0, 50))
        for k, yaw in enumerate((0, 35, 180)):
            b, _ = render(q1, i1, (320, 400), yaw, 8, bg=A.fond_clair(320, 400))
            out.paste(b, (315 + k * 322, 50))
        d = ImageDraw.Draw(out)
        d.text((10, 8), NOMS[f], fill=(255, 220, 160), font=A.police(26))
        d.text((10, 450), 'avant', fill=(190, 180, 200), font=A.police(16))
        d.text((325, 450), 'après (face, trois quarts, dos)', fill=(190, 180, 200), font=A.police(16))
        cartes.append(out)
    g = Image.new('RGB', (1280, 470 * len(cartes)))
    for i, c in enumerate(cartes):
        g.paste(c, (0, i * 470))
    g.save(sortie)


if __name__ == '__main__':
    L.fabriquer(False, '/tmp/lot1_armures')
    planche('/tmp/lot1_armures', sys.argv[1] if len(sys.argv) > 1 else '/tmp/lot1_armures_avant_apres.png')
