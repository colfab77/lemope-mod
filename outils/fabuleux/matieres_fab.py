"""Matieres du griffon (g_), du loup-garou (l_), du minotaure (t_) et de la mimique (c_).
Les types de matieres_epique servent tels quels ; on ajoute : muscle, tissu (dechire), tapis, grecque (bronze grave d'un
labyrinthe), coffre (planches), chair (gencive veinee), oeilrond, piece."""
import numpy as np
import matieres_epique as ME
import texture

F = {}
_f = ME._fonce


def _clair(c, k):
    return tuple(int(min(255, x + (255 - x) * k)) for x in c)


# ------------------------------------------------------------------ griffon
#        tete, poitrail (bord), petites couv., grandes couv., remiges, bout, poil lion, poil sombre, crete, oeil, tapis
GRIFFONS = {
    'royal': ((246, 238, 220), (206, 160, 98), (150, 96, 48), (98, 58, 32), (48, 32, 28), (236, 196, 112), (196, 140, 76), (112, 68, 36), (226, 150, 40), (255, 190, 40), (34, 62, 128)),
    'orage': ((206, 216, 230), (112, 128, 156), (84, 100, 132), (52, 64, 96), (22, 28, 50), (110, 210, 255), (112, 118, 134), (54, 60, 80), (70, 160, 240), (120, 230, 255), (98, 30, 44)),
    'neige': ((252, 252, 252), (214, 222, 234), (226, 230, 238), (178, 190, 210), (112, 126, 156), (250, 250, 255), (232, 226, 216), (170, 160, 152), (196, 168, 110), (90, 170, 230), (120, 32, 50)),
    'braise': ((56, 40, 44), (120, 34, 28), (92, 26, 26), (54, 20, 26), (24, 14, 20), (255, 140, 40), (108, 44, 34), (44, 22, 26), (255, 110, 30), (255, 210, 60), (40, 36, 48)),
}


def griffon(nom):
    te, po, pc, gc, rm, bo, li, ls, cr, oe, ta = GRIFFONS[nom]
    lueur = nom in ('orage', 'braise')
    ME.MATIERES.update({
        'g_tete': ('duvet', te, _f(te, 0.8)), 'g_poitrail': ('duvet', po, _f(po, 0.7)), 'g_dos': ('duvet', pc, _f(pc, 0.7)),
        'g_pl_tete': ('plume', _f(te, 0.92), te, po), 'g_pl_poitrail': ('plume', te, po, gc), 'g_pl_pc': ('plume', gc, pc, po),
        'g_pl_gc': ('plume', rm, gc, po), 'g_pl_rm': ('plume', _f(rm, 0.9), rm, bo) + (('lueur',) if lueur else ()),
        'g_pl_crete': ('plume', gc, cr, _clair(cr, 0.55)) + (('lueur',) if lueur else ()),
        'g_poil': ('poil', li, _f(li, 0.72)), 'g_poil2': ('poil', ls, _f(ls, 0.7)), 'g_ventre': ('poil', _clair(li, 0.35), li),
        'g_meche': ('meche', _f(li, 0.8), li, _clair(li, 0.3)), 'g_meche2': ('meche', _f(ls, 0.7), ls, li),
        'g_bec': ('bec', (238, 178, 60), (170, 96, 30)), 'g_becpointe': ('bec', (74, 56, 52), (40, 30, 32)), 'g_serre': ('peau', (228, 170, 62), (170, 108, 34)),
        'g_oeil': ('oeil', oe, (14, 10, 14)), 'g_gemme': ('lueur', oe, _clair(oe, 0.6)), 'g_masque': ('peau', _f(rm, 0.8), _f(rm, 0.5)),
    })
    F['g_tapis'] = ('tapis', ta, (226, 176, 70))


# ------------------------------------------------------------------ loup-garou : dos, flanc, clair, peau, lune
GAROUS = {
    'ombre': ((26, 26, 34), (52, 52, 64), (112, 112, 128), (84, 76, 84), (190, 226, 255)),
    'brun': ((52, 32, 22), (98, 64, 42), (172, 126, 86), (116, 84, 74), (255, 214, 120)),
    'gris': ((74, 78, 88), (124, 128, 140), (196, 200, 210), (106, 98, 106), (255, 90, 60)),
    'blanc': ((176, 180, 196), (222, 226, 234), (255, 255, 255), (150, 132, 140), (150, 110, 255)),
}


