package net.mcreator.lemopemod.magie;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.IParticleData;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.item.ArmorStandEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;

import javax.annotation.Nullable;

import java.util.List;
import java.util.UUID;

/** Tout ce qu'un sort a besoin de savoir au moment où il est lancé, et les petits outils communs. */
public final class Ctx {
	public final ServerPlayerEntity p;
	public final ServerWorld w;
	public final Sort s;
	/** Puissance de l'élément ici (météo, lumière, biome...). */
	public final float f;
	/** Message si le sort échoue (pas de mana dépensé). */
	public String raison;

	public Ctx(ServerPlayerEntity p, Sort s, float f) {
		this.p = p;
		this.w = (ServerWorld) p.world;
		this.s = s;
		this.f = f;
	}

	public boolean echec(String raison) {
		this.raison = raison;
		return false;
	}

	public Vector3d oeil() {
		return p.getEyePosition(1F);
	}

	public Vector3d regard() {
		return p.getLookVec();
	}

	/** Le bloc visé (null si rien à portée). */
	@Nullable
	public BlockRayTraceResult bloc(double portee) {
		Vector3d a = oeil(), b = a.add(regard().scale(portee));
		BlockRayTraceResult r = w.rayTraceBlocks(new RayTraceContext(a, b, RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, p));
		return r.getType() == RayTraceResult.Type.BLOCK ? r : null;
	}

	/** Le bloc visé en comptant les petits blocs sans collision (pousses, cultures, leviers, boutons). */
	@Nullable
	public BlockRayTraceResult blocVise(double portee) {
		Vector3d a = oeil(), b = a.add(regard().scale(portee));
		BlockRayTraceResult r = w.rayTraceBlocks(new RayTraceContext(a, b, RayTraceContext.BlockMode.OUTLINE, RayTraceContext.FluidMode.NONE, p));
		return r.getType() == RayTraceResult.Type.BLOCK ? r : null;
	}

	/**
	 * Le bloc visé qui convient (levier, pousse...), avec de la marge : si le regard le frôle à moins de 2,5 blocs, on le prend quand même.
	 * C'est plus agréable que de devoir viser un bouton au pixel près.
	 */
	@Nullable
	public BlockRayTraceResult blocVise(double portee, java.util.function.Predicate<BlockState> ok) {
		BlockRayTraceResult r = blocVise(portee);
		if (r != null && ok.test(w.getBlockState(r.getPos())))
			return r;
		Vector3d a = oeil(), d = regard();
		double lim = r != null ? Math.min(portee, a.distanceTo(r.getHitVec()) + 1.5) : portee;
		Vector3d b = a.add(d.scale(lim));
		BlockPos meilleur = null;
		double score = 6.25; // 2,5 blocs d'écart au plus (au carré)
		for (BlockPos q : BlockPos.getAllInBoxMutable(new BlockPos(Math.min(a.x, b.x) - 2, Math.min(a.y, b.y) - 2, Math.min(a.z, b.z) - 2),
				new BlockPos(Math.max(a.x, b.x) + 2, Math.max(a.y, b.y) + 2, Math.max(a.z, b.z) + 2))) {
			Vector3d c = new Vector3d(q.getX() + 0.5, q.getY() + 0.5, q.getZ() + 0.5);
			double t = c.subtract(a).dotProduct(d);
			if (t < 0.5 || t > lim)
				continue;
			double e = c.squareDistanceTo(a.add(d.scale(t)));
			if (e < score && ok.test(w.getBlockState(q))) {
				score = e;
				meilleur = q.toImmutable();
			}
		}
		if (meilleur == null)
			return null;
		Vector3d c = new Vector3d(meilleur.getX() + 0.5, meilleur.getY() + 0.5, meilleur.getZ() + 0.5);
		return new BlockRayTraceResult(c, net.minecraft.util.Direction.UP, meilleur, false);
	}

	/** Le point visé : le bloc touché, ou le bout de la portée. */
	public Vector3d point(double portee) {
		BlockRayTraceResult r = bloc(portee);
		return r != null ? r.getHitVec() : oeil().add(regard().scale(portee));
	}

	/** La créature visée, en ligne de vue (un peu de marge pour viser facilement). */
	@Nullable
	public LivingEntity cible(double portee) {
		return cible(portee, x -> x != p && x.isAlive() && !(x instanceof ArmorStandEntity));
	}

	@Nullable
	public LivingEntity cibleEnnemie(double portee) {
		return cible(portee, x -> ennemi(p, x));
	}

