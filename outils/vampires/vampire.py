"""La Cour vampire : les 7 nobles du roman de Brunelia, d'apres leurs portraits (roman_brunelia/*.png).

- Lady Lilispera : cheveux gris releves, rose rouge, robe noire a corset rouge et roses, grande ombrelle noire ;
- Lyssandra Voilesang : carre noir a frange, yeux verts, immense col en eventail rouge et or, robe de runes, griffes ;
- Duchesse Vermilia Noctivagant : tres longs cheveux d'argent, robe noire brodee de violet, cape a pointes de chauve-souris ;
- Sanguina (la reine) : couronne noire a rubis, longs cheveux noirs, jabot blanc, robe violette, manteau noir double de rouge ;
- Mordred Noir-de-Nocturn : redingote noire brodee d'argent doublee de violet, jabot, queue de cheval, canne a pommeau d'or ;
- Comtesse Ravena Mortefaille : cape noire a haut col rouge, robe sombre brodee de lilas, broche de rubis ;
- Maximilien de Bloodworth : costume noir brode d'argent, chemise et cravate noires, collier de perles, pochette rouge.

Meme squelette que les elfes et Aetheria (bassin, torse, cou, tete, machoire, bras/avbras/main, cuisse/tibia/pied,
arme, arme_g) pour partager leurs animations ; en plus 'cheveux' (longs cheveux, suivent le torse), 'cape',
'ombrelle' (Lilispera), 'canne' (Mordred).
Unites : pixels (16 = un bloc). Sol a y = 0, avant vers -Z, cote +1 = os '_l'.
"""
import math
import chemins_vampires  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein
import matieres_vampires as MV

NOMS = MV.ORDRE
HOMMES = ('mordred', 'maximilien')


def cote(s):
    return 'l' if s > 0 else 'r'


# ====================================================================== corps
def corps(m, homme, peau_jambes):
    k = 1.06 if homme else 0.94
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 15, 0])
    b = 'bassin'
    m.cube(b, [-2.6 * k, 13.4, -1.5], [5.2 * k, 2.8, 3.0], 'v_bas' if homme else 'v_robe')
    hx = 1.35 * k
    for s in (1, -1):
        c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(c, b, P(s, hx, 14.6, 0))
        m.bone(t, c, P(s, hx, 8.4, 0))
        m.bone(p, t, P(s, hx, 1.2, -0.2))
        m.mirror_group('jambe')
        box(m, c, s, hx - 1.2, 8.2, -1.25, 2.4, 6.8, 2.5, 'v_bas' if homme else peau_jambes)
        box(m, t, s, hx - 1.1, 1.2, -1.15, 2.2, 7.4, 2.3, 'v_bas' if homme else peau_jambes)
        if homme:
            box(m, t, s, hx - 1.2, 1.0, -1.25, 2.4, 3.4, 2.5, 'v_shoe')                # bottines
            box(m, p, s, hx - 1.15, 0, -3.1, 2.3, 1.4, 4.2, 'v_shoe')
        else:
            box(m, p, s, hx - 0.95, 0, -2.9, 1.9, 1.2, 3.4, 'v_shoe')                  # escarpin fin
            box(m, p, s, hx - 0.45, 0, 0.3, 0.9, 1.4, 0.7, 'v_shoe')                   # talon
        m.mirror_group(None)

    m.bone('torse', b, [0, 16, 0])
    t = 'torse'
    if homme:
        m.cube(t, [-2.5 * k, 15.8, -1.5], [5.0 * k, 3.8, 3.0], 'v_robe')
        m.cube(t, [-3.0 * k, 19.4, -1.7], [6.0 * k, 4.2, 3.4], 'v_robe')
        m.cube(t, [-3.2 * k, 23.0, -1.6], [6.4 * k, 1.4, 3.2], 'v_robe')
    else:
        m.cube(t, [-2.1 * k, 15.8, -1.3], [4.2 * k, 3.6, 2.6], 'v_robe')
        m.cube(t, [-2.8 * k, 19.2, -1.55], [5.6 * k, 4.4, 3.1], 'v_robe')
        m.cube(t, [-3.0 * k, 23.0, -1.45], [6.0 * k, 1.4, 2.9], 'v_robe')
        m.cube(t, [-2.1 * k, 20.0, -2.05], [4.2 * k, 2.4, 0.6], 'v_robe')            # poitrine

    m.bone('cou', t, [0, 24.4, -0.1])
    m.cube('cou', [-0.85, 24.0, -0.95], [1.7, 2.4, 1.7], 'v_skin')
    m.bone('tete', 'cou', [0, 26.0, -0.2])
    h = 'tete'
    lt = 4.8 if homme else 4.6
    m.cube(h, [-lt / 2, 26.6, -2.45], [lt, 4.8, 4.5], 'v_skin')
    m.cube(h, [-1.6, 25.7, -2.35], [3.2, 1.1, 3.3], 'v_skin')                     # menton
    m.cube(h, [-0.3, 27.4, -2.85], [0.6, 1.3, 0.45], 'v_skin')                    # nez
    for s in (1, -1):
        m.mirror_group('oeil')
        # yeux en amande un peu brides : regard de vampire, l'iris s'allume
        box(m, h, s, 0.45, 28.4, -2.55, 1.35, 0.7, 0.2, 'v_eye', pivot=P(s, 1.1, 28.8, -2.55), rotation=[0, 0, s * 9])
        box(m, h, s, 0.35, 29.4, -2.57, 1.6, 0.3, 0.2, 'v_brow', pivot=P(s, 1.2, 29.6, -2.55), rotation=[0, 0, s * -10])
        m.mirror_group(None)
    m.bone('machoire', h, [0, 26.6, -1.6])
    m.cube('machoire', [-0.55, 26.75, -2.55], [1.1, 0.32, 0.2], 'v_lip')
    for s in (1, -1):
        box(m, 'machoire', s, 0.3, 26.35, -2.5, 0.22, 0.45, 0.15, 'v_fang')          # crocs

    ax = 3.0 * k + 0.2
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(a, t, P(s, ax, 23.4, 0), [14, 0, s * -8])
        m.bone(f, a, P(s, ax + 0.3, 19.0, 0), [34, 0, s * 4])
        m.bone(mn, f, P(s, ax + 0.3, 14.6, 0))
        m.mirror_group('bras')
        box(m, a, s, ax - 0.8, 18.8, -0.95, 1.9, 5.0, 1.9, 'v_robe')
        box(m, f, s, ax - 0.55, 14.6, -0.85, 1.7, 4.6, 1.7, 'v_robe')
        box(m, mn, s, ax - 0.35, 12.9, -0.6, 1.25, 1.9, 1.2, 'v_skin')
        m.mirror_group(None)
    m.bone('arme', 'main_r', [-(ax + 0.3), 13.6, 0])
    m.bone('arme_g', 'main_l', [ax + 0.3, 13.6, 0])
    return dict(k=k, ax=ax, hx=hx)


