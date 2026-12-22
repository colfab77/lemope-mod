package net.mcreator.lemopemod.legendes;

import net.mcreator.lemopemod.dragon.DragonTouches;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.block.SaplingBlock;
import net.minecraft.block.IGrowable;
import net.minecraft.block.GrassBlock;
import net.minecraft.block.BlockState;

import javax.annotation.Nullable;

/**
 * Le Dragon Fleur : vieux dragon des sous-bois, d'ecorce et de mousse, une corolle geante autour du cou.
 * Il souffle un pollen toxique, et une pluie de petales qui soigne ses amis quand il retombe sur ses pattes. Il ne vole pas,
 * mais ses quatre grandes feuilles le font planer (garder la touche de saut en l'air).
 * Cavalier, touche V : Floraison (les cultures alentour poussent). Il mange des fleurs, des baies et du miel.
 */
public class DragonFleur extends DragonPattes {
	private static final RedstoneParticleData POLLEN = new RedstoneParticleData(1.0F, 0.86F, 0.3F, 1.6F);
	private static final RedstoneParticleData PETALE = new RedstoneParticleData(0.95F, 0.25F, 0.55F, 1.7F);

	public DragonFleur(EntityType<? extends DragonFleur> type, World world) {
		super(type, world);
	}

	@Override
	public String nomFamilier() {
		return "Dragon Fleur";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.HONEY_BLOCK || s.getItem() == Items.GLISTERING_MELON_SLICE)
			return 4;
		if (s.getItem() == Items.HONEY_BOTTLE || s.getItem() == Items.HONEYCOMB || s.getItem() == Items.SWEET_BERRIES)
			return 2;
		if (s.getItem() == Items.APPLE || s.getItem() == Items.BONE_MEAL || s.getItem().isIn(ItemTags.FLOWERS))
			return 1;
		return 0;
	}

	@Override
	protected int confianceVoulue() {
		return 12;
	}

	@Override
	protected double hauteurSelle() {
		return 4.0;
	}

	@Override
	protected double avantSelle() {
		return -0.25;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return new Vector3d(7.2, 3.6, 0);
	}

	@Override
	protected double vitesseSol() {
		return 1.4;
	}

	@Override
	protected double porteePouvoir() {
		return 18;
	}

	@Override
	protected double porteeJet() {
		return 22;
	}

	@Override
	public boolean isImmuneToFire() {
		return false;
	}

	// ------------------------------------------------------------ vol plane sur ses feuilles
	private boolean plane() {
		Vector3d m = this.getMotion();
		return this.isBeingRidden() && !this.onGround && !this.isInWater() && m.y < -0.02 && m.y > -0.25 && m.x * m.x + m.z * m.z > 0.04;
	}

	@Override
	@Nullable
	protected String animSpeciale() {
		return plane() ? "glide" : null;
	}

	@Override
	public void travel(Vector3d mouvement) {
		super.travel(mouvement);
		if (!this.isAlive() || !this.world.isRemote || !this.isBeingRidden() || !this.canPassengerSteer() || this.onGround || this.isInWater()
				|| !DragonTouches.monter())
			return;
		Vector3d m = this.getMotion();
		if (m.y >= 0)
			return;
		float yaw = this.rotationYaw * ((float) Math.PI / 180F);
		double v = 0.7;
		this.setMotion(m.x * 0.92 - MathHelper.sin(yaw) * v * 0.08, Math.max(m.y, -0.14), m.z * 0.92 + MathHelper.cos(yaw) * v * 0.08);
		this.fallDistance = 0;
	}

	// ------------------------------------------------------------ souffle de pollen
	@Override
	protected void particulesJet(ServerWorld sw, Vector3d p, double r, double t) {
		sw.spawnParticle(POLLEN, p.x, p.y, p.z, 3, r, r, r, 0.0);
		if (((int) (t * 10)) % 27 == 0)
			sw.spawnParticle(PETALE, p.x, p.y, p.z, 2, r, r, r, 0.0);
	}

	@Override
	protected void toucheJet(LivingEntity c) {
		if (c.attackEntityFrom(DamageSource.causeMobDamage(this), 5)) {
			c.addPotionEffect(new EffectInstance(Effects.POISON, 100, 1));
			c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 100, 1));
			c.addPotionEffect(new EffectInstance(Effects.NAUSEA, 140, 0));
		}
	}

	@Override
	protected void effetBlocsJet(Vector3d b, Vector3d dir, double portee) {
		// le pollen n'abime rien
	}

	// ------------------------------------------------------------ frappe : tempete de petales
	@Override
	protected SoundEvent sonFrappe() {
		return SoundEvents.ENTITY_RAVAGER_STEP;
	}

	@Override
	protected void particulesFrappe(ServerWorld sw, Vector3d centre) {
		sw.spawnParticle(PETALE, centre.x, centre.y + 0.5, centre.z, 130, 4.5, 1.2, 4.5, 0.0);
		for (LivingEntity e : amis(9)) {
			e.heal(6);
			sw.spawnParticle(ParticleTypes.HAPPY_VILLAGER, e.getPosX(), e.getPosYHeight(0.6), e.getPosZ(), 8, 0.6, 0.6, 0.6, 0);
		}
	}

	@Override
	protected boolean toucheFrappe(LivingEntity c) {
		if (!c.attackEntityFrom(DamageSource.causeMobDamage(this), 10))
			return false;
		c.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 120, 0));
		return true;
	}

	@Override
	protected void haleine(ServerWorld sw, Vector3d b) {
		sw.spawnParticle(PETALE, b.x, b.y + 0.6, b.z, 1, 1.4, 0.8, 1.4, 0.0);
	}

	// ------------------------------------------------------------ floraison
	@Override
	protected int reposCapacite() {
		return 400;
	}

	@Override
	protected boolean lancerCapacite(PlayerEntity cavalier) {
		ServerWorld sw = (ServerWorld) this.world;
		int pousses = 0;
		for (BlockPos q : BlockPos.getAllInBoxMutable(this.getPosition().add(-9, -3, -9), this.getPosition().add(9, 4, 9))) {
			BlockState s = sw.getBlockState(q);
			// ni l'herbe (elle couvrirait tout) ni les pousses d'arbres (elles l'enfermeraient)
			if (!(s.getBlock() instanceof IGrowable) || s.getBlock() instanceof GrassBlock || s.getBlock() instanceof SaplingBlock)
				continue;
			IGrowable plante = (IGrowable) s.getBlock();
			BlockPos p = q.toImmutable();
			if (!plante.canGrow(sw, p, s, false))
				continue;
			plante.grow(sw, sw.rand, p, s);
			sw.spawnParticle(ParticleTypes.HAPPY_VILLAGER, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0);
			pousses++;
		}
		if (pousses == 0) {
			dire(cavalier, TextFormatting.GRAY + "Aucune plante à faire pousser autour de lui.");
			return false;
		}
		sw.spawnParticle(POLLEN, this.getPosX(), this.getPosYHeight(1.0), this.getPosZ(), 160, 5, 1.5, 5, 0.0);
		this.playSound(SoundEvents.BLOCK_COMPOSTER_READY, 3.0F, 0.7F);
		dire(cavalier, TextFormatting.GREEN + "Floraison ! " + pousses + (pousses > 1 ? " plantes ont poussé." : " plante a poussé."));
		return true;
	}

	@Override
	protected float getSoundPitch() {
		return 1.1F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}

	@Override
	protected float getSoundVolume() {
		return 1.4F;
	}
}
