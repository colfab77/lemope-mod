package net.mcreator.lemopemod.procedures;

import net.minecraft.util.IItemProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.container.Slot;
import net.minecraft.entity.player.ServerPlayerEntity;

import net.mcreator.lemopemod.item.TigedorfruitItem;
import net.mcreator.lemopemod.item.SoupeortieItem;
import net.mcreator.lemopemod.item.SaladeseedItem;
import net.mcreator.lemopemod.item.RacinedetigedorItem;
import net.mcreator.lemopemod.item.PiecetortueItem;
import net.mcreator.lemopemod.item.PiecedelareinetortueItem;
import net.mcreator.lemopemod.item.MenthegraineItem;
import net.mcreator.lemopemod.item.MandragoreseedItem;
import net.mcreator.lemopemod.item.LivrenecromancienfermiersquelettiqueItem;
import net.mcreator.lemopemod.item.GingembreItem;
import net.mcreator.lemopemod.item.AmulettemananecromancienItem;
import net.mcreator.lemopemod.gui.GuiaffichagerecompencetortueGui;
import net.mcreator.lemopemod.block.Statuewarriortortue2Block;
import net.mcreator.lemopemod.block.Statuewarriortortue1Block;
import net.mcreator.lemopemod.block.IrisvioletteBlock;
import net.mcreator.lemopemod.block.IrisrougeBlock;
import net.mcreator.lemopemod.block.IrisroseBlock;
import net.mcreator.lemopemod.block.IrisorangeBlock;
import net.mcreator.lemopemod.block.IrisjauneBlock;
import net.mcreator.lemopemod.block.IrisbleuBlock;
import net.mcreator.lemopemod.block.IrisblancheBlock;
import net.mcreator.lemopemod.block.HibiscusrougeBlock;
import net.mcreator.lemopemod.block.HibiscusbleuBlock;
import net.mcreator.lemopemod.block.FleuredelotusBlock;
import net.mcreator.lemopemod.block.DentecielrougeBlock;
import net.mcreator.lemopemod.block.AvalvivantvioletBlock;
import net.mcreator.lemopemod.block.AvalvivantrougeBlock;
import net.mcreator.lemopemod.block.AvalvivantnoirBlock;
import net.mcreator.lemopemod.block.AvalvivantjauneBlock;
import net.mcreator.lemopemod.block.AvalvivantbleuBlock;
import net.mcreator.lemopemod.block.AvalvivantblancheBlock;

import java.util.Map;

/**
 * Fenetre "?" des recompenses tortue : fait defiler les objets d'exemple dans les cases.
 * Avant : des dizaines de minuteurs qui continuaient apres la fermeture de la fenetre et ecrivaient
 * dans la fenetre suivante (case inexistante = crash). Maintenant : aucun minuteur, l'objet affiche
 * depend juste de l'heure du monde, et rien n'est fait si la fenetre n'est plus ouverte.
 */
public class ProcedurechangementitemdansguiaffichagerecompenceProcedure {
	private static final int TICKS_PAR_OBJET = 60;
	private static IItemProvider[][] cases;

	private static IItemProvider[][] cases() {
		if (cases == null) {
			cases = new IItemProvider[][]{
					// offrandes (points)
					{FleuredelotusBlock.block}, {PiecetortueItem.block}, {HibiscusrougeBlock.block, HibiscusbleuBlock.block},
					{DentecielrougeBlock.block, AvalvivantrougeBlock.block, AvalvivantvioletBlock.block, AvalvivantnoirBlock.block,
							AvalvivantjauneBlock.block, AvalvivantblancheBlock.block, AvalvivantbleuBlock.block},
					{IrisvioletteBlock.block, IrisblancheBlock.block, IrisorangeBlock.block},
					{IrisroseBlock.block, IrisbleuBlock.block, IrisjauneBlock.block, IrisrougeBlock.block},
					// recompenses des rangs (du plus haut au plus bas)
					{RacinedetigedorItem.block, TigedorfruitItem.block, PiecedelareinetortueItem.block},
					{PiecetortueItem.block, PiecedelareinetortueItem.block, AmulettemananecromancienItem.block},
					{Statuewarriortortue1Block.block, Statuewarriortortue2Block.block, PiecedelareinetortueItem.block,
							LivrenecromancienfermiersquelettiqueItem.block},
					{AvalvivantvioletBlock.block},
					{AvalvivantrougeBlock.block, AvalvivantvioletBlock.block, AvalvivantnoirBlock.block, AvalvivantjauneBlock.block,
							AvalvivantbleuBlock.block},
					{SaladeseedItem.block, GingembreItem.block, MandragoreseedItem.block, MenthegraineItem.block, SoupeortieItem.block}};
		}
		return cases;
	}

	public static void executeProcedure(Map<String, Object> dependencies) {
		Object e = dependencies.get("entity");
		if (!(e instanceof ServerPlayerEntity))
			return;
		ServerPlayerEntity player = (ServerPlayerEntity) e;
		if (!(player.openContainer instanceof GuiaffichagerecompencetortueGui.GuiContainerMod))
			return;
		Map<Integer, Slot> slots = ((GuiaffichagerecompencetortueGui.GuiContainerMod) player.openContainer).get();
		long etape = player.world.getGameTime() / TICKS_PAR_OBJET;
		IItemProvider[][] c = cases();
		boolean change = false;
		for (int i = 0; i < c.length; i++) {
			Slot slot = slots.get(i);
			if (slot == null)
				continue;
			IItemProvider voulu = c[i][(int) (etape % c[i].length)];
			if (slot.getStack().getItem() != voulu.asItem()) {
				slot.putStack(new ItemStack(voulu));
				change = true;
			}
		}
		if (change)
			player.openContainer.detectAndSendChanges();
	}
}
