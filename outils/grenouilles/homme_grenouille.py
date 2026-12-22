"""Le peuple des grenouilles et des crapauds : pecheurs, sorciers et chevaliers des eaux noires (lune, lotus, brume).

Peuple frere des lezards : eux ont le soleil, l'or et les plumes ; ici la lune, la nacre, le bronze vert-de-gris et
les plantes d'eau.  Silhouette de grenouille : tete large sans cou, yeux en tourelles, genoux hauts et ecartes,
pieds palmes, pas de queue.  Memes noms d'os que les lezards (sans la queue), plus 'gorge' (sac vocal) et 'paupiere'.
Unites : pixels (16 = un bloc). Sol a y = 0, avant vers -Z, cote +1 = os '_l'.
"""
import math
import chemins_grenouilles  # noqa: F401
from geo import Model, rot_matrix, matmul
from dragon import box, P
from formes import chanfrein, lame
from homme_lezard import cote, echelle, poser_au_sol

#   echelle, largeur, hauteur du bassin, ventre, tete, robe, nom
RANGS = {
    'sauteur': dict(ech=0.92, k=0.86, H=9.0, V=0.88, tete='rainette', robe='rainette', nom='Saute-Joncs (éclaireur)'),
    'lame': dict(ech=0.98, k=0.86, H=9.6, V=0.84, tete='dendrobate', robe='azur', nom='Lame-Venin (assassin)'),
    'chevalier': dict(ech=1.08, k=1.0, H=11.0, V=0.95, tete='dendrobate', robe='or', nom='Chevalier-Libellule'),
    'rempart': dict(ech=1.42, k=1.34, H=8.6, V=1.42, tete='crapaud', robe='vase', nom='Rempart (crapaud)'),
    'chamane': dict(ech=1.12, k=1.12, H=8.4, V=1.32, tete='crapaud', robe='mauve', nom='Chamane des Brumes (crapaud)'),
    'reine': dict(ech=1.24, k=0.94, H=13.0, V=0.90, tete='reine', robe='verre', nom='Reine-Lune (chef)'),
}
CLASSES = list(RANGS)
CHAIR = ('g_peau', 'g_dos', 'g_ventre', 'g_gorge')


def seg(m, b, p, q, w, h, mat, plus=0.8, **kw):
    """Poutre du point p au point q, qui depasse un peu des deux bouts."""
    d = [q[i] - p[i] for i in range(3)]
    L = math.sqrt(sum(x * x for x in d))
    n = [x / L for x in d]
    return m.segment(b, [p[i] - n[i] * plus / 2 for i in range(3)], d, L + plus, w, h, mat, **kw)


def petale(m, b, pied, larg, long_, mat, rot):
    return lame(m, b, pied, larg, long_, 0, mat, rot=rot, faces=['north'])


def corolle(m, b, centre, n, a0, a1, rayon, larg, long_, mats, tilt=0, bombe=0.0):
    """Petales en eventail autour de centre (plan x-y), penches de tilt."""
    x, y, z = centre
    for i in range(n):
        t = i / max(1, n - 1)
        a = a0 + (a1 - a0) * t
        r = math.radians(a)
        petale(m, b, [x - math.sin(r) * rayon, y + math.cos(r) * rayon, z + (i % 2) * 0.25], larg, long_ * (1 + bombe * math.sin(math.pi * t)),
               mats[i % len(mats)], (tilt, 0, a))


def fleur(m, b, p, n, larg, long_, mats, ouv=50, axe=(0, 0, 0)):
    """Fleur de lotus posee en p (axe vertical) : n petales tout autour, ouverts de ouv degres."""
    for i in range(n):
        lame(m, b, p, larg, long_, 0, mats[i % len(mats)], rot=(ouv - 14 * (i % 2), 360 * i / n, 0), faces=['north'])


def feuille_ronde(m, b, centre, d, mat='g_nenu', rot=(0, 0, 0), ep=0.0):
    x, y, z = centre
    return m.cube(b, [x - d / 2, y, z - d / 2], [d, ep, d], mat, pivot=[x, y, z], rotation=list(rot), faces=['up', 'down'])


# ====================================================================== corps
def main(m, b, p, d, k, taille=1.0):
    """Main a quatre longs doigts a ventouses, ouverte dans la direction d."""
    for i in range(4):
        a = (i - 1.5) * 0.42
        dd = [d[0] + a * 0.35, d[1], d[2] + a * 0.9]
        _, fin = m.segment(b, p, dd, 2.5 * taille, 0.75 * k, 0.75 * k, 'g_doigt')
        m.cube(b, [fin[0] - 0.75 * k, fin[1] - 0.65 * k, fin[2] - 0.75 * k], [1.5 * k, 1.3 * k, 1.5 * k], 'g_doigt')


def corps(m, r):
    k, H, V = r['k'], r['H'], r['V']
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, H, 2])
    b, t = 'bassin', 'torse'
    seg(m, b, [0, H - 1.2, 4.4], [0, H + 3.4, 2.6], 5.6 * k, 5.0 * V, 'g_peau')
    m.cube(b, [-2.0 * k, H - 2.4, 1.0], [4.0 * k, 3.6, 3.8], 'g_ventre')
    for s in (1, -1):                                                 # jambes repliees, genoux hauts et ecartes
        c, ti, p, o = ('%s_%s' % (n, cote(s)) for n in ('cuisse', 'tibia', 'pied', 'orteils'))
        hx = 2.5 * k
        han, gen = P(s, hx, H, 2.8), P(s, hx + 4.6 * k, H + 0.9 - max(0, H - 10) * 0.7, -4.4)
        che, ori = P(s, hx + 2.9 * k, 3.4, 5.6), P(s, hx + 3.5 * k, 1.0, -0.4)
        e = min(1.25, 0.6 + 0.4 * V) * k
        m.mirror_group('jambe')
        m.bone(c, b, han)
        seg(m, c, han, gen, 4.0 * e, 4.8 * e, 'g_peau', 1.6)
        seg(m, c, P(s, hx + 1.0 * k, H + 0.4, 1.4), P(s, hx + 3.2 * k, H + 0.5, -2.4), 4.6 * e, 4.0 * e, 'g_peau', 0.4)   # muscle
        m.bone(ti, c, gen)
        seg(m, ti, gen, che, 2.7 * e, 3.2 * e, 'g_peau', 1.4)
        seg(m, ti, [gen[i] + (che[i] - gen[i]) * 0.22 for i in range(3)], [gen[i] + (che[i] - gen[i]) * 0.6 for i in range(3)], 3.3 * e, 3.8 * e, 'g_peau', 0)
        m.bone(p, ti, che)
        seg(m, p, che, ori, 1.9 * e, 1.8 * e, 'g_peau', 1.2)
        m.bone(o, p, ori)
        for i in range(4):                                            # longs orteils palmes
            a = (i - 1.35) * 0.52
            L = (5.0, 6.6, 6.8, 5.0)[i] * (0.75 + 0.25 * k)
            _, fin = m.segment(o, [ori[0] + s * (i - 1.5) * 0.5, 0.6, ori[2] + 0.4], [s * a, -0.02, -1], L, 0.95 * k, 0.95, 'g_doigt')
            m.cube(o, [fin[0] - 0.8 * k, 0.05, fin[2] - 0.8 * k], [1.6 * k, 1.1, 1.6 * k], 'g_doigt')
        m.segment(o, [ori[0], 0.45, ori[2] + 0.2], [s * 0.05, 0, -1], 6.0 * (0.75 + 0.25 * k), 8.6 * (0.75 + 0.25 * k), 0.1, 'g_palme', faces=['up', 'down'])
        m.mirror_group(None)
    # torse : ventre rond, dos voute avec les deux bosses du bassin
    m.bone(t, b, [0, H + 2.4, 2.4])
    yt = H + 11.0
    seg(m, t, [0, H + 1.6, 2.6], [0, H + 6.6, 0.8], 6.8 * k * (0.55 + 0.45 * V), 6.0 * V, 'g_peau', 1.2)
    seg(m, t, [0, H + 6.0, 1.0], [0, yt, -0.6], 7.4 * k, 5.6 * (0.6 + 0.4 * V), 'g_peau', 1.2)
    av = 0.6 - 3.0 * V
    m.cube(t, [-2.7 * k * V ** 0.5, H + 0.6, av + 0.4], [5.4 * k * V ** 0.5, 5.6, 2.2], 'g_ventre')
    m.cube(t, [-2.8 * k, H + 5.6, av - 0.5], [5.6 * k, 4.8, 2.4], 'g_ventre')
    for s in (1, -1):
        m.mirror_group('dos')
        seg(m, t, P(s, 1.7 * k, H + 2.4, 5.0 * (0.4 + 0.6 * V)), P(s, 2.0 * k, H + 9.6, 2.6 * (0.5 + 0.5 * V)), 1.5, 1.3, 'g_dos')
        m.mirror_group(None)
    ax = 4.0 * k
    ep, co, po = [ax, yt - 1.6, -0.4], [ax + 2.7 * k, H + 4.8, 2.2], [ax + 1.7 * k, H + 2.0, -4.0]
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        e = 0.45 + 0.55 * k
        E_, C, W = P(s, *ep), P(s, *co), P(s, *po)
        m.mirror_group('bras')
        m.bone(a, t, E_)
        seg(m, a, E_, C, 2.5 * e, 2.7 * e, 'g_peau', 1.8)
        m.bone(f, a, C)
        seg(m, f, C, W, 2.0 * e, 2.1 * e, 'g_peau', 1.4)
        seg(m, f, [C[i] + (W[i] - C[i]) * 0.35 for i in range(3)], [C[i] + (W[i] - C[i]) * 0.8 for i in range(3)], 2.5 * e, 2.6 * e, 'g_peau', 0)
        m.bone(mn, f, W)
        m.cube(mn, [W[0] - 1.1 * e, W[1] - 1.1 * e, W[2] - 1.8 * e], [2.2 * e, 2.2 * e, 2.4 * e], 'g_peau')
        m.mirror_group(None)
        # doigts refermes sur le manche (vertical, au milieu de la paume)
        m.mirror_group('main')
        for i in range(3):
            y = W[1] - 1.1 * e + i * 0.85 * e
            box(m, mn, s, po[0] - 0.4 * e - 1.0 * e, y, W[2] - 3.4 * e, 2.6 * e, 0.7 * e, 0.8 * e, 'g_doigt')
            box(m, mn, s, po[0] - 1.6 * e, y - 0.1, W[2] - 3.5 * e, 1.1 * e, 0.95 * e, 1.2 * e, 'g_doigt')
        m.mirror_group(None)
        m.bone('arme' if s < 0 else 'arme_g', mn, [W[0], W[1], W[2] - 2.1 * e])
    return dict(k=k, H=H, V=V, yt=yt, ax=ax, av=av, e=e, arme=[-po[0], po[1], po[2] - 2.1 * e], arme_g=[po[0], po[1], po[2] - 2.1 * e], epaule=ep, coude=co, poignet=po)


