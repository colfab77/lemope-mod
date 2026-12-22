package net.mcreator.lemopemod.feuille;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.ZombifiedPiglinEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.monster.EndermanEntity;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.ai.goal.RangedAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.CreatureAttribute;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.gobelin.Gobelin;

import javax.annotation.Nullable;

/**
 * Le peuple des feuilles : une cite-nation noble et polie, plus grande que nous, dans le Jardin des Geants. Ils n'attaquent jamais un
 * voyageur les premiers, chassent les monstres et sont en guerre contre le clan des champignons. Modeles : outils/feuilles/fabriquer.py.
 */
public abstract class Feuillu extends Combattant {
	static final IParticleData FEUILLES = new BlockParticleData(ParticleTypes.BLOCK, Blocks.OAK_LEAVES.getDefaultState());
	static final RedstoneParticleData VIE = new RedstoneParticleData(0.45F, 1.0F, 0.4F, 1.3F);
	private static final float VIE_MAX_CHASSEE = 60;

	protected Feuillu(EntityType<? extends MonsterEntity> type, World world, double hanche, int experience) {
		super(type, world, hanche, experience);
	}

	@Override
	public String nomFamilier() {
		return "Ton garde des feuilles";
	}

	static boolean feuillage(@Nullable Entity e) {
		return e instanceof Feuillu || e instanceof MontureFeuille;
	}

	@Override
	protected boolean duPeuple(@Nullable Entity e) {
		return feuillage(e);
	}

	@Override
	protected boolean agressif() {
		return false;
	}

	/** On peut dormir pres d'eux, sauf s'ils sont en colere contre le dormeur. */
	@Override
	public boolean func_230292_f_(PlayerEntity joueur) {
		return this.getAttackTarget() == joueur;
	}

	/** Leurs ennemis : champignons, gobelins, et les monstres courants (pas ceux qui explosent ou appellent une horde). */
	private boolean aChasser(LivingEntity e) {
		if (!sauvage())
			return false;
		if (e instanceof RatTribuEntity)
			return e instanceof Champignon || e instanceof Gobelin;
		return e instanceof IMob && !(e instanceof CreeperEntity) && !(e instanceof EndermanEntity) && !(e instanceof ZombifiedPiglinEntity)
				&& e.getMaxHealth() <= VIE_MAX_CHASSEE
				&& (e.getCreatureAttribute() == CreatureAttribute.UNDEAD || "minecraft".equals(EntityType.getKey(e.getType()).getNamespace()));
	}

