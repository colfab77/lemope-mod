"""Le peuple des Grues de lumiere (les Gruides) : grands echassiers nobles, maitres de la magie de lumiere.

Creatures fines et tres grandes, long cou, long bec, longues pattes nues. Plumage blanc (ou rose pour le
flamant), tissus blancs brodes d'un soleil, et des plumes de vol en METAL PRECIEUX qui disent le rang :
- cuivre (le peuple) : Lancier de Cuivre (heron), Scribe de Cuivre (ibis) ;
- argent (la noblesse) : Gardien d'Argent (cigogne), Oracle d'Argent (flamant) ;
- or (la haute cour) : Paladin d'Or (grue royale couronnee), le Souverain de l'Aube (grande grue blanche).

Meme squelette que les fennecs et les felins (memes noms d'os : les animations se partagent).
Les oreilles sont les huppes (aigrettes, couronne de soies), la queue est le bouffant de plumes,
la machoire est la mandibule du bas, les bras sont les ailes (les remiges pendent comme de longues manches).

Unites : pixels (16 = un bloc). Sol a y = 0, avant vers -Z, cote +1 = os '_l'.
"""
import math
import chemins  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, fuseau, ovoide
import matieres_grues as MG

# ------------------------------------------------------------------ especes
#   cou : allonge du cou ; bec : (longueur, epaisseur, forme) ; huppe ; tete : (largeur, hauteur, longueur)
ESPECES = {
    'heron': dict(cou=1.15, bec=(7.0, 1.05, 'droit'), huppe='aigrettes', tete=(2.6, 2.4, 3.6), peau=False),
    'ibis': dict(cou=0.95, bec=(7.2, 0.9, 'courbe'), huppe=None, tete=(2.5, 2.3, 3.2), peau=True),
    'cigogne': dict(cou=0.95, bec=(6.6, 1.35, 'fort'), huppe=None, tete=(2.8, 2.6, 3.6), peau=False),
    'flamant': dict(cou=1.3, bec=(5.4, 1.5, 'coude'), huppe=None, tete=(2.5, 2.4, 3.0), peau=False),
    'grue_couronnee': dict(cou=1.0, bec=(3.4, 1.15, 'court'), huppe='couronne', tete=(2.8, 2.6, 3.4), peau=False),
    'grue': dict(cou=1.15, bec=(5.0, 1.05, 'droit'), huppe='calotte', tete=(2.8, 2.6, 3.6), peau=False),
}

# rang : espece, metal, echelle, nom affiche
RANGS = {
    'heron_lancier': ('heron', 'cuivre', 1.0, 'Lancier de Cuivre (heron)'),
    'ibis_scribe': ('ibis', 'cuivre', 0.96, 'Scribe de Cuivre (ibis)'),
    'cigogne_gardien': ('cigogne', 'argent', 1.04, "Gardien d'Argent (cigogne)"),
    'flamant_oracle': ('flamant', 'argent', 1.02, "Oracle d'Argent (flamant)"),
    'paladin': ('grue_couronnee', 'or', 1.08, "Paladin d'Or (grue royale)"),
    'souverain': ('grue', 'or', 1.16, "Le Souverain de l'Aube (grande grue)"),
}
CLASSES = list(RANGS)


def cote(s):
    return 'l' if s > 0 else 'r'


# ====================================================================== bec
def bec(m, bone, depart, L, ep, forme, bas=False):
    """Bec fait de troncons de plus en plus fins ; le dernier troncon a la couleur du bout."""
    n = 5 if forme in ('courbe', 'coude') else 4
    p = list(depart)
    if bas:
        ep *= 0.78
    for i in range(n):
        t = i / n
        if forme == 'courbe':
            d = [0, -0.12 - 0.42 * t, -1]
        elif forme == 'coude':
            d = [0, -0.05, -1] if t < 0.45 else [0, -1.25, -1]
        else:
            d = [0, -0.08 - (0.06 if bas else 0), -1]
        w = ep * (1 - 0.7 * t) * (1.25 if forme == 'fort' else 1.0)
        h = ep * (1 - 0.6 * t) * (1.0 if forme != 'coude' else 1.15)
        mat = 'p_bec_bout' if i == n - 1 or (forme == 'coude' and t >= 0.55) else 'p_bec'
        if forme == 'droit' and bas:
            mat = 'p_bec'
        seg = L / n
        _, fin = m.segment(bone, p, d, seg + 0.35, max(0.3, w), max(0.3, h), mat)
        k = seg / (seg + 0.35)
        p = [p[j] + (fin[j] - p[j]) * k for j in range(3)]
    return p