# ====================================================================== tete
def tete(m, genre, d):
    """Tete large et plate posee sur les epaules.  y0 = bas de la machoire haute (ligne de la bouche)."""
    k, yt = d['k'], d['yt']
    G = {'crapaud': 1.08, 'reine': 1.0, 'dendrobate': 0.92}.get(genre, 1.0) * (0.55 + 0.45 * k)
    y0, z0 = yt + 1.6, 1.6
    m.bone('tete', 'torse', [0, yt - 0.2, 0.4])
    h = 'tete'
    lg = {'dendrobate': 1.12, 'crapaud': 0.95}.get(genre, 1.0) * G        # longueur du museau
    m.cube(h, [-3.6 * G, yt - 1.6, -3.2 * G], [7.2 * G, 3.4, 5.4 * G], 'g_peau')                       # nuque et gorge
    m.cube(h, [-4.9 * G, y0, z0 - 7.4 * lg], [9.8 * G, 3.6 * G, 7.6 * lg], 'g_peau')
    m.cube(h, [-4.2 * G, y0, z0 - 9.6 * lg], [8.4 * G, 3.0 * G, 2.6 * lg], 'g_peau')
    m.cube(h, [-2.9 * G, y0 + 0.1, z0 - 11.0 * lg], [5.8 * G, 2.2 * G, 1.8 * lg], 'g_peau')
    m.cube(h, [-3.3 * G, y0 + 3.0 * G, z0 - 8.0 * lg], [6.6 * G, 1.1 * G, 7.4 * lg], 'g_dos')
    m.cube(h, [-4.6 * G, y0 - 0.35, z0 - 9.0 * lg], [9.2 * G, 0.5, 8.6 * lg], 'g_bouche')
    m.bone('machoire', h, [0, y0 - 0.2, z0 - 0.6])
    j = 'machoire'
    m.cube(j, [-4.8 * G, y0 - 2.2, z0 - 7.6 * lg], [9.6 * G, 1.9, 7.4 * lg], 'g_ventre')
    m.cube(j, [-4.1 * G, y0 - 2.0, z0 - 9.7 * lg], [8.2 * G, 1.7, 2.6 * lg], 'g_ventre')
    m.cube(j, [-2.7 * G, y0 - 1.8, z0 - 10.8 * lg], [5.4 * G, 1.4, 1.6 * lg], 'g_ventre')
    m.bone('langue', j, [0, y0 - 0.3, z0 - 9.0 * lg])
    m.cube('langue', [-1.2 * G, y0 - 0.42, z0 - 9.6 * lg], [2.4 * G, 0.4, 6.0 * lg], 'g_langue')
    m.bone('gorge', h, [0, y0 - 2.0, z0 - 5.4 * lg])
    if genre == 'crapaud':
        m.cube('gorge', [-3.9 * G, y0 - 4.6 * G, z0 - 9.4 * lg], [7.8 * G, 3.4 * G, 6.4 * lg], 'g_gorge')
        m.cube('gorge', [-2.9 * G, y0 - 5.4 * G, z0 - 9.9 * lg], [5.8 * G, 3.2 * G, 5.0 * lg], 'g_gorge')
    else:
        m.cube('gorge', [-2.9 * G, y0 - 3.2 * G, z0 - 8.2 * lg], [5.8 * G, 1.8 * G, 5.0 * lg], 'g_ventre')
    # yeux en tourelles, tournes vers l'avant et le cote, pupille couchee
    ey = {'rainette': 5.2, 'reine': 4.8, 'dendrobate': 4.0, 'crapaud': 4.2}[genre] * G
    ex, yy, ez = 3.7 * G, y0 + 2.4 * G, z0 - 7.2 * lg
    for s in (1, -1):
        m.mirror_group('oeil')
        c = P(s, ex, yy + ey / 2, ez + ey / 2)
        kw = dict(pivot=c, rotation=[-6, s * -24, s * -10])
        x = ex - ey / 2
        box(m, h, s, x - 0.25, yy - 0.5, ez + 0.5, ey + 0.4, ey + 0.4, ey + 0.4, 'g_peau', **kw)
        box(m, h, s, x + 0.2, yy + 0.2, ez, ey - 0.4, ey - 0.6, 0.7, 'g_oeil', **kw)                   # vers l'avant
        box(m, h, s, x + ey - 0.2, yy + 0.2, ez + 0.75, 0.6, ey - 0.6, ey - 0.6, 'g_oeil', **kw)        # vers le cote
        box(m, h, s, x - 0.3, yy + ey - 0.45, ez - 0.3, ey + 0.8, 0.7, ey + 0.6, 'g_dos', **kw)          # paupiere
        box(m, h, s, x - 0.2, yy - 0.55, ez - 0.3, ey + 0.6, 0.9, ey + 0.5, 'g_peau', **kw)
        n = 'paupiere_' + cote(s)                                     # voile cache dans l'orbite : il glisse devant l'oeil pour cligner
        m.bone(n, h, c)
        box(m, n, s, x + 0.3, yy + 0.1, ez + 0.9, ey - 0.6, ey - 0.5, 0.5, 'g_dos', **kw)
        box(m, n, s, x + ey - 0.8, yy + 0.1, ez + 1.0, 0.5, ey - 0.5, ey - 1.0, 'g_dos', **kw)
        # narine, bande de l'oeil a l'epaule
        box(m, h, s, 1.0 * G, y0 + 1.5 * G, z0 - 11.15 * lg, 0.7, 0.55, 0.4, 'g_noir')
        if genre != 'crapaud':
            box(m, h, s, 4.85 * G, y0 + 0.6, z0 - 4.0 * lg, 0.25, 1.9 * G, 4.0 * lg, 'g_masque')
        box(m, h, s, 3.9 * G, y0 + 0.7, z0 - 0.4, 1.0 * G, 2.0 * G, 0.9, 'g_dos')                            # tympan
        if genre == 'crapaud':                                        # glandes a venin, cornes de paupiere, verrues
            seg(m, h, P(s, 3.9 * G, y0 + 3.6 * G, z0 - 1.8), P(s, 5.0 * G, y0 + 1.2 * G, z0 + 3.0), 2.6 * G, 2.4 * G, 'g_dos')
            m.horn(h, P(s, ex + 0.4, yy + ey, ez + 1.4), [s * 0.45, 1, 0.45], 4.4 * G, 2.2 * G, 'g_dos', bend=(0, 0, 0.12), parts=3)
            m.horn(h, P(s, ex + 1.6, yy + ey * 0.8, ez + 3.6), [s * 0.8, 0.7, 0.7], 2.6 * G, 1.5 * G, 'g_dos', parts=2)
            for x_, y_, z_ in ((4.9, 2.2, -5.6), (4.9, 1.4, -3.4), (4.0, 2.0, -8.6), (2.2, 2.6, -9.4)):
                box(m, h, s, x_ * G - 0.5, y0 + y_ * G, z0 + z_ * lg, 1.1, 1.1, 1.1, 'g_dos')
        m.mirror_group(None)
    return dict(G=G, lg=lg, y0=y0, z0=z0, ey=ey, ex=ex, yo=yy, ez=ez, haut=y0 + 4.1 * G)


