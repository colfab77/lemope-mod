"""Apercus : le general (variantes, marques), le grand vautour et ses 4 plateformes avec leur equipage."""
import os, sys, copy
import numpy as np
from PIL import Image
import commun  # noqa
import matieres
import geo, texture, anims, dense
from rendu import render
import rat, anim_rat, anim_grand
import grand_vautour as gvm
from voir_gv import garder, CONFIGS
from apercus_rats import quads, titre, FOND

AR = anim_rat.build()


def general(f, t, marques):
    m = rat.build('general')
    W, H, pl = dense.pack(m)
    for b in m.bones:
        if b.name == 'oeil_l' and marques & 2 or b.name == 'orbite_l' and not marques & 2:
            b.cubes = []
        if b.name.startswith('balafres') and not marques & 1:
            b.cubes = []
    matieres.variante(f, t)
    img, gl = texture.paint(m, W, H, pl)
    return m, img, gl


def faire(dossier):
    os.makedirs(dossier, exist_ok=True)
    # 1. le general : 4 variantes
    VAR = [('gris', 'rouge', 0, 'Gris, rouge'), ('noir', 'vert', 3, 'Noir, vert (balafre, borgne)'),
           ('blanc', 'sable', 1, 'Blanc, sable (balafre)'), ('brun', 'rouge', 2, 'Brun, rouge (borgne)')]
    o = Image.new('RGB', (560 * 4, 720), FOND)
    for i, (f, t, mq, nom) in enumerate(VAR):
        m, img, gl = general(f, t, mq)
        im = render(quads(m), [img], (560, 720), 25, 8, glow_textures=[gl], bg=FOND)[0]
        titre(im, nom, 24)
        o.paste(im, (i * 560, 0))
    o.save(os.path.join(dossier, 'rat_general.png'))
    # le coup de marteau
    m, img, gl = general('gris', 'rouge', 1)
    o = Image.new('RGB', (560 * 3, 620), FOND)
    for i, (tt, s) in enumerate(((0.4, 'Il leve le marteau'), (0.6, 'Il frappe'), (0.0, 'De profil'))):
        im = render(quads(m, 0, anims.pose(AR['attack_marteau'], tt) if i < 2 else None), [img], (560, 620), 70, 8, glow_textures=[gl], bg=FOND)[0]
        titre(im, s, 24)
        o.paste(im, (i * 560, 0))
    o.save(os.path.join(dossier, 'rat_general_marteau.png'))

    # 2. le grand vautour et ses plateformes, avec l'equipage pose aux places du jeu
    AG = anim_grand.build()
    EQ = {'plat_tour': ['mousquetaire', 'mousquetaire'], 'plat_fort': ['general', 'mousquetaire', 'mousquetaire'],
          'plat_logi': ['soldat', 'soldat'], 'plat_mili': ['soldat', 'soldat', 'mousquetaire', 'mousquetaire']}
    NOMS = {'plat_tour': "Tour d'observation", 'plat_fort': 'Fortification + general', 'plat_logi': 'Logistique (tonneaux, grue)',
            'plat_mili': 'Militaire (balistes, balafre, borgne)'}
    PLUM = {'plat_tour': ('blanc', 'rouge'), 'plat_fort': ('gris', 'rouge'), 'plat_logi': ('brun', 'sable'), 'plat_mili': ('noir', 'vert')}
    rats_tex = {}
    for cl in ('soldat', 'mousquetaire', 'general'):
        m = rat.build(cl)
        W, H, pl = dense.pack(m)
        if cl == 'general':
            for b in m.bones:
                if b.name == 'orbite_l' or b.name.startswith('balafres'):
                    b.cubes = []
        matieres.variante('gris', 'rouge')
        rats_tex[cl] = (m, *texture.paint(m, W, H, pl))
    o = Image.new('RGB', (900 * 2, 820 * 2), FOND)
    for i, cfg in enumerate(CONFIGS):
        m = gvm.build()
        W, H, pl = dense.pack(m, W=512, D=1)
        mili = cfg == 'plat_mili'
        garder(m, cfg, oeil=not mili, balafres=mili)
        gvm.variante(*PLUM[cfg])
        img, gl = texture.paint(m, W, H, pl)
        Q, T, G = quads(m, 0), [img], [gl]
        places = [gvm.SIEGES['pilote']] + gvm.SIEGES[cfg]
        equipe = ['soldat'] + EQ[cfg]
        for k, (cl, (x, y, z)) in enumerate(zip(equipe, places)):
            rm, ri, rg = rats_tex[cl]
            pose = anims.pose(AR['monte'], 0) if k == 0 else None
            dy = (y - 8.3 * 0 + (-0.0)) if k else 2.4 * 16
            T.append(ri), G.append(rg)
            Q += [([[vx + x, vy + dy, vz + z] for vx, vy, vz in v], uv, len(T) - 1) for v, uv, c in geo.world_quads(rm, pose)]
        im = render(Q, T, (900, 820), 35, 12, glow_textures=G, bg=FOND)[0]
        titre(im, NOMS[cfg], 30)
        o.paste(im, ((i % 2) * 900, (i // 2) * 820))
    o.save(os.path.join(dossier, 'grand_vautour_plateformes.png'))
    # 3. en vol, en pique, de face
    m = gvm.build()
    W, H, pl = dense.pack(m, W=512, D=1)
    garder(m, 'plat_fort')
    gvm.variante('blanc', 'rouge')
    img, gl = texture.paint(m, W, H, pl)
    o = Image.new('RGB', (800 * 3, 700), FOND)
    for i, (an, tt, yaw, s) in enumerate((('vol', 0.3, 30, 'En vol'), ('pique', 0.55, 70, 'Il pique, serres en avant'), (None, 0, 0, 'De face : cornes, crete, criniere'))):
        im = render(quads(m, 0, anims.pose(AG[an], tt) if an else None), [img], (800, 700), yaw, 12, glow_textures=[gl], bg=FOND)[0]
        titre(im, s, 28)
        o.paste(im, (i * 800, 0))
    o.save(os.path.join(dossier, 'grand_vautour_vol.png'))
    print('ok')


if __name__ == '__main__':
    faire(sys.argv[1])
