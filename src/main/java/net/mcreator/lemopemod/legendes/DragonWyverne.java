package net.mcreator.lemopemod.legendes;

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
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;

/**
 * La Wyverne d'orage : plus petite et bien plus vive que le Dragon de Feu, la plus rapide en vol. Souffle d'arcs
 * electriques qui paralysent, coup d'ailes qui fait tomber la foudre autour d'elle, et en vol elle abat des eclairs
 * sur les ennemis en dessous. Elle ne craint pas la foudre. Elle aime le poisson cru, la poudre de redstone et
 * les cristaux de prismarine.
 */
public class DragonWyverne extends DragonFeu {
	public DragonWyverne(EntityType<? extends DragonWyverne> type, World world) {
		super(type, world);
	}

	@Override
	public String nomFamilier() {
		return "Wyverne d'orage";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.REDSTONE_BLOCK || s.getItem() == Items.PRISMARINE_CRYSTALS)
			return 4;
		if (s.getItem() == Items.REDSTONE || s.getItem() == Items.GLOWSTONE_DUST)
			return 2;
		if (s.getItem() == Items.COD || s.getItem() == Items.SALMON || s.getItem() == Items.CHICKEN || s.getItem() == Items.RABBIT)
			return 1;
		return 0;
	}

	@Override
	protected int confianceVoulue() {
		return 12;
	}

	@Override
	protected double hauteurSelle() {
		return 3.75;
	}

	@Override
	protected double avantSelle() {
		return 1.1;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return enVol ? new Vector3d(6.8, 3.7, 0) : new Vector3d(6.4, 4.7, 0);
	}

	@Override
	protected double vitesseSol() {
		return 1.3;
	}

	@Override
	protected double vitesseVol() {
		return 1.7;
	}

	@Override
	protected double porteePouvoir() {
		return 24;
	}

	@Override
	public boolean isImmuneToFire() {
		return false;
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (source == DamageSource.LIGHTNING_BOLT)
			return false;
		return super.attackEntityFrom(source, amount);
	}

	/** Un eclair pour le spectacle (sans feu ni degats) : les degats sont faits a part, jamais sur ses amis. */
	private void eclair(Vector3d p) {
		LightningBoltEntity bolt = EntityType.LIGHTNING_BOLT.create(this.world);
		if (bolt != null) {
			bolt.setPosition(p.x, p.y, p.z);
			bolt.setEffectOnly(true);
			this.world.addEntity(bolt);
		}
	}

	private void paralyser(LivingEntity c, int duree) {
		c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, duree, 3));
		c.addPotionEffect(new EffectInstance(Effects.WEAKNESS, duree, 1));
		c.addPotionEffect(new EffectInstance(Effects.GLOWING, duree, 0));
	}

	// ------------------------------------------------------------ souffle d'arcs electriques
	@Override
	protected void particulesJet(ServerWorld sw, Vector3d p, double r, double t) {
		sw.spawnParticle(ParticleTypes.END_ROD, p.x, p.y, p.z, 2, r * 0.6, r * 0.6, r * 0.6, 0.02);
		sw.spawnParticle(ParticleTypes.CRIT, p.x, p.y, p.z, 3, r, r, r, 0.3);
		if (((int) (t * 10)) % 23 == 0)
			sw.spawnParticle(ParticleTypes.FIREWORK, p.x, p.y, p.z, 3, r, r, r, 0.15);
	}

	@Override
	protected void toucheJet(LivingEntity c) {
		if (c.attackEntityFrom(DamageSource.causeMobDamage(this), 6))
			paralyser(c, 50);
	}

	@Override
	protected void effetBlocsJet(Vector3d b, Vector3d dir, double portee) {
		// l'orage ne met pas le feu : rien sur les blocs
	}

	// ------------------------------------------------------------ coup d'ailes : la foudre tombe autour d'elle
	@Override
	protected void particulesFrappe(ServerWorld sw, Vector3d centre) {
		sw.spawnParticle(ParticleTypes.END_ROD, centre.x, centre.y, centre.z, 80, 4, 1, 4, 0.2);
		sw.spawnParticle(ParticleTypes.CLOUD, centre.x, centre.y, centre.z, 30, 4, 0.5, 4, 0.1);
		for (int k = 0; k < 3; k++) {
			double a = this.rand.nextDouble() * Math.PI * 2, d = 2 + this.rand.nextDouble() * 4;
			eclair(centre.add(Math.cos(a) * d, 0, Math.sin(a) * d));
		}
	}

	@Override
	protected boolean toucheFrappe(LivingEntity c) {
		if (!c.attackEntityFrom(DamageSource.causeMobDamage(this), 10))
			return false;
		paralyser(c, 60);
		return true;
	}

	// ------------------------------------------------------------ en vol : elle abat la foudre sous elle
	@Override
	protected void particulesPluie(ServerWorld sw, Vector3d c) {
		sw.spawnParticle(ParticleTypes.CLOUD, c.x, c.y - 1, c.z, 40, 4, 0.5, 4, 0.02);
		this.world.playSound(null, c.x, c.y, c.z, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, this.getSoundCategory(), 3.0F, 1.2F);
	}

	@Override
	protected void touchePluie(LivingEntity e) {
		eclair(e.getPositionVec());
		if (e.attackEntityFrom(DamageSource.causeMobDamage(this), 9))
			paralyser(e, 60);
	}

	@Override
	protected void haleine(ServerWorld sw, Vector3d b) {
		if (this.rand.nextInt(3) == 0)
			sw.spawnParticle(ParticleTypes.END_ROD, b.x, b.y, b.z, 1, 0.2, 0.1, 0.2, 0.01);
	}

	@Override
	public net.minecraft.util.SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_PHANTOM_AMBIENT;
	}

	@Override
	protected float getSoundPitch() {
		return 0.7F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}

	@Override
	public net.minecraft.util.SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_PHANTOM_HURT;
	}

	@Override
	public net.minecraft.util.SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_PHANTOM_DEATH;
	}
}