# ====================================================================== pieces communes
def ceinture(m, d, long_=6.0, larg=3.8, mat='g_tissu', boucle='g_bronze'):
    k, H, V = d['k'], d['H'], d['V']
    b = 'bassin'
    w = 6.6 * k * (0.55 + 0.45 * V)
    seg(m, b, [0, H + 1.4, 3.0], [0, H + 3.2, 2.4], w + 0.5, 6.4 * V, 'g_corde', 0)
    m.cube(b, [-1.7, H + 0.8, d['av'] - 0.4], [3.4, 3.0, 1.0], boucle)
    m.cube(b, [-0.7, H + 1.6, d['av'] - 0.8], [1.4, 1.4, 0.6], 'g_perle', pivot=[0, H + 2.3, d['av']], rotation=[0, 0, 45])
    lame(m, b, [0, H + 1.8, d['av'] + 0.1], larg * k, long_, 0.4, mat, rot=(180 + 6, 0, 0))
    lame(m, b, [0, H + 1.6, 3.0 + 3.0 * V], larg * k, long_ * 0.85, 0.4, mat, rot=(180 - 14, 0, 0))


def bandes(m, d, mat='g_corde', jambes=True):
    """Liens aux avant-bras et aux tibias."""
    for s in (1, -1):
        C, W = P(s, *d['coude']), P(s, *d['poignet'])
        for u in (0.45, 0.72):
            q = [C[i] + (W[i] - C[i]) * u for i in range(3)]
            m.segment('avbras_' + cote(s), q, [W[i] - C[i] for i in range(3)], 1.0, 3.0 * d['e'], 3.1 * d['e'], mat)
        if jambes:
            g, c = m.by_name['tibia_' + cote(s)].pivot, m.by_name['pied_' + cote(s)].pivot
            q = [g[i] + (c[i] - g[i]) * 0.62 for i in range(3)]
            w = 3.6 * min(1.25, 0.6 + 0.4 * d['V']) * d['k']
            m.segment('tibia_' + cote(s), q, [c[i] - g[i] for i in range(3)], 1.8, w, w + 0.3, mat)


def luciole(m, b, p, e=1.0, fil=2.0):
    """Lanterne-bulle a luciole pendue a un fil."""
    x, y, z = p
    m.cube(b, [x - 0.15, y - fil, z - 0.15], [0.3, fil, 0.3], 'g_corde')
    y -= fil
    m.cube(b, [x - 0.9 * e, y - 0.6 * e, z - 0.9 * e], [1.8 * e, 0.7 * e, 1.8 * e], 'g_bronze')
    m.cube(b, [x - 0.7 * e, y - 2.5 * e, z - 0.7 * e], [1.4 * e, 2.0 * e, 1.4 * e], 'g_lueur')
    m.cube(b, [x - 0.9 * e, y - 2.9 * e, z - 0.9 * e], [1.8 * e, 0.5 * e, 1.8 * e], 'g_bronze')


def coquille(m, b, p, D, ep, rot=(0, 0, 0)):
    """Coquille d'escargot : spirale de blocs dans le plan y-z, faces laterales en spire.  p = centre."""
    x, y, z = p
    kw = dict(pivot=list(p), rotation=list(rot))
    for i, (r, w, a0) in enumerate(((1.0, 1.0, 0), (0.62, 1.28, 0.4))):
        n = 8 if i == 0 else 6
        R = D / 2 * r
        for j in range(n):                                            # couronne octogonale
            a = 2 * math.pi * j / n + a0
            rr = R * (0.80 - 0.02 * j)
            cy, cz = y + math.sin(a) * rr, z + math.cos(a) * rr
            L = 2 * R * math.tan(math.pi / n) * 1.02
            if not any(rot):
                m.cube(b, [x - ep * w / 2, cy - R * 0.22, cz - L / 2], [ep * w, R * 0.44, L], 'g_coquille' if (i + j) % 2 else 'g_coquille2',
                       pivot=[x, cy, cz], rotation=[90 - math.degrees(a), 0, 0])
    r = D * 0.40
    for s in (1, -1):
        m.cube(b, [x + s * ep * 0.50 - (0 if s < 0 else 0.0), y - r, z - r], [0, 2 * r, 2 * r], 'g_spire', faces=['east' if s > 0 else 'west'])
        m.cube(b, [x + s * ep * 0.66, y - r * 0.62, z - r * 0.62], [0, 1.24 * r, 1.24 * r], 'g_spire', faces=['east' if s > 0 else 'west'])
    m.cube(b, [x - ep * 0.46, y - r * 0.8, z - r * 0.8], [ep * 0.92, 1.6 * r, 1.6 * r], 'g_coquille')
    m.cube(b, [x - ep * 0.62, y - r * 0.4, z - r * 0.4], [ep * 1.24, 0.8 * r, 0.8 * r], 'g_coquille2')


def angles(q):
    """Matrice Rz*Ry*Rx -> angles (degres)."""
    ry = math.asin(max(-1, min(1, -q[2][0])))
    return [math.degrees(math.atan2(q[2][1], q[2][2])), math.degrees(ry), math.degrees(math.atan2(q[1][0], q[0][0]))]


def champignon(m, b, p, D, mat='g_champi', pied=2.0, tilt=(0, 0, 0)):
    """Champignon : chapeau en trois etages et lamelles."""
    x, y, z = p
    kw = dict(pivot=[x, y, z], rotation=list(tilt))
    m.cube(b, [x - D * 0.13, y, z - D * 0.13], [D * 0.26, pied + 0.4, D * 0.26], 'g_pied', **kw)
    y1 = y + pied
    m.cube(b, [x - D * 0.40, y1 - D * 0.03, z - D * 0.40], [D * 0.8, D * 0.05, D * 0.8], 'g_lamelle', **kw)
    for w, hy, hh in ((1.0, 0.0, 0.10), (0.88, 0.08, 0.10), (0.66, 0.16, 0.10), (0.38, 0.24, 0.08)):       # etages octogonaux
        for i in range(4):
            c = w * 0.4142
            q = rot_matrix(*tilt)
            q = matmul(q, rot_matrix(0, 45 * i, 0))
            m.cube(b, [x - D * w / 2, y1 + D * hy - 0.01 * i, z - D * c / 2], [D * w, D * hh, D * c], mat, pivot=[x, y, z], rotation=angles(q))


