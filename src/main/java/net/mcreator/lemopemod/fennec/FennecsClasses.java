package net.mcreator.lemopemod.fennec;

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
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.RangedAttackGoal;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.rat.RatTribuEntity;

import net.minecraft.nbt.ListNBT;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.DamageSource;
import net.minecraft.entity.ai.attributes.Attributes;

import net.mcreator.lemopemod.rat.MontureTribu;

import javax.annotation.Nullable;

import java.util.EnumSet;
import java.util.List;

/** Les metiers du clan des fennecs : eclaireur, pisteur, trappeur, marchand, chef de caravane. */
public class FennecsClasses {

	/** Corps a corps avec une portee reglable. */
	static class Frapper extends net.mcreator.lemopemod.outils.MeleeSur {
		private final double portee;

		Frapper(RatTribuEntity f, double vitesse, double portee) {
			super(f, vitesse, true);
			this.portee = portee;
		}

		@Override
		protected double getAttackReachSqr(LivingEntity cible) {
			return this.portee * this.portee + cible.getWidth();
		}
	}

	/** Tire un projectile (fleche, javelot, bolas) vers la cible. */
	static AbstractArrowEntity tirer(LivingEntity tireur, LivingEntity cible, double degats, float vitesse, float imprecision, @Nullable EffectInstance effet) {
		ArrowEntity a = new ArrowEntity(tireur.world, tireur);
		if (effet != null)
			a.addEffect(effet);
		a.setDamage(degats);
		a.pickupStatus = AbstractArrowEntity.PickupStatus.DISALLOWED;
		double dx = cible.getPosX() - tireur.getPosX();
		double dy = cible.getPosYHeight(0.33) - a.getPosY();
		double dz = cible.getPosZ() - tireur.getPosZ();
		double d = MathHelper.sqrt(dx * dx + dz * dz);
		a.shoot(dx, dy + d * 0.2, dz, vitesse, imprecision);
		tireur.world.addEntity(a);
		return a;
	}

	// ================================================================== eclaireur : arc en corne, voit tres loin, donne l'alerte
	public static class Eclaireur extends FennecEntity implements IRangedAttackMob {
		public Eclaireur(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			if (apparitionVivante(reason) && !this.isPassenger() && this.rand.nextFloat() < 0.45F)
				monter(world, difficulty, FennecsClan.gerboise, false);
			return r;
		}

		private int prochainRapport;

