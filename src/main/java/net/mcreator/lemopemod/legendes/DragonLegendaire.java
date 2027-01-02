package net.mcreator.lemopemod.legendes;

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
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.OwnerHurtTargetGoal;
import net.minecraft.entity.ai.goal.OwnerHurtByTargetGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.AgeableEntity;

import net.mcreator.lemopemod.dragon.FamilierGerable;
import net.mcreator.lemopemod.dragon.DragonTouches;
import net.mcreator.lemopemod.dragon.DragonOrdres;

import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ILivingEntityData;

import javax.annotation.Nullable;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.EnumSet;

/**
 * Base commune des dragons legendaires (feu, glace, acier, jungle, sable, eau, vouivre, wyverne).
 * Sauvage : neutre (il ne se bat que si on l'attaque). On l'apprivoise en le nourrissant de sa nourriture preferee,
 * puis on le gere avec le Baton du Dompteur (memes ordres que le dragon royal), on le selle et on le chevauche.
 * Monte : Espace saute, Espace garde en l'air = il s'envole ; en vol Espace monte, Ctrl descend.
 * Clic gauche = attaque (morsure au sol, pouvoir de vol en l'air), clic droit ou R = grand pouvoir (souffle...).
 */
public abstract class DragonLegendaire extends TameableEntity implements IAnimatable, FamilierGerable {
	private static final DataParameter<Boolean> SELLE = EntityDataManager.createKey(DragonLegendaire.class, DataSerializers.BOOLEAN);
	/** Pelage (texture) : 0 = d'origine, 1 a 3 = variantes de couleurs, tire au hasard a l'apparition. */
	private static final DataParameter<Integer> PELAGE = EntityDataManager.createKey(DragonLegendaire.class, DataSerializers.VARINT);
	public static final int PELAGES = 5;
	/** Nombre de pelages dessines pour ce dragon. */
	protected int pelages() {
		return PELAGES;
	}

	private static final DataParameter<Byte> MODE = EntityDataManager.createKey(DragonLegendaire.class, DataSerializers.BYTE);
	private static final DataParameter<Byte> COMBAT = EntityDataManager.createKey(DragonLegendaire.class, DataSerializers.BYTE);
	private static final DataParameter<Boolean> VOLE = EntityDataManager.createKey(DragonLegendaire.class, DataSerializers.BOOLEAN);
	/** Age en ticks (comme le dragon squelette royal) : 0 = sort de l'oeuf, ADULTE = adulte. Les dragons d'apparition sont adultes. */
	private static final DataParameter<Integer> AGE = EntityDataManager.createKey(DragonLegendaire.class, DataSerializers.VARINT);
	public static final int ADULTE = 288000; // 4 heures de jeu (bien moins en le nourrissant)
	/** Bebe jusqu'a 40 % : ensuite « jeune », on peut le seller et le monter. */
	public static final int MONTABLE = ADULTE * 2 / 5;
	private static final java.util.UUID CROISSANCE_PV = java.util.UUID.fromString("6c1d2f0e-5a4b-4f7e-9d3a-0b1e2c3d4e51");
	private static final java.util.UUID CROISSANCE_FORCE = java.util.UUID.fromString("6c1d2f0e-5a4b-4f7e-9d3a-0b1e2c3d4e52");
	public static final byte SUIVRE = 0, SUIVRE_VOL = 1, RESTER = 2, LIBRE = 3;
	public static final byte PASSIF = 0, DEFENSE = 1, MONSTRES = 2, AGRESSIF = 3;
	private static final String[] NOMS_MODE = {"te suit au sol", "te suit en volant", "reste ici", "se promène librement"};
	private static final String[] NOMS_COMBAT = {"reste passif", "attaque ta cible et te défend", "attaque les monstres",
			"attaque tout ce qui bouge (sauf toi)"};
	/** Messages envoyes aux clients pour lancer une animation d'action (80 + numero dans actions()). */
	private static final byte ACTION = 80;

	private final AnimationFactory factory = new AnimationFactory(this);
	/** Recharges en ticks : 0 = attaque, 1 = grand pouvoir, 2 = pouvoir de vol. */
	protected final int[] recharge = new int[3];
	/** Progression de l'apprivoisement (sauvage). */
	private int confiance;
	/** Cote client : action en cours et son numero (pour relancer la meme animation). */
	private String actionAnim;
	private int actionTicks, actionNumero, actionJouee = -1;

	protected DragonLegendaire(EntityType<? extends TameableEntity> type, World world) {
		super(type, world);
		this.stepHeight = 1.6F;
		this.experienceValue = 40;
		enablePersistence();
	}

	@Override
	public net.minecraft.util.math.AxisAlignedBB getRenderBoundingBox() {
		return net.mcreator.lemopemod.outils.Cadrage.large(this);
	}

	// ------------------------------------------------------------ ce que chaque dragon definit
	/** Nom affiche ("Dragon de Feu"). */
	public abstract String nomFamilier();

	/** Points de confiance donnes par cette nourriture (0 = il n'en veut pas). */
	protected abstract int nourriture(ItemStack stack);

	/** Temporaire, pour les tests : tous les dragons acceptent aussi le poulet (cru ou cuit), comme leur meilleur aliment.
	 * A retirer quand les dragons auront leur vrai systeme d'apprivoisement. */
	public static final boolean POULET_POUR_TESTS = true;

	private int gainNourriture(ItemStack stack) {
		int g = nourriture(stack);
		if (POULET_POUR_TESTS && (stack.getItem() == Items.CHICKEN || stack.getItem() == Items.COOKED_CHICKEN))
			g = Math.max(g, 4);
		return g;
	}

	/** Il mange cet objet. */
	protected boolean aime(ItemStack stack) {
		return gainNourriture(stack) > 0;
	}

	/** Peut-on lui mettre une selle ? */
	protected boolean accepteSelle() {
		return true;
	}

	/** Vrai si un joueur a deja commence a l'apprivoiser. */
	protected boolean aConfiance() {
		return this.confiance > 0;
	}

