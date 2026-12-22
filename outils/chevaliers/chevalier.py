"""Les Chevaliers corrompus : l'Ordre du Serment Brise.

- fauchard : le Faucheur, elance, heaume a bec, capuche et longue etoffe ;
- marteau  : le Briseur, large et bas, grand heaume ferme, epaulieres enormes ;
- epee     : le Porte-Serment, heaume aile, plumet, ecu brise ;
- boss     : le Chevalier Maudit, heaume cornu et couronne, bras gauche devore par la corruption,
             chaines de son serment, grande cape, espadon Parjure.

Meme squelette que les elfes et Aetheria (bassin, torse, cou, tete, bras/avbras/main, cuisse/tibia/pied, arme),
en plus : tabard_av, tabard_ar, cape. Formes anguleuses : aucun chanfrein.
Unites : pixels (16 = un bloc). Sol a y = 0, avant vers -Z, cote +1 = os '_l'.
"""
import math
import chemins_chevaliers  # noqa: F401
import matieres_chevaliers  # noqa: F401
import armes
from geo import Model

QUI = ('fauchard', 'marteau', 'epee', 'boss')
ECHELLE = {'fauchard': 1.10, 'marteau': 1.12, 'epee': 1.10, 'boss': 1.52}
EPAULE = {'fauchard': 4.3, 'marteau': 5.2, 'epee': 4.6, 'boss': 5.4}
BRAS, AVBRAS = 14, 34                      # pose de repos des bras (comme les elfes)
DROIT = -(BRAS + AVBRAS)                   # arme verticale dans la main


def cote(s):
    return 'l' if s > 0 else 'r'


def bx(m, b, s, x, y, z, sx, sy, sz, mat, rot=None, piv=None):
    """Boite du cote s ; x, piv et rot sont donnes pour le cote gauche et refletes a droite."""
    kw = {}
    if rot:
        p = piv or (x + sx / 2, y + sy / 2, z + sz / 2)
        kw = dict(pivot=[s * p[0], p[1], p[2]], rotation=[rot[0], s * rot[1], s * rot[2]])
    return m.cube(b, [x if s > 0 else -(x + sx), y, z], [sx, sy, sz], mat, **kw)


def eclat(m, b, base, d, L, e, mat='k_cristal'):
    """Cristal effile en deux troncons."""
    n = math.sqrt(sum(x * x for x in d))
    d = [x / n for x in d]
    m.segment(b, base, d, L * 0.65, e, e, mat, roll=20)
    m.segment(b, [base[i] + d[i] * L * 0.55 for i in range(3)], d, L * 0.45, e * 0.55, e * 0.55, mat, roll=20)