		/**
		 * Veille : il observe tout dans un grand rayon. Monstre ou ver des sables = alerte et renforts ; proie = il appelle
		 * les trappeurs ; voyageur charge de richesses = il le marque et previent les embusqueurs.
		 */
		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || !sauvage() || estCache() || this.ticksExisted % 40 != 7)
				return;
			ServerWorld sw = (ServerWorld) this.world;
			// 1. le ver des sables : tout le clan
			for (VerDesSables v : this.world.getEntitiesWithinAABB(VerDesSables.class, this.getBoundingBox().grow(40, 16, 40))) {
				if (v.getEtat() != VerDesSables.ENFOUI || v.getDistanceSq(this) < 16 * 16) {
					signal(sw);
					v.addPotionEffect(new EffectInstance(Effects.GLOWING, 120, 0));
					FennecEntity.susAuVer(v, 48);
					return;
				}
			}
			// 2. un monstre qui rode : renforts
			List<LivingEntity> menaces = this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(28, 8, 28),
					e -> e instanceof IMob && e.isAlive() && !(e instanceof net.mcreator.lemopemod.rat.RatTribuEntity) && !(e instanceof VerDesSables));
			if (!menaces.isEmpty()) {
				LivingEntity m = menaces.get(0);
				m.addPotionEffect(new EffectInstance(Effects.GLOWING, 100, 0));
				boolean appel = false;
				for (FennecEntity f : this.world.getEntitiesWithinAABB(FennecEntity.class, this.getBoundingBox().grow(32, 8, 32),
						f -> f.sauvage() && f.getAttackTarget() == null && !(f instanceof Marchand)))
					if (f.getDistanceSq(m) < 40 * 40) {
						f.rejoindreLeCombat(m);
						appel = true;
					}
				if (appel)
					signal(sw);
				return;
			}
			// 3. une proie : il appelle les chasseurs
			if (this.rand.nextInt(3) == 0)
				for (Entity e : this.world.getEntitiesWithinAABB(MontureTribu.class, this.getBoundingBox().grow(40, 10, 40), FennecEntity::proie)) {
					if (Pisteur.montrerLaPiste(this, (LivingEntity) e))
						signal(sw);
					break;
				}
			// 4. un voyageur charge de richesses : il le marque et le signale
			PlayerEntity p = this.world.getClosestPlayer(this, 40);
			if (p != null && !p.isCreative() && !p.isSpectator() && porteRichesses(p) && this.ticksExisted > this.prochainRapport) {
				this.prochainRapport = this.ticksExisted + 600;
				p.addPotionEffect(new EffectInstance(Effects.GLOWING, 120, 0));
				p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Un éclaireur fennec t'observe depuis la crête… " + TextFormatting.GRAY
						+ "(tes richesses attirent le clan)"), true);
				signal(sw);
			}
		}

		/** Glapissement et eclat de lumiere de la longue-vue. */
		private void signal(ServerWorld sw) {
			this.world.setEntityState(this, ANIM_SORT);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_FOX_SCREECH, SoundCategory.HOSTILE, 1.8F, 1.3F);
			sw.spawnParticle(ParticleTypes.END_ROD, this.getPosX(), this.getPosY() + 2.0, this.getPosZ(), 8, 0.2, 0.4, 0.2, 0.05);
		}

		@Override
		protected boolean embusqueur() {
			return true;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 34, 20F));
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			this.world.setEntityState(this, ANIM_SORT);
			tirer(this, cible, 3.0, 1.7F, 6.0F, null);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_SKELETON_SHOOT, SoundCategory.HOSTILE, 1F, 1.2F);
		}

		/** Quand il repere une cible, il glapit et tout le clan autour accourt. */
		@Override
		public void setAttackTarget(@Nullable LivingEntity cible) {
			boolean nouveau = cible != null && cible != this.getAttackTarget();
			super.setAttackTarget(cible);
			if (nouveau && !this.world.isRemote && sauvage()) {
				this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_FOX_SCREECH, SoundCategory.HOSTILE, 1.6F, 1.0F);
				appelerLaTribu(cible);
			}
		}
	}

	// ================================================================== pisteur : masque d'os, javelots, bolas, voleur
	public static class Pisteur extends FennecEntity {
		private int bolas;

		public Pisteur(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected boolean embusqueur() {
			return true;
		}

		@Override
		protected boolean voleur() {
			return true;
		}

		@Override
		protected String animAttaque() {
			return "attack_dague";
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.35, 1.8));
		}

		/**
		 * Montre la piste d'une proie : elle est marquee (elle brille) et les trappeurs libres autour partent la chasser.
		 * Rend vrai si au moins un trappeur a ete envoye.
		 */
		static boolean montrerLaPiste(FennecEntity guide, LivingEntity proie) {
			boolean envoye = false;
			for (Trappeur t : guide.world.getEntitiesWithinAABB(Trappeur.class, guide.getBoundingBox().grow(40, 10, 40), t -> t.sauvage() && t.libre())) {
				t.chasser(proie);
				envoye = true;
				break;
			}
			if (envoye) {
				proie.addPotionEffect(new EffectInstance(Effects.GLOWING, 300, 0));
				((ServerWorld) guide.world).spawnParticle(ParticleTypes.CRIT, proie.getPosX(), proie.getPosY() + proie.getHeight() + 0.3, proie.getPosZ(), 12,
						0.3, 0.3, 0.3, 0.1);
				guide.getLookController().setLookPositionWithEntity(proie, 30F, 30F);
			}
			return envoye;
		}

		/** A mi-distance, il lance ses bolas : la cible est ralentie, puis il fond sur elle. Au calme, il flaire les proies. */
		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote)
				return;
			if (sauvage() && !estCache() && this.getAttackTarget() == null && this.ticksExisted % 120 == 33)
				for (Entity e : this.world.getEntitiesWithinAABB(MontureTribu.class, this.getBoundingBox().grow(32, 8, 32), FennecEntity::proie)) {
					if (montrerLaPiste(this, (LivingEntity) e)) {
						this.world.setEntityState(this, ANIM_SORT);
						this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_FOX_SNIFF, SoundCategory.HOSTILE, 1.5F, 1.0F);
					}
					break;
				}
			LivingEntity c = this.getAttackTarget();
			if (this.bolas > 0)
				this.bolas--;
			if (c == null || this.bolas > 0 || !this.canEntityBeSeen(c))
				return;
			double d = this.getDistanceSq(c);
			if (d > 25 && d < 196) {
				this.bolas = 100;
				this.world.setEntityState(this, ANIM_SORT);
				tirer(this, c, 2.0, 1.4F, 4.0F, new EffectInstance(Effects.SLOWNESS, 70, 2));
				this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_SNOWBALL_THROW, SoundCategory.HOSTILE, 1F, 0.6F);
			}
		}
	}

	// ================================================================== trappeur : filet leste, couteau a depecer
	public static class Trappeur extends FennecEntity {
		private int filet = 40;

		public Trappeur(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected String animAttaque() {
			return "attack_dague";
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.25, 1.7));
		}

		/** Il jette son filet : la proie est immobilisee quelques secondes. */
		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote)
				return;
			vieDeTrappeur();
			if (this.filet > 0)
				this.filet--;
			LivingEntity c = this.getAttackTarget();
			if (c == null || this.filet > 0 || !this.canEntityBeSeen(c) || this.getDistanceSq(c) > 100 || this.getDistanceSq(c) < 4)
				return;
			this.filet = 160;
			this.world.setEntityState(this, ANIM_SORT);
			ServerWorld sw = (ServerWorld) this.world;
			Vector3d a = this.getPositionVec().add(0, 1.2, 0), b = c.getPositionVec().add(0, c.getHeight() * 0.6, 0);
			for (double k = 0; k <= 1.0; k += 0.1) {
				Vector3d p = a.add(b.subtract(a).scale(k));
				sw.spawnParticle(ParticleTypes.CRIT, p.x, p.y + Math.sin(k * Math.PI) * 0.8, p.z, 1, 0, 0, 0, 0);
			}
			c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60, 6));
			c.addPotionEffect(new EffectInstance(Effects.MINING_FATIGUE, 60, 1));
			sw.spawnParticle(ParticleTypes.ITEM_SNOWBALL, c.getPosX(), c.getPosY() + 1, c.getPosZ(), 20, 0.5, 0.6, 0.5, 0.05);
			this.world.playSound(null, c.getPosition(), SoundEvents.BLOCK_WOOL_PLACE, SoundCategory.HOSTILE, 1.3F, 0.7F);
			if (c instanceof PlayerEntity)
				((PlayerEntity) c).sendStatusMessage(new StringTextComponent(TextFormatting.YELLOW + "Tu es pris dans un filet !"), true);
		}

		// ------------------------------------------------------------------ chasse et capture des betes du desert
		@Nullable
		private LivingEntity proie;
		@Nullable
		private CompoundNBT prise;
		private String nomPrise = "";
		private int livraison;

		boolean libre() {
			return this.proie == null && this.prise == null && this.getAttackTarget() == null && !estCache();
		}

		void chasser(LivingEntity p) {
			this.proie = p;
			this.setAttackTarget(p);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_FOX_AGGRO, SoundCategory.HOSTILE, 1.2F, 1.2F);
		}

		/** Contre sa proie il frappe pour affaiblir, jamais pour tuer ; au tiers de sa vie, il la met en cage. */
		@Override
		public boolean attackEntityAsMob(Entity cible) {
			if (cible != this.proie || !(cible instanceof LivingEntity))
				return super.attackEntityAsMob(cible);
			LivingEntity l = (LivingEntity) cible;
			float d = Math.min((float) this.getAttributeValue(Attributes.ATTACK_DAMAGE), l.getHealth() - 1F);
			if (d > 0)
				l.attackEntityFrom(DamageSource.causeMobDamage(this), d);
			if (l.getHealth() <= l.getMaxHealth() / 3F)
				capturer(l);
			return true;
		}

		private void capturer(LivingEntity l) {
			CompoundNBT d = new CompoundNBT();
			if (!l.writeUnlessRemoved(d))
				return;
			d.remove("UUID");
			this.prise = d;
			this.nomPrise = l.getDisplayName().getString();
			this.livraison = 0;
			ServerWorld sw = (ServerWorld) this.world;
			sw.spawnParticle(ParticleTypes.CLOUD, l.getPosX(), l.getPosY() + l.getHeight() / 2, l.getPosZ(), 24, 0.5, 0.4, 0.5, 0.02);
			this.world.playSound(null, l.getPosition(), SoundEvents.BLOCK_CHAIN_PLACE, SoundCategory.HOSTILE, 1.2F, 0.8F);
			this.world.setEntityState(this, ANIM_SORT);
			l.remove();
			this.proie = null;
			this.setAttackTarget(null);
			for (PlayerEntity p : this.world.getEntitiesWithinAABB(PlayerEntity.class, this.getBoundingBox().grow(24, 8, 24)))
				p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Un trappeur fennec a capturé vivant : " + TextFormatting.WHITE + this.nomPrise
						+ TextFormatting.GRAY + " (il l'apporte au marchand)"), true);
		}

		/** Livre sa prise au marchand : une monture de plus pour le clan, ou (les lezards) une bete a revendre. */
		private void livrer(@Nullable Marchand m) {
			CompoundNBT d = this.prise;
			this.prise = null;
			if (m != null && m.stocker(d, this.nomPrise)) {
				m.getLookController().setLookPositionWithEntity(this, 30F, 30F);
				return;
			}
			Entity e = EntityType.loadEntityAndExecute(d, this.world, en -> {
				Vector3d o = m != null ? m.getPositionVec() : this.getPositionVec();
				en.setLocationAndAngles(o.x + this.rand.nextInt(5) - 2, o.y, o.z + this.rand.nextInt(5) - 2, en.rotationYaw, 0F);
				return en;
			});
			if (e instanceof MontureTribu && this.world.addEntity(e)) {
				MontureTribu b = (MontureTribu) e;
				b.setHealth(b.getMaxHealth());
				b.poserSelle(b instanceof DesertBetes.ScarabeeBat);
				b.enablePersistence();
				((ServerWorld) this.world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, b.getPosX(), b.getPosY() + 1.2, b.getPosZ(), 10, 0.6, 0.5, 0.6, 0);
				this.world.playSound(null, b.getPosition(), SoundEvents.ENTITY_HORSE_SADDLE, SoundCategory.NEUTRAL, 1F, 1F);
			}
		}

		@Override
		public boolean canDespawn(double distance) {
			return this.prise == null && super.canDespawn(distance);
		}

		@Override
		public void writeAdditional(CompoundNBT nbt) {
			super.writeAdditional(nbt);
			if (this.prise != null) {
				nbt.put("Prise", this.prise);
				nbt.putString("NomPrise", this.nomPrise);
			}
		}

		@Override
		public void readAdditional(CompoundNBT nbt) {
			super.readAdditional(nbt);
			if (nbt.contains("Prise")) {
				this.prise = nbt.getCompound("Prise");
				this.nomPrise = nbt.getString("NomPrise");
			}
		}

		/** La chasse : il cherche lui-meme une proie de temps en temps, la traque, puis rapporte sa prise au marchand. */
		private void vieDeTrappeur() {
			if (!sauvage() || estCache())
				return;
			if (this.proie != null && (!FennecEntity.proie(this.proie) || this.getDistanceSq(this.proie) > 48 * 48)) {
				if (this.getAttackTarget() == this.proie)
					this.setAttackTarget(null);
				this.proie = null;
			}
			if (this.proie != null && this.getAttackTarget() == null)
				this.setAttackTarget(this.proie);
			if (this.prise != null && this.getAttackTarget() == null) {
				this.livraison++;
				if (this.ticksExisted % 20 == 0) {
					Marchand m = null;
					for (Marchand x : this.world.getEntitiesWithinAABB(Marchand.class, this.getBoundingBox().grow(64, 16, 64), x -> x.sauvage()))
						if (m == null || x.getDistanceSq(this) < m.getDistanceSq(this))
							m = x;
					if (m == null || this.livraison > 1200)
						livrer(m);
					else if (this.getDistanceSq(m) < 3.5 * 3.5)
						livrer(m);
					else
						this.getNavigator().tryMoveToEntityLiving(m, 1.1);
				}
				return;
			}
			if (libre() && this.ticksExisted % 100 == 50 && this.rand.nextInt(3) == 0)
				for (Entity e : this.world.getEntitiesWithinAABB(MontureTribu.class, this.getBoundingBox().grow(20, 6, 20), FennecEntity::proie)) {
					chasser((LivingEntity) e);
					break;
				}
		}

		/** Une chance de laisser sa cage de capture (et la bete qu'il portait). */
		@Override
		protected void dropSpecialItems(net.minecraft.util.DamageSource source, int looting, boolean recentlyHit) {
			super.dropSpecialItems(source, looting, recentlyHit);
			if (this.prise != null) {
				ItemStack c = new ItemStack(FennecsClan.cagePleine);
				CompoundNBT b = c.getOrCreateChildTag("Bete");
				b.put("Entite", this.prise);
				b.putString("Nom", this.nomPrise);
				b.putFloat("VieMax", 30F);
				this.entityDropItem(c);
				this.prise = null;
			} else if (recentlyHit && this.rand.nextInt(4) <= looting)
				this.entityDropItem(new ItemStack(FennecsClan.cage));
		}
	}

	// ================================================================== marchand : achete les monstres captures, vend cages et oeufs
	public static class Marchand extends FennecEntity {
		public static final int PRIX_CAGE = 3, PRIX_OEUF = 24;

		public Marchand(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			if (apparitionVivante(reason) && reason != SpawnReason.MOB_SUMMONED && this.rand.nextFloat() < 0.75F)
				caravane(world, difficulty);
			else if (apparitionVivante(reason) && this.rand.nextFloat() < 0.5F)
				monter(world, difficulty, FennecsClan.scarabee, true);
			return r;
		}

		/**
		 * La caravane : le marchand sur son scarabee charge (tente), un scarabee de bat qui suit, un pisteur a pied
		 * et un eclaireur (souvent sur sa gerboise). Elle voyage de dune en dune.
		 */
		private void caravane(IServerWorld world, DifficultyInstance difficulty) {
			ServerWorld sw = world.getWorld();
			monter(world, difficulty, FennecsClan.scarabee, true);
			rejoindreCaravane();
			this.enablePersistence();
			DesertBetes.ScarabeeBat bat = FennecsClan.scarabee.create(sw);
			if (bat != null) {
				bat.setLocationAndAngles(this.getPosX() + 3, this.getPosY(), this.getPosZ() + 2, this.rotationYaw, 0F);
				bat.onInitialSpawn(world, difficulty, SpawnReason.MOB_SUMMONED, null, null);
				bat.poserSelle(true);
				world.addEntity(bat);
			}
			EntityType<?>[] escorte = {FennecsClan.pisteur, FennecsClan.eclaireur};
			for (EntityType<?> t : escorte) {
				Entity g = t.create(sw);
				if (!(g instanceof FennecEntity))
					continue;
				g.setLocationAndAngles(this.getPosX() + this.rand.nextInt(5) - 2, this.getPosY(), this.getPosZ() + this.rand.nextInt(5) - 2,
						this.rand.nextFloat() * 360F, 0F);
				((FennecEntity) g).onInitialSpawn(world, difficulty, SpawnReason.MOB_SUMMONED, null, null);
				((FennecEntity) g).rejoindreCaravane();
				world.addEntity(g);
			}
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.1, 1.6));
			this.goalSelector.addGoal(5, new Voyager());
		}

		/** La caravane voyage : etape de 30 a 50 blocs, au pas, puis une halte. */
		class Voyager extends Goal {
			private int halte = 200;

			Voyager() {
				this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE));
			}

			@Override
			public boolean shouldExecute() {
				if (!membreCaravane() || !sauvage() || getAttackTarget() != null || estCache())
					return false;
				if (--this.halte > 0)
					return false;
				Vector3d v = RandomPositionGenerator.findRandomTarget(Marchand.this, 40, 6);
				if (v == null)
					return false;
				getNavigator().tryMoveToXYZ(v.x, v.y, v.z, 0.9);
				return true;
			}

			@Override
			public boolean shouldContinueExecuting() {
				return !getNavigator().noPath() && getAttackTarget() == null;
			}

			@Override
			public void resetTask() {
				this.halte = 300 + rand.nextInt(600);
			}
		}

		// ------------------------------------------------------------------ l'enclos : les betes capturees a revendre
		private final ListNBT stock = new ListNBT();

		/** Le trappeur lui confie une bete : les lezards (et le surplus) vont a l'enclos pour etre revendus. */
		boolean stocker(CompoundNBT bete, String nom) {
			int auClan = this.world.getEntitiesWithinAABB(MontureTribu.class, this.getBoundingBox().grow(24, 8, 24), FennecEntity::beteDuClan).size();
			boolean lezard = "lemopemodv2:lezard_collerette".equals(bete.getString("id"));
			if (!lezard && auClan < 3)
				return false;
			if (this.stock.size() >= 6)
				this.stock.remove(0);
			CompoundNBT e = new CompoundNBT();
			e.put("Entite", bete);
			e.putString("Nom", nom);
			this.stock.add(e);
			((ServerWorld) this.world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, this.getPosX(), this.getPosY() + 2, this.getPosZ(), 8, 0.4, 0.3, 0.4, 0);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.NEUTRAL, 1F, 1.5F);
			return true;
		}

		@Override
		public void writeAdditional(CompoundNBT nbt) {
			super.writeAdditional(nbt);
			nbt.put("Stock", this.stock);
		}

		@Override
		public void readAdditional(CompoundNBT nbt) {
			super.readAdditional(nbt);
			this.stock.clear();
			this.stock.addAll(nbt.getList("Stock", 10));
		}

		/** Pas a pied : il garde son scarabee de caravane. */
		@Override
		protected boolean prendMonture() {
			return membreCaravane();
		}

		@Override
		public boolean canDespawn(double distance) {
			return false;
		}

		private void dire(PlayerEntity p, String s) {
			p.sendStatusMessage(new StringTextComponent(s), false);
		}

		@Override
		public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
			if (!sauvage() || this.getAttackTarget() == joueur)
				return super.func_230254_b_(joueur, main);
			ItemStack s = joueur.getHeldItem(main);
			if (this.world.isRemote)
				return ActionResultType.SUCCESS;
			// 1. il achete une bete capturee
			if (s.getItem() == FennecsClan.cagePleine) {
				int prix = CageDeCapture.valeur(s);
				s.shrink(1);
				joueur.inventory.placeItemBackInInventory(this.world, new ItemStack(Items.EMERALD, prix));
				joueur.inventory.placeItemBackInInventory(this.world, new ItemStack(FennecsClan.cage));
				dire(joueur, TextFormatting.GOLD + "Le marchand : " + TextFormatting.WHITE + "« Belle prise ! " + prix + " émeraudes, et je te rends la cage. »");
				this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.NEUTRAL, 1F, 1.5F);
				return ActionResultType.CONSUME;
			}
			// 2. il vend : cage (clic droit), oeuf de scorpion (accroupi)
			if (s.getItem() == Items.EMERALD) {
				if (joueur.isSecondaryUseActive() && !this.stock.isEmpty()) {
					CompoundNBT e = this.stock.getCompound(0);
					ItemStack cage = new ItemStack(FennecsClan.cagePleine);
					CompoundNBT b = cage.getOrCreateChildTag("Bete");
					b.put("Entite", e.getCompound("Entite"));
					b.putString("Nom", e.getString("Nom"));
					b.putFloat("VieMax", 30F);
					int prix = CageDeCapture.valeur(cage) + 4;
					if (s.getCount() < prix) {
						dire(joueur, TextFormatting.GOLD + "Le marchand : " + TextFormatting.WHITE + "« Ce " + e.getString("Nom") + " vivant ? " + prix
								+ " émeraudes, pas une de moins. »");
						return ActionResultType.CONSUME;
					}
					s.shrink(prix);
					this.stock.remove(0);
					joueur.inventory.placeItemBackInInventory(this.world, cage);
					dire(joueur, TextFormatting.GOLD + "Le marchand : " + TextFormatting.WHITE + "« Il est à toi. Il a été pris par nos trappeurs ce matin. »");
					this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.NEUTRAL, 1F, 1.5F);
					return ActionResultType.CONSUME;
				}
				int prix = joueur.isSecondaryUseActive() ? PRIX_OEUF : PRIX_CAGE;
				if (s.getCount() < prix) {
					dire(joueur, TextFormatting.GOLD + "Le marchand : " + TextFormatting.WHITE + "« Il m'en faut " + prix + ". »");
					return ActionResultType.CONSUME;
				}
				s.shrink(prix);
				ItemStack vendu = joueur.isSecondaryUseActive() ? new ItemStack(this.rand.nextBoolean() ? FennecsClan.oeufOs : FennecsClan.oeufBraise)
						: new ItemStack(FennecsClan.cage);
				joueur.inventory.placeItemBackInInventory(this.world, vendu);
				dire(joueur, TextFormatting.GOLD + "Le marchand : " + TextFormatting.WHITE + "« Marché conclu. »");
				this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.NEUTRAL, 1F, 1.5F);
				return ActionResultType.CONSUME;
			}
			String enclos = this.stock.isEmpty() ? "" : " Dans mon enclos : ";
			for (int i = 0; i < this.stock.size(); i++)
				enclos += (i > 0 ? ", " : "") + this.stock.getCompound(i).getString("Nom");
			dire(joueur, TextFormatting.GOLD + "Le marchand fennec : " + TextFormatting.WHITE + "« J'achète les bêtes vivantes en cage. Je vends des cages ("
					+ PRIX_CAGE + " émeraudes) et, accroupi, " + (this.stock.isEmpty() ? "des œufs de scorpion (" + PRIX_OEUF + " émeraudes)" : "les bêtes capturées par nos trappeurs") + ". »"
					+ TextFormatting.GRAY + enclos);
			return ActionResultType.CONSUME;
		}
	}

	// ================================================================== chef de caravane : glaive a braise, sur son scorpion, cri de ralliement
	public static class Chef extends FennecEntity {
		public Chef(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.experienceValue = 30;
		}

		@Override
		protected boolean embusqueur() {
			return true;
		}

		@Override
		protected String animAttaque() {
			return "attack_naginata";
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.2, 3.0));
		}

		@Override
		protected int marquesAuHasard() {
			return 0;
		}

		/** Le glaive a braise met le feu. */
		@Override
		public boolean attackEntityAsMob(Entity cible) {
			boolean ok = super.attackEntityAsMob(cible);
			if (ok)
				cible.setFire(4);
			return ok;
		}

		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			ServerWorld sw = world.getWorld();
			Scorpion s = FennecsClan.scorpion.create(sw);
			if (s != null) {
				s.setLocationAndAngles(this.getPosX(), this.getPosY(), this.getPosZ(), this.rotationYaw, 0F);
				s.onInitialSpawn(world, difficulty, SpawnReason.JOCKEY, null, null);
				s.poserSelle(false);
				world.addEntity(s);
				this.startRiding(s);
			}
			if (reason == SpawnReason.NATURAL || reason == SpawnReason.STRUCTURE) {
				EntityType<?>[] garde = {FennecsClan.eclaireur, FennecsClan.trappeur, FennecsClan.marchand};
				for (EntityType<?> t : garde) {
					Entity g = t.create(sw);
					if (!(g instanceof FennecEntity))
						continue;
					BlockPos p = this.getPosition().add(this.rand.nextInt(7) - 3, 0, this.rand.nextInt(7) - 3);
					g.setLocationAndAngles(p.getX() + 0.5, this.getPosY(), p.getZ() + 0.5, this.rand.nextFloat() * 360F, 0F);
					((FennecEntity) g).onInitialSpawn(world, difficulty, SpawnReason.MOB_SUMMONED, null, null);
					world.addEntity(g);
				}
			}
			return r;
		}

		/** Cri de ralliement : le clan autour devient plus fort et plus rapide. */
		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || this.getAttackTarget() == null || this.ticksExisted % 240 != 0)
				return;
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_FOX_SCREECH, SoundCategory.HOSTILE, 2F, 0.6F);
			((ServerWorld) this.world).spawnParticle(ParticleTypes.FLAME, this.getPosX(), this.getPosY() + 2.2, this.getPosZ(), 12, 0.4, 0.2, 0.4, 0.02);
			for (FennecEntity f : this.world.getEntitiesWithinAABB(FennecEntity.class, this.getBoundingBox().grow(16, 6, 16), f -> memeCamp(f))) {
				f.addPotionEffect(new EffectInstance(Effects.STRENGTH, 160, 0));
				f.addPotionEffect(new EffectInstance(Effects.SPEED, 160, 0));
				if (f.getAttackTarget() == null)
					f.setAttackTarget(this.getAttackTarget());
			}
		}

		@Override
		protected float getSoundPitch() {
			return 0.8F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.1F;
		}
	}

	// ================================================================== pirate des sables : chasse les voyageurs depuis son char a voile
	public static class Pirate extends FennecEntity {
		private int harpon = 30;

		public Pirate(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.experienceValue = 10;
		}

		/** Lui ne t'attend pas : il te prend en chasse a vue. */
		@Override
		protected boolean agressif() {
			return true;
		}

		@Override
		protected boolean voleur() {
			return true;
		}

		@Override
		protected boolean prendMonture() {
			return false;
		}

		@Override
		protected String animAttaque() {
			return "attack_dague";
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.3, 2.2));
		}

		/** Ils arrivent a deux sur leur char a voile charge de butin. */
		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			if (apparitionVivante(reason) && reason != SpawnReason.MOB_SUMMONED && this.rand.nextFloat() < 0.85F) {
				ServerWorld sw = world.getWorld();
				DesertBetes.CharPirate c = FennecsClan.charPirate.create(sw);
				if (c != null) {
					boolean baliste = this.rand.nextBoolean();
					c.setLocationAndAngles(this.getPosX(), this.getPosY(), this.getPosZ(), this.rotationYaw, 0F);
					c.onInitialSpawn(world, difficulty, SpawnReason.JOCKEY, null, null);
					c.poserSelle(baliste);
					world.addEntity(c);
					this.startRiding(c);
					Pirate p2 = baliste ? FennecsClan.pirate.create(sw) : null;
					if (p2 != null) {
						p2.setLocationAndAngles(this.getPosX(), this.getPosY(), this.getPosZ(), this.rotationYaw, 0F);
						p2.onInitialSpawn(world, difficulty, SpawnReason.MOB_SUMMONED, null, null);
						world.addEntity(p2);
						p2.startRiding(c);
					}
				}
			}
			return r;
		}

		/** Un ricanement aigu de fennec rendu fou par le desert. */
		void ricaner() {
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_FOX_SCREECH, SoundCategory.HOSTILE, 1.4F, 1.6F + this.rand.nextFloat() * 0.3F);
		}

		/** Il ricane tout seul, et parfois saute sur place en hurlant. */
		@Override
		public void playAmbientSound() {
			super.playAmbientSound();
			if (!this.world.isRemote && this.rand.nextInt(3) == 0) {
				ricaner();
				if (this.onGround && !this.isPassenger())
					this.setMotion(this.getMotion().add(0, 0.42, 0));
			}
		}

		@Override
		protected float getSoundPitch() {
			return 1.3F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.25F;
		}

		/** Sur le char, il lance son harpon : la proie est blessee et tiree vers le char. */
		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote)
				return;
			if (this.harpon > 0)
				this.harpon--;
			LivingEntity c = this.getAttackTarget();
			if (c == null || this.harpon > 0 || !this.isPassenger() || !this.canEntityBeSeen(c))
				return;
			double d = this.getDistanceSq(c);
			if (d > 9 && d < 22 * 22 && this.rand.nextInt(3) == 0) {
				// la folie du desert : il lance une jarre de braises en ricanant
				this.harpon = 60;
				this.world.setEntityState(this, ANIM_SORT);
				net.minecraft.entity.projectile.SmallFireballEntity bombe = new net.minecraft.entity.projectile.SmallFireballEntity(this.world, this,
						c.getPosX() - this.getPosX(), c.getPosYHeight(0.5) - this.getPosYHeight(0.8), c.getPosZ() - this.getPosZ());
				bombe.setPosition(this.getPosX(), this.getPosYHeight(0.8), this.getPosZ());
				this.world.addEntity(bombe);
				ricaner();
			} else if (d > 9 && d < 22 * 22) {
				this.harpon = 70;
				this.world.setEntityState(this, ANIM_SORT);
				tirer(this, c, 4.0, 1.8F, 3.0F, new EffectInstance(Effects.SLOWNESS, 50, 1));
				this.world.playSound(null, this.getPosition(), SoundEvents.ITEM_TRIDENT_THROW, SoundCategory.HOSTILE, 1F, 0.9F);
				if (d < 14 * 14 && this.rand.nextInt(2) == 0) {
					Vector3d tire = this.getPositionVec().subtract(c.getPositionVec()).normalize().scale(0.9);
					c.setMotion(c.getMotion().add(tire.x, 0.25, tire.z));
					c.velocityChanged = true;
					if (c instanceof PlayerEntity)
						((PlayerEntity) c).sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Un harpon de pirate t'accroche et te tire vers le char !"), true);
				}
			}
		}
	}
}
