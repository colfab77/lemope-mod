"""Fabrique les huit peuples de la cite en jeu : modeles, textures, lueurs et animations.

    python3 outils/peuples_cite/fabriquer.py                 (depuis la racine du depot)
    python3 outils/peuples_cite/fabriquer.py film DOSSIER    planche des animations

L'ordre des variantes est celui de village/Apparence.java, a la suite des Aubains : ajouter seulement a la fin.
Un processus par espece : les boites a outils des peuples ont des modules du meme nom."""
import os
import subprocess
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
ASSETS = os.path.join(ICI, '..', '..', 'src/main/resources/assets/lemopemodv2')
SORTIE = os.path.join(ASSETS, 'textures/entities/aubains')
VARIANTES = {'arachne': ('veuve', 'argiope', 'fantome'), 'encrier': ('pourpre', 'nautile', 'abysse'), 'veilleur': ('ambre', 'follet', 'spectre'), 'lievre': ('garenne', 'boreal', 'cornu'),
             'rat': ('1', '2', '3', '4'), 'fennec': ('1', '2', '3', '4'), 'porcin': ('1', '2', '3', '4'), 'tortue': ('lotus', 'herbes', 'verre', 'maitre')}
REDUIT = {'porcin': .82}                                                    # pour tenir sous un plafond
PIECES = {'bras_g': 'bras_l', 'bras_d': 'bras_r', 'main_g': 'arme_g', 'main_d': 'arme', 'jambe_g': 'cuisse_l', 'jambe_d': 'cuisse_r', 'corps': 'torse', 'carapace': 'torse', 'tete': 'tete'}


def tortue(nom):
    """Les boites du modele Java des tortues (y vers le bas, sol a 24) deviennent un modele GeckoLib, au pixel pres."""
    import tortue_cite as TC
    from modele import BASE, PIECES as P, faces
    import geo
    import numpy as np
    boites, img, glow, haut = TC.faire(nom)
    m = geo.Model('t')
    for n, pa, pv in (('root', None, (0, 0, 0)), ('bassin', 'root', (0, 3, 0)), ('torse', 'bassin', (0, 3, 0)), ('tete', 'torse', (0, 10, 0)), ('hotte', 'torse', (0, 6, 4)), ('cuisse_l', 'bassin', (4, 3, 0)), ('cuisse_r', 'bassin', (-4, 3, 0)),
                      ('bras_l', 'torse', (3, 8, 0)), ('main_l', 'bras_l', (3.5, 4.6, -1)), ('arme_g', 'main_l', (3.5, 4.6, -1)), ('bras_r', 'torse', (-3, 8, 0)), ('main_r', 'bras_r', (-3.5, 4.6, -1)), ('arme', 'main_r', (-3.5, 4.6, -1))):
        m.bone(n, pa, list(pv))
    for i, (piece, u, v, x, y, z, w, h, d) in enumerate(BASE + boites):
        (ox, oy, oz), rx = P[piece]
        os_ = PIECES[piece]
        if piece == 'carapace' and i >= len(BASE):                           # ce qu'elle porte sur le dos, pose pour dormir
            os_ = 'hotte'
        if piece.startswith('jambe'):
            os_ = 'cuisse_l' if ox + x > 0 else 'cuisse_r'
        c = m.cube(os_, [ox + x, 24 - oy - y - h, oz + z], [w, h, d], 'x', pivot=[ox, 24 - oy, oz] if rx else None, rotation=[-rx, 0, 0] if rx else None)
        F = faces(u, v, w, h, d)
        for f, g in (('up', 'haut'), ('down', 'bas'), ('north', 'avant'), ('south', 'arriere'), ('west', 'droite'), ('east', 'gauche')):
            fu, fv, fw, fh = F[g]
            c.uv[f] = ((2 * (fu + fw), 2 * fv), (-2 * fw, 2 * fh))
    return m, 128, haut * 2, np.array(img), np.array(glow), {}, 1