# ====================================================================== les classes
def kit_sauteur(m, d, t):
    """Saute-Joncs : chapeau de nenuphar, cape de roseaux, harpon de peche a corde, panier dans le dos."""
    k, H = d['k'], d['H']
    ceinture(m, d, 5.0, 3.0, 'g_soie', 'g_jonc')
    bandes(m, d)
    h = 'tete'
    # chapeau : grande feuille ronde, bords releves, fleur et luciole au bout d'une tige
    c = [0, t['yo'] + t['ey'] + 0.7, t['z0'] - 1.4]
    feuille_ronde(m, h, c, 17.0, rot=(16, 0, 5))
    feuille_ronde(m, h, [c[0], c[1] + 0.9, c[2] + 0.4], 10.5, rot=(14, 140, -3))
    m.cube(h, [-2.8, t['haut'] - 0.3, c[2] - 2.0], [5.6, c[1] - t['haut'] + 0.4, 4.6], 'g_jonc')
    fleur(m, h, [2.0, c[1] + 1.2, c[2] + 0.6], 7, 2.2, 3.6, ['g_petale', 'g_petale2'], 42)
    m.polyline(h, [[-1.6, c[1] + 0.8, c[2] + 1], [-2.6, c[1] + 5.4, c[2] - 1.4], [-3.2, c[1] + 6.8, c[2] - 6.4], [-3.2, c[1] + 5.6, c[2] - 8.8]], 0.5, 0.5, 'g_feuille')
    luciole(m, h, [-3.2, c[1] + 5.6, c[2] - 8.9], 1.0, 1.2)
    # cape de roseaux
    for r in range(3):
        for i in range(8):
            x = (i - 3.5) * (1.15 + r * 0.12)
            petale(m, 'torse', [x, d['yt'] + 0.4 - r * 3.0, 3.4 + r * 0.9], 1.9, 6.6, 'g_feuille', (180 - 24, 0, x * 3.4 + (i % 3 - 1) * 5))
    seg(m, 'torse', P(1, -3.2, d['yt'] - 0.6, -2.6), P(1, 3.4, H + 2.6, d['av'] - 0.3), 1.1, 0.5, 'g_corde')
    # panier de peche, poissons qui depassent
    y, z = H + 4.6, 7.4
    m.cube('torse', [-2.8, y - 2.6, z - 1.6], [5.6, 6.2, 4.2], 'g_jonc')
    m.cube('torse', [-3.1, y + 3.0, z - 1.9], [6.2, 0.9, 4.8], 'g_corde')
    for x, a in ((-1.4, 14), (1.0, -10)):
        m.cube('torse', [x - 0.6, y + 3.2, z - 0.4], [1.2, 3.4, 2.0], 'g_nacre', pivot=[x, y + 3, z], rotation=[0, 0, a])
        petale(m, 'torse', [x - math.sin(math.radians(a)) * 3.2, y + 6.2, z + 0.6], 2.6, 2.4, 'g_petale3', (0, 90, a))
    for i in range(3):                                                # massettes
        m.segment('torse', [1.6 - i * 1.6, y + 2, z + 1.8], [0.12 - i * 0.16, 1, 0.25], 8.5 + i, 0.4, 0.4, 'g_feuille')
        m.segment('torse', [1.6 - i * 1.6 + (0.12 - i * 0.16) * (6 + i), y + 8 + i * 0.9, z + 3.3 + i * 0.2], [0.12 - i * 0.16, 1, 0.25], 3.0, 1.1, 1.1, 'g_massette')
    # harpon
    x, y, z = d['arme']
    a = 'arme'
    m.cube(a, [x - 0.4, y - 9.5, z - 0.4], [0.8, 27.0, 0.8], 'g_bois')
    for yy in (y - 2.6, y + 3.2, y + 13.6):
        m.cube(a, [x - 0.65, yy, z - 0.65], [1.3, 1.6, 1.3], 'g_corde')
    m.horn(a, [x, y + 16.4, z], [0, 1, 0], 6.4, 1.3, 'g_os', parts=3)
    for s in (1, -1):
        m.horn(a, [x, y + 15.6, z + s * 0.4], [0, 1, s * 0.6], 4.0, 0.9, 'g_os', bend=(0, 0, -s * 0.22), parts=3)
        m.horn(a, [x, y + 20.6, z], [0, -0.9, s * 0.7], 1.9, 0.7, 'g_os', parts=2)
    m.polyline(a, [[x, y + 13.6, z + 0.6], [x - 0.5, y + 8, z + 2.4], [x - 0.6, y + 2.0, z + 2.6], [x, y - 2, z + 1.0]], 0.35, 0.35, 'g_corde')
    m.horn(a, [x, y + 12.8, z + 0.5], [0.2, -1, 0.3], 2.4, 0.9, 'g_mousse', parts=1)


def kit_lame(m, d, t):
    """Lame-Venin : capuche et foulard de soie, deux serpes de nacre qui gouttent de venin, dards de lotus."""
    k, H, yt = d['k'], d['H'], d['yt']
    ceinture(m, d, 7.0, 3.0, 'g_tissu')
    bandes(m, d, 'g_soie')
    # foulard autour du cou et de la bouche, longs pans au vent
    G, lg = t['G'], t['lg']
    m.cube('tete', [-4.3 * G, yt - 1.7, t['z0'] - 6.6], [8.6 * G, 1.9, 8.0], 'g_soie')
    m.cube('torse', [-3.9 * k, yt - 2.6, -3.7], [7.8 * k, 1.9, 7.2], 'g_soie')
    for i, (x, L, ay) in enumerate(((1.6, 11.0, 22), (-1.2, 13.6, -8))):
        n = ('foulard', 'foulard2')[i]
        m.bone(n, 'torse', [x, yt - 0.8, 3.2])
        p = [x, yt - 0.8, 3.2]
        s_roll = (24, 32, 40)
        for j in range(3):
            _, p = m.segment(n, p, [math.sin(math.radians(ay)) * (1 + j * 0.4), (-0.42, 0.02, -0.2)[j], 1], L / 2.6, 3.4 - j * 0.3, 0.35, 'g_soie', roll=s_roll[j])
    # bandeau frontal a croissant
    m.cube('tete', [-4.4 * G, t['y0'] + 3.1 * G, t['z0'] - 8.8 * lg], [8.8 * G, 1.4, 1.2], 'g_soie', pivot=[0, t['y0'] + 3.4 * G, t['z0'] - 8 * lg], rotation=[-14, 0, 0])
    m.cube('tete', [-1.3, t['y0'] + 3.3 * G, t['z0'] - 9.5 * lg], [2.6, 2.6, 0], 'g_croissant', faces=['north'])
    # capuche relevee dans le dos, plastron de cuir, baudrier de boutons de lotus
    lame(m, 'torse', [0, yt - 0.6, 2.6], 7.4 * k, 9.6, 0.5, 'g_tissu', rot=(180 - 22, 0, 0))
    m.cube('torse', [-3.0 * k, H + 5.2, d['av'] - 0.9], [6.0 * k, 4.2, 1.0], 'g_cuir')
    seg(m, 'torse', [-3.0, yt - 1.4, d['av'] - 0.9], [3.2, H + 3.2, d['av'] - 1.1], 1.3, 0.5, 'g_cuir')
    for i in range(4):
        p = [-2.2 + i * 1.5, yt - 2.6 - i * 1.7, d['av'] - 1.4]
        m.horn('torse', p, [0.35, 1, -0.1], 2.0, 0.9, 'g_petale3', parts=1)
        m.cube('torse', [p[0] - 0.5, p[1] - 0.8, p[2] - 0.5], [1.0, 1.0, 1.0], 'g_poison')
    for s in (1, -1):                                                 # epaulieres de nacre
        m.mirror_group('epl')
        E_ = P(s, *d['epaule'])
        for i in range(2):
            m.cube('bras_' + cote(s), [E_[0] - 2.3, E_[1] + 1.2 - i * 1.5, E_[2] - 2.2], [4.6, 1.3, 4.4], 'g_nacre', pivot=E_, rotation=[0, 0, s * (-24 - i * 16)])
        m.mirror_group(None)
        # serpe : manche dans le poing, lame courbe vers l'avant
        n = 'arme' if s < 0 else 'arme_g'
        x, y, z = d[n]
        m.segment(n, [x, y - 2.6, z + 0.9], [0, 1, -0.35], 6.2, 0.9, 0.9, 'g_cuir')
        m.cube(n, [x - 0.8, y - 3.4, z + 0.5], [1.6, 1.3, 1.6], 'g_bronze')
        q, a = [x, y + 3.2, z - 1.2], 78
        for j in range(6):
            dd = [0, math.sin(math.radians(a)), -math.cos(math.radians(a))]
            w = (2.0, 2.4, 2.4, 2.1, 1.6, 1.0)[j]
            _, q = m.segment(n, q, dd, 2.5, 0.55, w, 'g_lame')
            nn = [0, -dd[2], dd[1]]
            mil = [q[i] - dd[i] * 1.3 - nn[i] * w * 0.5 for i in range(3)]
            m.segment(n, [mil[i] - dd[i] * 1.2 for i in range(3)], dd, 2.4, 0.3, 0.55, 'g_poison')
            a -= 25
        m.cube(n, [q[0] - 0.4, q[1] - 2.4, q[2] - 0.2], [0.8, 0.8, 0.8], 'g_poison')
        m.cube(n, [x - 0.9, y + 2.4, z - 1.9], [1.8, 1.3, 2.6], 'g_bronze', pivot=[x, y + 3, z - 0.6], rotation=[18, 0, 0])


