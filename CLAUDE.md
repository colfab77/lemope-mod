# Consignes pour Claude (mod Lemope)

À lire au début de chaque session. Le but : ne pas tout redécouvrir à chaque fois.

## Le projet en bref
- Mod **Minecraft 1.16.5, Forge 36.2.34**, mod id `lemopemodv2`, paquet Java `net.mcreator.lemopemod`.
- Créé à l'origine avec MCreator, maintenant écrit directement en code (plus de MCreator).
- **GeckoLib 3** (obligatoire) pour les mobs animés.
- **Java 8** : pas de `var`, de `record`, de `switch` en flèche, de `List.of`, de blocs de texte `"""`.
- **Ne jamais donner à un champ le nom d'un champ de la classe Minecraft dont on hérite** (exemple : `AGE` dans un bloc qui étend `CropsBlock`) : ça marche en test, mais dans le `.jar` publié les sous-classes lisent le champ de Minecraft, et le jeu plante.
- Mappings `snapshot 20201028-1.16.3` (noms MCP).
- Le propriétaire (colfab77) n'est pas développeur : lui répondre en **français simple**. Claude a l'autonomie pour corriger, développer et fusionner. Ne demander que pour la vision du jeu et les tests en jeu.

## Compiler et vérifier
- **Pas de compilation possible dans le conteneur** : le dépôt Maven de Forge est bloqué par le réseau. Ne pas lancer `gradle build` en local.
- La vérification passe par GitHub Actions (`.github/workflows/`) :
  - `build.yml` « Fabriquer le mod » : compile sur chaque PR (pas sur un simple push de branche) et sur `main`, où il publie `lemope-1.1.0.jar` dans la release `dernier`.
  - `test-serveur.yml` : lance un vrai serveur et fait apparaître les boss (après fusion sur `main`, ou à la main).
  - `essai-visuel.yml` : client en écran virtuel avec captures des sorts (seulement à la main : `gh api -X POST repos/colfab77/lemope-mod/actions/workflows/essai-visuel.yml/dispatches -f ref=<branche>`).
- Économiser les minutes : ouvrir la PR seulement quand la série est prête (chaque push sur une PR relance la compilation). Lancer `test-serveur.yml` à la main sur la branche (même commande `dispatches`) seulement si le changement touche les boss, les entités ou le démarrage du serveur.
- Après un push : attendre ces vérifications, lire les journaux en cas d'échec, corriger, puis fusionner.
- Le guide en jeu se vérifie avec `python3 outils/verifier_guide.py`, depuis la racine.
- Les recettes se vérifient avec `python3 outils/verifier_crafts.py` (objets inconnus, crafts qui se gênent, machines, guide), à lancer après tout ajout de craft. Un bois du mod doit être dans les étiquettes `minecraft:planks`, `logs_that_burn`, `wooden_slabs`...

