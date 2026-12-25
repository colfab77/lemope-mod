package net.mcreator.lemopemod.agriculture;

import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.capabilities.Capability;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.IIntArray;
import net.minecraft.util.Direction;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.SweetBerryBushBlock;
import net.minecraft.block.StemBlock;
import net.minecraft.block.IGrowable;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.CropsBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.outils.Cultures;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Le coeur de la ruche : la colonie (reine + male), les cadres, les produits, et tout ce qui fait varier la production :
 * climat de la region, heure, pluie, fleurs autour (quantite et diversite), entree degagee, ruches voisines en concurrence.
 */
public class RucheTE extends TileEntity implements ITickableTileEntity {
	public static final int REINE = 0, MALE = 1, CADRE0 = 2, NB_CADRES = 3, SORTIE0 = 5, NB_SORTIES = 9, TAILLE = 14;
	/** Un cycle de travail : 30 secondes. */
	public static final int CYCLE = 600;
	public static final int RAYON = 5;

	/** Etats de la colonie (affiches dans la fenetre). */
	public enum Etat {
		PAS_REINE("Pas de reine", "Place une reine (ou une femelle) attrapée au filet."),
		ATTEND_MALE("La reine attend un mâle", "Ajoute un mâle de la même famille d'insectes pour fonder la colonie."),
		MALE_INCOMPATIBLE("Mâle incompatible", "Ce mâle n'est pas de la même famille (abeille, papillon...)."),
		TROP_FROID("Trop froid ici", "Cette espèce vient d'un climat plus chaud. Prends une espèce de la région ou plus tolérante."),
		TROP_CHAUD("Trop chaud ici", "Cette espèce vient d'un climat plus froid. Prends une espèce de la région ou plus tolérante."),
		TROP_SEC("Trop sec ici", "Cette espèce aime l'humidité (marais, jungle...)."),
		TROP_HUMIDE("Trop humide ici", "Cette espèce aime les régions sèches."),
		NUIT("Elles dorment (nuit)", "Cette espèce ne travaille que le jour."),
		JOUR("Elles dorment (jour)", "Cette espèce ne travaille que la nuit."),
		PLUIE("Abritées de la pluie", "Elles ne sortent pas sous la pluie. Un toit au-dessus de la ruche les protège."),
		ENTREE("L'entrée est bouchée", "Laisse un bloc d'air devant la face de la ruche."),
		FAIM("Pas assez de nourriture", "Plante plus de fleurs (ou de feuillages) de la bonne sorte dans un rayon de 5 blocs."),
		PLEIN("Tout est plein", "Récupère les produits."),
		TRAVAIL("Au travail !", "La colonie butine et produit."),
		VA_INSECTARIUM("Il lui faut un insectarium", "Papillons, vers à soie et lucioles vivent dans un insectarium. Reprends-les et change-les de maison."),
		VA_RUCHE("Il lui faut une ruche", "Les abeilles et les bourdons vivent dans une ruche d'herboriste.");

		public final String nom, aide;

		Etat(String nom, String aide) {
			this.nom = nom;
			this.aide = aide;
		}
	}

	public final ItemStackHandler inv = new ItemStackHandler(TAILLE) {
		@Override
		protected void onContentsChanged(int slot) {
			markDirty();
		}

		@Override
		public boolean isItemValid(int slot, ItemStack s) {
			if (slot == REINE)
				return s.getItem() == Apiculture.reine;
			if (slot == MALE)
				return s.getItem() == Apiculture.male;
			if (slot < SORTIE0)
				return s.getItem() instanceof Apiculture.CadreItem;
			return true;
		}

		@Override
		public int getSlotLimit(int slot) {
			return slot == REINE || slot >= CADRE0 && slot < SORTIE0 ? 1 : 64;
		}
	};

