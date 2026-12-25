package net.mcreator.lemopemod.tortue;

import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.particles.ParticleTypes;

import net.mcreator.lemopemod.gui.TortueCommerce;
import net.mcreator.lemopemod.entity.MoutonVerdoyantEntity;
import net.mcreator.lemopemod.entity.TortuepethabileEntity;

/**
 * Une villageoise tortue qui a un metier (jardiniere, chamane, bergere). Clic droit : sa boutique ; accroupi : ses quetes.
 * Elle travaille aussi toute seule : fleurs plantees, blesses soignes, troupeau qui grandit plus vite.
 */
public class TortueMetier extends TortuepethabileEntity.CustomEntity {
	@SuppressWarnings("unchecked")
	public TortueMetier(EntityType<? extends TortueMetier> type, World world) {
		super((EntityType<TortuepethabileEntity.CustomEntity>) (EntityType<?>) type, world);
		enablePersistence();
	}

	@Override
	public boolean canDespawn(double distance) {
		return false;
	}

	private int boutique() {
		return getType() == TortuesMetier.JARDINIERE ? TortueCommerce.JARDINIERE : getType() == TortuesMetier.CHAMANE ? TortueCommerce.CHAMANE : TortueCommerce.BERGERE;
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		TortueCommerce.interagir(this, joueur, main, boutique());
		return ActionResultType.func_233537_a_(this.world.isRemote);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (world.isRemote || (ticksExisted + getEntityId()) % 100 != 0 || getAttackTarget() != null || isAIDisabled())
			return;
		int boutique = boutique();
		if (boutique == TortueCommerce.JARDINIERE) {
			if (rand.nextInt(24) == 0) // une fleur toutes les 2 minutes environ
				FleursSanctuaire.jardiner(world, getPosition());
		} else if (boutique == TortueCommerce.CHAMANE) {
			for (LivingEntity e : world.getEntitiesWithinAABB(LivingEntity.class, getBoundingBox().grow(8, 4, 8)))
				if (e.getHealth() < e.getMaxHealth() && (e.getRevengeTarget() == null || e.ticksExisted - e.getRevengeTimer() > 100)
						&& (e instanceof PlayerEntity ? !ComportementTortue.enColereContre(this, (PlayerEntity) e) : ComportementTortue.estTortue(e))) {
					e.heal(1F);
					((ServerWorld) world).spawnParticle(ParticleTypes.HEART, e.getPosX(), e.getPosY() + e.getHeight() + 0.3, e.getPosZ(), 1, 0.2, 0.1, 0.2, 0);
				}
		} else
			for (MoutonVerdoyantEntity.CustomEntity m : world.getEntitiesWithinAABB(MoutonVerdoyantEntity.CustomEntity.class, getBoundingBox().grow(12, 4, 12)))
				if (m.getGrowingAge() < 0)
					m.setGrowingAge(Math.min(0, m.getGrowingAge() + 100));
				else if (m.getGrowingAge() > 0)
					m.setGrowingAge(Math.max(0, m.getGrowingAge() - 100));
	}
}
