"""Musique du combat contre le Grand Yeti, composee et synthetisee par programme (2 minutes).

    python3 outils/yeti/musique.py      (demande ffmpeg pour l'encodage .ogg)

Re mineur, 100 battements par minute : vent et clochettes de glace, tambours lourds (les pas du yeti),
basse obstinee, nappe de choeur, et un cor qui porte le theme.
"""
import os
import subprocess
import tempfile
import wave
import numpy as np
import commun

SR = 32000
BPM = 100
BEAT = 60.0 / BPM
BAR = BEAT * 4
NBARS = 50
DUREE = NBARS * BAR  # 120 s
N = int(DUREE * SR) + SR
G = np.random.RandomState(7)


def hz(n):
    return 440.0 * 2 ** ((n - 69) / 12.0)


def lp_rapide(x, fc):
    """Filtre passe-bas par FFT (rapide pour les longs signaux)."""
    X = np.fft.rfft(x)
    f = np.fft.rfftfreq(len(x), 1 / SR)
    X *= 1 / np.sqrt(1 + (f / fc) ** 4)
    return np.fft.irfft(X, len(x))


def env(n, a, r):
    t = np.arange(n) / SR
    e = np.minimum(1, t / max(a, 1e-4)) * np.exp(-t / r)
    return e


def ajouter(buf, t0, sig, gain):
    i = int(t0 * SR)
    j = min(len(buf), i + len(sig))
    if i < len(buf):
        buf[i:j] += sig[:j - i] * gain


def saw(f, n, det=0.0):
    t = np.arange(n) / SR
    return 2 * ((t * f * (1 + det)) % 1) - 1


def taiko(n=int(1.2 * SR), f0=70):
    t = np.arange(n) / SR
    f = f0 * (0.55 + 0.45 * np.exp(-t * 18))
    ph = 2 * np.pi * np.cumsum(f) / SR
    corps = np.sin(ph) * np.exp(-t * 4.5)
    peau = G.randn(n) * np.exp(-t * 40) * 0.35
    return corps + lp_rapide(peau, 1500)


def caisse(n=int(0.3 * SR)):
    t = np.arange(n) / SR
    s = G.randn(n) * np.exp(-t * 22)
    return s - lp_rapide(s, 900) * 0.8 + np.sin(2 * np.pi * 190 * t) * np.exp(-t * 30) * 0.5


def cloche(f, n=int(2.5 * SR)):
    t = np.arange(n) / SR
    I = 2.5 * np.exp(-t * 3)
    return np.sin(2 * np.pi * f * t + I * np.sin(2 * np.pi * f * 3.5 * t)) * np.exp(-t * 2.2) * np.minimum(1, t * 400)


def cor(f, dur):
    n = int(dur * SR)
    t = np.arange(n) / SR
    vib = 1 + 0.005 * np.sin(2 * np.pi * 5.2 * t) * np.minimum(1, t * 2)
    ph = 2 * np.pi * np.cumsum(f * vib) / SR
    s = sum(np.sin(k * ph) / k ** 1.3 for k in range(1, 9))
    e = np.minimum(1, t / 0.06) * np.minimum(1, (dur - t) / 0.12).clip(0) * (0.85 + 0.15 * np.exp(-t * 3))
    return s * e


def choeur(fs, dur):
    n = int(dur * SR)
    t = np.arange(n) / SR
    s = np.zeros(n)
    for f in fs:
        for det in (-0.004, 0, 0.005):
            vib = 1 + 0.004 * np.sin(2 * np.pi * (4.6 + det * 100) * t + det * 900)
            ph = 2 * np.pi * np.cumsum(f * (1 + det) * vib) / SR
            s += np.sin(ph) + 0.35 * np.sin(2 * ph) + 0.18 * np.sin(3 * ph) + 0.1 * np.sin(5 * ph)
    e = np.minimum(1, t / 0.9) * np.minimum(1, (dur - t) / 0.9).clip(0)
    return s * e / (3 * len(fs))


# grille d'accords (2 mesures chacun) : Rem Sib Fa Do / Rem Sib Solm La
ACC = [(50, 53, 57), (46, 50, 53), (53, 57, 60), (48, 52, 55), (50, 53, 57), (46, 50, 53), (43, 46, 50), (45, 49, 52)]


