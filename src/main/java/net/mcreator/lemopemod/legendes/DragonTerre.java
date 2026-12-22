package net.mcreator.lemopemod.legendes;

import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.ForgeHooks;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.block.material.Material;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.Set;
import java.util.HashSet;

/**
 * Le Dragon de Terre : molosse sans ailes, herisse de piques. Il se dresse et retombe de tout son poids : la terre
 * s'ouvre en une vague qui file devant lui et projette tout en l'air. Sa queue en masse fauche tout autour de lui.
 * Cavalier, touche V : Peau de pierre (dix secondes presque invulnerable, lui et son cavalier). Il mange des minerais.
 * Si son cavalier avance une pioche a la main, il creuse un tunnel : il avale la roche et laisse les minerais.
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

	// ------------------------------------------------------------ creuser, quand le cavalier tient une pioche
	@Override
	protected void tickPouvoirs() {
		super.tickPouvoirs();
		if (this.ticksExisted % 10 == 0 && isTamed() && this.getControllingPassenger() instanceof ServerPlayerEntity)
			creuser((ServerPlayerEntity) this.getControllingPassenger());
	}

	private static boolean terreOuRoche(BlockState s) {
		Material m = s.getMaterial();
		return m == Material.ROCK || m == Material.EARTH || m == Material.ORGANIC || m == Material.SAND || m == Material.CLAY || m == Material.SNOW_BLOCK;
	}

	private static boolean minerai(BlockState s) {
		String id = s.getBlock().getRegistryName().getPath();
		return s.isIn(Tags.Blocks.ORES) || id.endsWith("ore") || id.contains("minerai") || id.equals("ancient_debris");
	}

	/** Tunnel a sa taille devant lui ; le regard du cavalier le fait monter ou descendre d'un bloc a la fois. */
	private void creuser(ServerPlayerEntity cavalier) {
		ItemStack pioche = cavalier.getHeldItemMainhand();
		if (!(pioche.getItem() instanceof PickaxeItem) || cavalier.moveForward <= 0 || !estMontable() || !cavalier.isAllowEdit())
			return;
		ServerWorld sw = (ServerWorld) this.world;
		int niveau = pioche.getItem().getHarvestLevel(pioche, ToolType.PICKAXE, cavalier, null);
		Vector3d av = avant();
		double large = this.getWidth() / 2 + 0.6, loin = this.getWidth() / 2 + 2.2;
		int bas = MathHelper.floor(this.getPosY() + 0.1);
		if (cavalier.rotationPitch > 30)
			bas--;
		else if (cavalier.rotationPitch < -25)
			bas++;
		// de la place pour lui et pour la tete du cavalier
		int haut = bas + MathHelper.ceil(hauteurSelle() * taille() + 1.6);
		int casses = 0, r = MathHelper.ceil(loin) + 1;
		BlockPos ici = this.getPosition();
		BlockState bruit = null;
		for (BlockPos q : BlockPos.getAllInBoxMutable(new BlockPos(ici.getX() - r, bas, ici.getZ() - r), new BlockPos(ici.getX() + r, haut, ici.getZ() + r))) {
			double dx = q.getX() + 0.5 - this.getPosX(), dz = q.getZ() + 0.5 - this.getPosZ();
			double devant = dx * av.x + dz * av.z, cote = dx * av.z - dz * av.x;
			if (devant < 0 || devant > loin || Math.abs(cote) > large)
				continue;
			BlockState s = sw.getBlockState(q);
			float durete = s.getBlockHardness(sw, q);
			if (s.isAir(sw, q) || !terreOuRoche(s) || durete < 0 || durete > 40 || s.hasTileEntity() || s.getHarvestLevel() > niveau)
				continue;
			BlockPos p = q.toImmutable();
			int xp = ForgeHooks.onBlockBreakEvent(sw, cavalier.interactionManager.getGameType(), cavalier, p);
			if (xp < 0)
				continue;
			if (minerai(s)) {
				for (ItemStack butin : Block.getDrops(s, sw, p, null, cavalier, pioche))
					ItemHandlerHelper.giveItemToPlayer(cavalier, butin);
				if (xp > 0)
					cavalier.giveExperiencePoints(xp);
				pioche.damageItem(1, cavalier, c -> c.sendBreakAnimation(Hand.MAIN_HAND));
			}
			sw.setBlockState(p, sw.getFluidState(p).getBlockState(), 3);
			bruit = s;
			casses++;
			if (pioche.isEmpty())
				break;
		}
		if (casses == 0)
			return;
		Vector3d c = this.getPositionVec().add(av.scale(loin)).add(0, 1.8, 0);
		sw.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, bruit), c.x, c.y, c.z, 60, 1.4, 1.4, 1.4, 0.1);
		sw.playSound(null, c.x, c.y, c.z, SoundEvents.BLOCK_ANCIENT_DEBRIS_BREAK, this.getSoundCategory(), 1.6F, 0.6F);
		if (this.recharge[0] <= 0) {
			this.recharge[0] = 24;
			action(0);
		}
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
