package net.mcreator.lemopemod.legendes;

import net.mcreator.lemopemod.vampire.VampireNoble;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

/**
 * Nocturn, le dragon de Sanguina, Reine des Vampires : une grande wyverne de nuit aux ecailles noires, ventre et
 * membranes violets dechires, yeux rouges. Son souffle est une brume de sang qui ronge et le soigne, son coup d'ailes
 * plonge ses ennemis dans le noir, et en vol il fait pleuvoir le sang sur ceux d'en dessous. Le soleil ne lui fait
 * rien, mais il ne craint pas l'ombre : il regagne de la vie la nuit. Il mange de la viande crue et les fioles de sang
 * (bouteilles d'experience faute de mieux), et ne se lie qu'a qui lui offre beaucoup.
 */
public class DragonNocturn extends DragonFeu {
	static final RedstoneParticleData SANG = new RedstoneParticleData(0.6F, 0.02F, 0.08F, 2.0F);

	public DragonNocturn(EntityType<? extends DragonNocturn> type, World world) {
		super(type, world);
	}

	@Override
	public String nomFamilier() {
		return "Nocturn";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.EXPERIENCE_BOTTLE || s.getItem() == Items.GHAST_TEAR)
			return 4;
		if (s.getItem() == Items.BEEF || s.getItem() == Items.PORKCHOP || s.getItem() == Items.MUTTON)
			return 2;
		if (s.getItem() == Items.CHICKEN || s.getItem() == Items.RABBIT || s.getItem() == Items.ROTTEN_FLESH)
			return 1;
		return 0;
	}

	@Override
	protected int confianceVoulue() {
		return 20;
	}

	@Override
	protected double hauteurSelle() {
		return 4.95;
	}

	@Override
	protected double avantSelle() {
		return 1.45;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return enVol ? new Vector3d(9.0, 4.9, 0) : new Vector3d(8.4, 6.2, 0);
	}

	@Override
	protected double vitesseSol() {
		return 1.2;
	}

	@Override
	protected double vitesseVol() {
		return 1.55;
	}

	@Override
	protected double porteePouvoir() {
		return 26;
	}

	@Override
	public boolean isImmuneToFire() {
		return false;
	}

	/** Sauvage, il est de la cour : il ne s'en prend pas aux vampires. */
	@Override
	public boolean isOnSameTeam(Entity other) {
		if (!isTamed() && other instanceof VampireNoble)
			return true;
		return super.isOnSameTeam(other);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (!this.world.isRemote && this.ticksExisted % 40 == 0 && !this.world.isDaytime() && this.getHealth() < this.getMaxHealth())
			this.heal(2.0F);
	}

	// ------------------------------------------------------------ souffle : brume de sang
	@Override
	protected void particulesJet(ServerWorld sw, Vector3d p, double r, double t) {
		sw.spawnParticle(SANG, p.x, p.y, p.z, 4, r, r, r, 0.0);
		if (((int) (t * 10)) % 19 == 0)
			sw.spawnParticle(ParticleTypes.LARGE_SMOKE, p.x, p.y, p.z, 1, r, r, r, 0.01);
		if (((int) (t * 10)) % 31 == 0)
			sw.spawnParticle(ParticleTypes.DAMAGE_INDICATOR, p.x, p.y, p.z, 1, r, r, r, 0.0);
	}

	@Override
	protected void toucheJet(LivingEntity c) {
		if (c.attackEntityFrom(DamageSource.causeMobDamage(this), 6)) {
			c.addPotionEffect(new EffectInstance(Effects.WITHER, 60, 1));
			this.heal(1.5F);
		}
	}

	@Override
	protected void effetBlocsJet(Vector3d b, Vector3d dir, double portee) {
		// le sang ne brule rien
	}

	// ------------------------------------------------------------ coup d'ailes : la nuit tombe sur ses ennemis
	@Override
	protected void particulesFrappe(ServerWorld sw, Vector3d centre) {
		sw.spawnParticle(ParticleTypes.LARGE_SMOKE, centre.x, centre.y, centre.z, 120, 4, 1, 4, 0.08);
		sw.spawnParticle(SANG, centre.x, centre.y, centre.z, 60, 4, 1, 4, 0.0);
	}

	@Override
	protected boolean toucheFrappe(LivingEntity c) {
		if (!c.attackEntityFrom(DamageSource.causeMobDamage(this), 10))
			return false;
		c.addPotionEffect(new EffectInstance(Effects.BLINDNESS, 80, 0));
		c.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 120, 0));
		return true;
	}

	// ------------------------------------------------------------ en vol : pluie de sang
	@Override
	protected void particulesPluie(ServerWorld sw, Vector3d c) {
		for (int k = 0; k < 30; k++)
			sw.spawnParticle(SANG, c.x, c.y - k * 0.8, c.z, 10, 3 + k * 0.1, 0.3, 3 + k * 0.1, 0.0);
		this.world.playSound(null, c.x, c.y, c.z, SoundEvents.ENTITY_PHANTOM_SWOOP, this.getSoundCategory(), 3.0F, 0.6F);
	}

	@Override
	protected void touchePluie(LivingEntity e) {
		if (e.attackEntityFrom(DamageSource.causeMobDamage(this), 8)) {
			e.addPotionEffect(new EffectInstance(Effects.WITHER, 80, 0));
			this.heal(2.0F);
		}
	}

	@Override
	protected void haleine(ServerWorld sw, Vector3d b) {
		if (this.rand.nextInt(3) == 0)
			sw.spawnParticle(SANG, b.x, b.y, b.z, 1, 0.2, 0.1, 0.2, 0.0);
	}

	@Override
	public net.minecraft.util.SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_ENDER_DRAGON_GROWL;
	}

	@Override
	protected float getSoundPitch() {
		return 0.75F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}

	@Override
	public net.minecraft.util.SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_ENDER_DRAGON_HURT;
	}

	@Override
	public net.minecraft.util.SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_PHANTOM_DEATH;
	}
}