	/** Pour les entonnoirs : on met des males et des cadres, on ne sort que les produits. */
	private final IItemHandler automatique = new IItemHandler() {
		@Override
		public int getSlots() {
			return TAILLE;
		}

		@Override
		public ItemStack getStackInSlot(int slot) {
			return inv.getStackInSlot(slot);
		}

		@Override
		public ItemStack insertItem(int slot, ItemStack s, boolean simuler) {
			return slot >= SORTIE0 || slot == REINE ? s : inv.insertItem(slot, s, simuler);
		}

		@Override
		public ItemStack extractItem(int slot, int n, boolean simuler) {
			return slot >= SORTIE0 ? inv.extractItem(slot, n, simuler) : ItemStack.EMPTY;
		}

		@Override
		public int getSlotLimit(int slot) {
			return inv.getSlotLimit(slot);
		}

		@Override
		public boolean isItemValid(int slot, ItemStack s) {
			return slot < SORTIE0 && slot != REINE && inv.isItemValid(slot, s);
		}
	};
	private final LazyOptional<IItemHandler> capTout = LazyOptional.of(() -> inv);
	private final LazyOptional<IItemHandler> capAuto = LazyOptional.of(() -> automatique);

	public int progres, etat, nourriture, besoin, diversite, climat = 1, humidite = 1, multiplicateur, voisines, famille;
	private Fleurs.Releve releve;
	private int compteur;

	/** Donnees envoyees a la fenetre. */
	public final IIntArray data = new IIntArray() {
		@Override
		public int get(int i) {
			switch (i) {
				case 0 :
					return progres * 100 / CYCLE;
				case 1 :
					return etat;
				case 2 :
					return nourriture;
				case 3 :
					return besoin;
				case 4 :
					return diversite;
				case 5 :
					return climat;
				case 6 :
					return humidite;
				case 7 :
					return multiplicateur;
				case 8 :
					return voisines;
				case 9 :
					return famille;
				default :
					return 0;
			}
		}

		@Override
		public void set(int i, int v) {
		}

		@Override
		public int size() {
			return 10;
		}
	};

	public RucheTE() {
		super(Potager.rucheTE);
	}

	public static boolean fecondee(ItemStack r) {
		return r.getTag() != null && r.getTag().contains("pere");
	}

	public static int age(ItemStack r) {
		return r.getTag() == null ? 0 : r.getTag().getInt("age");
	}

	// ------------------------------------------------------------------ travail

	@Override
	public void tick() {
		if (world == null || world.isRemote)
			return;
		if (++compteur % 20 != 0)
			return;
		if (releve == null || compteur % 100 == 0)
			observer();
		Etat e = evaluer();
		etat = e.ordinal();
		montrer();
		if (e != Etat.TRAVAIL)
			return;
		progres += 20;
		Random r = world.rand;
		if (!vitre() && r.nextInt(3) == 0) {
			Direction face = getBlockState().get(RucheBlock.FACING);
			BlockPos devant = pos.offset(face);
			((ServerWorld) world).spawnParticle(ParticleTypes.FALLING_NECTAR, devant.getX() + 0.5, devant.getY() + 0.4, devant.getZ() + 0.5, 2, 0.4, 0.3, 0.4, 0.002);
		}
		if (progres >= CYCLE) {
			progres = 0;
			cycle(r);
		}
	}

	/** Est-ce l'insectarium (et pas la ruche) ? */
	private boolean vitre() {
		return getBlockState().getBlock() instanceof InsectariumBlock;
	}

	/** Les insectes de l'insectarium se voient derriere la vitre. */
	private void montrer() {
		BlockState s = getBlockState();
		if (!(s.getBlock() instanceof InsectariumBlock))
			return;
		int h = InsectariumBlock.habitant(InsecteItem.espece(inv.getStackInSlot(REINE)));
		if (s.get(InsectariumBlock.HABITANT) != h)
			world.setBlockState(pos, s.with(InsectariumBlock.HABITANT, h), 3);
	}

	private void bruit(net.minecraft.util.SoundEvent ruche, float volume) {
		world.playSound(null, pos, vitre() ? SoundEvents.BLOCK_GRASS_STEP : ruche, SoundCategory.BLOCKS, volume, 1f);
	}

