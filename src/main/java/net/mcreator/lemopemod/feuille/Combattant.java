package net.mcreator.lemopemod.feuille;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.IParticleData;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.outils.MeleeSur;

import javax.annotation.Nullable;

import java.util.List;
import java.util.ArrayList;

/**
 * Base commune du peuple des feuilles ({@link Feuillu}) et du clan des champignons ({@link Champignon}) : l'effet d'un geste
 * part au bon moment de son animation, les projectiles magiques se voient et s'esquivent, chaque camp se defend ensemble.
 */
public abstract class Combattant extends RatTribuEntity {
	/** Hauteur du bassin (blocs) : elle pose le cavalier juste sur la selle. 0 = ne monte jamais. */
	private final double hanche;

	protected Combattant(EntityType<? extends MonsterEntity> type, World world, double hanche, int experience) {
		super(type, world);
		this.hanche = hanche;
		this.experienceValue = experience;
		this.stepHeight = 1.0F;
	}

	@Override
	protected int nbVariantes() {
		return 1;
	}

	@Override
	public double getYOffset() {
		return this.getRidingEntity() instanceof MontureTribu ? MontureFeuille.ASSISE - this.hanche : super.getYOffset();
	}

	/** Ils vivent aussi le jour (par defaut, un monstre refuse les endroits eclaires). */
	@Override
	public float getBlockPathWeight(BlockPos pos, IWorldReader world) {
		return 0;
	}

	// ------------------------------------------------------------------ camp
	/** Un membre du meme peuple (montures comprises). */
	protected abstract boolean duPeuple(@Nullable Entity e);

	protected static boolean allies(RatTribuEntity a, RatTribuEntity b) {
		if (a.sauvage() || b.sauvage())
			return a.sauvage() && b.sauvage();
		PlayerEntity m = a.getMaitre();
		return m != null && b.isOwner(m);
	}

	@Override
	public boolean memeCamp(@Nullable Entity e) {
		if (duPeuple(e))
			return allies(this, (RatTribuEntity) e);
		if (e instanceof RatTribuEntity && sauvage())
			return false;
		return super.memeCamp(e);
	}

	protected static boolean epargne(LivingEntity l) {
		return !l.isAlive() || l instanceof PlayerEntity && (((PlayerEntity) l).isCreative() || l.isSpectator());
	}

	/** Ceux que ses coups larges et ses sorts peuvent toucher. */
	protected boolean ennemi(LivingEntity l) {
		return l != this && !epargne(l) && !memeCamp(l);
	}

	protected List<LivingEntity> ennemis(AxisAlignedBB zone) {
		return this.world.getEntitiesWithinAABB(LivingEntity.class, zone, this::ennemi);
	}

