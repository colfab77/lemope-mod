"""Animations des dragons a quatre (ou six) pattes, calculees a partir du modele.

Les pattes sont resolues par cinematique inverse dans le plan de profil : on dit ou va le pied, l'epaule et le coude suivent.
Le pied reste donc plante au sol quand le corps monte, s'accroupit ou se cabre.

Noms attendus par DragonLegendaire : idle, walk, run, sit, fly, hover, glide, death, et les actions
attack (1,1 s, touche a 0,5), breath (3 s, jet de 0,8 a 2,7), buffet (1,5 s, impact a 0,7), roar (2,2 s), flap (1 s)."""
import math
import chemins_serpents  # noqa: F401
from anims import anim

PATTES = ('avant', 'milieu', 'arriere')
SIDED = tuple('%s%d' % (p, i) for p in PATTES for i in (1, 2, 3)) + ('aile1', 'aile2', 'aile3', 'feuille1', 'feuille2')
# couche ou mort, les pattes s'etendent (sinon les coudes passent sous le sol)
ETALE = 0.93


# reglages de chaque espece
#   gueule : ouverture au repos ; marche, foulee, galop : duree d'un pas, longueur, duree d'un bond ; bas : descente du corps couche
#   souffle : (elan du cou, projection, compensation de la tete) ; mort : part du cou qui retombe ; vol : cou en vol
#   frappe : queue, dard, ailes ; pli : ailes repliees
PLUMES = ((-6, -46, 30), (0, -26, -30), (0, -42, -10))
PEAU = ((-4, -66, 26), (0, -18, -30), (0, -50, 8))
REGLAGES = {
    'terre': dict(gueule=20, marche=1.5, foulee=24, galop=0.75, bas=-17, mort=8, frappe='queue'),
    'lumiere': dict(gueule=14, marche=1.25, foulee=26, galop=0.66, bas=-30, souffle=(20, -46, 34), mort=14, vol=-46, frappe='ailes', pli=PLUMES),
    'fleur': dict(gueule=12, marche=1.7, foulee=22, galop=0.85, bas=-19, souffle=(16, -40, 26), mort=10, frappe='ailes'),
    'tarasque': dict(gueule=26, marche=1.3, foulee=17, galop=0.62, bas=-12, souffle=(18, -10, 4), mort=6, frappe='dard'),
    'nocturne': dict(gueule=8, marche=1.0, foulee=22, galop=0.5, bas=-20, souffle=(18, -40, 30), mort=12, vol=-42, frappe='ailes', pli=PEAU),
    'lent': dict(gueule=7, marche=1.9, foulee=13, galop=1.0, bas=-9, souffle=(12, -12, 8), mort=5, frappe='queue', pli=PEAU),
    'epaule': dict(gueule=9, marche=0.7, foulee=15, galop=0.4, bas=-15, souffle=(16, -34, 26), mort=10, vol=-36, frappe='ailes', pli=PEAU),
}


def onde(T, f, n=8):
    return {round(T * i / n, 3): f(2 * math.pi * i / n) for i in range(n + 1)}


def melange(*ds):
    """Fusionne des pistes ; pour un meme os, le dernier gagne canal par canal."""
    out = {}
    for d in ds:
        for k, v in d.items():
            out[k] = dict(out.get(k, {}), **v)
    return out


class Corps:
    """Position du corps a un instant : tangage (+ = se cabre), avance en y et z."""

    def __init__(self, tangage=0.0, y=0.0, z=0.0):
        self.a, self.y, self.z = tangage, y, z


def tourne(y, z, deg):
    a = math.radians(deg)
    return y * math.cos(a) - z * math.sin(a), y * math.sin(a) + z * math.cos(a)