def garou(nom):
    d, f, c, p, l = GAROUS[nom]
    ME.MATIERES.update({
        'l_dos': ('poil', d, _f(d, 0.6)), 'l_flanc': ('poil', f, _f(f, 0.7)), 'l_clair': ('poil', c, _f(c, 0.8)),
        'l_m_dos': ('meche', _f(d, 0.8), d, f), 'l_m_flanc': ('meche', d, f, c), 'l_m_clair': ('meche', f, c, _clair(c, 0.4)),
        'l_oeil': ('lueur', l, _clair(l, 0.6)), 'l_nez': ('peau', (24, 22, 28), (12, 10, 16)), 'l_griffe': ('corne', (40, 36, 42), (96, 90, 94)),
        'l_croc': ('corne', (244, 236, 214), (190, 170, 130)), 'l_gueule': ('peau', (150, 30, 44), (84, 12, 26)), 'l_langue': ('peau', (206, 84, 96), (150, 44, 60)),
        'l_fer': ('metal', (84, 88, 100), (170, 178, 196)), 'l_cuir': ('cuir', (86, 54, 36), (44, 28, 22)), 'l_boucle': ('metal', (190, 146, 66), (255, 232, 160)),
    })
    F.update({'l_peau': ('muscle', p, _f(p, 0.62)), 'l_lune': ('lune', l, _clair(l, 0.6)),
              'l_pantalon': ('tissu', (58, 64, 92), (34, 38, 60)), 'l_chemise': ('carreaux', (134, 38, 40), (52, 20, 28))})


def homme(nom):
    """Le bucheron : cheveux et barbe de la couleur de son futur pelage."""
    d, f, c, _p, l = GAROUS[nom]
    garou(nom)
    ME.MATIERES.update({
        'h_peau': ('peau', (206, 158, 128), (168, 118, 94)), 'h_nez': ('peau', (196, 138, 112), (160, 106, 86)), 'h_cerne': ('peau', (140, 98, 96), (112, 74, 76)),
        'h_poil': ('poil', f, _f(d, 0.9)), 'h_meche': ('meche', d, f, c), 'h_oeil': ('peau', _clair(l, 0.25), l), 'h_pupille': ('peau', (20, 16, 18), (10, 8, 10)),
        'h_blanc': ('peau', (236, 230, 220), (210, 200, 190)), 'h_botte': ('cuir', (74, 50, 38), (38, 26, 22)), 'h_semelle': ('cuir', (40, 32, 30), (24, 18, 18)), 'h_bandage': ('poil', (214, 204, 184), (170, 156, 132)),
    })


# ------------------------------------------------------------------ minotaure : poil, sombre, clair, peau, braise
TAUREAUX = {
    'brun': ((96, 52, 34), (50, 28, 24), (160, 104, 66), (142, 92, 70), (255, 140, 40)),
    'noir': ((44, 40, 46), (22, 20, 26), (92, 84, 92), (96, 80, 80), (255, 60, 40)),
    'roux': ((160, 78, 34), (92, 40, 22), (222, 152, 90), (178, 118, 86), (255, 200, 60)),
    'pale': ((206, 198, 186), (142, 130, 122), (246, 242, 234), (190, 154, 142), (120, 230, 200)),
}


def taureau(nom):
    a, s, c, p, l = TAUREAUX[nom]
    ME.MATIERES.update({
        't_poil': ('poil', a, _f(a, 0.68)), 't_sombre': ('poil', s, _f(s, 0.7)), 't_clair': ('poil', c, _f(c, 0.8)),
        't_m': ('meche', s, a, c), 't_m_sombre': ('meche', _f(s, 0.7), s, a), 't_mufle': ('peau', _f(p, 0.62), _f(p, 0.42)),
        't_corne': ('corne', (196, 178, 142), (54, 42, 40)), 't_corne2': ('corne', (232, 220, 190), (176, 152, 112)), 't_sabot': ('corne', (56, 46, 46), (28, 22, 24)),
        't_oeil': ('lueur', l, _clair(l, 0.6)), 't_bronze': ('metal', (158, 104, 52), (240, 194, 116)), 't_bronze2': ('metal', (96, 62, 38), (176, 120, 66)),
        't_acier': ('metal', (112, 116, 126), (226, 232, 242)), 't_cuir': ('cuir', (92, 48, 32), (48, 26, 22)), 't_manche': ('bois', (86, 56, 38), (48, 30, 24)),
        't_nez': ('peau', (34, 24, 26), (18, 12, 14)), 't_dent': ('corne', (236, 226, 196), (180, 160, 120)), 't_gueule': ('peau', (140, 40, 48), (80, 16, 26)), 't_fer': ('metal', (70, 72, 82), (150, 156, 170)),
    })
    F.update({'t_peau': ('muscle', p, _f(p, 0.62)), 't_grecque': ('grecque', (150, 98, 50), (62, 40, 30), (86, 156, 130)),
              't_rune': ('grecque', (128, 82, 44), l, (86, 156, 130), 'lueur'), 't_pagne': ('tissu', (112, 28, 30), (62, 14, 22)), 't_tache': ('tatouage', _clair(c, 0.5), c)})


