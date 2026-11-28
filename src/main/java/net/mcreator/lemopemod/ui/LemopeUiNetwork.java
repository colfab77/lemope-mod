package net.mcreator.lemopemod.ui;

import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.network.PacketBuffer;
import net.minecraft.entity.player.ServerPlayerEntity;

import net.mcreator.lemopemod.Lemopemodv2ModElements;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Supplier;

/**
 * Reseau commun des fenetres : un seul message "bouton clique" pour toutes les fenetres,
 * traite uniquement sur le serveur, et le tick serveur des fenetres ouvertes.
 *
 * Avant, chaque fenetre avait ses deux messages et executait l'action du bouton deux fois
 * (une fois chez le joueur, une fois sur le serveur), et les fenetres de commerce faisaient
 * tourner leur procedure de 2 500 lignes des deux cotes a chaque tick.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class LemopeUiNetwork extends Lemopemodv2ModElements.ModElement {
	public LemopeUiNetwork(Lemopemodv2ModElements instance) {
		super(instance, 1);
		elements.addNetworkMessage(ButtonMessage.class, ButtonMessage::encode, ButtonMessage::new, ButtonMessage::handle);
		MinecraftForge.EVENT_BUS.register(this);
	}

	/** A appeler depuis l'ecran (cote joueur) quand un bouton est clique. */
	public static void sendButton(int windowId, int buttonId) {
		Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new ButtonMessage(windowId, buttonId));
	}

	@SubscribeEvent
	public void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || event.player.world.isRemote())
			return;
		if (event.player.openContainer instanceof LemopeMenu && event.player instanceof ServerPlayerEntity)
			((LemopeMenu) event.player.openContainer).serverTick((ServerPlayerEntity) event.player);
	}

	public static class ButtonMessage {
		final int windowId, buttonId;

		public ButtonMessage(int windowId, int buttonId) {
			this.windowId = windowId;
			this.buttonId = buttonId;
		}

		public ButtonMessage(PacketBuffer buffer) {
			this.windowId = buffer.readVarInt();
			this.buttonId = buffer.readVarInt();
		}

		public static void encode(ButtonMessage message, PacketBuffer buffer) {
			buffer.writeVarInt(message.windowId);
			buffer.writeVarInt(message.buttonId);
		}

		public static void handle(ButtonMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
			NetworkEvent.Context context = contextSupplier.get();
			context.enqueueWork(() -> {
				ServerPlayerEntity player = context.getSender();
				if (player == null || !(player.openContainer instanceof LemopeMenu))
					return;
				LemopeMenu menu = (LemopeMenu) player.openContainer;
				// le bouton doit venir de la fenetre vraiment ouverte, et le joueur doit encore pouvoir s'en servir
				if (menu.windowId != message.windowId || !menu.canInteractWith(player))
					return;
				menu.onButton(player, message.buttonId);
			});
			context.setPacketHandled(true);
		}
	}
}
