package net.mcreator.lemopemod.egypte;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.block.Blocks;

/** Les morts d'Egypte a pied : le soldat momie, et le gardien du tombeau qui porte son sarcophage en bouclier. */
public abstract class Momie extends EgypteEntity {
	protected Momie(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
	}

	@Override
	public boolean vivant() {
		return false;
	}

	static void sable(ServerWorld sw, Vector3d p, int n, double large) {
		sw.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, Blocks.SAND.getDefaultState()), p.x, p.y + 0.2, p.z, n, large, 0.2, large, 0.12);
	}

	public static class Soldat extends Momie {
		private static final Geste[] GESTES = {new Geste("coup", 16), new Geste("lever", 30)};
		/** Leve par un hierophante : il ne laisse pas de butin. */
		private boolean invoque;

		public Soldat(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.experienceValue = 7;
		}

		@Override
		protected Geste geste(int n) {
			return GESTES[n - 1];
		}

		void sortirDuSable() {
			this.invoque = true;
			this.experienceValue = 1;
			lancer(2);
		}

		@Override
		protected float bouclier() {
			return 0.3F;
		}

		@Override
		protected int choisir(LivingEntity c, double d) {
			return d < 1.7 ? 1 : 0;
		}

		@Override
		protected void agir(ServerWorld sw, int g, int t) {
			if (g == 1 && t == 8)
				faucher(2.2, 0.3, force());
			if (g == 2 && t < 24)
				sable(sw, this.getPositionVec(), 6, 0.4);
		}

		@Override
		protected void dropLoot(DamageSource source, boolean parJoueur) {
			if (!this.invoque)
				super.dropLoot(source, parJoueur);
		}

		@Override
		public void writeAdditional(CompoundNBT nbt) {
			super.writeAdditional(nbt);
			nbt.putBoolean("Invoque", this.invoque);
		}

		@Override
		public void readAdditional(CompoundNBT nbt) {
			super.readAdditional(nbt);
			this.invoque = nbt.getBoolean("Invoque");
		}
	}

	public static class Gardien extends Momie {
		private static final Geste[] GESTES = {new Geste("coup", 24), new Geste("choc", 36)};
		private int reposChoc = 60;

		public Gardien(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.experienceValue = 25;
		}

		@Override
		protected Geste geste(int n) {
			return GESTES[n - 1];
		}

		/** Le couvercle du sarcophage arrete presque tout : il faut le contourner ou frapper pendant ses attaques. */
		@Override
		protected float bouclier() {
			return 0.8F;
		}

		@Override
		protected int reposApres(int g) {
			return 22;
		}

		@Override
		protected float suivi(int g, int t) {
			return t < 10 ? 8 : 1;
		}

		@Override
		protected int choisir(LivingEntity c, double d) {
			if (this.reposChoc <= 0 && d < 3.5)
				return 2;
			return d < 2.6 ? 1 : 0;
		}

		@Override
		public void livingTick() {
			super.livingTick();
			if (this.reposChoc > 0)
				this.reposChoc--;
		}

		@Override
		protected void debut(int g) {
			if (g == 2)
				this.reposChoc = 160;
			this.playSound(SoundEvents.ENTITY_IRON_GOLEM_ATTACK, 1.2F, 0.5F);
		}

		@Override
		protected void agir(ServerWorld sw, int g, int t) {
			if (g == 1 && t == 13)
				for (LivingEntity c : faucher(3.4, 0.2, force()))
					repousser(c, 0.6, 0.25);
			if (g == 2 && t == 20) {
				this.playSound(SoundEvents.ENTITY_GENERIC_EXPLODE, 1F, 0.7F);
				sable(sw, point(1.8, 0.6, 0), 50, 1.6);
				anneau(sw, ParticleTypes.SOUL_FIRE_FLAME, 3.5, 30, 0.2);
				for (LivingEntity c : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(5, 1, 5)))
					if (vise(c) && ecart(c) < 4.5 && c.isOnGround() && c.attackEntityFrom(DamageSource.causeMobDamage(this), force() * 0.8F)) {
						repousser(c, 0.9, 0.6);
						c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60, 1));
					}
			}
		}
	}
}
