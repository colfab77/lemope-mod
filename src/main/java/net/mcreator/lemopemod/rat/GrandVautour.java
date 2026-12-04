package net.mcreator.lemopemod.rat;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.Explosion;
import net.minecraft.world.DifficultyInstance;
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
import net.minecraft.tags.ItemTags;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.item.TNTEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import javax.annotation.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.ArrayList;

/**
 * Le grand vautour de guerre : rapace du desert decharne, cornu, aux grandes serres. Il porte sur le dos une
 * plateforme de la tribu, en 4 versions (tour d'observation, fortification du general, logistique, militaire)
 * avec 2 a 5 rats. Tant qu'il a un pilote et une cible, il reste en l'air : il tourne au-dessus de sa proie pour
 * que l'equipage tire, et pique parfois pour l'attraper dans ses serres et l'emporter. Sans pilote, il se pose et
 * se bat au sol comme une bete. Le joueur peut l'avoir par un oeuf rare (planche en main + clic droit : change
 * de plateforme ; accroupi + clic droit : coffre ; ses amis peuvent monter sur la plateforme).
 */
public class GrandVautour extends RatsClasses.Vautour {
	/** Nacelles (bits du masque). */
	public static final int TOUR = 1, FORT = 2, LOGISTIQUE = 4, MILITAIRE = 8;
	private static final String[] NOMS_NACELLES = {"Tour", "Fort", "Logistique", "Militaire"};
	private static final DataParameter<Byte> PLATEFORME = EntityDataManager.createKey(GrandVautour.class, DataSerializers.BYTE);
	private static final DataParameter<Integer> PROIE = EntityDataManager.createKey(GrandVautour.class, DataSerializers.VARINT);

	/** Combinaisons de nacelles (masque : tour 1, fort 2, logistique 4, militaire 8), genere par outils/rats/grand_vautour.py.
	 * Les 10 premieres (1 ou 2 nacelles) pour les rats ; la derniere (toutes reunies) pour le vautour du joueur. */
	public static final int[] COMBOS = {1, 2, 4, 8, 3, 5, 9, 6, 10, 12, 15};
	private static final int COMBOS_SAUVAGES = 10;
	/** Dessus du plancher de la plateforme (pixels). */
	private static final int PONT = 54;
	/** Places de l'equipage (x, y des pieds, z en pixels ; l'avant est -z), par combinaison : chacune a sa place. */
	private static final double[][][] PLACES = {
			{{0, 82, 8}, {-11, 54, 6}},
			{{0, 56, 10}, {-11, 54, -6}, {11, 54, -6}},
			{{-11, 54, 8}, {9, 54, 4}},
			{{-10.5, 54, 5}, {10.5, 54, 5}, {-10, 54, 20}, {10, 54, 20}},
			{{-3, 82, 5}, {3, 82, 10}, {-11, 54, -6}, {11, 54, -6}},
			{{0, 82, 8}, {-12, 54, 10}, {-11, 54, -4}, {11, 54, 4}},
			{{-10.5, 54, 5}, {0, 82, 8}, {10.5, 54, 5}, {-6, 54, 21}},
			{{0, 56, 9}, {-11, 54, 6}, {-11, 54, -7}, {9, 54, 2}},
			{{-10.5, 54, 5}, {0, 56, 12}, {10.5, 54, 5}, {-10, 54, 20}},
			{{-10.5, 54, 5}, {0, 54, 1}, {10.5, 54, 5}, {5, 54, 10}},
			{{0, 82, 8}, {-12, 54, -4}, {12, 54, 6}, {-6, 54, 21}}};
	/** Role de chaque place : G guetteur, T tireur, E general, D largueur de barils, A artilleur de baliste. */
	private static final String[] ROLES = {"GT", "ETT", "DD", "AATT", "GETT", "GDTD", "AGAT", "EDTD", "AEAT", "ADAD", "TTTT"};
	/** Classe de chaque rat : M mousquetaire, S soldat, E general. */
	private static final String[] CLASSES = {"MM", "EMM", "SS", "SSMM", "MEMM", "MSMS", "SMSM", "ESMS", "SESM", "SSSS", "----"};

		/** Selle du pilote : assis (rat) ; le joueur est un peu plus haut. */
	private static final double PILOTE_Y = 2.4, PILOTE_AVANT = 1.06;

