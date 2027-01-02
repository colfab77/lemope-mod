package net.mcreator.lemopemod.village;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.nbt.CompoundNBT;

import java.util.UUID;
import java.util.Random;
import java.util.Collection;

/**
 * Un habitant de la cite : ce qu'on garde de lui, meme quand personne n'est la pour le voir. Son corps (HabitantEntity) n'est jamais
 * sauvegarde : il est recree a partir d'ici, donc il n'y en a jamais deux.
 */
public class Habitant {
	/** Ce qui le distingue des autres, et qui change sa journee. Les mots conviennent a tout le monde. */
	public enum Caractere {
		LEVE_TOT("Se lève tôt"), COUCHE_TARD("Se couche tard"), GOURMAND("Aime manger"), BAVARD("Aime bavarder"), SOLITAIRE("Aime le calme"), CURIEUX("Aime découvrir"),
		CRAINTIF("Craint le danger"), BRAVE("N'a peur de rien"), BATISSEUR("Aime les chantiers"), REVEUR("Tête dans les nuages");

		public final String titre;

		Caractere(String titre) {
			this.titre = titre;
		}
	}

	/** Ce qu'il est en train de faire, montre au joueur. */
	public enum Activite {
		ARRIVE("Arrive en ville"), DORT("Dort"), RENTRE("Rentre se coucher"), VEILLE("Sans lit pour la nuit"), REPAS("Va chercher à manger"), MANGE("Mange"),
		FAIM("Rien à manger !"), PLACE("Sur la place"), FLANE("Se promène"), CHANTIER("Regarde le chantier"), BAVARDE("Bavarde"), MAISON("Chez soi"), FUIT("Fuit un monstre"), TRAVAILLE("Travaille"), VOYAGE("En voyage"), TAVERNE("À la taverne"), SOINS("Se remet à l'infirmerie");

		public final String titre;

		Activite(String titre) {
			this.titre = titre;
		}
	}

	private static final String[] NOMS = {"Eyra", "Torvin", "Sigrun", "Halvar", "Ylva", "Orm", "Runa", "Bjarn", "Liv", "Frode", "Astrid", "Kettil", "Solveig", "Ivar", "Tove", "Hakon",
			"Signe", "Rolf", "Inga", "Sten", "Dagny", "Egil", "Hilda", "Leif", "Gudrun", "Arne", "Siv", "Olaf", "Ragna", "Trygve", "Maren", "Vidar", "Linnea", "Asmund", "Frida",
			"Torsten", "Edda", "Gunnar", "Alva", "Birger", "Nanna", "Sverre", "Thyra", "Eskil", "Jorunn", "Knut", "Vigdis", "Ulf"};

	public int id;
	public UUID corps = UUID.randomUUID();
	public String nom = "";
	public Caractere caractere = Caractere.CURIEUX;
	/** Son peuple (vide : les Aubains) et le numero de son Apparence. */
	public String peuple = "";
	public int visage;
	/** Le numero du chantier de sa maison (0 : aucune) et de son lit dedans. */
	public int maison, lit;
	/** De 0 (affame, malheureux) a 100. */
	public float faim = 80, moral = 70;
	public float vie = 20;
	/** Jours de suite sans manger ou sans lit, et dernier jour compte. */
	public int joursFaim, joursDehors;
	public long jour = -1;
	public boolean aMange, aDormi;
	public BlockPos pos = BlockPos.ZERO;
	public Activite activite = Activite.ARRIVE;
	/** Le numero du batiment ou il travaille (0 : aucun), et ce que le joueur a demande (0 : la cite choisit, -1 : pas de metier). */
	public int poste, voulu;
	/** Ce qu'il porte pour son travail. */
	public final java.util.List<net.minecraft.item.ItemStack> sac = new java.util.ArrayList<>();
	/** Son rang (voir Economie.Rang), ce qui lui manquait ce matin (un bit par Besoin), et depuis combien de jours tout va bien (ou mal : negatif). */
	public int rang, manques, jours;
	/** Le dernier soir passe a la taverne (numero du jour). */
	public long soiree = -100;
	/** S'il part a l'aventure : sa classe, son niveau... null pour tous les autres. */
	public Aventurier aventure;
	/** S'il monte la garde, ou l'a deja fait : son niveau et sa tenue. null pour tous les autres. */
	public Garde garde;
	/** Assomme : les secondes de repos qui lui restent (0 : en forme), son lit a l'infirmerie (-1 : aucun), et s'il a deja eu un remede. */
	public int soins, litSoin = -1;
	public boolean remede;
	/** Ce qu'il fait en ce moment a son poste (pas sauvegarde). */
	public String fait = "";

