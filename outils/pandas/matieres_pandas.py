"""Matieres du peuple panda : bambou, armures lamellaires, soies, paille tressee, lanternes, pelages rayes.
On complete les matieres epiques (poil, meche, plume, metal, glace...) avec de nouveaux types."""
import numpy as np
import chemins  # noqa: F401
import matieres_epique as ME
import texture
from matieres_epique import _axe, _mix, _fonce, SIDE
from texture import noise2

M = {
    # ---------------------------------------------------------------- pelages
    'p_blanc': ('poil', (240, 236, 226), (206, 198, 186)),
    'p_noir': ('poil', (42, 40, 50), (24, 22, 32)),
    'p_m_blanc': ('meche', (222, 216, 204), (242, 238, 230), (255, 255, 252)),
    'p_m_noir': ('meche', (26, 24, 34), (44, 42, 54), (74, 72, 90)),
    'p_roux': ('poil', (186, 82, 34), (132, 48, 24)),
    'p_roux_c': ('poil', (222, 136, 66), (186, 96, 42)),
    'p_m_roux': ('meche', (148, 58, 26), (200, 92, 38), (240, 150, 74)),
    'p_nez': ('peau', (30, 26, 32), (16, 14, 20)),
    'p_coussin': ('peau', (96, 74, 82), (70, 52, 60)),
    'p_griffe': ('corne', (226, 214, 190), (140, 120, 100)),
    'p_oeil': ('oeil', (120, 255, 170), (10, 26, 20)),
    'p_oeil_or': ('oeil', (255, 200, 70), (30, 14, 8)),
    # ---------------------------------------------------------------- bambou, bois, paille
    'p_bambou': ('bambou', (126, 168, 70), (62, 96, 40)),
    'p_bambou_or': ('bambou', (222, 180, 92), (142, 98, 42)),
    'p_bambou_noir': ('bambou', (66, 56, 58), (30, 24, 30)),
    'p_feuille': ('plume', (40, 92, 44), (84, 150, 62), (160, 210, 96)),
    'p_paille': ('cone', (226, 188, 110), (164, 118, 58)),
    'p_paille2': ('cone', (190, 60, 40), (120, 26, 28)),
    'p_corde': ('corde', (232, 214, 170), (168, 138, 92)),
    'p_corde_r': ('corde', (204, 52, 40), (126, 22, 28)),
    # ---------------------------------------------------------------- armures (couleur, ombre, lacets)
    'p_lames': ('lames', (110, 142, 72), (52, 78, 42), (206, 50, 38)),
    'p_lames_or': ('lames', (218, 178, 94), (136, 94, 42), (176, 40, 34)),
    'p_lames_noir': ('lames', (58, 54, 64), (28, 24, 34), (222, 168, 64)),
    'p_lames_rouge': ('lames', (184, 46, 36), (104, 20, 26), (240, 196, 96)),
    'p_or': ('metal', (214, 156, 52), (255, 238, 160)),
    'p_acier': ('metal', (150, 160, 172), (240, 248, 252)),
    'p_laque': ('metal', (170, 36, 32), (240, 120, 84)),
    'p_fonte': ('metal', (54, 58, 66), (124, 134, 146)),
    'p_jade': ('glace', (44, 170, 116), (190, 255, 214)),
    'p_jade_vif': ('lueur', (70, 230, 150), (220, 255, 232)),
    # ---------------------------------------------------------------- tissus (fond, motif, liseré)
    'p_soie_rouge': ('soie', (166, 34, 34), (204, 66, 46), (236, 186, 80)),
    'p_soie_verte': ('soie', (38, 92, 74), (62, 130, 98), (232, 196, 104)),
    'p_soie_bleue': ('soie', (34, 52, 96), (62, 92, 150), (226, 214, 180)),
    'p_soie_creme': ('soie', (232, 218, 184), (206, 184, 140), (178, 44, 38)),
    'p_etendard': ('etendard', (172, 34, 34), (250, 234, 196), (236, 186, 80)),
    'p_etendard_v': ('etendard', (32, 86, 68), (246, 236, 204), (236, 186, 80)),
    'p_frange': ('frange', (214, 58, 42), (130, 22, 28)),
    'p_frange_m': ('meche', (130, 22, 28), (206, 48, 38), (246, 110, 70)),
    'p_m_chignon': ('poil', (34, 32, 42), (18, 16, 26)),
    'p_pl_fleche': ('plume', (240, 232, 214), (232, 222, 200), (200, 50, 40)),
    'p_papier': ('papier', (255, 176, 76), (255, 238, 176)),
    'p_shide': ('peau', (250, 248, 240), (224, 220, 208)),
    'p_nuage': ('nuage', (40, 190, 120), (120, 255, 190)),
    'p_vapeur': ('volute', (170, 255, 206), (236, 255, 244)),
    # ---------------------------------------------------------------- communs du tigre
    't_harnais': ('cuir', (96, 44, 34), (224, 170, 74)),
}
# robes du tigre : dos, flanc, ventre, rayures, lueur
ROBES = {
    'neige': ((206, 214, 226), (238, 241, 246), (252, 252, 252), (34, 36, 52), (90, 255, 190)),
    'braise': ((226, 212, 200), (246, 238, 228), (255, 252, 246), (52, 20, 24), (255, 130, 36)),
}


