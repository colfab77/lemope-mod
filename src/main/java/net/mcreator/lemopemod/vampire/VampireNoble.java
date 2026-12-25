package net.mcreator.lemopemod.vampire;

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
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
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
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.entity.monster.AbstractSkeletonEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.SpawnReason;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.outils.MeleeSur;
import net.mcreator.lemopemod.exsangue.SeigneurEntity;

import javax.annotation.Nullable;

import java.util.List;
import java.util.ArrayList;

/**
 * La cour d'Arkhangrad : les nobles vampires du roman de Brunelia, autour de Sanguina, Reine des Vampires et Regente.
 *
 * Nobles et pas sauvages : ils ne lancent jamais le combat. Clic droit : ils vous adressent la parole (une reverence et une replique).
 * Celui qui frappe l'un d'eux a toute la cour (32 blocs) contre lui. Leurs griffes volent la vie, et chacun a sa magie du sang
 * (toutes les 8 a 10 secondes en combat) :
 * - Lilispera (diplomate) : Charme (la cible titube, faiblit ; un monstre oublie sa cible) ;
 * - Lyssandra (rituels et sacrifices) : Saignee (degats, fletrissure, elle boit le sang) ;
 * - Vermilia (arts obscurs, necromancie) : releve deux squelettes pour 30 s et aveugle la cible ;
 * - Sanguina (la reine) : Maree de sang (tout ce qui l'attaque a 6 blocs est saigne, elle se soigne, la cour se regenere) ;
 * - Mordred (finances sombres) : Dette de sang (faim et faiblesse pour la cible, absorption pour lui) ;
 * - Ravena (comtesse) : se change en nuee de chauves-souris et reapparait dans le dos de sa cible ;
 * - Maximilien (chambellan) : Ordre de la cour (force et resistance pour tous les nobles proches).
 * Au soleil, a ciel ouvert, ils faiblissent (sauf Lilispera, sous son ombrelle).
 * Modeles, textures et animations : outils/vampires/fabriquer.py.
 */
public abstract class VampireNoble extends MonsterEntity implements IAnimatable {
	public static final String[] NOMS = {"lilispera", "lyssandra", "vermilia", "sanguina", "mordred", "ravena", "maximilien", "vladislav", "varlock"};
	public static final int LILISPERA = 0, LYSSANDRA = 1, VERMILIA = 2, SANGUINA = 3, MORDRED = 4, RAVENA = 5, MAXIMILIEN = 6, VLADISLAV = 7, VARLOCK = 8;
	static final byte ANIM_SORT = 72, ANIM_SALUT = 76;
	static final RedstoneParticleData SANG = new RedstoneParticleData(0.62F, 0.02F, 0.08F, 1.6F);
	private static final String MARQUE_INVOQUE = "lemope_vermilia";

	private final AnimationFactory factory = new AnimationFactory(this);
	private int recharge = 60;
	private int sortDans = -1;
	private int parleDans = 0;
	private final List<AbstractSkeletonEntity> invoques = new ArrayList<>();
	private final List<Integer> finInvoques = new ArrayList<>();

	protected VampireNoble(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = qui() == SANGUINA ? 120 : 50;
	}

	/** Lequel des nobles (indice dans NOMS). */
	public abstract int qui();

	public String nom() {
		return NOMS[qui()];
	}

	/** La nouvelle version (planche v6, plus grande, avec ses nouveaux pouvoirs) ; l'ancienne reste en jeu pour comparer. */
	public boolean nouveau() {
		return false;
	}

	static String titre(int q) {
		switch (q) {
			case LILISPERA :
				return "Lady Lilispera, diplomate d'Arkhangrad";
			case LYSSANDRA :
				return "Lyssandra Voilesang, ministre des Rituels et Sacrifices";
			case VERMILIA :
				return "Duchesse Vermilia Noctivagant, ministre des Arts obscurs";
			case SANGUINA :
				return "Sanguina, Reine des Vampires et Régente d'Arkhangrad";
			case MORDRED :
				return "Comte Mordred Noir-de-Nocturn, ministre des Finances sombres";
			case RAVENA :
				return "Comtesse Ravena Mortefaille, ministre d'Arkhangrad";
			case VLADISLAV :
				return "Vladislav Sombreflamme, ministre des Ombres et des Espions";
			case VARLOCK :
				return "Varlock Cœur-de-Nuit, maître vampire";
			default :
				return "Maximilien de Bloodworth, chambellan du Royaume vampirique";
		}
	}