# ====================================================================== corps en armure
def corps(m, qui):
    lourd = qui in ('marteau', 'boss')
    ax = EPAULE[qui]
    g = 1.22 if lourd else 1.0
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 15, 0])
    b = 'bassin'
    lb = 3.1 * g
    m.cube(b, [-lb, 12.6, -1.9], [2 * lb, 3.4, 3.8], 'k_maille')
    m.cube(b, [-lb - 0.3, 15.0, -2.2], [2 * lb + 0.6, 1.3, 4.4], 'k_cuir')
    m.cube(b, [-1.1, 14.7, -2.75], [2.2, 1.9, 0.7], 'k_or')
    m.cube(b, [-0.45, 15.2, -3.0], [0.9, 0.9, 0.5], 'k_cristal')
    hx = 2.0 * g
    for s in (1, -1):
        # tassettes : trois lames qui s'evasent sur la hanche
        for i in range(3):
            bx(m, b, s, lb - 1.5, 13.0 - i * 1.7, -2.3 - i * 0.12, 2.0 + i * 0.25, 2.3, 4.6 + i * 0.24,
               'k_borde' if i == 2 else 'k_acier', rot=(0, 0, 8 + i * 3), piv=(lb - 0.5, 15.0, 0))
        c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        ec = 5 if lourd else 3                                 # jambes plantees, ecartees
        m.bone(c, b, [s * hx, 14.6, 0], [0, s * -6, s * ec])
        m.bone(t, c, [s * hx, 8.4, 0])
        m.bone(p, t, [s * hx, 1.2, -0.2], [0, 0, -s * ec])
        w = 2.9 * g
        bx(m, c, s, hx - w / 2, 8.2, -1.4, w, 6.4, 2.8, 'k_maille')
        bx(m, c, s, hx - w / 2 - 0.2, 9.4, -2.0, w + 0.4, 4.6, 1.5, 'k_acier')
        bx(m, c, s, hx - 0.35, 9.6, -2.35, 0.7, 4.2, 0.5, 'k_sombre')
        # genouillere en pointe, avec son aile
        bx(m, t, s, hx - 1.15 * g, 7.4, -2.6, 2.3 * g, 2.3, 2.3, 'k_acier', rot=(45, 0, 0), piv=(hx, 8.5, -1.3))
        bx(m, t, s, hx + w / 2 - 0.2, 7.6, -1.0, 0.5, 1.8, 1.8, 'k_or', rot=(45, 0, 0))
        m.segment(t, [s * hx, 8.7, -2.6], [0, 0.55, -1], 1.7, 0.8, 0.8, 'k_acier')
        # greve : evasee en haut, arete au milieu
        bx(m, t, s, hx - w / 2 + 0.1, 1.0, -1.35, w - 0.2, 6.8, 2.7, 'k_sombre')
        bx(m, t, s, hx - w / 2 - 0.1, 3.6, -1.85, w + 0.2, 3.7, 1.6, 'k_borde')
        bx(m, t, s, hx - w / 2 + 0.2, 1.0, -1.75, w - 0.4, 2.8, 1.4, 'k_acier')
        bx(m, t, s, hx - 0.35, 1.4, -2.25, 0.7, 5.8, 0.6, 'k_acier')
        bx(m, t, s, hx - w / 2 - 0.1, 4.2, 0.8, w + 0.2, 3.0, 1.0, 'k_acier')
        # soleret a lames, bout pointu
        bx(m, p, s, hx - w / 2, 0, -1.6, w, 1.7, 3.4, 'k_sombre')
        bx(m, p, s, hx - w / 2 + 0.1, 0, -3.2, w - 0.2, 1.35, 1.9, 'k_acier')
        bx(m, p, s, hx - w / 2 + 0.5, 0, -4.4, w - 1.0, 1.0, 1.4, 'k_acier')
        bx(m, p, s, hx - 0.4, 0.1, -5.4, 0.8, 0.7, 1.3, 'k_or')

    # -------------------------------------------------------------- torse
    m.bone('torse', b, [0, 16, 0], [-5 if qui == 'boss' else 0, 0, 0])
    t = 'torse'
    lt = ax - 0.5
    m.cube(t, [-2.8 * g, 15.8, -1.8], [5.6 * g, 3.8, 3.6], 'k_maille')
    for i in range(2):                                        # braconniere
        lw = 2.9 * g + i * 0.25
        m.cube(t, [-lw, 17.4 - i * 1.3, -2.15 - i * 0.12], [2 * lw, 1.6, 4.3 + i * 0.24], 'k_sombre' if i else 'k_acier')
    m.cube(t, [-lt, 19.0, -2.1], [2 * lt, 4.9, 4.5], 'k_sombre')
    for s in (1, -1):
        # plastron en carene : deux pans qui fuient vers les cotes, plis sous la poitrine
        bx(m, t, s, 0, 19.6, -3.5, lt + 0.3, 4.4, 1.4, 'k_borde', rot=(0, -17, 0), piv=(0, 20, -3.5))
        bx(m, t, s, 0, 17.9, -3.0, lt - 0.7, 2.4, 1.2, 'k_acier', rot=(-16, -15, 0), piv=(0, 20, -3.0))
        bx(m, t, s, lt - 0.5, 18.8, -1.7, 0.8, 4.4, 3.8, 'k_acier')
        # dossiere
        bx(m, t, s, 0, 18.8, 2.0, lt - 0.1, 4.9, 0.9, 'k_acier', rot=(0, 12, 0), piv=(0, 20, 2.6))
        # gorgerin a pans releves
        bx(m, t, s, 0.3, 23.4, -2.7, 2.6, 2.5, 0.7, 'k_borde', rot=(-14, -22, 0), piv=(0.3, 23.4, -2.6))
        bx(m, t, s, 2.2, 23.4, -1.8, 0.7, 2.7, 3.8, 'k_acier', rot=(0, 0, -14), piv=(2.4, 23.4, 0))
    m.cube(t, [-0.4, 18.2, -3.9], [0.8, 5.6, 0.7], 'k_or')
    m.cube(t, [-2.4, 23.2, -2.2], [4.8, 1.2, 4.4], 'k_sombre')
    for i in range(4):
        m.cube(t, [-0.6, 18.8 + i * 1.3, 2.9], [1.2, 0.9, 0.9], 'k_sombre')

    m.bone('cou', t, [0, 24.4, -0.1])
    m.cube('cou', [-1.3, 23.8, -1.3], [2.6, 3.0, 2.6], 'k_maille')
    m.bone('tete', 'cou', [0, 26.0, -0.2])

    # -------------------------------------------------------------- bras
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(a, t, [s * ax, 23.0, 0], [BRAS, 0, s * 9])
        x = ax + 0.4
        m.bone(f, a, [s * x, 18.6, 0], [AVBRAS, 0, s * -7])
        m.bone(mn, f, [s * x, 14.2, 0])
        m.bone('arme' if s < 0 else 'arme_g', mn, [s * x, 13.2, 0], [DROIT, 0, 0])
        if qui == 'boss' and s > 0:
            continue
        w = 2.5 * g
        bx(m, a, s, x - w / 2, 18.4, -1.2, w, 5.0, 2.4, 'k_maille')
        bx(m, a, s, x - w / 2 - 0.15, 19.4, -1.5, w + 0.4, 2.4, 3.0, 'k_acier')
        # cubitiere a pointe
        bx(m, f, s, x - w / 2 - 0.1, 17.5, -1.4, w + 0.2, 2.2, 2.8, 'k_acier')
        bx(m, f, s, x + w / 2 - 0.1, 17.7, -0.85, 0.5, 1.7, 1.7, 'k_or', rot=(45, 0, 0))
        m.segment(f, [s * x, 18.4, 1.0], [0, 0.35, 1], 2.2, 0.9, 0.9, 'k_acier')
        # canon evase et gantelet
        bx(m, f, s, x - w / 2 + 0.1, 14.0, -1.15, w - 0.2, 3.8, 2.3, 'k_sombre')
        bx(m, f, s, x - w / 2 - 0.25, 15.2, -1.5, w + 0.5, 2.0, 3.0, 'k_borde')
        bx(m, f, s, x - w / 2 - 0.05, 13.9, -1.3, w + 0.1, 1.5, 2.6, 'k_acier')
        bx(m, mn, s, x - 1.15 * g, 12.0, -1.3, 2.3 * g, 2.3, 2.6, 'k_sombre')
        bx(m, mn, s, x + 1.0 * g, 12.6, -1.2, 0.5, 1.7, 2.4, 'k_acier')
        bx(m, mn, s, x - 1.2 * g, 11.9, -1.75, 2.4 * g, 1.0, 0.8, 'k_acier')
    return dict(g=g, ax=ax, lt=lt, lb=lb)


