package net.mcreator.lemopemod.batisseur;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.server.FMLServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.state.properties.DoubleBlockHalf;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.state.properties.BedPart;
import net.minecraft.state.properties.SlabType;
import net.minecraft.state.Property;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.fluid.Fluids;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.guilde.Territoires;

import javax.annotation.Nullable;

import java.util.UUID;
import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Deque;
import java.util.Collections;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.ArrayDeque;

/**
 * La baguette de batisseur : clic droit sur une face, elle prolonge la surface avec le meme bloc, pris dans le sac.
 * Le joueur voit les blocs avant de cliquer (client/BatisseurClient utilise le meme calcul). La touche N reprend la derniere pose.
 */
public class Baguette extends Item {
	public static final String[] MODES = {"Surface entière", "Une rangée", "Une colonne"};
	/** Seules ces proprietes suivent le bloc copie : jamais un niveau, un age ou une charge, qui feraient des objets gratuits. */
	private static final Set<String> GARDE = new HashSet<>(Arrays.asList("facing", "axis", "half", "type", "rotation", "face"));
	private static final int RETOURS = 10;
	private static final Map<UUID, Deque<Pose>> POSES = new HashMap<>();

	/** Une pose, pour pouvoir la reprendre. */
	private static class Pose {
		private final RegistryKey<World> monde;
		private final Item objet;
		private final int cout;
		private final List<BlockPos> ou = new ArrayList<>();
		private final List<BlockState> avant = new ArrayList<>(), apres = new ArrayList<>();

		Pose(RegistryKey<World> monde, Item objet, int cout) {
			this.monde = monde;
			this.objet = objet;
			this.cout = cout;
		}
	}

	public final int portee;

	public Baguette(int portee, Properties p) {
		super(p);
		this.portee = portee;
	}

	public static int mode(ItemStack s) {
		return s.hasTag() ? Math.floorMod(s.getTag().getInt("mode"), MODES.length) : 0;
	}

	static void changerMode(PlayerEntity p, ItemStack s, int sens) {
		s.getOrCreateTag().putInt("mode", Math.floorMod(mode(s) + (sens > 0 ? 1 : -1), MODES.length));
		Batisseur.dire(p, TextFormatting.GOLD, MODES[mode(s)]);
	}

	/** L'objet a depenser pour ce bloc, ou null si la baguette ne sait pas le poser (portes, lits, coffres, machines...). */
	@Nullable
	private static Item objet(World w, BlockPos pos, BlockState b) {
		Item i = b.getBlock().asItem();
		if (!(i instanceof BlockItem) || ((BlockItem) i).getBlock() != b.getBlock() || b.getBlock().hasTileEntity(b)
				|| b.getCollisionShape(w, pos).isEmpty())
			return null;
		for (Property<?> pr : b.getProperties()) {
			Comparable<?> v = b.get(pr);
			if (v instanceof DoubleBlockHalf || v instanceof BedPart)
				return null;
		}
		return i;
	}

	private static int cout(BlockState b) {
		return b.getProperties().contains(BlockStateProperties.SLAB_TYPE) && b.get(BlockStateProperties.SLAB_TYPE) == SlabType.DOUBLE ? 2 : 1;
	}

	private static boolean convient(ItemStack s, Item i) {
		return s.getItem() == i && !s.hasTag();
	}

	private static int compte(PlayerEntity p, Item i) {
		int n = 0;
		for (int k = 0; k < p.inventory.getSizeInventory(); k++)
			if (convient(p.inventory.getStackInSlot(k), i))
				n += p.inventory.getStackInSlot(k).getCount();
		return n;
	}

	private static BlockState etat(World w, BlockPos q, BlockState modele) {
		BlockState s = modele.getBlock().getDefaultState();
		for (Property<?> pr : modele.getProperties())
			if (GARDE.contains(pr.getName()))
				s = Batisseur.copier(modele, s, pr);
		if (s.getProperties().contains(BlockStateProperties.WATERLOGGED))
			s = s.with(BlockStateProperties.WATERLOGGED, w.getFluidState(q).getFluid() == Fluids.WATER && cout(s) == 1);
		return s;
	}

