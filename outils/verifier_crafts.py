#!/usr/bin/env python3
"""Verifie toutes les recettes du mod : objets inconnus (dont « deleted_mod_element » de MCreator), etiquettes vides,
crafts qui se genent (memes ingredients, resultat different), recettes des machines (alambics, cuve, chaudron) et lignes du guide.
Usage : python3 outils/verifier_crafts.py [donnees_minecraft.zip]  (depuis la racine du depot)
Le zip (facultatif) ajoute les recettes de Minecraft a la comparaison :
https://codeload.github.com/misode/mcmeta/zip/refs/tags/1.16.5-data"""
import collections, fnmatch, glob, itertools, json, os, re, sys, zipfile

A, D = 'src/main/resources/assets/lemopemodv2', 'src/main/resources/data'
J = 'src/main/java/net/mcreator/lemopemod/'
MOD = 'lemopemodv2:'
objets = {MOD + os.path.basename(f)[:-5] for f in glob.glob(A + '/models/item/*.json')}
erreurs = []
recettes, etiquettes = {}, collections.defaultdict(list)

# --- lecture : le mod, et Minecraft si on a son zip
fichiers = {os.path.relpath(f, D).replace(os.sep, '/'): open(f, encoding='utf-8').read()
            for m in ('/*/recipes', '/*/tags/items') for f in glob.glob(D + m + '/**/*.json', recursive=True)}
sources = [fichiers]
vanilla = len(sys.argv) > 1
if vanilla:
    z = zipfile.ZipFile(sys.argv[1])
    sources.insert(0, {n.split('/data/', 1)[1]: z.read(n).decode('utf-8') for n in z.namelist()
                       if fnmatch.fnmatch(n, '*/data/minecraft/recipes/*.json') or fnmatch.fnmatch(n, '*/data/minecraft/tags/items/*.json')})
for source in sources:
    for chemin, texte in source.items():
        espace, reste = chemin.split('/', 1)
        j = json.loads(texte)
        if reste.startswith('tags/items/'):
            etiquettes[espace + ':' + reste[11:-5]] += [v if isinstance(v, str) else v['id'] for v in j['values']]
        else:
            recettes[espace + ':' + reste[8:-5]] = j


def connu(i, ou):
    if i.startswith(MOD) and i not in objets:
        erreurs.append('%s : objet inconnu %s' % (ou, i))
    return i


def contenu(t, ou):
    if t not in etiquettes:
        if vanilla or not t.startswith('minecraft:'):
            erreurs.append('%s : etiquette inconnue #%s' % (ou, t))
        return {'#' + t}
    r = set()
    for v in etiquettes[t]:
        r |= contenu(v[1:], ou) if v.startswith('#') else {connu(v, '#' + t)}
    return r if vanilla or not t.startswith('minecraft:') else r | {'#' + t}


def ingredient(x, ou):
    if isinstance(x, list):
        return frozenset().union(*(ingredient(y, ou) for y in x))
    return frozenset(contenu(x['tag'], ou) if 'tag' in x else {connu(x['item'], ou)})


# --- chaque recette
Craft = collections.namedtuple('Craft', 'nom lieu grille ingredients resultat')
crafts = []
for nom, j in sorted(recettes.items()):
    genre = j['type'].split(':')[-1]
    grille = None
    if 'pattern' in j:
        lignes = j['pattern']
        if set(''.join(lignes)) - {' '} != set(j['key']):
            erreurs.append('%s : lettres du motif et de la cle differentes' % nom)
            continue
        while not lignes[0].strip():
            lignes = lignes[1:]
        while not lignes[-1].strip():
            lignes = lignes[:-1]
        cles = {k: ingredient(v, nom) for k, v in j['key'].items()}
        g = min(len(l) - len(l.lstrip()) for l in lignes if l.strip())
        d = max(len(l.rstrip()) for l in lignes)
        grille = [[cles.get(c) for c in l.ljust(d)[g:d]] for l in lignes]
        ing = [c for l in grille for c in l if c]
    elif 'ingredients' in j:
        ing = [ingredient(x, nom) for x in j['ingredients']]
    elif 'ingredient' in j:
        ing = [ingredient(j['ingredient'], nom)]
    else:
        continue
    r = j['result']
    crafts.append(Craft(nom, genre.rsplit('_', 1)[0] if 'shape' in genre else genre, grille, ing, connu(r if isinstance(r, str) else r['item'], nom)))


