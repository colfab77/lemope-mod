# Écrire des quêtes pour Lemope

Les quêtes sont de simples fichiers texte (JSON). Pas besoin de programmer.

## En jeu
- **Accroupi + clic droit** sur un PNJ (guerrier tortue, Reine, tortue marchande, Empereur des Squelettes…) pour lui parler.
  Le clic droit normal ouvre toujours son commerce.
- Une quête de **tortue** n'est pas perdue si son donneur meurt : une autre tortue du même métier la reprend. Pour les autres peuples, elle est perdue.
- PNJ tortues : `tortue_jardiniere`, `tortue_chamane`, `tortue_bergere` (dans `tortue/TortuesMetier.java`), en plus des guerriers, de la marchande, de la Géante et de la Reine.
- Une marque dorée flotte au-dessus des PNJ : **!** = une quête à prendre, **?** = une quête à rendre (ou un PNJ à qui parler).
- **Touche J** : le journal de quêtes (en cours / finies). Modifiable dans Options > Commandes.
- Commandes (mode triche / op) :
  - `/quetes liste` : toutes les quêtes connues
  - `/quetes commencer <id>` : lancer une quête directement (pour tester)
  - `/quetes reset` : remettre ses quêtes à zéro
  - `/quetes recharger` : relire les fichiers sans relancer le jeu

## Où mettre ses quêtes
- Dans le dossier du jeu : `config/lemope_quetes/` (créé tout seul au premier lancement). Chaque fichier `.json` y est lu.
  Une quête avec le même `id` qu'une quête du mod la remplace.
- Les quêtes livrées avec le mod sont dans `src/main/resources/data/lemopemodv2/quetes/` (liste des fichiers dans `index.json`).

## Modèle d'une quête
```json
{
  "quetes": [
    {
      "id": "ma_quete",                      // nom unique, sans espace ni accent
      "titre": "Titre affiché",
      "faction": "tortues",                  // couleurs : tortues, necromancie, alchimie, vide, guilde, piquants
      "nom_pnj": "Guerrier Tortue",          // nom affiché (facultatif)
      "resume": "Texte du journal.",
      "pnj": ["lemopemodv2:tortuewarrior_1passif"],   // qui donne la quête
      "pnj_rendu": ["lemopemodv2:tortuereine"],       // à qui la rendre (facultatif, sinon le même)
      "requis": ["autre_quete"],             // quêtes à finir avant (facultatif)
      "reputation_min": 1000,                // réputation tortue minimale (facultatif)
      "tribu_requise": true,                 // faut-il faire partie de la tribu (facultatif)
      "repetable": false,                    // peut-on la refaire
      "delai_jours": 1,                      // si répétable : jours de jeu avant de pouvoir la refaire (1 par défaut)
      "dialogue_debut":   ["Phrase 1", "Phrase 2"],
      "dialogue_attente": ["Quand la quête est en cours"],
      "dialogue_fin":     ["Quand on la rend"],
      "objectifs": [
        { "type": "tuer",     "texte": "Vaincre des Tribulons", "cible": "lemopemodv2:tribulon", "nombre": 5 },
        { "type": "apporter", "texte": "Apporter des os",       "objet": "minecraft:bone",      "nombre": 32 },
        { "type": "parler",   "texte": "Parler à la Reine",     "pnj": "lemopemodv2:tortuereine",
          "dialogue": ["Ce que dit la Reine quand on vient la voir"] }
      ],
      "recompenses": {
        "objets": [ { "id": "lemopemodv2:piecetortue", "nombre": 10 } ],
        "xp": 50,
        "reputation_tortue": 100
      }
    }
  ]
}
```
(Les `//` sont des explications : il ne faut pas les écrire dans le vrai fichier.)

Pour le clan des cactus : `"amitie_piquants_min": 10` (amitié minimale pour prendre la quête) et, dans `recompenses`,
`"amitie_piquants": 5` (amitié gagnée). Leurs quêtes sont dans `piquants.json`.

Plusieurs mobs ou objets peuvent compter pour un même objectif : `"cibles": [ ... ]` ou `"objets": [ ... ]`.
Les objets « apporter » sont pris dans l'inventaire au moment où l'on rend la quête.
