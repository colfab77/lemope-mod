package net.mcreator.lemopemod.rat;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.fml.network.NetworkHooks;

import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.merchant.villager.AbstractVillagerEntity;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.monster.IMob;

import net.mcreator.lemopemod.dragon.FamilierGerable;

import javax.annotation.Nullable;

import java.util.UUID;
import java.util.Optional;
import java.util.EnumSet;

import java.util.List;

/**
 * Base commune de la tribu des rats : variante de pelage et de vetements (12 combinaisons),
 * solidarite de la tribu, immunite au poison, animations (debout au repos, a quatre pattes en courant).
 */
public abstract class RatTribuEntity extends MonsterEntity implements IAnimatable, FamilierGerable {
	/** 4 pelages (noir, gris, brun, blanc) x 3 vetements (vert, rouge, sable). */
	public static final int NB_VARIANTES = 12;

	/** Nombre de textures de l'espece (12 pour les rats : 4 pelages x 3 tissus). */
	protected int nbVariantes() {
		return NB_VARIANTES;
	}
	private static final DataParameter<Integer> VARIANTE = EntityDataManager.createKey(RatTribuEntity.class, DataSerializers.VARINT);
	/** En combat (synchronise) : il court alors a quatre pattes. */
	private static final DataParameter<Boolean> COMBAT = EntityDataManager.createKey(RatTribuEntity.class, DataSerializers.BOOLEAN);
	/** Maitre (montures apprivoisees : raton de monte, oeuf de vautour) ; vide = rat sauvage. */
	private static final DataParameter<Optional<UUID>> MAITRE = EntityDataManager.createKey(RatTribuEntity.class, DataSerializers.OPTIONAL_UNIQUE_ID);
	private static final DataParameter<Byte> MODE = EntityDataManager.createKey(RatTribuEntity.class, DataSerializers.BYTE);
	private static final DataParameter<Byte> MODE_COMBAT = EntityDataManager.createKey(RatTribuEntity.class, DataSerializers.BYTE);
	/** Marques de guerre : 1 = balafres, 2 = un oeil en moins (le modele cache ou montre ces os). */
	private static final DataParameter<Byte> MARQUES = EntityDataManager.createKey(RatTribuEntity.class, DataSerializers.BYTE);
	/** Place sur la plateforme du grand vautour (-1 = aucune ; 0 = pilote). */
	private static final DataParameter<Byte> SIEGE = EntityDataManager.createKey(RatTribuEntity.class, DataSerializers.BYTE);

	public static final byte ANIM_TIR = 70, ANIM_RECHARGE = 71, ANIM_SORT = 72, ANIM_BLOQUE = 73, ANIM_CRI = 74, ANIM_TIR_ARC = 75;

	private final AnimationFactory factory = new AnimationFactory(this);

	protected RatTribuEntity(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = 6;
	}

	/** Nom de l'animation de corps a corps. */
	protected String animAttaque() {
		return "attack";
	}

	/** Duree (ticks) de l'animation de corps a corps : une arme lourde peut l'allonger. */
	protected int dureeAttaque() {
		return 14;
	}

	/** Les montures volantes (vautour). */
	protected boolean estEnVol() {
		return false;
	}

	protected String animVol() {
		return "vol";
	}

	/** Animation quand il ne bouge pas. */
	/** Animation de course (le Dromaxe passe au « sprint » a pleine vitesse). */
	protected String animCourse() {
		return "run";
	}

	protected String animRepos() {
		return "idle";
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(VARIANTE, 0);
		this.dataManager.register(COMBAT, false);
		this.dataManager.register(MAITRE, Optional.empty());
		this.dataManager.register(MODE, (byte) 0);
		this.dataManager.register(MODE_COMBAT, (byte) 1);
		this.dataManager.register(MARQUES, (byte) 0);
		this.dataManager.register(SIEGE, (byte) -1);
	}

	public int getMarques() {
		return this.dataManager.get(MARQUES);
	}

	public void setMarques(int m) {
		this.dataManager.set(MARQUES, (byte) (m & 3));
	}

