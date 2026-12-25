package net.mcreator.lemopemod.tortue;

import net.minecraft.item.Rarity;
import net.minecraft.item.Item;

import net.mcreator.lemopemod.itemgroup.TributdestortuetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Ce que laissent les trois grandes betes du pays des tortues : l'Igrogne, le Beezdardar et la Reine des papillons.
 * Reunis (avec la racine de tige d'or), ils font l'armure papillon ; les crocs et les dards font aussi les deux armes de
 * ArmesSanctuaire. Textures : outils/butins_sanctuaire/fabriquer.py.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class ButinsSanctuaire extends Lemopemodv2ModElements.ModElement {
	public ButinsSanctuaire(Lemopemodv2ModElements instance) {
		super(instance, 9821);
	}

	@Override
	public void initElements() {
		reste("croc_igrogne");
		reste("dard_beezdardar");
		reste("aile_reine_papillon");
		elements.items.add(ArmesSanctuaire.Griffes::new);
		elements.items.add(ArmesSanctuaire.Aiguillon::new);
	}

	private void reste(String nom) {
		elements.items.add(() -> new Item(new Item.Properties().group(TributdestortuetabsItemGroup.tab).rarity(Rarity.UNCOMMON)).setRegistryName(nom));
	}
}
