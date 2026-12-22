package net.mcreator.lemopemod.plante;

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
import net.minecraft.world.Difficulty;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.IParticleData;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.item.AxeItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.nord.ActionAnimee;

import javax.annotation.Nullable;

import java.util.List;
import java.util.Comparator;

/**
 * Les quatre grandes plantes carnivores, enracinees. Chacune a sa facon de chasser :
 * la dionee mord, le nepenthes attrape et avale, le rossolis colle et s'enroule, la rafflesia attire puis se referme.
 * Repue (apres une proie, ou si on lui donne de la viande), une plante laisse tout le monde tranquille un moment.
 */
public class PlanteCarnivore extends CreatureEntity implements IAnimatable {
	public enum Espece {
		DIONEE("dionee", 2.0F, 3.6F, 80, 9), NEPENTHES("nepenthes", 2.4F, 4.2F, 110, 4), ROSSOLIS("rossolis", 1.6F, 3.4F, 70, 4), RAFFLESIA("rafflesia",
				2.4F, 1.3F, 90, 6);

		public final String nom;
		public final float largeur, hauteur;
		public final double vie, degats;

		Espece(String nom, float largeur, float hauteur, double vie, double degats) {
			this.nom = nom;
			this.largeur = largeur;
			this.hauteur = hauteur;
			this.vie = vie;
			this.degats = degats;
		}
	}

	/** Le piege est referme sur quelque chose. */
	private static final DataParameter<Boolean> FERME = EntityDataManager.createKey(PlanteCarnivore.class, DataSerializers.BOOLEAN);
	private static final DataParameter<Boolean> REPUE = EntityDataManager.createKey(PlanteCarnivore.class, DataSerializers.BOOLEAN);
	private static final byte MORD = 70, ATTRAPE = 74;
	private static final int REPUE_PROIE = 600, REPUE_VIANDE = 2400;

	private final AnimationFactory factory = new AnimationFactory(this);
	private final ActionAnimee action = new ActionAnimee();
	public final Espece espece;
	/** Ticks de digestion restants, de repos avant la prochaine attaque, et depuis le debut de l'attaque (0 : aucune). */
	private int repue, recharge, phase;
	private float coupsRecus;
	@Nullable
	private LivingEntity proie;

	public PlanteCarnivore(EntityType<? extends PlanteCarnivore> type, World world, Espece espece) {
		super(type, world);
		this.espece = espece;
		this.experienceValue = 15;
	}

