package net.mcreator.lemopemod.serpent;

/** Les cinq grands serpents : taille, force et caractere. */
public enum Espece {
	// nom, largeur, hauteur, vie, degats, armure, vitesse, agressif, vole, variantes, bouche (devant, haut), selle (haut, devant : outils/serpents/monte.py)
	SONNETTE("serpent_sonnette", 3.0F, 5.6F, 160, 11, 8, 0.28, false, false, 1, 3.2, 5.0, 3.97, 2.76), //
	PLUMES("serpent_plumes", 3.2F, 5.2F, 180, 11, 6, 0.30, false, true, 1, 5.4, 4.6, 4.63, 2.86), //
	BASILIC("basilic", 3.4F, 5.6F, 260, 15, 14, 0.24, true, false, 1, 4.6, 4.6, 4.41, 2.61), //
	GLACE("serpent_glace", 2.8F, 4.8F, 170, 11, 8, 0.29, false, false, 2, 3.8, 4.4, 3.52, 2.10), //
	COLLERETTE("serpent_collerette", 3.0F, 6.2F, 220, 13, 10, 0.29, false, false, 1, 3.6, 5.6, 4.62, 3.19);

	public final String nom;
	public final float largeur, hauteur;
	public final double vie, degats, armure, vitesse, boucheDevant, boucheHaut, selleHaut, selleDevant;
	public final boolean agressif, vole;
	public final int variantes;

	Espece(String nom, float largeur, float hauteur, double vie, double degats, double armure, double vitesse, boolean agressif, boolean vole,
			int variantes, double boucheDevant, double boucheHaut, double selleHaut, double selleDevant) {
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
		this.selleHaut = selleHaut;
		this.selleDevant = selleDevant;
	}

	/** Ce que fait la touche V, dit au cavalier quand il monte (serpent/Monture.java). */
	public String capacite() {
		switch (this) {
			case SONNETTE :
				return "plonger sous le sable, puis surgir";
			case PLUMES :
				return "piquer du ciel comme la foudre";
			case BASILIC :
				return "laisser sa mue en leurre";
			case GLACE :
				return "un pont de glace sous lui, pour traverser les ravins";
			default :
				return "un blizzard qui renvoie les flèches";
		}
	}
}