# ====================================================================== corps
def corps(m, esp):
    E = ESPECES[esp]
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 19, 1])
    b = 'bassin'
    ovoide(m, b, [0, 16.4, 3.0], [0, 22.2, 0.6], 2.7, 'p_plume', n=4, ep=1.1)

    # ------------------------------------------------------------------ longues pattes nues (le « genou » qui plie en arriere)
    hx = 1.5
    for s in (1, -1):
        c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(c, b, P(s, hx, 19.0, 1.0))
        m.bone(t, c, P(s, hx, 14.6, -0.5))
        m.bone(p, t, P(s, hx, 8.0, 1.5))
        m.mirror_group('jambe')
        fuseau(m, c, P(s, hx, 19.6, 1.4), P(s, hx, 14.2, -0.5), 2.6, 1.5, 'p_plume', n=2, ep=1.1)
        m.segment(t, P(s, hx, 14.8, -0.5), [0, -6.6, 2.0], 7.0, 0.8, 0.8, 'p_patte')
        m.cube(t, P(s, hx - 0.6, 7.5, 0.9) if s > 0 else [-hx - 0.6, 7.5, 0.9], [1.2, 1.1, 1.2], 'p_patte')
        m.segment(p, P(s, hx, 8.0, 1.5), [0, -7.4, -1.7], 7.6, 0.75, 0.75, 'p_patte')
        for ang, L in ((-30, 3.0), (0, 3.8), (30, 3.0)):
            a = math.radians(ang)
            m.segment(p, P(s, hx, 0.3, -0.2), [s * math.sin(a), 0, -math.cos(a)], L, 0.5, 0.4, 'p_patte')
        m.segment(p, P(s, hx, 0.3, 0.1), [0, 0.05, 1], 1.8, 0.45, 0.4, 'p_patte')
        m.mirror_group(None)

    # ------------------------------------------------------------------ torse : poitrail bombe, dos droit
    m.bone('torse', b, [0, 21.0, 1.0], [-4, 0, 0])
    t = 'torse'
    ovoide(m, t, [0, 19.6, 1.4], [0, 30.0, -0.2], 3.1, 'p_plume', n=5, ep=1.15)
    ovoide(m, t, [0, 21.0, 0.1], [0, 29.4, -1.1], 2.6, 'p_ventre', n=4, ep=1.0)

    # ------------------------------------------------------------------ cou en S et tete
    kc = E['cou']
    y0 = 28.6
    m.bone('cou', t, [0, y0, -0.4], [0, 0, 0])
    a = [0, y0, -0.4]
    bm = [0, y0 + 4.2 * kc, 1.3]
    c_ = [0, y0 + 8.8 * kc, -1.2]
    mat_haut = 'p_peau' if E['peau'] else ('p_plume2' if esp == 'grue' else 'p_plume')
    fuseau(m, 'cou', a, bm, 2.3, 1.5, 'p_plume', n=2, ep=1.0)
    fuseau(m, 'cou', bm, c_, 1.5, 1.2, mat_haut, n=2, ep=1.0)
    m.bone('tete', 'cou', list(c_))
    h = 'tete'
    tw, th, tl = E['tete']
    cy = c_[1] + 0.6
    tz = c_[2] - 0.2
    mat_tete = 'p_peau' if E['peau'] else 'p_plume'
    m.cube(h, [-tw / 2, cy - th / 2, tz - tl + 0.8], [tw, th, tl], mat_tete)
    m.cube(h, [-tw / 2 + 0.3, cy + th / 2 - 0.2, tz - tl + 1.2], [tw - 0.6, 0.7, tl - 1.0], mat_tete)
    avant = tz - tl + 0.8
    # yeux sur les cotes (lumineux, or)
    for s in (1, -1):
        m.mirror_group('oeil')
        box(m, h, s, tw / 2 - 0.15, cy + 0.1, avant + 0.7, 0.3, 0.7, 0.9, 'p_oeil')
        m.mirror_group(None)
    L, ep, forme = E['bec']
    bec(m, h, [0, cy - 0.05, avant + 0.3], L, ep, forme)
    m.bone('machoire', h, [0, cy - 0.6, avant + 0.6])
    bec(m, 'machoire', [0, cy - 0.65, avant + 0.3], L * 0.96, ep, forme, bas=True)

    # ------------------------------------------------------------------ huppes (os oreille)
    huppe = E['huppe']
    for s in (1, -1):
        o = 'oreille_' + cote(s)
        px, py, pz = P(s, 0.5, cy + th / 2 - 0.2, tz)
        m.bone(o, h, [px, py, pz])
        m.mirror_group('huppe')
        if huppe == 'aigrettes':
            # deux longues aigrettes fines qui flottent derriere la nuque
            m.segment(o, [px, py, pz], [s * 0.1, -0.25, 1], 7.5, 0.35, 0.35, 'p_aigrette')
            m.segment(o, [px, py - 0.4, pz], [s * 0.2, -0.45, 1], 5.5, 0.3, 0.3, 'p_aigrette')
        elif huppe == 'couronne':
            # couronne de soies dorees en boule (la grue royale), sur le haut de la tete
            for i in range(6):
                ang = math.radians(-60 + i * 24)
                for j, el in enumerate((25, 50, 78)):
                    e_ = math.radians(el)
                    d = [s * math.cos(e_), math.sin(e_) * 1.1, math.sin(ang) * 0.8]
                    m.segment(o, [px * 0.5, py + 0.1, pz - 0.9], d, 3.0 + 0.3 * j, 0.25, 0.25, 'p_soie')
        else:
            m.cube(o, [px - 0.3, py - 0.4, pz - 0.6], [0.6, 0.5, 0.6], mat_tete)
        m.mirror_group(None)
    if huppe == 'couronne':
        # front de velours noir, joues blanches et haut de joue rouge, caroncule rouge sous la gorge
        m.cube(h, [-tw / 2 - 0.05, cy + 0.2, avant - 0.05], [tw + 0.1, th / 2, 1.0], 'p_plume2')
        for s in (1, -1):
            box(m, h, s, tw / 2 - 0.1, cy - 0.9, avant + 0.9, 0.25, 1.4, 1.8, 'p_peau')
            box(m, h, s, tw / 2 - 0.08, cy + 0.45, avant + 1.0, 0.25, 0.5, 1.5, 'p_rouge')
        m.cube(h, [-0.5, cy - 2.6, avant + 0.7], [1.0, 1.4, 0.9], 'p_rouge')
    if huppe == 'calotte':
        m.cube(h, [-tw / 2 + 0.4, cy + th / 2 - 0.05, avant + 0.6], [tw - 0.8, 0.45, 2.0], 'p_rouge')
        m.cube(h, [-tw / 2 - 0.05, cy - th / 2, avant - 0.05], [tw + 0.1, th * 0.6, 1.6], 'p_plume2')
    if esp == 'cigogne':
        pass

    # ------------------------------------------------------------------ ailes-bras
    ax = 3.5
    for s in (1, -1):
        a_, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(a_, t, P(s, ax, 27.6, 0.4), [6, 0, s * -6])
        m.bone(f, a_, P(s, ax + 0.4, 22.6, 0.4), [-14, 0, s * 4])
        m.bone(mn, f, P(s, ax + 0.4, 17.4, 0.2))
        m.mirror_group('aile')
        fuseau(m, a_, P(s, ax, 28.4, 0.4), P(s, ax + 0.4, 22.2, 0.4), 2.3, 1.6, 'p_plume', n=2, ep=1.1)
        fuseau(m, f, P(s, ax + 0.4, 22.8, 0.4), P(s, ax + 0.4, 17.4, 0.3), 1.5, 1.1, 'p_plume', n=2, ep=1.0)
        # main ecailleuse a trois doigts
        box(m, mn, s, ax - 0.3, 15.6, -0.6, 1.4, 1.8, 1.5, 'p_patte')
        for k in range(3):
            box(m, mn, s, ax - 0.25 + k * 0.45, 14.4, -0.7, 0.4, 1.4, 0.5, 'p_patte')
        # remiges : les secondaires pendent de l'avant-bras, les primaires (plus longues) de la main
        for k in range(7):
            y = 22.4 - k * 0.8
            Lr = 7.6 + k * 0.5
            m.segment(f, P(s, ax + 0.7 + (k % 2) * 0.12, y, 1.4 - k * 0.12), [s * 0.04, -1, 0.3 - k * 0.03], Lr, 0.3, 2.6, 'p_remige')
        for k in range(4):
            Lr = 10.6 + k * 0.5
            m.segment(mn, P(s, ax + 0.75 + (k % 2) * 0.12, 16.8, 0.3 - k * 0.45), [s * 0.04, -1, 0.06 - k * 0.08], Lr, 0.3, 2.4, 'p_remige')
        m.mirror_group(None)
    m.bone('arme', 'main_r', [-(ax + 0.4), 15.0, 0.2])
    m.bone('arme_g', 'main_l', [ax + 0.4, 15.0, 0.2])

    # ------------------------------------------------------------------ bouffant de plumes (queue)
    m.bone('queue1', b, [0, 19.6, 3.8], [0, 0, 0])
    m.bone('queue2', 'queue1', [0, 17.6, 6.6])
    m.bone('queue3', 'queue2', [0, 14.0, 8.4])
    for i in range(5):
        x = -1.8 + i * 0.9
        m.segment('queue1', [x, 20.0, 3.6], [x * 0.12, -0.55, 1], 5.0, 1.5, 0.3, 'p_plume')
    for i in range(6):
        x = -2.0 + i * 0.8
        m.segment('queue2', [x, 18.4, 5.6], [x * 0.15, -1.0, 0.8], 6.5 + (i % 2), 1.4, 0.3, 'p_remige')
    for i in range(4):
        x = -1.2 + i * 0.8
        m.segment('queue3', [x, 15.0, 7.6], [x * 0.2, -1.0, 0.45], 6.0, 1.3, 0.3, 'p_remige')
    return dict(ax=ax, cy=cy, tw=tw, th=th, avant=avant, tz=tz, hx=hx)


