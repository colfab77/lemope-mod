package net.mcreator.lemopemod.geants;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.server.ServerBossInfo;
import net.minecraft.world.World;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.GameRules;
import net.minecraft.world.BossInfo;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.Util;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.tags.BlockTags;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.nord.ActionAnimee;

import javax.annotation.Nullable;

import java.util.UUID;
import java.util.Map;
import java.util.HashMap;
import java.util.EnumSet;

/**
 * Geants vikings et trolls (voir Colosse).
 * Les geants sont un peuple fier : ils laissent passer le joueur, mais chassent les trolls ; qui en frappe un a affaire a tous ceux du coin.
 * Les trolls attaquent, sauf le passeur, qui demande d'abord son peage. Au soleil, un troll devient pierre jusqu'a l'ombre ou la nuit.
 */
public class GeantEntity extends MonsterEntity implements IAnimatable {
	private static final DataParameter<Boolean> PIERRE = EntityDataManager.createKey(GeantEntity.class, DataSerializers.BOOLEAN);
	private static final DataParameter<Boolean> COMBAT = EntityDataManager.createKey(GeantEntity.class, DataSerializers.BOOLEAN);
	private static final DataParameter<Boolean> PEAGE = EntityDataManager.createKey(GeantEntity.class, DataSerializers.BOOLEAN);
	private static final int DUREE_MORT = 60, JOUR = 24000, PATIENCE = 300;
	private static final double ABANDON = 48;

	private final AnimationFactory factory = new AnimationFactory(this);
	private final ActionAnimee action = new ActionAnimee();
	private final ServerBossInfo barre = new net.mcreator.lemopemod.equilibre.BarreBoss(this, BossInfo.Color.BLUE, BossInfo.Overlay.NOTCHED_10);
	private final Map<UUID, Long> payes = new HashMap<>();
	public final Colosse colosse;
	private Combat combat;
	private boolean rage;
	private int cri, prochainCri;

	public GeantEntity(EntityType<? extends GeantEntity> type, World world, Colosse colosse) {
		super(type, world);
		this.colosse = colosse;
		this.stepHeight = colosse == Colosse.PASSEUR ? 1.0F : 1.6F;
		this.experienceValue = colosse.experience;
		this.barre.setVisible(false);
		if (world != null && !world.isRemote)
			this.buts();
	}

