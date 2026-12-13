package net.mcreator.lemopemod.elfe;

import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.itemgroup.ElfesSylveItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Autel de la Sylve (plan du 7 decembre 2026, oublie jusqu'au retour du 12 decembre) : on y pose l'arc de la Sylve,
 * les glyphes vont dans les 3 encoches autour. Retirer un glyphe de son encoche le rend.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class AutelSylve extends Lemopemodv2ModElements.ModElement {
	public static Block autel;
	public static ContainerType<AutelMenu> menu;

	public AutelSylve(Lemopemodv2ModElements instance) {
		super(instance, 9426);
		menu = LemopeMenu.register("autel_sylve_menu", AutelMenu::new);
	}

	@Override
	public void initElements() {
		elements.blocks.add(() -> autel = new AutelSylveBlock());
		elements.items.add(() -> new BlockItem(autel, new Item.Properties().group(ElfesSylveItemGroup.tab)).setRegistryName("autel_sylve"));
	}
}