# ====================================================================== pieces de vetement et d'armure
def pans(m, haut, bas, larg, mat, z0=-3.2, z1=4.2, ep=0.4, devant=True, derriere=True, cotes=True):
    """Pans de tissu qui pendent du bassin (tabard, robe)."""
    b = 'bassin'
    H = haut - bas
    if devant:
        m.cube(b, [-larg / 2, bas, z0 - ep], [larg, H, ep], mat)
    if derriere:
        m.cube(b, [-larg / 2 - 0.2, bas, z1], [larg + 0.4, H, ep], mat)
    if cotes:
        for s in (1, -1):
            box(m, b, s, larg / 2, bas + 0.6, z0, ep, H - 0.6, z1 - z0, mat)


def robe_longue(m, larg, traine=0.0):
    pans(m, 20.0, 12.0, larg, 'c_robe', z0=-3.0, z1=4.0)
    pans(m, 12.4, 5.6, larg + 1.2, 'c_robe', z0=-3.5, z1=4.5)
    pans(m, 6.0, 0.2, larg + 2.6, 'c_robe', z0=-4.1, z1=5.1)
    if traine:
        m.cube('bassin', [-larg / 2 - 0.4, 0.0, 4.8], [larg + 0.8, 0.6, traine], 'c_robe')


def ceinture(m, larg, mat='c_trim'):
    m.cube('bassin', [-larg / 2, 18.4, -3.4], [larg, 1.0, 7.8], mat)


