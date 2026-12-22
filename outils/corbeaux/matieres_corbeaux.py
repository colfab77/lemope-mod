"""Matieres du peuple corbeau.  S'ajoutent a celles de outils/epique, avec six types de plus :
- braise : plume dont le bout se consume et part en fumee (bord en braise lumineuse) ;
- fumee : volute decoupee, dense au pied et trouee au bout, semee d'escarbilles ;
- tissu : etoffe a plis, bas effiloche, bande de couleur (option 'net' : ni dechirure ni bande) ;
- ecaille : patte d'oiseau ; - lame : acier affile sans bord par troncon ; - kerat : bec noir lustre."""
import numpy as np
import chemins_corbeaux  # noqa: F401
import matieres_epique as ME
import texture
from texture import noise2

COMMUNES = {
    'k_bec': ('kerat', (48, 48, 62), (150, 158, 186)),
    'k_bec2': ('kerat', (30, 30, 42), (96, 102, 126)),
    'k_patte': ('ecaille', (70, 68, 82), (32, 30, 42)),
    'k_serre': ('corne', (132, 128, 140), (34, 32, 42)),
    'k_oeil': ('lueur', (255, 120, 24), (255, 232, 140)),
    'k_braise': ('lueur', (255, 96, 20), (255, 214, 100)),
    'k_vide': ('peau', (14, 12, 18), (6, 5, 9)),
    'k_gueule': ('peau', (120, 26, 34), (66, 10, 20)),
    'k_os': ('corne', (224, 214, 188), (150, 132, 102)),
    'k_os2': ('peau', (216, 206, 180), (168, 152, 122)),
    'k_fer': ('metal', (84, 88, 102), (188, 194, 208)),
    'k_fer2': ('metal', (54, 54, 66), (120, 122, 138)),
    'k_or': ('metal', (206, 148, 44), (255, 232, 146)),
    'k_or2': ('metal', (142, 90, 34), (222, 170, 84)),
    'k_cuir': ('cuir', (98, 60, 40), (52, 30, 22)),
    'k_cuir2': ('cuir', (62, 42, 36), (30, 20, 20)),
    'k_bois': ('bois', (86, 60, 44), (46, 30, 24)),
    'k_corde': ('bois', (176, 146, 98), (108, 82, 50)),
    'k_rouge': ('tissu', (156, 34, 34), (92, 14, 24), (214, 158, 62)),
    'k_rouge2': ('tissu', (118, 24, 30), (66, 10, 20), (118, 24, 30)),
    'k_nuit': ('tissu', (44, 46, 70), (24, 24, 42), (150, 60, 44)),
    'k_sac': ('tissu', (150, 122, 84), (100, 76, 50), (150, 122, 84), 'net'),
    'k_lame': ('lame', (70, 74, 90), (214, 222, 236)),
    'k_lame_or': ('lame', (142, 92, 34), (255, 226, 130)),
    'k_capuche': ('tissu', (122, 30, 34), (62, 12, 22), (122, 30, 34), 'net'),
    'k_royal': ('tissu', (92, 32, 96), (48, 14, 58), (226, 170, 66)),
    'k_rubis': ('glace', (190, 20, 44), (255, 150, 140)),
    'k_saphir': ('glace', (30, 80, 200), (160, 220, 255)),
    'k_emeraude': ('glace', (20, 140, 84), (170, 255, 200)),
}
# plumages : corps, corps sombre, tete, plume (pied, milieu, bout), manteau (pied, milieu, bout), fumee (dense, claire), braise
PLUMAGES = {
    'braise': ((40, 44, 66), (20, 20, 34), (34, 36, 56), ((18, 18, 32), (36, 42, 72), (84, 104, 172)), ((20, 18, 36), (50, 42, 84), (112, 92, 176)),
               (52, 52, 70), (140, 142, 164), (255, 120, 30)),
    'mantele': ((142, 144, 156), (92, 94, 110), (32, 34, 50), ((18, 18, 30), (34, 38, 62), (78, 94, 150)), ((104, 106, 122), (156, 158, 172), (204, 206, 216)),
                (70, 72, 88), (176, 180, 196), (255, 120, 30)),
    'spectre': ((226, 226, 236), (168, 170, 192), (236, 236, 244), ((150, 152, 178), (212, 214, 230), (250, 250, 255)), ((166, 170, 198), (226, 228, 240), (255, 255, 255)),
                (156, 162, 190), (226, 232, 248), (90, 214, 255)),
}