	/** Points de confiance a atteindre pour l'apprivoiser. */
	protected int confianceVoulue() {
		return 8;
	}

	/** Hauteur de la selle (blocs) et decalage vers l'avant. */
	protected abstract double hauteurSelle();

	protected abstract double avantSelle();

	/** Bouche : distance devant et hauteur (blocs), au sol et en vol. */
	protected abstract Vector3d bouche(boolean enVol);

	/** Vitesses montees : au sol (multiplie la vitesse de base), en vol (blocs par tick), saut. */
	protected double vitesseSol() {
		return 1.4;
	}

	protected double vitesseVol() {
		return 1.1;
	}

	protected double saut() {
		return 0.9;
	}

	/** Elan vers l'avant ajoute au saut (bonds). */
	protected double sautAvant() {
		return 0;
	}

	/** Le corps s'incline avec la pente du terrain (cote client, pour le rendu). */
	protected boolean suitPente() {
		return false;
	}

	private float pente, pentePrec;

	/** Inclinaison du corps en degres (+ = nez vers le haut), lissee entre deux ticks. */
	public float getPente(float partialTicks) {
		return this.pentePrec + (this.pente - this.pentePrec) * partialTicks;
	}

	/** Inclinaison voulue du corps : par defaut celle du terrain sous ses pattes. */
	protected float penteCible() {
		return this.onGround && !this.isInWater() && !vole() ? calculPente() : 0F;
	}

	private float calculPente() {
		double L = Math.max(1.0, this.getWidth() * 0.7);
		Vector3d f = Vector3d.fromPitchYaw(0, this.renderYawOffset);
		double hf = hauteurSol(this.getPosX() + f.x * L, this.getPosZ() + f.z * L);
		double hb = hauteurSol(this.getPosX() - f.x * L, this.getPosZ() - f.z * L);
		if (Double.isNaN(hf) || Double.isNaN(hb))
			return 0F;
		return (float) MathHelper.clamp(Math.toDegrees(Math.atan2(hf - hb, 2 * L)), -35, 35);
	}

	/** Dessus du premier bloc solide en descendant depuis un peu au-dessus de lui. */
	protected double hauteurSol(double x, double z) {
		BlockPos.Mutable p = new BlockPos.Mutable();
		int y0 = MathHelper.floor(this.getPosY());
		for (int y = y0 + 2; y >= y0 - 3; y--) {
			p.setPos(MathHelper.floor(x), y, MathHelper.floor(z));
			net.minecraft.util.math.shapes.VoxelShape forme = this.world.getBlockState(p).getCollisionShape(this.world, p);
			if (!forme.isEmpty())
				return y + forme.getEnd(net.minecraft.util.Direction.Axis.Y);
		}
		return Double.NaN;
	}

	/** Peut-il voler ? (les dragons sans ailes restent au sol) */
	protected boolean peutVoler() {
		return true;
	}

	/** Ne se pose jamais : il vole sans arret (seul, il plane au-dessus du sol). */
	protected boolean volPermanent() {
		return false;
	}

	/** Animation de mouvement imposee (escalade, saut...), ou null pour le choix normal. */
	@Nullable
	protected String animSpeciale() {
		return null;
	}

	/** Animations d'action, dans l'ordre de leur numero (0 = attaque). */
	protected String[] actions() {
		return new String[]{"attack", "breath", "buffet", "roar", "flap"};
	}

	/** Duree de chaque animation d'action (ticks). */
	protected int[] dureesActions() {
		return new int[]{22, 60, 30, 44, 20};
	}

	/** Grand pouvoir (clic droit / R ; seul il l'utilise sur sa cible). */
	protected abstract void grandPouvoir(@Nullable LivingEntity cible);

	/** Pouvoir en vol (clic gauche en l'air). */
	protected abstract void pouvoirVol(@Nullable LivingEntity cible);

	/** Portee du grand pouvoir quand il se bat seul. */
	protected double porteePouvoir() {
		return 20;
	}

	/** Effets a chaque tick serveur (souffle en cours...). */
	protected void tickPouvoirs() {
	}