# ====================================================================== pieces communes
def cloche(m, haut, bas, r_haut, r_bas, mat, n=12, ouverture=0, mat_ouv=None, mat_devant=None, ep=0.35, bone='bassin', z0=0.0,
           arc=(0, 360), mat_dedans=None):
    """Jupe (ou cape) en cloche : n pans inclines qui s'evasent du haut vers le bas, comme du tissu qui tombe.
    ouverture : demi-angle (degres) de la fente devant ; mat_ouv : jupon visible dans la fente.
    arc : portion de cercle couverte (0 = devant, 180 = dos) ; mat_dedans : doublure (pan double a l'interieur)."""
    H = haut - bas
    corde = 2 * r_bas * math.sin(math.pi / n) * 1.18
    a0, a1 = arc
    pas = 360.0 / n
    a = a0 + pas / 2
    while a < a1:
        r = math.radians(a)
        dx, dz = math.sin(r), -math.cos(r)
        devant = abs(((a + 180) % 360) - 180) < ouverture
        st = [dx * r_haut, haut, z0 + dz * r_haut]
        en = [dx * r_bas, bas, z0 + dz * r_bas]
        d = [en[i] - st[i] for i in range(3)]
        L = math.sqrt(sum(x * x for x in d))
        if devant:
            if mat_ouv:
                st2 = [dx * (r_haut - 0.5), haut, z0 + dz * (r_haut - 0.5)]
                m.segment(bone, st2, [dx * (r_bas - r_haut), -H, dz * (r_bas - r_haut)], L, corde, ep, mat_ouv)
        else:
            mm = mat_devant if (mat_devant and abs(((a + 180) % 360) - 180) < 70) else mat
            m.segment(bone, st, d, L, corde, ep, mm)
            if mat_dedans:
                st2 = [dx * (r_haut - 0.36), haut - 0.2, z0 + dz * (r_haut - 0.36)]
                m.segment(bone, st2, [dx * (r_bas - r_haut), -H, dz * (r_bas - r_haut)], L - 0.2, corde, ep, mat_dedans)
        a += pas