class Pattes:
    def __init__(self, m, noms=PATTES):
        self.pivot = m.by_name['corps'].pivot
        self.p = {}
        for n in noms:
            if n + '1_l' in m.by_name:
                self.p[n] = [m.by_name['%s%d_l' % (n, i)].pivot[1:] for i in (1, 2, 3)]

    def noms(self):
        return list(self.p)

    def angles(self, n, corps, dy=0.0, dz=0.0, pied=0.0):
        """Angles des trois os pour que le poignet soit a sa place de repos + (dy, dz) dans le monde."""
        A, B, C = self.p[n]
        cy, cz = self.pivot[1], self.pivot[2]
        # cible ramenee dans le repere du corps
        ty, tz = tourne(C[0] + dy - corps.y - cy, C[1] + dz - corps.z - cz, -corps.a)
        ty, tz = ty + cy - A[0], tz + cz - A[1]
        l1, l2 = math.hypot(B[0] - A[0], B[1] - A[1]), math.hypot(C[0] - B[0], C[1] - B[1])
        d = min(max(math.hypot(ty, tz), abs(l1 - l2) + 0.5), (l1 + l2) * 0.998)
        # cote ou plie le coude au repos
        cote = 1 if (B[0] - A[0]) * (C[1] - A[1]) - (B[1] - A[1]) * (C[0] - A[0]) > 0 else -1
        dirc = math.atan2(tz, ty)
        k = math.acos(max(-1, min(1, (l1 * l1 + d * d - l2 * l2) / (2 * l1 * d))))
        t1 = dirc - cote * k
        by, bz = l1 * math.cos(t1), l1 * math.sin(t1)
        ry, rz = d * math.cos(dirc), d * math.sin(dirc)
        t2 = math.atan2(rz - bz, ry - by)
        a1 = math.degrees(t1 - math.atan2(B[1] - A[1], B[0] - A[0]))
        a2 = math.degrees(t2 - math.atan2(C[1] - B[1], C[0] - B[0])) - a1
        a1, a2 = [(x + 180) % 360 - 180 for x in (a1, a2)]
        return a1, a2, pied - a1 - a2 - corps.a

    def allonge(self, n, corps, part, sens):
        """Decalage dz du pied pour que la patte soit tendue a cette part de sa longueur, vers l'avant (-1) ou l'arriere (1)."""
        A, B, C = self.p[n]
        L = part * (math.hypot(B[0] - A[0], B[1] - A[1]) + math.hypot(C[0] - B[0], C[1] - B[1]))
        h = A[0] + corps.y - C[0]
        return A[1] + corps.z + sens * math.sqrt(max(0.0, L * L - h * h)) - C[1]

    def pistes(self, temps, corps, pieds=None):
        """corps : {t: Corps} ; pieds : fonction (patte, cote, t) -> (dy, dz, pied) ou rien (pied plante)."""
        out = {}
        for n in self.p:
            for cote, canal in ((1, 'rot'), (-1, 'rot_r')):
                for t in temps:
                    v = pieds(n, cote, t) if pieds else None
                    r = self.angles(n, corps[t], *(v or (0, 0, 0)))
                    for i in (1, 2, 3):
                        out.setdefault('%s%d' % (n, i), {}).setdefault(canal, {})[t] = (r[i - 1], 0, 0)
        return out

    def ballants(self, avant, arriere, T=None, amp=0.0):
        """Pattes en l'air : angles donnes (epaule, coude, pied) pour l'avant et l'arriere."""
        out = {}
        for n in self.p:
            v = arriere if n == 'arriere' else avant
            for i in (1, 2, 3):
                x = v[i - 1]
                if T:
                    out['%s%d' % (n, i)] = {'rot': onde(T, lambda p, x=x, i=i: (x + amp * math.sin(p - i * 0.7), 0, 0)),
                                            'rot_r': onde(T, lambda p, x=x, i=i: (x + amp * math.sin(p + 0.9 - i * 0.7), 0, 0))}
                else:
                    out['%s%d' % (n, i)] = {'rot': (x, 0, 0)}
        return out


