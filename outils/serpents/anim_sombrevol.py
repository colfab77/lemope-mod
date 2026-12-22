"""Animations de Sombrevol. Au sol, elle marche a quatre pattes sur ses poignets : on dit ou va le poignet, et le bras suit
(cinematique inverse dans l'espace). Les doigts se couchent vers l'arriere, la peau des flancs se resserre.
Memes noms et memes durees que les autres dragons (voir anim_quadrupedes)."""
import math
import chemins_serpents  # noqa: F401
from anims import anim
from geo import rot_matrix, matmul, matvec
import formes_serpents as F
import sombrevol as S
from anim_quadrupedes import Pattes, Corps, onde, melange, tourne

SIDED = ('aile1', 'aile2', 'aile3', 'doigt1', 'doigt2', 'doigt3', 'doigt4', 'voile1', 'voile2', 'oreille', 'arriere1', 'arriere2', 'arriere3')
OUVERT = dict(doigts=(0, 0, 0, 0), voile=1.0)
POIGNET = (18, 2.6, -21)
# main repliee : vers l'arriere et le haut, le long du flanc
MAIN = (0.3, 1.0, 0.62)
COUDE = (1.0, 0.75, 0.55)


def norme(v):
    n = math.sqrt(sum(x * x for x in v))
    return [x / n for x in v]


def repere(x, z):
    """Repere d'un os d'aile : x le long de l'os, z du cote de la peau."""
    x = norme(x)
    k = sum(a * b for a, b in zip(x, z))
    z = norme([z[i] - k * x[i] for i in range(3)])
    y = [z[1] * x[2] - z[2] * x[1], z[2] * x[0] - z[0] * x[2], z[0] * x[1] - z[1] * x[0]]
    return [[x[i], y[i], z[i]] for i in range(3)]


def proche(a, ref):
    """Meme rotation, ecrite au plus pres de l'angle precedent (l'interpolation prend alors le chemin court)."""
    def tour(v):
        return tuple(v[i] - 360 * round((v[i] - ref[i]) / 360) for i in range(3))
    b = (a[0] + 180, 180 - a[1], a[2] + 180)
    return min((tour(a), tour(b)), key=lambda v: sum((v[i] - ref[i]) ** 2 for i in range(3)))


def bras(corps, poignet, main=MAIN, peau=(0, -1, 0.35), pli=COUDE):
    """Angles des trois os (cote gauche) pour poser le poignet a cet endroit du monde."""
    piv = (0, 30, 0)
    R = F.transpose(rot_matrix(corps.a, 0, 0))

    def local(v, point=True):
        return [a + b for a, b in zip(matvec(R, [v[0] - piv[0], v[1] - corps.y - piv[1], v[2] - corps.z - piv[2]]), piv)] if point else matvec(R, v)
    E, W = S.EPAULE, local(poignet)
    d = [W[i] - E[i] for i in range(3)]
    n = math.sqrt(sum(x * x for x in d))
    L = min(max(n, abs(S.BRAS - S.AVBRAS) + 0.5), (S.BRAS + S.AVBRAS) * 0.998)
    d = [x / n for x in d]
    p = local(pli, False)
    k = sum(a * b for a, b in zip(p, d))
    p = norme([p[i] - k * d[i] for i in range(3)])
    ca = (S.BRAS ** 2 + L * L - S.AVBRAS ** 2) / (2 * S.BRAS * L)
    sa = math.sqrt(max(0, 1 - ca * ca))
    C = [S.BRAS * (d[i] * ca + p[i] * sa) for i in range(3)]
    B = [d[i] * L - C[i] for i in range(3)]
    arr = local((-0.2, -0.35, 1), False)
    f1, f2 = repere(C, arr), repere(B, local((0, 0, 1), False))
    f3 = repere(local(main, False), local(peau, False))
    return [F.euler(f1), F.euler(matmul(F.transpose(f1), f2)), F.euler(matmul(F.transpose(f2), f3))]


def ferme(serre=0.0):
    """Doigts couches en eventail serre, peau resserree."""
    return dict(doigts=tuple(a - (3 + i * (3.5 + serre)) for i, (a, _) in enumerate(S.DOIGTS)), voile=0.36)


def etat(out, t, canal, angles, reste):
    """Ajoute une cle d'aile a l'instant t."""
    for i in (1, 2, 3):
        p = out.setdefault('aile%d' % i, {}).setdefault(canal, {})
        ref = p[max(p)] if p else (0, 0, 0)
        p[t] = proche(tuple(angles[i - 1]), ref)
    for i in range(4):
        out.setdefault('doigt%d' % (i + 1), {}).setdefault(canal, {})[t] = (0, reste['doigts'][i], 0)
    for i, k in ((1, 1.25), (2, 1.0)):
        out.setdefault('voile%d' % i, {}).setdefault('ech' + canal[3:], {})[t] = (1, 1, min(1.0, reste['voile'] * k))


