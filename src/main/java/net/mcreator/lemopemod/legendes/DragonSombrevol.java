package net.mcreator.lemopemod.legendes;

import net.mcreator.lemopemod.vampire.VampireNoble;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

/**
 * Sombrevol : la grande chauve-souris de monte des vampires, fourrure noire, ailes de cuir, oreilles immenses.
 * Plus petite et plus rapide que les dragons, elle ne crache rien : son « souffle » est un cri aigu qui assourdit
 * (nausee, lenteur), son coup d'ailes renverse, et en vol elle fond sur ceux d'en dessous pour mordre. Elle mange
 * des fruits (pommes, baies, melon) et un peu de viande. Elle voit dans le noir.
 */
public class DragonSombrevol extends DragonFeu {
	public DragonSombrevol(EntityType<? extends DragonSombrevol> type, World world) {
		super(type, world);
	}

	@Override
	public String nomFamilier() {
		return "Sombrevol";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.GLISTERING_MELON_SLICE || s.getItem() == Items.GOLDEN_APPLE)
			return 4;
		if (s.getItem() == Items.APPLE || s.getItem() == Items.MELON_SLICE || s.getItem() == Items.SWEET_BERRIES)
			return 2;
		if (s.getItem() == Items.CHICKEN || s.getItem() == Items.RABBIT || s.getItem() == Items.SPIDER_EYE)
			return 1;
		return 0;
	}

	@Override
	protected int confianceVoulue() {
		return 10;
	}

	@Override
	protected double hauteurSelle() {
		return 2.4;
	}

	@Override
	protected double avantSelle() {
		return -0.05;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return new Vector3d(2.9, 2.2, 0);
	}

	@Override
	protected double vitesseSol() {
		return 0.9;
	}

	@Override
	protected double vitesseVol() {
		return 1.8;
	}

	@Override
	protected double porteePouvoir() {
		return 14;
	}

	@Override
	protected double porteeJet() {
		return 16;
	}

	@Override
	public boolean isImmuneToFire() {
		return false;
	}

	@Override
	public boolean isOnSameTeam(Entity other) {
		if (!isTamed() && other instanceof VampireNoble)
			return true;
		return super.isOnSameTeam(other);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		// elle voit dans le noir : son cavalier aussi
		if (!this.world.isRemote && this.ticksExisted % 100 == 0)
			for (Entity p : this.getPassengers())
				if (p instanceof LivingEntity)
					((LivingEntity) p).addPotionEffect(new EffectInstance(Effects.NIGHT_VISION, 320, 0, false, false));
	}

	/** Cri strident, pas un grondement de dragon. */
	@Override
	protected void sonElan() {
		this.playSound(SoundEvents.ENTITY_BAT_HURT, 3.0F, 0.4F);
		this.playSound(SoundEvents.ENTITY_PHANTOM_AMBIENT, 2.0F, 1.6F);
	}

	// ------------------------------------------------------------ cri aigu (a la place du souffle)
	@Override
	protected void particulesJet(ServerWorld sw, Vector3d p, double r, double t) {
		if (((int) (t * 10)) % 6 == 0)
			sw.spawnParticle(ParticleTypes.CRIT, p.x, p.y, p.z, 2, r, r, r, 0.1);
		if (((int) (t * 10)) % 17 == 0)
			sw.spawnParticle(ParticleTypes.NOTE, p.x, p.y, p.z, 1, r, r, r, 0.0);
	}

	@Override
	protected void toucheJet(LivingEntity c) {
		if (c.attackEntityFrom(DamageSource.causeMobDamage(this), 3)) {
			c.addPotionEffect(new EffectInstance(Effects.NAUSEA, 140, 0));
			c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60, 1));
		}
	}

	@Override
	protected void effetBlocsJet(Vector3d b, Vector3d dir, double portee) {
	}

	@Override
	protected void particulesFrappe(ServerWorld sw, Vector3d centre) {
		sw.spawnParticle(ParticleTypes.CLOUD, centre.x, centre.y, centre.z, 40, 3, 0.5, 3, 0.2);
		sw.spawnParticle(ParticleTypes.LARGE_SMOKE, centre.x, centre.y, centre.z, 30, 3, 0.5, 3, 0.05);
	}

	@Override
	protected boolean toucheFrappe(LivingEntity c) {
		return c.attackEntityFrom(DamageSource.causeMobDamage(this), 6);
	}

	@Override
	protected void particulesPluie(ServerWorld sw, Vector3d c) {
		sw.spawnParticle(ParticleTypes.LARGE_SMOKE, c.x, c.y - 1, c.z, 40, 3, 1, 3, 0.02);
		this.world.playSound(null, c.x, c.y, c.z, SoundEvents.ENTITY_BAT_TAKEOFF, this.getSoundCategory(), 3.0F, 0.5F);
	}

	@Override
	protected void touchePluie(LivingEntity e) {
		if (e.attackEntityFrom(DamageSource.causeMobDamage(this), 6)) {
			e.addPotionEffect(new EffectInstance(Effects.BLINDNESS, 40, 0));
			this.heal(2.0F);
		}
	}

	@Override
	protected void haleine(ServerWorld sw, Vector3d b) {
	}

	@Override
	public net.minecraft.util.SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_BAT_AMBIENT;
	}

	@Override
	protected float getSoundPitch() {
		return 0.45F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}

	@Override
	protected float getSoundVolume() {
		return 1.6F;
	}

	@Override
	public net.minecraft.util.SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_BAT_HURT;
	}

	@Override
	public net.minecraft.util.SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_BAT_DEATH;
	}
}