def robe(nom):
    dos, flanc, ventre, raie, lueur = ROBES[nom]
    clair = tuple(min(255, x + 90) for x in lueur)
    ME.MATIERES.update({
        't_dos': ('raye', dos, _fonce(dos, 0.8), raie), 't_flanc': ('raye', flanc, _fonce(flanc, 0.84), raie),
        't_ventre': ('poil', ventre, _fonce(ventre, 0.88)), 't_raie': ('poil', raie, _fonce(raie, 0.7)),
        't_m_dos': ('meche', _fonce(dos, 0.82), dos, ventre), 't_m_flanc': ('meche', dos, flanc, ventre),
        't_m_ventre': ('meche', flanc, ventre, (255, 255, 255)), 't_m_raie': ('meche', raie, tuple(int(x * 1.5) for x in raie), dos),
        't_lueur': ('lueur', lueur, clair), 't_wang': ('wang', lueur, clair), 't_nuage': ('nuage', lueur, clair),
        't_oeil': ('oeil', lueur, (12, 10, 18)), 't_nez': ('peau', (212, 128, 128), (164, 84, 92)),
        't_gueule': ('peau', (150, 34, 48), (92, 14, 30)), 't_croc': ('corne', (250, 244, 226), (206, 186, 150)),
        't_griffe': ('corne', (64, 58, 70), (24, 22, 30)),
        't_m_feu': ('plume', dos, clair, lueur, 'lueur'),
    })


ME.MATIERES.update(M)
robe('neige')
for _n, _d in ME.MATIERES.items():
    texture.PAL[_n] = _d[1]
_suivant = texture.paint_face
NOUVEAUX = ('bambou', 'cone', 'corde', 'lames', 'soie', 'etendard', 'papier', 'volute', 'raye', 'wang', 'nuage')
WANG = ('11111', '00100', '01110', '00100', '11111')


def _patte(X, Y):
    """Empreinte de panda (embleme du peuple) : un grand coussinet, cinq petits."""
    m = (X / 0.52) ** 2 + ((Y - 0.28) / 0.36) ** 2 < 1
    for a in (-64, -32, 0, 32, 64):
        r = np.radians(a)
        m |= ((X - 0.72 * np.sin(r)) / 0.17) ** 2 + ((Y - 0.24 + 0.74 * np.cos(r)) / 0.2) ** 2 < 1
    return m


