#!/usr/bin/env python3
"""Exporte le livre guide en pages Markdown (pour un wiki Discord, GitHub, etc.).
Usage (depuis la racine du depot) : python3 outils/exporter_wiki.py <dossier_sortie>
Une page par chapitre + un sommaire. Les images des constructions sont copiees a cote."""
import json, os, re, sys, shutil
R = 'src/main/resources/assets/lemopemodv2'
out = sys.argv[1] if len(sys.argv) > 1 else 'wiki'
os.makedirs(out + '/images', exist_ok=True)
lang = json.load(open(R + '/lang/en_us.json', encoding='utf-8'))
def nom(i):
    ns, n = (i.split(':') + [''])[:2] if ':' in i else ('lemopemodv2', i)
    for k in ('item.%s.%s', 'block.%s.%s', 'entity.%s.%s'):
        if k % (ns, n) in lang: return lang[k % (ns, n)].strip()
    return n.replace('_', ' ')
def txt(v):
    v = '\n'.join(v) if isinstance(v, list) else (v or '')
    v = re.sub(r'§l(.*?)§r', r'**\1**', v)
    v = re.sub(r'§o(.*?)§r', r'*\1*', v)
    return re.sub('§.', '', v)
livre = json.load(open(R + '/guide/livre.json', encoding='utf-8'))['chapitres']
sommaire = ['# Guide de Lemope', '']
for i, ch in enumerate(livre, 1):
    c = json.load(open('%s/guide/%s.json' % (R, ch), encoding='utf-8'))
    L = ['# ' + c['titre'], '']
    for p in c['pages']:
        if p.get('sommaire'): continue
        if p.get('titre'): L += ['## ' + txt(p['titre']), '']
        if p.get('texte'): L += [txt(p['texte']), '']
        if p.get('mob'): L += ['Créature : **%s**' % nom(p['mob']), '']
        if p.get('image'):
            f = p['image'].split(':')[-1]
            if os.path.exists(R + '/' + f):
                shutil.copy(R + '/' + f, out + '/images/' + os.path.basename(f))
                L += ['![%s](images/%s)' % (txt(p.get('titre')), os.path.basename(f)), '']
        if p.get('craft'): L += ['Fabrication : **%s** (voir le livre en jeu pour la grille)' % nom(p['craft']), '']
        if p.get('objets'): L += ['Objets : ' + ', '.join(nom(o) for o in p['objets']), '']
        if p.get('butin'): L += ['Butin : ' + ', '.join(b.get('texte') or nom(b['objet']) if isinstance(b, dict) else nom(b) for b in p['butin']), '']
        if p.get('apres'): L += [txt(p['apres']), '']
    fn = '%02d_%s.md' % (i, ch)
    open(out + '/' + fn, 'w', encoding='utf-8').write('\n'.join(L))
    sommaire.append('- [%s](%s)' % (c['titre'], fn))
open(out + '/README.md', 'w', encoding='utf-8').write('\n'.join(sommaire) + '\n')
print('Wiki ecrit dans', out)