def tirer(e, k):
    """-> modele a l'echelle du jeu, taille et images de la texture, pose de garde, echelle"""
    if e == 'tortue':
        return tortue(VARIANTES[e][k])
    if e in ('rat', 'fennec', 'porcin'):
        import importlib
        mod = importlib.import_module(e + '_cite')
        m, pose, ech, pack = mod.faire(k), mod.POSE, REDUIT.get(e, 1), mod.pack
    else:
        import especes as E
        import variantes  # noqa: F401  (ses matieres)
        import dense2
        m, pose, ech, pack = E.TOUTES[e](VARIANTES[e][k]), E.pose(e), E.ECHELLE[e], lambda x: dense2.pack(x, D=2)
    import geo
    import texture
    W, H, pl = pack(m)
    img, gl = texture.paint(m, W, H, pl)
    gl[gl[..., 3] == 0] = 0
    bas = min(p[1] for v, _, _ in geo.world_quads(m, {k_: v_ for k_, v_ in pose.items() if k_ not in ('root', 'arme', 'cuisse_l', 'cuisse_r')}) for p in v)
    if e == 'veilleur':
        bas = 0
    for b in m.bones:                                                       # les pieds au sol, a la taille du jeu
        b.pivot = [b.pivot[0] * ech, (b.pivot[1] - bas) * ech, b.pivot[2] * ech]
        for c in b.cubes:
            c.origin = [c.origin[0] * ech, (c.origin[1] - bas) * ech, c.origin[2] * ech]; c.size = [x * ech for x in c.size]
            if c.pivot:
                c.pivot = [c.pivot[0] * ech, (c.pivot[1] - bas) * ech, c.pivot[2] * ech]
    return m, W, H, img, gl, pose, ech


def film(e, d, m, img, gl, A, anims):
    import geo
    from rendu import render
    from PIL import Image
    fond = (56, 62, 74, 255)
    h = 24 if e == 'tortue' else 52
    o = Image.new('RGB', (8 * 230, len(A) * 230), fond[:3])
    gl = gl.copy(); gl[..., :3] = (gl[..., :3] * .4).astype(gl.dtype)
    for j, a in enumerate(A.values()):
        for i in range(8):
            q = [(v, uv, 0) for v, uv, _ in geo.world_quads(m, anims.pose(a, a['animation_length'] * i / 8))]
            o.paste(render(q, [img], (230, 230), 55, -8, glow_textures=[gl], bg=fond[:3], fit=((-h / 2, -2, -h), (h / 2, h, h)), ss=1)[0].convert('RGB'), (i * 230, j * 230))
    o.save('%s/film_%s.png' % (d, e))


def espece(e, dossier=None):
    sys.path[:0] = [ICI, os.path.join(ICI, '..', 'aubains')]
    if e in ('rat', 'fennec', 'porcin'):
        import importlib
        importlib.import_module(e + '_cite')
    else:
        import chemins_aubains  # noqa: F401
    if e == 'tortue':
        sys.path.append(os.path.join(ICI, '..', 'dragon_royal'))
    sys.path.append(os.path.join(ICI, '..', 'boss_squelettes'))
    import anims
    import geo
    import anim_peuples
    from PIL import Image
    for k, v in enumerate(VARIANTES[e]):
        m, W, H, img, gl, pose, ech = tirer(e, k)
        if k == 0:
            A = anim_peuples.jeu(e, m, pose, ech, anims)
            if dossier:
                return film(e, dossier, m, img, gl, A, anims)
            anims.export(A, os.path.join(ASSETS, 'animations/aubain_%s.animation.json' % ('tortue_verte' if e == 'tortue' else e)))
        nom = ('tortue_verte' if e == 'tortue' else e) + '_' + v
        for suf, im in (('', img), ('_glow', gl)):
            Image.fromarray(im, 'RGBA').save(os.path.join(SORTIE, nom + suf + '.png'), optimize=True)
        m.name = 'aubain_' + nom
        geo.export_geo(m, W, H, os.path.join(ASSETS, 'geo/aubain_%s.geo.json' % nom), bounds=(5, 5))
        q = [p for vs, _, _ in geo.world_quads(m, {n: x for n, x in pose.items() if n != 'root'}) for p in vs]
        print('%-20s %3d cubes %dx%d hauteur %.2f' % (nom, sum(len(b.cubes) for b in m.bones), W, H, max(p[1] for p in q) / 16))


if __name__ == '__main__':
    if sys.argv[1:2] == ['--un']:
        espece(*sys.argv[2:])
    else:
        d = sys.argv[2:3] if sys.argv[1:2] == ['film'] else []
        if d:
            os.makedirs(d[0], exist_ok=True)
        lots = [subprocess.Popen([sys.executable, os.path.abspath(__file__), '--un', e] + d) for e in VARIANTES]
        sys.exit(any([x.wait() for x in lots]))
