package net.mcreator.lemopemod.legendes;

import net.mcreator.lemopemod.serpent.GrandSerpentEntity;

import net.minecraft.entity.passive.TameableEntity;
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
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import javax.annotation.Nullable;

import java.util.UUID;

/** Oeuf de dragon pose au sol : il se balance, tremble de plus en plus, puis eclot tout seul (comme les oeufs de papillon). */
public class OeufDragonEntite extends MobEntity implements IAnimatable {
	/** Temps avant l'eclosion : 3 minutes. */
	public static final int ECLOSION = 3 * 60 * 20;
	private static final DataParameter<Integer> ESPECE = EntityDataManager.createKey(OeufDragonEntite.class, DataSerializers.VARINT);
	/** Dernier quart du temps : il tremble fort. */
	private static final DataParameter<Boolean> PRET = EntityDataManager.createKey(OeufDragonEntite.class, DataSerializers.BOOLEAN);
	private final AnimationFactory factory = new AnimationFactory(this);
	private int temps;
	@Nullable
	private UUID maitre;

	public OeufDragonEntite(EntityType<? extends OeufDragonEntite> type, World world) {
		super(type, world);
		this.experienceValue = 0;
		enablePersistence();
	}

	void preparer(int espece, @Nullable PlayerEntity joueur) {
		this.dataManager.set(ESPECE, espece);
		this.maitre = joueur == null ? null : joueur.getUniqueID();
	}

	public OeufsDragons.Espece espece() {
		return OeufsDragons.Espece.de(this.dataManager.get(ESPECE));
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(ESPECE, 0);
		this.dataManager.register(PRET, false);
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Espece", this.dataManager.get(ESPECE));
		nbt.putInt("Temps", this.temps);
		if (this.maitre != null)
			nbt.putUniqueId("Maitre", this.maitre);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.dataManager.set(ESPECE, nbt.getInt("Espece"));
		this.temps = nbt.getInt("Temps");
		this.maitre = nbt.hasUniqueId("Maitre") ? nbt.getUniqueId("Maitre") : null;
	}

	@Override
	public void livingTick() {
		super.livingTick();
		this.setMotion(0, this.getMotion().y, 0);
		if (this.world.isRemote)
			return;
		this.temps++;
		if (!this.dataManager.get(PRET) && this.temps >= ECLOSION * 3 / 4)
			this.dataManager.set(PRET, true);
		if (this.dataManager.get(PRET) && this.temps % 30 == 0)
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_TURTLE_EGG_CRACK, SoundCategory.NEUTRAL, 0.6F,
					0.8F + this.rand.nextFloat() * 0.3F);
		if (this.temps >= ECLOSION)
			eclore();
	}

	private void eclore() {
		ServerWorld w = (ServerWorld) this.world;
		TameableEntity d = espece().type.get().create(w);
		this.remove();
		if (d == null)
			return;
		d.setLocationAndAngles(this.getPosX(), this.getPosY(), this.getPosZ(), this.rotationYaw, 0);
		d.onInitialSpawn(w, w.getDifficultyForLocation(this.getPosition()), SpawnReason.BREEDING, null, null);
		if (d instanceof DragonLegendaire)
			((DragonLegendaire) d).setAge(0);
		else if (d instanceof GrandSerpentEntity)
			((GrandSerpentEntity) d).setAge(0);
		d.setHealth(d.getMaxHealth());
		if (this.maitre != null) {
			// apprivoise meme si le joueur est loin ou deconnecte
			d.setTamed(true);
			d.setOwnerId(this.maitre);
			PlayerEntity p = w.getPlayerByUuid(this.maitre);
			if (p != null)
				DragonLegendaire.dire(p, TextFormatting.GOLD + "Ton œuf a éclos : un bébé "
						+ (d instanceof DragonLegendaire ? ((DragonLegendaire) d).nomFamilier() : d.getName().getString()) + " est né ! " + TextFormatting.WHITE
						+ (d instanceof DragonLegendaire ? "Nourris-le pour qu'il grandisse (selle à partir de 40 %)."
								: "Donne-lui de la viande pour qu'il grandisse, clic main vide pour qu'il attende."));
		}
		w.addEntity(d);
		w.playSound(null, this.getPosition(), SoundEvents.ENTITY_TURTLE_EGG_HATCH, SoundCategory.NEUTRAL, 1.0F, 0.7F);
		w.playSound(null, this.getPosition(), SoundEvents.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.NEUTRAL, 0.3F, 2.0F);
		w.spawnParticle(ParticleTypes.POOF, this.getPosX(), this.getPosY() + 0.4, this.getPosZ(), 20, 0.3, 0.3, 0.3, 0.02);
	}

	/** Un coup du joueur le ramasse ; rien d'autre ne l'abime. */
	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (this.world.isRemote || !this.isAlive())
			return false;
		Entity e = source.getTrueSource();
		if (e instanceof PlayerEntity || source == DamageSource.OUT_OF_WORLD) {
			Item it = espece().objet;
			if (it != null && source != DamageSource.OUT_OF_WORLD)
				this.entityDropItem(it);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.NEUTRAL, 0.6F, 1.0F);
			this.remove();
			return true;
		}
		return false;
	}

	@Override
	public boolean canDespawn(double d) {
		return false;
	}

	@Override
	public boolean canBePushed() {
		return false;
	}

	@Override
	protected void collideWithEntity(Entity e) {
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	// ------------------------------------------------------------ animations
	private <E extends IAnimatable> PlayState anim(AnimationEvent<E> event) {
		event.getController().setAnimation(new AnimationBuilder().addAnimation(this.dataManager.get(PRET) ? "tremble" : "balance",
				EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "oeuf", 6, this::anim));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