	/** Regarde autour : fleurs, climat, ruches voisines. */
	private void observer() {
		releve = Fleurs.releve(world, pos, RAYON);
		climat = Insecte.climat(world, pos);
		humidite = Insecte.humidite(world, pos);
		diversite = releve.especes.size();
		famille = releve.dominante().ordinal();
		int v = 0;
		for (BlockPos p : BlockPos.getAllInBoxMutable(pos.add(-RAYON, -2, -RAYON), pos.add(RAYON, 2, RAYON)))
			if (!p.equals(pos) && world.getBlockState(p).getBlock() instanceof RucheBlock)
				v++;
		voisines = v;
	}

	private Etat evaluer() {
		ItemStack reine = inv.getStackInSlot(REINE);
		Insecte e = InsecteItem.espece(reine);
		nourriture = 0;
		besoin = e == null ? 0 : e.besoin;
		multiplicateur = 0;
		if (e == null)
			return Etat.PAS_REINE;
		if (vitre() != (InsectariumBlock.habitant(e) > 0))
			return vitre() ? Etat.VA_RUCHE : Etat.VA_INSECTARIUM;
		if (!fecondee(reine)) {
			ItemStack male = inv.getStackInSlot(MALE);
			Insecte m = InsecteItem.espece(male);
			if (m == null)
				return Etat.ATTEND_MALE;
			if (m.type != e.type)
				return Etat.MALE_INCOMPATIBLE;
			reine.getOrCreateTag().put("pere", male.getTag().copy());
			reine.getTag().putInt("age", 0);
			male.shrink(1);
			inv.setStackInSlot(MALE, male);
			inv.setStackInSlot(REINE, reine);
			bruit(SoundEvents.BLOCK_BEEHIVE_WORK, 1f);
		}
		nourriture = e.nourriture(releve);
		int tol = InsecteItem.tol(reine);
		if (Math.abs(climat - e.climat) > tol)
			return climat < e.climat ? Etat.TROP_FROID : Etat.TROP_CHAUD;
		if (Math.abs(humidite - e.humidite) > tol)
			return humidite < e.humidite ? Etat.TROP_SEC : Etat.TROP_HUMIDE;
		boolean jour = world.isDaytime();
		if (e.activite == Insecte.Activite.JOUR && !jour)
			return Etat.NUIT;
		if (e.activite == Insecte.Activite.NUIT && jour)
			return Etat.JOUR;
		if (!vitre() && world.isRaining() && world.isRainingAt(pos.up()) && !InsecteItem.pluie(reine))
			return Etat.PLUIE;
		BlockPos devant = pos.offset(getBlockState().get(RucheBlock.FACING));
		if (!vitre() && !world.getBlockState(devant).getCollisionShape(world, devant).isEmpty())
			return Etat.ENTREE;
		if (nourriture < e.besoin)
			return Etat.FAIM;
		boolean place = false;
		for (int i = SORTIE0; i < TAILLE; i++)
			if (inv.getStackInSlot(i).getCount() < inv.getStackInSlot(i).getMaxStackSize() || inv.getStackInSlot(i).isEmpty())
				place = true;
		if (!place)
			return Etat.PLEIN;
		multiplicateur = (int) Math.round(100 * facteur(e, reine));
		return Etat.TRAVAIL;
	}

	/** Vitesse de production : caractere de la reine, nourriture, diversite, cadres, climat parfait, concurrence. */
	private double facteur(Insecte e, ItemStack reine) {
		double f = new double[]{0.6, 0.9, 1.25}[InsecteItem.prod(reine) - 1];
		f *= Math.min(1.5, nourriture / (double) Math.max(1, e.besoin));
		f *= 1 + Math.min(0.3, 0.05 * Math.max(0, diversite - 1));
		for (int i = CADRE0; i < CADRE0 + NB_CADRES; i++) {
			ItemStack c = inv.getStackInSlot(i);
			if (c.getItem() instanceof Apiculture.CadreItem)
				f *= 1 + ((Apiculture.CadreItem) c.getItem()).bonus;
		}
		if (climat == e.climat && humidite == e.humidite)
			f *= 1.1;
		f /= 1 + 0.35 * voisines;
		return f;
	}

