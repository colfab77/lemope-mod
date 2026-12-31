
package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;

import net.minecraft.item.Item;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

@Lemopemodv2ModElements.ModElement.Tag
public class LameOricronItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:lame_oricron")
	public static final Item block = null;

	public LameOricronItem(Lemopemodv2ModElements instance) {
		super(instance, 201);
	}

	@Override
	public void initElements() {
		elements.items.add(net.mcreator.lemopemod.oricron.PouvoirsOricron.Lame::new);
	}
}
