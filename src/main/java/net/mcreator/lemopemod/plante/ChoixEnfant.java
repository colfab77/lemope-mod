package net.mcreator.lemopemod.plante;

import net.minecraftforge.fml.network.NetworkHooks;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.network.PacketBuffer;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.inventory.container.Container;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.ui.LemopeMenu;

import io.netty.buffer.Unpooled;

/** Le Vieux Geant laisse le joueur choisir lequel de ses trois enfants il emmene. Fermer sans choisir ne perd rien : il redemandera. */
public final class ChoixEnfant {
	static ContainerType<Menu> type;

	private ChoixEnfant() {
	}

	static void declarer() {
		type = LemopeMenu.register("choix_enfant_piquant", Menu::new);
	}

	/** qui : le Vieux Geant, ou le chamane qui parle en son nom. */
	static void ouvrir(ServerPlayerEntity p, CactusEntity qui) {
		NetworkHooks.openGui(p, new INamedContainerProvider() {
			@Override
			public ITextComponent getDisplayName() {
				return new StringTextComponent("Les enfants du Vieux Géant");
			}

			@Override
			public Container createMenu(int id, PlayerInventory inv, PlayerEntity pl) {
				PacketBuffer b = new PacketBuffer(Unpooled.buffer());
				ecrire(b, qui);
				return new Menu(id, inv, b);
			}
		}, b -> ecrire(b, qui));
	}

	private static void ecrire(PacketBuffer b, CactusEntity qui) {
		b.writeBlockPos(qui.getPosition());
		b.writeVarInt(qui.getEntityId());
		b.writeBoolean(qui.rang == CactusEntity.Rang.COLOSSE);
	}

	public static class Menu extends LemopeMenu {
		private final int qui;
		public final boolean chef;

		public Menu(int id, PlayerInventory inv, PacketBuffer extra) {
			super(type, id, inv, extra, 1, false);
			this.qui = extra.readVarInt();
			this.chef = extra.readBoolean();
		}

		@Override
		public boolean canInteractWith(PlayerEntity player) {
			Entity e = player.world.getEntityByID(this.qui);
			return e != null && e.isAlive() && player.getDistanceSq(e) < 12 * 12;
		}

		@Override
		public void onButton(ServerPlayerEntity player, int i) {
			if (i < 0 || i >= Enfant.values().length || !canInteractWith(player) || !ClanPiquants.attendEnfant(player))
				return;
			player.closeScreen();
			ClanPiquants.confier(player, Enfant.de(i), this.chef);
		}
	}
}