	@Nullable
	public LivingEntity cible(double portee, java.util.function.Predicate<LivingEntity> filtre) {
		Vector3d a = oeil(), dir = regard();
		BlockRayTraceResult mur = bloc(portee);
		double max = mur != null ? mur.getHitVec().distanceTo(a) : portee;
		LivingEntity mieux = null;
		double meilleur = Double.MAX_VALUE;
		AxisAlignedBB zone = p.getBoundingBox().expand(dir.scale(max)).grow(1.5);
		for (LivingEntity e : w.getEntitiesWithinAABB(LivingEntity.class, zone, filtre::test)) {
			Vector3d centre = e.getPositionVec().add(0, e.getHeight() / 2, 0);
			Vector3d v = centre.subtract(a);
			double le_long = v.dotProduct(dir);
			if (le_long < 0 || le_long > max + 1)
				continue;
			double ecart = v.subtract(dir.scale(le_long)).length();
			double tolerance = Math.max(0.9, e.getWidth() * 0.7) + le_long * 0.03;
			if (ecart < tolerance && le_long < meilleur) {
				meilleur = le_long;
				mieux = e;
			}
		}
		return mieux;
	}

	/**
	 * Une cible : toute créature vivante, sauf le joueur et les autres joueurs, ses bêtes apprivoisées, ses invocations, sa monture,
	 * et les villageois et golems de fer tant qu'ils ne l'attaquent pas.
	 */
	public static boolean ennemi(PlayerEntity p, Entity x) {
		if (!(x instanceof LivingEntity) || !x.isAlive() || x == p || x instanceof PlayerEntity || x instanceof ArmorStandEntity)
			return false;
		if (x instanceof SortEntity)
			return false;
		if (x instanceof TameableEntity && ((TameableEntity) x).isTamed())
			return false;
		if (x instanceof net.minecraft.entity.passive.horse.AbstractHorseEntity && ((net.minecraft.entity.passive.horse.AbstractHorseEntity) x).isTame())
			return false;
		if (net.mcreator.lemopemod.invocation.Invocations.estAmi(x))
			return false;
		UUID maitre = x.getPersistentData().hasUniqueId(net.mcreator.lemopemod.invocation.Invocations.MAITRE)
				? x.getPersistentData().getUniqueId(net.mcreator.lemopemod.invocation.Invocations.MAITRE)
				: null;
		if (maitre != null && maitre.equals(p.getUniqueID()))
			return false;
		for (Entity passager : x.getPassengers())
			if (passager == p)
				return false;
		if (x instanceof IMob)
			return true;
		boolean attaque = x instanceof MobEntity && ((MobEntity) x).getAttackTarget() == p;
		if (x instanceof net.minecraft.entity.merchant.villager.AbstractVillagerEntity || x instanceof net.minecraft.entity.passive.IronGolemEntity)
			return attaque;
		return true;
	}

	/** Un allié à soigner : un joueur, une bête apprivoisée, une invocation. */
	public static boolean allie(PlayerEntity p, Entity x) {
		if (!(x instanceof LivingEntity) || !x.isAlive())
			return false;
		if (x instanceof PlayerEntity)
			return true;
		if (x instanceof TameableEntity && ((TameableEntity) x).isTamed())
			return true;
		return net.mcreator.lemopemod.invocation.Invocations.estAmi(x);
	}