	private int[] recharge = new int[6];
	private int tenue;

	public GrandVautour(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = 60;
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(PLATEFORME, (byte) 0);
		this.dataManager.register(PROIE, -1);
	}

	/** Indice de la combinaison de nacelles (0 a 10). */
	public int getPlateforme() {
		return Math.floorMod(this.dataManager.get(PLATEFORME), COMBOS.length);
	}

	public void setPlateforme(int p) {
		this.dataManager.set(PLATEFORME, (byte) Math.floorMod(p, COMBOS.length));
	}

	public boolean a(int nacelle) {
		return (COMBOS[getPlateforme()] & nacelle) != 0;
	}

	public String nomNacelles() {
		if (COMBOS[getPlateforme()] == 15)
			return "Toutes les nacelles réunies";
		StringBuilder b = new StringBuilder();
		for (int k = 0; k < 4; k++)
			if ((COMBOS[getPlateforme()] & (1 << k)) != 0)
				b.append(b.length() > 0 ? " + " : "").append(NOMS_NACELLES[k]);
		return b.toString();
	}

	@Nullable
	public Entity getProie() {
		int id = this.dataManager.get(PROIE);
		return id < 0 ? null : this.world.getEntityByID(id);
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putByte("Plateforme", (byte) getPlateforme());
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		setPlateforme(nbt.getByte("Plateforme"));
	}

	@Override
	public String nomFamilier() {
		return "Ton grand vautour de guerre";
	}

	@Override
	protected int rangeesCoffre() {
		return a(LOGISTIQUE) ? 3 : 1;
	}

	@Override
	protected String nomCoffre() {
		return a(LOGISTIQUE) ? "Cargaison du grand vautour" : "Coffre du grand vautour";
	}

	@Override
	protected int marquesAuHasard() {
		// les vautours militaires sont balafres et souvent borgnes
		// (le modele n'a que deux etats : intact, ou balafre et borgne)
		return this.rand.nextInt(a(MILITAIRE) ? 4 : 8) < (a(MILITAIRE) ? 3 : 1) ? 3 : 0;
	}

	// ------------------------------------------------------------------ equipage
	@Nullable
	public RatTribuEntity pilote() {
		for (Entity e : this.getPassengers())
			if (e instanceof RatTribuEntity && ((RatTribuEntity) e).getSiege() == 0)
				return (RatTribuEntity) e;
		return null;
	}

	@Nullable
	private PlayerEntity maitreMonte() {
		for (Entity e : this.getPassengers())
			if (e instanceof PlayerEntity && isOwner((LivingEntity) e))
				return (PlayerEntity) e;
		return null;
	}

	@Nullable
	@Override
	public Entity getControllingPassenger() {
		PlayerEntity m = maitreMonte();
		return m != null ? m : pilote();
	}

	@Override
	protected boolean canFitPassenger(Entity passager) {
		return this.getPassengers().size() < 7;
	}

	@Override
	public double getMountedYOffset() {
		return PONT / 16.0;
	}

	/** Chaque passager a sa place : le pilote sur la selle, l'equipage sur la plateforme, la proie dans les serres. */
	@Override
	public void updatePassenger(Entity p) {
		if (!this.isPassenger(p))
			return;
		float a = this.renderYawOffset * ((float) Math.PI / 180F);
		double fx = -MathHelper.sin(a), fz = MathHelper.cos(a);
		double avant, droite, y;
		if (p.getEntityId() == this.dataManager.get(PROIE)) {
			avant = 0.2;
			droite = 0;
			y = -p.getHeight() + 0.5;
		} else if (p instanceof PlayerEntity && isOwner((LivingEntity) p) || p instanceof RatTribuEntity && ((RatTribuEntity) p).getSiege() == 0) {
			avant = PILOTE_AVANT;
			droite = 0;
			y = PILOTE_Y + (p instanceof PlayerEntity ? 0.36 : 0);
		} else {
			double[][] places = PLACES[getPlateforme()];
			int k;
			if (p instanceof RatTribuEntity && ((RatTribuEntity) p).getSiege() > 0)
				k = ((RatTribuEntity) p).getSiege() - 1;
			else {
				k = 0;
				for (Entity e : this.getPassengers()) {
					if (e == p)
						break;
					if (e instanceof PlayerEntity && !isOwner((LivingEntity) e) || e instanceof RatTribuEntity && ((RatTribuEntity) e).getSiege() < 0)
						k++;
				}
			}
			double[] s = places[Math.min(k, places.length - 1)];
			avant = -s[2] / 16.0;
			droite = s[0] / 16.0;
			y = s[1] / 16.0 + (p instanceof PlayerEntity ? 0.2 : 0);
		}
		// le modele : +x = cote droit de la bete, -z = l'avant
		double x = this.getPosX() + fx * avant - fz * droite;
		double z = this.getPosZ() + fz * avant + fx * droite;
		p.setPosition(x, this.getPosY() + y + p.getYOffset(), z);
	}

