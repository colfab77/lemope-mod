"""Petites images 16 x 16 : seve de vie, petale royal, plume de colibri, chapeau moisi et icone d'onglet."""
import os
from PIL import Image

COUL = {'o': (28, 48, 24), 'v': (74, 138, 52), 'c': (138, 196, 84), 's': (46, 92, 38), 'l': (120, 255, 150), 'L': (222, 255, 214), 'g': (196, 226, 214),
        'b': (112, 74, 44), 'p': (232, 120, 172), 'P': (252, 204, 222), 'r': (176, 40, 104), 'j': (250, 208, 84), 'n': (24, 30, 46), 'B': (40, 92, 196),
        't': (36, 170, 140), 'T': (110, 236, 196), 'R': (216, 44, 60), 'm': (150, 34, 30), 'M': (196, 58, 44), 'k': (52, 22, 22), 'w': (232, 220, 190),
        'W': (178, 158, 124), 'h': (104, 132, 70)}
IMAGES = {
    'seve_de_vie': ['................', '......obbo......', '......obbo......', '......oggo......', '.....ogllgo.....', '....ogl..lgo....', '...ogllLllgo....', '..ogllLLlllgo...',
                    '..ogllLlllvgo...', '..oglllllvvgo...', '..oglllllvvgo...', '...ogllvvvgo....', '.co.oggggo.oc...', '.ocvoooooovco...', '..oovccccvoo....', '....oooooo......'],
    'petale_royal': ['................', '..........rr....', '........rrppr...', '......rrpPPpr...', '.....rpPPPppr...', '....rpPPPPppr...', '...rpPPwPPpr....', '...rpPwwPppr....',
                     '..rpPPwPPpr.....', '..rpPwwPppr.....', '..rpPwPPpr......', '..rppPPpr.......', '..ojppprr.......', '.ovjjrr.........', '.ovvo...........', '..oo............'],
    'plume_colibri': ['................', '............nn..', '..........nnRRn.', '.........nBRRRn.', '........nBBTRn..', '.......nBtTTBn..', '......nBtTTBn...', '.....ntTTtBn....',
                      '.....ntTtBBn....', '....ntTttBn.....', '....ntttBn......', '...nwttnn.......', '...nwnn.........', '..nw............', '.nw.............', '.n..............'],
    'chapeau_moisi': ['................', '......kkkk......', '....kkMMMMkk....', '...kMMwwMMMMk...', '..kMMMwwMMwMMk..', '..kMhMMMMMMMMk..', '.kMhhhMMwwMMmmk.', '.kMMhMMMwwMhmmk.',
                      '.kmMMMMMMMhhhmk.', '.kkmmmmmmmmhmkk.', '..kWWwwWwwWWWk..', '...kkkwwWWkkk...', '.....kwwWk......', '.....kwWWk......', '......kkk.......', '................'],
}


def dessiner(lignes):
    im = Image.new('RGBA', (16, 16))
    for y, l in enumerate(lignes):
        assert len(l) == 16, l
        for x, c in enumerate(l):
            if c != '.':
                im.putpixel((x, y), COUL[c] + (255,))
    return im


def icone():
    """Moitie feuille, moitie amanite, separees en biais."""
    F = ['......oooo......', '....oovccvoo....', '...ovccvccvvo...', '..ovccvlvccvso..', '..ocvccvccvcvo..', '.ovccvclcvccvso.', '.occvccvccvccvo.', '.ovccvclcvccvso.',
         '.ocvccvccvcvvso.', '.ovccvclcvccvso.', '..ocvccvccvvso..', '..ovvcvlvcvvso..', '...ovvcvcvvso...', '....oovlvsoo....', '......oboo......', '.......b........']
    a, b = dessiner(F), dessiner(IMAGES['chapeau_moisi'])
    for y in range(16):
        for x in range(16):
            if x + y > 15:
                a.putpixel((x, y), b.getpixel((x, y)))
            elif x + y == 15:
                a.putpixel((x, y), COUL['j'] + (255,))
    return a


def main(assets):
    d = os.path.join(assets, 'textures/items')
    for n, l in IMAGES.items():
        dessiner(l).save(os.path.join(d, n + '.png'))
    icone().save(os.path.join(d, 'icone_feuilles.png'))
