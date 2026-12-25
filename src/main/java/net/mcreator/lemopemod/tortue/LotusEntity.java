package net.mcreator.lemopemod.tortue;

import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Direction;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.magie.Ctx;

import javax.annotation.Nullable;

import java.util.Random;
import java.util.List;
import java.util.ArrayList;

/**
 * Le lotus geant du samourai. D'abord un abri ferme autour de son porteur ({@link #ABRI}), puis un jardin de fleurs au sol ({@link #JARDIN}).
 * Le jardin n'est qu'un dessin : aucun bloc du monde n'est change. Jamais sauvegarde.
 */
public class LotusEntity extends Entity {
	public static final int ABRI = 0, JARDIN = 1;
	public static final int ABRI_MAX = 100, JARDIN_MAX = 400;
	public static final float RAYON = 5.5F;
	private static final int RENFORTS_MAX = 4;

	private static final DataParameter<Integer> PORTEUR = EntityDataManager.createKey(LotusEntity.class, DataSerializers.VARINT);
	private static final DataParameter<Integer> PHASE = EntityDataManager.createKey(LotusEntity.class, DataSerializers.VARINT);
	private static final DataParameter<Integer> FLEUR = EntityDataManager.createKey(LotusEntity.class, DataSerializers.VARINT);

	/** Cote serveur : celui que le lotus protege. */
	@Nullable
	private ServerPlayerEntity maitre;
	private int renforts;
	/** Tics depuis le debut de la phase (compte des deux cotes). */
	private int depuis, phaseVue = ABRI;
	/** Cote client : 0 ouvert, 1 ferme. */
	private float fermeture, fermetureAvant;
	private List<Touffe> touffes;

	/** Une case du jardin : sa place par rapport au lotus et la fleur qui y pousse (-1 = de l'herbe seule). */
	public static final class Touffe {
		public final float x, y, z, distance, taille, angle, dx, dz;
		public final int fleur;

		Touffe(float x, float y, float z, int fleur, Random r) {
			this.x = x;
			this.y = y;
			this.z = z;
			this.distance = (float) Math.sqrt((x + 0.5) * (x + 0.5) + (z + 0.5) * (z + 0.5));
			this.fleur = fleur;
			this.taille = 0.75F + 0.35F * r.nextFloat();
			this.angle = 360 * r.nextFloat();
			this.dx = 0.3F + 0.4F * r.nextFloat();
			this.dz = 0.3F + 0.4F * r.nextFloat();
		}
	}

	public LotusEntity(EntityType<? extends LotusEntity> type, World w) {
		super(type, w);
		this.noClip = true;
		this.setNoGravity(true);
	}

	static LotusEntity refermer(ServerPlayerEntity p) {
		LotusEntity l = new LotusEntity(Samourai.LOTUS, p.world);
		l.maitre = p;
		l.dataManager.set(PORTEUR, p.getEntityId());
		l.setPosition(p.getPosX(), p.getPosY(), p.getPosZ());
		p.world.addEntity(l);
		l.son(SoundEvents.ITEM_ARMOR_EQUIP_ELYTRA, 1.2F, 0.6F);
		l.son(SoundEvents.BLOCK_BEACON_ACTIVATE, 0.5F, 1.7F);
		return l;
	}

	@Override
	protected void registerData() {
		this.dataManager.register(PORTEUR, -1);
		this.dataManager.register(PHASE, ABRI);
		this.dataManager.register(FLEUR, -1);
	}

	public int phase() {
		return this.dataManager.get(PHASE);
	}

	/** L'avalvivant depense pour ce jardin, ou null. */
	@Nullable
	public Avalvivant fleur() {
		int i = this.dataManager.get(FLEUR);
		return i < 0 ? null : Avalvivant.values()[i];
	}

	@Nullable
	public Entity porteur() {
		int id = this.dataManager.get(PORTEUR);
		return id < 0 ? null : this.world.getEntityByID(id);
	}

	@Nullable
	ServerPlayerEntity maitre() {
		return maitre;
	}

	public int depuis() {
		return depuis;
	}

	public float fermeture(float pt) {
		return fermetureAvant + (fermeture - fermetureAvant) * pt;
	}

	/** Le rayon du jardin en ce moment : il pousse vite, et se retire a la fin. */
	public float rayon(float pt) {
		if (phase() != JARDIN)
			return 0;
		float t = depuis + pt;
		float pousse = 1 - (float) Math.pow(1 - Math.min(1, t / 18F), 2);
		return RAYON * pousse * Math.max(0, Math.min(1, (JARDIN_MAX - t) / 25F));
	}