def plumage(nom):
    c, c2, t, p, q, f1, f2, br = PLUMAGES[nom]
    clair = tuple(min(255, x + 90) for x in br)
    ME.MATIERES.update({
        'k_corps': ('duvet', c, c2), 'k_corps2': ('duvet', c2, tuple(int(x * .6) for x in c2)), 'k_tete': ('duvet', t, tuple(int(x * .55) for x in t)),
        'k_pl': ('plume',) + p, 'k_pl2': ('plume',) + q, 'k_plb': ('braise',) + p + (f2, br), 'k_plb2': ('braise',) + q + (f2, br),
        'k_fumee': ('fumee', f1, f2, br), 'k_fumee2': ('fumee', p[1], f1, br),
        'k_oeil': ('lueur', br, clair), 'k_braise': ('lueur', br, clair),
    })
    for n in ME.MATIERES:
        texture.PAL.setdefault(n, ME.MATIERES[n][1])


ME.MATIERES.update(COMMUNES)
plumage('braise')
_suivant = texture.paint_face


def _bruit(t, s, ml, mw, graine, gl=5.0, gs=2.2):
    """Bruit etire dans le sens de la plume."""
    n = noise2(max(2, int(ml)), max(2, int(mw)), graine, gl)
    n2 = noise2(max(2, int(ml)), max(2, int(mw)), graine + 9, gs)
    i = np.clip((t * (n.shape[1] - 1)).astype(int), 0, n.shape[1] - 1)
    j = np.clip(((s + 1) / 2 * (n.shape[0] - 1)).astype(int), 0, n.shape[0] - 1)
    return n[j, i] * 0.6 + n2[j, i] * 0.4


