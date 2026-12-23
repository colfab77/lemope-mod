#!/usr/bin/env python3
"""Verifie le rangement du menu creatif (itemgroup/Onglets.java) : objets non ranges, motifs inutiles, onglets sans nom.
Usage : python3 outils/verifier_onglets.py [-v]  (depuis la racine du depot ; -v montre le contenu de chaque onglet)"""
import glob, json, os, re, sys

J = 'src/main/java/net/mcreator/lemopemod'
R = 'src/main/resources/assets/lemopemodv2'
src = open(J + '/itemgroup/Onglets.java', encoding='utf-8').read()
src = re.sub(r'^\s*//.*$', '', src, flags=re.M)
onglets = {}
for nom, cle, icone, corps in re.findall(r'Onglet (\w+) = new Onglet\("(\w+)", "(\w+)",(.*?)\)(?:;| \{)', src, re.S):
    onglets[nom] = (cle, icone, ' '.join(re.findall(r'"([^"]*)"', corps)).split())
lang = json.load(open(R + '/lang/en_us.json', encoding='utf-8'))
ids = {os.path.basename(f)[:-5] for f in glob.glob(R + '/models/item/*.json')}
# objets caches : .group(null), et les icones et images d'animation qui ne sont pas de vrais objets
caches = set()
for f in glob.glob(J + '/**/*.java', recursive=True):
    s = open(f, encoding='utf-8').read()
    if '.group(null)' in s:
        caches |= set(re.findall(r'setRegistryName\("(\w+)"\)', s))
ids = {i for i in ids if i not in caches and not i.startswith('icone_') and '_pulling_' not in i}

def va(motif, i):
    a, _, b = motif.partition('*')
    return len(i) >= len(a) + len(b) and i.startswith(a) and i.endswith(b)

range_ = {n: {} for n in onglets}
erreurs = []
for i in sorted(ids):
    exacts = [n for n in onglets if n != 'BOSS' and i in onglets[n][2]]
    motifs = [(n, m) for n in onglets if n != 'BOSS' for m in onglets[n][2] if '*' in m and va(m, i)]
    motifs.sort(key=lambda x: -len(x[1]))  # le plus precis gagne, comme dans Onglet.java
    if len(exacts) > 1:
        erreurs.append('%s est ecrit dans plusieurs onglets : %s' % (i, exacts))
    if exacts:
        range_[exacts[0]].setdefault(i, []).append(i)
    elif motifs:
        range_[motifs[0][0]].setdefault(motifs[0][1], []).append(i)
        if len(motifs) > 1 and motifs[0][0] != motifs[1][0] and len(motifs[0][1]) == len(motifs[1][1]):
            erreurs.append('%s : deux onglets possibles, %s et %s' % (i, motifs[0], motifs[1]))
    else:
        erreurs.append('objet non range : ' + i)
for n, (cle, icone, motifs) in onglets.items():
    if 'itemGroup.' + cle not in lang:
        erreurs.append('onglet sans nom : ' + cle)
    for m in motifs:
        if (m not in ids) if n == 'BOSS' else (m not in range_[n]):
            erreurs.append('%s : « %s » ne range rien' % (n, m))
    if '-v' in sys.argv:
        print('\n## %s (%d)' % (lang.get('itemGroup.' + cle, cle), sum(map(len, range_[n].values()))))
        print('  '.join(i for m in motifs for i in range_[n].get(m, [])))
print('\n'.join(erreurs) or 'Rangement : %d objets, %d onglets, tout est bon.' % (len(ids), len(onglets)))
sys.exit(bool(erreurs))
