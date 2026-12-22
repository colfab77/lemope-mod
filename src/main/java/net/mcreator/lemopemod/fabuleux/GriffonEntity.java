package net.mcreator.lemopemod.fabuleux;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;

import net.mcreator.lemopemod.legendes.DragonLegendaire;

import javax.annotation.Nullable;

import java.util.Random;

/**
 * Le griffon : une monture volante. Il s'apprivoise, se selle et s'ordonne exactement comme les dragons legendaires, avec ses propres
 * attaques : coup de bec au sol, serres en vol, cri qui repousse et affaiblit (clic droit ou R), bourrasque d'ailes (V).
 */
public class GriffonEntity extends DragonLegendaire {
	private static final int CRI = 1, SERRES = 2, BATTEMENT = 4;
	private int criDans, bourrasqueRepos;

	public GriffonEntity(EntityType<? extends GriffonEntity> type, World world) {
		super(type, world);
		this.stepHeight = 1.2F;
		this.experienceValue = 25;
	}

	@Override
	public String nomFamilier() {
		return "Griffon";
	}

	@Override
	protected int nourriture(ItemStack s) {
		Item i = s.getItem();
		if (i == Items.RABBIT)
			return 3;
		if (i == Items.BEEF || i == Items.MUTTON || i == Items.PORKCHOP)
			return 2;
		return i == Items.SALMON || i == Items.COD ? 1 : 0;
	}

	@Override
	protected int confianceVoulue() {
		return 12;
	}

	/** Le tirage va de 0 a 19 : royal et orage courants, neige moins, braise 1 sur 20. */
	@Override
	protected int pelages() {
		return 20;
	}

	/** Suffixe de la texture. */
	public String robe() {
		int p = getPelage();
		return p < 8 ? "" : p < 14 ? "_1" : p < 19 ? "_2" : "_3";
	}

	@Override
	protected double hauteurSelle() {
		return 2.5;
	}

	@Override
	protected double avantSelle() {
		return -0.2;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return enVol ? new Vector3d(2.8, 2.6, 0) : new Vector3d(2.6, 2.8, 0);
	}

	@Override
	protected double vitesseSol() {
		return 1.2;
	}

	@Override
	protected double vitesseVol() {
		return 1.25;
	}

	@Override
	protected double porteePouvoir() {
		return 9;
	}

	@Override
	protected String[] actions() {
		return new String[]{"attack", "cri", "serres", "cri", "battement"};
	}

	@Override
	protected int[] dureesActions() {
		return new int[]{22, 42, 18, 42, 20};
	}

	// ------------------------------------------------------------ pouvoirs
	private float force() {
		return (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
	}

	private java.util.List<LivingEntity> ennemis(Vector3d c, double r) {
		return this.world.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(c, c).grow(r), e -> e != this && e.isAlive() && !estAmi(e) && !this.isPassenger(e)
				&& (isTamed() || BeteFabuleuse.proie(e)));
	}

	@Override
	protected void grandPouvoir(@Nullable LivingEntity cible) {
		this.recharge[1] = 160;
		this.criDans = 11;
		action(CRI);
	}

	private void crier() {
		this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_PHANTOM_DEATH, this.getSoundCategory(), 4.0F, 0.6F);
		this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_RAVAGER_ROAR, this.getSoundCategory(), 1.6F, 1.7F);
		Vector3d b = positionBouche(vole());
		((ServerWorld) this.world).spawnParticle(ParticleTypes.CLOUD, b.x, b.y, b.z, 40, 0.6, 0.6, 0.6, 0.35);
		for (LivingEntity e : ennemis(this.getPositionVec().add(0, 1.5, 0), 8))
			if (e.attackEntityFrom(DamageSource.causeMobDamage(this), force() * 0.6F)) {
				e.applyKnockback(1.8F, this.getPosX() - e.getPosX(), this.getPosZ() - e.getPosZ());
				e.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 100, 1));
				e.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 100, 0));
			}
	}

	@Override
	protected void pouvoirVol(@Nullable LivingEntity cible) {
		this.recharge[2] = 24;
		action(SERRES);
		Vector3d c = cible != null ? cible.getPositionVec().add(0, 1, 0) : this.getPositionVec().add(viser(null).scale(3.5)).add(0, 0.5, 0);
		this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_PHANTOM_SWOOP, this.getSoundCategory(), 2.0F, 0.9F);
		for (LivingEntity e : ennemis(c, 2.8))
			if (e.attackEntityFrom(DamageSource.causeMobDamage(this), force() * 1.5F))
				e.applyKnockback(1.0F, this.getPosX() - e.getPosX(), this.getPosZ() - e.getPosZ());
	}

	/** Touche V : un grand coup d'ailes souleve tous les ennemis devant lui. */
	@Override
	public void capacite(PlayerEntity cavalier) {
		if (this.world.isRemote || !this.isBeingRidden())
			return;
		if (this.bourrasqueRepos > 0) {
			cavalier.sendStatusMessage(
					new StringTextComponent(TextFormatting.GRAY + "Le griffon reprend des forces (" + (this.bourrasqueRepos / 20 + 1) + " s)"), true);
			return;
		}
		this.bourrasqueRepos = 200;
		action(BATTEMENT);
		this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_ENDER_DRAGON_FLAP, this.getSoundCategory(), 3.0F, 0.8F);
		Vector3d av = avant(), c = this.getPositionVec().add(av.scale(6)).add(0, 1, 0);
		((ServerWorld) this.world).spawnParticle(ParticleTypes.CLOUD, c.x, c.y, c.z, 80, 3, 1, 3, 0.2);
		for (LivingEntity e : ennemis(c, 6)) {
			e.setMotion(av.x * 1.2, 0.9, av.z * 1.2);
			e.velocityChanged = true;
		}
	}

	@Override
	protected void tickPouvoirs() {
		if (this.criDans > 0 && --this.criDans == 0)
			crier();
		if (this.bourrasqueRepos > 0)
			this.bourrasqueRepos--;
	}

	// ------------------------------------------------------------ apparition et mort
	/** Sauvage, il compte dans la limite d'animaux du monde ; il ne disparait pas pour autant. */
	@Override
	public boolean isNoDespawnRequired() {
		return isTamed();
	}

	/** Une chance sur huit, sous le ciel, sur un sol solide, et jamais deux griffons sauvages dans le meme coin. */
	static boolean place(EntityType<GriffonEntity> type, IServerWorld monde, SpawnReason raison, BlockPos pos, Random alea) {
		return alea.nextInt(8) == 0 && monde.getBlockState(pos.down()).getMaterial().isSolid() && monde.canSeeSky(pos)
				&& monde.getEntitiesWithinAABB(GriffonEntity.class, new AxisAlignedBB(pos).grow(96), g -> !g.isTamed()).isEmpty();
	}

	@Override
	protected void onDeathUpdate() {
		if (++this.deathTime < 36)
			return;
		this.remove();
		for (int i = 0; i < 30; i++)
			this.world.addParticle(ParticleTypes.POOF, this.getPosXRandom(1.2), this.getPosYRandom(), this.getPosZRandom(1.2), this.rand.nextGaussian() * 0.02,
					this.rand.nextGaussian() * 0.02, this.rand.nextGaussian() * 0.02);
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
		return 0.7F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}
}