def mantelet(m, ax, rangs=2, mat='p_couverte'):
    """Epaulettes de petites plumes de metal en ecailles."""
    for s in (1, -1):
        a_ = 'bras_' + cote(s)
        for i in range(rangs):
            box(m, a_, s, ax - 1.3 - i * 0.2, 25.4 - i * 1.6, -1.4 - i * 0.2, 2.7 + 0.3 * i, 2.6, 3.6 + 0.4 * i, mat,
                pivot=P(s, ax, 27.6, 0.4), rotation=[0, 0, s * -(10 + 6 * i)])


def col_plumes(m, larg, mat='p_couverte', y=26.2):
    """Gorgerin de plumes de metal autour de la base du cou."""
    m.cube('torse', [-larg / 2, y, -3.0], [larg, 2.2, 6.0], mat)


def soleil_dos(m, rayon, n=12, y=None, z=4.4, os_='torse', long_=None, mat='p_halo'):
    """Halo solaire : un anneau et des rayons, derriere la tete ou le dos."""
    y = y if y is not None else 34.0
    long_ = long_ or rayon * 0.5
    for i in range(16):
        a = math.radians(i * 22.5)
        x0, y0 = math.cos(a) * rayon, y + math.sin(a) * rayon
        m.cube(os_, [x0 - 0.32, y0 - 0.32, z], [0.64, 0.64, 0.3], mat)
    for i in range(n):
        a = math.radians(i * 360 / n + 90)
        x0, y0 = math.cos(a) * (rayon + 0.6), y + math.sin(a) * (rayon + 0.6)
        m.segment(os_, [x0, y0, z + 0.2], [math.cos(a), math.sin(a), 0], long_ * (1.0 if i % 2 == 0 else 0.6), 0.5, 0.3, 'c_trim')