def aile_cape(m, b, p, d, L, larg, s, avant=1):
    c, _ = m.segment(b, p, d, L, larg, 0.0, 'g_aile', faces=['up', 'down'], roll=s * 0)
    c.sens, c.avant = 1, avant
    return c


def kit_chevalier(m, d, t):
    """Chevalier-Libellule : heaume aux yeux de libellule, quatre ailes en cape, cuirasse de bronze, lance et ecu de nacre."""
    k, H, yt, G, lg = d['k'], d['H'], d['yt'], t['G'], t['lg']
    ceinture(m, d, 7.0, 3.6)
    for i in range(3):                                                # tassettes de bronze
        for s in (1, -1):
            lame(m, 'bassin', P(s, 3.7 * k, H + 2.6 - i * 1.6, 1.2), 4.4 - i * 0.5, 2.6, 0.6, 'g_bronze', rot=(180, 90, s * (-34 + i * 6)))
    # cuirasse segmentee comme un abdomen
    m.cube('torse', [-3.9 * k, H + 6.2, d['av'] - 1.0], [7.8 * k, 4.6, 7.6], 'g_bronze')
    m.cube('torse', [-3.4 * k, H + 4.4, d['av'] - 0.7], [6.8 * k, 2.2, 6.8], 'g_chitine')
    m.cube('torse', [-3.2 * k, H + 2.8, d['av'] - 0.4], [6.4 * k, 1.9, 6.8], 'g_bronze')
    m.cube('torse', [-1.5, H + 7.0, d['av'] - 1.7], [3.0, 3.0, 0.9], 'g_nacre', pivot=[0, H + 8.5, d['av'] - 1.2], rotation=[0, 0, 45])
    m.cube('torse', [-0.8, H + 7.7, d['av'] - 2.1], [1.6, 1.6, 0.6], 'g_luciole', pivot=[0, H + 8.5, d['av'] - 1.2], rotation=[0, 0, 45])
    for s in (1, -1):
        m.mirror_group('che')
        E_ = P(s, *d['epaule'])
        for i in range(3):
            m.cube('bras_' + cote(s), [E_[0] - 2.7 + i * 0.2, E_[1] + 1.3 - i * 1.6, E_[2] - 2.7 + i * 0.2], [5.4 - i * 0.4, 1.5, 5.4 - i * 0.4],
                   'g_chitine' if i == 1 else 'g_bronze', pivot=E_, rotation=[0, 0, s * (-20 - i * 13)])
        m.horn('bras_' + cote(s), [E_[0] + s * 1.8, E_[1] + 2.0, E_[2]], [s * 0.8, 0.9, 0.2], 3.4, 1.4, 'g_bronze', parts=3)
        C, W = P(s, *d['coude']), P(s, *d['poignet'])
        m.segment('avbras_' + cote(s), [C[i] + (W[i] - C[i]) * 0.3 for i in range(3)], [W[i] - C[i] for i in range(3)], 3.6, 3.3, 3.4, 'g_bronze')
        g, c = m.by_name['tibia_' + cote(s)].pivot, m.by_name['pied_' + cote(s)].pivot
        m.segment('tibia_' + cote(s), [g[i] + (c[i] - g[i]) * 0.12 for i in range(3)], [c[i] - g[i] for i in range(3)], 6.4, 3.8, 4.4, 'g_bronze')
        m.horn('tibia_' + cote(s), [g[0], g[1] + 0.6, g[2] - 1.0], [s * 0.2, 0.7, -0.6], 2.8, 1.8, 'g_bronze', parts=2)
        # heaume : gros yeux composes par-dessus les siens, jugulaires
        kw = dict(pivot=P(s, 3.0 * G, t['haut'], t['z0'] - 2.6), rotation=[-8, s * -20, s * -20])
        box(m, 'tete', s, 0.9 * G, t['haut'] - 0.2, t['z0'] - 5.4 * lg, 4.6 * G, 4.0 * G, 5.4 * lg, 'g_facette', **kw)
        box(m, 'tete', s, 0.5 * G, t['haut'] - 0.7, t['z0'] - 5.8 * lg, 5.4 * G, 1.1, 6.2 * lg, 'g_bronze', **kw)
        m.horn('tete', P(s, 1.2, t['haut'] + 0.6, t['z0'] - 7.4 * lg), [s * 0.45, 0.8, -0.8], 6.4, 0.7, 'g_cuivre', bend=(0, 0.12, 0.10), parts=4)
        m.mirror_group(None)
        # quatre ailes en cape, repliees vers l'arriere et le bas
        for i, (dy, dx, L, w) in enumerate(((-0.75, 0.52, 21, 6.4), (-1.35, 0.30, 17, 6.8))):
            n = 'aile_cape%d_%s' % (i + 1, cote(s))
            p = P(s, 1.6, yt - 1.0 - i * 1.4, 3.6)
            m.bone(n, 'torse', p)
            c, _ = m.segment(n, p, [s * dx, dy, 0.8], L, w, 0, 'g_aile', roll=s * -58, faces=['up', 'down'])
            c.avant = s
    m.cube('tete', [-1.1, t['haut'] - 0.5, t['z0'] - 8.0 * lg], [2.2, 2.4, 7.0 * lg], 'g_chitine')
    m.cube('tete', [-2.9 * G, t['y0'] + 3.0 * G, t['z0'] - 9.6 * lg], [5.8 * G, 1.3, 3.0], 'g_bronze', pivot=[0, t['y0'] + 3.0 * G, t['z0'] - 8 * lg], rotation=[-14, 0, 0])
    for i in range(4):                                                # crete
        lame(m, 'tete', [0, t['haut'] + 1.6, t['z0'] - 6.0 + i * 2.0], 1.0, 3.4 - i * 0.3, 2.0, 'g_cuivre', rot=(26 + i * 8, 0, 0))
    m.cube('torse', [-1.6, yt - 4.4, 2.6], [3.2, 4.2, 1.8], 'g_bronze')
    # lance-dard
    x, y, z = d['arme']
    a = 'arme'
    m.cube(a, [x - 0.5, y - 11, z - 0.5], [1.0, 30.0, 1.0], 'g_bois')
    m.cube(a, [x - 1.6, y + 3.0, z - 1.6], [3.2, 1.0, 3.2], 'g_bronze')
    m.cube(a, [x - 1.1, y + 4.0, z - 1.1], [2.2, 2.4, 2.2], 'g_cuivre')
    for i in range(3):
        m.cube(a, [x - 0.8, y - 9 + i * 1.6, z - 0.8], [1.6, 0.9, 1.6], 'g_bronze')
    m.cube(a, [x - 1.2, y + 17.4, z - 1.2], [2.4, 2.2, 2.4], 'g_bronze', pivot=[x, y + 18, z], rotation=[0, 45, 0])
    m.cube(a, [x - 0.4, y + 19.0, z - 1.5], [0.8, 7.2, 3.0], 'g_lame')
    m.cube(a, [x - 0.4, y + 25.2, z - 1.06], [0.8, 2.12, 2.12], 'g_lame', pivot=[x, y + 26.2, z], rotation=[45, 0, 0])
    for s in (1, -1):
        m.horn(a, [x, y + 19.2, z + s * 1.4], [0, 0.5, s], 3.4, 1.1, 'g_lame', bend=(0, 0.3, -s * 0.1), parts=3)
    m.cube(a, [x - 0.7, y + 20.6, z - 0.7], [1.4, 1.4, 1.4], 'g_luciole', pivot=[x, y + 21.3, z], rotation=[45, 0, 0])
    lame(m, a, [x, y + 17.0, z + 0.7], 3.2, 8.0, 0.3, 'g_tissu', rot=(180 - 10, 90, 0))
    # ecu : grande coquille Saint-Jacques en eventail
    x, y, z = d['arme_g']
    c = [x + 1.6, y - 3.0, z - 1.6]
    for i in range(7):
        a_ = (i - 3) * 25
        lame(m, 'arme_g', [c[0], c[1], c[2] + abs(i - 3) * 0.32], 3.9, 11.6 - abs(i - 3) * 0.9, 0.9, 'g_nacre', rot=(-4, 0, a_))
        lame(m, 'arme_g', [c[0], c[1], c[2] - 0.45 + abs(i - 3) * 0.32], 0.8, 10.6 - abs(i - 3) * 0.9, 0.5, 'g_bronze', rot=(-4, 0, a_))
    m.cube('arme_g', [c[0] - 3.0, c[1] - 1.6, c[2] - 0.9], [6.0, 2.4, 1.8], 'g_bronze')
    m.cube('arme_g', [c[0] - 1.1, c[1] - 1.1, c[2] - 1.5], [2.2, 2.2, 1.0], 'g_luciole', pivot=[c[0], c[1], c[2]], rotation=[0, 0, 45])


