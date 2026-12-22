package net.mcreator.lemopemod.legendes;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

/**
 * Le Dragon long d'Orient : il nage dans le ciel sans jamais se poser, une perle dans la griffe. Maitre de la pluie et de l'orage.
 * Son souffle est un jet d'eau charge de foudre. Cavalier, touche V : Perle de pluie (appelle ou chasse la pluie, eteint les feux,
 * arrose les champs). Dis-lui de rester pour qu'il descende au ras du sol.
 */
public class DragonLong extends DragonVolant {
	private static final RedstoneParticleData AZUR = new RedstoneParticleData(0.45F, 0.82F, 1.0F, 1.6F);

	public DragonLong(EntityType<? extends DragonLong> type, World world) {
		super(type, world);
	}

	@Override
	public String nomFamilier() {
		return "Dragon Long d'Orient";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.NAUTILUS_SHELL || s.getItem() == Items.HEART_OF_THE_SEA)
			return 4;
		if (s.getItem() == Items.TROPICAL_FISH || s.getItem() == Items.PRISMARINE_CRYSTALS || s.getItem() == Items.LAPIS_LAZULI)
			return 2;
		if (s.getItem() == Items.SALMON || s.getItem() == Items.COD || s.getItem() == Items.PUFFERFISH)
			return 1;
		return 0;
	}

	@Override
	protected int confianceVoulue() {
		return 18;
	}

	@Override
	protected double hauteurSelle() {
		return 3.75;
	}

	@Override
	protected double avantSelle() {
		return -0.4;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return this.isBeingRidden() ? new Vector3d(7.0, 3.6, 0) : new Vector3d(6.2, 5.0, 0);
	}

	@Override
	public boolean isImmuneToFire() {
		return false;
	}

	/** Son corps depasse de beaucoup sa boite. */
	@Override
	@OnlyIn(Dist.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		return this.getBoundingBox().grow(14, 6, 14);
	}

	@Override
	protected double vitesseVol() {
		return 1.4;
	}

	@Override
	protected double porteePouvoir() {
		return 26;
	}

	// ------------------------------------------------------------ jet d'orage
	@Override
	protected void particulesJet(ServerWorld sw, Vector3d p, double r, double t) {
		sw.spawnParticle(AZUR, p.x, p.y, p.z, 3, r * 0.5, r * 0.5, r * 0.5, 0.0);
		sw.spawnParticle(ParticleTypes.SPLASH, p.x, p.y, p.z, 2, r * 0.7, r * 0.7, r * 0.7, 0.05);
	}

	@Override
	protected void toucheJet(LivingEntity c) {
		c.extinguish();
		if (c.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 7) && this.rand.nextInt(4) == 0)
			foudroyer(c, 6);
	}

	@Override
	protected void effetBlocsJet(Vector3d b, Vector3d dir, double portee) {
		for (double t = 2; t < portee; t += 1.5)
			eteindre(new BlockPos(b.add(dir.scale(t))));
	}

	/** Un eclair (sans incendie) et ses degats. */
	private void foudroyer(LivingEntity c, float degats) {
		LightningBoltEntity eclair = EntityType.LIGHTNING_BOLT.create(this.world);
		if (eclair != null) {
			eclair.moveForced(c.getPositionVec());
			eclair.setEffectOnly(true);
			this.world.addEntity(eclair);
		}
		c.hurtResistantTime = 0;
		c.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), degats);
	}

	@Override
	protected void particulesPluie(ServerWorld sw, Vector3d c) {
		for (int k = 0; k < 26; k++)
			sw.spawnParticle(ParticleTypes.FALLING_WATER, c.x, c.y - k * 0.8, c.z, 10, 3.5, 0.3, 3.5, 0.0);
		sw.spawnParticle(ParticleTypes.CLOUD, c.x, c.y - 1, c.z, 40, 4, 0.4, 4, 0.03);
	}

	@Override
	protected void touchePluie(LivingEntity e) {
		foudroyer(e, 11);
	}

	@Override
	protected void haleine(ServerWorld sw, Vector3d b) {
		sw.spawnParticle(ParticleTypes.CLOUD, this.getPosX(), this.getPosY() + 0.6, this.getPosZ(), 2, 2.5, 0.3, 2.5, 0.005);
	}

	// ------------------------------------------------------------ perle de pluie
	private boolean eteindre(BlockPos p) {
		if (!this.world.getBlockState(p).getBlock().isIn(net.minecraft.tags.BlockTags.FIRE))
			return false;
		this.world.removeBlock(p, false);
		return true;
	}

	@Override
	protected int reposCapacite() {
		return 1200;
	}

	@Override
	protected boolean lancerCapacite(PlayerEntity cavalier) {
		ServerWorld sw = (ServerWorld) this.world;
		// la meteo est commune a toutes les dimensions : elle se regle dans le monde principal
		ServerWorld ciel = sw.getServer().getWorld(World.OVERWORLD);
		boolean pluie = ciel != null && ciel.isRaining();
		if (ciel != null) {
			if (pluie)
				ciel.func_241113_a_(12000, 0, false, false);
			else
				ciel.func_241113_a_(0, 6000, true, false);
		}
		for (BlockPos q : BlockPos.getAllInBoxMutable(this.getPosition().add(-12, -12, -12), this.getPosition().add(12, 4, 12))) {
			BlockState s = sw.getBlockState(q);
			if (s.getBlock() == Blocks.FARMLAND)
				sw.setBlockState(q.toImmutable(), s.with(FarmlandBlock.MOISTURE, 7), 2);
			else
				eteindre(q.toImmutable());
		}
		for (LivingEntity e : amis(16))
			e.extinguish();
		sw.spawnParticle(ParticleTypes.FALLING_WATER, this.getPosX(), this.getPosY() + 5, this.getPosZ(), 220, 7, 1.5, 7, 0.0);
		sw.spawnParticle(ParticleTypes.END_ROD, this.getPosX(), this.getPosYHeight(0.5), this.getPosZ(), 60, 3, 1.5, 3, 0.05);
		this.playSound(pluie ? SoundEvents.BLOCK_BEACON_ACTIVATE : SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 3.0F, 1.2F);
		dire(cavalier, TextFormatting.AQUA + (pluie ? "La perle s'éclaire : la pluie s'arrête." : "La perle s'assombrit : la pluie arrive."));
		return true;
	}

	// ------------------------------------------------------------ sons
	@Override
	public SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_ENDER_DRAGON_AMBIENT;
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_ENDER_DRAGON_HURT;
	}

	@Override
	public SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_ENDER_DRAGON_HURT;
	}

	@Override
	protected float getSoundPitch() {
		return 1.15F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}

	@Override
	protected float getSoundVolume() {
		return 1.6F;
	}
}