def cape_cloche(m, r_haut, r_bas, bas, haut=23.8, z0=0.4, arc=(70, 290), pointes=False, n=14):
    """Manteau en cloche : couvre les cotes et le dos, doublure visible ; os 'cape' pour le faire flotter."""
    m.bone('cape', 'torse', [0, haut, z0])
    cloche(m, haut, bas, r_haut, r_bas, 'v_cape', n=n, arc=arc, bone='cape', z0=z0, mat_dedans='v_cape_in')
    if pointes:
        # bord en ailes de chauve-souris : une pointe sous chaque pan
        pas = 360.0 / n
        a = arc[0] + pas / 2
        while a < arc[1]:
            r = math.radians(a)
            p = [math.sin(r) * (r_bas + 0.1), bas + 0.4, z0 - math.cos(r) * (r_bas + 0.1)]
            m.segment('cape', p, [math.sin(r) * 0.25, -1, -math.cos(r) * 0.25], 2.2, 1.0, 0.35, 'v_cape')
            a += pas
    for s in (1, -1):
        box(m, 'torse', s, 1.6, 23.4, -1.9, 2.0, 1.2, 3.9, 'v_cape')


def capeline(m, larg, haut=24.2, long_=3.6, mat='v_cape'):
    """Petite pelerine sur les epaules (Ravena, Mordred)."""
    t = 'torse'
    for i in range(2):
        lw = larg + i * 1.2
        y = haut - (i + 1) * long_ / 2
        m.cube(t, [-lw / 2, y, -2.3 - i * 0.4], [lw, long_ / 2 + 0.2, 0.35], mat)
        m.cube(t, [-lw / 2, y, 1.7 + i * 0.4], [lw, long_ / 2 + 0.2, 0.35], mat)
        for s in (1, -1):
            box(m, t, s, lw / 2 - 0.35, y, -2.3 - i * 0.4, 0.35, long_ / 2 + 0.2, 4.35 + i * 0.8, mat)


def haut_col(m, larg, haut, mat_dehors, mat_dedans, evase=12):
    """Col montant derriere la tete (dans le torse : ne suit pas la tete)."""
    t = 'torse'
    for s in (1, -1):
        box(m, t, s, 0.2, 23.6, 1.3, larg / 2, haut, 0.3, mat_dehors, pivot=P(s, 0, 23.6, 1.3), rotation=[-14, s * -evase, s * -10])
        box(m, t, s, 0.2, 23.7, 1.0, larg / 2 - 0.2, haut - 0.2, 0.3, mat_dedans, pivot=P(s, 0, 23.6, 1.3), rotation=[-14, s * -evase, s * -10])
        box(m, t, s, 1.6, 23.6, -1.0, 0.3, haut * 0.6, 2.4, mat_dehors, pivot=P(s, 1.6, 23.6, 0), rotation=[0, 0, s * -14])


def jabot(m, y=23.6, n=3, larg=1.6):
    """Jabot de dentelle blanche en cascade sous le menton."""
    t = 'torse'
    for i in range(n):
        lw = larg - i * 0.25
        m.cube(t, [-lw / 2, y - 1.0 - i * 1.0, -2.25 - i * 0.12], [lw, 1.1, 0.4], 'v_lace')


def poignets(m, d, taille=1.0):
    ax = d['ax']
    for s in (1, -1):
        box(m, 'avbras_' + cote(s), s, ax - 0.6 - 0.1 * taille, 14.5, -0.9 - 0.1 * taille, 1.8 + 0.2 * taille,
            0.6 * taille, 1.8 + 0.2 * taille, 'v_lace')


def griffes(m, d, mat='v_claw', longueur=1.2):
    ax = d['ax']
    for s in (1, -1):
        for i in range(4):
            z = -0.6 + i * 0.4
            m.segment('main_' + cote(s), P(s, ax + 0.05, 12.9, z), [s * 0.1, -1, -0.15], longueur, 0.22, 0.22, mat)


def cheveux_dessus(m, mat='v_hair', frange=False, raie=True):
    h = 'tete'
    m.cube(h, [-2.55, 30.5, -2.7], [5.1, 1.3, 5.0], mat)
    m.cube(h, [-2.6, 26.6, 0.3], [5.2, 4.8, 2.0], mat)
    for s in (1, -1):
        box(m, h, s, 2.15, 27.4, -2.5, 0.5, 3.6, 2.9, mat)
    if frange:
        m.cube(h, [-2.5, 29.6, -2.9], [5.0, 1.2, 0.45], mat)
    elif raie:
        m.cube(h, [-2.45, 30.0, -2.85], [3.4, 0.9, 0.5], mat, pivot=[0, 30.4, -2.6], rotation=[0, 0, -8])


