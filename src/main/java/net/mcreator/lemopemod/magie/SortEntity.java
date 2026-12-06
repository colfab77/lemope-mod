package net.mcreator.lemopemod.magie;

import net.minecraftforge.fml.network.NetworkHooks;

import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import javax.annotation.Nullable;

/**
 * L'entité qui représente un sort dans le monde : un orbe qui vole, un cercle runique au sol, une colonne,
 * un rayon, une créature faite de blocs (golem, ent, sentinelle), une nappe (vague, mur de flammes),
 * une bulle autour d'un monstre, une aura autour du lanceur, des ailes, un souffle.
 * Le comportement (dégâts, effets) est dans SortsTick ; le dessin dans client/SortRendu.
 * Elle n'est jamais sauvegardée : un sort ne survit pas à un rechargement du monde.
 */
public class SortEntity extends Entity {
	public static final int ORBE = 0, CERCLE = 1, COLONNE = 2, RAYON = 3, CREATURE = 4, NAPPE = 5, BULLE = 6, AURA = 7, AILES = 8, SOUFFLE = 9;

	private static final DataParameter<Integer> SORT = EntityDataManager.createKey(SortEntity.class, DataSerializers.VARINT);
	private static final DataParameter<Integer> FORME = EntityDataManager.createKey(SortEntity.class, DataSerializers.VARINT);
	private static final DataParameter<Integer> SUIT = EntityDataManager.createKey(SortEntity.class, DataSerializers.VARINT);
	private static final DataParameter<Integer> BLOC = EntityDataManager.createKey(SortEntity.class, DataSerializers.VARINT);
	private static final DataParameter<Integer> VIE = EntityDataManager.createKey(SortEntity.class, DataSerializers.VARINT);
	private static final DataParameter<Integer> FRAPPE = EntityDataManager.createKey(SortEntity.class, DataSerializers.VARINT);
	private static final DataParameter<Float> TAILLE = EntityDataManager.createKey(SortEntity.class, DataSerializers.FLOAT);
	private static final DataParameter<Float> FX = EntityDataManager.createKey(SortEntity.class, DataSerializers.FLOAT);
	private static final DataParameter<Float> FY = EntityDataManager.createKey(SortEntity.class, DataSerializers.FLOAT);
	private static final DataParameter<Float> FZ = EntityDataManager.createKey(SortEntity.class, DataSerializers.FLOAT);

	/** Côté serveur : le lanceur, la puissance, et des compteurs libres pour le comportement du sort. */
	@Nullable
	public ServerPlayerEntity lanceur;
	public float puissance = 1F;
	public Vector3d vitesse = Vector3d.ZERO;
	public int compteur;
	public final java.util.Set<Integer> touches = new java.util.HashSet<>();

	public SortEntity(EntityType<? extends SortEntity> type, World world) {
		super(type, world);
		this.noClip = true;
	}

	public static SortEntity creer(World w, Sort s, int forme, double x, double y, double z, float taille, int vie) {
		SortEntity e = new SortEntity(MagieObjets.sortType, w);
		e.setPosition(x, y, z);
		e.dataManager.set(SORT, s.ordinal());
		e.dataManager.set(FORME, forme);
		e.dataManager.set(TAILLE, taille);
		e.dataManager.set(VIE, vie);
		return e;
	}

	@Override
	protected void registerData() {
		this.dataManager.register(SORT, 0);
		this.dataManager.register(FORME, 0);
		this.dataManager.register(SUIT, -1);
		this.dataManager.register(BLOC, 0);
		this.dataManager.register(VIE, 100);
		this.dataManager.register(FRAPPE, -100);
		this.dataManager.register(TAILLE, 1F);
		this.dataManager.register(FX, 0F);
		this.dataManager.register(FY, 0F);
		this.dataManager.register(FZ, 0F);
	}

	public Sort sort() {
		Sort s = Sort.de(this.dataManager.get(SORT));
		return s != null ? s : Sort.TRAIT_FLAMME;
	}

	public int forme() {
		return this.dataManager.get(FORME);
	}

	public float taille() {
		return this.dataManager.get(TAILLE);
	}

	public void taille(float t) {
		this.dataManager.set(TAILLE, t);
	}

	public int vie() {
		return this.dataManager.get(VIE);
	}

	public void vie(int v) {
		this.dataManager.set(VIE, v);
	}

	/** L'entité que le sort suit (le lanceur pour une aura, le monstre pour une bulle, la cible d'un rayon). */
	@Nullable
	public Entity suivi() {
		int id = this.dataManager.get(SUIT);
		return id < 0 ? null : this.world.getEntityByID(id);
	}

	public SortEntity suivre(Entity e) {
		this.dataManager.set(SUIT, e == null ? -1 : e.getEntityId());
		return this;
	}

	public BlockState bloc() {
		return Block.getStateById(this.dataManager.get(BLOC));
	}

	public SortEntity bloc(BlockState s) {
		this.dataManager.set(BLOC, Block.getStateId(s));
		return this;
	}

	/** Le bout d'un rayon (position absolue). */
	public Vector3d fin() {
		return new Vector3d(this.dataManager.get(FX), this.dataManager.get(FY), this.dataManager.get(FZ));
	}

	public SortEntity fin(Vector3d v) {
		this.dataManager.set(FX, (float) v.x);
		this.dataManager.set(FY, (float) v.y);
		this.dataManager.set(FZ, (float) v.z);
		return this;
	}

	/** Pour l'animation des créatures : le moment du dernier coup porté. */
	public int frappe() {
		return this.dataManager.get(FRAPPE);
	}

	public void frapper() {
		this.dataManager.set(FRAPPE, this.ticksExisted);
	}

	public SortEntity lancePar(ServerPlayerEntity p, float puissance) {
		this.lanceur = p;
		this.puissance = puissance;
		return this;
	}

	public SortEntity vitesse(Vector3d v) {
		this.vitesse = v;
		this.setMotion(v);
		return this;
	}

	@Override
	public void tick() {
		super.tick();
		Entity s = suivi();
		int f = forme();
		if (s != null && (f == AURA || f == AILES || f == BULLE || f == SOUFFLE))
			this.setPosition(s.getPosX(), s.getPosY() + (f == BULLE ? s.getHeight() / 2 : 0), s.getPosZ());
		else if (f != RAYON) {
			Vector3d m = this.getMotion();
			if (m.lengthSquared() > 0)
				this.setPosition(this.getPosX() + m.x, this.getPosY() + m.y, this.getPosZ() + m.z);
		}
		if (this.world.isRemote) {
			SortsParticules.tick(this);
			return;
		}
		if ((f == AURA || f == AILES || f == BULLE || f == SOUFFLE) && (s == null || !s.isAlive())) {
			this.remove();
			return;
		}
		if (this.lanceur != null && (!this.lanceur.isAlive() || this.lanceur.world != this.world) && f != CERCLE) {
			this.remove();
			return;
		}
		SortsTick.tick(this);
		if (this.isAlive() && this.ticksExisted >= vie())
			this.remove();
	}

	@Override
	public boolean isInRangeToRenderDist(double d) {
		return d < 128 * 128;
	}

	@Override
	protected void readAdditional(CompoundNBT n) {
		// un sort ne se sauvegarde pas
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

	public boolean estLanceur(Entity e) {
		return e == this.lanceur || (e instanceof PlayerEntity && this.lanceur != null && e.getUniqueID().equals(this.lanceur.getUniqueID()));
	}
}
