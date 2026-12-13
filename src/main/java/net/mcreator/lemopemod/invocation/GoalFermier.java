package net.mcreator.lemopemod.invocation;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.CapabilityItemHandler;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tags.FluidTags;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.HoeItem;
import net.minecraft.item.BoneMealItem;
import net.minecraft.item.BlockItem;
import net.minecraft.inventory.IInventory;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.MobEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.CropsBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.outils.Cultures;
import net.mcreator.lemopemod.agriculture.TuteurBlock;
import net.mcreator.lemopemod.agriculture.Espece;
import net.mcreator.lemopemod.agriculture.Croisements;
import net.mcreator.lemopemod.agriculture.Recolte;
import net.mcreator.lemopemod.agriculture.PlanteHauteBlock;
import net.mcreator.lemopemod.agriculture.PlanteBlock;
import net.mcreator.lemopemod.agriculture.OutilsItems;
import net.mcreator.lemopemod.agriculture.GraineItem;
import net.mcreator.lemopemod.agriculture.Agriculture;

import javax.annotation.Nullable;

import java.util.function.Predicate;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.EnumSet;
import java.util.ArrayList;

/**
 * Le squelette fermier, un vrai fermier qui ne s'arrête jamais. Dans son champ (9 × 9 autour du totem),
 * il parcourt les rangs un par un, comme une imprimante, et fait dans l'ordre :
 *  1. récolter ce qui est mûr (la plante repart du premier stade) ;
 *  2. arracher ce qui ne suit pas le plan du champ (mauvaise graine, case à laisser vide) ;
 *  3. nettoyer (herbes, fleurs) et bêcher la terre et l'herbe ;
 *  4. poser les tuteurs croisés demandés par le plan ;
 *  5. semer : la graine choisie pour la case, ou n'importe quelle graine sur une case libre ;
 *  6. faire pousser : engrais, poudre d'os, sinon il arrose.
 * Le plan et la réserve (outils, tuteurs, graines) sont dans son totem. Les outils l'aident :
 * houe = il bêche plus vite, faucille = il récolte en 3 × 3, arrosoir = il arrose 3 × 3 et la plante pousse bien plus.
 * Il ne récolte pas les plantes qui servent de parents à un tuteur croisé (il attend la nouvelle pousse).
 */
public class GoalFermier extends Goal {
	public static final int RAYON = 4;
	private static final int RECOLTER = 0, ARRACHER = 1, BECHER = 2, TUTEUR = 3, SEMER = 4, POUSSER = 5;
	private final MobEntity mob;
	private BlockPos travail;
	private int type, attente, bloque, depotBloque, totemAbsent;
	private BlockPos depot;
	private long dernierDepot;
	private TotemEntity totem;

