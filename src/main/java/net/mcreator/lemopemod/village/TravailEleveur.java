package net.mcreator.lemopemod.village;

import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.common.util.FakePlayer;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.DamageSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.nord.AbominoAdulte;
import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.entity.MoutonVerdoyantEntity;
import net.mcreator.lemopemod.entity.AbominotouffepetEntity;
import net.mcreator.lemopemod.entity.AbominotouffebEntity;

import java.util.Set;
import java.util.List;
import java.util.HashSet;

/**
 * S'occupe des enclos traces par le joueur : il pose la cloture, ramene les animaux des environs (ou en achete), les nourrit pour qu'ils
 * fassent des petits, les tond, ramasse, et garde le troupeau a la bonne taille.
 */
class TravailEleveur extends Travail {
	private static final int BLE = 16;
	private final Set<Integer> refus = new HashSet<>();
	private int tour, prochainRepas, prochainPetit, prochainFoin;
	private MobEntity mene;
	/** L'enclos dont il franchit le portail. */
	private Zone passe;

	TravailEleveur(HabitantEntity e, Habitant h, Territoires.Cite c, Chantier ch) {
		super(e, h, c, ch);
	}

	private int max() {
		return Metier.troupeau(niveau());
	}

	// ---------------------------------------------------------------- le portail

	/** Au milieu du cote le plus proche du poste : { portail, dehors, dedans }. */
	private BlockPos[] portail(Zone z) {
		double cx = ch.coin.getX() + ch.largeur() / 2.0 - (z.x0 + z.x1) / 2.0, cz = ch.coin.getZ() + ch.profondeur() / 2.0 - (z.z0 + z.z1) / 2.0;
		Direction d = Math.abs(cx) > Math.abs(cz) ? cx > 0 ? Direction.EAST : Direction.WEST : cz > 0 ? Direction.SOUTH : Direction.NORTH;
		int x = d == Direction.EAST ? z.x1 : d == Direction.WEST ? z.x0 : (z.x0 + z.x1) / 2, k = d == Direction.SOUTH ? z.z1 : d == Direction.NORTH ? z.z0 : (z.z0 + z.z1) / 2;
		BlockPos p = sol(x, k), dehors = p.offset(d), dedans = p.offset(d.getOpposite());
		return new BlockPos[]{p, sol(dehors.getX(), dehors.getZ()), sol(dedans.getX(), dedans.getZ())};
	}

	private BlockPos sol(int x, int z) {
		return new BlockPos(x, Terrain.sol(w, x, z) + 1, z);
	}

	private void ouvrir(BlockPos p, boolean ouvert) {
		BlockState s = w.getBlockState(p);
		if (s.getBlock() instanceof FenceGateBlock && s.get(FenceGateBlock.OPEN) != ouvert) {
			w.setBlockState(p, s.with(FenceGateBlock.OPEN, ouvert), 10);
			w.playSound(null, p, ouvert ? SoundEvents.BLOCK_FENCE_GATE_OPEN : SoundEvents.BLOCK_FENCE_GATE_CLOSE, SoundCategory.BLOCKS, 0.7F, 1);
		}
	}

	private Zone ou(BlockPos p) {
		for (Zone z : c.registre.zones)
			if (z.sorte == Zone.Sorte.ENCLOS && z.dedans(p))
				return z;
		return null;
	}

	/** Passe le portail quand il faut changer de cote. */
	@Override
	boolean aller(BlockPos p, double portee) {
		Zone ici = ou(e.getPosition()), la = ou(p), porte = ici != la ? ici != null ? ici : la : null;
		if (porte == null || loin(e, p) <= portee) // par-dessus la cloture, ca marche aussi
			return super.aller(p, portee);
		BlockPos[] g = portail(porte);
		BlockPos avant = ici != null ? g[2] : g[1], apres = ici != null ? g[1] : g[2];
		if (passe != porte) {
			if (super.aller(avant, 1.3)) {
				ouvrir(g[0], true);
				passe = porte;
				attendre(10);
			}
			return false;
		}
		// un pas et il est de l'autre cote : le portail se referme derriere lui, aucune bete ne sort
		e.setPositionAndUpdate(apres.getX() + 0.5, apres.getY(), apres.getZ() + 0.5);
		aFermer = true;
		attendre(5);
		return false;
	}

