"""Le bruit de queue du peuple serpent : une vraie sonnette de crotale (gresillement sec et serre, qui monte puis retombe).

    python3 outils/egypte/sonnette_son.py      (depuis la racine ; demande ffmpeg)
"""
import os
import subprocess
import tempfile
import wave
import numpy as np

SR, DUREE = 44100, 1.9
SORTIE = 'src/main/resources/assets/lemopemodv2/sounds/sonnette_serpent.ogg'


def main():
    r = np.random.RandomState(7)
    n = int(SR * DUREE)
    x = np.zeros(n)
    t = 0.0
    while t < DUREE - 0.03:
        # chaque battement de la queue : quelques anneaux de corne qui s'entrechoquent
        for _ in range(3):
            i = int((t + r.rand() * 0.006) * SR)
            k = min(n - i, int(SR * 0.012))
            a = np.arange(k) / SR
            grain = r.randn(k) * np.exp(-a * r.uniform(350, 700))
            grain += 0.7 * np.sin(2 * np.pi * r.uniform(4200, 8200) * a) * np.exp(-a * 500)
            x[i:i + k] += grain * r.uniform(0.5, 1)
        t += 1 / (52 + 14 * np.sin(np.pi * t / DUREE)) * r.uniform(0.93, 1.07)
    f = np.fft.rfft(x)
    hz = np.fft.rfftfreq(n, 1 / SR)
    f *= np.clip((hz - 1500) / 1800, 0, 1) / (1 + (hz / 11000) ** 4)
    x = np.fft.irfft(f, n)
    a = np.arange(n) / SR
    x *= np.clip(a / 0.25, 0, 1) * np.clip((DUREE - a) / 0.55, 0, 1) * (0.85 + 0.15 * np.sin(2 * np.pi * 5 * a))
    pcm = (x / np.abs(x).max() * 0.8 * 32767).astype('<i2')
    with tempfile.TemporaryDirectory() as d:
        wav = os.path.join(d, 's.wav')
        with wave.open(wav, 'wb') as w:
            w.setnchannels(1)
            w.setsampwidth(2)
            w.setframerate(SR)
            w.writeframes(pcm.tobytes())
        subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', wav, '-c:a', 'libvorbis', '-q:a', '4', SORTIE], check=True)


if __name__ == '__main__':
    main()