def spalieres(m, d, s, n=3, gros=1.0, borde=True, pointe=2.0):
    """Epauliere : n lames qui descendent sur le bras, garde-cou releve, pointe."""
    a, ax = 'bras_' + cote(s), d['ax']
    piv = (ax, 23.4, 0)
    for i in range(n):
        lw = (4.0 - i * 0.35) * gros
        pr = (4.9 - i * 0.35) * gros
        bx(m, a, s, ax - 1.9 * gros + i * 0.45, 23.0 - i * 1.55 * gros, -pr / 2, lw, 1.9 * gros, pr,
           'k_borde' if borde and i == 0 else 'k_acier', rot=(0, 0, -12 - i * 9), piv=piv)
    bx(m, a, s, ax - 2.1 * gros, 23.8, -2.0 * gros, 0.7, 3.0 * gros, 4.0 * gros, 'k_acier', rot=(0, 0, -10), piv=piv)
    if pointe:
        m.horn(a, [s * (ax + 0.6), 24.4 * 1.0 + 0.4 * gros, 0], [s * 0.75, 1, 0.1], pointe * 1.6, 1.1 * gros, 'k_acier', parts=3)


def etoffes(m, larg, bas, avant=True, arriere=True):
    if avant:
        m.bone('tabard_av', 'bassin', [0, 15, -2.4], [3, 0, 0])
        m.cube('tabard_av', [-larg / 2, bas, -2.65], [larg, 15.0 - bas, 0.3], 'k_tabard')
    if arriere:
        m.bone('tabard_ar', 'bassin', [0, 15, 2.2], [-5, 0, 0])
        m.cube('tabard_ar', [-larg / 2 - 0.6, bas - 0.6, 2.2], [larg + 1.2, 15.4 - bas, 0.3], 'k_tissu')