## Où trouver quoi
Code : `src/main/java/net/mcreator/lemopemod/`
- `entity/` (≈330 fichiers) : mobs hérités de MCreator.
- `procedures/` (≈330) : logique héritée de MCreator, une classe par action.
- `block/` (≈220), `item/` (≈160), `world/` (génération, structures, dimensions).
- Dossiers par thème, écrits à la main : `dragon/`, `elfe/`, `nain/`, `kobold/`, `rat/`, `fennec/`, `felin/`, `grue/`, `porcin/`, `flamboyant/`, `tortue/`, `papillon/`, `magie/`, `sort/`, `quete/`, `agriculture/`, `aliments/`, `invocation/`, `legendes/`, `guide/`, `ui/`, `client/`.
- `ocean/` : Lagon des sirènes, Fosse du kraken (biomes, sirènes, boss) ; modèles dans `outils/ocean/`.
- `gobelin/` : clan des gobelins, Forêt des Spores (biome) et camps construits par code (`CampGobelins.java`).
- `village/` : bâtiments de la cité, vue du dessus (`client/VueDuDessus.java` caméra, `client/VueScreen.java` écran) et chantiers (`Chantiers.java`). Les plans `.nbt` et les vignettes sortent de `outils/village/fabriquer.py` (qui les vérifie). **Nouveau bâtiment** : sa fonction dans ce script et une ligne dans `Batiment.java`, juste avant `PERSO`. Constructions copiées par le joueur : `PlanJoueur.java`. Mini-carte et grande carte : `carte/client/` (la cité y arrive par `GuildeReseau.CARTE_CITE`). La cité et son territoire sont dans `guilde/Territoires.java`. Captures : `-f 'inputs[sorts]=village'`.
  - **Niveaux** : plans `<id>_<n>.nbt` (niveau 2 : `outils/village/niveau2.py`), plus haut niveau dans `Batiment.niveaux()` (le niveau n demande l'âge n). Agrandir = la différence entre deux plans (`Modele.agrandir`), le contenu des coffres est gardé (`Chantiers.mettreDeCote`). Niveaux 3 à 5 : formes dans `outils/village/niveaux.py`, meublés et écrits dans le mod par `outils/village/meubler.py` (tout par règles, relancer après un changement) ; gains : `Batiment.grand`, `Metier.places/vitesse/troupeau`, `Zone.max` ; captures `=niveaux`. Projets des niveaux 6 à 10 (royal, impérial, magique, céleste, divin) : `outils/village/stades_epiques.py` (hôtel de ville, matériaux) et `stades_batiments.py` (les dix autres).
  - Habitants : `Habitant.java` (les données, gardées dans `Territoires.Cite`), `Habitants.java` (arrivées, lits, repas, départs), `HabitantEntity.java` (le corps, jamais sauvegardé). `/guilde batir` finit tous les chantiers. Captures : `-f 'inputs[sorts]=habitants'`.
  - Métiers : `Metier.java` (la liste), `Metiers.java` (embauche, coffres, registre, conseils du bras droit, production au retour du joueur), `Travail.java` (gestes communs : marcher, chercher, ranger) et un `Travail<Métier>.java` chacun. Champs et enclos tracés par le joueur : `Zone.java`, `Betail.java`. **Nouveau métier** : sa ligne dans `Metier.java` et sa classe. Captures : `-f 'inputs[sorts]=metiers'`.
  - Entrepôt : `Entrepot.java` (où va chaque objet, remise en ordre, piles des tiroirs), coffres améliorés et tiroirs des plans dans `outils/village/rangements.py` (à relancer après `niveau2.py` ou `meubler.py`, comme `lits_mairie.py`). Fin d'amélioration : `Chantiers.nettoyer` enlève tout bloc absent du plan. Captures d'une cité dans le désert : `-f 'inputs[sorts]=retours_cite'`.
  - Bâtiments réservés à un peuple : `Metier.peuple()` (une ligne par métier réservé) et `Metier.attendu` (le peuple du prochain arrivant). Tour-lanterne : `TourLanterne.java` (zone sans monstres, alerte), `TravailVeilleur.java`, `Reverberes.java` (où en poser), plans dans `outils/village/tour_lanterne.py`, bloc dans `outils/village/reverbere.py`. Captures : `-f 'inputs[sorts]=tour'`.
  - Comptoir caravanier : `Caravane.java` (ventes, cours, destinations et marchandises rares, voyage), `TravailCaravanier.java`, `BeteCaravane.java` (le scarabée), `client/CaravaneScreen.java`, plans dans `outils/village/comptoir.py`. Captures : `-f 'inputs[sorts]=caravane'`.
  - Atelier-terrier : `Atelier.java` (casse des tonneaux, commandes : une ligne par produit dans `Produit`), `TravailRecuperateur.java`, `client/AtelierTerrierScreen.java`, plans dans `outils/village/atelier_terrier.py` ; mousquet, cartouches et bombe : `rat/ArmesRats.java`, images dans `outils/village/armes_rats.py`. Captures : `-f 'inputs[sorts]=atelier'`.
  - Relais de poste : `Relais.java` (bornes, arrêts, prix, départ), `BoiteRelais.java` (demandes et envois), `BorneRelais.java`, `TravailCoursier.java`, `client/RelaisScreen.java` (les deux fenêtres), plans dans `outils/village/relais.py`, blocs dans `outils/village/poste.py`. Captures : `-f 'inputs[sorts]=relais'`.
  - Bibliothèque : `Bibliotheque.java` (recherches : une ligne à la fin de `Recherche`, son effet lu avec `c.registre.bibliotheque.gain(...)` ; copies : `copie`), `TravailEncrier.java`, `client/BibliothequeScreen.java`, plans dans `outils/village/bibliotheque.py`. Captures : `-f 'inputs[sorts]=bibliotheque'`.
  - Laboratoire du lotus : `Laboratoire.java` (commandes : une ligne à la fin de `Produit`, graines rares, bassins qui soignent), `TravailAlchimiste.java`, `client/LaboratoireScreen.java`, plans dans `outils/village/laboratoire.py`. Captures : `-f 'inputs[sorts]=laboratoire'`.
  - Fumoir et halle de guerre : `Fumoir.java` (viandes : une ligne à la fin de `Viande`, bois, cor des raids), `TravailFumeur.java`, `SanglierTrait.java`, `client/FumoirScreen.java`, plans dans `outils/village/fumoir.py`. Captures : `-f 'inputs[sorts]=fumoir'`.
  - Filature : `Filature.java` (tissage : une ligne à la fin de `Produit`, couleur et motif de la cité, filets des raids), `TravailTisseuse.java`, `Tenture.java` (images : `outils/village/tentures.py`), `client/FilatureScreen.java`, plans dans `outils/village/filature.py`. Captures : `-f 'inputs[sorts]=filature'`.
  - Taverne et maison de guilde : `Aventures.java` (voyageurs, offres, résultat des missions, réputation, demandes de la fenêtre), `Aventurier.java` (art, forces, niveau, équipement ; dans `Habitant.aventure`, null pour les autres), `Mission.java` (sortes, rangs, butin, chances : même calcul pour l'écran et le résultat), `TravailTavernier.java`, `TravailAventurier.java`, `client/AventuresScreen.java`, plans dans `outils/village/aventures.py`. Les aventuriers dorment à la guilde et ne comptent pas dans `Aventures.civils`. Captures : `-f 'inputs[sorts]=aventures'`.
  - **Menu du royaume** (touche B dans sa cité) : `client/RoyaumeScreen.java` (une page par valeur de `Page`, boutons redessinés à chaque image avec `bouton`/`touche`, « à faire » dans `relireTaches`), `Royaume.java` (ce qu'on envoie et ce qu'on demande), `Carnet.java` (tout ce que la cité attend, relu toutes les 5 secondes ; les métiers demandés travaillent plus vite), `client/RoyaumeHud.java` (bande dans la rue). Tout nouveau réglage de la cité va là, pas dans `VueScreen`, qui ne sert plus qu'à poser et tracer. Portraits : `outils/village/portraits.py` (à relancer après un nouveau visage). Captures : `-f 'inputs[sorts]=royaume'`.
  - Pancartes et réglages sur place : `Pancarte.java` (bloc, texte ; clic : fiche du bâtiment dans le menu du royaume), enseigne au-dessus (`Batiment.icone()`, dessin dans `client/PancarteRendu.java`), modèle dans `outils/village/pancarte.py`. Alerte hors raid : `Alerte.java`, `TravailVolontaire.java`. Lits et cortège de départ : `Chantiers.changerLits`, `Habitants.cortege`. Captures : `-f 'inputs[sorts]=corrections'`.
  - Défense : `Raids.java` (dates, vagues, pillards, bilan, exercice), `Combat.java` (gestes des défenseurs ; qui se bat : `Raids.defend`), `Murs.java` (palissade et rempart : ce sont des routes dont le `Revetement` a `mur`, portes, coups, réparations ; `Enceinte` : dedans ou dehors). Captures : `-f 'inputs[sorts]=raids'`.
  - Routes : `Route.java` (le tracé), `Routes.java` (pose, vitesse, `chemin` des habitants). Économie : `Economie.java` (rangs, besoins, impôt, décrets : une valeur dans l'enum, `Besoin` toujours à la fin). Captures : `-f 'inputs[sorts]=economie'`.
  - Visages des habitants (les Aubains) : `Apparence.java` et `outils/aubains/fabriquer.py`, même ordre, ajouter à la fin ; animations communes à chaque corps : `anim_aubains.py`. Les huit autres peuples de la cité (même enum, même entité, `Corps.peuple()`) : `outils/peuples_cite/fabriquer.py` (`film DOSSIER` pour voir les gestes), dessins dans `outils/aubains/especes.py` et `outils/peuples_cite/*_cite.py` ; la tortue garde le corps exact de celles du Sanctuaire (choix du propriétaire). Captures : `-f 'inputs[sorts]=aubains'`.
- `feuille/` : peuple des feuilles et clan des champignons, leurs montures, Jardin des Géants (`JardinGeants.java`), cités et bastions (`Batisseur.java`). Modèles : `outils/feuilles/`.
- `legendes/` et `serpent/` : dragons légendaires et grands serpents. **Avant de créer ou refaire un dragon, lire `outils/serpents/RECETTE.md`.**
- `deco/` : blocs de construction. Listes et textures : `outils/blocs_peuples/` et `outils/blocs_biomes/` (`fabriquer.py`, dessins par code dans `dessins.py`). Sols des déserts et des neiges : `SolsBiomes.java` (pour reconnaître un sol : `SolsBiomes.neige/desert/naturel`, pas `Blocks.SAND` ou `Blocks.SNOW_BLOCK`), décors : `DecorsBiomes.java`. Captures : `-f 'inputs[sorts]=blocs'`.
- `confort/` : pierre tombale (`Tombe.java`), tri des coffres (`Tri.java`, à réutiliser pour tout nouveau coffre ; place des boutons : `client/PlaceBoutons.java`), portes doubles. Captures : `-f 'inputs[sorts]=confort'`.
- `decouverte/` : noms des biomes à l'écran, première entrée dans la dimension (`client/SceneArcanum.java`). **Nouveau biome** : une ligne à la fin de `Lieu.java` et son blason dans `outils/lieux/fabriquer.py` ; sons : `outils/lieux/sons.py`. Rejouer : `/lieux vider`. Captures : `-f 'inputs[sorts]=decouverte'`.
- `pratique/` : clé du portail, grappin de remontée (`corde_remontee`), poseur de torches, lits de la dimension (`outils/pratique/fabriquer.py`), tenue de berger (`TenueLaine.java`, `outils/pratique/tenue.py`, captures `=tenue`). Captures : `-f 'inputs[sorts]=pratique'`.
- `batisseur/` : baguettes de bâtisseur (`Baguette.java`, survie) et bâton d'architecte (`Architecte.java`, créatif, roue rapide `client/RoueArchitecte.java`) ; gros changements de blocs étalés dans le temps et annulables : `Chantier.java`, copie de bâtiment et fichiers de structure : `Plan.java` (à réutiliser pour la ville). Images et recettes : `outils/batisseur/fabriquer.py`. Captures : `-f 'inputs[sorts]=batisseur'`.
- `utilitaires/` : lanterne de veille, ancre de zone (chunk loader), coffre de tri, établis (`outils/utilitaires/fabriquer.py`). `Voisins.java` : les coffres autour d'un bloc, à réutiliser pour tout ce qui range ou prend dans les coffres voisins. Captures : `-f 'inputs[sorts]=utilitaires'`.
- `equilibre/` : puissance des boss et ordre des étapes (`Etape.java`, `Puissance.java`), barre de boss (`BarreBoss.java`, à utiliser au lieu de ServerBossInfo), masque de clairvoyance.
- `agriculture/` : espèces (`Espece.java`), qualités, tuteurs, ruches ; `Nourriture.java` : ce que mangent les animaux ; `Cocotier.java`. Modèles : `outils/agriculture/` (`anciennes.py` pour les vieilles plantes et leurs butins), `outils/cocotier/`. Essai : `-f 'inputs[sorts]=cultures'`.
- `nord/` : bêtes du Grand Nord et rendu commun des grandes bêtes épiques (`EpiqueRendu.java`, modèles dans `outils/epique/`).
- `tortue/` : tortues de métier, villages, armes du Sanctuaire (captures `=sanctuaire`), tenue du samouraï (`Samourai.java`, `AbriLotus.java`, `LotusEntity.java`, modèles dans `outils/samourai/`). Captures : `-f 'inputs[sorts]=samourai'`. Mission du sauf-conduit et montures prêtées : `SaufConduit.java`, captures `=saufconduit`. Tenue du voyageur au lotus : `Voyageur.java`, `PasDuVoyageur.java`, `outils/voyageur/`, captures `=voyageur`.
- À la racine : `Lemopemodv2Mod.java` (point d'entrée), `Lemopemodv2ModElements.java` (enregistrement des éléments, annotation `@Lemopemodv2ModElements.ModElement.Tag`), `Lemopemodv2ModVariables.java` (variables joueur et monde), `LemopeBoss*.java` (boss).
- **Menu créatif** : tout le rangement est dans `itemgroup/Onglets.java` (20 onglets : un par biome avec son peuple, dans l'ordre du voyage, puis les onglets communs ; ce qui vient d'un biome va dans son onglet, blocs et équipement compris : choix du propriétaire, ne pas trier par type d'objet). Un nouvel objet s'y écrit par son identifiant, à sa place ; les nouveaux boss aussi dans `BOSS`. **Ne pas créer d'autre onglet** (`new ItemGroup`). Les anciens `XxxItemGroup.tab` ne sont que des raccourcis vers ces onglets. Vérifier avec `python3 outils/verifier_onglets.py`. Captures : `-f 'inputs[sorts]=creatif'`.
- HUD (dessin par-dessus le jeu) : tout nouveau HUD se déclare dans `ui/client/HudPlace.java` et se dessine entre `HudPlace.debut(...)` et `HudPlace.fin(...)`, pour que le joueur puisse le déplacer (touche H).
- Grands menus : `ui/client/Decor.java` (cadres, icônes, sceaux), `BoutonDecor` et `EcranCreature` (menu commun des créatures). Captures : essai visuel avec `-f 'inputs[sorts]=menus'` (grands menus) ou `=ecrans` (toutes les autres fenêtres).
- Musiques des biomes et des boss : `musique/MusiquesMod.java`, fichiers sortis de `outils/musiques/preparer.py` (mode d'emploi en tête du script). Originaux et prompts : `/mnt/project-files/musiques_a_integrer/`, `/mnt/project-files/musiques/prompts/`.
- Livres (`ui/client/Livre.java`, images de `outils/livres/fabriquer.py`) : guide, cuisine, bestiaire, guilde, grimoire. Captures : `-f 'inputs[sorts]=livres'`.
  - **Nouveau sort** : à la fin de `magie/Sort.java`, avec son rang ; son icône dans `outils/livres/sorts.py` (sinon il prend le blason de l'élément).
  - **Nouvel élément** : à la fin de `magie/Element.java`, blason dans `outils/livres/sorts.py`, petite icône `screens/magie/<id>.png`, cercle `entities/magie/cercle_<id>.png`.
  - **Nouveau chapitre du guide** : un fichier `guide/<id>.json` avec sa `"categorie"`, et son nom dans `guide/livre.json` (où sont aussi les rubriques).
  - **Nouveau mob** : sa fiche dans `guide/bestiaire/<peuple>.json` (pas dans le Guide de Lemope). `"mob"` (et `"aussi"` pour ses variantes), `"lieu"` pour l'indice, `"suite": true` pour une 2e page, `"cache": true` s'il n'apparaît pas encore tout seul. Lisibles seulement après une victoire : `"faible"` (point faible, jamais dans `"texte"`), `"gain"` et `"butin"`, ou toute la page avec `"victoire": true`. `verifier_guide.py` signale les mobs sans fiche. La découverte est dans `guide/Decouvertes.java`.
- **Guide des crafts** (touche K, R et U) : `crafts/` (`Catalogue.java` lit les recettes et les tables des machines, `client/CraftsScreen.java` l'écran). Une recette de plus y apparaît toute seule. Nouvelle machine : une valeur dans `Lieu.java`, sa lecture dans `Catalogue.java`, son tuto dans `assets/lemopemodv2/crafts/tutos.json`. Objet qui ne se fabrique pas : une ligne dans `crafts/conseils.json`. Vérifier avec `python3 outils/verifier_conseils.py`. Captures : `-f 'inputs[sorts]=crafts'`.
- Les moteurs de rendu GeckoLib s'appellent `…Rendu.java` (exemple : `rat/RatRendu.java`).

Ressources : `src/main/resources/`
- `assets/lemopemodv2/` : `geo/` (modèles GeckoLib), `animations/`, `textures/`, `models/`, `blockstates/`, `sounds/`, `guide/` (pages du livre), `lang/en_us.json` (seul fichier de langue, textes en français).
- `data/lemopemodv2/` : `loot_tables/`, `recipes/`, `worldgen/`, `structures/`, `tags/`, `quetes/` (quêtes en JSON, voir `QUETES.md`).

Outils : `outils/<sujet>/` (scripts Python, avec PIL et numpy)
- Ils génèrent modèles, textures et animations : `python3 outils/<sujet>/fabriquer.py`, depuis la racine.
- Des scripts d'aperçu (`voir.py`, `apercus*.py`) produisent des planches PNG à montrer au propriétaire.
- Toujours modifier le script générateur, puis régénérer. Ne pas retoucher à la main les fichiers `geo/`, `animations/` ou `textures/` qui sortent d'un script.

Documents :
- `CHANGEMENTS.md` : historique des corrections. Ajouter une entrée à chaque changement visible en jeu.
- `MAGIE.md` : état et idées de la magie.
- `QUETES.md` : comment écrire une quête.
- `LISEZMOI.md` : comment récupérer le mod.

## Économiser du contexte
- Le dépôt est gros (≈1 400 fichiers Java, ≈2 700 JSON, ≈2 200 PNG). Chercher avec `grep -rl`/`find` avant d'ouvrir, et ne lire que les passages utiles.
- Ne jamais lister ni lire `assets/lemopemodv2/textures/` en entier.
- Les noms MCreator sont souvent mal orthographiés (`necomancien`, `recompence`, `squelletique`…). Chercher avec un motif large (`grep -ri "necro\|necom"`).
- Dossier partagé du projet : `/mnt/project-files/` contient les aperçus déjà montrés et les listes de tâches (`a_faire/`). Le consulter avant de refaire une planche ou de reposer une question.