	/** Leurs sorts ne blessent jamais un passant ni une bete paisible. */
	@Override
	protected boolean ennemi(LivingEntity l) {
		return super.ennemi(l) && (l == getAttackTarget() || aChasser(l) || l instanceof MobEntity && feuillage(((MobEntity) l).getAttackTarget()));
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, MobEntity.class, 10, true, false, this::aChasser));
	}

	/** Les plantes ne craignent pas l'eau mais brulent bien. */
	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		return super.attackEntityFrom(source, source.isFireDamage() ? amount * 1.5F : amount);
	}

	// ------------------------------------------------------------------ sons : bruissements et voix douces
	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_WANDERING_TRADER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_WANDERING_TRADER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_WANDERING_TRADER_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 1.25F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.1F;
	}

	@Override
	public int getTalkInterval() {
		return 400;
	}

	// ================================================================== Garde-lance : bouclier-feuille, estoc de loin
	public static class Lancier extends Feuillu {
		public Lancier(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 1.07, 8);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.15));
		}

		@Override
		protected int dureeAttaque() {
			return 16;
		}

		@Override
		protected int delaiCoup() {
			return 8;
		}

		@Override
		protected int cadence() {
			return 26;
		}

		@Override
		protected double allonge() {
			return 3.4;
		}

		@Override
		protected int chanceMonture() {
			return 4;
		}

		@Override
		protected EntityType<? extends MontureFeuille> monture() {
			return PeupleFeuilles.araignee;
		}

		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			return super.attackEntityFrom(source, pare(source, 0.45F) ? amount * 0.25F : amount);
		}
	}

	// ================================================================== Duelliste : lame-feuille, fente eclair et revers
	public static class Duelliste extends Feuillu {
		private int prochaineFente = 40;
		private int revers;

		public Duelliste(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 1.07, 12);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.3));
		}

		@Override
		protected int dureeAttaque() {
			return 12;
		}

		@Override
		protected int delaiCoup() {
			return 5;
		}

		@Override
		protected int cadence() {
			return 17;
		}

		@Override
		protected double allonge() {
			return 2.8;
		}

		@Override
		protected int dureeSpeciale(byte id) {
			return id == ANIM_TIR ? 19 : super.dureeSpeciale(id);
		}

		@Override
		protected int chanceMonture() {
			return 5;
		}

		@Override
		protected EntityType<? extends MontureFeuille> monture() {
			return PeupleFeuilles.scolopendre;
		}

		@Override
		public void livingTick() {
			super.livingTick();
			LivingEntity c = this.getAttackTarget();
			if (this.world.isRemote || !this.isAlive() || c == null)
				return;
			if (this.revers > 0 && --this.revers == 0 && aPortee(c, 1.2)) {
				c.hurtResistantTime = 0;
				if (c.attackEntityFrom(DamageSource.causeMobDamage(this), force() * 0.7F))
					repousser(c, 0.6, 0.3);
				this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 1F, 1.2F);
			}
			double d = this.getDistance(c);
			if (this.ticksExisted < this.prochaineFente || enGeste() || this.isPassenger() || d < 3.2 || d > 8 || !this.isOnGround() || !this.canEntityBeSeen(c))
				return;
			this.prochaineFente = this.ticksExisted + 90;
			preparer(c, ANIM_TIR, 7);
			Vector3d v = c.getPositionVec().subtract(this.getPositionVec()).normalize().scale(Math.min(1.4, d * 0.22));
			this.setMotion(v.x, 0.22, v.z);
			particules(FEUILLES, this.getPosX(), this.getPosY() + 0.5, this.getPosZ(), 14, 0.4, 0.4, 0.1);
		}

		@Override
		protected void lacher(byte anim, LivingEntity cible) {
			if (anim == ANIM_TIR && aPortee(cible, 1.4)) {
				this.attackEntityAsMob(cible);
				this.revers = 5;
			}
		}
	}

	// ================================================================== Tireur : sarbacane, fleche qui endort
	public static class Tireur extends Feuillu implements IRangedAttackMob {
		public Tireur(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 1.02, 8);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.1, 38, 18F));
		}

		@Override
		protected int chanceMonture() {
			return 3;
		}

		@Override
		protected EntityType<? extends MontureFeuille> monture() {
			return PeupleFeuilles.moineau;
		}

		@Override
		protected boolean aDistance(LivingEntity c) {
			return this.getDistanceSq(c) < 14 * 14;
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			if (aPortee(cible, 0))
				frapper(cible);
			else
				preparer(cible, ANIM_TIR_ARC, 15);
		}

		@Override
		protected void lacher(byte anim, LivingEntity cible) {
			if (!this.canEntityBeSeen(cible))
				return;
			ArrowEntity a = new ArrowEntity(this.world, this);
			a.setDamage(1.6);
			a.addEffect(new EffectInstance(Effects.SLOWNESS, 80, 2));
			a.addEffect(new EffectInstance(Effects.WEAKNESS, 80, 0));
			a.pickupStatus = AbstractArrowEntity.PickupStatus.DISALLOWED;
			double dx = cible.getPosX() - this.getPosX(), dy = cible.getPosYHeight(0.4) - a.getPosY(), dz = cible.getPosZ() - this.getPosZ();
			a.shoot(dx, dy + MathHelper.sqrt(dx * dx + dz * dz) * 0.1, dz, 2.2F, 3.0F);
			this.world.addEntity(a);
			this.playSound(SoundEvents.ENTITY_LLAMA_SPIT, 1F, 1.6F);
		}
	}

	// ================================================================== Mage de la vie : racines, soins, et une fiole de seve pour les voyageurs
	public static class Mage extends Feuillu implements IRangedAttackMob {
		private static final String DERNIERE_SEVE = "lemope_seve_de_vie";
		private static final int ATTENTE = 20 * 60 * 5;
		private int prochainSoin = 40;

		public Mage(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 0, 16);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 0.95, 60, 14F));
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			if (!enGeste())
				preparer(cible, ANIM_SORT, 14);
		}

		/** Des racines jaillissent sous l'ennemi et le tiennent sur place. */
		@Override
		protected void lacher(byte anim, LivingEntity cible) {
			if (cible != this && this.canEntityBeSeen(cible))
				racines(this, cible, 6.0F);
			else
				soigner();
		}

		private boolean blesse(LivingEntity l) {
			return l.getHealth() < l.getMaxHealth() - 1;
		}

		private void soigner() {
			for (RatTribuEntity r : siens(12))
				if (blesse(r) && !(r instanceof ReineFleur)) {
					r.heal(6.0F);
					particules(ParticleTypes.HAPPY_VILLAGER, r.getPosX(), r.getPosYHeight(0.6), r.getPosZ(), 8, 0.4, 0.5, 0);
				}
			// il soigne aussi les voyageurs, sauf celui qui a frappe l'un des siens
			for (PlayerEntity p : this.world.getEntitiesWithinAABB(PlayerEntity.class, this.getBoundingBox().grow(10, 4, 10), p -> !epargne(p) && blesse(p)))
				if (sauvage() && !enColereContre(p)) {
					p.heal(3.0F);
					particules(ParticleTypes.HAPPY_VILLAGER, p.getPosX(), p.getPosYHeight(0.6), p.getPosZ(), 8, 0.4, 0.5, 0);
				}
			this.playSound(SoundEvents.BLOCK_BEACON_AMBIENT, 1F, 1.8F);
		}

		private boolean enColereContre(PlayerEntity p) {
			for (RatTribuEntity r : siens(16))
				if (r.getAttackTarget() == p || r.getRevengeTarget() == p)
					return true;
			return false;
		}

		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || !this.isAlive() || --this.prochainSoin > 0)
				return;
			this.prochainSoin = 100;
			boolean besoin = false;
			for (RatTribuEntity r : siens(12))
				besoin |= blesse(r);
			for (PlayerEntity p : this.world.getEntitiesWithinAABB(PlayerEntity.class, this.getBoundingBox().grow(10, 4, 10), p -> !epargne(p)))
				besoin |= blesse(p) && !enColereContre(p);
			if (!besoin)
				return;
			if (this.getAttackTarget() != null)
				soigner(); // en plein combat, sans interrompre ses racines
			else if (!enGeste())
				preparer(this, ANIM_SORT, 14);
		}

		/** Clic droit a main vide : une fiole de seve de vie, toutes les cinq minutes. */
		@Override
		public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
			if (!sauvage() || !joueur.getHeldItem(main).isEmpty() || main != Hand.MAIN_HAND || !this.isAlive())
				return super.func_230254_b_(joueur, main);
			if (!this.world.isRemote)
				offrir(joueur);
			return ActionResultType.func_233537_a_(this.world.isRemote);
		}

		private void offrir(PlayerEntity joueur) {
			CompoundNBT memoire = joueur.getPersistentData();
			long temps = this.world.getGameTime(), ecoule = temps - memoire.getLong(DERNIERE_SEVE);
			String texte;
			if (this.getAttackTarget() != null || enColereContre(joueur))
				texte = TextFormatting.GOLD + "Le mage de la vie ne t'écoute pas : on se bat !";
			else if (memoire.contains(DERNIERE_SEVE) && ecoule >= 0 && ecoule < ATTENTE)
				texte = TextFormatting.GOLD + "La sève monte lentement. " + TextFormatting.WHITE + "Reviens dans " + (1 + (ATTENTE - ecoule) / 1200) + " min.";
			else {
				memoire.putLong(DERNIERE_SEVE, temps);
				this.getLookController().setLookPositionWithEntity(joueur, 60F, 60F);
				this.world.setEntityState(this, ANIM_SORT);
				this.world.playSound(null, this.getPosition(), SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.NEUTRAL, 1F, 1.2F);
				ItemStack fiole = new ItemStack(PeupleFeuilles.seve);
				if (!joueur.inventory.addItemStackToInventory(fiole))
					joueur.dropItem(fiole, false);
				texte = TextFormatting.GREEN + "Le mage t'offre une fiole de sève de vie. " + TextFormatting.WHITE + "Que tes racines soient profondes, voyageur.";
			}
			joueur.sendStatusMessage(new StringTextComponent(texte), true);
		}
	}

	/** Racines : degats de magie et cible clouee au sol deux secondes. */
	static void racines(Feuillu f, LivingEntity cible, float degats) {
		if (!(f.world instanceof ServerWorld))
			return;
		Vector3d c = cible.getPositionVec();
		BlockParticleData terre = new BlockParticleData(ParticleTypes.BLOCK, Blocks.OAK_LOG.getDefaultState());
		for (int i = 0; i < 10; i++) {
			double a = i * Math.PI / 5;
			for (double h = 0; h < 1.4; h += 0.35)
				f.particules(h < 0.7 ? terre : VIE, c.x + Math.cos(a + h) * (0.9 - h * 0.4), c.y + h, c.z + Math.sin(a + h) * (0.9 - h * 0.4), 1, 0.02, 0.02, 0);
		}
		f.world.playSound(null, cible.getPosition(), SoundEvents.BLOCK_ROOTS_BREAK, SoundCategory.HOSTILE, 1.4F, 0.6F);
		if (cible.attackEntityFrom(DamageSource.causeIndirectMagicDamage(f, f), degats))
			cible.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 40, 5));
	}
}