	/** Un nouveau venu, avec un nom que personne ne porte encore ici. */
	static Habitant nouveau(Random r, Collection<Habitant> autres, String attendu) {
		Habitant h = new Habitant();
		h.id = 1;
		for (Habitant o : autres)
			h.id = Math.max(h.id, o.id + 1);
		int debut = r.nextInt(NOMS.length);
		for (int i = 0; i < NOMS.length * 9 && h.nom.isEmpty(); i++) {
			String n = NOMS[(debut + i) % NOMS.length] + (i < NOMS.length ? "" : " " + (i / NOMS.length + 1));
			if (autres.stream().noneMatch(o -> o.nom.equals(n)))
				h.nom = n;
		}
		if (h.nom.isEmpty())
			h.nom = "Habitant " + h.id;
		h.caractere = Caractere.values()[r.nextInt(Caractere.values().length)];
		h.visage = Apparence.tirer(r, autres, attendu);
		h.peuple = Apparence.de(h.visage).corps.peuple();
		return h;
	}

	void nourrir(float n) {
		faim = MathHelper.clamp(faim + n, 0, 100);
	}

	void humeur(float n) {
		moral = MathHelper.clamp(moral + n, 0, 100);
	}

	public CompoundNBT ecrire() {
		CompoundNBT t = new CompoundNBT();
		t.putInt("id", id);
		t.putUniqueId("corps", corps);
		t.putString("nom", nom);
		t.putString("caractere", caractere.name());
		t.putString("peuple", peuple);
		t.putInt("visage", visage);
		t.putInt("maison", maison);
		t.putInt("lit", lit);
		t.putFloat("faim", faim);
		t.putFloat("moral", moral);
		t.putFloat("vie", vie);
		t.putInt("joursFaim", joursFaim);
		t.putInt("joursDehors", joursDehors);
		t.putLong("jour", jour);
		t.putBoolean("aMange", aMange);
		t.putBoolean("aDormi", aDormi);
		t.putLong("pos", pos.toLong());
		t.putString("activite", activite.name());
		t.putInt("poste", poste);
		t.putInt("voulu", voulu);
		t.putInt("rang", rang);
		t.putInt("manques", manques);
		t.putInt("jours", jours);
		t.putLong("soiree", soiree);
		if (aventure != null)
			t.put("aventure", aventure.ecrire());
		if (garde != null)
			t.put("garde", garde.ecrire());
		if (soins > 0) {
			t.putInt("soins", soins);
			t.putInt("litSoin", litSoin);
			t.putBoolean("remede", remede);
		}
		net.minecraft.nbt.ListNBT l = new net.minecraft.nbt.ListNBT();
		for (net.minecraft.item.ItemStack s : sac)
			if (!s.isEmpty())
				l.add(s.write(new CompoundNBT()));
		if (!l.isEmpty())
			t.put("sac", l);
		return t;
	}

	public static Habitant lire(CompoundNBT t) {
		Habitant h = new Habitant();
		h.id = t.getInt("id");
		if (t.hasUniqueId("corps"))
			h.corps = t.getUniqueId("corps");
		h.nom = t.getString("nom");
		for (Caractere c : Caractere.values())
			if (c.name().equals(t.getString("caractere")))
				h.caractere = c;
		h.peuple = t.getString("peuple");
		h.visage = t.getInt("visage");
		h.maison = t.getInt("maison");
		h.lit = t.getInt("lit");
		h.faim = t.getFloat("faim");
		h.moral = t.getFloat("moral");
		h.vie = t.getFloat("vie");
		h.joursFaim = t.getInt("joursFaim");
		h.joursDehors = t.getInt("joursDehors");
		h.jour = t.getLong("jour");
		h.aMange = t.getBoolean("aMange");
		h.aDormi = t.getBoolean("aDormi");
		h.pos = BlockPos.fromLong(t.getLong("pos"));
		for (Activite a : Activite.values())
			if (a.name().equals(t.getString("activite")))
				h.activite = a;
		h.poste = t.getInt("poste");
		h.voulu = t.getInt("voulu");
		h.rang = t.getInt("rang");
		h.manques = t.getInt("manques");
		h.jours = t.getInt("jours");
		if (t.contains("soiree"))
			h.soiree = t.getLong("soiree");
		if (t.contains("aventure"))
			h.aventure = Aventurier.lire(t.getCompound("aventure"));
		if (t.contains("garde"))
			h.garde = Garde.lire(t.getCompound("garde"));
		if (t.contains("soins")) {
			h.soins = t.getInt("soins");
			h.litSoin = t.getInt("litSoin");
			h.remede = t.getBoolean("remede");
		}
		net.minecraft.nbt.ListNBT l = t.getList("sac", 10);
		for (int i = 0; i < l.size(); i++) {
			net.minecraft.item.ItemStack s = net.minecraft.item.ItemStack.read(l.getCompound(i));
			if (!s.isEmpty())
				h.sac.add(s);
		}
		return h;
	}
}