def cheveux_longs(m, bas, larg, mat='v_hair', ondule=True, devant=True):
    """Longs cheveux : le haut suit la tete, la longueur (os 'cheveux') suit le dos."""
    m.bone('cheveux', 'torse', [0, 26.0, 1.6])
    c = 'cheveux'
    m.cube(c, [-larg / 2, bas, 1.3], [larg, 26.4 - bas, 1.5], mat)
    if ondule:
        for i in range(int((26 - bas) / 2.6)):
            y = 25.2 - i * 2.6
            for s in (1, -1):
                box(m, c, s, larg / 2 - 0.6 + (0.3 if i % 2 else 0), y - 1.6, 1.2, 0.7, 1.8, 1.4, mat)
        # pointes ondulees en bas
        for i in range(4):
            x = -larg / 2 + larg * (i + 0.5) / 4
            m.cube(c, [x - 0.6, bas - 1.4 - (i % 2) * 0.6, 1.4], [1.2, 1.6, 1.2], mat)
    if devant:
        for s in (1, -1):
            # meches qui tombent devant les epaules
            m.segment('tete', P(s, 2.4, 28.6, -1.2), [s * 0.12, -1, 0.05], 5.6, 1.0, 1.2, mat)
            m.segment('torse', P(s, 2.6, 24.2, -1.2), [s * 0.06, -1, 0.0], 26.0 - bas - 6.0 if bas < 18 else 3, 1.1, 1.1, mat)


# ====================================================================== les sept
def lilispera(m, d):
    k, ax = d['k'], d['ax']
    t, h = 'torse', 'tete'
    # chignon gris bas et boucles, rose rouge piquee sur le cote
    cheveux_dessus(m, raie=True)
    m.cube(h, [-1.8, 27.0, 1.8], [3.6, 3.2, 1.6], 'v_hair')                       # chignon
    for s in (1, -1):
        m.segment(h, P(s, 2.4, 28.8, -1.6), [s * 0.1, -1, 0.1], 3.4, 0.8, 0.8, 'v_hair')   # anglaises
        box(m, h, s, 2.45, 25.8, -1.2, 0.3, 0.9, 0.3, 'v_gem')                       # pendants rouges
    m.cube(h, [1.6, 30.2, -1.6], [1.6, 1.6, 1.6], 'v_rose')
    m.cube(h, [2.1, 29.8, -0.4], [1.2, 0.5, 1.4], 'v_leaf')
    # ras-du-cou rouge et pendentif
    m.cube('cou', [-1.0, 24.4, -1.1], [2.0, 0.6, 2.0], 'v_robe2')
    m.cube(t, [-0.3, 22.6, -2.2], [0.6, 0.9, 0.3], 'v_gem')
    # corsage noir, corset rouge lace d'or au milieu, roses au decollete
    m.cube(t, [-1.2, 15.6, -1.85], [2.4, 5.2, 0.4], 'v_robe2')
    for y in (16.4, 17.6, 18.8, 20.0):
        m.cube(t, [-0.9, y, -2.0], [1.8, 0.25, 0.2], 'v_metal')
    for s in (1, -1):
        box(m, t, s, 1.0, 21.8, -2.45, 1.1, 1.1, 0.5, 'v_rose')
        box(m, t, s, 1.0, 15.6, -1.95, 0.4, 5.6, 0.3, 'v_metal')                    # filets d'or
    # manches bouffantes puis evasees, volants rouges
    for s in (1, -1):
        a, f = 'bras_' + cote(s), 'avbras_' + cote(s)
        box(m, a, s, ax - 1.3, 20.4, -1.45, 2.9, 3.6, 2.9, 'v_robe')
        box(m, a, s, ax - 1.15, 20.1, -1.3, 2.6, 0.5, 2.6, 'v_robe2')
        box(m, f, s, ax - 0.85, 15.2, -1.15, 2.3, 2.4, 2.3, 'v_robe')
        box(m, f, s, ax - 1.05, 14.3, -1.35, 2.7, 1.0, 2.7, 'v_robe2')
    # grande robe a cloche : noire, pan du milieu rouge, volants noirs, roses
    cloche(m, 15.6, 0.4, 2.3, 6.0, 'v_brode', n=14, ouverture=22, mat_ouv='v_robe2')
    cloche(m, 1.4, 0.0, 6.0, 6.5, 'v_robe2', n=14, ep=0.5)                          # volant rouge en bas
    b = 'bassin'
    for a, y in ((-30, 12.0), (30, 11.0), (-34, 6.6), (34, 7.6), (-34, 1.8), (34, 2.0), (-70, 3.6), (70, 4.0), (-100, 1.6), (100, 1.8)):
        r = math.radians(a)
        rr = 2.3 + (6.0 - 2.3) * (15.6 - y) / 15.2 + 0.35
        x, z = math.sin(r) * rr, -math.cos(r) * rr
        m.cube(b, [x - 0.7, y - 0.7, z - 0.5], [1.4, 1.4, 0.8], 'v_rose')
        m.cube(b, [x + 0.4, y - 0.9, z - 0.3], [0.8, 0.5, 0.5], 'v_leaf')
    # ombrelle noire bordee de dentelle rouge, tenue dans la main gauche
    m.bone('ombrelle', 'main_l', [ax + 0.3, 13.6, 0])
    o = 'ombrelle'
    x0 = ax + 0.3
    m.cube(o, [x0 - 0.2, 9.0, -0.2], [0.4, 24.0, 0.4], 'v_metal')
    m.cube(o, [x0 - 0.35, 12.4, -0.35], [0.7, 2.6, 0.7], 'v_robe')                  # poignee
    C = [x0, 33.0, 0]
    for i in range(8):
        a = i * math.pi / 4
        m.segment(o, C, [math.cos(a), -0.42, math.sin(a)], 7.6, 5.6, 0.3, 'v_ombrelle')
    m.cube(o, [x0 - 0.3, 33.0, -0.3], [0.6, 1.6, 0.6], 'v_metal')
    m.cube(o, [x0 - 0.7, 32.8, -0.7], [1.4, 0.6, 1.4], 'v_robe2')