def kit_rempart(m, d, t):
    """Rempart : crapaud colossal, immense coquille d'escargot sur le dos, bouclier-nenuphar cuirasse, ancre de guerre."""
    k, H, V, yt = d['k'], d['H'], d['V'], d['yt']
    ceinture(m, d, 6.6, 3.6, 'g_tissu')
    bandes(m, d, 'g_bronze')
    m.bone('coquille', 'torse', [0, H + 8, 5])
    coquille(m, 'coquille', [0, H + 10.0, 10.2], 21.0, 10.0)
    for i, (x, y, z, D) in enumerate(((2.6, 19.4, 8.2, 5.4), (-1.6, 20.0, 11.4, 4.2), (4.4, 14.6, 17.2, 3.6))):       # petits champignons
        champignon(m, 'coquille', [x, H + y, z], D, 'g_champi', 2.0, (0, 0, -x * 5))
    for s in (1, -1):                                                 # sangles et epaulieres de coquillage
        seg(m, 'torse', P(s, 3.8 * k, yt - 0.2, 3), P(s, 3.4 * k, yt - 0.6, d['av'] - 0.6), 1.7, 1.0, 'g_cuir')
        seg(m, 'torse', P(s, 3.4 * k, yt - 0.4, d['av'] - 0.8), P(s, 1.6 * k, H + 3.4, d['av'] - 0.9), 1.7, 0.8, 'g_cuir')
        E_ = P(s, *d['epaule'])
        m.mirror_group('epr')
        for i in range(5):
            m.segment('bras_' + cote(s), [E_[0] - s * 0.4, E_[1] + 2.0, E_[2]], [s * 1.0, -0.30, (i - 2) * 0.42], 6.0 - abs(i - 2) * 0.5, 2.5, 1.2, 'g_nacre')
        m.cube('bras_' + cote(s), [E_[0] - 1.8, E_[1] + 1.2, E_[2] - 1.8], [3.6, 2.0, 3.6], 'g_bronze')
        for i in (-1, 1):
            m.horn('bras_' + cote(s), [E_[0] + s * 2.6, E_[1] + 2.0, E_[2] + i * 1.8], [s * 0.7, 1, i * 0.3], 3.2, 1.5, 'g_os', parts=3)
        m.mirror_group(None)
    m.cube('torse', [-2.0, H + 6.2, d['av'] - 1.9], [4.0, 4.0, 1.2], 'g_bronze', pivot=[0, H + 8.2, d['av'] - 1], rotation=[0, 0, 45])
    m.cube('torse', [-1.0, H + 7.2, d['av'] - 2.5], [2.0, 2.0, 0.9], 'g_lueur', pivot=[0, H + 8.2, d['av'] - 1], rotation=[0, 0, 45])
    # calotte de bronze a cimier de massettes
    G, lg = t['G'], t['lg']
    m.cube('tete', [-2.4 * G, t['haut'] - 0.3, t['z0'] - 8.2 * lg], [4.8 * G, 1.2, 8.6 * lg], 'g_bronze')
    m.cube('tete', [-0.9, t['haut'] + 0.7, t['z0'] - 8.6 * lg], [1.8, 1.2, 8.8 * lg], 'g_cuivre')
    m.cube('tete', [-1.5 * G, t['y0'] + 1.2 * G, t['z0'] - 11.7 * lg], [3.0 * G, 2.6 * G, 0.9], 'g_bronze')                    # nasal
    # ancre
    x, y, z = d['arme']
    a = 'arme'
    m.cube(a, [x - 0.8, y - 8.5, z - 0.8], [1.6, 24.0, 1.6], 'g_bois')
    for yy in (y - 2, y + 2.4):
        m.cube(a, [x - 1.0, yy, z - 1.0], [2.0, 2.0, 2.0], 'g_corde')
    yb = y + 15.4
    m.cube(a, [x - 1.6, yb - 2.2, z - 1.6], [3.2, 4.6, 3.2], 'g_bronze')
    for s in (1, -1):
        q, dd = [x, yb, z + s * 1.0], [0, 0.35, s]
        for j in range(4):
            _, q = m.segment(a, q, dd, 3.0, 2.3 - j * 0.25, 2.6 - j * 0.3, 'g_bronze')
            dd = [0, dd[1] - 0.52, dd[2] * 0.80]
        m.segment(a, [q[0], q[1] + 1.6, q[2] - s * 0.6], [0, -1, s * 0.35], 4.0, 0.9, 4.4, 'g_lame')
        m.horn(a, [q[0], q[1] + 0.6, q[2]], [0, -1, s * 0.12], 4.4, 1.7, 'g_lame', parts=3)
        m.horn(a, [x + s * 1.2, yb, z], [s, 0.2, 0], 3.0, 1.7, 'g_bronze', parts=2)
    m.horn(a, [x, yb + 2.2, z], [0, 1, 0], 4.8, 2.2, 'g_lame', parts=3)
    for i in range(5):                                                # chaine et algues
        m.cube(a, [x - 0.9 + (i % 2) * 0.3, y - 8.0 - i * 0.2, z + 0.8 + i * 1.2], [1.2, 0.8, 1.4], 'g_bronze')
    for s in (1, -1):
        petale(m, a, [x + s * 1.2, yb - 2.0, z], 2.4, 7.0, 'g_feuille', (180, 40 * s, s * 7))
    # bouclier : feuille de nenuphar geante cerclee de bronze
    x, y, z = d['arme_g']
    c = [x + 1.0, y + 0.6, z - 1.5]
    g = 'arme_g'
    for w, hh, dz in ((16.4, 7.0, 0), (12.6, 12.6, 0.05), (7.0, 16.4, 0.1)):
        m.cube(g, [c[0] - w / 2, c[1] - hh / 2, c[2] + dz], [w, hh, 1.0], 'g_bois')
    m.cube(g, [c[0] - 8.2, c[1] - 8.2, c[2] - 0.35], [16.4, 16.4, 0], 'g_nenu', faces=['north'])
    for i in range(12):
        an = i * 30
        m.cube(g, [c[0] - 2.3, c[1] + 7.5, c[2] - 0.5], [4.6, 1.4, 1.7], 'g_bronze', pivot=c, rotation=[0, 0, an])
        if i % 2 == 0:
            m.cube(g, [c[0] - 0.6, c[1] + 7.6, c[2] - 1.0], [1.2, 1.2, 1.0], 'g_cuivre', pivot=c, rotation=[0, 0, an])
    corolle(m, g, [c[0], c[1], c[2] - 0.7], 9, 0, 320, 0.8, 2.6, 4.0, ['g_petale2', 'g_petale'], tilt=16)
    m.cube(g, [c[0] - 1.1, c[1] - 1.1, c[2] - 2.0], [2.2, 2.2, 1.4], 'g_lueur', pivot=c, rotation=[0, 0, 45])