# ====================================================================== les quatre
def le_fauchard(m, d):
    h, t = 'tete', 'torse'
    for s in (1, -1):
        spalieres(m, d, s, n=3, gros=0.92, pointe=2.0)
        # heaume a bec : deux pans qui se rejoignent en etrave
        bx(m, h, s, 0, 26.2, -5.0, 3.6, 3.2, 0.9, 'k_acier', rot=(0, -48, 0), piv=(0, 27, -5.0))
        bx(m, h, s, 0, 29.6, -4.7, 3.4, 2.2, 0.9, 'k_borde', rot=(9, -42, 0), piv=(0, 29.6, -4.7))
        bx(m, h, s, 0.35, 29.15, -4.55, 2.6, 0.6, 0.5, 'k_oeil', rot=(0, -46, 8), piv=(0, 29.3, -4.5))
        for k in range(3):                                     # ouies
            bx(m, h, s, 1.1 + k * 0.7, 27.0, -5.08, 0.3, 1.5, 0.3, 'k_vide', rot=(0, -48, 0), piv=(0, 27, -5.0))
        bx(m, h, s, 2.2, 26.6, -2.4, 0.7, 5.0, 4.2, 'k_acier')
        bx(m, h, s, 2.6, 28.4, -1.7, 0.7, 1.7, 1.7, 'k_or', rot=(45, 0, 0))
    m.cube(h, [-2.3, 26.2, -1.9], [4.6, 5.2, 3.9], 'k_vide')
    m.cube(h, [-2.3, 31.0, -2.6], [4.6, 1.2, 4.6], 'k_acier')
    m.cube(h, [-1.7, 32.0, -1.8], [3.4, 1.0, 3.8], 'k_acier')
    m.cube(h, [-0.4, 30.6, -4.2], [0.8, 3.0, 6.6], 'k_or', pivot=[0, 32, 0], rotation=[-10, 0, 0])
    m.horn(h, [0, 33.0, 1.6], [0, 0.75, 1], 5.0, 1.3, 'k_acier', bend=(0, -0.05, 0.1), parts=3)
    m.cube(h, [-2.4, 26.0, 1.8], [4.8, 5.4, 0.9], 'k_acier')
    etoffes(m, 4.8, 2.4)
    # longs pans d'etoffe sur les hanches
    for s in (1, -1):
        bx(m, 'tabard_ar', s, 3.0, 3.6, -0.6, 0.3, 11.0, 3.4, 'k_tissu', rot=(0, 0, 7), piv=(3.0, 14.6, 0))
    # manteau de plumes de corbeau : trois rangs qui se recouvrent, pointes gagnees par la corruption
    m.bone('cape', t, [0, 23.8, 2.8], [-6, 0, 0])
    for rang, (n, y, L, larg) in enumerate(((9, 22.6, 14.0, 9.6), (8, 23.6, 9.0, 8.8), (7, 24.6, 5.0, 7.6))):
        for i in range(n):
            u = 2.0 * i / (n - 1) - 1                          # de -1 a 1
            lon = L * (1 - 0.22 * abs(u)) * (1 if (i + rang) % 3 else 0.88)
            dr = [u * 0.34, -1, 0.10 + 0.05 * (2 - rang)]
            z = 3.0 + (2 - rang) * -0.3 + (0.9 if rang else 0.4) - 0.9 * u * u + (0.12 if i % 2 else 0)
            _, q = m.segment('cape', [u * larg / 2, y, z], dr, lon * 0.66, 1.75, 0.45, 'k_sombre')
            _, q = m.segment('cape', q, dr, lon * 0.26, 1.45, 0.4, 'k_plume')
            m.segment('cape', q, dr, lon * 0.14, 0.9, 0.35, 'k_cristal' if rang == 0 or i % 2 else 'k_plume')
    # corruption : eclats sur l'epaule gauche, fissures
    for (x, y, z), v, L in (((5.0, 24.6, 1.0), (0.5, 1, 0.5), 4.4), ((4.0, 24.8, 1.6), (0.1, 1, 0.7), 3.0), ((6.2, 23.8, 0.4), (1, 0.7, 0.3), 3.0)):
        eclat(m, 'bras_l', [x, y, z], v, L, 1.0)
    armes.fauchard(armes.Pose(m, 'arme', [-(d['ax'] + 0.4), 13.2, 0]), bas=-10.0, haut=14.0)