# ------------------------------------------------------------------ mimique : bois, sombre, ferrure (deux tons), chair, oeil
COFFRES = {
    'chene': ((162, 114, 50), (66, 44, 22), (112, 112, 116), (206, 208, 214), (158, 40, 58), (255, 206, 60)),
    'donjon': ((74, 68, 78), (30, 26, 36), (70, 76, 92), (150, 162, 186), (92, 44, 122), (140, 255, 120)),
    'tresor': ((126, 26, 34), (56, 10, 20), (214, 156, 46), (255, 238, 156), (190, 60, 50), (255, 240, 170)),
    'abysse': ((44, 92, 92), (16, 40, 48), (72, 150, 132), (170, 232, 206), (40, 74, 128), (120, 250, 255)),
}


def coffre(nom):
    b, s, f1, f2, ch, o = COFFRES[nom]
    ME.MATIERES.update({
        'c_fer': ('metal', f1, f2), 'c_dent': ('corne', (240, 230, 202), (176, 146, 100)), 'c_griffe': ('corne', (52, 42, 40), (24, 18, 20)),
        'c_langue': ('peau', _clair(ch, 0.28), _f(ch, 0.95)), 'c_vide': ('peau', _f(ch, 0.26), _f(ch, 0.14)), 'c_eclat': ('bois', _f(b, 0.9), s),
        'c_os': ('corne', (222, 214, 190), (150, 136, 108)), 'c_acier': ('metal', (120, 126, 138), (232, 238, 248)), 'c_cuir': ('cuir', (92, 54, 36), (48, 28, 20)),
        'c_bave': ('glace', _clair(o, 0.35), _clair(o, 0.8)),
    })
    F.update({'c_bois': ('coffre', b, s), 'c_chair': ('chair', ch, _f(ch, 0.5)), 'c_oeil': ('oeilrond', o, (14, 8, 12)), 'c_piece': ('piece', (240, 186, 56), (160, 100, 24)),
              'c_racine': ('ecorce', _f(b, 0.72), s)})


griffon('royal')
garou('ombre')
taureau('brun')
coffre('chene')
for _n, _d in list(F.items()) + [(k, v) for k, v in ME.MATIERES.items() if k[:2] in ('g_', 'l_', 't_', 'c_')]:
    texture.PAL[_n] = _d[1]
_avant = texture.paint_face
GRECQUE = np.array([[int(x) for x in r] for r in ('11111110', '10000010', '10111010', '10100010', '10111110', '10000000', '11111111', '00000000')])


