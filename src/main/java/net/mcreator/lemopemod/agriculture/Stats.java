package net.mcreator.lemopemod.agriculture;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;

import java.util.Random;

/**
 * Les trois qualites d'une graine, de 1 a 10 (comme Agricraft) :
 *  - Vigueur : la plante pousse plus vite ;
 *  - Recolte : elle donne plus a chaque recolte ;
 *  - Resistance : ses qualites se transmettent mieux quand on la croise.
 */
public final class Stats {
	public static final int MAX = 10;
	public final int vigueur, recolte, resistance;

	public Stats(int vigueur, int recolte, int resistance) {
		this.vigueur = borne(vigueur);
		this.recolte = borne(recolte);
		this.resistance = borne(resistance);
	}

	public static final Stats SAUVAGE = new Stats(1, 1, 1);

	private static int borne(int v) {
		return Math.max(1, Math.min(MAX, v));
	}

	public CompoundNBT ecrire(CompoundNBT n) {
		n.putInt("vigueur", vigueur);
		n.putInt("recolte", recolte);
		n.putInt("resistance", resistance);
		return n;
	}

	public static Stats lire(CompoundNBT n) {
		if (n == null || !n.contains("vigueur"))
			return SAUVAGE;
		return new Stats(n.getInt("vigueur"), n.getInt("recolte"), n.getInt("resistance"));
	}

	public static Stats de(ItemStack graine) {
		return graine.hasTag() ? lire(graine.getTag().getCompound("qualites")) : SAUVAGE;
	}

	public ItemStack sur(ItemStack graine) {
		if (vigueur > 1 || recolte > 1 || resistance > 1)
			ecrire(graine.getOrCreateChildTag("qualites"));
		return graine;
	}

	public int total() {
		return vigueur + recolte + resistance;
	}

	/** L'enfant d'un croisement : la moyenne des parents, avec une chance de gagner (ou perdre) un point par qualite. */
	public static Stats croiser(Stats a, Stats b, Random r) {
		float res = (a.resistance + b.resistance) / 2f;
		return new Stats(fils(a.vigueur, b.vigueur, res, r), fils(a.recolte, b.recolte, res, r), fils(a.resistance, b.resistance, res, r));
	}

	private static int fils(int a, int b, float res, Random r) {
		int v = r.nextFloat() < 0.3f + res * 0.05f ? Math.max(a, b) : (a + b + 1) / 2;
		if (r.nextFloat() < 0.35f)
			v++;
		else if (r.nextFloat() < 0.25f - res * 0.02f)
			v--;
		return v;
	}

	@Override
	public String toString() {
		return "Vigueur " + vigueur + ", Récolte " + recolte + ", Résistance " + resistance;
	}
}