def lyssandra(m, d):
    k, ax = d['k'], d['ax']
    t, h = 'torse', 'tete'
    # carre noir lisse a frange droite
    cheveux_dessus(m, frange=True)
    for s in (1, -1):
        box(m, h, s, 2.2, 24.6, -2.6, 0.6, 5.6, 4.6, 'v_hair')
    m.cube(h, [-2.6, 24.6, 1.6], [5.2, 6.0, 1.0], 'v_hair')
    # rubis au col, decollete brode d'or
    m.cube(t, [-0.7, 21.6, -2.5], [1.4, 1.4, 0.5], 'v_gem')
    m.cube(t, [-2.65 * k, 15.6, -1.85], [5.3 * k, 6.0, 0.4], 'v_brode')
    for y in (16.2, 17.4, 18.6):
        m.cube(t, [-1.1, y, -2.05], [2.2, 0.25, 0.2], 'v_metal')
    # epaulettes pointues et immense col en eventail (rouge brode d'or, pointes d'or)
    for s in (1, -1):
        a = 'bras_' + cote(s)
        box(m, a, s, ax - 1.6, 22.8, -1.8, 3.4, 1.2, 3.6, 'v_brode', pivot=P(s, ax, 23.4, 0), rotation=[0, 0, s * 18])
        m.horn(a, P(s, ax + 1.4, 24.2, 0), [s * 0.5, 1, 0], 2.4, 0.9, 'v_metal', parts=2)
    for i in range(13):
        ang = -72 + i * 12
        r = math.radians(ang)
        L = 7.2 - abs(ang) / 40.0
        st = [math.sin(r) * 1.0, 24.2, 1.5]
        dr = [math.sin(r), math.cos(r), 0.22]
        _, fin = m.segment(t, st, dr, L, 2.2, 0.3, 'v_brode')
        m.segment(t, [st[0], st[1], st[2] - 0.3], dr, L - 0.4, 2.0, 0.3, 'v_robe2')
        m.horn(t, fin, dr, 1.6, 0.6, 'v_metal', parts=2)
    # robe longue rouge brodee de runes, fendue jusqu'a la cuisse (la jambe passe devant)
    cloche(m, 15.6, 0.2, 2.2, 3.8, 'v_brode', n=12, ouverture=16)
    m.segment('bassin', [-0.9, 15.4, -2.25], [-0.25, -15.2, -1.4], 15.3, 1.6, 0.35, 'v_brode2')   # pan central brode (a cote de la fente)
    # manches tres larges, evasees, ourlees d'or ; longues griffes rouges
    for s in (1, -1):
        f = 'avbras_' + cote(s)
        box(m, f, s, ax - 0.9, 15.6, -1.1, 2.4, 2.6, 2.2, 'v_brode')
        box(m, f, s, ax - 1.1, 12.6, -1.0, 2.8, 3.2, 2.0, 'v_brode', pivot=P(s, ax, 15.6, 0), rotation=[-10, 0, s * 6])
        box(m, f, s, ax - 1.2, 12.3, -1.1, 3.0, 0.4, 2.2, 'v_metal', pivot=P(s, ax, 15.6, 0), rotation=[-10, 0, s * 6])
    griffes(m, d, longueur=1.6)


