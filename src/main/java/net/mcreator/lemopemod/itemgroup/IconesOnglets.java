package net.mcreator.lemopemod.itemgroup;

import net.minecraft.item.Item;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Icones des onglets creatifs (tetes de dragon, rat, fennec, kobold, nain, porcin, feline, elfe, grue, flamboyant) : objets caches, dans aucun onglet. */
@Lemopemodv2ModElements.ModElement.Tag
public class IconesOnglets extends Lemopemodv2ModElements.ModElement {
	public static Item dragons, rats, fennecs, kobolds, nains, porcins, felines, elfes, grues, flamboyants, hommesLezards, hommesGrenouilles, pandas, gobelins, corbeaux, feuilles;

	public IconesOnglets(Lemopemodv2ModElements instance) {
		super(instance, 934);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> dragons = new Item(new Item.Properties()).setRegistryName("icone_dragons"));
		elements.items.add(() -> rats = new Item(new Item.Properties()).setRegistryName("icone_rats"));
		elements.items.add(() -> fennecs = new Item(new Item.Properties()).setRegistryName("icone_fennecs"));
		elements.items.add(() -> kobolds = new Item(new Item.Properties()).setRegistryName("icone_kobolds"));
		elements.items.add(() -> nains = new Item(new Item.Properties()).setRegistryName("icone_nains"));
		elements.items.add(() -> porcins = new Item(new Item.Properties()).setRegistryName("icone_porcins"));
		elements.items.add(() -> felines = new Item(new Item.Properties()).setRegistryName("icone_felines"));
		elements.items.add(() -> elfes = new Item(new Item.Properties()).setRegistryName("icone_elfes"));
		elements.items.add(() -> grues = new Item(new Item.Properties()).setRegistryName("icone_grues"));
		elements.items.add(() -> flamboyants = new Item(new Item.Properties()).setRegistryName("icone_flamboyants"));
		// l'ancienne icone lezard des kobolds, gardee pour le onglet du peuple des lezards
		elements.items.add(() -> hommesLezards = new Item(new Item.Properties()).setRegistryName("icone_hommes_lezards"));
		elements.items.add(() -> hommesGrenouilles = new Item(new Item.Properties()).setRegistryName("icone_hommes_grenouilles"));
		elements.items.add(() -> pandas = new Item(new Item.Properties()).setRegistryName("icone_pandas"));
		elements.items.add(() -> gobelins = new Item(new Item.Properties()).setRegistryName("icone_gobelins"));
		elements.items.add(() -> corbeaux = new Item(new Item.Properties()).setRegistryName("icone_corbeaux"));
		elements.items.add(() -> feuilles = new Item(new Item.Properties()).setRegistryName("icone_feuilles"));
	}
}