def le_marteau(m, d):
    h, t = 'tete', 'torse'
    for s in (1, -1):
        spalieres(m, d, s, n=3, gros=1.32, pointe=0)
        a = 'bras_' + cote(s)
        for z in (-1.9, 0.0, 1.9):                              # epaulieres cloutees
            m.horn(a, [s * (d['ax'] + 1.0), 25.0, z], [s * 0.6, 1, z * 0.12], 2.6, 1.1, 'k_or', parts=2)
        # grand heaume : pans du visage
        bx(m, h, s, 0, 25.6, -3.9, 3.3, 3.7, 0.9, 'k_acier', rot=(0, -20, 0), piv=(0, 27, -3.9))
        bx(m, h, s, 0, 30.0, -3.9, 3.3, 2.2, 0.9, 'k_borde', rot=(0, -20, 0), piv=(0, 30, -3.9))
        bx(m, h, s, 0.5, 29.3, -3.75, 2.4, 0.7, 0.5, 'k_oeil', rot=(0, -20, 0), piv=(0, 29, -3.75))
        for i in range(3):
            for k in range(2):
                bx(m, h, s, 1.0 + k * 0.9, 26.2 + i * 0.95, -4.0, 0.45, 0.45, 0.3, 'k_vide', rot=(0, -20, 0), piv=(0, 27, -3.9))
        bx(m, h, s, 2.5, 25.6, -2.7, 0.8, 6.6, 5.2, 'k_acier')
        # cornes brisees
        m.horn(h, [s * 3.0, 30.4, -0.4], [s * 1, 0.25, 0], 3.6, 1.7, 'k_corne', bend=(-s * 0.35, 0.55, -0.1), parts=3)
    m.cube(h, [-2.6, 25.8, -3.0], [5.2, 6.2, 5.6], 'k_vide')
    m.cube(h, [-3.1, 31.9, -3.4], [6.2, 0.9, 6.2], 'k_sombre')
    m.cube(h, [-2.3, 32.6, -2.6], [4.6, 0.8, 4.6], 'k_acier')
    m.cube(h, [-0.5, 25.4, -4.4], [1.0, 7.4, 0.8], 'k_or')
    m.cube(h, [-3.0, 25.6, 2.2], [6.0, 6.4, 0.9], 'k_acier')
    # corps epais : ventriere, chaines
    m.cube(t, [-1.5, 17.2, -4.3], [3.0, 2.6, 1.0], 'k_fele')
    chaine(m, t, [(-4.2, 23.0, -3.4), (-1.4, 20.6, -4.9), (1.8, 18.6, -4.4), (4.0, 17.2, -2.6)])
    # le dos s'est ouvert : une crete de cristaux suit l'echine, sous un col de fourrure
    m.cube(t, [-2.6, 17.6, 2.7], [5.2, 6.4, 0.9], 'k_fele')
    for y, x, v, L, e in ((23.6, 0.2, (0.1, 1, 0.9), 8.4, 2.1), (21.8, -0.5, (-0.3, 0.75, 1), 6.8, 1.8), (20.0, 0.6, (0.3, 0.5, 1), 5.4, 1.5),
                          (18.4, -0.3, (-0.15, 0.25, 1), 4.0, 1.2), (22.4, 2.0, (0.8, 0.9, 0.8), 5.4, 1.4), (22.0, -2.2, (-0.8, 0.8, 0.8), 4.6, 1.3),
                          (19.6, 2.2, (0.9, 0.4, 0.9), 3.6, 1.0)):
        eclat(m, t, [x, y, 3.2], v, L, e)
    for i in range(9):
        m.segment(t, [-5.6 + i * 1.4, 24.6 - 0.03 * (i - 4) ** 2, 1.6 + (0.5 if i % 2 else 0)], [(i - 4) * 0.12, 0.3 if i % 2 else 0.0, 1], 3.0, 1.7, 1.7, 'k_poil')
    etoffes(m, 5.4, 4.8)
    for (x, y, z), v, L in (((-5.0, 25.2, 1.6), (-0.3, 1, 0.8), 4.6), ((-6.6, 24.6, 1.4), (-1, 0.9, 0.6), 3.4)):
        eclat(m, 'bras_r', [x, y, z], v, L, 1.3)
    armes.marteau(armes.Pose(m, 'arme', [-(d['ax'] + 0.4), 13.2, 0]), bas=-9.0, haut=12.0)


