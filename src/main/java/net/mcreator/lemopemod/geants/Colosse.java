package net.mcreator.lemopemod.geants;

import static net.mcreator.lemopemod.geants.Colosse.Coup.*;

/** Les trois geants vikings et les trois trolls : corps, forces et coups. Modeles et animations : outils/geants/fabriquer.py. */
public enum Colosse {
	JARL("geant_jarl", false, 2.6F, 7.6F, 400, 16, 10, 0.24, 4.2, 150, FRAPPE, BALAYE, SEISME),
	GUERRIERE("geant_guerriere", false, 2.2F, 7.0F, 240, 12, 10, 0.27, 4.0, 60, ESTOC, ESTOC, BALAYE),
	BERSERKER("geant_berserker", false, 2.5F, 7.0F, 260, 14, 5, 0.27, 3.8, 60, FRAPPE, BALAYE, GIFLE),
	MOUSSU("troll_moussu", true, 2.2F, 4.4F, 160, 9, 6, 0.23, 2.6, 30, FRAPPE, BALAYE, GIFLE),
	DEUX_TETES("troll_deux_tetes", true, 3.0F, 6.4F, 280, 14, 8, 0.22, 3.4, 60, FRAPPE, SEISME, GIFLE),
	PASSEUR("troll_passeur", true, 1.3F, 2.8F, 100, 7, 5, 0.25, 2.2, 20, FRAPPE, BALAYE, GIFLE);

	/** Les gestes : octet envoye aux joueurs, animation, duree et moment ou le coup porte (en ticks), force.
	 * Le coup porte 3 ticks apres celui de l'animation : le temps que le geste arrive et demarre chez le joueur (vu a l'essai visuel). */
	public enum Coup {
		FRAPPE(80, "frappe", 28, 15, 1.2F), BALAYE(81, "balaye", 28, 15, 0.9F), SEISME(82, "seisme", 38, 21, 0.9F), GIFLE(83, "gifle", 21, 12, 0.7F),
		ESTOC(84, "estoc", 24, 13, 1.1F), CRI(85, "cri", 32, 12, 0F);

		public final byte id;
		public final String anim;
		public final int duree, touche;
		public final float force;

		Coup(int id, String anim, int duree, int touche, float force) {
			this.id = (byte) id;
			this.anim = anim;
			this.duree = duree;
			this.touche = touche;
			this.force = force;
		}
	}

	public final String nom;
	public final boolean troll;
	public final float largeur, hauteur;
	public final double vie, degats, armure, vitesse;
	/** Longueur du bras et de l'arme, comptee depuis le bord du corps. */
	public final double allonge;
	public final int experience;
	public final Coup[] coups;

	Colosse(String nom, boolean troll, float largeur, float hauteur, double vie, double degats, double armure, double vitesse, double allonge, int experience, Coup... coups) {
		this.nom = nom;
		this.troll = troll;
		this.largeur = largeur;
		this.hauteur = hauteur;
		this.vie = vie;
		this.degats = degats;
		this.armure = armure;
		this.vitesse = vitesse;
		this.allonge = allonge;
		this.experience = experience;
		this.coups = coups;
	}
}