	// ------------------------------------------------------------ donnees
	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(SELLE, false);
		this.dataManager.register(PELAGE, 0);
		this.dataManager.register(MODE, SUIVRE);
		this.dataManager.register(COMBAT, DEFENSE);
		this.dataManager.register(VOLE, false);
		this.dataManager.register(AGE, ADULTE);
	}

	// ------------------------------------------------------------ age et croissance (oeufs)
	public int getAge() {
		return this.dataManager.get(AGE);
	}

	public void setAge(int age) {
		this.dataManager.set(AGE, Math.max(0, Math.min(ADULTE, age)));
		if (!this.world.isRemote)
			appliquerCroissance();
	}

	/** 0 a l'eclosion, 1 adulte. */
	public float croissance() {
		return getAge() / (float) ADULTE;
	}

	/** Echelle du modele et de la boite : un bebe fait 15 % de l'adulte. */
	public float taille() {
		return 0.15F + 0.85F * croissance();
	}

	public boolean estMontable() {
		return getAge() >= MONTABLE;
	}

	public String stade() {
		return getAge() >= ADULTE ? "adulte" : estMontable() ? "jeune" : "bébé";
	}

	/** Vie et force suivent la croissance (20 % a la naissance). */
	private void appliquerCroissance() {
		double f = 0.2 + 0.8 * croissance();
		net.minecraft.entity.ai.attributes.ModifiableAttributeInstance pv = this.getAttribute(Attributes.MAX_HEALTH);
		net.minecraft.entity.ai.attributes.ModifiableAttributeInstance force = this.getAttribute(Attributes.ATTACK_DAMAGE);
		if (pv != null) {
			pv.removeModifier(CROISSANCE_PV);
			if (f < 1)
				pv.applyNonPersistentModifier(new net.minecraft.entity.ai.attributes.AttributeModifier(CROISSANCE_PV, "croissance", f - 1,
						net.minecraft.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_TOTAL));
		}
		if (force != null) {
			force.removeModifier(CROISSANCE_FORCE);
			if (f < 1)
				force.applyNonPersistentModifier(new net.minecraft.entity.ai.attributes.AttributeModifier(CROISSANCE_FORCE, "croissance", f - 1,
						net.minecraft.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_TOTAL));
		}
		if (this.getHealth() > this.getMaxHealth())
			this.setHealth(this.getMaxHealth());
	}

	@Override
	public void notifyDataManagerChange(DataParameter<?> key) {
		super.notifyDataManagerChange(key);
		if (AGE.equals(key))
			this.recalculateSize();
	}

	@Override
	public net.minecraft.entity.EntitySize getSize(net.minecraft.entity.Pose pose) {
		return super.getSize(pose).scale(taille());
	}

	public boolean estSelle() {
		return this.dataManager.get(SELLE);
	}

	public int getPelage() {
		return this.dataManager.get(PELAGE);
	}

	@Override
	@Nullable
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		this.dataManager.set(PELAGE, this.rand.nextInt(pelages()));
		return super.onInitialSpawn(world, difficulty, reason, data, tag);
	}

	@Override
	public int getMode() {
		return this.dataManager.get(MODE);
	}

	@Override
	public int getCombat() {
		return this.dataManager.get(COMBAT);
	}

	public boolean vole() {
		return this.dataManager.get(VOLE);
	}

	public void setVole(boolean v) {
		if (!v && volPermanent() && this.isAlive())
			v = true;
		if (v && !peutVoler())
			return;
		if (v != vole())
			this.dataManager.set(VOLE, v);
		this.setNoGravity(v);
		if (v)
			this.fallDistance = 0;
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putBoolean("Selle", estSelle());
		nbt.putByte("Pelage", (byte) getPelage());
		nbt.putByte("Mode", (byte) getMode());
		nbt.putByte("Combat", (byte) getCombat());
		nbt.putBoolean("Vole", vole());
		nbt.putInt("Confiance", this.confiance);
		nbt.putInt("DragonAge", getAge());
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.dataManager.set(SELLE, nbt.getBoolean("Selle"));
		this.dataManager.set(PELAGE, Math.floorMod(nbt.getByte("Pelage"), pelages()));
		this.dataManager.set(MODE, nbt.getByte("Mode"));
		if (nbt.contains("Combat"))
			this.dataManager.set(COMBAT, nbt.getByte("Combat"));
		setVole(nbt.getBoolean("Vole"));
		this.confiance = nbt.getInt("Confiance");
		setAge(nbt.contains("DragonAge") ? nbt.getInt("DragonAge") : ADULTE);
	}

	// ------------------------------------------------------------ ordres du Baton du Dompteur
	@Override
	public void ordre(PlayerEntity joueur, int action) {
		if (action >= 0 && action < 4) {
			this.dataManager.set(MODE, (byte) action);
			this.getNavigator().clearPath();
			this.setAttackTarget(null);
			dire(joueur, TextFormatting.AQUA + "Déplacement : " + TextFormatting.WHITE + nomFamilier() + " " + NOMS_MODE[action] + ".");
		} else if (action >= 10 && action < 14) {
			this.dataManager.set(COMBAT, (byte) (action - 10));
			this.setAttackTarget(null);
			dire(joueur, TextFormatting.GOLD + "Combat : " + TextFormatting.WHITE + nomFamilier() + " " + NOMS_COMBAT[action - 10] + ".");
		} else if (action == DragonOrdres.RAPPEL) {
			this.dataManager.set(MODE, SUIVRE);
			this.setAttackTarget(null);
			if (!this.isBeingRidden() && !poserPres(joueur, 5, 10))
				this.setPositionAndUpdate(joueur.getPosX(), joueur.getPosY() + 1, joueur.getPosZ());
			setVole(false);
			dire(joueur, TextFormatting.AQUA + nomFamilier() + " revient se poser près de toi.");
		}
	}

	@Override
	public String[] nomsModes() {
		return new String[]{"Me suivre au sol", "Me suivre en volant", "Rester ici (couché)", "Se promener"};
	}

	@Override
	public boolean estMaitre(LivingEntity e) {
		java.util.UUID id = this.getOwnerId();
		return e != null && id != null && id.equals(e.getUniqueID());
	}

	@Override
	public boolean isOwner(LivingEntity e) {
		return estMaitre(e);
	}

	private static final Map<Class<?>, List<net.minecraft.item.Item>> GOUTS = new HashMap<>();

	/** Tout ce qu'il mange (les meilleurs d'abord), trouve en essayant chaque objet du jeu une seule fois. */
	private List<net.minecraft.item.Item> gouts() {
		return GOUTS.computeIfAbsent(this.getClass(), k -> {
			List<net.minecraft.item.Item> l = new ArrayList<>();
			for (net.minecraft.item.Item it : net.minecraftforge.registries.ForgeRegistries.ITEMS.getValues())
				if (gainNourriture(new ItemStack(it)) > 0)
					l.add(it);
			l.sort((a, b) -> gainNourriture(new ItemStack(b)) - gainNourriture(new ItemStack(a)));
			return l;
		});
	}

	private void direGouts(PlayerEntity joueur) {
		List<net.minecraft.item.Item> l = gouts();
		if (l.isEmpty())
			return;
		net.minecraft.util.text.IFormattableTextComponent t = new StringTextComponent(TextFormatting.GOLD + nomFamilier() + " mange : " + TextFormatting.WHITE);
		for (int i = 0; i < l.size(); i++) {
			if (i > 0)
				t = t.appendString(", ");
			t = t.append(new ItemStack(l.get(i)).getDisplayName());
		}
		joueur.sendStatusMessage(t.appendString(TextFormatting.GRAY + " (les premiers comptent plus)"), false);
	}

	static void dire(PlayerEntity p, String texte) {
		p.sendStatusMessage(new StringTextComponent(texte), true);
	}

	/** Se pose a distance (entre min et max blocs) du maitre, sur un sol libre. */
	private boolean poserPres(LivingEntity maitre, int min, int max) {
		for (int i = 0; i < 30; i++) {
			double a = this.rand.nextDouble() * Math.PI * 2;
			double r = min + this.rand.nextDouble() * (max - min);
			int x = MathHelper.floor(maitre.getPosX() + Math.cos(a) * r);
			int z = MathHelper.floor(maitre.getPosZ() + Math.sin(a) * r);
			for (int dy = 3; dy >= -4; dy--) {
				BlockPos p = new BlockPos(x, MathHelper.floor(maitre.getPosY()) + dy, z);
				if (!this.world.getBlockState(p.down()).getMaterial().isSolid())
					continue;
				AxisAlignedBB box = this.getBoundingBox().offset(x + 0.5 - this.getPosX(), p.getY() - this.getPosY(), z + 0.5 - this.getPosZ());
				if (!this.world.hasNoCollisions(this, box) || this.world.containsAnyLiquid(box))
					continue;
				setVole(false);
				this.setLocationAndAngles(x + 0.5, p.getY(), z + 0.5, this.rotationYaw, this.rotationPitch);
				this.getNavigator().clearPath();
				return true;
			}
		}
		return false;
	}

	// ------------------------------------------------------------ IA
	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new SwimGoal(this));
		this.goalSelector.addGoal(3, new net.mcreator.lemopemod.outils.MeleeSur(this, 1.25, true) {
			@Override
			public boolean shouldExecute() {
				return !isBeingRidden() && getMode() != RESTER && !vole() && super.shouldExecute();
			}

			@Override
			public boolean shouldContinueExecuting() {
				return !isBeingRidden() && getMode() != RESTER && !vole() && super.shouldContinueExecuting();
			}
		});
		this.goalSelector.addGoal(5, new SuivreMaitre());
		this.goalSelector.addGoal(7, new WaterAvoidingRandomWalkingGoal(this, 0.7) {
			@Override
			public boolean shouldExecute() {
				return (!isTamed() || getMode() == LIBRE) && super.shouldExecute();
			}
		});
		this.goalSelector.addGoal(8, new LookAtGoal(this, PlayerEntity.class, 16.0F) {
			@Override
			public boolean shouldExecute() {
				return getMode() != RESTER && super.shouldExecute();
			}
		});
		this.goalSelector.addGoal(9, new LookRandomlyGoal(this));
		this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this) {
			@Override
			public boolean shouldExecute() {
				return getCombat() != PASSIF && super.shouldExecute();
			}
		});
		this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this) {
			@Override
			public boolean shouldExecute() {
				return getCombat() != PASSIF && super.shouldExecute();
			}
		});
		this.targetSelector.addGoal(3, new HurtByTargetGoal(this) {
			@Override
			public boolean shouldExecute() {
				return getCombat() != PASSIF && super.shouldExecute();
			}
		});
		this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<MonsterEntity>(this, MonsterEntity.class, 10, true, false, null) {
			@Override
			public boolean shouldExecute() {
				return isTamed() && (getCombat() == MONSTRES || getCombat() == AGRESSIF) && super.shouldExecute();
			}
		});
		this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<LivingEntity>(this, LivingEntity.class, 10, true, false, e -> !estAmi(e)) {
			@Override
			public boolean shouldExecute() {
				return isTamed() && getCombat() == AGRESSIF && super.shouldExecute();
			}
		});
	}

	private double distanceArret() {
		return 6 + this.getWidth();
	}

	/** Suit son maitre au sol ; ne se teleporte que s'il est vraiment loin. */
	private class SuivreMaitre extends Goal {
		private int recalcul;

		SuivreMaitre() {
			this.setMutexFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		private boolean actif() {
			LivingEntity m = getOwner();
			return isTamed() && getMode() == SUIVRE && !isBeingRidden() && m != null && m.isAlive() && !m.isSpectator() && m.world == world;
		}

		@Override
		public boolean shouldExecute() {
			return actif() && getDistance(getOwner()) > distanceArret() + 3;
		}

		@Override
		public boolean shouldContinueExecuting() {
			return actif() && getDistance(getOwner()) > distanceArret();
		}

		@Override
		public void startExecuting() {
			this.recalcul = 0;
		}

		@Override
		public void resetTask() {
			getNavigator().clearPath();
		}

		@Override
		public void tick() {
			LivingEntity m = getOwner();
			getLookController().setLookPositionWithEntity(m, 10.0F, getVerticalFaceSpeed());
			if (--this.recalcul > 0)
				return;
			this.recalcul = 10;
			if (getDistance(m) > 48) {
				poserPres(m, (int) distanceArret(), (int) distanceArret() + 6);
				return;
			}
			getNavigator().tryMoveToEntityLiving(m, 1.25);
		}
	}

	/** Le maitre, ses animaux, ses familiers et ses autres dragons. */
	public boolean estAmi(LivingEntity e) {
		if (e == null || e == this)
			return true;
		if (!isTamed())
			return false;
		if (isOwner(e) || this.isPassenger(e))
			return true;
		if (e instanceof TameableEntity && ((TameableEntity) e).isTamed() && this.getOwnerId() != null
				&& this.getOwnerId().equals(((TameableEntity) e).getOwnerId()))
			return true;
		LivingEntity maitre = this.getOwner();
		if (maitre instanceof PlayerEntity && net.mcreator.lemopemod.invocation.Invocations.estMaitre(e, (PlayerEntity) maitre))
			return true;
		if (e instanceof FamilierGerable && maitre != null && ((FamilierGerable) e).estMaitre(maitre))
			return true;
		if (e instanceof net.minecraft.entity.passive.horse.AbstractHorseEntity && this.getOwnerId() != null
				&& this.getOwnerId().equals(((net.minecraft.entity.passive.horse.AbstractHorseEntity) e).getOwnerUniqueId()))
			return true;
		return false;
	}

	@Override
	public boolean shouldAttackEntity(LivingEntity target, LivingEntity owner) {
		return !estAmi(target);
	}

	@Override
	public boolean canDespawn(double distanceToClosestPlayer) {
		return false;
	}

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return false;
	}

	@Override
	@Nullable
	public AgeableEntity func_241840_a(ServerWorld world, AgeableEntity other) {
		return null;
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (source == DamageSource.FALL || source == DamageSource.IN_WALL || source == DamageSource.CRAMMING)
			return false;
		Entity src = source.getTrueSource();
		if (src instanceof LivingEntity && isTamed() && estAmi((LivingEntity) src))
			return false;
		return super.attackEntityFrom(source, amount);
	}

	@Override
	public boolean onLivingFall(float distance, float damageMultiplier) {
		return false;
	}

	@Override
	public boolean attackEntityAsMob(Entity cible) {
		action(0);
		return super.attackEntityAsMob(cible);
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	/** Un dragon sauvage adulte vaincu laisse son oeuf (en attendant les nids dans les biomes). */
	@Override
	protected void dropSpecialItems(DamageSource source, int looting, boolean recentlyHit) {
		super.dropSpecialItems(source, looting, recentlyHit);
		if (!isTamed() && getAge() >= ADULTE && recentlyHit) {
			net.minecraft.item.Item oeuf = OeufsDragons.oeufDe(this.getType());
			if (oeuf != null)
				this.entityDropItem(oeuf);
		}
	}

	@Override
	protected void dropInventory() {
		super.dropInventory();
		if (estSelle())
			this.entityDropItem(Items.SADDLE);
	}

	// ------------------------------------------------------------ interactions
	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		ItemStack stack = joueur.getHeldItem(main);
		int gain = gainNourriture(stack);
		if (!this.isTamed()) {
			if (gain <= 0) {
				// mauvais objet : il montre ce qu'il mange
				if (!this.world.isRemote && main == Hand.MAIN_HAND)
					direGouts(joueur);
				return super.func_230254_b_(joueur, main);
			}
			if (this.world.isRemote)
				return ActionResultType.SUCCESS;
			if (!joueur.abilities.isCreativeMode)
				stack.shrink(1);
			this.playSound(SoundEvents.ENTITY_GENERIC_EAT, 1.5F, 0.5F);
			this.confiance += joueur.abilities.isCreativeMode ? confianceVoulue() : gain;
			if (this.confiance >= confianceVoulue()) {
				this.setTamedBy(joueur);
				this.setAttackTarget(null);
				this.getNavigator().clearPath();
				this.world.setEntityState(this, (byte) 7);
				action(3);
				dire(joueur, TextFormatting.GOLD + nomFamilier() + " t'accepte comme maître ! " + TextFormatting.WHITE
						+ "(selle pour le monter, Bâton du Dompteur pour lui donner des ordres)");
			} else {
				this.world.setEntityState(this, (byte) 6);
				dire(joueur, nomFamilier() + " te fait un peu plus confiance (" + (this.confiance * 100 / confianceVoulue()) + " %)");
			}
			return ActionResultType.CONSUME;
		}
		if (!this.isOwner(joueur))
			return ActionResultType.PASS;
		if (stack.getItem() == net.mcreator.lemopemod.item.BatondragonItem.block) {
			if (this.world.isRemote)
				net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
						() -> () -> net.mcreator.lemopemod.dragon.DragonMenuClient.ouvrirFamilier(this));
			return ActionResultType.SUCCESS;
		}
		if (this.world.isRemote)
			return ActionResultType.SUCCESS;
		if (gain > 0 && getAge() < ADULTE) {
			if (!joueur.abilities.isCreativeMode)
				stack.shrink(1);
			boolean etaitMontable = estMontable();
			setAge(getAge() + gain * 3 * ADULTE / 100); // 3 % par point : 4 bons repas = jeune
			this.heal(4 * gain);
			this.world.setEntityState(this, (byte) 7);
			this.playSound(SoundEvents.ENTITY_GENERIC_EAT, 1.0F, 1.4F);
			if (!etaitMontable && estMontable())
				dire(joueur, TextFormatting.GOLD + nomFamilier() + " est maintenant jeune : tu peux le seller et le monter !");
			else
				dire(joueur, nomFamilier() + " (" + stade() + ") grandit : " + (int) (croissance() * 100) + " %");
			return ActionResultType.CONSUME;
		}
		if (gain > 0) {
			if (this.getHealth() >= this.getMaxHealth()) {
				dire(joueur, nomFamilier() + " n'a plus faim.");
				return ActionResultType.CONSUME;
			}
			if (!joueur.abilities.isCreativeMode)
				stack.shrink(1);
			this.heal(10 * gain);
			this.world.setEntityState(this, (byte) 7);
			this.playSound(SoundEvents.ENTITY_GENERIC_EAT, 1.5F, 0.5F);
			return ActionResultType.CONSUME;
		}
		if (stack.getItem() == Items.SADDLE && !accepteSelle()) {
			dire(joueur, nomFamilier() + " est bien trop petit pour une selle.");
			return ActionResultType.CONSUME;
		}
		if (stack.getItem() == Items.SADDLE && !estSelle() && !estMontable()) {
			dire(joueur, "Trop petit pour une selle (croissance " + (int) (croissance() * 100) + " %, il faut 40 %).");
			return ActionResultType.CONSUME;
		}
		if (stack.getItem() == Items.SADDLE && !estSelle()) {
			if (!joueur.abilities.isCreativeMode)
				stack.shrink(1);
			this.dataManager.set(SELLE, true);
			this.playSound(SoundEvents.ENTITY_HORSE_SADDLE, 1.0F, 0.7F);
			return ActionResultType.CONSUME;
		}
		if (stack.getItem() == Items.SHEARS && estSelle() && joueur.isSneaking()) {
			this.dataManager.set(SELLE, false);
			this.entityDropItem(Items.SADDLE);
			return ActionResultType.CONSUME;
		}
		if (joueur.isSneaking() && stack.isEmpty()) {
			byte m = (byte) ((getMode() + 1) % 4);
			this.dataManager.set(MODE, m);
			this.getNavigator().clearPath();
			this.setAttackTarget(null);
			dire(joueur, TextFormatting.AQUA + "Déplacement : " + TextFormatting.WHITE + nomFamilier() + " " + NOMS_MODE[m] + ".");
			return ActionResultType.CONSUME;
		}
		if (stack.isEmpty() && estSelle() && !this.isBeingRidden()) {
			joueur.rotationYaw = this.rotationYaw;
			joueur.startRiding(this);
			return ActionResultType.CONSUME;
		}
		if (stack.isEmpty() && !estSelle())
			dire(joueur, estMontable() ? "Il lui faut une selle pour le monter."
					: nomFamilier() + " (" + stade() + ") : croissance " + (int) (croissance() * 100) + " %. Nourris-le pour qu'il grandisse.");
		return ActionResultType.PASS;
	}

	// ------------------------------------------------------------ chevaucher et voler
	@Override
	@Nullable
	public Entity getControllingPassenger() {
		List<Entity> l = this.getPassengers();
		return l.isEmpty() ? null : l.get(0);
	}

	@Override
	public boolean canBeSteered() {
		Entity e = getControllingPassenger();
		return e instanceof PlayerEntity && this.isOwner((LivingEntity) e);
	}

	@Override
	public double getMountedYOffset() {
		return hauteurSelle() * taille();
	}

	@Override
	public void updatePassenger(Entity passager) {
		if (!this.isPassenger(passager))
			return;
		float a = this.renderYawOffset * ((float) Math.PI / 180F);
		passager.setPosition(this.getPosX() - MathHelper.sin(a) * avantSelle() * taille(), this.getPosY() + getMountedYOffset() + passager.getYOffset(),
				this.getPosZ() + MathHelper.cos(a) * avantSelle() * taille());
	}

	@Override
	public void travel(Vector3d mouvement) {
		if (this.isAlive() && this.isBeingRidden() && this.canBeSteered()) {
			LivingEntity cavalier = (LivingEntity) this.getControllingPassenger();
			this.rotationYaw = cavalier.rotationYaw;
			this.prevRotationYaw = this.rotationYaw;
			this.rotationPitch = cavalier.rotationPitch * 0.5F;
			this.setRotation(this.rotationYaw, this.rotationPitch);
			this.renderYawOffset = this.rotationYaw;
			this.rotationYawHead = this.renderYawOffset;
			float avant = cavalier.moveForward;
			float cote = cavalier.moveStrafing * 0.5F;
			if (avant < 0)
				avant *= 0.4F;
			if (this.canPassengerSteer()) {
				boolean monter = this.world.isRemote && DragonTouches.monter();
				boolean descendre = this.world.isRemote && DragonTouches.descendre();
				if (!vole()) {
					this.setNoGravity(false);
					if (monter && this.onGround && !this.isInWater()) {
						Vector3d m0 = this.getMotion();
						Vector3d av = avant().scale(sautAvant() * Math.max(0, avant));
						this.setMotion(m0.x + av.x, saut(), m0.z + av.z);
						this.isAirBorne = true;
					} else if (monter && peutVoler() && this.isInWater()) {
						// il decolle aussi de l'eau
						this.setMotion(this.getMotion().x, 0.6, this.getMotion().z);
						changerVol(true);
					} else if (monter && peutVoler() && !this.onGround && this.getMotion().y < 0.2) {
						changerVol(true);
					}
					if (!vole()) {
						this.setAIMoveSpeed((float) (this.getAttributeValue(Attributes.MOVEMENT_SPEED) * vitesseSol() * (descendre ? 1.5 : 1.0)));
						super.travel(new Vector3d(cote, mouvement.y, avant));
						return;
					}
				}
				this.setNoGravity(true);
				this.fallDistance = 0;
				double vitesse = vitesseVol() * (descendre && avant > 0 ? 1.0 : 1.0);
				Vector3d regard = cavalier.getLookVec();
				double vy = monter ? 0.6 : descendre ? -0.7 : 0;
				if (avant > 0 && !monter && !descendre)
					vy = regard.y * vitesse * avant;
				float yaw = this.rotationYaw * ((float) Math.PI / 180F);
				double fx = -MathHelper.sin(yaw), fz = MathHelper.cos(yaw);
				double vx = fx * vitesse * avant + fz * vitesse * cote;
				double vz = fz * vitesse * avant - fx * vitesse * cote;
				Vector3d m = this.getMotion();
				this.setMotion(m.x * 0.7 + vx * 0.3, m.y * 0.5 + vy * 0.5, m.z * 0.7 + vz * 0.3);
				this.move(MoverType.SELF, this.getMotion());
				if ((this.onGround && vy <= 0) || this.isInWater() && !monter)
					changerVol(false);
			} else if (cavalier instanceof PlayerEntity) {
				this.setMotion(Vector3d.ZERO);
			}
			return;
		}
		if (!vole())
			this.setNoGravity(false);
		super.travel(mouvement);
	}

	/** Cote client du cavalier : change de mode et previent le serveur. */
	protected void changerVol(boolean v) {
		setVole(v);
		if (this.world.isRemote)
			net.mcreator.lemopemod.Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new net.mcreator.lemopemod.dragon.DragonSouffleTouche.Souffle(v ? 2 : 3));
	}

	/** Clic gauche du cavalier : morsure au sol, pouvoir de vol en l'air. */
	public void mordre() {
		if (this.world.isRemote)
			return;
		if (vole()) {
			if (this.recharge[2] <= 0)
				pouvoirVol(null);
			return;
		}
		if (this.recharge[0] > 0)
			return;
		this.recharge[0] = 14;
		action(0);
		Vector3d b = positionBouche(false);
		this.world.playSound(null, b.x, b.y, b.z, SoundEvents.ENTITY_EVOKER_FANGS_ATTACK, this.getSoundCategory(), 2.0F, 0.5F);
		float degats = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
		for (LivingEntity cible : this.world.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(b, b).grow(3.0))) {
			if (cible == this || estAmi(cible) || this.isPassenger(cible))
				continue;
			if (cible.attackEntityFrom(DamageSource.causeMobDamage(this), degats))
				cible.applyKnockback(1.2F, this.getPosX() - cible.getPosX(), this.getPosZ() - cible.getPosZ());
		}
	}

	/** Touche V du cavalier : capacite propre a chaque dragon (camouflage du Dragon de la Jungle...). */
	public void capacite(PlayerEntity cavalier) {
	}

	/** Clic droit / R du cavalier : grand pouvoir. */
	public void souffler() {
		if (this.world.isRemote || this.recharge[1] > 0)
			return;
		grandPouvoir(null);
	}

	/** Devant lui (horizontal). */
	protected Vector3d avant() {
		float a = this.renderYawOffset * ((float) Math.PI / 180F);
		return new Vector3d(-MathHelper.sin(a), 0, MathHelper.cos(a));
	}

	public Vector3d positionBouche(boolean enVol) {
		Vector3d b = bouche(enVol).scale(taille());
		return this.getPositionVec().add(avant().scale(b.x)).add(0, b.y, 0);
	}

	/** Ou viser : le regard du cavalier, sinon la cible, sinon devant lui. */
	protected Vector3d viser(@Nullable LivingEntity cible) {
		Entity cavalier = this.getControllingPassenger();
		if (cavalier != null)
			return cavalier.getLookVec().normalize();
		Vector3d b = positionBouche(vole());
		if (cible == null)
			cible = this.getAttackTarget();
		if (cible != null && cible.isAlive())
			return cible.getPositionVec().add(0, cible.getHeight() / 2, 0).subtract(b).normalize();
		Vector3d av = avant();
		return new Vector3d(av.x, -0.25, av.z).normalize();
	}

	/** Lance l'animation d'action n (0 attaque, puis l'ordre de actions()) chez tous les joueurs. */
	public void action(int n) {
		if (!this.world.isRemote)
			this.world.setEntityState(this, (byte) (ACTION + n));
	}

	@Override
	public void handleStatusUpdate(byte id) {
		if (id >= ACTION && id < ACTION + actions().length) {
			this.actionAnim = actions()[id - ACTION];
			this.actionTicks = dureesActions()[id - ACTION];
			this.actionNumero++;
		} else if (id == 6 || id == 7) {
			for (int i = 0; i < 12; i++)
				this.world.addParticle(id == 7 ? ParticleTypes.HEART : ParticleTypes.SMOKE, this.getPosXRandom(1.0), this.getPosYRandom() + 1.5,
						this.getPosZRandom(1.0), 0, 0.05, 0);
		} else {
			super.handleStatusUpdate(id);
		}
	}

	/** Cible verrouillee pour le grand pouvoir quand il se bat seul : sa cible, ou l'ennemi le plus proche devant lui. */
	@Nullable
	protected LivingEntity cibleSeul() {
		LivingEntity cible = this.getAttackTarget();
		if (cible != null && cible.isAlive() && !estAmi(cible))
			return cible;
		return null;
	}

	@Override
	public void livingTick() {
		super.livingTick();
		this.updateArmSwingProgress();
		if (this.actionTicks > 0)
			this.actionTicks--;
		if (this.world.isRemote) {
			if (suitPente()) {
				this.pentePrec = this.pente;
				this.pente += (penteCible() - this.pente) * 0.25F;
			}
			return;
		}
		for (int i = 0; i < this.recharge.length; i++)
			if (this.recharge[i] > 0)
				this.recharge[i]--;
		if (getCombat() == PASSIF && isTamed() && this.getAttackTarget() != null)
			this.setAttackTarget(null);
		tickPouvoirs();
		if (volPermanent() && !vole())
			setVole(true);
		if (this.ticksExisted % 40 == 0 && this.getHealth() < this.getMaxHealth() && this.hurtTime == 0 && this.getAttackTarget() == null)
			this.heal(4);
		if (getAge() < ADULTE && this.ticksExisted % 20 == 0)
			setAge(getAge() + 20);
		if (this.isBeingRidden())
			return;
		LivingEntity cible = cibleSeul();
		// seul : grand pouvoir sur sa cible quand elle est a portee (et pas collee a lui), pouvoir de vol en l'air
		if (cible != null && estMontable() && getMode() != RESTER && (!isTamed() || getCombat() != PASSIF)) {
			double d = this.getDistance(cible);
			if (this.recharge[1] <= 0 && d < porteePouvoir() && (vole() || d > 6) && this.canEntityBeSeen(cible))
				grandPouvoir(cible);
			else if (vole() && this.recharge[2] <= 0 && d < 8)
				pouvoirVol(cible);
		}
		if (getMode() == RESTER && isTamed()) {
			this.getNavigator().clearPath();
			this.setMotion(0, this.getMotion().y, 0);
		}
		if (isTamed() && (getMode() == SUIVRE_VOL || (volPermanent() && getMode() == SUIVRE)) && peutVoler())
			suivreEnVol();
		else if (volPermanent())
			planer();
		else if (vole() || this.hasNoGravity())
			atterrir();
	}

	/** Vol permanent, seul : il plane a quelques blocs du sol, et tourne autour de sa cible s'il en a une. */
	private void planer() {
		this.fallDistance = 0;
		this.setNoGravity(true);
		LivingEntity cible = cibleSeul();
		Vector3d m = this.getMotion();
		if (cible != null && getMode() != RESTER) {
			double a = this.ticksExisted * 0.03;
			Vector3d but = cible.getPositionVec().add(Math.cos(a) * 11, 7, Math.sin(a) * 11);
			Vector3d dir = but.subtract(this.getPositionVec());
			double l = dir.length();
			Vector3d voulu = l < 0.5 ? Vector3d.ZERO : dir.scale(Math.min(0.8, l * 0.2) / l);
			this.setMotion(m.scale(0.8).add(voulu.scale(0.2)));
			Vector3d regard = cible.getPositionVec().subtract(this.getPositionVec());
			float yaw = (float) (MathHelper.atan2(regard.z, regard.x) * (180F / Math.PI)) - 90F;
			this.rotationYaw = this.rotationYaw + MathHelper.clamp(MathHelper.wrapDegrees(yaw - this.rotationYaw), -8F, 8F);
			this.renderYawOffset = this.rotationYaw;
			this.rotationYawHead = this.rotationYaw;
			return;
		}
		// hauteur voulue : 6 blocs au-dessus du sol (ou de l'eau)
		BlockPos p = this.getPosition();
		int sol = p.getY();
		while (sol > 0 && p.getY() - sol < 24 && this.world.isAirBlock(new BlockPos(p.getX(), sol - 1, p.getZ())))
			sol--;
		double dy = (sol + 6) - this.getPosY();
		double vy = MathHelper.clamp(dy * 0.05, -0.15, 0.15) + Math.sin(this.ticksExisted * 0.05) * 0.02;
		double k = getMode() == RESTER ? 0.6 : 0.95;
		this.setMotion(m.x * k, m.y * 0.6 + vy * 0.4, m.z * k);
		// seul et sauvage, il derive doucement en planant
		if (getMode() != RESTER && this.getNavigator().noPath() && this.rand.nextInt(120) == 0) {
			float yaw = this.rotationYaw + (this.rand.nextFloat() - 0.5F) * 90F;
			this.rotationYaw = yaw;
			this.renderYawOffset = yaw;
			double r = yaw * Math.PI / 180;
			this.setMotion(this.getMotion().add(-Math.sin(r) * 0.25, 0, Math.cos(r) * 0.25));
		}
	}

	private void atterrir() {
		if (this.onGround || this.isInWater()) {
			setVole(false);
			return;
		}
		this.fallDistance = 0;
		this.setNoGravity(true);
		Vector3d m = this.getMotion();
		this.setMotion(m.x * 0.9, Math.max(-0.5, m.y - 0.05), m.z * 0.9);
	}

	/** Vole autour de son maitre (ou de sa cible). */
	private void suivreEnVol() {
		LivingEntity maitre = this.getOwner();
		if (maitre == null || maitre.world != this.world)
			return;
		this.getNavigator().clearPath();
		LivingEntity cible = this.getAttackTarget();
		Vector3d but;
		if (cible != null && cible.isAlive()) {
			double a = this.ticksExisted * 0.03;
			but = cible.getPositionVec().add(Math.cos(a) * 12, 8, Math.sin(a) * 12);
		} else {
			double a = this.ticksExisted * 0.02;
			double r = 10 + this.getWidth() * 2;
			but = maitre.getPositionVec().add(Math.cos(a) * r, 8, Math.sin(a) * r);
		}
		if (!vole())
			setVole(true);
		if (this.getDistanceSq(maitre) > 80 * 80) {
			this.setPositionAndUpdate(maitre.getPosX(), maitre.getPosY() + 8, maitre.getPosZ());
			return;
		}
		this.setNoGravity(true);
		this.fallDistance = 0;
		Vector3d dir = but.subtract(this.getPositionVec());
		double l = dir.length();
		Vector3d voulu = l < 0.5 ? Vector3d.ZERO : dir.scale(Math.min(0.9, l * 0.25) / l);
		this.setMotion(this.getMotion().scale(0.8).add(voulu.scale(0.2)));
		Vector3d regard = cible != null ? cible.getPositionVec().subtract(this.getPositionVec()) : this.getMotion();
		if (regard.x * regard.x + regard.z * regard.z > 0.01) {
			float yaw = (float) (MathHelper.atan2(regard.z, regard.x) * (180F / Math.PI)) - 90F;
			this.rotationYaw = this.rotationYaw + MathHelper.clamp(MathHelper.wrapDegrees(yaw - this.rotationYaw), -8F, 8F);
			this.renderYawOffset = this.rotationYaw;
			this.rotationYawHead = this.rotationYaw;
		}
	}

	// ------------------------------------------------------------ animations
	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		String anim;
		EDefaultLoopTypes boucle = EDefaultLoopTypes.LOOP;
		Vector3d m = this.getMotion();
		double vh = Math.sqrt(m.x * m.x + m.z * m.z);
		String speciale = animSpeciale();
		if (this.dead || this.getHealth() <= 0) {
			anim = "death";
			boucle = EDefaultLoopTypes.HOLD_ON_LAST_FRAME;
		} else if (speciale != null) {
			anim = speciale;
		} else if (vole() || (!this.onGround && !this.isInWater() && m.y < -0.6)) {
			anim = vh < 0.12 ? "hover" : (m.y < -0.08 && vh > 0.3) ? "glide" : "fly";
		} else if (event.isMoving()) {
			anim = vh > 0.22 ? "run" : "walk";
		} else if (getMode() == RESTER && isTamed() && !this.isBeingRidden()) {
			anim = "sit";
		} else {
			anim = "idle";
		}
		event.getController().setAnimation(new AnimationBuilder().addAnimation(anim, boucle));
		return PlayState.CONTINUE;
	}

	private <E extends IAnimatable> PlayState actionCtl(AnimationEvent<E> event) {
		if (this.dead || this.actionTicks <= 0 || this.actionAnim == null) {
			this.actionJouee = -1;
			return PlayState.STOP;
		}
		if (this.actionJouee != this.actionNumero) {
			this.actionJouee = this.actionNumero;
			event.getController().markNeedsReload();
			event.getController().setAnimation(new AnimationBuilder().addAnimation(this.actionAnim, EDefaultLoopTypes.PLAY_ONCE));
		}
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 8, this::mouvement));
		data.addAnimationController(new AnimationController<>(this, "action", 4, this::actionCtl));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
