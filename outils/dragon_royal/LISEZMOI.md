# Dragon Squelette Royal

Ces scripts fabriquent le nouveau dragon (modele GeckoLib, textures, animations)
et les images de comparaison avec l'ancien dragon.

    python3 outils/dragon_royal/fabriquer.py                      # modele + textures + animations
    python3 outils/dragon_royal/fabriquer.py --apercus DOSSIER    # + images de comparaison

- `dragon.py` : la forme (os, cotes, cornes, couronne, armure, ailes...)
- `texture.py` : les couleurs et la peinture pixel
- `animations.py` : repos, marche, vol, attaque, souffle, mort
- Les fichiers produits (`geo/dragon_squelette_royal.geo.json`, etc.) s'ouvrent aussi dans Blockbench.
