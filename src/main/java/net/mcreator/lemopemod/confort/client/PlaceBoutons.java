package net.mcreator.lemopemod.confort.client;

import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import java.util.Properties;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.Writer;
import java.io.Reader;

/**
 * La place des petits boutons ajoutes aux coffres et a l'inventaire, reglee dans {@link EcranBoutons} (touche H, puis « Boutons des coffres »).
 * On garde un decalage en pixels par rapport a la place d'origine : il vaut pour toutes les tailles de coffre.
 */
@OnlyIn(Dist.CLIENT)
public enum PlaceBoutons {
	CHERCHER("chercher", "Recherche", 67, 12, true),
	/** Range le contenu du coffre : en haut, a droite de la recherche. */
	COFFRE("coffre", "Trier le coffre", 9, 9, true),
	/** Range l'inventaire du joueur, dans la fenetre d'un coffre. */
	SAC("sac", "Trier ton inventaire", 9, 9, true),
	/** Le meme, dans l'ecran d'inventaire. */
	INVENTAIRE("inventaire", "Trier ton inventaire", 9, 9, false);

	private static boolean charge;

	final String id, nom;
	final int w, h;
	/** Vrai : dans la fenetre des coffres ; faux : dans l'inventaire de survie. */
	final boolean dansCoffre;
	int dx, dy;
	boolean cache;

	PlaceBoutons(String id, String nom, int w, int h, boolean dansCoffre) {
		this.id = id;
		this.nom = nom;
		this.w = w;
		this.h = h;
		this.dansCoffre = dansCoffre;
	}

	/**
	 * La place d'origine, dans la fenetre. bord et premier : fin a droite et haut des cases du coffre ; droite et haut : les memes pour
	 * l'inventaire du joueur.
	 */
	int[] origine(int bord, int premier, int droite, int haut) {
		switch (this) {
			case CHERCHER :
				return new int[]{bord - 80, premier - 13};
			case COFFRE :
				return new int[]{bord - 9, premier - 11};
			default :
				return new int[]{droite - 9, haut - 11};
		}
	}

	/** La place choisie, toujours dans le cadre : un clic hors de la fenetre jetterait l'objet tenu. */
	int[] place(int[] origine, int largeur, int hauteur) {
		charger();
		return new int[]{Math.max(0, Math.min(largeur - w, origine[0] + dx)), Math.max(0, Math.min(hauteur - h, origine[1] + dy))};
	}

	boolean visible() {
		charger();
		return !cache;
	}

	void remettre() {
		dx = dy = 0;
		cache = false;
	}

	private static Path fichier() {
		return FMLPaths.CONFIGDIR.get().resolve("lemopemodv2-boutons.properties");
	}

	private static void charger() {
		if (charge)
			return;
		charge = true;
		if (!Files.exists(fichier()))
			return;
		Properties p = new Properties();
		try (Reader r = Files.newBufferedReader(fichier())) {
			p.load(r);
		} catch (Exception ex) {
			return;
		}
		for (PlaceBoutons b : values()) {
			b.dx = lire(p, b.id + ".x");
			b.dy = lire(p, b.id + ".y");
			b.cache = "true".equals(p.getProperty(b.id + ".cache"));
		}
	}

	private static int lire(Properties p, String cle) {
		try {
			return Math.max(-2000, Math.min(2000, Integer.parseInt(p.getProperty(cle, "0"))));
		} catch (NumberFormatException ex) {
			return 0;
		}
	}

	static void sauver() {
		Properties p = new Properties();
		for (PlaceBoutons b : values()) {
			p.setProperty(b.id + ".x", Integer.toString(b.dx));
			p.setProperty(b.id + ".y", Integer.toString(b.dy));
			p.setProperty(b.id + ".cache", Boolean.toString(b.cache));
		}
		try (Writer w = Files.newBufferedWriter(fichier())) {
			p.store(w, "Lemope : boutons des coffres et de l'inventaire (se regle en jeu, touche H)");
		} catch (Exception ex) {
			// tant pis : les places restent pour cette partie
		}
	}
}
