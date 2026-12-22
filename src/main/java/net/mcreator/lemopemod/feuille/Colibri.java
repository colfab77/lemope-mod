package net.mcreator.lemopemod.feuille;

import net.minecraft.world.World;
import net.minecraft.world.IWorldReader;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.tags.ItemTags;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;

import net.mcreator.lemopemod.rat.RatTribuEntity;

import javax.annotation.Nullable;

import java.util.EnumSet;

/**
 * Le colibri geant du Jardin des Geants : libre et paisible, il va de fleur en fleur en vol sur place. Une fleur, du sucre ou du miel
 * offert contre une plume de colibri (une fois toutes les dix minutes).
 */
public class Colibri extends RatTribuEntity {
	private static final int REPOUSSE = 20 * 60 * 10;
	private int prochainePlume;

	public Colibri(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = 6;
		this.moveController = new Vol(this);
		this.setNoGravity(true);
	}

	/** Elle vit aussi le jour (par defaut, un monstre refuse les endroits eclaires). */
	@Override
	public float getBlockPathWeight(BlockPos pos, IWorldReader world) {
		return 0;
	}

	@Override
	protected int nbVariantes() {
		return 1;
	}

	@Override
	public String nomFamilier() {
		return "Ton colibri géant";
	}

	@Override
	protected boolean agressif() {
		return false;
	}

	@Override
	public boolean memeCamp(@Nullable Entity e) {
		return e instanceof Colibri;
	}

	@Override
	public boolean func_230292_f_(PlayerEntity joueur) {
		return false;
	}