# ====================================================================== les six rangs
def kit_heron_lancier(m, d):
    """Lancier de Cuivre : heron blanc a aigrettes, tabard court brode, mantelet et gorgerin de plumes de cuivre,
    longue lance a fer en feuille."""
    ax = d['ax']
    pans(m, 20.0, 11.0, 5.6, 'c_tabard', cotes=False)
    ceinture(m, 6.4)
    mantelet(m, ax, rangs=1)
    col_plumes(m, 5.0, y=26.0)
    # aigrettes de dos (plumes ajourees de parade qui tombent sur le bouffant)
    for i in range(5):
        x = -1.6 + i * 0.8
        m.segment('torse', [x, 27.0, 3.2], [x * 0.1, -1.0, 0.5], 11.0, 1.6, 0.3, 'p_aigrette')
    a = 'arme'
    x0 = -(ax + 0.4)
    m.segment(a, [x0, 1.0, 0.2], [0, 1, 0], 34.0, 0.6, 0.6, 'f_wood')
    m.cube(a, [x0 - 0.5, 14.0, -0.3], [1.0, 2.6, 1.0], 'c_trim')
    m.cube(a, [x0 - 0.6, 34.4, -0.4], [1.2, 0.8, 1.2], 'c_trim')
    m.segment(a, [x0, 35.0, 0.2], [0, 1, 0], 3.2, 0.3, 1.8, 'c_metal')
    m.horn(a, [x0, 38.0, 0.2], [0, 1, 0], 2.6, 1.1, 'c_metal', parts=2)


def kit_ibis_scribe(m, d):
    """Scribe de Cuivre : ibis sacre (tete nue noire), robe longue brodee, etole, sacoche de rouleaux,
    baton surmonte d'un disque solaire lumineux et un rouleau dans l'autre main."""
    ax = d['ax']
    robe_longue(m, 5.6)
    ceinture(m, 6.6)
    m.cube('torse', [-1.0, 18.6, -3.5], [2.0, 9.0, 0.4], 'c_cloth2')          # etole qui pend devant
    m.cube('bassin', [-1.0, 8.0, -4.0], [2.0, 11.0, 0.4], 'c_cloth2')
    col_plumes(m, 4.8, y=26.0)
    # sacoche et rouleaux
    m.cube('bassin', [3.0, 13.0, -0.8], [1.2, 3.4, 3.0], 'f_leather')
    for k in range(3):
        m.segment('bassin', [3.6, 15.8, -0.2 + k * 0.8], [0, 1, 0.1], 2.2, 0.6, 0.6, 'c_cloth')
    # baton a disque solaire (main gauche)
    g = 'arme_g'
    x0 = ax + 0.4
    m.segment(g, [x0, 0.8, 0.2], [0, 1, 0], 30.0, 0.6, 0.6, 'f_wood')
    m.cube(g, [x0 - 0.5, 14.2, -0.3], [1.0, 2.4, 1.0], 'c_trim')
    m.cube(g, [x0 - 0.2, 31.0, -1.6], [0.4, 3.6, 3.6], 'c_trim')
    m.cube(g, [x0 - 0.3, 31.9, -0.7], [0.6, 1.8, 1.8], 'c_gem')
    for i in range(8):
        a = math.radians(i * 45)
        m.segment(g, [x0, 32.8 + math.sin(a) * 1.8, 0.2 + math.cos(a) * 1.8], [0, math.sin(a), math.cos(a)], 1.6, 0.3, 0.4, 'c_trim')
    # rouleau dans la main droite
    a = 'arme'
    x1 = -(ax + 0.4)
    m.segment(a, [x1, 14.6, -1.4], [0, 0, 1], 3.2, 1.0, 1.0, 'c_cloth')
    m.cube(a, [x1 - 0.6, 14.0, -1.6], [1.2, 1.2, 0.4], 'c_trim')
    m.cube(a, [x1 - 0.6, 14.0, 1.6], [1.2, 1.2, 0.4], 'c_trim')


