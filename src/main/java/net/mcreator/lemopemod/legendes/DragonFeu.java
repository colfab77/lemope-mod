package net.mcreator.lemopemod.legendes;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.block.AbstractFireBlock;

import javax.annotation.Nullable;

/**
 * Le Dragon de Feu : geant des montagnes de braise. Il marche sur ses ailes, crache un torrent de flammes,
 * balaie ses ennemis d'un coup d'ailes enflamme et, en vol, fait pleuvoir des braises sous lui.
 * Il adore la viande cuite et les batons de blaze.
 */
public class DragonFeu extends DragonLegendaire {
	/** Souffle : attente avant le jet (le temps qu'il se gonfle), puis duree du jet. */
	protected int souffleAttente, souffleReste;
	private int frappeAttente;

	public DragonFeu(EntityType<? extends DragonFeu> type, World world) {
		super(type, world);
	}

	@Override
	public String nomFamilier() {
		return "Dragon de Feu";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.BLAZE_ROD)
			return 4;
		if (s.getItem() == Items.MAGMA_CREAM || s.getItem() == Items.BLAZE_POWDER)
			return 2;
		if (s.getItem() == Items.COOKED_BEEF || s.getItem() == Items.COOKED_PORKCHOP || s.getItem() == Items.COOKED_MUTTON
				|| s.getItem() == Items.COOKED_CHICKEN || s.getItem() == Items.COOKED_RABBIT)
			return 1;
		return 0;
	}

	@Override
	protected int confianceVoulue() {
		return 16;
	}

	@Override
	protected double hauteurSelle() {
		return 6.1;
	}

	@Override
	protected double avantSelle() {
		return 1.75;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return enVol ? new Vector3d(11, 6, 0) : new Vector3d(10.3, 7.6, 0);
	}

	@Override
	protected double vitesseVol() {
		return 1.25;
	}

	@Override
	protected double porteePouvoir() {
		return 28;
	}

	@Override
	public boolean isImmuneToFire() {
		return true;
	}

	// ------------------------------------------------------------ souffle de feu
	@Override
	protected void grandPouvoir(@Nullable LivingEntity cible) {
		if (this.souffleAttente > 0 || this.souffleReste > 0)
			return;
		this.recharge[1] = 140;
		action(1);
		this.souffleAttente = 16;
		sonElan();
	}

	/** Son au moment ou il prend son souffle. */
	protected void sonElan() {
		this.playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 3.0F, 0.6F);
	}

	protected void jet() {
		ServerWorld sw = (ServerWorld) this.world;
		Vector3d dir = viser(cibleSeul());
		Vector3d b = positionBouche(vole());
		double portee = porteeJet();
		for (double t = 0; t < portee; t += 0.9) {
			Vector3d p = b.add(dir.scale(t));
			double r = 0.2 + t * 0.075;
			particulesJet(sw, p, r, t);
		}
		if (this.souffleReste % 8 == 0)
			this.world.playSound(null, b.x, b.y, b.z, SoundEvents.ENTITY_BLAZE_SHOOT, this.getSoundCategory(), 3.0F, 0.5F);
		if (this.souffleReste % 4 != 0)
			return;
		AxisAlignedBB zone = new AxisAlignedBB(b, b.add(dir.scale(portee))).grow(6);
		for (LivingEntity c : this.world.getEntitiesWithinAABB(LivingEntity.class, zone)) {
			if (c == this || estAmi(c) || this.isPassenger(c))
				continue;
			Vector3d vers = c.getPositionVec().add(0, c.getHeight() / 2, 0).subtract(b);
			double t = vers.dotProduct(dir);
			if (t < 0 || t > portee)
				continue;
			if (vers.subtract(dir.scale(t)).length() > 2.0 + t * 0.11 + c.getWidth() / 2)
				continue;
			toucheJet(c);
		}
		effetBlocsJet(b, dir, portee);
	}

	/** Longueur du jet : 15 blocs de plus que la portee ou il decide de cracher (retour de test du 7 decembre). */
	protected double porteeJet() {
		return porteePouvoir() + 15;
	}

	/** Particules d'un point du jet (t = distance a la bouche, r = largeur). */
	protected void particulesJet(ServerWorld sw, Vector3d p, double r, double t) {
		sw.spawnParticle(ParticleTypes.FLAME, p.x, p.y, p.z, 3, r, r, r, 0.02);
		if (((int) (t * 10)) % 27 == 0)
			sw.spawnParticle(ParticleTypes.LARGE_SMOKE, p.x, p.y, p.z, 1, r, r, r, 0.01);
		if (((int) (t * 10)) % 45 == 0)
			sw.spawnParticle(ParticleTypes.LAVA, p.x, p.y, p.z, 1, r, r, r, 0.0);
	}

	/** Ce que le jet fait a une creature touchee (toutes les 4 ticks). */
	protected void toucheJet(LivingEntity c) {
		if (c.attackEntityFrom(DamageSource.causeMobDamage(this).setFireDamage(), 7))
			c.setFire(6);
	}

	/** Ce que le jet fait aux blocs. */
	protected void effetBlocsJet(Vector3d b, Vector3d dir, double portee) {
		// sauvage seulement : il met le feu au sol au bout du jet (un dragon apprivoise ne brule pas ta maison)
		if (!isTamed() && this.souffleReste % 8 == 0 && net.minecraftforge.event.ForgeEventFactory.getMobGriefingEvent(this.world, this)) {
			BlockPos p = new BlockPos(b.add(dir.scale(portee * (0.5 + this.rand.nextDouble() * 0.5))));
			for (int dy = 0; dy > -6; dy--) {
				BlockPos q = p.add(0, dy, 0);
				if (this.world.isAirBlock(q) && this.world.getBlockState(q.down()).isSolid()) {
					this.world.setBlockState(q, AbstractFireBlock.getFireForPlacement(this.world, q));
					break;
				}
			}
		}
	}

	// ------------------------------------------------------------ coup d'ailes enflamme (au sol)
	private void frappeAilesImpact() {
		ServerWorld sw = (ServerWorld) this.world;
		Vector3d av = avant();
		Vector3d centre = this.getPositionVec().add(av.scale(porteeFrappe() * 5 / 9)).add(0, 1, 0);
		particulesFrappe(sw, centre);
		this.world.playSound(null, centre.x, centre.y, centre.z, sonFrappe(), this.getSoundCategory(), 4.0F, 0.6F);
		for (LivingEntity c : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(porteeFrappe(), 3, porteeFrappe()))) {
			if (c == this || estAmi(c) || this.isPassenger(c))
				continue;
			Vector3d vers = c.getPositionVec().subtract(this.getPositionVec());
			if (!frappeTournante() && vers.x * av.x + vers.z * av.z < -2)
				continue;
			if (toucheFrappe(c)) {
				c.applyKnockback(pousseeFrappe(), -vers.x, -vers.z);
				c.setMotion(c.getMotion().add(0, pousseeFrappe() * 0.2, 0));
			}
		}
	}

	/** Portee de la frappe autour de lui. */
	protected double porteeFrappe() {
		return 9;
	}

	protected float pousseeFrappe() {
		return 2.5F;
	}

	/** Seul, il frappe autour de lui quand un ennemi est colle a lui. */
	protected boolean frappeSeul() {
		return true;
	}

	/** La frappe touche aussi derriere lui (balayage de queue). */
	protected boolean frappeTournante() {
		return false;
	}

	protected net.minecraft.util.SoundEvent sonFrappe() {
		return SoundEvents.ENTITY_ENDER_DRAGON_FLAP;
	}

	protected void particulesFrappe(ServerWorld sw, Vector3d centre) {
		sw.spawnParticle(ParticleTypes.FLAME, centre.x, centre.y, centre.z, 120, 4, 1, 4, 0.15);
		sw.spawnParticle(ParticleTypes.CLOUD, centre.x, centre.y, centre.z, 40, 4, 0.5, 4, 0.2);
	}

	protected boolean toucheFrappe(LivingEntity c) {
		if (!c.attackEntityFrom(DamageSource.causeMobDamage(this).setFireDamage(), 10))
			return false;
		c.setFire(4);
		return true;
	}

	// ------------------------------------------------------------ pluie de braises (en vol)
	@Override
	protected void pouvoirVol(@Nullable LivingEntity cible) {
		this.recharge[2] = 50;
		action(4);
		ServerWorld sw = (ServerWorld) this.world;
		Vector3d c = this.getPositionVec();
		this.world.playSound(null, c.x, c.y, c.z, SoundEvents.ENTITY_ENDER_DRAGON_FLAP, this.getSoundCategory(), 4.0F, 0.7F);
		particulesPluie(sw, c);
		for (LivingEntity e : this.world.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(c.x - 7, c.y - 24, c.z - 7, c.x + 7, c.y, c.z + 7))) {
			if (e == this || estAmi(e) || this.isPassenger(e))
				continue;
			touchePluie(e);
		}
	}

	protected void particulesPluie(ServerWorld sw, Vector3d c) {
		for (int k = 0; k < 30; k++)
			sw.spawnParticle(ParticleTypes.FLAME, c.x, c.y - k * 0.8, c.z, 12, 3 + k * 0.1, 0.3, 3 + k * 0.1, 0.05);
		sw.spawnParticle(ParticleTypes.LAVA, c.x, c.y - 2, c.z, 30, 4, 4, 4, 0.0);
	}

	protected void touchePluie(LivingEntity e) {
		if (e.attackEntityFrom(DamageSource.causeMobDamage(this).setFireDamage(), 9))
			e.setFire(6);
	}

	/** Fumee (ou givre) qui sort des naseaux. */
	protected void haleine(ServerWorld sw, Vector3d b) {
		sw.spawnParticle(ParticleTypes.SMOKE, b.x, b.y + 0.4, b.z, 2, 0.2, 0.1, 0.2, 0.01);
	}

	@Override
	protected void tickPouvoirs() {
		if (this.souffleAttente > 0 && --this.souffleAttente == 0)
			this.souffleReste = 38;
		if (this.souffleReste > 0) {
			this.souffleReste--;
			jet();
		}
		if (this.frappeAttente > 0 && --this.frappeAttente == 0)
			frappeAilesImpact();
		// seul et au sol : si un ennemi est colle a lui, coup d'ailes
		LivingEntity cible = cibleSeul();
		if (frappeSeul() && !this.isBeingRidden() && !vole() && cible != null && this.recharge[2] <= 0 && this.getDistance(cible) < Math.min(7, porteeFrappe() + 1) && this.frappeAttente == 0) {
			this.recharge[2] = 120;
			this.frappeAttente = 14;
			action(2);
		}
		// fumee aux naseaux
		if (this.ticksExisted % 10 == 0) {
			Vector3d b = positionBouche(vole());
			haleine((ServerWorld) this.world, b);
		}
	}

	@Override
	public net.minecraft.util.SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_ENDER_DRAGON_GROWL;
	}

	@Override
	protected float getSoundPitch() {
		return 0.75F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}

	@Override
	public int getTalkInterval() {
		return 500;
	}

	@Override
	public net.minecraft.util.SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_ENDER_DRAGON_HURT;
	}

	@Override
	public net.minecraft.util.SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_ENDER_DRAGON_DEATH;
	}

	@Override
	protected float getSoundVolume() {
		return 2.5F;
	}
}