	/** Places libres sur la plateforme pour des joueurs (amis du maitre). */
	private int placesLibres() {
		int n = 0;
		for (Entity e : this.getPassengers())
			if (e instanceof PlayerEntity && !isOwner((LivingEntity) e))
				n++;
		return PLACES[getPlateforme()].length - n;
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		ItemStack st = joueur.getHeldItem(main);
		if (!sauvage() && isOwner(joueur) && st.getItem().isIn(ItemTags.PLANKS)) {
			if (!this.world.isRemote) {
				if (this.getPassengers().stream().anyMatch(e -> e instanceof PlayerEntity && !isOwner((LivingEntity) e))) {
					joueur.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Fais d'abord descendre tes amis de la plateforme."), true);
				} else {
					setPlateforme(getPlateforme() + 1);
					this.world.playSound(null, this.getPosition(), SoundEvents.BLOCK_WOOD_PLACE, SoundCategory.NEUTRAL, 1F, 0.8F);
					joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Nacelles : " + TextFormatting.WHITE + nomNacelles()), true);
				}
			}
			return ActionResultType.func_233537_a_(this.world.isRemote);
		}
		if (!sauvage() && !joueur.isSecondaryUseActive() && joueur.getRidingEntity() != this) {
			boolean maitre = isOwner(joueur);
			if (maitre || placesLibres() > 0) {
				if (!this.world.isRemote) {
					if (maitre)
						joueur.rotationYaw = this.rotationYaw;
					joueur.startRiding(this);
				}
				return ActionResultType.func_233537_a_(this.world.isRemote);
			}
		}
		return super.func_230254_b_(joueur, main);
	}

