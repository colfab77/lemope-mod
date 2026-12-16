package net.mcreator.lemopemod.fennec;

import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.tags.BlockTags;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.DyeColor;
import net.minecraft.item.DyeItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.rat.MontureTribu;

import javax.annotation.Nullable;

/**
 * Les betes et l'engin du desert des fennecs (modeles : outils/fennecs/scarabee.py, gerboise.py, lezard.py, char.py).
 * Chacune a 4 skins (texture tiree au sort) et plusieurs configurations (sauvage, sellee, chargee).
 */
public class DesertBetes {

	/** Base commune : 4 skins tires au sort. */
	abstract static class Bete extends MontureTribu {
		Bete(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			setVariante(this.rand.nextInt(4));
			return r;
		}

		@Override
		public boolean canDespawn(double distance) {
			return sauvage() && !aSelle() && !this.isBeingRidden() && distance > 96 * 96;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(5, new SuivreLeClan());
		}

		/** Sellee et laissee par le clan (plus aucun fennec autour) : le joueur peut la prendre. */
		@Override
		public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
			if (FennecEntity.recupererMonture(this, joueur, main))
				return ActionResultType.func_233537_a_(this.world.isRemote);
			return super.func_230254_b_(joueur, main);
		}

		/** Bete de bat du clan (sellee, libre) : elle suit la caravane du marchand. */
		class SuivreLeClan extends net.minecraft.entity.ai.goal.Goal {
			private Entity chef;

			SuivreLeClan() {
				this.setMutexFlags(java.util.EnumSet.of(net.minecraft.entity.ai.goal.Goal.Flag.MOVE));
			}

			@Override
			public boolean shouldExecute() {
				if (!sauvage() || !aSelle() || isBeingRidden() || getAttackTarget() != null || ticksExisted % 20 != 0)
					return false;
				this.chef = FennecEntity.meneur(Bete.this, 32);
				return this.chef != null && getDistanceSq(this.chef) > 7 * 7;
			}

			@Override
			public boolean shouldContinueExecuting() {
				return this.chef != null && this.chef.isAlive() && !isBeingRidden() && getDistanceSq(this.chef) > 4 * 4;
			}

