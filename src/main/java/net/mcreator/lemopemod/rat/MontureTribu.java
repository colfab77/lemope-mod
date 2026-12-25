package net.mcreator.lemopemod.rat;

import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.CreatureAttribute;

import net.mcreator.lemopemod.invocation.CoffreCarrosse;
import net.mcreator.lemopemod.dragon.DragonTouches;

import javax.annotation.Nullable;

import java.util.Random;
import java.util.List;

/**
 * Le Belbe : grosse monture a quatre pattes des Terres vertes (modele : outils/belbe).
 * <ul>
 * <li>7 pelages : bleu, vert, rouge, dore, nuit, blanc, et le pelage d'os (monture squelettique).</li>
 * <li>Sauvage, il ne attaque pas ; viande en main + clic droit = apprivoisement (une chance sur trois).</li>
 * <li>Apprivoise : Baton du Dompteur (suivre, rester, se promener, combat), selle au clic droit, puis monte au clic droit.</li>
 * <li>Avec la selle, un coffre (objet) en main pose deux petits coffres de selle : 9 cases, Maj + clic droit main vide pour les ouvrir.</li>
 * </ul>
 * Les variantes {@link Os}, {@link Cavalier} (chevalier squelettique) et {@link Lancier} (tortue lanciere) partagent le meme code.
 */
public class MontureTribu extends RatTribuEntity {
	public static final int PELAGE_OS = 6;
	/** Le pelage lavande et orange d'origine du Belbe. */
	public static final int PELAGE_ANCIEN = 7;
	public static final int NB_PELAGES = 6; // les pelages « vivants » (0 a 5)
	public static final String[] NOMS = {"principal", "vert", "rouge", "doré", "nuit", "blanc", "squelettique", "special"};
	private static final DataParameter<Boolean> SELLE = EntityDataManager.createKey(MontureTribu.class, DataSerializers.BOOLEAN);
	private static final DataParameter<Boolean> COFFRE = EntityDataManager.createKey(MontureTribu.class, DataSerializers.BOOLEAN);

	public MontureTribu(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.stepHeight = 1.1F;
		this.experienceValue = 4;
	}