def ouverte(leve, coude=8.0, main=8.0, fleche=6.0, tors=0.0):
    return [(tors, fleche, leve), (0, 8, coude), (0, 8, main)]


def animations(m):
    PT = Pattes(m, ('arriere',))
    A = {}
    f = 6.0          # machoire au repos, entrouverte

    def corps_t(d, lacet=None, roulis=None):
        return {'corps': {'pos': {t: (0, c.y, c.z) for t, c in d.items()}, 'rot': {t: (c.a, lacet[t] if lacet else 0, roulis[t] if roulis else 0) for t, c in d.items()}}}

    def poses(temps, co, pas=None, **kw):
        """Ailes posees au sol ; pas(cote, t) -> decalage du poignet (x, y, z)."""
        out = {}
        for cote, canal in ((1, 'rot'), (-1, 'rot_r')):
            for t in temps:
                d = pas(cote, t) if pas else (0, 0, 0)
                etat(out, t, canal, bras(co[t], [POIGNET[i] + d[i] for i in range(3)], **kw), ferme())
        return out

    def tete(T, haut=2.0, regard=0.0, base=0.0, mach=f):
        out = {c: {'rot': onde(T, lambda p, i=i: (base / 2 + haut * 0.5 * math.sin(p + i * 0.5), regard * 0.3 * math.sin(p), 0))} for i, c in enumerate(('cou1', 'cou2'))}
        out['tete'] = {'rot': onde(T, lambda p: (-base + haut * math.sin(p + 2), regard * math.sin(p + 0.4), 0))}
        out['tete_machoire'] = {'rot': onde(T, lambda p: (mach + 1.5 * math.sin(p), 0, 0))}
        out['oreille'] = {'rot': onde(T, lambda p: (3 * math.sin(p), 0, 2 * math.sin(p + 1)))}
        for q in ('queue1', 'queue2'):
            out[q] = {'rot': onde(T, lambda p: (3 * math.sin(p + 1), 0, 0))}
        return out

    def coup(cles):
        """cles = {t: (cou, tete, machoire, lacet)}"""
        out = {c: {'rot': {t: (v[0] / 2, v[3] / 2, 0) for t, v in cles.items()}} for c in ('cou1', 'cou2')}
        out['tete'] = {'rot': {t: (v[1], v[3] * 0.4, 0) for t, v in cles.items()}}
        out['tete_machoire'] = {'rot': {t: (v[2], 0, 0) for t, v in cles.items()}}
        return out

    # ------------------------------------------------------------- repos
    T = 4.0
    ts = [round(T * i / 8, 3) for i in range(9)]
    co = {t: Corps(6 + 0.7 * math.sin(2 * math.pi * t / T), -0.6 - 0.8 * math.cos(2 * math.pi * t / T)) for t in ts}
    b = melange(corps_t(co), PT.pistes(ts, co), poses(ts, co), tete(T, 1.6, 9))
    # les oreilles cherchent les bruits, chacune de son cote
    b['oreille'] = {'rot': {0: (0, 0, 0), 0.9: (0, 0, 0), 1.1: (6, 26, -6), 1.9: (6, 26, -6), 2.2: (0, 0, 0), 4.0: (0, 0, 0)},
                    'rot_r': {0: (0, 0, 0), 2.3: (0, 0, 0), 2.5: (8, 20, -8), 3.3: (4, 24, -4), 3.6: (0, 0, 0), 4.0: (0, 0, 0)}}
    A['idle'] = anim(T, True, b, SIDED)

    # ------------------------------------------------------------- marche et course
    def allure(T, foulee, leve, appui, ph, n, rebond, tangage, bond):
        ts = [round(T * i / n, 3) for i in range(n + 1)]
        w = 2 * math.pi / T
        co = {t: Corps(6 + tangage * math.sin(w * t), -rebond + rebond * 0.7 * math.cos((1 if bond else 2) * w * t)) for t in ts}

        def pas(phase, t):
            p = (t / T + phase) % 1.0
            if p < appui:
                return 0.0, foulee * (p / appui - 0.5), 0.0
            q = (p - appui) / (1 - appui)
            s = q * q * (3 - 2 * q)
            return leve * math.sin(math.pi * q), foulee * (0.5 - s), -34 * math.sin(math.pi * q)

        def poignet(cote, t):
            y, z, _ = pas(ph[('avant', cote)], t)
            return y * 0.35, y, z
        z0 = {t: 0 if bond else 3 * math.sin(w * t) for t in ts}
        return anim(T, True, melange(corps_t(co, z0, {t: 0 if bond else 2.5 * math.sin(w * t + 0.8) for t in ts}), PT.pistes(ts, co, lambda n, c, t: pas(ph[('arriere', c)], t)),
                                     poses(ts, co, poignet), tete(T, 2.5)), SIDED)
    A['walk'] = allure(1.05, 19, 8, 0.62, {('arriere', 1): 0, ('avant', 1): 0.25, ('arriere', -1): 0.5, ('avant', -1): 0.75}, 16, 1.2, 1.0, False)
    # bonds : elle se jette sur ses deux poignets, puis ramene l'arriere
    A['run'] = allure(0.56, 27, 12, 0.44, {('arriere', 1): 0, ('arriere', -1): 0.06, ('avant', 1): 0.5, ('avant', -1): 0.56}, 12, 2.6, 7, True)

    # ------------------------------------------------------------- couchee
    T = 5.0
    ts = [round(T * i / 8, 3) for i in range(9)]
    bas = -13.5
    co = {t: Corps(2, bas + 0.6 * math.sin(2 * math.pi * t / T)) for t in ts}
    etale = PT.allonge('arriere', Corps(2, bas), 0.9, 1)
    b = melange(corps_t(co), PT.pistes(ts, co, lambda n, s, t: (0, etale, 0)), poses(ts, co, lambda s, t: (5, 0, 1), main=(0.5, 0.62, 0.9)), tete(T, 1.0, 0, 6, 8.0))
    b['oreille'] = {'rot': onde(T, lambda p: (22 + 2 * math.sin(p), 0, 0))}
    A['sit'] = anim(T, True, b, SIDED)

    # ------------------------------------------------------------- vol
    def en_vol(T, amp, milieu, tangage, monte, patte, etale=1.0, n=10):
        out = {}
        for i in range(n + 1):
            t = round(T * i / n, 3)
            p = 2 * math.pi * i / n
            haut = math.cos(p)
            # l'aile remonte a demi repliee, puis s'ouvre en grand pour frapper l'air
            remonte = max(0.0, -math.sin(p)) if amp > 10 else 0
            a = ouverte(milieu + amp * haut, 6 + amp * 0.42 * math.cos(p - 0.8), 6 + amp * 0.4 * math.cos(p - 1.5), 6 - 16 * remonte, 6 * math.sin(p) if amp > 10 else 0)
            a[1] = (0, 8 - 0 * remonte - 24 * remonte, a[1][2])
            etat(out, t, 'rot', a, dict(doigts=tuple((x - 8) * 0.22 * remonte for x, _ in S.DOIGTS), voile=1.0))
        b = melange(out, tete(T, 1.5, 0, -8, 4.0), {'corps': {'pos': onde(T, lambda p: (0, -monte * math.cos(p - 0.6), 0)), 'rot': onde(T, lambda p: (tangage + 1.5 * math.sin(p), 0, 0))}})
        for i in (1, 2, 3):
            b['arriere%d' % i] = {'rot': onde(T, lambda p, i=i: (patte[i - 1] + 4 * math.sin(p - i * 0.7), 0, 0)), 'rot_r': onde(T, lambda p, i=i: (patte[i - 1] + 4 * math.sin(p + 0.8 - i * 0.7), 0, 0))}
        b['tete']['rot'] = {t: (v[0] - tangage * 0.8, v[1], v[2]) for t, v in b['tete']['rot'].items()}
        b['oreille'] = {'rot': onde(T, lambda p: (16 + 4 * math.sin(p), 0, 0))}
        return anim(T, True, b, SIDED)
    A['fly'] = en_vol(1.0, 40, 6, 2, 5, (-46, -20, 24))
    # sur place : le corps se redresse, les pattes pendent
    A['hover'] = en_vol(1.1, 27, 4, 24, 6, (-26, 10, -26))
    A['glide'] = en_vol(3.0, 3, 9, -3, 1.2, (-50, -20, 24))

    # ------------------------------------------------------------- actions
    A['attack'] = anim(1.1, False, coup({0: (0, 0, f, 0), 0.26: (24, -4, -22, 0), 0.42: (-22, 8, -30, 0), 0.5: (-26, 12, f + 8, 0), 0.68: (-18, 8, f + 8, 16), 0.82: (-12, 6, f + 8, -12), 1.1: (0, 0, f, 0)}), SIDED)

    def cle_ailes(cles, co):
        """cles = {t: 'sol' ou (angles ouverts, etat)}"""
        out = {}
        for t, v in cles.items():
            if v == 'sol':
                etat(out, t, 'rot', bras(co[t], POIGNET), ferme())
            else:
                etat(out, t, 'rot', *v)
        return out
    hanche = PT.p['arriere'][0]

    def dresse(a):
        """Corps cabre de a degres autour de la hanche."""
        hy, hz = hanche[0] - 30, hanche[1]
        y, z = tourne(hy, hz, a)
        return Corps(a, hy - y, hz - z)
    grand = (ouverte(34, 12, 10, 10), OUVERT)
    # cri : elle se cabre, ailes grandes ouvertes, et hurle
    co = {0: Corps(6, -1), 0.6: dresse(34), 0.85: dresse(26), 1.7: dresse(28), 2.6: dresse(26), 3.0: Corps(6, -1)}
    vib = {0: (0, 0, f, 0), 0.6: (16, -24, 0, 0), 0.85: (-14, -8, -30, 0)}
    vib.update({round(0.85 + 0.2 * k, 2): (-14, -8, -30 - 3 * (k % 2), 7 * math.sin(k * 0.9)) for k in range(1, 9)})
    vib[3.0] = (0, 0, f, 0)
    b = melange(corps_t(co), PT.pistes(sorted(co), co), coup(vib), cle_ailes({0: 'sol', 0.6: (ouverte(48, 20, 18, 14), OUVERT), 0.9: grand, 1.7: (ouverte(40, 14, 12, 12), OUVERT), 2.6: grand, 3.0: 'sol'}, co))
    b['oreille'] = {'rot': {0: (0, 0, 0), 0.6: (34, 0, 0), 2.6: (34, 0, 0), 3.0: (0, 0, 0)}}
    A['breath'] = anim(3.0, False, b, SIDED)
    # coup d'ailes (impact a 0,7 s)
    co = {0: Corps(6, -1), 0.42: dresse(40), 0.7: Corps(2, -3, -4), 0.95: Corps(3, -3, -3), 1.5: Corps(6, -1)}
    A['buffet'] = anim(1.5, False, melange(corps_t(co), PT.pistes(sorted(co), co), coup({0: (0, 0, f, 0), 0.42: (4, -22, -8, 0), 0.7: (-16, 10, -30, 0), 0.95: (-12, 8, -20, 0), 1.5: (0, 0, f, 0)}),
                                           cle_ailes({0: 'sol', 0.42: (ouverte(62, 24, 22, 16), OUVERT), 0.7: (ouverte(2, -8, -8, -34), OUVERT), 0.95: (ouverte(4, -6, -5, -30), OUVERT), 1.5: 'sol'}, co)), SIDED)
    co = {0: Corps(6, -1), 0.5: dresse(22), 0.8: dresse(30), 1.7: dresse(28), 2.2: Corps(6, -1)}
    b = melange(corps_t(co), PT.pistes(sorted(co), co), coup({0: (0, 0, f, 0), 0.5: (-10, 0, f, 0), 0.8: (22, -16, -32, 0), 1.1: (22, -16, -28, 6), 1.4: (22, -16, -34, -6), 1.7: (20, -14, -28, 0), 2.2: (0, 0, f, 0)}),
                cle_ailes({0: 'sol', 0.8: (ouverte(44, 18, 14, 14), OUVERT), 1.7: (ouverte(38, 14, 12, 12), OUVERT), 2.2: 'sol'}, co))
    A['roar'] = anim(2.2, False, b, SIDED)
    b = coup({0: (-8, 6, 4, 0), 0.4: (-20, 12, -28, 0), 1.0: (-8, 6, 4, 0)})
    out = {}
    for t, a in ((0, ouverte(6)), (0.3, ouverte(58, 26, 22, 12)), (0.55, ouverte(-46, -14, -16, -8)), (1.0, ouverte(6))):
        etat(out, t, 'rot', a, OUVERT)
    A['flap'] = anim(1.0, False, melange(b, out), SIDED)

    # ------------------------------------------------------------- mort : elle s'effondre, les ailes s'etalent (le corps disparait apres 1 s)
    T = 0.95
    co = {0: Corps(6, -1), 0.3: dresse(18), 0.7: Corps(-2, bas - 2), T: Corps(-2, bas - 2)}
    b = melange(corps_t(co, None, {0: 0, 0.3: 0, 0.7: 5, T: 5}), PT.pistes(sorted(co), co, lambda n, s, t: (0, etale if t > 0.5 else 0, 0)),
                coup({0: (0, 0, f, 0), 0.3: (24, 0, -30, 0), 0.7: (-26, 6, 4, 10), T: (-26, 6, 4, 10)}),
                cle_ailes({0: 'sol', 0.3: (ouverte(36, 10, 8, 8), OUVERT), 0.7: (ouverte(-9, 6, 5, -6), OUVERT), T: (ouverte(-10, 6, 5, -6), OUVERT)}, co))
    A['death'] = anim(T, 'hold', b, SIDED)
    return A
