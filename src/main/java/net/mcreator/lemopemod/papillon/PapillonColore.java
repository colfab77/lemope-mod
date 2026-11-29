package net.mcreator.lemopemod.papillon;

/** Un papillon geant qui a une couleur tiree au hasard a l'eclosion (gardee quand on lui met une selle). */
public interface PapillonColore {
	/** Nombre de couleurs par espece (0 = la couleur d'origine). */
	int NB = 4;

	int getCouleur();

	void setCouleur(int couleur);
}