	@Override
	public void tick() {
		super.tick();
		if (phaseVue != phase()) {
			phaseVue = phase();
			depuis = 0;
		}
		depuis++;
		if (this.world.isRemote)
			tickClient();
		else if (maitre == null || !maitre.isAlive() || maitre.hasDisconnected() || maitre.world != this.world)
			this.remove();
		else if (phase() == ABRI)
			abriter();
		else if (depuis >= JARDIN_MAX)
			this.remove();
		else
			fleurir();
	}

	// ------------------------------------------------------------------ l'abri
	private void abriter() {
		this.setPosition(maitre.getPosX(), maitre.getPosY(), maitre.getPosZ());
		if (depuis >= ABRI_MAX || depuis > 5 && !maitre.isSneaking() || !Samourai.complete(maitre)) {
			ouvrir();
			return;
		}
		maitre.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 5, 4, false, false, false));
		// les ennemis perdent sa trace ; les boss, eux, attendent devant
		for (MobEntity m : this.world.getEntitiesWithinAABB(MobEntity.class, this.getBoundingBox().grow(24), m -> m.getAttackTarget() == maitre))
			if (AbriLotus.petit(m)) {
				m.setAttackTarget(null);
				m.setRevengeTarget(null);
				m.getNavigator().clearPath();
			}
	}

	private void ouvrir() {
		Avalvivant f = depenser(maitre);
		this.dataManager.set(FLEUR, f == null ? -1 : f.ordinal());
		this.dataManager.set(PHASE, JARDIN);
		AbriLotus.finir(this);
		if (f == Avalvivant.NOIR)
			AbriLotus.JARDINS_NOIRS.add(this);
		son(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 1F, 0.6F);
		son(SoundEvents.BLOCK_BEACON_POWER_SELECT, 0.6F, 1.6F);
		son(SoundEvents.BLOCK_GRASS_PLACE, 1.5F, 0.8F);
		Vector3d c = this.getPositionVec();
		for (LivingEntity x : autour(RAYON))
			if (ArmesSanctuaire.ennemi(maitre, x) && AbriLotus.petit(x))
				repousser(x, c, 0.9, 0.35);
		if (f == Avalvivant.BLEU) {
			Vector3d v = maitre.getLookVec();
			maitre.setMotion(v.x * 1.1, 1.25, v.z * 1.1);
			maitre.velocityChanged = true;
			maitre.fallDistance = 0;
			maitre.getPersistentData().putLong(AbriLotus.BOND, this.world.getGameTime() + 200);
			son(SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH, 0.8F, 1.3F);
		}
	}

	/** Prend un avalvivant dans la main gauche, sinon dans la barre d'objets. */
	@Nullable
	private static Avalvivant depenser(ServerPlayerEntity p) {
		Avalvivant f = Avalvivant.de(p.getHeldItemOffhand());
		ItemStack pile = p.getHeldItemOffhand();
		for (int i = 0; f == null && i < 9; i++) {
			pile = p.inventory.getStackInSlot(i);
			f = Avalvivant.de(pile);
		}
		if (f != null && !p.abilities.isCreativeMode)
			pile.shrink(1);
		return f;
	}

	// ------------------------------------------------------------------ le jardin
	private void fleurir() {
		Vector3d c = this.getPositionVec();
		for (LivingEntity x : autour(RAYON))
			if (AbriLotus.mort(x) && AbriLotus.petit(x) && Ctx.ennemi(maitre, x))
				repousser(x, c, 0.32, 0.08);
		Avalvivant f = fleur();
		if (f == null || depuis % 20 != 0)
			return;
		switch (f) {
			case JAUNE :
				for (LivingEntity x : autour(RAYON))
					if (Ctx.allie(maitre, x) && x.getHealth() < x.getMaxHealth()) {
						x.heal(1);
						particules(x, ParticleTypes.HEART, 1);
					}
				break;
			case VIOLET :
				for (LivingEntity x : autour(9))
					if (AbriLotus.mort(x) && AbriLotus.petit(x) && Ctx.ennemi(maitre, x)) {
						x.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 30, 6, false, false));
						particules(x, ParticleTypes.COMPOSTER, 6);
					}
				break;
			case ROUGE :
				for (LivingEntity x : autour(RAYON + 1.5))
					if (ArmesSanctuaire.ennemi(maitre, x)) {
						x.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, maitre), 2);
						x.setFire(3);
						particules(x, ParticleTypes.FLAME, 8);
					}
				break;
			case BLANCHE :
				for (LivingEntity x : autour(32))
					if (AbriLotus.mort(x) && Ctx.ennemi(maitre, x))
						x.addPotionEffect(new EffectInstance(Effects.GLOWING, 40, 0, false, false));
				break;
			default :
				break;
		}
	}

	/** Le jardin noir peut-il encore relever un mort ? */
	boolean relever() {
		return this.isAlive() && renforts++ < RENFORTS_MAX;
	}

	private List<LivingEntity> autour(double r) {
		return this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(r, Math.min(r, 6), r),
				x -> x.isAlive() && Math.pow(x.getPosX() - getPosX(), 2) + Math.pow(x.getPosZ() - getPosZ(), 2) < r * r);
	}

	private static void repousser(LivingEntity x, Vector3d c, double force, double haut) {
		Vector3d v = new Vector3d(x.getPosX() - c.x, 0, x.getPosZ() - c.z);
		v = v.lengthSquared() < 1.0E-3 ? new Vector3d(1, 0, 0) : v.normalize();
		x.setMotion(v.x * force, x.isOnGround() ? haut : x.getMotion().y, v.z * force);
		x.velocityChanged = true;
	}

	private void son(SoundEvent s, float volume, float ton) {
		this.world.playSound(null, getPosX(), getPosY(), getPosZ(), s, SoundCategory.PLAYERS, volume, ton);
	}

	private void particules(LivingEntity x, net.minecraft.particles.IParticleData p, int n) {
		((ServerWorld) this.world).spawnParticle(p, x.getPosX(), x.getPosYHeight(0.6), x.getPosZ(), n, 0.3, 0.4, 0.3, 0.01);
	}

	// ------------------------------------------------------------------ cote client : petales, herbe et poussieres de fleurs
	@OnlyIn(Dist.CLIENT)
	private void tickClient() {
		fermetureAvant = fermeture;
		fermeture = Math.max(0, Math.min(1, fermeture + (phase() == ABRI ? 0.11F : -0.14F)));
		if (phase() != JARDIN)
			return;
		Avalvivant f = fleur();
		int c = f == null ? 0xFA4CD6 : f.couleur;
		for (int i = 0; i < (depuis < 15 ? 8 : 1); i++) {
			double a = rand.nextDouble() * 2 * Math.PI, r = Math.sqrt(rand.nextDouble()) * rayon(0);
			world.addParticle(new RedstoneParticleData((c >> 16 & 255) / 255F, (c >> 8 & 255) / 255F, (c & 255) / 255F, 1), getPosX() + Math.cos(a) * r,
					getPosY() + 0.2 + rand.nextDouble() * 1.2, getPosZ() + Math.sin(a) * r, 0, 0.02, 0);
		}
	}

	/** Les cases du jardin, posees sur le relief autour du lotus (calcule une seule fois). */
	@OnlyIn(Dist.CLIENT)
	public List<Touffe> touffes() {
		if (touffes != null)
			return touffes;
		touffes = new ArrayList<>();
		BlockPos centre = new BlockPos(getPosX(), getPosY() + 0.1, getPosZ());
		Random r = new Random(centre.toLong());
		boolean avalvivant = fleur() != null;
		int bord = (int) Math.ceil(RAYON);
		for (int dx = -bord; dx <= bord; dx++)
			for (int dz = -bord; dz <= bord; dz++)
				for (int dy = 2; dy >= -4; dy--) {
					BlockPos q = centre.add(dx, dy, dz);
					if (!world.getBlockState(q.down()).isSolidSide(world, q.down(), Direction.UP) || world.getBlockState(q).isSolidSide(world, q, Direction.UP))
						continue;
					boolean libre = world.isAirBlock(q);
					int fleur = !libre || r.nextFloat() > 0.6F ? -1 : avalvivant && r.nextFloat() < 0.45F ? 6 + fleur().ordinal() : r.nextInt(6);
					touffes.add(new Touffe((float) (q.getX() - getPosX()), (float) (q.getY() - getPosY()), (float) (q.getZ() - getPosZ()), fleur, r));
					break;
				}
		return touffes;
	}

	@Override
	protected void readAdditional(CompoundNBT d) {
	}

	@Override
	protected void writeAdditional(CompoundNBT d) {
	}

	@Override
	public void remove() {
		super.remove();
		if (!this.world.isRemote)
			AbriLotus.finir(this);
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}
}