def paint_face(img, glow, c, f, u, v, w, h):
    if c.mat not in F:
        return _avant(img, glow, c, f, u, v, w, h)
    d = F[c.mat]
    typ, a, b = d[0], np.array(d[1], float), np.array(d[2], float)
    rng = np.random.RandomState((c.seed * 31 + sum(ord(x) for x in f) * 7) % 2**31)
    yy, xx = np.mgrid[0:h, 0:w]
    t, s = ME._axe(f, w, h)
    bord = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    grain = rng.rand(h, w) - 0.5
    n = ME.noise2(w, h, c.seed * 13 + 1, 5)
    plein = np.array(np.broadcast_to(a, (h, w, 3)), float)
    alpha, lum = np.full((h, w), 255.0), np.zeros((h, w), bool)
    if typ == 'muscle':                                                # peau tendue : volume clair au centre, sillons aux bords
        r = np.hypot((xx + .5) / w * 2 - 1, (yy + .5) / h * 2 - 1)
        col = ME._mix(plein * 1.12, b, np.clip(r - 0.35 + (n - 0.5) * 0.3, 0, 1) * 0.85)
        fibre = ((xx + yy // 3 + (n * 4).astype(int)) % 5) == 0
        col = np.where(fibre[..., None], col * 0.93, col) * (1 + grain * 0.05)[..., None]
        if min(w, h) >= 9 and rng.rand() < 0.4:                         # vieille cicatrice
            k = rng.randint(3, w - 3)
            col = np.where((np.abs(xx - k - yy * 0.4 + 2) < 0.7)[..., None] & (bord > 1)[..., None], np.minimum(col * 1.28 + 14, 255), col)
    elif typ in ('tissu', 'carreaux'):                                 # etoffe dont le bout (t = 1) est en lambeaux
        lg, la = max(4, int(round(1 + (np.ptp(t) * max(w, h))))), 40
        fil = ((xx + yy) % 2) * 0.07
        col = plein * (0.96 + fil + (n - 0.5) * 0.3)[..., None]
        if typ == 'carreaux':
            q = ((xx // 3) % 2).astype(int) + ((yy // 3) % 2)
            col = np.where((q == 2)[..., None], b, np.where((q == 1)[..., None], (a + b) / 2, a)) * (0.96 + fil)[..., None]
        col = ME._mix(col, b, np.clip(t * 1.1 - 0.4, 0, 1) * 0.7)
        if c.size[1] < 0.5:
            dec = ME.noise2(la, 1, c.seed * 5 + 3, 2.2)[0]
            col_i = np.clip(((s + 1) / 2 * min(w, h)).astype(int), 0, la - 1)
            alpha = np.where(t <= 1.0 - 0.42 * dec[col_i], 255.0, 0.0)
            trou = ME.noise2(w, h, c.seed * 3 + 9, 3) > 0.9
            alpha = np.where(trou & (bord > 1), 0, alpha)
    elif typ == 'tapis':
        col = plein * (0.94 + ((xx + yy) % 2) * 0.08)[..., None]
        col = np.where(((bord == 1) | (bord == 0))[..., None], b * (1 - 0.25 * (bord == 0))[..., None], col)
        if min(w, h) >= 12:
            los = np.abs((xx - (w - 1) / 2)) + np.abs((yy - (h - 1) / 2))
            m = (np.abs(los % 8 - 4) < 0.8) & (bord > 3)
            col = np.where(m[..., None], b, col)
        col = np.where(((bord == 3) & (min(w, h) > 8))[..., None], b * 0.8, col)
    elif typ == 'grecque':
        diag = np.clip(1 - np.abs((xx / w + yy / h) * 0.8 - 0.55) * 2.6, 0, 1)
        col = ME._mix(plein * (1.08 - 0.3 * yy / h)[..., None], np.array([242, 200, 124.0]), diag * 0.55)
        vert = ME.noise2(w, h, c.seed * 7 + 3, 3.4) > 0.7
        col = np.where(vert[..., None], col * 0.5 + np.array(d[3], float) * 0.5, col)
        if min(w, h) >= 16 and abs(w - h) < 3:                          # disque : labyrinthe entier, une porte par mur
            X, Y = xx - w // 2, yy - h // 2
            r = np.maximum(np.abs(X), np.abs(Y))
            k = r // 2
            porte = np.where(k % 2 == 0, (np.abs(X) < 1) & (Y > 0), (np.abs(X) < 1) & (Y < 0))
            mur = (r % 2 == 0) & ~porte & (r > 0) | (r % 2 == 1) & (Y == 0) & (np.where(k % 2 == 0, X, -X) > 0) & (r > 2)
            m = (mur | (r == 0)) & (bord >= 2)
            col = np.where(m[..., None], b, col)
            lum = m if len(d) > 4 else lum
        elif min(w, h) >= 9:
            m = (GRECQUE[(yy - 2) % 8, (xx - 2) % 8] == 1) & (bord >= 2) & ((yy - 2) // 8 < max(1, (h - 3) // 8)) & ((xx - 2) // 8 < max(1, (w - 3) // 8))
            col = np.where(m[..., None], b, col)
            lum = m if len(d) > 4 else lum
        col = np.where((bord == 0)[..., None], col * 0.6, col)
        col = np.where(((bord == 1) & ((yy == 1) | (xx == 1)))[..., None], np.minimum(col * 1.12 + 26, 255), col)
    elif typ == 'coffre':                                              # planches cernees de sombre, comme un vrai coffre
        pl = (yy // 5) if w >= 6 else yy * 0
        col = plein * (0.9 + 0.09 * ((pl * 7 + c.seed) % 3) + (ME.noise2(max(1, w // 5), h, c.seed + 5, 1.2)[yy, np.minimum(xx // 5, max(1, w // 5) - 1)] - 0.5) * 0.22 + grain * 0.05)[..., None]
        col = np.where((((yy % 5) == 4) & (h > 7))[..., None], col * 0.66, col)
        noeud = np.hypot((xx - w * 0.3) / 2.2, (yy - h * 0.4) / 1.2)
        col = np.where(((noeud > 0.8) & (noeud < 1.4) & (min(w, h) > 10))[..., None], col * 0.75, col)
        col = np.where((bord <= 1)[..., None], b * (1.15 - 0.25 * (bord == 0) + grain * 0.2)[..., None], col)
    elif typ == 'chair':
        vein = np.abs(ME.noise2(w, h, c.seed * 3 + 1, 3.6) - 0.5) < 0.06
        col = ME._mix(plein * 1.1, b, np.clip(n * 1.3 - 0.3, 0, 1) * 0.8)
        col = np.where(vein[..., None], b * 0.8, col)
        luis = (ME.noise2(w, h, c.seed * 3 + 8, 2) > 0.86)
        col = np.where(luis[..., None], np.minimum(col * 1.2 + 50, 255), col)
    elif typ == 'oeilrond':
        X, Y = (xx + .5) / w * 2 - 1, (yy + .5) / h * 2 - 1
        r = np.hypot(X, Y)
        col = np.where((r < 0.86)[..., None], ME._mix(np.minimum(plein * 1.1, 255), plein * 0.62, np.clip(r, 0, 1)), np.array([232, 214, 190.0]))
        pup = np.abs(X) < (0.16 if w % 2 else 0.3)
        pup &= np.abs(Y) < 0.74
        if f == 'north':
            col = np.where(pup[..., None], b, col)
            lum = (r < 0.86) & ~pup
        else:
            col = np.array(np.broadcast_to(np.array([226, 204, 178.0]), (h, w, 3)))
            col = np.where((n > 0.62)[..., None], np.array([188, 70, 70.0]), col)
    elif typ == 'piece':
        col = plein * (1 + grain * 0.1)[..., None]
        col = np.where((bord == 0)[..., None], b, col)
        col = np.where(((xx == w // 2) & (bord > 0))[..., None], np.array([255, 240, 170.0]), col)
    elif typ == 'ecorce':
        long_ = (xx if w > h else yy)
        trav = (yy if w > h else xx)
        fil = ((trav + (np.sin(long_ * 0.5 + c.seed) * 1.2).astype(int)) % 3) == 0
        col = plein * (0.9 + 0.3 * n)[..., None]
        col = np.where(fil[..., None], b * 1.1, col)
    elif typ == 'lune':                                                # marque : croissant de lune et trois griffures
        X, Y = (xx + .5) / w * 2 - 1, (yy + .5) / h * 2 - 1
        m = (np.hypot(X, Y) < 0.92) & (np.hypot(X - 0.42, Y + 0.16) > 0.74)
        col = ME._mix(plein, b, np.clip(1 - np.hypot(X, Y), 0, 1))
        alpha, lum = np.where(m, 255.0, 0.0), m
    elif typ == 'tatouage':
        X, Y = (xx + .5) / w * 2 - 1, (yy + .5) / h * 2 - 1
        alpha = np.where(np.abs(X) + np.abs(Y) * 0.8 + (n - 0.5) * 0.3 < 0.86, 255.0, 0.0)
        col = plein * (1 + grain * 0.1)[..., None]
    col = np.clip(col, 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if lum.any():
        lum = lum & (alpha > 0)
        glow[v:v + h, u:u + w, :3] = np.where(lum[..., None], col, 0)
        glow[v:v + h, u:u + w, 3] = np.where(lum, 255, 0)


texture.paint_face = paint_face
