"""Animations des pandas et du grand tigre blanc.

Chaque rang a sa pose de garde (panda.pose) : les gestes s'ajoutent a elle.  Les cles sont echantillonnees (easing lineaire),
et l'os « arme » est recalcule a chaque cle : l'arme garde l'inclinaison voulue quel que soit le mouvement du bras."""
import math
import chemins  # noqa: F401
import panda
from geo import rot_matrix, matmul
import anim_betes
from anim_epique import a, onde

S = ('_l', '_r')


def inverse(M):
    return [[M[j][i] for j in range(3)] for i in range(3)]


def euler(M, avant=(0, 0, 0)):
    """Angles (X puis Y puis Z) d'une matrice, au plus pres des angles de la cle precedente."""
    d = math.degrees
    ry = math.asin(max(-1, min(1, -M[2][0])))
    rx, rz = math.atan2(M[2][1], M[2][2]), math.atan2(M[1][0], M[0][0])
    essais = [(d(rx), d(ry), d(rz)), (d(rx) + 180, 180 - d(ry), d(rz) + 180)]
    essais = [tuple(v - 360 * round((v - p) / 360) for v, p in zip(e, avant)) for e in essais]
    return min(essais, key=lambda e: sum((v - p) ** 2 for v, p in zip(e, avant)))


def lire(cles, t):
    """Valeur d'une piste a l'instant t : fonction, triplet fixe ou cles {t: triplet} adoucies."""
    if callable(cles):
        return cles(t)
    if isinstance(cles, tuple):
        return cles
    k = sorted(cles.items())
    if t <= k[0][0]:
        return k[0][1]
    for (t0, v0), (t1, v1) in zip(k, k[1:]):
        if t <= t1:
            f = (t - t0) / (t1 - t0)
            f = f * f * (3 - 2 * f)
            return tuple(x + (y - x) * f for x, y in zip(v0, v1))
    return k[-1][1]


def sin(L, amp, dephase=0.0, moy=(0, 0, 0), n=1):
    return lambda t: tuple(m + x * math.sin(2 * math.pi * (n * t / L - dephase)) for m, x in zip(moy, amp))