def paint_face(img, glow, c, f, u, v, w, h):
    d = ME.MATIERES.get(c.mat)
    if d is None or d[0] not in ('braise', 'fumee', 'tissu', 'ecaille', 'lame', 'kerat'):
        return _suivant(img, glow, c, f, u, v, w, h)
    typ = d[0]
    rng = np.random.RandomState((c.seed * 31 + sum(ord(x) for x in f) * 7) % 2**31)
    grain = rng.rand(h, w) - 0.5
    yy, xx = np.mgrid[0:h, 0:w]
    t, s = ME._axe(f, w, h)
    ml, mw = (h, w) if f in ('up', 'down') else (w, h)
    lum = np.zeros((h, w), bool)
    if typ == 'braise':                                                  # la plume d'abord, puis le feu qui la mange
        garde = ME.MATIERES[c.mat]
        ME.MATIERES[c.mat] = ('plume',) + garde[1:4]
        _suivant(img, glow, c, f, u, v, w, h)
        ME.MATIERES[c.mat] = garde
        col = img[v:v + h, u:u + w, :3].astype(float)
        alpha = img[v:v + h, u:u + w, 3].astype(float)
        n = _bruit(t, s, ml, mw, c.seed * 7 + 3)
        q = (1.32 - t) / 0.72 - n * 0.95 - np.clip(t - 0.84, 0, 1) * 4.5                                 # < 0 : deja parti en fumee
        fum = np.array(d[4], float)
        k = np.clip((t - 0.5) * 2.0, 0, 0.8)[..., None]
        col = col * (1 - k) + fum * k
        alpha = np.where((q < 0) & (t > 0.42), 0.0, alpha)
        lum = (q >= 0) & (q < 0.075) & (t > 0.42) & (alpha > 0)
        col = np.where(lum[..., None], np.array(d[5], float) * (0.85 + 0.3 * rng.rand(h, w))[..., None], col)
    elif typ == 'fumee':
        a, b, br = (np.array(x, float) for x in d[1:4])
        n = _bruit(t, s, ml, mw, c.seed * 7 + 3, 6.0, 2.6)
        axe = 0.5 * np.sin(t * 7.0 + c.seed) * np.minimum(1, t * 1.6)                          # la volute serpente
        larg = np.clip(0.42 + t * 1.5, 0, 1) * np.sqrt(np.clip((1.04 - t) * 2.4, 0, 1))
        dens = 1 - np.abs(s - axe) / np.maximum(larg, 0.05)
        q = dens * 0.95 + 0.36 - n * (0.55 + t * 1.05)
        alpha = np.where((q > 0) & (dens > 0), 255.0, 0.0)
        col = ME._mix(np.broadcast_to(a, (h, w, 3)), b, np.clip(t * 0.9 + (n - 0.5) * 0.9, 0, 1))
        col = np.where((q < 0.12)[..., None], np.minimum(col * 1.18 + 10, 255), col) * (1 + grain * 0.06)[..., None]
        lum = (rng.rand(h, w) > 0.985) & (t < 0.75) & (alpha > 0)
        col = np.where(lum[..., None], br, col)
    elif typ == 'tissu':
        a, b, bande = (np.array(x, float) for x in d[1:4])
        plis = np.sin((s * mw * 0.45) + noise2(w, h, c.seed * 3, 6) * 2.5)
        col = ME._mix(np.broadcast_to(a, (h, w, 3)), b, np.clip(plis * 0.45 + 0.35, 0, 1))
        col = np.where((((xx + yy) % 2) == 0)[..., None], col * 0.95, col)
        net = len(d) > 4
        if ml >= 10 and not net:
            m = (np.abs(t - 0.86) < 1.6 / ml) & ((s * mw * 0.5).astype(int) % 3 != 1)
            m |= np.abs(t - 0.78) < 0.6 / ml
            col = np.where(m[..., None], bande, col)
        dents = noise2(max(2, int(mw)), 1, c.seed * 5 + 1, 1.3)[0]
        j = np.clip(((s + 1) / 2 * (len(dents) - 1)).astype(int), 0, len(dents) - 1)
        alpha = np.where((t > 1 - dents[j] * 0.13) & (ml >= 8) & (not net) & (f not in ('north', 'south')), 0.0, 255.0)
        col = col * (1 + grain * 0.08)[..., None]
    elif typ in ('lame', 'kerat'):
        a, b = (np.array(x, float) for x in d[1:3])
        if typ == 'lame':                                                # dos sombre, gouttiere, fil clair des deux cotes
            k = np.clip((np.abs(s) - 0.35) * 1.7, 0, 1)
            col = ME._mix(np.broadcast_to(a, (h, w, 3)), b, k)
            col = np.where((np.abs(s) < 0.16)[..., None], col * 0.72, col)
        else:                                                            # reflet le long de l'arete, dessous sombre
            haut = 1 - (s + 1) / 2 if f in ('east', 'west') else (1 - np.abs(s) if f == 'up' else np.full((h, w), .25))
            k = np.clip(1 - np.abs(haut - 0.72) * 4.2, 0, 1) * 0.62
            col = ME._mix(np.broadcast_to(a, (h, w, 3)) * (0.7 + 0.5 * haut)[..., None], b, k)
        rayure = noise2(w, h, c.seed * 3 + 5, 2.0)
        col = col * (0.93 + 0.14 * rayure + grain * 0.07)[..., None]
        alpha = np.full((h, w), 255.0)
    else:
        a, b = (np.array(x, float) for x in d[1:3])
        k = (t * ml).astype(int)
        col = np.broadcast_to(a, (h, w, 3)) * (1.1 - 0.3 * np.abs(s))[..., None]
        col = np.where((k % 3 == 0)[..., None], b, col)
        col = np.where(((k % 3 == 1) & (np.abs(s) < 0.4))[..., None], np.minimum(col * 1.3 + 12, 255), col) * (1 + grain * 0.1)[..., None]
        alpha = np.full((h, w), 255.0)
    col = np.clip(col, 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    glow[v:v + h, u:u + w, :3] = np.where(lum[..., None], col, 0)
    glow[v:v + h, u:u + w, 3] = np.where(lum, 255, 0)


texture.paint_face = paint_face
