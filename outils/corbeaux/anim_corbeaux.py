"""Animations des corbeaux pillards et du Fumecorbeau.

Les pillards reprennent la classe Rang des pandas (cles echantillonnees, arme reorientee a chaque cle) : seules changent
la pose de garde (poses.py) et la facon de tenir l'arme, dont l'inclinaison s'ajoute ici a celle de la garde."""
import os
import sys
import chemins_corbeaux
import pillard
import poses
from geo import rot_matrix, matmul
from anim_epique import a, onde
sys.path.append(os.path.join(chemins_corbeaux.ICI, '..', 'pandas'))
import anim_pandas as AP                                               # noqa: E402

Z = (0, 0, 0)
sin = AP.sin


def tenir(*v, avant=0.35, fin=0.85, L=1.2):
    return {0: Z, avant: v, fin: v, L: Z}


class Pillard(AP.Rang):
    def __init__(self, rang):
        self.rang, self.e = rang, pillard.ECHELLE[rang]
        pose = {k: v[:3] for k, v in poses.debout(rang).items()}
        self.garde = {o: self.inclinaison(pose, o, c) for o, c in (('arme', 'r'), ('arme_g', 'l')) if o in pose}
        self.base = {k: v for k, v in pose.items() if k not in self.garde}
        self.os = {b.name for b in pillard.RANGS[rang]().bones}
        self.gauche, self.arme_os = False, 'arme'
        self.A = {}

    @staticmethod
    def bras(lire, c):
        return matmul(rot_matrix(*lire('bras_' + c)), matmul(rot_matrix(*lire('avbras_' + c)), rot_matrix(*lire('main_' + c))))

    def inclinaison(self, pose, arme, c):
        """Inclinaison de l'arme par rapport au buste dans une pose donnee."""
        return matmul(self.bras(lambda o: pose.get(o, Z), c), rot_matrix(*pose[arme]))

    def anim(self, nom, L, boucle, rot, pos=None, arme=Z, echelle=None, partiel=False, gauche=Z, garde=None):
        """arme, gauche : inclinaisons ajoutees a celle de la garde (rx < 0 = pointe vers l'avant), main droite et main gauche."""
        super().anim(nom, L, boucle, rot, pos, None, echelle, partiel)
        n, bones = max(1, round(L / 0.05)), self.A[nom]['bones']
        for o, c, ajout in (('arme', 'r', arme), ('arme_g', 'l', gauche)):
            G = (garde or self.garde).get(o)
            if G is None or ajout is None:
                continue
            for b in ('bras_' + c, 'avbras_' + c):                     # le bras doit etre dans le geste, sinon la marche le bougerait
                if b not in bones:
                    bones[b] = {'rotation': self.piste([(0, self.rot(rot, b, 0))], lambda v: [-v[0], -v[1], v[2]])}
            cles, av = [], Z
            for i in range(n + 1):
                t = L * i / n
                P = self.bras(lambda b: self.rot(rot, b, t), c)
                av = AP.euler(matmul(AP.inverse(P), matmul(rot_matrix(*AP.lire(ajout, t)), G)), av)
                cles.append((t, av))
            bones[o] = {'rotation': self.piste(cles, lambda v: [-v[0], -v[1], v[2]])}

    # ------------------------------------------------------------------ vie courante
    def souffle(self, L):
        return {
            'torse': sin(L, (1.3, 0, 0), n=2), 'bras_l': sin(L, (2, 0, 1.5), 0.1, n=2), 'bras_r': sin(L, (2, 0, -1.5), 0.1, n=2), 'queue': sin(L, (4, 3, 0), n=2),
            'cape': sin(L, (3, 0, 1), 0.2), 'cape_fumee': sin(L, (7, 4, 3), 0.35), 'foulard1': sin(L, (4, 8, 0), n=2), 'foulard2': sin(L, (8, 14, 0), 0.15, n=2),
            'butin': sin(L, (1.5, 0, 1), 0.1, n=2), 'encensoir': sin(L, (8, 0, 7), n=2), 'pagne': sin(L, (2, 0, 0), 0.1), 'col': sin(L, (1, 0, 0), 0.1, n=2),
        }

    def repos(self):
        """Tete d'oiseau : coups d'oeil secs, un claquement de bec."""
        L, s = 6.0, self.souffle(6.0)
        s['tete'] = {0: Z, 0.9: Z, 1.0: (-4, 26, 8), 2.0: (-4, 26, 8), 2.1: (3, -8, -14), 3.1: (3, -8, -14), 3.2: (0, -30, 4), 4.4: (0, -30, 4), 4.5: (-6, 0, 0), 5.4: (-6, 0, 0), 5.6: Z, 6: Z}
        s['machoire'] = {0: Z, 4.6: Z, 4.7: (-16, 0, 0), 4.8: Z, 4.9: (-16, 0, 0), 5.0: Z, 6: Z}
        self.anim('idle', L, True, s, {'torse': sin(L, (0, 0.2, 0), n=2)}, sin(L, (0.8, 0, 0.8), n=2))

    def pas(self, nom, T, amp, plie, bond, penche, bras):
        s = self.souffle(T)
        flex = lambda d: lambda t: (-plie * max(0, AP.math.sin(2 * AP.math.pi * (t / T - d))), 0, 0)
        for c, d, m in (('_l', 0, 1), ('_r', 0.5, -1)):
            s['cuisse' + c] = sin(T, (amp, 0, 0), d, (penche * 0.3, 0, 0))
            s['tibia' + c] = flex(d - 0.3)
            s['pied' + c] = sin(T, (-amp * 0.6, 0, 0), d)
            s['bras' + c] = sin(T, (-bras, 0, 0), d, (-penche * 0.7, 0, m * penche * 0.7))
        s.update({'bassin': sin(T, (0, 6, 2), 0.0), 'torse': sin(T, (2, -8, -2), 0.0, (-penche, 0, 0)), 'cou': sin(T, (7, 0, 0), 0.05, (penche * 0.3, 0, 0), 2),
                  'tete': sin(T, (-7, 2, 0), 0.05, (penche * 0.6, 0, 0), 2), 'queue': sin(T, (6, 8, 0), 0.1, (penche * 0.5, 0, 0)),
                  'cape': sin(T, (6, 0, 2), 0.1, (penche * 1.7 + 6, 0, 0), 2), 'cape_fumee': sin(T, (10, 5, 0), 0.3, (penche * 0.8, 0, 0), 2),
                  'foulard1': sin(T, (7, 8, 0), 0.1, (penche * 1.2, 0, 0), 2), 'foulard2': sin(T, (12, 12, 0), 0.25, n=2), 'encensoir': sin(T, (18, 0, 8), 0.2)})
        self.anim(nom, T, True, s, {'bassin': sin(T, (0, bond, 0), 0.1, n=2)}, sin(T, (4, 0, 2), 0.1, (-penche * 0.4, 0, 0)), gauche=sin(T, (4, 0, 2), 0.1))

    def monte(self):
        """En selle : la pose des apercus, avec le corps qui suit les battements d'ailes."""
        L, P = 2.0, {k: v[:3] for k, v in poses.assis(self.rang).items()}
        if self.rang != 'harponneur':                                  # seul le harponneur leve le bras pour lancer
            P.update({'bras_r': (34, 0, -18), 'avbras_r': (46, 0, 0)})
        garde = {'arme': self.inclinaison(P, 'arme', 'r')} if self.rang == 'harponneur' else dict(self.garde)
        P.pop('arme'), P.pop('arme_g', None)
        vieux, self.base = self.base, P
        s = self.souffle(L)
        s['bras_l'], s['bras_r'] = sin(L, (2, 0, 1), 0.1), sin(L, (3, 0, -2), 0.1)
        s['tete'] = {0: Z, 0.4: Z, 0.5: (0, 16, 4), 1.1: (0, 16, 4), 1.2: (0, -14, -4), 1.8: (0, -14, -4), 2.0: Z}
        s['cape'], s['cape_fumee'], s['foulard1'] = sin(L, (5, 0, 2), n=2), sin(L, (9, 5, 0), 0.2, n=2), sin(L, (6, 8, 0), 0.1, (24, 0, 0), 2)
        self.anim('monte', L, True, s, {'bassin': sin(L, (0, 0.4, 0))}, garde=garde)
        self.base = vieux
        self.selle, self.garde_selle = P, garde

    def cri(self):
        """Croassement : bras ouverts comme des ailes, bec vers le ciel."""
        L, k = 1.5, lambda *v: {0: Z, 0.2: tuple(-x * 0.3 for x in v), 0.45: v, 1.05: v, 1.5: Z}
        bec = {0: Z, 0.4: (-26, 0, 0), 0.55: (-6, 0, 0), 0.7: (-28, 0, 0), 0.85: (-6, 0, 0), 1.0: (-28, 0, 0), 1.5: Z}
        self.anim('cri', L, False, {'torse': k(12, 0, 0), 'cou': k(12, 0, 0), 'tete': k(16, 0, 0), 'machoire': bec, 'bras_l': k(10, 0, 62), 'bras_r': k(10, 0, -56),
                                    'cape': k(14, 0, 0), 'cape_fumee': k(20, 0, 0), 'queue': k(20, 0, 0)},
                  {'bassin': {0: Z, 0.2: (0, -1.2, 0), 0.45: Z, 1.5: Z}}, k(0, 0, -30), partiel=True, gauche=k(0, 0, 20))

    def mort(self):
        """Il tombe a genoux puis tout le corps s'amincit et monte en fumee (les particules suivent dans le code)."""
        L = 1.35
        s = {'bassin': {0: Z, 0.35: (10, 0, 4), 0.7: (-20, 0, 0), 1.35: (-26, 0, 0)}, 'torse': {0: Z, 0.3: (14, 0, 0), 0.7: (-20, 0, 0), 1.35: (-30, 0, 0)},
             'tete': {0: Z, 0.3: (18, 0, 0), 0.8: (-24, 0, 0), 1.35: (-30, 0, 10)}, 'machoire': {0: Z, 0.3: (-26, 0, 0), 1.35: (-14, 0, 0)}, 'cape': {0: Z, 1.35: (40, 0, 0)}, 'cape_fumee': {0: Z, 1.35: (50, 0, 0)}}
        for c, m in (('_l', 1), ('_r', -1)):
            s['cuisse' + c] = {0: Z, 0.7: (46, 0, m * 8), 1.35: (50, 0, m * 8)}
            s['tibia' + c] = {0: Z, 0.7: (-84, 0, 0), 1.35: (-88, 0, 0)}
            s['bras' + c] = {0: Z, 0.4: (20, 0, m * 40), 1.35: (-20, 0, m * 14)}
        self.anim('death', L, 'hold', s, {'bassin': {0: Z, 0.35: (0, -2, 0), 0.7: (0, -9, 0), 1.35: (0, -9, 0)}}, {0: Z, 0.7: (-40, 0, -30), 1.35: (-60, 0, -40)})
        r = self.A['death']['bones'].setdefault('root', {})
        r['scale'] = {t: {'vector': v, 'easing': 'linear'} for t, v in (('0.0', [1, 1, 1]), ('0.75', [1, 1, 1]), ('1.05', [0.72, 1.12, 0.72]), ('1.35', [0.02, 1.5, 0.02]))}

    # ------------------------------------------------------------------ gestes propres a chaque rang
    def dagues(self):
        """Deux coups de dague croises, le corps lance en avant ; touches a 0,25 et 0,45 s."""
        self.anim('attack', 0.7, False, {
            'torse': {0: Z, 0.12: (4, -30, 0), 0.25: (-20, 30, 0), 0.45: (-20, -34, 0), 0.7: Z}, 'tete': {0: Z, 0.12: (0, 22, 0), 0.25: (12, -22, 0), 0.45: (12, 26, 0), 0.7: Z},
            'bras_r': {0: Z, 0.12: (30, 0, -34), 0.25: (56, 0, 30), 0.45: (0, 0, -10), 0.7: Z}, 'avbras_r': {0: Z, 0.12: (20, 0, 0), 0.25: (-40, 0, 0), 0.45: Z, 0.7: Z},
            'bras_l': {0: Z, 0.25: (50, 0, 30), 0.45: (74, 0, -40), 0.7: Z}, 'avbras_l': {0: Z, 0.25: (20, 0, 0), 0.45: (-34, 0, 0), 0.7: Z}, 'machoire': {0: Z, 0.2: (-18, 0, 0), 0.5: (-18, 0, 0), 0.7: Z}},
            {'bassin': {0: Z, 0.25: (0, -1.6, -3), 0.45: (0, -1.8, -4), 0.7: Z}}, {0: Z, 0.12: (30, 0, 0), 0.25: (-50, 30, 0), 0.45: (-10, 0, 0), 0.7: Z}, partiel=True,
            gauche={0: Z, 0.25: (30, 0, 0), 0.45: (-50, -30, 0), 0.7: Z})

    def chaparde(self):
        """La main gauche plonge, attrape et fourre dans le sac du dos."""
        self.anim('recharge', 0.9, False, {
            'torse': {0: Z, 0.2: (-24, -16, 0), 0.5: (6, 14, 0), 0.9: Z}, 'bras_l': {0: Z, 0.2: (86, 0, -20), 0.5: (110, 0, 30), 0.65: (120, 0, 20), 0.9: Z},
            'avbras_l': {0: Z, 0.2: (-40, 0, 0), 0.5: (60, 0, 0), 0.65: (70, 0, 0), 0.9: Z}, 'butin': {0: Z, 0.55: Z, 0.65: (-10, 0, 0), 0.8: (4, 0, 0), 0.9: Z},
            'machoire': {0: Z, 0.5: (-20, 0, 0), 0.6: Z, 0.7: (-20, 0, 0), 0.9: Z}}, None, Z, partiel=True, gauche=(0, 0, 0))

    def estoc(self):
        self.anim('attack', 0.8, False, {
            'torse': {0: Z, 0.24: (4, -30, 0), 0.40: (-16, 26, 0), 0.52: (-16, 26, 0), 0.8: Z}, 'tete': {0: Z, 0.24: (-2, 26, 0), 0.40: (10, -22, 0), 0.52: (10, -22, 0), 0.8: Z},
            'bras_r': {0: Z, 0.24: (-40, 0, -4), 0.40: (46, 0, 8), 0.52: (46, 0, 8), 0.8: Z}, 'avbras_r': {0: Z, 0.24: (30, 0, 0), 0.40: (-34, 0, 0), 0.52: (-34, 0, 0), 0.8: Z},
            'bras_l': {0: Z, 0.24: (40, 0, 0), 0.40: (-20, 0, 14), 0.8: Z}, 'machoire': {0: Z, 0.3: (-20, 0, 0), 0.5: (-20, 0, 0), 0.8: Z}},
            {'bassin': {0: Z, 0.24: (0, -0.6, 2), 0.40: (0, -1.8, -4), 0.52: (0, -1.8, -4), 0.8: Z}}, Z, partiel=True)

    def lancer(self):
        """Jet de harpon, bras arme au-dessus de l'epaule ; le harpon part a 0,6 s.  Meme geste a pied et en selle."""
        depart = tuple(x - y for x, y in zip(self.selle['bras_r'], self.base['bras_r']))
        coude = tuple(x - y for x, y in zip(self.selle['avbras_r'], self.base['avbras_r']))
        plus = lambda v, d: tuple(x + y for x, y in zip(v, d))
        garde, self.garde = self.garde, self.garde_selle
        self.anim('tir', 1.2, False, {
            'torse': {0: Z, 0.35: (8, -26, 0), 0.6: (-18, 22, 0), 0.8: (-18, 22, 0), 1.2: Z}, 'tete': {0: Z, 0.35: (-6, 24, 0), 0.6: (14, -18, 0), 0.8: (14, -18, 0), 1.2: Z},
            'bras_r': {0: depart, 0.35: plus(depart, (40, 0, 0)), 0.6: plus(depart, (-46, 0, 10)), 0.8: plus(depart, (-60, 0, 14)), 1.2: depart},
            'avbras_r': {0: coude, 0.35: plus(coude, (34, 0, 0)), 0.6: plus(coude, (-26, 0, 0)), 0.8: plus(coude, (-20, 0, 0)), 1.2: coude},
            'bras_l': {0: Z, 0.35: (40, 0, 0), 0.6: (-10, 0, 20), 1.2: Z}, 'machoire': {0: Z, 0.5: (-24, 0, 0), 0.8: (-24, 0, 0), 1.2: Z}}, None,
            {0: Z, 0.35: (6, 0, 0), 0.6: (-8, 0, 0), 0.8: (-8, 0, 0), 1.2: Z}, partiel=True)
        self.garde = garde
        # le harpon a quitte la main : il reapparait quand le bras revient
        self.A['tir']['bones']['arme']['scale'] = {t: {'vector': [s, s, s], 'easing': 'linear'} for t, s in (('0.0', 1), ('0.59', 1), ('0.6', 0.001), ('1.0', 0.001), ('1.2', 1))}

    def fumigation(self):
        """L'encensoir tourne au-dessus de la tete puis crache sa fumee ; elle part a 0,6 s."""
        self.anim('sort', 1.3, False, {'torse': tenir(8, 14, 0, L=1.3), 'tete': tenir(10, 0, 0, L=1.3), 'machoire': tenir(-20, 0, 0, L=1.3), 'bras_l': {0: Z, 0.3: (110, 0, 0), 0.6: (60, 0, -6), 0.85: (60, 0, -6), 1.3: Z},
                                       'avbras_l': {0: Z, 0.3: (-30, 0, 0), 0.6: (-60, 0, 0), 0.85: (-60, 0, 0), 1.3: Z}, 'encensoir': {0: Z, 0.2: (0, 0, 40), 0.35: (-60, 0, 0), 0.6: (70, 0, 0), 0.8: (30, 0, 0), 1.0: (-16, 0, 0), 1.3: Z},
                                       'bras_r': tenir(40, 0, -14, L=1.3), 'avbras_r': tenir(-20, 0, 0, L=1.3)}, {'bassin': tenir(0, -0.8, 0, L=1.3)}, tenir(10, 0, 0, L=1.3), partiel=True)

    def coup_baton(self):
        self.anim('attack', 0.8, False, {
            'torse': {0: Z, 0.24: (10, -20, 0), 0.42: (-20, 20, 0), 0.8: Z}, 'tete': {0: Z, 0.24: (0, 14, 0), 0.42: (12, -14, 0), 0.8: Z},
            'bras_r': {0: Z, 0.24: (70, 0, -8), 0.42: (26, 0, 6), 0.8: Z}, 'avbras_r': {0: Z, 0.42: (-26, 0, 0), 0.8: Z}},
            {'bassin': {0: Z, 0.42: (0, -1, -2.4), 0.8: Z}}, {0: Z, 0.24: (28, 0, 0), 0.42: (-60, 0, 0), 0.55: (-56, 0, 0), 0.8: Z}, partiel=True)

    def moisson(self):
        """La faux part derriere l'epaule et moissonne tout devant lui ; touche a 0,6 s."""
        self.anim('attack', 1.2, False, {
            'torse': {0: Z, 0.38: (8, -54, 0), 0.60: (-16, 46, 0), 0.78: (-12, 56, 0), 1.2: Z}, 'tete': {0: Z, 0.38: (0, 46, 0), 0.60: (10, -36, 0), 0.78: (8, -44, 0), 1.2: Z},
            'bras_r': {0: Z, 0.38: (36, 0, -44), 0.60: (48, 0, 10), 0.78: (40, 0, 24), 1.2: Z}, 'avbras_r': {0: Z, 0.38: (-14, 0, 0), 0.60: (-34, 0, 0), 0.78: (-26, 0, 0), 1.2: Z},
            'bras_l': {0: Z, 0.38: (50, 0, -14), 0.60: (0, 0, 40), 0.78: (-8, 0, 40), 1.2: Z}, 'machoire': {0: Z, 0.38: (-26, 0, 0), 0.78: (-22, 0, 0), 1.2: Z},
            'cape': {0: Z, 0.60: (20, 0, 16), 0.85: (24, 0, 8), 1.2: Z}, 'cape_fumee': {0: Z, 0.60: (20, 0, 10), 1.2: Z}},
            {'bassin': {0: Z, 0.38: (0, -0.5, 1.5), 0.60: (0, -2.0, -3), 0.78: (0, -2.0, -3), 1.2: Z}},
            {0: Z, 0.38: (-10, 40, -30), 0.60: (-46, -10, -30), 0.78: (-44, -40, -30), 1.2: Z}, partiel=True)

    def tout(self):
        lourd = self.rang == 'roi'
        self.repos()
        self.pas('walk', 1.15 if lourd else 0.95, 24, 26, 0.5, 4, 12)
        self.pas('run', 0.64 if lourd else 0.46 if self.rang == 'rodeur' else 0.54, 42, 52, 1.2, 20 if self.rang == 'rodeur' else 13, 26)
        self.monte(), self.cri(), self.mort()
        for geste in {'rodeur': (self.dagues, self.chaparde), 'harponneur': (self.estoc, self.lancer), 'enfumeuse': (self.fumigation, self.coup_baton), 'roi': (self.moisson,)}[self.rang]:
            geste()
        return self.A


