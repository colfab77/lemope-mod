"""Les sons de la decouverte des lieux, fabriques par calcul (rien a telecharger, aucun droit a demander).

    python3 outils/lieux/sons.py      (depuis la racine, demande numpy et ffmpeg)

lieu_arcanum : la premiere entree dans la dimension, cale sur les temps de decouverte/client/SceneArcanum.java.
lieu_<famille> : quelques notes a la premiere decouverte d'un biome (familles de decouverte/Lieu.java).
"""
import json
import os
import subprocess

import numpy as np

SONS = 'src/main/resources/assets/lemopemodv2/sounds'
F = 44100
rng = np.random.default_rng(134)


def hz(midi):
    return 440 * 2 ** ((midi - 69) / 12)


def temps(d):
    return np.arange(int(d * F)) / F


def filtre(x, bas=None, haut=None, pente=4):
    """Passe-bande doux, par Fourier."""
    n = len(x)
    f = np.fft.rfftfreq(n, 1 / F)
    g = np.ones(len(f))
    if bas:
        g *= 1 / np.sqrt(1 + (bas / np.maximum(f, 1e-3)) ** (2 * pente))
    if haut:
        g *= 1 / np.sqrt(1 + (f / haut) ** (2 * pente))
    return np.fft.irfft(np.fft.rfft(x) * g, n)


def bruit(d, bas, haut):
    x = filtre(rng.normal(size=int(d * F)), bas, haut)
    return x / (np.abs(x).max() + 1e-9)


def env(d, a, r):
    """Montee en a secondes, descente en r secondes."""
    t = temps(d)
    return np.sin(np.clip(t / a, 0, 1) * np.pi / 2) ** 2 * np.sin(np.clip((d - t) / r, 0, 1) * np.pi / 2) ** 2


def cloche(f, d, dur=1.0, brillance=1.0):
    t = temps(d)
    s = 0
    for r, a, k in ((.5, .35, .5), (1, 1, 1), (1.19, .5, 1.3), (1.5, .3, 1.5), (2, .55, 1.9), (2.74, .35 * brillance, 2.8), (3.76, .2 * brillance, 4), (5.4, .12 * brillance, 6)):
        s = s + a * np.sin(2 * np.pi * f * r * t + r) * np.exp(-t * k * 3 / d / dur)
    return s * np.minimum(1, t / .004)


def verre(f, d):
    t = temps(d)
    s = sum(a * np.sin(2 * np.pi * f * r * t) * np.exp(-t * k) for r, a, k in ((1, 1, 2.2), (2.76, .35, 4.5), (5.4, .15, 8), (1.003, .6, 2)))
    return s * np.minimum(1, t / .003)


