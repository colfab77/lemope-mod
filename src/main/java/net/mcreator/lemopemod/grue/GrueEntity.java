package net.mcreator.lemopemod.grue;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.ai.goal.RangedAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.CreatureAttribute;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.outils.MeleeSur;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Le peuple des Grues de lumiere (les Gruides) : grands echassiers nobles, maitres de la magie de lumiere.
 * Le metal de leurs plumes dit leur rang : cuivre (le peuple), argent (la noblesse), or (la haute cour).
 * Ils ne s'en prennent pas au joueur de leur propre chef, mais ils chassent les morts-vivants a vue,
 * et toute la colonie defend celui des leurs qu'on frappe. 4 plumages par rang.
 * Modeles faits par outils/grues/fabriquer.py.
 */
public abstract class GrueEntity extends RatTribuEntity {
	public static final int NB_PLUMAGES = 4;
	public static final int CUIVRE = 0, ARGENT = 1, OR = 2;

	private final int metal;

	protected GrueEntity(EntityType<? extends MonsterEntity> type, World world, int metal) {
		super(type, world);
		this.metal = metal;
		this.experienceValue = 8 + metal * 6;
	}

	public int getMetal() {
		return this.metal;
	}

	@Override
	protected int nbVariantes() {
		return NB_PLUMAGES;
	}

	/** Neutres envers les joueurs et les villageois. */
	@Override
	protected boolean agressif() {
		return false;
	}

