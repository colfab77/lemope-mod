package net.mcreator.lemopemod.confort;

import net.minecraftforge.fml.network.NetworkEvent;

import net.minecraft.world.World;
import net.minecraft.network.PacketBuffer;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.container.ShulkerBoxContainer;
import net.minecraft.inventory.container.Slot;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.ChestContainer;
import net.minecraft.inventory.IInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.cuisine.Conservation;
import net.mcreator.lemopemod.Lemopemodv2ModElements;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.List;
import java.util.Comparator;
import java.util.ArrayList;

/**
 * Le bouton « Trier » de tous les coffres : ceux de Minecraft (coffre, tonneau, coffre de l'Ender, boite de Shulker, wagonnet) et ceux
 * du mod, qui passent aussi par {@link #trier}. Le bouton se dessine dans client/ConfortClient ; le tri se fait sur le serveur.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Tri extends Lemopemodv2ModElements.ModElement {
	public Tri(Lemopemodv2ModElements instance) {
		super(instance, 9801);
		elements.addNetworkMessage(Message.class, Message::encode, Message::new, Message::handle);
	}

	/** Les fenetres de coffre, de Minecraft ou du mod, qui recoivent les boutons et la recherche. */
	public static boolean triable(Container c) {
		return c instanceof ChestContainer || c instanceof ShulkerBoxContainer || c instanceof LemopeMenu && ((LemopeMenu) c).estCoffre();
	}

	/** Cote joueur : demande au serveur de trier le coffre ouvert, ou l'inventaire du joueur. */
	public static void demander(Container c, boolean joueur) {
		Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Message(c.windowId, joueur));
	}

	/** Regroupe les piles et range par nom d'objet, dans les cases donnees. */
	public static void trier(List<Slot> cases, World w) {
		List<ItemStack> piles = new ArrayList<>(), tout = new ArrayList<>();
		for (Slot c : cases)
			piles.add(c.getStack().copy());
		Conservation.regrouper(piles, w);
		for (ItemStack s : piles) {
			for (ItemStack t : tout)
				if (!s.isEmpty() && t.getCount() < t.getMaxStackSize() && ItemStack.areItemsEqual(t, s) && ItemStack.areItemStackTagsEqual(t, s)) {
					int n = Math.min(s.getCount(), t.getMaxStackSize() - t.getCount());
					t.grow(n);
					s.shrink(n);
				}
			if (!s.isEmpty())
				tout.add(s);
		}
		tout.sort(Comparator.comparing((ItemStack s) -> String.valueOf(s.getItem().getRegistryName())).thenComparingInt(ItemStack::getDamage)
				.thenComparing(s -> -s.getCount()));
		for (int i = 0; i < cases.size(); i++)
			cases.get(i).putStack(i < tout.size() ? tout.get(i) : ItemStack.EMPTY);
	}

	/** Un sac dont les premieres cases ont un role a part : elles sont triees entre elles, sans se melanger au reste. */
	public static class SacMenu extends ChestContainer {
		private final int reserve;

		public SacMenu(ContainerType<?> type, int id, PlayerInventory inv, IInventory sac, int lignes, int reserve) {
			super(type, id, inv, sac, lignes);
			this.reserve = reserve;
		}
	}

	public static class Message {
		private final int fenetre;
		private final boolean joueur;

		public Message(int fenetre, boolean joueur) {
			this.fenetre = fenetre;
			this.joueur = joueur;
		}

		public Message(PacketBuffer b) {
			this.fenetre = b.readVarInt();
			this.joueur = b.readBoolean();
		}

		public static void encode(Message m, PacketBuffer b) {
			b.writeVarInt(m.fenetre);
			b.writeBoolean(m.joueur);
		}

		public static void handle(Message m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				ServerPlayerEntity p = c.getSender();
				if (p == null || p.isSpectator())
					return;
				Container ouvert = p.openContainer;
				if (ouvert.windowId != m.fenetre || !m.joueur && !triable(ouvert) || !ouvert.canInteractWith(p))
					return;
				// l'inventaire du joueur : les trois lignes, jamais la barre rapide (0 a 8), l'armure ni la main gauche
				List<Slot> cases = ouvert.inventorySlots.stream().filter(s -> s.inventory instanceof PlayerInventory
						? m.joueur && s.getSlotIndex() >= 9 && s.getSlotIndex() < 36
						: !m.joueur).collect(Collectors.toList());
				int reserve = !m.joueur && ouvert instanceof SacMenu ? ((SacMenu) ouvert).reserve : 0;
				trier(cases.subList(0, reserve), p.world);
				trier(cases.subList(reserve, cases.size()), p.world);
				ouvert.detectAndSendChanges();
			});
			c.setPacketHandled(true);
		}
	}
}