	@Override
	public net.minecraft.util.math.AxisAlignedBB getRenderBoundingBox() {
		return net.mcreator.lemopemod.outils.Cadrage.large(this);
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(FERME, false);
		this.dataManager.register(REPUE, false);
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	public boolean ferme() {
		return this.dataManager.get(FERME);
	}

	public boolean repue() {
		return this.dataManager.get(REPUE);
	}

	private void setFerme(boolean f) {
		if (f != ferme())
			this.dataManager.set(FERME, f);
	}

	private void setRepue(int ticks) {
		this.repue = ticks;
		this.dataManager.set(REPUE, ticks > 0);
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Repue", this.repue);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		setRepue(nbt.getInt("Repue"));
	}

	// ------------------------------------------------------------------ enracinee
	@Override
	public boolean canBePushed() {
		return false;
	}

	@Override
	public void applyEntityCollision(Entity e) {
	}

	@Override
	public boolean canDespawn(double distance) {
		return false;
	}

	@Override
	public boolean canBeLeashedTo(PlayerEntity joueur) {
		return false;
	}

	@Override
	public boolean isPushedByWater() {
		return false;
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	/** Ni pas ni recul : elle ne fait que tomber si on creuse dessous. */
	@Override
	public void travel(Vector3d direction) {
		this.setMotion(0, this.getMotion().y, 0);
		super.travel(Vector3d.ZERO);
	}

	// ------------------------------------------------------------------ chasse
	private double distanceAuSol(Entity e) {
		double x = e.getPosX() - this.getPosX(), z = e.getPosZ() - this.getPosZ();
		return Math.sqrt(x * x + z * z);
	}

	/** Les joueurs, les petits animaux sauvages et les monstres de Minecraft ; jamais une bete apprivoisee, nommee ou tenue en laisse. */
	private boolean comestible(LivingEntity e) {
		if (e == this || !e.isAlive() || e instanceof PlanteCarnivore || e instanceof CactusEntity)
			return false;
		if (e instanceof PlayerEntity)
			return !((PlayerEntity) e).isCreative() && !e.isSpectator() && this.world.getDifficulty() != Difficulty.PEACEFUL;
		if (e == this.getRevengeTarget())
			return true;
		if (e.hasCustomName() || e.getWidth() > 1.4F || e.isBeingRidden() || e instanceof TameableEntity && ((TameableEntity) e).isTamed()
				|| e instanceof CreatureEntity && ((CreatureEntity) e).getLeashed())
			return false;
		if (e instanceof AnimalEntity)
			return e.getMaxHealth() <= 30;
		return e instanceof IMob && "minecraft".equals(e.getType().getRegistryName().getNamespace()) && e.getMaxHealth() <= 100;
	}

	private List<LivingEntity> autour(double rayon, double haut) {
		return this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(rayon, haut, rayon),
				e -> comestible(e) && distanceAuSol(e) <= rayon && Math.abs(e.getPosY() - this.getPosY()) <= haut);
	}

	@Nullable
	private LivingEntity plusProche(double rayon, double haut) {
		return autour(rayon, haut).stream().filter(this::canEntityBeSeen).min(Comparator.comparingDouble(this::getDistanceSq)).orElse(null);
	}

	private boolean blesser(LivingEntity e, float degats) {
		boolean touche = e.attackEntityFrom(DamageSource.causeMobDamage(this), degats);
		if (touche && !e.isAlive())
			manger(REPUE_PROIE);
		return touche;
	}

	private void manger(int duree) {
		setRepue(duree);
		this.heal(20);
		this.playSound(SoundEvents.ENTITY_PLAYER_BURP, 1.4F, 0.5F);
	}

	private void nuage(IParticleData p, double y, int n, double large, double vite) {
		if (this.world instanceof ServerWorld)
			((ServerWorld) this.world).spawnParticle(p, this.getPosX(), this.getPosY() + y, this.getPosZ(), n, large, 0.4, large, vite);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (!this.isAlive())
			return;
		// des deux cotes : le joueur calcule lui-meme ses pas
		if (this.espece == Espece.ROSSOLIS && !repue())
			coller(3.6, 0.22);
		else if (this.espece == Espece.RAFFLESIA && ferme())
			coller(2.9, 0.06);
		if (this.world.isRemote)
			return;
		if (this.ticksExisted % 40 == 0)
			this.heal(1);
		if (this.recharge > 0)
			this.recharge--;
		if (this.repue > 0) {
			if (--this.repue == 0)
				setRepue(0);
			this.phase = 0;
			setFerme(false);
			if (this.isBeingRidden())
				recracher();
			return;
		}
		switch (this.espece) {
			case DIONEE :
				mordre();
				break;
			case NEPENTHES :
				avaler();
				break;
			case ROSSOLIS :
				engluer();
				break;
			default :
				pieger();
				break;
		}
	}

	private void coller(double rayon, double frein) {
		for (LivingEntity e : autour(rayon, 4))
			if (e.getRidingEntity() == null)
				e.setMotionMultiplier(Blocks.COBWEB.getDefaultState(), new Vector3d(frein, frein, frein));
	}

	/** Dionee : elle tourne ses gueules vers la proie, prend de l'elan et mord. */
	private void mordre() {
		if (this.phase == 0) {
			if (this.ticksExisted % 4 != 0)
				return;
			this.proie = plusProche(6.5, 4);
			if (this.proie == null)
				return;
		}
		if (this.proie == null || !this.proie.isAlive()) {
			this.phase = 0;
			return;
		}
		float cap = (float) (MathHelper.atan2(this.proie.getPosZ() - this.getPosZ(), this.proie.getPosX() - this.getPosX()) * 180 / Math.PI) - 90F;
		if (this.phase == 0) {
			tourner(cap, 40F);
			if (this.recharge == 0 && distanceAuSol(this.proie) < 4.8) {
				this.phase = 1;
				this.world.setEntityState(this, (byte) (MORD + (distanceAuSol(this.proie) > 3.2 ? 0 : this.rand.nextInt(3))));
				this.playSound(SoundEvents.ENTITY_RAVAGER_AMBIENT, 1F, 1.7F);
			}
			return;
		}
		this.phase++;
		if (this.phase < 7)
			tourner(cap, 14F);
		if (this.phase == 8) {
			this.playSound(SoundEvents.ENTITY_EVOKER_FANGS_ATTACK, 1.4F, 0.7F);
			Vector3d devant = Vector3d.fromPitchYaw(0, this.rotationYaw);
			for (LivingEntity e : autour(4.8, 4)) {
				Vector3d v = new Vector3d(e.getPosX() - this.getPosX(), 0, e.getPosZ() - this.getPosZ());
				if (v.length() < 1.6 || v.normalize().dotProduct(devant) > 0.75)
					blesser(e, (float) this.espece.degats);
			}
		} else if (this.phase >= 18) {
			this.phase = 0;
			this.recharge = 16;
		}
	}

	private void tourner(float cap, float max) {
		float y = this.rotationYaw + MathHelper.clamp(MathHelper.wrapDegrees(cap - this.rotationYaw), -max, max);
		this.rotationYaw = y;
		this.renderYawOffset = y;
		this.rotationYawHead = y;
	}

	/** Nepenthes : ses vrilles attrapent, tirent la proie, et l'urne l'avale. */
	private void avaler() {
		if (this.isBeingRidden()) {
			Entity p = this.getPassengers().get(0);
			this.phase++;
			setFerme(true);
			if (!(p instanceof LivingEntity) || !p.isAlive() || this.coupsRecus >= 14 || this.phase > 200) {
				recracher();
				return;
			}
			this.proie = (LivingEntity) p;
			if (this.phase % 20 == 0) {
				this.playSound(SoundEvents.ENTITY_SLIME_ATTACK, 1F, 0.6F);
				nuage(ParticleTypes.DRIPPING_HONEY, 4.4, 12, 0.7, 0);
				blesser(this.proie, (float) this.espece.degats);
			}
			return;
		}
		if (ferme()) { // la proie s'est echappee toute seule
			setFerme(false);
			this.phase = 0;
			this.recharge = 60;
		}
		if (this.phase == 0) {
			if (this.recharge > 0 || this.ticksExisted % 5 != 0)
				return;
			this.proie = plusProche(7, 4);
			if (this.proie == null || this.proie.getHeight() > 2.6F)
				return;
			this.phase = 1;
			this.world.setEntityState(this, ATTRAPE);
			this.playSound(SoundEvents.ENTITY_SLIME_JUMP, 1.4F, 0.5F);
			return;
		}
		if (this.proie == null || !this.proie.isAlive() || distanceAuSol(this.proie) > 8.5 || ++this.phase > 38) {
			this.phase = 0;
			this.recharge = 40;
			return;
		}
		if (this.phase == 12)
			this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 1.3F, 0.6F);
		if (this.phase < 13)
			return;
		Vector3d v = new Vector3d(this.getPosX() - this.proie.getPosX(), 0, this.getPosZ() - this.proie.getPosZ());
		if (v.length() < 2.4) {
			this.proie.stopRiding();
			this.phase = 0;
			this.coupsRecus = 0;
			if (this.proie.startRiding(this, true)) {
				setFerme(true);
				this.playSound(SoundEvents.ENTITY_GENERIC_DRINK, 1.6F, 0.5F);
			} else
				this.recharge = 60;
			return;
		}
		v = v.normalize().scale(0.42);
		this.proie.setMotion(v.x, this.proie.isOnGround() ? 0.12 : this.proie.getMotion().y, v.z);
		this.proie.velocityChanged = true;
	}

