package net.mcreator.lemopemod.bestiaire;

/** Les cinq grandes betes a combattre : taille de collision et caracteristiques. Attaques : LemopeBossBestiaire. */
public enum Bete {
	FENRIR("fenrir", 2.8F, 3.6F, 650, 8, 14, 0.32, true),
	DECHARNE("decharne", 1.3F, 4.6F, 180, 4, 10, 0.3, false),
	TAUREAU("taureau_celeste", 3.0F, 4.2F, 700, 10, 15, 0.3, true),
	GOLEM("golem_ancien", 3.2F, 6.6F, 800, 14, 18, 0.22, true),
	MATRIARCHE("matriarche", 3.4F, 2.4F, 550, 8, 12, 0.32, true);

	public final String nom;
	final float largeur, hauteur;
	final double vie, armure, degats, vitesse;
	/** Vrai boss (barre de vie, musique, ne disparait jamais) ; le Decharne est un chasseur ordinaire, mais redoutable. */
	final boolean boss;

	Bete(String nom, float largeur, float hauteur, double vie, double armure, double degats, double vitesse, boolean boss) {
		this.nom = nom;
		this.largeur = largeur;
		this.hauteur = hauteur;
		this.vie = vie;
		this.armure = armure;
		this.degats = degats;
		this.vitesse = vitesse;
		this.boss = boss;
	}
}
