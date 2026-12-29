package net.mcreator.lemopemod.village;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.LivingEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SnowBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.deco.SolsBiomes;

import java.util.UUID;
import java.util.PriorityQueue;
import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.Collections;
import java.util.ArrayList;

/** Les routes de la cite : les poser, les effacer, et y faire passer les habitants. */
@Mod.EventBusSubscriber
public final class Routes {
	private static final UUID VITESSE = UUID.fromString("6f0f1f0e-52a1-4d6b-9a36-3f1f7c0f7a11");
	private static final Block[] PAVAGE = {Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.ANDESITE, Blocks.CRACKED_STONE_BRICKS, Blocks.COBBLESTONE};
	/** En dessous de cette distance, on coupe tout droit. */
	private static final double PRES = 14;

	private Routes() {
	}

	// ---------------------------------------------------------------- tracer

	/** Trace une route. Rend ce qui ne va pas, ou null. */
	static String tracer(ServerWorld w, Territoires.Cite c, CompoundNBT t) {
		Route r = new Route(t.getInt("xa"), t.getInt("za"), t.getInt("xb"), t.getInt("zb"), t.getInt("largeur"), Route.Revetement.de(t.getString("sol")));
		if (r.sol.age > c.niveau)
			return "« " + r.sol.titre + " » se débloque à l'âge « " + Territoires.AGES[r.sol.age - 1] + " ».";
		if (r.sol.mur && c.registre.raids.combat())
			return "Pas pendant une attaque !";
		if (r.longueur() > Route.LONG)
			return "Trop long : " + Route.LONG + " blocs au plus.";
		if (r.longueur() < 3)
			return "Trop court.";
		if (c.registre.routes.size() >= Route.NOMBRE)
			return "Tu as déjà " + Route.NOMBRE + " routes et murs : efface-en un.";
		int n = 0, dehors = 0;
		for (int[] k : r.cases()) {
			if (Math.abs(k[0] - c.pos.getX()) > c.rayon() || Math.abs(k[1] - c.pos.getZ()) > c.rayon())
				dehors++;
			else if (!occupe(c, k[0], k[1]))
				n++;
		}
		if (dehors > 0)
			return "En dehors du territoire.";
		if (n < 3)
			return "Il n'y a pas de place ici.";
		r.id = 1;
		for (Route o : c.registre.routes)
			r.id = Math.max(r.id, o.id + 1);
		r.centrale = r.sol.mur && !Murs.traverse(c, r);
		c.registre.routes.add(r);
		return null;
	}

	/** Un batiment, un terrain ou le bloc de la cite : la route s'arrete au bord. */
	static boolean occupe(Territoires.Cite c, int x, int z) {
		if (c.pos.getX() == x && c.pos.getZ() == z)
			return true;
		for (Chantier ch : c.chantiers)
			if (ch.couvre(x, z))
				return true;
		for (Zone o : c.registre.zones)
			if (o.couvre(x, z))
				return true;
		return false;
	}

	// ---------------------------------------------------------------- poser

	static void seconde(ServerWorld w, Territoires.Cite c) {
		int force = 2;
		for (Chantier ch : c.chantiers)
			if (ch.sert() && ch.bat == Batiment.BUILDER)
				force = 2 + 2 * ch.niveauUtile();
		for (Route r : c.registre.routes) {
			if (w.getGameTime() % 600 < 20 && !r.posees.isEmpty()) // un batiment pose par-dessus : la route s'arrete la
				r.posees.keySet().removeIf(k -> occupe(c, (int) (k >> 32), (int) (long) k));
			while (force > 0 && !r.finie()) {
				int[] k = r.cases().get(r.etape);
				if (!w.isBlockLoaded(new BlockPos(k[0], 64, k[1])))
					break;
				if (c.stock[r.sol.famille] < Math.max(2, r.sol.cout) && r.sol.cout > 0) {
					Metiers.souci(w, c, null, (r.sol.mur ? "Un mur" : "Une route") + " attend " + (r.sol.famille == Modele.BOIS ? "du bois" : "de la pierre") + " : dépose-en dans la vue du dessus.", new BlockPos(k[0], c.pos.getY(), k[1]));
					break;
				}
				if (r.sol.mur ? Murs.poser(w, c, r, k) : poser(w, c, r, k[0], k[1]))
					force--;
				r.etape++;
			}
			if (r.sol.mur)
				force = Murs.reparer(w, c, r, force);
		}
	}