	/** Personne ne le venge : il s'enfuit. */
	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
	}

	/** Paisible : il ne se bat pas, il va de fleur en fleur. */
	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(2, new Butiner());
		this.goalSelector.addGoal(5, new LookAtGoal(this, PlayerEntity.class, 12F));
	}

	@Override
	protected boolean estEnVol() {
		return true;
	}

	@Override
	public boolean onLivingFall(float distance, float multiplier) {
		return false;
	}

	@Override
	public boolean canDespawn(double distance) {
		return !this.isNoDespawnRequired() && distance > 100 * 100;
	}

	/** Vol amorti : pas de pesanteur, pas de frottement au sol. */
	@Override
	public void travel(Vector3d mouvement) {
		if (!this.isServerWorld())
			return;
		this.move(net.minecraft.entity.MoverType.SELF, this.getMotion());
		this.setMotion(this.getMotion().scale(this.isAlive() ? 0.88 : 0.6));
		if (!this.isAlive())
			this.setMotion(this.getMotion().add(0, -0.12, 0));
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.prochainePlume > 0)
			this.prochainePlume--;
		if (!this.world.isRemote && this.isAlive() && this.ticksExisted % 20 == 0)
			this.playSound(SoundEvents.ENTITY_BEE_LOOP, 0.5F, 0.6F);
	}

	/** Il choisit un point au-dessus du sol ou des fleurs, y file, puis reste sur place un moment. Effraye, il file loin. */
	private class Butiner extends Goal {
		private int attente;

		Butiner() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean shouldExecute() {
			boolean peur = getRevengeTarget() != null && ticksExisted - getRevengeTimer() < 100;
			return !moveController.isUpdating() && (peur || --this.attente <= 0);
		}

		@Override
		public boolean shouldContinueExecuting() {
			return false;
		}

		@Override
		public void startExecuting() {
			boolean peur = getRevengeTarget() != null && ticksExisted - getRevengeTimer() < 100;
			this.attente = 30 + rand.nextInt(80);
			int portee = peur ? 20 : 10;
			for (int essai = 0; essai < 6; essai++) {
				int x = (int) getPosX() + rand.nextInt(portee * 2 + 1) - portee, z = (int) getPosZ() + rand.nextInt(portee * 2 + 1) - portee;
				BlockPos p = new BlockPos(x, getPosY(), z);
				if (!world.isBlockLoaded(p))
					continue;
				// le haut des feuillages et des fleurs geantes, ou a mi-hauteur
				int sol = world.getHeight(Heightmap.Type.MOTION_BLOCKING, x, z);
				double y = Math.min(sol + 1.5 + rand.nextInt(peur ? 10 : 4), 240);
				if (Math.abs(y - getPosY()) > 14)
					y = getPosY() + Math.signum(y - getPosY()) * 14;
				if (!world.hasNoCollisions(getBoundingBox().offset(x + 0.5 - getPosX(), y - getPosY(), z + 0.5 - getPosZ())))
					continue;
				moveController.setMoveTo(x + 0.5, y, z + 0.5, peur ? 1.8 : 1);
				return;
			}
		}
	}

	private static class Vol extends MovementController {
		private final Colibri c;
		private int duree;

		Vol(Colibri c) {
			super(c);
			this.c = c;
		}

		@Override
		public void setMoveTo(double x, double y, double z, double speed) {
			super.setMoveTo(x, y, z, speed);
			this.duree = 120;
		}

		@Override
		public void tick() {
			if (this.action != MovementController.Action.MOVE_TO)
				return;
			Vector3d v = new Vector3d(this.posX - this.c.getPosX(), this.posY - this.c.getPosY(), this.posZ - this.c.getPosZ());
			double d = v.length();
			if (d < 1 || --this.duree <= 0 || this.c.collidedHorizontally && this.duree < 60) {
				this.action = MovementController.Action.WAIT;
				return;
			}
			this.c.setMotion(this.c.getMotion().add(v.scale(Math.min(0.05 * this.speed, d * 0.02) / d)));
			if (v.x * v.x + v.z * v.z > 1) {
				float cap = (float) (net.minecraft.util.math.MathHelper.atan2(v.z, v.x) * (180D / Math.PI)) - 90F;
				this.c.rotationYaw = this.limitAngle(this.c.rotationYaw, cap, 12F);
				this.c.renderYawOffset = this.c.rotationYaw;
			}
		}
	}

	private static boolean friandise(ItemStack s) {
		return s.getItem() == Items.SUGAR || s.getItem() == Items.HONEY_BOTTLE || s.getItem().isIn(ItemTags.FLOWERS);
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		ItemStack s = joueur.getHeldItem(main);
		if (main != Hand.MAIN_HAND || !this.isAlive())
			return ActionResultType.PASS;
		if (this.world instanceof ServerWorld) {
			String texte;
			if (!friandise(s))
				texte = TextFormatting.AQUA + "Le colibri géant aime les fleurs, le sucre et le miel.";
			else if (this.prochainePlume > 0)
				texte = TextFormatting.GOLD + "Il n'a plus faim. " + TextFormatting.WHITE + "Reviens dans " + (1 + this.prochainePlume / 1200) + " min.";
			else {
				if (!joueur.abilities.isCreativeMode)
					s.shrink(1);
				this.prochainePlume = REPOUSSE;
				this.entityDropItem(new ItemStack(PeupleFeuilles.plume));
				((ServerWorld) this.world).spawnParticle(ParticleTypes.HEART, this.getPosX(), this.getPosYHeight(0.8), this.getPosZ(), 8, 0.6, 0.4, 0.6, 0.02);
				this.world.setEntityState(this, ANIM_CRI);
				this.playSound(SoundEvents.ENTITY_PARROT_AMBIENT, 1F, 1.9F);
				texte = TextFormatting.GREEN + "Le colibri géant te laisse une plume !";
			}
			joueur.sendStatusMessage(new StringTextComponent(texte), true);
		}
		return ActionResultType.func_233537_a_(this.world.isRemote);
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Plume", this.prochainePlume);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.prochainePlume = nbt.getInt("Plume");
		this.setNoGravity(true);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_PARROT_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_PARROT_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_PARROT_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 1.7F;
	}
}
