"""Les deux objets de la mission de la reine des tortues : son sceau et la lettre de l'Empereur (icones et modeles d'objet).

    python3 outils/sauf_conduit/fabriquer.py             # ecrit dans le mod
    python3 outils/sauf_conduit/fabriquer.py --apercu    # planche dans /tmp/sauf_conduit.png
"""
import json
import os
import sys

from PIL import Image

R = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..')
A = os.path.join(R, 'src/main/resources/assets/lemopemodv2')

PAL = {
    'k': (58, 30, 20), 'c': (196, 108, 60), 'C': (236, 164, 104), 's': (138, 68, 40),   # cuivre
    'o': (226, 122, 44), 'O': (170, 78, 26), 'y': (255, 206, 96),                          # carapace de la marchande
    'v': (74, 164, 78), 'V': (30, 98, 50), 'l': (255, 170, 206), 'L': (255, 222, 236), 'm': (206, 84, 148),  # ruban, lotus
    'p': (236, 220, 180), 'P': (206, 182, 132), 'q': (160, 132, 86), 'e': (74, 50, 36),    # parchemin, encre
    'n': (30, 22, 32), 'N': (62, 48, 68), 'g': (204, 170, 40), 'G': (120, 94, 16),         # cire noire, or de l'Empereur
}
ICONES = {
    'sauf_conduit': [
        '......kkkk......', '....kkCCCCkk....', '...kCCccccCCk...', '..kCcOOyyOOcsk..', '..kCOoolLoooOk..', '.kCcOolLLlooOsk.', '.kCcyolLLlloysk.', '.kCcyomllmmoysk.',
        '.kCcOovmmvooOsk.', '..kcOovvvvooOk..', '..kccOOyyOOssk..', '...kccsssssk....', '....kkkkkkvVk...', '...kvvk.kvvVk...', '..kvvVk..kvVk...', '..kkkk....kkk...'],
    'lettre_empereur': [
        '................', '................', '.qqqqqqqqqqqqqq.', '.qPppppppppppPq.', '.qpPppppppppPpq.', '.qppPppppppPppq.', '.qpppPpnnpPpppq.', '.qppppnNNnppppq.',
        '.qpppnNggNnpppq.', '.qpppngGGgnpppq.', '.qppPnNggNnPppq.', '.qpPppnNNnppPpq.', '.qPppppnnppppPq.', '.qqqqqqqqqqqqqq.', '................', '................'],
}


def dessin(lignes):
    im = Image.new('RGBA', (16, 16))
    assert len(lignes) == 16
    for y, l in enumerate(lignes):
        assert len(l) == 16, (y, l)
        for x, c in enumerate(l):
            if c != '.':
                im.putpixel((x, y), PAL[c] + (255,))
    return im


def main():
    if '--apercu' in sys.argv:
        out = Image.new('RGB', (560, 280), (70, 70, 74))
        for i, l in enumerate(ICONES.values()):
            ic = dessin(l).resize((256, 256), Image.NEAREST)
            out.paste(ic, (12 + 280 * i, 12), ic)
        out.save('/tmp/sauf_conduit.png')
        return
    for nom, l in ICONES.items():
        dessin(l).save(os.path.join(A, 'textures/items', nom + '.png'))
        with open(os.path.join(A, 'models/item', nom + '.json'), 'w') as f:
            json.dump({'parent': 'item/generated', 'textures': {'layer0': 'lemopemodv2:items/' + nom}}, f, indent=2)
            f.write('\n')


main()