	private void cycle(Random r) {
		ItemStack reine = inv.getStackInSlot(REINE);
		Insecte e = InsecteItem.espece(reine);
		if (e == null)
			return;
		double f = multiplicateur / 100.0;
		// produit principal
		String principal = e.rayon(releve);
		int n = (int) f + (r.nextDouble() < f - (int) f ? 1 : 0);
		if (n > 0)
			ranger(Recettes.pile(principal, n));
		for (int i = 0; i + 1 < e.extras.length; i += 2)
			if (r.nextDouble() < (float) e.extras[i + 1] * f)
				ranger(objet((String) e.extras[i]));
		// les cadres s'usent
		for (int i = CADRE0; i < CADRE0 + NB_CADRES; i++) {
			ItemStack c = inv.getStackInSlot(i);
			if (c.isEmpty() || !c.isDamageable())
				continue;
			c.setDamage(c.getDamage() + 1);
			inv.setStackInSlot(i, c.getDamage() >= c.getMaxDamage() ? ItemStack.EMPTY : c);
		}
		if (e.pollinise()) {
			polliniser(r, e == Insecte.BOURDON ? 8 : 5);
			croiser(r);
			if (r.nextFloat() < 0.15f * Math.min(2, f))
				ranger(objet("pollen_ruche"));
		}
		if (e.pollinise() && r.nextFloat() < 0.08f)
			essaimer(r);
		// la reine vieillit
		reine.getOrCreateTag().putInt("age", age(reine) + 1);
		if (age(reine) >= InsecteItem.dureeVie(reine))
			mort(reine, e, r);
		else
			inv.setStackInSlot(REINE, reine);
		majBloc();
		bruit(SoundEvents.BLOCK_BEEHIVE_WORK, 0.5f);
	}