def pillards(rang):
    return Pillard(rang).tout()


# ====================================================================== Fumecorbeau
SOL = {'aile': 0.001, 'pliee': 1.0}
VOL = {'aile': 1.0, 'pliee': 0.001}


def fumees(L, n=1):
    return {'fumee%d' % i: {'rot': onde(L, Z, (6, 7 + i, 5), 0.17 * i, cycles=n, n=8 * n)} for i in (1, 2, 3)}


def fumecorbeau(e):
    A = {}
    A['idle'] = a(6.0, True, dict(fumees(6, 2), **{
        'corps': {'rot': onde(6, Z, (1, 0, 0), cycles=2, n=16)},
        'cou': {'rot': {0: Z, 1.4: (-4, 12, 0), 2.4: (-4, 12, 0), 3.0: (6, -14, 0), 4.6: (6, -14, 0), 6: Z}},
        'tete': {'rot': {0: Z, 0.8: Z, 0.9: (0, 18, 10), 1.9: (0, 18, 10), 2.0: (4, 10, -12), 2.8: (4, 10, -12), 2.9: (0, -20, 0), 4.4: (0, -20, 8), 5.2: Z, 6: Z}},
        'machoire': {'rot': {0: Z, 4.6: Z, 4.7: (-14, 0, 0), 4.85: Z, 5.0: (-14, 0, 0), 5.15: Z, 6: Z}},
        'pliee': {'rot': {0: Z, 3.2: Z, 3.4: (0, 0, 8), 3.6: (0, 0, 1), 3.8: (0, 0, 7), 4.1: Z, 6: Z}}, 'queue': {'rot': onde(6, Z, (3, 5, 0), cycles=2, n=16)},
    }), SOL, e)

    def pas(L, amp, tete, bond):
        return a(L, True, dict(fumees(L), **{
            'corps': {'rot': onde(L, Z, (0, 0, 4)), 'pos': onde(L, (0, bond, 0), (0, bond, 0), cycles=2, n=12)},
            'cou': {'rot': onde(L, Z, (tete, 0, -3), cycles=2, n=12)}, 'tete': {'rot': onde(L, Z, (-tete, 0, 0), cycles=2, n=12)},
            'patte': {'rot': onde(L, Z, (amp, 0, 0)), 'rot_r': onde(L, Z, (-amp, 0, 0))}, 'queue': {'rot': onde(L, Z, (3, 8, 0))},
        }), SOL, e)
    A['walk'], A['run'] = pas(1.2, 24, 7, 0.4), pas(0.6, 36, 9, 1.0)

    def vol(L, amp, corps=2, aile=8, pattes=-60, tete=20):
        return a(L, True, dict(fumees(L), **{
            'corps': {'rot': onde(L, (corps, 0, 0), (2, 0, 0)), 'pos': onde(L, Z, (0, -amp * 0.07, 0))},
            'cou': {'rot': onde(L, (-26, 0, 0), (-3, 0, 0))}, 'tete': {'rot': onde(L, (tete, 0, 0), (2, 0, 0))}, 'patte': {'rot': (pattes, 0, 0), 'pos': (0, 2, 2)},
            'aile': {'rot': onde(L, (0, 0, aile), (amp * 0.15, 0, amp))}, 'aile2': {'rot': onde(L, Z, (0, 0, amp * 0.6), 0.14)},
            'aile3': {'rot': onde(L, (0, 0, -6), (0, 0, amp * 0.7), 0.24)}, 'queue': {'rot': onde(L, (5, 0, 0), (amp * 0.18, 0, 0), 0.3)},
        }), VOL, e)
    A['vol'], A['plane'] = vol(1.3, 34), vol(3.0, 4, -4, 12)
    # attaque en vol : ailes hautes, serres en avant, le bec frappe
    A['pique'] = a(0.8, False, {
        'corps': {'rot': {0: (2, 0, 0), 0.25: (34, 0, 0), 0.5: (20, 0, 0), 0.8: (2, 0, 0)}}, 'patte': {'rot': {0: (-60, 0, 0), 0.25: (46, 0, 8), 0.5: (30, 0, -8), 0.8: (-60, 0, 0)}, 'pos': (0, 2, 2)},
        'aile': {'rot': {0: (0, 0, 8), 0.25: (0, 0, 52), 0.5: (0, 0, -14), 0.8: (0, 0, 8)}}, 'aile2': {'rot': {0: Z, 0.25: (0, 0, 14), 0.5: (0, 0, -16), 0.8: Z}},
        'cou': {'rot': {0: (-26, 0, 0), 0.25: (-10, 0, 0), 0.45: (-52, 0, 0), 0.8: (-26, 0, 0)}}, 'tete': {'rot': {0: (20, 0, 0), 0.45: (24, 0, 0), 0.8: (20, 0, 0)}},
        'machoire': {'rot': {0: Z, 0.2: (-26, 0, 0), 0.4: (-26, 0, 0), 0.5: Z, 0.8: Z}},
    }, VOL, e)
    A['attack'] = a(0.7, False, {
        'corps': {'rot': {0: Z, 0.2: (5, 0, 0), 0.36: (-8, 0, 0), 0.7: Z}}, 'cou': {'rot': {0: Z, 0.2: (22, 0, 0), 0.36: (-44, 0, 0), 0.7: Z}},
        'tete': {'rot': {0: Z, 0.2: (-14, 0, 0), 0.36: (20, 0, 0), 0.7: Z}}, 'machoire': {'rot': {0: Z, 0.2: (-28, 0, 0), 0.34: (-20, 0, 0), 0.4: Z, 0.7: Z}},
        'pliee': {'rot': {0: Z, 0.2: (0, 0, 16), 0.7: Z}},
    }, None, e)
    A['cri'] = a(1.5, False, {
        'cou': {'rot': {0: Z, 0.2: (-8, 0, 0), 0.4: (14, 0, 0), 1.1: (12, 0, 0), 1.5: Z}}, 'tete': {'rot': {0: Z, 0.4: (16, 0, 0), 0.6: (6, 0, 0), 0.75: (18, 0, 0), 0.95: (6, 0, 0), 1.1: (16, 0, 0), 1.5: Z}},
        'machoire': {'rot': {0: Z, 0.4: (-28, 0, 0), 0.6: (-6, 0, 0), 0.75: (-28, 0, 0), 0.95: (-6, 0, 0), 1.1: (-28, 0, 0), 1.4: Z}},
        'pliee': {'rot': {0: Z, 0.4: (0, 0, 18), 1.1: (0, 0, 14), 1.5: Z}}, 'queue': {'rot': {0: Z, 0.4: (16, 0, 0), 1.1: (12, 0, 0), 1.5: Z}},
    }, None, e)
    # mort : il s'affaisse, puis le corps s'etire et part en fumee
    A['death'] = a(1.35, 'hold', {
        'corps': {'rot': {0: Z, 0.4: (14, 0, 4), 0.8: (-8, 0, 10), 1.35: (-8, 0, 12)}, 'pos': {0: Z, 0.4: Z, 0.8: (0, -9, 0), 1.35: (0, -9, 0)}},
        'cou': {'rot': {0: Z, 0.4: (16, 0, 0), 0.9: (-46, 0, 8), 1.35: (-50, 0, 8)}}, 'tete': {'rot': {0: Z, 0.4: (18, 0, 0), 1.35: (-6, 0, 20)}}, 'machoire': {'rot': {0: Z, 0.3: (-30, 0, 0), 1.35: (-16, 0, 0)}},
        'patte': {'rot': {0: Z, 0.8: (-40, 0, 26), 1.35: (-40, 0, 26)}}, 'pliee': {'rot': {0: Z, 0.4: (0, 0, 20), 0.9: (0, 0, 30), 1.35: (0, 0, 30)}},
    }, SOL, e)
    A['death']['bones'].setdefault('root', {})['scale'] = {t: {'vector': v, 'easing': 'linear'} for t, v in (('0.0', [1, 1, 1]), ('0.8', [1, 1, 1]), ('1.1', [0.75, 1.1, 0.75]), ('1.35', [0.02, 1.4, 0.02]))}
    return A