def kit_cigogne_gardien(m, d):
    """Gardien d'Argent : cigogne blanche (bec et pattes rouges), cuirasse d'argent, grandes epaulieres de plumes
    d'argent, tabard au soleil, grand ecu en amande et glaive."""
    ax = d['ax']
    t = 'torse'
    m.cube(t, [-3.4, 21.0, -3.9], [6.8, 6.0, 0.6], 'c_metal')                     # plastron
    m.cube(t, [-2.8, 19.6, -3.6], [5.6, 1.6, 0.5], 'c_metal2')
    m.cube(t, [-3.4, 21.0, 4.2], [6.8, 6.0, 0.5], 'c_metal')                      # dossiere
    mantelet(m, ax, rangs=3)
    col_plumes(m, 5.4, y=26.2)
    pans(m, 20.0, 10.0, 5.0, 'c_tabard', cotes=False)
    pans(m, 19.4, 13.0, 6.6, 'c_chain', devant=False, derriere=False)
    ceinture(m, 6.8)
    for s in (1, -1):
        box(m, 'avbras_' + cote(s), s, ax - 0.5, 18.0, -1.0, 1.8, 3.4, 2.0, 'c_metal')
    # ecu en amande au soleil (bras gauche)
    g = 'arme_g'
    x0 = ax + 1.4
    m.cube(g, [x0, 8.0, -3.4], [0.6, 12.0, 6.4], 'c_metal')
    m.cube(g, [x0 - 0.1, 6.4, -2.2], [0.7, 1.8, 4.0], 'c_metal')
    m.cube(g, [x0 + 0.5, 12.6, -1.2], [0.3, 3.2, 3.2], 'c_trim')
    m.cube(g, [x0 + 0.6, 13.4, -0.4], [0.3, 1.6, 1.6], 'c_gem')
    # glaive (main droite)
    a = 'arme'
    x1 = -(ax + 0.4)
    m.cube(a, [x1 - 0.4, 13.4, -0.4], [0.8, 3.4, 0.8], 'f_leather')
    m.cube(a, [x1 - 0.5, 12.8, -0.5], [1.0, 0.7, 1.0], 'c_trim')
    m.cube(a, [x1 - 0.5, 16.8, -1.8], [1.0, 0.6, 3.6], 'c_trim')
    m.cube(a, [x1 - 0.18, 17.4, -0.8], [0.36, 9.0, 1.6], 'c_metal')
    m.horn(a, [x1, 26.3, 0.0], [0, 1, 0], 2.0, 1.2, 'c_metal', parts=2)


def kit_flamant_oracle(m, d):
    """Oracle d'Argent : flamant rose, robe d'aube a traine et voiles ajoures, mantelet de plumes d'argent,
    halo d'argent lumineux derriere la tete, baguette a cristal."""
    ax = d['ax']
    robe_longue(m, 5.4, traine=5.0)
    ceinture(m, 6.4)
    mantelet(m, ax, rangs=2)
    col_plumes(m, 4.6, y=26.0)
    for i in range(6):
        x = -2.0 + i * 0.8
        m.segment('bassin', [x, 18.6, 4.4], [x * 0.08, -1.0, 0.35], 15.0, 1.6, 0.3, 'p_aigrette')
    # halo derriere la tete (suit la tete)
    soleil_dos(m, 2.6, n=8, y=d['cy'] + 0.6, z=d['tz'] + 1.4, os_='tete', long_=1.4)
    g = 'arme'
    x0 = -(ax + 0.4)
    m.segment(g, [x0, 12.0, 0.2], [0, 1, 0], 12.0, 0.5, 0.5, 'c_metal')
    m.cube(g, [x0 - 0.5, 23.6, -0.3], [1.0, 0.8, 1.0], 'c_trim')
    m.horn(g, [x0, 24.2, 0.2], [0, 1, 0], 3.2, 1.3, 'c_gem', parts=3)


