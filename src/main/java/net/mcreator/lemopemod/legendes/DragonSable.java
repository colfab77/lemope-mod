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
 * Le Dragon des Dunes (ancien Dragon de Sable) : seigneur des deserts, sans pattes, porte par quatre ailes. Il rampe au sol comme un serpent
 * et vole tres bien. Souffle de sable qui aveugle et repousse, onde de sable autour de lui, et en vol une tornade
 * qui souleve et aveugle tout ce qui est sous lui. Il aime l'or et le lapin.
 */
public class DragonSable extends DragonFeu {
	private static final BlockParticleData SABLE = new BlockParticleData(ParticleTypes.FALLING_DUST, Blocks.SAND.getDefaultState());
	private static final BlockParticleData SABLE_ROUGE = new BlockParticleData(ParticleTypes.BLOCK, Blocks.RED_SAND.getDefaultState());

	public DragonSable(EntityType<? extends DragonSable> type, World world) {
		super(type, world);
	}

	@Override
	public String nomFamilier() {
		return "Dragon des Dunes";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.GOLDEN_APPLE || s.getItem() == Items.GOLD_BLOCK)
			return 4;
		if (s.getItem() == Items.GOLD_INGOT)
			return 2;
		if (s.getItem() == Items.RABBIT || s.getItem() == Items.COOKED_RABBIT || s.getItem() == Items.GOLD_NUGGET)
			return 1;
		return 0;
	}

	@Override
	protected int confianceVoulue() {
		return 14;
	}

	@Override
	protected double hauteurSelle() {
		return 4.3;
	}

	@Override
	protected double avantSelle() {
		return 0.9;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return enVol ? new Vector3d(6.5, 4.0, 0) : new Vector3d(5.2, 6.2, 0);
	}

	@Override
	protected double vitesseVol() {
		return 1.45;
	}

	@Override
	protected double porteePouvoir() {
		return 24;
	}

	private void aveugler(LivingEntity c, int duree) {
		c.addPotionEffect(new EffectInstance(Effects.BLINDNESS, duree, 0));
		c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, duree, 1));
	}

	@Override
	protected void particulesJet(ServerWorld sw, Vector3d p, double r, double t) {
		sw.spawnParticle(SABLE, p.x, p.y, p.z, 4, r, r, r, 0.05);
		sw.spawnParticle(SABLE_ROUGE, p.x, p.y, p.z, 2, r, r, r, 0.05);
		if (((int) (t * 10)) % 27 == 0)
			sw.spawnParticle(ParticleTypes.CLOUD, p.x, p.y, p.z, 1, r, r, r, 0.02);
	}

	@Override
	protected void toucheJet(LivingEntity c) {
		if (c.attackEntityFrom(DamageSource.causeMobDamage(this), 6)) {
			aveugler(c, 80);
			Vector3d d = c.getPositionVec().subtract(this.getPositionVec()).normalize();
			c.setMotion(c.getMotion().add(d.x * 0.4, 0.1, d.z * 0.4));
			c.velocityChanged = true;
		}
	}

	@Override
	protected void effetBlocsJet(Vector3d b, Vector3d dir, double portee) {
	}

	@Override
	protected void particulesFrappe(ServerWorld sw, Vector3d centre) {
		sw.spawnParticle(SABLE, centre.x, centre.y, centre.z, 200, 5, 1, 5, 0.2);
		sw.spawnParticle(SABLE_ROUGE, centre.x, centre.y, centre.z, 80, 5, 1, 5, 0.2);
	}

	@Override
	protected boolean toucheFrappe(LivingEntity c) {
		if (!c.attackEntityFrom(DamageSource.causeMobDamage(this), 10))
			return false;
		aveugler(c, 60);
		return true;
	}

	@Override
	protected void particulesPluie(ServerWorld sw, Vector3d c) {
		// tornade : une colonne qui tourne sous lui
		for (int k = 0; k < 40; k++) {
			double a = k * 0.6 + this.ticksExisted * 0.3;
			double r = 1 + k * 0.12;
			sw.spawnParticle(SABLE, c.x + Math.cos(a) * r, c.y - 24 + k * 0.6, c.z + Math.sin(a) * r, 6, 0.4, 0.3, 0.4, 0.02);
		}
		sw.spawnParticle(ParticleTypes.CLOUD, c.x, c.y - 20, c.z, 30, 3, 4, 3, 0.05);
	}

	@Override
	protected void touchePluie(LivingEntity e) {
		if (e.attackEntityFrom(DamageSource.causeMobDamage(this), 7)) {
			aveugler(e, 100);
			e.setMotion(e.getMotion().x * 0.3, 1.1, e.getMotion().z * 0.3);
			e.velocityChanged = true;
		}
	}

	@Override
	protected void haleine(ServerWorld sw, Vector3d b) {
		sw.spawnParticle(SABLE, b.x, b.y + 0.3, b.z, 2, 0.2, 0.1, 0.2, 0.01);
	}

	@Override
	protected float getSoundPitch() {
		return 0.9F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}

	@Override
	public net.minecraft.util.SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_ENDER_DRAGON_HURT;
	}
}