def kit_chamane(m, d, t):
    """Chamane des Brumes : grand champignon en chapeau, gorge-lanterne, robe a lunes, baton-croissant a lucioles, chaudron."""
    k, H, V, yt = d['k'], d['H'], d['V'], d['yt']
    G, lg = t['G'], t['lg']
    ceinture(m, d, 7.4, 4.4)
    for s in (1, -1):
        lame(m, 'bassin', P(s, 3.6 * k, H + 2.4, 3.2), 5.6, 6.4, 0.4, 'g_tissu', rot=(180, 90, s * -26))
    bandes(m, d, 'g_corde', False)
    # chapeau : champignon geant penche, petits champignons, lucioles pendues au bord
    c = [0, t['haut'] - 1.4, t['z0'] - 2.2]
    champignon(m, 'tete', c, 19.0, 'g_champi2', 2.6, (6, 0, 7))
    champignon(m, 'tete', [3.4, c[1] + 6.6, c[2] + 1.0], 5.6, 'g_champi2', 2.6, (0, 0, -16))
    champignon(m, 'tete', [-3.8, c[1] + 8.0, c[2] + 2.0], 4.2, 'g_champi', 2.0, (10, 0, 14))
    for x, z, f in ((8.0, -4.2, 2.6), (-8.0, -3.0, 1.6), (7.0, 5.4, 3.4), (-6.8, 5.6, 2.8)):
        luciole(m, 'tete', [x, c[1] + 2.6 - x * 0.12, c[2] + z], 0.95, f)
    # chale de mousse et colliers d'os
    for r, (w, y, z0, L) in enumerate(((9.4 * k, yt - 2.4, d['av'] - 0.7, 8.4), (10.4 * k, yt - 4.2, d['av'] - 0.5, 8.8))):
        m.cube('torse', [-w / 2, y, z0], [w, 2.6, L], 'g_mousse' if r else 'g_soie')
    for i in range(-3, 4):
        m.horn('torse', [i * 1.25, yt - 3.4 + abs(i) * 0.45, d['av'] - 1.1], [0, -1, -0.12], 2.6 if i % 2 == 0 else 1.7, 0.9, 'g_os', parts=2)
    m.cube('torse', [-1.0, yt - 7.0, d['av'] - 1.6], [2.0, 2.0, 0.9], 'g_nacre', pivot=[0, yt - 6, d['av'] - 1.2], rotation=[0, 0, 45])
    for i in range(9):                                                # cape de feuilles et de nenuphars
        x = (i - 4) * 1.35 * k
        for r in range(2):
            petale(m, 'torse', [x, yt - 2.4 - r * 4.0, 4.2 * V + r * 0.9], 2.6, 8.4, 'g_feuille', (180 - 16, 0, x * 2.6))
    for i, (x, y) in enumerate(((-3.2, 8.4), (2.8, 6.6), (-0.4, 3.6))):
        feuille_ronde(m, 'torse', [x, H + y, 5.0 * V + (2 - i) * -0.1 + 1.0], 6.4, 'g_nenu2' if i == 1 else 'g_nenu', rot=(-76, 0, i * 30))
    # baton : bois tordu, croissant de lune, bocal de lucioles suspendu au milieu
    x, y, z = d['arme']
    a = 'arme'
    m.polyline(a, [[x, y - 10.0, z + 0.4], [x, y - 1, z], [x + 0.3, y + 7, z], [x - 0.5, y + 12, z + 0.3], [x, y + 15.0, z]], 1.2, 1.2, 'g_bois')
    for yy in (y - 1.4, y + 1.0, y + 9.0):
        m.cube(a, [x - 0.85, yy, z - 0.85], [1.7, 1.3, 1.7], 'g_corde')
    c = [x, y + 20.0, z]
    for i in range(9):                                                # croissant en volume
        an = math.radians(-205 + i * 28.75 - 90 + 90)
        w = 1.0 + 1.9 * math.sin(math.pi * (i + 0.5) / 9)
        p = [c[0] + math.cos(an) * 5.0, c[1] + math.sin(an) * 5.0, z]
        L = 2 * 5.0 * math.sin(math.radians(14.4)) + 0.7
        m.cube(a, [p[0] - w / 2, p[1] - L / 2, z - 0.6], [w, L, 1.2], 'g_nacre', pivot=p, rotation=[0, 0, math.degrees(an)])
    m.cube(a, [c[0] - 0.15, c[1] + 0.4, z - 0.15], [0.3, 5.0, 0.3], 'g_corde')
    m.cube(a, [c[0] - 4.6, c[1] + 4.6, z - 0.2], [9.2, 0.4, 0.4], 'g_bois')
    m.cube(a, [c[0] - 1.5, c[1] - 2.0, z - 1.5], [3.0, 3.4, 3.0], 'g_lueur')
    m.cube(a, [c[0] - 1.8, c[1] + 1.2, z - 1.8], [3.6, 0.9, 3.6], 'g_bronze')
    m.cube(a, [c[0] - 1.8, c[1] - 2.6, z - 1.8], [3.6, 0.9, 3.6], 'g_bronze')
    for s in (1, -1):
        petale(m, a, [x + s * 0.7, y + 13.4, z], 1.9, 6.6, 'g_feuille', (180, 30 * s, s * 12))
    champignon(m, a, [x - 0.6, y + 10.4, z - 0.7], 3.2, 'g_champi', 0.8, (-34, 0, 18))
    # main gauche : calebasse de brume
    x, y, z = d['arme_g']
    g = 'arme_g'
    m.cube(g, [x - 2.3, y - 1.4, z - 2.7], [4.6, 3.2, 4.6], 'g_bronze')
    m.cube(g, [x - 2.7, y + 1.6, z - 3.1], [5.4, 0.9, 5.4], 'g_cuivre')
    m.cube(g, [x - 1.9, y + 2.2, z - 2.3], [3.8, 0.7, 3.8], 'g_poison')
    for i, (dx, dy, dz, w) in enumerate(((-0.8, 3.6, -0.6, 1.4), (0.7, 5.2, 0.4, 1.1), (-0.4, 7.0, 0.2, 0.8))):
        m.cube(g, [x + dx - w / 2, y + dy, z - 0.4 + dz - w / 2], [w, w, w], 'g_poison', pivot=[x + dx, y + dy, z], rotation=[20 * i, 45, 20])


