package net.mcreator.lemopemod.legendes;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.block.Blocks;

/**
 * Le Dragon de Glace : plus fin et plus noble que le Dragon de Feu, mais sinistre (masque d'os, bec crochu,
 * corne unique, plumes d'ardoise givrees). Souffle de givre qui ralentit et gele l'eau, onde de givre au sol,
 * tempete de grele sous lui en vol. Il aime le poisson cru et la glace bleue.
 */
public class DragonGlace extends DragonFeu {
	public DragonGlace(EntityType<? extends DragonGlace> type, World world) {
		super(type, world);
	}

	@Override
	public String nomFamilier() {
		return "Dragon de Glace";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.BLUE_ICE)
			return 4;
		if (s.getItem() == Items.PACKED_ICE)
			return 2;
		if (s.getItem() == Items.COD || s.getItem() == Items.SALMON || s.getItem() == Items.TROPICAL_FISH)
			return 1;
		return 0;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return enVol ? new Vector3d(9.3, 6, 0) : new Vector3d(8.6, 7.0, 0);
	}

	@Override
	protected double vitesseVol() {
		return 1.35;
	}

	@Override
	public boolean isImmuneToFire() {
		return false;
	}

	private void geler(LivingEntity c, int duree, int force) {
		c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, duree, force));
		c.addPotionEffect(new EffectInstance(Effects.MINING_FATIGUE, duree, 1));
		c.extinguish();
	}

	@Override
	protected void particulesJet(ServerWorld sw, Vector3d p, double r, double t) {
		sw.spawnParticle(ParticleTypes.ITEM_SNOWBALL, p.x, p.y, p.z, 3, r, r, r, 0.05);
		sw.spawnParticle(ParticleTypes.CLOUD, p.x, p.y, p.z, 1, r, r, r, 0.01);
		if (((int) (t * 10)) % 18 == 0)
			sw.spawnParticle(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, r, r, r, 0.01);
	}

	@Override
	protected void toucheJet(LivingEntity c) {
		if (c.attackEntityFrom(DamageSource.causeMobDamage(this), 6))
			geler(c, 100, 3);
	}

	@Override
	protected void effetBlocsJet(Vector3d b, Vector3d dir, double portee) {
		// l'eau touchee gele (glace qui fond toute seule)
		for (double t = 2; t < portee; t += 1.5) {
			BlockPos p = new BlockPos(b.add(dir.scale(t)));
			for (int dy = 0; dy > -4; dy--) {
				BlockPos q = p.add(0, dy, 0);
				if (this.world.getBlockState(q).getBlock() == Blocks.WATER && this.world.isAirBlock(q.up())) {
					this.world.setBlockState(q, Blocks.FROSTED_ICE.getDefaultState());
					break;
				}
			}
		}
	}

	@Override
	protected void particulesFrappe(ServerWorld sw, Vector3d centre) {
		sw.spawnParticle(ParticleTypes.ITEM_SNOWBALL, centre.x, centre.y, centre.z, 160, 4, 1, 4, 0.2);
		sw.spawnParticle(ParticleTypes.CLOUD, centre.x, centre.y, centre.z, 50, 4, 0.5, 4, 0.2);
	}

	@Override
	protected boolean toucheFrappe(LivingEntity c) {
		if (!c.attackEntityFrom(DamageSource.causeMobDamage(this), 10))
			return false;
		geler(c, 80, 2);
		return true;
	}

	@Override
	protected void particulesPluie(ServerWorld sw, Vector3d c) {
		for (int k = 0; k < 30; k++)
			sw.spawnParticle(ParticleTypes.ITEM_SNOWBALL, c.x, c.y - k * 0.8, c.z, 12, 3 + k * 0.1, 0.3, 3 + k * 0.1, 0.1);
		sw.spawnParticle(ParticleTypes.END_ROD, c.x, c.y - 2, c.z, 20, 4, 4, 4, 0.02);
	}

	@Override
	protected void touchePluie(LivingEntity e) {
		if (e.attackEntityFrom(DamageSource.causeMobDamage(this), 8))
			geler(e, 100, 3);
	}

	@Override
	protected void haleine(ServerWorld sw, Vector3d b) {
		sw.spawnParticle(ParticleTypes.CLOUD, b.x, b.y + 0.3, b.z, 1, 0.2, 0.1, 0.2, 0.005);
	}

	@Override
	public net.minecraft.util.SoundEvent getAmbientSound() {
		return net.minecraft.util.SoundEvents.ENTITY_ENDER_DRAGON_GROWL;
	}

	@Override
	protected float getSoundPitch() {
		return 1.05F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}
}
