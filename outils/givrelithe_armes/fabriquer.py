"""Ecrit dans le mod l'epee et les quatre outils de givrelithe.

Usage (depuis la racine) : python3 outils/givrelithe_armes/fabriquer.py

- pieces/*.json + textures/pieces/*.png : dessines en jeu par chevalier/client/RenduPiece.java ;
- models/item/*.json : les poses (main, inventaire, sol).
Les anciens modeles restent dans le mod (fichiers *_ancien) : on les voit en jeu avec
    /give @p lemopemodv2:givrelithethinks_sword{CustomModelData:1}
Pour revenir en arriere pour de bon : python3 outils/givrelithe_armes/fabriquer.py --anciennes-armes
puis retirer ObjetsChevaliers.enPieces des cinq classes item/Givrelithethinks*Item.java.
"""
import json
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path = [p for p in sys.path if os.path.abspath(p or '.') != ICI]
sys.path.insert(0, os.path.join(ICI, '..', 'chevaliers'))
import fabriquer as C  # noqa: E402  (celui des chevaliers : ecrit les pieces et les poses)
for _n in ('armes', 'matieres'):   # d'autres outils ont des fichiers du meme nom
    sys.modules.pop(_n, None)
sys.path.insert(0, ICI)
import armes  # noqa: E402

# decalage dans la main, taille en vue exterieure, taille en vue a la premiere personne
MAINS = {'sword': (0, 1.0, 0.62), 'axe': (0, 1.0, 0.62), 'pickaxe': (0, 1.0, 0.62), 'shovel': (0, 1.0, 0.62), 'hoe': (0, 1.0, 0.62)}


def ancien(nom):
    if nom == 'sword':
        return {'parent': 'lemopemodv2:custom/epee_de_glace',
                'textures': {'0': 'lemopemodv2:blocks/texture_epee_de_glace', 'particle': 'lemopemodv2:items/texture_epee_de_glace'}}
    return {'parent': 'item/handheld', 'textures': {'layer0': 'lemopemodv2:items/givrelithe_' + nom}}


def main(retour):
    for nom, (_, dessin) in armes.TOUTES.items():
        item = 'givrelithethinks_' + nom
        if retour:
            C.ecrire('models/item/%s.json' % item, ancien(nom), indent=1)
            continue
        m = dessin()
        C.piece(item, m, C.en_main)
        C.modele_objet(item, m, MAINS[nom])
        chemin = os.path.join(C.A, 'models/item/%s.json' % item)
        with open(chemin, encoding='utf-8') as f:
            d = json.load(f)
        d['overrides'] = [{'predicate': {'custom_model_data': 1}, 'model': 'lemopemodv2:custom/%s_ancien' % item}]
        C.ecrire('models/item/%s.json' % item, d, indent=1)
        C.ecrire('models/custom/%s_ancien.json' % item, ancien(nom), indent=1)


if __name__ == '__main__':
    main('--anciennes-armes' in sys.argv)
