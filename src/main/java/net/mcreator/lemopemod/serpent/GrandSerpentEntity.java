package net.mcreator.lemopemod.serpent;

import net.mcreator.lemopemod.Lemopemodv2ModElements;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.IParticleData;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.ai.goal.OwnerHurtTargetGoal;
import net.minecraft.entity.ai.goal.OwnerHurtByTargetGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.Pose;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.Item;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.merchant.villager.AbstractVillagerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.entity.AgeableEntity;

import net.mcreator.lemopemod.legendes.OeufsDragons;
import net.mcreator.lemopemod.legendes.DragonPattes;
import net.mcreator.lemopemod.dragon.DragonTouches;

import javax.annotation.Nullable;

import java.util.UUID;
import java.util.EnumSet;

/**
 * Les grands serpents : a sonnette (Egypte), a plumes (volant), basilic, des glaces (bleu ou rouge) et a collerette.
 * Morsure au contact, et un pouvoir par espece (voir {@link #pouvoir}). Seul le basilic attaque a vue ;
 * les autres previennent (posture de menace) puis attaquent si on reste trop pres ou si on les frappe.
 * Vaincu, un sauvage laisse son oeuf : le petit qui en sort est apprivoise, grandit et defend son maitre.
 * Adulte et selle, son maitre le monte : voir {@link Monture}.
 */
public class GrandSerpentEntity extends TameableEntity implements IAnimatable {
	private static final DataParameter<Integer> VARIANTE = EntityDataManager.createKey(GrandSerpentEntity.class, DataSerializers.VARINT);
	/** 0 rien, 1 morsure, 2 pouvoir. */
	private static final DataParameter<Integer> ATTAQUE = EntityDataManager.createKey(GrandSerpentEntity.class, DataSerializers.VARINT);
	private static final DataParameter<Boolean> MENACE = EntityDataManager.createKey(GrandSerpentEntity.class, DataSerializers.BOOLEAN);

	private static final DataParameter<Integer> AGE = EntityDataManager.createKey(GrandSerpentEntity.class, DataSerializers.VARINT);
	/** Rester sur place (ordre du maitre). */
	private static final DataParameter<Boolean> RESTE = EntityDataManager.createKey(GrandSerpentEntity.class, DataSerializers.BOOLEAN);
	private static final DataParameter<Boolean> SELLE = EntityDataManager.createKey(GrandSerpentEntity.class, DataSerializers.BOOLEAN);
	/** Capacite de monture en cours, voir {@link Monture}. */
	private static final DataParameter<Integer> ETAT = EntityDataManager.createKey(GrandSerpentEntity.class, DataSerializers.VARINT);
	/** Age adulte, en ticks (20 minutes ; la viande accelere). */
	private static final int ADULTE = 24000;
	private static final UUID CROISSANCE = UUID.fromString("5d0f0c52-7c0b-4e0e-9f0e-3a4a3c1d7b11");

	private static final int DUREE_MORSURE = 18, DUREE_POUVOIR = 40;
	private static final RedstoneParticleData VENIN = new RedstoneParticleData(0.6F, 1.0F, 0.2F, 1.4F);
	private static final RedstoneParticleData SABLE = new RedstoneParticleData(0.95F, 0.75F, 0.3F, 1.6F);
	private static final RedstoneParticleData JADE = new RedstoneParticleData(0.2F, 0.95F, 0.7F, 1.4F);
	private static final RedstoneParticleData GIVRE = new RedstoneParticleData(0.7F, 0.92F, 1.0F, 1.5F);
	private static final RedstoneParticleData ROUGE = new RedstoneParticleData(0.9F, 0.12F, 0.15F, 1.6F);

	public final Espece espece;
	final Monture monture = new Monture(this);
	private final AnimationFactory factory = new AnimationFactory(this);
	private int tempsAttaque;
	private int reposMorsure;
	private int reposPouvoir = 60;
	/** Temps passe par un joueur trop pres d'un serpent en posture de menace. */
	private int patience;

	public GrandSerpentEntity(EntityType<? extends GrandSerpentEntity> type, World world, Espece espece) {
		super(type, world);
		this.espece = espece;
		this.stepHeight = 1.6F;
		this.experienceValue = 40;
		if (espece.vole)
			this.setNoGravity(true);
		// registerGoals() est appele par le constructeur parent, avant que l'espece soit connue : les buts sont donc poses ici
		if (world != null && !world.isRemote())
			this.buts();
	}

