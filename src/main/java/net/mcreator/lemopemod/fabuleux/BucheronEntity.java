package net.mcreator.lemopemod.fabuleux;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.PanicGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.CreatureEntity;

import javax.annotation.Nullable;

/**
 * Un bucheron solitaire, un fer brise au poignet. Paisible : il parle par enigmes, et de plus en plus inquiet quand la pleine lune
 * approche. Cette nuit-la, il se change en loup-garou. Une pomme d'or le guerit pour toujours.
 */
public class BucheronEntity extends CreatureEntity implements IAnimatable {
	private static final DataParameter<Byte> ROBE = EntityDataManager.createKey(BucheronEntity.class, DataSerializers.BYTE);
	private static final DataParameter<Boolean> PEUR = EntityDataManager.createKey(BucheronEntity.class, DataSerializers.BOOLEAN);

	private final AnimationFactory factory = new AnimationFactory(this);
	private boolean gueri;
	private int peur;

	public BucheronEntity(EntityType<? extends BucheronEntity> type, World world) {
		super(type, world);
		this.stepHeight = 1.0F;
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(ROBE, (byte) 0);
		this.dataManager.register(PEUR, false);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new SwimGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.5));
		this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, MonsterEntity.class, 8.0F, 1.1, 1.4));
		this.goalSelector.addGoal(3, new WaterAvoidingRandomWalkingGoal(this, 0.8));
		this.goalSelector.addGoal(4, new LookAtGoal(this, PlayerEntity.class, 8.0F));
		this.goalSelector.addGoal(5, new LookRandomlyGoal(this));
	}

	public int getRobe() {
		return this.dataManager.get(ROBE);
	}

	public void setRobe(int robe) {
		this.dataManager.set(ROBE, (byte) MathHelper.clamp(robe, 0, 3));
	}

	@Override
	@Nullable
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		setRobe(Fabuleux.tirerRobe(this.rand));
		return super.onInitialSpawn(world, difficulty, reason, data, tag);
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putByte("Robe", (byte) getRobe());
		nbt.putBoolean("Gueri", this.gueri);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		setRobe(nbt.getByte("Robe"));
		this.gueri = nbt.getBoolean("Gueri");
	}

	@Override
	protected boolean isMovementBlocked() {
		return this.dataManager.get(PEUR) || super.isMovementBlocked();
	}

	// ------------------------------------------------------------------ la malediction
	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote() || !this.isAlive())
			return;
		if (this.peur > 0) {
			if (this.peur % 20 == 0)
				this.playSound(SoundEvents.ENTITY_WOLF_WHINE, 1.4F, 0.5F);
			if (--this.peur == 0)
				seTransformer();
		} else if (!this.gueri && this.ticksExisted % 20 == 0 && this.ticksExisted > 60 && Fabuleux.pleineLune(this.world)) {
			this.peur = 60;
			this.dataManager.set(PEUR, true);
			this.getNavigator().clearPath();
		}
	}

	private void seTransformer() {
		int robe = getRobe();
		if (this.world instanceof ServerWorld)
			((ServerWorld) this.world).spawnParticle(ParticleTypes.LARGE_SMOKE, this.getPosX(), this.getPosY() + 1, this.getPosZ(), 40, 0.5, 0.8, 0.5, 0.03);
		this.playSound(SoundEvents.ENTITY_ZOMBIE_VILLAGER_CONVERTED, 2.0F, 0.5F);
		LoupGarouEntity loup = this.func_233656_b_(Fabuleux.loup_garou, false);
		if (loup != null)
			loup.naitre(robe);
	}

	// ------------------------------------------------------------------ parler
	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		ItemStack objet = joueur.getHeldItem(main);
		if (main != Hand.MAIN_HAND || this.dataManager.get(PEUR))
			return ActionResultType.PASS;
		if (this.world.isRemote())
			return ActionResultType.SUCCESS;
		if (!this.gueri && objet.getItem() == Items.GOLDEN_APPLE) {
			if (!joueur.abilities.isCreativeMode)
				objet.shrink(1);
			this.gueri = true;
			this.enablePersistence();
			this.heal(20);
			this.playSound(SoundEvents.ENTITY_GENERIC_EAT, 1.0F, 1.0F);
			this.playSound(SoundEvents.BLOCK_BEACON_ACTIVATE, 1.0F, 1.4F);
			((ServerWorld) this.world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, this.getPosX(), this.getPosY() + 1.2, this.getPosZ(), 24, 0.5, 0.7, 0.5, 0.1);
			this.entityDropItem(new ItemStack(Items.DIAMOND, 2 + this.rand.nextInt(2)));
			dire(joueur, "Le hurlement... il s'est tu. Prends ceci, tu m'as rendu ma vie.");
			return ActionResultType.CONSUME;
		}
		this.enablePersistence(); // on se souvient de lui : il reste dans le coin
		dire(joueur, phrase());
		return ActionResultType.CONSUME;
	}

	private void dire(PlayerEntity joueur, String texte) {
		joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Bûcheron : " + TextFormatting.WHITE + texte), false);
	}

	private String phrase() {
		if (this.gueri)
			return "Je dors enfin la nuit. La lune n'est plus qu'une lampe.";
		int nuits = (8 - this.world.getDimensionType().getMoonPhase(this.world.func_241851_ab())) % 8;
		if (nuits == 0)
			return "La lune est pleine ce soir ! Pars, et ne reviens pas avant le matin !";
		if (nuits == 1)
			return "Demain, la pleine lune... Mes mains tremblent déjà. Ne dors pas près d'ici.";
		String[] calmes = {"Encore " + nuits + " nuits. Je compte. Je compte toujours.", "Ce fer ? Je me l'étais mis moi-même. Il n'a pas tenu.",
				"Ces griffures dans l'écorce ? Un ours. Sûrement un ours.", "On dit qu'une pomme d'or apaise n'importe quelle faim. Même celle-là.",
				"Si un loup debout te poursuit, frappe-le avec de l'argent."};
		return calmes[this.rand.nextInt(calmes.length)];
	}

	// ------------------------------------------------------------------ sons et animations
	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_PLAYER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_PLAYER_DEATH;
	}

	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		boolean mort = this.getHealth() <= 0;
		String nom = mort ? "death" : this.dataManager.get(PEUR) ? "peur" : event.isMoving() ? "walk" : "idle";
		event.getController().setAnimation(new AnimationBuilder().addAnimation(nom, mort ? EDefaultLoopTypes.HOLD_ON_LAST_FRAME : EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 5, this::mouvement));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
