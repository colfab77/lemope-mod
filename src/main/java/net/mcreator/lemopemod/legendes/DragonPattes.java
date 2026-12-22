package net.mcreator.lemopemod.legendes;

import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;

import java.util.Random;

/**
 * Base des dragons a pattes : dragon de terre, dragon de lumiere, dragon fleur, Tarasque, petit dragon nocturne, petit dragon lent,
 * dragonnet d'epaule ; et des creatures toujours en vol (DragonVolant).
 * Ils partagent le souffle et la frappe du Dragon de Feu (chacun avec ses effets), epousent la pente du terrain,
 * et ont une capacite propre que le cavalier lance avec la touche V. Ils apparaissent seuls, tres rarement.
 * Modeles et animations : outils/serpents/fabriquer_dragons.py.
 */
public abstract class DragonPattes extends DragonFeu {
	/** Duree de l'animation de mort (ticks). */
	private static final int MORT = 38;
	private int capaciteAttente;

	protected DragonPattes(EntityType<? extends DragonPattes> type, World world) {
		super(type, world);
	}

	/** Une seule robe pour l'instant, celle qui a ete validee. */
	@Override
	protected int pelages() {
		return 1;
	}

	@Override
	protected boolean suitPente() {
		return true;
	}

	@Override
	protected boolean peutVoler() {
		return false;
	}

	/** Sauvage, il compte dans la limite d'animaux du monde (sinon ils s'accumuleraient) ; il ne disparait pas pour autant. */
	@Override
	public boolean isNoDespawnRequired() {
		return isTamed();
	}

	/** Une chance sur huit, sous le ciel, sur un sol solide, et jamais deux dragons sauvages dans le meme coin. */
	public static <T extends DragonPattes> boolean peutApparaitre(EntityType<T> type, IServerWorld world, SpawnReason raison, BlockPos pos, Random rand) {
		return rand.nextInt(8) == 0 && world.getBlockState(pos.down()).getMaterial().isSolid() && world.canSeeSky(pos)
				&& world.getEntitiesWithinAABB(DragonPattes.class, new AxisAlignedBB(pos).grow(96), d -> !d.isTamed()).isEmpty();
	}

	@Override
	protected void onDeathUpdate() {
		if (++this.deathTime < MORT)
			return;
		this.remove();
		for (int i = 0; i < 40; i++)
			this.world.addParticle(ParticleTypes.POOF, this.getPosXRandom(1.2), this.getPosYRandom(), this.getPosZRandom(1.2), this.rand.nextGaussian() * 0.02,
					this.rand.nextGaussian() * 0.02, this.rand.nextGaussian() * 0.02);
	}

	// ------------------------------------------------------------ capacite du cavalier (touche V)
	/** Temps de repos de la capacite, en ticks. */
	protected abstract int reposCapacite();

	/** Lance la capacite (cote serveur). Renvoie faux si elle n'a rien fait : pas de temps de repos. */
	protected abstract boolean lancerCapacite(PlayerEntity cavalier);

	@Override
	public void capacite(PlayerEntity cavalier) {
		if (this.world.isRemote || !this.isBeingRidden())
			return;
		if (this.capaciteAttente > 0) {
			dire(cavalier, TextFormatting.GRAY + nomFamilier() + " reprend des forces (" + (this.capaciteAttente / 20 + 1) + " s)");
			return;
		}
		if (lancerCapacite(cavalier))
			this.capaciteAttente = reposCapacite();
	}

	@Override
	protected void tickPouvoirs() {
		super.tickPouvoirs();
		if (this.capaciteAttente > 0)
			this.capaciteAttente--;
	}

	/** Amis a portee : lui, son cavalier, et ses allies s'il est apprivoise. */
	protected java.util.List<LivingEntity> amis(double portee) {
		return this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(portee),
				e -> e == this || this.isPassenger(e) || (isTamed() && estAmi(e)));
	}

	// ------------------------------------------------------------ sons
	@Override
	public SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_RAVAGER_AMBIENT;
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_RAVAGER_HURT;
	}

	@Override
	public SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_RAVAGER_DEATH;
	}
}
