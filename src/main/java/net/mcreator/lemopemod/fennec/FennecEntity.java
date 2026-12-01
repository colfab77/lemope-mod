package net.mcreator.lemopemod.fennec;

import net.minecraft.world.World;
import net.minecraft.entity.SpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.BlockParticleData;

import net.mcreator.lemopemod.rat.MontureTribu;
import java.util.EnumSet;

import net.mcreator.lemopemod.rat.RatTribuEntity;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Base du clan des fennecs : nomades ruses du desert, entre les terres squelettes et les terres de feu.
 * <ul>
 * <li>Neutres : ils ne cherchent pas la bagarre... sauf si tu portes des richesses pres d'eux (embuscade).</li>
 * <li>Solidaires : frapper un fennec retourne tout le clan autour contre toi (pas les rats).</li>
 * <li>Voleurs : certains arrachent un objet de valeur et s'enfuient ; tue-les pour le recuperer.</li>
 * <li>Longue vue : ils reperent de loin (portee de suivi plus grande que les rats).</li>
 * </ul>
 * Reutilise toute la mecanique de la tribu des rats (variantes 4 pelages x 3 tissus, animations, familiers).
 */
public abstract class FennecEntity extends RatTribuEntity {
	/** Objet vole a un joueur (rendu a la mort). */
	private ItemStack butin = ItemStack.EMPTY;
	private int fuite;
	private int prochaineEmbuscade;
	/** Tapi dans le sable (seules les oreilles depassent) : synchronise, le rendu l'enfonce dans le sol. */
	private static final DataParameter<Boolean> CACHE = EntityDataManager.createKey(FennecEntity.class, DataSerializers.BOOLEAN);
	private int cacheFin;
	/** Membre d'une caravane : il suit le marchand qui la mene. */
	private boolean caravane;
	/** Le premier coup apres une embuscade arrache toujours un objet (voleurs). */
	private boolean volAssure;

	/** 6 pelages (sable, cendre, rouille, nuit, albinos, braise) x 3 tissus. */
	public static final int NB_VARIANTES_FENNEC = 18;

	@Override
	protected int nbVariantes() {
		return NB_VARIANTES_FENNEC;
	}

	/** Assis sur une selle (scorpion, gerboise, scarabee...) : le bassin du fennec est a 11 px du sol. */
	@Override
	public double getYOffset() {
		return this.getRidingEntity() instanceof net.mcreator.lemopemod.rat.MontureTribu ? -0.30D : super.getYOffset();
	}

	protected FennecEntity(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = 7;
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(CACHE, false);
	}

	public boolean estCache() {
		return this.dataManager.get(CACHE);
	}

	@Override
	protected boolean immobile() {
		return estCache();
	}

	public boolean membreCaravane() {
		return this.caravane;
	}

	public void rejoindreCaravane() {
		this.caravane = true;
	}

	/** Une raison d'apparition « vivante » (naturelle, structure, oeuf, commande, renfort) : pas une monture de jockey. */
	public static boolean apparitionVivante(SpawnReason r) {
		return r == SpawnReason.NATURAL || r == SpawnReason.STRUCTURE || r == SpawnReason.SPAWN_EGG || r == SpawnReason.COMMAND
				|| r == SpawnReason.MOB_SUMMONED || r == SpawnReason.CHUNK_GENERATION || r == SpawnReason.EVENT;
	}