	private static ItemStack objet(String id) {
		if (id.startsWith("minecraft:")) {
			Item it = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.util.ResourceLocation(id));
			return it == null ? ItemStack.EMPTY : new ItemStack(it);
		}
		return Recettes.pile(id, 1);
	}

	/** La reine meurt : elle laisse une nouvelle reine et des males (parfois d'une nouvelle espece). */
	private void mort(ItemStack reine, Insecte e, Random r) {
		CompoundNBT pere = reine.getTag().getCompound("pere");
		Insecte m = Insecte.parId(pere.getString("espece"));
		if (m == null)
			m = e;
		Insecte fille = Insecte.enfant(e, m, releve, r);
		inv.setStackInSlot(REINE, ItemStack.EMPTY);
		ranger(InsecteItem.enfant(Apiculture.reine, fille, reine, pere, r));
		int nb = 1 + r.nextInt(1 + InsecteItem.prod(reine));
		for (int i = 0; i < nb; i++)
			ranger(InsecteItem.enfant(Apiculture.male, r.nextBoolean() ? fille : Insecte.enfant(e, m, releve, r), reine, pere, r));
		if (fille != e && fille != m)
			for (PlayerEntity j : world.getEntitiesWithinAABB(PlayerEntity.class, new net.minecraft.util.math.AxisAlignedBB(pos).grow(24))) {
				j.sendStatusMessage(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Une nouvelle espèce est née : " + fille.nom + " !"),
						false);
				Herbier.decouvreInsecte(j, fille);
			}
		bruit(SoundEvents.BLOCK_BEEHIVE_EXIT, 1f);
	}

	/** Les insectes portent le pollen d'une plante a l'autre : un tuteur croise voisin a une chance de plus de donner une pousse. */
	private void croiser(Random r) {
		List<BlockPos> l = new ArrayList<>();
		for (BlockPos p : BlockPos.getAllInBoxMutable(pos.add(-RAYON, -2, -RAYON), pos.add(RAYON, 2, RAYON))) {
			BlockState s = world.getBlockState(p);
			if (s.getBlock() instanceof TuteurBlock && s.get(TuteurBlock.CROISE))
				l.add(p.toImmutable());
		}
		if (l.isEmpty() || r.nextFloat() > 0.6f)
			return;
		BlockPos p = l.get(r.nextInt(l.size()));
		if (Croisements.essayer(world, p, r))
			((ServerWorld) world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, p.getX() + 0.5, p.getY() + 0.4, p.getZ() + 0.5, 10, 0.3, 0.2, 0.3, 0.02);
	}

	/** Les insectes font pousser les cultures voisines (celles de Minecraft et du mod) et les fruits des vergers. */
	private void polliniser(Random r, int essais) {
		for (int i = 0; i < essais; i++) {
			BlockPos p = pos.add(r.nextInt(2 * RAYON + 1) - RAYON, r.nextInt(5) - 2, r.nextInt(2 * RAYON + 1) - RAYON);
			BlockState s = world.getBlockState(p);
			if (s.getBlock() instanceof FeuillesFruitierBlock && s.get(FeuillesFruitierBlock.FRUIT) < 3) {
				world.setBlockState(p, s.with(FeuillesFruitierBlock.FRUIT, s.get(FeuillesFruitierBlock.FRUIT) + 1), 2);
				continue;
			}
			if (Cultures.prochaine(s.getBlock()) != null) { // les plantes a phases du mod (menthe, ortie, riz...)
				world.setBlockState(p, Cultures.prochaine(s.getBlock()).getDefaultState(), 3);
				((ServerWorld) world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0);
				continue;
			}
			if (!(s.getBlock() instanceof IGrowable) || s.getBlock() instanceof RucheBlock)
				continue;
			boolean culture = s.getBlock() instanceof CropsBlock || s.getBlock() instanceof StemBlock || s.getBlock() instanceof SweetBerryBushBlock;
			IGrowable g = (IGrowable) s.getBlock();
			if (culture && g.canGrow(world, p, s, false)) {
				g.grow((ServerWorld) world, r, p, s);
				((ServerWorld) world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0);
			}
		}
	}

	/** De temps en temps, une fleur voisine se ressème a cote (sur de l'herbe). */
	private void essaimer(Random r) {
		if (releve == null || releve.positions.isEmpty())
			return;
		BlockPos source = releve.positions.get(r.nextInt(releve.positions.size()));
		BlockState fleur = world.getBlockState(source);
		if (!(fleur.getBlock() instanceof FlowerBlock))
			return;
		BlockPos p = source.add(r.nextInt(5) - 2, 0, r.nextInt(5) - 2);
		if (world.isAirBlock(p) && world.getBlockState(p.down()).getBlock() == Blocks.GRASS_BLOCK && fleur.isValidPosition(world, p)) {
			world.setBlockState(p, fleur, 3);
			((ServerWorld) world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, p.getX() + 0.5, p.getY() + 0.3, p.getZ() + 0.5, 6, 0.3, 0.2, 0.3, 0);
		}
	}

	private void ranger(ItemStack s) {
		if (s.isEmpty())
			return;
		for (int i = SORTIE0; i < TAILLE && !s.isEmpty(); i++)
			s = inv.insertItem(i, s, false);
	}

	/** L'apparence de la ruche suit le remplissage des produits. */
	public void majBloc() {
		int pleines = 0;
		for (int i = SORTIE0; i < TAILLE; i++)
			if (!inv.getStackInSlot(i).isEmpty())
				pleines++;
		int miel = Math.min(5, (pleines * 5 + NB_SORTIES - 1) / NB_SORTIES);
		BlockState s = getBlockState();
		if (s.getBlock() instanceof RucheBlock && s.get(RucheBlock.MIEL) != miel)
			world.setBlockState(pos, s.with(RucheBlock.MIEL, miel), 3);
	}

	// ------------------------------------------------------------------ sauvegarde

	@Override
	public void read(BlockState state, CompoundNBT n) {
		super.read(state, n);
		inv.deserializeNBT(n.getCompound("inv"));
		progres = n.getInt("progres");
	}

	@Override
	public CompoundNBT write(CompoundNBT n) {
		super.write(n);
		n.put("inv", inv.serializeNBT());
		n.putInt("progres", progres);
		return n;
	}

	@Override
	public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
		if (cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY)
			return side == null ? capTout.cast() : capAuto.cast();
		return super.getCapability(cap, side);
	}

	@Override
	public void remove() {
		super.remove();
		capTout.invalidate();
		capAuto.invalidate();
	}
}