def vermilia(m, d):
    k, ax = d['k'], d['ax']
    t, h = 'torse', 'tete'
    cheveux_dessus(m, raie=True)
    cheveux_longs(m, 11.0, 5.6, ondule=True)
    for s in (1, -1):
        box(m, h, s, 2.45, 25.6, -1.2, 0.3, 1.0, 0.3, 'v_metal')                    # pendants
    # robe noire croisee brodee de violet, haut col, broche de rubis
    m.cube('cou', [-1.1, 24.2, -1.2], [2.2, 1.4, 2.2], 'v_robe')
    m.cube(t, [-0.5, 23.0, -2.3], [1.0, 1.0, 0.4], 'v_gem')
    m.cube(t, [-0.3, 15.6, -1.95], [0.6, 7.4, 0.4], 'v_brode2', pivot=[0, 19, -1.9], rotation=[0, 0, 14])
    m.cube(t, [1.0, 16.6, -2.2], [1.0, 0.9, 0.4], 'v_gem')                          # agrafe de taille
    cloche(m, 15.6, 0.2, 2.2, 3.6, 'v_robe', n=12, ouverture=16)
    for s in (1, -1):
        r = math.radians(s * 17)
        m.segment('bassin', [math.sin(r) * 2.4, 15.4, -math.cos(r) * 2.4], [math.sin(r) * 1.4, -15.2, -math.cos(r) * 1.4], 15.3, 0.6, 0.4, 'v_brode2')
    poignets(m, d)
    # grande cape noire doublee de violet, bord en ailes de chauve-souris
    cape_cloche(m, 3.4, 8.0, 2.6, pointes=True)


def sanguina(m, d):
    k, ax = d['k'], d['ax']
    t, h = 'torse', 'tete'
    cheveux_dessus(m, raie=False)
    m.cube(h, [-1.4, 30.0, -2.85], [2.8, 0.9, 0.45], 'v_hair')                     # raie au milieu
    cheveux_longs(m, 12.0, 6.4, ondule=True)
    # couronne noire a pointes et rubis
    m.cube(h, [-2.7, 31.2, -2.8], [5.4, 0.9, 5.2], 'v_metal')
    for i, (x, L) in enumerate(((-2.0, 1.4), (-1.0, 2.0), (0.0, 3.0), (1.0, 2.0), (2.0, 1.4))):
        m.horn(h, [x, 31.9, -2.6], [x * 0.08, 1, 0], L, 0.7, 'v_metal', parts=2)
    for x in (-1.6, 0.0, 1.6):
        m.cube(h, [x - 0.35, 31.3, -3.0], [0.7, 0.7, 0.3], 'v_gem')
    # jabot blanc, collier de rubis, robe violette brodee d'argent
    jabot(m, 23.8, n=3, larg=2.2)
    m.cube(t, [-0.35, 19.8, -2.55], [0.7, 0.9, 0.35], 'v_gem')
    for s in (1, -1):
        box(m, t, s, 1.5, 22.8, -2.2, 0.6, 0.6, 0.3, 'v_gem')
    m.cube(t, [-2.2 * k, 15.6, -1.75], [4.4 * k, 4.0, 0.4], 'v_brode')
    cloche(m, 15.6, 0.0, 2.3, 4.2, 'v_brode', n=12, ouverture=12, mat_ouv='v_skin')
    poignets(m, d, 1.2)
    # manteau royal noir double de rouge, tres large, jusqu'au sol (traine) ; haut col violet brode
    cape_cloche(m, 3.4, 9.0, 0.0, arc=(60, 300), n=16)
    haut_col(m, 6.0, 5.6, 'v_brode', 'v_brode')
    for s in (1, -1):
        box(m, t, s, 1.8, 23.4, -2.1, 1.8, 1.4, 4.0, 'v_brode')                    # epaules brodees
        box(m, t, s, 2.6, 24.0, -1.4, 0.6, 0.6, 0.4, 'v_gem')