	public int getSiege() {
		return this.dataManager.get(SIEGE);
	}

	public void setSiege(int s) {
		this.dataManager.set(SIEGE, (byte) s);
	}

	/** Chance d'avoir des marques de guerre a l'apparition (le general, les vautours militaires). */
	protected int marquesAuHasard() {
		return 0;
	}

	public int getVariante() {
		return Math.floorMod(this.dataManager.get(VARIANTE), nbVariantes());
	}

	public void setVariante(int v) {
		this.dataManager.set(VARIANTE, Math.floorMod(v, nbVariantes()));
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Variante", getVariante());
		this.dataManager.get(MAITRE).ifPresent(u -> nbt.putUniqueId("Maitre", u));
		nbt.putByte("Mode", (byte) getMode());
		nbt.putByte("ModeCombat", (byte) getCombat());
		nbt.putByte("Marques", (byte) getMarques());
		nbt.putByte("Siege", (byte) getSiege());
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		setVariante(nbt.getInt("Variante"));
		if (nbt.hasUniqueId("Maitre"))
			setMaitre(nbt.getUniqueId("Maitre"));
		this.dataManager.set(MODE, nbt.getByte("Mode"));
		this.dataManager.set(MODE_COMBAT, nbt.contains("ModeCombat") ? nbt.getByte("ModeCombat") : (byte) 1);
		setMarques(nbt.getByte("Marques"));
		setSiege(nbt.contains("Siege") ? nbt.getByte("Siege") : -1);
	}

	// ------------------------------------------------------------------ apprivoise (montures du joueur)
	public boolean sauvage() {
		return !this.dataManager.get(MAITRE).isPresent();
	}

	public void setMaitre(@Nullable UUID u) {
		this.dataManager.set(MAITRE, Optional.ofNullable(u));
		if (u != null)
			this.enablePersistence();
	}

	@Nullable
	public PlayerEntity getMaitre() {
		return this.dataManager.get(MAITRE).map(u -> this.world.getPlayerByUuid(u)).orElse(null);
	}

	@Override
	public boolean estMaitre(LivingEntity e) {
		return isOwner(e);
	}

	public boolean isOwner(LivingEntity e) {
		return e != null && this.dataManager.get(MAITRE).map(u -> u.equals(e.getUniqueID())).orElse(false);
	}

	@Override
	public int getMode() {
		return this.dataManager.get(MODE);
	}

	@Override
	public int getCombat() {
		return this.dataManager.get(MODE_COMBAT);
	}

	@Override
	public String nomFamilier() {
		return "Ton familier";
	}

	/** Navigateur qui ne cherche jamais de chemin : pour l'equipage du grand vautour. */
	private net.minecraft.pathfinding.PathNavigator navEquipage;

	/**
	 * Par defaut, un passager utilise le navigateur de sa monture : l'equipage du grand vautour lui faisait calculer
	 * des chemins de vol tres couteux (bete de 3x4 blocs) vers sa propre cible, plusieurs fois par seconde, et le
	 * tirait dans tous les sens contre son propre vol (lag et saccades). Sur le grand vautour, l'equipage ne se
	 * deplace donc plus du tout : c'est le vautour qui vole, eux tirent.
	 */
	@Override
	public net.minecraft.pathfinding.PathNavigator getNavigator() {
		if (this.getRidingEntity() instanceof GrandVautour) {
			if (this.navEquipage == null)
				this.navEquipage = new net.minecraft.pathfinding.GroundPathNavigator(this, this.world) {
					@Nullable
					@Override
					public net.minecraft.pathfinding.Path getPathToPos(BlockPos pos, int precision) {
						return null;
					}

					@Nullable
					@Override
					public net.minecraft.pathfinding.Path getPathToEntity(Entity cible, int precision) {
						return null;
					}
				};
			return this.navEquipage;
		}
		return super.getNavigator();
	}