	/** Les siens, vivants, dans ce rayon (lui compris). */
	protected List<RatTribuEntity> siens(double rayon) {
		return this.world.getEntitiesWithinAABB(RatTribuEntity.class, this.getBoundingBox().grow(rayon, 8, rayon), r -> r.isAlive() && duPeuple(r) && allies(this, r));
	}

	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		appeler(agresseur, 26);
	}

	protected void appeler(LivingEntity agresseur, double rayon) {
		if (epargne(agresseur) || memeCamp(agresseur))
			return;
		// lui-meme riposte contre celui qui le frappe, meme s'il visait quelqu'un de plus lointain
		LivingEntity c = this.getAttackTarget();
		if (c != agresseur && (c == null || !c.isAlive() || this.getDistanceSq(agresseur) < this.getDistanceSq(c)))
			aider(this, agresseur);
		for (RatTribuEntity r : siens(rayon))
			if (peutAider(r, agresseur))
				aider(r, agresseur);
	}

	// ------------------------------------------------------------------ gestes
	@Nullable
	private LivingEntity cibleGeste;
	private int delaiGeste, finGeste;
	private byte geste;

	/** Lance un geste special : son effet part apres « delai » ticks, et il ne frappe pas avant la fin. */
	protected void preparer(LivingEntity cible, byte anim, int delai) {
		this.world.setEntityState(this, anim);
		programmer(cible, anim, delai, dureeSpeciale(anim));
	}

	private void programmer(LivingEntity cible, byte anim, int delai, int duree) {
		this.geste = anim;
		this.cibleGeste = cible;
		this.delaiGeste = delai;
		this.finGeste = this.ticksExisted + duree;
	}

	protected boolean enGeste() {
		return this.ticksExisted < this.finGeste;
	}

	/** L'effet d'un geste special (tir, sort, seisme...). */
	protected void lacher(byte anim, LivingEntity cible) {
	}

	/** Ticks entre le debut de l'animation d'attaque et l'impact (outils/feuilles/anim_feuilles.py). */
	protected int delaiCoup() {
		return 6;
	}

	/** Pause entre deux coups (ticks). */
	protected int cadence() {
		return 22;
	}

	protected double allonge() {
		return 2.2;
	}

	protected float force() {
		return (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
	}

	protected boolean aPortee(LivingEntity cible, double marge) {
		double p = allonge() + marge + (this.isPassenger() ? 1.6 : 0) + cible.getWidth() / 2;
		return this.getDistanceSq(cible) <= p * p;
	}

	@Override
	protected int dureeSpeciale(byte id) {
		return id == ANIM_TIR || id == ANIM_TIR_ARC || id == ANIM_SORT ? 26 : id == ANIM_CRI ? 28 : id == ANIM_BLOQUE ? 12 : super.dureeSpeciale(id);
	}

	/** En selle, c'est lui qui mene sa monture vers sa cible. */
	private void piloter() {
		LivingEntity c = this.getAttackTarget();
		if (c == null || !c.isAlive() || !(this.getRidingEntity() instanceof MontureTribu))
			return;
		MontureTribu b = (MontureTribu) this.getRidingEntity();
		if (b.getControllingPassenger() != this)
			return;
		b.getLookController().setLookPositionWithEntity(c, 30F, 30F);
		if (this.ticksExisted % 8 == 0 && !aDistance(c))
			b.getNavigator().tryMoveToEntityLiving(c, 1.3);
	}

	/** Un tireur en selle garde ses distances. */
	protected boolean aDistance(LivingEntity c) {
		return false;
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (!(this.world instanceof ServerWorld) || !this.isAlive())
			return;
		for (int i = this.tirs.size() - 1; i >= 0; i--)
			if (!this.tirs.get(i).avancer((ServerWorld) this.world))
				this.tirs.remove(i);
		// une cible partie trop loin est oubliee : personne ne reste en guerre pour toujours
		LivingEntity vue = this.getAttackTarget();
		if (vue != null && this.ticksExisted % 20 == 0 && (epargne(vue) || this.getDistanceSq(vue) > 56 * 56))
			this.setAttackTarget(null);
		piloter();
		if (this.delaiGeste <= 0 || --this.delaiGeste > 0)
			return;
		LivingEntity c = this.cibleGeste;
		this.cibleGeste = null;
		if (c == null || !c.isAlive())
			return;
		if (this.geste != 0)
			lacher(this.geste, c);
		else if (aPortee(c, 0.9))
			this.attackEntityAsMob(c);
	}

	protected void crier(net.minecraft.util.SoundEvent son, float hauteur) {
		this.world.setEntityState(this, ANIM_CRI);
		this.world.playSound(null, this.getPosition(), son, SoundCategory.HOSTILE, 1.2F, hauteur);
	}

	protected void repousser(LivingEntity l, double loin, double haut) {
		Vector3d d = new Vector3d(l.getPosX() - this.getPosX(), 0, l.getPosZ() - this.getPosZ()).normalize();
		double k = 1 - l.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
		l.setMotion(d.x * loin * k, haut * k, d.z * loin * k);
		l.velocityChanged = true;
	}

	protected void particules(IParticleData p, double x, double y, double z, int n, double large, double haut, double vitesse) {
		if (this.world instanceof ServerWorld)
			((ServerWorld) this.world).spawnParticle(p, x, y, z, n, large, haut, large, vitesse);
	}

	protected void anneau(IParticleData p, Vector3d c, double rayon, int n) {
		for (int i = 0; i < n; i++) {
			double a = i * Math.PI * 2 / n;
			particules(p, c.x + Math.cos(a) * rayon, c.y, c.z + Math.sin(a) * rayon, 1, 0.1, 0.05, 0.02);
		}
	}

	// ------------------------------------------------------------------ projectiles magiques
	private final List<Tir> tirs = new ArrayList<>();

	/** Un projectile fait de particules : il va droit, ou en cloche s'il a un poids. */
	private class Tir {
		private Vector3d pos, elan;
		private final double poids;
		private int vie;

		Tir(Vector3d pos, Vector3d elan, double poids, int vie) {
			this.pos = pos;
			this.elan = elan;
			this.poids = poids;
			this.vie = vie;
		}

		boolean avancer(ServerWorld sw) {
			for (int pas = 0; pas < 2; pas++) {
				this.pos = this.pos.add(this.elan.scale(0.5));
				trace(sw, this.pos);
				BlockPos b = new BlockPos(this.pos);
				if (!sw.getBlockState(b).getCollisionShape(sw, b).isEmpty() || !ennemis(new AxisAlignedBB(this.pos, this.pos).grow(0.45)).isEmpty()) {
					eclater(sw, this.pos);
					return false;
				}
			}
			this.elan = this.elan.subtract(0, this.poids, 0);
			return --this.vie > 0;
		}
	}

	protected void trace(ServerWorld sw, Vector3d p) {
	}

	protected void eclater(ServerWorld sw, Vector3d p) {
	}

	private Vector3d main(LivingEntity cible) {
		Vector3d v = new Vector3d(cible.getPosX() - this.getPosX(), 0, cible.getPosZ() - this.getPosZ()).normalize().scale(this.getWidth() * 0.5 + 0.3);
		return new Vector3d(this.getPosX() + v.x, this.getPosYHeight(0.75), this.getPosZ() + v.z);
	}

	/** Tir droit. */
	protected void tirer(LivingEntity cible, double vitesse) {
		Vector3d de = main(cible);
		this.tirs.add(new Tir(de, new Vector3d(cible.getPosX(), cible.getPosYHeight(0.55), cible.getPosZ()).subtract(de).normalize().scale(vitesse), 0, 40));
	}

	/** Tir en cloche qui retombe aux pieds de la cible. */
	protected void lober(LivingEntity cible) {
		Vector3d de = main(cible), v = cible.getPositionVec().subtract(de);
		double d = MathHelper.sqrt(v.x * v.x + v.z * v.z), poids = 0.05, temps = Math.max(10, d / 0.6);
		this.tirs.add(new Tir(de, new Vector3d(v.x / temps, v.y / temps + poids * (temps - 1) / 2, v.z / temps), poids, 60));
	}

	// ------------------------------------------------------------------ apparition
	/** Fait apparaitre une monture sellee sous lui. */
	protected void enSelle(IServerWorld world, DifficultyInstance difficulty, EntityType<? extends MontureFeuille> type) {
		MontureFeuille b = type.create(world.getWorld());
		if (b == null)
			return;
		b.setLocationAndAngles(this.getPosX(), this.getPosY(), this.getPosZ(), this.rotationYaw, 0F);
		b.onInitialSpawn(world, difficulty, SpawnReason.JOCKEY, null, null);
		b.poserSelle(false);
		if (this.isNoDespawnRequired())
			b.enablePersistence();
		world.addEntity(b);
		this.startRiding(b);
	}

	/** Chance (1 sur n) d'arriver en selle ; 0 = jamais. */
	protected int chanceMonture() {
		return 0;
	}

	@Nullable
	protected EntityType<? extends MontureFeuille> monture() {
		return null;
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
		if (reason == SpawnReason.STRUCTURE)
			this.enablePersistence(); // la garnison d'une cite ou d'un bastion ne disparait pas
		EntityType<? extends MontureFeuille> m = monture();
		if (reason == SpawnReason.NATURAL && m != null && !this.isPassenger() && this.rand.nextInt(chanceMonture()) == 0)
			enSelle(world, difficulty, m);
		return r;
	}

	/** Fait surgir un renfort du meme peuple autour de lui. */
	protected void renfort(EntityType<? extends Combattant> type, LivingEntity cible) {
		if (!(this.world instanceof ServerWorld))
			return;
		ServerWorld sw = (ServerWorld) this.world;
		Combattant g = type.create(sw);
		if (g == null)
			return;
		double a = this.rand.nextDouble() * Math.PI * 2;
		BlockPos p = new BlockPos(this.getPosX() + Math.cos(a) * 3.5, this.getPosY(), this.getPosZ() + Math.sin(a) * 3.5);
		for (int i = 0; i < 4 && !sw.getBlockState(p).getCollisionShape(sw, p).isEmpty(); i++)
			p = p.up();
		g.setLocationAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, this.rotationYaw, 0);
		g.onInitialSpawn(sw, sw.getDifficultyForLocation(p), SpawnReason.MOB_SUMMONED, null, null);
		if (!sauvage() && getMaitre() != null)
			g.setMaitre(getMaitre().getUniqueID());
		sw.addEntity(g);
		g.setAttackTarget(cible);
		particules(net.minecraft.particles.ParticleTypes.POOF, g.getPosX(), g.getPosY() + 0.6, g.getPosZ(), 14, 0.4, 0.5, 0.03);
	}

	/** Son bouclier arrete un coup venu de face ; de dos, rien ne le protege. */
	protected boolean pare(DamageSource source, float chance) {
		Vector3d d = source.getDamageLocation();
		if (this.world.isRemote || !this.isAlive() || d == null || source.isUnblockable() || source.isMagicDamage() || memeCamp(source.getTrueSource()) || enGeste()
				|| this.hurtResistantTime > 10 || this.rand.nextFloat() >= chance)
			return false;
		Vector3d v = new Vector3d(d.x - this.getPosX(), 0, d.z - this.getPosZ()).normalize();
		float r = this.renderYawOffset * ((float) Math.PI / 180F);
		if (-MathHelper.sin(r) * v.x + MathHelper.cos(r) * v.z <= 0.3)
			return false;
		this.world.setEntityState(this, ANIM_BLOQUE);
		this.playSound(SoundEvents.ITEM_SHIELD_BLOCK, 0.9F, 1.1F);
		return true;
	}

	// ------------------------------------------------------------------ but commun
	/** Corps a corps dont le coup porte au moment de l'impact, pas au debut du geste. */
	static class Frapper extends MeleeSur {
		private final Combattant g;
		private int prochain;

		Frapper(Combattant g, double vitesse) {
			super(g, vitesse, true);
			this.g = g;
		}

		@Override
		protected void checkAndPerformAttack(LivingEntity cible, double distance) {
			if (this.g.ticksExisted < this.prochain || this.g.enGeste() || !this.g.aPortee(cible, 0))
				return;
			this.prochain = this.g.ticksExisted + this.g.cadence();
			this.g.frapper(cible);
		}
	}

	protected void frapper(LivingEntity cible) {
		this.swingArm(Hand.MAIN_HAND);
		programmer(cible, (byte) 0, delaiCoup(), delaiCoup() + 1);
	}
}
