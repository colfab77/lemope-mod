package net.mcreator.lemopemod.village;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.item.Items;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import net.mcreator.lemopemod.guilde.Territoires;

import java.util.function.ToDoubleFunction;
import java.util.List;

/** Entre deux missions : prend le meilleur equipement du coffre de la guilde, et s'entraine sur les cibles. */
class TravailAventurier extends Travail {
	private BlockPos cible;
	private int coups;
	private final Combat combat = new Combat(this);

	TravailAventurier(HabitantEntity e, Habitant h, Territoires.Cite c, Chantier ch) {
		super(e, h, c, ch);
		if (e.getAttribute(Attributes.MAX_HEALTH) != null && h.aventure != null)
			e.getAttribute(Attributes.MAX_HEALTH).setBaseValue(24 + 2 * h.aventure.niveau + h.aventure.stat(3));
	}

	@Override
	boolean auTravail(long heure, boolean nuit) {
		return h.aventure != null && h.aventure.repos <= w.getGameTime() && (c.registre.guerre() || super.auTravail(heure, nuit));
	}

	/** Pendant un raid, il se bat au lieu de s'entrainer. */
	@Override
	void tic() {
		if (!c.registre.guerre() || h.aventure == null) {
			super.tic();
			return;
		}
		tenir();
		Aventurier a = h.aventure;
		combat.tic(Combat.art(a), 2 + Aventurier.degats(a.arme, a.classe) * 0.5F + a.stat(a.classe.principale) * 0.35F);
	}

	private void tenir() {
		ItemStack voulu = enMain(h.aventure);
		if (!ItemStack.areItemStacksEqual(e.getHeldItemMainhand(), voulu))
			e.setHeldItem(net.minecraft.util.Hand.MAIN_HAND, voulu);
		if (!ItemStack.areItemStacksEqual(e.getItemStackFromSlot(net.minecraft.inventory.EquipmentSlotType.CHEST), h.aventure.armure))
			e.setItemStackToSlot(net.minecraft.inventory.EquipmentSlotType.CHEST, h.aventure.armure.copy());
	}

	/** Ce qu'il tient quand il n'a rien trouve de mieux. */
	static Item outil(Aventurier.Classe c) {
		switch (c) {
			case ARCHER :
				return Items.BOW;
			case MAGE :
			case SOIGNEUR :
				return Items.STICK;
			default :
				return Items.WOODEN_SWORD;
		}
	}

	static ItemStack enMain(Aventurier a) {
		return a.arme.isEmpty() ? new ItemStack(outil(a.classe)) : a.arme.copy();
	}

	private double note(ToDoubleFunction<ItemStack> f, double la) {
		double n = la;
		for (net.minecraftforge.items.IItemHandler k : Metiers.stocks(w, ch))
			for (int i = 0; i < k.getSlots(); i++)
				n = Math.max(n, f.applyAsDouble(k.getStackInSlot(i)));
		return n;
	}

	/** Echange ce qu'il porte contre mieux. */
	private ItemStack changer(ToDoubleFunction<ItemStack> f, double note, ItemStack vieux) {
		List<ItemStack> l = Metiers.prendre(w, ch, s -> f.applyAsDouble(s) >= note - 0.01, 1);
		if (l.isEmpty())
			return vieux;
		if (!vieux.isEmpty()) {
			ItemStack reste = Metiers.ranger(w, ch, vieux.copy());
			if (!reste.isEmpty())
				net.minecraft.block.Block.spawnAsEntity(w, ch.devant(), reste);
		}
		w.playSound(null, e.getPosition(), SoundEvents.ITEM_ARMOR_EQUIP_IRON, SoundCategory.NEUTRAL, 0.7F, 1);
		e.dire("Voilà qui est mieux !", 60);
		return l.get(0);
	}

	@Override
	void pas() {
		Aventurier a = h.aventure;
		tenir();
		double arme = note(s -> Aventurier.degats(s, a.classe), Aventurier.degats(a.arme, a.classe)), armure = note(Aventurier::protection, Aventurier.protection(a.armure));
		if (arme > Aventurier.degats(a.arme, a.classe) + 0.1 || armure > Aventurier.protection(a.armure) + 0.1) {
			BlockPos p = Metiers.coffre(w, ch, e.getPosition());
			if (p != null) {
				fait("Choisit son équipement");
				if (!aller(p, 2.8))
					return;
				regarder(p);
				if (arme > Aventurier.degats(a.arme, a.classe) + 0.1)
					a.arme = changer(s -> Aventurier.degats(s, a.classe), arme, a.arme);
				if (armure > Aventurier.protection(a.armure) + 0.1)
					a.armure = changer(Aventurier::protection, armure, a.armure);
				agir(20);
				return;
			}
		}
		fait("S'entraîne");
		if (cible == null) {
			cible = Aventures.place(w, ch, true, r);
			coups = 0;
		}
		if (!aller(cible, 1.6))
			return;
		for (net.minecraft.util.Direction d : net.minecraft.util.Direction.Plane.HORIZONTAL)
			if (w.getBlockState(cible.offset(d).up()).getBlock() instanceof net.minecraft.block.TargetBlock)
				regarder(cible.offset(d).up());
		w.playSound(null, e.getPosition(), a.classe == Aventurier.Classe.ARCHER ? SoundEvents.ENTITY_ARROW_SHOOT : SoundEvents.ENTITY_PLAYER_ATTACK_WEAK, SoundCategory.NEUTRAL, 0.4F, 1);
		agir(15);
		attendre(30);
		if (++coups >= 12) {
			cible = null;
			if (a.niveau < 3) // au-dela, seules les missions apprennent encore
				a.apprendre(r, 1);
			repos = e.ticksExisted + 900 + r.nextInt(900);
		}
	}

	@Override
	void abandonner(BlockPos p) {
		cible = null;
		super.abandonner(p);
	}
}
