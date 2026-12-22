package net.mcreator.lemopemod.legendes;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.block.Blocks;

import javax.annotation.Nullable;

/**
 * Le Cocatrix : corps de coq de combat, ailes de chauve-souris, queue de serpent. Un peu plus petit qu'un joueur : c'est un compagnon,
 * pas une monture. Son regard petrifie (il fige presque sur place), le serpent de sa queue empoisonne tout ce qui le serre de pres,
 * et il chante au lever du jour. Il ne vole pas, mais bat des ailes pour ralentir ses chutes.
 */
public class Cocatrix extends DragonPattes {
	private static final BlockParticleData PIERRE = new BlockParticleData(ParticleTypes.BLOCK, Blocks.STONE.getDefaultState());

	public Cocatrix(EntityType<? extends Cocatrix> type, World world) {
		super(type, world);
		this.stepHeight = 1.0F;
	}

	@Override
	public String nomFamilier() {
		return "Cocatrix";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.GOLDEN_CARROT || s.getItem() == Items.FERMENTED_SPIDER_EYE)
			return 4;
		if (s.getItem() == Items.POISONOUS_POTATO || s.getItem() == Items.SPIDER_EYE || s.getItem() == Items.RABBIT)
			return 2;
		if (s.getItem() == Items.WHEAT_SEEDS || s.getItem() == Items.BEETROOT_SEEDS || s.getItem() == Items.MELON_SEEDS || s.getItem() == Items.PUMPKIN_SEEDS)
			return 1;
		return 0;
	}

	@Override
	protected int confianceVoulue() {
		return 8;
	}

	@Override
	protected double hauteurSelle() {
		return 1.0;
	}

	@Override
	protected double avantSelle() {
		return 0;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return new Vector3d(0.9, 1.4, 0);
	}

	@Override
	public boolean isImmuneToFire() {
		return false;
	}

	@Override
	protected boolean suitPente() {
		return false;
	}

	@Override
	protected boolean accepteSelle() {
		return false;
	}

	/** Le poussin reste visible. */
	@Override
	public float taille() {
		return 0.35F + 0.65F * croissance();
	}

	@Override
	protected double porteePouvoir() {
		return 12;
	}

	@Override
	protected double porteeJet() {
		return 14;
	}

	// ------------------------------------------------------------ il bat des ailes pour ralentir ses chutes
	private boolean tombe() {
		return !this.onGround && !this.isInWater() && this.getMotion().y < -0.08;
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (tombe())
			this.setMotion(this.getMotion().mul(1.0, 0.6, 1.0));
		// chant du coq
		if (!this.world.isRemote && this.world.getDayTime() % 24000L == 20 && !this.dead) {
			action(3);
			this.playSound(SoundEvents.ENTITY_CHICKEN_AMBIENT, 4.0F, 0.45F);
		}
	}

	@Override
	@Nullable
	protected String animSpeciale() {
		return tombe() ? "hover" : null;
	}

	// ------------------------------------------------------------ regard petrifiant
	@Override
	protected void particulesJet(ServerWorld sw, Vector3d p, double r, double t) {
		sw.spawnParticle(ParticleTypes.ASH, p.x, p.y, p.z, 3, r * 0.6, r * 0.6, r * 0.6, 0.0);
		if (((int) (t * 10)) % 27 == 0)
			sw.spawnParticle(ParticleTypes.CRIT, p.x, p.y, p.z, 1, r * 0.4, r * 0.4, r * 0.4, 0.0);
	}

	@Override
	protected void toucheJet(LivingEntity c) {
		c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 100, 5));
		c.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 100, 1));
		c.addPotionEffect(new EffectInstance(Effects.MINING_FATIGUE, 100, 2));
		c.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 2);
		if (this.world instanceof ServerWorld)
			((ServerWorld) this.world).spawnParticle(PIERRE, c.getPosX(), c.getPosYHeight(0.5), c.getPosZ(), 14, c.getWidth() * 0.4, c.getHeight() * 0.3, c.getWidth() * 0.4, 0.0);
	}

	@Override
	protected void effetBlocsJet(Vector3d b, Vector3d dir, double portee) {
		// son regard ne change pas les blocs
	}

	// ------------------------------------------------------------ morsure de la queue
	@Override
	protected double porteeFrappe() {
		return 2.5;
	}

	@Override
	protected float pousseeFrappe() {
		return 0.4F;
	}

	@Override
	protected boolean frappeTournante() {
		return true;
	}

	@Override
	protected SoundEvent sonFrappe() {
		return SoundEvents.ENTITY_CAT_HISS;
	}

	@Override
	protected void particulesFrappe(ServerWorld sw, Vector3d centre) {
		sw.spawnParticle(ParticleTypes.ITEM_SLIME, centre.x, centre.y, centre.z, 10, 0.4, 0.4, 0.4, 0.05);
	}

	@Override
	protected boolean toucheFrappe(LivingEntity c) {
		if (!c.attackEntityFrom(DamageSource.causeMobDamage(this), 5))
			return false;
		c.addPotionEffect(new EffectInstance(Effects.POISON, 140, 1));
		return true;
	}

	@Override
	protected void haleine(ServerWorld sw, Vector3d b) {
		// rien : c'est un coq
	}

	@Override
	protected int reposCapacite() {
		return 0;
	}

	@Override
	protected boolean lancerCapacite(PlayerEntity cavalier) {
		return false;
	}

	// ------------------------------------------------------------ sons
	@Override
	public SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_CHICKEN_AMBIENT;
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_CHICKEN_HURT;
	}

	@Override
	public SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_CHICKEN_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.55F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}

	@Override
	protected float getSoundVolume() {
		return 1.0F;
	}
}