	/** Appele depuis le constructeur (et non registerGoals) : le colosse doit etre connu. */
	private void buts() {
		this.goalSelector.addGoal(0, new SwimGoal(this));
		this.goalSelector.addGoal(1, this.combat = new Combat());
		if (this.colosse == Colosse.PASSEUR)
			this.goalSelector.addGoal(2, new Peage());
		this.goalSelector.addGoal(4, new WaterAvoidingRandomWalkingGoal(this, 0.7));
		this.goalSelector.addGoal(5, new LookAtGoal(this, PlayerEntity.class, 16F));
		this.goalSelector.addGoal(6, new LookRandomlyGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		if (this.colosse == Colosse.PASSEUR)
			return;
		if (this.colosse.troll)
			this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, GeantEntity.class, 20, true, false,
				e -> rival(e) && !((GeantEntity) e).petrifie()));
	}

	/** Geants contre trolls ; le passeur, lui, ne se mele de rien. */
	private boolean rival(Entity e) {
		return e instanceof GeantEntity && ((GeantEntity) e).colosse.troll != this.colosse.troll && ((GeantEntity) e).colosse != Colosse.PASSEUR
				&& this.colosse != Colosse.PASSEUR;
	}

	private static boolean proie(@Nullable LivingEntity e) {
		return e != null && e.isAlive() && !(e instanceof PlayerEntity && (((PlayerEntity) e).isCreative() || e.isSpectator()));
	}

	@Override
	public boolean isOnSameTeam(Entity e) {
		return e instanceof GeantEntity ? ((GeantEntity) e).colosse.troll == this.colosse.troll : super.isOnSameTeam(e);
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(PIERRE, false);
		this.dataManager.register(COMBAT, false);
		this.dataManager.register(PEAGE, false);
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	// ------------------------------------------------------------------ la pierre et le soleil
	public boolean petrifie() {
		return this.dataManager.get(PIERRE);
	}

	private boolean soleil() {
		return this.world.isDaytime() && !this.world.isRaining() && this.world.canSeeSky(new BlockPos(this.getPosX(), this.getPosYEye(), this.getPosZ()));
	}

	private void petrifier(boolean oui) {
		this.dataManager.set(PIERRE, oui);
		this.dataManager.set(PEAGE, false);
		if (oui) {
			this.setAttackTarget(null);
			this.getNavigator().clearPath();
			this.combat.coup = null;
		}
		this.playSound(oui ? SoundEvents.BLOCK_ANCIENT_DEBRIS_PLACE : SoundEvents.BLOCK_ANCIENT_DEBRIS_BREAK, 2F, 0.5F);
		((ServerWorld) this.world).spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, Blocks.STONE.getDefaultState()), this.getPosX(),
				this.getPosYHeight(0.5), this.getPosZ(), 60, this.getWidth() * 0.4, this.getHeight() * 0.3, this.getWidth() * 0.4, 0.1);
		if (!oui)
			crier();
	}

	@Override
	protected boolean isMovementBlocked() {
		return super.isMovementBlocked() || petrifie();
	}

	@Override
	public boolean canBePushed() {
		return !petrifie() && super.canBePushed();
	}

	private void crier() {
		this.cri = Colosse.Coup.CRI.duree;
		this.prochainCri = 700;
		this.world.setEntityState(this, Colosse.Coup.CRI.id);
		this.playSound(this.colosse.troll ? SoundEvents.ENTITY_RAVAGER_ROAR : this.colosse == Colosse.JARL ? SoundEvents.EVENT_RAID_HORN : SoundEvents.ENTITY_VINDICATOR_CELEBRATE,
				this.colosse == Colosse.JARL ? 8F : 2.5F, this.colosse == Colosse.JARL ? 0.8F : 0.6F);
	}

	// ------------------------------------------------------------------ la vie de tous les jours
	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote)
			return;
		if (this.cri > 0)
			this.cri--;
		if (this.prochainCri > 0)
			this.prochainCri--;
		LivingEntity cible = this.getAttackTarget();
		if (cible != null && (!proie(cible) || this.getDistanceSq(cible) > ABANDON * ABANDON || cible instanceof GeantEntity && ((GeantEntity) cible).petrifie())) {
			this.setAttackTarget(null);
			cible = null;
		}
		boolean bat = cible != null;
		if (this.dataManager.get(COMBAT) != bat)
			this.dataManager.set(COMBAT, bat);
		if (this.colosse == Colosse.JARL) {
			this.barre.setVisible(cible instanceof PlayerEntity);
			this.barre.setPercent(this.getHealth() / this.getMaxHealth());
		}
		// une fois par seconde : le premier rayon du matin les fige (une creature sans intelligence, posee pour le decor, reste comme elle est)
		if (this.colosse.troll && this.isAlive() && !this.isAIDisabled() && this.ticksExisted % 20 == 0 && petrifie() != soleil())
			petrifier(!petrifie());
		if (this.colosse == Colosse.MOUSSU && !petrifie() && this.ticksExisted % 20 == 0 && !this.isBurning() && this.getHealth() < this.getMaxHealth() && this.isAlive()) {
			this.heal(1.5F);
			((ServerWorld) this.world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, this.getPosX(), this.getPosYHeight(0.7), this.getPosZ(), 4, 0.9, 0.9, 0.9, 0);
		}
		if (this.colosse == Colosse.BERSERKER && this.isAlive() && !this.isAIDisabled())
			enrager(bat);
		// trop grands pour les sous-bois : en combat, ils arrachent les feuilles qui les bloquent
		if (bat && this.collidedHorizontally && this.ticksExisted % 10 == 0 && this.world.getGameRules().getBoolean(GameRules.MOB_GRIEFING)) {
			AxisAlignedBB b = this.getBoundingBox().grow(0.7, 0, 0.7);
			for (BlockPos p : BlockPos.getAllInBoxMutable(new BlockPos(b.minX, b.minY, b.minZ), new BlockPos(b.maxX, b.maxY, b.maxZ)))
				if (this.world.getBlockState(p).isIn(BlockTags.LEAVES))
					this.world.destroyBlock(p, true, this);
		}
	}

	/** Blesse (moins de 40 % de vie), le berserker devient fou : plus vite, plus fort, jusqu'a la fin du combat. */
	private void enrager(boolean bat) {
		boolean fou = bat && this.getHealth() < this.getMaxHealth() * 0.4F;
		if (fou && !this.rage)
			crier();
		this.rage = fou;
		if (!fou || this.ticksExisted % 20 != 0)
			return;
		this.addPotionEffect(new EffectInstance(Effects.SPEED, 40, 1, false, false));
		this.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 40, 0, false, false));
		((ServerWorld) this.world).spawnParticle(ParticleTypes.ANGRY_VILLAGER, this.getPosX(), this.getPosYHeight(0.95), this.getPosZ(), 6, 0.8, 0.4, 0.8, 0);
	}

	@Override
	public void setAttackTarget(@Nullable LivingEntity cible) {
		if (cible != null && this.getAttackTarget() == null && !this.world.isRemote && this.prochainCri == 0 && this.isAlive() && !petrifie())
			crier();
		super.setAttackTarget(cible);
	}

	// ------------------------------------------------------------------ coups recus
	@Override
	public boolean attackEntityFrom(DamageSource source, float degats) {
		if (source == DamageSource.FALL || source == DamageSource.IN_WALL || source == DamageSource.CACTUS)
			return false;
		if (this.world.isRemote)
			return super.attackEntityFrom(source, degats);
		Entity qui = source.getImmediateSource();
		if (petrifie() && !source.canHarmInCreative()) {
			boolean pioche = qui instanceof PlayerEntity && ((PlayerEntity) qui).getHeldItemMainhand().getItem() instanceof PickaxeItem;
			degats *= pioche ? 1.2F : 0.2F;
			this.playSound(SoundEvents.BLOCK_STONE_BREAK, 1.2F, 0.6F);
		} else if (this.colosse == Colosse.GUERRIERE && this.combat != null && this.combat.coup == null && qui != null && !source.isUnblockable() && devant(qui, 0.35)) {
			degats *= 0.5F; // le grand bouclier : il faut la contourner, ou frapper pendant qu'elle attaque
			this.playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1.4F, 0.7F);
		}
		boolean fait = super.attackEntityFrom(source, degats);
		if (fait && source.getTrueSource() instanceof LivingEntity && !petrifie())
			appeler((LivingEntity) source.getTrueSource());
		return fait;
	}

	/** Les autres geants (ou trolls) des environs viennent aider. */
	private void appeler(LivingEntity ennemi) {
		if (!proie(ennemi) || this.isOnSameTeam(ennemi) || this.colosse == Colosse.PASSEUR)
			return;
		for (GeantEntity g : this.world.getEntitiesWithinAABB(GeantEntity.class, this.getBoundingBox().grow(28, 12, 28)))
			if (g != this && g.isOnSameTeam(this) && g.colosse != Colosse.PASSEUR && g.getAttackTarget() == null && g.isAlive() && !g.petrifie())
				g.setAttackTarget(ennemi);
	}

	private boolean devant(Entity e, double cosinus) {
		float a = this.renderYawOffset * ((float) Math.PI / 180F);
		Vector3d v = new Vector3d(e.getPosX() - this.getPosX(), 0, e.getPosZ() - this.getPosZ()).normalize();
		return v.x * -MathHelper.sin(a) + v.z * MathHelper.cos(a) > cosinus;
	}

	@Override
	public boolean onLivingFall(float distance, float multiplicateur) {
		return false;
	}

	// ------------------------------------------------------------------ se battre
	private class Combat extends Goal {
		private Colosse.Coup coup;
		private LivingEntity cible;
		private int temps, attente, chemin, seismeDans;

		Combat() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			return proie(getAttackTarget());
		}

		@Override
		public boolean shouldContinueExecuting() {
			return this.coup != null || proie(getAttackTarget());
		}

		@Override
		public void startExecuting() {
			this.coup = null;
			this.attente = 0;
			this.chemin = 0;
			this.seismeDans = 80;
		}

		@Override
		public void resetTask() {
			this.coup = null;
			this.cible = null;
			getNavigator().clearPath();
		}

		@Override
		public void tick() {
			if (this.seismeDans > 0)
				this.seismeDans--;
			if (this.coup != null) {
				frapper();
				return;
			}
			LivingEntity c = getAttackTarget();
			if (c == null)
				return;
			getLookController().setLookPositionWithEntity(c, 30.0F, 30.0F);
			if (cri > 0) {
				getNavigator().clearPath();
				return;
			}
			if (this.attente > 0)
				this.attente--;
			double d = getDistance(c), portee = portee(c);
			boolean voit = canEntityBeSeen(c) || d < portee * 0.6;
			if (this.attente == 0 && voit && d < portee * (colosse == Colosse.GUERRIERE ? 1.7 : 1.0)) {
				choisir(c, d < portee);
			} else if (d < portee * 0.5) {
				getNavigator().clearPath();
			} else if (--this.chemin <= 0) {
				this.chemin = 8 + getRNG().nextInt(6);
				// trop large pour un vrai chemin entre les arbres : il fonce tout droit
				if (!getNavigator().tryMoveToEntityLiving(c, 1.25))
					getMoveHelper().setMoveTo(c.getPosX(), c.getPosY(), c.getPosZ(), 1.0);
			}
		}

		private double portee(LivingEntity c) {
			return colosse.largeur * 0.5 + colosse.allonge + c.getWidth() * 0.5;
		}

		private void choisir(LivingEntity c, boolean pres) {
			Colosse.Coup k = pres ? colosse.coups[getRNG().nextInt(colosse.coups.length)] : Colosse.Coup.ESTOC;
			if (k == Colosse.Coup.SEISME && this.seismeDans > 0)
				k = Colosse.Coup.FRAPPE;
			if (k == Colosse.Coup.SEISME)
				this.seismeDans = 160;
			this.coup = k;
			this.cible = c;
			this.temps = 0;
			world.setEntityState(GeantEntity.this, k.id);
			getNavigator().clearPath();
			playSound(colosse.troll ? SoundEvents.ENTITY_RAVAGER_ATTACK : SoundEvents.ENTITY_VINDICATOR_AMBIENT, 1.5F, 0.55F);
		}

		private void frapper() {
			this.temps++;
			if (this.cible != null && this.temps < this.coup.touche - 2) {
				getLookController().setLookPositionWithEntity(this.cible, 30.0F, 30.0F);
				faceEntity(this.cible, 30.0F, 30.0F);
				renderYawOffset = rotationYaw;
			}
			if (this.coup == Colosse.Coup.ESTOC && this.temps == 9 && this.cible != null) {
				double elan = MathHelper.clamp((getDistance(this.cible) - 3) * 0.28, 0, 1.3);
				float a = rotationYaw * ((float) Math.PI / 180F);
				setMotion(-MathHelper.sin(a) * elan, 0.12, MathHelper.cos(a) * elan);
			}
			if (this.temps == this.coup.touche)
				toucher(this.coup, this.cible);
			if (this.temps >= this.coup.duree) {
				this.attente = rage ? 2 : this.coup == Colosse.Coup.SEISME ? 20 : 8;
				this.coup = null;
				this.cible = null;
			}
		}
	}

	/** Un joueur n'est touche que si le combat le concerne : on peut regarder geants et trolls se battre. */
	private boolean blesse(LivingEntity e, @Nullable LivingEntity cible) {
		if (e == this || !proie(e) || this.isOnSameTeam(e))
			return false;
		if (e == cible || rival(e))
			return true;
		if (e instanceof PlayerEntity)
			return this.colosse.troll && this.colosse != Colosse.PASSEUR || cible instanceof PlayerEntity;
		return e instanceof MobEntity && ((MobEntity) e).getAttackTarget() == this;
	}

	private void toucher(Colosse.Coup coup, @Nullable LivingEntity cible) {
		double portee = this.colosse.largeur * 0.5 + this.colosse.allonge;
		double rayon = coup == Colosse.Coup.SEISME ? portee + 2.5 : portee + 0.8;
		float force = (float) this.colosse.degats * coup.force * (this.rage ? 1.3F : 1F);
		float a = this.renderYawOffset * ((float) Math.PI / 180F);
		double fx = -MathHelper.sin(a), fz = MathHelper.cos(a);
		for (LivingEntity e : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(rayon, 2, rayon))) {
			if (!blesse(e, cible))
				continue;
			double d = this.getDistance(e) - e.getWidth() * 0.5;
			boolean pris;
			switch (coup) {
				case SEISME :
					pris = d < rayon && e.getPosY() < this.getPosY() + 2.5 && (e.isOnGround() || d < 3);
					break;
				case BALAYE :
					pris = d < rayon && devant(e, 0.1);
					break;
				case ESTOC :
					pris = d < rayon && devant(e, 0.88);
					break;
				case GIFLE :
					pris = d < rayon - 1 && e == cible && devant(e, 0.3);
					break;
				default :
					pris = d < rayon && devant(e, 0.75);
			}
			// colle contre ses jambes, on n'est pas a l'abri
			if (!pris && (e != cible || d > this.colosse.largeur * 0.5 + 0.8))
				continue;
			if (!e.attackEntityFrom(DamageSource.causeMobDamage(this), force))
				continue;
			if (coup == Colosse.Coup.SEISME) {
				e.setMotion(e.getMotion().x * 0.3 + (e.getPosX() - this.getPosX()) * 0.05, e instanceof GeantEntity ? 0.3 : 0.85, e.getMotion().z * 0.3 + (e.getPosZ() - this.getPosZ()) * 0.05);
				e.velocityChanged = true;
				if (this.colosse == Colosse.JARL)
					e.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60, 1));
			} else if (coup == Colosse.Coup.BALAYE) {
				e.applyKnockback(1.0F, -fz * 0.8 - fx * 0.6, fx * 0.8 - fz * 0.6);
			} else {
				e.applyKnockback(coup == Colosse.Coup.GIFLE ? 1.8F : 0.7F, -fx, -fz);
			}
		}
		if (coup == Colosse.Coup.GIFLE || coup == Colosse.Coup.CRI)
			return;
		ServerWorld m = (ServerWorld) this.world;
		if (coup == Colosse.Coup.SEISME) {
			for (int i = 0; i < 40; i++) {
				double t = i * Math.PI / 20;
				for (double r = rayon * 0.5; r <= rayon; r += rayon * 0.5) {
					double x = this.getPosX() + Math.cos(t) * r, z = this.getPosZ() + Math.sin(t) * r;
					m.spawnParticle(sol(x, z), x, this.getPosY() + 0.2, z, 3, 0.2, 0.1, 0.2, 0.2);
					if (this.colosse == Colosse.JARL && i % 2 == 0)
						m.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, x, this.getPosY() + 0.2, z, 2, 0.1, 0.4, 0.1, 0.03);
				}
			}
			this.playSound(SoundEvents.ENTITY_GENERIC_EXPLODE, 1.6F, 0.6F);
		} else if (coup == Colosse.Coup.FRAPPE) {
			double x = this.getPosX() + fx * portee * 0.9, z = this.getPosZ() + fz * portee * 0.9;
			m.spawnParticle(sol(x, z), x, this.getPosY() + 0.3, z, 30, 0.7, 0.2, 0.7, 0.2);
			this.playSound(SoundEvents.ENTITY_IRON_GOLEM_ATTACK, 1.6F, 0.5F);
		} else {
			this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 1.8F, 0.5F);
		}
	}

	private BlockParticleData sol(double x, double z) {
		BlockState s = this.world.getBlockState(new BlockPos(x, this.getPosY() - 0.5, z));
		return new BlockParticleData(ParticleTypes.BLOCK, s.isAir() ? Blocks.STONE.getDefaultState() : s);
	}

	// ------------------------------------------------------------------ le peage du passeur
	private static final String[] PIECES = {"piece_cuivre", "piece_argent", "piece_or", "piece_mithril"};

	private static boolean monnaie(Item i) {
		if (i == Items.GOLD_NUGGET || i == Items.GOLD_INGOT || i == Items.EMERALD)
			return true;
		ResourceLocation n = i.getRegistryName();
		return n != null && n.getNamespace().equals("lemopemodv2") && java.util.Arrays.asList(PIECES).contains(n.getPath());
	}

	private boolean enRegle(PlayerEntity j) {
		Long t = this.payes.get(j.getUniqueID());
		return t != null && t > this.world.getGameTime();
	}

	private void parler(PlayerEntity j, String texte) {
		j.sendMessage(new StringTextComponent(TextFormatting.DARK_GREEN + "Troll passeur" + TextFormatting.RESET + " : « " + texte + " »"), Util.DUMMY_UUID);
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		ItemStack s = joueur.getHeldItem(main);
		if (this.colosse != Colosse.PASSEUR || main != Hand.MAIN_HAND || petrifie() || !this.isAlive())
			return super.func_230254_b_(joueur, main);
		if (this.world.isRemote)
			return monnaie(s.getItem()) ? ActionResultType.SUCCESS : ActionResultType.PASS;
		if (enRegle(joueur)) {
			parler(joueur, "Toi, déjà payé. Passe, passe.");
			return ActionResultType.SUCCESS;
		}
		if (!monnaie(s.getItem())) {
			parler(joueur, "Pas ça ! Une pièce, une pépite d'or, une émeraude… quelque chose qui brille.");
			return ActionResultType.SUCCESS;
		}
		if (!joueur.abilities.isCreativeMode)
			s.shrink(1);
		this.payes.put(joueur.getUniqueID(), this.world.getGameTime() + JOUR);
		this.dataManager.set(PEAGE, false);
		if (this.getAttackTarget() == joueur) {
			this.setAttackTarget(null);
			this.setRevengeTarget(null);
		}
		parler(joueur, "Ça brille ! Passe, petit. Et tiens, j'ai ça dans ma hotte.");
		String[] hotte = {"minecraft:lantern", "minecraft:slime_ball", "minecraft:lily_pad", "minecraft:salmon", "minecraft:name_tag", "minecraft:nautilus_shell",
				"lemopemodv2:champignon_profondeurs", "lemopemodv2:hydromel"};
		Item cadeau = ForgeRegistries.ITEMS.getValue(new ResourceLocation(hotte[this.rand.nextInt(hotte.length)]));
		if (cadeau != null && cadeau != Items.AIR)
			this.entityDropItem(new ItemStack(cadeau));
		this.playSound(SoundEvents.ENTITY_VILLAGER_YES, 1F, 0.5F);
		((ServerWorld) this.world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, this.getPosX(), this.getPosYHeight(0.8), this.getPosZ(), 12, 0.6, 0.5, 0.6, 0);
		return ActionResultType.SUCCESS;
	}

	/** Il barre la route, main tendue. Qui reste devant lui sans payer se fait rosser ; qui s'eloigne est laisse tranquille. */
	private class Peage extends Goal {
		private PlayerEntity joueur;
		private int temps, repos;

		Peage() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			if (getAttackTarget() != null || ticksExisted < this.repos || ticksExisted % 10 != 0)
				return false;
			this.joueur = world.getClosestPlayer(getPosX(), getPosY(), getPosZ(), 7, e -> e instanceof PlayerEntity && proie((LivingEntity) e) && !enRegle((PlayerEntity) e));
			return this.joueur != null && canEntityBeSeen(this.joueur);
		}

		@Override
		public boolean shouldContinueExecuting() {
			return getAttackTarget() == null && proie(this.joueur) && !enRegle(this.joueur) && getDistanceSq(this.joueur) < 12 * 12;
		}

		@Override
		public void startExecuting() {
			this.temps = 0;
			getNavigator().clearPath();
			dataManager.set(PEAGE, true);
			parler(this.joueur, "Halte ! Ici, on paie. Une pièce ou une pépite d'or, dans la main du troll !");
			playSound(SoundEvents.ENTITY_VILLAGER_TRADE, 1.4F, 0.45F);
		}

		@Override
		public void resetTask() {
			dataManager.set(PEAGE, false);
			this.repos = ticksExisted + 200;
			this.joueur = null;
		}

		@Override
		public void tick() {
			getLookController().setLookPositionWithEntity(this.joueur, 30.0F, 30.0F);
			faceEntity(this.joueur, 10.0F, 30.0F);
			this.temps++;
			if (this.temps == PATIENCE * 2 / 3)
				parler(this.joueur, "Troll compte jusqu'à trois. Troll sait pas compter plus loin.");
			else if (this.temps >= PATIENCE) {
				parler(this.joueur, "Pas payé ? Alors troll se sert !");
				setAttackTarget(this.joueur);
			}
		}
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putBoolean("Pierre", petrifie());
		ListNBT l = new ListNBT();
		for (Map.Entry<UUID, Long> p : this.payes.entrySet())
			if (p.getValue() > this.world.getGameTime()) {
				CompoundNBT c = new CompoundNBT();
				c.putUniqueId("Qui", p.getKey());
				c.putLong("Fin", p.getValue());
				l.add(c);
			}
		nbt.put("Payes", l);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.dataManager.set(PIERRE, nbt.getBoolean("Pierre"));
		ListNBT l = nbt.getList("Payes", Constants.NBT.TAG_COMPOUND);
		for (int i = 0; i < l.size(); i++)
			this.payes.put(l.getCompound(i).getUniqueId("Qui"), l.getCompound(i).getLong("Fin"));
	}

	// ------------------------------------------------------------------ apparition
	@Override
	public float getBlockPathWeight(BlockPos pos, IWorldReader monde) {
		return 0F;
	}

	/** Un colosse ne disparait pas sous les yeux : seulement a plus de 80 blocs. */
	@Override
	public boolean canDespawn(double distance) {
		return distance > 80 * 80;
	}

	/** On peut dormir pres d'eux, sauf si on est leur cible (ou s'il s'agit de trolls eveilles). */
	@Override
	public boolean func_230292_f_(PlayerEntity joueur) {
		return this.colosse.troll ? !petrifie() : this.getAttackTarget() == joueur;
	}

	@Override
	public boolean isNonBoss() {
		return this.colosse != Colosse.JARL;
	}

	@Override
	public void addTrackingPlayer(ServerPlayerEntity joueur) {
		super.addTrackingPlayer(joueur);
		if (this.colosse == Colosse.JARL)
			this.barre.addPlayer(joueur);
	}

	@Override
	public void removeTrackingPlayer(ServerPlayerEntity joueur) {
		super.removeTrackingPlayer(joueur);
		this.barre.removePlayer(joueur);
	}

	// ------------------------------------------------------------------ sons
	@Override
	@Nullable
	protected SoundEvent getAmbientSound() {
		return petrifie() ? null : this.colosse == Colosse.PASSEUR ? SoundEvents.ENTITY_WANDERING_TRADER_AMBIENT
				: this.colosse.troll ? SoundEvents.ENTITY_RAVAGER_AMBIENT : SoundEvents.ENTITY_PILLAGER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return petrifie() ? SoundEvents.BLOCK_STONE_HIT : this.colosse.troll ? SoundEvents.ENTITY_RAVAGER_HURT : SoundEvents.ENTITY_VINDICATOR_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return this.colosse.troll ? SoundEvents.ENTITY_RAVAGER_DEATH : SoundEvents.ENTITY_VINDICATOR_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState bloc) {
		if (this.colosse == Colosse.PASSEUR)
			super.playStepSound(pos, bloc);
		else
			this.playSound(SoundEvents.ENTITY_IRON_GOLEM_STEP, 1.2F, 0.45F);
	}

	@Override
	protected float getSoundPitch() {
		return 0.5F + this.rand.nextFloat() * 0.1F;
	}

	@Override
	protected float getSoundVolume() {
		return 1.4F;
	}

	@Override
	public int getTalkInterval() {
		return 240;
	}

	// ------------------------------------------------------------------ animations
	@Override
	@OnlyIn(Dist.CLIENT)
	public void handleStatusUpdate(byte id) {
		for (Colosse.Coup c : Colosse.Coup.values())
			if (c.id == id) {
				this.action.lancer(c.anim, c.duree, this.ticksExisted);
				return;
			}
		super.handleStatusUpdate(id);
	}

	/** Armes, cornes et ailes depassent largement la boite de collision. */
	@Override
	@OnlyIn(Dist.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		return this.getBoundingBox().grow(5, 4, 5);
	}

	/** La mort dure 3 secondes, le temps de tomber. */
	@Override
	protected void onDeathUpdate() {
		if (++this.deathTime < DUREE_MORT)
			return;
		this.remove();
		for (int i = 0; i < 40; i++)
			this.world.addParticle(this.colosse.troll ? new BlockParticleData(ParticleTypes.BLOCK, Blocks.STONE.getDefaultState()) : ParticleTypes.POOF,
					this.getPosXRandom(1.5), this.getPosY() + this.rand.nextDouble() * 1.5, this.getPosZRandom(1.5), 0, 0.05, 0);
	}

	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		boolean mort = this.getHealth() <= 0, bat = this.dataManager.get(COMBAT);
		String nom = mort ? "death" : petrifie() ? "pierre" : event.isMoving() ? bat ? "sprint" : "walk"
				: this.dataManager.get(PEAGE) ? "peage" : bat && this.colosse == Colosse.GUERRIERE ? "garde" : "idle";
		event.getController().setAnimation(new AnimationBuilder().addAnimation(nom, mort ? EDefaultLoopTypes.HOLD_ON_LAST_FRAME : EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	private <E extends IAnimatable> PlayState geste(AnimationEvent<E> event) {
		return this.getHealth() <= 0 || petrifie() ? PlayState.STOP : this.action.jouer(event, this.ticksExisted);
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 6, this::mouvement));
		data.addAnimationController(new AnimationController<>(this, "action", 2, this::geste));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
