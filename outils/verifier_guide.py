#!/usr/bin/env python3
"""Verifie les pages du guide : ids d'objets/mobs connus et texte qui tient dans la page.
Usage : python3 outils/verifier_guide.py  (depuis la racine du depot)"""
import json, os, re, sys, glob
R = 'src/main/resources/assets/lemopemodv2'
D = 'src/main/resources/data/lemopemodv2'
PAGE_W, HAUT = 122, 156
# largeur des caracteres de la police Minecraft (avance, espace compris)
NARROW = {'i': 2, '!': 2, '.': 2, ',': 2, ':': 2, ';': 2, "'": 2, '|': 2, 'l': 3, '`': 3, 't': 4, 'I': 4, '[': 4, ']': 4, ' ': 4, 'f': 5, 'k': 5, '<': 5, '>': 5, '(': 5, ')': 5, '{': 5, '}': 5, '"': 5, '*': 5, '@': 7, '~': 7}
def larg(s):
    s = re.sub('§.', '', s)
    return sum(NARROW.get(c, 6) for c in s)
def couper(t):
    out = []
    for para in t.split('\n'):
        ligne = ''
        for mot in para.split(' '):
            essai = mot if not ligne else ligne + ' ' + mot
            if ligne and larg(essai) > PAGE_W:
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


def pas_sommaire(n):
    # comme GuideScreen.pasSommaire
    if n <= 11: return 14
    if n == 12: return 12
    if n == 13: return 11
    return max(9, min(11, 138 // (n - 1)))


erreurs = 0
for nom_livre in ('livre', 'livre_cuisine'):  # le Guide de Lemope et le livre de cuisine
    livre = json.load(open(R + '/guide/%s.json' % nom_livre, encoding='utf-8'))
    for ch in livre['chapitres']:
        c = json.load(open(R + '/guide/%s.json' % ch, encoding='utf-8'))
        if not ok_item(c.get('icone', '?')): print(ch, 'icone inconnue', c.get('icone')); erreurs += 1
        for n, p in enumerate(c['pages'], 1):
            h = 0
            if p.get('titre'): h += 10 * len(couper(p['titre'])) + 6
            if p.get('texte'): h += 10 * len(couper(txt(p['texte']))) + 3
            if p.get('sommaire'): h += pas_sommaire(len(livre['chapitres'])) * (len(livre['chapitres']) - 1) + 2
            if p.get('sousmenu'): h += 4 + 15 * len(p['sousmenu'])
            if p.get('mob'):
                h += 68
                if p['mob'].split(':')[-1] not in mobs: print(ch, n, 'mob inconnu', p['mob']); erreurs += 1
            if p.get('image') and not os.path.exists(R + '/' + p['image'].split(':')[-1]):
                print(ch, n, 'image manquante (cadre vide en jeu) :', p['image'])
            if p.get('image'):
                reserve = (2 + 19 * len(p['butin']) if p.get('butin') else 0) + (22 + 18 * ((len(p['objets']) - 1) // 6) if p.get('objets') else 0) + (5 + 10 * len(couper(txt(p['apres']))) if p.get('apres') else 0)
                h += max(34, min(94, HAUT - h - reserve))
            if p.get('craft'):
                h += 58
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
print('OK' if not erreurs else '%d probleme(s)' % erreurs)
sys.exit(1 if erreurs else 0)