def mordred(m, d):
    k, ax = d['k'], d['ax']
    t, h, b = 'torse', 'tete', 'bassin'
    cheveux_dessus(m, raie=True)
    m.cube(h, [-2.6, 29.4, -2.85], [1.6, 1.4, 0.45], 'v_hair')
    m.segment(h, [-0.8, 29.4, -2.9], [-0.1, -1, -0.1], 3.0, 0.7, 0.5, 'v_hair')     # meche sur le front
    m.segment(h, [0, 28.0, 2.2], [0, -1, 0.35], 5.0, 1.0, 1.0, 'v_hair')            # queue de cheval
    # gilet noir a brandebourgs d'argent, jabot blanc a gemme bleue
    m.cube(t, [-1.4, 15.6, -1.95], [2.8, 7.6, 0.4], 'v_bas')
    for y in (16.6, 18.0, 19.4, 20.8):
        m.cube(t, [-1.0, y, -2.1], [2.0, 0.3, 0.2], 'v_lace')
    jabot(m, 24.0, n=3, larg=1.8)
    m.cube(t, [-0.35, 23.0, -2.65], [0.7, 0.7, 0.3], 'v_gem')
    # redingote longue brodee d'argent, doublee de violet, ouverte devant
    for s in (1, -1):
        box(m, t, s, 1.3, 15.4, -2.0, 1.9 * k, 8.4, 0.45, 'v_brode')               # revers
        box(m, t, s, 0.9, 21.6, -2.3, 1.3, 2.4, 0.3, 'v_brode', pivot=P(s, 1.4, 22.6, -2.2), rotation=[0, 0, s * 22])
    m.cube(t, [-3.3 * k, 15.4, 1.55], [6.6 * k, 8.6, 0.4], 'v_brode')
    cloche(m, 15.6, 2.6, 2.5, 4.0, 'v_brode', n=12, ouverture=28, mat_dedans='v_robe2')
    # pelerine courte et haut col de la redingote
    capeline(m, 7.0, mat='v_brode')
    haut_col(m, 4.4, 3.0, 'v_brode', 'v_robe2', evase=6)
    # manchettes brodees, poignets de dentelle
    for s in (1, -1):
        box(m, 'avbras_' + cote(s), s, ax - 1.0, 14.4, -1.25, 2.6, 2.0, 2.6, 'v_brode')
    poignets(m, d, 0.8)
    # canne noire a pommeau d'or, main droite
    m.bone('canne', 'main_r', [-(ax + 0.3), 13.6, 0])
    x0 = -(ax + 0.3)
    m.cube('canne', [x0 - 0.25, 0.0, -1.0], [0.5, 13.0, 0.5], 'v_shoe')
    m.cube('canne', [x0 - 0.55, 12.8, -1.3], [1.1, 1.6, 1.1], 'v_metal')
    m.cube('canne', [x0 - 0.3, -0.2, -1.05], [0.6, 0.5, 0.6], 'v_metal')


def ravena(m, d):
    k, ax = d['k'], d['ax']
    t, h = 'torse', 'tete'
    # cheveux noirs mi-longs ondules, raie de cote
    cheveux_dessus(m, raie=True)
    for s in (1, -1):
        box(m, h, s, 2.2, 24.4, -2.2, 0.9, 5.0, 3.6, 'v_hair')
        box(m, h, s, 2.6, 24.0, -1.6, 0.8, 1.6, 2.6, 'v_hair')
    m.cube(h, [-2.7, 24.2, 1.2], [5.4, 6.0, 1.4], 'v_hair')
    # robe sombre moulante brodee de lilas, decollete
    m.cube(t, [-2.25 * k, 15.6, -1.8], [4.5 * k, 7.4, 0.4], 'v_brode')
    cloche(m, 15.6, 0.0, 2.2, 3.0, 'v_brode', n=12)
    for s in (1, -1):
        box(m, 'avbras_' + cote(s), s, ax - 0.7, 14.4, -1.0, 2.0, 4.6, 2.0, 'v_brode')
    # cape noire a haut col rouge, pelerine, broche de rubis
    cape_cloche(m, 3.4, 7.6, 0.4, arc=(64, 296))
    capeline(m, 7.4)
    haut_col(m, 4.8, 3.6, 'v_cape_in', 'v_cape_in', evase=4)
    m.cube(t, [-0.55, 23.0, -2.85], [1.1, 1.1, 0.4], 'v_gem')
    m.cube(t, [-0.75, 22.8, -2.65], [1.5, 1.5, 0.3], 'v_metal')


