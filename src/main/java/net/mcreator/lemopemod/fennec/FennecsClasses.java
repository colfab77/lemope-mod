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
		if (tireur instanceof FennecEntity && ((FennecEntity) tireur).sauvage())
			a.getPersistentData().putBoolean(ChasseFennecs.TIR_DU_CLAN, true);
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
		protected String animAttaque() {
			return "attack_dague";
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
					FennecEntity.susAuVer(v, 48);
					return;
				}
			}
			// 2. un monstre qui rode : renforts
			List<LivingEntity> menaces = this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(28, 8, 28),
					e -> e instanceof IMob && e.isAlive() && !(e instanceof net.mcreator.lemopemod.rat.RatTribuEntity) && !(e instanceof VerDesSables));
			if (!menaces.isEmpty()) {
				LivingEntity m = menaces.get(0);
				// une petite troupe : les 3 plus proches du monstre
				List<FennecEntity> libres = this.world.getEntitiesWithinAABB(FennecEntity.class, this.getBoundingBox().grow(32, 8, 32),
						f -> f.sauvage() && f.getAttackTarget() == null && !(f instanceof Marchand) && f.getDistanceSq(m) < 40 * 40);
				libres.sort((a, b) -> Double.compare(a.getDistanceSq(m), b.getDistanceSq(m)));
				boolean appel = false;
				for (int i = 0; i < Math.min(3, libres.size()); i++) {
					libres.get(i).rejoindreLeCombat(m);
					appel = true;
				}
				if (appel)
					signal(sw);
				return;
			}
			// 3. une proie : il appelle les chasseurs
			if (this.rand.nextInt(3) == 0)
				for (Entity e : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(40, 10, 40), FennecEntity::proie)) {
					if (Pisteur.montrerLaPiste(this, (LivingEntity) e))
						signal(sw);
					break;
				}
			// 4. un voyageur charge de richesses : il le signale, et une troupe vient l'encercler
			PlayerEntity p = this.world.getClosestPlayer(this, 40);
			if (p != null && !p.isCreative() && !p.isSpectator() && porteRichesses(p) && !enPaix(p) && this.ticksExisted > this.prochainRapport) {
				this.prochainRapport = this.ticksExisted + 1800;
				signal(sw);
				if (this.rand.nextInt(2) == 0)
					embuscade(p);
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
				for (Entity e : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(32, 8, 32), FennecEntity::proie)) {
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
			if (c == null || this.filet > 0 || !this.canEntityBeSeen(c) || this.getDistanceSq(c) > 100
					|| this.getDistanceSq(c) < 4 && c != this.proie)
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
			if (c == this.proie) {
				// la bete empetree ne peut plus mordre, et le trappeur relance son filet plus vite
				c.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 80, 3));
				this.filet = 70;
				c.extinguish(); // le filet mouille etouffe les braises
			}
			sw.spawnParticle(ParticleTypes.ITEM_SNOWBALL, c.getPosX(), c.getPosY() + 1, c.getPosZ(), 20, 0.5, 0.6, 0.5, 0.05);
			this.world.playSound(null, c.getPosition(), SoundEvents.BLOCK_WOOL_PLACE, SoundCategory.HOSTILE, 1.3F, 0.7F);
		}

		// ------------------------------------------------------------------ chasse et capture des betes du desert
		@Nullable
		private LivingEntity proie;
		@Nullable
		private CompoundNBT prise;
		private String nomPrise = "";
		/** La prise est une monture du desert (elle peut aller a un fennec a pied) ; sinon elle part toujours a l'enclos. */
		private boolean priseMonture = true;
		private int livraison;

		boolean libre() {
			return this.proie == null && this.prise == null && this.getAttackTarget() == null && !estCache();
		}

		/** Est-ce la bete qu'il est en train de chasser ? */
		public boolean chasse(Entity e) {
			return e != null && e == this.proie;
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
			this.swingArm(net.minecraft.util.Hand.MAIN_HAND);
			// des coups qui assomment sans tuer : jamais sous 1 point de vie
			float avant = l.getHealth();
			float d = Math.min((float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 2F, l.getHealth() - 1F);
			if (d > 0) {
				l.hurtResistantTime = 0;
				l.attackEntityFrom(DamageSource.causeMobDamage(this), d);
				// il connait leurs points faibles : meme une bete tres solide perd un huitieme de sa vie a chaque coup
				l.setHealth(Math.max(1F, Math.min(l.getHealth(), avant - l.getMaxHealth() / 8F)));
			}
			// prise dans le filet, la bete se rend bien plus tot
			boolean prise = l.isPotionActive(Effects.SLOWNESS);
			if (l.getHealth() <= l.getMaxHealth() * (prise ? 0.6F : 0.34F))
				capturer(l);
			return true;
		}

		private void capturer(LivingEntity l) {
			CompoundNBT d = new CompoundNBT();
			if (!l.writeUnlessRemoved(d))
				return;
			d.remove("UUID");
			this.prise = d;
			this.priseMonture = l instanceof MontureTribu;
			this.nomPrise = l.getDisplayName().getString();
			this.livraison = 0;
			ServerWorld sw = (ServerWorld) this.world;
			sw.spawnParticle(ParticleTypes.CLOUD, l.getPosX(), l.getPosY() + l.getHeight() / 2, l.getPosZ(), 24, 0.5, 0.4, 0.5, 0.02);
			this.world.playSound(null, l.getPosition(), SoundEvents.BLOCK_CHAIN_PLACE, SoundCategory.HOSTILE, 1.2F, 0.8F);
			this.world.setEntityState(this, ANIM_SORT);
			l.remove();
			this.proie = null;
			this.setAttackTarget(null);
		}

		/** Livre sa prise au marchand : une monture de plus pour le clan, ou (les lezards) une bete a revendre. */
		private void livrer(@Nullable Marchand m) {
			CompoundNBT d = this.prise;
			this.prise = null;
			if (m != null && (this.priseMonture ? m.stocker(d, this.nomPrise) : m.stockerToujours(d, this.nomPrise))) {
				m.getLookController().setLookPositionWithEntity(this, 30F, 30F);
				return;
			}
			Entity e = EntityType.loadEntityAndExecute(d, this.world, en -> {
				Vector3d o = m != null ? m.getPositionVec() : this.getPositionVec();
				en.setLocationAndAngles(o.x + this.rand.nextInt(5) - 2, o.y, o.z + this.rand.nextInt(5) - 2, en.rotationYaw, 0F);
				return en;
			});
			if (!(e instanceof MontureTribu)) {
				// pas de marchand pour l'acheter : il relache la bete
				if (e != null)
					this.world.addEntity(e);
				return;
			}
			if (this.world.addEntity(e)) {
				MontureTribu b = (MontureTribu) e;
				b.setHealth(b.getMaxHealth());
				b.poserSelle(b instanceof DesertBetes.ScarabeeBat);
				b.enablePersistence();
				((ServerWorld) this.world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, b.getPosX(), b.getPosY() + 1.2, b.getPosZ(), 10, 0.6, 0.5, 0.6, 0);
				// un fennec a pied du clan vient la prendre
				FennecEntity cavalier = null;
				for (FennecEntity f : this.world.getEntitiesWithinAABB(FennecEntity.class, b.getBoundingBox().grow(28, 8, 28),
						f -> f.sauvage() && !f.isPassenger() && f.monturePromise == null && f.prendMonture() && f.getAttackTarget() == null
								&& !(f instanceof Marchand) && !(f instanceof Pirate)))
					if (cavalier == null || f.getDistanceSq(b) < cavalier.getDistanceSq(b))
						cavalier = f;
				if (cavalier != null)
					cavalier.monturePromise = b;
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
				nbt.putBoolean("PriseMonture", this.priseMonture);
			}
		}

		@Override
		public void readAdditional(CompoundNBT nbt) {
			super.readAdditional(nbt);
			if (nbt.contains("Prise")) {
				this.prise = nbt.getCompound("Prise");
				this.nomPrise = nbt.getString("NomPrise");
				this.priseMonture = !nbt.contains("PriseMonture") || nbt.getBoolean("PriseMonture");
			}
		}

		/** La chasse : il cherche lui-meme une proie de temps en temps, la traque, puis rapporte sa prise au marchand. */
		private void vieDeTrappeur() {
			if (!sauvage() || estCache())
				return;
			// une bete s'en prend au clan : c'est l'affaire du trappeur, il la capture (ou la laisse, si sa cage est deja pleine)
			LivingEntity vise = this.getAttackTarget();
			if (vise != null && vise != this.proie && FennecEntity.proie(vise)) {
				if (this.prise != null)
					oublier(vise);
				else
					this.proie = vise;
			}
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
					if (m == null)
						sansMarchand();
					else if (this.livraison > 1200)
						livrer(m);
					else if (this.getDistanceSq(m) < 3.5 * 3.5)
						livrer(m);
					else
						this.getNavigator().tryMoveToEntityLiving(m, 1.1);
				}
				return;
			}
			if (libre() && this.ticksExisted % 60 == 30 && this.rand.nextInt(2) == 0) {
				LivingEntity cible = null;
				for (LivingEntity e : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(28, 8, 28), FennecEntity::proie))
					if (this.canEntityBeSeen(e) && (cible == null || e.getDistanceSq(this) < cible.getDistanceSq(this)))
						cible = e;
				if (cible != null)
					chasser(cible);
			}
		}

		/**
		 * Plus de marchand dans le clan : une monture va tout de suite a un fennec a pied ; pour une bete a vendre (lezard,
		 * yack, mouton...), un autre fennec devient marchand au bout de dix secondes. Seul au desert, il garde sa prise en cage.
		 */
		private void sansMarchand() {
			if (this.priseMonture && !FennecEntity.aVendre(this.prise))
				livrer(null);
			else if (this.livraison > 200) {
				FennecEntity f = Marchand.successeur(this);
				if (f != null)
					Marchand.nommer(f);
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
		protected String animAttaque() {
			return "attack_dague";
		}

		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			if (apparitionVivante(reason) && reason != SpawnReason.MOB_SUMMONED && this.rand.nextFloat() < 0.75F)
				caravane(world, difficulty);
			else if (apparitionVivante(reason) && this.rand.nextFloat() < 0.5F) {
				monter(world, difficulty, FennecsClan.scarabee, true);
				if (this.getRidingEntity() instanceof DesertBetes.ScarabeeBat)
					((DesertBetes.ScarabeeBat) this.getRidingEntity()).devenirMarchande();
			}
			return r;
		}

		/**
		 * La caravane : le marchand sur son scarabee charge (tente), un scarabee de bat qui suit, un pisteur a pied
		 * et un eclaireur (souvent sur sa gerboise). Elle voyage de dune en dune.
		 */
		private void caravane(IServerWorld world, DifficultyInstance difficulty) {
			ServerWorld sw = world.getWorld();
			monter(world, difficulty, FennecsClan.scarabee, true);
			if (this.getRidingEntity() instanceof DesertBetes.ScarabeeBat)
				((DesertBetes.ScarabeeBat) this.getRidingEntity()).devenirMarchande();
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

		/** Taille de l'enclos (betes a vendre). */
		static final int ENCLOS = 10;

		/** Fennecs a pied du clan autour qui attendent une monture. */
		private int pietons() {
			return this.world.getEntitiesWithinAABB(FennecEntity.class, this.getBoundingBox().grow(48, 10, 48),
					f -> f.sauvage() && !f.isPassenger() && f.prendMonture() && f.monturePromise == null && !(f instanceof Marchand)
							&& !(f instanceof Pirate)).size();
		}

		/**
		 * Le trappeur lui confie une bete : elle va a un fennec a pied qui en a besoin ; sinon (et toujours pour les
		 * lezards) elle part a l'enclos pour etre vendue. Le clan ne relache plus ses prises.
		 */
		boolean stocker(CompoundNBT bete, String nom) {
			if (!FennecEntity.aVendre(bete) && pietons() > 0)
				return false;
			mettreEnVente(bete, nom);
			return true;
		}

		/** Une bete qui n'est pas une monture du desert (cheval, mouton...) : toujours a vendre. */
		boolean stockerToujours(CompoundNBT bete, String nom) {
			mettreEnVente(bete, nom);
			return true;
		}

		// ------------------------------------------------------------------ la releve : le clan n'est jamais longtemps sans marchand
		/** Le fennec du clan le plus proche qui peut devenir marchand (un trappeur seulement s'il n'y a personne d'autre). */
		@Nullable
		static FennecEntity successeur(FennecEntity autour) {
			FennecEntity choix = null;
			for (FennecEntity f : autour.world.getEntitiesWithinAABB(FennecEntity.class, autour.getBoundingBox().grow(64, 16, 64),
					f -> f != autour && f.isAlive() && f.sauvage() && !(f instanceof Marchand) && !(f instanceof Chef) && !(f instanceof Pirate))) {
				boolean trappeur = f instanceof Trappeur;
				if (choix == null || (choix instanceof Trappeur) && !trappeur
						|| (choix instanceof Trappeur) == trappeur && f.getDistanceSq(autour) < choix.getDistanceSq(autour))
					choix = f;
			}
			return choix;
		}

		/** Ce fennec change de metier : il devient marchand (meme pelage, meme nom, meme butin, meme monture). */
		@Nullable
		static Marchand nommer(FennecEntity f) {
			ServerWorld sw = (ServerWorld) f.world;
			Marchand m = FennecsClan.marchand.create(sw);
			if (m == null)
				return null;
			CompoundNBT d = f.writeWithoutTypeId(new CompoundNBT());
			d.remove("UUID");
			d.remove("Passengers");
			d.remove("Attributes"); // il prend la force et la vie d'un marchand
			d.remove("Cache");
			m.read(d);
			// un trappeur promu met aussi en vente la bete qu'il portait
			CompoundNBT prise = f instanceof Trappeur ? ((Trappeur) f).prise : null;
			String nom = f instanceof Trappeur ? ((Trappeur) f).nomPrise : "";
			Entity monture = f.getRidingEntity();
			f.stopRiding();
			f.remove();
			if (!sw.addEntity(m))
				return null;
			if (monture != null && monture.isAlive())
				m.startRiding(monture, true);
			if (prise != null)
				m.mettreEnVente(prise, nom);
			sw.spawnParticle(ParticleTypes.POOF, m.getPosX(), m.getPosY() + 0.8, m.getPosZ(), 16, 0.3, 0.5, 0.3, 0.02);
			sw.playSound(null, m.getPosition(), SoundEvents.ENTITY_VILLAGER_CELEBRATE, SoundCategory.NEUTRAL, 1.2F, 1.5F);
			return m;
		}

		/**
		 * A sa mort, un autre marchand proche, ou a defaut un fennec du clan, reprend son enclos et ses prix. S'il n'y a plus
		 * personne (ou plus de place dans l'enclos), les betes restent au sol dans leurs cages, un jour entier.
		 */
		@Override
		public void onDeath(DamageSource source) {
			boolean premiere = !this.dead;
			super.onDeath(source);
			if (!premiere || !this.dead || this.world.isRemote || !sauvage() || source == DamageSource.OUT_OF_WORLD)
				return;
			Marchand heritier = null;
			for (Marchand x : this.world.getEntitiesWithinAABB(Marchand.class, this.getBoundingBox().grow(64, 16, 64),
					x -> x != this && x.isAlive() && x.sauvage()))
				if (heritier == null || x.getDistanceSq(this) < heritier.getDistanceSq(this))
					heritier = x;
			if (heritier == null) {
				FennecEntity f = successeur(this);
				heritier = f == null ? null : nommer(f);
				if (heritier != null) {
					heritier.cours.merge(this.cours);
					heritier.jour = this.jour;
					if (membreCaravane())
						heritier.rejoindreCaravane();
				}
			}
			for (int i = 0; i < this.stock.size(); i++) {
				CompoundNBT bete = this.stock.getCompound(i).copy();
				if (heritier != null && heritier.stock.size() < ENCLOS) {
					heritier.stock.add(bete);
					continue;
				}
				ItemStack c = new ItemStack(FennecsClan.cagePleine);
				c.getOrCreateChildTag("Bete").merge(bete);
				net.minecraft.entity.item.ItemEntity objet = this.entityDropItem(c);
				if (objet != null)
					objet.lifespan = 24000;
			}
			this.stock.clear();
		}

		private void mettreEnVente(CompoundNBT bete, String nom) {
			if (this.stock.size() >= ENCLOS)
				this.stock.remove(0);
			CompoundNBT e = new CompoundNBT();
			e.put("Entite", bete);
			e.putString("Nom", nom);
			this.stock.add(e);
			((ServerWorld) this.world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, this.getPosX(), this.getPosY() + 2, this.getPosZ(), 8, 0.4, 0.3, 0.4, 0);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.NEUTRAL, 1F, 1.5F);
		}

		/**
		 * Toutes les 15 s : les montures du clan sans cavalier en trop (plus que de fennecs a pied autour) sont
		 * ramenees a l'enclos et mises en vente, au lieu d'errer dans le desert.
		 */
		private void rangerLeSurplus() {
			if (!sauvage() || this.ticksExisted % 300 != 77 || this.getAttackTarget() != null)
				return;
			List<MontureTribu> libres = this.world.getEntitiesWithinAABB(MontureTribu.class, this.getBoundingBox().grow(48, 10, 48),
					m -> FennecEntity.beteDuClan(m) && m != this.getRidingEntity() && !(m instanceof DesertBetes.ScarabeeBat && ((DesertBetes.ScarabeeBat) m).aCoffre()));
			int surplus = libres.size() - pietons();
			libres.sort((x, y) -> Double.compare(y.getDistanceSq(this), x.getDistanceSq(this)));
			for (int i = 0; i < surplus && i < libres.size(); i++) {
				MontureTribu m = libres.get(i);
				CompoundNBT d = new CompoundNBT();
				if (!m.writeUnlessRemoved(d))
					continue;
				d.remove("UUID");
				((ServerWorld) this.world).spawnParticle(ParticleTypes.CLOUD, m.getPosX(), m.getPosY() + 1, m.getPosZ(), 12, 0.5, 0.4, 0.5, 0.02);
				mettreEnVente(d, m.getDisplayName().getString());
				m.remove();
			}
		}

		@Override
		public void livingTick() {
			super.livingTick();
			if (!this.world.isRemote)
				rangerLeSurplus();
		}

		@Override
		public void writeAdditional(CompoundNBT nbt) {
			super.writeAdditional(nbt);
			nbt.put("Stock", this.stock);
			nbt.put("Cours", this.cours);
		}

		@Override
		public void readAdditional(CompoundNBT nbt) {
			super.readAdditional(nbt);
			this.stock.clear();
			this.stock.addAll(nbt.getList("Stock", 10));
			this.cours.merge(nbt.getCompound("Cours"));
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

		/** Clic droit : sa fenetre de commerce (ou la rancon si sa troupe t'encercle). */
		@Override
		public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
			if (payerRancon(joueur, joueur.getHeldItem(main)))
				return ActionResultType.SUCCESS;
			if (!sauvage() || this.getAttackTarget() == joueur || this.estCache())
				return super.func_230254_b_(joueur, main);
			if (!this.world.isRemote && joueur instanceof net.minecraft.entity.player.ServerPlayerEntity) {
				this.getLookController().setLookPositionWithEntity(joueur, 30F, 30F);
				this.getNavigator().clearPath();
				MarchandCommerce.ouvrir((net.minecraft.entity.player.ServerPlayerEntity) joueur, this);
			}
			return ActionResultType.func_233537_a_(this.world.isRemote);
		}

		// ------------------------------------------------------------------ cours du jour (prix qui bougent)
		private final CompoundNBT cours = new CompoundNBT();
		private long jour = -1;
		private static final String[] ESPECES = {"lezard_collerette", "gerboise_course", "scarabee_bat", "scorpion_fennec"};

		CompoundNBT cours() {
			long j = this.world.getDayTime() / 24000L;
			if (j != this.jour) {
				// chaque jour, chaque cours bouge un peu (et revient doucement vers la normale)
				for (String e : ESPECES) {
					float c = MarchandCommerce.cours(this.cours, e);
					c = c * (0.85F + this.rand.nextFloat() * 0.3F);
					c += (1F - c) * 0.2F;
					this.cours.putFloat(e, Math.max(0.5F, Math.min(1.8F, c)));
				}
				this.jour = j;
			}
			return this.cours;
		}

		private void bouger(String espece, float d) {
			float c = MarchandCommerce.cours(cours(), espece) + d;
			this.cours.putFloat(espece, Math.max(0.5F, Math.min(1.8F, c)));
		}

		ListNBT stock() {
			return this.stock;
		}

		/** Il achete ta bete : elle rejoint son enclos, et l'espece vaut un peu moins. */
		void acheterAuJoueur(CompoundNBT bete, String espece) {
			if (this.stock.size() >= ENCLOS)
				this.stock.remove(0);
			this.stock.add(bete);
			bouger(espece, -0.08F);
		}

		/** Il te vend une bete de son enclos : l'espece vaut un peu plus. */
		void vendreAuJoueur(int i) {
			if (i < 0 || i >= this.stock.size())
				return;
			String e = MarchandCommerce.espece(this.stock.getCompound(i).getCompound("Entite").getString("id"));
			this.stock.remove(i);
			bouger(e, 0.1F);
		}

		/** Ce que la fenetre affiche : l'enclos, les cours, la reputation du joueur. */
		CompoundNBT donneesCommerce(PlayerEntity p) {
			CompoundNBT d = new CompoundNBT();
			d.put("Stock", this.stock.copy());
			d.put("Cours", cours().copy());
			d.putBoolean("Ami", reputation(p) >= AMI_DU_CLAN);
			d.putInt("Rep", reputation(p));
			d.putString("Titre", titre(p));
			return d;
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

		/** Le glaive a braise met le feu, sauf aux betes que le clan veut prendre vivantes. */
		@Override
		public boolean attackEntityAsMob(Entity cible) {
			boolean bete = proie(cible);
			boolean ok = super.attackEntityAsMob(cible);
			if (ok && !bete)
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
						c.getPosX() - this.getPosX(), c.getPosYHeight(0.5) - this.getPosYHeight(0.8), c.getPosZ() - this.getPosZ()) {
					/** Elle s'eteint dans le sable : pas de feu au sol ou le clan irait se bruler. */
					@Override
					protected void func_230299_a_(net.minecraft.util.math.BlockRayTraceResult sol) {
						if (!this.world.isRemote)
							this.remove();
					}
				};
				bombe.getPersistentData().putBoolean(ChasseFennecs.TIR_DU_CLAN, true);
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
				}
			}
		}
	}
}
