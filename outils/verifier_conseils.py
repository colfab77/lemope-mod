#!/usr/bin/env python3
"""Verifie les textes du guide des crafts (assets/lemopemodv2/crafts/) : objets inconnus, conseils inutiles, lieux sans tuto,
et objets du mod dont le guide ne dit pas comment les obtenir (ni craft, ni machine, ni butin, ni quete, ni marchand, ni conseil).
Usage : python3 outils/verifier_conseils.py  (depuis la racine du depot)"""
import glob, json, os, re, sys

A, D = 'src/main/resources/assets/lemopemodv2', 'src/main/resources/data'
J = 'src/main/java/net/mcreator/lemopemod/'
lire = lambda f: open(f, encoding='utf-8').read()
court = lambda i: i.replace('lemopemodv2:', '')
objets = {os.path.basename(f)[:-5] for f in glob.glob(A + '/models/item/*.json')}
sans_onglet = set()
for f in glob.glob(J + '**/*.java', recursive=True):
    s = lire(f)
    if '.group(null)' in s:
        sans_onglet |= set(re.findall(r'setRegistryName\("(\w+)"\)', s))
tutos, conseils = json.loads(lire(A + '/crafts/tutos.json')), json.loads(lire(A + '/crafts/conseils.json'))
erreurs = []


def va(m, i):
    a, e, b = m.partition('*')
    return m == i if not e else len(i) >= len(m) - 1 and i.startswith(a) and i.endswith(b)


# --- tout ce qu'on sait obtenir
faits = set()
for f in glob.glob(D + '/*/recipes/**/*.json', recursive=True):
    r = json.loads(lire(f)).get('result')
    if r:
        faits.add(court(r if isinstance(r, str) else r['item']))


def noms(x):
    if isinstance(x, dict):
        if 'name' in x and str(x.get('type', '')).endswith('item'):
            yield court(x['name'])
        for v in x.values():
            yield from noms(v)
    elif isinstance(x, list):
        for v in x:
            yield from noms(v)


for dossier in ('entities', 'chests', 'blocks'):
    for f in glob.glob(D + '/lemopemodv2/loot_tables/' + dossier + '/*.json'):
        faits |= {n for n in noms(json.loads(lire(f))) if dossier != 'blocks' or n != os.path.basename(f)[:-5]}
for f in json.loads(lire(D + '/lemopemodv2/quetes/index.json')):
    for q in json.loads(lire(D + '/lemopemodv2/quetes/' + f))['quetes']:
        faits |= {court(o['id']) for o in q.get('recompenses', {}).get('objets', [])}
for r in json.loads(lire(D + '/lemopemodv2/alambic/recettes.json'))['recettes']:
    faits |= {court(r[k]) for k in ('resultat', 'bonus') if k in r}
faits |= set(re.findall(r'\{"(\w+)", "', re.search(r'CHAUDRON = \{(.*?)\};', lire(J + 'agriculture/Recettes.java'), re.S).group(1)))
faits |= set(re.findall(r'"(essence_\w+)"\)', lire(J + 'agriculture/Recettes.java')))
bras = lire(J + 'boissons/Brassage.java')
faits |= set(re.findall(r'\{"(\w+)", "', re.search(r'CUVE = \{(.*?)\};', bras, re.S).group(1)))
faits |= set(re.findall(r'"(\w+)"\}', re.search(r'ALAMBIC = \{(.*?)\};', bras, re.S).group(1)))
faits |= set(re.findall(r'"[\w:]+", "(\w+)"\)', lire(J + 'cuisine/Fumage.java'))) | {'champignons_fumes', 'fromage_fume'}
faits |= set(re.findall(r'new Object\[\]\{"(\w+)"', lire(J + 'cuisine/FromageBlocs.java'))) | {'creme', 'beurre', 'caille', 'caille_brebis'}
faits |= {'raisins_secs', 'tomate_sechee', 'viande_sechee', 'poisson_seche'} | {i for i in objets if i.endswith('_seche')}
for recolte in re.findall(r'^\t[A-Z_]+\("(\w+)", "[^"]+", "(\w+)", \d', lire(J + 'agriculture/Espece.java'), re.M):
    faits.add(recolte[1])