	private void buts() {
		this.goalSelector.addGoal(0, new SwimGoal(this));
		this.goalSelector.addGoal(1, new Combat(this));
		this.goalSelector.addGoal(3, new Suivre(this));
		if (this.espece.vole)
			this.goalSelector.addGoal(5, new Planer(this));
		else
			this.goalSelector.addGoal(5, new WaterAvoidingRandomWalkingGoal(this, 0.7) {
				@Override
				public boolean shouldExecute() {
					return !reste() && super.shouldExecute();
				}
			});
		this.goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 14.0F));
		this.goalSelector.addGoal(7, new LookRandomlyGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
		if (this.espece.agressif)
			this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<PlayerEntity>(this, PlayerEntity.class, true) {
				@Override
				public boolean shouldExecute() {
					return !isTamed() && super.shouldExecute();
				}
			});
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(VARIANTE, 0);
		this.dataManager.register(ATTAQUE, 0);
		this.dataManager.register(MENACE, false);
		this.dataManager.register(AGE, ADULTE);
		this.dataManager.register(RESTE, false);
		this.dataManager.register(SELLE, false);
		this.dataManager.register(ETAT, 0);
	}

	// ------------------------------------------------------------------ compagnon : age, ordres, soins

	public int getAge() {
		return this.dataManager.get(AGE);
	}

	/** 0 a l'eclosion, ADULTE ensuite ; vie et force suivent. */
	public void setAge(int age) {
		this.dataManager.set(AGE, MathHelper.clamp(age, 0, ADULTE));
		if (this.world.isRemote)
			return;
		double f = 0.2 + 0.8 * getAge() / ADULTE;
		this.grandir(this.getAttribute(Attributes.MAX_HEALTH), f);
		this.grandir(this.getAttribute(Attributes.ATTACK_DAMAGE), f);
		if (this.getHealth() > this.getMaxHealth())
			this.setHealth(this.getMaxHealth());
	}

	private void grandir(@Nullable ModifiableAttributeInstance a, double f) {
		if (a == null)
			return;
		a.removeModifier(CROISSANCE);
		if (f < 1)
			a.applyNonPersistentModifier(new AttributeModifier(CROISSANCE, "croissance", f - 1, AttributeModifier.Operation.MULTIPLY_TOTAL));
	}

	/** Echelle du modele et de la boite : un petit fait 15 % de l'adulte. */
	public float taille() {
		return 0.15F + 0.85F * getAge() / ADULTE;
	}

	@Override
	public EntitySize getSize(Pose pose) {
		if (this.getEtat() == Monture.PLONGE)
			return EntitySize.fixed(0.9F, 0.9F);
		return super.getSize(pose).scale(this.taille());
	}

	@Override
	public void notifyDataManagerChange(DataParameter<?> cle) {
		super.notifyDataManagerChange(cle);
		if (AGE.equals(cle) || ETAT.equals(cle))
			this.recalculateSize();
	}

	private boolean reste() {
		return this.dataManager.get(RESTE);
	}

	static void dire(PlayerEntity j, String texte) {
		j.sendStatusMessage(new StringTextComponent(texte), true);
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		ItemStack s = joueur.getHeldItem(main);
		if (!this.isTamed()) {
			if (!this.world.isRemote && main == Hand.MAIN_HAND && s.isEmpty())
				dire(joueur, "Un serpent sauvage ne s'apprivoise pas. Vaincs-le : le petit né de son œuf sera à toi.");
			return super.func_230254_b_(joueur, main);
		}
		if (!this.isOwner(joueur))
			return super.func_230254_b_(joueur, main);
		boolean viande = s.getItem().getFood() != null && s.getItem().getFood().isMeat();
		if (viande && (getAge() < ADULTE || this.getHealth() < this.getMaxHealth())) {
			if (!this.world.isRemote) {
				if (!joueur.abilities.isCreativeMode)
					s.shrink(1);
				boolean petit = getAge() < ADULTE;
				setAge(getAge() + ADULTE / 16);
				this.heal(12);
				this.playSound(SoundEvents.ENTITY_GENERIC_EAT, 1.2F, 0.6F);
				this.world.setEntityState(this, (byte) 7);
				if (petit)
					dire(joueur, getAge() >= ADULTE ? "Ton serpent est adulte !" : "Ton serpent grandit : " + getAge() * 100 / ADULTE + " %");
			}
			return ActionResultType.func_233537_a_(this.world.isRemote);
		}
		if (s.getItem() == Items.SADDLE && !estSelle()) {
			if (!this.world.isRemote) {
				if (getAge() < ADULTE)
					dire(joueur, "Trop petit pour une selle : il faut qu'il soit adulte (" + getAge() * 100 / ADULTE + " %).");
				else {
					if (!joueur.abilities.isCreativeMode)
						s.shrink(1);
					this.dataManager.set(SELLE, true);
					this.playSound(SoundEvents.ENTITY_HORSE_SADDLE, 1.0F, 0.7F);
					dire(joueur, "Ton serpent est sellé. Main vide : tu montes. Accroupi, main vide : il attend ou te suit.");
				}
			}
			return ActionResultType.func_233537_a_(this.world.isRemote);
		}
		if (s.getItem() == Items.SHEARS && estSelle() && joueur.isSneaking()) {
			if (!this.world.isRemote) {
				this.dataManager.set(SELLE, false);
				this.removePassengers();
				this.entityDropItem(Items.SADDLE);
			}
			return ActionResultType.func_233537_a_(this.world.isRemote);
		}
		if (s.isEmpty() && main == Hand.MAIN_HAND && estSelle() && !joueur.isSneaking()) {
			if (!this.world.isRemote && !this.isBeingRidden()) {
				joueur.rotationYaw = this.rotationYaw;
				this.dataManager.set(RESTE, false);
				joueur.startRiding(this);
				dire(joueur, "Clic droit ou R : son pouvoir. V : " + this.espece.capacite());
			}
			return ActionResultType.func_233537_a_(this.world.isRemote);
		}
		if (s.isEmpty() && main == Hand.MAIN_HAND) {
			if (!this.world.isRemote) {
				this.dataManager.set(RESTE, !reste());
				this.getNavigator().clearPath();
				this.setAttackTarget(null);
				dire(joueur, reste() ? "Ton serpent t'attend ici." : "Ton serpent te suit.");
			}
			return ActionResultType.func_233537_a_(this.world.isRemote);
		}
		return super.func_230254_b_(joueur, main);
	}

	/** Il epargne son maitre et ses autres betes. */
	boolean ami(LivingEntity c) {
		return this.isTamed() && (this.isOwner(c) || this.isPassenger(c) || c instanceof TameableEntity && ((TameableEntity) c).isTamed() && this.getOwnerId() != null
				&& this.getOwnerId().equals(((TameableEntity) c).getOwnerId()));
	}

	@Override
	public boolean shouldAttackEntity(LivingEntity cible, LivingEntity maitre) {
		return !ami(cible);
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float degats) {
		Entity e = source.getTrueSource();
		if (source != DamageSource.OUT_OF_WORLD && (this.getEtat() == Monture.PLONGE || this.getEtat() == Monture.MUE))
			return false;
		if (source == DamageSource.IN_WALL || e instanceof LivingEntity && ami((LivingEntity) e))
			return false;
		return super.attackEntityFrom(source, degats);
	}

	@Override
	public boolean isBreedingItem(ItemStack s) {
		return false;
	}

	@Override
	@Nullable
	public AgeableEntity func_241840_a(ServerWorld w, AgeableEntity autre) {
		return null;
	}

	@Override
	protected void dropSpecialItems(DamageSource source, int butin, boolean parJoueur) {
		super.dropSpecialItems(source, butin, parJoueur);
		Item oeuf = OeufsDragons.oeufDe(this.getType());
		if (!this.isTamed() && parJoueur && oeuf != null)
			this.entityDropItem(oeuf);
	}

	public int getVariante() {
		return MathHelper.clamp(this.dataManager.get(VARIANTE), 0, this.espece.variantes - 1);
	}

	public int getAttaque() {
		return this.dataManager.get(ATTAQUE);
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulte, SpawnReason raison, ILivingEntityData data,
			CompoundNBT nbt) {
		this.dataManager.set(VARIANTE, this.rand.nextInt(this.espece.variantes));
		if (raison != SpawnReason.NATURAL && raison != SpawnReason.CHUNK_GENERATION)
			this.getPersistentData().putBoolean(DragonPattes.POSE, true);
		return super.onInitialSpawn(world, difficulte, raison, data, nbt);
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Variante", this.getVariante());
		nbt.putInt("AgeSerpent", this.getAge());
		nbt.putBoolean("Reste", this.reste());
		nbt.putBoolean("Selle", this.estSelle());
		nbt.putBoolean("Mue", this.getEtat() == Monture.MUE);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.dataManager.set(VARIANTE, nbt.getInt("Variante"));
		this.setAge(nbt.contains("AgeSerpent") ? nbt.getInt("AgeSerpent") : ADULTE);
		this.dataManager.set(RESTE, nbt.getBoolean("Reste"));
		this.dataManager.set(SELLE, nbt.getBoolean("Selle"));
		if (nbt.getBoolean("Mue"))
			this.setEtat(Monture.MUE);
	}

	// ------------------------------------------------------------------ vie de tous les jours

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote() || this.getHealth() <= 0)
			return;
		this.monture.tick();
		if (!this.isAlive() || this.getEtat() == Monture.MUE)
			return;
		if (this.isBeingRidden()) {
			this.setAttackTarget(null);
			this.fallDistance = 0;
		}
		if (this.reposMorsure > 0)
			this.reposMorsure--;
		if (this.reposPouvoir > 0)
			this.reposPouvoir--;
		if (this.getAttaque() != 0)
			this.suivreAttaque();
		if (this.ticksExisted % 10 == 0)
			this.surveiller();
		if (getAge() < ADULTE && this.ticksExisted % 20 == 0)
			setAge(getAge() + 20);
		if (this.isTamed() && this.ticksExisted % 40 == 0 && this.hurtTime == 0 && this.getAttackTarget() == null)
			this.heal(2);
		if (this.ticksExisted % 200 == 100 && this.enSurnombre())
			this.remove();
	}

	/** Trop de serpents dans le coin (mondes deja peuples) : celui-ci s'en va, loin des regards. */
	private boolean enSurnombre() {
		if (this.isTamed() || this.hasCustomName() || this.getLeashed() || this.isPassenger() || this.getAttackTarget() != null
				|| this.getPersistentData().getBoolean(DragonPattes.POSE))
			return false;
		PlayerEntity proche = this.world.getClosestPlayer(this, -1);
		return proche != null && this.getDistanceSq(proche) > 48 * 48 && !this.world
				.getEntitiesWithinAABB(GrandSerpentEntity.class, this.getBoundingBox().grow(DragonPattes.ECART), s -> s != this && s.isAlive() && !s.isTamed()).isEmpty();
	}

	/** Posture de menace quand un joueur approche ; s'il reste trop pres plus de quatre secondes, le serpent attaque. */
	private void surveiller() {
		LivingEntity proie = this.getAttackTarget();
		if (proie != null && (!proie.isAlive() || this.getDistance(proie) > 36))
			this.setAttackTarget(null);
		boolean menace = this.getAttackTarget() != null;
		if (!menace && !this.espece.vole && !this.isTamed()) {
			PlayerEntity j = this.world.getClosestPlayer(this.getPosX(), this.getPosY(), this.getPosZ(), 11, true);
			menace = j != null && this.canEntityBeSeen(j);
			if (menace) {
				if (this.ticksExisted % 40 == 0 && this.espece == Espece.SONNETTE)
					this.playSound(Lemopemodv2ModElements.sounds.get(new ResourceLocation("lemopemodv2", "sonnette_serpent")), 1.4F, 0.9F);
				this.patience = this.getDistance(j) < 5 + this.getWidth() / 2 ? this.patience + 10 : Math.max(0, this.patience - 5);
				if (this.patience > 80) {
					this.patience = 0;
					this.setAttackTarget(j);
				}
			} else
				this.patience = 0;
		}
		if (menace != this.dataManager.get(MENACE)) {
			this.dataManager.set(MENACE, menace);
			if (menace)
				this.playSound(SoundEvents.ENTITY_CAT_HISS, 1.8F, 0.5F);
		}
	}

	// ------------------------------------------------------------------ attaques

	private void lancer(int attaque) {
		this.dataManager.set(ATTAQUE, attaque);
		this.tempsAttaque = 0;
		if (attaque == 1) {
			this.reposMorsure = this.isBeingRidden() ? 14 : 30;
			this.playSound(SoundEvents.ENTITY_CAT_HISS, 1.4F, 0.6F);
		} else {
			this.reposPouvoir = this.isBeingRidden() ? 120 : 160 + this.rand.nextInt(80);
			this.playSound(this.espece == Espece.PLUMES ? SoundEvents.ENTITY_PHANTOM_AMBIENT : SoundEvents.ENTITY_RAVAGER_ROAR, 1.6F, 0.8F);
		}
	}

	private void suivreAttaque() {
		this.tempsAttaque++;
		LivingEntity cible = this.getAttackTarget();
		if (cible != null)
			this.faceEntity(cible, 20, 30);
		if (this.getAttaque() == 1) {
			if (this.tempsAttaque == 8 && cible != null && this.aPortee(cible, 1.5))
				this.mordre(cible);
			if (this.tempsAttaque >= DUREE_MORSURE)
				this.dataManager.set(ATTAQUE, 0);
		} else {
			if (this.tempsAttaque >= 12 && this.tempsAttaque <= 34)
				this.pouvoir((ServerWorld) this.world, this.tempsAttaque);
			if (this.tempsAttaque >= DUREE_POUVOIR)
				this.dataManager.set(ATTAQUE, 0);
		}
	}

	private boolean aPortee(LivingEntity c, double marge) {
		return this.getDistance(c) - this.getWidth() / 2 - c.getWidth() / 2 < 3.2 + marge;
	}

	void mordre(LivingEntity c) {
		if (!this.attackEntityAsMob(c))
			return;
		this.playSound(SoundEvents.ENTITY_EVOKER_FANGS_ATTACK, 1.2F, 0.8F);
		switch (this.espece) {
			case SONNETTE :
				c.addPotionEffect(new EffectInstance(Effects.POISON, 100, 0));
				break;
			case BASILIC :
				c.addPotionEffect(new EffectInstance(Effects.POISON, 140, 1));
				break;
			case GLACE :
			case COLLERETTE :
				c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 80, 1));
				break;
			default :
				break;
		}
	}

	/** Position de la gueule. */
	Vector3d bouche() {
		if (this.isBeingRidden())
			return this.getPositionVec().add(Vector3d.fromPitchYaw(0, this.renderYawOffset).scale(this.espece.selleDevant + 2.6)).add(0, this.espece.selleHaut - 0.3, 0);
		Vector3d avant = Vector3d.fromPitchYaw(0, this.renderYawOffset);
		return this.getPositionVec().add(avant.scale(this.espece.boucheDevant * this.taille())).add(0, this.espece.boucheHaut * this.taille(), 0);
	}

	/**
	 * Pouvoirs : a sonnette, souffle de sable brulant qui aveugle ; a plumes, bourrasque qui repousse et souleve ;
	 * basilic, regard qui petrifie ceux qui le regardent ; des glaces, souffle de givre ; a collerette, vague de froid tout autour.
	 */
	private void pouvoir(ServerWorld sw, int t) {
		switch (this.espece) {
			case SONNETTE :
				this.souffle(sw, t, 13, SABLE, ParticleTypes.FLAME, c -> {
					if (c.attackEntityFrom(DamageSource.causeMobDamage(this), degatsPouvoir(5))) {
						c.setFire(3);
						c.addPotionEffect(new EffectInstance(Effects.BLINDNESS, 60, 0));
					}
				});
				break;
			case PLUMES :
				this.souffle(sw, t, 15, JADE, ParticleTypes.CLOUD, c -> {
					if (c.attackEntityFrom(DamageSource.causeMobDamage(this), degatsPouvoir(5))) {
						Vector3d d = c.getPositionVec().subtract(this.getPositionVec()).normalize();
						c.setMotion(d.x * 1.1, 0.75, d.z * 1.1);
						c.velocityChanged = true;
					}
				});
				break;
			case BASILIC :
				this.regard(sw, t);
				break;
			case GLACE :
				this.souffle(sw, t, 13, GIVRE, ParticleTypes.ITEM_SNOWBALL, c -> {
					if (c.attackEntityFrom(DamageSource.causeMobDamage(this), degatsPouvoir(5)))
						c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 100, 2));
				});
				break;
			default :
				this.vague(sw, t);
				break;
		}
	}

	private interface Touche {
		void sur(LivingEntity c);
	}

	/** Cible legitime d'une attaque de zone : la cible du moment, ou un joueur non creatif. */
	boolean vise(LivingEntity c) {
		if (c == this || !c.isAlive() || ami(c) || c instanceof GrandSerpentEntity && c != this.getAttackTarget())
			return false;
		if (c instanceof PlayerEntity && (((PlayerEntity) c).isCreative() || c.isSpectator()))
			return false;
		if (this.isBeingRidden())
			return !(c instanceof PlayerEntity) && !(c instanceof AbstractVillagerEntity) && !(c instanceof TameableEntity && ((TameableEntity) c).isTamed());
		return c == this.getAttackTarget() || (this.isTamed() ? c instanceof IMob : c instanceof PlayerEntity);
	}

	/** Pour les pouvoirs de zone du cavalier : seulement ce qui est hostile. */
	boolean viseZone(LivingEntity c) {
		return c != this && c.isAlive() && !ami(c) && !(c instanceof PlayerEntity) && !(c instanceof TameableEntity && ((TameableEntity) c).isTamed())
				&& (c instanceof IMob || c instanceof MobEntity && ((MobEntity) c).getAttackTarget() != null);
	}

	/** Degats du pouvoir : plus forts quand le maitre le dirige. */
	private float degatsPouvoir(float seul) {
		return this.isBeingRidden() ? seul * 2.2F : seul;
	}

	/** Souffle en cone depuis la gueule, vers la cible ; touche toutes les demi-secondes. */
	private void souffle(ServerWorld sw, int t, double portee, IParticleData a, IParticleData b, Touche touche) {
		Vector3d o = this.bouche();
		LivingEntity cible = this.getAttackTarget();
		Entity cavalier = this.getControllingPassenger();
		Vector3d dir = cavalier != null ? cavalier.getLookVec() : cible != null ? cible.getPositionVec().add(0, cible.getHeight() * 0.5, 0).subtract(o).normalize()
				: Vector3d.fromPitchYaw(15, this.renderYawOffset);
		for (double d = 0.5; d < portee; d += 0.9) {
			Vector3d p = o.add(dir.scale(d));
			double r = 0.1 + d * 0.11;
			sw.spawnParticle(a, p.x, p.y, p.z, 2, r, r, r, 0);
			if (this.rand.nextInt(2) == 0)
				sw.spawnParticle(b, p.x, p.y, p.z, 1, r, r, r, 0.02);
		}
		if (t % 10 != 4)
			return;
		this.playSound(SoundEvents.ENTITY_BLAZE_SHOOT, 1.0F, 0.6F);
		for (LivingEntity c : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(portee + 4))) {
			if (!this.vise(c) || !this.canEntityBeSeen(c))
				continue;
			Vector3d v = c.getPositionVec().add(0, c.getHeight() * 0.5, 0).subtract(o);
			double l = v.length();
			if (l < portee && (l < 2.5 || v.scale(1 / l).dotProduct(dir) > 0.86))
				touche.sur(c);
		}
	}

	/** Regard du basilic : il ne touche que ceux qui le regardent. Tourner la tete suffit a s'en proteger. */
	private void regard(ServerWorld sw, int t) {
		Vector3d o = this.bouche();
		sw.spawnParticle(VENIN, o.x, o.y + 0.6, o.z, 8, 0.6, 0.3, 0.6, 0);
		if (t % 10 != 4)
			return;
		Entity cavalier = this.getControllingPassenger();
		for (LivingEntity c : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(18))) {
			if (!this.vise(c) || !this.canEntityBeSeen(c))
				continue;
			Vector3d yeux = c.getEyePosition(1.0F);
			// monte, il suffit que le cavalier regarde la proie
			if (cavalier != null ? cavalier.getLookVec().dotProduct(yeux.subtract(cavalier.getEyePosition(1.0F)).normalize()) < 0.9
					: c.getLook(1.0F).dotProduct(o.subtract(yeux).normalize()) < 0.6)
				continue;
			for (double k = 0; k <= 1; k += 0.08) {
				Vector3d p = o.add(yeux.subtract(o).scale(k));
				sw.spawnParticle(VENIN, p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0);
			}
			if (cavalier != null)
				Monture.petrifier(this, c);
			if (c.attackEntityFrom(DamageSource.causeMobDamage(this).setDamageBypassesArmor(), degatsPouvoir(4))) {
				c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 70, 4));
				c.addPotionEffect(new EffectInstance(Effects.MINING_FATIGUE, 100, 2));
				this.world.playSound(null, c.getPosition(), SoundEvents.BLOCK_STONE_PLACE, this.getSoundCategory(), 1.5F, 0.6F);
			}
		}
	}

	/** La collerette s'ouvre d'un coup : un anneau de froid s'elargit autour du serpent. */
	private void vague(ServerWorld sw, int t) {
		double r = 2 + (t - 12) * 0.45;
		for (int i = 0; i < 40; i++) {
			double a = Math.PI * 2 * i / 40;
			sw.spawnParticle(i % 2 == 0 ? GIVRE : ROUGE, this.getPosX() + Math.cos(a) * r, this.getPosY() + 0.5, this.getPosZ() + Math.sin(a) * r, 1, 0.1, 0.3,
					0.1, 0);
		}
		if (t % 4 != 0)
			return;
		AxisAlignedBB zone = this.getBoundingBox().grow(r + 1, 2, r + 1);
		for (LivingEntity c : this.world.getEntitiesWithinAABB(LivingEntity.class, zone)) {
			double d = this.getDistance(c);
			if (!(this.isBeingRidden() ? this.viseZone(c) : this.vise(c)) || d > r + 1 || d < r - 2.5)
				continue;
			if (c.attackEntityFrom(DamageSource.causeMobDamage(this), degatsPouvoir(9))) {
				Vector3d v = c.getPositionVec().subtract(this.getPositionVec()).normalize();
				c.setMotion(v.x * 0.9, 0.45, v.z * 0.9);
				c.velocityChanged = true;
				c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 100, 1));
				c.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 160, 0));
			}
		}
	}

	/** Poursuite, morsure au contact, pouvoir a moyenne distance. Le serpent a plumes fond sur sa cible puis reprend de la hauteur. */
	private static class Combat extends Goal {
		private final GrandSerpentEntity s;

		Combat(GrandSerpentEntity s) {
			this.s = s;
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			LivingEntity c = s.getAttackTarget();
			return !s.isBeingRidden() && c != null && c.isAlive() && s.canAttack(c);
		}

		@Override
		public void resetTask() {
			LivingEntity c = s.getAttackTarget();
			if (c != null && (!c.isAlive() || !s.canAttack(c)))
				s.setAttackTarget(null);
			s.getNavigator().clearPath();
		}

		@Override
		public void tick() {
			LivingEntity c = s.getAttackTarget();
			if (c == null)
				return;
			s.getLookController().setLookPositionWithEntity(c, 30, 30);
			double d = s.getDistance(c);
			boolean libre = s.getAttaque() == 0;
			if (libre && s.reposPouvoir <= 0 && d < 12 && s.canEntityBeSeen(c))
				s.lancer(2);
			else if (libre && s.reposMorsure <= 0 && s.aPortee(c, 0.4))
				s.lancer(1);
			if (s.espece.vole) {
				// entre deux morsures il tourne au-dessus de sa proie
				if (s.reposMorsure > 0 || !libre) {
					double a = s.ticksExisted * 0.04;
					s.volerVers(c.getPositionVec().add(Math.cos(a) * 7, 4, Math.sin(a) * 7), 0.36);
				} else
					s.volerVers(c.getPositionVec().add(0, -0.4, 0), 0.62);
			} else if (s.getAttaque() == 2 || s.aPortee(c, -1))
				s.getNavigator().clearPath();
			else if (s.ticksExisted % 8 == 0 || s.getNavigator().noPath())
				s.getNavigator().tryMoveToEntityLiving(c, 1.25);
		}
	}

	/** Apprivoise : il suit son maitre, et le rejoint s'il est vraiment loin. */
	private static class Suivre extends Goal {
		private final GrandSerpentEntity s;

		Suivre(GrandSerpentEntity s) {
			this.s = s;
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		private boolean plusLoinQue(double d) {
			LivingEntity m = s.isTamed() && !s.isBeingRidden() && !s.reste() && s.getAttackTarget() == null ? s.getOwner() : null;
			return m != null && m.isAlive() && !m.isSpectator() && m.world == s.world && s.getDistance(m) > d;
		}

		@Override
		public boolean shouldExecute() {
			return plusLoinQue(s.espece.vole ? 48 : 10);
		}

		@Override
		public boolean shouldContinueExecuting() {
			return plusLoinQue(s.espece.vole ? 48 : 6);
		}

		@Override
		public void resetTask() {
			s.getNavigator().clearPath();
		}

		@Override
		public void tick() {
			LivingEntity m = s.getOwner();
			if (m == null)
				return;
			if (s.getDistance(m) > 40 && (s.espece.vole || m.isOnGround())) {
				s.setPositionAndUpdate(m.getPosX(), m.getPosY() + (s.espece.vole ? 8 : 0), m.getPosZ());
				s.getNavigator().clearPath();
			} else if (s.ticksExisted % 10 == 0)
				s.getNavigator().tryMoveToEntityLiving(m, 1.3);
		}
	}

	// ------------------------------------------------------------------ vol du serpent a plumes

	/** Accelere doucement vers un point et tourne le corps dans le sens du vol. */
	private void volerVers(Vector3d but, double vitesse) {
		Vector3d v = but.subtract(this.getPositionVec());
		if (v.length() > 0.5)
			this.setMotion(this.getMotion().scale(0.88).add(v.normalize().scale(vitesse * 0.12)));
		Vector3d m = this.getMotion();
		if (m.x * m.x + m.z * m.z > 0.002) {
			float cap = (float) (MathHelper.atan2(m.z, m.x) * (180 / Math.PI)) - 90F;
			this.rotationYaw = MathHelper.approachDegrees(this.rotationYaw, cap, 6);
			this.renderYawOffset = this.rotationYaw;
		}
	}

	// ------------------------------------------------------------------ chevaucher

	public boolean estSelle() {
		return this.dataManager.get(SELLE);
	}

	/** Capacite en cours (0 = aucune), voir {@link Monture}. */
	public int getEtat() {
		return this.dataManager.get(ETAT);
	}

	void setEtat(int etat) {
		this.dataManager.set(ETAT, etat);
	}

	/** Sous le sable, a-t-il la place de reprendre toute sa taille ? */
	boolean aLaPlace() {
		EntitySize t = super.getSize(Pose.STANDING).scale(this.taille());
		double r = t.width / 2 - 0.05;
		return this.world.hasNoCollisions(this, new AxisAlignedBB(this.getPosX() - r, this.getPosY() + 0.6, this.getPosZ() - r, this.getPosX() + r,
				this.getPosY() + t.height, this.getPosZ() + r));
	}

	/** Clic gauche du cavalier. */
	public void mordreMonte() {
		if (this.getEtat() == Monture.PLONGE || this.getEtat() == Monture.PIQUE || this.reposMorsure > 0 || this.getAttaque() != 0)
			return;
		this.lancer(1);
		this.monture.mordre();
	}

	/** Clic droit ou R du cavalier : le pouvoir de son espece, vers l'endroit qu'il regarde. */
	public void pouvoirMonte() {
		if (this.getEtat() == Monture.PLONGE || this.getEtat() == Monture.PIQUE || this.reposPouvoir > 0 || this.getAttaque() != 0)
			return;
		this.lancer(2);
	}

	/** Touche V du cavalier. */
	public void capaciteMonte(PlayerEntity cavalier) {
		this.monture.capacite(cavalier);
	}

	@Override
	@Nullable
	public Entity getControllingPassenger() {
		return this.getPassengers().isEmpty() ? null : this.getPassengers().get(0);
	}

	@Override
	public boolean canBeSteered() {
		Entity e = this.getControllingPassenger();
		return e instanceof PlayerEntity && this.isOwner((LivingEntity) e);
	}

	@Override
	public boolean canBePushed() {
		return !this.isBeingRidden() && this.getEtat() != Monture.MUE && super.canBePushed();
	}

	/** Sous le sable, la vue du cavalier passe au ras du sol. */
	@Override
	public double getMountedYOffset() {
		return this.getEtat() == Monture.PLONGE ? -0.5 : this.espece.selleHaut * this.taille();
	}

	@Override
	public void updatePassenger(Entity passager) {
		if (!this.isPassenger(passager))
			return;
		double d = this.getEtat() == Monture.PLONGE ? 0 : this.espece.selleDevant * this.taille();
		float a = this.renderYawOffset * ((float) Math.PI / 180F);
		// la selle depasse la boite du serpent : devant un mur, le cavalier recule au lieu d'entrer dans la pierre
		double y = this.getPosY() + this.getMountedYOffset() + passager.getYOffset();
		double r = passager.getWidth() / 2, h = passager.getHeight();
		while (d > 0) {
			double x = this.getPosX() - MathHelper.sin(a) * d, z = this.getPosZ() + MathHelper.cos(a) * d;
			if (this.world.hasNoCollisions(passager, new AxisAlignedBB(x - r, y + 0.1, z - r, x + r, y + h, z + r)))
				break;
			d -= 0.4;
		}
		d = Math.max(0, d);
		passager.setPosition(this.getPosX() - MathHelper.sin(a) * d, this.getPosY() + this.getMountedYOffset() + passager.getYOffset(), this.getPosZ() + MathHelper.cos(a) * d);
	}

	@Override
	protected void dropInventory() {
		super.dropInventory();
		if (this.estSelle())
			this.entityDropItem(Items.SADDLE);
	}

	/** Chacun a son terrain : le sable pour le crotale, la neige et la glace pour les serpents du froid. */
	private double allure() {
		if (this.getEtat() == Monture.PLONGE)
			return 1.9;
		Material m = this.world.getBlockState(new BlockPos(this.getPosX(), this.getPosY() - 0.2, this.getPosZ())).getMaterial();
		boolean froid = m == Material.SNOW_BLOCK || m == Material.SNOW || m == Material.ICE || m == Material.PACKED_ICE;
		if (this.espece == Espece.SONNETTE && m == Material.SAND || (this.espece == Espece.GLACE || this.espece == Espece.COLLERETTE) && froid)
			return 1.6;
		return 1.1;
	}

	/** Dirige par le cavalier, dont le jeu calcule le mouvement. */
	private void travelMonte(Vector3d mouvement) {
		LivingEntity j = (LivingEntity) this.getControllingPassenger();
		this.rotationYaw = j.rotationYaw;
		this.prevRotationYaw = this.rotationYaw;
		this.rotationPitch = j.rotationPitch * 0.5F;
		this.setRotation(this.rotationYaw, this.rotationPitch);
		this.renderYawOffset = this.rotationYaw;
		this.rotationYawHead = this.rotationYaw;
		if (!this.canPassengerSteer()) {
			this.setMotion(Vector3d.ZERO);
			this.func_233629_a_(this, false);
			return;
		}
		float avant = j.moveForward < 0 ? j.moveForward * 0.4F : j.moveForward, cote = j.moveStrafing * 0.5F;
		boolean monter = this.world.isRemote && DragonTouches.monter(), descendre = this.world.isRemote && DragonTouches.descendre();
		this.fallDistance = 0;
		if (this.espece.vole) {
			Vector3d m = this.getMotion(), l = j.getLookVec();
			if (this.getEtat() == Monture.PIQUE)
				this.setMotion(l.x * 0.7, Math.max(-2.4, m.y - 0.35), l.z * 0.7);
			else {
				double v = 0.95, vy = monter ? 0.6 : descendre ? -0.7 : avant > 0 ? l.y * v * avant : 0;
				float a = this.rotationYaw * ((float) Math.PI / 180F);
				double fx = -MathHelper.sin(a), fz = MathHelper.cos(a);
				this.setMotion(m.x * 0.7 + (fx * avant + fz * cote) * v * 0.3, m.y * 0.5 + vy * 0.5, m.z * 0.7 + (fz * avant - fx * cote) * v * 0.3);
			}
			this.move(MoverType.SELF, this.getMotion());
			this.func_233629_a_(this, false);
			return;
		}
		if (monter && this.onGround && this.getEtat() != Monture.PLONGE) {
			Vector3d m = this.getMotion();
			this.setMotion(m.x, 0.72, m.z);
			this.isAirBorne = true;
		}
		this.setAIMoveSpeed((float) (this.getAttributeValue(Attributes.MOVEMENT_SPEED) * this.allure()));
		super.travel(new Vector3d(cote, mouvement.y, avant));
		// le basilic grimpe aux parois
		if (this.espece == Espece.BASILIC && this.collidedHorizontally && avant > 0)
			this.setMotion(this.getMotion().x, 0.38, this.getMotion().z);
	}

	@Override
	public void travel(Vector3d mouvement) {
		if (this.isAlive() && this.getHealth() > 0 && this.canBeSteered()) {
			this.travelMonte(mouvement);
			return;
		}
		if (!this.espece.vole || this.getHealth() <= 0) {
			super.travel(mouvement);
			return;
		}
		if (this.isServerWorld() || this.canPassengerSteer()) {
			this.move(MoverType.SELF, this.getMotion());
			this.setMotion(this.getMotion().scale(0.98));
		}
		this.func_233629_a_(this, false);
	}

	@Override
	public boolean onLivingFall(float distance, float multiplicateur) {
		return !this.espece.vole && !this.isTamed() && super.onLivingFall(distance, multiplicateur);
	}

	/** Vol tranquille : de point en point, 9 a 20 blocs au-dessus du sol. */
	private static class Planer extends Goal {
		private final GrandSerpentEntity s;
		private Vector3d but;
		private int temps;

		Planer(GrandSerpentEntity s) {
			this.s = s;
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean shouldExecute() {
			return s.getAttackTarget() == null && !s.isBeingRidden();
		}

		@Override
		public void tick() {
			LivingEntity maitre = s.isTamed() ? s.getOwner() : null;
			if (s.reste()) {
				// il attend, en tournant au-dessus du meme endroit
				if (but == null || s.getPositionVec().squareDistanceTo(but) < 9 || --temps <= 0) {
					BlockPos p = s.getPosition();
					double a = s.getRNG().nextDouble() * Math.PI * 2;
					but = new Vector3d(p.getX() + Math.cos(a) * 5, s.world.getHeight(Heightmap.Type.MOTION_BLOCKING, p.getX(), p.getZ()) + 4, p.getZ() + Math.sin(a) * 5);
					temps = 100;
				}
				s.volerVers(but, 0.16);
				return;
			}
			if (maitre != null && maitre.world == s.world) {
				double a = s.ticksExisted * 0.02;
				s.volerVers(maitre.getPositionVec().add(Math.cos(a) * 9, 7, Math.sin(a) * 9), s.getDistance(maitre) > 24 ? 0.8 : 0.4);
				return;
			}
			if (but == null || --temps <= 0 || s.collidedHorizontally || s.getPositionVec().squareDistanceTo(but) < 16) {
				double x = s.getPosX() + (s.getRNG().nextDouble() - 0.5) * 60, z = s.getPosZ() + (s.getRNG().nextDouble() - 0.5) * 60;
				BlockPos p = new BlockPos(x, s.getPosY(), z);
				if (!s.world.isBlockLoaded(p))
					return;
				but = new Vector3d(x, s.world.getHeight(Heightmap.Type.MOTION_BLOCKING, p.getX(), p.getZ()) + 9 + s.getRNG().nextInt(12), z);
				temps = 300;
			}
			s.volerVers(but, 0.34);
		}
	}

	// ------------------------------------------------------------------ divers

	@Override
	public boolean isPotionApplicable(EffectInstance e) {
		if (e.getPotion() == Effects.POISON && (this.espece == Espece.BASILIC || this.espece == Espece.SONNETTE))
			return false;
		if (e.getPotion() == Effects.SLOWNESS && (this.espece == Espece.GLACE || this.espece == Espece.COLLERETTE))
			return false;
		return super.isPotionApplicable(e);
	}

	@Override
	protected int getExperiencePoints(PlayerEntity joueur) {
		return this.isTamed() ? 0 : this.experienceValue;
	}

	@Override
	public boolean canDespawn(double distance) {
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return this.espece == Espece.PLUMES ? SoundEvents.ENTITY_PARROT_IMITATE_PHANTOM : SoundEvents.ENTITY_CAT_HISS;
	}

	@Override
	public int getTalkInterval() {
		return 260;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_RAVAGER_HURT;
	}

	/** Il reste le temps de son animation de mort (1,6 s) ; le jeu retire les creatures au bout d'une seconde. */
	@Override
	protected void onDeathUpdate() {
		if (++this.deathTime < 34)
			return;
		this.remove();
		for (int i = 0; i < 20; i++)
			this.world.addParticle(ParticleTypes.POOF, this.getPosXRandom(1.2), this.getPosYRandom(), this.getPosZRandom(1.2), 0, 0.03, 0);
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_RAVAGER_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.6F + this.rand.nextFloat() * 0.1F;
	}

	/** Le corps depasse largement la boite de collision : il ne doit pas disparaitre quand elle sort de l'ecran. */
	@Override
	@OnlyIn(Dist.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		return this.getBoundingBox().grow(12, 5, 12);
	}

	// ------------------------------------------------------------------ animations

	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		if (this.getHealth() <= 0) {
			event.getController().setAnimation(new AnimationBuilder().addAnimation("death", EDefaultLoopTypes.HOLD_ON_LAST_FRAME));
			return PlayState.CONTINUE;
		}
		boolean bouge = event.isMoving() || this.getMotion().lengthSquared() > 0.01;
		String nom = this.espece.vole ? (bouge ? "fly" : "idle") : event.isMoving() ? "walk" : this.dataManager.get(MENACE) ? "alert" : "idle";
		event.getController().setAnimation(new AnimationBuilder().addAnimation(nom, EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	/** Monte : le cou s'avance et ne bouge plus, pour que le cavalier reste sur la selle. */
	private <E extends IAnimatable> PlayState cavalier(AnimationEvent<E> event) {
		if (!this.isBeingRidden() || this.getHealth() <= 0)
			return PlayState.STOP;
		event.getController().setAnimation(new AnimationBuilder().addAnimation("monte", EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	private <E extends IAnimatable> PlayState attaque(AnimationEvent<E> event) {
		int a = this.getAttaque();
		if (a == 0 || this.getHealth() <= 0) {
			event.getController().markNeedsReload();
			return PlayState.STOP;
		}
		event.getController().setAnimation(new AnimationBuilder().addAnimation(a == 1 ? "bite" : "special", EDefaultLoopTypes.PLAY_ONCE));
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimationData data) {
		// « special » passe avant tous les autres controleurs : voir OrdreAnimations
		data.addAnimationController(new AnimationController<>(this, "special", 4, this::cavalier));
		data.addAnimationController(new AnimationController<>(this, "mouvement", 8, this::mouvement));
		data.addAnimationController(new AnimationController<>(this, net.mcreator.lemopemod.outils.OrdreAnimations.ATTAQUE, 3, this::attaque));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
