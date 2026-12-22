package net.mcreator.lemopemod.legendes;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

import java.util.Set;
import java.util.HashSet;

/**
 * Le Dragon de Terre : molosse sans ailes, herisse de piques. Il se dresse et retombe de tout son poids : la terre
 * s'ouvre en une vague qui file devant lui et projette tout en l'air. Sa queue en masse fauche tout autour de lui.
 * Cavalier, touche V : Peau de pierre (dix secondes presque invulnerable, lui et son cavalier). Il mange des minerais.
 */
public class DragonTerre extends DragonPattes {
	/** Vague de terre en cours : depart, direction et victimes deja touchees. */
	private Vector3d vagueDepart = Vector3d.ZERO, vagueSens = Vector3d.ZERO;
	private final Set<Integer> touches = new HashSet<>();

	public DragonTerre(EntityType<? extends DragonTerre> type, World world) {
		super(type, world);
	}

	@Override
	public String nomFamilier() {
		return "Dragon de Terre";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.DIAMOND || s.getItem() == Items.EMERALD)
			return 4;
		if (s.getItem() == Items.GOLD_INGOT || s.getItem() == Items.IRON_INGOT || s.getItem() == Items.LAPIS_LAZULI)
			return 2;
		if (s.getItem() == Items.COAL || s.getItem() == Items.FLINT || s.getItem() == Items.BEETROOT)
			return 1;
		return 0;
	}

	@Override
	protected int confianceVoulue() {
		return 14;
	}

	@Override
	protected double hauteurSelle() {
		return 3.75;
	}

	@Override
	protected double avantSelle() {
		return -0.1;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return new Vector3d(5.4, 2.0, 0);
	}

	@Override
	protected double vitesseSol() {
		return 1.45;
	}

	@Override
	protected double saut() {
		return 0.75;
	}

	/** Il lance sa vague de plus pres que les cracheurs. */
	@Override
	protected double porteePouvoir() {
		return 22;
	}

	// ------------------------------------------------------------ grand pouvoir : la vague de terre
	@Override
	protected void jet() {
		ServerWorld sw = (ServerWorld) this.world;
		int k = 37 - this.souffleReste;
		if (k == 0) {
			Vector3d v = viser(cibleSeul());
			Vector3d plat = new Vector3d(v.x, 0, v.z);
			this.vagueSens = plat.lengthSquared() < 0.01 ? avant() : plat.normalize();
			this.vagueDepart = this.getPositionVec();
			this.touches.clear();
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_GENERIC_EXPLODE, this.getSoundCategory(), 3.0F, 0.5F);
			sw.spawnParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, this.getPosX() + this.vagueSens.x * 3, this.getPosY() + 0.4, this.getPosZ() + this.vagueSens.z * 3, 40, 2.5, 0.2, 2.5, 0.02);
		}
		double d = 3 + k * 0.72;
		double large = 1.8 + d * 0.13;
		Vector3d centre = this.vagueDepart.add(this.vagueSens.scale(d));
		for (double c = -large; c <= large; c += 0.9) {
			double x = centre.x - this.vagueSens.z * c, z = centre.z + this.vagueSens.x * c;
			double y = hauteurSol(x, z);
			if (Double.isNaN(y))
				continue;
			BlockState sol = this.world.getBlockState(new BlockPos(MathHelper.floor(x), MathHelper.floor(y - 0.1), MathHelper.floor(z)));
			if (sol.isAir(this.world, new BlockPos(x, y - 0.1, z)))
				sol = Blocks.DIRT.getDefaultState();
			// gerbes de terre, plus hautes au milieu
			double haut = 1.6 * (1 - Math.abs(c) / (large + 0.5)) + 0.5;
			sw.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, sol), x, y + haut / 2, z, 9, 0.3, haut / 2, 0.3, 0.15);
		}
		if (k % 5 == 0)
			this.world.playSound(null, centre.x, centre.y, centre.z, SoundEvents.BLOCK_ANCIENT_DEBRIS_BREAK, this.getSoundCategory(), 3.0F, 0.5F);
		for (LivingEntity c : this.world.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(centre, centre).grow(large + 0.6, 3, large + 0.6))) {
			if (c == this || estAmi(c) || this.isPassenger(c) || !this.touches.add(c.getEntityId()))
				continue;
			if (c.attackEntityFrom(DamageSource.causeMobDamage(this), 16)) {
				c.setMotion(this.vagueSens.x * 0.5, 0.95, this.vagueSens.z * 0.5);
				c.velocityChanged = true;
				c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 80, 1));
			}
		}
	}

	// ------------------------------------------------------------ frappe : la masse de la queue
	@Override
	protected boolean frappeTournante() {
		return true;
	}

	@Override
	protected SoundEvent sonFrappe() {
		return SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP;
	}

	@Override
	protected void particulesFrappe(ServerWorld sw, Vector3d centre) {
		for (int i = 0; i < 32; i++) {
			double a = Math.PI * 2 * i / 32;
			double x = this.getPosX() + Math.cos(a) * 7, z = this.getPosZ() + Math.sin(a) * 7;
			sw.spawnParticle(ParticleTypes.POOF, x, this.getPosY() + 0.5, z, 2, 0.4, 0.2, 0.4, 0.03);
		}
	}

	@Override
	protected boolean toucheFrappe(LivingEntity c) {
		return c.attackEntityFrom(DamageSource.causeMobDamage(this), 14);
	}

	@Override
	protected void haleine(ServerWorld sw, Vector3d b) {
	}

	// ------------------------------------------------------------ peau de pierre
	@Override
	protected int reposCapacite() {
		return 900;
	}

	@Override
	protected boolean lancerCapacite(PlayerEntity cavalier) {
		this.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 200, 3));
		cavalier.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 200, 3));
		((ServerWorld) this.world).spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, Blocks.STONE.getDefaultState()), this.getPosX(), this.getPosYHeight(0.6), this.getPosZ(), 160,
				2.2, 1.2, 2.2, 0.1);
		this.playSound(SoundEvents.BLOCK_STONE_PLACE, 3.0F, 0.5F);
		dire(cavalier, TextFormatting.GOLD + "Peau de pierre !");
		return true;
	}

	@Override
	protected float getSoundPitch() {
		return 0.6F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}
}
