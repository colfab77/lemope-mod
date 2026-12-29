#!/usr/bin/env python3
"""Verifie les pages du guide : ids d'objets/mobs connus et texte qui tient dans la page.
Usage : python3 outils/verifier_guide.py  (depuis la racine du depot)"""
import json, os, re, sys, glob
R = 'src/main/resources/assets/lemopemodv2'
D = 'src/main/resources/data/lemopemodv2'
PAGE_W, HAUT = 152, 159  # comme ui/client/Livre.java
# largeur des caracteres de la police Minecraft (avance, espace compris)
NARROW = {'i': 2, '!': 2, '.': 2, ',': 2, ':': 2, ';': 2, "'": 2, '|': 2, 'l': 3, '`': 3, 't': 4, 'I': 4, '[': 4, ']': 4, ' ': 4, 'f': 5, 'k': 5, '<': 5, '>': 5, '(': 5, ')': 5, '{': 5, '}': 5, '"': 5, '*': 5, '@': 7, '~': 7}
def larg(s):
    s = re.sub('§.', '', s)
    return sum(NARROW.get(c, 6) for c in s)
def couper(t, retrait=0):
    # retrait : place prise par la grande lettre, sur les deux premieres lignes
    out = []
    for para in t.split('\n'):
        ligne = ''
        for mot in para.split(' '):
            essai = mot if not ligne else ligne + ' ' + mot
            if ligne and larg(essai) > PAGE_W - (retrait if len(out) < 2 else 0):
                out.append(ligne); ligne = mot
            else:
                ligne = essai
        out.append(ligne)
    return out
lang = json.load(open(R + '/lang/en_us.json', encoding='utf-8'))
items = {k.split('.')[-1] for k in lang if k.startswith(('item.lemopemodv2.', 'block.lemopemodv2.'))}
mobs = {k.split('.')[-1] for k in lang if k.startswith('entity.lemopemodv2.')}
recettes = {}
for f in glob.glob(D + '/recipes/*.json'):
    r = json.load(open(f)).get('result')
    if r: recettes[(r['item'] if isinstance(r, dict) else r).split(':')[-1]] = 1
def txt(v):
    return '\n'.join(v) if isinstance(v, list) else v
def ok_item(i):
    return i.startswith('minecraft:') or i.split(':')[-1] in items


LIVRES = ('livre', 'livre_cuisine', 'livre_guilde', 'bestiaire')
# creatures sans fiche dans le bestiaire, expres : objets, sorts, vehicules, essais, ou deja dans le Guide
SANS_FICHE = set('bombe_rat', '''aetheria maitresse_guilde veloria cadopet char_a_voile char_pirate noel_traineau traineau_guerre grenouille_harpon oeuf_dragon oeufpapillon
sort_elementaire sort_necromancie sortdezonededegatsnecromancien sortgenerateurdesqueletteultraagressifnecromancien sortmaledictionnecromancien
zoneemprisonementnecromancien squelettepacifie tortuepets totem_fermier lotus_abri dard_lance chaines_os'''.split())
fiches = set()
erreurs = 0
# un fichier de chapitre oublie dans la liste ne se voit pas en jeu
listes = [c for l in LIVRES for c in json.load(open(R + '/guide/%s.json' % l, encoding='utf-8'))['chapitres']]
for f in glob.glob(R + '/guide/**/*.json', recursive=True):
    ch = os.path.relpath(f, R + '/guide')[:-5].replace(os.sep, '/')
    if ch not in LIVRES and ch not in listes: print(ch, 'n\'est dans aucun livre'); erreurs += 1