	public static AttributeModifierMap.MutableAttribute attributs(double vitesse, double vie, double armure, double degats) {
		return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, vitesse).createMutableAttribute(Attributes.MAX_HEALTH, vie)
				.createMutableAttribute(Attributes.ARMOR, armure).createMutableAttribute(Attributes.ATTACK_DAMAGE, degats)
				.createMutableAttribute(Attributes.FOLLOW_RANGE, 24).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.3);
	}

	// ------------------------------------------------------------------ etat (synchronise : le rendu en a besoin)
	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(SELLE, false);
		this.dataManager.register(COFFRE, false);
	}

	public boolean aSelle() {
		return this.dataManager.get(SELLE);
	}

	public boolean aCoffre() {
		return this.dataManager.get(COFFRE);
	}

	/** Modele special a la place du modele selle + coffres (ex. « _marchand » : le pavillon du scarabee du marchand). null = aucun. */
	@javax.annotation.Nullable
	public String modeleSpecial() {
		return null;
	}

	/** Equipe la bete (monture d'un chef sauvage, oeuf de la tribu...). */
	public void poserSelle(boolean coffre) {
		this.dataManager.set(SELLE, true);
		this.dataManager.set(COFFRE, coffre);
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putBoolean("Selle", this.dataManager.get(SELLE));
		nbt.putBoolean("Coffre", this.dataManager.get(COFFRE));
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.dataManager.set(SELLE, nbt.getBoolean("Selle"));
		this.dataManager.set(COFFRE, nbt.getBoolean("Coffre"));
	}

	/** Pelage tire au sort (le bleu est le plus courant). */
	public static int pelageAuHasard(Random r) {
		int x = r.nextInt(100);
		if (x >= 92)
			return PELAGE_ANCIEN;
		return x < 36 ? 0 : x < 52 ? 1 : x < 68 ? 2 : x < 82 ? 3 : x < 94 ? 4 : 5;
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
		setVariante(pelageAuHasard(this.rand));
		return r;
	}

	// ------------------------------------------------------------------ comportement
	@Override
	protected boolean agressif() {
		return false; // sauvage, il se defend seulement
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(2, new RatsClasses.Frapper(this, 1.3, 1.7));
	}

	@Override
	public boolean canDespawn(double distance) {
		return false;
	}

	/** En mode paisible, une monture apprivoisee reste avec son maitre. */
	@Override
	protected boolean isDespawnPeaceful() {
		return sauvage() && super.isDespawnPeaceful();
	}

	@Override
	public String nomFamilier() {
		return "Ton Belbe";
	}

	@Override
	public String[] nomsModes() {
		return new String[]{"Me suivre", "Me suivre (de près)", "Rester ici", "Se promener"};
	}

	/** Une bete sauvage est du meme camp que les fennecs sauvages, mais le trappeur qui la chasse la blesse bien. */
	@Override
	protected boolean chassePar(@Nullable net.minecraft.entity.Entity frappeur) {
		return frappeur instanceof net.mcreator.lemopemod.fennec.FennecsClasses.Trappeur
				&& ((net.mcreator.lemopemod.fennec.FennecsClasses.Trappeur) frappeur).chasse(this);
	}

	/** Les Belbes sauvages voisins viennent aider (pas les rats). */
	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		if (agresseur instanceof PlayerEntity && (((PlayerEntity) agresseur).isCreative() || agresseur.isSpectator()))
			return;
		List<MontureTribu> autour = this.world.getEntitiesWithinAABB(MontureTribu.class, this.getBoundingBox().grow(14, 6, 14));
		for (MontureTribu b : autour)
			if (b != this && b.sauvage() && b.getAttackTarget() == null && b.agressionPossible() && !b.memeCamp(agresseur))
				b.setAttackTarget(agresseur);
	}

	/** Les montures squelettiques n'aident personne. */
	protected boolean agressionPossible() {
		return true;
	}

	// ------------------------------------------------------------------ clics du joueur
	protected static boolean estViande(ItemStack s) {
		Item i = s.getItem();
		return i.isFood() && i.getFood().isMeat();
	}

	private void dire(PlayerEntity joueur, String texte) {
		joueur.sendStatusMessage(new StringTextComponent(texte), true);
	}

	protected void particules(net.minecraft.particles.IParticleData type, int n) {
		if (this.world instanceof ServerWorld)
			((ServerWorld) this.world).spawnParticle(type, this.getPosX(), this.getPosY() + 1.3, this.getPosZ(), n, 0.7, 0.6, 0.7, 0.02);
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		ItemStack objet = joueur.getHeldItem(main);
		boolean serveur = !this.world.isRemote;
		// 1. Belbe sauvage : viande = apprivoisement
		if (sauvage()) {
			if (!estViande(objet))
				return super.func_230254_b_(joueur, main);
			if (serveur) {
				if (!joueur.abilities.isCreativeMode)
					objet.shrink(1);
				if (this.rand.nextInt(3) == 0) {
					apprivoiser(joueur);
					particules(ParticleTypes.HEART, 12);
					dire(joueur, TextFormatting.GREEN + nomEspece() + (feminin() ? " apprivoisée ! " : " apprivoisé ! ") + TextFormatting.WHITE + conseilApprivoise());
				} else {
					particules(ParticleTypes.SMOKE, 8);
					dire(joueur, TextFormatting.YELLOW + (feminin() ? "Elle" : "Il") + " hésite encore… offre-lui un autre morceau de viande.");
				}
			}
			return ActionResultType.func_233537_a_(!serveur);
		}
		// 2. Le Belbe de quelqu'un d'autre
		if (!isOwner(joueur)) {
			if (serveur)
				dire(joueur, TextFormatting.GRAY + (feminin() ? "Cette " : "Ce ") + nomEspece() + " appartient à quelqu'un d'autre.");
			return ActionResultType.func_233537_a_(!serveur);
		}
		// 3. Mon Belbe : soigner, seller, equiper de coffres, ouvrir les coffres, monter
		if (estViande(objet) && this.getHealth() < this.getMaxHealth()) {
			if (serveur) {
				this.heal(Math.max(2, objet.getItem().getFood().getHealing()));
				if (!joueur.abilities.isCreativeMode)
					objet.shrink(1);
				particules(ParticleTypes.HAPPY_VILLAGER, 5);
			}
			return ActionResultType.func_233537_a_(!serveur);
		}
		if (objet.getItem() == Items.SADDLE && !aSelle()) {
			if (serveur) {
				this.dataManager.set(SELLE, true);
				if (!joueur.abilities.isCreativeMode)
					objet.shrink(1);
				this.playSound(SoundEvents.ENTITY_HORSE_SADDLE, 0.8F, 1.0F);
				dire(joueur, TextFormatting.GREEN + "Selle posée. " + TextFormatting.WHITE + "Clic droit à main vide pour " + (feminin() ? "la" : "le") + " monter." + (accepteCoffre() ? " Avec la selle, un coffre en main ajoute de petits coffres." : ""));
			}
			return ActionResultType.func_233537_a_(!serveur);
		}
		if (objet.getItem() == Items.CHEST && !aCoffre() && accepteCoffre()) {
			if (serveur) {
				if (!aSelle()) {
					dire(joueur, TextFormatting.YELLOW + "Il faut d'abord seller " + (feminin() ? "cette " : "ce ") + nomEspece() + ".");
				} else {
					this.dataManager.set(COFFRE, true);
					if (!joueur.abilities.isCreativeMode)
						objet.shrink(1);
					this.playSound(SoundEvents.BLOCK_WOOD_PLACE, 1.0F, 0.9F);
					dire(joueur, TextFormatting.GREEN + "Petits coffres posés (9 cases). " + TextFormatting.WHITE + "Maj + clic droit à main vide pour les ouvrir.");
				}
			}
			return ActionResultType.func_233537_a_(!serveur);
		}
		if (joueur.isSecondaryUseActive() && objet.isEmpty()) {
			if (aCoffre()) {
				if (serveur)
					CoffreCarrosse.ouvrir(joueur, this, (feminin() ? "Petits coffres de la " : "Petits coffres du ") + nomEspece());
			} else if (serveur) {
				dire(joueur, TextFormatting.GRAY + (feminin() ? "Cette " : "Ce ") + nomEspece() + " ne porte pas de coffres (selle, puis un coffre en main).");
			}
			return ActionResultType.func_233537_a_(!serveur);
		}
		if (!aSelle()) {
			if (serveur && objet.isEmpty())
				dire(joueur, TextFormatting.AQUA + "Pour " + (feminin() ? "la" : "le") + " monter : selle en main, clic droit. Pour " + (feminin() ? "la" : "le") + " gérer : Bâton du Dompteur.");
			return ActionResultType.func_233537_a_(!serveur);
		}
		ActionResultType r = super.func_230254_b_(joueur, main); // le maitre monte (peutEtreMonte)
		if (serveur && this.isBeingRidden())
			this.world.setEntityState(this, ANIM_CRI);
		return r;
	}

	@Override
	protected boolean peutEtreMonte() {
		return aSelle();
	}

	/** Faux pour les montures de course : une selle, jamais de coffres. */
	protected boolean accepteCoffre() {
		return true;
	}

	/** Nom de l'espece dans les messages (« Belbe apprivoisé ! »). */
	protected String nomEspece() {
		return "Belbe";
	}

	/** Accord des messages (« Cette libellule », « Ce Belbe »). */
	protected boolean feminin() {
		return false;
	}

	protected String conseilApprivoise() {
		return "Selle en main pour le seller, puis clic droit pour le monter. Bâton du Dompteur pour lui donner des ordres.";
	}

	// ------------------------------------------------------------------ monte : meme conduite que la monture rat
	@Override
	public double getMountedYOffset() {
		return siege();
	}

	/** Hauteur du siege du cavalier (selon le modele). */
	protected double siege() {
		return 1.0D;
	}

	@Nullable
	@Override
	public Entity getControllingPassenger() {
		return this.getPassengers().isEmpty() ? null : this.getPassengers().get(0);
	}

	@Override
	public boolean canBeSteered() {
		Entity e = getControllingPassenger();
		return e instanceof PlayerEntity && (monteParTous() || this.isOwner((LivingEntity) e));
	}

	/** La monture squelettique du necromancien se laisse monter par tout le monde. */
	protected boolean monteParTous() {
		return false;
	}

	/** Les coureurs (Dromaxe) : longue pointe de vitesse, tres maniables. */
	protected boolean coureur() {
		return false;
	}

	/**
	 * Course du coureur (Dromaxe) en sprint : la vitesse grimpe de facon exponentielle pendant RAMPE ticks
	 * jusqu'a sa vitesse maximale, puis il la garde tant qu'on sprinte (pas de surchauffe, pas de jauge).
	 */
	public static final int RAMPE = 300;
	private int course;
	private float elan;

	/** Multiplicateur de vitesse du coureur monte (calcule par le jeu du cavalier). */
	private float vitesseCoureur(LivingEntity c, boolean sprint) {
		boolean pousse = sprint && c.moveForward > 0;
		if (!this.onGround) {
			// en l'air (saut, trou) : l'elan est garde tel quel
		} else if (pousse)
			this.course = Math.min(RAMPE, this.course + 1);
		else
			this.course = Math.max(0, this.course - 6);
		double t = this.course / (double) RAMPE;
		float mult = (pousse || !this.onGround) && this.course > 0 ? 1.6F + 1.4F * (float) ((Math.exp(3.0 * t) - 1.0) / (Math.exp(3.0) - 1.0))
				: pousse ? 1.6F : 1.25F;
		this.elan = Math.max(0.0F, Math.min(1.0F, (mult - 1.25F) / 1.75F));
		return mult;
	}

	/** Monte : il va la ou le joueur regarde ; Espace = grand saut ; il court quand le joueur sprinte. */
	@Override
	public void travel(Vector3d mouvement) {
		if (this.isAlive() && this.isBeingRidden() && this.canBeSteered()) {
			LivingEntity c = (LivingEntity) this.getControllingPassenger();
			this.rotationYaw = c.rotationYaw;
			this.prevRotationYaw = this.rotationYaw;
			this.rotationPitch = c.rotationPitch * 0.5F;
			this.setRotation(this.rotationYaw, this.rotationPitch);
			this.renderYawOffset = this.rotationYaw;
			this.rotationYawHead = this.rotationYaw;
			boolean coureur = coureur();
			float avant = c.moveForward, cote = c.moveStrafing * (coureur ? 0.85F : 0.5F);
			if (avant < 0)
				avant *= coureur ? 0.6F : 0.4F;
			if (this.canPassengerSteer()) {
				boolean sprint = c.isSprinting() || (this.world.isRemote && DragonTouches.descendre());
				float mult = coureur ? vitesseCoureur(c, sprint) : sprint ? 1.6F : 1.2F;
				if (this.world.isRemote && DragonTouches.monter() && this.onGround) {
					Vector3d m = this.getMotion();
					if (coureur && avant > 0) {
						// bond allonge : il garde (et pousse) sa vitesse vers l'avant
						float r = this.rotationYaw * ((float) Math.PI / 180F);
						double pousse = 0.25 + 0.35 * this.elan;
						this.setMotion(m.x - MathHelper.sin(r) * pousse, 0.66, m.z + MathHelper.cos(r) * pousse);
					} else
						this.setMotion(m.x, 0.62, m.z);
					this.isAirBorne = true;
				}
				this.setAIMoveSpeed((float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * mult);
				Vector3d avantSaut = this.getMotion();
				boolean enLAir = coureur && !this.onGround && !this.isInWater();
				super.travel(new Vector3d(cote, mouvement.y, avant));
				if (enLAir) {
					// en l'air, le jeu freine fort : le coureur garde sa vitesse au sol, orientee la ou regarde le cavalier
					double v = Math.sqrt(avantSaut.x * avantSaut.x + avantSaut.z * avantSaut.z) * 0.99;
					Vector3d m = this.getMotion();
					double vm = Math.sqrt(m.x * m.x + m.z * m.z);
					if (v > vm && v > 0.05) {
						float r = this.rotationYaw * ((float) Math.PI / 180F);
						double fx = -MathHelper.sin(r), fz = MathHelper.cos(r);
						double ox = avantSaut.x / (v / 0.99), oz = avantSaut.z / (v / 0.99);
						double dx = ox * 0.75 + fx * 0.25, dz = oz * 0.75 + fz * 0.25;
						double n = Math.sqrt(dx * dx + dz * dz);
						if (n > 1.0E-4)
							this.setMotion(dx / n * v, m.y, dz / n * v);
					}
				}
			} else
				this.setMotion(Vector3d.ZERO);
			return;
		}
		if (coureur()) {
			this.elan = 0;
			this.course = 0;
		}
		super.travel(mouvement);
	}

	@Override
	public boolean onLivingFall(float distance, float multiplier) {
		return super.onLivingFall(Math.max(0, distance - (coureur() ? 7 : 4)), multiplier);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (!this.world.isRemote && this.getControllingPassenger() instanceof PlayerEntity && this.getAttackTarget() != null)
			this.setAttackTarget(null); // monte, il laisse le cavalier se battre
		if (!this.world.isRemote && this.ticksExisted % 40 == 7)
			net.mcreator.lemopemod.tortue.SaufConduit.suivreMonture(this);
	}

	/** Coureur lance a pleine vitesse : animation « sprint ». */
	@Override
	protected String animCourse() {
		if (!coureur())
			return "run";
		double dx = this.getPosX() - this.prevPosX, dz = this.getPosZ() - this.prevPosZ;
		return dx * dx + dz * dz > 0.36 ? "sprint" : "run";
	}

	/** Coureur en l'air (bond) : animation « saut ». */
	@Override
	protected boolean estEnVol() {
		return coureur() ? !this.onGround && !this.isInWater() && this.fallDistance < 6 && Math.abs(this.getMotion().y) > 0.06 : super.estEnVol();
	}

	@Override
	protected String animVol() {
		return coureur() ? "saut" : super.animVol();
	}

	/** Monte et en train de courir : il galope (animation « run »). */
	@Override
	public boolean enCombat() {
		if (super.enCombat())
			return true;
		if (this.getControllingPassenger() == null)
			return false;
		double dx = this.getPosX() - this.prevPosX, dz = this.getPosZ() - this.prevPosZ;
		return dx * dx + dz * dz > 0.026;
	}

	/** Retire la selle et les coffres (objets lâchés au sol, contenu des coffres compris). */
	protected void rendreEquipement() {
		if (this.dataManager.get(SELLE)) {
			this.dataManager.set(SELLE, false);
			this.entityDropItem(new ItemStack(Items.SADDLE));
		}
		if (this.dataManager.get(COFFRE)) {
			this.dataManager.set(COFFRE, false);
			CoffreCarrosse.vider(this);
			this.entityDropItem(new ItemStack(Items.CHEST));
		}
	}

	// ------------------------------------------------------------------ mort : la selle et les coffres tombent
	@Override
	public void onDeath(DamageSource source) {
		super.onDeath(source);
		if (this.world.isRemote)
			return;
		if (!sauvage() && aSelle())
			this.entityDropItem(new ItemStack(Items.SADDLE));
		if (aCoffre()) {
			CoffreCarrosse.vider(this);
			this.entityDropItem(new ItemStack(Items.CHEST));
		}
	}

	// ------------------------------------------------------------------ sons
	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_HOGLIN_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_HOGLIN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_HOGLIN_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.62F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.1F;
	}

	/** De temps en temps, un rugissement (animation « cri ») avec le cri ambiant. */
	@Override
	public void playAmbientSound() {
		super.playAmbientSound();
		if (!this.world.isRemote && !this.isBeingRidden() && this.rand.nextInt(3) == 0)
			this.world.setEntityState(this, ANIM_CRI);
	}

	// ================================================================== monture de course (Dromaxe) : selle, pas de coffres
	public static class Course extends MontureTribu {
		public Course(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected boolean coureur() {
			return true;
		}

		@Override
		protected String nomEspece() {
			return "Dromaxe";
		}

		@Override
		protected String conseilApprivoise() {
			return "Selle en main pour le seller, puis clic droit pour le monter. Sprint = pointe de vitesse, Espace = grand bond.";
		}

		@Override
		protected boolean accepteCoffre() {
			return false;
		}
	}

	// ================================================================== Belbe bleu d'origine : se monte a cru (ni selle ni coffres), sans l'apprivoiser
	/** Le plus solide : il prend pour lui la moitie des coups portes a son cavalier (voir {@link CavalierDuBelbe}). */
	public static class Libre extends MontureTribu {
		public static final double VIE = 60, ARMURE = 8;

		public Libre(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		/** Une bete paisible : elle vit au soleil, et reste la en mode paisible. */
		@Override
		public float getBlockPathWeight(net.minecraft.util.math.BlockPos pos, net.minecraft.world.IWorldReader monde) {
			return 0F;
		}

		@Override
		protected boolean isDespawnPeaceful() {
			return false;
		}

		@Override
		protected boolean peutEtreMonte() {
			return true;
		}

		/** Un Belbe sauvage se laisse monter par tout le monde ; un Belbe apprivoise, seulement par son maitre. */
		@Override
		protected boolean monteParTous() {
			return sauvage();
		}

		@Override
		protected String conseilApprivoise() {
			return "Clic droit à main vide pour le monter. Bâton du Dompteur pour lui donner des ordres.";
		}

		@Override
		public boolean aSelle() {
			return false;
		}

		@Override
		public boolean aCoffre() {
			return false;
		}

		/** Un Belbe selle ou equipe de coffres par une ancienne version rend sa selle et ses coffres (avec leur contenu). */
		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || this.ticksExisted % 40 != 5)
				return;
			rendreEquipement();
			// un Belbe d'avant ce reglage devient aussi solide que les autres
			if (this.getAttribute(Attributes.MAX_HEALTH).getBaseValue() < VIE) {
				this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(VIE);
				this.getAttribute(Attributes.ARMOR).setBaseValue(ARMURE);
				this.setHealth(this.getMaxHealth());
			}
		}

		/** Assis a cru sur le dos (le dos du modele est en avant du centre de l'entite). */
		@Override
		protected double siege() {
			return 0.86D;
		}

		@Override
		public void updatePassenger(Entity passager) {
			if (!this.isPassenger(passager))
				return;
			float r = this.renderYawOffset * ((float) Math.PI / 180F);
			double avance = 0.36D;
			passager.setPosition(this.getPosX() - MathHelper.sin(r) * avance, this.getPosY() + this.getMountedYOffset() + passager.getYOffset(),
					this.getPosZ() + MathHelper.cos(r) * avance);
		}

		@Override
		public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
			ItemStack objet = joueur.getHeldItem(main);
			if (estViande(objet) && (sauvage() || isOwner(joueur)))
				return super.func_230254_b_(joueur, main);
			if (this.isBeingRidden() || joueur.isSecondaryUseActive() || !objet.isEmpty())
				return ActionResultType.PASS;
			if (!sauvage() && !isOwner(joueur)) {
				if (!this.world.isRemote)
					joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Ce Belbe appartient à quelqu'un d'autre."), true);
				return ActionResultType.func_233537_a_(this.world.isRemote);
			}
			if (!this.world.isRemote) {
				this.setAttackTarget(null);
				joueur.rotationYaw = this.rotationYaw;
				joueur.startRiding(this);
				this.world.setEntityState(this, ANIM_CRI);
			}
			return ActionResultType.func_233537_a_(this.world.isRemote);
		}
	}

	// ================================================================== monture squelettique du necromancien
	/** Pelage d'os, toujours selle, tout le monde peut la monter ; ne se bat pas. */
	public static class Os extends MontureTribu {
		public Os(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		public int getVariante() {
			return PELAGE_OS;
		}

		@Override
		public boolean aSelle() {
			return true;
		}

		@Override
		protected boolean monteParTous() {
			return true;
		}

		@Override
		protected boolean agressionPossible() {
			return false;
		}

		@Override
		public CreatureAttribute getCreatureAttribute() {
			return CreatureAttribute.UNDEAD;
		}

		@Override
		public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
			if (!this.isBeingRidden() && !joueur.isSecondaryUseActive()) {
				if (!this.world.isRemote) {
					joueur.rotationYaw = this.rotationYaw;
					joueur.startRiding(this);
					this.world.setEntityState(this, ANIM_CRI);
				}
				return ActionResultType.func_233537_a_(this.world.isRemote);
			}
			return ActionResultType.PASS;
		}


		@Override
		protected SoundEvent getAmbientSound() {
			return SoundEvents.ENTITY_SKELETON_HORSE_AMBIENT;
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource ds) {
			return SoundEvents.ENTITY_SKELETON_HORSE_HURT;
		}

		@Override
		protected SoundEvent getDeathSound() {
			return SoundEvents.ENTITY_SKELETON_HORSE_DEATH;
		}

		@Override
		protected float getSoundPitch() {
			return 0.8F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.1F;
		}
	}

	// ================================================================== chevalier squelettique (cavalier + monture d'os, un seul modele)
	public static class Cavalier extends MontureTribu {
		public Cavalier(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.experienceValue = 8;
		}

		@Override
		public int getVariante() {
			return PELAGE_OS;
		}

		@Override
		protected boolean agressif() {
			return true;
		}

		@Override
		protected boolean peutEtreMonte() {
			return false;
		}

		@Override
		public boolean aSelle() {
			return false;
		}

		@Override
		public boolean aCoffre() {
			return false;
		}

		@Override
		public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
			return ActionResultType.PASS;
		}

		@Override
		public CreatureAttribute getCreatureAttribute() {
			return CreatureAttribute.UNDEAD;
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return SoundEvents.ENTITY_SKELETON_HORSE_AMBIENT;
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource ds) {
			return SoundEvents.ENTITY_SKELETON_HORSE_HURT;
		}

		@Override
		protected SoundEvent getDeathSound() {
			return SoundEvents.ENTITY_SKELETON_HORSE_DEATH;
		}

	}

	// ================================================================== tortue lanciere a dos de Belbe (rare)
	/** Une tortue de la tribu, lance au poing, chevauche un Belbe. Pacifique tant qu'on ne la provoque pas (comme la tribu). */
	public static class Lancier extends MontureTribu {
		public Lancier(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.experienceValue = 10;
		}

		@Override
		protected boolean peutEtreMonte() {
			return false;
		}

		@Override
		public boolean aSelle() {
			return false;
		}

		@Override
		public boolean aCoffre() {
			return false;
		}

		@Override
		protected boolean agressionPossible() {
			return false;
		}

		/** Pas d'apprivoisement : c'est la monture de la tortue. */
		@Override
		public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
			return ActionResultType.PASS;
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource ds) {
			return SoundEvents.ENTITY_TURTLE_HURT;
		}

		@Override
		protected SoundEvent getDeathSound() {
			return SoundEvents.ENTITY_TURTLE_DEATH;
		}

	}
}