def paint_face(img, glow, c, f, u, v, w, h):
    d = ME.MATIERES.get(c.mat)
    if d is None or d[0] not in NOUVEAUX:
        return _suivant(img, glow, c, f, u, v, w, h)
    typ, a, b = d[0], np.array(d[1], float), np.array(d[2], float)
    e = np.array(d[3], float) if len(d) > 3 else b
    rng = np.random.RandomState((c.seed * 31 + sum(ord(x) for x in f) * 7) % 2**31)
    yy, xx = np.mgrid[0:h, 0:w]
    gx, gy = (xx + 0.5) / w, (yy + 0.5) / h
    t, s = _axe(f, w, h)
    side = f in SIDE
    bord = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    grain = rng.rand(h, w) - 0.5
    n = noise2(w, h, c.seed * 13 + 1, 5)
    A = np.array(np.broadcast_to(a, (h, w, 3)))
    alpha = np.full((h, w), 255.0)
    lum = np.zeros((h, w), bool)
    if typ == 'bambou':
        L = c.size[2] if f in ('up', 'down', 'east', 'west') else c.size[1]
        bout = f in ('north', 'south')
        if bout:                                                     # coupe du bambou : anneau clair, coeur creux
            r = np.hypot(gx * 2 - 1, gy * 2 - 1)
            col = np.where((r < 0.5)[..., None], b * 0.45, np.minimum(A * 1.25 + 20, 255))
        else:
            k = (t * L * 2 + c.seed * 3).astype(int) % 13
            col = A * (1.12 - 0.34 * np.abs(s + 0.25) ** 1.5)[..., None] * (1 + grain * 0.07)[..., None]
            col = np.where((np.abs(s + 0.35) < 0.18)[..., None], np.minimum(col * 1.14 + 10, 255), col)
            col = np.where((k == 0)[..., None], b, col)
            col = np.where((k == 1)[..., None], np.minimum(A * 1.3 + 24, 255), col)
            col = np.where(((k == 2) | (k == 12))[..., None], col * 0.86, col)
    elif typ == 'cone':                                              # pan triangulaire de chapeau : t = 0 a la pointe
        alpha = np.where(np.abs(s) <= t * 1.02 + 0.06, 255.0, 0.0)
        long_ = max(w, h)
        rang = (t * long_).astype(int)
        q = np.abs(s) / np.maximum(t, 0.05)
        brin = ((q * 4).astype(int) + rang // 3) % 2
        col = A * (0.9 + 0.12 * brin + grain * 0.08)[..., None]
        col = np.where((rang % 6 == 0)[..., None], col * 0.72 + b * 0.28, col)
        col = np.where(((q > 0.9) | (rang >= long_ - 2))[..., None], b, col)
        if f == 'down':
            col = col * 0.62
    elif typ == 'corde':
        k = ((xx + yy) if c.seed % 2 else (xx - yy)) % 5
        col = np.where((k == 0)[..., None], b, np.where((k == 2)[..., None], np.minimum(A * 1.1, 255), A)) * (1 + grain * 0.08)[..., None]
    elif typ == 'lames':                                             # petites lames verticales lacees
        k = xx % 4
        col = A * np.array([1.12, 1.0, 0.9, 0.0])[k][..., None] * (1.08 - 0.22 * gy)[..., None] * (1 + (n - 0.5) * 0.18 + grain * 0.05)[..., None]
        col = np.where((k == 3)[..., None], b, col)
        if side and h >= 6:
            for y0 in (2, h - 3):
                lac = (yy == y0) & (k != 3) | (yy == y0 + 1) & (k == 3)
                col = np.where(lac[..., None], e * (1 + grain * 0.1)[..., None], col)
        col = np.where(((yy == h - 1) & side)[..., None], b * 0.8, col)
        col = np.where(((yy == 0) & side)[..., None], np.minimum(A * 1.25 + 10, 255), col)
    elif typ in ('soie', 'etendard'):
        plis = np.sin(gx * np.pi * max(2, w // 7) * 2 + c.seed)
        col = A * (1 + 0.07 * plis + grain * 0.03)[..., None]
        if typ == 'soie':                                            # vagues en ecailles
            q = np.hypot((xx + (yy // 4 % 2) * 4) % 8 - 3.5, yy % 4 - 4.2)
            col = np.where(((q > 2.7) & (q < 3.7) | (q < 1.2))[..., None], b * (1 + 0.07 * plis)[..., None], col)
        lis = (bord == 0) | (bord == 1) & (min(w, h) > 12)
        if min(w, h) >= 4:
            col = np.where(lis[..., None], e * (0.9 + 0.2 * ((xx + yy) % 3 > 0))[..., None], col)
        if typ == 'etendard' and min(w, h) >= 12:
            long_ = h > w * 1.6
            r0, yc = min(w, h) * (0.43 if long_ else 0.4), w * 0.62 if long_ else h * 0.5
            X, Y = (xx + 0.5 - w / 2) / r0, (yy + 0.5 - yc) / r0
            r = np.hypot(X, Y)
            col = np.where(((r < 1.0) & (r > 0.84))[..., None], e, col)
            col = np.where(_patte(X * 1.4, Y * 1.4 + 0.06)[..., None], b, col)
            if long_:                                                # canne de bambou et ses feuilles sous l'embleme
                y0, y1 = yc + r0 * 1.35, h - 5
                dx, z = np.abs(xx + 0.5 - w / 2), yy - y0
                tige = (dx < 1.2) & (z > 0) & (yy < y1) & (z.astype(int) % 7 != 6)
                fe = np.zeros((h, w), bool)
                for i, c0 in enumerate(range(3, int(max(4, y1 - y0 - 4)), 7)):
                    q = (xx + 0.5 - w / 2) * (1 if i % 2 else -1)
                    fe |= (q > 1.5) & (q < w * 0.34) & (np.abs(z - c0 - q * 0.55) < 1.5 * (1 - q / (w * 0.38)) + 0.3)
                col = np.where(((tige | fe) & (yy < y1))[..., None], b, col)
    elif typ == 'papier':
        col = _mix(A, b, np.clip(1.15 - np.hypot(gx * 2 - 1, gy * 2 - 1), 0, 1))
        col = np.where((yy % 4 == 0)[..., None], a * 0.72, col)
        lum[:] = True
    elif typ == 'volute':                                            # vapeur : spirale claire sur fond vide
        X, Y = gx * 2 - 1, gy * 2 - 1
        r, th = np.hypot(X, Y), np.arctan2(Y, X)
        k = (r * 1.9 - th / (2 * np.pi) + c.seed * 0.13) % 1.0
        m = (k < 0.42) & (r < 0.98)
        alpha, lum, col = np.where(m, 255.0, 0.0), m, _mix(A, b, np.clip(1 - r, 0, 1))
    elif typ == 'nuage':                                             # nuage enroule des estampes, lumineux
        X, Y = gx * 2 - 1, gy * 2 - 1
        m = np.zeros((h, w), bool)
        e_ = 2.0 / min(w, h)                                         # epaisseur d'un texel
        for cx, cy, r0, sens in ((-0.05, -0.2, 0.74, 1),):
            th = np.linspace(0.6, 2 * np.pi * 1.35, 90)
            px, py = cx + sens * r0 * th / th[-1] * np.cos(th + 1.6), cy + r0 * th / th[-1] * np.sin(th + 1.6)
            m |= (np.abs(X[..., None] - px) < e_ * 0.5).__and__(np.abs(Y[..., None] - py) < e_ * 0.5).any(-1)
        m |= (np.abs(Y - 0.82) < e_ * 0.6) & (np.abs(X) < 0.8)
        alpha, lum, col = np.where(m, 255.0, 0.0), m, _mix(A, b, 1 - gy)
    elif typ == 'wang':                                              # le signe du roi sur le front du tigre
        X, Y = np.minimum((gx * 5).astype(int), 4), np.minimum((gy * 5).astype(int), 4)
        m = np.array([[ch == '1' for ch in r] for r in WANG])[Y, X]
        alpha, lum, col = np.where(m, 255.0, 0.0), m, _mix(A, b, 1 - np.abs(gx * 2 - 1))
    elif typ == 'raye':
        dec = noise2(w, 1, c.seed * 5 + 3, 1.2)[0]
        brin = (xx + (yy + (dec[xx] * 9).astype(int)) // 6) % 3
        col = A * (0.95 + 0.035 * brin)[..., None] * (1 + (n - 0.5) * 0.07)[..., None]
        if side:
            col = _mix(col, b, np.clip(gy - 0.4, 0, 1) * 0.8)
        if f in ('east', 'west', 'up'):
            long_ = c.size[2] * 2
            # axe : le long de la bete ; l'autre axe : de l'echine vers le ventre (0 a 1)
            bas = gy if side else np.abs(s) * 0.35
            onde = noise2(1, h if side else w, 77, 5)[:, 0]
            z = t * long_ + 5 * onde[yy if side else np.abs(xx * 2 - w) // 2] + bas * 3
            k = (z + c.seed * 3) % 9.0
            larg = np.where(((z + c.seed * 3) // 9).astype(int) % 2 == 0, 3.6, 2.3)
            finit = np.where(((z + c.seed * 3) // 9).astype(int) % 2 == 0, 0.95, 0.62)
            ray = k < larg * np.sqrt(np.clip(1 - bas / finit, 0, 1))
            col = np.where(ray[..., None], e * (1 + grain * 0.15)[..., None], col)
    img[v:v + h, u:u + w, :3] = np.clip(col, 0, 255)
    img[v:v + h, u:u + w, 3] = alpha
    if lum.any():
        lum = lum & (alpha > 0)
        glow[v:v + h, u:u + w, :3] = np.where(lum[..., None], np.clip(col, 0, 255), 0)
        glow[v:v + h, u:u + w, 3] = np.where(lum, 255, 0)


texture.paint_face = paint_face