	private void recracher() {
		Vector3d devant = Vector3d.fromPitchYaw(0, this.rotationYaw);
		for (Entity e : this.getPassengers()) {
			e.stopRiding();
			e.setPositionAndUpdate(this.getPosX() + devant.x * 2.2, this.getPosY() + 2.2, this.getPosZ() + devant.z * 2.2);
			e.setMotion(devant.x * 0.7, 0.35, devant.z * 0.7);
			e.velocityChanged = true;
			e.fallDistance = 0;
		}
		this.playSound(SoundEvents.ENTITY_SLIME_DEATH, 1.6F, 0.5F);
		this.phase = 0;
		this.coupsRecus = 0;
		this.recharge = 100;
		setFerme(false);
	}

	/** Dans l'urne, la proie trempe dans le suc : au milieu, le regard vers l'ouverture. */
	@Override
	public double getMountedYOffset() {
		return 2.3;
	}

	@Override
	public boolean shouldRiderSit() {
		return false;
	}

	/** Le joueur avale peut frapper l'urne de l'interieur. */
	@Override
	public boolean canRiderInteract() {
		return true;
	}

	@Override
	public boolean canBeSteered() {
		return false;
	}

	/** Rossolis : tout ce qui touche ses gouttes est ralenti (coller), puis elle s'enroule et digere. */
	private void engluer() {
		if (this.ticksExisted % 5 != 0)
			return;
		List<LivingEntity> prises = autour(3.4, 4);
		if (prises.isEmpty()) {
			this.phase = Math.max(0, this.phase - 5);
			if (this.phase == 0)
				setFerme(false);
			return;
		}
		if (!ferme()) {
			setFerme(true);
			this.phase = 0;
			this.playSound(SoundEvents.BLOCK_HONEY_BLOCK_PLACE, 1.6F, 0.6F);
		}
		this.phase = Math.min(this.phase + 5, 40);
		if (this.phase >= 20 && this.ticksExisted % 20 == 0) {
			nuage(ParticleTypes.ITEM_SLIME, 1.6, 16, 1.4, 0.05);
			for (LivingEntity e : prises)
				blesser(e, (float) this.espece.degats);
		}
	}