	@Override
	void abandonner(BlockPos p) {
		if (mene != null) {
			refus.add(mene.getEntityId());
			lacher();
		}
		attendre(40);
	}

	private void lacher() {
		if (mene != null && mene.getLeashed() && mene.getLeashHolder() == e)
			mene.clearLeashed(true, false);
		mene = null;
	}

	@Override
	void quitter() {
		lacher();
		if (passe != null)
			ouvrir(portail(passe)[0], false);
		passe = null;
	}

	@Override
	boolean occupe() {
		return mene != null || ou(e.getPosition()) != null;
	}

	// ---------------------------------------------------------------- la tournee

	@Override
	void pas() {
		if (soir() && mene == null) {
			aller(ch.devant(), 3); // il sort de l'enclos avant de rentrer
			return;
		}
		if (mene != null) {
			ramener();
			return;
		}
		List<Zone> l = new java.util.ArrayList<>(c.registre.zones);
		l.removeIf(z -> z.sorte != Zone.Sorte.ENCLOS || !w.isAreaLoaded(new BlockPos(z.x0 - 2, 64, z.z0 - 2), new BlockPos(z.x1 + 2, 64, z.z1 + 2)));
		if (l.isEmpty()) {
			souci("Je n'ai pas d'enclos : trace-m'en un depuis mon poste, dans la vue du dessus.");
			return;
		}
		Zone z = l.get(tour % l.size());
		if (!c.registre.reserver(h, z.milieu(), Metiers.tic(w)) || !soigner(z)) {
			tour++;
			if (tour % l.size() == 0 && !rangerDeja()) {
				fait("Surveille ses bêtes");
				if (ou(e.getPosition()) != null)
					aller(portail(z)[1], 1.5);
				attendre(60);
			}
		}
	}

	/** Un geste utile dans cet enclos. Faux s'il n'y a rien a y faire. */
	private boolean soigner(Zone z) {
		Betail b = Betail.de(z.choix);
		if (cloturer(z))
			return true;
		AxisAlignedBB boite = new AxisAlignedBB(z.x0, z.y - 2, z.z0, z.x1 + 1, z.y + 5, z.z1 + 1);
		List<MobEntity> betes = w.getEntitiesWithinAABB(MobEntity.class, boite, m -> m.isAlive() && b.est(m));
		for (ItemEntity i : w.getEntitiesWithinAABB(ItemEntity.class, boite, i -> i.isAlive() && !i.cannotPickup())) {
			fait("Ramasse dans l'enclos");
			if (aller(i.getPosition(), 2.2)) {
				ajouter(i.getItem());
				i.remove();
				agir(10);
			}
			return true;
		}
		for (MobEntity m : betes)
			m.getPersistentData().putBoolean(AbominoAdulte.ENCLOS, true); // leurs petits restent ici
		MobEntity petit = betes.stream().filter(m -> m.getType() == AbominotouffepetEntity.entity).findFirst().orElse(null);
		if (petit != null && e.ticksExisted >= prochainPetit)
			return elever(z, b, (TameableEntity) petit);
		if (betes.size() < 2)
			return remplir(z, b);
		MobEntity tondre = null, adulte = null, autre = null;
		SheepEntity tondu = null;
		int adultes = 0;
		for (MobEntity m : betes) {
			if (m.isChild() || m == petit)
				continue;
			adultes++;
			if (tondu == null && m instanceof SheepEntity && ((SheepEntity) m).getSheared() && w.getBlockState(m.getPosition().down()).getBlock() != Blocks.GRASS_BLOCK)
				tondu = (SheepEntity) m;
			if (tondre == null && aTondre(m))
				tondre = m;
			if (m instanceof AnimalEntity && ((AnimalEntity) m).getGrowingAge() == 0 && !((AnimalEntity) m).isInLove()) {
				if (adulte == null)
					adulte = m;
				else if (autre == null && adulte.getType() == m.getType())
					autre = m;
			}
		}
		if (tondre != null) {
			fait("Tond ses bêtes");
			outil(Items.SHEARS);
			if (aller(tondre.getPosition(), 2.8)) {
				regarder(tondre.getPosition());
				utiliser(tondre, new ItemStack(Items.SHEARS));
				agir(25);
			}
			return true;
		}
		if (niveau() >= 2 && b == Betail.VACHE && adultes > 0 && traire(betes))
			return true;
		if (tondu != null && e.ticksExisted >= prochainFoin) { // sans herbe, sa laine ne repousserait jamais
			fait("Donne du foin");
			outil(Items.WHEAT);
			if (aller(tondu.getPosition(), 2.8)) {
				regarder(tondu.getPosition());
				tondu.setSheared(false);
				w.playSound(null, tondu.getPosition(), SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.NEUTRAL, 0.7F, 1);
				agir(25);
				prochainFoin = e.ticksExisted + 1500;
			}
			return true;
		}
		if (adultes > 4 && b.aVendre() != null) { // les betes du mod ne vont jamais a la boucherie
			MobEntity m = betes.stream().filter(x -> !x.isChild() && !x.hasCustomName()).findFirst().orElse(null);
			if (m != null) {
				fait("Prépare la viande");
				outil(Items.IRON_AXE);
				if (aller(m.getPosition(), 2.8)) {
					regarder(m.getPosition());
					m.attackEntityFrom(DamageSource.causeMobDamage(e), 1000);
					agir(25);
				}
				return true;
			}
		}
		if (adulte != null && autre != null && betes.size() < max() && e.ticksExisted >= prochainRepas)
			return nourrir(z, b, (AnimalEntity) adulte, (AnimalEntity) autre);
		return false;
	}

