"""Planche d'une creature : python3 outils/serpents/voir.py quetzal sortie.png [titre]"""
import importlib
import sys
import numpy as np
import chemins_serpents  # noqa: F401
import matieres_serpents as mat
from PIL import Image, ImageDraw
import geo
import texture
from rendu import render
from apercus import police

FOND = (58, 64, 74)


def modele(nom, variante=None, joueur=None):
    mod = importlib.import_module(nom)
    m = mod.build(variante) if variante else mod.build()
    if joueur:
        temoin(m, *joueur, e=getattr(mod, 'ECHELLE', 1))
    W, H, pl = texture.pack(m, 1024 if sum(len(b.cubes) for b in m.bones) > 350 else 512)
    img, glow = texture.paint(m, W, H, pl)
    return m, img, glow, (W, H)


def vue(m, img, glow, taille, yaw, pitch, titre='', pose=None, police_t=24):
    q = [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose)]
    im = render(q, [img], taille, yaw, pitch, glow_textures=[glow], bg=FOND)[0].convert('RGB')
    ImageDraw.Draw(im).text((16, 12), titre, fill=(235, 238, 246), font=police(police_t))
    return im


def temoin(m, x, y, z, e=1):
    """Joueur de 1,8 bloc pour donner l'echelle."""
    mat.M['temoin'] = ('uni', np.array((150, 156, 168), float))
    m.bone('temoin', None, [0, 0, 0])
    for o, t in (((-4, 24, -4), (8, 8, 8)), ((-4, 12, -2), (8, 12, 4)), ((-8, 12, -2), (3.8, 12, 4)), ((4.2, 12, -2), (3.8, 12, 4)), ((-4, 0, -2), (3.9, 12, 4)), ((0.1, 0, -2), (3.9, 12, 4))):
        m.cube('temoin', [x + o[0] * e, y + o[1] * e, z + o[2] * e], [v * e for v in t], 'temoin')


# creature -> (titre, position du joueur temoin, angle de la grande vue)
REGLAGES = {
    'sombrevol': ('Sombrevol', (44, 0, -20), (38, -12)),
    'phenix': ('Phénix', (48, 0, 0), (40, -14)),
    'epaule': ("Dragonnet d'épaule", (96, 0, 40), (36, -14)),
    'nocturne': ('Petit dragon nocturne', (40, 0, -16), (38, -14)),
    'longdragon': ("Dragon long d'Orient", (62, 10, 30), (52, -6)),
    'lent': ('Petit dragon lent', (40, 0, -20), (38, -14)),
    'cocatrix': ('Cocatrix', (46, 0, -8), (38, -10)),
    'sonnette': ("Serpent à sonnette d'Égypte", (46, 0, -14), (38, -14)),
    'quetzal': ('Serpent à plumes (Quetzalcoatl)', (58, -18, 60), (40, 13)),
    'basilic': ('Basilic', (62, 0, -20), (38, -12)),
    'terre': ('Dragon de terre', (74, 0, -34), (38, -14)),
    'lumiere': ('Dragon de lumière', (60, 0, -30), (38, -10)),
    'fleur': ('Dragon fleur', (64, 0, -30), (38, -12)),
    'tarasque': ('Tarasque', (70, 0, -34), (38, -14)),
    'givre_cobra': ('Grand serpent des glaces à collerette', (56, 0, -26), (30, -8)),
    'givre': ('Serpent des glaces', (46, 0, -14), (38, -14)),
}


def planche(nom, sortie, titre, variante=None, g=(1100, 900)):
    _, pos, angle = REGLAGES[nom]
    angles = (angle,)
    m, img, glow, tex = modele(nom, variante, pos)
    pts = np.array([v for q in geo.world_quads(m) for v in q[0]])
    print(nom, len(m.bones), 'os', sum(len(b.cubes) for b in m.bones), 'cubes', tex, 'blocs', ((pts.max(0) - pts.min(0)) / 16).round(1), 'bas', pts[:, 1].min().round(1))
    pw, ph = 480, g[1] // 3
    o = Image.new('RGB', (g[0] + pw, g[1]))
    o.paste(vue(m, img, glow, g, angles[0][0], angles[0][1], titre, police_t=34), (0, 0))
    for k, (ya, pi, n) in enumerate(((0, -8, 'face'), (90, -6, 'profil'), (215, -34, 'dos'))):
        o.paste(vue(m, img, glow, (pw, ph), ya, pi, n), (g[0], k * ph))
    o.save(sortie)
    return m


if __name__ == '__main__':
    planche(sys.argv[1], sys.argv[2], sys.argv[3] if len(sys.argv) > 3 else REGLAGES[sys.argv[1]][0], sys.argv[4] if len(sys.argv) > 4 else None)