	public GoalFermier(MobEntity mob) {
		this.mob = mob;
		this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	private BlockPos zone() {
		if (!mob.getPersistentData().contains(Invocations.ZONE))
			return null;
		BlockPos z = BlockPos.fromLong(mob.getPersistentData().getLong(Invocations.ZONE));
		if (!(mob.world instanceof ServerWorld))
			return z;
		if (!mob.getPersistentData().hasUniqueId(Totem.TOTEM_ID)) {
			Totem.migrer(mob); // ancien pilier d'os : il devient un totem fantôme
			return mob.getPersistentData().contains(Invocations.ZONE) ? z : null;
		}
		totem = Totem.de(mob);
		if (totem == null) {
			// le totem a disparu (et pas juste pas encore chargé) : plus de champ
			if (mob.world.isBlockLoaded(z) && ++totemAbsent > 400) {
				mob.getPersistentData().remove(Invocations.ZONE);
				mob.getPersistentData().remove(Totem.TOTEM_ID);
				return null;
			}
			return z;
		}
		totemAbsent = 0;
		if (!totem.estSonFermier(mob)) {
			// un ancien fermier, rechargé alors que le totem en a invoqué un autre : il s'efface
			mob.getPersistentData().remove(Totem.TOTEM_ID);
			mob.getPersistentData().remove(Invocations.ZONE);
			Invocations.effet(mob);
			mob.remove();
			return null;
		}
		return totem.zone();
	}

	/** Il a toujours un champ : il ne lâche jamais son travail. */
	@Override
	public boolean shouldExecute() {
		return zone() != null;
	}

	@Override
	public boolean shouldContinueExecuting() {
		return mob.isAlive() && zone() != null;
	}

	@Override
	public void resetTask() {
		travail = null;
		depot = null;
		mob.getNavigator().clearPath();
	}

	@Override
	public void tick() {
		BlockPos z = zone();
		if (z == null || !(mob.world instanceof ServerWorld))
			return;
		ServerWorld w = (ServerWorld) mob.world;
		if (mob.getPosition().distanceSq(z) > 40 * 40) {
			mob.setPositionAndUpdate(z.getX() + 1.5, z.getY(), z.getZ() + 0.5);
			return;
		}
		if (depot != null) {
			allerAuCoffre(w, z);
			return;
		}
		if (travail == null || !aFaire(w, z, travail, type)) {
			if (--attente > 0)
				return;
			attente = 5;
			ramasser(w, z);
			if (doitDeposer(w, z))
				return;
			choisir(w, z);
			bloque = 0;
			if (travail == null) { // rien à faire : il fait sa ronde dans le champ
				if (mob.getNavigator().noPath() && mob.getRNG().nextInt(4) == 0)
					mob.getNavigator().tryMoveToXYZ(z.getX() + 0.5 + mob.getRNG().nextInt(2 * RAYON + 1) - RAYON, z.getY(),
							z.getZ() + 0.5 + mob.getRNG().nextInt(2 * RAYON + 1) - RAYON, 0.8);
				return;
			}
		}
		mob.getLookController().setLookPosition(travail.getX() + 0.5, travail.getY() + 0.5, travail.getZ() + 0.5);
		if (mob.getDistanceSq(travail.getX() + 0.5, travail.getY() + 0.5, travail.getZ() + 0.5) > 2.8 * 2.8) {
			if (++bloque > 160) { // chemin impossible : on passe à la suite
				travail = null;
				return;
			}
			if (mob.getNavigator().noPath() || mob.ticksExisted % 10 == 0)
				mob.getNavigator().tryMoveToXYZ(travail.getX() + 0.5, travail.getY() + 1, travail.getZ() + 0.5, 1.2);
			return;
		}
		mob.getNavigator().clearPath();
		attente = 4; // petit temps entre deux gestes, pour qu'on le voie travailler
		travailler(w, z, travail, type);
		travail = null;
	}

	// ---------- le plan du champ ----------
	private String plan(BlockPos z, BlockPos p) {
		if (totem == null)
			return TotemEntity.LIBRE;
		String b = totem.plan(p.getX() - z.getX(), p.getZ() - z.getZ());
		if (TotemEntity.LIBRE.equals(b)) {
			String a = parentAuto(z, p);
			if (a != null)
				return a;
		}
		return b;
	}

	static boolean estCroisement(String plan) {
		return TotemEntity.CROISEMENT.equals(plan) || TotemEntity.CROISEMENT_AUTO.equals(plan);
	}

	/** « t:graine » : la graine doit pousser sur un tuteur simple. */
	static boolean surTuteurVoulu(String plan) {
		return plan != null && plan.startsWith(TotemEntity.SUR_TUTEUR);
	}

	/** L'id de la graine voulue, sans le « t: ». */
	static String base(String plan) {
		return surTuteurVoulu(plan) ? plan.substring(TotemEntity.SUR_TUTEUR.length()) : plan;
	}

	// ---------- croisement intelligent ----------
	private final Map<Long, String[]> recettesAuto = new HashMap<>();
	private final Map<Long, String[]> dernieres = new HashMap<>();
	private long majAuto = Long.MIN_VALUE;

	/**
	 * Case libre a cote d'un croisement intelligent : la graine du parent a planter. Les voisins nord et sud
	 * recoivent le parent A, ceux de l'est et de l'ouest le parent B.
	 */
	@Nullable
	private String parentAuto(BlockPos z, BlockPos p) {
		int dx = p.getX() - z.getX(), dz = p.getZ() - z.getZ();
		for (Direction d : Direction.Plane.HORIZONTAL) {
			int qx = dx + d.getXOffset(), qz = dz + d.getZOffset();
			if (!TotemEntity.CROISEMENT_AUTO.equals(totem.plan(qx, qz)))
				continue;
			String[] r = recetteAuto(qx, qz);
			if (r == null)
				return null;
			return d.getAxis() == Direction.Axis.Z ? r[0] : r[1];
		}
		return null;
	}

	/** La recette visee par le croisement intelligent en (qx, qz) : {graine A, graine B, graine enfant}, ou null. */
	@Nullable
	private String[] recetteAuto(int qx, int qz) {
		long t = mob.world.getGameTime();
		if (t - majAuto > 200 || t < majAuto) {
			recettesAuto.clear();
			majAuto = t;
		}
		long cle = ((long) qx << 32) ^ (qz & 0xffffffffL);
		if (recettesAuto.containsKey(cle))
			return recettesAuto.get(cle);
		CoffreCarrosse sac = CoffreCarrosse.de(mob);
		String[] avant = dernieres.get(cle), choix = null;
		// on garde la recette en cours tant que la nouvelle plante n'est pas obtenue
		if (avant != null && nombre(sac, avant[2]) == 0)
			choix = avant;
		else {
			int mieux = Integer.MAX_VALUE;
			for (Object[] r : Croisements.RECETTES) {
				String a = graineId((String) r[0]), b = graineId((String) r[1]), e = graineId((String) r[2]);
				if (a == null || b == null || e == null || nombre(sac, a) == 0 || nombre(sac, b) == 0)
					continue;
				int n = nombre(sac, e); // d'abord les plantes qu'on n'a pas encore
				if (n < mieux) {
					mieux = n;
					choix = new String[]{a, b, e};
				}
			}
		}
		if (choix != null)
			dernieres.put(cle, choix);
		recettesAuto.put(cle, choix);
		return choix;
	}

	private int nombre(CoffreCarrosse sac, String id) {
		return combien(sac, it -> id.equals(idDe(it)));
	}

	/** L'id de la graine d'une espece (nouvelle plante, ancienne plante du mod ou culture de Minecraft). */
	@Nullable
	static String graineId(String espece) {
		Espece e = Espece.parId(espece);
		if (e != null && e.graine() != null)
			return String.valueOf(e.graine().getRegistryName());
		for (String[] a : Croisements.ANCIENNES)
			if (a[0].equals(espece)) {
				Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(a[2]));
				Item it = b == null ? null : b.asItem();
				return it == null || it == Items.AIR ? null : String.valueOf(it.getRegistryName());
			}
		return null;
	}