	/** Le petit Abominotouffe ne grandit que nourri : un repas a la fois, six en tout. */
	private boolean elever(Zone z, Betail b, TameableEntity petit) {
		AnimalEntity grand = (AnimalEntity) AbominotouffebEntity.entity.create(w);
		if (grand == null)
			return false;
		fait("Nourrit un petit");
		ItemStack repas = trouver(s -> aime(grand, s));
		if (repas.isEmpty()) {
			int t = chercher(s -> aime(grand, s), 6);
			if (t < 0) {
				prochainPetit = e.ticksExisted + 600;
				Metiers.souci(w, c, h, b.titre + " : plus rien à leur donner à manger.", z.milieu());
			}
			return t >= 0;
		}
		outil(repas.getItem());
		if (!aller(petit.getPosition(), 3))
			return true;
		repas.shrink(1);
		h.sac.removeIf(ItemStack::isEmpty);
		w.setEntityState(petit, (byte) 7);
		int n = petit.getPersistentData().getInt("lemope_repas") + 1;
		petit.getPersistentData().putInt("lemope_repas", n);
		if (n >= 6)
			AbominoAdulte.grandir(petit);
		agir(25);
		prochainPetit = e.ticksExisted + 1200;
		return true;
	}

	private static boolean aTondre(MobEntity m) {
		return m instanceof SheepEntity ? !((SheepEntity) m).getSheared() : m.getType() == MoutonVerdoyantEntity.entity || m.getType() == AbominotouffebEntity.entity;
	}

	/** Comme si quelqu'un cliquait sur l'animal : chaque espece garde ses propres regles. */
	private void utiliser(MobEntity m, ItemStack avec) {
		FakePlayer j = FakePlayerFactory.getMinecraft(w);
		j.setPosition(e.getPosX(), e.getPosY(), e.getPosZ());
		j.setHeldItem(Hand.MAIN_HAND, avec);
		j.interactOn(m, Hand.MAIN_HAND);
		j.inventory.clear();
	}

	private int traite;

	private boolean traire(List<MobEntity> betes) {
		if (e.ticksExisted < traite)
			return false;
		if (trouver(s -> s.getItem() == Items.BUCKET).isEmpty()) {
			int t = chercher(s -> s.getItem() == Items.BUCKET, 1);
			if (t < 0)
				traite = e.ticksExisted + 2400; // pas de seau : pas de lait
			return t >= 0;
		}
		MobEntity vache = betes.stream().filter(m -> m instanceof CowEntity && !m.isChild()).findFirst().orElse(null);
		if (vache == null)
			return false;
		fait("Trait une vache");
		outil(Items.BUCKET);
		if (aller(vache.getPosition(), 2.8)) {
			trouver(s -> s.getItem() == Items.BUCKET).shrink(1);
			h.sac.removeIf(ItemStack::isEmpty);
			ajouter(new ItemStack(Items.MILK_BUCKET));
			w.playSound(null, vache.getPosition(), SoundEvents.ENTITY_COW_MILK, SoundCategory.NEUTRAL, 1, 1);
			agir(30);
			traite = e.ticksExisted + 2400;
		}
		return true;
	}

