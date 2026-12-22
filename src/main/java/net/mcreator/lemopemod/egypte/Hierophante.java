package net.mcreator.lemopemod.egypte;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;

import java.util.Random;

/**
 * Hierophante des ames, la liche d'Egypte : trois traits d'ame, un souffle qui repousse ceux qui l'approchent en buvant leur
 * vie, et l'appel des soldats momies qui sortent du sable. Il flotte : les chutes ne lui font rien.
 */
public class Hierophante extends EgypteBoss {
	private static final int TRAITS = 1, INVOCATION = 2, NOVA = 3;
	private static final Geste[] GESTES = {new Geste("sort", 34), new Geste("invocation", 60), new Geste("nova", 36)};
	private int reposAppel = 80, reposNova = 40;

	public Hierophante(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = 90;
	}

	/** Rare, sur un sol solide, jamais deux dans la meme region. */
	static boolean peutApparaitre(EntityType<Hierophante> t, IServerWorld w, SpawnReason r, BlockPos p, Random rnd) {
		return MonsterEntity.canMonsterSpawnInLight(t, w, r, p, rnd) && rnd.nextInt(4) == 0
				&& w.getEntitiesWithinAABB(EgypteBoss.class, new AxisAlignedBB(p).grow(96)).isEmpty();
	}

	@Override
	protected Geste geste(int n) {
		return GESTES[n - 1];
	}

	@Override
	protected double garde() {
		return 13;
	}

	@Override
	protected int dureeMort() {
		return 59;
	}

	@Override
	protected int reposApres(int g) {
		return enColere() ? 16 : 30;
	}

	private int soldats() {
		return this.world.getEntitiesWithinAABB(Momie.Soldat.class, this.getBoundingBox().grow(24, 10, 24)).size();
	}

	@Override
	protected int choisir(LivingEntity c, double d) {
		if (this.reposNova <= 0 && d < 4)
			return NOVA;
		if (this.reposAppel <= 0 && d < 24 && soldats() < 4)
			return INVOCATION;
		return d < 20 && this.canEntityBeSeen(c) ? TRAITS : 0;
	}

	@Override
	protected void debut(int g) {
		if (g == INVOCATION)
			this.reposAppel = enColere() ? 300 : 420;
		else if (g == NOVA)
			this.reposNova = 140;
		this.playSound(g == INVOCATION ? SoundEvents.ENTITY_EVOKER_PREPARE_SUMMON : SoundEvents.ENTITY_EVOKER_PREPARE_ATTACK, 1.6F, 0.7F);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.reposAppel > 0)
			this.reposAppel--;
		if (this.reposNova > 0)
			this.reposNova--;
		Vector3d m = this.getMotion();
		if (!this.isOnGround() && m.y < -0.08)
			this.setMotion(m.x, m.y * 0.6, m.z);
	}

	@Override
	public boolean onLivingFall(float distance, float multiplicateur) {
		return false;
	}

	@Override
	protected void agir(ServerWorld sw, int g, int t) {
		LivingEntity c = this.getAttackTarget();
		if (g == TRAITS && (t == 14 || t == 20 || t == 26) && c != null) {
			tirer(point(1.3, 0.8, 2.6), c, 1.1, force(), t == 14 ? 0.02 : 0.12);
			this.playSound(SoundEvents.ENTITY_BLAZE_SHOOT, 1.2F, 0.6F);
		}
		if (g == INVOCATION) {
			if (t < 34)
				anneau(sw, ParticleTypes.SOUL_FIRE_FLAME, 5 - t * 0.1, 16, 0.2);
			if (t == 34)
				appelerLesMorts(sw, c);
		}
		if (g == NOVA && t >= 20 && t <= 26) {
			double r = 1 + (t - 20) * 0.9;
			anneau(sw, ParticleTypes.SOUL_FIRE_FLAME, r, 36, 0.5);
			if (t == 22) {
				this.playSound(SoundEvents.ENTITY_WITHER_SHOOT, 1.2F, 0.6F);
				for (LivingEntity l : sw.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(6, 2, 6)))
					if (vise(l) && ecart(l) < 5.5 && l.attackEntityFrom(DamageSource.causeMobDamage(this).setMagicDamage(), force())) {
						repousser(l, 1.5, 0.5);
						l.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 120, 0));
						this.heal(8);
					}
			}
		}
	}

	private void appelerLesMorts(ServerWorld sw, LivingEntity cible) {
		this.playSound(SoundEvents.ENTITY_EVOKER_CAST_SPELL, 1.6F, 0.6F);
		int n = Math.min(4 - soldats(), enColere() ? 3 : 2);
		for (int i = 0; i < n; i++) {
			double a = this.rand.nextDouble() * Math.PI * 2;
			for (int essai = 0; essai < 8; essai++, a += Math.PI / 4) {
				Momie.Soldat s = PeupleEgypte.soldat.create(sw);
				if (s == null)
					return;
				s.setLocationAndAngles(this.getPosX() + Math.cos(a) * 3.5, this.getPosY() + 0.1, this.getPosZ() + Math.sin(a) * 3.5, this.rotationYaw, 0);
				if (!sw.hasNoCollisions(s))
					continue;
				s.onInitialSpawn(sw, sw.getDifficultyForLocation(s.getPosition()), SpawnReason.MOB_SUMMONED, null, null);
				sw.addEntity(s);
				s.setAttackTarget(cible);
				s.sortirDuSable();
				break;
			}
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_EVOKER_AMBIENT;
	}

	@Override
	protected float getSoundPitch() {
		return 0.6F + this.rand.nextFloat() * 0.1F;
	}
}