faits |= {'graine_' + x for x in re.findall(r'"(\w+)", 0\.\d+f\}', lire(J + 'agriculture/Croisements.java'))}
faits |= set(re.findall(r'^\t[A-Z]+\("\w+", "[^"]+", "(\w+)"', lire(J + 'agriculture/Arbre.java'), re.M))
faits |= {b for _, b in re.findall(r'\{"(\w+)", "(\w+)"\}', re.search(r'BOIS = \{(.*?)\};', lire(J + 'elfe/SeveElfes.java'), re.S).group(1))} | {'seve_chene'}
# marchands : le nom de classe -> l'identifiant
classes = {}
for f in glob.glob(J + 'item/*.java') + glob.glob(J + 'block/*.java'):
    ids = re.findall(r'setRegistryName\("(\w+)"\)', lire(f))
    if ids:
        classes[os.path.basename(f)[:-5]] = ids
for f in ('gui/TortueCommerce.java', 'gui/EmpereurCommerce.java'):
    for c, champ in re.findall(r'(\w+(?:Item|Block))\.(block|helmet|body|legs|boots)\b', lire(J + f)):
        fin = {'helmet': '_helmet', 'body': '_chestplate', 'legs': '_leggings', 'boots': '_boots'}.get(champ, '')
        faits |= {i for i in classes.get(c, []) if i.endswith(fin)}
faits |= set(re.findall(r'"(essence_\w+)"\);', lire(J + 'magie/MagieObjets.java')))
faits |= {'fleur_de_saguaro', 'lance_de_piquant', 'bouture_de_piquant'}

# --- les textes
cache = [m for l in conseils['caches'] for m in l.split()]
connu = lambda i: ':' in i and not i.startswith('lemopemodv2:') or court(i) in objets
for genre in ('obtenir', 'utiliser'):
    for cle in conseils[genre]:
        for m in cle.split():
            if ':' not in m and not any(va(m, i) for i in objets):
                erreurs.append('conseils, %s : « %s » ne va a aucun objet' % (genre, m))
for m in cache:
    if ':' not in m and not any(va(m, i) for i in objets):
        erreurs.append('conseils, caches : « %s » ne va a aucun objet' % m)
lieux = {n.lower(): o for n, o in re.findall(r'^\t([A-Z_]+)\("([\w:]+)", "', lire(J + 'crafts/Lieu.java'), re.M)}
for n, o in lieux.items():
    if n not in tutos['machines']:
        erreurs.append('lieu sans tuto : ' + n)
    if not connu(o):
        erreurs.append('lieu %s : objet inconnu %s' % (n, o))
for n in set(tutos['machines']) - set(lieux):
    erreurs.append('tuto sans lieu : ' + n)
for t in list(tutos['machines'].values()) + tutos['parcours']:
    for o, texte in t['etapes']:
        if not connu(o):
            erreurs.append('tutos : objet inconnu %s (%s)' % (o, texte))
    if 'icone' in t and not connu(t['icone']):
        erreurs.append('tutos : icone inconnue ' + t['icone'])

# --- les objets muets
motifs = [m for c in conseils['obtenir'] for m in c.split()]
muets = sorted(i for i in objets - faits - sans_onglet if not i.startswith('icone_') and '_pulling_' not in i and not i.endswith('_spawn_egg')
               and not any(va(m, i) for m in cache + motifs))
if muets:
    erreurs.append('%d objets dont le guide ne dit pas comment les obtenir : %s' % (len(muets), ' '.join(muets)))
print('\n'.join(erreurs) or 'Guide des crafts : %d objets, %d lieux et %d petits tutos, tout est bon.' % (len(objets), len(lieux), len(tutos['parcours'])))
sys.exit(bool(erreurs))