	static boolean mortVivant(@Nullable Entity e) {
		return e instanceof LivingEntity && ((LivingEntity) e).getCreatureAttribute() == CreatureAttribute.UNDEAD;
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		// ils chassent les morts-vivants (zombies, squelettes, spectres...) a vue
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, MobEntity.class, 10, true, false,
				e -> sauvage() && e instanceof IMob && mortVivant(e)));
	}

	@Override
	public boolean memeCamp(@Nullable Entity e) {
		if (e instanceof GrueEntity && sauvage() && ((GrueEntity) e).sauvage())
			return true;
		if (e instanceof RatTribuEntity && !(e instanceof GrueEntity) && sauvage())
			return false;
		return super.memeCamp(e);
	}

	/** Seules les grues accourent pour defendre l'une des leurs. */
	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		if (agresseur instanceof PlayerEntity && (((PlayerEntity) agresseur).isCreative() || agresseur.isSpectator()))
			return;
		List<GrueEntity> autour = this.world.getEntitiesWithinAABB(GrueEntity.class, this.getBoundingBox().grow(20, 8, 20),
				g -> g != this && g.sauvage() && g.getAttackTarget() == null);
		for (GrueEntity g : autour)
			g.setAttackTarget(agresseur);
	}

	@Override
	public void setAttackTarget(@Nullable LivingEntity cible) {
		boolean nouveau = cible != null && cible != this.getAttackTarget();
		super.setAttackTarget(cible);
		if (nouveau && !this.world.isRemote && sauvage()) {
			this.world.setEntityState(this, ANIM_CRI);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_PARROT_AMBIENT, SoundCategory.HOSTILE, 1.6F, 0.5F);
		}
	}

	@Override
	protected int dureeSpeciale(byte id) {
		return id == ANIM_SORT ? 26 : super.dureeSpeciale(id);
	}

	// ------------------------------------------------------------------ cris d'echassier
	@Override
	protected SoundEvent getAmbientSound() {
		return this.rand.nextInt(3) == 0 ? SoundEvents.ENTITY_PARROT_AMBIENT : null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_PARROT_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_PARROT_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.55F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.08F;
	}

	/** Les grues de la haute cour laissent tomber des eclats de lumiere autour d'elles. */
	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote && this.metal == OR && this.isAlive() && this.rand.nextInt(8) == 0)
			this.world.addParticle(ParticleTypes.END_ROD, this.getPosXRandom(0.6), this.getPosYHeight(0.3 + this.rand.nextDouble() * 0.6),
					this.getPosZRandom(0.6), 0, 0.01, 0);
	}

	/** Essence solaire (pour l'alambic de la magie de lumiere) ; la haute cour donne parfois un cristal d'aube. */
	@Override
	protected void dropSpecialItems(DamageSource source, int looting, boolean recentlyHit) {
		super.dropSpecialItems(source, looting, recentlyHit);
		if (!recentlyHit)
			return;
		if (this.rand.nextInt(4) <= this.metal + looting)
			donner("essence_solaire", 1 + (this.metal == OR ? this.rand.nextInt(2) : 0));
		if (this.metal == OR && this.rand.nextInt(8) <= looting)
			donner("cristal_aube", 1);
	}

	private void donner(String nom, int n) {
		Item it = ForgeRegistries.ITEMS.getValue(new ResourceLocation("lemopemodv2", nom));
		if (it != null && it != Items.AIR)
			this.entityDropItem(new ItemStack(it, n));
	}

	// ================================================================== la lumiere
	/** Degats de lumiere : doubles contre les morts-vivants, qui prennent feu. */
	static void lumiere(LivingEntity lanceur, LivingEntity cible, float degats) {
		boolean mv = mortVivant(cible);
		cible.attackEntityFrom(DamageSource.causeIndirectMagicDamage(lanceur, lanceur), mv ? degats * 2 : degats);
		if (mv)
			cible.setFire(4);
	}

	/** Rayon de lumiere visible entre deux points. */
	static void rayon(ServerWorld w, Vector3d a, Vector3d b) {
		Vector3d d = b.subtract(a);
		int n = Math.max(2, (int) (d.length() * 4));
		for (int i = 0; i <= n; i++) {
			Vector3d p = a.add(d.scale(i / (double) n));
			w.spawnParticle(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0.0);
		}
		w.spawnParticle(ParticleTypes.FIREWORK, b.x, b.y, b.z, 8, 0.2, 0.2, 0.2, 0.05);
	}

	/** Soigne les grues autour (et retire leurs mauvais effets si fort). */
	void soignerLesSiens(double portee, float soin) {
		for (GrueEntity g : this.world.getEntitiesWithinAABB(GrueEntity.class, this.getBoundingBox().grow(portee, 4, portee), g -> g.memeCamp(this) || g == this)) {
			g.heal(soin);
			if (this.world instanceof ServerWorld)
				((ServerWorld) this.world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, g.getPosX(), g.getPosYHeight(0.7), g.getPosZ(), 3, 0.3, 0.3, 0.3, 0);
		}
	}

	// ================================================================== combattants
	static class Frapper extends MeleeSur {
		private final Guerrier g;

		Frapper(Guerrier g, double vitesse) {
			super(g, vitesse, true);
			this.g = g;
		}

		@Override
		protected double getAttackReachSqr(LivingEntity cible) {
			return this.g.portee * this.g.portee + cible.getWidth();
		}
	}

	/**
	 * Corps a corps : Lancier de Cuivre (lance du heron), Gardien d'Argent (glaive et ecu), Paladin d'Or (grande epee).
	 * Leurs armes sont benies : elles brulent les morts-vivants ; le Paladin libere un eclat de lumiere a chaque coup.
	 */
	public static class Guerrier extends GrueEntity {
		private final double portee;
		private final String anim;

		Guerrier(EntityType<? extends MonsterEntity> type, World world, int metal, double portee, String anim) {
			super(type, world, metal);
			this.portee = portee;
			this.anim = anim;
		}

		@Override
		protected String animAttaque() {
			return this.anim;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.2));
		}

		@Override
		public boolean attackEntityAsMob(Entity cible) {
			boolean ok = super.attackEntityAsMob(cible);
			if (ok && mortVivant(cible)) {
				cible.setFire(3 + getMetal() * 2);
				cible.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 2F + getMetal() * 2F);
			}
			if (ok && getMetal() == OR && this.world instanceof ServerWorld) {
				// eclat solaire : les ennemis proches de la cible sont eblouis
				ServerWorld w = (ServerWorld) this.world;
				w.spawnParticle(ParticleTypes.END_ROD, cible.getPosX(), cible.getPosYHeight(0.5), cible.getPosZ(), 20, 0.4, 0.5, 0.4, 0.15);
				AxisAlignedBB zone = cible.getBoundingBox().grow(2.5);
				for (LivingEntity e : w.getEntitiesWithinAABB(LivingEntity.class, zone, e -> e != this && !memeCamp(e) && e != cible))
					if (e == this.getAttackTarget() || mortVivant(e))
						lumiere(this, e, 3F);
				this.world.playSound(null, cible.getPosition(), SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.HOSTILE, 0.8F, 1.8F);
			}
			return ok;
		}
	}

	/**
	 * Mages de lumiere : Scribe de Cuivre (trait de lumiere, soigne les siens), Oracle d'Argent (lance solaire,
	 * egide doree sur les siens), Souverain de l'Aube (colonne de jugement qui frappe tout autour de la cible).
	 * Le sort part a 0,6 s de l'animation « sort », quand les ailes s'abattent vers la cible.
	 */
	public static class Mage extends GrueEntity implements IRangedAttackMob {
		private LivingEntity visee;
		private int lacherDans;
		private int lances;

		Mage(EntityType<? extends MonsterEntity> type, World world, int metal) {
			super(type, world, metal);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			int cadence = getMetal() == OR ? 60 : getMetal() == ARGENT ? 45 : 40;
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 0.9, cadence, 20F));
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			this.world.setEntityState(this, ANIM_SORT);
			this.visee = cible;
			this.lacherDans = 12;
			this.world.playSound(null, this.getPosition(), SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.HOSTILE, 0.8F, 1.6F);
		}

		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || this.lacherDans <= 0 || --this.lacherDans > 0)
				return;
			LivingEntity cible = this.visee;
			this.visee = null;
			if (cible == null || !cible.isAlive() || !this.isAlive() || !(this.world instanceof ServerWorld))
				return;
			ServerWorld w = (ServerWorld) this.world;
			Vector3d depart = this.getPositionVec().add(this.getLookVec().scale(0.8)).add(0, this.getHeight() * 0.72, 0);
			Vector3d bout = cible.getPositionVec().add(0, cible.getHeight() * 0.5, 0);
			this.lances++;
			switch (getMetal()) {
				case CUIVRE :
					rayon(w, depart, bout);
					lumiere(this, cible, 4F);
					if (this.lances % 2 == 0)
						soignerLesSiens(10, 3F);
					this.world.playSound(null, this.getPosition(), SoundEvents.BLOCK_NOTE_BLOCK_CHIME, SoundCategory.HOSTILE, 1F, 1.6F);
					break;
				case ARGENT :
					rayon(w, depart, bout);
					lumiere(this, cible, 7F);
					if (!mortVivant(cible))
						cible.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 40, 0));
					if (this.lances % 3 == 0)
						for (GrueEntity g : w.getEntitiesWithinAABB(GrueEntity.class, this.getBoundingBox().grow(10, 4, 10), g -> g.memeCamp(this) || g == this)) {
							g.addPotionEffect(new EffectInstance(Effects.ABSORPTION, 300, 1));
							w.spawnParticle(ParticleTypes.END_ROD, g.getPosX(), g.getPosYHeight(0.6), g.getPosZ(), 10, 0.4, 0.6, 0.4, 0.02);
						}
					this.world.playSound(null, this.getPosition(), SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.HOSTILE, 1F, 2F);
					break;
				default :
					// Jugement : une colonne de lumiere tombe sur la cible et frappe tout ce qui l'entoure
					for (int i = 0; i < 40; i++)
						w.spawnParticle(ParticleTypes.END_ROD, cible.getPosX() + (this.rand.nextDouble() - 0.5) * 1.6, cible.getPosY() + i * 0.25,
								cible.getPosZ() + (this.rand.nextDouble() - 0.5) * 1.6, 1, 0, -0.05, 0, 0.02);
					w.spawnParticle(ParticleTypes.FIREWORK, cible.getPosX(), cible.getPosY() + 0.2, cible.getPosZ(), 30, 1.2, 0.1, 1.2, 0.1);
					for (LivingEntity e : w.getEntitiesWithinAABB(LivingEntity.class, cible.getBoundingBox().grow(3, 2, 3),
							e -> e != this && !memeCamp(e) && (e == cible || e == this.getAttackTarget() || mortVivant(e))))
						lumiere(this, e, 9F);
					soignerLesSiens(14, 5F);
					this.world.playSound(null, cible.getPosition(), SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.HOSTILE, 1.5F, 1.4F);
					this.world.playSound(null, cible.getPosition(), SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.HOSTILE, 0.6F, 1.8F);
					break;
			}
		}
	}
}