	private static boolean estGraineVoulue(String plan) {
		return !plan.isEmpty() && !plan.equals(TotemEntity.NE_PAS_TOUCHER) && !plan.equals(TotemEntity.LAISSER_VIDE)
				&& !estCroisement(plan);
	}

	/** L'id de la graine qui a donné cette plante (« minecraft:wheat_seeds », « lemopemodv2:graine_tomate »...). */
	static String graineDe(World w, BlockPos p, BlockState s) {
		ItemStack it;
		try {
			it = s.getBlock().getPickBlock(s, null, w, p, null);
		} catch (RuntimeException e) {
			return "";
		}
		ResourceLocation id = it.isEmpty() ? null : it.getItem().getRegistryName();
		return id == null ? "" : id.toString();
	}

	/** Une plante (culture, culture du mod, tuteur) occupe cette place ? */
	static boolean estPlante(BlockState s) {
		Block b = s.getBlock();
		return b instanceof CropsBlock || b instanceof TuteurBlock || Cultures.estCulture(s);
	}

	static boolean estMure(BlockState s) {
		Block b = s.getBlock();
		return b instanceof CropsBlock && ((CropsBlock) b).isMaxAge(s) || Cultures.recoltable(s);
	}

	private static boolean surTuteur(BlockState s) {
		return s.getBlock() instanceof PlanteBlock && s.get(PlanteBlock.TUTEUR);
	}

	private static boolean tuteurCroise(BlockState s) {
		return s.getBlock() instanceof TuteurBlock && s.get(TuteurBlock.CROISE);
	}

	/** La moitié haute d'une grande plante : on travaille toujours sur le bas. */
	static boolean hautDePlante(BlockState s) {
		return s.getBlock() instanceof PlanteHauteBlock && PlanteHauteBlock.haut(s);
	}

	/** Cette plante sert de parent à un tuteur croisé voisin qui attend encore sa pousse : on ne la récolte pas. */
	private boolean parentEnAttente(World w, BlockPos z, BlockPos p) {
		for (Direction d : Direction.Plane.HORIZONTAL) {
			BlockPos q = p.offset(d);
			if (tuteurCroise(w.getBlockState(q)) && (totem == null || estCroisement(plan(z, q))))
				return true;
		}
		return false;
	}

	/** Ce qui pousse en p ne suit pas le plan : il faut l'arracher. */
	private boolean contrePlan(World w, BlockPos p, BlockState s, String plan) {
		if (plan.isEmpty() || plan.equals(TotemEntity.NE_PAS_TOUCHER))
			return false;
		if (plan.equals(TotemEntity.LAISSER_VIDE))
			return true;
		if (estCroisement(plan))
			return !(s.getBlock() instanceof TuteurBlock) && !surTuteur(s); // seule la pousse du croisement a sa place ici
		if (surTuteurVoulu(plan)) {
			if (s.getBlock() instanceof TuteurBlock)
				return s.get(TuteurBlock.CROISE); // le tuteur simple attend sa graine
			return !surTuteur(s) || !base(plan).equals(graineDe(w, p, s));
		}
		if (s.getBlock() instanceof TuteurBlock)
			return true;
		return !plan.equals(graineDe(w, p, s));
	}

	/**
	 * Parcourt le champ rang par rang (en zigzag, comme une imprimante) et prend la première tâche
	 * de la plus haute priorité.
	 */
	private void choisir(ServerWorld w, BlockPos z) {
		CoffreCarrosse sac = CoffreCarrosse.de(mob);
		boolean graines = trouver(sac, GoalFermier::estGraine) != null || reprendreGraines(w, z, sac);
		travail = null;
		for (int t = RECOLTER; t <= POUSSER && travail == null; t++) {
			if (t == SEMER && !graines)
				continue;
			if (t == TUTEUR && trouver(sac, GoalFermier::estTuteur) == null)
				continue;
			for (int dz = -RAYON; dz <= RAYON && travail == null; dz++)
				for (int i = 0; i <= 2 * RAYON && travail == null; i++) {
					int dx = (dz + RAYON) % 2 == 0 ? -RAYON + i : RAYON - i;
					for (int dy = 1; dy >= -2 && travail == null; dy--) {
						BlockPos p = z.add(dx, dy, dz);
						if (aFaire(w, z, p, t)) {
							travail = p;
							type = t;
						}
					}
				}
		}
	}