	public List<LivingEntity> ennemis(Vector3d c, double r) {
		return w.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(c, c).grow(r), x -> ennemi(p, x) && x.getDistanceSq(c) <= r * r);
	}

	public List<LivingEntity> allies(Vector3d c, double r) {
		return w.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(c, c).grow(r), x -> allie(p, x) && x.getDistanceSq(c) <= r * r);
	}

	public DamageSource source() {
		return DamageSource.causeIndirectMagicDamage(p, p);
	}

	public void blesser(LivingEntity e, float degats) {
		blesser(p, e, degats);
	}

	public static void blesser(ServerPlayerEntity p, LivingEntity e, float degats) {
		e.hurtResistantTime = 0;
		e.attackEntityFrom(DamageSource.causeIndirectMagicDamage(p, p), degats);
	}

	public void repousser(Entity e, Vector3d depuis, double force, double haut) {
		Vector3d d = e.getPositionVec().subtract(depuis);
		d = new Vector3d(d.x, 0, d.z);
		if (d.lengthSquared() < 1e-4)
			d = regard();
		d = d.normalize().scale(force);
		e.setMotion(e.getMotion().add(d.x, haut, d.z));
		e.velocityChanged = true;
	}

	public void particules(IParticleData type, Vector3d v, int n, double dx, double dy, double dz, double vitesse) {
		w.spawnParticle(type, v.x, v.y, v.z, n, dx, dy, dz, vitesse);
	}

	public void son(SoundEvent son, Vector3d v, float volume, float ton) {
		w.playSound(null, v.x, v.y, v.z, son, SoundCategory.PLAYERS, volume, ton);
	}

	/** Le bloc du sol sous un point : il donne sa matière aux murs, piliers, golems. */
	public BlockState matiere(BlockPos pos) {
		for (int i = 0; i < 4; i++) {
			BlockState s = w.getBlockState(pos.down(i));
			if (!s.isAir() && s.isSolid() && w.getTileEntity(pos.down(i)) == null) {
				if (s.getBlock() == Blocks.GRASS_BLOCK || s.getBlock() == Blocks.FARMLAND || s.getBlock() == Blocks.GRASS_PATH
						|| s.getBlock() == Blocks.MYCELIUM || s.getBlock() == Blocks.PODZOL)
					return Blocks.DIRT.getDefaultState();
				if (s.getBlock() == Blocks.STONE)
					return Blocks.COBBLESTONE.getDefaultState();
				if (s.getBlock() == Blocks.SAND)
					return Blocks.SANDSTONE.getDefaultState();
				if (s.getBlock() == Blocks.RED_SAND)
					return Blocks.RED_SANDSTONE.getDefaultState();
				if (s.getBlock() == net.mcreator.lemopemod.deco.BlocsPeuples.BLOCS.get("sable_rouille"))
					return net.mcreator.lemopemod.deco.BlocsPeuples.BLOCS.get("gres_rouille").getDefaultState();
				if (s.getBlock() == net.mcreator.lemopemod.deco.BlocsPeuples.BLOCS.get("sable_dunes"))
					return net.mcreator.lemopemod.deco.BlocsPeuples.BLOCS.get("gres_dunes").getDefaultState();
				if (s.getBlock() == Blocks.GRAVEL || s.getBlock() == Blocks.SOUL_SAND)
					return s;
				if (!matiereSure(s))
					return Blocks.COBBLESTONE.getDefaultState();
				if (s.isNormalCube(w, pos.down(i)) && matiereSure(s))
					return s;
			}
		}
		return Blocks.COBBLESTONE.getDefaultState();
	}

	/** Seuls les blocs communs du sol servent de matière (jamais un minerai ni un bloc précieux). */
	public static boolean matiereSure(BlockState s) {
		net.minecraft.block.Block b = s.getBlock();
		if (Sorts.estMinerai(s) || s.isIn(net.minecraftforge.common.Tags.Blocks.ORES) || s.isIn(net.minecraftforge.common.Tags.Blocks.STORAGE_BLOCKS))
			return false;
		return net.mcreator.lemopemod.deco.SolsBiomes.naturel(s) || b == Blocks.DIRT || b == Blocks.COARSE_DIRT || b == Blocks.COBBLESTONE || b == Blocks.STONE || b == Blocks.ANDESITE || b == Blocks.DIORITE
				|| b == Blocks.GRANITE || b == Blocks.SANDSTONE || b == Blocks.RED_SANDSTONE || b == Blocks.NETHERRACK || b == Blocks.END_STONE
				|| b == Blocks.BLACKSTONE || b == Blocks.BASALT || b == Blocks.TERRACOTTA || b == Blocks.CLAY || b == Blocks.SNOW_BLOCK
				|| b == Blocks.PACKED_ICE || b == Blocks.MOSSY_COBBLESTONE || b == Blocks.SOUL_SOIL || b == Blocks.GRAVEL || b == Blocks.SOUL_SAND
				|| b.getRegistryName() != null && b.getRegistryName().getPath().endsWith("_terracotta") && !b.getRegistryName().getPath().contains("glazed");
	}

	/** Le premier bloc libre au-dessus du sol, en partant d'un point (pour poser des choses par terre). */
	@Nullable
	public BlockPos surSol(BlockPos depart, int cherche) {
		BlockPos b = depart;
		for (int i = 0; i < cherche; i++) {
			if (MagieMonde.libre(w, b) && !MagieMonde.libre(w, b.down()))
				return b;
			if (MagieMonde.libre(w, b))
				b = b.down();
			else
				b = b.up();
		}
		return null;
	}

	public SortEntity ajouter(int forme, Vector3d v, float taille, int vie) {
		SortEntity e = SortEntity.creer(w, s, forme, v.x, v.y, v.z, taille, vie).lancePar(p, f);
		// l'orientation part avec l'entité (sinon le joueur la voit tournée vers le sud : mur, vague...)
		e.rotationYaw = e.prevRotationYaw = p.rotationYaw;
		w.addEntity(e);
		return e;
	}

	public static World monde(Entity e) {
		return e.world;
	}
}