	/** Rafflesia : le fruit attire les betes ; quand on marche sur ses petales, ils se referment quatre secondes. */
	private void pieger() {
		if (!ferme()) {
			if (this.ticksExisted % 40 == 0)
				for (LivingEntity e : autour(14, 5))
					if (e instanceof AnimalEntity && this.rand.nextInt(3) == 0)
						((AnimalEntity) e).getNavigator().tryMoveToXYZ(this.getPosX(), this.getPosY(), this.getPosZ(), 1.0);
			if (this.ticksExisted % 12 == 0)
				nuage(ParticleTypes.END_ROD, 2.4, 1, 0.3, 0.01);
			if (this.recharge > 0 || this.ticksExisted % 3 != 0)
				return;
			this.phase = autour(2.4, 2.5).isEmpty() ? 0 : this.phase + 3;
			if (this.phase < 6)
				return;
			this.phase = 0;
			setFerme(true);
			this.playSound(SoundEvents.ENTITY_EVOKER_FANGS_ATTACK, 1.8F, 0.4F);
			return;
		}
		this.phase++;
		if (this.phase % 18 == 0) {
			this.playSound(SoundEvents.ENTITY_GENERIC_EAT, 1.4F, 0.5F);
			for (LivingEntity e : autour(2.9, 3))
				blesser(e, (float) this.espece.degats);
		}
		if (this.phase >= 80) {
			setFerme(false);
			this.phase = 0;
			this.recharge = 80;
			for (LivingEntity e : autour(2.9, 3)) {                           // elle s'ouvre d'un coup et rejette ce qui vit encore
				Vector3d v = new Vector3d(e.getPosX() - this.getPosX(), 0, e.getPosZ() - this.getPosZ()).normalize().scale(0.8);
				e.setMotion(v.x, 0.45, v.z);
				e.velocityChanged = true;
			}
		}
	}