class Rang:
    def __init__(self, rang):
        self.rang, self.e = rang, panda.RANGS[rang][2]
        self.base = {k: v[:3] for k, v in panda.pose(rang).items()}
        self.os = {b.name for b in panda.build(rang).bones}
        self.gauche = rang == 'eclaireuse'                             # l'arc est dans la main gauche
        self.arme_os = None if rang == 'lutteur' else 'arme_g' if self.gauche else 'arme'
        self.A = {}

    def rot(self, piste, nom, t):
        b, v = self.base.get(nom, (0, 0, 0)), lire(piste.get(nom, (0, 0, 0)), t)
        return tuple(x + y for x, y in zip(b, v))

    def anim(self, nom, L, boucle, rot, pos=None, arme=(0, 0, 0), echelle=None, partiel=False):
        """rot : ajouts a la pose de garde ; arme : inclinaison de l'arme par rapport au buste (0 = verticale, rx < 0 = pointe en avant)."""
        pos = pos or {}
        n = max(1, round(L / 0.05))
        os_ = set(rot) | (set() if partiel else set(self.base))
        if self.arme_os and arme is not None:
            os_ |= {'bras_l', 'avbras_l'} if self.gauche else {'bras_r', 'avbras_r'}
        os_ = (os_ | set(pos)) & self.os - {self.arme_os}
        bones = {}
        for o in sorted(os_):
            ch = {}
            if o in rot or o in self.base:
                fixe = o not in rot or isinstance(rot[o], tuple)
                ch['rotation'] = self.piste([(L * i / n, self.rot(rot, o, L * i / n)) for i in range(1 if fixe else n + 1)], lambda v: [-v[0], -v[1], v[2]])
            if o in pos:
                ch['position'] = self.piste([(L * i / n, tuple(x * self.e for x in lire(pos[o], L * i / n))) for i in range(n + 1)], lambda v: [-v[0], v[1], v[2]])
            bones[o] = ch
        if self.arme_os and arme is not None:
            c, cles, av = 'l' if self.gauche else 'r', [], (0, 0, 0)
            for i in range(n + 1):
                t = L * i / n
                P = matmul(rot_matrix(*self.rot(rot, 'bras_' + c, t)), matmul(rot_matrix(*self.rot(rot, 'avbras_' + c, t)), rot_matrix(*self.rot(rot, 'main_' + c, t))))
                av = euler(matmul(inverse(P), rot_matrix(*lire(arme, t))), av)
                cles.append((t, av))
            bones[self.arme_os] = {'rotation': self.piste(cles, lambda v: [-v[0], -v[1], v[2]])}
        for o, s in (echelle or {}).items():
            if o in self.os:
                bones.setdefault(o, {})['scale'] = {'0.00': {'vector': [s, s, s]}}
        d = {'animation_length': L, 'bones': bones}
        if boucle:
            d['loop'] = True if boucle is True else 'hold_on_last_frame'
        self.A[nom] = d

    @staticmethod
    def piste(cles, conv):
        out, garde = {}, []
        for i, (t, v) in enumerate(cles):                              # une cle inutile (identique a ses voisines) n'est pas ecrite
            if 0 < i < len(cles) - 1 and all(abs(cles[i - 1][1][k] - v[k]) + abs(cles[i + 1][1][k] - v[k]) < 0.02 for k in range(3)):
                continue
            garde.append((t, v))
        for t, v in garde:
            out['%.3f' % t] = {'vector': [round(x, 2) for x in conv(v)], 'easing': 'linear'}
        return out

    # ------------------------------------------------------------------ vie courante
    def souffle(self, L):
        """Repos commun : respiration du ventre, oreilles, queue et tissus."""
        s = {
            'torse': sin(L, (1.4, 0, 0), n=2), 'machoire': sin(L, (-2, 0, 0), n=2),
            'bras_l': sin(L, (2, 0, 1.5), 0.1, n=2), 'bras_r': sin(L, (2, 0, -1.5), 0.1, n=2),
            'oreille_l': {0: (0, 0, 0), L * .38: (0, 0, 0), L * .40: (0, 0, -14), L * .43: (0, 0, 0), L: (0, 0, 0)},
            'oreille_r': {0: (0, 0, 0), L * .70: (0, 0, 0), L * .72: (0, 0, 14), L * .75: (0, 0, 0), L: (0, 0, 0)},
            'etendard': sin(L, (2, 3, 1)), 'etendard_l': sin(L, (2, 3, 1)), 'etendard_r': sin(L, (2, -3, -1), 0.2), 'cape': sin(L, (3, 0, 0), 0.2),
            'echarpe': sin(L, (5, 9, 0), n=2), 'vapeur': sin(L, (0, 0, 6)), 'theiere': sin(L, (0, 0, 1.2), n=2),
        }
        for i in range(1, 6):
            s['queue%d' % i] = sin(L, (2, 6 + i, 0), i * 0.1)
        return s

    def repos(self):
        L = 6.0
        s = self.souffle(L)
        s['tete'] = {0: (0, 0, 0), 1.2: (-2, 16, 3), 2.4: (-2, 16, 3), 3.4: (2, -14, -3), 4.6: (2, -14, -3), 6: (0, 0, 0)}
        self.anim('idle', L, True, s, {'torse': sin(L, (0, 0.18, 0), n=2), 'vapeur': sin(L, (0, 0.9, 0), n=2)}, sin(L, (0.8, 0, 0.8), n=2))

    def pas(self, nom, T, amp, plie, bond, penche, dandine, bras):
        """Demarche de panda : pas courts et lourds, tout le corps se dandine d'une patte sur l'autre."""
        s = self.souffle(T)
        flex = lambda d: lambda t: (-plie * max(0, math.sin(2 * math.pi * (t / T - d))), 0, 0)
        for c, d, m in (('_l', 0, 1), ('_r', 0.5, -1)):
            s['cuisse' + c] = sin(T, (amp, 0, 0), d)
            s['tibia' + c] = flex(d - 0.32)
            s['pied' + c] = sin(T, (-amp * 0.7, 0, 0), d)
            porte = self.arme_os and c == ('_l' if self.gauche else '_r')
            s['bras' + c] = sin(T, (-bras * (0.35 if porte else 1), 0, 0), d, (0, 0, m * 3))
        s.update({'bassin': sin(T, (0, 5, dandine), 0.0), 'torse': sin(T, (0, -7, -dandine * 1.3), 0.0, (-penche, 0, 0)),
                  'tete': sin(T, (1.5, 3, dandine * 0.7), 0.0, (penche * 0.8, 0, 0)), 'cape': sin(T, (5, 0, 0), 0.1, (penche * 1.6 + 6, 0, 0), 2),
                  'echarpe': sin(T, (6, 8, 0), 0.1, (penche * 0.8, 0, 0), 2), 'theiere': sin(T, (0, 0, dandine * 0.8), 0.15)})
        for k in ('etendard', 'etendard_l', 'etendard_r'):
            s[k] = sin(T, (4, 0, 3), 0.15, (penche * 0.7, 0, 0))
        for i in range(1, 6):
            s['queue%d' % i] = sin(T, (2, 8, 0), i * 0.12, (0, 0, 0))
        self.anim(nom, T, True, s, {'bassin': sin(T, (0, bond, 0), 0.1, n=2)}, sin(T, (3, 0, 2), 0.1, (penche * 0.6, 0, 0)))

    def monte(self):
        L = 2.0
        s = self.souffle(L)
        for c, m in (('_l', 1), ('_r', -1)):
            s['cuisse' + c] = tuple(x - y for x, y in zip((62, 0, m * 50), self.base['cuisse' + c]))
            s['tibia' + c] = (-62, 0, 0)
        s['tete'] = {0: (0, 0, 0), 0.7: (0, 10, 0), 1.4: (0, -10, 0), 2.0: (0, 0, 0)}
        self.anim('monte', L, True, s, {'bassin': sin(L, (0, 0.3, 0))})

    def cri(self):
        """Il se dresse, gueule vers le ciel, les bras grands ouverts."""
        L, k = 1.5, lambda *v: {0: (0, 0, 0), 0.2: tuple(-x * 0.3 for x in v), 0.45: v, 1.05: v, 1.5: (0, 0, 0)}
        tremble = lambda t: (20 * min(1, max(0, (t - 0.2) / 0.25)) * min(1, max(0, (1.5 - t) / 0.4)), 5 * math.sin(t * 26) if 0.45 < t < 1.05 else 0, 0)
        self.anim('cri', L, False, {'torse': k(14, 0, 0), 'tete': tremble, 'machoire': k(-28, 0, 0), 'bras_l': k(24, 0, 44), 'avbras_l': k(-10, 0, 0),
                                    'bras_r': k(24, 0, -34), 'avbras_r': k(-14, 0, 0), 'cuisse_l': k(0, 0, 7), 'cuisse_r': k(0, 0, -7)},
                  {'bassin': {0: (0, 0, 0), 0.2: (0, -1.2, 0), 0.45: (0, 0, 0), 1.5: (0, 0, 0)}}, {0: (0, 0, 0), 0.45: (0, 0, 16), 1.05: (0, 0, 16), 1.5: (0, 0, 0)}, partiel=True)

    def bloque(self):
        L, k = 0.6, lambda *v: {0: (0, 0, 0), 0.12: v, 0.36: v, 0.6: (0, 0, 0)}
        self.anim('bloque', L, False, {'torse': k(-8, -26, 0), 'tete': k(4, 22, 0), 'bras_l': k(46, 0, -14), 'avbras_l': k(50, 0, -20), 'bras_r': k(20, 0, 14), 'avbras_r': k(20, 0, 0)},
                  {'bassin': {0: (0, 0, 0), 0.12: (0, -1.4, 1.5), 0.36: (0, -1.4, 1.5), 0.6: (0, 0, 0)}}, k(0, 0, 38), partiel=True)

    def mort(self):
        """Il chancelle, tombe assis, puis bascule sur le dos."""
        L = 1.3
        z = (0, 0, 0)
        s = {'bassin': {0: z, 0.35: (6, 0, 4), 0.6: (18, 0, 0), 1.0: (86, 0, 0), 1.3: (84, 0, 0)}, 'torse': {0: z, 0.35: (-16, 0, 0), 1.0: (4, 0, 0), 1.3: (4, 0, 0)},
             'tete': {0: z, 0.35: (-14, 0, 0), 1.0: (12, 0, 0), 1.15: (4, 14, 0), 1.3: (4, 14, 0)}, 'machoire': {0: z, 1.0: (-18, 0, 0), 1.3: (-18, 0, 0)}}
        for c, m in (('_l', 1), ('_r', -1)):
            s['cuisse' + c] = {0: z, 0.35: (16, 0, 0), 0.6: (70, 0, m * 14), 1.0: (24, 0, m * 16), 1.3: (12, 0, m * 16)}
            s['tibia' + c] = {0: z, 0.35: (-30, 0, 0), 0.6: (-20, 0, 0), 1.3: (-8, 0, 0)}
            s['bras' + c] = {0: z, 0.5: (30, 0, m * 20), 1.0: (10, 0, m * 60), 1.3: (0, 0, m * 66)}
        for q in ('etendard', 'etendard_l', 'etendard_r', 'cape'):
            s[q] = {0: z, 1.0: (-9 if q != 'cape' else 0, 0, 0), 1.3: (-9 if q != 'cape' else 0, 0, 0)}
        self.anim('death', L, 'hold', s, {'bassin': {0: z, 0.35: (0, -1.5, 0), 0.6: (0, -5, 3), 1.0: (0, -4.4, 6), 1.3: (0, -4.4, 6)}}, {0: z, 0.6: (0, 0, -20), 1.0: (0, 0, -70), 1.3: (0, 0, -78)})

    # ------------------------------------------------------------------ gestes propres a chaque rang
    def estoc(self):
        """Lance : recul du buste, puis fente, la pointe droit devant."""
        z = (0, 0, 0)
        self.anim('attack_lance', 0.8, False, {
            'torse': {0: z, 0.24: (4, -32, 0), 0.40: (-14, 28, 0), 0.52: (-14, 28, 0), 0.8: z}, 'tete': {0: z, 0.24: (-2, 28, 0), 0.40: (8, -24, 0), 0.52: (8, -24, 0), 0.8: z},
            'bras_r': {0: z, 0.24: (-44, 0, -4), 0.40: (40, 0, 8), 0.52: (40, 0, 8), 0.8: z}, 'avbras_r': {0: z, 0.24: (34, 0, 0), 0.40: (-36, 0, 0), 0.52: (-36, 0, 0), 0.8: z},
            'bras_l': {0: z, 0.24: (40, 0, -10), 0.40: (-30, 0, 14), 0.52: (-30, 0, 14), 0.8: z}, 'machoire': {0: z, 0.3: (-20, 0, 0), 0.5: (-20, 0, 0), 0.8: z},
            'cuisse_l': {0: z, 0.40: (34, 0, 0), 0.52: (34, 0, 0), 0.8: z}, 'tibia_l': {0: z, 0.40: (-26, 0, 0), 0.52: (-26, 0, 0), 0.8: z},
            'cuisse_r': {0: z, 0.40: (-26, 0, 0), 0.52: (-26, 0, 0), 0.8: z}},
            {'bassin': {0: z, 0.24: (0, -0.6, 2), 0.40: (0, -2.0, -5), 0.52: (0, -2.0, -5), 0.8: z}},
            {0: z, 0.20: (-84, 32, 0), 0.40: (-80, -28, 0), 0.52: (-80, -28, 0), 0.8: z}, partiel=True)

    def poings(self):
        """Droite, gauche, puis les deux gantelets s'abattent ensemble."""
        z = (0, 0, 0)
        s = {'torse': {0: z, 0.12: (2, -30, 0), 0.24: (-8, 34, 0), 0.42: (-8, -34, 0), 0.62: (18, 0, 0), 0.80: (-34, 0, 0), 0.92: (-34, 0, 0), 1.2: z},
             'tete': {0: z, 0.24: (4, -26, 0), 0.42: (4, 26, 0), 0.62: (4, 0, 0), 0.80: (18, 0, 0), 0.92: (18, 0, 0), 1.2: z}, 'machoire': {0: z, 0.62: (-26, 0, 0), 0.92: (-26, 0, 0), 1.2: z}}
        for c, m, t0, t1 in (('_r', -1, 0.24, 0.42), ('_l', 1, 0.42, 0.24)):
            s['bras' + c] = {0: z, t0 - 0.12: (-34, 0, 0), t0: (56, 0, -m * 18), t0 + 0.12: (0, 0, 0), 0.64: (124, 0, m * 6), 0.80: (34, 0, -m * 14), 0.92: (34, 0, -m * 14), 1.2: z}
            s['avbras' + c] = {0: z, t0 - 0.12: (28, 0, 0), t0: (-54, 0, 0), t0 + 0.12: z, 0.64: (-20, 0, 0), 0.80: (-54, 0, 0), 0.92: (-54, 0, 0), 1.2: z}
        s['cuisse_l'] = {0: z, 0.42: (18, 0, 0), 0.62: z, 0.80: (14, 0, 4), 1.2: z}
        s['cuisse_r'] = {0: z, 0.24: (18, 0, 0), 0.62: z, 0.80: (14, 0, -4), 1.2: z}
        s['tibia_l'], s['tibia_r'] = [{0: z, 0.62: z, 0.80: (-30, 0, 0), 0.92: (-30, 0, 0), 1.2: z}] * 2
        self.anim('attack_poings', 1.2, False, s, {'bassin': {0: z, 0.24: (0, -0.5, -2), 0.42: (0, -0.5, -2.5), 0.62: (0, 1.5, 0), 0.80: (0, -2.6, -3), 0.92: (0, -2.6, -3), 1.2: z}}, None, partiel=True)

    def fauchard(self):
        """Grande fauche : l'arme part derriere l'epaule droite et balaie tout devant lui."""
        z = (0, 0, 0)
        self.anim('attack_fauchard', 1.1, False, {
            'torse': {0: z, 0.35: (6, -52, 0), 0.55: (-14, 50, 0), 0.72: (-10, 58, 0), 1.1: z}, 'tete': {0: z, 0.35: (0, 44, 0), 0.55: (8, -40, 0), 0.72: (8, -46, 0), 1.1: z},
            'bras_r': {0: z, 0.35: (40, 0, -46), 0.55: (46, 0, 6), 0.72: (40, 0, 20), 1.1: z}, 'avbras_r': {0: z, 0.35: (-20, 0, 0), 0.55: (-34, 0, 0), 0.72: (-26, 0, 0), 1.1: z},
            'bras_l': {0: z, 0.35: (56, 0, -22), 0.55: (0, 0, 34), 0.72: (-10, 0, 36), 1.1: z}, 'machoire': {0: z, 0.35: (-28, 0, 0), 0.72: (-24, 0, 0), 1.1: z},
            'cuisse_l': {0: z, 0.55: (22, 0, 4), 0.72: (22, 0, 4), 1.1: z}, 'cuisse_r': {0: z, 0.55: (-20, 0, -4), 0.72: (-20, 0, -4), 1.1: z},
            'tibia_l': {0: z, 0.55: (-22, 0, 0), 0.72: (-22, 0, 0), 1.1: z}, 'cape': {0: z, 0.55: (16, 0, 14), 0.8: (20, 0, 8), 1.1: z}},
            {'bassin': {0: z, 0.35: (0, -0.5, 1.5), 0.55: (0, -1.8, -3), 0.72: (0, -1.8, -3), 1.1: z}},
            {0: z, 0.35: (-48, 40, 0), 0.55: (-86, -20, 0), 0.72: (-84, -50, 0), 1.1: z}, partiel=True)

    def infusion(self):
        """Maitre du the : il leve la lanterne, la theiere bascule et crache sa vapeur."""
        z = (0, 0, 0)
        k = lambda *v: {0: z, 0.4: v, 0.85: v, 1.3: z}
        self.anim('sort', 1.3, False, {'torse': k(-12, 0, -6), 'tete': k(14, 0, 4), 'bras_r': k(70, 0, -6), 'avbras_r': k(-24, 0, 0), 'bras_l': k(70, 0, 18), 'avbras_l': k(-10, 0, 0),
                                       'theiere': {0: z, 0.4: (-14, 0, -20), 0.6: (-14, 0, -12), 0.8: (-14, 0, -20), 1.3: z}, 'machoire': k(-8, 0, 0)},
                  {'vapeur': {0: z, 0.4: (3, 5, -2), 0.85: (5, 9, -4), 1.3: z}, 'bassin': k(0, -0.8, 0)}, k(-16, 0, 0), partiel=True)

    def coup_baton(self):
        z = (0, 0, 0)
        self.anim('attack', 0.8, False, {
            'torse': {0: z, 0.24: (12, -20, 0), 0.42: (-20, 20, 0), 0.8: z}, 'tete': {0: z, 0.24: (0, 14, 0), 0.42: (12, -14, 0), 0.8: z},
            'bras_r': {0: z, 0.24: (86, 0, -8), 0.42: (30, 0, 6), 0.8: z}, 'avbras_r': {0: z, 0.24: (-10, 0, 0), 0.42: (-30, 0, 0), 0.8: z}},
            {'bassin': {0: z, 0.42: (0, -1, -2.4), 0.8: z}}, {0: z, 0.24: (34, 0, 0), 0.42: (-66, 0, 0), 0.55: (-62, 0, 0), 0.8: z}, partiel=True)

    def tir_arc(self):
        """Arc tendu devant elle, la main droite va a la corde puis a la joue ; la fleche part a 0,7 s (voir PandaEntity)."""
        z = (0, 0, 0)
        k = lambda v, w=None: {0: z, 0.28: v, 0.70: v, 0.76: w or v, 1.0: v, 1.3: z}
        d = lambda n, v: tuple(x - y for x, y in zip(v, self.base.get(n, z)))
        self.anim('tir_arc', 1.3, False, {
            'torse': k((2, -44, 0), (6, -44, 0)), 'tete': k((-2, 42, 0)), 'bras_l': k(d('bras_l', (88, 0, 42)), d('bras_l', (94, 0, 42))), 'avbras_l': k(d('avbras_l', (4, 0, 0))),
            'bras_r': {0: z, 0.28: d('bras_r', (74, 0, 34)), 0.60: d('bras_r', (74, 0, -34)), 0.70: d('bras_r', (74, 0, -36)), 0.76: d('bras_r', (66, 0, -54)), 1.3: z},
            'avbras_r': {0: z, 0.28: d('avbras_r', (34, 0, 20)), 0.60: d('avbras_r', (30, 0, 96)), 0.70: d('avbras_r', (30, 0, 98)), 0.76: d('avbras_r', (30, 0, 74)), 1.3: z}},
            {'bassin': {0: z, 0.28: (0, -0.8, 0), 1.0: (0, -0.8, 0), 1.3: z}}, k((-4, 44, 0)), partiel=True)

    def offre(self):
        """Le maitre du the tend une tasse : petit salut, buste penche."""
        z = (0, 0, 0)
        k = lambda *v: {0: z, 0.35: v, 0.8: v, 1.2: z}
        self.anim('recharge', 1.2, False, {'torse': k(-20, 0, 0), 'tete': k(-10, 0, 0), 'bras_l': k(60, 0, -8), 'avbras_l': k(-10, 0, 0)}, None, k(10, 0, 0), partiel=True)

    def tout(self):
        lourd = self.rang in ('lutteur', 'general')
        self.repos()
        self.pas('walk', 1.2 if lourd else 0.9 if self.rang == 'eclaireuse' else 1.05, 22, 26, 0.45, 2, 5 if lourd else 3.6, 12)
        self.pas('run', 0.66 if lourd else 0.52, 38, 48, 1.1, 14, 5, 30)
        self.monte(), self.cri(), self.bloque(), self.mort()
        gestes = {'sentinelle': (self.estoc,), 'lutteur': (self.poings,), 'maitre_the': (self.infusion, self.offre, self.coup_baton),
                  'eclaireuse': (self.tir_arc, self.coup_pied), 'general': (self.fauchard,)}
        for geste in gestes[self.rang]:
            geste()
        return self.A

    def coup_pied(self):
        z = (0, 0, 0)
        self.anim('attack', 0.7, False, {'cuisse_r': {0: z, 0.2: (-24, 0, 0), 0.36: (86, 0, 0), 0.7: z}, 'tibia_r': {0: z, 0.2: (-50, 0, 0), 0.36: z, 0.7: z},
                                         'torse': {0: z, 0.36: (18, 16, 0), 0.7: z}, 'tete': {0: z, 0.36: (-10, -12, 0), 0.7: z}}, None, None, partiel=True)


