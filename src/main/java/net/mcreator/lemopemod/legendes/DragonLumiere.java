package net.mcreator.lemopemod.legendes;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.IParticleData;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;

/**
 * Le Dragon de Lumiere : grand fauve de porcelaine et d'or, a quatre pattes et ailes de plumes, une aureole derriere la tete.
 * Son souffle est un rayon de soleil : les morts-vivants brulent, les autres sont marques de lumiere. Sauvage, il chasse les
 * morts-vivants et laisse les voyageurs tranquilles. Cavalier, touche V : Aube (soigne les allies, chasse les maledictions).
 */
public class DragonLumiere extends DragonPattes {
	private static final RedstoneParticleData OR = new RedstoneParticleData(1.0F, 0.84F, 0.36F, 1.8F);

	public DragonLumiere(EntityType<? extends DragonLumiere> type, World world) {
		super(type, world);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.targetSelector.addGoal(6, new NearestAttackableTargetGoal<MonsterEntity>(this, MonsterEntity.class, 20, true, false, LivingEntity::isEntityUndead) {
			@Override
			public boolean shouldExecute() {
				return !isTamed() && super.shouldExecute();
			}
		});
	}

	@Override
	public String nomFamilier() {
		return "Dragon de Lumière";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.GOLDEN_APPLE || s.getItem() == Items.ENCHANTED_GOLDEN_APPLE)
			return 4;
		if (s.getItem() == Items.GOLDEN_CARROT || s.getItem() == Items.GLOWSTONE_DUST || s.getItem() == Items.GLISTERING_MELON_SLICE)
			return 2;
		if (s.getItem() == Items.HONEYCOMB || net.mcreator.lemopemod.agriculture.Nourriture.miel(s) || s.getItem() == Items.SUNFLOWER)
			return 1;
		return 0;
	}

	@Override
	protected int confianceVoulue() {
		return 16;
	}

	@Override
	protected double hauteurSelle() {
		return 4.35;
	}

	@Override
	protected double avantSelle() {
		return -0.15;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return new Vector3d(6.0, enVol ? 4.5 : 3.9, 0);
	}

	@Override
	protected boolean peutVoler() {
		return true;
	}

	@Override
	protected double vitesseVol() {
		return 1.35;
	}

	@Override
	protected double porteePouvoir() {
		return 28;
	}

	@Override
	public boolean isImmuneToFire() {
		return false;
	}

	private DamageSource sacre() {
		return DamageSource.causeIndirectMagicDamage(this, this);
	}

	// ------------------------------------------------------------ rayon de soleil
	@Override
	protected void particulesJet(ServerWorld sw, Vector3d p, double r, double t) {
		// un rayon serre, pas un nuage
		sw.spawnParticle(ParticleTypes.END_ROD, p.x, p.y, p.z, 2, 0.12, 0.12, 0.12, 0.01);
		sw.spawnParticle(OR, p.x, p.y, p.z, 2, 0.1 + r * 0.25, 0.1 + r * 0.25, 0.1 + r * 0.25, 0.0);
	}

	@Override
	protected void toucheJet(LivingEntity c) {
		if (c.attackEntityFrom(sacre(), c.isEntityUndead() ? 12 : 6)) {
			c.addPotionEffect(new EffectInstance(Effects.GLOWING, 160, 0));
			if (c.isEntityUndead())
				c.setFire(6);
		}
	}

	@Override
	protected void effetBlocsJet(Vector3d b, Vector3d dir, double portee) {
		// la lumiere ne brule pas les blocs
	}

	// ------------------------------------------------------------ coup d'ailes : eclat aveuglant
	@Override
	protected void particulesFrappe(ServerWorld sw, Vector3d centre) {
		sw.spawnParticle(ParticleTypes.END_ROD, centre.x, centre.y + 1, centre.z, 90, 3.5, 1, 3.5, 0.12);
		sw.spawnParticle(ParticleTypes.CLOUD, centre.x, centre.y, centre.z, 40, 4, 0.5, 4, 0.2);
	}

	@Override
	protected boolean toucheFrappe(LivingEntity c) {
		if (!c.attackEntityFrom(sacre(), c.isEntityUndead() ? 16 : 9))
			return false;
		c.addPotionEffect(new EffectInstance(Effects.BLINDNESS, 80, 0));
		return true;
	}

	// ------------------------------------------------------------ en vol : colonne de lumiere sous lui
	@Override
	protected void particulesPluie(ServerWorld sw, Vector3d c) {
		for (int k = 0; k < 28; k++)
			sw.spawnParticle(k % 2 == 0 ? (IParticleData) OR : ParticleTypes.END_ROD, c.x, c.y - k * 0.85, c.z, 8, 2.6, 0.3, 2.6, 0.0);
		this.world.playSound(null, c.x, c.y, c.z, SoundEvents.BLOCK_BEACON_POWER_SELECT, this.getSoundCategory(), 3.0F, 1.4F);
	}

	@Override
	protected void touchePluie(LivingEntity e) {
		if (e.attackEntityFrom(sacre(), e.isEntityUndead() ? 16 : 8))
			e.addPotionEffect(new EffectInstance(Effects.GLOWING, 160, 0));
	}

	@Override
	protected void haleine(ServerWorld sw, Vector3d b) {
		sw.spawnParticle(ParticleTypes.END_ROD, b.x, b.y + 1.5, b.z, 1, 0.8, 0.6, 0.8, 0.005);
	}

	// ------------------------------------------------------------ aube
	@Override
	protected int reposCapacite() {
		return 900;
	}

	@Override
	protected boolean lancerCapacite(PlayerEntity cavalier) {
		ServerWorld sw = (ServerWorld) this.world;
		for (LivingEntity e : amis(14)) {
			e.heal(e == this ? 40 : 10);
			for (net.minecraft.potion.Effect mal : new net.minecraft.potion.Effect[]{Effects.POISON, Effects.WITHER, Effects.BLINDNESS, Effects.WEAKNESS, Effects.SLOWNESS, Effects.NAUSEA,
					Effects.UNLUCK, Effects.HUNGER, Effects.MINING_FATIGUE})
				e.removePotionEffect(mal);
			e.addPotionEffect(new EffectInstance(Effects.REGENERATION, 160, 0));
			sw.spawnParticle(ParticleTypes.HEART, e.getPosX(), e.getPosYHeight(1.1), e.getPosZ(), 4, 0.5, 0.3, 0.5, 0);
		}
		cavalier.addPotionEffect(new EffectInstance(Effects.NIGHT_VISION, 1200, 0, false, false));
		sw.spawnParticle(ParticleTypes.END_ROD, this.getPosX(), this.getPosYHeight(0.7), this.getPosZ(), 200, 5, 2, 5, 0.1);
		this.playSound(SoundEvents.BLOCK_BEACON_ACTIVATE, 3.0F, 1.3F);
		dire(cavalier, TextFormatting.GOLD + "Aube !");
		return true;
	}

	// ------------------------------------------------------------ sons
	@Override
	public SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_ENDER_DRAGON_AMBIENT;
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_ENDER_DRAGON_HURT;
	}

	@Override
	protected float getSoundPitch() {
		return 1.35F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}

	@Override
	protected float getSoundVolume() {
		return 1.6F;
	}
}
