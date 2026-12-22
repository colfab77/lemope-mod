package net.mcreator.lemopemod.egypte;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;

/** Les vivants d'Egypte : le garde naja (khepesh, bouclier, morsure) et la pretresse du soleil (feu et benediction). */
public abstract class HommeSerpent extends EgypteEntity {
	protected HommeSerpent(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
	}

	@Override
	public boolean vivant() {
		return true;
	}

	@Override
	protected int dureeMort() {
		return 31;
	}

	public static class Garde extends HommeSerpent {
		private static final Geste[] GESTES = {new Geste("coup", 16), new Geste("morsure", 20)};
		private int reposMorsure = 60;

		public Garde(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.experienceValue = 12;
		}

		@Override
		protected Geste geste(int n) {
			return GESTES[n - 1];
		}

		@Override
		protected float bouclier() {
			return 0.6F;
		}

		@Override
		protected int choisir(LivingEntity c, double d) {
			if (d < 1.8 && this.reposMorsure <= 0)
				return 2;
			return d < 2.2 ? 1 : 0;
		}

		@Override
		public void livingTick() {
			super.livingTick();
			if (this.reposMorsure > 0)
				this.reposMorsure--;
		}

		@Override
		protected void debut(int g) {
			if (g == 2) {
				this.reposMorsure = 130;
				this.playSound(SoundEvents.ENTITY_CAT_HISS, 1.3F, 0.7F);
			}
		}

		@Override
		protected void agir(ServerWorld sw, int g, int t) {
			if (g == 1 && t == 8)
				faucher(2.8, 0.2, force());
			if (g == 2 && t == 10) {
				this.playSound(SoundEvents.ENTITY_EVOKER_FANGS_ATTACK, 1.1F, 0.9F);
				for (LivingEntity c : faucher(2.6, 0.7, force() * 0.7F))
					c.addPotionEffect(new EffectInstance(Effects.POISON, 120, 1));
			}
		}
	}

	/** Elle reste a distance, brule de loin, et soigne les siens. */
	public static class Pretresse extends HommeSerpent {
		private static final Geste[] GESTES = {new Geste("sort", 30), new Geste("soin", 40)};
		private int reposSoin = 40;

		public Pretresse(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.experienceValue = 18;
		}

		@Override
		protected Geste geste(int n) {
			return GESTES[n - 1];
		}

		@Override
		protected double garde() {
			return 12;
		}

		@Override
		protected int reposApres(int g) {
			return 24;
		}

		private boolean blesseAutour() {
			for (EgypteEntity a : this.world.getEntitiesWithinAABB(EgypteEntity.class, this.getBoundingBox().grow(12, 5, 12)))
				if (camp(a) == 1 && a.isAlive() && a.getHealth() < a.getMaxHealth() * 0.7F)
					return true;
			return false;
		}

		@Override
		protected int choisir(LivingEntity c, double d) {
			if (this.reposSoin <= 0 && blesseAutour())
				return 2;
			return d < 18 && this.canEntityBeSeen(c) ? 1 : 0;
		}

		@Override
		public void livingTick() {
			super.livingTick();
			if (this.reposSoin > 0)
				this.reposSoin--;
		}

		@Override
		protected void debut(int g) {
			if (g == 2)
				this.reposSoin = 240;
			this.playSound(g == 2 ? SoundEvents.BLOCK_BEACON_ACTIVATE : SoundEvents.ITEM_FIRECHARGE_USE, 1.2F, 1.2F);
		}

		@Override
		protected void agir(ServerWorld sw, int g, int t) {
			LivingEntity c = this.getAttackTarget();
			if (g == 1 && t == 15 && c != null) {
				Vector3d main = point(1.1, 0.7, 2.2);
				tirer(main, c, 1.0, force(), 0.04);
				this.playSound(SoundEvents.ENTITY_BLAZE_SHOOT, 1.2F, 1.1F);
			}
			if (g == 2) {
				anneau(sw, ParticleTypes.FLAME, Math.min(10, t * 0.5), 24, 0.2);
				if (t == 20) {
					this.playSound(SoundEvents.BLOCK_BELL_USE, 1.4F, 1.4F);
					for (EgypteEntity a : sw.getEntitiesWithinAABB(EgypteEntity.class, this.getBoundingBox().grow(12, 5, 12)))
						if (camp(a) == 1 && a.isAlive()) {
							a.heal(12);
							a.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 100, 0));
							sw.spawnParticle(ParticleTypes.HAPPY_VILLAGER, a.getPosX(), a.getPosYHeight(0.6), a.getPosZ(), 12, 0.5, 0.8, 0.5, 0);
						}
				}
			}
		}
	}
}