def corde(f, d, eclat=.5, amorti=.996):
    """Corde pincee (Karplus-Strong)."""
    n = int(F / f)
    b = rng.uniform(-1, 1, n)
    k = max(1, int((1 - eclat) * 12))
    b = np.convolve(np.concatenate([b, b]), np.ones(k) / k, 'same')[n // 2:n // 2 + n]
    total = int(d * F)
    out = np.zeros(total + n)
    out[:n] = b - b.mean()
    for i in range(n, total + n, n):
        prec = out[i - n:i]
        bloc = amorti * .5 * (prec + np.roll(prec, 1))
        fin = min(i + n, total + n)
        out[i:fin] = bloc[:fin - i]
    # la boucle a un nombre entier d'echantillons : on relit un peu plus lentement ou plus vite pour que la note soit juste
    x = np.interp(np.arange(total) * f * n / F, np.arange(total + n), out, right=0)
    x *= np.minimum(1, (total - np.arange(total)) / (.1 * F))
    return x / np.abs(x).max()


def tambour(f0, f1, d, claque=.3):
    t = temps(d)
    f = f1 + (f0 - f1) * np.exp(-t * 18)
    s = np.sin(2 * np.pi * np.cumsum(f) / F) * np.exp(-t * 4.5 / d)
    return s + claque * bruit(d, 200, 1800) * np.exp(-t * 40)


def souffle(f, d, a=.15, vib=5, prof=.006, air=.25):
    """Une flute : presque pure, avec de l'air et un vibrato qui arrive tard."""
    t = temps(d)
    v = 1 + prof * np.sin(2 * np.pi * vib * t) * np.clip((t - .3) / .6, 0, 1)
    attaque = 1 - .03 * np.exp(-t * 14)
    ph = 2 * np.pi * np.cumsum(f * v * attaque) / F
    s = np.sin(ph) + .28 * np.sin(2 * ph) + .1 * np.sin(3 * ph)
    return (s + air * filtre(rng.normal(size=len(t)), f * .8, f * 3) * 2) * env(d, a, min(.7, d * .5))


def choeur(f, d, a, r, voyelle='o', voix=7):
    """Des voix : dents de scie desaccordees passees dans les formants d'une voyelle."""
    t = temps(d)
    s = np.zeros(len(t))
    for _ in range(voix):
        g = f * (1 + rng.normal() * .0035)
        v = 1 + .004 * np.sin(2 * np.pi * rng.uniform(4, 5.6) * t + rng.uniform(0, 6))
        ph = np.cumsum(g * v) / F + rng.uniform()
        s += 2 * (ph % 1) - 1
    formants = {'o': ((400, 1), (780, .5), (2500, .06)), 'a': ((680, 1), (1150, .6), (2700, .12)), 'ou': ((320, 1), (700, .25), (2300, .03))}[voyelle]
    n = len(s)
    fr = np.fft.rfftfreq(n, 1 / F)
    g = sum(p * np.exp(-((fr - c) / (90 + c * .09)) ** 2) for c, p in formants) + .05 * np.exp(-fr / 600)
    s = np.fft.irfft(np.fft.rfft(s) * g, n)
    return s / np.abs(s).max() * env(d, a, r)


class Piste:
    def __init__(self, d):
        self.n = int(d * F)
        self.sec = np.zeros((2, self.n))
        self.salle = np.zeros((2, self.n))

    def pose(self, t, x, g=1.0, pan=0.0, echo=.35):
        i = int(t * F)
        x = np.asarray(x)[:max(0, self.n - i)]
        for c, p in ((0, np.cos((pan + 1) * np.pi / 4)), (1, np.sin((pan + 1) * np.pi / 4))):
            self.sec[c, i:i + len(x)] += x * g * p
            self.salle[c, i:i + len(x)] += x * g * p * echo
        return self

    def rendre(self, salle=2.6, clair=5000):
        """Ajoute une grande salle (reverberation) et regle le niveau."""
        t = temps(salle)
        out = []
        for c in range(2):
            ri = filtre(rng.normal(size=len(t)), 160, clair, 2) * np.exp(-t * 6.9 / salle) * np.minimum(1, t / .02)
            ri /= np.sqrt((ri ** 2).sum())
            m = self.n + len(ri)
            m2 = 1 << (m - 1).bit_length()
            out.append(self.sec[c] + np.fft.irfft(np.fft.rfft(self.salle[c], m2) * np.fft.rfft(ri, m2), m2)[:self.n] * 1.1)
        x = np.array(out)
        fin = int(.8 * F)
        x[:, -fin:] *= np.linspace(1, 0, fin) ** 2
        x = np.tanh(x / np.abs(x).max() * 1.25)
        return x / np.abs(x).max()


def ecrire(nom, x, volume):
    pcm = (x.T * volume * 32767).astype('<i2').tobytes()
    cible = os.path.join(SONS, nom + '.ogg')
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-f', 's16le', '-ar', str(F), '-ac', '2', '-i', '-', '-map_metadata', '-1', '-fflags', '+bitexact',
                    '-flags:a', '+bitexact', '-c:a', 'libvorbis', '-q:a', '4', cible], input=pcm, check=True)
    rms = 20 * np.log10(np.sqrt((x ** 2).mean()) * volume)
    print('%-16s %4.1f s  %5.1f dB  %3d Ko' % (nom, x.shape[1] / F, rms, os.path.getsize(cible) // 1024))


# ------------------------------------------------------------------ la premiere entree (temps de SceneArcanum)
def arcanum():
    p = Piste(12.5)
    # 0 : le noir, un grondement et des murmures
    t = temps(6)
    p.pose(0, np.sin(2 * np.pi * 36.7 * t + .6 * np.sin(2 * np.pi * .7 * t)) * env(6, 1.6, 2.2), .55, 0, .1)
    p.pose(0, bruit(6, 40, 160) * env(6, 1.5, 2), .35, 0, .2)
    for k in range(26):
        d = rng.uniform(.12, .34)
        c = rng.choice([900, 1500, 2300, 3200])
        p.pose(.2 + 3.6 * rng.uniform() ** .8, bruit(d, c * .8, c * 1.3) * env(d, d * .3, d * .6), rng.uniform(.03, .085), rng.uniform(-1, 1), 1.0)
    # 0,6 a 2,4 : l'anneau s'embrase
    d = 2.2
    t = temps(d)
    p.pose(.5, bruit(d, 300, 2600) * (t / d) ** 2.2 * np.clip((d - t) / .25, 0, 1), .32, -.3, .6)
    ph = np.cumsum(hz(38) * 2 ** (t / d)) / F
    p.pose(.5, filtre(2 * (ph % 1) - 1, 60, 900) * (t / d) ** 2 * np.clip((d - t) / .12, 0, 1), .22, .3, .6)
    # 2,4 : la cloche et le titre, re mineur
    p.pose(2.4, cloche(hz(38), 6.5, 1, .8), .5, 0, .7).pose(2.4, cloche(hz(50), 5, .8, .6), .2, 0, .7)
    p.pose(2.4, tambour(90, 34, 2.4, .2), .8, 0, .4)
    for n, g, pan in ((38, .5, 0), (45, .42, -.5), (50, .42, .5), (53, .36, -.3), (57, .3, .3)):
        p.pose(2.5, choeur(hz(n), 2.9, .5, .8, 'ou'), g * .8, pan, .8)
    for i, n in enumerate((74, 77, 81, 82, 81)):
        p.pose(2.75 + i * .33, verre(hz(n), 2.2), .055, (-1) ** i * .6, 1.2)
    # 4,9 : l'eclipse s'ouvre, l'air est aspire puis tout se libere en re majeur
    d = 1.1
    t = temps(d)
    p.pose(3.95, bruit(d, 500, 6000) * (t / d) ** 4, .4, 0, .3)
    p.pose(5.05, tambour(120, 30, 3, .5), 1.1, 0, .5).pose(5.05, bruit(3.4, 60, 1800) * np.exp(-temps(3.4) * 1.7), .5, 0, .6)
    p.pose(5.05, cloche(hz(50), 6, 1, 1), .28, -.2, .8).pose(5.1, cloche(hz(57), 6, 1, 1), .16, .3, .8)
    for n, g, pan in ((38, .5, 0), (45, .45, -.4), (50, .45, .4), (57, .42, -.6), (62, .4, .6), (66, .34, 0), (69, .26, .2)):
        p.pose(5.05, choeur(hz(n), 5.6, .35, 3.6, 'a'), g * .85, pan, .9)
    for i, n in enumerate((74, 78, 81, 86, 90, 93)):
        p.pose(5.35 + i * .16, verre(hz(n), 3), .06, (-1) ** i * .7, 1.2)
    return p.rendre(4.2, 4500)


# ------------------------------------------------------------------ les biomes
def nature():
    p = Piste(6)
    for i, n in enumerate((62, 69, 74, 78, 81, 86)):
        p.pose(.1 + i * .13, corde(hz(n), 3.2, .45, .997), .5 - .04 * i, -.6 + .24 * i, .5)
    for n, pan in ((50, 0), (57, -.4), (66, .4)):
        p.pose(.2, choeur(hz(n), 4.6, 1.2, 2.4, 'o'), .16, pan, .7)
    p.pose(1.05, souffle(hz(81), .55), .17, .2, .8).pose(1.55, souffle(hz(83), .4), .15, .2, .8).pose(1.92, souffle(hz(86), 1.9), .19, .2, .8)
    for t0 in (1.3, 2.7, 3.1):  # un oiseau
        t = temps(.16)
        p.pose(t0, np.sin(2 * np.pi * np.cumsum(2900 + 900 * np.sin(t / .16 * 9)) / F) * env(.16, .03, .08), .035, rng.uniform(-.9, .9), 1)
    return p.rendre(2.4)


def petales():
    p = Piste(6)
    for t0, n, g in ((.05, 50, .5), (.1, 62, .55), (.45, 69, .5), (.62, 70, .4), (.95, 74, .55), (1.5, 69, .4), (1.68, 67, .35), (2.05, 62, .55), (2.1, 57, .35)):
        t = temps(3)
        p.pose(t0, corde(hz(n), 3, .8, .9965), g, rng.uniform(-.5, .5), .5)
    p.pose(.95, souffle(hz(74), 2.7, .25, 4.6, .011, .5), .2, .3, .9)
    p.pose(.02, cloche(hz(43), 5, 1, .3), .12, 0, .6)
    return p.rendre(2.8)


def gel():
    p = Piste(6.2)
    d = 5
    t = temps(d)
    p.pose(0, bruit(d, 350, 1100) * env(d, 1, 2.6) * (.6 + .4 * np.sin(2 * np.pi * .45 * t)), .16, -.4, .5)
    for i, n in enumerate((88, 83, 80, 76, 83, 87, 92)):
        p.pose(.12 + i * .2, verre(hz(n), 3.2), .26 - .015 * i, (-1) ** i * .6, .9)
    for n, pan in ((52, 0), (59, -.5), (64, .5), (71, 0)):
        p.pose(.5, choeur(hz(n), 4.6, 1.3, 2.4, 'ou'), .17, pan, .8)
    p.pose(1.7, cloche(hz(64), 4, 1, 1), .16, 0, .9)
    return p.rendre(3.6, 8000)


def braise():
    p = Piste(6)
    for t0, g in ((.05, 1), (.6, .45), (.78, .6), (1.15, .9), (1.7, .4), (1.88, .55), (2.25, 1)):
        p.pose(t0, tambour(150, 62, .9, .35), g * .55, 0, .35)
    d = 5
    p.pose(0, bruit(d, 250, 900) * env(d, 1.4, 2.6), .12, .4, .5)
    for t0, n, dd in ((.35, 62, .5), (.8, 63, .3), (1.05, 66, .5), (1.5, 67, .28), (1.75, 66, .28), (1.98, 63, .3), (2.24, 62, 2.2)):
        s = souffle(hz(n), dd + .12, .06, 5.4, .012, .3)
        p.pose(t0, filtre(np.tanh(s * 2.2), 200, 2600), .24, -.15, .7)
    p.pose(.05, corde(hz(38), 4.5, .3, .998), .3, 0, .4).pose(2.25, corde(hz(45), 3, .4, .998), .22, .2, .4)
    return p.rendre(2.2, 3800)


def mort():
    # une valse de boite a musique, un peu fausse, et un glas
    p = Piste(6.4)
    p.pose(.02, cloche(hz(40), 6, 1, .6), .4, 0, .7)
    s = .3
    for i, n in enumerate((76, 79, 83, 84, 83, 79, 78, 75, 71, 76)):
        t0 = .25 + i * s + (.25 if i == 9 else 0)
        p.pose(t0, verre(hz(n) * (1 + rng.normal() * .004), 1.8), .25, (-1) ** i * .4, .8)
    for m in range(3):  # poum, tchac, tchac : des os
        for k, (bas, haut, g) in enumerate(((180, 700, .5), (900, 2600, .22), (900, 2600, .16))):
            d = .09
            p.pose(.25 + (3 * m + k) * s, bruit(d, bas, haut) * np.exp(-temps(d) * 55), g, .5 * (k - 1), .5)
    for n, pan in ((52, -.4), (55, .4), (59, 0)):
        p.pose(.4, choeur(hz(n), 5, 1.4, 2.4, 'ou'), .16, pan, .9)
    return p.rendre(3.4, 4200)


def abysses():
    p = Piste(6.4)
    d = 5.6
    p.pose(0, bruit(d, 120, 520) * env(d, 1.2, 2.4), .2, 0, .4)
    for f0, f1, t0, dd, pan in ((210, 330, .3, 1.5, -.5), (300, 165, 1.7, 2.3, .5)):  # le chant d'une baleine
        t = temps(dd) / dd
        f = f0 + (f1 - f0) * t ** 1.6 + 8 * np.sin(t * 40)
        ph = 2 * np.pi * np.cumsum(f) / F
        p.pose(t0, (np.sin(ph) + .3 * np.sin(2 * ph)) * env(dd, .4, .8), .2, pan, 1.1)
    for i, n in enumerate((69, 76, 81, 83, 88)):
        p.pose(.15 + i * .3, cloche(hz(n), 2.6, 1, .5), .12, (-1) ** i * .6, 1)
    for _ in range(16):  # des bulles
        dd = rng.uniform(.04, .09)
        t = temps(dd)
        f = rng.uniform(500, 1100)
        p.pose(rng.uniform(.1, 3.4), np.sin(2 * np.pi * np.cumsum(f * (1 + 9 * t)) / F) * env(dd, dd * .2, dd * .7), .07, rng.uniform(-.9, .9), .6)
    for n, pan in ((45, 0), (52, -.5), (61, .5)):
        p.pose(.6, choeur(hz(n), 5, 1.5, 2.6, 'ou'), .17, pan, .8)
    return p.rendre(4, 3200)


if __name__ == '__main__':
    ecrire('lieu_arcanum', arcanum(), .9)
    for f in (nature, petales, gel, braise, mort, abysses):
        ecrire('lieu_' + f.__name__, f(), .62)
    chemin = SONS + '.json'
    with open(chemin, encoding='utf-8') as fic:
        sons = json.load(fic)
    for nom in ('arcanum', 'nature', 'petales', 'gel', 'braise', 'mort', 'abysses'):
        sons['lieu_' + nom] = {'category': 'ambient', 'sounds': [{'name': 'lemopemodv2:lieu_' + nom, 'stream': nom == 'arcanum'}]}
    with open(chemin, 'w', encoding='utf-8') as fic:
        json.dump(sons, fic, ensure_ascii=False, indent=2)
        fic.write('\n')