def accord(bar):
    return ACC[(bar // 2) % len(ACC)]


# theme du cor : (mesure relative, temps, duree en temps, note)
THEME = [(0, 0, 1.5, 62), (0, 1.5, 0.5, 64), (0, 2, 2, 65), (1, 0, 1, 64), (1, 1, 1, 62), (1, 2, 2, 57),
         (2, 0, 1.5, 58), (2, 1.5, 0.5, 60), (2, 2, 2, 62), (3, 0, 3, 57), (4, 0, 1.5, 65), (4, 1.5, 0.5, 67), (4, 2, 2, 69),
         (5, 0, 1, 67), (5, 1, 1, 65), (5, 2, 2, 64), (6, 0, 1.5, 62), (6, 1.5, 0.5, 64), (6, 2, 2, 65), (7, 0, 4, 61)]


def main():
    L = np.zeros(N)
    pad = np.zeros(N)
    # vent : bruit filtre qui souffle par vagues, tout le morceau
    vent = lp_rapide(G.randn(N), 500)
    t = np.arange(N) / SR
    vent *= (0.5 + 0.5 * np.sin(2 * np.pi * t / 7.3) ** 2) * 0.5
    L += vent * 0.35
    for bar in range(NBARS):
        t0 = bar * BAR
        a = accord(bar)
        intro, A, B, pont, C = bar < 8, 8 <= bar < 20, 20 <= bar < 32, 32 <= bar < 40, bar >= 40
        # nappe (scies desaccordees) ou choeur
        if bar % 2 == 0:
            n = int(2 * BAR * SR)
            if pont or intro:
                ajouter(pad, t0, choeur([hz(x) for x in a], 2 * BAR), 0.5 if pont else 0.3)
            else:
                s = sum(saw(hz(x), n, d) for x in a for d in (-0.003, 0.004))
                tt = np.arange(n) / SR
                s *= np.minimum(1, tt / 0.6) * np.minimum(1, (2 * BAR - tt) / 0.5).clip(0)
                ajouter(pad, t0, s, 0.07)
                ajouter(pad, t0, choeur([hz(x + 12) for x in a], 2 * BAR), 0.18 if C else 0.1)
        # clochettes de glace : arpege
        if intro or pont or B or C:
            notes = [a[0] + 24, a[1] + 24, a[2] + 24, a[1] + 24 + 12]
            pas = 1.0 if (intro or pont) else 0.5
            k = 0
            while k * pas < 4:
                ajouter(L, t0 + k * pas * BEAT, cloche(hz(notes[k % 4])), 0.06 if (intro or pont) else 0.04)
                k += 1
        # basse obstinee
        if A or B or C or (pont and bar >= 36):
            racine = a[0] - 12
            motif = [(0, 0.75), (0.75, 0.75), (1.5, 0.5), (2, 0.75), (2.75, 0.75), (3.5, 0.5)]
            for k, (tb, d) in enumerate(motif):
                nn = racine + (12 if k == 4 else 0) + (7 if k == 5 else 0)
                n = int(d * BEAT * SR)
                s = lp_rapide(saw(hz(nn), n), 380) * env(n, 0.005, 0.35)
                ajouter(L, t0 + tb * BEAT, s, 0.55)
        # tambours : les pas du yeti
        if A or B or C:
            for tb in (0, 1.5, 2, 3) if not C else (0, 0.75, 1.5, 2, 2.5, 3, 3.5):
                ajouter(L, t0 + tb * BEAT, taiko(f0=62 if tb in (0, 2) else 85), 0.7 if tb in (0, 2) else 0.45)
            for tb in (1, 3):
                ajouter(L, t0 + tb * BEAT, caisse(), 0.22)
        elif pont or (intro and bar >= 4):
            ajouter(L, t0, taiko(f0=55), 0.8)
            if pont and bar % 2 == 1:
                ajouter(L, t0 + 2 * BEAT, taiko(f0=55), 0.6)
        # theme au cor
        if B or C:
            base = bar - (20 if B else 40)
            m = base % 8
            octave = 12 if (C and base >= 8) else 0
            for (mb, tb, d, nn) in THEME:
                if mb == m:
                    ajouter(L, t0 + tb * BEAT, cor(hz(nn - 12 + octave), d * BEAT * 0.95), 0.16)
                    ajouter(L, t0 + tb * BEAT, cor(hz(nn - 24 + octave), d * BEAT * 0.95), 0.08)
    # dernier accord et grand coup de tambour
    fin = NBARS * BAR - BAR
    L += lp_rapide(pad, 2200)
    ajouter(L, fin + 2 * BEAT, taiko(int(2 * SR), 45), 1.0)
    # petite reverb (echos), puis normalisation et fondu de sortie
    out = L.copy()
    for k, (dl, g) in enumerate(((0.083, 0.3), (0.131, 0.25), (0.197, 0.2), (0.293, 0.15), (0.41, 0.1))):
        d = int(dl * SR)
        out[d:] += L[:-d] * g
    out = out[:int(DUREE * SR)]
    out = np.tanh(out / np.max(np.abs(out)) * 1.6) / np.tanh(1.6)
    fade = int(1.5 * SR)
    out[-fade:] *= np.linspace(1, 0, fade)
    out[:int(0.05 * SR)] *= np.linspace(0, 1, int(0.05 * SR))
    pcm = (out * 0.9 * 32767).astype(np.int16)
    wav = os.path.join(tempfile.mkdtemp(), 'boss_yeti.wav')
    with wave.open(wav, 'wb') as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes(pcm.tobytes())
    ogg = os.path.join(commun.ASSETS, 'sounds/boss_yeti.ogg')
    subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', wav, '-c:a', 'libvorbis', '-q:a', '4', ogg], check=True)
    print('boss_yeti.ogg : %.1f s' % DUREE)


if __name__ == '__main__':
    main()
