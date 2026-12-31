
package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;

import net.minecraft.item.Item;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

@Lemopemodv2ModElements.ModElement.Tag
public class LanceoricronItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:lanceoricron")
	public static final Item block = null;

	public LanceoricronItem(Lemopemodv2ModElements instance) {
		super(instance, 203);
	}

	@Override
	public void initElements() {
		elements.items.add(net.mcreator.lemopemod.oricron.PouvoirsOricron.Lance::new);
	}
}
