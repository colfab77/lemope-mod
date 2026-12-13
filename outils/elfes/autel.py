"""Fabrique l'autel de la Sylve (elfe/AutelSylve.java) : textures 16x16, modele, blockstate, objet, recette, nom.

    python3 outils/elfes/autel.py        (depuis la racine du depot)

Une souche taillee dans un vieil arbre : racines au pied, tronc d'ecorce sombre veine de seve lumineuse,
plateau aux cernes du bois avec un cercle de seve, et trois encoches de cristal vert (une par glyphe).
"""
import json
import os
import random
from PIL import Image

RACINE = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
A = os.path.join(RACINE, 'src/main/resources/assets/lemopemodv2')
D = os.path.join(RACINE, 'src/main/resources/data/lemopemodv2')
MOD = 'lemopemodv2'
NOM = 'autel_sylve'

ECORCE = [(46, 32, 22), (60, 42, 28), (74, 53, 35), (88, 64, 42), (104, 77, 50)]
BOIS = [(120, 86, 52), (142, 104, 64), (164, 124, 78), (186, 146, 96), (204, 168, 116)]
MOUSSE = [(52, 82, 34), (70, 104, 42), (92, 128, 52), (118, 152, 64)]
SEVE = [(70, 170, 70), (120, 220, 100), (190, 255, 160), (235, 255, 215)]


def rgba(c, a=255):
    return tuple(c) + (a,)


def ecrire(chemin, donnees):
    os.makedirs(os.path.dirname(chemin), exist_ok=True)
    with open(chemin, 'w', encoding='utf-8') as f:
        json.dump(donnees, f, indent=2, ensure_ascii=False)
        f.write('\n')


def ecorce(rnd, veines=True):
    """Ecorce verticale crevassee ; quelques veines de seve qui montent en serpentant."""
    im = Image.new('RGBA', (16, 16))
    for x in range(16):
        base = 2 if x % 4 in (1, 2) else 1 if x % 4 == 3 else 0
        for y in range(16):
            k = base + (1 if rnd.random() < 0.25 else 0) - (1 if rnd.random() < 0.15 else 0)
            im.putpixel((x, y), rgba(ECORCE[max(0, min(4, k))]))
    if veines:
        for x0 in (3, 11):
            x = x0
            for y in range(15, -1, -1):
                im.putpixel((x, y), rgba(SEVE[1] if y % 5 else SEVE[2]))
                if 0 < x < 15:
                    im.putpixel((x - 1, y), rgba(SEVE[0]))
                if rnd.random() < 0.3:
                    x = max(1, min(14, x + rnd.choice((-1, 1))))
    return im


