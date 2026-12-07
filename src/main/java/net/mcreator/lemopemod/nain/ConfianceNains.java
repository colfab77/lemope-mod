package net.mcreator.lemopemod.nain;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;

/**
 * Confiance du clan des nains envers un joueur, de 0 a 100 %. Gardee a la mort.
 * +1 par echange de mithril, -10 par nain tue. Plus tard : quetes, cadeaux (biere), sorts de terre et haut fourneau a 100 %.
 */
public final class ConfianceNains {
	private static final String CLE = "lemope_confiance_nains";

	private ConfianceNains() {
	}

	private static CompoundNBT persiste(PlayerEntity p) {
		CompoundNBT d = p.getPersistentData().getCompound(PlayerEntity.PERSISTED_NBT_TAG);
		p.getPersistentData().put(PlayerEntity.PERSISTED_NBT_TAG, d);
		return d;
	}

	public static int get(PlayerEntity p) {
		return persiste(p).getInt(CLE);
	}

	/** Ajoute (ou retire) de la confiance, bornee a 0..100. Renvoie la nouvelle valeur. */
	public static int ajouter(PlayerEntity p, int points) {
		int v = Math.max(0, Math.min(100, get(p) + points));
		persiste(p).putInt(CLE, v);
		return v;
	}

	/** Taxe du nain sur le mithril : 30 % sans confiance, 10 % a 100 %. */
	public static float taux(int confiance) {
		return 0.30F - 0.20F * confiance / 100F;
	}

	/** Le joueur peut-il fondre le mithril lui-meme (haut fourneau, a venir) ? */
	public static boolean confianceTotale(PlayerEntity p) {
		return get(p) >= 100;
	}
}
