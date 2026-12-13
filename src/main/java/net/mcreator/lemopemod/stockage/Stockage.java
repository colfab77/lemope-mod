package net.mcreator.lemopemod.stockage;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tags.ItemTags;
import net.minecraft.network.PacketBuffer;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.Map;
import java.util.List;
import java.util.EnumMap;
import java.util.Comparator;
import java.util.ArrayList;

import io.netty.buffer.Unpooled;

/**
 * Le stockage maison (plan du 7 decembre) : tiroirs (1, 2, 4 cases, couleur du bois), ameliorations, controleur,
 * coffres de cuivre / fer / or / mithril, kits d'amelioration, coffre de guilde, garde-manger, bouton « Trier ».
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Stockage extends Lemopemodv2ModElements.ModElement {
	public static ItemGroup tab;
	public static final List<Block> tiroirsBlocs = new ArrayList<>();
	public static final Map<Coffre, Block> coffres = new EnumMap<>(Coffre.class);
	public static Block controleur;
	public static TileEntityType<TiroirTE> tiroirTE;
	public static TileEntityType<ControleurBlock.TE> controleurTE;
	public static TileEntityType<CoffreBlock.TE> coffreTE;
	public static ContainerType<CoffreMenu> coffreMenu;

	public Stockage(Lemopemodv2ModElements instance) {
		super(instance, 9621);
		FMLJavaModLoadingContext.get().getModEventBus().register(new EnregistrementTE());
		MinecraftForge.EVENT_BUS.register(this);
		coffreMenu = LemopeMenu.register("coffre_lemope_menu", CoffreMenu::new);
	}

	private static Item.Properties p() {
		return new Item.Properties().group(tab);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabstockage") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return tiroirsBlocs.isEmpty() ? new ItemStack(net.minecraft.item.Items.CHEST) : new ItemStack(tiroirsBlocs.get(0));
			}
		};
		String[] noms = {"tiroir_simple", "tiroir_double", "tiroir_quadruple"};
		int[] cases = {1, 2, 4};
		for (int i = 0; i < 3; i++) {
			int k = i;
			elements.blocks.add(() -> {
				TiroirBlock b = new TiroirBlock(cases[k], noms[k]);
				tiroirsBlocs.add(b);
				return b;
			});
			elements.items.add(() -> new TiroirItem(tiroirsBlocs.get(k), p()).setRegistryName(noms[k]));
		}
		elements.blocks.add(() -> controleur = new ControleurBlock());
		elements.items.add(() -> new BlockItem(controleur, p()).setRegistryName("controleur_tiroirs"));
		elements.items.add(() -> new AmeliorationItem("amelioration_fer", 2, false, "Capacité ×2", p()));
		elements.items.add(() -> new AmeliorationItem("amelioration_or", 4, false, "Capacité ×4", p()));
		elements.items.add(() -> new AmeliorationItem("amelioration_diamant", 8, false, "Capacité ×8", p()));
		elements.items.add(() -> new AmeliorationItem("amelioration_mithril", 16, false, "Capacité ×16", p()));
		elements.items.add(() -> new AmeliorationItem("amelioration_verrou", 0, true, "Verrou : les cases gardent leur objet, même vides", p()));
		elements.items.add(() -> new AmeliorationItem("amelioration_vide_tout", 0, false, "Vide-tout : le surplus est détruit (pratique pour la pierre)", p()));
		elements.items.add(() -> new AmeliorationItem("amelioration_fermier", 0, false,
				"Accès du fermier : le squelette fermier (totem à 12 blocs) prend ses graines dans ce tiroir. Pas d'amélioration de capacité avec.", p()));
		for (Coffre c : Coffre.values()) {
			elements.blocks.add(() -> {
				CoffreBlock b = new CoffreBlock(c);
				coffres.put(c, b);
				return b;
			});
			elements.items.add(() -> new BlockItem(coffres.get(c), c == Coffre.MITHRIL ? p().isImmuneToFire() : p()).setRegistryName(c.id));
		}
		for (Coffre c : new Coffre[]{Coffre.CUIVRE, Coffre.FER, Coffre.OR, Coffre.MITHRIL})
			elements.items.add(() -> new KitCoffreItem(c, p()));
	}

	/** Un tiroir en objet : son bois et ce qu'il contient (s'il a ete casse plein). */
	public static class TiroirItem extends BlockItem {
		public TiroirItem(Block b, Item.Properties p) {
			super(b, p);
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			t.add(new StringTextComponent(TiroirBlock.info(s)));
			if (s.hasTag() && s.getTag().contains("contenu")) {
				ListNBT l = s.getTag().getCompound("contenu").getList("cases", 10);
				for (int i = 0; i < l.size(); i++) {
					CompoundNBT e = l.getCompound(i);
					if (e.contains("type") && e.getInt("n") > 0)
						t.add(new StringTextComponent(TextFormatting.GOLD + "" + e.getInt("n") + " × "
								+ ItemStack.read(e.getCompound("type")).getDisplayName().getString()));
				}
			}
		}
	}

	private static class EnregistrementTE {
		@SubscribeEvent
		public void tileEntities(RegistryEvent.Register<TileEntityType<?>> event) {
			tiroirTE = TileEntityType.Builder.create(TiroirTE::new, tiroirsBlocs.toArray(new Block[0])).build(null);
			tiroirTE.setRegistryName("tiroir");
			event.getRegistry().register(tiroirTE);
			controleurTE = TileEntityType.Builder.create(ControleurBlock.TE::new, controleur).build(null);
			controleurTE.setRegistryName("controleur_tiroirs");
			event.getRegistry().register(controleurTE);
			coffreTE = TileEntityType.Builder.create(CoffreBlock.TE::new, coffres.values().toArray(new Block[0])).build(null);
			coffreTE.setRegistryName("coffre_lemope");
			event.getRegistry().register(coffreTE);
		}
	}

	// ------------------------------------------------------------------ evenements

	/** Le tiroir fabrique prend le bois des planches utilisees. */
	@SubscribeEvent
	public void fabrique(PlayerEvent.ItemCraftedEvent e) {
		ItemStack r = e.getCrafting();
		if (!(r.getItem() instanceof TiroirItem))
			return;
		IInventory g = e.getInventory();
		for (int i = 0; i < g.getSizeInventory(); i++) {
			ItemStack s = g.getStackInSlot(i);
			if (!s.isEmpty() && (s.getItem().isIn(ItemTags.PLANKS) || s.getItem().isIn(ItemTags.LOGS))) {
				ResourceLocation id = s.getItem().getRegistryName();
				if (id != null)
					r.getOrCreateTag().putString("bois", id.toString());
				return;
			}
		}
	}

	/** En creatif, un clic gauche sur la face d'un tiroir rempli prend des objets au lieu de le casser. */
	@SubscribeEvent
	public void casse(BlockEvent.BreakEvent e) {
		PlayerEntity j = e.getPlayer();
		BlockState s = e.getState();
		if (j == null || !j.abilities.isCreativeMode || j.isSneaking() || !(s.getBlock() instanceof TiroirBlock))
			return;
		TileEntity t = e.getWorld().getTileEntity(e.getPos());
		RayTraceResult r = j.pick(6, 1f, false);
		if (t instanceof TiroirTE && !((TiroirTE) t).vide() && r instanceof BlockRayTraceResult
				&& ((BlockRayTraceResult) r).getFace() == s.get(TiroirBlock.FACING))
			e.setCanceled(true);
	}

	// ------------------------------------------------------------------ fenetre des coffres

	/** Fenetre commune a tous les coffres du mod, avec le bouton « Trier » (bouton 0). */
	public static class CoffreMenu extends LemopeMenu {
		public final Coffre coffre;

		public CoffreMenu(int id, PlayerInventory inv, PacketBuffer extraData) {
			this(id, inv, extraData, coffreA(inv, extraData));
		}

		private CoffreMenu(int id, PlayerInventory inv, PacketBuffer extraData, Coffre c) {
			super(coffreMenu, id, inv, extraData, c.taille, true);
			this.coffre = c;
			int col = c.colonnes();
			for (int i = 0; i < c.taille; i++)
				slot(i, 8 + (i % col) * 18, 18 + (i / col) * 18);
			int largeur = col * 18 + 16;
			playerInventory(inv, (largeur - 162) / 2, 18 + c.lignes() * 18 + 18);
		}

		private static Coffre coffreA(PlayerInventory inv, PacketBuffer b) {
			if (b != null && b.readableBytes() >= 8) {
				BlockPos pos = new PacketBuffer(b.copy()).readBlockPos();
				Block bl = inv.player.world.getBlockState(pos).getBlock();
				if (bl instanceof CoffreBlock)
					return ((CoffreBlock) bl).coffre;
			}
			return Coffre.CUIVRE;
		}

		@Override
		public void onButton(ServerPlayerEntity player, int bouton) {
			if (bouton == 0)
				trier();
		}

		/** Regroupe les piles et range par nom d'objet. */
		private void trier() {
			List<ItemStack> tout = new ArrayList<>();
			for (int i = 0; i < coffre.taille; i++) {
				ItemStack s = internal.extractItem(i, 64, false);
				if (s.isEmpty())
					continue;
				for (ItemStack t : tout)
					if (!s.isEmpty() && ItemStack.areItemsEqual(t, s) && ItemStack.areItemStackTagsEqual(t, s) && t.getCount() < t.getMaxStackSize()) {
						int n = Math.min(s.getCount(), t.getMaxStackSize() - t.getCount());
						t.grow(n);
						s.shrink(n);
					}
				if (!s.isEmpty())
					tout.add(s);
			}
			tout.sort(Comparator.comparing((ItemStack s) -> String.valueOf(s.getItem().getRegistryName())).thenComparing(s -> -s.getCount()));
			int i = 0;
			for (ItemStack s : tout)
				internal.insertItem(i++, s, false);
		}
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientLoad(FMLClientSetupEvent event) {
	}

	static PacketBuffer buffer(BlockPos p) {
		return new PacketBuffer(Unpooled.buffer()).writeBlockPos(p);
	}
}