	private boolean nourrir(Zone z, Betail b, AnimalEntity un, AnimalEntity deux) {
		ItemStack repas = trouver(s -> aime(un, s) && s.getCount() >= 2);
		fait("Nourrit ses bêtes");
		if (repas.isEmpty()) {
			int t = chercher(s -> aime(un, s), 4);
			if (t < 0) {
				prochainRepas = e.ticksExisted + 400;
				Metiers.souci(w, c, h, b.titre + " : plus rien à leur donner à manger.", z.milieu());
			}
			return t >= 0;
		}
		outil(repas.getItem());
		if (!aller(un.getPosition(), 3))
			return true;
		repas.shrink(2);
		h.sac.removeIf(ItemStack::isEmpty);
		for (AnimalEntity a : new AnimalEntity[]{un, deux}) {
			if (a instanceof TameableEntity && !((TameableEntity) a).isTamed()) {
				((TameableEntity) a).setTamed(true);
				((TameableEntity) a).setOwnerId(c.proprietaire);
			}
			a.enablePersistence();
			a.setInLove(null);
		}
		agir(25);
		prochainRepas = e.ticksExisted + 1200;
		return true;
	}

	private static boolean aime(AnimalEntity a, ItemStack s) {
		return !s.isEmpty() && a.isBreedingItem(s) && s.getRarity() == net.minecraft.item.Rarity.COMMON;
	}

	// ---------------------------------------------------------------- cloture

	/** Pose un poteau manquant. Vrai s'il y avait a faire. */
	private boolean cloturer(Zone z) {
		BlockPos porte = portail(z)[0], mieux = null;
		for (int x = z.x0; x <= z.x1; x++)
			for (int k = z.z0; k <= z.z1; k++) {
				if (x != z.x0 && x != z.x1 && k != z.z0 && k != z.z1)
					continue;
				BlockPos p = sol(x, k);
				if (Math.abs(p.getY() - z.y - 1) > 4)
					continue;
				BlockState s = w.getBlockState(p), sous = w.getBlockState(p.down());
				if (sous.isIn(BlockTags.FENCES) || sous.getBlock() instanceof FenceGateBlock || s.isIn(BlockTags.FENCES) || s.getBlock() instanceof FenceGateBlock
						|| !(s.getMaterial().isReplaceable() || !s.getMaterial().blocksMovement()) || !s.getFluidState().isEmpty())
					continue;
				if (mieux == null || p.distanceSq(e.getPosition()) < mieux.distanceSq(e.getPosition()))
					mieux = p;
			}
		if (mieux == null)
			return false;
		fait("Pose la clôture");
		Block bois = ch.murs.bloc("fence"), portillon = ch.murs.bloc("fence_gate");
		outil(Items.OAK_FENCE);
		if (!aller(mieux, 3.2))
			return true;
		regarder(mieux);
		BlockState s;
		if (mieux.equals(porte)) {
			boolean cote = porte.getX() == z.x0 || porte.getX() == z.x1;
			s = (portillon instanceof FenceGateBlock ? portillon : Blocks.OAK_FENCE_GATE).getDefaultState().with(FenceGateBlock.HORIZONTAL_FACING, cote ? Direction.EAST : Direction.SOUTH);
		} else
			s = Block.getValidBlockForPosition((bois == null || bois == Blocks.AIR ? Blocks.OAK_FENCE : bois).getDefaultState(), w, mieux);
		if (!w.isAirBlock(mieux))
			w.destroyBlock(mieux, false);
		w.setBlockState(mieux, s, 3);
		w.playSound(null, mieux, SoundEvents.BLOCK_WOOD_PLACE, SoundCategory.BLOCKS, 0.8F, 1);
		agir(10);
		return true;
	}

	// ---------------------------------------------------------------- trouver des animaux