def pandas(rang):
    return Rang(rang).tout()


# ====================================================================== tigre
def tigre(e):
    A = anim_betes.loup(e)
    for k in ('swim', 'sneak'):
        A.pop(k)
    A['run'] = A['sprint']

    def queue(L, amp, moy=0, n=1):                                     # la longue queue serpente jusqu'au panache
        return {'queue%d' % i: {'rot': onde(L, (moy if i == 1 else 0, 0, 0), (amp * 0.25, amp * (0.6 + 0.2 * i), 0), 0.13 * i, cycles=n, n=8 * n)} for i in range(1, 6)}
    for nom, L, amp, n in (('idle', 6.0, 7, 2), ('walk', 1.1, 7, 1), ('sprint', 0.6, 6, 1)):
        A[nom]['bones'].update(a(L, True, queue(L, amp, 0, n), None, e)['bones'])
    A['saut'] = a(0.8, True, dict({
        'corps': {'rot': onde(0.8, (8, 0, 0), (2, 0, 0))}, 'epaule': {'rot': (58, 0, 0)}, 'avpatte': {'rot': (-12, 0, 0)}, 'main': {'rot': (-20, 0, 0)},
        'cuisse': {'rot': (-50, 0, 0)}, 'tibia': {'rot': (18, 0, 0)}, 'pied': {'rot': (-30, 0, 0)}, 'cou': {'rot': (-8, 0, 0)}, 'oreille': {'rot': (26, 0, 0)},
    }, **queue(0.8, 4, -8)), None, e)
    z = (0, 0, 0)
    # coup de patte puis morsure
    A['attack'] = a(0.7, False, {
        'corps': {'rot': {0: z, 0.2: (9, 0, 0), 0.36: (-5, 0, 0), 0.7: z}, 'pos': {0: z, 0.2: (0, 0.5, 2), 0.36: (0, -1, -6), 0.7: z}},
        'epaule': {'rot': {0: z, 0.2: (-10, 0, 0), 0.36: (8, 0, 0), 0.7: z}, 'rot_r': {0: z, 0.2: (76, 0, 22), 0.36: (24, 0, -16), 0.7: z}},
        'avpatte': {'rot': {0: z}, 'rot_r': {0: z, 0.2: (30, 0, 0), 0.36: (-6, 0, 0), 0.7: z}}, 'main': {'rot': {0: z}, 'rot_r': {0: z, 0.2: (-50, 0, 0), 0.36: (10, 0, 0), 0.7: z}},
        'cou': {'rot': {0: z, 0.2: (14, 0, 0), 0.38: (-16, 0, 0), 0.7: z}}, 'tete': {'rot': {0: z, 0.2: (12, 0, 0), 0.38: (-6, 0, 0), 0.7: z}},
        'machoire': {'rot': {0: z, 0.22: (-44, 0, 0), 0.42: (-2, 0, 0), 0.7: z}}, 'oreille': {'rot': {0: z, 0.2: (30, 0, 0), 0.5: (30, 0, 0), 0.7: z}},
    }, None, e)
    # rugissement : la tete monte, la gueule s'ouvre en grand, il secoue la criniere
    A['cri'] = a(1.5, False, {
        'cou': {'rot': {0: z, 0.2: (-10, 0, 0), 0.45: (16, 0, 0), 1.1: (14, 0, 0), 1.5: z}},
        'tete': {'rot': {0: z, 0.45: (14, 0, 0), 0.6: (14, 7, 5), 0.75: (14, -7, -5), 0.9: (14, 7, 5), 1.1: (12, 0, 0), 1.5: z}},
        'machoire': {'rot': {0: z, 0.4: (-48, 0, 0), 1.1: (-46, 0, 0), 1.4: z}}, 'oreille': {'rot': {0: z, 0.4: (34, 0, 0), 1.1: (34, 0, 0), 1.5: z}},
        'queue1': {'rot': {0: z, 0.4: (-16, 14, 0), 0.8: (-16, -14, 0), 1.5: z}}, 'queue3': {'rot': {0: z, 0.4: (0, 20, 0), 0.8: (0, -20, 0), 1.5: z}},
    }, None, e)
    return A