	private boolean aFaire(World w, BlockPos z, BlockPos p, int t) {
		String plan = plan(z, p);
		if (plan.equals(TotemEntity.NE_PAS_TOUCHER))
			return false;
		BlockState s = w.getBlockState(p);
		Block b = s.getBlock();
		switch (t) {
			case RECOLTER :
				if (hautDePlante(s) || !estMure(s))
					return false;
				if (contrePlan(w, p, s, plan) && !surTuteur(s))
					return false; // elle sera arrachée (avec sa récolte)
				return surTuteur(s) && estCroisement(plan) || !parentEnAttente(w, z, p);
			case ARRACHER :
				return !hautDePlante(s) && estPlante(s) && contrePlan(w, p, s, plan) && !(surTuteur(s) && estMure(s) && estCroisement(plan));
			case BECHER :
				return (b == Blocks.GRASS_BLOCK || b == Blocks.DIRT || b == Blocks.GRASS_PATH || b == Blocks.COARSE_DIRT) && libreAuDessus(w, p.up());
			case TUTEUR :
				if (surTuteurVoulu(plan)) // un tuteur simple, seulement s'il a la graine a poser dessus
					return b instanceof FarmlandBlock && w.isAirBlock(p.up()) && trouver(CoffreCarrosse.de(mob), GoalFermier::estTuteur) != null
							&& trouver(CoffreCarrosse.de(mob), it -> base(plan).equals(idDe(it))) != null;
				if (!estCroisement(plan))
					return false;
				return b instanceof FarmlandBlock && w.isAirBlock(p.up()) && combien(CoffreCarrosse.de(mob), GoalFermier::estTuteur) >= 2
						|| b instanceof TuteurBlock && !s.get(TuteurBlock.CROISE);
			case SEMER :
				if (surTuteurVoulu(plan))
					return b instanceof TuteurBlock && !s.get(TuteurBlock.CROISE) && trouver(CoffreCarrosse.de(mob), it -> base(plan).equals(idDe(it))) != null;
				if (!(b instanceof FarmlandBlock) || !w.isAirBlock(p.up()) || plan.equals(TotemEntity.LAISSER_VIDE) || estCroisement(plan))
					return false;
				return plan.isEmpty() || trouver(CoffreCarrosse.de(mob), it -> plan.equals(idDe(it))) != null;
			case POUSSER :
				// la pousse : une fois sur 3 par passage, pour ne pas vider la poudre d'os d'un coup
				return !hautDePlante(s) && (b instanceof CropsBlock && !((CropsBlock) b).isMaxAge(s) || Cultures.prochaine(b) != null)
						&& !contrePlan(w, p, s, plan) && mob.getRNG().nextInt(3) == 0;
		}
		return false;
	}

	static boolean libreAuDessusPublic(World w, BlockPos p) {
		return libreAuDessus(w, p);
	}

	/** Au-dessus : de l'air, ou une herbe/fleur qu'il arrachera avant de bêcher. */
	private static boolean libreAuDessus(World w, BlockPos p) {
		BlockState s = w.getBlockState(p);
		return s.isAir() || (s.getMaterial() == Material.PLANTS || s.getMaterial() == Material.TALL_PLANTS) && !estPlante(s);
	}

