package net.mcreator.lemopemod.itemgroup;

import net.minecraft.item.Item;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Icones des onglets creatifs (tete de dragon, de rat, de fennec) : objets caches, dans aucun onglet. */
@Lemopemodv2ModElements.ModElement.Tag
public class IconesOnglets extends Lemopemodv2ModElements.ModElement {
	public static Item dragons, rats, fennecs;

	public IconesOnglets(Lemopemodv2ModElements instance) {
		super(instance, 934);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> dragons = new Item(new Item.Properties()).setRegistryName("icone_dragons"));
		elements.items.add(() -> rats = new Item(new Item.Properties()).setRegistryName("icone_rats"));
		elements.items.add(() -> fennecs = new Item(new Item.Properties()).setRegistryName("icone_fennecs"));
	}
}
