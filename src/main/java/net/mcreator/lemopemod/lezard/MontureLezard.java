package net.mcreator.lemopemod.lezard;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.grenouille.PeupleGrenouille;
import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.rat.MontureTribu;

import javax.annotation.Nullable;

/**
 * Les montures du peuple des lezards. Trois modeles chacune : nue, sellee, harnais de guerre (le coffre du joueur).
 * Sauvage et sellee, elle appartient au peuple : on ne peut l'apprivoiser que lorsqu'aucun d'eux n'est plus autour.
 */
public abstract class MontureLezard extends MontureTribu {
	public static final int NB_ROBES = 4;
	/** Un joueur assis a le bassin a cette hauteur au-dessus de son point d'attache. */
	public static final double ASSISE = 0.30D;

	protected MontureLezard(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = 10;
	}

	@Override
	protected int nbVariantes() {
		return NB_ROBES;
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
		setVariante(this.rand.nextInt(NB_ROBES));
		return r;
	}

	@Override
	public boolean canDespawn(double distance) {
		return sauvage() && !this.isBeingRidden() && distance > 96 * 96;
	}

	@Override
	public boolean memeCamp(@Nullable Entity e) {
		if (sauvage() && e instanceof HydreMarais)
			return true;
		if (HommeLezard.duMarais(e))
			return HommeLezard.allies(this, (RatTribuEntity) e);
		if (e instanceof RatTribuEntity && sauvage())
			return false;
		return super.memeCamp(e);
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		boolean ok = super.attackEntityFrom(source, amount);
		if (ok)
			HommeLezard.riposter(this, source);
		return ok;
	}

	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		HommeLezard.appelerLePeuple(this, agresseur, 24);
	}

	@Override
	protected boolean coureur() {
		return true;
	}

	protected String nomPeuple() {
		return "des lézards";
	}

	/** Hauteur de l'assise du modele, en blocs (outils/lezards : SIEGE). */
	protected abstract double assise();

	/** L'assise est un peu en arriere du centre de l'entite. */
	protected abstract double recul();

	@Override
	protected double siege() {
		return assise() - ASSISE;
	}

	@Override
	public void updatePassenger(Entity passager) {
		if (!this.isPassenger(passager))
			return;
		float r = this.renderYawOffset * ((float) Math.PI / 180F);
		passager.setPosition(this.getPosX() + MathHelper.sin(r) * recul(), this.getPosY() + this.getMountedYOffset() + passager.getYOffset(),
				this.getPosZ() - MathHelper.cos(r) * recul());
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		if (sauvage() && aSelle() && !this.world.getEntitiesWithinAABB(HommeLezard.class, this.getBoundingBox().grow(24, 8, 24),
				l -> l.isAlive() && l.sauvage() && l instanceof PeupleGrenouille == this instanceof PeupleGrenouille).isEmpty()) {
			if (!this.world.isRemote)
				joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Cette monture appartient au peuple " + nomPeuple() + ". " + TextFormatting.WHITE
						+ "Tant que l'un d'eux est près d'elle, elle ne te suivra pas."), true);
			return ActionResultType.func_233537_a_(this.world.isRemote);
		}
		// ma monture portee par un de mes hommes-lezards : il me cede la place
		if (!sauvage() && isOwner(joueur) && this.getControllingPassenger() instanceof HommeLezard && !this.world.isRemote)
			this.getControllingPassenger().stopRiding();
		return super.func_230254_b_(joueur, main);
	}

	// ================================================================== lezard de guerre
	/**
	 * Le lezard a collerette des fennecs, achete par le peuple des lezards qui l'elevent plus grand et le harnachent
	 * a leur facon. Il n'existe pas a l'etat sauvage : il arrive toujours avec son cavalier.
	 */
	public static class LezardDeGuerre extends MontureLezard {
		public LezardDeGuerre(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected String nomEspece() {
			return "lézard de guerre";
		}

		@Override
		public String nomFamilier() {
			return "Ton lézard de guerre";
		}

		@Override
		protected String conseilApprivoise() {
			return "Selle pour le monter, puis un coffre : harnais de guerre et sacoches. Sprint = course, Espace = grand bond.";
		}

		@Override
		protected double assise() {
			return 1.28D;
		}

		@Override
		protected double recul() {
			return 0.16D;
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return SoundEvents.ENTITY_TURTLE_AMBIENT_LAND;
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource ds) {
			return SoundEvents.ENTITY_TURTLE_HURT;
		}

		@Override
		protected SoundEvent getDeathSound() {
			return SoundEvents.ENTITY_TURTLE_DEATH;
		}
	}

	// ================================================================== crapaud-tonnerre
	/** Crapaud cornu geant des lacs. Quand il retombe d'un grand bond, l'onde de choc frappe les ennemis autour. */
	public static class CrapaudTonnerre extends MontureLezard {
		public CrapaudTonnerre(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.experienceValue = 14;
		}

		@Override
		protected String nomEspece() {
			return "crapaud-tonnerre";
		}

		@Override
		public String nomFamilier() {
			return "Ton crapaud-tonnerre";
		}

		@Override
		protected String conseilApprivoise() {
			return "Selle pour le monter, puis un coffre : harnais de guerre. Sprint puis Espace : il retombe comme la foudre.";
		}

		@Override
		protected double assise() {
			return 1.6D;
		}

		@Override
		protected double recul() {
			return 0.34D;
		}

		@Override
		public boolean canBreatheUnderwater() {
			return true;
		}

		@Override
		public boolean onLivingFall(float distance, float multiplier) {
			if (!this.world.isRemote && distance > 1.6F && this.isAlive())
				tonnerre(Math.min(10F, 3F + distance));
			return super.onLivingFall(distance, multiplier);
		}

		private void tonnerre(float degats) {
			if (this.world instanceof ServerWorld) {
				ServerWorld sw = (ServerWorld) this.world;
				for (int i = 0; i < 24; i++) {
					double a = Math.PI * 2 * i / 24;
					sw.spawnParticle(ParticleTypes.CLOUD, this.getPosX() + Math.cos(a) * 1.8, this.getPosY() + 0.2, this.getPosZ() + Math.sin(a) * 1.8, 0, Math.cos(a),
							0.05, Math.sin(a), 0.45);
				}
			}
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.NEUTRAL, 0.8F, 0.7F);
			for (LivingEntity l : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(3.5, 1, 3.5),
					l -> l != this && !this.isPassenger(l) && !memeCamp(l) && (l == getAttackTarget() || l instanceof IMob && !(sauvage() && l instanceof RatTribuEntity))))
				if (l.attackEntityFrom(DamageSource.causeMobDamage(this), degats)) {
					Vector3d d = l.getPositionVec().subtract(this.getPositionVec()).normalize();
					l.setMotion(d.x * 0.8, 0.45, d.z * 0.8);
					l.velocityChanged = true;
				}
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return SoundEvents.ENTITY_STRIDER_AMBIENT;
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource ds) {
			return SoundEvents.ENTITY_STRIDER_HURT;
		}

		@Override
		protected SoundEvent getDeathSound() {
			return SoundEvents.ENTITY_STRIDER_DEATH;
		}
	}
}