	private static final String[][] REPLIQUES = {
			{"Quel plaisir inattendu. La diplomatie commence toujours par une politesse, voyageur.",
					"Le soleil est un hôte bien grossier. Heureusement, j'ai mon ombrelle.",
					"Arkhangrad accueille ceux qui savent tenir leur rang... et leur langue."},
			{"Le sang parle, quand on sait l'écouter. Le tien est bavard.",
					"Chaque rituel exige une offrande. Te proposes-tu ?",
					"Ne marche pas sur les cercles. Ils ne pardonnent pas."},
			{"Les morts m'obéissent mieux que les vivants. Ne me donne pas tort.",
					"La nécromancie est un art. Le reste n'est que du bruit.",
					"J'ai lu plus de grimoires que tu n'as vu de nuits."},
			{"Incline-toi devant la Régente d'Arkhangrad.",
					"La Légion des Ombres Nocturnes veille. Nocturn aussi.",
					"Brunelia m'a appris la guerre. Arkhangrad m'a appris la patience."},
			{"Tout se paie, mon ami. Surtout le sang.",
					"Les coffres d'Arkhangrad ne sont jamais vides. J'y veille.",
					"Une dette se rembourse toujours. Les intérêts aussi."},
			{"Les nuits sont longues à Mortefaille. Les invités, eux, ne restent jamais longtemps.",
					"Entends-tu les ailes ? Ce sont mes yeux.",
					"Ne te retourne pas trop vite. Je suis peut-être déjà derrière toi."},
			{"Le chambellan vous souhaite la bienvenue. Restez à votre place.",
					"Sa Majesté ne reçoit pas aujourd'hui. Revenez à la nuit tombée.",
					"L'étiquette de la cour est simple : on ne mord pas sans y être invité."},
			{"Je sais déjà ce que tu allais me dire. Le Chuchoteur me l'a soufflé.",
					"Chaque ombre d'Arkhangrad a des oreilles. Les miennes.",
					"Un secret bien gardé vaut une armée. Un secret vendu en vaut deux."},
			{"Mon maître m'a appris l'ombre. Ma lame m'a appris le reste.",
					"Dégaine, ou passe ton chemin.",
					"Le sang chante sur les runes de mon épée. Veux-tu l'entendre ?"}};

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new SwimGoal(this));
		this.goalSelector.addGoal(2, new MeleeSur(this, 1.15, true));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomWalkingGoal(this, 0.55));
		this.goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 10.0F));
		this.goalSelector.addGoal(7, new LookRandomlyGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, VampireNoble.class));
		// la maison rivale
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, SeigneurEntity.class, true));
	}

	@Override
	@Nullable
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT nbt) {
		this.enablePersistence();
		return super.onInitialSpawn(world, difficulty, reason, data, nbt);
	}

	@Override
	public boolean canDespawn(double distance) {
		return false;
	}

	@Override
	public boolean isOnSameTeam(Entity other) {
		if (other instanceof VampireNoble || estInvoque(other))
			return true;
		return super.isOnSameTeam(other);
	}

	private static boolean estInvoque(@Nullable Entity e) {
		return e != null && e.getPersistentData().getBoolean(MARQUE_INVOQUE);
	}

	// ================================================================== parler
	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		if (main != Hand.MAIN_HAND || this.getAttackTarget() != null)
			return super.func_230254_b_(joueur, main);
		if (!this.world.isRemote && this.parleDans <= 0) {
			this.parleDans = 40;
			this.getLookController().setLookPositionWithEntity(joueur, 30.0F, 30.0F);
			this.world.setEntityState(this, ANIM_SALUT);
			String[] r = REPLIQUES[qui()];
			joueur.sendStatusMessage(new StringTextComponent(TextFormatting.DARK_RED + titre(qui()) + TextFormatting.GRAY + " : « "
					+ TextFormatting.WHITE + r[this.rand.nextInt(r.length)] + TextFormatting.GRAY + " »"), false);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_EVOKER_AMBIENT, SoundCategory.NEUTRAL, 0.6F, homme() ? 0.7F : 1.25F);
		}
		return ActionResultType.func_233537_a_(this.world.isRemote);
	}

	boolean homme() {
		return qui() == MORDRED || qui() == MAXIMILIEN || qui() == VLADISLAV || qui() == VARLOCK;
	}

	// ================================================================== combat
	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		Entity src = source.getTrueSource();
		if (src instanceof VampireNoble || estInvoque(src))
			return false;
		if (nouveau() && qui() == LILISPERA && source.isProjectile() && this.rand.nextFloat() < 0.7F) {
			// son ombrelle detourne les fleches
			this.world.playSound(null, this.getPosition(), SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.HOSTILE, 1.0F, 1.2F);
			return false;
		}
		boolean ok = super.attackEntityFrom(source, amount);
		if (ok && src instanceof LivingEntity && !this.world.isRemote)
			appelerLaCour((LivingEntity) src);
		return ok;
	}

	/** Toute la cour autour se retourne contre celui qui frappe un des siens. */
	private void appelerLaCour(LivingEntity agresseur) {
		if (agresseur instanceof PlayerEntity && (((PlayerEntity) agresseur).isCreative() || agresseur.isSpectator()))
			return;
		List<VampireNoble> cour = this.world.getEntitiesWithinAABB(VampireNoble.class, this.getBoundingBox().grow(32, 12, 32), v -> v != this);
		for (VampireNoble v : cour) {
			LivingEntity c = v.getAttackTarget();
			if (c == null || !c.isAlive() || (agresseur instanceof PlayerEntity && !(c instanceof PlayerEntity))) {
				v.setRevengeTarget(agresseur);
				v.setAttackTarget(agresseur);
			}
		}
	}

	/** Les griffes boivent un peu de sang. */
	@Override
	public boolean attackEntityAsMob(Entity cible) {
		boolean ok = super.attackEntityAsMob(cible);
		if (ok) {
			this.heal(nouveau() && qui() == MORDRED ? 5.0F : 2.0F);
			if (this.world instanceof ServerWorld)
				((ServerWorld) this.world).spawnParticle(SANG, cible.getPosX(), cible.getPosYHeight(0.6), cible.getPosZ(), 8, 0.2, 0.3, 0.2, 0.0);
		}
		return ok;
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote)
			return;
		if (!nouveau()) {
			convertir();
			return;
		}
		if (this.parleDans > 0)
			this.parleDans--;
		soleil();
		finDesInvoques();
		LivingEntity cible = this.getAttackTarget();
		if (this.sortDans > 0 && --this.sortDans == 0 && cible != null && cible.isAlive())
			lancer(cible);
		if (this.recharge > 0)
			this.recharge--;
		else if (cible != null && cible.isAlive() && this.getDistanceSq(cible) < 16 * 16 && this.canEntityBeSeen(cible)) {
			this.recharge = 160 + this.rand.nextInt(40);
			this.sortDans = 12;
			this.world.setEntityState(this, ANIM_SORT);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_EVOKER_PREPARE_ATTACK, SoundCategory.HOSTILE, 1.0F, 0.8F);
		}
	}

	/** Un noble de l'ancienne cour (monde cree avant le remplacement) devient le nouveau, au meme endroit, avec ses blessures et son nom. */
	private void convertir() {
		VampireNoble n = CourVampire.nouveau(qui()).create(this.world);
		if (n == null)
			return;
		n.copyLocationAndAnglesFrom(this);
		n.setHealth(n.getMaxHealth() * this.getHealth() / this.getMaxHealth());
		if (this.hasCustomName()) {
			n.setCustomName(this.getCustomName());
			n.setCustomNameVisible(this.isCustomNameVisible());
		}
		n.enablePersistence();
		this.world.addEntity(n);
		this.remove();
	}

	/** A ciel ouvert en plein jour, un vampire faiblit (Lilispera est a l'abri sous son ombrelle). */
	private void soleil() {
		if (this.ticksExisted % 20 != 0 || qui() == LILISPERA || !this.world.isDaytime() || this.world.isRaining())
			return;
		BlockPos p = new BlockPos(this.getPosX(), this.getPosYEye(), this.getPosZ());
		if (!this.world.canSeeSky(p))
			return;
		this.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 50, 0, false, false));
		this.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 50, 0, false, false));
		((ServerWorld) this.world).spawnParticle(ParticleTypes.SMOKE, this.getPosX(), this.getPosYHeight(0.8), this.getPosZ(), 4, 0.25, 0.4, 0.25, 0.01);
	}

	private void lancer(LivingEntity cible) {
		ServerWorld sw = (ServerWorld) this.world;
		if (nouveau() && lancerNouveau(sw, cible))
			return;
		switch (qui()) {
			case LILISPERA : {
				cible.addPotionEffect(new EffectInstance(Effects.NAUSEA, 140, 0));
				cible.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 80, 1));
				cible.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 100, 0));
				if (cible instanceof MobEntity && !(cible instanceof PlayerEntity))
					((MobEntity) cible).setAttackTarget(null);
				sw.spawnParticle(ParticleTypes.HEART, cible.getPosX(), cible.getPosYHeight(1.0), cible.getPosZ(), 6, 0.4, 0.3, 0.4, 0.0);
				son(SoundEvents.ENTITY_ILLUSIONER_CAST_SPELL);
				break;
			}
			case LYSSANDRA : {
				cible.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 5.0F);
				cible.addPotionEffect(new EffectInstance(Effects.WITHER, 120, 0));
				this.heal(6.0F);
				filDeSang(sw, cible);
				son(SoundEvents.ENTITY_EVOKER_CAST_SPELL);
				break;
			}
			case VERMILIA : {
				cible.addPotionEffect(new EffectInstance(Effects.BLINDNESS, 60, 0));
				cible.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 100, 1));
				if (this.invoques.size() < 4)
					for (int i = 0; i < 2; i++)
						relever(sw, cible, i);
				son(SoundEvents.ENTITY_EVOKER_CAST_SPELL);
				break;
			}
			case SANGUINA : {
				float bu = 0;
				for (LivingEntity e : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(6, 3, 6), this::ennemi)) {
					if (e.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 5.0F))
						bu += 3.0F;
					filDeSang(sw, e);
				}
				this.heal(Math.max(4.0F, bu));
				for (VampireNoble v : this.world.getEntitiesWithinAABB(VampireNoble.class, this.getBoundingBox().grow(16, 6, 16)))
					v.addPotionEffect(new EffectInstance(Effects.REGENERATION, 100, 1));
				for (int i = 0; i < 40; i++) {
					double a = i * Math.PI * 2 / 40;
					sw.spawnParticle(SANG, this.getPosX() + Math.cos(a) * 5.5, this.getPosY() + 0.3, this.getPosZ() + Math.sin(a) * 5.5, 2, 0.1, 0.1, 0.1, 0.0);
				}
				son(SoundEvents.ENTITY_WITHER_SHOOT);
				break;
			}
			case MORDRED : {
				cible.addPotionEffect(new EffectInstance(Effects.HUNGER, 160, 1));
				cible.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 120, 0));
				this.addPotionEffect(new EffectInstance(Effects.ABSORPTION, 200, 1));
				filDeSang(sw, cible);
				sw.spawnParticle(ParticleTypes.ENCHANT, this.getPosX(), this.getPosYHeight(0.8), this.getPosZ(), 30, 0.5, 0.6, 0.5, 0.4);
				son(SoundEvents.ENTITY_EVOKER_CAST_SPELL);
				break;
			}
			case RAVENA : {
				nuee(sw, cible);
				break;
			}
			case VLADISLAV : {
				// voile d'ombre : il disparait dans une nuee de chauves-souris, aveugle sa cible et la marque
				this.addPotionEffect(new EffectInstance(Effects.INVISIBILITY, 80, 0, false, false));
				this.addPotionEffect(new EffectInstance(Effects.SPEED, 80, 1, false, false));
				cible.addPotionEffect(new EffectInstance(Effects.BLINDNESS, 80, 0));
				cible.addPotionEffect(new EffectInstance(Effects.GLOWING, 200, 0));
				sw.spawnParticle(ParticleTypes.LARGE_SMOKE, this.getPosX(), this.getPosYHeight(0.5), this.getPosZ(), 40, 0.5, 0.9, 0.5, 0.02);
				for (int i = 0; i < 3; i++) {
					BatEntity chauve = EntityType.BAT.create(sw);
					if (chauve != null) {
						chauve.setLocationAndAngles(this.getPosX(), this.getPosYHeight(0.6), this.getPosZ(), this.rand.nextFloat() * 360F, 0);
						sw.addEntity(chauve);
					}
				}
				son(SoundEvents.ENTITY_ILLUSIONER_MIRROR_MOVE);
				break;
			}
			case VARLOCK : {
				// lame de sang : il bondit sur sa cible, l'entaille et boit
				Vector3d d = cible.getPositionVec().subtract(this.getPositionVec());
				if (d.lengthSquared() > 9) {
					Vector3d arrivee = cible.getPositionVec().subtract(d.normalize().scale(1.4));
					sw.spawnParticle(SANG, this.getPosX(), this.getPosYHeight(0.5), this.getPosZ(), 20, 0.3, 0.6, 0.3, 0.0);
					this.attemptTeleport(arrivee.x, cible.getPosY(), arrivee.z, false);
				}
				if (cible.attackEntityFrom(DamageSource.causeMobDamage(this), 9.0F)) {
					cible.addPotionEffect(new EffectInstance(Effects.WITHER, 100, 1));
					this.heal(5.0F);
				}
				this.swingArm(Hand.MAIN_HAND);
				filDeSang(sw, cible);
				sw.spawnParticle(ParticleTypes.SWEEP_ATTACK, cible.getPosX(), cible.getPosYHeight(0.6), cible.getPosZ(), 3, 0.4, 0.2, 0.4, 0.0);
				son(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP);
				break;
			}
			default : {
				for (VampireNoble v : this.world.getEntitiesWithinAABB(VampireNoble.class, this.getBoundingBox().grow(24, 8, 24))) {
					v.addPotionEffect(new EffectInstance(Effects.STRENGTH, 200, 0));
					v.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 200, 0));
					sw.spawnParticle(ParticleTypes.ENCHANTED_HIT, v.getPosX(), v.getPosYHeight(0.6), v.getPosZ(), 12, 0.3, 0.5, 0.3, 0.1);
				}
				cible.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 80, 0));
				son(SoundEvents.ENTITY_EVOKER_CAST_SPELL);
				break;
			}
		}
	}

	/** Les pouvoirs de la nouvelle cour (Vladislav et Varlock gardent les leurs : ils frappent plus fort, voir CourVampire). */
	private boolean lancerNouveau(ServerWorld sw, LivingEntity cible) {
		switch (qui()) {
			case SANGUINA : {
				// Decret royal : les ennemis proches plient, la cour se redresse, deux gardes de la Legion des Ombres repondent
				for (LivingEntity e : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(8, 3, 8), this::ennemi)) {
					e.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 120, 1));
					e.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 120, 1));
					sw.spawnParticle(SANG, e.getPosX(), e.getPosYHeight(0.8), e.getPosZ(), 10, 0.3, 0.4, 0.3, 0.0);
				}
				for (VampireNoble v : this.world.getEntitiesWithinAABB(VampireNoble.class, this.getBoundingBox().grow(16, 6, 16))) {
					v.addPotionEffect(new EffectInstance(Effects.STRENGTH, 200, 0));
					v.addPotionEffect(new EffectInstance(Effects.REGENERATION, 100, 0));
				}
				if (this.invoques.size() < 4)
					for (int i = 0; i < 2; i++)
						relever(sw, cible, true);
				for (int i = 0; i < 48; i++) {
					double a = i * Math.PI * 2 / 48;
					sw.spawnParticle(ParticleTypes.END_ROD, this.getPosX() + Math.cos(a) * 7.5, this.getPosY() + 0.3, this.getPosZ() + Math.sin(a) * 7.5, 1, 0, 0.05, 0, 0.0);
				}
				son(SoundEvents.ENTITY_EVOKER_PREPARE_SUMMON);
				return true;
			}
			case MAXIMILIEN : {
				// Protocole : il se met en garde (il pare presque tout) et un bouclier d'argent couvre la cour
				this.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 80, 2, false, false));
				for (VampireNoble v : this.world.getEntitiesWithinAABB(VampireNoble.class, this.getBoundingBox().grow(16, 6, 16))) {
					v.addPotionEffect(new EffectInstance(Effects.ABSORPTION, 300, 1));
					sw.spawnParticle(ParticleTypes.ENCHANTED_HIT, v.getPosX(), v.getPosYHeight(0.6), v.getPosZ(), 14, 0.4, 0.6, 0.4, 0.1);
				}
				son(SoundEvents.ITEM_ARMOR_EQUIP_CHAIN);
				return true;
			}
			case VERMILIA : {
				// Grimoire : une salve d'ombre violette, puis un cercle runique qui cloue la cible sur place
				cible.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 7.0F);
				cible.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60, 6));
				cible.addPotionEffect(new EffectInstance(Effects.BLINDNESS, 40, 0));
				Vector3d a = this.getPositionVec().add(0, this.getHeight() * 0.7, 0), b = cible.getPositionVec().add(0, cible.getHeight() * 0.5, 0);
				for (int i = 0; i <= 16; i++) {
					Vector3d p = a.add(b.subtract(a).scale(i / 16.0));
					sw.spawnParticle(ParticleTypes.WITCH, p.x, p.y, p.z, 3, 0.08, 0.08, 0.08, 0.0);
				}
				for (int i = 0; i < 32; i++) {
					double g = i * Math.PI * 2 / 32;
					sw.spawnParticle(ParticleTypes.PORTAL, cible.getPosX() + Math.cos(g) * 1.6, cible.getPosY() + 0.1, cible.getPosZ() + Math.sin(g) * 1.6, 2, 0, 0, 0, 0.0);
				}
				son(SoundEvents.ENTITY_ILLUSIONER_CAST_SPELL);
				return true;
			}
			case LYSSANDRA : {
				// Rituel : ses lames d'or s'abattent sur la cible et autour d'elle, le sang verse soigne la cour
				float bu = 0;
				for (LivingEntity e : this.world.getEntitiesWithinAABB(LivingEntity.class, cible.getBoundingBox().grow(3, 2, 3), this::ennemi)) {
					if (e.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), e == cible ? 7.0F : 4.0F))
						bu += 2.0F;
					sw.spawnParticle(ParticleTypes.CRIT, e.getPosX(), e.getPosYHeight(0.8), e.getPosZ(), 14, 0.3, 0.6, 0.3, 0.2);
				}
				for (VampireNoble v : this.world.getEntitiesWithinAABB(VampireNoble.class, this.getBoundingBox().grow(10, 4, 10))) {
					v.heal(4.0F + bu);
					sw.spawnParticle(SANG, v.getPosX(), v.getPosYHeight(1.0), v.getPosZ(), 8, 0.3, 0.3, 0.3, 0.0);
				}
				filDeSang(sw, cible);
				son(SoundEvents.ENTITY_EVOKER_CAST_SPELL);
				return true;
			}
			case MORDRED : {
				// Dette de sang : la cible perd ses bienfaits, il prend un bouclier (et ses coups de canne boivent davantage)
				List<EffectInstance> effets = new ArrayList<>(cible.getActivePotionEffects());
				for (EffectInstance ef : effets)
					if (ef.getPotion().isBeneficial())
						cible.removePotionEffect(ef.getPotion());
				cible.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 120, 0));
				this.addPotionEffect(new EffectInstance(Effects.ABSORPTION, 200, 2));
				filDeSang(sw, cible);
				sw.spawnParticle(ParticleTypes.ENCHANT, this.getPosX(), this.getPosYHeight(0.8), this.getPosZ(), 30, 0.5, 0.6, 0.5, 0.4);
				son(SoundEvents.ENTITY_EVOKER_CAST_SPELL);
				return true;
			}
			case RAVENA : {
				// Nuee : les chauves-souris aveuglent et mordent avant qu'elle ne reparaisse dans le dos de sa cible
				cible.addPotionEffect(new EffectInstance(Effects.BLINDNESS, 60, 0));
				cible.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 4.0F);
				nuee(sw, cible);
				return true;
			}
			case LILISPERA : {
				// Charme : tout s'apaise autour d'elle, les monstres oublient le combat
				for (MobEntity m : this.world.getEntitiesWithinAABB(MobEntity.class, this.getBoundingBox().grow(10, 4, 10), x -> !(x instanceof VampireNoble))) {
					m.setAttackTarget(null);
					m.setRevengeTarget(null);
					m.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 100, 1));
					sw.spawnParticle(ParticleTypes.HEART, m.getPosX(), m.getPosYHeight(1.0), m.getPosZ(), 3, 0.3, 0.2, 0.3, 0.0);
				}
				cible.addPotionEffect(new EffectInstance(Effects.NAUSEA, 140, 0));
				cible.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 140, 1));
				cible.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 100, 1));
				sw.spawnParticle(ParticleTypes.HEART, cible.getPosX(), cible.getPosYHeight(1.0), cible.getPosZ(), 8, 0.4, 0.3, 0.4, 0.0);
				son(SoundEvents.ENTITY_ILLUSIONER_CAST_SPELL);
				return true;
			}
			default :
				return false;
		}
	}

	private boolean ennemi(LivingEntity e) {
		if (e == this || e instanceof VampireNoble || estInvoque(e) || !e.isAlive())
			return false;
		if (e instanceof PlayerEntity)
			return !((PlayerEntity) e).isCreative() && !e.isSpectator();
		return e == this.getAttackTarget() || (e instanceof MobEntity && ((MobEntity) e).getAttackTarget() instanceof VampireNoble);
	}

	private void son(SoundEvent s) {
		this.world.playSound(null, this.getPosition(), s, SoundCategory.HOSTILE, 1.2F, homme() ? 0.7F : 1.1F);
	}

	/** Un filet de sang qui va de la cible jusqu'au vampire. */
	private void filDeSang(ServerWorld sw, LivingEntity cible) {
		Vector3d a = cible.getPositionVec().add(0, cible.getHeight() * 0.6, 0);
		Vector3d b = this.getPositionVec().add(0, this.getHeight() * 0.6, 0);
		for (int i = 0; i <= 14; i++) {
			Vector3d p = a.add(b.subtract(a).scale(i / 14.0));
			sw.spawnParticle(SANG, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0.0);
		}
	}

	/** Vermilia releve un squelette (il tombe en poussiere au bout de 30 secondes). */
	private void relever(ServerWorld sw, LivingEntity cible, int i) {
		relever(sw, cible, false);
	}

	/** Un serviteur invoque (squelette de Vermilia, garde de la Legion pour Sanguina) : il disparait au bout de 30 secondes. */
	private void relever(ServerWorld sw, LivingEntity cible, boolean garde) {
		AbstractSkeletonEntity s = EntityType.SKELETON.create(sw);
		if (s == null)
			return;
		double a = this.rand.nextDouble() * Math.PI * 2;
		double x = this.getPosX() + Math.cos(a) * 2, z = this.getPosZ() + Math.sin(a) * 2;
		s.setLocationAndAngles(x, this.getPosY(), z, this.rotationYaw, 0);
		s.onInitialSpawn(sw, sw.getDifficultyForLocation(s.getPosition()), SpawnReason.MOB_SUMMONED, null, null);
		if (garde) {
			// garde de la Legion des Ombres : epee et cotte de mailles, qu'il ne lache pas en tombant
			s.setItemStackToSlot(EquipmentSlotType.MAINHAND, new ItemStack(Items.IRON_SWORD));
			s.setItemStackToSlot(EquipmentSlotType.HEAD, new ItemStack(Items.CHAINMAIL_HELMET));
			s.setItemStackToSlot(EquipmentSlotType.CHEST, new ItemStack(Items.CHAINMAIL_CHESTPLATE));
			for (EquipmentSlotType e : EquipmentSlotType.values())
				s.setDropChance(e, 0.0F);
		}
		s.getPersistentData().putBoolean(MARQUE_INVOQUE, true);
		s.setAttackTarget(cible);
		sw.addEntity(s);
		sw.spawnParticle(ParticleTypes.SOUL, x, this.getPosY() + 0.3, z, 16, 0.3, 0.4, 0.3, 0.02);
		this.invoques.add(s);
		this.finInvoques.add(this.ticksExisted + 600);
	}

	private void finDesInvoques() {
		for (int i = this.invoques.size() - 1; i >= 0; i--) {
			AbstractSkeletonEntity s = this.invoques.get(i);
			if (!s.isAlive() || this.ticksExisted >= this.finInvoques.get(i) || !this.isAlive()) {
				if (s.isAlive()) {
					((ServerWorld) this.world).spawnParticle(ParticleTypes.SOUL, s.getPosX(), s.getPosYHeight(0.5), s.getPosZ(), 12, 0.3, 0.5, 0.3, 0.02);
					s.remove();
				}
				this.invoques.remove(i);
				this.finInvoques.remove(i);
			} else if (s.getAttackTarget() == null || s.getAttackTarget() instanceof VampireNoble)
				s.setAttackTarget(this.getAttackTarget());
		}
	}

	/** Ravena se defait en nuee de chauves-souris et se reforme dans le dos de sa cible. */
	private void nuee(ServerWorld sw, LivingEntity cible) {
		sw.spawnParticle(ParticleTypes.LARGE_SMOKE, this.getPosX(), this.getPosYHeight(0.5), this.getPosZ(), 30, 0.4, 0.8, 0.4, 0.02);
		for (int i = 0; i < 4; i++) {
			BatEntity b = EntityType.BAT.create(sw);
			if (b == null)
				continue;
			b.setLocationAndAngles(this.getPosX(), this.getPosYHeight(0.6), this.getPosZ(), this.rand.nextFloat() * 360F, 0);
			sw.addEntity(b);
		}
		this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_BAT_TAKEOFF, SoundCategory.HOSTILE, 1.5F, 0.8F);
		float yaw = cible.rotationYaw * ((float) Math.PI / 180F);
		double x = cible.getPosX() + MathHelper.sin(yaw) * 1.6, z = cible.getPosZ() - MathHelper.cos(yaw) * 1.6;
		if (this.attemptTeleport(x, cible.getPosY(), z, false)) {
			sw.spawnParticle(ParticleTypes.LARGE_SMOKE, this.getPosX(), this.getPosYHeight(0.5), this.getPosZ(), 30, 0.4, 0.8, 0.4, 0.02);
			this.attackEntityAsMob(cible);
			this.swingArm(Hand.MAIN_HAND);
		}
	}

	// ================================================================== sons
	@Override
	@Nullable
	protected SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return homme() ? SoundEvents.ENTITY_EVOKER_HURT : SoundEvents.ENTITY_WITCH_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return homme() ? SoundEvents.ENTITY_EVOKER_DEATH : SoundEvents.ENTITY_WITCH_DEATH;
	}

	@Override
	protected void onDeathUpdate() {
		++this.deathTime;
		if (this.deathTime == 1 && !this.world.isRemote)
			((ServerWorld) this.world).spawnParticle(SANG, this.getPosX(), this.getPosYHeight(0.4), this.getPosZ(), 40, 0.4, 0.6, 0.4, 0.0);
		if (this.deathTime >= 30) {
			this.remove();
			for (int i = 0; i < 20; ++i)
				this.world.addParticle(ParticleTypes.LARGE_SMOKE, this.getPosXRandom(1.0D), this.getPosYRandom(), this.getPosZRandom(1.0D), 0, 0.04, 0);
		}
	}

	// ================================================================== animations
	private String speciale = "";
	private int specialeFin;
	private String joue = "";
	private boolean frappe;
	private long debutFrappe;

	@Override
	public void handleStatusUpdate(byte id) {
		if (id == ANIM_SORT || id == ANIM_SALUT) {
			this.speciale = id == ANIM_SORT ? "sort" : "salut";
			this.joue = "";
			this.specialeFin = this.ticksExisted + (id == ANIM_SORT ? 30 : 40);
		} else
			super.handleStatusUpdate(id);
	}

	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		AnimationController<?> c = event.getController();
		if (this.dead || this.getHealth() <= 0) {
			c.setAnimation(new AnimationBuilder().addAnimation("death", EDefaultLoopTypes.HOLD_ON_LAST_FRAME));
			return PlayState.CONTINUE;
		}
		if (event.isMoving()) {
			c.setAnimation(new AnimationBuilder().addAnimation(this.isAggressive() ? "run" : "walk", EDefaultLoopTypes.LOOP));
			return PlayState.CONTINUE;
		}
		c.setAnimation(new AnimationBuilder().addAnimation(mainsPrises() ? "idle_ombrelle" : "idle", EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	/** Ceux qui tiennent quelque chose (ombrelle, canne, sceptre, parchemin, epee) gardent les bras le long du corps au repos. */
	private boolean mainsPrises() {
		int q = qui();
		return q == LILISPERA || q == MORDRED || q == SANGUINA || q == VLADISLAV || q == VARLOCK;
	}

	private <E extends IAnimatable> PlayState attaque(AnimationEvent<E> event) {
		if (this.dead || this.ticksExisted < this.specialeFin)
			return PlayState.STOP;
		if (getSwingProgress(event.getPartialTick()) > 0f && !this.frappe) {
			this.frappe = true;
			this.debutFrappe = this.world.getGameTime();
			event.getController().markNeedsReload();
			event.getController().setAnimation(new AnimationBuilder().addAnimation("attack", EDefaultLoopTypes.PLAY_ONCE));
		}
		if (this.frappe && this.debutFrappe + 14L <= this.world.getGameTime())
			this.frappe = false;
		return this.frappe ? PlayState.CONTINUE : PlayState.STOP;
	}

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

	// ================================================================== les neuf
	/** La nouvelle version d'un noble (modele arkhangrad_<nom>, nouveaux pouvoirs). */
	public static class Neuf extends VampireNoble {
		private final int q;

		public Neuf(EntityType<? extends MonsterEntity> t, World w, int q) {
			super(t, w);
			this.q = q;
			this.experienceValue = q == SANGUINA ? 120 : 50;
		}

		@Override
		public int qui() {
			return this.q;
		}

		@Override
		public boolean nouveau() {
			return true;
		}
	}

	public static class Lilispera extends VampireNoble {
		public Lilispera(EntityType<? extends MonsterEntity> t, World w) {
			super(t, w);
		}

		@Override
		public int qui() {
			return LILISPERA;
		}
	}

	public static class Lyssandra extends VampireNoble {
		public Lyssandra(EntityType<? extends MonsterEntity> t, World w) {
			super(t, w);
		}

		@Override
		public int qui() {
			return LYSSANDRA;
		}
	}

	public static class Vermilia extends VampireNoble {
		public Vermilia(EntityType<? extends MonsterEntity> t, World w) {
			super(t, w);
		}

		@Override
		public int qui() {
			return VERMILIA;
		}
	}

	public static class Sanguina extends VampireNoble {
		public Sanguina(EntityType<? extends MonsterEntity> t, World w) {
			super(t, w);
		}

		@Override
		public int qui() {
			return SANGUINA;
		}
	}

	public static class Mordred extends VampireNoble {
		public Mordred(EntityType<? extends MonsterEntity> t, World w) {
			super(t, w);
		}

		@Override
		public int qui() {
			return MORDRED;
		}
	}

	public static class Ravena extends VampireNoble {
		public Ravena(EntityType<? extends MonsterEntity> t, World w) {
			super(t, w);
		}

		@Override
		public int qui() {
			return RAVENA;
		}
	}

	public static class Maximilien extends VampireNoble {
		public Maximilien(EntityType<? extends MonsterEntity> t, World w) {
			super(t, w);
		}

		@Override
		public int qui() {
			return MAXIMILIEN;
		}
	}

	public static class Vladislav extends VampireNoble {
		public Vladislav(EntityType<? extends MonsterEntity> t, World w) {
			super(t, w);
		}

		@Override
		public int qui() {
			return VLADISLAV;
		}
	}

	public static class Varlock extends VampireNoble {
		public Varlock(EntityType<? extends MonsterEntity> t, World w) {
			super(t, w);
		}

		@Override
		public int qui() {
			return VARLOCK;
		}
	}
}