# ====================================================================== tigre aux ailes de feu
def tigre_feu(e):
    """Les gestes du tigre blanc, avec les ailes : relevees et repliees vers l'arriere au sol, grandes ouvertes en vol."""
    A = tigre(e)
    z = (0, 0, 0)

    def ailes(L, base, amp, n=1, d=0.0):                                # epaule, coude, poignet : l'onde court jusqu'au bout
        return {nom: {'rot': onde(L, b, x, d + 0.12 * i, cycles=n, n=max(8, 8 * n))} for i, (nom, b, x) in enumerate(zip(('aile', 'aile2', 'aile3'), base, amp))}
    REPOS = ((50, -34, 44), (0, -26, -8), (0, -30, -12))
    COURSE = ((34, -50, 26), (0, -30, -6), (0, -34, -8))
    for nom, L, base, amp, n in (('idle', 6.0, REPOS, ((3, 2, 4), (0, 3, 4), (0, 3, 5)), 2), ('walk', 1.1, REPOS, ((2, 2, 4), (0, 2, 3), (0, 2, 4)), 2),
                                 ('sprint', 0.6, COURSE, ((3, 3, 5), (0, 3, 4), (0, 3, 5)), 1)):
        A[nom]['bones'].update(a(L, True, ailes(L, base, amp, n), None, e)['bones'])
    A['run'] = A['sprint']
    pattes = {
        'epaule': {'rot': onde(1.2, (34, 0, 0), (4, 0, 0))}, 'avpatte': {'rot': onde(1.2, (-52, 0, 0), (6, 0, 0), 0.1)}, 'main': {'rot': (-30, 0, 0)},
        'cuisse': {'rot': onde(1.2, (-34, 0, 0), (4, 0, 0), 0.2)}, 'tibia': {'rot': (10, 0, 0)}, 'pied': {'rot': (-34, 0, 0)}, 'oreille': {'rot': (22, 0, 0)}}

    def vol(L, base, amp, pompe, d=0.0):
        s = dict(pattes, corps={'rot': onde(L, (2, 0, 0), (2, 0, 0)), 'pos': onde(L, z, (0, -pompe, 0))}, cou={'rot': onde(L, (-6, 0, 0), (-2, 0, 0))})
        s.update(ailes(L, base, amp))
        s.update({'queue%d' % i: {'rot': onde(L, (-7 if i < 3 else -3, 0, 0), (5, 3, 0), 0.12 * i)} for i in range(1, 6)})
        return a(L, True, s, None, e)
    A['vol'] = vol(1.2, ((0, 0, 8), z, (0, 0, -4)), ((7, 0, 36), (0, 0, 20), (0, 0, 24)), 1.8)
    A['plane'] = vol(2.4, ((-4, -6, 10), (0, -4, 2), (0, -6, 4)), ((1, 0, 3), (0, 0, 3), (0, 0, 5)), 0.6)
    A['saut'] = A['vol']
    # souffle de feu : la tete recule, puis la gueule crache droit devant pendant une seconde
    k = lambda r, v: {0: z, 0.22: r, 0.36: v, 1.1: v, 1.4: z}
    A['sort'] = a(1.4, False, {
        'cou': {'rot': k((16, 0, 0), (-12, 0, 0))}, 'machoire': {'rot': k((-8, 0, 0), (-46, 0, 0))}, 'oreille': {'rot': k((30, 0, 0), (30, 0, 0))},
        'tete': {'rot': {0: z, 0.22: (12, 0, 0), 0.36: (8, 0, 0), 0.6: (8, 9, 0), 0.85: (8, -9, 0), 1.1: (8, 0, 0), 1.4: z}}}, None, e)
    fin = lambda v, w: {'rot': {0: v, 0.5: tuple(x * 1.15 for x in v), 1.1: w, 1.4: w}}
    A['death']['bones'].update(a(A['death']['animation_length'], 'hold', {'aile': fin(REPOS[0], (8, -50, 6)), 'aile2': fin(REPOS[1], (0, -30, 0)), 'aile3': fin(REPOS[2], (0, -30, 0))}, None, e)['bones'])
    return A
