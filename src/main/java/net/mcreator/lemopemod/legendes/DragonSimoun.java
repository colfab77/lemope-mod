package net.mcreator.lemopemod.legendes;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.block.Blocks;

/**
 * Le Simoun : dragon-rapace des deserts couvert de plumes, du nom du vent brulant du desert. Souffle de vent
 * brulant charge de sable qui enflamme et repousse, bourrasque de ses ailes qui projette tout en l'air, et en vol
 * une pluie de plumes tranchantes. Il ne craint pas le feu. Il aime la viande et les cactus en fleur... et l'or.
 */
public class DragonSimoun extends DragonFeu {
	private static final BlockParticleData SABLE = new BlockParticleData(ParticleTypes.FALLING_DUST, Blocks.SAND.getDefaultState());

	public DragonSimoun(EntityType<? extends DragonSimoun> type, World world) {
		super(type, world);
	}

	@Override
	public String nomFamilier() {
		return "Simoun";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.GOLDEN_APPLE || s.getItem() == Items.GOLD_BLOCK)
			return 4;
		if (s.getItem() == Items.GOLD_INGOT || s.getItem() == Items.COOKED_MUTTON || s.getItem() == Items.COOKED_BEEF)
			return 2;
		if (s.getItem() == Items.RABBIT || s.getItem() == Items.CHICKEN || s.getItem() == Items.MUTTON || s.getItem() == Items.CACTUS)
			return 1;
		return 0;
	}

	@Override
	protected int confianceVoulue() {
		return 12;
	}

	@Override
	protected double hauteurSelle() {
		return 4.0;
	}

	@Override
	protected double avantSelle() {
		return 1.15;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return enVol ? new Vector3d(6.6, 3.9, 0) : new Vector3d(6.2, 4.9, 0);
	}

	@Override
	protected double vitesseSol() {
		return 1.35;
	}

	@Override
	protected double vitesseVol() {
		return 1.6;
	}

	@Override
	protected double porteePouvoir() {
		return 22;
	}

	// ------------------------------------------------------------ vent brulant
	@Override
	protected void particulesJet(ServerWorld sw, Vector3d p, double r, double t) {
		sw.spawnParticle(SABLE, p.x, p.y, p.z, 3, r, r, r, 0.05);
		sw.spawnParticle(ParticleTypes.FLAME, p.x, p.y, p.z, 2, r * 0.7, r * 0.7, r * 0.7, 0.03);
		if (((int) (t * 10)) % 21 == 0)
			sw.spawnParticle(ParticleTypes.POOF, p.x, p.y, p.z, 2, r, r, r, 0.05);
	}

	@Override
	protected void toucheJet(LivingEntity c) {
		if (c.attackEntityFrom(DamageSource.causeMobDamage(this).setFireDamage(), 6)) {
			c.setFire(4);
			Vector3d d = c.getPositionVec().subtract(this.getPositionVec()).normalize();
			c.setMotion(c.getMotion().add(d.x * 0.6, 0.15, d.z * 0.6));
			c.velocityChanged = true;
		}
	}

	@Override
	protected void effetBlocsJet(Vector3d b, Vector3d dir, double portee) {
		// le vent du desert ne met pas le feu aux blocs
	}

	// ------------------------------------------------------------ bourrasque : tout s'envole
	@Override
	protected void particulesFrappe(ServerWorld sw, Vector3d centre) {
		sw.spawnParticle(SABLE, centre.x, centre.y, centre.z, 200, 5, 1, 5, 0.2);
		sw.spawnParticle(ParticleTypes.POOF, centre.x, centre.y, centre.z, 50, 5, 0.5, 5, 0.2);
	}

	@Override
	protected boolean toucheFrappe(LivingEntity c) {
		if (!c.attackEntityFrom(DamageSource.causeMobDamage(this), 8))
			return false;
		Vector3d d = c.getPositionVec().subtract(this.getPositionVec()).normalize();
		c.setMotion(c.getMotion().add(d.x * 1.6, 0.9, d.z * 1.6));
		c.velocityChanged = true;
		return true;
	}

	// ------------------------------------------------------------ en vol : pluie de plumes tranchantes
	@Override
	protected void particulesPluie(ServerWorld sw, Vector3d c) {
		for (int k = 0; k < 24; k++)
			sw.spawnParticle(ParticleTypes.CRIT, c.x, c.y - k, c.z, 10, 3 + k * 0.1, 0.3, 3 + k * 0.1, 0.1);
		sw.spawnParticle(ParticleTypes.FLAME, c.x, c.y - 2, c.z, 40, 4, 3, 4, 0.02);
	}

	@Override
	protected void touchePluie(LivingEntity e) {
		if (e.attackEntityFrom(DamageSource.causeMobDamage(this), 9))
			e.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60, 1));
	}

	@Override
	protected void haleine(ServerWorld sw, Vector3d b) {
		sw.spawnParticle(SABLE, b.x, b.y, b.z, 1, 0.2, 0.1, 0.2, 0.0);
	}

	@Override
	public net.minecraft.util.SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_PARROT_AMBIENT;
	}

	@Override
	protected float getSoundPitch() {
		return 0.45F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}

	@Override
	public net.minecraft.util.SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_PHANTOM_HURT;
	}
}