def kit_paladin(m, d):
    """Paladin d'Or : grue royale couronnee, armure d'or a plumes, cape blanche brodee, cercle d'or sous la
    couronne de soies, grande epee a deux mains."""
    ax = d['ax']
    t, h = 'torse', 'tete'
    for i in range(3):
        y = 20.6 + i * 2.2
        m.cube(t, [-3.4 + i * 0.1, y, -3.9], [6.8 - 0.2 * i, 2.0, 0.6], 'c_metal')
        m.cube(t, [-3.4, y + 1.9, -4.0], [6.8, 0.35, 0.5], 'c_trim')
    m.cube(t, [-3.4, 21.0, 4.1], [6.8, 6.0, 0.5], 'c_metal')
    mantelet(m, ax, rangs=3)
    col_plumes(m, 5.6, y=26.2)
    pans(m, 20.0, 9.0, 5.2, 'c_tabard', cotes=False)
    pans(m, 19.4, 12.0, 6.8, 'c_metal2', devant=False, derriere=False)
    ceinture(m, 7.0)
    for s in (1, -1):
        box(m, 'avbras_' + cote(s), s, ax - 0.5, 18.0, -1.0, 1.8, 3.6, 2.0, 'c_metal')
        box(m, 'tibia_' + cote(s), s, d['hx'] - 0.6, 10.6, -0.3, 1.2, 2.6, 1.2, 'c_metal',
            pivot=P(s, d['hx'], 14.8, -0.5), rotation=[-17, 0, 0])
    # cape blanche
    m.cube(t, [-4.4, 6.0, 4.6], [8.8, 21.6, 0.5], 'c_cape', pivot=[0, 27.6, 4.6], rotation=[6, 0, 0])
    # cercle d'or sous la couronne de soies
    tw, cy, avant = d['tw'], d['cy'], d['avant']
    m.cube(h, [-tw / 2 - 0.15, cy + 0.9, avant + 0.4], [tw + 0.3, 0.6, 2.8], 'c_trim')
    m.cube(h, [-0.35, cy + 1.0, avant + 0.2], [0.7, 0.6, 0.3], 'c_gem')
    # epee a deux mains
    a = 'arme'
    x1 = -(ax + 0.4)
    m.cube(a, [x1 - 0.4, 12.0, -0.4], [0.8, 5.0, 0.8], 'f_leather')
    m.cube(a, [x1 - 0.55, 11.4, -0.55], [1.1, 0.8, 1.1], 'c_trim')
    m.cube(a, [x1 - 0.55, 17.0, -2.6], [1.1, 0.8, 5.2], 'c_trim')
    m.cube(a, [x1 - 0.3, 17.2, -0.4], [0.6, 0.6, 0.8], 'c_gem')
    m.cube(a, [x1 - 0.2, 17.8, -0.9], [0.4, 13.0, 1.8], 'c_metal')
    m.horn(a, [x1, 30.7, 0.0], [0, 1, 0], 2.4, 1.4, 'c_metal', parts=2)


