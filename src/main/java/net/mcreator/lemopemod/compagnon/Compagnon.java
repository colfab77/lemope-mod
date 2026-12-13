package net.mcreator.lemopemod.compagnon;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.fml.network.NetworkHooks;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.container.SimpleNamedContainerProvider;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.inventory.container.ChestContainer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.OwnerHurtTargetGoal;
import net.minecraft.entity.ai.goal.OwnerHurtByTargetGoal;
import net.minecraft.entity.ai.goal.OpenDoorGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.AgeableEntity;

import net.mcreator.lemopemod.outils.MeleeSur;

import java.util.List;
import java.util.EnumSet;

/**
 * Base des compagnons de la guilde : des PNJ plus malins que les autres, qui se comportent un peu comme un joueur.
 *
 * Ce que sait faire tout compagnon :
 * - trois ordres (clic droit du maitre, main vide) : SUIVRE, TENIR la position (garde une zone), LIBRE (se promene) ;
 * - combat intelligent : defend son maitre, attaque ce que son maitre frappe, nettoie les monstres autour de lui,
 *   evite les creepers, ne touche jamais aux joueurs ni aux animaux apprivoises, recule pour se reparer si elle faiblit ;
 * - aide : ramasse le butin qui traine et le rend au maitre, le soigne quand il est en danger (pouvoir propre a chacun) ;
 * - sac (accroupi + clic droit) : 27 cases ;
 * - ne meurt pas : a zero vie, elle tombe « hors service » ; elle se releve seule au bout de 45 s,
 *   ou tout de suite si on la repare (objet de reparation propre a chacun) ;
 * - elle parle : petites repliques dans la barre d'action du maitre.
 *
 * Les animations attendues : idle, walk, run, attack, garde, attente, death, et celles passees a {@link #jouer}.
 */
public abstract class Compagnon extends TameableEntity implements IAnimatable {
	public static final byte SUIVRE = 0, TENIR = 1, LIBRE = 2;
	private static final DataParameter<Byte> ORDRE = EntityDataManager.createKey(Compagnon.class, DataSerializers.BYTE);
	private static final DataParameter<Boolean> ARMEE = EntityDataManager.createKey(Compagnon.class, DataSerializers.BOOLEAN);
	private static final DataParameter<Boolean> HORS_SERVICE = EntityDataManager.createKey(Compagnon.class, DataSerializers.BOOLEAN);
	private static final DataParameter<Byte> TENUE = EntityDataManager.createKey(Compagnon.class, DataSerializers.BYTE);

	/** Identifiants d'animation speciale envoyes au client (setEntityState). */
	protected static final byte ANIM_ANALYSE = 70, ANIM_SALUT = 71, ANIM_FENTE = 72, ANIM_SORT = 73;

	public final Inventory sac = new Inventory(27);
	private final AnimationFactory factory = new AnimationFactory(this);
	private BlockPos poste = null;
	private int finCombat, repos, prochainSoin, prochaineReplique, prochainRamassage;

	protected Compagnon(EntityType<? extends TameableEntity> type, World world) {
		super(type, world);
		this.experienceValue = 0;
		this.enablePersistence();
		this.ignoreFrustumCheck = true;
	}

	// ------------------------------------------------------------------ a definir par chaque compagnon
	/** Nom affiche devant ses repliques. */
	protected abstract String nom();

	/** Une replique pour la situation donnee (null = se taire). Cles : recrue, suivre, tenir, libre, combat, soin, panne, repare, sac, flane, plein. */
	protected abstract String replique(String cle);

	/** L'objet qui la recrute quand elle n'a pas encore de maitre. */
	protected abstract boolean objetRecrutement(ItemStack st);

	/** L'objet qui la repare (rend de la vie, la releve si elle est hors service). */
	protected abstract boolean objetReparation(ItemStack st);

	/** Pouvoir d'aide au maitre en danger (soin, bouclier...). Appele au plus toutes les 60 s. */
	protected void aiderMaitre(LivingEntity maitre) {
		maitre.addPotionEffect(new EffectInstance(Effects.REGENERATION, 100, 1));
		jouer(ANIM_SORT);
		dire("soin");
	}

