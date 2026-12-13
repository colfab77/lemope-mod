package net.mcreator.lemopemod.cuisine;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.items.wrapper.PlayerMainInvWrapper;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.NonNullList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ICraftingRecipe;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Supplier;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.ArrayList;

/**
 * L'atelier de cuisine en un clic (retour du 13 decembre) : on choisit un plat dans la liste, on voit ses ingredients
 * et combien on en a, puis « Cuisiner ». Les ingredients se prennent dans l'inventaire du joueur, puis dans les coffres,
 * tonneaux et tiroirs a 5 blocs de l'atelier.
 */
public final class AtelierReseau {
	public static final int PORTEE = 5;

	private AtelierReseau() {
	}

	static void enregistrer(net.mcreator.lemopemod.Lemopemodv2ModElements elements) {
		elements.addNetworkMessage(Stock.class, Stock::encode, Stock::new, Stock::handle);
		elements.addNetworkMessage(Cuisiner.class, Cuisiner::encode, Cuisiner::new, Cuisiner::handle);
	}

	// ------------------------------------------------------------------ cote serveur
	/** Ou l'on prend les ingredients : l'inventaire du joueur d'abord, puis les rangements autour de l'atelier. */
	static List<IItemHandler> sources(ServerPlayerEntity j, BlockPos atelier) {
		List<IItemHandler> l = new ArrayList<>();
		l.add(new PlayerMainInvWrapper(j.inventory));
		World w = j.world;
		for (BlockPos p : BlockPos.getAllInBoxMutable(atelier.add(-PORTEE, -PORTEE, -PORTEE), atelier.add(PORTEE, PORTEE, PORTEE))) {
			if (!w.isBlockLoaded(p))
				continue;
			TileEntity te = w.getTileEntity(p);
			if (te == null || te.isRemoved())
				continue;
			if (te instanceof net.minecraft.tileentity.ChestTileEntity) // une seule moitie du grand coffre a la fois (sinon compte deux fois)
				l.add(new net.minecraftforge.items.wrapper.InvWrapper((net.minecraft.inventory.IInventory) te));
			else
				te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null).ifPresent(l::add);
		}
		return l;
	}

	/** Tout ce qu'on a sous la main, regroupe par objet. */
	static Map<String, Integer> stock(ServerPlayerEntity j, BlockPos atelier) {
		Map<String, Integer> m = new LinkedHashMap<>();
		for (IItemHandler h : sources(j, atelier))
			for (int s = 0; s < h.getSlots(); s++) {
				ItemStack it = h.getStackInSlot(s);
				if (it.isEmpty() || it.getItem().getRegistryName() == null)
					continue;
				m.merge(it.getItem().getRegistryName().toString(), it.getCount(), Integer::sum);
			}
		return m;
	}

	static void envoyerStock(ServerPlayerEntity j, BlockPos atelier, boolean ouvrir) {
		Stock m = new Stock();
		m.pos = atelier;
		m.ouvrir = ouvrir;
		m.stock.putAll(stock(j, atelier));
		Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> j), m);
	}

	/** Prepare une fois le plat : vrai si c'est fait. Rien n'est pris s'il manque un ingredient. */
	static boolean cuisinerUne(ServerPlayerEntity j, BlockPos atelier, ICraftingRecipe r, List<IItemHandler> src) {
		List<Ingredient> ings = new ArrayList<>();
		for (Ingredient i : r.getIngredients())
			if (!i.hasNoMatchingItems())
				ings.add(i);
		if (ings.isEmpty() || ings.size() > 9)
			return false;
		// 1. on cherche une case pour chaque ingredient, sans rien prendre
		List<int[]> choix = new ArrayList<>();
		Map<Long, Integer> pris = new java.util.HashMap<>();
		for (Ingredient ing : ings) {
			int[] trouve = null;
			for (int h = 0; h < src.size() && trouve == null; h++) {
				IItemHandler hd = src.get(h);
				for (int s = 0; s < hd.getSlots(); s++) {
					ItemStack it = hd.getStackInSlot(s);
					long cle = ((long) h << 32) | s;
					if (!it.isEmpty() && it.getCount() > pris.getOrDefault(cle, 0) && ing.test(it)) {
						pris.merge(cle, 1, Integer::sum);
						trouve = new int[]{h, s};
						break;
					}
				}
			}
			if (trouve == null)
				return false;
			choix.add(trouve);
		}
		// 2. on prend vraiment
		CraftingInventory grille = new CraftingInventory(new Container(null, -1) {
			@Override
			public boolean canInteractWith(PlayerEntity p) {
				return true;
			}
		}, 3, 3);
		List<ItemStack> retires = new ArrayList<>();
		for (int k = 0; k < choix.size(); k++) {
			int[] c = choix.get(k);
			ItemStack x = src.get(c[0]).extractItem(c[1], 1, false);
			if (x.isEmpty()) { // quelqu'un s'est servi entre-temps : on rend ce qu'on a pris
				for (ItemStack y : retires)
					donner(j, y);
				return false;
			}
			retires.add(x);
			grille.setInventorySlotContents(k, x.copy());
		}
		NonNullList<ItemStack> restes = r.getRemainingItems(grille);
		donner(j, r.getCraftingResult(grille).copy());
		for (ItemStack reste : restes)
			if (!reste.isEmpty())
				donner(j, reste.copy());
		return true;
	}

	private static void donner(PlayerEntity j, ItemStack s) {
		if (!s.isEmpty() && !j.inventory.addItemStackToInventory(s))
			j.dropItem(s, false);
	}

	static void cuisiner(ServerPlayerEntity j, BlockPos atelier, ResourceLocation id, int fois) {
		if (j.getDistanceSq(atelier.getX() + 0.5, atelier.getY() + 0.5, atelier.getZ() + 0.5) > 64
				|| !(j.world.getBlockState(atelier).getBlock() instanceof AtelierCuisine.AtelierBlock))
			return;
		IRecipe<?> r = j.world.getRecipeManager().getRecipe(id).orElse(null);
		if (!(r instanceof ICraftingRecipe) || r.getType() != AtelierCuisine.TYPE)
			return;
		List<IItemHandler> src = sources(j, atelier);
		int faits = 0, max = fois <= 0 ? 64 : Math.min(64, fois);
		while (faits < max && cuisinerUne(j, atelier, (ICraftingRecipe) r, src))
			faits++;
		if (faits > 0)
			j.world.playSound(null, atelier, SoundEvents.BLOCK_WOOD_HIT, SoundCategory.BLOCKS, 0.6F, 1.4F);
		envoyerStock(j, atelier, false);
	}

	// ------------------------------------------------------------------ messages
	/** Serveur -> joueur : ce qu'il a sous la main (et ouvrir la fenetre). */
	public static class Stock {
		public BlockPos pos = BlockPos.ZERO;
		public boolean ouvrir;
		public final Map<String, Integer> stock = new LinkedHashMap<>();

		public Stock() {
		}

		public Stock(PacketBuffer b) {
			pos = b.readBlockPos();
			ouvrir = b.readBoolean();
			int n = b.readVarInt();
			for (int i = 0; i < n; i++)
				stock.put(b.readString(256), b.readVarInt());
		}

		public static void encode(Stock m, PacketBuffer b) {
			b.writeBlockPos(m.pos);
			b.writeBoolean(m.ouvrir);
			b.writeVarInt(m.stock.size());
			for (Map.Entry<String, Integer> e : m.stock.entrySet()) {
				b.writeString(e.getKey(), 256);
				b.writeVarInt(e.getValue());
			}
		}

		public static void handle(Stock m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> net.mcreator.lemopemod.cuisine.client.AtelierScreen.recevoir(m)));
			c.setPacketHandled(true);
		}

		/** Combien d'objets de ce stock vont pour cet ingredient. */
		public int pour(Ingredient ing) {
			int n = 0;
			for (Map.Entry<String, Integer> e : stock.entrySet()) {
				Item it = ForgeRegistries.ITEMS.getValue(new ResourceLocation(e.getKey()));
				if (it != null && ing.test(new ItemStack(it)))
					n += e.getValue();
			}
			return n;
		}
	}

	/** Joueur -> serveur : cuisiner ce plat (fois = 0 : autant que possible). Fois = -1 : juste rafraichir le stock. */
	public static class Cuisiner {
		BlockPos pos;
		String recette;
		int fois;

		public Cuisiner(BlockPos pos, String recette, int fois) {
			this.pos = pos;
			this.recette = recette;
			this.fois = fois;
		}

		public Cuisiner(PacketBuffer b) {
			pos = b.readBlockPos();
			recette = b.readString(256);
			fois = b.readVarInt();
		}

		public static void encode(Cuisiner m, PacketBuffer b) {
			b.writeBlockPos(m.pos);
			b.writeString(m.recette, 256);
			b.writeVarInt(m.fois);
		}

		public static void handle(Cuisiner m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				ServerPlayerEntity j = c.getSender();
				if (j == null)
					return;
				if (m.fois < 0) {
					if (j.getDistanceSq(m.pos.getX() + 0.5, m.pos.getY() + 0.5, m.pos.getZ() + 0.5) <= 64)
						envoyerStock(j, m.pos, false);
					return;
				}
				ResourceLocation id = ResourceLocation.tryCreate(m.recette);
				if (id != null)
					cuisiner(j, m.pos, id, m.fois);
			});
			c.setPacketHandled(true);
		}
	}

	public static void demander(BlockPos pos, String recette, int fois) {
		Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Cuisiner(pos, recette, fois));
	}
}
