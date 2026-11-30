"""python3 voir_gv.py sortie.png [config] [anim t] : apercu rapide du grand vautour (4 vues)"""
import sys
import commun  # noqa
import matieres  # noqa
import geo, texture, anims, dense
from rendu import render
from PIL import Image
import grand_vautour as gvm

CONFIGS = ['plat_tour', 'plat_fort', 'plat_logi', 'plat_mili']


def garder(m, cfg, oeil=True, balafres=False):
    """Vide les os des nacelles absentes. cfg : un nom de nacelle, une liste de nacelles, ou None (general)."""
    garde = [cfg] if isinstance(cfg, str) else cfg
    for b in m.bones:
        if garde is not None and b.name in CONFIGS and b.name not in garde:
            b.cubes = []
        if b.name in ('armure_mili', 'casque_mili') and garde is not None and 'plat_mili' not in garde:
            b.cubes = []
        if b.name == 'oeil_l' and not oeil or b.name == 'orbite_l' and oeil:
            b.cubes = []
        if b.name.startswith('balafres') and not balafres:
            b.cubes = []
    return m


if __name__ == '__main__':
    cfg = sys.argv[2] if len(sys.argv) > 2 else 'plat_mili'
    m = gvm.build()
    W, H, pl = dense.pack(m, D=1, W=512)
    garder(m, cfg, oeil=cfg != 'plat_mili', balafres=cfg == 'plat_mili')
    gvm.variante('blanc', 'rouge')
    img, glow = texture.paint(m, W, H, pl)
    pose = None
    if len(sys.argv) > 4:
        import anim_grand
        pose = anims.pose(anim_grand.build()[sys.argv[3]], float(sys.argv[4]))
    q = [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose)]
    ims = [render(q, [img], (600, 600), yaw, 12, glow_textures=[glow])[0] for yaw in (0, 35, 90, 200)]
    o = Image.new('RGB', (2400, 600))
    [o.paste(im, (i * 600, 0)) for i, im in enumerate(ims)]
    o.save(sys.argv[1])
    print(len(m.bones), 'os', sum(len(b.cubes) for b in m.bones), 'cubes', W, H)