for nom_livre in LIVRES:
    livre = json.load(open(R + '/guide/%s.json' % nom_livre, encoding='utf-8'))
    cats = [k['id'] for k in livre.get('categories', [])]
    for k in livre.get('categories', []):
        if not ok_item(k['icone']): print(k['id'], 'icone inconnue', k['icone']); erreurs += 1
    for ch in livre['chapitres']:
        c = json.load(open(R + '/guide/%s.json' % ch, encoding='utf-8'))
        if not ok_item(c.get('icone', '?')): print(ch, 'icone inconnue', c.get('icone')); erreurs += 1
        if cats and c.get('categorie') not in cats: print(ch, ': categorie absente ou inconnue, ira dans « Autres »')
        for n, p in enumerate(c['pages'], 1):
            h = 0
            if p.get('titre'): h += 10 * len(couper(p['titre'])) + 6
            if p.get('texte'): h += 10 * len(couper(txt(p['texte']), 23 if n == 1 else 0)) + 4
            # apres une victoire : le point faible et le butin en phrase
            for cle, mot in (('faible', 'Point faible'), ('gain', 'Butin')):
                if p.get(cle): h += 10 * len(couper(mot + ' : ' + txt(p[cle]))) + 3 + 2  # le titre en gras est un peu plus large
            if p.get('sommaire'): h += 140
            if p.get('sousmenu'): h += 4 + 15 * len(p['sousmenu'])
            if p.get('mob'):
                h += p.get('boite', 64) + 4
                if nom_livre == 'bestiaire':
                    h += 13
                    for m in [p['mob'].split(':')[-1]] + p.get('aussi', []):
                        if m not in mobs: print(ch, n, 'mob inconnu', m); erreurs += 1
                        if m in fiches: print(ch, n, 'deux fiches pour', m); erreurs += 1
                        fiches.add(m)
                if p['mob'].split(':')[-1] not in mobs: print(ch, n, 'mob inconnu', p['mob']); erreurs += 1
            if p.get('index'): h += 9 * ((sum('mob' in q and not q.get('suite') for q in c['pages']) + 1) // 2) + 2
            if p.get('image') and not os.path.exists(R + '/' + p['image'].split(':')[-1]):
                print(ch, n, 'image manquante (cadre vide en jeu) :', p['image'])
            if p.get('image'):
                reserve = (2 + 19 * len(p['butin']) if p.get('butin') else 0) + (22 + 18 * ((len(p['objets']) - 1) // 6) if p.get('objets') else 0) + (5 + 10 * len(couper(txt(p['apres']))) if p.get('apres') else 0)
                h += max(34, min(94, HAUT - h - reserve))
            if p.get('craft'):
                h += 62
                if not ok_item(p['craft']): print(ch, n, 'objet inconnu', p['craft']); erreurs += 1
                elif p['craft'].split(':')[-1] not in recettes: print(ch, n, 'pas de recette pour', p['craft']); erreurs += 1
            for key in ('objets', 'ancres'):
                for i in p.get(key, []):
                    if not ok_item(i): print(ch, n, 'objet inconnu', i); erreurs += 1
            for l in p.get('recettes', []):
                for i in l:
                    if i != '->' and not ok_item(i): print(ch, n, 'objet inconnu', i); erreurs += 1
                if 7 + sum(14 if i == '->' else 24 for i in l) > PAGE_W + 7: print(ch, n, 'ligne de recette trop large', l); erreurs += 1
            if p.get('recettes'): h += 19 * len(p['recettes']) + 2
            if p.get('objets'): h += 2 + 20 + 18 * ((len(p['objets']) - 1) // 6)
            for b in p.get('butin', []):
                i = b['objet'] if isinstance(b, dict) else b
                if not ok_item(i): print(ch, n, 'objet inconnu', i); erreurs += 1
                h += 19
            if p.get('butin'): h += 2
            if p.get('apres'): h += 10 * len(couper(txt(p['apres']))) + 5
            if h > HAUT:
                print('%s page %d (%s) trop longue : %d / %d px' % (ch, n, p.get('titre'), h, HAUT)); erreurs += 1
for m in sorted(mobs - fiches - SANS_FICHE): print('bestiaire : pas de fiche pour', m); erreurs += 1
print('OK' if not erreurs else '%d probleme(s)' % erreurs)
sys.exit(1 if erreurs else 0)
