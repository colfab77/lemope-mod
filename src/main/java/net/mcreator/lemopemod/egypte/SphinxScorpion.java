package net.mcreator.lemopemod.egypte;

import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;

import java.util.Random;

/**
 * Sphinx-scorpion, boss des sables (8 blocs avec la queue) : deux coups de pince, dard qui s'abat devant lui, onde de sable
 * quand il se cabre, et rayon d'ame qui sort du masque ouvert. A mi-vie il hurle, puis il enchaine plus vite.
 * Statue de pierre : le feu ne lui fait rien de plus. L'entree en scene et la musique sont dans LemopeBoss.
 */
public class SphinxScorpion extends EgypteBoss {
	private static final int PINCES = 1, DARD = 2, SABLE = 3, RAYON = 4, CRI = 5;
	private static final Geste[] GESTES = {new Geste("pinces", 30), new Geste("dard", 32), new Geste("sable", 44), new Geste("rayon", 70), new Geste("cri", 52)};
	private int reposDard = 60, reposSable = 100, reposRayon = 140;
	private boolean aCrie;
	/** Direction du rayon : elle suit la cible lentement, on peut courir devant. */
	private Vector3d visee;

	public SphinxScorpion(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = 250;
		this.stepHeight = 2.1F;
	}

	/** Tres rare, a ciel ouvert, jamais deux dans la meme region. */
	static boolean peutApparaitre(EntityType<SphinxScorpion> t, IServerWorld w, SpawnReason r, BlockPos p, Random rnd) {
		return rnd.nextInt(10) == 0 && w.getBlockState(p.down()).getMaterial().isSolid() && w.canSeeSky(p)
				&& w.getEntitiesWithinAABB(SphinxScorpion.class, new AxisAlignedBB(p).grow(160)).isEmpty();
	}

	@Override
	protected Geste geste(int n) {
		return GESTES[n - 1];
	}

	@Override
	protected boolean craintLeFeu() {
		return false;
	}

	@Override
	protected int dureeMort() {
		return 86;
	}

	@Override
	protected int reposApres(int g) {
		return enColere() ? 8 : 20;
	}

	@Override
	protected float suivi(int g, int t) {
		return g == RAYON ? 2.5F : g == DARD && t > 12 || g == SABLE && t > 16 ? 0.5F : 6;
	}

	@Override
	protected String marche() {
		return this.isAggressive() ? "run" : "walk";
	}

	@Override
	protected int choisir(LivingEntity c, double d) {
		if (!this.aCrie && enColere()) {
			this.aCrie = true;
			return CRI;
		}
		double f = devant(c);
		if (this.reposSable <= 0 && d < 7 && (f < 0.2 || this.rand.nextInt(4) == 0))
			return SABLE;
		if (this.reposRayon <= 0 && d > 3 && d < 22 && f > 0.5 && this.canEntityBeSeen(c))
			return RAYON;
		if (this.reposDard <= 0 && d < 5 && f > 0.7)
			return DARD;
		return d < 4.5 && f > 0.3 ? PINCES : 0;
	}

	@Override
	protected void debut(int g) {
		this.visee = null;
		if (g == DARD)
			this.reposDard = 110;
		else if (g == SABLE)
			this.reposSable = 200;
		else if (g == RAYON)
			this.reposRayon = 280;
		this.playSound(g == CRI ? SoundEvents.ENTITY_ENDER_DRAGON_GROWL : g == RAYON ? SoundEvents.BLOCK_BEACON_ACTIVATE : SoundEvents.ENTITY_RAVAGER_ATTACK, 2.5F, 0.5F);
	}