	private void travailler(ServerWorld w, BlockPos z, BlockPos p, int t) {
		BlockState s = w.getBlockState(p);
		CoffreCarrosse sac = CoffreCarrosse.de(mob);
		mob.swingArm(Hand.MAIN_HAND);
		switch (t) {
			case RECOLTER : {
				String plan = plan(z, p);
				if (surTuteur(s) && estCroisement(plan)) {
					// la pousse du croisement est mûre : on la cueille entière (graines comprises, avec leurs qualités),
					// le tuteur croisé sera reposé pour le prochain croisement
					arracher(w, p, s);
					break;
				}
				ItemStack faucille = trouver(sac, it -> it.getItem() instanceof OutilsItems.Faucille);
				int n = recolterUne(w, p) ? 1 : 0;
				if (faucille != null) { // la faucille : tout ce qui est mûr autour, d'un coup
					for (BlockPos q : BlockPos.getAllInBoxMutable(p.add(-1, -1, -1), p.add(1, 1, 1))) {
						BlockPos qq = q.toImmutable();
						if (!qq.equals(p) && Math.abs(qq.getX() - z.getX()) <= RAYON && Math.abs(qq.getZ() - z.getZ()) <= RAYON && aFaire(w, z, qq, RECOLTER)
								&& !(surTuteur(w.getBlockState(qq)) && estCroisement(plan(z, qq))) && recolterUne(w, qq))
							n++;
					}
					user(faucille, n);
					w.playSound(null, p, SoundEvents.ITEM_CROP_PLANT, SoundCategory.BLOCKS, 1f, 0.8f);
				}
				break;
			}
			case ARRACHER :
				arracher(w, p, s);
				break;
			case BECHER : {
				BlockPos haut = p.up();
				if (!w.isAirBlock(haut))
					w.destroyBlock(haut, true); // arrache herbes et fleurs (elles tombent, il les ramassera)
				w.setBlockState(p, Blocks.FARMLAND.getDefaultState().with(FarmlandBlock.MOISTURE, 7), 3);
				w.playSound(null, p, SoundEvents.ITEM_HOE_TILL, SoundCategory.BLOCKS, 1f, 1f);
				// à mains nues c'est long ; avec une houe, plus elle est bonne, plus il va vite
				ItemStack houe = trouver(sac, it -> it.getItem() instanceof HoeItem);
				if (houe == null)
					attente = 30;
				else {
					attente = Math.max(1, (int) (20 / Math.max(1F, ((HoeItem) houe.getItem()).getTier().getEfficiency())));
					user(houe, 1);
				}
				break;
			}
			case TUTEUR : {
				if (surTuteurVoulu(plan(z, p))) { // tuteur simple : la graine sera semee dessus
					prendre(sac, GoalFermier::estTuteur, 1);
					w.setBlockState(p.up(), Agriculture.tuteurBlock.getDefaultState().with(TuteurBlock.CROISE, false), 3);
					w.playSound(null, p.up(), SoundEvents.BLOCK_WOOD_PLACE, SoundCategory.BLOCKS, 1f, 1.2f);
					break;
				}
				int n = s.getBlock() instanceof TuteurBlock ? 1 : 2;
				if (combien(sac, GoalFermier::estTuteur) < n)
					break;
				prendre(sac, GoalFermier::estTuteur, n);
				BlockPos q = s.getBlock() instanceof TuteurBlock ? p : p.up();
				w.setBlockState(q, Agriculture.tuteurBlock.getDefaultState().with(TuteurBlock.CROISE, true), 3);
				w.playSound(null, q, SoundEvents.BLOCK_WOOD_PLACE, SoundCategory.BLOCKS, 1f, 1.2f);
				break;
			}
			case SEMER : {
				String plan = plan(z, p);
				String voulue = base(plan);
				ItemStack graine = trouver(sac, plan.isEmpty() ? GoalFermier::estGraine : it -> voulue.equals(idDe(it)));
				if (graine == null || surTuteurVoulu(plan) && !(graine.getItem() instanceof GraineItem))
					break;
				if (graine.getItem() instanceof GraineItem) {
					if (!GraineItem.planter(w, p, Direction.UP, graine)) // garde les qualités de la graine
						break;
				} else {
					Block bloc = Cultures.blocDeGraine(graine.getItem());
					if (bloc == null && graine.getItem() instanceof BlockItem)
						bloc = ((BlockItem) graine.getItem()).getBlock();
					if (bloc == null)
						break;
					w.setBlockState(p.up(), bloc.getDefaultState(), 3);
					w.playSound(null, p, SoundEvents.ITEM_CROP_PLANT, SoundCategory.BLOCKS, 1f, 1f);
				}
				graine.shrink(1);
				sauver(sac);
				break;
			}
			case POUSSER :
				pousser(w, z, p, s, sac);
				break;
		}
	}

	/** Cueille une plante mûre (elle repart du premier stade, avec son tuteur). */
	private boolean recolterUne(ServerWorld w, BlockPos p) {
		List<ItemStack> recolte = Recolte.cueillir(w, p);
		if (recolte == null) {
			// une ancienne culture du mod sans clic de récolte : on la casse et on replante sa première phase
			BlockState s = w.getBlockState(p);
			Block premiere = Cultures.premiere(s.getBlock());
			if (premiere == null || !estMure(s))
				return false;
			recolte = new ArrayList<>(Block.getDrops(s, w, p, w.getTileEntity(p)));
			w.playEvent(2001, p, Block.getStateId(s));
			w.setBlockState(p, premiere.getDefaultState(), 3);
		}
		ranger(w, recolte, p);
		return true;
	}

	/** Arrache la plante (ou le tuteur) : tout ce qu'elle donne va dans le sac, la terre reste bêchée. */
	private void arracher(ServerWorld w, BlockPos p, BlockState s) {
		List<ItemStack> l = new ArrayList<>(Block.getDrops(s, w, p, w.getTileEntity(p)));
		BlockState dessus = w.getBlockState(p.up());
		if (dessus.getBlock() == s.getBlock() && hautDePlante(dessus))
			w.setBlockState(p.up(), Blocks.AIR.getDefaultState(), 3);
		w.playEvent(2001, p, Block.getStateId(s));
		w.setBlockState(p, Blocks.AIR.getDefaultState(), 3);
		ranger(w, l, p);
	}

