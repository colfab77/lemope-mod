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
 * Le Chuchoteur des Ombres : le grand-duc geant de Lilispera, monture de la cour d'Arkhangrad. Plumage violet,
 * disque facial lilas, yeux qui luisent, collier-croissant de metal noir. Il ne crache rien : son « souffle » est un
 * hululement qui glace (lenteur, faiblesse) et fait briller ceux qu'il touche (on les voit a travers les murs) ;
 * son coup d'ailes aveugle, et en vol il fond serres en avant sur ceux d'en dessous. Silencieux en vol, il voit la
 * nuit : son cavalier aussi. Il mange de la viande (lapin, poulet) et des araignees... faute d'araignees, leurs yeux.
 */
public class DragonChuchoteur extends DragonFeu {
	public DragonChuchoteur(EntityType<? extends DragonChuchoteur> type, World world) {
		super(type, world);
	}

	@Override
	public String nomFamilier() {
		return "Chuchoteur des Ombres";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.RABBIT_STEW || s.getItem() == Items.FERMENTED_SPIDER_EYE)
			return 4;
		if (s.getItem() == Items.RABBIT || s.getItem() == Items.SPIDER_EYE)
			return 2;
		if (s.getItem() == Items.CHICKEN || s.getItem() == Items.COD || s.getItem() == Items.MUTTON)
			return 1;
		return 0;
	}

	@Override
	protected int confianceVoulue() {
		return 10;
	}

	@Override
	protected double hauteurSelle() {
		return 2.2;
	}

	@Override
	protected double avantSelle() {
		return 0.05;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return enVol ? new Vector3d(1.8, 2.5, 0) : new Vector3d(1.6, 2.7, 0);
	}

	@Override
	protected double vitesseSol() {
		return 0.9;
	}

	@Override
	protected double vitesseVol() {
		return 1.6;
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
		if (!this.world.isRemote && this.ticksExisted % 100 == 0)
			for (Entity p : this.getPassengers())
				if (p instanceof LivingEntity)
					((LivingEntity) p).addPotionEffect(new EffectInstance(Effects.NIGHT_VISION, 320, 0, false, false));
	}

	// ------------------------------------------------------------ hululement glacant
	@Override
	protected void particulesJet(ServerWorld sw, Vector3d p, double r, double t) {
		if (((int) (t * 10)) % 5 == 0)
			sw.spawnParticle(ParticleTypes.WITCH, p.x, p.y, p.z, 2, r, r, r, 0.02);
		if (((int) (t * 10)) % 13 == 0)
			sw.spawnParticle(ParticleTypes.SOUL, p.x, p.y, p.z, 1, r, r, r, 0.01);
	}

	@Override
	protected void toucheJet(LivingEntity c) {
		if (c.attackEntityFrom(DamageSource.causeMobDamage(this), 3)) {
			c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 80, 1));
			c.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 80, 0));
			c.addPotionEffect(new EffectInstance(Effects.GLOWING, 200, 0));
		}
	}

	@Override
	protected void effetBlocsJet(Vector3d b, Vector3d dir, double portee) {
	}

	@Override
	protected void particulesFrappe(ServerWorld sw, Vector3d centre) {
		sw.spawnParticle(ParticleTypes.LARGE_SMOKE, centre.x, centre.y, centre.z, 50, 3, 0.6, 3, 0.04);
		sw.spawnParticle(ParticleTypes.WITCH, centre.x, centre.y, centre.z, 40, 3, 0.6, 3, 0.1);
	}

	@Override
	protected boolean toucheFrappe(LivingEntity c) {
		if (!c.attackEntityFrom(DamageSource.causeMobDamage(this), 6))
			return false;
		c.addPotionEffect(new EffectInstance(Effects.BLINDNESS, 60, 0));
		return true;
	}

	@Override
	protected void particulesPluie(ServerWorld sw, Vector3d c) {
		sw.spawnParticle(ParticleTypes.WITCH, c.x, c.y - 1, c.z, 40, 3, 1, 3, 0.05);
		this.world.playSound(null, c.x, c.y, c.z, SoundEvents.ENTITY_PHANTOM_SWOOP, this.getSoundCategory(), 2.0F, 1.3F);
	}

	@Override
	protected void touchePluie(LivingEntity e) {
		if (e.attackEntityFrom(DamageSource.causeMobDamage(this), 7))
			e.addPotionEffect(new EffectInstance(Effects.GLOWING, 200, 0));
	}

	@Override
	protected void haleine(ServerWorld sw, Vector3d b) {
	}

	@Override
	public net.minecraft.util.SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_PHANTOM_AMBIENT;
	}

	@Override
	protected float getSoundPitch() {
		return 0.6F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}

	@Override
	protected float getSoundVolume() {
		return 0.8F;
	}

	@Override
	public net.minecraft.util.SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_PARROT_HURT;
	}

	@Override
	public net.minecraft.util.SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_PHANTOM_DEATH;
	}
}