	/** Les places a remplir, de la plus proche a la plus lointaine du clic. */
	public static List<BlockPos> calculer(PlayerEntity p, ItemStack s, BlockPos clic, Direction face) {
		World w = p.world;
		BlockState modele = w.getBlockState(clic);
		Item objet = objet(w, clic, modele);
		if (objet == null || !(s.getItem() instanceof Baguette))
			return Collections.emptyList();
		int max = ((Baguette) s.getItem()).portee;
		if (!p.abilities.isCreativeMode)
			max = Math.min(max, compte(p, objet) / cout(modele));
		Direction large = face.getAxis() == Direction.Axis.Y ? p.getHorizontalFacing().rotateY() : face.rotateY();
		Direction haut = face.getAxis() == Direction.Axis.Y ? p.getHorizontalFacing() : Direction.UP;
		int mode = mode(s);
		List<BlockPos> r = new ArrayList<>();
		Set<BlockPos> vus = new HashSet<>();
		Deque<BlockPos> file = new ArrayDeque<>();
		file.add(clic);
		vus.add(clic);
		while (!file.isEmpty() && r.size() < max) {
			BlockPos q = file.poll();
			if (w.getBlockState(q).getBlock() != modele.getBlock())
				continue;
			BlockPos la = q.offset(face);
			if (!libre(w, p, la, modele))
				continue;
			r.add(la);
			for (int i = -1; i <= 1; i++)
				for (int j = -1; j <= 1; j++) {
					if (i == 0 && j == 0 || mode == 1 && j != 0 || mode == 2 && i != 0)
						continue;
					BlockPos v = q.offset(large, i).offset(haut, j);
					if (vus.add(v))
						file.add(v);
				}
		}
		return r;
	}

