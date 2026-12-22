package net.mcreator.lemopemod.legendes;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import javax.annotation.Nullable;
import java.util.Random;
import java.util.EnumSet;

/**
 * Le Petit Dragon Nocturne : fin, silencieux, tres rapide. Sauvage, il dort le jour et vit la nuit ; il ne sort que la nuit.
 * Son souffle est une trainee d'etoiles qui aveugle. Cavalier, touche V : Voile de nuit (invisibles tous les deux).
 * (A ne pas confondre avec DragonNocturn, la monture des vampires d'Arkhangrad.)
 */
public class DragonNuit extends DragonPattes {
	private static final RedstoneParticleData NUIT = new RedstoneParticleData(0.36F, 0.3F, 0.86F, 1.4F);

	public DragonNuit(EntityType<? extends DragonNuit> type, World world) {
		super(type, world);
	}

	public static boolean apparition(EntityType<DragonNuit> type, IServerWorld world, SpawnReason raison, BlockPos pos, Random rand) {
		return !jour(world.getWorld()) && peutApparaitre(type, world, raison, pos, rand);
	}

	private static boolean jour(World w) {
		return w.getDayTime() % 24000L < 12500L;
	}

	/** Sauvage, en plein jour, tranquille : il dort (meme calcul chez le joueur, pour l'animation). */
	private boolean dort() {
		if (isTamed() || !jour(this.world) || this.hurtTime > 0 || !this.onGround || this.isInWater())
			return false;
		if (!this.world.isRemote)
			return this.getAttackTarget() == null && this.getRevengeTarget() == null;
		double dx = this.getPosX() - this.prevPosX, dz = this.getPosZ() - this.prevPosZ;
		return !this.isAggressive() && dx * dx + dz * dz < 1.0E-4;
	}

	@Override
	@Nullable
	protected String animSpeciale() {
		return dort() ? "sit" : null;
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(2, new Goal() {
			{
				this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
			}

			@Override
			public boolean shouldExecute() {
				return dort();
			}

			@Override
			public void startExecuting() {
				getNavigator().clearPath();
			}
		});
	}

	@Override
	public String nomFamilier() {
		return "Petit Dragon Nocturne";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.PHANTOM_MEMBRANE)
			return 4;
		if (s.getItem() == Items.CHORUS_FRUIT || s.getItem() == Items.RABBIT || s.getItem() == Items.ENDER_PEARL)
			return 2;
		if (s.getItem() == Items.SWEET_BERRIES || s.getItem() == Items.COOKED_RABBIT || s.getItem() == Items.SPIDER_EYE)
			return 1;
		return 0;
	}

	@Override
	protected int confianceVoulue() {
		return 12;
	}

	@Override
	protected double hauteurSelle() {
		return 2.25;
	}

	@Override
	protected double avantSelle() {
		return -0.1;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return new Vector3d(3.7, 3.0, 0);
	}

	@Override
	public boolean isImmuneToFire() {
		return false;
	}

	@Override
	protected boolean peutVoler() {
		return true;
	}

	@Override
	protected double vitesseSol() {
		return 1.6;
	}

	/** Le plus rapide des dragons, surtout la nuit. */
	@Override
	protected double vitesseVol() {
		return jour(this.world) ? 1.5 : 1.8;
	}

	@Override
	protected double porteePouvoir() {
		return 16;
	}

	@Override
	protected double porteeJet() {
		return 22;
	}

	// ------------------------------------------------------------ trainee d'etoiles
	@Override
	protected void particulesJet(ServerWorld sw, Vector3d p, double r, double t) {
		sw.spawnParticle(NUIT, p.x, p.y, p.z, 3, r, r, r, 0.0);
		if (((int) (t * 10)) % 27 == 0)
			sw.spawnParticle(ParticleTypes.END_ROD, p.x, p.y, p.z, 2, r, r, r, 0.01);
	}

	@Override
	protected void toucheJet(LivingEntity c) {
		if (c.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 5))
			c.addPotionEffect(new EffectInstance(Effects.BLINDNESS, 80, 0));
	}

	@Override
	protected void effetBlocsJet(Vector3d b, Vector3d dir, double portee) {
		// les etoiles ne brulent rien
	}

	@Override
	protected double porteeFrappe() {
		return 7;
	}

	@Override
	protected void particulesFrappe(ServerWorld sw, Vector3d centre) {
		sw.spawnParticle(NUIT, centre.x, centre.y + 0.5, centre.z, 90, 3, 1, 3, 0.0);
		sw.spawnParticle(ParticleTypes.CLOUD, centre.x, centre.y, centre.z, 20, 3, 0.4, 3, 0.15);
	}

	@Override
	protected boolean toucheFrappe(LivingEntity c) {
		if (!c.attackEntityFrom(DamageSource.causeMobDamage(this), 8))
			return false;
		c.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 100, 0));
		return true;
	}

	@Override
	protected void particulesPluie(ServerWorld sw, Vector3d c) {
		for (int k = 0; k < 20; k++) {
			sw.spawnParticle(NUIT, c.x, c.y - k, c.z, 6, 2.5, 0.4, 2.5, 0.0);
			sw.spawnParticle(ParticleTypes.END_ROD, c.x, c.y - k, c.z, 2, 2.5, 0.4, 2.5, 0.0);
		}
	}

	@Override
	protected void touchePluie(LivingEntity e) {
		if (e.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 7))
			e.addPotionEffect(new EffectInstance(Effects.BLINDNESS, 80, 0));
	}

	@Override
	protected void haleine(ServerWorld sw, Vector3d b) {
		if (!jour(this.world))
			sw.spawnParticle(ParticleTypes.END_ROD, this.getPosXRandom(0.8), this.getPosYRandom(), this.getPosZRandom(0.8), 1, 0.2, 0.2, 0.2, 0.0);
	}

	// ------------------------------------------------------------ voile de nuit
	@Override
	protected int reposCapacite() {
		return 900;
	}

	@Override
	protected boolean lancerCapacite(PlayerEntity cavalier) {
		ServerWorld sw = (ServerWorld) this.world;
		for (LivingEntity e : new LivingEntity[]{this, cavalier})
			e.addPotionEffect(new EffectInstance(Effects.INVISIBILITY, 500, 0, false, false));
		cavalier.addPotionEffect(new EffectInstance(Effects.NIGHT_VISION, 700, 0, false, false));
		// ceux qui les poursuivaient perdent leur trace
		for (MobEntity m : sw.getEntitiesWithinAABB(MobEntity.class, this.getBoundingBox().grow(32)))
			if (m.getAttackTarget() == cavalier || m.getAttackTarget() == this)
				m.setAttackTarget(null);
		sw.spawnParticle(NUIT, this.getPosX(), this.getPosYHeight(0.6), this.getPosZ(), 160, 2.5, 1.2, 2.5, 0.0);
		this.playSound(SoundEvents.ENTITY_ILLUSIONER_MIRROR_MOVE, 2.0F, 0.7F);
		dire(cavalier, TextFormatting.DARK_PURPLE + "Voile de nuit : vous disparaissez tous les deux.");
		return true;
	}

	// ------------------------------------------------------------ sons
	@Override
	public SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_PHANTOM_AMBIENT;
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_PHANTOM_HURT;
	}

	@Override
	public SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_PHANTOM_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.8F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}

	@Override
	protected float getSoundVolume() {
		return 1.0F;
	}
}