	@Override
	public void ordre(PlayerEntity joueur, int action) {
		String[] combats = {"est passif", "te défend et attaque ta cible", "attaque les monstres", "attaque tout (sauf toi)"};
		if (action >= 0 && action < 4) {
			this.dataManager.set(MODE, (byte) action);
			this.getNavigator().clearPath();
			joueur.sendStatusMessage(new StringTextComponent(TextFormatting.AQUA + "Déplacement : " + TextFormatting.WHITE + nomsModes()[action]), true);
		} else if (action >= 10 && action < 14) {
			this.dataManager.set(MODE_COMBAT, (byte) (action - 10));
			this.setAttackTarget(null);
			joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Combat : " + TextFormatting.WHITE + nomFamilier() + " " + combats[action - 10]), true);
		} else if (action == net.mcreator.lemopemod.dragon.DragonOrdres.RAPPEL) {
			this.dataManager.set(MODE, (byte) 0);
			this.setAttackTarget(null);
			if (!this.isBeingRidden())
				this.setPositionAndUpdate(joueur.getPosX() + 1.5, joueur.getPosY() + 0.5, joueur.getPosZ() + 1.5);
			joueur.sendStatusMessage(new StringTextComponent(TextFormatting.AQUA + nomFamilier() + " revient près de toi."), true);
		}
	}

	/** Meme camp : deux rats sauvages, ou deux familiers du meme joueur (et le joueur lui-meme). */
	public boolean memeCamp(@Nullable Entity e) {
		if (e == null)
			return false;
		if (e instanceof RatTribuEntity) {
			RatTribuEntity r = (RatTribuEntity) e;
			if (this.sauvage() || r.sauvage())
				return this.sauvage() && r.sauvage();
			return r.dataManager.get(MAITRE).equals(this.dataManager.get(MAITRE));
		}
		return !sauvage() && e instanceof LivingEntity && isOwner((LivingEntity) e);
	}