	/** Faire pousser : engrais (qui améliore aussi la plante), poudre d'os, sinon l'arrosoir. */
	private void pousser(ServerWorld w, BlockPos z, BlockPos p, BlockState s, CoffreCarrosse sac) {
		ItemStack engrais = trouver(sac, it -> it.getItem() instanceof OutilsItems.Engrais);
		if (engrais != null && s.getBlock() instanceof PlanteBlock) {
			engrais.getItem().onItemUse(new ItemUseContext(w, null, Hand.MAIN_HAND, engrais,
					new BlockRayTraceResult(new Vector3d(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5), Direction.UP, p, false)) {
			});
			sauver(sac);
			return;
		}
		ItemStack os = trouver(sac, it -> it.getItem() == Items.BONE_MEAL);
		if (os != null && Cultures.prochaine(s.getBlock()) != null) {
			w.setBlockState(p, Cultures.prochaine(s.getBlock()).getDefaultState(), 3);
			os.shrink(1);
			w.playEvent(2005, p, 0);
			sauver(sac);
			return;
		}
		if (os != null && BoneMealItem.applyBonemeal(os, w, p)) {
			w.playEvent(2005, p, 0);
			sauver(sac);
			return;
		}
		// l'arrosage : la terre reste humide ; avec un arrosoir plein il arrose 3 × 3 et la plante pousse bien plus
		ItemStack arrosoir = trouver(sac, it -> it.getItem() instanceof OutilsItems.Arrosoir);
		if (arrosoir != null && arrosoir.getOrCreateTag().getInt("eau") <= 0 && eauProche(w, z)) {
			arrosoir.getOrCreateTag().putInt("eau", OutilsItems.Arrosoir.MAX);
			w.playSound(null, mob.getPosition(), SoundEvents.ITEM_BUCKET_FILL, SoundCategory.NEUTRAL, 0.6f, 1.2f);
		}
		boolean plein = arrosoir != null && arrosoir.getOrCreateTag().getInt("eau") > 0;
		int r = plein ? 1 : 0;
		for (BlockPos q : BlockPos.getAllInBoxMutable(p.add(-r, 0, -r), p.add(r, 0, r))) {
			BlockPos qq = q.toImmutable();
			BlockState st = w.getBlockState(qq);
			BlockPos sol = qq.down();
			if (w.getBlockState(sol).getBlock() instanceof FarmlandBlock)
				w.setBlockState(sol, w.getBlockState(sol).with(FarmlandBlock.MOISTURE, 7), 3);
			if (st.ticksRandomly() && estPlante(st) && !hautDePlante(st))
				for (int k = plein ? 3 : 1; k > 0; k--)
					w.getBlockState(qq).randomTick(w, qq, w.rand);
		}
		if (plein) {
			arrosoir.getTag().putInt("eau", arrosoir.getTag().getInt("eau") - 1);
			sauver(sac);
		}
		w.spawnParticle(ParticleTypes.SPLASH, p.getX() + 0.5, p.getY() + 0.6, p.getZ() + 0.5, plein ? 30 : 12, 0.3 + r, 0.1, 0.3 + r, 0.05);
		w.playSound(null, p, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 0.3f, 1.6f);
	}

	/** De l'eau près du champ, pour remplir l'arrosoir ? */
	private static boolean eauProche(ServerWorld w, BlockPos z) {
		int r = RAYON + 4;
		for (BlockPos q : BlockPos.getAllInBoxMutable(z.add(-r, -3, -r), z.add(r, 2, r)))
			if (w.getFluidState(q).isTagged(FluidTags.WATER))
				return true;
		return false;
	}

	/** Use un outil : il s'abîme, et casse au bout de sa durabilité. */
	private void user(ItemStack outil, int n) {
		if (n <= 0 || !outil.isDamageable())
			return;
		if (outil.attemptDamageItem(n, mob.getRNG(), null)) {
			outil.shrink(1);
			mob.world.playSound(null, mob.getPosition(), SoundEvents.ENTITY_ITEM_BREAK, SoundCategory.NEUTRAL, 0.8f, 1f);
		}
		sauver(CoffreCarrosse.de(mob));
	}

	// ---------- ses fournitures : son sac, puis la réserve du totem ----------
	private List<IInventory> fournitures(CoffreCarrosse sac) {
		List<IInventory> l = new ArrayList<>();
		l.add(sac);
		if (totem != null && totem.isAlive()) {
			l.add(CoffreCarrosse.de(totem));
			l.addAll(tiroirs());
		}
		return l;
	}

	// ---------- les tiroirs « Accès du fermier » près du totem ----------
	private List<IInventory> vuesTiroirs = new ArrayList<>();
	private long vuesTick = -1;

	/** Les mêmes vues pendant tout un tick (un retrait puis sauver() se suivent), puis on les relit. */
	private List<IInventory> tiroirs() {
		long t = mob.world.getGameTime();
		if (t != vuesTick) {
			for (IInventory v : vuesTiroirs)
				v.markDirty();
			vuesTiroirs = TiroirsFermier.vues(mob.world, totem.getPosition());
			vuesTick = t;
		}
		return vuesTiroirs;
	}