	/** Nombre de tenues (textures) ; un clic droit avec une teinture passe a la suivante. */
	public int nbTenues() {
		return 1;
	}

	// ------------------------------------------------------------------ donnees synchronisees
	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(ORDRE, SUIVRE);
		this.dataManager.register(ARMEE, false);
		this.dataManager.register(HORS_SERVICE, false);
		this.dataManager.register(TENUE, (byte) 0);
	}

	public byte ordre() {
		return this.dataManager.get(ORDRE);
	}

	public boolean armee() {
		return this.dataManager.get(ARMEE);
	}

	public boolean horsService() {
		return this.dataManager.get(HORS_SERVICE);
	}

	public int tenue() {
		return Math.max(0, Math.min(nbTenues() - 1, this.dataManager.get(TENUE)));
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	public boolean canDespawn(double d) {
		return false;
	}

	@Override
	public AgeableEntity func_241840_a(ServerWorld w, AgeableEntity a) {
		return null;
	}

	@Override
	public boolean isBreedingItem(ItemStack st) {
		return false;
	}

	// ------------------------------------------------------------------ IA
	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new SwimGoal(this));
		this.goalSelector.addGoal(1, new Reculer(this));
		this.goalSelector.addGoal(2, new MeleeSur(this, 1.25, true) {
			@Override
			protected double getAttackReachSqr(LivingEntity t) {
				return 4.0 + t.getWidth() * t.getWidth() + porteeBonus();
			}
		});
		this.goalSelector.addGoal(3, new Ramasser(this));
		this.goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.15, 6.0F, 2.5F, false) {
			@Override
			public boolean shouldExecute() {
				return ordre() == SUIVRE && super.shouldExecute();
			}

			@Override
			public boolean shouldContinueExecuting() {
				return ordre() == SUIVRE && super.shouldContinueExecuting();
			}
		});
		this.goalSelector.addGoal(5, new Poste(this));
		this.goalSelector.addGoal(6, new OpenDoorGoal(this, true));
		this.goalSelector.addGoal(7, new WaterAvoidingRandomWalkingGoal(this, 0.8) {
			@Override
			public boolean shouldExecute() {
				return ordre() == LIBRE && super.shouldExecute();
			}
		});
		this.goalSelector.addGoal(8, new LookAtGoal(this, PlayerEntity.class, 8.0F));
		this.goalSelector.addGoal(9, new LookRandomlyGoal(this));

		this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
		this.targetSelector.addGoal(3, new HurtByTargetGoal(this, PlayerEntity.class));
		// nettoie les monstres autour d'elle, mais jamais les creepers (ils exploseraient sur son maitre)
		this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<MobEntity>(this, MobEntity.class, 5, true, false,
				e -> e instanceof IMob && !(e instanceof CreeperEntity) && isTamed() && !horsService()));
	}

	/** Portee en plus (carre, en blocs^2) pour les compagnons a longue lame. */
	protected double porteeBonus() {
		return 0;
	}

	@Override
	public boolean shouldAttackEntity(LivingEntity cible, LivingEntity maitre) {
		if (cible instanceof PlayerEntity || cible instanceof CreeperEntity)
			return false;
		if (cible instanceof TameableEntity && ((TameableEntity) cible).isTamed())
			return false;
		return true;
	}

	@Override
	public boolean canAttack(LivingEntity cible) {
		if (cible == getOwner() || cible instanceof Compagnon && isTamed() && ((Compagnon) cible).getOwner() == getOwner())
			return false;
		return super.canAttack(cible);
	}

	// ------------------------------------------------------------------ vie de tous les jours
	@Override
	public void livingTick() {
		super.livingTick();
		this.updateArmSwingProgress();
		if (this.world.isRemote)
			return;
		if (horsService()) {
			setAttackTarget(null);
			getNavigator().clearPath();
			if (++this.repos >= 900)
				relever(getMaxHealth() * 0.3F);
			else if (this.repos % 20 == 0)
				((ServerWorld) this.world).spawnParticle(ParticleTypes.SMOKE, getPosX(), getPosY() + 1.0, getPosZ(), 2, 0.2, 0.2, 0.2, 0.01);
			return;
		}
		LivingEntity cible = getAttackTarget();
		if (cible != null && cible.isAlive()) {
			if (!armee())
				dire("combat");
			this.finCombat = this.ticksExisted + 80;
		}
		boolean enCombat = this.ticksExisted < this.finCombat;
		if (armee() != enCombat)
			this.dataManager.set(ARMEE, enCombat);
		// se repare doucement hors combat
		if (!enCombat && this.ticksExisted % 40 == 0 && getHealth() < getMaxHealth())
			heal(1.0F);
		LivingEntity maitre = getOwner();
		if (!isTamed() || maitre == null)
			return;
		// maitre en danger : pouvoir d'aide
		if (this.ticksExisted >= this.prochainSoin && maitre.isAlive() && getDistanceSq(maitre) < 16 * 16
				&& maitre.getHealth() < maitre.getMaxHealth() * 0.35F) {
			aiderMaitre(maitre);
			this.prochainSoin = this.ticksExisted + 1200;
		}
		// rend le butin ramasse quand il est tout pres
		if (this.ticksExisted % 20 == 0 && maitre instanceof PlayerEntity && getDistanceSq(maitre) < 3.5 * 3.5 && !this.sac.isEmpty())
			rendreButin((PlayerEntity) maitre);
		// petite replique de temps en temps
		if (this.ticksExisted >= this.prochaineReplique) {
			if (this.prochaineReplique > 0 && !enCombat && getDistanceSq(maitre) < 10 * 10)
				dire("flane");
			this.prochaineReplique = this.ticksExisted + 6000 + this.rand.nextInt(6000);
		}
	}

	/** Le butin est rendu des qu'il est pres ; ce que le maitre met lui-meme dans le sac (accroupi) y reste. */
	private boolean butinRamasse;

	private void rendreButin(PlayerEntity p) {
		if (!this.butinRamasse)
			return;
		for (int i = 0; i < this.sac.getSizeInventory(); i++) {
			ItemStack st = this.sac.getStackInSlot(i);
			if (!st.isEmpty() && p.inventory.addItemStackToInventory(st))
				this.sac.setInventorySlotContents(i, ItemStack.EMPTY);
		}
		this.butinRamasse = false;
		this.world.playSound(null, getPosition(), SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.NEUTRAL, 0.4F, 1.4F);
	}

	// ------------------------------------------------------------------ hors service au lieu de mourir
	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (source == DamageSource.OUT_OF_WORLD)
			return super.attackEntityFrom(source, amount);
		if (horsService() || isInvulnerableTo(source))
			return false;
		Entity auteur = source.getTrueSource();
		if (auteur != null && auteur == getOwner())
			return false;
		if (!this.world.isRemote && isTamed() && amount >= getHealth()) {
			tomber(true);
			return false;
		}
		return super.attackEntityFrom(source, amount);
	}

	private void tomber(boolean bruit) {
		setHealth(1.0F);
		this.dataManager.set(HORS_SERVICE, true);
		this.dataManager.set(ARMEE, false);
		this.repos = 0;
		setAttackTarget(null);
		getNavigator().clearPath();
		for (Goal.Flag f : Goal.Flag.values())
			this.goalSelector.disableFlag(f);
		this.targetSelector.disableFlag(Goal.Flag.TARGET);
		if (!bruit)
			return;
		dire("panne");
		this.world.playSound(null, getPosition(), SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.NEUTRAL, 0.8F, 1.3F);
	}

	private void relever(float vie) {
		this.dataManager.set(HORS_SERVICE, false);
		setHealth(Math.max(vie, 1.0F));
		for (Goal.Flag f : Goal.Flag.values())
			this.goalSelector.enableFlag(f);
		this.targetSelector.enableFlag(Goal.Flag.TARGET);
		dire("repare");
		jouer(ANIM_SALUT);
		this.world.playSound(null, getPosition(), SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.NEUTRAL, 0.8F, 1.4F);
	}

	// ------------------------------------------------------------------ interactions
	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		ItemStack st = joueur.getHeldItem(main);
		boolean client = this.world.isRemote;
		if (!isTamed()) {
			if (objetRecrutement(st)) {
				if (!client) {
					if (!joueur.abilities.isCreativeMode)
						st.shrink(1);
					setTamedBy(joueur);
					this.dataManager.set(ORDRE, SUIVRE);
					this.world.setEntityState(this, (byte) 7);
					jouer(ANIM_SALUT);
					dire("recrue");
				}
				return ActionResultType.func_233537_a_(client);
			}
			return ActionResultType.PASS;
		}
		if (!isOwner(joueur))
			return ActionResultType.PASS;
		if (objetReparation(st) && (horsService() || getHealth() < getMaxHealth())) {
			if (!client) {
				if (!joueur.abilities.isCreativeMode)
					st.shrink(1);
				if (horsService())
					relever(getMaxHealth() * 0.5F);
				else
					heal(getMaxHealth() * 0.25F);
				((ServerWorld) this.world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, getPosX(), getPosY() + 1.2, getPosZ(), 8, 0.3, 0.5, 0.3, 0);
			}
			return ActionResultType.func_233537_a_(client);
		}
		if (horsService())
			return ActionResultType.PASS;
		if (st.getItem() instanceof net.minecraft.item.DyeItem && nbTenues() > 1) {
			if (!client)
				this.dataManager.set(TENUE, (byte) ((tenue() + 1) % nbTenues()));
			return ActionResultType.func_233537_a_(client);
		}
		if (joueur.isSecondaryUseActive()) {
			if (!client) {
				this.butinRamasse = false;
				joueur.openContainer(new SimpleNamedContainerProvider((id, inv, p) -> new ChestContainer(ContainerType.GENERIC_9X3, id, inv, this.sac, 3),
						new StringTextComponent("Sac de " + nom())));
				this.world.playSound(null, getPosition(), SoundEvents.ITEM_ARMOR_EQUIP_LEATHER, SoundCategory.NEUTRAL, 0.8F, 1.2F);
				dire("sac");
			}
			return ActionResultType.func_233537_a_(client);
		}
		if (st.isEmpty()) {
			if (!client) {
				byte o = (byte) ((ordre() + 1) % 3);
				this.dataManager.set(ORDRE, o);
				setAttackTarget(null);
				getNavigator().clearPath();
				this.poste = o == TENIR ? getPosition() : null;
				dire(o == SUIVRE ? "suivre" : o == TENIR ? "tenir" : "libre");
				if (o == TENIR)
					jouer(ANIM_ANALYSE);
			}
			return ActionResultType.func_233537_a_(client);
		}
		return ActionResultType.PASS;
	}

	/** Envoie une replique au maitre (barre d'action). */
	protected void dire(String cle) {
		if (this.world.isRemote)
			return;
		String r = replique(cle);
		LivingEntity m = getOwner();
		if (r != null && m instanceof PlayerEntity)
			((PlayerEntity) m).sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + nom() + " : " + TextFormatting.WHITE + r), true);
	}

	// ------------------------------------------------------------------ sauvegarde
	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putByte("Ordre", ordre());
		nbt.putBoolean("HorsService", horsService());
		nbt.putByte("Tenue", (byte) tenue());
		if (this.poste != null) {
			nbt.putInt("PosteX", this.poste.getX());
			nbt.putInt("PosteY", this.poste.getY());
			nbt.putInt("PosteZ", this.poste.getZ());
		}
		ListNBT l = new ListNBT();
		for (int i = 0; i < this.sac.getSizeInventory(); i++) {
			ItemStack st = this.sac.getStackInSlot(i);
			if (!st.isEmpty()) {
				CompoundNBT t = new CompoundNBT();
				t.putByte("Slot", (byte) i);
				st.write(t);
				l.add(t);
			}
		}
		nbt.put("Sac", l);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.dataManager.set(ORDRE, nbt.getByte("Ordre"));
		this.dataManager.set(TENUE, nbt.getByte("Tenue"));
		if (nbt.contains("PosteX"))
			this.poste = new BlockPos(nbt.getInt("PosteX"), nbt.getInt("PosteY"), nbt.getInt("PosteZ"));
		ListNBT l = nbt.getList("Sac", 10);
		for (int i = 0; i < l.size(); i++) {
			CompoundNBT t = l.getCompound(i);
			int k = t.getByte("Slot") & 255;
			if (k < this.sac.getSizeInventory())
				this.sac.setInventorySlotContents(k, ItemStack.read(t));
		}
		if (nbt.getBoolean("HorsService"))
			tomber(false);
	}

	@Override
	protected void dropInventory() {
		super.dropInventory();
		InventoryHelper.dropInventoryItems(this.world, this, this.sac);
	}

	// ------------------------------------------------------------------ animations
	private String speciale = "";
	private String joue = "";
	private int specialeFin;
	private boolean frappe;
	private long debutFrappe;

	/** Joue une animation speciale (cote serveur : envoyee aux clients). */
	protected void jouer(byte id) {
		if (!this.world.isRemote)
			this.world.setEntityState(this, id);
	}

	protected String nomAnimation(byte id) {
		return id == ANIM_ANALYSE ? "analyse" : id == ANIM_SALUT ? "salut" : id == ANIM_FENTE ? "fente" : id == ANIM_SORT ? "sort" : null;
	}

	protected int dureeAnimation(byte id) {
		return id == ANIM_ANALYSE ? 48 : id == ANIM_SALUT ? 32 : id == ANIM_FENTE ? 14 : 24;
	}

	@Override
	public void handleStatusUpdate(byte id) {
		String n = nomAnimation(id);
		if (n != null) {
			this.speciale = n;
			this.joue = "";
			this.specialeFin = this.ticksExisted + dureeAnimation(id);
		} else
			super.handleStatusUpdate(id);
	}

	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		AnimationController<?> c = event.getController();
		if (horsService() || this.dead) {
			c.setAnimation(new AnimationBuilder().addAnimation("death", EDefaultLoopTypes.HOLD_ON_LAST_FRAME));
			return PlayState.CONTINUE;
		}
		if (event.isMoving()) {
			c.setAnimation(new AnimationBuilder().addAnimation(armee() ? "run" : "walk", EDefaultLoopTypes.LOOP));
			return PlayState.CONTINUE;
		}
		String repos = armee() ? "garde" : isTamed() && ordre() == TENIR ? "attente" : "idle";
		c.setAnimation(new AnimationBuilder().addAnimation(repos, EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	private <E extends IAnimatable> PlayState attaque(AnimationEvent<E> event) {
		if (horsService() || this.ticksExisted < this.specialeFin)
			return PlayState.STOP;
		if (getSwingProgress(event.getPartialTick()) > 0f && !this.frappe) {
			this.frappe = true;
			this.debutFrappe = this.world.getGameTime();
			event.getController().markNeedsReload();
			event.getController().setAnimation(new AnimationBuilder().addAnimation("attack", EDefaultLoopTypes.PLAY_ONCE));
		}
		if (this.frappe && this.debutFrappe + 16L <= this.world.getGameTime())
			this.frappe = false;
		return this.frappe ? PlayState.CONTINUE : PlayState.STOP;
	}

	private <E extends IAnimatable> PlayState special(AnimationEvent<E> event) {
		if (horsService() || this.ticksExisted >= this.specialeFin) {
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

	/** Animation en boucle sur un controleur a part (ex. le sac lévitant d'Aetheria) ; null = aucune. */
	protected String animationFond() {
		return null;
	}

	private <E extends IAnimatable> PlayState fond(AnimationEvent<E> event) {
		String n = animationFond();
		if (n == null || horsService())
			return PlayState.STOP;
		event.getController().setAnimation(new AnimationBuilder().addAnimation(n, EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 4, this::mouvement));
		data.addAnimationController(new AnimationController<>(this, "attaque", 2, this::attaque));
		data.addAnimationController(new AnimationController<>(this, "special", 2, this::special));
		data.addAnimationController(new AnimationController<>(this, "fond", 0, this::fond));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}

	// ------------------------------------------------------------------ buts propres aux compagnons
	/** Blessee (moins d'un quart de vie) : rompt le combat et revient pres du maitre le temps de se reparer. */
	static class Reculer extends Goal {
		private final Compagnon c;

		Reculer(Compagnon c) {
			this.c = c;
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean shouldExecute() {
			LivingEntity m = c.getOwner();
			return c.isTamed() && m != null && c.getAttackTarget() != null && c.getHealth() < c.getMaxHealth() * 0.25F && c.getDistanceSq(m) > 9;
		}

		@Override
		public void startExecuting() {
			c.setAttackTarget(null);
			LivingEntity m = c.getOwner();
			if (m != null)
				c.getNavigator().tryMoveToEntityLiving(m, 1.3);
		}

		@Override
		public boolean shouldContinueExecuting() {
			LivingEntity m = c.getOwner();
			return m != null && !c.getNavigator().noPath() && c.getDistanceSq(m) > 9;
		}
	}

	/** Ordre TENIR : reste a son poste et y revient apres chaque combat. */
	static class Poste extends Goal {
		private final Compagnon c;

		Poste(Compagnon c) {
			this.c = c;
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean shouldExecute() {
			return c.ordre() == TENIR && c.poste != null && c.getAttackTarget() == null
					&& c.getPosition().distanceSq(c.poste) > 2.5 * 2.5;
		}

		@Override
		public void startExecuting() {
			c.getNavigator().tryMoveToXYZ(c.poste.getX() + 0.5, c.poste.getY(), c.poste.getZ() + 0.5, 1.0);
		}

		@Override
		public boolean shouldContinueExecuting() {
			return c.getAttackTarget() == null && !c.getNavigator().noPath();
		}
	}

	/** Ramasse le butin qui traine (hors combat, pres du maitre) et le range dans son sac. */
	static class Ramasser extends Goal {
		private final Compagnon c;
		private ItemEntity vise;

		Ramasser(Compagnon c) {
			this.c = c;
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		private boolean bon(ItemEntity ie) {
			LivingEntity m = c.getOwner();
			return ie.isAlive() && ie.ticksExisted > 40 && !ie.getItem().isEmpty()
					&& (m == null || ie.getThrowerId() == null || !ie.getThrowerId().equals(m.getUniqueID()));
		}

		@Override
		public boolean shouldExecute() {
			if (!c.isTamed() || c.ordre() == TENIR || c.armee() || c.getAttackTarget() != null || c.ticksExisted < c.prochainRamassage)
				return false;
			c.prochainRamassage = c.ticksExisted + 20;
			LivingEntity m = c.getOwner();
			if (m != null && c.getDistanceSq(m) > 12 * 12)
				return false;
			List<ItemEntity> l = c.world.getEntitiesWithinAABB(ItemEntity.class, c.getBoundingBox().grow(7, 3, 7), this::bon);
			this.vise = null;
			double best = Double.MAX_VALUE;
			for (ItemEntity ie : l) {
				double d = c.getDistanceSq(ie);
				if (d < best) {
					best = d;
					this.vise = ie;
				}
			}
			return this.vise != null;
		}

		@Override
		public void startExecuting() {
			c.getNavigator().tryMoveToEntityLiving(this.vise, 1.1);
		}

		@Override
		public boolean shouldContinueExecuting() {
			return this.vise != null && this.vise.isAlive() && c.getAttackTarget() == null && c.getDistanceSq(this.vise) < 10 * 10;
		}

		@Override
		public void tick() {
			if (this.vise == null)
				return;
			if (c.getDistanceSq(this.vise) < 2.0 * 2.0) {
				AxisAlignedBB zone = c.getBoundingBox().grow(2.0, 1.0, 2.0);
				for (ItemEntity ie : c.world.getEntitiesWithinAABB(ItemEntity.class, zone, this::bon)) {
					ItemStack reste = c.sac.addItem(ie.getItem().copy());
					if (reste.isEmpty())
						ie.remove();
					else
						ie.setItem(reste);
					c.butinRamasse = true;
				}
				if (isPlein())
					c.dire("plein");
				this.vise = null;
			} else if (c.getNavigator().noPath())
				c.getNavigator().tryMoveToEntityLiving(this.vise, 1.1);
		}

		private boolean isPlein() {
			for (int i = 0; i < c.sac.getSizeInventory(); i++)
				if (c.sac.getStackInSlot(i).isEmpty())
					return false;
			return true;
		}
	}
}