def animations(m, espece):
    noms = [b.name for b in m.bones]
    PT = Pattes(m)
    six = 'milieu' in PT.p
    Q = sorted((n for n in noms if n.startswith('queue')), key=lambda n: int(n[5:]))
    C = sorted((n for n in noms if n.startswith('cou') and n[3:].isdigit()), key=lambda n: int(n[3:]))
    nq, nc = len(Q), len(C)
    R = REGLAGES[espece]
    ferme = R['gueule'] * 0.86
    ailes_ = 'aile1_l' in noms
    feuilles_ = 'feuille1_l' in noms
    H = PT.pivot[1]
    A = {}

    def corps_t(d, lacet=None, roulis=None):
        """Piste du corps a partir de {t: Corps}."""
        return {'corps': {'pos': {t: (0, c.y, c.z) for t, c in d.items()},
                          'rot': {t: (c.a, lacet[t] if lacet else 0, roulis[t] if roulis else 0) for t, c in d.items()}}}

    def queue(T, lat, haut=0.0, base=0.0, vague=0.6, n=8):
        out = {}
        for i, q in enumerate(Q):
            k = 0.5 + 0.5 * i / nq
            out[q] = {'rot': onde(T, lambda p, i=i, k=k: (base / nq + haut * k * math.sin(p - i * vague + 1), lat * k * math.sin(p - i * vague), 0), n)}
        return out

    def cou(T, lat, haut, base=0.0, mach=None, n=8, regard=0.0):
        """base : degres repartis sur tout le cou (+ = releve) ; la tete compense pour rester a l'horizontale."""
        out = {}
        for i, c in enumerate(C):
            out[c] = {'rot': onde(T, lambda p, i=i: (base / nc + haut * math.sin(p + i * 0.4), lat * math.sin(p + i * 0.5), 0), n)}
        out['tete'] = {'rot': onde(T, lambda p: (-base + haut * 1.4 * math.sin(p + 2.2), -lat * 1.2 * math.sin(p + 0.8) + regard * math.sin(p), 0), n)}
        mm = ferme if mach is None else mach
        out['tete_machoire'] = {'rot': onde(T, lambda p: (mm + 1.3 * math.sin(p), 0, 0), n)}
        return out

    def ailes(T, etat, amp=1.0, n=8):
        """Ailes a plumes (lumiere) et grandes feuilles du dos (fleur)."""
        out = {}
        if ailes_:
            # repliees contre les flancs, l'extremite vers l'arriere
            pli = R['pli']
            bat = {'plie': (pli, (1.6, 1.0, 0.8)), 'leve': (((0, 10, 26), (0, 0, 6), (0, 0, 4)), (5, 3, 3)),
                   'vol': (((0, 6, -20), (0, 8, 14), (0, 8, 12)), (36, 18, 15)), 'plane': (((0, 8, -10), (0, 10, 12), (0, 8, 12)), (3, 2, 3))}
            if pli is PEAU:
                # couche, le bras se leve pour que les doigts ne passent pas sous le sol
                bat['couche'] = (((0, -50, 36), (0, -14, -30), (0, -60, 0)), (1.0, 0.8, 0.6))
            base, a = bat[etat] if etat in bat else bat['plie']
            for i, w in enumerate(('aile1', 'aile2', 'aile3')):
                out[w] = {'rot': onde(T, lambda p, i=i: (base[i][0] + (6 * math.sin(p - i * 0.7) if etat == 'vol' and i == 0 else 0), base[i][1],
                                                        base[i][2] + amp * a[i] * math.cos(p - i * 0.75)), n)}
        if feuilles_:
            base, a = {'plie': ((0, 0, 10), 2.5), 'couche': ((0, 0, 10), 2.5), 'leve': ((0, 0, 16), 5), 'vol': ((0, 0, -34), 34), 'plane': ((0, 0, -46), 4)}[etat]
            for i, w in enumerate(('feuille1', 'feuille2')):
                out[w] = {'rot': onde(T, lambda p, i=i: (2 * math.sin(p + i), 0, base[2] * (1 - 0.15 * i) + amp * a * math.cos(p - i * 0.8)), n)}
        return out

    def divers(T, tours=0):
        out = {}
        if 'aureole' in noms:
            # l'aureole tourne lentement sur elle-meme (16 lances : un huitieme de tour revient au meme dessin)
            out['aureole'] = {'rot': {0: (0, 0, 0), T: (0, 0, 90 * max(1, tours))}}
        if 'chaine' in noms:
            out['chaine'] = {'rot': onde(T, lambda p: (9 * math.sin(p), 0, 7 * math.cos(p)))}
        if 'dard' in noms:
            out['dard'] = {'rot': onde(T, lambda p: (5 * math.sin(p + 1), 0, 0))}
        if 'panache' in noms:
            out['panache'] = {'rot': onde(T, lambda p: (4 * math.sin(p), 8 * math.sin(p + 1), 0))}
        if 'bourgeon' in noms:
            out['bourgeon'] = {'rot': onde(T, lambda p: (5 * math.sin(p), 5 * math.sin(p + 1), 0))}
        return out

    # ------------------------------------------------------------- repos : il respire, pieds plantes
    T = 4.0
    ts = [round(T * i / 8, 3) for i in range(9)]
    co = {t: Corps(0.6 * math.sin(2 * math.pi * t / T), -1.0 - 0.9 * math.cos(2 * math.pi * t / T)) for t in ts}
    A['idle'] = anim(T, True, melange(corps_t(co), PT.pistes(ts, co), queue(T, 3.2, 0.8), cou(T, 1.4, 0.7, regard=6), ailes(T, 'plie'), divers(T)), SIDED)

    # ------------------------------------------------------------- marche et course
    def allure(T, foulee, leve, appui, phases, n, rebond, tangage, lat_q, lat_c, etat, base_cou=0.0):
        ts = [round(T * i / n, 3) for i in range(n + 1)]
        w = 2 * math.pi / T
        f = 2 if rebond[1] else 1
        co = {t: Corps(tangage * math.sin(w * t), -rebond[0] + rebond[0] * 0.6 * math.cos(f * w * t)) for t in ts}

        def pied(nom, cote, t):
            p = (t / T + phases[(nom, cote)]) % 1.0
            if p < appui:
                return 0.0, foulee * (p / appui - 0.5), 0.0
            q = (p - appui) / (1 - appui)
            s = q * q * (3 - 2 * q)
            return leve * math.sin(math.pi * q), foulee * (0.5 - s), -34 * math.sin(math.pi * q) * (1 - q * 0.6)
        lac = {t: 2.2 * math.sin(w * t) if rebond[1] else 0 for t in ts}
        rou = {t: 1.8 * math.sin(w * t + 0.8) if rebond[1] else 0 for t in ts}
        return anim(T, True, melange(corps_t(co, lac, rou), PT.pistes(ts, co, pied), queue(T, lat_q, 1.2, vague=0.55),
                                     cou(T, lat_c, 1.2, base_cou), ailes(T, etat), divers(T)), SIDED)

    lourd, grand = R['marche'], R['foulee']
    if six:
        # trois pattes en appui, trois en l'air, comme un insecte
        ph = {('avant', 1): 0, ('milieu', -1): 0.03, ('arriere', 1): 0.06, ('avant', -1): 0.5, ('milieu', 1): 0.53, ('arriere', -1): 0.56}
        A['walk'] = allure(lourd, grand, 7, 0.58, ph, 16, (1.0, True), 0.8, 6, 1.6, 'plie')
        A['run'] = allure(0.62, grand * 1.45, 9, 0.5, ph, 12, (1.8, True), 1.6, 4, 1.2, 'plie', -8)
    else:
        ph = {('arriere', 1): 0, ('avant', 1): 0.25, ('arriere', -1): 0.5, ('avant', -1): 0.75}
        A['walk'] = allure(lourd, grand, 9, 0.66, ph, 16, (1.2, True), 0.8, 6, 1.8, 'plie')
        # galop : l'arriere pousse, l'avant recoit
        ph = {('arriere', 1): 0, ('arriere', -1): 0.1, ('avant', 1): 0.48, ('avant', -1): 0.6}
        A['run'] = allure(R['galop'], grand * 1.6, 13, 0.42, ph, 12, (2.4, False), 4.5, 3, 0.8, 'plie', -10)

    # ------------------------------------------------------------- couche : ventre au sol, pattes repliees, queue enroulee
    T = 5.0
    ts = [round(T * i / 8, 3) for i in range(9)]
    bas = R['bas']
    co = {t: Corps(0, bas + 0.7 * math.sin(2 * math.pi * t / T)) for t in ts}
    etale = {n: PT.allonge(n, Corps(0, bas), ETALE, -1 if n == 'avant' else 1) for n in PT.p}
    couche = PT.pistes(ts, co, lambda n, s, t: (0, etale[n], 0))
    b = melange(corps_t(co), couche, cou(T, 1.0, 0.8, -bas * 0.35), ailes(T, 'couche', 0.6), divers(T))
    for i, q in enumerate(Q):
        r = m.by_name[q].rotation[0]
        # la queue s'etale : on annule une partie de sa courbe et elle s'enroule sur le cote
        b[q] = {'rot': onde(T, lambda p, i=i, r=r: ((6 if i == 0 else 0) - (r * 0.6 if espece != 'tarasque' else 0), 15 + 1.5 * math.sin(p - i * 0.4), 0))}
    A['sit'] = anim(T, True, b, SIDED)
    if espece == 'epaule':
        # perche sur l'epaule : couche, la queue pend dans le dos de son maitre
        b = dict(b)
        for i, q in enumerate(Q):
            r = m.by_name[q].rotation[0]
            b[q] = {'rot': onde(T, lambda p, i=i, r=r: (-r + (58 if i == 0 else 4), (5 if i else 0) + 3 * math.sin(p - i * 0.5), 0))}
        A['perche'] = anim(T, True, b, SIDED)

    # ------------------------------------------------------------- vol
    if ailes_:
        pav, par = (-48, 62, 30), (-40, -18, 20)
    else:
        pav, par = (16, -22, -16), (-22, 14, -20)

    def en_vol(T, etat, amp, tangage, monte, base_cou):
        b = melange(PT.ballants(pav, par, T, 3), queue(T, 2.5, 3.5, vague=0.6), cou(T, 0.9, 1.2, base_cou), ailes(T, etat, amp), divers(T))
        b['corps'] = {'pos': onde(T, lambda p: (0, -monte * math.cos(p - 0.6), 0)), 'rot': onde(T, lambda p: (tangage + 1.2 * math.sin(p), 0, 0))}
        return anim(T, True, b, SIDED)
    nez = R.get('vol', 0)
    A['fly'] = en_vol(1.3, 'vol', 1.0, 0, 5, nez)
    A['hover'] = en_vol(1.5, 'vol', 0.9, 14, 6, nez * 20 / 46)
    A['glide'] = en_vol(3.0, 'plane', 1.0, -3, 1.5, nez)
    if espece == 'lent':
        # il saute : les pattes pedalent un peu et les ailerons s'affolent, sans aucun effet
        T = 0.32
        b = melange(PT.ballants((14, -16, 0), (-12, 10, 0), T, 5), queue(T, 1, 3), cou(T, 0.5, 1.5, 8), ailes(T, 'vol', 1.25), divers(T))
        b['corps'] = {'pos': onde(T, lambda p: (0, 0.8 * math.sin(p), 0)), 'rot': (2, 0, 0)}
        A['volette'] = anim(T, True, b, SIDED)

    # ------------------------------------------------------------- actions
    # une action laisse libres les os dont elle ne parle pas : le dragon peut marcher en mordant
    def cou_cles(cles):
        """cles = {t: (degres sur tout le cou, tangage tete, machoire, lacet)}"""
        out = {c: {'rot': {t: (v[0] / nc, v[3] / nc, 0) for t, v in cles.items()}} for c in C}
        out['tete'] = {'rot': {t: (v[1], v[3] * 0.4, 0) for t, v in cles.items()}}
        out['tete_machoire'] = {'rot': {t: (v[2], 0, 0) for t, v in cles.items()}}
        return out

    f = ferme
    pli = R.get('pli')
    A['attack'] = anim(1.1, False, cou_cles({0: (0, 0, f, 0), 0.26: (22, -6, -24, 0), 0.42: (-34, 16, -30, 0), 0.5: (-38, 24, f, 0),
                                            0.68: (-28, 16, f, 14), 0.82: (-20, 10, f, -10), 1.1: (0, 0, f, 0)}), SIDED)

    def cabre(cles, longueur, tete, extra=None, sol=()):
        """cles = {t: (tangage, y, z, hauteur des pieds avant, avance des pieds avant)} : l'arriere reste plante."""
        co = {t: Corps(*v[:3]) for t, v in cles.items()}

        def pied(n, s, t):
            v = cles[t]
            if n == 'avant':
                return v[3] * (1 if s > 0 else 0.86), v[4] * (1 if s > 0 else 0.8), -0.9 * v[3]
            if n == 'milieu':
                return v[3] * 0.42, v[4] * 0.4, -0.4 * v[3]
            return None
        # la queue se releve d'autant, pour ne pas passer sous le sol
        extra = dict(extra or {}, queue1={'rot': {t: (-0.75 * max(0, v[0]), 0, 0) for t, v in cles.items()}},
                     queue2={'rot': {t: (-0.35 * max(0, v[0]), 0, 0) for t, v in cles.items()}})
        return anim(longueur, False, melange(corps_t(co), PT.pistes(sorted(cles), co, pied), cou_cles(tete), extra), SIDED)

    # hauteur de cabrage : les pattes arriere portent le corps, qui bascule autour d'elles
    zr = PT.p['arriere'][0][1]

    def dresse(a, plus=0.0):
        """Corps cabre de a degres autour de la hanche, qui ne bouge presque pas."""
        hy = PT.p['arriere'][0][0] - H
        y, z = tourne(hy, zr, a)
        return a, hy - y + plus, zr - z

    if espece == 'terre':
        # seisme : il se dresse et retombe de tout son poids, puis reste ramasse pendant que la terre s'ouvre
        A['breath'] = cabre({0: (0, 0, 0, 0, 0), 0.5: dresse(27) + (30, -12), 0.62: dresse(29) + (33, -14), 0.8: (-5, -7, -4, 0, -3), 1.0: (-3, -6, -3, 0, -3),
                             2.4: (-3, -6, -3, 0, -3), 3.0: (0, 0, 0, 0, 0)}, 3.0,
                            {0: (0, 0, f, 0), 0.5: (16, -14, -10, 0), 0.8: (-16, 4, -30, 0), 1.4: (-6, 8, -34, 6), 1.9: (-6, 8, -34, -6), 2.4: (-8, 4, -20, 0), 3.0: (0, 0, f, 0)})
    else:
        # souffle : il inspire, la tete se jette en avant et balaie
        haut, compense = R['souffle'][:2], R['souffle'][2]
        ts = {0: (0, 0, 0), 0.6: (4, 0, 2), 0.85: (-3, -3, -4), 2.7: (-3, -3, -4), 3.0: (0, 0, 0)}
        co = {t: Corps(*v) for t, v in ts.items()}
        b = melange(corps_t(co), PT.pistes(sorted(co), co), cou_cles({0: (0, 0, f, 0), 0.6: (haut[0], -10, f * 0.6, 0), 0.8: (haut[1], compense, -26, 0), 1.3: (haut[1], compense, -30, 9),
                                                                    1.9: (haut[1], compense, -30, -9), 2.7: (haut[1], compense, -26, 0), 3.0: (0, 0, f, 0)}))
        if 'aureole' in noms:
            b['aureole'] = {'rot': {0: (0, 0, 0), 0.8: (0, 0, 45), 2.7: (0, 0, 675), 3.0: (0, 0, 720)}}
        if feuilles_:
            for w in ('feuille1', 'feuille2'):
                b[w] = {'rot': {0: (0, 0, 10), 0.6: (0, 0, 26), 0.85: (0, 0, -30), 1.4: (0, 0, -18), 2.0: (0, 0, -30), 2.7: (0, 0, -18), 3.0: (0, 0, 10)}}
        A['breath'] = anim(3.0, False, b, SIDED)

    # frappe (impact a 0,7 s)
    if R['frappe'] == 'queue':
        # la masse de la queue fauche tout autour : le corps pivote, les pattes suivent
        ts = {0: 0, 0.4: 16, 0.7: -34, 0.95: -26, 1.5: 0}
        co = {t: Corps(0, -4 if 0 < t < 1.5 else 0) for t in ts}
        b = melange(corps_t(co, ts), PT.pistes(sorted(ts), co))
        for i, q in enumerate(Q):
            b[q] = {'rot': {0: (0, 0, 0), 0.4: (0, 13, 0), 0.62: (-2, -10, 0), 0.78 + i * 0.02: (-2, -24, 0), 1.0: (0, -14, 0), 1.5: (0, 0, 0)}}
        b.update(cou_cles({0: (0, 0, f, 0), 0.4: (0, 0, -10, 22), 0.7: (0, 0, -26, -30), 1.5: (0, 0, f, 0)}))
        A['buffet'] = anim(1.5, False, b, SIDED)
    elif R['frappe'] == 'dard':
        # le dard passe par-dessus la carapace et frappe devant
        ts = {0: (0, 0, 0), 0.4: (-4, -3, 0), 0.7: (6, -2, -5), 0.9: (5, -2, -4), 1.5: (0, 0, 0)}
        co = {t: Corps(*v) for t, v in ts.items()}
        b = melange(corps_t(co), PT.pistes(sorted(ts), co), cou_cles({0: (0, 0, f, 0), 0.4: (6, 0, -20, 0), 0.7: (-34, 10, -30, 0), 0.9: (-30, 10, -24, 0), 1.5: (0, 0, f, 0)}))
        # inclinaison voulue de chaque anneau dans le monde : la queue se dresse puis plonge vers l'avant
        repos = [8, 26, 42, 60, 84, 112, 142, 170]
        jet = [50, 80, 95, 105, 116, 132, 150, 166]
        for i, q in enumerate(Q):
            d = (jet[i] - repos[i]) - (jet[i - 1] - repos[i - 1] if i else 0)
            d *= math.copysign(1, m.by_name[Q[-1]].rotation[0])
            b[q] = {'rot': {0: (0, 0, 0), 0.4: (-d * 0.35, 0, 0), 0.7: (d, 0, 0), 0.9: (d * 0.9, 0, 0), 1.5: (0, 0, 0)}}
        b['dard'] = {'rot': {0: (0, 0, 0), 0.4: (12, 0, 0), 0.7: (-12, 0, 0), 0.9: (-6, 0, 0), 1.5: (0, 0, 0)}}
        A['buffet'] = anim(1.5, False, b, SIDED)
    else:
        extra = {}
        ab = 0.45 if pli is PEAU else 1  # ailes de peau : plus longues que hautes, elles s'arretent avant le sol
        if ailes_:
            extra = {'aile1': {'rot': {0: pli[0], 0.45: (0, 14, 40), 0.7: (10, -14, -38 * ab), 0.95: (8, -10, -30 * ab), 1.5: pli[0]}},
                     'aile2': {'rot': {0: pli[1], 0.45: (0, 6, 18), 0.7: (0, 0, -12), 0.95: (0, 0, -8), 1.5: pli[1]}},
                     'aile3': {'rot': {0: pli[2], 0.45: (0, 4, 14), 0.75: (0, 0, -14), 0.95: (0, 0, -8), 1.5: pli[2]}}}
        if feuilles_:
            extra = {w: {'rot': {0: (0, 0, 10), 0.45: (0, 0, 30), 0.7: (0, 0, -50), 1.0: (0, 0, -36), 1.5: (0, 0, 10)}} for w in ('feuille1', 'feuille2')}
        a = 30 if ailes_ else 20
        A['buffet'] = cabre({0: (0, 0, 0, 0, 0), 0.45: dresse(a) + (30 if ailes_ else 22, -10), 0.7: (-4, -5, -3, 0, -3), 0.9: (-3, -4, -3, 0, -3), 1.5: (0, 0, 0, 0, 0)}, 1.5,
                            {0: (0, 0, f, 0), 0.45: (-6, 0, -12, 0), 0.7: (-14, 6, -28, 0), 0.95: (-10, 4, -20, 0), 1.5: (0, 0, f, 0)}, extra)

    # rugissement : gueule au ciel
    ts = {0: (0, 0, 0), 0.4: (-3, -4, 0), 0.8: (5, 0, 2), 1.7: (5, 0, 2), 2.2: (0, 0, 0)}
    co = {t: Corps(*v) for t, v in ts.items()}
    b = melange(corps_t(co), PT.pistes(sorted(ts), co), cou_cles({0: (0, 0, f, 0), 0.4: (-12, 6, f, 0), 0.8: (26, 4, -34, 0), 1.05: (26, 4, -30, 5), 1.3: (26, 4, -35, -5),
                                                                1.55: (26, 4, -30, 4), 1.75: (22, 2, -28, 0), 2.2: (0, 0, f, 0)}))
    if ailes_:
        b.update({'aile1': {'rot': {0: pli[0], 0.8: (0, 6, 34), 1.7: (0, 6, 30), 2.2: pli[0]}}, 'aile2': {'rot': {0: pli[1], 0.8: (0, 4, 8), 1.7: (0, 4, 6), 2.2: pli[1]}},
                  'aile3': {'rot': {0: pli[2], 0.85: (0, 4, 8), 1.7: (0, 4, 6), 2.2: pli[2]}}})
    if feuilles_:
        b.update({w: {'rot': {0: (0, 0, 10), 0.8: (0, 0, -34), 1.2: (0, 0, -22), 1.7: (0, 0, -34), 2.2: (0, 0, 10)}} for w in ('feuille1', 'feuille2')})
    A['roar'] = anim(2.2, False, b, SIDED)

    # eclat en vol : un grand coup d'ailes
    b = cou_cles({0: (nez, -nez, f, 0), 0.4: (-20, 20, -26, 0), 1.0: (nez, -nez, f, 0)})
    if ailes_:
        b.update({'aile1': {'rot': {0: (0, 6, -10), 0.3: (0, 12, 40), 0.55: (8, -6, -52), 1.0: (0, 6, -10)}}, 'aile2': {'rot': {0: (0, 8, 10), 0.35: (0, 6, 22), 0.6: (0, 0, -14), 1.0: (0, 8, 10)}},
                  'aile3': {'rot': {0: (0, 8, 10), 0.35: (0, 6, 16), 0.65: (0, 0, -16), 1.0: (0, 8, 10)}}})
    A['flap'] = anim(1.0, False, b, SIDED)

    # ------------------------------------------------------------- mort : les pattes cedent, le cou s'allonge au sol
    T = 1.8
    ts = {0: (0, 0, 0), 0.4: (5, 1, 0), 1.0: (-5, bas * 0.7, -3), 1.3: (0, bas - 1.5, -3), T: (0, bas - 1.5, -3)}
    co = {t: Corps(*v) for t, v in ts.items()}

    def lache(n, s, t):
        k = max(0.0, min(1.0, (t - 0.4) / 0.9))
        return 0, etale[n] * k, 0
    b = melange(corps_t(co, None, {t: (0 if t < 1 else 3) for t in ts}), PT.pistes(sorted(ts), co, lache))
    r = sum(m.by_name[n].rotation[0] for n in C)
    plus = R['mort']
    for i, c in enumerate(C):
        r0 = m.by_name[c].rotation[0]
        fin = -r0 + (-plus if i == 0 else plus * 0.8 if i == nc - 1 else 0)
        b[c] = {'rot': {0: (0, 0, 0), 0.4: (5, 0, 0), 1.25: (fin, 5, 0), T: (fin, 5, 0)}}
    b['tete'] = {'rot': {0: (0, 0, 0), 0.4: (6, 0, 0), 1.3: (-m.by_name['tete'].rotation[0] * 0.8, 6, 8), T: (-m.by_name['tete'].rotation[0] * 0.8, 6, 8)}}
    b['tete_machoire'] = {'rot': {0: (f, 0, 0), 0.5: (-30, 0, 0), 1.3: (f * 0.3, 0, 0), T: (f * 0.3, 0, 0)}}
    for i, q in enumerate(Q):
        r0 = m.by_name[q].rotation[0]
        b[q] = {'rot': {0: (0, 0, 0), 0.4: (0, 3, 0), 1.3: (-r0 + (3 if i == 0 else 0), 7, 0), T: (-r0 + (3 if i == 0 else 0), 7, 0)}}
    if ailes_:
        b.update({'aile1': {'rot': {0: pli[0], 0.5: (0, 0, 40), 1.4: (0, -8, -26), T: (0, -8, -26)}}, 'aile2': {'rot': {0: pli[1], 1.4: (0, -6, 10), T: (0, -6, 10)}},
                  'aile3': {'rot': {0: pli[2], 1.4: (0, -10, 12), T: (0, -10, 12)}}})
    if feuilles_:
        b.update({w: {'rot': {0: (0, 0, 10), 0.5: (0, 0, 24), 1.5: (0, 0, -44), T: (0, 0, -44)}} for w in ('feuille1', 'feuille2')})
    A['death'] = anim(T, 'hold', b, SIDED)
    return A