	// ------------------------------------------------------------------ coups recus, nourriture
	@Override
	public boolean attackEntityFrom(DamageSource source, float degats) {
		if (source == DamageSource.FALL || source == DamageSource.IN_WALL || source == DamageSource.CACTUS || source == DamageSource.DROWN)
			return false;
		if (this.espece == Espece.ROSSOLIS && source.isProjectile() && !source.isFireDamage()) {
			this.playSound(SoundEvents.BLOCK_HONEY_BLOCK_PLACE, 1F, 1.2F);         // la fleche reste collee dans les gouttes
			if (source.getImmediateSource() != null)
				source.getImmediateSource().remove();
			return false;
		}
		Entity qui = source.getImmediateSource();
		if (source.isFireDamage() || qui instanceof LivingEntity && ((LivingEntity) qui).getHeldItemMainhand().getItem() instanceof AxeItem)
			degats *= 1.5F;
		boolean touche = super.attackEntityFrom(source, degats);
		if (touche && !this.world.isRemote) {
			this.coupsRecus += degats;
			if (this.repue > 0 && source.getTrueSource() instanceof LivingEntity)
				setRepue(0);
		}
		return touche;
	}

	/** De la viande : elle mange, et laisse tout le monde passer pendant deux minutes. */
	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		ItemStack s = joueur.getHeldItem(main);
		if (s.getItem().getFood() == null || !s.getItem().getFood().isMeat() || this.repue > REPUE_VIANDE - 200 || this.isBeingRidden())
			return super.func_230254_b_(joueur, main);
		if (!this.world.isRemote) {
			if (!joueur.abilities.isCreativeMode)
				s.shrink(1);
			this.playSound(SoundEvents.ENTITY_GENERIC_EAT, 1.4F, 0.6F);
			manger(REPUE_VIANDE);
			nuage(ParticleTypes.HAPPY_VILLAGER, this.getHeight() * 0.7, 14, 1.2, 0);
		}
		return ActionResultType.func_233537_a_(this.world.isRemote);
	}

	@Override
	public void onDeath(DamageSource cause) {
		if (!this.world.isRemote && this.isBeingRidden())
			recracher();
		super.onDeath(cause);
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource s) {
		return SoundEvents.BLOCK_GRASS_BREAK;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_RAVAGER_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 1.5F + (this.rand.nextFloat() - 0.5F) * 0.2F;
	}

	// ------------------------------------------------------------------ animations
	/** L'animation de mort dure 1,6 s. */
	@Override
	protected void onDeathUpdate() {
		if (++this.deathTime < 36)
			return;
		this.remove();
		for (int i = 0; i < 20; i++)
			this.world.addParticle(ParticleTypes.POOF, this.getPosXRandom(1), this.getPosYRandom(), this.getPosZRandom(1), 0, 0.02, 0);
	}

	@Override
	public void handleStatusUpdate(byte id) {
		if (id >= MORD && id < MORD + 3)
			this.action.lancer("attack" + (id - MORD), 18, this.ticksExisted);
		else if (id == ATTRAPE)
			this.action.lancer("attack", 36, this.ticksExisted);
		else
			super.handleStatusUpdate(id);
	}

	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		boolean mort = this.getHealth() <= 0;
		String nom = mort ? "death" : ferme() && this.espece != Espece.DIONEE ? "ferme" : repue() ? "digere" : "idle";
		event.getController().setAnimation(new AnimationBuilder().addAnimation(nom, mort ? EDefaultLoopTypes.HOLD_ON_LAST_FRAME : EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	private <E extends IAnimatable> PlayState action(AnimationEvent<E> event) {
		return this.getHealth() <= 0 ? PlayState.STOP : this.action.jouer(event, this.ticksExisted);
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 8, this::mouvement));
		data.addAnimationController(new AnimationController<>(this, "action", 2, this::action));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