def maximilien(m, d):
    k, ax = d['k'], d['ax']
    t, h, b = 'torse', 'tete', 'bassin'
    # cheveux noirs plaques en arriere, une meche
    m.cube(h, [-2.6, 30.4, -2.6], [5.2, 1.4, 4.9], 'v_hair')
    m.cube(h, [-2.65, 26.8, 0.4], [5.3, 4.4, 1.9], 'v_hair')
    for s in (1, -1):
        box(m, h, s, 2.2, 28.0, -1.8, 0.5, 2.8, 2.4, 'v_hair')
    m.cube(h, [-2.55, 30.1, -2.85], [5.1, 1.2, 1.4], 'v_hair')
    m.segment(h, [0.8, 30.4, -2.9], [0.2, -1, -0.15], 2.2, 0.6, 0.4, 'v_hair')
    # chemise noire, cravate, collier de perles
    m.cube(t, [-1.1, 18.0, -1.95], [2.2, 6.0, 0.4], 'v_robe2')
    m.cube(t, [-0.35, 17.6, -2.15], [0.7, 6.0, 0.3], 'v_bas')
    m.cube(t, [-0.55, 22.9, -2.3], [1.1, 0.9, 0.4], 'v_bas')
    for i in range(9):
        a = math.radians(-60 + i * 15)
        m.cube(t, [math.sin(a) * 1.8 - 0.25, 22.6 - math.cos(a) * 1.4 + 1.4 - 0.25, -2.5], [0.5, 0.5, 0.4], 'v_perle')
    # veste longue noire brodee d'argent, revers, pochette rouge
    for s in (1, -1):
        box(m, t, s, 1.1, 15.4, -2.0, 2.2 * k, 8.4, 0.45, 'v_brode')
        box(m, t, s, 0.8, 20.6, -2.35, 1.4, 3.2, 0.3, 'v_brode', pivot=P(s, 1.2, 22.4, -2.2), rotation=[0, 0, s * 20])
    m.cube(t, [1.7, 20.6, -2.5], [1.0, 0.8, 0.3], 'v_gem')
    m.cube(t, [-3.3 * k, 15.4, 1.55], [6.6 * k, 8.6, 0.4], 'v_robe')
    H = 15.6 - 9.2
    ext = 5.8 * k
    m.cube(b, [-ext / 2 - 0.1, 9.2, 1.9], [ext + 0.2, H, 0.4], 'v_robe')
    for s in (1, -1):
        box(m, b, s, ext / 2, 9.2, -1.9, 0.4, H, 4.2, 'v_robe')
        box(m, b, s, 0.6, 9.2, -2.3, ext / 2 - 0.6, H, 0.4, 'v_brode')
    for s in (1, -1):
        box(m, 'avbras_' + cote(s), s, ax - 0.85, 14.4, -1.15, 2.3, 1.6, 2.3, 'v_brode')
    # bagues
    for s in (1, -1):
        box(m, 'main_' + cote(s), s, ax - 0.55, 13.0, -0.85, 1.7, 0.4, 0.5, 'v_metal')


KITS = {'lilispera': lilispera, 'lyssandra': lyssandra, 'vermilia': vermilia, 'sanguina': sanguina,
        'mordred': mordred, 'ravena': ravena, 'maximilien': maximilien}
# tailles de la fiche du roman, en metres (le modele de base mesure 1,96 m)
TAILLE = {'lilispera': 1.68, 'lyssandra': 1.70, 'vermilia': 1.78, 'sanguina': 1.75, 'mordred': 1.75,
          'ravena': 1.72, 'maximilien': 1.83}
ECHELLE = {q: TAILLE[q] / 1.96 * 1.05 for q in TAILLE}
PEAU_JAMBES = {'lyssandra': 'v_skin', 'vermilia': 'v_skin', 'sanguina': 'v_skin'}


def build(qui):
    m = Model('vampire_' + qui)
    d = corps(m, qui in HOMMES, PEAU_JAMBES.get(qui, 'v_bas'))
    KITS[qui](m, d)
    e = ECHELLE[qui]
    for bn in m.bones:
        bn.pivot = [x * e for x in bn.pivot]
        for c in bn.cubes:
            c.origin = [x * e for x in c.origin]
            c.size = [x * e for x in c.size]
            if c.pivot:
                c.pivot = [x * e for x in c.pivot]
    return chanfrein(m, sauf=MV.VIVES)
