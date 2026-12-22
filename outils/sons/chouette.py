#!/usr/bin/env python3
"""Sons du Chuchoteur des Ombres (grande chouette), fabriques par calcul.

    python3 outils/sons/chouette.py        (depuis la racine du depot, demande ffmpeg)
"""
import os
import subprocess
import tempfile
import wave

import numpy as np

SORTIE = 'src/main/resources/assets/lemopemodv2/sounds'
F = 44100
rng = np.random.default_rng(7)


def note(duree, f0, f1, souffle=0.05, vibrato=0.006):
    """Un « hou » : son presque pur, doux au depart, qui retombe a la fin."""
    n = int(duree * F)
    t = np.linspace(0, 1, n)
    f = f0 + (f1 - f0) * t ** 2 + 0.06 * f0 * np.sin(np.pi * np.clip(t * 1.4, 0, 1))
    f = f * (1 + vibrato * np.sin(2 * np.pi * 11 * t * duree))
    ph = 2 * np.pi * np.cumsum(f) / F
    s = np.sin(ph) + 0.22 * np.sin(2 * ph) + 0.07 * np.sin(3 * ph)
    air = np.convolve(rng.normal(size=n), np.ones(40) / 40, 'same')
    env = np.minimum(1, t / 0.18) ** 1.5 * np.minimum(1, (1 - t) / 0.35) ** 1.3
    return (s + souffle * 20 * air) * env


def poser(total, *notes):
    s = np.zeros(int(total * F))
    for debut, x, g in notes:
        i = int(debut * F)
        s[i:i + len(x)] += x[:len(s) - i] * g
    # echo de foret
    for d, g in ((0.19, 0.22), (0.37, 0.12), (0.61, 0.06)):
        k = int(d * F)
        s[k:] += s[:-k] * g
    return s


def ecrire(nom, s):
    s = (s / np.abs(s).max() * 0.85 * 32767).astype('<i2')
    with tempfile.NamedTemporaryFile(suffix='.wav') as f:
        with wave.open(f.name, 'wb') as w:
            w.setnchannels(1)
            w.setsampwidth(2)
            w.setframerate(F)
            w.writeframes(s.tobytes())
        subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', f.name, '-c:a', 'libvorbis', '-q:a', '4',
                        os.path.join(SORTIE, nom + '.ogg')], check=True)


ecrire('chouette_hululement', poser(3.0, (0.0, note(0.32, 235, 225), 0.6), (0.5, note(0.22, 245, 235), 0.5),
                                    (0.78, note(1.25, 255, 205), 1.0)))
n = int(0.55 * F)
t = np.linspace(0, 1, n)
ph = 2 * np.pi * np.cumsum(900 + 500 * np.sin(np.pi * t) + 60 * rng.normal(size=n)) / F
ecrire('chouette_cri', poser(1.1, (0, (np.sign(np.sin(ph)) * 0.35 + np.sin(ph) + 0.5 * rng.normal(size=n))
                                   * np.minimum(1, t / 0.08) * (1 - t) ** 1.2, 1)))
