package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;

import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.item.Item;

import net.mcreator.lemopemod.itemgroup.TributdestortuetabsItemGroup;
import net.mcreator.lemopemod.boissons.AlcoolItem;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Sake de la tribu des tortues (retour du 13 decembre : « le conformer aux alcools deja ajoutes »).
 * C'est maintenant un alcool comme les autres : se brasse a la cuve (3 riz), vieillit au tonneau de garde,
 * fait monter l'ivresse et rend une bouteille en verre. Meme nom d'objet qu'avant : les mondes gardent leur sake.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class SakeItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:sake")
	public static final Item block = null;

	public SakeItem(Lemopemodv2ModElements instance) {
		super(instance, 96);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new AlcoolItem("sake", new Item.Properties().group(TributdestortuetabsItemGroup.tab), 3, false,
				"Respiration aquatique (2 min), Célérité (1 min)", () -> new EffectInstance(Effects.WATER_BREATHING, 120 * 20, 0),
				() -> new EffectInstance(Effects.HASTE, 60 * 20, 0)));
	}
}