	private static boolean poser(ServerWorld w, Territoires.Cite c, Route r, int x, int z) {
		if (occupe(c, x, z))
			return false;
		int mur = Murs.ouvrir(w, c, x, z);
		BlockPos p = new BlockPos(x, mur >= 0 ? mur : Terrain.sol(w, x, z), z);
		BlockState la = w.getBlockState(p), haut = w.getBlockState(p.up());
		boolean eau = la.getBlock() == Blocks.WATER;
		if (p.getY() < 2 || la.getMaterial().isLiquid() && !eau || la.hasTileEntity() || la.getBlockHardness(w, p) < 0 || !w.getFluidState(p.up()).isEmpty())
			return false;
		// des herbes, des fleurs, un peu de neige : on degage. Un tronc ou une cloture : on contourne.
		boolean herbe = haut.getMaterial().isReplaceable() || haut.getMaterial() == Material.PLANTS || haut.getBlock() instanceof SnowBlock;
		if (haut.hasTileEntity() || !herbe && !haut.getCollisionShape(w, p.up()).isEmpty() || !w.getBlockState(p.up(2)).getCollisionShape(w, p.up(2)).isEmpty())
			return false;
		for (Route o : c.registre.routes) {
			Route.Case k = o == r || o.sol.mur ? null : o.posees.get(Route.cle(x, z));
			if (k != null && o.sol.ordinal() >= r.sol.ordinal())
				return false; // un croisement : la meilleure route reste
			if (k != null) {
				o.posees.remove(Route.cle(x, z));
				c.stock[Modele.PIERRE] += k.paye;
				r.posees.put(Route.cle(x, z), new Route.Case(k.y, k.avant, payer(c, r.sol.cout)));
				if (k.avant != null)
					w.setBlockState(new BlockPos(x, k.y, z), bloc(w, r, new BlockPos(x, k.y, z), false), 3);
				return true;
			}
		}
		if (herbe && !haut.isAir(w, p.up()))
			w.destroyBlock(p.up(), false);
		if (!eau && !naturel(la)) { // un sol deja pave par le joueur : il sert de route, sans y toucher
			r.posees.put(Route.cle(x, z), new Route.Case(p.getY(), null, 0));
			return false;
		}
		BlockState neuf = bloc(w, r, p, eau);
		if (eau && c.stock[Modele.PIERRE] < 2)
			return false;
		r.posees.put(Route.cle(x, z), new Route.Case(p.getY(), la, payer(c, eau ? 2 : r.sol.cout)));
		w.setBlockState(p, neuf, 3);
		w.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, neuf), x + 0.5, p.getY() + 1.1, z + 0.5, 5, 0.4, 0.1, 0.4, 0);
		w.playSound(null, p, neuf.getSoundType().getPlaceSound(), SoundCategory.BLOCKS, 0.5F, 0.9F);
		return true;
	}

	private static int payer(Territoires.Cite c, int n) {
		n = Math.min(n, c.stock[Modele.PIERRE]);
		c.stock[Modele.PIERRE] -= n;
		return n;
	}

	private static BlockState bloc(ServerWorld w, Route r, BlockPos p, boolean eau) {
		if (r.sol == Route.Revetement.TERRE && !eau)
			return Blocks.GRASS_PATH.getDefaultState();
		if (r.sol == Route.Revetement.GRAVIER && !eau && w.getBlockState(p.down()).getMaterial().blocksMovement())
			return Blocks.GRAVEL.getDefaultState();
		return PAVAGE[Math.floorMod(p.getX() * 7 + p.getZ() * 13 + p.getX() * p.getZ(), PAVAGE.length)].getDefaultState(); // aussi pour les ponts
	}

	private static boolean naturel(BlockState s) {
		Material m = s.getMaterial();
		Block b = s.getBlock();
		return m == Material.EARTH || m == Material.ORGANIC || m == Material.SAND || m == Material.CLAY || m == Material.SNOW_BLOCK || b == Blocks.GRASS_PATH || b == Blocks.GRAVEL || b == Blocks.STONE
				|| b == Blocks.ANDESITE || b == Blocks.DIORITE || b == Blocks.GRANITE || SolsBiomes.naturel(s);
	}

	/** Remet le terrain comme avant, et rend la pierre. */
	static boolean effacer(ServerWorld w, Territoires.Cite c, int id) {
		for (Route r : c.registre.routes)
			if (r.id == id && r.sol.mur) {
				if (c.registre.raids.combat())
					return false;
				c.registre.routes.remove(r);
				Murs.effacer(w, c, r);
				return true;
			} else if (r.id == id) {
				for (Map.Entry<Long, Route.Case> e : r.posees.entrySet()) {
					Route.Case k = e.getValue();
					BlockPos p = new BlockPos((int) (e.getKey() >> 32), k.y, (int) (long) e.getKey());
					if (k.avant == null || !w.isBlockLoaded(p) || occupe(c, p.getX(), p.getZ()))
						continue;
					Block b = w.getBlockState(p).getBlock();
					boolean encore = b == Blocks.GRASS_PATH || b == Blocks.GRAVEL || b == Blocks.DIRT;
					for (Block x : PAVAGE)
						encore |= b == x;
					if (!encore)
						continue; // le joueur a change ce bloc
					w.setBlockState(p, k.avant, 3);
					c.stock[Modele.PIERRE] += k.paye;
				}
				c.registre.routes.remove(r);
				return true;
			}
		return false;
	}

	// ---------------------------------------------------------------- marcher

	/** Le bloc de route pose dans cette colonne (on marche juste au-dessus), ou null s'il n'y a pas de route. */
	public static BlockPos place(Territoires.Cite c, int x, int z) {
		for (Route r : c.registre.routes) {
			BlockPos p = r.sol.mur ? null : r.place(x, z);
			if (p != null)
				return p;
		}
		return null;
	}

	/** La route sous les pieds de quelqu'un, ou null. */
	private static Route sous(Territoires.Cite c, LivingEntity e) {
		BlockPos p = e.getPosition();
		for (Route r : c.registre.routes) {
			Route.Case k = r.posees.get(Route.cle(p.getX(), p.getZ()));
			if (k != null && !r.sol.mur && Math.abs(e.getPosY() - k.y - 1) < 1.6)
				return r;
		}
		return null;
	}

	/** Marche plus vite sur une route. part : 1 pour un habitant, moins pour le joueur. */
	static void allure(Territoires.Cite c, LivingEntity e, float part) {
		ModifiableAttributeInstance a = e.getAttribute(Attributes.MOVEMENT_SPEED);
		if (a == null)
			return;
		Route r = c == null || c.registre.routes.isEmpty() ? null : sous(c, e);
		double plus = r == null ? 0 : (r.sol.vitesse - 1) * part;
		AttributeModifier la = a.getModifier(VITESSE);
		if (la == null ? plus == 0 : Math.abs(la.getAmount() - plus) < 0.001)
			return;
		a.removeModifier(VITESSE);
		if (plus > 0)
			a.applyNonPersistentModifier(new AttributeModifier(VITESSE, "route de la cite", plus, AttributeModifier.Operation.MULTIPLY_TOTAL));
	}

	/** Le joueur aussi profite des routes. */
	@SubscribeEvent
	public static void joueur(TickEvent.PlayerTickEvent e) {
		if (e.phase == TickEvent.Phase.END && !e.player.world.isRemote && e.player.ticksExisted % 10 == 0)
			allure(e.player.isPassenger() ? null : Territoires.citeA(e.player.world, e.player.getPosition()), e.player, 0.5F);
	}

	private static final class Pas {
		final int x, z;
		final BlockPos p;
		double cout = Double.MAX_VALUE;
		Pas avant;
		final float vitesse, bord;

		Pas(BlockPos p, float vitesse, float bord) {
			this.p = p;
			this.x = p.getX();
			this.z = p.getZ();
			this.vitesse = vitesse;
			this.bord = bord;
		}
	}

	/** Les etapes par les routes pour aller de la a la-bas ; vide si tout droit est plus court. */
	static List<BlockPos> chemin(Territoires.Cite c, BlockPos de, BlockPos vers) {
		double droit = Math.sqrt(de.distanceSq(vers));
		if (droit < PRES || c.registre.routes.isEmpty())
			return Collections.emptyList();
		Map<Long, Pas> pas = new HashMap<>();
		for (Route r : c.registre.routes)
			for (int[] k : r.sol.mur ? Collections.<int[]>emptyList() : r.cases()) {
				BlockPos p = r.place(k[0], k[1]);
				if (p != null)
					pas.put(Route.cle(k[0], k[1]), new Pas(p.up(), r.sol.vitesse, k[2] * 0.12F));
			}
		// on rejoint la route ou l'on veut, on la suit, on la quitte ou l'on veut
		PriorityQueue<double[]> file = new PriorityQueue<>((a, b) -> Double.compare(a[0], b[0]));
		for (Pas p : pas.values()) {
			double d = Math.sqrt(p.p.distanceSq(de));
			if (d < droit) {
				p.cout = d * 1.1;
				file.add(new double[]{p.cout, p.x, p.z});
			}
		}
		double mieux = droit;
		Pas fin = null;
		while (!file.isEmpty()) {
			double[] k = file.poll();
			if (k[0] >= mieux)
				break;
			Pas p = pas.get(Route.cle((int) k[1], (int) k[2]));
			if (k[0] > p.cout)
				continue;
			double total = p.cout + Math.sqrt(p.p.distanceSq(vers)) * 1.1;
			if (total < mieux) {
				mieux = total;
				fin = p;
			}
			for (int dx = -1; dx <= 1; dx++)
				for (int dz = -1; dz <= 1; dz++) {
					Pas v = dx == 0 && dz == 0 ? null : pas.get(Route.cle(p.x + dx, p.z + dz));
					if (v == null || Math.abs(v.p.getY() - p.p.getY()) > 1)
						continue;
					double n = p.cout + (dx != 0 && dz != 0 ? 1.414 : 1) / v.vitesse + v.bord;
					if (n < v.cout - 1e-6) {
						v.cout = n;
						v.avant = p;
						file.add(new double[]{n, v.x, v.z});
					}
				}
		}
		List<BlockPos> l = new ArrayList<>();
		int i = 0;
		for (Pas p = fin; p != null; p = p.avant)
			if (i++ % 6 == 0 || p.avant == null)
				l.add(p.p);
		if (l.size() < 2)
			return Collections.emptyList();
		Collections.reverse(l);
		return l;
	}
}