	@Override
	public net.minecraft.entity.ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, net.minecraft.entity.SpawnReason reason,
			@Nullable net.minecraft.entity.ILivingEntityData data, @Nullable CompoundNBT tag) {
		setPlateforme(this.rand.nextInt(COMBOS_SAUVAGES));
		return super.onInitialSpawn(world, difficulty, reason, data, tag);
	}

	/** L'equipage depend de la plateforme : un pilote, puis 1 a 4 rats qui n'ont pas tous le meme role. */
	@Override
	protected void equipage(IServerWorld world, DifficultyInstance difficulty) {
		List<EntityType<? extends RatTribuEntity>> l = new ArrayList<>();
		l.add(RatsTribu.soldat);
		for (char c : CLASSES[getPlateforme()].toCharArray())
			if (c != '-')
				l.add(c == 'M' ? RatsTribu.mousquetaire : c == 'E' ? RatsTribu.general : RatsTribu.soldat);
		for (int i = 0; i < l.size(); i++) {
			RatTribuEntity r = l.get(i).create(world.getWorld());
			if (r == null)
				continue;
			r.setLocationAndAngles(this.getPosX(), this.getPosY(), this.getPosZ(), this.rotationYaw, 0F);
			r.onInitialSpawn(world, difficulty, net.minecraft.entity.SpawnReason.JOCKEY, null, null);
			r.setSiege(i);
			r.enablePersistence();
			// pas de world.addEntity ici : le monde ajoute le vautour avec ses passagers (sinon /summon echoue
			// et laisse l'equipage fige dans le vide, accroche a un vautour qui n'existe pas)
			r.startRiding(this, true);
		}
		this.enablePersistence();
	}

	// ------------------------------------------------------------------ IA
	/** Recherche de chemin de vol bornee : la bete est enorme (3x4 blocs), chaque noeud coute cher. */
	@Override
	protected net.minecraft.pathfinding.PathNavigator createNavigator(World world) {
		net.minecraft.pathfinding.FlyingPathNavigator n = new net.minecraft.pathfinding.FlyingPathNavigator(this, world) {
			@Override
			protected net.minecraft.pathfinding.PathFinder getPathFinder(int noeuds) {
				return super.getPathFinder(Math.min(noeuds, 240));
			}
		};
		n.setCanOpenDoors(false);
		n.setCanSwim(false);
		n.setCanEnterDoors(true);
		return n;
	}

	@Override
	protected void butsDeVol() {
		this.goalSelector.addGoal(2, new Harceler());
		// sans pilote, c'est une bete : il se pose et se bat au sol (bec et serres)
		this.goalSelector.addGoal(3, new RatsClasses.Frapper(this, 1.2, 2.6) {
			@Override
			public boolean shouldExecute() {
				return !aUnPilote() && super.shouldExecute();
			}

			@Override
			public boolean shouldContinueExecuting() {
				return !aUnPilote() && super.shouldContinueExecuting();
			}
		});
		this.goalSelector.addGoal(5, new net.minecraft.entity.ai.goal.WaterAvoidingRandomFlyingGoal(this, 1.0) {
			@Override
			public boolean shouldExecute() {
				return !sauvage() && getMode() == 3 && !isBeingRidden() && super.shouldExecute();
			}
		});
	}

	boolean aUnPilote() {
		return pilote() != null;
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote)
			return;
		for (int i = 0; i < recharge.length; i++)
			if (recharge[i] > 0)
				recharge[i]--;
		LivingEntity cible = this.getAttackTarget();
		if (cible != null && (!cible.isAlive() || memeCamp(cible) || cible instanceof PlayerEntity && (((PlayerEntity) cible).isCreative() || cible.isSpectator())))
			this.setAttackTarget(cible = null);
		// le guetteur de la tour voit loin
		if (cible == null && sauvage() && a(TOUR) && this.ticksExisted % 20 == 0 && aUnPilote()) {
			PlayerEntity p = this.world.getClosestPlayer(this.getPosX(), this.getPosY(), this.getPosZ(), 44, e -> e instanceof PlayerEntity
					&& !((PlayerEntity) e).isCreative() && !e.isSpectator());
			if (p != null) {
				this.setAttackTarget(cible = p);
				this.world.playSound(null, this.getPosition(), SoundEvents.EVENT_RAID_HORN, SoundCategory.HOSTILE, 1.2F, 1.4F);
			}
		}
		// l'equipage suit la cible du vautour (et inversement)
		for (Entity e : this.getPassengers()) {
			if (!(e instanceof RatTribuEntity) || e.getEntityId() == this.dataManager.get(PROIE))
				continue;
			RatTribuEntity r = (RatTribuEntity) e;
			if (cible == null && r.getAttackTarget() != null && r.getAttackTarget().isAlive() && !memeCamp(r.getAttackTarget()))
				this.setAttackTarget(cible = r.getAttackTarget());
			if (cible != null && r.getAttackTarget() != cible)
				r.setAttackTarget(cible);
			if (cible != null)
				r.getLookController().setLookPositionWithEntity(cible, 30F, 30F);
			if (cible != null && r.getSiege() > 0)
				role(r, cible);
		}
		// la proie s'est debattue (ou est morte) : on la lache
		Entity proie = getProie();
		if (this.dataManager.get(PROIE) >= 0 && (proie == null || !proie.isAlive() || proie.getRidingEntity() != this))
			lacher();
	}

	/** Ce que fait chaque rat de l'equipage, selon sa place. Les mousquetaires tirent d'eux-memes. */
	private void role(RatTribuEntity r, LivingEntity cible) {
		int s = Math.min(r.getSiege(), recharge.length - 1);
		if (recharge[s] > 0 || r instanceof RatsClasses.Mousquetaire || r instanceof RatsClasses.Chaman)
			return;
		String roles = ROLES[getPlateforme()];
		char role = r.getSiege() - 1 < roles.length() ? roles.charAt(r.getSiege() - 1) : 'T';
		double dh = Math.sqrt(Math.pow(cible.getPosX() - this.getPosX(), 2) + Math.pow(cible.getPosZ() - this.getPosZ(), 2));
		if (r instanceof RatsClasses.General) {
			// le general harangue l'equipage et lance des javelots
			if (this.ticksExisted % 200 == 0) {
				this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.HOSTILE, 1.4F, 1.5F);
				for (Entity e : this.getPassengers())
					if (e instanceof RatTribuEntity) {
						((LivingEntity) e).addPotionEffect(new EffectInstance(Effects.STRENGTH, 200, 1));
						((LivingEntity) e).addPotionEffect(new EffectInstance(Effects.RESISTANCE, 200, 0));
					}
				this.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 200, 0));
			}
			tirer(r, cible, 2.2F, 3.0, 4F, false);
			recharge[s] = 50;
		} else if (role == 'A') {
			// baliste : gros carreau rapide et precis
			if (r.canEntityBeSeen(cible) && this.getDistance(cible) < 40) {
				tirer(r, cible, 3.2F, 4.0, 1F, true);
				recharge[s] = 50;
			}
		} else if (role == 'D') {
			// largueurs : un baril de poudre quand la cible est juste dessous
			if (dh < 4 && this.getPosY() > cible.getPosY() + 3) {
				BarilPoudre b = new BarilPoudre(this.world, r.getPosX(), r.getPosY(), r.getPosZ(), r);
				this.world.addEntity(b);
				this.world.playSound(null, r.getPosition(), SoundEvents.ENTITY_TNT_PRIMED, SoundCategory.HOSTILE, 1F, 1.2F);
				recharge[s] = 60;
			}
		} else if (r.canEntityBeSeen(cible) && this.getDistance(cible) < 24) {
			// les autres lancent des javelots
			tirer(r, cible, 1.8F, 2.2, 6F, false);
			recharge[s] = 70;
		}
	}

	private void tirer(RatTribuEntity r, LivingEntity cible, float vitesse, double degats, float imprecision, boolean baliste) {
		ArrowEntity f = new ArrowEntity(this.world, r);
		f.setDamage(degats);
		f.pickupStatus = AbstractArrowEntity.PickupStatus.DISALLOWED;
		if (baliste)
			f.setKnockbackStrength(2);
		double dx = cible.getPosX() - r.getPosX();
		double dy = cible.getPosYHeight(0.4) - f.getPosY();
		double dz = cible.getPosZ() - r.getPosZ();
		double d = MathHelper.sqrt(dx * dx + dz * dz);
		f.shoot(dx, dy + d * 0.08, dz, vitesse, imprecision);
		r.swingArm(Hand.MAIN_HAND);
		this.world.playSound(null, r.getPosition(), baliste ? SoundEvents.ITEM_CROSSBOW_SHOOT : SoundEvents.ENTITY_SKELETON_SHOOT, SoundCategory.HOSTILE,
				baliste ? 1.6F : 1F, baliste ? 0.5F : 0.8F);
		this.world.addEntity(f);
	}

	/** Les serres : il attrape la proie (assez petite) et l'emporte. */
	void attraper(LivingEntity c) {
		this.swingArm(Hand.MAIN_HAND);
		this.attackEntityAsMob(c);
		if (!c.isAlive() || c.isPassenger() || c.getWidth() > 1.2 || c.getHeight() > 2.2 || c.isBeingRidden())
			return;
		if (c.startRiding(this, true)) {
			this.dataManager.set(PROIE, c.getEntityId());
			this.tenue = 50 + this.rand.nextInt(30);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_PHANTOM_BITE, SoundCategory.HOSTILE, 1.5F, 0.6F);
			if (c instanceof PlayerEntity)
				((PlayerEntity) c).sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Le grand vautour t'emporte dans ses serres !"), true);
		}
	}

	void lacher() {
		Entity p = getProie();
		this.dataManager.set(PROIE, -1);
		if (p != null && p.getRidingEntity() == this)
			p.stopRiding();
	}

	@Override
	protected void removePassenger(Entity p) {
		super.removePassenger(p);
		if (p.getEntityId() == this.dataManager.get(PROIE))
			this.dataManager.set(PROIE, -1);
		// seulement cote serveur : le client retire puis remet tous les passagers a chaque mise a jour de l'equipage,
		// et y effacer le poste mettait tous les rats a la meme place (empiles)
		if (p instanceof RatTribuEntity && !this.world.isRemote)
			((RatTribuEntity) p).setSiege(-1);
	}

	@Override
	protected String animVol() {
		return this.dataManager.get(PROIE) >= 0 ? "porte" : super.animVol();
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		// la proie ne peut pas le frapper (elle peut seulement se debattre : s'accroupir pour tomber)
		if (source.getTrueSource() != null && source.getTrueSource().getEntityId() == this.dataManager.get(PROIE))
			amount *= 0.3F;
		return super.attackEntityFrom(source, amount);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_RAVAGER_AMBIENT;
	}

	@Override
	protected float getSoundPitch() {
		return 1.3F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.1F;
	}

	/**
	 * Avec un pilote : il reste en l'air et tourne autour de sa cible (l'equipage tire), puis pique de temps en
	 * temps pour l'attraper. Il ne se pose que sans cible.
	 */
	class Harceler extends Goal {
		private float angle;
		private int plonge, attente = 100;
		private double hautDepart;

		Harceler() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			LivingEntity c = getAttackTarget();
			return c != null && c.isAlive() && aUnPilote() && maitreMonte() == null;
		}

		@Override
		public void startExecuting() {
			this.plonge = 0;
			this.angle = rand.nextFloat() * 6.28F;
			getNavigator().clearPath();
			if (onGround)
				setMotion(getMotion().add(0, 0.7, 0));
		}

		@Override
		public void tick() {
			LivingEntity c = getAttackTarget();
			if (c == null)
				return;
			getNavigator().clearPath(); // l'equipage demande des chemins au sol : le vautour garde son vol
			Entity proie = getProie();
			if (proie != null) {
				// il l'emporte vers le ciel puis la lache
				if (this.hautDepart == 0)
					this.hautDepart = getPosY();
				getMoveHelper().setMoveTo(getPosX() + getLookVec().x * 3, this.hautDepart + 20, getPosZ() + getLookVec().z * 3, 1.2);
				if (--tenue <= 0) {
					lacher();
					this.attente = 260 + rand.nextInt(160);
				}
				return;
			}
			this.hautDepart = 0;
			getLookController().setLookPositionWithEntity(c, 30F, 30F);
			if (this.attente > 0)
				this.attente--;
			if (this.plonge > 0) {
				this.plonge--;
				getMoveHelper().setMoveTo(c.getPosX(), c.getPosY() + 0.6, c.getPosZ(), 2.0);
				if (getDistanceSq(c) < 9 || getBoundingBox().grow(0.6).intersects(c.getBoundingBox())) {
					attraper(c);
					this.plonge = 0;
					this.attente = 200 + rand.nextInt(120);
				}
				return;
			}
			if (this.attente <= 0 && rand.nextInt(60) == 0 && c.getWidth() <= 1.2 && c.getHeight() <= 2.2) {
				this.plonge = 70;
				playSound(SoundEvents.ENTITY_PHANTOM_SWOOP, 2F, 0.6F);
				return;
			}
			// cercle au-dessus de la cible, hors de portee d'epee
			this.angle += 0.035F;
			double R = 10, H = a(TOUR) ? 12 : 9;
			getMoveHelper().setMoveTo(c.getPosX() + MathHelper.cos(this.angle) * R, c.getPosY() + H, c.getPosZ() + MathHelper.sin(this.angle) * R, 1.0);
		}
	}

	/** Baril de poudre largue de la plateforme : il explose sans casser le terrain, et ne se sauvegarde pas. */
	static class BarilPoudre extends TNTEntity {
		BarilPoudre(World w, double x, double y, double z, LivingEntity lanceur) {
			super(w, x, y, z, lanceur);
			this.setFuse(36);
		}

		@Override
		protected void explode() {
			this.world.createExplosion(this, this.getPosX(), this.getPosYHeight(0.0625D), this.getPosZ(), 2.6F, Explosion.Mode.NONE);
			if (this.world instanceof ServerWorld)
				((ServerWorld) this.world).spawnParticle(ParticleTypes.LARGE_SMOKE, this.getPosX(), this.getPosY(), this.getPosZ(), 20, 1, 0.5, 1, 0.02);
		}

		@Override
		public boolean writeUnlessRemoved(CompoundNBT nbt) {
			return false;
		}
	}
}