def l_epee(m, d):
    h, t = 'tete', 'torse'
    for s in (1, -1):
        spalieres(m, d, s, n=3, gros=1.02, pointe=0)
        # armet : visiere fermee en pointe, fente fine
        bx(m, h, s, 0, 25.8, -4.3, 3.2, 3.4, 0.9, 'k_borde', rot=(-6, -30, 0), piv=(0, 27, -4.3))
        bx(m, h, s, 0, 29.9, -4.3, 3.2, 2.0, 0.9, 'k_acier', rot=(9, -30, 0), piv=(0, 29.9, -4.3))
        bx(m, h, s, 0.4, 29.2, -4.1, 2.4, 0.6, 0.5, 'k_oeil', rot=(0, -30, 10), piv=(0, 29.4, -4.05))
        bx(m, h, s, 2.3, 26.2, -2.6, 0.7, 5.4, 4.6, 'k_acier')
        # ailes d'acier : cinq plumes en eventail, une brisee
        for i in range(5):
            if s > 0 and i == 1:
                L = 2.4
            else:
                L = 7.6 - i * 1.0
            ang = math.radians(20 + i * 17)
            dr = [s * 0.34, math.cos(ang), math.sin(ang)]
            _, q = m.segment(h, [s * 3.0, 28.8 + (2 - i) * 0.25, 0.2 + i * 0.3], dr, L * 0.6, 0.5, 1.6, 'k_sombre' if i % 2 else 'k_acier')
            if L > 3:
                m.segment(h, q, [dr[0] * 0.6, dr[1] + 0.12, dr[2]], L * 0.5, 0.4, 1.0, 'k_or' if i == 0 else 'k_acier')
        bx(m, h, s, 2.8, 27.7, -0.9, 0.8, 2.2, 2.2, 'k_or', rot=(45, 0, 0))
    m.cube(h, [-2.3, 25.9, -2.0], [4.6, 5.6, 4.0], 'k_vide')
    m.cube(h, [-2.5, 31.2, -3.0], [5.0, 1.0, 5.2], 'k_acier')
    m.cube(h, [-1.7, 32.0, -2.2], [3.4, 0.8, 4.0], 'k_acier')
    m.cube(h, [-2.5, 26.0, 1.8], [5.0, 5.6, 0.9], 'k_acier')
    # plumet en lambeaux
    m.cube(h, [-0.5, 32.4, -2.4], [1.0, 1.4, 4.8], 'k_or')
    for i in range(4):
        m.segment(h, [0, 33.2 - i * 0.1, -1.6 + i * 1.3], [0, 0.9 - i * 0.42, 1], 5.4 + i * 0.5, 0.7, 1.7, 'k_plume')
    etoffes(m, 5.0, 3.2)
    m.bone('cape', t, [0, 23.6, 2.9], [-7, 0, 0])
    m.cube('cape', [-0.4, 6.0, 2.9], [5.0, 17.6, 0.3], 'k_cape', pivot=[0, 23.6, 2.9], rotation=[0, 0, 4])
    m.cube(t, [1.2, 22.4, -3.6], [2.0, 2.0, 0.7], 'k_or', pivot=[2.2, 23.4, -3.2], rotation=[0, -17, 45])
    # ecu : quatre pans en carene, coin arrache et envahi par la corruption
    f = 'avbras_l'
    x = d['ax'] + 1.9
    m.bone('ecu', f, [x, 16, 0], [DROIT + 6, 0, 0])
    e = 'ecu'
    for s in (1, -1):
        def pan(y, z0, larg, haut, mat, yy=0):
            m.cube(e, [x, y, z0 if s > 0 else -z0 - larg], [0.7, haut, larg], mat, pivot=[x + 0.6, y, 0], rotation=[yy, s * 13, 0])
        pan(16.0, 0, 4.6 if s < 0 else 3.4, 6.0 if s < 0 else 4.4, 'k_borde')
        pan(11.0, 0, 4.4, 5.2, 'k_borde')
        pan(7.4, 0, 3.0, 3.8, 'k_acier')
        pan(5.0, 0, 1.6, 2.6, 'k_acier')
    m.cube(e, [x + 0.4, 5.0, -0.45], [0.7, 17.4, 0.9], 'k_or')
    m.cube(e, [x + 0.6, 13.6, -1.4], [0.9, 2.8, 2.8], 'k_or', pivot=[x + 1, 15.0, 0], rotation=[45, 0, 0])
    m.cube(e, [x + 0.9, 14.1, -0.9], [0.9, 1.8, 1.8], 'k_cristal', pivot=[x + 1, 15.0, 0], rotation=[45, 0, 0])
    for z, y, v, L in ((3.0, 19.6, (0.3, 1, 0.5), 4.0), (4.0, 18.2, (0.4, 0.6, 1), 3.0), (1.8, 20.2, (0.1, 1, 0.1), 3.0)):
        eclat(m, e, [x + 0.2, y, z], v, L, 1.0)
    p = armes.Pose(m, 'arme', [-(d['ax'] + 0.4), 13.2, 0])
    armes.epee(p, 21.0)


def chaine(m, b, pts, e=0.9):
    """Maillons alternes le long d'une ligne brisee."""
    k = 0
    for p, q in zip(pts, pts[1:]):
        v = [q[i] - p[i] for i in range(3)]
        L = math.sqrt(sum(x * x for x in v))
        n = max(1, int(L / (e * 1.25)))
        for i in range(n):
            st = [p[j] + v[j] * i / n for j in range(3)]
            plat = k % 2
            m.segment(b, st, v, e * 1.35, e if plat else e * 0.4, e * 0.4 if plat else e, 'k_or' if k % 6 == 5 else 'k_sombre')
            k += 1