def socle(rnd):
    """Pied de la souche : racines noueuses sur de la terre moussue."""
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            if y < 8:
                c = ECORCE[1 + (1 if (x + y // 2) % 5 < 2 else 0) + (1 if rnd.random() < 0.2 else 0)]
            else:
                c = MOUSSE[rnd.randrange(3)] if rnd.random() < 0.6 else ECORCE[rnd.randrange(2)]
            im.putpixel((x, y), rgba(c))
    for x in (2, 7, 13):
        for y in range(6, 16):
            dx = (y - 6) // 3
            for u in (x - dx, x - dx + 1):
                if 0 <= u < 16:
                    im.putpixel((u, y), rgba(ECORCE[3] if u == x - dx else ECORCE[2]))
    return im


def dessus(rnd):
    """Plateau : cernes du bois, cercle de seve lumineuse, bord d'ecorce."""
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            r = (dx * dx + dy * dy) ** 0.5
            if x in (0, 15) or y in (0, 15):
                c = ECORCE[1 + rnd.randrange(2)]
            elif 4.6 < r < 5.6:
                c = SEVE[1] if (x + y) % 3 else SEVE[2]
            else:
                k = 3 if int(r * 1.2) % 2 else 2
                if rnd.random() < 0.15:
                    k -= 1
                c = BOIS[k]
            im.putpixel((x, y), rgba(c))
    for x, y in ((7, 7), (8, 8), (7, 8), (8, 7)):
        im.putpixel((x, y), rgba(BOIS[1]))
    return im


def cristal(rnd):
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            k = 1 + (1 if (x + y) % 4 == 0 else 0) + (1 if rnd.random() < 0.12 else 0)
            im.putpixel((x, y), rgba(SEVE[min(3, k)]))
    return im


def face(t, cull=None, uv=None):
    f = {'texture': t}
    if uv:
        f['uv'] = uv
    if cull:
        f['cullface'] = cull
    return f


def boite(de, a, cote, haut=None, bas=None, cull_bas=False):
    faces = {c: face(cote, uv=[de[0] if c in ('north', 'south') else de[2], 16 - a[1], a[0] if c in ('north', 'south') else a[2], 16 - de[1]])
             for c in ('north', 'south', 'east', 'west')}
    faces['up'] = face(haut or cote, uv=[de[0], de[2], a[0], a[2]])
    faces['down'] = face(bas or cote, 'down' if cull_bas else None, uv=[de[0], de[2], a[0], a[2]])
    return {'from': de, 'to': a, 'faces': faces}


def modele():
    el = [
        boite([1, 0, 1], [15, 3, 15], '#socle', '#socle', '#socle', cull_bas=True),
        boite([3, 3, 3], [13, 11, 13], '#ecorce'),
        boite([1, 11, 1], [15, 14, 15], '#bord', '#dessus', '#bord'),
    ]
    # racines aux quatre coins
    for x, z in ((0, 0), (13, 0), (0, 13), (13, 13)):
        el.append(boite([x, 0, z], [x + 3, 2, z + 3], '#socle'))
    # trois encoches de cristal sur le plateau (une par glyphe)
    for x, z in ((7, 2), (2, 11), (12, 11)):
        el.append(boite([x, 14, z], [x + 2, 15.5, z + 2], '#cristal'))
    ecrire('%s/models/block/%s.json' % (A, NOM), {
        'parent': 'block/block',
        'textures': {'particle': '%s:blocks/%s_ecorce' % (MOD, NOM), 'socle': '%s:blocks/%s_socle' % (MOD, NOM),
                     'ecorce': '%s:blocks/%s_ecorce' % (MOD, NOM), 'bord': '%s:blocks/%s_bord' % (MOD, NOM),
                     'dessus': '%s:blocks/%s_dessus' % (MOD, NOM), 'cristal': '%s:blocks/%s_cristal' % (MOD, NOM)},
        'elements': el})
    rot = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
    ecrire('%s/blockstates/%s.json' % (A, NOM), {'variants': {
        'facing=%s' % k: ({'model': '%s:block/%s' % (MOD, NOM), 'y': v} if v else {'model': '%s:block/%s' % (MOD, NOM)}) for k, v in rot.items()}})
    ecrire('%s/models/item/%s.json' % (A, NOM), {'parent': '%s:block/%s' % (MOD, NOM)})


def chapitre():
    return {
        'titre': 'Elfes de la Sylve',
        'couleur': '#6FC24A',
        'icone': 'arc_sylve',
        'pages': [
            {'titre': "L'autel de la Sylve",
             'texte': "On y grave les glyphes dans l'arc de la Sylve.\nPose l'arc au centre, puis un glyphe dans chaque encoche (3 au plus).",
             'craft': NOM, 'ancres': [NOM]},
            {'titre': 'Retirer un glyphe',
             'texte': "Reprends le glyphe dans son encoche : il sort de l'arc et revient dans ton sac.\nDeux fois le même glyphe = effet plus fort.",
             'objets': ['arc_sylve', 'glyphe_vierge']},
            {'titre': 'Les glyphes',
             'texte': "§2Ronce§r : poison et lenteur.\n§6Racines§r : cloue au sol.\n§dFloraison§r : fait pousser.\n§fÉclat§r : +2 flèches.\n§eLuciole§r : fait briller.\n§bBourrasque§r : projette.\n§cSève§r : te soigne.\n§5Spores§r : nuage de poison.",
             'objets': ['glyphe_ronce', 'glyphe_racines', 'glyphe_floraison', 'glyphe_eclat']},
            {'titre': 'Les nouveaux glyphes',
             'texte': "§7Grappin§r : tiré jusqu'à la flèche.\n§3Passage§r : téléporté où elle tombe.\n§aÉchange§r : tu prends la place de la cible.\n§6Puissance§r : +40 % de dégâts.\n§cChercheuse§r : suit la créature la plus proche.",
             'objets': ['glyphe_grappin', 'glyphe_passage', 'glyphe_echange', 'glyphe_chercheuse']},
            {'titre': "La sève de l'arc",
             'texte': "L'arc tire des flèches de lumière : plus besoin de flèches.\nChaque tir coûte de la sève (4, +2 par glyphe) : le petit anneau à droite de la barre d'objets montre ce qui reste. Elle remonte seule, plus vite au soleil et en forêt.",
             'objets': ['arc_sylve']},
            {'titre': 'Fabriquer les glyphes',
             'texte': "Un glyphe vierge (feuilles + émeraude) et un ingrédient, sur l'établi.\nLes elfes en laissent parfois tomber.",
             'craft': 'glyphe_vierge', 'ancres': ['glyphe_vierge']},
            {'titre': 'Le cercle des offrandes',
             'texte': "L'autel au centre, au sol. Autour : 8 fleurs, puis une couronne de briques moussues et sculptées, et 4 colonnes de 2 bûches.",
             'image': 'lemopemodv2:textures/guide/cercle_offrandes.png'},
            {'titre': "Fabriquer l'autel",
             'texte': "Entier, le cercle s'éveille : des lueurs montent de la vasque.",
             'craft': 'autel_offrandes', 'ancres': ['autel_offrandes']},
            {'titre': 'Offrir aux elfes',
             'texte': "Jette (touche Q) ou pose tes offrandes dans la vasque.\nSève : 4. Miel : 3. Fruit doré : 6.\nFleur, plante, graine, fruit, récolte : 1.\nÀ 32 de faveur, un trésor jaillit.",
             'objets': ['autel_offrandes', 'seve_chene']},
        ]}


def main():
    T = os.path.join(A, 'textures/blocks')
    os.makedirs(T, exist_ok=True)
    rnd = random.Random('autel_sylve')
    ecorce(rnd).save(os.path.join(T, NOM + '_ecorce.png'))
    ecorce(rnd, veines=False).save(os.path.join(T, NOM + '_bord.png'))
    socle(rnd).save(os.path.join(T, NOM + '_socle.png'))
    dessus(rnd).save(os.path.join(T, NOM + '_dessus.png'))
    cristal(rnd).save(os.path.join(T, NOM + '_cristal.png'))
    modele()
    # recette : glyphe vierge au centre, fleurs, buches
    ecrire('%s/recipes/elfe_%s.json' % (D, NOM), {
        'type': 'minecraft:crafting_shaped', 'pattern': ['FGF', 'LBL', 'LLL'],
        'key': {'F': {'tag': 'minecraft:small_flowers'}, 'G': {'item': '%s:glyphe_vierge' % MOD},
                'L': {'tag': 'minecraft:logs'}, 'B': {'item': 'minecraft:bone_meal'}},
        'result': {'item': '%s:%s' % (MOD, NOM)}})
    chemin = os.path.join(A, 'lang/en_us.json')
    with open(chemin, encoding='utf-8') as f:
        lang = json.load(f)
    lang['block.%s.%s' % (MOD, NOM)] = 'Autel de la Sylve'
    ecrire(chemin, lang)
    ecrire(os.path.join(A, 'guide/elfes.json'), chapitre())
    livre = os.path.join(A, 'guide/livre.json')
    with open(livre, encoding='utf-8') as f:
        l = json.load(f)
    if 'elfes' not in l['chapitres']:
        i = l['chapitres'].index('runes') + 1 if 'runes' in l['chapitres'] else len(l['chapitres'])
        l['chapitres'].insert(i, 'elfes')
        ecrire(livre, l)
    print('autel de la Sylve : 5 textures, modele, recette')


if __name__ == '__main__':
    main()