	@Override
	protected void agir(ServerWorld sw, int g, int t) {
		if (g == PINCES && (t == 12 || t == 18))
			for (LivingEntity c : faucher(5.2, 0.2, force() * 0.7F)) {
				c.hurtResistantTime = 0; // deux pinces : deux coups
				repousser(c, 0.5, 0.2);
			}
		if (g == DARD && t == 16)
			for (LivingEntity c : faucher(5.8, 0.72, force() * 1.4F)) {
				this.playSound(SoundEvents.ENTITY_EVOKER_FANGS_ATTACK, 2F, 0.5F);
				c.addPotionEffect(new EffectInstance(Effects.POISON, 160, 1));
				c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 80, 1));
			}
		if (g == SABLE && t >= 22)
			ondeDeSable(sw, t);
		if (g == RAYON && t >= 24 && t <= 56)
			rayon(sw, t);
		if (g == CRI && t == 16)
			for (LivingEntity c : sw.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(14, 6, 14)))
				if (vise(c)) {
					c.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 160, 0));
					if (ecart(c) < 6)
						repousser(c, 1.2, 0.5);
				}
	}

	/** L'onde court au sol : sauter au bon moment suffit a l'eviter. */
	private void ondeDeSable(ServerWorld sw, int t) {
		if (t == 22)
			this.playSound(SoundEvents.ENTITY_GENERIC_EXPLODE, 2F, 0.5F);
		double r = this.getWidth() / 2 + (t - 22) * 0.8;
		if (r > 12)
			return;
		for (int i = 0; i < 28; i++) {
			double a = Math.PI * 2 * i / 28;
			Momie.sable(sw, this.getPositionVec().add(Math.cos(a) * r, 0, Math.sin(a) * r), 3, 0.3);
		}
		for (LivingEntity c : sw.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(12, 1, 12))) {
			double d = Math.sqrt(this.getPositionVec().mul(1, 0, 1).squareDistanceTo(c.getPosX(), 0, c.getPosZ()));
			if (vise(c) && c.isOnGround() && Math.abs(d - r) < 1.3 && c.attackEntityFrom(DamageSource.causeMobDamage(this), force() * 0.8F)) {
				repousser(c, 0.8, 0.7);
				c.addPotionEffect(new EffectInstance(Effects.BLINDNESS, 60, 0));
			}
		}
	}

	private void rayon(ServerWorld sw, int t) {
		Vector3d o = point(3.4, 0, 4.2);
		LivingEntity c = this.getAttackTarget();
		Vector3d but = c == null ? Vector3d.fromPitchYaw(15, this.renderYawOffset) : c.getPositionVec().add(0, c.getHeight() * 0.5, 0).subtract(o).normalize();
		this.visee = this.visee == null ? but : this.visee.add(but.scale(0.10)).normalize();
		Vector3d fin = o.add(this.visee.scale(24));
		RayTraceResult mur = sw.rayTraceBlocks(new RayTraceContext(o, fin, RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, this));
		if (mur.getType() != RayTraceResult.Type.MISS)
			fin = mur.getHitVec();
		double long_ = fin.distanceTo(o);
		for (double k = 0; k < long_; k += 0.6) {
			Vector3d p = o.add(this.visee.scale(k));
			sw.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 2, 0.14, 0.14, 0.14, 0.004);
		}
		if (t % 5 != 0)
			return;
		this.playSound(SoundEvents.BLOCK_FIRE_AMBIENT, 2F, 0.5F);
		for (LivingEntity l : sw.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(o, fin).grow(1))) {
			if (!vise(l))
				continue;
			Vector3d v = l.getPositionVec().add(0, l.getHeight() * 0.5, 0).subtract(o);
			double k = MathHelper.clamp(v.dotProduct(this.visee), 0, long_);
			if (v.subtract(this.visee.scale(k)).length() < 0.8 + l.getWidth() / 2) {
				l.hurtResistantTime = 0;
				l.attackEntityFrom(DamageSource.causeMobDamage(this).setMagicDamage(), 4F);
			}
		}
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote || !this.isAlive())
			return;
		this.reposDard--;
		this.reposSable--;
		this.reposRayon--;
		if (this.collidedHorizontally && this.ticksExisted % 5 == 0 && ForgeEventFactory.getMobGriefingEvent(this.world, this)) {
			// il ecrase les feuilles et les cactus devant lui, rien d'autre
			AxisAlignedBB b = this.getBoundingBox().grow(0.6, 0, 0.6);
			for (BlockPos p : BlockPos.getAllInBoxMutable(MathHelper.floor(b.minX), MathHelper.floor(b.minY), MathHelper.floor(b.minZ), MathHelper.floor(b.maxX),
					MathHelper.floor(b.maxY), MathHelper.floor(b.maxZ)))
				if (this.world.getBlockState(p).getBlock().isIn(BlockTags.LEAVES) || this.world.getBlockState(p).getBlock() == net.minecraft.block.Blocks.CACTUS)
					this.world.destroyBlock(p, true, this);
		}
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putBoolean("ACrie", this.aCrie);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.aCrie = nbt.getBoolean("ACrie");
	}

	@Override
	public int getHorizontalFaceSpeed() {
		return 20;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_RAVAGER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_IRON_GOLEM_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_ENDER_DRAGON_GROWL;
	}

	@Override
	protected float getSoundVolume() {
		return 2.0F;
	}

	@Override
	protected float getSoundPitch() {
		return 0.5F + this.rand.nextFloat() * 0.1F;
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		return this.getBoundingBox().grow(8, 5, 8);
	}
}