	private ItemStack trouver(CoffreCarrosse sac, Predicate<ItemStack> f) {
		for (IInventory inv : fournitures(sac))
			for (int i = 0; i < inv.getSizeInventory(); i++)
				if (!inv.getStackInSlot(i).isEmpty() && f.test(inv.getStackInSlot(i)))
					return inv.getStackInSlot(i);
		return null;
	}

	private int combien(CoffreCarrosse sac, Predicate<ItemStack> f) {
		int n = 0;
		for (IInventory inv : fournitures(sac))
			for (int i = 0; i < inv.getSizeInventory(); i++)
				if (!inv.getStackInSlot(i).isEmpty() && f.test(inv.getStackInSlot(i)))
					n += inv.getStackInSlot(i).getCount();
		return n;
	}

	private void prendre(CoffreCarrosse sac, Predicate<ItemStack> f, int n) {
		for (IInventory inv : fournitures(sac))
			for (int i = 0; i < inv.getSizeInventory() && n > 0; i++) {
				ItemStack it = inv.getStackInSlot(i);
				if (!it.isEmpty() && f.test(it)) {
					int k = Math.min(n, it.getCount());
					it.shrink(k);
					n -= k;
				}
			}
		sauver(sac);
	}

	private void sauver(CoffreCarrosse sac) {
		for (IInventory inv : fournitures(sac))
			inv.markDirty();
	}

	static String idDe(ItemStack it) {
		ResourceLocation id = it.getItem().getRegistryName();
		return id == null ? "" : id.toString();
	}

	static boolean estTuteur(ItemStack it) {
		return Agriculture.tuteurItem != null && it.getItem() == Agriculture.tuteurItem;
	}

	/** Une graine qui se plante sur la terre bêchée (blé, carottes, pommes de terre, betteraves, cultures du mod...). */
	public static boolean estGraine(ItemStack it) {
		return !it.isEmpty() && estGraine(it.getItem());
	}

	public static boolean estGraine(Item item) {
		return item instanceof GraineItem || item instanceof BlockItem && ((BlockItem) item).getBlock() instanceof CropsBlock
				&& !(((BlockItem) item).getBlock() instanceof PlanteBlock) || Cultures.blocDeGraine(item) != null;
	}

	/** Plus de graines dans le sac : il en prend dans le coffre du champ. */
	private boolean reprendreGraines(ServerWorld w, BlockPos z, CoffreCarrosse sac) {
		IItemHandler coffre = coffre(w, z);
		if (coffre == null)
			return false;
		for (int i = 0; i < coffre.getSlots(); i++)
			if (estGraine(coffre.getStackInSlot(i))) {
				ItemStack pris = coffre.extractItem(i, 32, false);
				ItemStack reste = ItemHandlerHelper.insertItemStacked(new InvWrapper(sac), pris, false);
				if (!reste.isEmpty())
					ItemHandlerHelper.insertItemStacked(coffre, reste, false);
				sac.markDirty();
				return true;
			}
		return false;
	}

	/** Il ramasse ce qui traîne par terre dans son champ. */
	private void ramasser(ServerWorld w, BlockPos z) {
		List<ItemEntity> objets = w.getEntitiesWithinAABB(ItemEntity.class, new AxisAlignedBB(z).grow(RAYON + 1, 2, RAYON + 1),
				e -> e.isAlive() && !e.cannotPickup());
		if (objets.isEmpty())
			return;
		List<ItemStack> l = new ArrayList<>();
		for (ItemEntity e : objets) {
			l.add(e.getItem().copy());
			e.remove();
		}
		ranger(w, l, mob.getPosition());
	}

	/** Les blocs qui ne sont pas un coffre de stockage (pas question d'y vider le sac). */
	private static boolean pasUnCoffre(TileEntity te) {
		return te instanceof net.minecraft.tileentity.HopperTileEntity || te instanceof net.minecraft.tileentity.DispenserTileEntity
				|| te instanceof net.minecraft.tileentity.AbstractFurnaceTileEntity || te instanceof net.minecraft.tileentity.BrewingStandTileEntity;
	}

