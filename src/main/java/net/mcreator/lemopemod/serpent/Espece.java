package net.mcreator.lemopemod.serpent;

/** Les cinq grands serpents : taille, force et caractere. */
public enum Espece {
	// nom, largeur, hauteur, vie, degats, armure, vitesse, agressif, vole, variantes, bouche (devant, haut)
	SONNETTE("serpent_sonnette", 1.9F, 3.2F, 160, 11, 8, 0.28, false, false, 1, 3.2, 5.0), //
	PLUMES("serpent_plumes", 2.6F, 2.8F, 180, 11, 6, 0.30, false, true, 1, 5.4, 4.6), //
	BASILIC("basilic", 2.6F, 3.2F, 260, 15, 14, 0.24, true, false, 1, 4.6, 4.6), //
	GLACE("serpent_glace", 1.9F, 3.2F, 170, 11, 8, 0.29, false, false, 2, 3.8, 4.4), //
	COLLERETTE("serpent_collerette", 2.1F, 3.6F, 220, 13, 10, 0.29, false, false, 1, 3.6, 5.6);

	public final String nom;
	public final float largeur, hauteur;
	public final double vie, degats, armure, vitesse, boucheDevant, boucheHaut;
	public final boolean agressif, vole;
	public final int variantes;

	Espece(String nom, float largeur, float hauteur, double vie, double degats, double armure, double vitesse, boolean agressif, boolean vole,
			int variantes, double boucheDevant, double boucheHaut) {
		this.nom = nom;
		this.largeur = largeur;
		this.hauteur = hauteur;
		this.vie = vie;
		this.degats = degats;
		this.armure = armure;
		this.vitesse = vitesse;
		this.agressif = agressif;
		this.vole = vole;
		this.variantes = variantes;
		this.boucheDevant = boucheDevant;
		this.boucheHaut = boucheHaut;
	}
}
