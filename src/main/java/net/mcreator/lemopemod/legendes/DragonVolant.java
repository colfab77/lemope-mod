package net.mcreator.lemopemod.legendes;

import net.minecraft.world.World;
import net.minecraft.util.Hand;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.EntityType;

/**
 * Base des creatures toujours en vol : dragon long d'Orient et phenix. Elles ne descendent au ras du sol que si leur maitre leur dit
 * de rester (pour monter dessus), ou, sauvages, si un joueur proche leur montre leur nourriture.
 */
public abstract class DragonVolant extends DragonPattes {
	private boolean appat;

	protected DragonVolant(EntityType<? extends DragonVolant> type, World world) {
		super(type, world);
	}

	@Override
	protected boolean peutVoler() {
		return true;
	}

	@Override
	protected boolean suitPente() {
		return false;
	}

	@Override
	protected boolean volPermanent() {
		return !this.appat && !(isTamed() && getMode() == RESTER && !this.isBeingRidden());
	}

	@Override
	public void livingTick() {
		if (!this.world.isRemote && this.ticksExisted % 20 == 0)
			this.appat = !isTamed() && this.getAttackTarget() == null && nourritureProche();
		super.livingTick();
	}

	private boolean nourritureProche() {
		PlayerEntity j = this.world.getClosestPlayer(this, 14);
		if (j == null)
			return false;
		for (Hand h : Hand.values()) {
			ItemStack s = j.getHeldItem(h);
			if (!s.isEmpty() && aime(s))
				return true;
		}
		return false;
	}
}
