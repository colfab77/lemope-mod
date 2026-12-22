package net.mcreator.lemopemod.legendes;

import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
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
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.nbt.CompoundNBT;

import javax.annotation.Nullable;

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

	/** Cote d'un domaine, et du repaire qu'il contient (en blocs). */
	private static final int DOMAINE = 384, REPAIRE = 64;
	/** Pas deux dragons sauvages a moins de cette distance. */
	public static final double ECART = 192;
	/** Marque d'un dragon pose par un oeuf ou une commande : il n'est jamais en surnombre. */
	public static final String POSE = "LemopeDragonPose";

	/**
	 * Le monde est decoupe en domaines de 384 blocs, chacun avec un seul repaire de 64 blocs tire au sort : un dragon sauvage n'apparait que la.
	 * Le poids des biomes ne suffit pas (certains n'ont presque pas d'autres animaux), et pendant la creation du terrain
	 * la recherche de voisins ne trouve jamais rien : c'est le repaire qui les limite.
	 */
	public static <T extends DragonPattes> boolean peutApparaitre(EntityType<T> type, IServerWorld world, SpawnReason raison, BlockPos pos, Random rand) {
		return rand.nextInt(raison == SpawnReason.CHUNK_GENERATION ? 8 : 30) == 0 && repaire(world.getWorld().getSeed(), pos)
				&& world.getBlockState(pos.down()).getMaterial().isSolid() && world.canSeeSky(pos)
				&& world.getEntitiesWithinAABB(DragonPattes.class, new AxisAlignedBB(pos).grow(ECART), d -> !d.isTamed()).isEmpty();
	}

	/** Vrai si cette position est dans le repaire de son domaine. Les grands serpents ont les leurs (autre graine). */
	public static boolean repaire(long graine, BlockPos pos) {
		int dx = Math.floorDiv(pos.getX(), DOMAINE), dz = Math.floorDiv(pos.getZ(), DOMAINE);
		Random r = new Random(graine ^ dx * 341873128712L ^ dz * 132897987541L);
		r.nextInt();
		int cases = DOMAINE / REPAIRE;
		return Math.floorMod(pos.getX(), DOMAINE) / REPAIRE == r.nextInt(cases) && Math.floorMod(pos.getZ(), DOMAINE) / REPAIRE == r.nextInt(cases);
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulte, SpawnReason raison, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT nbt) {
		if (raison != SpawnReason.NATURAL && raison != SpawnReason.CHUNK_GENERATION)
			this.getPersistentData().putBoolean(POSE, true);
		return super.onInitialSpawn(world, difficulte, raison, data, nbt);
	}

	/** Un sauvage que personne n'a approche s'en va s'il y en a deja un autre dans le coin : cela eclaircit les mondes deja peuples. */
	private boolean enSurnombre() {
		if (isTamed() || aConfiance() || this.hasCustomName() || this.getLeashed() || this.isBeingRidden() || this.isPassenger()
				|| this.getAttackTarget() != null || this.getPersistentData().getBoolean(POSE))
			return false;
		PlayerEntity proche = this.world.getClosestPlayer(this, -1);
		return proche != null && this.getDistanceSq(proche) > 48 * 48
				&& !this.world.getEntitiesWithinAABB(DragonPattes.class, this.getBoundingBox().grow(ECART), d -> d != this && d.isAlive() && !d.isTamed()).isEmpty();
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
		if (!this.world.isRemote && this.ticksExisted % 200 == 100 && enSurnombre())
			this.remove();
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
