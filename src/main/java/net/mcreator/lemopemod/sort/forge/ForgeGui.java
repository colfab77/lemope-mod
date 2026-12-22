package net.mcreator.lemopemod.sort.forge;

import net.minecraftforge.fml.DeferredWorkQueue;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.network.PacketBuffer;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.gui.ScreenManager;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.sort.RoueSorts;
import net.mcreator.lemopemod.item.LivrenecromancieviergeItem;
import net.mcreator.lemopemod.gui.GuibatonnecromancienGui;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * La forge des sorts, ouverte depuis l'autel nécromancien : une case pour le livre vierge (ou un Grimoire forgé à regraver),
 * la formule se compose dans l'écran. Le serveur vérifie tout : glyphes connus, formule possible, livre présent.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class ForgeGui extends Lemopemodv2ModElements.ModElement {
	public static final int LIVRE = 0, BOUTON_ROUE = 1;
	private static ContainerType<Menu> type = null;

	public ForgeGui(Lemopemodv2ModElements instance) {
		super(instance, 9761);
		type = LemopeMenu.register("forge_necromancie", Menu::new);
	}

	@OnlyIn(Dist.CLIENT)
	public void initElements() {
		DeferredWorkQueue.runLater(() -> ScreenManager.registerFactory(type, net.mcreator.lemopemod.sort.forge.client.ForgeScreen::new));
	}

	public static void ouvrir(ServerPlayerEntity p, BlockPos pos) {
		RoueSorts.envoyerEtat(p);
		LemopeMenu.open(p, new StringTextComponent("Forge des sorts"), pos, Menu::new);
	}

	public static class Menu extends LemopeMenu {
		public Menu(int id, PlayerInventory inv, PacketBuffer extra) {
			super(type, id, inv, extra, 1, false);
			this.checkDistanceToPos = true;
			filtered(LIVRE, 127, 91, s -> s.getItem() == LivrenecromancieviergeItem.block || ForgeObjets.recette(s) != null);
			playerInventory(inv, 44, 128);
		}

		@Override
		public void onButton(ServerPlayerEntity p, int bouton) {
			if (bouton == BOUTON_ROUE)
				LemopeMenu.open(p, new StringTextComponent("Autel necromancien"), new BlockPos(x, y, z), GuibatonnecromancienGui.GuiContainerMod::new);
		}

		void forger(ServerPlayerEntity p, int glyphes, String nom) {
			String erreur = Recette.erreur(glyphes);
			if (erreur == null && !p.abilities.isCreativeMode && (glyphes & ~RoueSorts.glyphes(p)) != 0)
				erreur = "Tu ne connais pas tous ces glyphes.";
			ItemStack livre = stackIn(LIVRE);
			if (erreur == null && livre.isEmpty())
				erreur = "Pose un livre vierge.";
			if (erreur != null) {
				p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + erreur), true);
				return;
			}
			ItemStack reste = livre.copy();
			reste.shrink(1);
			Recette r = new Recette(glyphes, nom);
			customSlots.get(LIVRE).putStack(ForgeObjets.livre(r));
			if (!reste.isEmpty())
				p.inventory.placeItemBackInInventory(p.world, reste);
			detectAndSendChanges();
			p.world.playSound(null, p.getPosition(), SoundEvents.BLOCK_ANVIL_USE, SoundCategory.PLAYERS, 0.5F, 0.6F);
			p.world.playSound(null, p.getPosition(), SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.PLAYERS, 1F, 0.6F);
			SortNecroEntity.poser(p, r, SortNecroEntity.ECLAT, new Vector3d(x + 0.5, y + 1.05, z + 0.5), 1.6F, 24, null, Vector3d.ZERO);
		}
	}
}
