"""Prepare les musiques du mod : coupe les silences et les fins qui trainent, allege les graves, eclaircit les aigus, regle le volume,
puis ecrit les .ogg et met sounds.json a jour. Les originaux (MP3 ou WAV) ne sont pas dans le depot.

    python3 outils/musiques/preparer.py /mnt/project-files/musiques_a_integrer [nom ...]

Pour une nouvelle musique : une ligne dans MORCEAUX, son nom dans musique/MusiquesMod.java, puis l'associer a un biome
(MusiquesMod.biome) ou a un boss (LemopeBoss, avec la duree affichee ici).
"""
import json
import math
import os
import subprocess
import sys

import numpy as np

SONS = 'src/main/resources/assets/lemopemodv2/sounds'
# nom dans le mod -> fichier d'origine
MORCEAUX = {
    'biome_sanctuaire_verdoyant': 'biome_sanctuaire_verdoyant_2.mp3',
    'biome_valse_macabre': 'biome_valse_macabre.mp3',
    'biome_dunes_sans_fin': 'biome_dunes_sans_fin_2.mp3',
    'biome_braises_blanches': 'biome_braises_blanches_3.mp3',
    'biome_froidhiver': 'biome_froidhiver_1.mp3',
    'biome_montblizard': 'biome_montblizard_3.mp3',
    'boss_igrogne': 'Tusk and Timber.mp3',
    'boss_papillon': 'Aerial Onslaught.mp3',
    'boss_reine': 'boss_reine_squelettes.mp3',
}
MONO = {'boss_reine'}  # aussi sur disque : le juke-box a besoin d'un son mono pour baisser avec la distance
PAS = 0.25


def bornes(chemin):
    """Debut et fin utiles, en secondes : la ou le son depasse le volume habituel du morceau moins 14 dB."""
    brut = subprocess.run(['ffmpeg', '-v', 'error', '-i', chemin, '-vn', '-ac', '1', '-ar', '32000', '-f', 'f32le', '-'],
                          stdout=subprocess.PIPE, check=True).stdout
    x = np.frombuffer(brut, '<f4')
    n = int(32000 * PAS)
    db = np.array([10 * math.log10(float(np.mean(x[i:i + n] ** 2)) + 1e-12) for i in range(0, len(x) - n, n)])
    fort = np.where(db > np.median(db) - 14)[0]
    return max(0.0, fort[0] * PAS - 0.1), (fort[-1] + 1) * PAS


def preparer(nom, dossier):
    boss = nom.startswith('boss')
    source = os.path.join(dossier, MORCEAUX[nom])
    a, b = bornes(source)
    fondu = 1.5 if boss else 4
    filtre = ('atrim=%f:%f,asetpts=PTS-STARTPTS,highpass=f=32,bass=g=-4:f=110,treble=g=5:f=3200,afade=t=in:d=0.05,'
              'afade=t=out:st=%f:d=%f,loudnorm=I=%d:TP=-1.5:LRA=11') % (a, b, b - a - fondu, fondu, -15 if boss else -19)
    cible = os.path.join(SONS, nom + '.ogg')
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', source, '-vn', '-map_metadata', '-1', '-af', filtre, '-ar', '44100', '-ac',
                    '1' if nom in MONO else '2', '-c:a', 'libvorbis', '-q:a', '3', cible], check=True)
    print('%-28s %6.1f s, %d ticks, %.1f Mo' % (nom, b - a, math.ceil((b - a) * 20), os.path.getsize(cible) / 1e6))


def declarer():
    chemin = SONS + '.json'
    with open(chemin, encoding='utf-8') as f:
        sons = json.load(f)
    for nom in MORCEAUX:
        # sans sous-titre pour les biomes, comme les musiques de Minecraft
        sons.setdefault(nom, {'category': 'record' if nom.startswith('boss') else 'music',
                              'sounds': [{'name': 'lemopemodv2:' + nom, 'stream': True}]})
    with open(chemin, 'w', encoding='utf-8') as f:
        json.dump(sons, f, ensure_ascii=False, indent=2)
        f.write('\n')


if __name__ == '__main__':
    for morceau in sys.argv[2:] or MORCEAUX:
        preparer(morceau, sys.argv[1])
    declarer()