	/** Clic droit du maitre : il monte dessus (les montures le permettent). */
	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		if (!sauvage() && isOwner(joueur) && peutEtreMonte() && !this.isBeingRidden() && !joueur.isSecondaryUseActive()) {
			if (!this.world.isRemote) {
				joueur.rotationYaw = this.rotationYaw;
				joueur.startRiding(this);
			}
			return ActionResultType.func_233537_a_(this.world.isRemote);
		}
		return super.func_230254_b_(joueur, main);
	}

	/** Immobile (un fennec tapi dans le sable) : il ne se promene pas. */
	protected boolean immobile() {
		return false;
	}

	/** Un animal sauvage de cette espece attaque-t-il de lui-meme les joueurs (les rats oui, le Belbe non) ? */
	protected boolean agressif() {
		return true;
	}

	/** Le joueur peut-il le chevaucher (seulement les montures) ? */
	protected boolean peutEtreMonte() {
		return false;
	}

	/** Rend la monture du joueur : apprivoisee, en mode « suivre » et « defendre ». */
	public void apprivoiser(PlayerEntity joueur) {
		setMaitre(joueur.getUniqueID());
		this.dataManager.set(MODE, (byte) 0);
		this.dataManager.set(MODE_COMBAT, (byte) 1);
		this.setAttackTarget(null);
	}

	/** Choix de la cible d'un familier selon son mode de combat. */
	protected void cibleDuFamilier() {
		PlayerEntity m = getMaitre();
		int c = getCombat();
		LivingEntity t = this.getAttackTarget();
		if (c == 0 || (t != null && (memeCamp(t) || !t.isAlive()))) {
			this.setAttackTarget(null);
			if (c == 0)
				return;
		}
		if (this.getAttackTarget() != null)
			return;
		if (m != null) {
			LivingEntity menace = m.getRevengeTarget();
			if (menace == null && m.ticksExisted - m.getLastAttackedEntityTime() < 100)
				menace = m.getLastAttackedEntity();
			if (menace != null && menace.isAlive() && !memeCamp(menace) && menace.getDistanceSq(this) < 40 * 40) {
				this.setAttackTarget(menace);
				return;
			}
		}
		if (c >= 2) {
			LivingEntity proche = null;
			for (LivingEntity e : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(14, 6, 14),
					e -> e.isAlive() && !memeCamp(e) && e != this && !(e instanceof PlayerEntity && (((PlayerEntity) e).isCreative() || e.isSpectator()))
							&& (getCombat() == 3 || e instanceof IMob)))
				if (proche == null || e.getDistanceSq(this) < proche.getDistanceSq(this))
					proche = e;
			if (proche != null)
				this.setAttackTarget(proche);
		}
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
		setVariante(this.rand.nextInt(nbVariantes()));
		setMarques(marquesAuHasard());
		return r;
	}

	/** Les buts de base ; chaque classe ajoute son attaque en priorite 1-3. */
	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new SwimGoal(this));
		this.goalSelector.addGoal(4, new SuivreMaitre());
		this.goalSelector.addGoal(6, new WaterAvoidingRandomWalkingGoal(this, 0.8) {
			@Override
			public boolean shouldExecute() {
				return (sauvage() || getMode() == 3) && !isBeingRidden() && !immobile() && super.shouldExecute();
			}
		});
		this.goalSelector.addGoal(7, new LookAtGoal(this, PlayerEntity.class, 10F));
		this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, RatTribuEntity.class) {
			@Override
			public boolean shouldExecute() {
				return !memeCamp(getRevengeTarget()) && (sauvage() || getCombat() > 0) && super.shouldExecute();
			}
		});
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, 10, true, false, e -> sauvage() && agressif()));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillagerEntity.class, 10, false, false, e -> sauvage() && agressif()));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, RatTribuEntity.class, 10, true, false,
				e -> sauvage() && agressif() && !((RatTribuEntity) e).sauvage()));
	}

	@Override
	public boolean isOnSameTeam(Entity other) {
		return memeCamp(other) || super.isOnSameTeam(other);
	}

	/** Le familier suit son maitre (mode 0 et 1) ; il reste sur place en mode 2. */
	class SuivreMaitre extends Goal {
		private int recalcul;

		SuivreMaitre() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		private boolean actif() {
			PlayerEntity m = getMaitre();
			return !sauvage() && getMode() <= 1 && !isBeingRidden() && m != null && m.isAlive() && !m.isSpectator() && getAttackTarget() == null;
		}

		@Override
		public boolean shouldExecute() {
			return actif() && getDistance(getMaitre()) > 7;
		}

		@Override
		public boolean shouldContinueExecuting() {
			return actif() && getDistance(getMaitre()) > 4;
		}

		@Override
		public void resetTask() {
			getNavigator().clearPath();
		}

		@Override
		public void tick() {
			PlayerEntity m = getMaitre();
			getLookController().setLookPositionWithEntity(m, 10F, getVerticalFaceSpeed());
			if (--this.recalcul > 0)
				return;
			this.recalcul = 10;
			if (getDistance(m) > 40) {
				BlockPos p = m.getPosition().add(rand.nextInt(5) - 2, 1, rand.nextInt(5) - 2);
				setLocationAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, rotationYaw, rotationPitch);
				getNavigator().clearPath();
				return;
			}
			getNavigator().tryMoveToEntityLiving(m, 1.3);
		}
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		Entity src = source.getTrueSource();
		if (memeCamp(src) && !chassePar(src) && !(src instanceof PlayerEntity && ((PlayerEntity) src).isSecondaryUseActive()))
			return false; // pas de tirs amis (le maitre peut quand meme frapper sa monture en etant accroupi)
		boolean ok = super.attackEntityFrom(source, amount);
		if (ok && src instanceof LivingEntity && !this.world.isRemote && sauvage())
			appelerLaTribu((LivingEntity) src);
		return ok;
	}

	/** Ce frappeur est-il en train de chasser cette bete ? Ses coups portent alors, meme entre deux « sauvages ». */
	protected boolean chassePar(@Nullable Entity frappeur) {
		return false;
	}

	/** Toute la tribu autour se retourne contre celui qui frappe un des siens. */
	protected void appelerLaTribu(LivingEntity agresseur) {
		if (agresseur instanceof PlayerEntity && (((PlayerEntity) agresseur).isCreative() || agresseur.isSpectator()))
			return;
		// Tous les rats du clan autour (soldats, mousquets, chamans, montures...) viennent aider, quel que soit le role de la victime.
		// Ceux qui n'ont pas de cible, une cible morte, ou une simple bete alors qu'un joueur attaque, changent de cible.
		List<RatTribuEntity> autour = this.world.getEntitiesWithinAABB(RatTribuEntity.class, this.getBoundingBox().grow(32, 10, 32),
				r -> r != this && r.sauvage() && estUnRat(r) && !r.memeCamp(agresseur) && r.getAttackTarget() != agresseur);
		for (RatTribuEntity r : autour) {
			LivingEntity c = r.getAttackTarget();
			if (c == null || !c.isAlive() || (agresseur instanceof PlayerEntity && !(c instanceof PlayerEntity))) {
				r.setRevengeTarget(agresseur);
				r.setAttackTarget(agresseur);
			}
		}
	}

	/**
	 * Entraide commune a tous les peuples (retour du 12 decembre, verifiee le 19 pour tous les clans) : un membre vient aider s'il
	 * n'a pas de cible, si sa cible est morte, ou s'il se bat contre une simple bete alors qu'un joueur attaque les siens.
	 */
	public static boolean peutAider(RatTribuEntity r, LivingEntity agresseur) {
		if (!r.sauvage() || r.memeCamp(agresseur) || r.getAttackTarget() == agresseur)
			return false;
		LivingEntity c = r.getAttackTarget();
		return c == null || !c.isAlive() || (agresseur instanceof PlayerEntity && !(c instanceof PlayerEntity));
	}

	public static void aider(RatTribuEntity r, LivingEntity agresseur) {
		r.setRevengeTarget(agresseur);
		r.setAttackTarget(agresseur);
	}

	/** Les rats de la tribu (et leurs vautours) : pas les autres peuples, qui ont leur propre appel. */
	private static boolean estUnRat(RatTribuEntity r) {
		return r.getClass().getName().startsWith("net.mcreator.lemopemod.rat.");
	}

	/** Les rats de la peste ne craignent pas le poison (les potions du chaman eclaboussent sans danger). */
	@Override
	public boolean canDespawn(double distance) {
		return sauvage() && !this.isPassenger() && super.canDespawn(distance);
	}

	@Override
	public boolean isPotionApplicable(EffectInstance effect) {
		return effect.getPotion() != Effects.POISON && super.isPotionApplicable(effect);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (!this.world.isRemote) {
			if (!sauvage() && this.ticksExisted % 10 == 0)
				cibleDuFamilier();
			this.dataManager.set(COMBAT, this.getAttackTarget() != null && this.getAttackTarget().isAlive());
		}
	}

	public boolean enCombat() {
		return this.dataManager.get(COMBAT);
	}

	/** Le rat est-il dans le dos de sa cible ? */
	public boolean estDansLeDos(LivingEntity cible) {
		Vector3d regard = cible.getLook(1.0F);
		Vector3d versMoi = this.getPositionVec().subtract(cible.getPositionVec());
		versMoi = new Vector3d(versMoi.x, 0, versMoi.z).normalize();
		return new Vector3d(regard.x, 0, regard.z).normalize().dotProduct(versMoi) < -0.35;
	}

	// ------------------------------------------------------------------ sons de rat
	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_SILVERFISH_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_SILVERFISH_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_SILVERFISH_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.72F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.12F;
	}

	@Override
	public int getTalkInterval() {
		return 160;
	}

	// ------------------------------------------------------------------ animations
	private String speciale = "";
	private int specialeFin;
	private boolean frappe;
	private long debutFrappe;

	@Override
	public void handleStatusUpdate(byte id) {
		String nom = id == ANIM_TIR ? "tir" : id == ANIM_RECHARGE ? "recharge" : id == ANIM_SORT ? "sort" : id == ANIM_BLOQUE ? "bloque"
				: id == ANIM_CRI ? "cri" : id == ANIM_TIR_ARC ? "tir_arc" : null;
		if (nom != null) {
			this.speciale = animSpeciale(nom);
			this.joue = ""; // relancer l'animation meme si c'est la meme qu'avant (tirs rapproches)
			this.specialeFin = this.ticksExisted + dureeSpeciale(id);
		} else
			super.handleStatusUpdate(id);
	}

	/** Variante d'un geste (en selle, en marchant...) : par defaut, le geste lui-meme. */
	protected String animSpeciale(String nom) {
		return nom;
	}

	/** Duree (ticks) de l'animation speciale ; une espece peut l'ajuster a ses propres animations. */
	protected int dureeSpeciale(byte id) {
		return id == ANIM_RECHARGE ? 40 : id == ANIM_TIR ? 46 : id == ANIM_TIR_ARC ? 26 : id == ANIM_SORT ? 24 : id == ANIM_CRI ? 28 : 14;
	}

	/** La mort dure un peu plus pour laisser tomber le rat. */
	@Override
	protected void onDeathUpdate() {
		++this.deathTime;
		if (this.deathTime >= 28) {
			this.remove();
			for (int i = 0; i < 12; ++i)
				this.world.addParticle(net.minecraft.particles.ParticleTypes.POOF, this.getPosXRandom(1.0D), this.getPosYRandom(), this.getPosZRandom(1.0D),
						0, 0.02, 0);
		}
	}

	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		AnimationController<?> c = event.getController();
		if (this.dead || this.getHealth() <= 0) {
			c.setAnimation(new AnimationBuilder().addAnimation("death", EDefaultLoopTypes.HOLD_ON_LAST_FRAME));
			return PlayState.CONTINUE;
		}
		if (this.getRidingEntity() != null) {
			// sur la plateforme du grand vautour, l'equipage se tient debout (seul le pilote est assis)
			boolean debout = this.getRidingEntity() instanceof GrandVautour && getSiege() > 0;
			c.setAnimation(new AnimationBuilder().addAnimation(debout ? animRepos() : "monte", EDefaultLoopTypes.LOOP));
			return PlayState.CONTINUE;
		}
		if (estEnVol()) {
			c.setAnimation(new AnimationBuilder().addAnimation(animVol(), EDefaultLoopTypes.LOOP));
			return PlayState.CONTINUE;
		}
		if (event.isMoving()) {
			c.setAnimation(new AnimationBuilder().addAnimation(this.enCombat() ? animCourse() : "walk", EDefaultLoopTypes.LOOP));
			return PlayState.CONTINUE;
		}
		c.setAnimation(new AnimationBuilder().addAnimation(animRepos(), EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	private <E extends IAnimatable> PlayState attaque(AnimationEvent<E> event) {
		if (this.dead || this.ticksExisted < this.specialeFin)
			return PlayState.STOP;
		if (getSwingProgress(event.getPartialTick()) > 0f && !this.frappe) {
			this.frappe = true;
			this.debutFrappe = this.world.getGameTime();
			event.getController().markNeedsReload();
			event.getController().setAnimation(new AnimationBuilder().addAnimation(animAttaque(), EDefaultLoopTypes.PLAY_ONCE));
		}
		if (this.frappe && this.debutFrappe + dureeAttaque() <= this.world.getGameTime())
			this.frappe = false;
		return this.frappe ? PlayState.CONTINUE : PlayState.STOP;
	}

	private String joue = "";

	private <E extends IAnimatable> PlayState special(AnimationEvent<E> event) {
		if (this.dead || this.ticksExisted >= this.specialeFin) {
			this.joue = "";
			event.getController().markNeedsReload();
			return PlayState.STOP;
		}
		if (!this.speciale.equals(this.joue)) {
			this.joue = this.speciale;
			event.getController().markNeedsReload();
		}
		event.getController().setAnimation(new AnimationBuilder().addAnimation(this.speciale, EDefaultLoopTypes.PLAY_ONCE));
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 4, this::mouvement));
		data.addAnimationController(new AnimationController<>(this, net.mcreator.lemopemod.outils.OrdreAnimations.ATTAQUE, 2, this::attaque));
		data.addAnimationController(new AnimationController<>(this, "special", 2, this::special));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
