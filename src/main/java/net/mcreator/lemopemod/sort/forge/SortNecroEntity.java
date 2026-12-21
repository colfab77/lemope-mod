package net.mcreator.lemopemod.sort.forge;

import net.minecraftforge.fml.network.NetworkHooks;

import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import javax.annotation.Nullable;

import java.util.Set;
import java.util.HashSet;

/**
 * Un sort de nécromancie dans le monde : orbe, cercle runique, pics d'os, chaînes, aura, éclat, ruban de sang.
 * Le comportement est dans {@link SortsNecro}, le dessin dans client/SortNecroRendu. Jamais sauvegardée.
 */
public class SortNecroEntity extends Entity {
	public static final int ORBE = 0, CERCLE = 1, PICS = 2, CHAINES = 3, AURA = 4, ECLAT = 5, RUBAN = 6;

	private static final DataParameter<Integer> FORME = EntityDataManager.createKey(SortNecroEntity.class, DataSerializers.VARINT);
	private static final DataParameter<Integer> GLYPHES = EntityDataManager.createKey(SortNecroEntity.class, DataSerializers.VARINT);
	private static final DataParameter<Integer> SUIT = EntityDataManager.createKey(SortNecroEntity.class, DataSerializers.VARINT);
	private static final DataParameter<Integer> VIE = EntityDataManager.createKey(SortNecroEntity.class, DataSerializers.VARINT);
	private static final DataParameter<Float> TAILLE = EntityDataManager.createKey(SortNecroEntity.class, DataSerializers.FLOAT);

	/** Côté serveur seulement. */
	@Nullable
	public ServerPlayerEntity lanceur;
	@Nullable
	public Recette recette;
	public final Set<Integer> touches = new HashSet<>();

	public SortNecroEntity(EntityType<? extends SortNecroEntity> type, World world) {
		super(type, world);
		this.noClip = true;
	}

	/** Crée la forme et la pose dans le monde. */
	public static SortNecroEntity poser(ServerPlayerEntity p, Recette r, int forme, Vector3d v, float taille, int vie, @Nullable Entity suivi,
			Vector3d vitesse) {
		SortNecroEntity e = new SortNecroEntity(ForgeObjets.sortType, p.world);
		e.setPosition(v.x, v.y, v.z);
		e.dataManager.set(FORME, forme);
		e.dataManager.set(GLYPHES, r.glyphes);
		e.dataManager.set(TAILLE, taille);
		e.dataManager.set(VIE, vie);
		e.dataManager.set(SUIT, suivi == null ? -1 : suivi.getEntityId());
		e.setMotion(vitesse);
		e.lanceur = p;
		e.recette = r;
		p.world.addEntity(e);
		return e;
	}

	@Override
	protected void registerData() {
		this.dataManager.register(FORME, 0);
		this.dataManager.register(GLYPHES, GlypheNecro.DE_BASE);
		this.dataManager.register(SUIT, -1);
		this.dataManager.register(VIE, 40);
		this.dataManager.register(TAILLE, 1F);
	}

	public int forme() {
		return this.dataManager.get(FORME);
	}

	public int glyphes() {
		return this.dataManager.get(GLYPHES);
	}

	public int vie() {
		return this.dataManager.get(VIE);
	}

	public float taille() {
		return this.dataManager.get(TAILLE);
	}

	@Nullable
	public Entity suivi() {
		int id = this.dataManager.get(SUIT);
		return id < 0 ? null : this.world.getEntityByID(id);
	}

	/** La couleur du sort : celle de son premier effet, ou du deuxième s'il y en a un (sinon l'or du nécromancien). */
	public GlypheNecro couleur(int n) {
		GlypheNecro g = new Recette(glyphes(), "-").effet(n);
		return g != null ? g : GlypheNecro.PUISSANCE;
	}

	@Override
	public void tick() {
		super.tick();
		int f = forme();
		Entity s = suivi();
		boolean colle = f == CHAINES || f == AURA;
		if (colle && s != null)
			this.setPosition(s.getPosX(), s.getPosY(), s.getPosZ());
		Vector3d avant = this.getPositionVec();
		if (f == ORBE) {
			Vector3d m = this.getMotion();
			this.setPosition(avant.x + m.x, avant.y + m.y, avant.z + m.z);
		}
		if (this.world.isRemote) {
			particules(f);
			return;
		}
		if (colle && (s == null || !s.isAlive()) || lanceur == null || recette == null || lanceur.hasDisconnected() || lanceur.world != this.world) {
			this.remove();
			return;
		}
		SortsNecro.tick(this, avant);
		if (this.isAlive() && this.ticksExisted >= vie())
			this.remove();
	}

	/** Très peu de particules : le visuel est dessiné, pas soufflé. */
	private void particules(int f) {
		if (this.ticksExisted % 2 != 0)
			return;
		GlypheNecro c = couleur(0);
		if (f == ORBE)
			this.world.addParticle(new RedstoneParticleData(c.r(), c.v(), c.b(), 1F), getPosX(), getPosY(), getPosZ(), 0, 0, 0);
		else if (f == CERCLE) {
			double a = this.rand.nextDouble() * Math.PI * 2, d = Math.sqrt(this.rand.nextDouble()) * taille();
			this.world.addParticle(this.rand.nextInt(3) == 0 ? ParticleTypes.SOUL : ParticleTypes.SMOKE, getPosX() + Math.cos(a) * d, getPosY() + 0.1,
					getPosZ() + Math.sin(a) * d, 0, 0.04, 0);
		}
	}

	@Override
	public boolean isInRangeToRenderDist(double d) {
		return d < 96 * 96;
	}

	@Override
	protected void readAdditional(CompoundNBT n) {
		this.remove();
	}

	@Override
	protected void writeAdditional(CompoundNBT n) {
	}

	@Override
	public boolean canBeCollidedWith() {
		return false;
	}

	@Override
	public boolean canBePushed() {
		return false;
	}

	@Override
	public boolean isImmuneToFire() {
		return true;
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}
}