	/** Position du coffre le plus proche du champ (jusqu'a 8 blocs du totem). */
	private BlockPos coffrePos(ServerWorld w, BlockPos z) {
		BlockPos meilleur = null;
		double dmin = Double.MAX_VALUE;
		int r = RAYON + 4;
		for (BlockPos q : BlockPos.getAllInBoxMutable(z.add(-r, -3, -r), z.add(r, 3, r))) {
			if (w.getBlockState(q).getMaterial() == Material.AIR)
				continue;
			TileEntity te = w.getTileEntity(q);
			if (te == null || pasUnCoffre(te))
				continue;
			if (!te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, Direction.UP).isPresent())
				continue;
			double d = q.distanceSq(z);
			if (d < dmin) {
				dmin = d;
				meilleur = q.toImmutable();
			}
		}
		return meilleur;
	}

	private IItemHandler coffre(ServerWorld w, BlockPos z) {
		BlockPos q = coffrePos(w, z);
		if (q == null)
			return null;
		TileEntity te = w.getTileEntity(q);
		return te == null ? null : te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, Direction.UP).orElse(null);
	}

	/** Dans le sac, il garde graines, poudre d'os, engrais, tuteurs et outils : tout le reste est a deposer. */
	private static boolean aDeposer(ItemStack it) {
		Item i = it.getItem();
		return !it.isEmpty() && !estGraine(it) && i != Items.BONE_MEAL && !estTuteur(it) && !(i instanceof OutilsItems.Engrais)
				&& !(i instanceof HoeItem) && !(i instanceof OutilsItems.Faucille) && !(i instanceof OutilsItems.Arrosoir);
	}

	/** Quand le sac se remplit (ou qu'il n'a plus rien a faire), il va vider sa recolte au coffre, en marchant. */
	private boolean doitDeposer(ServerWorld w, BlockPos z) {
		CoffreCarrosse sac = CoffreCarrosse.de(mob);
		int pleins = 0, libres = 0;
		for (int i = 0; i < sac.getSizeInventory(); i++) {
			ItemStack it = sac.getStackInSlot(i);
			if (it.isEmpty())
				libres++;
			else if (aDeposer(it))
				pleins++;
		}
		if (pleins == 0 || w.getGameTime() - dernierDepot < 100)
			return false;
		if (libres > 2 && pleins < 6 && travail != null)
			return false;
		BlockPos c = coffrePos(w, z);
		if (c == null)
			return false;
		// sans rien d'autre a faire, ou le sac bien rempli : on y va
		if (libres <= 2 || pleins >= 6 || !troveTache(w, z)) {
			depot = c;
			depotBloque = 0;
			return true;
		}
		return false;
	}

	private boolean troveTache(ServerWorld w, BlockPos z) {
		BlockPos ancien = travail;
		int t = type;
		choisir(w, z);
		boolean oui = travail != null;
		travail = ancien;
		type = t;
		return oui;
	}

	private void allerAuCoffre(ServerWorld w, BlockPos z) {
		TileEntity te = w.getTileEntity(depot);
		IItemHandler h = te == null ? null : te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, Direction.UP).orElse(null);
		if (h == null) {
			depot = null;
			return;
		}
		mob.getLookController().setLookPosition(depot.getX() + 0.5, depot.getY() + 0.5, depot.getZ() + 0.5);
		if (mob.getDistanceSq(depot.getX() + 0.5, depot.getY() + 0.5, depot.getZ() + 0.5) > 3.2 * 3.2) {
			if (++depotBloque > 200) { // il n'arrive pas jusqu'au coffre : il le vide a distance
				viderDansCoffre(w, h);
				return;
			}
			if (mob.getNavigator().noPath() || mob.ticksExisted % 10 == 0)
				mob.getNavigator().tryMoveToXYZ(depot.getX() + 0.5, depot.getY(), depot.getZ() + 0.5, 1.2);
			return;
		}
		mob.getNavigator().clearPath();
		viderDansCoffre(w, h);
	}

	private void viderDansCoffre(ServerWorld w, IItemHandler h) {
		CoffreCarrosse sac = CoffreCarrosse.de(mob);
		mob.swingArm(Hand.MAIN_HAND);
		for (int i = 0; i < sac.getSizeInventory(); i++) {
			ItemStack it = sac.getStackInSlot(i);
			if (!aDeposer(it))
				continue;
			ItemStack reste = ItemHandlerHelper.insertItemStacked(h, it.copy(), false);
			sac.setInventorySlotContents(i, reste);
		}
		sac.markDirty();
		w.playSound(null, depot, SoundEvents.BLOCK_CHEST_CLOSE, SoundCategory.BLOCKS, 0.6f, 1.0f);
		dernierDepot = w.getGameTime();
		depot = null;
		attente = 4;
	}

	/** Range : tout dans le sac (il ira le vider au coffre), sinon au coffre, sinon par terre. */
	private void ranger(ServerWorld w, List<ItemStack> objets, BlockPos p) {
		BlockPos z = zone();
		IItemHandler coffre = z != null ? coffre(w, z) : null;
		CoffreCarrosse sac = CoffreCarrosse.de(mob);
		IItemHandler hSac = new InvWrapper(sac);
		for (ItemStack it : objets) {
			if (it.isEmpty())
				continue;
			ItemStack reste = it;
			// les tuteurs repartent dans la réserve du totem (pour les reposer)
			if (estTuteur(reste) && totem != null && totem.isAlive())
				reste = ItemHandlerHelper.insertItemStacked(new InvWrapper(CoffreCarrosse.de(totem)), reste, false);
			reste = ItemHandlerHelper.insertItemStacked(hSac, reste, false);
			if (coffre != null && !reste.isEmpty())
				reste = ItemHandlerHelper.insertItemStacked(coffre, reste, false);
			if (!reste.isEmpty()) {
				ItemEntity ie = new ItemEntity(w, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, reste);
				ie.setPickupDelay(200); // pour qu'il ne la reprenne pas aussitôt
				w.addEntity(ie);
			}
		}
		sauver(sac);
	}
}