# --- deux crafts qui se genent : un seul des deux marche en jeu
def couple(a, b):
    """Chaque ingredient de a peut-il etre associe a un ingredient different de b ?"""
    pris = {}

    def placer(i, vus):
        for k, x in enumerate(b):
            if a[i] & x and k not in vus:
                vus.add(k)
                if k not in pris or placer(pris[k], vus):
                    pris[k] = i
                    return True
        return False
    return all(placer(i, set()) for i in range(len(a)))


def genent(a, b):
    if a.grille and b.grille:
        if len(a.grille) != len(b.grille) or len(a.grille[0]) != len(b.grille[0]):
            return False
        return any(all((x is None and y is None) or (x and y and x & y) for l, m in zip(a.grille, g) for x, y in zip(l, m))
                   for g in (b.grille, [l[::-1] for l in b.grille]))
    return couple(a.ingredients, b.ingredients)


groupes = collections.defaultdict(list)
for c in crafts:
    if c.lieu != 'stonecutting':  # le tailleur de pierre laisse choisir
        groupes[c.lieu, len(c.ingredients)].append(c)
for l in groupes.values():
    for a, b in itertools.combinations(l, 2):
        if a.resultat != b.resultat and (a.nom.startswith(MOD) or b.nom.startswith(MOD)) and genent(a, b):
            erreurs.append('%s et %s : memes ingredients, un seul des deux marche (%s / %s)' % (a.nom, b.nom, a.resultat, b.resultat))

# --- les machines, dont les recettes sont dans le code
plein = lambda i: i if ':' in i else MOD + i
machines = []


def tableau(fichier, nom):
    s = open(J + fichier, encoding='utf-8').read()
    bloc = re.search(r'\b' + nom + r' = (\{\{.*?\}\});', s, re.S).group(1)
    return [[plein(x) if x and not x.isdigit() else x for x in re.findall(r'"([^"]*)"', l)] for l in re.findall(r'\{([^{}]*)\}', bloc)]


for r in json.load(open(D + '/lemopemodv2/alambic/recettes.json', encoding='utf-8'))['recettes']:
    ing = [frozenset(r['ingredient'])] + ([frozenset([r['contenant']])] if 'contenant' in r else [])
    machines += [('alambic', ing, r[k]) for k in ('resultat', 'bonus') if k in r]
machines += [('chaudron', [frozenset([x]) for x in r[1:]], r[0]) for r in tableau('agriculture/Recettes.java', 'CHAUDRON')]
machines += [('cuve', [frozenset([x]) for x in r[1::2]], r[0]) for r in tableau('boissons/Brassage.java', 'CUVE')]
machines += [('alambic de cuivre', [frozenset([x]) for x in r[:2] if x], r[2]) for r in tableau('boissons/Brassage.java', 'ALAMBIC')]
for lieu, ing, res in machines:
    for i in set().union(*ing) | {res}:
        connu(i, lieu + ' -> ' + res)

# --- le guide : une ligne de recette dont le resultat se fabrique doit montrer les bons ingredients
faire = collections.defaultdict(list)
for ing, res in [(c.ingredients, c.resultat) for c in crafts] + [(i, r) for _, i, r in machines]:
    faire[res].append(ing)
AUTRES = {'camenbert', 'leather'}  # etagere d'affinage et sechoir : non compares
for f in sorted(glob.glob(A + '/guide/**/*.json', recursive=True)):
    for n, p in enumerate(json.load(open(f, encoding='utf-8')).get('pages', []), 1):
        for l in p.get('recettes', []):
            k = l.index('->')
            donnes, res = {plein(x) for x in l[:k]}, plein(l[k + 1])
            if res in faire and res.split(':')[1] not in AUTRES and not any(
                    all(i & donnes for i in ing) and all(any(x in i for i in ing) for x in donnes) for ing in faire[res]):
                erreurs.append('guide %s page %d : %s ne correspond a aucune recette' % (os.path.basename(f), n, ' '.join(l)))

erreurs = list(dict.fromkeys(erreurs))
print('\n'.join(erreurs) or 'Crafts : %d recettes du mod et %d de machines, tout est bon%s.' % (
    sum(c.nom.startswith(MOD) for c in crafts), len(machines), '' if vanilla else ' (sans comparer a Minecraft)'))
sys.exit(bool(erreurs))
