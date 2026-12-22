package net.mcreator.lemopemod.legendes;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

/**
 * La Tarasque, la bete de la legende provencale : tete de lion, six pattes d'ours, carapace herissee et dard de scorpion.
 * Contrairement aux autres, elle attaque qui s'approche trop... sauf si on lui tend sa nourriture, comme sainte Marthe l'a
 * apaisee. Son haleine brulante empoisonne, son dard passe par-dessus sa carapace et crache le venin devant elle.
 * Cavalier, touche V : Carapace (six secondes presque invulnerable, et qui la frappe se blesse).
 */
public class Tarasque extends DragonPattes {
	private static final RedstoneParticleData VENIN = new RedstoneParticleData(0.55F, 0.75F, 0.12F, 2.0F);
	/** Distance a laquelle elle se jette sur un voyageur. */
	private static final double TERRITOIRE = 14;
	private int carapace;

	public Tarasque(EntityType<? extends Tarasque> type, World world) {
		super(type, world);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.targetSelector.addGoal(6, new NearestAttackableTargetGoal<PlayerEntity>(this, PlayerEntity.class, 10, true, false,
				e -> this.getDistanceSq(e) < TERRITOIRE * TERRITOIRE && !apaisee(e)) {
			@Override
			public boolean shouldExecute() {
				return !isTamed() && getAge() >= ADULTE && super.shouldExecute();
			}
		});
	}

	/** Il lui tend de quoi manger : elle ne l'attaque pas. */
	private boolean apaisee(LivingEntity e) {
		return nourriture(e.getHeldItemMainhand()) > 0 || nourriture(e.getHeldItemOffhand()) > 0;
	}

	@Override
	public String nomFamilier() {
		return "Tarasque";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.GOLDEN_APPLE)
			return 4;
		if (s.getItem() == Items.BEEF || s.getItem() == Items.MUTTON || s.getItem() == Items.PORKCHOP)
			return 2;
		if (s.getItem() == Items.SALMON || s.getItem() == Items.COD || s.getItem() == Items.BREAD)
			return 1;
		return 0;
	}

	@Override
	protected int confianceVoulue() {
		return 18;
	}

	@Override
	protected double hauteurSelle() {
		return 3.8;
	}

	@Override
	protected double avantSelle() {
		return -0.1;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return new Vector3d(5.5, 2.1, 0);
	}

	@Override
	protected double vitesseSol() {
		return 1.5;
	}

	@Override
	protected double saut() {
		return 0.7;
	}

	@Override
	protected double porteePouvoir() {
		return 16;
	}

	@Override
	protected double porteeJet() {
		return 18;
	}

	@Override
	public void livingTick() {
		super.livingTick();
		// sauvage : elle se calme des qu'on lui tend a manger
		LivingEntity cible = this.getAttackTarget();
		if (!this.world.isRemote && !isTamed() && cible instanceof PlayerEntity && this.ticksExisted % 10 == 0 && apaisee(cible)) {
			this.setAttackTarget(null);
			this.setRevengeTarget(null);
			this.getNavigator().clearPath();
		}
	}

	// ------------------------------------------------------------ haleine brulante
	@Override
	protected void particulesJet(ServerWorld sw, Vector3d p, double r, double t) {
		sw.spawnParticle(VENIN, p.x, p.y, p.z, 3, r, r, r, 0.0);
		sw.spawnParticle(ParticleTypes.FLAME, p.x, p.y, p.z, 1, r * 0.6, r * 0.6, r * 0.6, 0.01);
		if (((int) (t * 10)) % 27 == 0)
			sw.spawnParticle(ParticleTypes.LARGE_SMOKE, p.x, p.y, p.z, 1, r, r, r, 0.01);
	}

	@Override
	protected void toucheJet(LivingEntity c) {
		if (c.attackEntityFrom(DamageSource.causeMobDamage(this).setFireDamage(), 7)) {
			c.setFire(4);
			c.addPotionEffect(new EffectInstance(Effects.POISON, 100, 1));
		}
	}

	@Override
	protected void effetBlocsJet(Vector3d b, Vector3d dir, double portee) {
		// l'haleine n'enflamme pas le decor
	}

	// ------------------------------------------------------------ frappe : le dard
	@Override
	protected SoundEvent sonFrappe() {
		return SoundEvents.ENTITY_LLAMA_SPIT;
	}

	@Override
	protected void particulesFrappe(ServerWorld sw, Vector3d centre) {
		// le jet de venin part du dard, au-dessus d'elle, et retombe devant
		Vector3d av = avant();
		Vector3d dard = this.getPositionVec().add(av.scale(1.5 * taille())).add(0, 6.2 * taille(), 0);
		Vector3d chute = this.getPositionVec().add(av.scale(8)).add(0, 0.3, 0);
		for (int i = 0; i <= 14; i++) {
			Vector3d p = dard.add(chute.subtract(dard).scale(i / 14.0));
			sw.spawnParticle(VENIN, p.x, p.y, p.z, 4, 0.2 + i * 0.05, 0.2, 0.2 + i * 0.05, 0.0);
		}
		sw.spawnParticle(VENIN, chute.x, chute.y, chute.z, 60, 3, 0.4, 3, 0.0);
	}

	@Override
	protected boolean toucheFrappe(LivingEntity c) {
		if (!c.attackEntityFrom(DamageSource.causeMobDamage(this), 13))
			return false;
		c.addPotionEffect(new EffectInstance(Effects.POISON, 160, 2));
		return true;
	}

	// ------------------------------------------------------------ carapace
	@Override
	protected int reposCapacite() {
		return 700;
	}

	@Override
	protected boolean lancerCapacite(PlayerEntity cavalier) {
		this.carapace = 120;
		this.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 120, 3));
		cavalier.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 120, 3));
		((ServerWorld) this.world).spawnParticle(ParticleTypes.CRIT, this.getPosX(), this.getPosYHeight(0.8), this.getPosZ(), 80, 2, 0.8, 2, 0.4);
		this.playSound(SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE, 3.0F, 0.6F);
		dire(cavalier, TextFormatting.GOLD + "Carapace !");
		return true;
	}

	@Override
	protected void tickPouvoirs() {
		super.tickPouvoirs();
		if (this.carapace > 0)
			this.carapace--;
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		Entity src = source.getImmediateSource();
		// les epines ne repondent pas aux epines (deux Tarasques en carapace se frapperaient sans fin)
		boolean epines = source instanceof EntityDamageSource && ((EntityDamageSource) source).getIsThornsDamage();
		if (this.carapace > 0 && !epines && !this.world.isRemote && src instanceof LivingEntity && src != this && !estAmi((LivingEntity) src))
			src.attackEntityFrom(DamageSource.causeThornsDamage(this), 8);
		return super.attackEntityFrom(source, amount);
	}

	@Override
	protected float getSoundPitch() {
		return 0.8F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}
}