def kit_souverain(m, d):
    """Le Souverain de l'Aube : grande grue blanche a calotte rouge. Robe de cour a longue traine, mantelet et
    haut col de plumes d'or en eventail, soleil d'or rayonnant dans le dos, sceptre a orbe solaire."""
    ax = d['ax']
    t, h = 'torse', 'tete'
    robe_longue(m, 6.0, traine=9.0)
    m.cube('bassin', [-3.4, 0.2, -4.3], [6.8, 0.8, 0.5], 'c_trim')
    ceinture(m, 7.0)
    mantelet(m, ax, rangs=3)
    col_plumes(m, 6.0, y=25.8)
    # haut col de plumes d'or en eventail derriere la nuque
    for i in range(9):
        a = math.radians(-60 + i * 15)
        m.segment(t, [math.sin(a) * 2.6, 27.0, 2.6], [math.sin(a) * 0.8, 1.0, 0.3], 6.0 - abs(i - 4) * 0.5, 1.4, 0.3, 'p_remige')
    # manteau de cour : grand pan blanc brode qui tombe des epaules jusqu'a la traine
    m.cube(t, [-4.0, 2.0, 4.6], [8.0, 25.4, 0.5], 'c_cape', pivot=[0, 27.4, 4.6], rotation=[9, 0, 0])
    for s in (1, -1):
        box(m, t, s, 4.0, 3.0, 4.6, 1.4, 24.4, 0.5, 'c_cape', pivot=P(s, 4.0, 27.4, 4.6), rotation=[9, s * -30, 0])
    # soleil d'or dans le dos
    soleil_dos(m, 4.2, n=12, y=30.0, z=6.0, long_=3.6)
    m.cube(t, [-1.0, 29.0, 5.6], [2.0, 2.0, 0.6], 'c_gem')
    # diademe solaire sur la calotte rouge
    tw, cy, avant = d['tw'], d['cy'], d['avant']
    m.cube(h, [-tw / 2 - 0.15, cy + 0.7, avant + 0.5], [tw + 0.3, 0.5, 2.6], 'c_trim')
    for i in range(5):
        a = math.radians(-50 + i * 25)
        m.segment(h, [math.sin(a) * 1.2, cy + 1.1, avant + 1.0], [math.sin(a) * 0.6, 1, -0.15], 1.4 + (0.8 if i == 2 else 0.2), 0.3, 0.3, 'c_trim')
    m.cube(h, [-0.3, cy + 2.7, avant + 0.7], [0.6, 0.6, 0.6], 'c_gem')
    # sceptre a orbe solaire (main droite)
    a = 'arme'
    x1 = -(ax + 0.4)
    m.segment(a, [x1, 4.0, 0.2], [0, 1, 0], 26.0, 0.7, 0.7, 'c_trim')
    for y in (12.0, 20.0, 27.0):
        m.cube(a, [x1 - 0.55, y, -0.35], [1.1, 0.6, 1.1], 'c_metal2')
    m.cube(a, [x1 - 1.0, 30.0, -0.8], [2.0, 2.0, 2.0], 'c_gem')
    for i in range(8):
        an = math.radians(i * 45)
        m.segment(a, [x1 + math.cos(an) * 1.2, 31.0 + math.sin(an) * 1.2, 0.2], [math.cos(an), math.sin(an), 0], 1.8, 0.35, 0.35, 'c_trim')


KITS = {
    'heron_lancier': kit_heron_lancier, 'ibis_scribe': kit_ibis_scribe, 'cigogne_gardien': kit_cigogne_gardien,
    'flamant_oracle': kit_flamant_oracle, 'paladin': kit_paladin, 'souverain': kit_souverain,
}

# inclinaison de repos de l'os 'arme' (degres, < 0 = la pointe vers l'avant)
ARME_REPOS = {}
DEGAINE = ()
VIVES = ('p_oeil', 'p_remige', 'p_aigrette', 'p_soie', 'p_halo', 'p_bec', 'p_bec_bout', 'p_patte', 'c_gem', 'p_rouge', 'p_peau', 'p_plume2')


def agrandir(m, e):
    for b in m.bones:
        b.pivot = [x * e for x in b.pivot]
        for c in b.cubes:
            c.origin = [x * e for x in c.origin]
            c.size = [x * e for x in c.size]
            if c.pivot:
                c.pivot = [x * e for x in c.pivot]
    return m


def build(rang):
    esp, metal, ech, _ = RANGS[rang]
    m = Model('grue_' + rang)
    d = corps(m, esp)
    KITS[rang](m, d)
    if rang in ARME_REPOS:
        m.by_name['arme'].rotation = [ARME_REPOS[rang], 0, 0]
    agrandir(m, ech)
    return chanfrein(m, sauf=VIVES)


def palette(rang, plumage='neige'):
    esp, metal, _, _ = RANGS[rang]
    MG.variante(esp, metal, plumage)