	@Override
	public net.minecraft.entity.ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason,
			@Nullable net.minecraft.entity.ILivingEntityData data, @Nullable CompoundNBT tag) {
		net.minecraft.entity.ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
		// les embusqueurs nes dans le desert commencent souvent tapis dans le sable
		if (embusqueur() && (reason == SpawnReason.NATURAL || reason == SpawnReason.CHUNK_GENERATION) && this.rand.nextFloat() < 0.4F)
			this.cacheFin = -1;
		return r;
	}

	// ------------------------------------------------------------------ tapi dans le sable
	private boolean surLeSable() {
		BlockState b = this.world.getBlockState(this.getPosition().down());
		return b.getBlock() == Blocks.SAND || b.getBlock() == Blocks.RED_SAND || b.getBlock() == Blocks.SANDSTONE || b.getBlock() == Blocks.RED_SANDSTONE;
	}

	private void sable(int n) {
		BlockState b = this.world.getBlockState(this.getPosition().down());
		if (b.isAir())
			b = Blocks.SAND.getDefaultState();
		((ServerWorld) this.world).spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, b), this.getPosX(), this.getPosY() + 0.4, this.getPosZ(), n, 0.35,
				0.3, 0.35, 0.1);
	}

	public void seCacher(int duree) {
		this.dataManager.set(CACHE, true);
		this.cacheFin = this.ticksExisted + duree;
		this.getNavigator().clearPath();
		sable(18);
		this.playSound(SoundEvents.BLOCK_SAND_BREAK, 0.8F, 0.8F);
	}

	/** Il jaillit du sable (dans une gerbe de sable), sur sa proie ou simplement pour voir. */
	public void jaillir(@Nullable LivingEntity cible) {
		if (!estCache())
			return;
		this.dataManager.set(CACHE, false);
		this.cacheFin = 0;
		sable(40);
		this.setMotion(this.getMotion().add(0, 0.45, 0));
		this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_FOX_AGGRO, SoundCategory.HOSTILE, 1.3F, 1.0F);
		if (cible != null) {
			this.volAssure = voleur();
			this.rejoindreLeCombat(cible);
		}
	}

	/** Neutre : n'attaque pas de lui-meme (sauf embuscade, ou si on frappe le clan). */
	@Override
	protected boolean agressif() {
		return false;
	}

	/** Ce metier tend-il des embuscades aux voyageurs charges de richesses ? */
	protected boolean embusqueur() {
		return false;
	}

	/** Ce metier vole-t-il ? */
	protected boolean voleur() {
		return false;
	}

	/** Meme camp : deux fennecs sauvages (les rats ne sont pas de la famille). */
	@Override
	public boolean memeCamp(@Nullable Entity e) {
		if (e instanceof RatTribuEntity && !(e instanceof FennecEntity) && sauvage())
			return false;
		return super.memeCamp(e);
	}

	/** Celui qui a frappe le clan : chaque fennec appele s'en souvient un moment (il ne lache pas la cible). */
	@Nullable
	private LivingEntity ennemi;
	private int colere;

	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		if (agresseur instanceof PlayerEntity && (((PlayerEntity) agresseur).isCreative() || agresseur.isSpectator()))
			return;
		if (this.fuite == 0 && this.sauvage()) {
			this.ennemi = agresseur;
			this.colere = 400;
		}
		boolean alerte = false;
		for (FennecEntity f : this.world.getEntitiesWithinAABB(FennecEntity.class, this.getBoundingBox().grow(32, 10, 32))) {
			if (f == this || !f.sauvage() || f.memeCamp(agresseur))
				continue;
			LivingEntity t = f.getAttackTarget();
			if (t == agresseur || (t != null && t.isAlive() && t instanceof PlayerEntity))
				continue;
			f.rejoindreLeCombat(agresseur);
			alerte = true;
		}
		if (alerte)
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_FOX_SCREECH, net.minecraft.util.SoundCategory.HOSTILE, 1.6F, 1.1F);
	}

	/** Appele par un frere de clan : il fond sur l'agresseur et le garde en memoire 20 s. */
	public void rejoindreLeCombat(LivingEntity agresseur) {
		this.ennemi = agresseur;
		this.colere = 400;
		this.fuite = 0;
		this.setRevengeTarget(agresseur);
		this.setAttackTarget(agresseur);
		if (this.world instanceof ServerWorld)
			((ServerWorld) this.world).spawnParticle(ParticleTypes.ANGRY_VILLAGER, this.getPosX(), this.getPosY() + this.getHeight() + 0.3, this.getPosZ(), 2,
					0.2, 0.1, 0.2, 0);
	}

	/** Fait apparaitre une monture sellee sous ce fennec (eclaireur sur gerboise, marchand sur son scarabee de caravane). */
	protected void monter(IServerWorld world, DifficultyInstance difficulty, EntityType<? extends net.mcreator.lemopemod.rat.MontureTribu> type,
			boolean coffre) {
		net.mcreator.lemopemod.rat.MontureTribu b = type.create(world.getWorld());
		if (b == null)
			return;
		b.setLocationAndAngles(this.getPosX(), this.getPosY(), this.getPosZ(), this.rotationYaw, 0F);
		b.onInitialSpawn(world, difficulty, SpawnReason.JOCKEY, null, null);
		b.poserSelle(coffre);
		world.addEntity(b);
		this.startRiding(b);
	}


	// ------------------------------------------------------------------ vie du clan : betes en commun, caravanes, proies
	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(3, new PrendreUneMonture());
		this.goalSelector.addGoal(5, new SuivreLaCaravane());
	}

	/** Une bete sauvage du desert que le trappeur peut capturer (pas sellee : sellee, elle est deja au clan). */
	public static boolean proie(@Nullable Entity e) {
		if (!(e instanceof MontureTribu) || !e.isAlive() || e instanceof DesertBetes.CharAVoile)
			return false;
		MontureTribu m = (MontureTribu) e;
		return (m instanceof DesertBetes.Bete || m instanceof Scorpion) && m.sauvage() && !m.aSelle() && !m.isBeingRidden() && !m.isPassenger();
	}

	/** Une bete du clan (sellee, sauvage, libre) : n'importe quel fennec peut la prendre au besoin. Les lezards se vendent. */
	public static boolean beteDuClan(@Nullable Entity e) {
		if (!(e instanceof MontureTribu) || !e.isAlive() || e instanceof DesertBetes.CharAVoile || e instanceof DesertBetes.LezardCollerette)
			return false;
		MontureTribu m = (MontureTribu) e;
		return m.sauvage() && m.aSelle() && !m.isBeingRidden();
	}

	/** Ce metier prend volontiers une monture du clan. */
	protected boolean prendMonture() {
		return true;
	}

	/** Le marchand qui mene la caravane la plus proche. */
	@Nullable
	public static FennecsClasses.Marchand meneur(Entity autour, double r) {
		FennecsClasses.Marchand best = null;
		for (FennecsClasses.Marchand m : autour.world.getEntitiesWithinAABB(FennecsClasses.Marchand.class, autour.getBoundingBox().grow(r, 8, r),
				m -> m.sauvage() && m.membreCaravane() && m != autour))
			if (best == null || m.getDistanceSq(autour) < best.getDistanceSq(autour))
				best = m;
		return best;
	}

	/** Le fennec va chercher une bete sellee du clan et l'enfourche (poursuite lointaine, caravane qui s'eloigne, ou envie de balade). */
	class PrendreUneMonture extends Goal {
		private MontureTribu bete;
		private int duree;

		PrendreUneMonture() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		private boolean besoin() {
			LivingEntity t = getAttackTarget();
			if (t != null)
				return getDistanceSq(t) > 12 * 12;
			if (membreCaravane()) {
				FennecsClasses.Marchand m = meneur(FennecEntity.this, 32);
				return m != null && m.isPassenger() && getDistanceSq(m) > 10 * 10;
			}
			return rand.nextInt(60) == 0;
		}

		@Override
		public boolean shouldExecute() {
			if (!sauvage() || isPassenger() || estCache() || !prendMonture() || ticksExisted % 20 != 0 || !besoin())
				return false;
			this.bete = null;
			for (MontureTribu m : world.getEntitiesWithinAABB(MontureTribu.class, getBoundingBox().grow(16, 4, 16), FennecEntity::beteDuClan))
				if (this.bete == null || m.getDistanceSq(FennecEntity.this) < this.bete.getDistanceSq(FennecEntity.this))
					this.bete = m;
			return this.bete != null;
		}

		@Override
		public boolean shouldContinueExecuting() {
			return this.bete != null && beteDuClan(this.bete) && !isPassenger() && this.duree < 200;
		}

		@Override
		public void startExecuting() {
			this.duree = 0;
		}

		@Override
		public void tick() {
			this.duree++;
			if (getDistanceSq(this.bete) < 3.2 * 3.2) {
				startRiding(this.bete);
				this.bete.setAttackTarget(null);
				world.setEntityState(this.bete, ANIM_CRI);
				return;
			}
			if (this.duree % 10 == 1)
				getNavigator().tryMoveToEntityLiving(this.bete, 1.2);
		}
	}

	/** Les membres d'une caravane suivent le marchand qui la mene. */
	class SuivreLaCaravane extends Goal {
		private FennecsClasses.Marchand chef;

		SuivreLaCaravane() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean shouldExecute() {
			if (!membreCaravane() || !sauvage() || estCache() || getAttackTarget() != null || FennecEntity.this instanceof FennecsClasses.Marchand
					|| ticksExisted % 20 != 0)
				return false;
			this.chef = meneur(FennecEntity.this, 40);
			return this.chef != null && getDistanceSq(this.chef) > 7 * 7;
		}

		@Override
		public boolean shouldContinueExecuting() {
			return this.chef != null && this.chef.isAlive() && getAttackTarget() == null && getDistanceSq(this.chef) > 4 * 4;
		}

		@Override
		public void tick() {
			if (ticksExisted % 10 == 0)
				getNavigator().tryMoveToEntityLiving(this.chef, getDistanceSq(this.chef) > 16 * 16 ? 1.3 : 1.0);
		}
	}

	/** Le ver des sables : ennemi jure du clan. Tous les fennecs a portee s'y jettent ensemble, avec tout ce qu'ils ont. */
	public static void susAuVer(LivingEntity ver, double rayon) {
		boolean nouveau = false;
		for (FennecEntity f : ver.world.getEntitiesWithinAABB(FennecEntity.class, ver.getBoundingBox().grow(rayon, 16, rayon), f -> f.sauvage())) {
			if (f.getAttackTarget() == ver)
				continue;
			if (f.estCache())
				f.jaillir(null);
			f.rejoindreLeCombat(ver);
			f.colere = 900;
			nouveau = true;
		}
		if (nouveau) {
			ver.world.playSound(null, ver.getPosition(), SoundEvents.ENTITY_FOX_SCREECH, SoundCategory.HOSTILE, 3F, 0.7F);
			for (PlayerEntity p : ver.world.getEntitiesWithinAABB(PlayerEntity.class, ver.getBoundingBox().grow(48, 16, 48)))
				p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Le clan des fennecs se jette sur le ver des sables !"), true);
		}
	}

	// ------------------------------------------------------------------ richesses et embuscades
	public static boolean precieux(ItemStack s) {
		Item i = s.getItem();
		return i == Items.DIAMOND || i == Items.EMERALD || i == Items.GOLD_INGOT || i == Items.NETHERITE_INGOT || i == Items.GOLD_BLOCK
				|| i == Items.DIAMOND_BLOCK || i == Items.EMERALD_BLOCK || i == Items.ENCHANTED_GOLDEN_APPLE || i == Items.GOLDEN_APPLE
				|| i == FennecsClan.cagePleine || i == Items.IRON_INGOT || i == Items.LAPIS_LAZULI || i == Items.GOLD_NUGGET || i == Items.IRON_BLOCK;
	}

	public static boolean porteRichesses(PlayerEntity p) {
		int n = 0;
		for (ItemStack s : p.inventory.mainInventory)
			if (!s.isEmpty() && precieux(s))
				n += s.getCount();
		if (p.getHeldItemMainhand().isEnchanted())
			n += 4;
		return n >= 4;
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote)
			return;
		if (this.colere > 0) {
			this.colere--;
			LivingEntity e = this.ennemi;
			if (e == null || !e.isAlive() || e.getDistanceSq(this) > 72 * 72
					|| (e instanceof PlayerEntity && (((PlayerEntity) e).isCreative() || e.isSpectator()))) {
				this.colere = 0;
				this.ennemi = null;
			} else if (this.getAttackTarget() == null && this.fuite == 0)
				this.setAttackTarget(e);
		}
		if (this.fuite > 0) {
			this.fuite--;
			this.setAttackTarget(null);
			if (this.getNavigator().noPath() && this.ticksExisted % 10 == 0) {
				PlayerEntity p = this.world.getClosestPlayer(this, 24);
				Vector3d loin = p == null ? null : RandomPositionGenerator.findRandomTargetBlockAwayFrom(this, 20, 7, p.getPositionVec());
				if (loin != null)
					this.getNavigator().tryMoveToXYZ(loin.x, loin.y, loin.z, 1.5);
			}
			if (this.ticksExisted % 6 == 0)
				((ServerWorld) this.world).spawnParticle(ParticleTypes.POOF, this.getPosX(), this.getPosY() + 0.2, this.getPosZ(), 1, 0.2, 0.05, 0.2, 0);
		}
		// tapi dans le sable : immobile, il guette
		if (estCache()) {
			this.getNavigator().clearPath();
			this.setMotion(0, Math.min(0, this.getMotion().y), 0);
			if (!sauvage() || this.isPassenger() || this.getAttackTarget() != null || (this.cacheFin > 0 && this.ticksExisted > this.cacheFin)) {
				jaillir(null);
			} else if (this.ticksExisted % 10 == 0) {
				if (this.rand.nextInt(6) == 0)
					sable(2);
				PlayerEntity p = this.world.getClosestPlayer(this, 18);
				if (p != null && !p.isCreative() && !p.isSpectator()) {
					if (porteRichesses(p) && this.getDistanceSq(p) < 16 * 16)
						embuscade(p);
					else if (this.getDistanceSq(p) < 3.5 * 3.5) {
						jaillir(null);
						this.getLookController().setLookPositionWithEntity(p, 30F, 30F);
						p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Un fennec jaillit du sable sous tes pieds et te jauge du regard…"), true);
					}
				}
			}
			return;
		}
		if (this.cacheFin == -1 && this.ticksExisted > 2) {
			this.cacheFin = 0;
			if (!this.isPassenger() && sauvage())
				seCacher(1200 + this.rand.nextInt(2400));
			return;
		}
		// un embusqueur au repos sur le sable s'y enfouit de temps en temps
		if (sauvage() && embusqueur() && !this.isPassenger() && this.getAttackTarget() == null && this.fuite == 0 && !this.caravane
				&& this.ticksExisted % 20 == 0 && this.rand.nextInt(25) == 0 && surLeSable() && this.world.getClosestPlayer(this, 14) == null)
			seCacher(1200 + this.rand.nextInt(2400));
		// embuscade a decouvert : un voyageur charge de richesses passe trop pres
		if (sauvage() && embusqueur() && this.getAttackTarget() == null && this.fuite == 0 && this.ticksExisted % 40 == 0
				&& this.ticksExisted > this.prochaineEmbuscade) {
			PlayerEntity p = this.world.getClosestPlayer(this, 18);
			if (p != null && !p.isCreative() && !p.isSpectator() && porteRichesses(p) && this.canEntityBeSeen(p) && this.rand.nextInt(2) == 0)
				embuscade(p);
		}
	}

	/** Embuscade : tous les fennecs tapis autour jaillissent du sable en meme temps et fondent sur le voyageur. */
	public void embuscade(PlayerEntity p) {
		this.prochaineEmbuscade = this.ticksExisted + 1200;
		p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Des oreilles pointues jaillissent des dunes… " + TextFormatting.RED
				+ "Embuscade des fennecs !"), true);
		this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_FOX_SCREECH, SoundCategory.HOSTILE, 2.0F, 0.8F);
		for (FennecEntity f : this.world.getEntitiesWithinAABB(FennecEntity.class, this.getBoundingBox().grow(24, 8, 24), f -> f.sauvage())) {
			f.prochaineEmbuscade = f.ticksExisted + 1200;
			if (f.estCache())
				f.jaillir(p);
			else if (f.embusqueur())
				f.rejoindreLeCombat(p);
		}
		jaillir(p);
		this.volAssure = voleur();
		this.rejoindreLeCombat(p);
	}

	/** Le voleur arrache une poignee d'objets de valeur a sa victime et file. */
	protected boolean voler(PlayerEntity p) {
		if (!this.butin.isEmpty() || p.isCreative())
			return false;
		List<ItemStack> inv = p.inventory.mainInventory;
		for (int k = 0; k < inv.size(); k++) {
			int i = (k + this.rand.nextInt(inv.size())) % inv.size();
			ItemStack s = inv.get(i);
			if (!s.isEmpty() && precieux(s)) {
				this.butin = s.split(Math.min(s.getCount(), 1 + this.rand.nextInt(4)));
				this.fuite = 240;
				p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Un fennec t'a volé " + this.butin.getCount() + " × "
						+ this.butin.getDisplayName().getString() + " ! " + TextFormatting.GRAY + "Rattrape-le…"), true);
				this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_FOX_EAT, net.minecraft.util.SoundCategory.HOSTILE, 1.2F, 1.4F);
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (!this.world.isRemote && estCache())
			jaillir(source.getTrueSource() instanceof LivingEntity ? (LivingEntity) source.getTrueSource() : null);
		return super.attackEntityFrom(source, amount);
	}

	@Override
	public boolean attackEntityAsMob(Entity cible) {
		boolean ok = super.attackEntityAsMob(cible);
		if (ok && voleur() && sauvage() && cible instanceof PlayerEntity && (this.volAssure || this.rand.nextFloat() < 0.6F)) {
			this.volAssure = false;
			voler((PlayerEntity) cible);
		}
		return ok;
	}

	@Override
	protected void dropSpecialItems(DamageSource source, int looting, boolean recentlyHit) {
		super.dropSpecialItems(source, looting, recentlyHit);
		if (!this.butin.isEmpty()) {
			this.entityDropItem(this.butin);
			this.butin = ItemStack.EMPTY;
		}
	}

	@Override
	public boolean canDespawn(double distance) {
		return this.butin.isEmpty() && !this.caravane && super.canDespawn(distance);
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		if (!this.butin.isEmpty())
			nbt.put("Butin", this.butin.write(new CompoundNBT()));
		nbt.putBoolean("Caravane", this.caravane);
		nbt.putBoolean("Cache", estCache());
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		if (nbt.contains("Butin"))
			this.butin = ItemStack.read(nbt.getCompound("Butin"));
		this.caravane = nbt.getBoolean("Caravane");
		if (nbt.getBoolean("Cache"))
			this.cacheFin = -1;
	}

	// ------------------------------------------------------------------ sons de renard
	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_FOX_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_FOX_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_FOX_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 1.05F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.15F;
	}
}
