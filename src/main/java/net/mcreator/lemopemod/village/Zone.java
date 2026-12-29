package net.mcreator.lemopemod.village;

import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.CompoundNBT;

/** Un terrain trace par le joueur dans la vue du dessus : un champ pour le fermier, ou un enclos pour l'eleveur. */
public class Zone {
	public enum Sorte {
		CHAMP("Champ", Batiment.FERMIER), ENCLOS("Enclos", Batiment.ELEVEUR);

		public final String titre;
		/** Le batiment sans lequel personne ne s'en occuperait. */
		public final Batiment bat;

		Sorte(String titre, Batiment bat) {
			this.titre = titre;
			this.bat = bat;
		}
	}

	/** Plus petit et plus grand cote, et nombre de terrains de chaque sorte dans une cite. */
	public static final int MIN = 4, NOMBRE = 8;

	public int id;
	public Sorte sorte = Sorte.CHAMP;
	public int x0, z0, x1, z1;
	/** Hauteur du sol (le bloc sur lequel on marche) au milieu du terrain. */
	public int y;
	/** Champ : l'identifiant de la graine a semer (vide : ce que le fermier trouve). Enclos : l'animal, voir Betail. */
	public String choix = "";

	/** Le plus grand cote permis, selon le niveau du batiment. */
	public static int max(int niveau) {
		return niveau >= 2 ? 9 + 3 * niveau : 9;
	}

	public boolean couvre(int x, int z) {
		return x >= x0 && x <= x1 && z >= z0 && z <= z1;
	}

	/** Dedans, sans la cloture. */
	public boolean dedans(BlockPos p) {
		return p.getX() > x0 && p.getX() < x1 && p.getZ() > z0 && p.getZ() < z1 && Math.abs(p.getY() - y) < 6;
	}

	public BlockPos milieu() {
		return new BlockPos((x0 + x1) / 2, y + 1, (z0 + z1) / 2);
	}

	public boolean touche(int ax, int az, int bx, int bz) {
		return ax <= x1 && bx >= x0 && az <= z1 && bz >= z0;
	}

	public boolean touche(Chantier c) {
		return touche(c.coin.getX(), c.coin.getZ(), c.coin.getX() + c.largeur() - 1, c.coin.getZ() + c.profondeur() - 1);
	}

	public CompoundNBT ecrire() {
		CompoundNBT t = new CompoundNBT();
		t.putInt("id", id);
		t.putString("sorte", sorte.name());
		t.putIntArray("bords", new int[]{x0, z0, x1, z1, y});
		t.putString("choix", choix);
		return t;
	}

	public static Zone lire(CompoundNBT t) {
		int[] b = t.getIntArray("bords");
		if (b.length != 5)
			return null;
		Zone z = new Zone();
		z.id = t.getInt("id");
		z.sorte = t.getString("sorte").equals("ENCLOS") ? Sorte.ENCLOS : Sorte.CHAMP;
		z.x0 = b[0];
		z.z0 = b[1];
		z.x1 = b[2];
		z.z1 = b[3];
		z.y = b[4];
		z.choix = t.getString("choix");
		return z;
	}
}