	private static boolean libre(World w, PlayerEntity p, BlockPos la, BlockState modele) {
		return la.getY() >= 0 && la.getY() < 256 && w.getBlockState(la).getMaterial().isReplaceable() && w.isBlockModifiable(p, la)
				&& etat(w, la, modele).isValidPosition(w, la) && w.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(la)).isEmpty();
	}

	@Override
	public ActionResultType onItemUse(ItemUseContext c) {
		PlayerEntity p = c.getPlayer();
		World w = c.getWorld();
		if (p == null || !p.isAllowEdit())
			return ActionResultType.PASS;
		if (!(p instanceof ServerPlayerEntity))
			return ActionResultType.SUCCESS;
		BlockState modele = w.getBlockState(c.getPos());
		Item objet = objet(w, c.getPos(), modele);
		if (objet == null) {
			Batisseur.dire(p, TextFormatting.RED, "La baguette ne sait pas poser ce bloc.");
			return ActionResultType.SUCCESS;
		}
		int cout = cout(modele);
		boolean gratuit = p.abilities.isCreativeMode;
		if (!gratuit && compte(p, objet) < cout) {
			Batisseur.dire(p, TextFormatting.RED, "Il te faut dans ton sac : " + new ItemStack(objet).getDisplayName().getString());
			return ActionResultType.SUCCESS;
		}
		Pose pose = new Pose(w.getDimensionKey(), objet, gratuit ? 0 : cout);
		for (BlockPos la : calculer(p, c.getItem(), c.getPos(), c.getFace())) {
			BlockState avant = w.getBlockState(la);
			BlockState s = Block.getValidBlockForPosition(etat(w, la, modele), w, la);
			if (s.getBlock() != modele.getBlock())
				continue;
			// les zones protegees (Grande Guilde, territoires) peuvent refuser, comme pour un bloc pose a la main
			BlockSnapshot photo = BlockSnapshot.create(w.getDimensionKey(), w, la);
			if (!w.setBlockState(la, s, 3))
				continue;
			if (ForgeEventFactory.onBlockPlace(p, photo, c.getFace())) {
				photo.restore(true, false);
				break;
			}
			if (!gratuit)
				payer(p, objet, cout);
			pose.ou.add(la);
			pose.avant.add(avant);
			pose.apres.add(s);
		}
		if (pose.ou.isEmpty())
			return ActionResultType.SUCCESS;
		w.playSound(null, c.getPos(), modele.getSoundType().getPlaceSound(), SoundCategory.BLOCKS, 1F, 0.9F);
		Deque<Pose> l = POSES.computeIfAbsent(p.getUniqueID(), k -> new ArrayDeque<>());
		l.push(pose);
		while (l.size() > RETOURS)
			l.removeLast();
		return ActionResultType.SUCCESS;
	}

	private static void payer(PlayerEntity p, Item i, int n) {
		for (int k = 0; k < p.inventory.getSizeInventory() && n > 0; k++) {
			ItemStack s = p.inventory.getStackInSlot(k);
			if (convient(s, i)) {
				int m = Math.min(n, s.getCount());
				p.inventory.decrStackSize(k, m);
				n -= m;
			}
		}
	}

	/** Reprend la derniere pose et rend les blocs. Un bloc change entre-temps reste ou il est. */
	static void annuler(ServerPlayerEntity p) {
		Deque<Pose> l = POSES.get(p.getUniqueID());
		Pose pose = l == null ? null : l.peek();
		if (pose == null) {
			Batisseur.dire(p, TextFormatting.GRAY, "Rien à annuler.");
			return;
		}
		World w = p.world;
		if (pose.monde != w.getDimensionKey() || p.getDistanceSq(pose.ou.get(0).getX(), pose.ou.get(0).getY(), pose.ou.get(0).getZ()) > 64 * 64) {
			Batisseur.dire(p, TextFormatting.RED, "Trop loin : reviens près de ta dernière pose.");
			return;
		}
		l.pop();
		int n = 0;
		for (int i = pose.ou.size() - 1; i >= 0; i--) {
			BlockPos q = pose.ou.get(i);
			BlockState ici = w.getBlockState(q);
			if (ici.getBlock() != pose.apres.get(i).getBlock() || cout(ici) != cout(pose.apres.get(i)) || !w.isBlockModifiable(p, q)
					|| Territoires.chezUnAutre(p, w, q))
				continue;
			w.setBlockState(q, pose.avant.get(i), 3);
			n++;
		}
		for (int reste = n * pose.cout; reste > 0;) {
			ItemStack rendu = new ItemStack(pose.objet, Math.min(reste, pose.objet.getMaxStackSize()));
			reste -= rendu.getCount();
			if (!p.inventory.addItemStackToInventory(rendu))
				p.dropItem(rendu, false);
		}
		Batisseur.dire(p, TextFormatting.GOLD, "Pose annulée : " + n + (n > 1 ? " blocs repris." : " bloc repris."));
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> l, ITooltipFlag f) {
		l.add(new StringTextComponent(TextFormatting.GOLD + MODES[mode(s)] + TextFormatting.GRAY + " : jusqu'à " + portee + " blocs"));
		l.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit : prolonge la surface visée"));
		l.add(new StringTextComponent(TextFormatting.GRAY + "avec les mêmes blocs, pris dans ton sac."));
		l.add(new StringTextComponent(TextFormatting.GRAY + "Accroupi + molette : surface, rangée ou colonne."));
		l.add(new StringTextComponent(TextFormatting.GRAY + "Touche N : annuler la dernière pose."));
	}

	@Mod.EventBusSubscriber(modid = "lemopemodv2")
	public static class Fin {
		@SubscribeEvent
		public static void arret(FMLServerStoppedEvent e) {
			POSES.clear();
		}
	}
}