def kit_reine(m, d, t):
    """Reine-Lune : grenouille de verre au coeur lumineux, corolle de lotus ouverte derriere la tete, lune dans le dos,
    traine de petales et de nenuphars, trident de nacre."""
    k, H, yt = d['k'], d['H'], d['yt']
    G, lg = t['G'], t['lg']
    # coeur visible a travers le ventre
    m.bone('coeur', 'torse', [0, H + 7.6, d['av'] - 0.4])
    m.cube('coeur', [-1.5, H + 6.1, d['av'] - 0.9], [3.0, 3.0, 1.2], 'g_coeur', pivot=[0, H + 7.6, d['av']], rotation=[0, 0, 45])
    for i in range(6):
        an = math.radians(i * 60 + 30)
        m.segment('coeur', [math.cos(an) * 1.9, H + 7.6 + math.sin(an) * 1.9, d['av'] - 0.55], [math.cos(an), math.sin(an), 0.0], 1.8, 0.4, 0.4, 'g_coeur')
    ceinture(m, d, 11.0, 4.2)
    for s in (1, -1):                                                 # jupe : longs petales
        for i in range(4):
            petale(m, 'bassin', P(s, 2.4 * k + i * 0.45, H + 2.6, -0.8 + i * 1.7), 4.6, 9.6 + i * 1.0, ('g_petale', 'g_petale3')[i % 2], (180, s * (24 + i * 34), s * (-14 - i * 2)))
    # traine
    m.bone('traine', 'bassin', [0, H + 2.2, 5.4])
    for r in range(4):
        for i in range(5 - r % 2):
            x = (i - (4 - r % 2) / 2) * (2.1 + r * 0.25)
            petale(m, 'traine', [x, H + 2.6 - r * 2.7, 5.4 + r * 1.5], 4.2, 8.2, ['g_petale', 'g_petale2', 'g_petale3', 'g_petale3'][r], (180 - 34, 0, x * 3.4))
    # colliers de perles et plastron de nacre
    m.cube('torse', [-3.6 * k, yt - 1.6, d['av'] - 0.8], [7.2 * k, 1.5, 6.6], 'g_bronze')
    for r, (n, w, y) in enumerate(((9, 3.3, yt - 1.8), (7, 2.5, yt - 2.6))):
        for i in range(n):
            u = i / (n - 1) * 2 - 1
            e = 0.95 if r == 0 else 1.15
            m.cube('torse', [u * w * k - e / 2, y - (1 - u * u) * (1.0 + r * 0.7) - e / 2, d['av'] - 1.4 - r * 0.2], [e, e, e], 'g_perle')
    # lune et corolle derriere la tete
    yl, zl = yt + 6.2, 5.4
    m.bone('corolle', 'torse', [0, yt, 4.6])
    c = 'corolle'
    corolle(m, c, [0, yt + 1.6, zl + 1.0], 13, -112, 112, 3.4, 6.4, 15.0, ['g_petale3', 'g_petale3'], tilt=16, bombe=0.26)
    corolle(m, c, [0, yt + 1.6, zl + 0.2], 11, -104, 104, 3.0, 5.6, 11.4, ['g_petale2', 'g_petale2'], tilt=6, bombe=0.26)
    corolle(m, c, [0, yt + 1.6, zl - 0.6], 9, -92, 92, 2.6, 4.8, 8.0, ['g_petale'], tilt=-4, bombe=0.3)
    m.cube(c, [-1.4, yt - 5.0, 3.0], [2.8, 6.4, 3.0], 'g_bronze')
    # epaules : boutons de lotus et feuilles
    for s in (1, -1):
        E_ = P(s, *d['epaule'])
        b = 'bras_' + cote(s)
        m.mirror_group('epq')
        for i in range(2):
            m.cube(b, [E_[0] - 2.2, E_[1] + 1.0 - i * 1.4, E_[2] - 2.2], [4.6, 1.2, 4.4], 'g_nacre', pivot=E_, rotation=[0, 0, s * (-22 - i * 16)])
        m.mirror_group(None)
        fleur(m, b, [E_[0] + s * 1.0, E_[1] + 2.0, E_[2]], 8, 2.8, 4.4, ['g_petale', 'g_petale2'], 52)
        m.cube(b, [E_[0] + s * 1.0 - 0.8, E_[1] + 2.2, E_[2] - 0.8], [1.6, 1.8, 1.6], 'g_lueur')
        C, W = P(s, *d['coude']), P(s, *d['poignet'])
        m.segment('avbras_' + cote(s), [C[i] + (W[i] - C[i]) * 0.45 for i in range(3)], [W[i] - C[i] for i in range(3)], 2.6, 3.0, 3.1, 'g_nacre')
        for i in range(3):                                            # manches de petales
            petale(m, 'avbras_' + cote(s), [C[0], C[1] + 0.4, C[2] - 0.4 + i * 0.5], 3.2, 6.6 - i, 'g_petale3' if i % 2 else 'g_petale', (180 - 12 - i * 12, 0, s * 8))
        g, q = m.by_name['tibia_' + cote(s)].pivot, m.by_name['pied_' + cote(s)].pivot
        m.segment('tibia_' + cote(s), [g[i] + (q[i] - g[i]) * 0.5 for i in range(3)], [q[i] - g[i] for i in range(3)], 2.6, 3.3, 3.8, 'g_nacre')
    # couronne : bandeau de bronze, croissant de lune, pointes de nacre
    zf = t['z0'] - 5.6 * lg
    m.cube('tete', [-2.4 * G, t['haut'] - 0.3, zf], [4.8 * G, 1.5, 5.2], 'g_bronze')
    for i in range(5):
        x = (i - 2) * 1.05
        m.horn('tete', [x, t['haut'] + 0.9, zf + 0.5 + abs(x) * 0.3], [x * 0.10, 1, 0.12], 3.6 - abs(i - 2) * 0.6, 0.9, 'g_nacre', parts=3)
    m.cube('tete', [-3.4, t['haut'] + 1.6, zf - 0.3], [6.8, 6.8, 0], 'g_croissant', faces=['north'])
    m.cube('tete', [-0.9, t['haut'] + 3.8, zf - 0.9], [1.8, 1.8, 1.0], 'g_coeur', pivot=[0, t['haut'] + 4.7, zf - 0.4], rotation=[0, 0, 45])
    for s in (1, -1):                                                 # pendants de perles le long des joues
        for i in range(3):
            m.cube('tete', [s * 5.1 * G - 0.5, t['y0'] + 1.0 - i * 1.5, t['z0'] - 1.6], [1.0, 1.0, 1.0], 'g_perle')
        m.cube('tete', [s * 5.1 * G - 0.7, t['y0'] - 3.9, t['z0'] - 1.8], [1.4, 1.6, 1.4], 'g_coeur')
    # trident de nacre
    x, y, z = d['arme']
    a = 'arme'
    m.cube(a, [x - 0.5, y - 14.0, z - 0.5], [1.0, 34.0, 1.0], 'g_bronze')
    for yy in (y - 14.4, y - 5, y + 4.4, y + 13.0):
        m.cube(a, [x - 0.85, yy, z - 0.85], [1.7, 1.3, 1.7], 'g_nacre')
    yb = y + 19.6
    m.cube(a, [x - 3.6, yb - 0.4, z - 0.6], [7.2, 1.3, 1.2], 'g_bronze')
    m.horn(a, [x, yb + 0.6, z], [0, 1, 0], 10.0, 1.6, 'g_lame', parts=4)
    for s in (1, -1):
        m.horn(a, [x + s * 3.2, yb + 0.4, z], [s * 0.35, 1, 0], 8.0, 1.5, 'g_lame', bend=(-s * 0.16, 0, 0), parts=4)
        m.horn(a, [x + s * 3.4, yb, z], [s, -0.5, 0], 2.8, 1.2, 'g_bronze', bend=(-s * 0.3, -0.2, 0), parts=3)
    m.cube(a, [x - 1.1, yb - 0.9, z - 1.1], [2.2, 2.2, 2.2], 'g_coeur', pivot=[x, yb + 0.2, z], rotation=[45, 0, 45])
    fleur(m, a, [x, yb - 3.0, z], 8, 2.4, 4.0, ['g_petale', 'g_petale2'], 46)
    # main gauche : lotus ouvert ou flotte une petite lune
    x, y, z = d['arme_g']
    g = 'arme_g'
    fleur(m, g, [x, y + 0.6, z], 8, 3.6, 5.4, ['g_petale', 'g_petale3'], 62)
    m.cube(g, [x - 1.5, y + 3.2, z - 1.5], [3.0, 3.0, 3.0], 'g_coeur', pivot=[x, y + 4.7, z], rotation=[35, 45, 0])


KITS = dict(sauteur=kit_sauteur, lame=kit_lame, chevalier=kit_chevalier, rempart=kit_rempart, chamane=kit_chamane, reine=kit_reine)


def biseau(m, frac=0.2, maxi=1.1):
    durs = {c.mat for b in m.bones for c in b.cubes} - set(CHAIR)
    return chanfrein(m, seuil=1.8, frac=frac, maxi=maxi, sauf=durs)


def build(rang):
    r = RANGS[rang]
    m = Model('grenouille_' + rang)
    d = corps(m, r)
    t = tete(m, r['tete'], d)
    KITS[rang](m, d, t)
    echelle(m, r['ech'])
    poser_au_sol(m, ['orteils_l', 'orteils_r'])
    return biseau(m)