			@Override
			public void tick() {
				if (ticksExisted % 10 == 0)
					getNavigator().tryMoveToXYZ(this.chef.getPosX(), this.chef.getPosY(), this.chef.getPosZ(), getDistanceSq(this.chef) > 16 * 16 ? 1.3 : 1.0);
			}
		}
	}

	// ================================================================== scarabee de bat : lent, tres solide, porte la tente de caravane
	public static class ScarabeeBat extends Bete {
		public ScarabeeBat(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.stepHeight = 1.1F;
		}

		/** Le scarabee du marchand porte un pavillon de soie pourpre et or, pas la tente de toile. */
		private static final net.minecraft.network.datasync.DataParameter<Boolean> MARCHANDE = net.minecraft.network.datasync.EntityDataManager
				.createKey(ScarabeeBat.class, net.minecraft.network.datasync.DataSerializers.BOOLEAN);

		@Override
		protected void registerData() {
			super.registerData();
			this.dataManager.register(MARCHANDE, false);
		}

		public void devenirMarchande() {
			this.dataManager.set(MARCHANDE, true);
		}

		@Override
		@Nullable
		public String modeleSpecial() {
			return this.dataManager.get(MARCHANDE) && aSelle() && aCoffre() ? "_marchand" : null;
		}

		@Override
		public void writeAdditional(CompoundNBT nbt) {
			super.writeAdditional(nbt);
			nbt.putBoolean("Marchande", this.dataManager.get(MARCHANDE));
		}

		@Override
		public void readAdditional(CompoundNBT nbt) {
			super.readAdditional(nbt);
			this.dataManager.set(MARCHANDE, nbt.getBoolean("Marchande"));
		}

		@Override
		protected String nomEspece() {
			return "scarabée";
		}

		@Override
		public String nomFamilier() {
			return "Ton scarabée de bât";
		}

		@Override
		protected String conseilApprivoise() {
			return "Selle en main pour le seller, puis un coffre : il porte la tente de caravane (coffre de 9 cases).";
		}

		@Override
		protected double siege() {
			return 0.94D;
		}

		/** Sa carapace encaisse : les fleches ricochent souvent. */
		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			if (source.isProjectile() && this.rand.nextInt(3) == 0) {
				this.playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1F, 0.7F);
				return false;
			}
			return super.attackEntityFrom(source, amount);
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return SoundEvents.ENTITY_SPIDER_AMBIENT;
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource ds) {
			return SoundEvents.ENTITY_SPIDER_HURT;
		}

		@Override
		protected SoundEvent getDeathSound() {
			return SoundEvents.ENTITY_SPIDER_DEATH;
		}

		@Override
		protected float getSoundPitch() {
			return 0.4F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.05F;
		}
	}

	// ================================================================== gerboise de course : la plus rapide, grands bonds
	public static class GerboiseCourse extends Bete {
		public GerboiseCourse(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.stepHeight = 1.1F;
		}

		@Override
		protected boolean coureur() {
			return true;
		}

		@Override
		protected String nomEspece() {
			return "gerboise";
		}

		@Override
		public String nomFamilier() {
			return "Ta gerboise de course";
		}

		@Override
		protected String conseilApprivoise() {
			return "Selle pour la monter, coffre pour les étuis de messager. Sprint = pointe de vitesse, Espace = grand bond.";
		}

		@Override
		protected double siege() {
			return 1.0D;
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return SoundEvents.ENTITY_RABBIT_AMBIENT;
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource ds) {
			return SoundEvents.ENTITY_RABBIT_HURT;
		}

		@Override
		protected SoundEvent getDeathSound() {
			return SoundEvents.ENTITY_RABBIT_DEATH;
		}

		@Override
		protected float getSoundPitch() {
			return 0.7F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.1F;
		}
	}

	// ================================================================== lezard a collerette : gibier (viande, cuir), monture basse
	public static class LezardCollerette extends Bete {
		public static final int BRAISE = 3;
		private int menace;

		public LezardCollerette(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected String nomEspece() {
			return "lézard";
		}

		@Override
		public String nomFamilier() {
			return "Ton lézard à collerette";
		}

		@Override
		protected boolean accepteCoffre() {
			return false;
		}

		@Override
		protected double siege() {
			return 0.6D;
		}

		/** Sauvage, il deploie sa collerette et siffle quand un joueur s'approche trop. */
		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || !sauvage() || this.ticksExisted % 20 != 0)
				return;
			if (this.menace > 0) {
				this.menace--;
				return;
			}
			PlayerEntity p = this.world.getClosestPlayer(this, 5);
			if (p != null && !p.isCreative() && !p.isSpectator()) {
				this.world.setEntityState(this, ANIM_CRI);
				this.playSound(SoundEvents.ENTITY_CAT_HISS, 1.2F, 0.6F);
				this.getLookController().setLookPositionWithEntity(p, 30F, 30F);
				this.menace = 6;
			}
		}

		@Override
		public boolean isImmuneToFire() {
			return getVariante() == BRAISE || super.isImmuneToFire();
		}

		@Override
		protected void dropSpecialItems(DamageSource source, int looting, boolean recentlyHit) {
			super.dropSpecialItems(source, looting, recentlyHit);
			this.entityDropItem(new ItemStack(Items.LEATHER, 1 + this.rand.nextInt(2 + looting)));
			this.entityDropItem(new ItemStack(this.isBurning() ? Items.COOKED_RABBIT : Items.RABBIT, 1 + this.rand.nextInt(2 + looting)));
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return SoundEvents.ENTITY_TURTLE_AMBIENT_LAND;
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource ds) {
			return SoundEvents.ENTITY_TURTLE_HURT_BABY;
		}

		@Override
		protected SoundEvent getDeathSound() {
			return SoundEvents.ENTITY_TURTLE_DEATH;
		}

		@Override
		protected float getSoundPitch() {
			return 0.8F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.1F;
		}
	}

	// ================================================================== char a voile des dunes : un engin, pas une bete
	public static class CharAVoile extends MontureTribu {
		public CharAVoile(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.stepHeight = 1.0F;
		}

		/** Pas d'intelligence : il ne bouge que si on le pilote. */
		@Override
		protected void registerGoals() {
		}

		@Override
		protected boolean monteParTous() {
			return true;
		}

		@Override
		protected boolean peutEtreMonte() {
			return true;
		}

		@Override
		protected String nomEspece() {
			return "char";
		}

		@Override
		public String nomFamilier() {
			return "Ton char à voile";
		}

		/** Le char des pirates (sauvage) disparait au loin s'il n'y a pas de joueur dessus ; le tien, jamais. */
		@Override
		public boolean canDespawn(double distance) {
			for (Entity e : this.getPassengers())
				if (e instanceof PlayerEntity)
					return false;
			return sauvage() && distance > 128 * 128;
		}

		/** Poste de pilotage a l'arriere, pres des roues arriere (6 pixels derriere le centre, voir SIEGE_Z dans outils/fennecs/char.py). */
		static final double SIEGE_AVANT = -6.0 / 16.0;
		/** Ecart du siege quand il est a gauche ou a droite (6,5 pixels du modele, voir SIEGE_COTE dans outils/fennecs/char.py). */
		static final double SIEGE_COTE = 6.5 / 16.0;
		/** Poste du pilote : 0 centre, 1 gauche, 2 droite. Le modele (siege) et le joueur (donc sa camera) suivent ensemble. */
		private static final net.minecraft.network.datasync.DataParameter<Integer> POSTE = net.minecraft.network.datasync.EntityDataManager
				.createKey(CharAVoile.class, net.minecraft.network.datasync.DataSerializers.VARINT);
		private static final String[] NOMS_POSTES = {"au centre", "à gauche", "à droite"};

		@Override
		protected void registerData() {
			super.registerData();
			this.dataManager.register(POSTE, 0);
		}

		public int getPoste() {
			int p = this.dataManager.get(POSTE);
			return p < 0 || p > 2 ? 0 : p;
		}

		@Override
		public void writeAdditional(CompoundNBT nbt) {
			super.writeAdditional(nbt);
			nbt.putInt("Poste", getPoste());
		}

		@Override
		public void readAdditional(CompoundNBT nbt) {
			super.readAdditional(nbt);
			this.dataManager.set(POSTE, Math.floorMod(nbt.getInt("Poste"), 3));
		}

		/** Siege a gauche (_g) ou a droite (_d) : un modele a part pour chaque equipement (GeckoLib ne deplace pas les os a la volee ici). */
		@Override
		@Nullable
		public String modeleSpecial() {
			int p = getPoste();
			if (p == 0)
				return null;
			String base = aSelle() ? (aCoffre() ? "_selle_coffre" : "_selle") : "";
			return base + (p == 1 ? "_g" : "_d");
		}

		@Override
		protected double siege() {
			return 0.22D;
		}

		@Override
		protected boolean canFitPassenger(Entity passager) {
			return this.getPassengers().size() < (aCoffre() ? 2 : 1);
		}

		@Override
		public void updatePassenger(Entity passager) {
			if (!this.isPassenger(passager))
				return;
			int i = this.getPassengers().indexOf(passager);
			float r = this.renderYawOffset * ((float) Math.PI / 180F);
			// le pilote est a l'arriere, sur le siege choisi (centre, gauche, droite) ; le passager derriere lui
			double avance = i == 0 ? SIEGE_AVANT : -0.88D;
			int p = i == 0 ? getPoste() : 0;
			double cote = p == 1 ? SIEGE_COTE : p == 2 ? -SIEGE_COTE : 0; // > 0 : a gauche du char
			passager.setPosition(this.getPosX() - MathHelper.sin(r) * avance + MathHelper.cos(r) * cote,
					this.getPosY() + this.getMountedYOffset() + passager.getYOffset(), this.getPosZ() + MathHelper.cos(r) * avance + MathHelper.sin(r) * cote);
		}

		/** Vite sur le sable (le vent des dunes), lent ailleurs. */
		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || this.ticksExisted % 5 != 0)
				return;
			BlockState sol = this.world.getBlockState(this.getPosition().down());
			boolean sable = sol.isIn(BlockTags.SAND) || sol.getBlock() == net.minecraft.block.Blocks.SANDSTONE || sol.getBlock() == net.minecraft.block.Blocks.RED_SANDSTONE;
			this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(sable ? 0.42D : 0.16D);
		}

		/** Clic droit : un colorant change la voile ; un coffre ajoute la cargaison et la 2e place ; sinon on monte. */
		@Override
		public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
			ItemStack s = joueur.getHeldItem(main);
			boolean serveur = !this.world.isRemote;
			if (s.getItem() instanceof DyeItem) {
				DyeColor c = ((DyeItem) s.getItem()).getDyeColor();
				int v = c == DyeColor.RED ? 0 : c == DyeColor.BLUE ? 1 : c == DyeColor.YELLOW || c == DyeColor.ORANGE ? 2 : c == DyeColor.WHITE ? 3 : -1;
				if (v >= 0 && v != getVariante()) {
					if (serveur) {
						setVariante(v);
						if (!joueur.abilities.isCreativeMode)
							s.shrink(1);
						this.playSound(SoundEvents.BLOCK_WOOL_PLACE, 1F, 1F);
					}
					return ActionResultType.func_233537_a_(!serveur);
				}
			}
			// un baton : le siege du pilote change de place (centre, gauche, droite)
			if (s.getItem() == Items.STICK) {
				if (serveur) {
					int p = (getPoste() + 1) % 3;
					this.dataManager.set(POSTE, p);
					this.playSound(SoundEvents.BLOCK_WOOD_PLACE, 1F, 1.2F);
					joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Siège du pilote " + NOMS_POSTES[p] + " (clic droit avec un bâton pour changer)."), true);
				}
				return ActionResultType.func_233537_a_(!serveur);
			}
			if (s.getItem() == Items.CHEST && !aCoffre()) {
				if (serveur) {
					poserSelle(true);
					if (!joueur.abilities.isCreativeMode)
						s.shrink(1);
					this.playSound(SoundEvents.BLOCK_WOOD_PLACE, 1F, 0.9F);
					joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + "Cargaison arrimée : 2e place et coffre (Maj + clic droit)."), true);
				}
				return ActionResultType.func_233537_a_(!serveur);
			}
			if (joueur.isSecondaryUseActive() && s.isEmpty() && aCoffre()) {
				if (serveur)
					net.mcreator.lemopemod.invocation.CoffreCarrosse.ouvrir(joueur, this, "Cargaison du char");
				return ActionResultType.func_233537_a_(!serveur);
			}
			if (s.isEmpty() && !joueur.isSecondaryUseActive() && canFitPassenger(joueur)) {
				if (serveur) {
					joueur.rotationYaw = this.rotationYaw;
					joueur.startRiding(this);
				}
				return ActionResultType.func_233537_a_(!serveur);
			}
			return ActionResultType.PASS;
		}

		/** Un coup (a pied) le demonte : il redevient un objet. Les autres degats sont ignores, sauf le vide. */
		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			if (this.world.isRemote)
				return false;
			if (source == DamageSource.OUT_OF_WORLD)
				return super.attackEntityFrom(source, amount);
			Entity e = source.getTrueSource();
			if (e instanceof PlayerEntity && !this.isPassenger(e) && source.getImmediateSource() == e) {
				if (aCoffre()) {
					net.mcreator.lemopemod.invocation.CoffreCarrosse.vider(this);
					this.entityDropItem(new ItemStack(Items.CHEST));
				}
				if (!((PlayerEntity) e).isCreative())
					this.entityDropItem(new ItemStack(FennecsClan.charObjet));
				this.playSound(SoundEvents.ENTITY_ITEM_FRAME_BREAK, 1F, 0.8F);
				this.remove();
				return true;
			}
			return false;
		}

		@Override
		public boolean canBePushed() {
			return false;
		}

		/**
		 * Gare (personne dessus), il ne recule jamais : avant, chaque mob ou joueur qui le frolait le faisait glisser
		 * (le jeu pousse les deux corps qui se touchent), et on aurait dit qu'il roulait tout seul. Il ecarte seulement l'autre.
		 */
		@Override
		protected void collideWithEntity(Entity autre) {
			if (this.isBeingRidden()) {
				super.collideWithEntity(autre);
				return;
			}
			if (autre.noClip || this.noClip || autre.isRidingSameEntity(this) || autre.isBeingRidden())
				return;
			double dx = autre.getPosX() - this.getPosX(), dz = autre.getPosZ() - this.getPosZ();
			double d = MathHelper.absMax(dx, dz);
			if (d < 0.01)
				return;
			d = MathHelper.sqrt(d);
			double f = Math.min(1.0D, 1.0D / d) * 0.05D / d;
			autre.addVelocity(dx * f, 0.0D, dz * f);
		}

		/** Le courant de l'eau ne l'emporte pas non plus. */
		@Override
		public boolean isPushedByWater() {
			return false;
		}

		@Override
		public boolean onLivingFall(float distance, float multiplier) {
			return false;
		}

		@Override
		@Nullable
		protected SoundEvent getAmbientSound() {
			return null;
		}

		@Override
		public void playAmbientSound() {
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource ds) {
			return SoundEvents.BLOCK_WOOD_HIT;
		}

		@Override
		protected SoundEvent getDeathSound() {
			return SoundEvents.BLOCK_WOOD_BREAK;
		}

		@Override
		public void onDeath(DamageSource source) {
			super.onDeath(source);
		}

		static void placer(World world, BlockPos p, PlayerEntity joueur) {
			CharAVoile c = FennecsClan.charVoile.create(world);
			if (c == null)
				return;
			c.setLocationAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, joueur.rotationYaw, 0F);
			c.renderYawOffset = joueur.rotationYaw;
			c.apprivoiser(joueur);
			c.poserSelle(false);
			c.setVariante(0);
			world.addEntity(c);
		}
	}

	/** Le char des pirates : meme engin, herisse (faux aux roues, eperon, baliste). Voile noire, sang, rouille ou os sale. */
	public static class CharPirate extends CharAVoile {
		public CharPirate(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			setVariante(this.rand.nextInt(4));
			return r;
		}

		@Override
		protected String nomEspece() {
			return "char pirate";
		}

		/** Les faux des roues taillent ceux qu'il frole quand il file. */
		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || this.ticksExisted % 5 != 0 || !this.isBeingRidden())
				return;
			double dx = this.getPosX() - this.prevPosX, dz = this.getPosZ() - this.prevPosZ;
			if (dx * dx + dz * dz < 0.02)
				return;
			Entity pilote = this.getControllingPassenger();
			for (net.minecraft.entity.LivingEntity l : this.world.getEntitiesWithinAABB(net.minecraft.entity.LivingEntity.class, this.getBoundingBox().grow(0.8, 0, 0.8),
					l -> !this.isPassenger(l) && l != this && !(pilote instanceof FennecEntity && l instanceof FennecEntity)))
				l.attackEntityFrom(net.minecraft.util.DamageSource.causeMobDamage(this), 4F);
		}
	}
}