def le_boss(m, d):
    h, t, ax = 'tete', 'torse', d['ax']
    spalieres(m, d, -1, n=4, gros=1.36, pointe=3.2)
    # crane trophee et pointe sur l'epaule droite
    m.horn('bras_r', [-(ax + 2.6), 23.6, 0.2], [-1, 0.45, 0], 4.2, 1.4, 'k_or', bend=(0, 0.3, 0), parts=3)

    # -------------------------------------------------- heaume : machoire en grille, front couronne, grandes cornes
    for s in (1, -1):
        bx(m, h, s, 0, 25.4, -4.5, 3.3, 3.0, 0.9, 'k_acier', rot=(-10, -32, 0), piv=(0, 27, -4.5))
        for k in range(3):                                      # dents de la grille
            bx(m, h, s, 0.3 + k * 0.95, 26.6 + k * 0.25, -4.85, 0.45, 2.3 - k * 0.3, 0.45, 'k_corne', rot=(-10, -32, 0), piv=(0, 27, -4.5))
        bx(m, h, s, 0, 29.9, -4.9, 3.6, 2.2, 1.0, 'k_borde', rot=(6, -32, 10), piv=(0, 29.6, -4.9))
        bx(m, h, s, 0.4, 28.7, -4.3, 2.5, 0.85, 0.5, 'k_oeil', rot=(0, -32, 14), piv=(0, 28.9, -4.3))
        bx(m, h, s, 2.4, 25.8, -2.6, 0.9, 6.0, 4.8, 'k_acier')
        bx(m, h, s, 2.9, 25.0, -3.0, 0.7, 3.4, 2.4, 'k_borde', rot=(0, 0, 10))
        m.horn(h, [s * 2.8, 31.0, -0.6], [s * 1, 0.05, 0.15], 15.0, 2.5, 'k_corne', bend=(-s * 0.17, 0.30, -0.12), parts=8)
        m.cube(h, [s * 3.7 - 0.6, 30.2, -1.8], [1.2, 2.4, 2.4], 'k_or')
        # couronne dechue
        for k, (x, z, L) in enumerate(((1.6, -3.7, 3.4), (2.8, -2.2, 1.4 if s > 0 else 2.6), (2.8, 0.4, 2.2), (1.4, 2.2, 1.8))):
            m.horn(h, [s * x, 32.2, z], [s * x * 0.12, 1, z * 0.07], L, 0.95, 'k_or', parts=3)
    m.cube(h, [-2.5, 25.8, -2.2], [5.0, 6.0, 4.2], 'k_vide')
    m.cube(h, [-3.0, 31.4, -3.9], [6.0, 1.2, 6.3], 'k_or')
    m.cube(h, [-2.2, 32.2, -2.6], [4.4, 0.9, 4.4], 'k_sombre')
    m.cube(h, [-2.7, 25.6, 1.8], [5.4, 6.2, 0.9], 'k_acier')
    m.cube(h, [-0.8, 31.3, -5.6], [1.6, 1.6, 0.7], 'k_cristal', pivot=[0, 32.1, -5.2], rotation=[0, 0, 45])
    m.horn(h, [0, 32.0, -4.2], [0, 1, -0.12], 5.4, 1.2, 'k_or', parts=3)

    # -------------------------------------------------- bras gauche devore : chair, cristaux, serre geante
    a, f, mn, x = 'bras_l', 'avbras_l', 'main_l', ax + 0.4
    m.cube(a, [x - 1.8, 18.0, -1.8], [3.8, 6.4, 3.6], 'k_chair')
    m.cube(a, [x - 2.3, 21.6, -2.6], [4.8, 3.6, 5.2], 'k_fele', pivot=[ax, 23, 0], rotation=[0, 0, -14])
    m.cube(f, [x - 2.0, 13.4, -2.0], [4.2, 5.8, 4.0], 'k_chair')
    m.cube(f, [x + 1.1, 13.6, -2.3], [1.5, 5.0, 4.6], 'k_fele', pivot=[x + 1.4, 16, 0], rotation=[0, 0, 8])
    m.cube(mn, [x - 2.1, 10.6, -1.9], [4.2, 3.4, 3.8], 'k_chair')
    for k, (dx, dz) in enumerate(((-1.4, -1.7), (0.0, -2.0), (1.4, -1.7))):
        _, q = m.segment(mn, [x + dx, 11.4, dz], [dx * 0.12, -0.8, -0.7], 3.4, 1.15, 1.15, 'k_chair')
        m.horn(mn, q, [dx * 0.05, -1, -0.05], 3.8, 1.1, 'k_griffe', bend=(0, 0, 0.32), parts=3)
    _, q = m.segment(mn, [x - 1.6, 12.0, 1.0], [-0.7, -0.8, -0.4], 2.8, 1.1, 1.1, 'k_chair')
    m.horn(mn, q, [-0.2, -1, -0.4], 3.0, 1.0, 'k_griffe', parts=3)
    for os_, st, v, L, e in ((a, (6.6, 24.6, 0.6), (0.7, 1, 0.3), 9.0, 2.0), (a, (4.8, 25.0, 1.4), (0.05, 1, 0.55), 7.0, 1.6),
                             (a, (7.6, 23.4, -0.6), (1, 0.55, -0.15), 6.4, 1.5), (a, (7.6, 22.8, 1.6), (1, 0.45, 0.8), 5.0, 1.3),
                             (a, (5.4, 25.0, -1.4), (0.2, 1, -0.4), 4.2, 1.2),
                             (f, (x + 2.2, 17.6, 0.6), (1, 0.8, 0.5), 4.6, 1.2), (f, (x + 2.2, 15.4, 0.8), (1, 0.3, 0.7), 3.4, 1.0)):
        eclat(m, os_, list(st), v, L, e)
    # la corruption gagne le plastron
    m.cube(t, [1.2, 19.4, -4.4], [3.6, 4.0, 1.0], 'k_fele', pivot=[1.2, 21, -3.8], rotation=[0, -17, 0])
    eclat(m, t, [3.4, 22.4, -3.4], (0.5, 1, -0.6), 3.2, 1.0)
    # sceau du serment, fendu
    m.cube(t, [-1.5, 19.8, -4.8], [3.0, 3.0, 0.8], 'k_or', pivot=[0, 21.3, -4.4], rotation=[0, 0, 45])
    m.cube(t, [-0.8, 20.5, -5.1], [1.6, 1.6, 0.6], 'k_cristal', pivot=[0, 21.3, -4.4], rotation=[0, 0, 45])
    # chaines du serment, une pend, brisee
    chaine(m, t, [(-5.0, 23.4, -2.8), (-3.0, 22.0, -4.0), (-1.4, 21.4, -4.9)], 1.0)
    chaine(m, t, [(-1.2, 20.8, -4.9), (-3.2, 18.4, -3.8), (-4.0, 16.8, -2.6)], 1.0)
    chaine(m, 'bassin', [(-3.6, 15.2, -2.6), (-4.6, 11.0, -3.2), (-4.4, 7.4, -3.4)], 1.0)
    chaine(m, 'bassin', [(3.4, 15.4, -2.6), (1.0, 13.4, -3.4), (-1.6, 13.4, -3.4), (-3.6, 15.2, -2.6)], 0.9)

    etoffes(m, 5.6, 1.6)
    # grande cape en trois pans, col de fourrure sombre et agrafes
    m.bone('cape', t, [0, 23.8, 3.0], [-9, 0, 0])
    for i, (x0, r) in enumerate(((-6.6, -7), (-2.4, 0), (2.0, 7))):
        m.cube('cape', [x0, 1.0 + abs(i - 1) * 1.4, 3.0 - abs(i - 1) * 0.4], [4.8, 22.8 - abs(i - 1) * 1.4, 0.35], 'k_cape',
               pivot=[x0 + 2.4, 23.8, 3.0], rotation=[0, -r * 1.2, r])
    for i in range(9):
        z = 2.2 + (0.5 if i % 2 else 0)
        m.segment(t, [-5.2 + i * 1.3, 24.4, z], [(i - 4) * 0.08, 0.35 if i % 2 else 0.1, 1], 3.2, 1.7, 1.7, 'k_poil')
    armes.parjure(armes.Pose(m, 'arme', [-(ax + 0.4), 13.2, 0], 0.92))


KITS = {'fauchard': le_fauchard, 'marteau': le_marteau, 'epee': l_epee, 'boss': le_boss}


def echelle(m, e):
    for bn in m.bones:
        bn.pivot = [x * e for x in bn.pivot]
        for c in bn.cubes:
            c.origin = [x * e for x in c.origin]
            c.size = [x * e for x in c.size]
            if c.pivot:
                c.pivot = [x * e for x in c.pivot]
    return m


def build(qui):
    m = Model('chevalier_corrompu_' + qui)
    KITS[qui](m, corps(m, qui))
    return echelle(m, ECHELLE[qui])
