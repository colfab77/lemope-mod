package net.mcreator.lemopemod.legendes;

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
import net.minecraft.entity.AreaEffectCloudEntity;

/**
 * La Vouivre : serpent aile des legendes, sans pattes, une escarboucle rouge au front. Elle rampe au sol et vole tres
 * vite. Souffle de venin qui empoisonne, fletrit et laisse des nappes toxiques, coup de dard empoisonne, pluie de
 * venin en vol. Elle aime les yeux d'araignee et les pierres precieuses.
 */
public class DragonVouivre extends DragonFeu {
	private static final RedstoneParticleData VENIN = new RedstoneParticleData(0.6F, 1.0F, 0.3F, 1.2F);
	private static final RedstoneParticleData POURPRE = new RedstoneParticleData(0.5F, 0.1F, 0.45F, 1.4F);

	public DragonVouivre(EntityType<? extends DragonVouivre> type, World world) {
		super(type, world);
	}

	@Override
	public String nomFamilier() {
		return "Vouivre";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.EMERALD || s.getItem() == Items.DIAMOND)
			return 4;
		if (s.getItem() == Items.FERMENTED_SPIDER_EYE)
			return 2;
		if (s.getItem() == Items.SPIDER_EYE || s.getItem() == Items.RABBIT || s.getItem() == Items.CHICKEN)
			return 1;
		return 0;
	}

	@Override
	protected int confianceVoulue() {
		return 12;
	}

	@Override
	protected double hauteurSelle() {
		return 1.55;
	}

	@Override
	protected double avantSelle() {
		return 0.6;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return enVol ? new Vector3d(5.2, 1.4, 0) : new Vector3d(3.6, 4.4, 0);
	}

	@Override
	protected double vitesseSol() {
		return 1.6;
	}

	@Override
	protected double vitesseVol() {
		return 1.5;
	}

	@Override
	protected double porteePouvoir() {
		return 20;
	}

	@Override
	public boolean isImmuneToFire() {
		return false;
	}

	@Override
	public boolean isPotionApplicable(EffectInstance e) {
		return e.getPotion() != Effects.POISON && e.getPotion() != Effects.WITHER && super.isPotionApplicable(e);
	}

	private void empoisonner(LivingEntity c, int duree) {
		c.addPotionEffect(new EffectInstance(Effects.POISON, duree, 1));
		c.addPotionEffect(new EffectInstance(Effects.WITHER, duree / 2, 0));
	}

	private void nappe(Vector3d p, float rayon) {
		AreaEffectCloudEntity n = new AreaEffectCloudEntity(this.world, p.x, p.y, p.z);
		n.setOwner(this);
		n.setRadius(rayon);
		n.setRadiusOnUse(-0.2F);
		n.setWaitTime(5);
		n.setDuration(120);
		n.setRadiusPerTick(-rayon / 140F);
		n.setColor(0x7A2E6E);
		n.addEffect(new EffectInstance(Effects.POISON, 80, 1));
		this.world.addEntity(n);
	}

	@Override
	protected void particulesJet(ServerWorld sw, Vector3d p, double r, double t) {
		sw.spawnParticle(VENIN, p.x, p.y, p.z, 3, r, r, r, 0.0);
		sw.spawnParticle(POURPRE, p.x, p.y, p.z, 2, r, r, r, 0.0);
		if (((int) (t * 10)) % 27 == 0)
			sw.spawnParticle(ParticleTypes.ENTITY_EFFECT, p.x, p.y, p.z, 2, r, r, r, 0.5);
	}

	@Override
	protected void toucheJet(LivingEntity c) {
		if (c.attackEntityFrom(DamageSource.causeMobDamage(this), 5))
			empoisonner(c, 120);
	}

	@Override
	protected void effetBlocsJet(Vector3d b, Vector3d dir, double portee) {
		// des nappes de venin restent au sol au bout du souffle
		if (this.ticksExisted % 12 == 0) {
			Vector3d p = b.add(dir.scale(portee * (0.4 + this.rand.nextDouble() * 0.5)));
			for (int dy = 0; dy > -8 && !this.world.getBlockState(new net.minecraft.util.math.BlockPos(p).down()).isSolid(); dy--)
				p = p.add(0, -1, 0);
			nappe(p, 3.0F);
		}
	}

	@Override
	protected void particulesFrappe(ServerWorld sw, Vector3d centre) {
		sw.spawnParticle(VENIN, centre.x, centre.y, centre.z, 160, 4, 1, 4, 0.0);
		sw.spawnParticle(POURPRE, centre.x, centre.y, centre.z, 80, 4, 1, 4, 0.0);
	}

	@Override
	protected boolean toucheFrappe(LivingEntity c) {
		if (!c.attackEntityFrom(DamageSource.causeMobDamage(this), 10))
			return false;
		empoisonner(c, 140);
		return true;
	}

	@Override
	protected void particulesPluie(ServerWorld sw, Vector3d c) {
		for (int k = 0; k < 30; k++)
			sw.spawnParticle(VENIN, c.x, c.y - k * 0.8, c.z, 10, 3 + k * 0.1, 0.3, 3 + k * 0.1, 0.0);
		int sol = this.world.getHeight(net.minecraft.world.gen.Heightmap.Type.MOTION_BLOCKING, (int) Math.floor(c.x), (int) Math.floor(c.z));
		if (c.y - sol < 24)
			nappe(new Vector3d(c.x, sol, c.z), 4.0F);
	}

	@Override
	protected void touchePluie(LivingEntity e) {
		if (e.attackEntityFrom(DamageSource.causeMobDamage(this), 7))
			empoisonner(e, 120);
	}

	@Override
	protected void haleine(ServerWorld sw, Vector3d b) {
		sw.spawnParticle(VENIN, b.x, b.y, b.z, 1, 0.2, 0.1, 0.2, 0.0);
	}

	@Override
	public net.minecraft.util.SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_ENDER_DRAGON_GROWL;
	}

	@Override
	protected float getSoundPitch() {
		return 1.25F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}

	@Override
	public net.minecraft.util.SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_ENDER_DRAGON_HURT;
	}
}
