package net.mcreator.lemopemod.egypte;

import net.minecraft.world.server.ServerBossInfo;
import net.minecraft.world.World;
import net.minecraft.world.BossInfo;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

/** Les deux maitres des morts : barre de vie, et ils ne disparaissent pas quand un combat est commence. */
abstract class EgypteBoss extends EgypteEntity {
	private final ServerBossInfo barre = new net.mcreator.lemopemod.equilibre.BarreBoss(this, BossInfo.Color.BLUE, BossInfo.Overlay.NOTCHED_10);

	EgypteBoss(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.ignoreFrustumCheck = true;
	}

	@Override
	public boolean vivant() {
		return false;
	}

	protected boolean enColere() {
		return this.getHealth() < this.getMaxHealth() / 2;
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		if (this.hasCustomName())
			this.barre.setName(this.getDisplayName());
	}

	@Override
	protected void updateAITasks() {
		super.updateAITasks();
		this.barre.setPercent(this.getHealth() / this.getMaxHealth());
	}

	@Override
	public void addTrackingPlayer(ServerPlayerEntity p) {
		super.addTrackingPlayer(p);
		this.barre.addPlayer(p);
	}

	@Override
	public void removeTrackingPlayer(ServerPlayerEntity p) {
		super.removeTrackingPlayer(p);
		this.barre.removePlayer(p);
	}

	@Override
	public boolean isNonBoss() {
		return false;
	}

	@Override
	protected boolean canBeRidden(Entity e) {
		return false;
	}

	/** Il ne disparait qu'intact et tres loin des joueurs. */
	@Override
	public boolean canDespawn(double distance) {
		return distance > 144 * 144 && this.getHealth() >= this.getMaxHealth();
	}
}