	private boolean remplir(Zone z, Betail b) {
		MobEntity mieux = null;
		if (e.ticksExisted >= prochainRepas)
			for (MobEntity m : w.getEntitiesWithinAABB(MobEntity.class, new AxisAlignedBB(z.milieu()).grow(56, 16, 56), m -> m.isAlive() && b.est(m)))
				if (!m.hasCustomName() && !m.getLeashed() && !m.isBeingRidden() && ou(m.getPosition()) == null && !refus.contains(m.getEntityId())
						&& !(m instanceof TameableEntity && ((TameableEntity) m).isTamed() && !c.proprietaire.equals(((TameableEntity) m).getOwnerId()))
						&& (mieux == null || m.getDistanceSq(e) < mieux.getDistanceSq(e)))
					mieux = m;
		if (mieux != null) {
			mene = mieux;
			ramener();
			return true;
		}
		if (e.ticksExisted < prochainRepas)
			return false;
		if (b.aVendre() == null) {
			prochainRepas = e.ticksExisted + 1200;
			souci(b.titre + " : amène-m'en près de l'enclos, je m'en occupe.", z.milieu());
			return false;
		}
		// personne aux alentours : il en achete, contre du ble
		fait("Va acheter des bêtes");
		ItemStack ble = trouver(s -> s.getItem() == Items.WHEAT && s.getCount() >= BLE);
		if (ble.isEmpty()) {
			int t = chercher(s -> s.getItem() == Items.WHEAT, BLE);
			if (t < 0) {
				prochainRepas = e.ticksExisted + 1200;
				souci("Enclos vide : il me faut " + BLE + " blés pour acheter des bêtes, ou amène-m'en.", z.milieu());
			} else if (t > 0 && trouver(s -> s.getItem() == Items.WHEAT && s.getCount() >= BLE).isEmpty()) {
				prochainRepas = e.ticksExisted + 1200;
				souci("Enclos vide : il me faut " + BLE + " blés pour acheter des bêtes, ou amène-m'en.", z.milieu());
			}
			return t >= 0;
		}
		if (!aller(portail(z)[1], 1.6))
			return true;
		ble.shrink(BLE);
		h.sac.removeIf(ItemStack::isEmpty);
		for (int i = 0; i < 2; i++) {
			net.minecraft.entity.Entity m = b.aVendre().create(w);
			if (m instanceof MobEntity) {
				BlockPos p = sol(z.milieu().getX() + i, z.milieu().getZ());
				m.setLocationAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, r.nextFloat() * 360, 0);
				((MobEntity) m).onInitialSpawn(w, w.getDifficultyForLocation(p), net.minecraft.entity.SpawnReason.EVENT, null, null);
				if (m instanceof AnimalEntity)
					((AnimalEntity) m).setGrowingAge(0);
				((MobEntity) m).enablePersistence();
				w.addEntity(m);
			}
		}
		e.dire("Et voilà deux belles bêtes !", 80);
		agir(40);
		return true;
	}

	private void ramener() {
		Zone z = null;
		for (Zone x : c.registre.zones)
			if (x.sorte == Zone.Sorte.ENCLOS && Betail.de(x.choix).est(mene) && (z == null || x.milieu().distanceSq(e.getPosition()) < z.milieu().distanceSq(e.getPosition())))
				z = x;
		if (z == null || !mene.isAlive()) {
			lacher();
			return;
		}
		if (mene.getLeashHolder() != e) {
			fait("Va chercher une bête");
			outil(Items.LEAD);
			if (aller(mene.getPosition(), 3.5))
				mene.setLeashHolder(e, true);
			return;
		}
		fait("Ramène une bête à l'enclos");
		BlockPos[] g = portail(z);
		if (!aller(g[1], 2)) {
			if (mene.getDistanceSq(e) > 64) // elle est restee coincee derriere quelque chose
				mene.setPositionAndUpdate(e.getPosX(), e.getPosY(), e.getPosZ());
			return;
		}
		ouvrir(g[0], true);
		passe = z;
		BlockPos p = sol(z.milieu().getX(), z.milieu().getZ());
		mene.setPositionAndUpdate(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
		mene.enablePersistence();
		mene.clearLeashed(true, false);
		mene = null;
		agir(20);
		aFermer = true;
	}

	private boolean aFermer;

	@Override
	void tic() {
		if (aFermer && !agit()) {
			aFermer = false;
			if (passe != null)
				ouvrir(portail(passe)[0], false);
			passe = null;
		}
		super.tic();
	}
}
